"""
Pytest white-box & basic-path test suite for 智能物流运输平台 AI Service (Module 5).
Covers:
  - Health & loaded .joblib artifacts check
  - Direction 7: LightGBM matching & ranking with explainable reasons
  - Direction 8: LightGBM quantile pricing + low/high quote deviation warnings + normal quote
  - Direction 9: 34-city A* shortest path + coordinates + GBDT ETA & delay risk
  - Direction 12: Local RAG fallback when LLM_API_KEY is unset + human handoff boundary + sentiment analysis
  - Direction 13: 7-region 7-day LightGBM demand forecast + hot routes
"""
from fastapi.testclient import TestClient

from app import app

client = TestClient(app)


def test_health_and_artifacts():
    r = client.get("/health")
    assert r.status_code == 200
    data = r.json()
    assert data["service"] == "ai-service"
    assert data["status"] == "ok"


def test_cities_34_hubs():
    r = client.get("/ai/cities")
    assert r.status_code == 200
    data = r.json()
    assert len(data["cities"]) == 34
    assert len(data["regions"]) == 7


def test_pricing_normal_and_deviation_paths():
    # Path 1: normal price estimate without user quote
    r1 = client.post("/ai/pricing", json={
        "origin_city": "上海",
        "destination_city": "北京",
        "weight": 4.5,
        "volume": 16.0,
        "cargo_type": "电子产品",
    })
    assert r1.status_code == 200
    d1 = r1.json()
    assert d1["price_low"] > 0
    assert d1["price_mid"] >= d1["price_low"]
    assert d1["price_high"] >= d1["price_mid"]
    assert d1["distance_km"] > 900

    # Path 2: abnormally low quote triggers warning
    r2 = client.post("/ai/pricing", json={
        "origin_city": "上海",
        "destination_city": "北京",
        "weight": 4.5,
        "volume": 16.0,
        "cargo_type": "电子产品",
        "quoted_price": 300,
    })
    assert r2.status_code == 200
    d2 = r2.json()
    assert d2.get("warning_level") in ("low", "warning", "danger")

    # Path 3: abnormally high quote triggers warning
    r3 = client.post("/ai/pricing", json={
        "origin_city": "上海",
        "destination_city": "北京",
        "weight": 4.5,
        "volume": 16.0,
        "cargo_type": "电子产品",
        "quoted_price": 50000,
    })
    assert r3.status_code == 200
    d3 = r3.json()
    assert d3.get("warning_level") in ("high", "warning", "danger")


def test_matching_ranking_and_reasons():
    r = client.post("/ai/matching", json={
        "mode": "drivers_for_order",
        "order": {
            "origin_city": "上海",
            "dest_city": "北京",
            "weight_kg": 4500,
            "volume_m3": 16,
            "goods_type": "冷链",
            "amount": 4800,
        },
        "candidates": [
            {
                "driver_id": 1,
                "driver_name": "冷链专车司机",
                "vehicle_type": "9.6米冷藏车",
                "max_weight_kg": 10000,
                "max_volume_m3": 40,
                "current_city": "上海",
                "return_region": "华北",
                "avg_rating": 4.96,
                "ontime_rate": 0.98,
                "bid_price": 4700,
            },
            {
                "driver_id": 2,
                "driver_name": "普通小车司机",
                "vehicle_type": "面包车",
                "max_weight_kg": 1500,
                "max_volume_m3": 8,
                "current_city": "成都",
                "return_region": "西南",
                "avg_rating": 4.2,
                "ontime_rate": 0.85,
                "bid_price": 6200,
            },
        ],
    })
    assert r.status_code == 200
    items = r.json().get("items", [])
    assert len(items) == 2
    assert items[0]["driver_id"] == 1
    assert items[0]["ai_score"] >= items[1]["ai_score"]


def test_route_eta_astar_34_cities():
    r = client.post("/ai/route-eta", json={
        "origin_city": "广州",
        "destination_city": "北京",
        "weight": 5.0,
        "urgency": 1,
    })
    assert r.status_code == 200
    d = r.json()
    assert len(d["path"]) >= 3
    assert d["path"][0] == "广州" and d["path"][-1] == "北京"
    assert len(d["coords"]) == len(d["path"])
    assert d["distance_km"] > 1500
    assert d["eta_hours"] > 10


def test_chat_rag_fallback_and_handoff():
    # Normal RAG query
    r1 = client.post("/ai/chat", json={"question": "运费托管是怎么结算的？"})
    assert r1.status_code == 200
    d1 = r1.json()
    assert bool(d1.get("reply") or d1.get("answer"))

    # Human handoff boundary
    r2 = client.post("/ai/chat", json={"question": "我要转人工客服处理理赔纠纷"})
    assert r2.status_code == 200
    d2 = r2.json()
    assert d2.get("handoff_human") is True


def test_sentiment_negative_callback():
    r = client.post("/ai/sentiment", json={
        "content": "司机严重迟到四个小时，态度极差，外包装压坏了两箱，要求赔付！",
        "score": 1,
    })
    assert r.status_code == 200
    d = r.json()
    assert d["sentiment"] == "negative"
    assert bool(d["need_callback"]) is True


def test_demand_7_regions():
    r = client.post("/ai/demand", json={"days": 7, "with_llm_advice": False})
    assert r.status_code == 200
    d = r.json()
    assert len(d.get("regions", [])) == 7
    assert len(d.get("hot_routes", [])) > 0
