"""
Direction 7 Offline Benchmark & Model Training:
LightGBM Multi-Feature Freight Matching vs Simple Rule Filtering.
Metrics: Top-1 Accuracy, Top-3 Accuracy, NDCG@3, Avg Latency (ms), Conversion Rate (%).
"""
from __future__ import annotations

import json
import sys
import time
from pathlib import Path
from typing import Any, Dict, List

import joblib
import lightgbm as lgb
import numpy as np
import pandas as pd

ROOT = Path(__file__).resolve().parent.parent
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

FEATURE_COLS = [
    "weight_util",
    "volume_util",
    "weight_feasible",
    "volume_feasible",
    "deadhead_km",
    "return_match",
    "avg_rating",
    "ontime_rate",
    "price_ratio",
    "vehicle_match",
]


def _dcg_at_k(relevances: np.ndarray, k: int = 3) -> float:
    rel = relevances[:k]
    if len(rel) == 0:
        return 0.0
    discounts = np.log2(np.arange(2, len(rel) + 2))
    return float(np.sum((2.0 ** rel - 1.0) / discounts))


def ndcg_at_k(true_scores: np.ndarray, pred_scores: np.ndarray, k: int = 3) -> float:
    order_pred = np.argsort(-pred_scores)
    order_true = np.argsort(-true_scores)
    # Normalize relevance to [0, 3] for standard NDCG
    rel = np.clip(true_scores / 33.3, 0.0, 3.0)
    idcg = _dcg_at_k(rel[order_true], k)
    if idcg <= 1e-9:
        return 1.0
    dcg = _dcg_at_k(rel[order_pred], k)
    return dcg / idcg


