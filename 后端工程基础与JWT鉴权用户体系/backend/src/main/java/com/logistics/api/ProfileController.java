package com.logistics.api;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.UserEntity;
import com.logistics.api.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin
public class ProfileController {
    private final UserMapper userMapper;
    private final JdbcTemplate db;

    public ProfileController(UserMapper userMapper, JdbcTemplate db) {
        this.userMapper = userMapper;
        this.db = db;
    }

    @GetMapping
    public Map<String, Object> getProfile(HttpServletRequest req) {
        long userId = (Long) req.getAttribute("userId");
        UserEntity u = userMapper.selectById(userId);
        if (u == null) throw BizException.notFound("用户不存在");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", u.getId());
        out.put("username", u.getUsername());
        out.put("realName", u.getRealName());
        out.put("phone", u.getPhone());
        out.put("address", u.getAddress());
        out.put("commonGoods", u.getCommonGoods());
        out.put("role", u.getRole());
        out.put("status", u.getStatus());
        out.put("creditScore", u.getCreditScore());
        out.put("walletBalance", u.getWalletBalance());
        if ("DRIVER".equals(u.getRole())) {
            List<Map<String, Object>> dp = db.queryForList("SELECT * FROM t_driver_profile WHERE user_id=?", userId);
            out.put("driverProfile", dp.isEmpty() ? null : dp.get(0));
        }
        return out;
    }

    @PutMapping
    @Transactional
    public Map<String, Object> updateProfile(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        UserEntity u = userMapper.selectById(userId);
        if (u == null) throw BizException.notFound("用户不存在");
        if (body.containsKey("realName") || body.containsKey("real_name")) {
            Object v = body.containsKey("realName") ? body.get("realName") : body.get("real_name");
            u.setRealName(v != null ? String.valueOf(v).trim() : "");
        }
        if (body.containsKey("phone")) {
            Object v = body.get("phone");
            u.setPhone(v != null ? String.valueOf(v).trim() : "");
        }
        if (body.containsKey("address")) {
            Object v = body.get("address");
            u.setAddress(v != null ? String.valueOf(v).trim() : "");
        }
        if (body.containsKey("commonGoods") || body.containsKey("common_goods")) {
            Object v = body.containsKey("commonGoods") ? body.get("commonGoods") : body.get("common_goods");
            u.setCommonGoods(v != null ? String.valueOf(v).trim() : "");
        }
        userMapper.updateById(u);

        if ("DRIVER".equals(role)) {
            db.update(
                "UPDATE t_driver_profile SET vehicle_type=COALESCE(?,vehicle_type), plate_no=COALESCE(?,plate_no), " +
                "max_load=COALESCE(?,max_load), max_volume=COALESCE(?,max_volume), allowed_goods=COALESCE(?,allowed_goods), " +
                "current_city=COALESCE(?,current_city), return_region=COALESCE(?,return_region), on_duty=COALESCE(?,on_duty) WHERE user_id=?",
                body.get("vehicle_type"), body.get("plate_no"), body.get("max_load"), body.get("max_volume"),
                body.get("allowed_goods"), body.get("current_city"), body.get("return_region"), body.get("on_duty"), userId
            );
        }
        return Map.of("success", true, "message", "资料已更新");
    }
}
