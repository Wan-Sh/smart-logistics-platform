#!/usr/bin/env python3
"""
End-to-End Automated Regression Test Suite for 智能物流运输平台 (smart-logistics-platform).
Verifies all 9 detailed design requirements against live Docker stack (http://localhost:5174).
"""
import json
import sys
import time
import urllib.error
import urllib.request

BASE = "http://localhost:5174"


def req(method, path, token=None, body=None):
    headers = {}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = None
    if body is not None:
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    r = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(r, timeout=20) as resp:
            txt = resp.read().decode("utf-8")
            return resp.status, (json.loads(txt) if txt else {})
    except urllib.error.HTTPError as e:
        txt = e.read().decode("utf-8", errors="replace")
        try:
            obj = json.loads(txt)
        except Exception:
            obj = {"raw": txt}
        return e.code, obj


passed = 0
failed = 0


def check(name, cond, detail=""):
    global passed, failed
    if cond:
        passed += 1
        print(f"  [PASS] {name}" + (f" — {detail}" if detail else ""))
    else:
        failed += 1
        print(f"  [FAIL] {name}" + (f" — {detail}" if detail else ""))


def main():
    tag = int(time.time()) % 100000
    print("=" * 72)
    print(f"Smart Logistics Platform Full E2E Regression -> {BASE} (tag={tag})")
    print("=" * 72)

    # 1. BCrypt Login & JWT & Role/Frozen checks
    print("\n[1] BCrypt Auth, JWT, Role 403 & Real-Time Frozen 401")
    st, adm = req("POST", "/api/auth/login", body={"username": "admin", "password": "admin123"})
    check("Admin BCrypt login", st == 200 and adm.get("success") and len(adm.get("token", "").split(".")) == 3)
    adm_tok = adm.get("token", "")

    st, bad = req("POST", "/api/auth/login", body={"username": "admin", "password": "wrong"})
    check("Wrong password rejected 401", st == 401)

    sh_user = f"sh_{tag}"
    dr_user = f"dr_{tag}"
    st, r_sh = req("POST", "/api/auth/register", body={"username": sh_user, "password": "Pass1234", "role": "SHIPPER", "real_name": "测试货主"})
    check("Register SHIPPER", st == 200 and r_sh.get("success"))
    sh_tok = r_sh.get("token", "")
    sh_id = r_sh.get("userId")

    st, r_dr = req("POST", "/api/auth/register", body={"username": dr_user, "password": "Pass1234", "role": "DRIVER", "real_name": "测试司机", "plate_no": f"沪T{tag}", "current_city": "上海", "return_region": "华北"})
    check("Register DRIVER", st == 200 and r_dr.get("success"))
    dr_tok = r_dr.get("token", "")

    st, _ = req("GET", "/api/users", token=sh_tok)
    check("Shipper accessing admin /api/users -> 403", st == 403)

    # Real-time freeze check
    st, _ = req("PATCH", f"/api/users/{sh_id}/status", token=adm_tok, body={"status": 0})
    check("Admin freezes shipper", st == 200)
    st, frz = req("GET", "/api/profile", token=sh_tok)
    check("Frozen user immediately blocked 401 with existing JWT", st == 401, str(frz))
    req("PATCH", f"/api/users/{sh_id}/status", token=adm_tok, body={"status": 1})

    # 2. Five Real AI Models + Benchmarks + Dual-mode Chat
    print("\n[2] Real AI Service (Pricing, A* Route, Demand, Chat Handoff, Benchmarks)")
    st, pr = req("POST", "/api/ai/pricing", token=sh_tok, body={"origin_city": "上海", "destination_city": "北京", "weight": 4.5, "volume": 16, "cargo_type": "电子产品", "quoted_price": 300})
    check("AI LightGBM pricing & low-quote warning", st == 200 and pr.get("price_mid", 0) > 1000 and pr.get("warning_level") in ("low", "warning", "danger"), f"mid={pr.get('price_mid')} warn={pr.get('warning_level')}")

    st, rt = req("POST", "/api/ai/route-eta", token=sh_tok, body={"origin_city": "广州", "destination_city": "北京", "weight": 4.5})
    check("AI A* 34-city route & ETA", st == 200 and len(rt.get("path", [])) >= 3 and len(rt.get("coords", [])) == len(rt.get("path", [])), f"path={rt.get('path')} eta={rt.get('eta_hours')}h")

    st, dm = req("POST", "/api/ai/demand", token=adm_tok, body={"days": 7, "with_llm_advice": False})
    check("AI 7-region demand forecast", st == 200 and len(dm.get("regions", [])) == 7 and len(dm.get("hot_routes", [])) > 0)

    st, ch = req("POST", "/api/ai/chat", token=sh_tok, body={"question": "我要转人工客服处理理赔"})
    check("AI chat dual-mode & human handoff", st == 200 and ch.get("handoff_human") is True, f"source={ch.get('source')}")

    st, bm = req("GET", "/api/ai/benchmarks")
    check("AI offline benchmark report present", st == 200 and "exp_matching" in bm and "exp_pricing" in bm)

    # 3. Full Normal Lifecycle + Escrow Freeze & Settle
    print("\n[3] Order Validation, Decimal Precision, Insert Trigger & Normal Lifecycle")
    st, bad_same = req("POST", "/api/orders", token=sh_tok, body={"origin_city": "上海", "destination_city": "上海", "cargo_name": "同城拦截测试", "cargo_type": "普货", "weight": 2, "volume": 5, "estimated_price": 800})
    check("Same origin/destination rejected 400", st == 400, str(bad_same))

    st, bad_wt = req("POST", "/api/orders", token=sh_tok, body={"origin_city": "上海", "destination_city": "北京", "cargo_name": "零重拦截测试", "cargo_type": "普货", "weight": 0, "volume": 5, "estimated_price": 800})
    check("Non-positive weight rejected 400", st == 400, str(bad_wt))

    st, p_before = req("GET", "/api/profile", token=sh_tok)
    sh_bal0 = float(p_before["walletBalance"])
    st, d_before = req("GET", "/api/profile", token=dr_tok)
    dr_bal0 = float(d_before["walletBalance"])

    st, co = req("POST", "/api/orders", token=sh_tok, body={"origin_city": "上海", "destination_city": "北京", "cargo_name": "测试电子件", "cargo_type": "电子产品", "weight": 0.055, "volume": 0.025, "estimated_price": 3600})
    check("Shipper creates order with 3-decimal KG/cm3 precision", st == 200 and co.get("success"))
    oid = co["order"]["id"]

    st, odetail = req("GET", f"/api/orders/{oid}", token=sh_tok)
    logs_init = odetail.get("logs", []) if isinstance(odetail, dict) else []
    check("trg_order_insert_log auto-writes initial WAITING log", st == 200 and any(x.get("new_state") == "WAITING" for x in logs_init), f"logs={len(logs_init)}")

    st, bd = req("POST", f"/api/orders/{oid}/bids", token=dr_tok, body={"bid_price": 3500, "note": "测试报价"})
    check("Driver submits bid", st == 200 and bd.get("success"))
    bid_id = bd["bid"]["id"]

    st, blist = req("GET", f"/api/orders/{oid}/bids", token=sh_tok)
    check("AI-enriched bid list returned", st == 200 and len(blist) == 1 and float(blist[0].get("ai_score", 0)) > 0, f"ai_score={blist[0].get('ai_score')}")

    st, sel = req("POST", f"/api/orders/{oid}/select-bid", token=sh_tok, body={"bid_id": bid_id})
    check("Shipper selects driver & freezes escrow", st == 200 and sel.get("escrowState") == "FROZEN")

    st, p_mid = req("GET", "/api/profile", token=sh_tok)
    check("Shipper balance deducted exactly 3500", abs(float(p_mid["walletBalance"]) - (sh_bal0 - 3500.0)) < 0.01)

    st, _ = req("POST", f"/api/orders/{oid}/start", token=dr_tok)
    check("Driver starts transport (IN_TRANSIT)", st == 200)
    st, _ = req("POST", f"/api/orders/{oid}/arrive", token=dr_tok)
    check("Driver arrives (ARRIVED)", st == 200)
    st, cf = req("POST", f"/api/orders/{oid}/confirm", token=sh_tok)
    check("Shipper confirms receipt & settles escrow", st == 200 and cf.get("state") == "COMPLETED")

    st, d_after = req("GET", "/api/profile", token=dr_tok)
    check("Driver balance credited exactly 3500", abs(float(d_after["walletBalance"]) - (dr_bal0 + 3500.0)) < 0.01)

    st, rev = req("POST", "/api/reviews", token=sh_tok, body={"order_id": oid, "score": 1, "content": "严重迟到四个小时，外包装压损，态度极差，要求客服回访赔付！"})
    check("Negative review triggers AI sentiment & callback", st == 200 and rev.get("sentiment") == "negative" and rev.get("need_callback") is True)

    # 4. Abnormal Flows: Breach + Claim 3-Branch Partial Arbitration + Timeout SP
    print("\n[4] Abnormal Flows: Breach, Claim Partial Arbitration & Timeout Stored Procedure")
    st, co2 = req("POST", "/api/orders", token=sh_tok, body={"origin_city": "广州", "destination_city": "上海", "cargo_name": "异常测试货", "cargo_type": "易碎品", "weight": 2, "volume": 8, "estimated_price": 2000})
    oid2 = co2["order"]["id"]
    st, bd2 = req("POST", f"/api/orders/{oid2}/bids", token=dr_tok, body={"bid_price": 2000})
    req("POST", f"/api/orders/{oid2}/select-bid", token=sh_tok, body={"bid_id": bd2["bid"]["id"]})
    st, br = req("POST", f"/api/orders/{oid2}/breach", token=sh_tok, body={"reason": "司机爽约未到"})
    check("Driver breach refunds shipper & deducts credit", st == 200 and br.get("state") == "WAITING" and float(br.get("creditDeducted", 0)) == 10.0)

    # Re-bid, start, then submit claim & partial arbitrate
    st, co3 = req("POST", "/api/orders", token=sh_tok, body={"origin_city": "北京", "destination_city": "武汉", "cargo_name": "理赔测试货", "cargo_type": "普货", "weight": 3, "volume": 10, "estimated_price": 3000})
    oid3 = co3["order"]["id"]
    st, bd3 = req("POST", f"/api/orders/{oid3}/bids", token=dr_tok, body={"bid_price": 3000})
    req("POST", f"/api/orders/{oid3}/select-bid", token=sh_tok, body={"bid_id": bd3["bid"]["id"]})
    req("POST", f"/api/orders/{oid3}/start", token=dr_tok)
    st, cl = req("POST", "/api/claims", token=sh_tok, body={"order_id": oid3, "claim_type": "DAMAGE", "amount": 800, "evidence": "外箱破损照片"})
    check("Shipper submits claim (NOT 403!)", st == 200 and cl.get("success"))
    cid = cl["claim"]["id"]

    st, svc_login = req("POST", "/api/auth/login", body={"username": "service01", "password": "123456"})
    svc_tok = svc_login.get("token", "") if st == 200 else ""
    st, svc_claims = req("GET", "/api/claims", token=svc_tok)
    check("Service role can list all claims including shipper claim", st == 200 and isinstance(svc_claims, list) and any(x.get("id") == cid for x in svc_claims), f"total={len(svc_claims) if isinstance(svc_claims, list) else -1}")

    st, arb = req("PATCH", f"/api/claims/{cid}/arbitrate", token=adm_tok, body={"decision": "PARTIAL", "payout_amount": 800, "admin_opinion": "核实破损赔付800"})
    check("Admin PARTIAL arbitration splits 800/2200", st == 200 and float(arb.get("shipperPayout", 0)) == 800.0 and float(arb.get("driverPayout", 0)) == 2200.0)

    st, to = req("POST", "/api/orders/close-timeout", token=adm_tok)
    check("Admin invokes sp_close_timeout_orders()", st == 200 and to.get("success"))

    st, ov = req("GET", "/api/stats/overview", token=adm_tok)
    check("Admin stats overview & wallet logs", st == 200 and ov.get("total", 0) >= 5)

    print("\n" + "=" * 72)
    print(f"E2E SUMMARY: {passed} PASSED, {failed} FAILED")
    print("=" * 72)
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
