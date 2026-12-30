package com.logistics.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin
public class StatController {
    private final JdbcTemplate db;

    public StatController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        Map<String, Object> out = new LinkedHashMap<>();
        Integer total = db.queryForObject("SELECT COUNT(*) FROM t_order", Integer.class);
        Integer waiting = db.queryForObject("SELECT COUNT(*) FROM t_order WHERE state='WAITING'", Integer.class);
        Integer completed = db.queryForObject("SELECT COUNT(*) FROM t_order WHERE state='COMPLETED'", Integer.class);
        Integer claiming = db.queryForObject("SELECT COUNT(*) FROM t_order WHERE state='CLAIMING'", Integer.class);
        Number settledAmt = db.queryForObject("SELECT COALESCE(SUM(deal_price),0) FROM t_order WHERE escrow_state='SETTLED'", Number.class);
        Number frozenAmt = db.queryForObject("SELECT COALESCE(SUM(deal_price),0) FROM t_order WHERE escrow_state='FROZEN'", Number.class);
        Integer negCallbacks = db.queryForObject("SELECT COUNT(*) FROM t_order_review WHERE need_callback=1 AND callback_handled=0", Integer.class);

        List<Map<String, Object>> byState = db.queryForList("SELECT state, COUNT(*) AS cnt FROM t_order GROUP BY state");
        List<Map<String, Object>> regionFlow = db.queryForList("SELECT * FROM v_region_flow_daily ORDER BY flow_date DESC LIMIT 30");
        List<Map<String, Object>> drivers = db.queryForList("SELECT * FROM v_driver_performance ORDER BY completed_orders DESC LIMIT 10");

        out.put("total", total != null ? total : 0);
        out.put("waiting", waiting != null ? waiting : 0);
        out.put("completed", completed != null ? completed : 0);
        out.put("claiming", claiming != null ? claiming : 0);
        out.put("settledAmount", settledAmt != null ? settledAmt : 0);
        out.put("frozenAmount", frozenAmt != null ? frozenAmt : 0);
        out.put("pendingCallbacks", negCallbacks != null ? negCallbacks : 0);
        out.put("byState", byState);
        out.put("regionFlow", regionFlow);
        out.put("topDrivers", drivers);
        return out;
    }
}
