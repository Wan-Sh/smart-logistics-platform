"""
Direction 13 Offline Benchmark & Model Training:
LightGBM Time-Series Demand Forecasting vs 7-Day Moving Average Baseline.
Metrics: RMSE, MAE, MAPE (%).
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
from sklearn.metrics import mean_absolute_error, mean_absolute_percentage_error, root_mean_squared_error

ROOT = Path(__file__).resolve().parent.parent
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from geo_graph import REGIONS

REGION_BASE_DEMAND = {
    "华东": 145.0,
    "华南": 122.0,
    "华北": 108.0,
    "华中": 88.0,
    "西南": 76.0,
    "东北": 60.0,
    "西北": 48.0,
}

FEATURE_COLS = [
    "region_idx",
    "dow",
    "month",
    "is_weekend",
    "lag_1",
    "lag_3",
    "lag_7",
    "rolling_mean_7",
    "rolling_std_7",
    "rolling_mean_14",
]


def generate_demand_timeseries(n_days: int = 365, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    dates = pd.date_range("2025-01-01", periods=n_days, freq="D")
    records: List[Dict[str, Any]] = []

    for r_idx, reg in enumerate(REGIONS):
        base = REGION_BASE_DEMAND[reg]
        shock = 0.0
        series: List[float] = []
        for t, dt in enumerate(dates):
            dow = dt.dayofweek
            month = dt.month
            # Strong weekly pattern (Mon-Fri high, Sat-Sun lower)
            dow_mult = [1.14, 1.12, 1.08, 1.10, 1.18, 0.80, 0.68][dow]
            # Annual seasonality + Jun/Nov e-commerce peaks
            season_mult = 1.0 + 0.14 * np.sin(2.0 * np.pi * t / 365.0 - 0.6)
            if month in (6, 11):
                season_mult += 0.18
            elif month == 2:
                season_mult -= 0.12
            # Mild growth trend
            trend = 1.0 + 0.08 * (t / n_days)
            shock = 0.55 * shock + rng.normal(0.0, 0.045)
            val = max(12.0, base * dow_mult * season_mult * trend * (1.0 + shock))
            series.append(round(float(val), 1))

        s = pd.Series(series)
        for t, dt in enumerate(dates):
            if t < 14:
                continue
            records.append(
                {
                    "day_idx": t,
                    "date": dt.strftime("%Y-%m-%d"),
                    "region": reg,
                    "region_idx": r_idx,
                    "dow": int(dt.dayofweek),
                    "month": int(dt.month),
                    "is_weekend": 1 if dt.dayofweek >= 5 else 0,
                    "lag_1": float(s.iloc[t - 1]),
                    "lag_3": float(s.iloc[t - 3]),
                    "lag_7": float(s.iloc[t - 7]),
                    "rolling_mean_7": float(s.iloc[t - 7 : t].mean()),
                    "rolling_std_7": float(s.iloc[t - 7 : t].std(ddof=0)),
                    "rolling_mean_14": float(s.iloc[t - 14 : t].mean()),
                    "orders": float(s.iloc[t]),
                }
            )
    return pd.DataFrame(records)


def run_experiment() -> Dict[str, Any]:
    t0 = time.perf_counter()
    df = generate_demand_timeseries(n_days=365, seed=42)

    # Chronological split: train on days < 300, test on days >= 300
    train_df = df[df["day_idx"] < 300].copy()
    test_df = df[df["day_idx"] >= 300].copy()

    X_train, y_train = train_df[FEATURE_COLS], train_df["orders"].values
    X_test, y_test = test_df[FEATURE_COLS], test_df["orders"].values

    # 1. 7-Day Moving Average Baseline
    pred_ma7 = test_df["rolling_mean_7"].values

    # 2. LightGBM Time-Series Feature Model
    model = lgb.LGBMRegressor(
        n_estimators=300,
        learning_rate=0.04,
        num_leaves=31,
        colsample_bytree=0.9,
        subsample=0.9,
        random_state=42,
        verbose=-1,
    )
    model.fit(X_train, y_train)
    pred_lgb = model.predict(X_test)

    def calc(y_true: np.ndarray, y_pred: np.ndarray) -> Dict[str, float]:
        return {
            "rmse": round(float(root_mean_squared_error(y_true, y_pred)), 2),
            "mae": round(float(mean_absolute_error(y_true, y_pred)), 2),
            "mape_pct": round(float(mean_absolute_percentage_error(y_true, y_pred) * 100.0), 2),
        }

    # Save last 14 days history per region for live recursive 7-day forecast
    recent_history: Dict[str, List[float]] = {}
    for reg, grp in df.groupby("region"):
        recent_history[reg] = [round(float(v), 1) for v in grp.sort_values("day_idx")["orders"].tail(14).tolist()]

    metrics = {
        "task": "Direction 13 - Regional Freight Demand Forecasting (7 Regions)",
        "samples": {"train": int(len(train_df)), "test": int(len(test_df))},
        "moving_average_7d_baseline": calc(y_test, pred_ma7),
        "lightgbm_timeseries_proposed": calc(y_test, pred_lgb),
        "elapsed_sec": round(time.perf_counter() - t0, 2),
    }

    artifacts_dir = ROOT / "artifacts"
    artifacts_dir.mkdir(parents=True, exist_ok=True)
    joblib.dump(
        {
            "model": model,
            "feature_cols": FEATURE_COLS,
            "regions": REGIONS,
            "region_base_demand": REGION_BASE_DEMAND,
            "recent_history": recent_history,
            "metrics": metrics,
        },
        artifacts_dir / "demand_model.joblib",
    )
    return metrics


if __name__ == "__main__":
    res = run_experiment()
    print(json.dumps(res, ensure_ascii=False, indent=2))
