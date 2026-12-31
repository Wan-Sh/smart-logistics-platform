"""
FastAPI AI Engine for 智能物流运输平台 (smart-logistics-platform).
Endpoints:
  GET  /health
  GET  /ai/cities
  GET  /ai/benchmarks
  POST /ai/matching
  POST /ai/pricing
  POST /ai/route-eta
  POST /ai/chat
  POST /ai/sentiment
  POST /ai/demand
"""
from __future__ import annotations

import json
from pathlib import Path
from typing import Any, Dict, List, Optional, Union

from fastapi import FastAPI
from pydantic import BaseModel, ConfigDict, Field

from geo_graph import CITIES, HIGHWAY_EDGES, REGIONS
from llm_client import set_llm_config, test_llm_connection
from models_service import AiModelService

app = FastAPI(title="智能物流运输平台 AI Service", version="2.0.0")
service = AiModelService()


def _to_float(val: Any, default: Optional[float] = None) -> Optional[float]:
    if val is None or val == "":
        return default
    try:
        return float(val)
    except Exception:
        return default


def _to_int(val: Any, default: Optional[int] = None) -> Optional[int]:
    if val is None or val == "":
        return default
    try:
        return int(float(val))
    except Exception:
        return default


class PricingReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    origin_city: Optional[str] = None
    origin: Optional[str] = None
    dest_city: Optional[str] = None
    destination_city: Optional[str] = None
    destination: Optional[str] = None
    weight_kg: Optional[Union[float, int, str]] = None
    weight: Optional[Union[float, int, str]] = None  # tons if <= 100 else kg
    volume_m3: Optional[Union[float, int, str]] = None
    volume: Optional[Union[float, int, str]] = None
    goods_type: Optional[str] = None
    cargo_type: Optional[str] = None
    urgency: Optional[Union[int, float, str]] = 0
    quoted_price: Optional[Union[float, int, str]] = None
    estimated_price: Optional[Union[float, int, str]] = None


class MatchingReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    mode: str = Field(default="drivers_for_order")
    order: Optional[Dict[str, Any]] = None
    driver: Optional[Dict[str, Any]] = None
    candidates: Optional[List[Dict[str, Any]]] = None
    drivers: Optional[List[Dict[str, Any]]] = None
    origin_city: Optional[str] = None
    destination_city: Optional[str] = None
    weight: Optional[float] = None
    cargo_type: Optional[str] = None


class RouteEtaReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    origin_city: Optional[str] = None
    origin: Optional[str] = None
    dest_city: Optional[str] = None
    destination_city: Optional[str] = None
    destination: Optional[str] = None
    weight_kg: Optional[Union[float, int, str]] = None
    weight: Optional[Union[float, int, str]] = None
    urgency: Optional[Union[int, float, str]] = 0
    depart_hour: Optional[Union[int, float, str]] = None
    weather_level: Optional[Union[int, float, str]] = 0
    is_peak_season: Optional[Union[int, float, str]] = 0


class ChatReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    message: Optional[str] = None
    question: Optional[str] = None
    query: Optional[str] = None
    role: Optional[Union[str, int]] = "user"
    history: Optional[List[Dict[str, Any]]] = None
    handoff: Optional[Union[bool, int, str]] = False


class SentimentReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    content: Optional[str] = None
    comment: Optional[str] = None
    review_text: Optional[str] = None
    rating: Optional[Union[int, float, str]] = None
    score: Optional[Union[int, float, str]] = None


class DemandReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    region_history: Optional[Dict[str, List[float]]] = None
    region_cars: Optional[Dict[str, int]] = None
    live_routes: Optional[List[Dict[str, Any]]] = None
    days: Optional[Union[int, str]] = 7
    with_llm_advice: Optional[Union[bool, int]] = False


class LlmConfigReq(BaseModel):
    model_config = ConfigDict(extra="allow")
    enabled: Optional[bool] = True
    base_url: Optional[str] = None
    model: Optional[str] = None
    api_key: Optional[str] = None


@app.get("/health")
def health() -> Dict[str, Any]:
    info = service.health_info()
    info["service"] = "ai-service"
    return info


@app.get("/ai/cities")
def list_cities() -> Dict[str, Any]:
    edges = []
    for u, v in HIGHWAY_EDGES:
        if u in CITIES and v in CITIES:
            edges.append({
                "from": u,
                "to": v,
                "coords": [[CITIES[u][0], CITIES[u][1]], [CITIES[v][0], CITIES[v][1]]],
            })
    return {
        "regions": REGIONS,
        "cities": [
            {"name": name, "lon": lon, "lat": lat, "region": reg}
            for name, (lon, lat, reg) in CITIES.items()
        ],
        "edges": edges,
    }


