"""
Direction 9 Offline Benchmark & Model Training:
A* Shortest Path + GBDT ETA & Delay Risk vs Constant-Speed Baseline.
Metrics: MAE (hours), MAPE (%), R2, Delay Alert Accuracy (%).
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
from sklearn.metrics import accuracy_score, f1_score, mean_absolute_error, mean_absolute_percentage_error, r2_score
from sklearn.model_selection import train_test_split

ROOT = Path(__file__).resolve().parent.parent
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from geo_graph import CITIES, astar_shortest_path

FEATURE_COLS = [
    "distance_km",
    "num_hops",
    "weight_kg",
    "urgency",
    "depart_hour",
    "weather_level",
    "is_peak_season",
]


def generate_eta_dataset(n_samples: int = 4000, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    city_names = list(CITIES.keys())
    route_cache: Dict[tuple, tuple] = {}
    rows = []

    for _ in range(n_samples):
        o = city_names[rng.integers(0, len(city_names))]
        d = city_names[rng.integers(0, len(city_names))]
        while d == o:
            d = city_names[rng.integers(0, len(city_names))]
        key = (o, d)
        if key not in route_cache:
            path, _, dist_km = astar_shortest_path(o, d)
            route_cache[key] = (dist_km, max(1, len(path) - 1))
        dist_km, num_hops = route_cache[key]

        weight_kg = float(np.round(np.exp(rng.uniform(np.log(500), np.log(28000))), 1))
        urgency = int(rng.choice([0, 1, 2], p=[0.65, 0.25, 0.10]))
        depart_hour = int(rng.integers(0, 24))
        weather_level = int(rng.choice([0, 1, 2], p=[0.72, 0.20, 0.08]))
        is_peak_season = int(rng.choice([0, 1], p=[0.75, 0.25]))

        # Realistic highway freight cruising speed (km/h)
        base_speed = 72.0 - 0.00045 * weight_kg + urgency * 3.5
        if depart_hour in (7, 8, 9, 17, 18, 19):
            base_speed -= 6.5  # rush hour exit/entry congestion
        weather_mult = [1.0, 1.18, 1.42][weather_level]
        peak_mult = 1.12 if is_peak_season else 1.0

        drive_hours = (dist_km / max(base_speed, 38.0)) * weather_mult * peak_mult
        # Mandatory rest stops (every 4.5h -> 0.5h rest; overnight rest for > 9h)
        rest_hours = np.floor(drive_hours / 4.5) * 0.55 + np.floor(drive_hours / 11.0) * 3.5
        # Loading/unloading + hub toll/check overhead
        overhead = 1.2 + 0.35 * num_hops
        true_eta = float(np.round(max(1.5, (drive_hours + rest_hours + overhead) * rng.normal(1.0, 0.045)), 2))

        # Promised SLA (standard expectation without severe weather/peak)
        sla_hours = dist_km / 58.0 + 3.2 - urgency * 1.2
        delay_risk = 1 if true_eta > sla_hours else 0

        rows.append(
            {
                "distance_km": dist_km,
                "num_hops": num_hops,
                "weight_kg": weight_kg,
                "urgency": urgency,
                "depart_hour": depart_hour,
                "weather_level": weather_level,
                "is_peak_season": is_peak_season,
                "eta_hours": true_eta,
                "delay_risk": delay_risk,
            }
        )
    return pd.DataFrame(rows)


def run_experiment() -> Dict[str, Any]:
    t0 = time.perf_counter()
    df = generate_eta_dataset(n_samples=4000, seed=42)
    X = df[FEATURE_COLS]
    y_eta = df["eta_hours"].values
    y_delay = df["delay_risk"].values

    X_train, X_test, y_eta_tr, y_eta_te, y_del_tr, y_del_te = train_test_split(
        X, y_eta, y_delay, test_size=0.2, random_state=42
    )

    # 1. Constant-Speed Baseline (62 km/h + 1.5h fixed)
    pred_const_eta = X_test["distance_km"].values / 62.0 + 1.5
    sla_test = X_test["distance_km"].values / 58.0 + 3.2 - X_test["urgency"].values * 1.2
    pred_const_delay = (pred_const_eta > sla_test).astype(int)

    # 2. A* + GBDT ETA & Delay Risk Models
    eta_model = lgb.LGBMRegressor(
        n_estimators=300,
        learning_rate=0.05,
        num_leaves=31,
        random_state=42,
        verbose=-1,
    )
    eta_model.fit(X_train, y_eta_tr)
    pred_gbdt_eta = eta_model.predict(X_test)

    delay_model = lgb.LGBMClassifier(
        n_estimators=220,
        learning_rate=0.05,
        num_leaves=31,
        random_state=42,
        verbose=-1,
    )
    delay_model.fit(X_train, y_del_tr)
    pred_gbdt_delay = delay_model.predict(X_test)

    metrics = {
        "task": "Direction 9 - A* Route Planning + GBDT ETA & Delay Risk",
        "samples": {"train": int(len(X_train)), "test": int(len(X_test))},
        "constant_speed_baseline": {
            "mae_hours": round(float(mean_absolute_error(y_eta_te, pred_const_eta)), 2),
            "mape_pct": round(float(mean_absolute_percentage_error(y_eta_te, pred_const_eta) * 100.0), 2),
            "r2": round(float(r2_score(y_eta_te, pred_const_eta)), 4),
            "delay_alert_accuracy_pct": round(float(accuracy_score(y_del_te, pred_const_delay) * 100.0), 2),
            "delay_f1": round(float(f1_score(y_del_te, pred_const_delay, zero_division=0)), 4),
        },
        "astar_gbdt_proposed": {
            "mae_hours": round(float(mean_absolute_error(y_eta_te, pred_gbdt_eta)), 2),
            "mape_pct": round(float(mean_absolute_percentage_error(y_eta_te, pred_gbdt_eta) * 100.0), 2),
            "r2": round(float(r2_score(y_eta_te, pred_gbdt_eta)), 4),
            "delay_alert_accuracy_pct": round(float(accuracy_score(y_del_te, pred_gbdt_delay) * 100.0), 2),
            "delay_f1": round(float(f1_score(y_del_te, pred_gbdt_delay, zero_division=0)), 4),
        },
        "elapsed_sec": round(time.perf_counter() - t0, 2),
    }

    artifacts_dir = ROOT / "artifacts"
    artifacts_dir.mkdir(parents=True, exist_ok=True)
    joblib.dump(
        {
            "eta_model": eta_model,
            "delay_model": delay_model,
            "feature_cols": FEATURE_COLS,
            "metrics": metrics,
        },
        artifacts_dir / "eta_model.joblib",
    )
    return metrics


if __name__ == "__main__":
    res = run_experiment()
    print(json.dumps(res, ensure_ascii=False, indent=2))
