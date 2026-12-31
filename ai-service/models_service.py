"""
Core AI inference service for Smart Logistics Platform:
- Direction 7: LightGBM Freight-Driver Matching & Ranking
- Direction 8: LightGBM Quantile/Regression Freight Price Estimation
- Direction 9: 34-City A* Shortest Path + GBDT ETA & Delay Risk
- Direction 12a: TF-IDF RAG + DeepSeek OpenAI-Compatible Intelligent Customer Service
- Direction 12b: DeepSeek OpenAI-Compatible Fine-Grained Review Sentiment & Callback Risk
- Direction 13: LightGBM 7-Region Demand Forecast + DeepSeek Dispatch Advice
"""
from __future__ import annotations

import json
from datetime import datetime, timedelta
from pathlib import Path
from typing import Any, Dict, List, Optional

import joblib
import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

from geo_graph import (
    CITIES,
    REGIONS,
    astar_shortest_path,
    direct_highway_km,
    get_city_region,
    normalize_city,
)
from llm_client import call_llm, extract_json_object, get_llm_config

ROOT = Path(__file__).resolve().parent
ARTIFACTS_DIR = ROOT / "artifacts"
KB_PATH = ROOT / "rag_kb.json"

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

HANDOFF_KEYWORDS = [
    "转人工", "人工客服", "找人工", "真人客服", "投诉", "仲裁", "人工处理", "理赔", "人工坐席", "客服电话"
]
LOGISTICS_DOMAIN_HINTS = [
    "货", "运", "车", "单", "司", "发", "送", "价", "费", "钱", "托", "结", "评", "路线", "时效",
    "延误", "异常", "保险", "发票", "冷链", "易碎", "大件", "平台", "账号", "注册", "登录", "密码",
    "余额", "提现", "预测", "推荐", "撮合", "抢单", "承运", "回访", "客服", "智能物流运输平台", "到达", "装卸",
    "你是谁", "什么模型", "人工智能", "助手", "你好", "您好", "能做什么", "帮我",
]


def _normalize_goods_type(raw: Optional[str]) -> str:
    if not raw:
        return "普货"
    s = str(raw).strip()
    if s in GOODS_TYPES:
        return s
    mapping = [
        (["冷", "鲜", "冻", "蔬", "果"], "冷链"),
        (["易碎", "玻璃", "瓷", "精密", "仪器"], "易碎品"),
        (["电子", "数码", "芯片", "电脑", "手机", "家电"], "电子产品"),
        (["建材", "钢", "水泥", "木材", "五金"], "建材"),
        (["农", "粮", "食品", "饮料"], "农产品"),
        (["大件", "机械", "设备", "重型"], "大件设备"),
        (["化", "危", "油", "气"], "化工品"),
        (["日用", "百货", "服装", "纺织", "快递", "电商"], "日用品"),
    ]
    for keys, target in mapping:
        if any(k in s for k in keys):
            return target
    return "普货"


def _vehicle_matches_goods(vehicle_type: str, goods_type: str) -> int:
    vt = (vehicle_type or "").lower()
    gt = _normalize_goods_type(goods_type)
    if gt == "冷链":
        return 1 if any(k in vt for k in ["冷", "寒", "cold", "reefer", "2"]) else 0
    if gt == "大件设备":
        return 1 if any(k in vt for k in ["平板", "大板", "高栏", "重", "13", "17", "3", "4"]) else 0
    if gt in ("易碎品", "电子产品"):
        return 1 if any(k in vt for k in ["厢", "箱", "封闭", "van", "box", "1"]) else 0
    return 1


