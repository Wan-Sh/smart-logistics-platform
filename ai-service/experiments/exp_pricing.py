"""
Direction 8 Offline Benchmark & Model Training:
LightGBM Quantile/Regression Pricing vs Linear Mileage Baseline & RandomForest.
Metrics: MAE, MAPE, R2, Interval Coverage.
"""
from __future__ import annotations

import json
import sys
import time
from pathlib import Path
from typing import Any, Dict

import joblib
import lightgbm as lgb
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestRegressor
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_absolute_error, mean_absolute_percentage_error, r2_score
from sklearn.model_selection import train_test_split

ROOT = Path(__file__).resolve().parent.parent
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from geo_graph import CITIES, REGIONS, astar_shortest_path, get_city_region

GOODS_TYPES = ["普货", "日用品", "电子产品", "建材", "农产品", "易碎品", "冷链", "大件设备", "化工品"]
GOODS_MULT = {
    "普货": 1.00,
    "日用品": 1.02,
    "电子产品": 1.18,
    "建材": 1.06,
    "农产品": 1.05,
    "易碎品": 1.24,
    "冷链": 1.42,
    "大件设备": 1.32,
    "化工品": 1.36,
}
REGION_PREMIUM = {
    "华东": 1.08,
    "华南": 1.06,
    "华北": 1.04,
    "华中": 0.98,
    "西南": 1.05,
    "东北": 0.96,
    "西北": 1.12,
}

FEATURE_COLS = [
    "distance_km",
    "weight_kg",
    "volume_m3",
    "goods_idx",
    "urgency",
    "origin_region_idx",
    "dest_region_idx",
    "cross_region",
    "density_kg_m3",
    "ton_km",
]


