package com.logistics.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin
public class DriverController {
    private final JdbcTemplate db;

    public DriverController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return db.queryForList("SELECT * FROM v_driver_performance ORDER BY rating DESC, completed_orders DESC");
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable long id) {
        return db.queryForMap("SELECT * FROM v_driver_performance WHERE user_id=?", id);
    }
}