@app.get("/ai/benchmarks")
def benchmarks() -> Dict[str, Any]:
    res_path = Path(__file__).resolve().parent / "experiments" / "results.json"
    if res_path.exists():
        return json.loads(res_path.read_text(encoding="utf-8"))
    return {"status": "not_generated"}


@app.post("/ai/pricing")
def ai_pricing(req: PricingReq) -> Dict[str, Any]:
    origin = req.origin_city or req.origin or "上海"
    dest = req.dest_city or req.destination_city or req.destination or "北京"
    w_kg = _to_float(req.weight_kg, None)
    if w_kg is None:
        w = _to_float(req.weight, 3.0) or 3.0
        w_kg = w * 1000.0 if w <= 100.0 else w
    vol = _to_float(req.volume_m3, None)
    if vol is None:
        vol = _to_float(req.volume, 12.0) or 12.0
    gtype = req.goods_type or req.cargo_type or "普货"
    quoted = _to_float(req.quoted_price, None) or _to_float(req.estimated_price, None)
    return service.estimate_price(
        origin_city=origin,
        dest_city=dest,
        weight_kg=w_kg,
        volume_m3=vol,
        goods_type=gtype,
        urgency=_to_int(req.urgency, 0) or 0,
        quoted_price=quoted,
    )


@app.post("/ai/matching")
def ai_matching(req: MatchingReq) -> Dict[str, Any]:
    candidates = req.candidates if req.candidates is not None else (req.drivers or [])
    order = req.order
    if order is None and (req.origin_city or req.destination_city):
        w = req.weight or 3.0
        order = {
            "origin_city": req.origin_city or "上海",
            "dest_city": req.destination_city or "北京",
            "weight_kg": w * 1000.0 if w <= 100.0 else w,
            "goods_type": req.cargo_type or "普货",
        }
    return service.match_items(
        mode=req.mode,
        order=order,
        driver=req.driver,
        candidates=candidates,
    )


@app.post("/ai/route-eta")
def ai_route_eta(req: RouteEtaReq) -> Dict[str, Any]:
    origin = req.origin_city or req.origin or "上海"
    dest = req.dest_city or req.destination_city or req.destination or "北京"
    w_kg = _to_float(req.weight_kg, None)
    if w_kg is None:
        w = _to_float(req.weight, 3.0) or 3.0
        w_kg = w * 1000.0 if w <= 100.0 else w
    return service.predict_route_eta(
        origin_city=origin,
        dest_city=dest,
        weight_kg=w_kg,
        urgency=_to_int(req.urgency, 0) or 0,
        depart_hour=_to_int(req.depart_hour, None),
        weather_level=_to_int(req.weather_level, 0) or 0,
        is_peak_season=_to_int(req.is_peak_season, 0) or 0,
    )


@app.post("/ai/chat")
def ai_chat(req: ChatReq) -> Dict[str, Any]:
    msg = req.message or req.question or req.query or ""
    handoff_flag = req.handoff in (True, 1, "1", "true", "True")
    return service.rag_chat(
        message=msg,
        role=str(req.role or "user"),
        history=req.history,
        force_handoff=handoff_flag,
    )


@app.post("/ai/sentiment")
def ai_sentiment(req: SentimentReq) -> Dict[str, Any]:
    txt = req.content or req.comment or req.review_text or ""
    rating = _to_int(req.rating, None)
    if rating is None:
        rating = _to_int(req.score, None)
    return service.analyze_sentiment(content=txt, rating=rating)


@app.post("/ai/demand")
def ai_demand(req: DemandReq) -> Dict[str, Any]:
    return service.forecast_demand(
        region_history=req.region_history,
        region_cars=req.region_cars,
        live_routes=req.live_routes,
        days=_to_int(req.days, 7) or 7,
        with_llm_advice=bool(req.with_llm_advice),
    )


@app.post("/ai/llm-config")
def ai_llm_config(req: LlmConfigReq) -> Dict[str, Any]:
    return set_llm_config(
        enabled=True if req.enabled is None else bool(req.enabled),
        base_url=req.base_url,
        model=req.model,
        api_key=req.api_key,
    )


@app.post("/ai/llm-test")
def ai_llm_test(req: LlmConfigReq) -> Dict[str, Any]:
    return test_llm_connection(
        base_url=req.base_url,
        model=req.model,
        api_key=req.api_key,
    )