class AiModelService:
    def __init__(self) -> None:
        self.pricing_bundle: Optional[Dict[str, Any]] = None
        self.matching_bundle: Optional[Dict[str, Any]] = None
        self.eta_bundle: Optional[Dict[str, Any]] = None
        self.demand_bundle: Optional[Dict[str, Any]] = None
        self.kb_items: List[Dict[str, Any]] = []
        self.kb_vectorizer: Optional[TfidfVectorizer] = None
        self.kb_matrix = None
        self.load_all()

    def load_all(self) -> None:
        self.pricing_bundle = self._load_artifact("pricing_model.joblib")
        self.matching_bundle = self._load_artifact("matching_model.joblib")
        self.eta_bundle = self._load_artifact("eta_model.joblib")
        self.demand_bundle = self._load_artifact("demand_model.joblib")
        self._load_kb()

    def _load_artifact(self, filename: str) -> Optional[Dict[str, Any]]:
        path = ARTIFACTS_DIR / filename
        if path.exists():
            return joblib.load(path)
        return None

    def _load_kb(self) -> None:
        if not KB_PATH.exists():
            self.kb_items = []
            return
        self.kb_items = json.loads(KB_PATH.read_text(encoding="utf-8"))
        docs = [
            f"{item.get('category', '')} {item.get('title', '')} "
            f"{' '.join(item.get('keywords', []))} {item.get('content', '')}"
            for item in self.kb_items
        ]
        # Character n-grams work cleanly for Chinese without requiring jieba
        self.kb_vectorizer = TfidfVectorizer(analyzer="char_wb", ngram_range=(1, 3), min_df=1)
        self.kb_matrix = self.kb_vectorizer.fit_transform(docs)

    def health_info(self) -> Dict[str, Any]:
        api_key, base_url, model = get_llm_config()
        return {
            "status": "ok",
            "service": "lms-ai-engine",
            "models_loaded": {
                "pricing": self.pricing_bundle is not None,
                "matching": self.matching_bundle is not None,
                "eta": self.eta_bundle is not None,
                "demand": self.demand_bundle is not None,
                "rag_kb_count": len(self.kb_items),
            },
            "llm_configured": bool(api_key),
            "mimo_base_url": base_url,
            "llm_model": model,
            "cities_count": len(CITIES),
        }

    # ------------------------------------------------------------------
    # Direction 8: AI Freight Price Estimation
    # ------------------------------------------------------------------
    def estimate_price(
        self,
        origin_city: str,
        dest_city: str,
        weight_kg: float,
        volume_m3: float,
        goods_type: str = "普货",
        urgency: int = 0,
        quoted_price: Optional[float] = None,
    ) -> Dict[str, Any]:
        origin = normalize_city(origin_city, "北京")
        dest = normalize_city(dest_city, "上海")
        _, _, distance_km = astar_shortest_path(origin, dest)

        weight_kg = max(50.0, float(weight_kg or 1000.0))
        volume_m3 = max(0.5, float(volume_m3 or max(2.0, weight_kg / 350.0)))
        goods_norm = _normalize_goods_type(goods_type)
        goods_idx = GOODS_TYPES.index(goods_norm)
        urgency_val = int(np.clip(int(urgency or 0), 0, 2))
        o_reg = get_city_region(origin)
        d_reg = get_city_region(dest)
        o_reg_idx = REGIONS.index(o_reg)
        d_reg_idx = REGIONS.index(d_reg)
        cross_region = 1 if o_reg != d_reg else 0
        density = round(weight_kg / max(volume_m3, 0.1), 2)
        ton_km = round((weight_kg / 1000.0) * distance_km, 2)

        if self.pricing_bundle is not None:
            feat_cols = self.pricing_bundle["feature_cols"]
            row = pd.DataFrame(
                [
                    {
                        "distance_km": distance_km,
                        "weight_kg": weight_kg,
                        "volume_m3": volume_m3,
                        "goods_idx": goods_idx,
                        "urgency": urgency_val,
                        "origin_region_idx": o_reg_idx,
                        "dest_region_idx": d_reg_idx,
                        "cross_region": cross_region,
                        "density_kg_m3": density,
                        "ton_km": ton_km,
                    }
                ]
            )[feat_cols]
            p_low = float(self.pricing_bundle["model_low"].predict(row)[0])
            p_mid = float(self.pricing_bundle["model_mid"].predict(row)[0])
            p_high = float(self.pricing_bundle["model_high"].predict(row)[0])
            # Ensure monotonicity
            p_mid = max(200.0, p_mid)
            p_low = max(150.0, min(p_low, p_mid * 0.94))
            p_high = max(p_high, p_mid * 1.06)
        else:
            eff_tons = max(weight_kg / 1000.0, volume_m3 * 0.3)
            p_mid = (260.0 + distance_km * (2.2 + 0.45 * eff_tons)) * GOODS_MULT[goods_norm] * [1.0, 1.18, 1.38][urgency_val]
            p_low, p_high = p_mid * 0.88, p_mid * 1.14

        p_low = round(p_low, 2)
        p_mid = round(p_mid, 2)
        p_high = round(p_high, 2)

        deviation_pct = 0.0
        warning_level = "normal"
        warning_msg = f"参考运价区间 ¥{p_low:.0f} ~ ¥{p_high:.0f}（中位价 ¥{p_mid:.0f}），报价合理。"

        if quoted_price is not None and float(quoted_price) > 0:
            qp = float(quoted_price)
            deviation_pct = round((qp - p_mid) / max(p_mid, 1.0) * 100.0, 2)
            if qp < p_low * 0.90 or deviation_pct < -15.0:
                warning_level = "low"
                warning_msg = (
                    f"报价偏低预警：当前报价 ¥{qp:.0f} 低于AI参考中位价 {abs(deviation_pct):.1f}%，"
                    f"可能导致无人接单或发车延误，建议调整至 ¥{p_low:.0f} 以上。"
                )
            elif qp > p_high * 1.10 or deviation_pct > 25.0:
                warning_level = "high"
                warning_msg = (
                    f"报价偏高预警：当前报价 ¥{qp:.0f} 高于AI参考中位价 {deviation_pct:.1f}%，"
                    f"建议核对货重体积，参考合理区间 ¥{p_low:.0f} ~ ¥{p_high:.0f}。"
                )
            else:
                warning_level = "normal"
                warning_msg = (
                    f"报价合理：当前报价 ¥{qp:.0f} 处于AI参考区间 ¥{p_low:.0f} ~ ¥{p_high:.0f} 内"
                    f"（偏离 {deviation_pct:+.1f}%）。"
                )

        urg_label = ["普通时效", "加急运输(+18%)", "特急专车(+38%)"][urgency_val]
        factors = [
            f"A*干线里程：{origin} → {dest}，约 {distance_km:.1f} km",
            f"货重/容积：{weight_kg/1000.0:.2f} 吨 / {volume_m3:.1f} m³",
            f"货物类型：{goods_norm}（运价系数 {GOODS_MULT[goods_norm]:.2f}x）",
            f"时效等级：{urg_label} | 通道：{o_reg} → {d_reg}",
        ]

        return {
            "origin_city": origin,
            "dest_city": dest,
            "distance_km": distance_km,
            "price_low": p_low,
            "price_mid": p_mid,
            "price_high": p_high,
            "deviation_pct": deviation_pct,
            "warning_level": warning_level,
            "warning_msg": warning_msg,
            "factors": factors,
        }

    # ------------------------------------------------------------------
    # Direction 7: AI Freight-Driver Matching & Ranking
    # ------------------------------------------------------------------
    def match_items(
        self,
        mode: str,
        order: Optional[Dict[str, Any]] = None,
        driver: Optional[Dict[str, Any]] = None,
        candidates: Optional[List[Dict[str, Any]]] = None,
    ) -> Dict[str, Any]:
        candidates = candidates or []
        if not candidates:
            return {"mode": mode, "items": []}

        mode_norm = (mode or "drivers_for_order").strip().lower()
        feature_rows: List[Dict[str, Any]] = []
        meta_list: List[Dict[str, Any]] = []

        for cand in candidates:
            if mode_norm == "orders_for_driver":
                drv = driver or {}
                ord_item = cand
            else:
                drv = cand
                ord_item = order or {}

            o_city = normalize_city(ord_item.get("origin_city") or ord_item.get("origin"), "北京")
            d_city = normalize_city(ord_item.get("dest_city") or ord_item.get("dest"), "上海")
            o_weight = max(100.0, float(ord_item.get("weight_kg") or ord_item.get("weight") or 3000.0))
            o_vol = max(1.0, float(ord_item.get("volume_m3") or ord_item.get("volume") or 12.0))
            o_goods = str(ord_item.get("goods_type") or "普货")
            ref_price = float(
                ord_item.get("ref_price")
                or ord_item.get("price_mid")
                or ord_item.get("freight")
                or ord_item.get("amount")
                or 3000.0
            )

            max_w = max(500.0, float(drv.get("max_weight_kg") or drv.get("max_weight") or 10000.0))
            max_v = max(2.0, float(drv.get("max_volume_m3") or drv.get("max_volume") or 40.0))
            d_cur_city = normalize_city(drv.get("current_city"), o_city)
            d_ret_reg = str(drv.get("return_region") or get_city_region(d_cur_city))
            avg_rating = float(np.clip(float(drv.get("avg_rating") or 4.8), 3.0, 5.0))
            ontime_rate = float(np.clip(float(drv.get("ontime_rate") or 0.95), 0.5, 1.0))
            veh_type = str(drv.get("type_code") or drv.get("vehicle_type") or drv.get("car_type") or "厢式货车")
            bid_price = float(cand.get("bid_price") or cand.get("quote_price") or ref_price)

            weight_util = round(o_weight / max_w, 3)
            volume_util = round(o_vol / max_v, 3)
            weight_feasible = 1 if weight_util <= 1.0 else 0
            volume_feasible = 1 if volume_util <= 1.0 else 0
            deadhead_km = 0.0 if d_cur_city == o_city else direct_highway_km(d_cur_city, o_city)
            dest_reg = get_city_region(d_city)
            return_match = 1 if (d_ret_reg == dest_reg or d_ret_reg in dest_reg) else 0
            price_ratio = round(bid_price / max(ref_price, 1.0), 3)
            vehicle_match = _vehicle_matches_goods(veh_type, o_goods)

            feature_rows.append(
                {
                    "weight_util": weight_util,
                    "volume_util": volume_util,
                    "weight_feasible": weight_feasible,
                    "volume_feasible": volume_feasible,
                    "deadhead_km": deadhead_km,
                    "return_match": return_match,
                    "avg_rating": avg_rating,
                    "ontime_rate": ontime_rate,
                    "price_ratio": price_ratio,
                    "vehicle_match": vehicle_match,
                }
            )
            meta_list.append(
                {
                    "cand": cand,
                    "weight_util": weight_util,
                    "volume_util": volume_util,
                    "weight_feasible": weight_feasible,
                    "volume_feasible": volume_feasible,
                    "deadhead_km": deadhead_km,
                    "return_match": return_match,
                    "avg_rating": avg_rating,
                    "ontime_rate": ontime_rate,
                    "price_ratio": price_ratio,
                    "vehicle_match": vehicle_match,
                }
            )

        if self.matching_bundle is not None:
            feat_cols = self.matching_bundle["feature_cols"]
            df_feat = pd.DataFrame(feature_rows)[feat_cols]
            scores = self.matching_bundle["model"].predict(df_feat)
        else:
            scores = [
                75.0
                + (10.0 if r["return_match"] else 0.0)
                - (40.0 if not (r["weight_feasible"] and r["volume_feasible"]) else 0.0)
                - min(20.0, r["deadhead_km"] * 0.03)
                for r in feature_rows
            ]

        results: List[Dict[str, Any]] = []
        for idx, meta in enumerate(meta_list):
            score = round(float(np.clip(scores[idx], 5.0, 99.5)), 1)
            reasons: List[str] = []

            if not meta["weight_feasible"] or not meta["volume_feasible"]:
                reasons.append("载重/容积接近上限")
            elif 0.45 <= meta["weight_util"] <= 0.95 and 0.40 <= meta["volume_util"] <= 0.95:
                reasons.append("载重容积贴合")
            else:
                reasons.append("运力空间充裕")

            if meta["return_match"] == 1:
                reasons.append("顺路返程车")
            if meta["deadhead_km"] <= 80.0:
                reasons.append("距发车地较近")
            if meta["ontime_rate"] >= 0.94:
                reasons.append("历史准时率高")
            elif meta["avg_rating"] >= 4.75:
                reasons.append("历史口碑优秀")
            if 0.86 <= meta["price_ratio"] <= 1.05:
                reasons.append("报价合理")
            if meta["vehicle_match"] == 1 and len(reasons) < 3:
                reasons.append("车型适配度高")

            # Guarantee 2..4 concise Chinese reasons
            if len(reasons) < 2:
                reasons.append("综合履约稳定")
            reasons = reasons[:4]

            item_out = dict(meta["cand"])
            item_out["score"] = score
            item_out["ai_score"] = score
            item_out["reasons"] = reasons
            item_out["ai_reasons"] = reasons
            item_out["deadhead_km"] = meta["deadhead_km"]
            item_out["return_match"] = bool(meta["return_match"])
            results.append(item_out)

        results.sort(key=lambda x: x["score"], reverse=True)
        return {"mode": mode_norm, "items": results}

    # ------------------------------------------------------------------
    # Direction 9: 34-City A* Shortest Path + GBDT ETA & Delay Risk
    # ------------------------------------------------------------------
    def predict_route_eta(
        self,
        origin_city: str,
        dest_city: str,
        weight_kg: float = 5000.0,
        urgency: int = 0,
        depart_hour: Optional[int] = None,
        weather_level: int = 0,
        is_peak_season: int = 0,
    ) -> Dict[str, Any]:
        origin = normalize_city(origin_city, "北京")
        dest = normalize_city(dest_city, "上海")
        path, coords, distance_km = astar_shortest_path(origin, dest)
        num_hops = max(1, len(path) - 1)

        hour = int(depart_hour) if depart_hour is not None else datetime.now().hour
        hour = int(np.clip(hour, 0, 23))
        weight_val = max(100.0, float(weight_kg or 5000.0))
        urg_val = int(np.clip(int(urgency or 0), 0, 2))
        weather_val = int(np.clip(int(weather_level or 0), 0, 2))
        peak_val = 1 if int(is_peak_season or 0) else 0

        if self.eta_bundle is not None:
            feat_cols = self.eta_bundle["feature_cols"]
            row = pd.DataFrame(
                [
                    {
                        "distance_km": distance_km,
                        "num_hops": num_hops,
                        "weight_kg": weight_val,
                        "urgency": urg_val,
                        "depart_hour": hour,
                        "weather_level": weather_val,
                        "is_peak_season": peak_val,
                    }
                ]
            )[feat_cols]
            eta_hours = round(max(1.2, float(self.eta_bundle["eta_model"].predict(row)[0])), 1)
            delay_risk = int(self.eta_bundle["delay_model"].predict(row)[0])
        else:
            eta_hours = round(max(1.5, distance_km / 60.0 + 1.5), 1)
            delay_risk = 1 if (weather_val >= 1 or peak_val == 1) else 0

        if delay_risk == 1:
            reasons = []
            if weather_val >= 1:
                reasons.append("沿途雨雪/恶劣天气影响车速")
            if peak_val == 1:
                reasons.append("干线高峰期车流密集")
            if hour in (7, 8, 9, 17, 18, 19):
                reasons.append("发车处于早晚高峰拥堵时段")
            if urg_val >= 1:
                reasons.append("加急单承诺时效紧凑")
            if not reasons:
                reasons.append("长途干线跨省休整耗时较长")
            delay_msg = f"存在延误风险（预计耗时 {eta_hours:.1f} 小时）：{'，'.join(reasons)}，建议提前发车并关注路况。"
        else:
            delay_msg = f"路况良好，预计 {eta_hours:.1f} 小时准时到达（途经 {len(path)} 个枢纽节点）。"

        return {
            "origin_city": origin,
            "dest_city": dest,
            "path": path,
            "coords": coords,
            "distance_km": distance_km,
            "eta_hours": eta_hours,
            "delay_risk": delay_risk,
            "delay_msg": delay_msg,
        }

    # ------------------------------------------------------------------
    # Direction 12a: RAG + DeepSeek OpenAI-Compatible Intelligent Customer Service
    # ------------------------------------------------------------------
    def _retrieve_kb(self, query: str, top_k: int = 3) -> List[Dict[str, Any]]:
        if not self.kb_items or self.kb_vectorizer is None or self.kb_matrix is None:
            return []
        q_vec = self.kb_vectorizer.transform([query])
        sims = cosine_similarity(q_vec, self.kb_matrix).flatten()
        top_idx = np.argsort(-sims)[:top_k]
        hits = []
        for i in top_idx:
            score = float(sims[i])
            if score > 0.03:
                item = self.kb_items[int(i)]
                hits.append(
                    {
                        "id": item["id"],
                        "title": item["title"],
                        "category": item["category"],
                        "content": item["content"],
                        "score": round(score, 3),
                    }
                )
        return hits

    def rag_chat(
        self,
        message: str,
        role: str = "user",
        history: Optional[List[Dict[str, str]]] = None,
        force_handoff: bool = False,
    ) -> Dict[str, Any]:
        query = (message or "").strip()
        if not query:
            return {
                "reply": "您好！我是智能物流运输平台AI智能客服，请问有什么物流发单、运价估算、运费托管或承运问题可以帮您？",
                "handoff_human": False,
                "citations": [],
                "source": "greeting",
                "model": "ai-assistant",
            }

        # 1. Explicit human handoff trigger
        if force_handoff or any(k in query for k in HANDOFF_KEYWORDS):
            return {
                "reply": (
                    "已为您登记人工客服转接请求！涉及运费仲裁、货损理赔、大额开票或投诉建议等业务，"
                    "人工坐席（工作时间 08:00-22:00）将在5分钟内联系您处理。您也可以先留下订单编号以便快速核查。"
                ),
                "handoff_human": True,
                "citations": [{"id": "KB031", "title": "人工客服工作时间与转接方式", "category": "客服支持", "score": 1.0}],
                "source": "handoff_rule",
                "model": "ai-assistant",
            }

        # 2. Retrieve top-3 KB snippets
        hits = self._retrieve_kb(query, top_k=3)
        max_sim = hits[0]["score"] if hits else 0.0
        has_domain_hint = any(h in query for h in LOGISTICS_DOMAIN_HINTS)

        # 3. Boundary rule: out-of-scope query
        if max_sim < 0.08 and not has_domain_hint:
            return {
                "reply": (
                    "抱歉，我是「智能物流运输平台」物流撮合平台专属AI客服，仅解答货源发布、AI运价、车货撮合、"
                    "路线ETA、运费托管、异常处理与平台规则相关问题。您的问题超出物流服务范围，"
                    "如需其他帮助请点击「转人工客服」。"
                ),
                "handoff_human": True,
                "citations": [],
                "source": "boundary_guard",
                "model": "ai-assistant",
            }

        kb_context = "\n".join(
            f"[{h['id']} - {h['title']}] {h['content']}" for h in hits
        ) or "暂无直接匹配条款，请基于常规公路物流撮合平台规范保守作答。"

        system_prompt = (
            "你是「智能物流运输平台 AI 智能客服」，是智能物流运输平台物流运输撮合平台的专属人工智能客服助手。\n"
            "严格遵守以下规则：\n"
            "1. 当用户询问“你是谁”“你是什么模型”等身份问题时，只介绍自己是「智能物流运输平台 AI 智能客服」（平台内置的人工智能客服助手），"
            "绝对不要提及任何底层模型名称、厂商或版本号（严禁出现 DeepSeek、小米、mimo-v2.6-flash 等字样）；\n"
            "2. 仅回答与本物流运输撮合平台、公路货运、运价、托管、路线ETA、异常处理、评价、账号规则相关的问题；\n"
            "3. 优先依据下方提供的【平台知识库】内容准确回答，回答简洁清晰（控制在180字以内），不要编造平台未提供的政策；\n"
            "4. 若涉及财务纠纷、货损赔偿、无法确认的个案或超出物流范围的问题，礼貌建议用户点击「转人工客服」。\n\n"
            f"【平台知识库】\n{kb_context}"
        )

        messages: List[Dict[str, str]] = [{"role": "system", "content": system_prompt}]
        for turn in (history or [])[-4:]:
            r = turn.get("role", "user")
            c = (turn.get("content") or "").strip()
            if r in ("user", "assistant") and c:
                messages.append({"role": r, "content": c})
        messages.append({"role": "user", "content": f"[用户角色:{role}] {query}"})

        content, used_llm, _model_name, _ = call_llm(messages, temperature=0.3, max_tokens=900)
        citations = [
            {"id": h["id"], "title": h["title"], "category": h["category"], "score": h["score"]}
            for h in hits
        ]

        if used_llm and content:
            handoff = any(k in content for k in ["转人工客服", "人工坐席", "联系人工"]) and max_sim < 0.12
            return {
                "reply": content,
                "handoff_human": handoff,
                "citations": citations,
                "source": "ai_rag",
                "model": "ai-assistant",
            }

        # Graceful local KB fallback if LLM API is unreachable
        if hits:
            reply = f"根据平台规则【{hits[0]['title']}】：{hits[0]['content']}"
        else:
            reply = "当前智能客服正忙，建议您查看平台操作指引或点击「转人工客服」由人工坐席协助处理。"
        return {
            "reply": reply,
            "handoff_human": not bool(hits),
            "citations": citations,
            "source": "local_kb_fallback",
            "model": "ai-assistant",
        }

    # ------------------------------------------------------------------
    # Direction 12b: DeepSeek OpenAI-Compatible Review Sentiment & Fine-Grained Tags
    # ------------------------------------------------------------------
    def analyze_sentiment(self, content: str, rating: Optional[int] = None) -> Dict[str, Any]:
        text = (content or "").strip()
        rating_val = int(rating) if rating is not None else None

        prompt = (
            "你是中国公路物流平台的评价质检分析专家。请分析以下物流订单评价，并严格只输出一个JSON对象，字段如下：\n"
            '- "sentiment": "positive" | "neutral" | "negative"\n'
            '- "sentiment_score": 0到1之间的小数（1表示非常满意，0表示非常不满）\n'
            '- "tags": 1到4个细粒度中文物流标签（从以下挑选或补充：装卸及时性、货物完好度、沟通态度、时效延误、服务专业度、运费合理性、车辆整洁度、安全驾驶）\n'
            '- "need_callback": true或false（负面评价、低星、提及货损/严重延误/态度恶劣/乱收费时必须为true）\n'
            '- "summary": 一句话中文摘要（不超过40字）\n\n'
            f"评分：{rating_val if rating_val is not None else '未提供'}星\n"
            f"评价内容：{text or '（用户未填写文字评价）'}"
        )

        raw, used_llm, model_name, _ = call_llm(
            [
                {"role": "system", "content": "只输出合法JSON，不要输出任何额外解释文字。"},
                {"role": "user", "content": prompt},
            ],
            temperature=0.1,
            max_tokens=700,
        )

        if used_llm and raw:
            parsed = extract_json_object(raw)
            if parsed and parsed.get("sentiment") in ("positive", "neutral", "negative"):
                sent = parsed["sentiment"]
                score = round(float(np.clip(float(parsed.get("sentiment_score", 0.5)), 0.0, 1.0)), 3)
                tags = parsed.get("tags") or ["服务体验"]
                if not isinstance(tags, list):
                    tags = [str(tags)]
                tags = [str(t).strip() for t in tags if str(t).strip()][:4]
                need_cb = bool(parsed.get("need_callback", sent == "negative"))
                if rating_val is not None and rating_val <= 2:
                    need_cb = True
                    if sent == "positive":
                        sent = "negative"
                        score = min(score, 0.25)
                summary = str(parsed.get("summary") or f"评价情感倾向为{sent}").strip()
                return {
                    "sentiment": sent,
                    "sentiment_score": score,
                    "tags": tags,
                    "need_callback": need_cb,
                    "summary": summary,
                    "source": "ai",
                    "model": "ai-engine",
                }

        # Graceful local Chinese lexicon fallback
        return self._fallback_sentiment(text, rating_val, "ai-engine")

    def _fallback_sentiment(self, text: str, rating: Optional[int], model_name: str) -> Dict[str, Any]:
        neg_words = ["慢", "晚", "延误", "破损", "坏", "差", "态度差", "乱收费", "联系不上", "投诉", "不满", "漏", "摔", "脏"]
        pos_words = ["快", "准时", "完好", "好", "满意", "热情", "专业", "靠谱", "推荐", "整洁", "负责", "顺畅"]

        neg_hits = sum(1 for w in neg_words if w in text)
        pos_hits = sum(1 for w in pos_words if w in text)

        tags: List[str] = []
        if any(w in text for w in ["延误", "晚", "慢", "超时", "准时", "快"]):
            tags.append("时效延误" if neg_hits > pos_hits else "装卸及时性")
        if any(w in text for w in ["破损", "坏", "完好", "摔", "湿"]):
            tags.append("货物完好度")
        if any(w in text for w in ["态度", "沟通", "联系", "热情", "服务"]):
            tags.append("沟通态度")
        if any(w in text for w in ["费", "价", "钱"]):
            tags.append("运费合理性")
        if not tags:
            tags.append("服务专业度")

        if (rating is not None and rating <= 2) or neg_hits > pos_hits:
            sentiment = "negative"
            score = round(max(0.08, 0.35 - 0.08 * neg_hits), 3)
            need_cb = True
            summary = f"检测到负面物流反馈（涉及{'/'.join(tags)}），建议人工回访跟进。"
        elif (rating is not None and rating >= 4) or pos_hits > neg_hits:
            sentiment = "positive"
            score = round(min(0.96, 0.72 + 0.06 * pos_hits), 3)
            need_cb = False
            summary = f"用户对本次运输体验整体满意（亮点：{'/'.join(tags)}）。"
        else:
            sentiment = "neutral"
            score = 0.52
            need_cb = False
            summary = "评价整体中性，无明显异常投诉风险。"

        return {
            "sentiment": sentiment,
            "sentiment_score": score,
            "tags": tags[:4],
            "need_callback": need_cb,
            "summary": summary,
            "source": "local_lexicon_fallback",
            "model": model_name,
        }

    # ------------------------------------------------------------------
    # Direction 13: 7-Region Freight Demand Forecast + DeepSeek Advice
    # ------------------------------------------------------------------
    def forecast_demand(
        self,
        region_history: Optional[Dict[str, List[float]]] = None,
        region_cars: Optional[Dict[str, int]] = None,
        live_routes: Optional[List[Dict[str, Any]]] = None,
        days: int = 7,
        with_llm_advice: bool = True,
    ) -> Dict[str, Any]:
        days = int(np.clip(int(days or 7), 1, 14))
        today = datetime.now().date()
        region_history = region_history or {}
        region_cars = region_cars or {}

        default_hist = (self.demand_bundle or {}).get("recent_history", {})
        base_map = (self.demand_bundle or {}).get(
            "region_base_demand",
            {"华东": 145.0, "华南": 122.0, "华北": 108.0, "华中": 88.0, "西南": 76.0, "东北": 60.0, "西北": 48.0},
        )
        # Default regional truck supply estimate if DB passes sparse counts
        default_cars = {"华东": 118, "华南": 105, "华北": 96, "华中": 85, "西南": 66, "东北": 62, "西北": 46}

        regions_out: List[Dict[str, Any]] = []
        for r_idx, reg in enumerate(REGIONS):
            hist = list(region_history.get(reg) or default_hist.get(reg) or [base_map[reg]] * 14)
            if len(hist) < 14:
                pad_val = float(np.mean(hist)) if hist else base_map[reg]
                hist = [pad_val] * (14 - len(hist)) + hist
            series = [float(x) for x in hist[-14:]]

            daily_list: List[Dict[str, Any]] = []
            for d_offset in range(1, days + 1):
                target_dt = today + timedelta(days=d_offset)
                if self.demand_bundle is not None:
                    feat_cols = self.demand_bundle["feature_cols"]
                    row = pd.DataFrame(
                        [
                            {
                                "region_idx": r_idx,
                                "dow": int(target_dt.weekday()),
                                "month": int(target_dt.month),
                                "is_weekend": 1 if target_dt.weekday() >= 5 else 0,
                                "lag_1": series[-1],
                                "lag_3": series[-3],
                                "lag_7": series[-7],
                                "rolling_mean_7": float(np.mean(series[-7:])),
                                "rolling_std_7": float(np.std(series[-7:])),
                                "rolling_mean_14": float(np.mean(series[-14:])),
                            }
                        ]
                    )[feat_cols]
                    pred = max(10.0, float(self.demand_bundle["model"].predict(row)[0]))
                else:
                    pred = max(10.0, float(np.mean(series[-7:])))
                pred_round = round(pred, 1)
                series.append(pred_round)
                daily_list.append({"date": target_dt.strftime("%Y-%m-%d"), "predicted_orders": pred_round})

            avg_daily = round(float(np.mean([x["predicted_orders"] for x in daily_list])), 1)
            total_7d = round(float(np.sum([x["predicted_orders"] for x in daily_list])), 1)
            # Blend live DB car count with baseline regional capacity scale
            db_cars = region_cars.get(reg)
            avail_cap = int(db_cars) if (db_cars is not None and int(db_cars) >= 15) else int(default_cars[reg] + (int(db_cars or 0)))
            gap = round(avg_daily - avail_cap, 1)
            if gap >= 12.0:
                gap_level = "紧缺"
            elif gap <= -10.0:
                gap_level = "充裕"
            else:
                gap_level = "平衡"

            regions_out.append(
                {
                    "region": reg,
                    "predicted_daily_avg": avg_daily,
                    "predicted_7d_orders": total_7d,
                    "available_capacity": avail_cap,
                    "capacity_gap": gap,
                    "gap_level": gap_level,
                    "daily_forecast": daily_list,
                }
            )

        regions_out.sort(key=lambda x: x["capacity_gap"], reverse=True)
        region_map = {r["region"]: r for r in regions_out}

        # Dynamically compute hot routes from LightGBM regional forecast + live DB orders
        base_corridors = [
            ("上海", "北京", 0.082),
            ("广州", "上海", 0.078),
            ("北京", "武汉", 0.068),
            ("成都", "广州", 0.064),
            ("杭州", "北京", 0.060),
            ("深圳", "武汉", 0.058),
            ("上海", "广州", 0.074),
        ]
        corridor_weights: Dict[tuple, float] = {(o, d): w for o, d, w in base_corridors}
        live_map: Dict[tuple, Dict[str, int]] = {}
        for lr in (live_routes or []):
            o = normalize_city(lr.get("origin"), "")
            d = normalize_city(lr.get("dest"), "")
            if o and d and o != d:
                live_map[(o, d)] = {
                    "waiting": int(lr.get("waiting_cnt") or 0),
                    "total": int(lr.get("total_cnt") or 0),
                }

        candidate_pairs = list(live_map.keys())
        for o, d, _ in base_corridors:
            if (o, d) not in live_map:
                candidate_pairs.append((o, d))

        hot_routes = []
        for o, d in candidate_pairs:
            o_reg = get_city_region(o)
            d_reg = get_city_region(d)
            o_info = region_map.get(o_reg, {})
            d_info = region_map.get(d_reg, {})
            o_7d = float(o_info.get("predicted_7d_orders", 420.0))
            d_7d = float(d_info.get("predicted_7d_orders", 400.0))
            w = corridor_weights.get((o, d), 0.055)
            live_info = live_map.get((o, d), {"waiting": 0, "total": 0})
            live_boost = live_info["waiting"] * 6 + live_info["total"] * 2
            pred_orders = max(12, int(round((o_7d * 0.6 + d_7d * 0.4) * w + live_boost)))
            gap = float(o_info.get("capacity_gap", 0.0))
            trend_pct = round(max(1.5, min(14.0, 3.2 + max(gap, 0.0) * 0.18 + live_info["waiting"] * 1.1)), 1)
            if live_info["waiting"] > 0:
                tag = f"现有 {live_info['waiting']} 单待接"
            elif gap >= 12.0:
                tag = "运力紧缺"
            else:
                tag = "高需求干线"
            hot_routes.append({
                "origin": o,
                "dest": d,
                "region_pair": f"{o_reg}→{d_reg}" if o_reg != d_reg else f"{o_reg}区内",
                "predicted_orders": pred_orders,
                "waiting_orders": live_info["waiting"],
                "freight_trend": f"+{trend_pct}%",
                "tag": tag,
            })

        hot_routes.sort(key=lambda x: (x["waiting_orders"] > 0, x["predicted_orders"]), reverse=True)
        hot_routes = hot_routes[:5]

        llm_advice = ""
        advice_source = "local_summary"
        top_shortage = [r for r in regions_out if r["capacity_gap"] > 0][:3]
        top_surplus = [r for r in reversed(regions_out) if r["capacity_gap"] <= 0][:2]

        if with_llm_advice:
            brief_lines = [
                f"{r['region']}: 日均预测{r['predicted_daily_avg']}单, 可用运力{r['available_capacity']}辆, 缺口{r['capacity_gap']:+.1f}({r['gap_level']})"
                for r in regions_out
            ]
            prompt = (
                "你是物流撮合平台运力调度总监。根据以下未来7天七大区域货流预测数据，"
                "用简洁专业的中文给出3条可落地的运力调度与司机返程引导建议（总计150字以内）：\n"
                + "\n".join(brief_lines)
            )
            txt, used_llm, _, _ = call_llm(
                [{"role": "user", "content": prompt}],
                temperature=0.35,
                max_tokens=700,
            )
            if used_llm and txt:
                llm_advice = txt
                advice_source = "ai"

        if not llm_advice:
            short_names = "、".join(r["region"] for r in top_shortage) or "华东、华南"
            surp_names = "、".join(r["region"] for r in top_surplus) or "东北、华中"
            llm_advice = (
                f"未来{days}天{short_names}区域运力缺口较大，建议：1. 引导{surp_names}空闲车辆向{short_names}顺路配货；"
                f"2. 对上海→广州、北京→上海等热门干线开启返程补贴引导；3. 建议货主提前6-12小时发单锁定运力。"
            )

        return {
            "forecast_days": days,
            "regions": regions_out,
            "hot_routes": hot_routes,
            "llm_advice": llm_advice,
            "advice_source": advice_source,
        }