def generate_pricing_dataset(n_samples: int = 4000, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    city_names = list(CITIES.keys())

    # Precompute pairwise A* distances for fast sampling
    dist_cache: Dict[tuple, float] = {}
    rows = []
    for _ in range(n_samples):
        o = city_names[rng.integers(0, len(city_names))]
        d = city_names[rng.integers(0, len(city_names))]
        while d == o:
            d = city_names[rng.integers(0, len(city_names))]
        key = (o, d)
        if key not in dist_cache:
            _, _, dist_km = astar_shortest_path(o, d)
            dist_cache[key] = dist_km
        dist_km = dist_cache[key]

        goods_idx = int(rng.integers(0, len(GOODS_TYPES)))
        goods = GOODS_TYPES[goods_idx]
        weight_kg = float(np.round(np.exp(rng.uniform(np.log(300), np.log(28000))), 1))
        density = float(rng.uniform(140.0, 520.0))
        volume_m3 = float(np.round(np.clip(weight_kg / density, 1.5, 95.0), 1))
        urgency = int(rng.choice([0, 1, 2], p=[0.65, 0.25, 0.10]))

        o_reg = get_city_region(o)
        d_reg = get_city_region(d)
        o_reg_idx = REGIONS.index(o_reg)
        d_reg_idx = REGIONS.index(d_reg)
        cross_region = 1 if o_reg != d_reg else 0

        # Realistic nonlinear freight pricing formula + market noise
        tons = weight_kg / 1000.0
        eff_tons = max(tons, volume_m3 * 0.30)  # volumetric weight rule
        # Economies of scale on distance and tonnage
        base_fee = 260.0 + 35.0 * np.sqrt(eff_tons)
        per_km_rate = (2.15 + 0.42 * (eff_tons ** 0.72)) * (1.0 - 0.14 * min(dist_km / 2500.0, 1.0))
        raw_price = base_fee + dist_km * per_km_rate
        goods_factor = GOODS_MULT[goods]
        urgency_factor = [1.0, 1.18, 1.38][urgency]
        region_factor = 0.5 * (REGION_PREMIUM[o_reg] + REGION_PREMIUM[d_reg])
        cross_bonus = 1.03 if cross_region else 1.0

        true_mid = raw_price * goods_factor * urgency_factor * region_factor * cross_bonus
        noise = rng.normal(1.0, 0.055)
        price = float(np.round(max(200.0, true_mid * noise), 2))

        rows.append(
            {
                "distance_km": dist_km,
                "weight_kg": weight_kg,
                "volume_m3": volume_m3,
                "goods_idx": goods_idx,
                "urgency": urgency,
                "origin_region_idx": o_reg_idx,
                "dest_region_idx": d_reg_idx,
                "cross_region": cross_region,
                "density_kg_m3": round(weight_kg / max(volume_m3, 0.1), 2),
                "ton_km": round(tons * dist_km, 2),
                "price": price,
            }
        )
    return pd.DataFrame(rows)


def run_experiment() -> Dict[str, Any]:
    t0 = time.perf_counter()
    df = generate_pricing_dataset(n_samples=4000, seed=42)
    X = df[FEATURE_COLS]
    y = df["price"].values

    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

    # 1. Linear Mileage Baseline (distance_km, weight_kg, volume_m3)
    lin = LinearRegression()
    lin.fit(X_train[["distance_km", "weight_kg", "volume_m3"]], y_train)
    pred_lin = np.clip(lin.predict(X_test[["distance_km", "weight_kg", "volume_m3"]]), 100, None)

    # 2. RandomForest Baseline
    rf = RandomForestRegressor(n_estimators=120, max_depth=14, random_state=42, n_jobs=-1)
    rf.fit(X_train, y_train)
    pred_rf = rf.predict(X_test)

    # 3. LightGBM Point + Quantile Models (q15 / q50 / q85)
    lgb_params = dict(
        n_estimators=320,
        learning_rate=0.05,
        num_leaves=31,
        subsample_for_bin=50000,
        colsample_bytree=0.9,
        subsample=0.9,
        random_state=42,
        verbose=-1,
    )
    model_mid = lgb.LGBMRegressor(objective="regression", **lgb_params)
    model_mid.fit(X_train, y_train)
    pred_lgb = model_mid.predict(X_test)

    model_low = lgb.LGBMRegressor(objective="quantile", alpha=0.15, **lgb_params)
    model_low.fit(X_train, y_train)
    pred_low = model_low.predict(X_test)

    model_high = lgb.LGBMRegressor(objective="quantile", alpha=0.85, **lgb_params)
    model_high.fit(X_train, y_train)
    pred_high = model_high.predict(X_test)

    coverage = float(np.mean((y_test >= pred_low) & (y_test <= pred_high)))

    def calc_metrics(y_true: np.ndarray, y_pred: np.ndarray) -> Dict[str, float]:
        return {
            "mae": round(float(mean_absolute_error(y_true, y_pred)), 2),
            "mape_pct": round(float(mean_absolute_percentage_error(y_true, y_pred) * 100.0), 2),
            "r2": round(float(r2_score(y_true, y_pred)), 4),
        }

    metrics = {
        "task": "Direction 8 - AI Freight Price Estimation",
        "samples": {"train": int(len(X_train)), "test": int(len(X_test))},
        "linear_mileage_baseline": calc_metrics(y_test, pred_lin),
        "random_forest_baseline": calc_metrics(y_test, pred_rf),
        "lightgbm_proposed": {
            **calc_metrics(y_test, pred_lgb),
            "quantile_coverage_pct": round(coverage * 100.0, 2),
        },
        "elapsed_sec": round(time.perf_counter() - t0, 2),
    }

    artifacts_dir = ROOT / "artifacts"
    artifacts_dir.mkdir(parents=True, exist_ok=True)
    joblib.dump(
        {
            "model_low": model_low,
            "model_mid": model_mid,
            "model_high": model_high,
            "feature_cols": FEATURE_COLS,
            "goods_types": GOODS_TYPES,
            "regions": REGIONS,
            "metrics": metrics,
        },
        artifacts_dir / "pricing_model.joblib",
    )
    return metrics


if __name__ == "__main__":
    res = run_experiment()
    print(json.dumps(res, ensure_ascii=False, indent=2))
