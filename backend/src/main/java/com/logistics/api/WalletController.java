package com.logistics.api;

import com.logistics.api.service.WalletService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin
public class WalletController {
    private final JdbcTemplate db;
    private final WalletService walletService;

    public WalletController(JdbcTemplate db, WalletService walletService) {
        this.db = db;
        this.walletService = walletService;
    }

    @GetMapping("/logs")
    public List<Map<String, Object>> logs(HttpServletRequest req) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        if ("ADMIN".equals(role)) {
            return db.queryForList(
                "SELECT w.*, u.username, u.real_name FROM t_wallet_log w LEFT JOIN t_user u ON u.id=w.user_id ORDER BY w.id DESC LIMIT 100"
            );
        }
        return db.queryForList("SELECT * FROM t_wallet_log WHERE user_id=? ORDER BY id DESC LIMIT 100", userId);
    }

    @PostMapping("/recharge")
    public Map<String, Object> recharge(HttpServletRequest req, @RequestBody Map<String, Object> x) {
        long userId = (Long) req.getAttribute("userId");
        BigDecimal amount = new BigDecimal(String.valueOf(x.getOrDefault("amount", "0")));
        BigDecimal after = walletService.credit(userId, null, "RECHARGE", amount, "账户模拟充值");
        return Map.of("success", true, "balanceAfter", after);
    }
}