def generate_matching_dataset(n_groups: int = 600, group_size: int = 10, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    rows: List[Dict[str, Any]] = []

    for g in range(n_groups):
        for _ in range(group_size):
            weight_util = float(rng.uniform(0.15, 1.18))
            volume_util = float(rng.uniform(0.15, 1.18))
            weight_feasible = 1 if weight_util <= 1.0 else 0
            volume_feasible = 1 if volume_util <= 1.0 else 0
            deadhead_km = float(rng.exponential(180.0))
            deadhead_km = min(deadhead_km, 1200.0)
            return_match = int(rng.choice([0, 1], p=[0.65, 0.35]))
            avg_rating = float(np.round(np.clip(rng.normal(4.65, 0.32), 3.2, 5.0), 2))
            ontime_rate = float(np.round(np.clip(rng.normal(0.92, 0.06), 0.70, 1.0), 3))
            price_ratio = float(np.round(np.clip(rng.normal(1.0, 0.14), 0.72, 1.45), 3))
            vehicle_match = int(rng.choice([0, 1], p=[0.25, 0.75]))

            # Ground-truth nonlinear utility score (0..100)
            if not weight_feasible or not volume_feasible:
                base = 12.0 + 5.0 * vehicle_match
            else:
                # Optimal capacity utilization around 0.75-0.90
                cap_fit = 1.0 - 0.5 * (abs(weight_util - 0.80) + abs(volume_util - 0.78))
                cap_score = np.clip(cap_fit, 0.1, 1.0) * 24.0
                dist_score = np.exp(-deadhead_km / 280.0) * 20.0
                ret_score = 15.0 * return_match
                trust_score = ((avg_rating - 3.2) / 1.8) * 14.0 + ((ontime_rate - 0.70) / 0.30) * 12.0
                # Price competitiveness: sweet spot around 0.90..1.02; too cheap (<0.80) suspicious
                if price_ratio < 0.80:
                    price_score = 4.0
                elif price_ratio <= 1.02:
                    price_score = 10.0 - abs(price_ratio - 0.94) * 20.0
                else:
                    price_score = max(0.0, 9.0 - (price_ratio - 1.02) * 28.0)
                veh_score = 8.0 * vehicle_match
                # Nonlinear synergy: return route + high trust
                synergy = 4.5 if (return_match == 1 and ontime_rate >= 0.94 and deadhead_km < 120) else 0.0
                base = cap_score + dist_score + ret_score + trust_score + price_score + veh_score + synergy

            true_score = float(np.clip(base + rng.normal(0.0, 2.2), 0.0, 100.0))
            rows.append(
                {
                    "group_id": g,
                    "weight_util": round(weight_util, 3),
                    "volume_util": round(volume_util, 3),
                    "weight_feasible": weight_feasible,
                    "volume_feasible": volume_feasible,
                    "deadhead_km": round(deadhead_km, 1),
                    "return_match": return_match,
                    "avg_rating": avg_rating,
                    "ontime_rate": ontime_rate,
                    "price_ratio": price_ratio,
                    "vehicle_match": vehicle_match,
                    "true_score": round(true_score, 2),
                }
            )

    return pd.DataFrame(rows)


def _rule_baseline_score(df_group: pd.DataFrame) -> np.ndarray:
    """Simple rule filtering: feasible first, then lower price_ratio + closer deadhead."""
    feasible = (df_group["weight_feasible"].values * df_group["volume_feasible"].values).astype(float)
    score = feasible * 50.0 - df_group["price_ratio"].values * 20.0 - df_group["deadhead_km"].values * 0.02
    return score


def run_experiment() -> Dict[str, Any]:
    t0 = time.perf_counter()
    df = generate_matching_dataset(n_groups=600, group_size=10, seed=42)
    train_df = df[df["group_id"] < 480].copy()
    test_df = df[df["group_id"] >= 480].copy()

    model = lgb.LGBMRegressor(
        n_estimators=260,
        learning_rate=0.05,
        num_leaves=31,
        colsample_bytree=0.9,
        subsample=0.9,
        random_state=42,
        verbose=-1,
    )
    model.fit(train_df[FEATURE_COLS], train_df["true_score"])

    # Evaluate group by group
    rule_top1, rule_top3, rule_ndcg, rule_conv = [], [], [], []
    lgb_top1, lgb_top3, lgb_ndcg, lgb_conv = [], [], [], []
    rule_lat_ms, lgb_lat_ms = [], []

    for _, grp in test_df.groupby("group_id"):
        y_true = grp["true_score"].values
        best_idx = int(np.argmax(y_true))

        # Rule baseline
        ts = time.perf_counter()
        p_rule = _rule_baseline_score(grp)
        rule_lat_ms.append((time.perf_counter() - ts) * 1000.0)
        rule_order = np.argsort(-p_rule)
        rule_top1.append(1.0 if rule_order[0] == best_idx else 0.0)
        rule_top3.append(1.0 if best_idx in rule_order[:3] else 0.0)
        rule_ndcg.append(ndcg_at_k(y_true, p_rule, k=3))
        # Conversion probability proportional to top-1 selected true_score
        rule_conv.append(1.0 / (1.0 + np.exp(-(y_true[rule_order[0]] - 68.0) / 8.0)))

        # LightGBM proposed
        ts = time.perf_counter()
        p_lgb = model.predict(grp[FEATURE_COLS])
        lgb_lat_ms.append((time.perf_counter() - ts) * 1000.0)
        lgb_order = np.argsort(-p_lgb)
        lgb_top1.append(1.0 if lgb_order[0] == best_idx else 0.0)
        lgb_top3.append(1.0 if best_idx in lgb_order[:3] else 0.0)
        lgb_ndcg.append(ndcg_at_k(y_true, p_lgb, k=3))
        lgb_conv.append(1.0 / (1.0 + np.exp(-(y_true[lgb_order[0]] - 68.0) / 8.0)))

    metrics = {
        "task": "Direction 7 - AI Freight-Driver Matching & Ranking",
        "groups": {"train": 480, "test": 120, "candidates_per_group": 10},
        "rule_filtering_baseline": {
            "top1_accuracy_pct": round(float(np.mean(rule_top1) * 100.0), 2),
            "top3_accuracy_pct": round(float(np.mean(rule_top3) * 100.0), 2),
            "ndcg_at_3": round(float(np.mean(rule_ndcg)), 4),
            "avg_latency_ms": round(float(np.mean(rule_lat_ms)), 3),
            "conversion_rate_pct": round(float(np.mean(rule_conv) * 100.0), 2),
        },
        "lightgbm_proposed": {
            "top1_accuracy_pct": round(float(np.mean(lgb_top1) * 100.0), 2),
            "top3_accuracy_pct": round(float(np.mean(lgb_top3) * 100.0), 2),
            "ndcg_at_3": round(float(np.mean(lgb_ndcg)), 4),
            "avg_latency_ms": round(float(np.mean(lgb_lat_ms)), 3),
            "conversion_rate_pct": round(float(np.mean(lgb_conv) * 100.0), 2),
        },
        "elapsed_sec": round(time.perf_counter() - t0, 2),
    }

    artifacts_dir = ROOT / "artifacts"
    artifacts_dir.mkdir(parents=True, exist_ok=True)
    joblib.dump(
        {
            "model": model,
            "feature_cols": FEATURE_COLS,
            "metrics": metrics,
        },
        artifacts_dir / "matching_model.joblib",
    )
    return metrics


if __name__ == "__main__":
    res = run_experiment()
    print(json.dumps(res, ensure_ascii=False, indent=2))
