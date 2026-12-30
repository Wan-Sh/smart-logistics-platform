package com.logistics.api;

import com.logistics.api.common.BizException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {
    private final JdbcTemplate db;

    public UserController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return db.queryForList(
            "SELECT id,username,real_name,phone,role,status,credit_score,wallet_balance,created_at FROM t_user ORDER BY id"
        );
    }

    @PatchMapping("/{id}/status")
    public Map<String, Object> status(@PathVariable long id, @RequestBody Map<String, Integer> x) {
        Integer status = x.get("status");
        if (status == null || (status != 0 && status != 1)) {
            throw BizException.badRequest("无效的账号状态值");
        }
        int n = db.update("UPDATE t_user SET status=? WHERE id=?", status, id);
        if (n != 1) throw BizException.notFound("用户不存在");
        return Map.of("success", true, "status", status);
    }
}
