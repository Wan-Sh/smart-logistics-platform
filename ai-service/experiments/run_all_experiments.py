"""
Run all 4 offline benchmark experiments, save trained .joblib artifacts in
AI_service/artifacts/, and write AI_service/experiments/results.json + benchmark_report.md.
"""
from __future__ import annotations

import json
from datetime import datetime
from pathlib import Path

from exp_demand import run_experiment as run_demand
from exp_matching import run_experiment as run_matching
from exp_pricing import run_experiment as run_pricing
from exp_route_eta import run_experiment as run_route_eta


def main() -> None:
    exp_dir = Path(__file__).resolve().parent
    results = {
        "generated_at": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "exp_matching": run_matching(),
        "exp_pricing": run_pricing(),
        "exp_route_eta": run_route_eta(),
        "exp_demand": run_demand(),
    }

    out_json = exp_dir / "results.json"
    out_json.write_text(json.dumps(results, ensure_ascii=False, indent=2), encoding="utf-8")

    # Also generate a concise markdown report
    m = results["exp_matching"]
    p = results["exp_pricing"]
    r = results["exp_route_eta"]
    d = results["exp_demand"]

    md = f"""# 智能物流运输平台 AI 引擎离线对比实验报告

生成时间：{results['generated_at']}

## 1. 方向 7：智能车货撮合排序（LightGBM vs 简单规则过滤）
| 模型 | Top-1 准确率 | Top-3 准确率 | NDCG@3 | 平均延迟 (ms) | 模拟成单率 |
|---|---:|---:|---:|---:|---:|
| 规则过滤基线 | {m['rule_filtering_baseline']['top1_accuracy_pct']}% | {m['rule_filtering_baseline']['top3_accuracy_pct']}% | {m['rule_filtering_baseline']['ndcg_at_3']} | {m['rule_filtering_baseline']['avg_latency_ms']} | {m['rule_filtering_baseline']['conversion_rate_pct']}% |
| **LightGBM 撮合模型** | **{m['lightgbm_proposed']['top1_accuracy_pct']}%** | **{m['lightgbm_proposed']['top3_accuracy_pct']}%** | **{m['lightgbm_proposed']['ndcg_at_3']}** | **{m['lightgbm_proposed']['avg_latency_ms']}** | **{m['lightgbm_proposed']['conversion_rate_pct']}%** |

## 2. 方向 8：AI 运价估算（LightGBM 分位数回归 vs 线性里程 / 随机森林）
| 模型 | MAE (元) | MAPE (%) | R² | 区间覆盖率 |
|---|---:|---:|---:|---:|
| 线性里程基线 | {p['linear_mileage_baseline']['mae']} | {p['linear_mileage_baseline']['mape_pct']}% | {p['linear_mileage_baseline']['r2']} | - |
| 随机森林基线 | {p['random_forest_baseline']['mae']} | {p['random_forest_baseline']['mape_pct']}% | {p['random_forest_baseline']['r2']} | - |
| **LightGBM 分位数模型** | **{p['lightgbm_proposed']['mae']}** | **{p['lightgbm_proposed']['mape_pct']}%** | **{p['lightgbm_proposed']['r2']}** | **{p['lightgbm_proposed']['quantile_coverage_pct']}%** |

## 3. 方向 9：A* 干线规划 + GBDT ETA 与延误预警（vs 匀速估算基线）
| 模型 | ETA MAE (小时) | ETA MAPE (%) | R² | 延误预警准确率 | 延误 F1 |
|---|---:|---:|---:|---:|---:|
| 匀速基线 (62km/h) | {r['constant_speed_baseline']['mae_hours']} | {r['constant_speed_baseline']['mape_pct']}% | {r['constant_speed_baseline']['r2']} | {r['constant_speed_baseline']['delay_alert_accuracy_pct']}% | {r['constant_speed_baseline']['delay_f1']} |
| **A* + GBDT 模型** | **{r['astar_gbdt_proposed']['mae_hours']}** | **{r['astar_gbdt_proposed']['mape_pct']}%** | **{r['astar_gbdt_proposed']['r2']}** | **{r['astar_gbdt_proposed']['delay_alert_accuracy_pct']}%** | **{r['astar_gbdt_proposed']['delay_f1']}** |

## 4. 方向 13：七大区域货流预测（LightGBM 时序模型 vs 7日移动平均）
| 模型 | RMSE | MAE | MAPE (%) |
|---|---:|---:|---:|
| 7日移动平均基线 | {d['moving_average_7d_baseline']['rmse']} | {d['moving_average_7d_baseline']['mae']} | {d['moving_average_7d_baseline']['mape_pct']}% |
| **LightGBM 时序模型** | **{d['lightgbm_timeseries_proposed']['rmse']}** | **{d['lightgbm_timeseries_proposed']['mae']}** | **{d['lightgbm_timeseries_proposed']['mape_pct']}%** |
"""
    (exp_dir / "benchmark_report.md").write_text(md, encoding="utf-8")
    print(json.dumps(results, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
