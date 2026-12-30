package com.logistics.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.api.common.BizException;
import com.logistics.api.common.JwtUtil;
import com.logistics.api.common.PasswordUtil;
import com.logistics.api.entity.UserEntity;
import com.logistics.api.mapper.UserMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    private final UserMapper userMapper;
    private final JdbcTemplate db;
    private final JwtUtil jwtUtil;

    public AuthController(UserMapper userMapper, JdbcTemplate db, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.db = db;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> x) {
        String username = x.get("username");
        String password = x.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw BizException.badRequest("账号和密码不能为空");
        }
        UserEntity u = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username.trim()));
        if (u == null || !PasswordUtil.matches(password, u.getPasswordHash())) {
            throw BizException.unauthorized("账号或密码错误");
        }
        if (u.getStatus() == null || u.getStatus() != 1) {
            throw BizException.unauthorized("该账号已被冻结，请联系平台管理员");
        }
        String token = jwtUtil.generateToken(u.getId(), u.getUsername(), u.getRole());
        Map<String, Object> userDto = new LinkedHashMap<>();
        userDto.put("id", u.getId());
        userDto.put("username", u.getUsername());
        userDto.put("realName", u.getRealName());
        userDto.put("phone", u.getPhone());
        userDto.put("address", u.getAddress());
        userDto.put("commonGoods", u.getCommonGoods());
        userDto.put("role", u.getRole());
        userDto.put("status", u.getStatus());
        userDto.put("creditScore", u.getCreditScore());
        userDto.put("walletBalance", u.getWalletBalance());
        return Map.of("success", true, "token", token, "user", userDto);
    }

    @PostMapping("/register")
    @Transactional
    public Map<String, Object> register(@RequestBody Map<String, Object> x) {
        String username = x.get("username") != null ? String.valueOf(x.get("username")).trim() : "";
        String password = x.get("password") != null ? String.valueOf(x.get("password")) : "";
        String role = x.get("role") != null ? String.valueOf(x.get("role")).trim().toUpperCase() : "SHIPPER";
        if (username.length() < 3 || username.length() > 32) {
            throw BizException.badRequest("账号长度需为 3~32 位");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw BizException.badRequest("密码长度需为 6~32 位");
        }
        if (!"SHIPPER".equals(role) && !"DRIVER".equals(role)) {
            throw BizException.badRequest("自助注册仅支持货主或司机角色");
        }
        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (existing != null) {
            throw BizException.conflict("该账号已存在");
        }
        UserEntity u = new UserEntity();
        u.setUsername(username);
        u.setPasswordHash(PasswordUtil.hash(password));
        u.setRealName(str(x.get("real_name"), str(x.get("realName"), username)));
        u.setPhone(str(x.get("phone"), ""));
        u.setAddress(str(x.get("address"), ""));
        u.setCommonGoods(str(x.get("common_goods"), str(x.get("commonGoods"), "普货")));
        u.setRole(role);
        u.setStatus(1);
        u.setCreditScore(new BigDecimal("100.00"));
        u.setWalletBalance("SHIPPER".equals(role) ? new BigDecimal("20000.00") : BigDecimal.ZERO);
        userMapper.insert(u);

        if ("DRIVER".equals(role)) {
            String plate = str(x.get("plate_no"), str(x.get("plateNo"), "沪D" + (10000 + u.getId())));
            String vtype = str(x.get("vehicle_type"), str(x.get("vehicleType"), "9.6米厢式货车"));
            double maxLoad = num(x.get("max_load"), num(x.get("maxLoad"), 10.0));
            double maxVol = num(x.get("max_volume"), num(x.get("maxVolume"), 35.0));
            String city = str(x.get("current_city"), str(x.get("currentCity"), "上海"));
            String ret = str(x.get("return_region"), str(x.get("returnRegion"), "华东"));
            String allowed = str(x.get("allowed_goods"), str(x.get("allowedGoods"), "普货,日用品,电子产品"));
            db.update(
                "INSERT INTO t_driver_profile(user_id,vehicle_type,plate_no,max_load,max_volume,allowed_goods,current_city,return_region) VALUES(?,?,?,?,?,?,?,?)",
                u.getId(), vtype, plate, maxLoad, maxVol, allowed, city, ret
            );
        }
        String token = jwtUtil.generateToken(u.getId(), u.getUsername(), u.getRole());
        return Map.of("success", true, "token", token, "userId", u.getId(), "role", u.getRole());
    }

    private static String str(Object o, String def) {
        return (o == null || String.valueOf(o).isBlank()) ? def : String.valueOf(o).trim();
    }

    private static double num(Object o, double def) {
        if (o instanceof Number n) return n.doubleValue();
        try { return o != null ? Double.parseDouble(String.valueOf(o)) : def; } catch (Exception e) { return def; }
    }
}
