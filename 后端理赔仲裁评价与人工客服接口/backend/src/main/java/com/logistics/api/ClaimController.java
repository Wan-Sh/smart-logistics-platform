package com.logistics.api;

import com.logistics.api.entity.OrderClaimEntity;
import com.logistics.api.service.ClaimService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin
public class ClaimController {
    private final JdbcTemplate db;
    private final ClaimService claimService;

    public ClaimController(JdbcTemplate db, ClaimService claimService) {
        this.db = db;
        this.claimService = claimService;
    }

    @GetMapping
    public List<Map<String, Object>> list(HttpServletRequest req) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        if ("ADMIN".equals(role) || "SERVICE".equals(role)) {
            return db.queryForList(
                "SELECT c.*, o.order_no, o.deal_price, o.origin_city, o.destination_city, u.real_name AS applicant_name " +
                "FROM t_order_claim c LEFT JOIN t_order o ON o.id=c.order_id LEFT JOIN t_user u ON u.id=c.applicant_id ORDER BY c.id DESC"
            );
        }
        return db.queryForList(
            "SELECT c.*, o.order_no, o.deal_price, o.origin_city, o.destination_city, u.real_name AS applicant_name " +
            "FROM t_order_claim c LEFT JOIN t_order o ON o.id=c.order_id LEFT JOIN t_user u ON u.id=c.applicant_id " +
            "WHERE c.applicant_id=? OR o.driver_id=? ORDER BY c.id DESC", userId, userId
        );
    }

    @PostMapping
    public Map<String, Object> submit(HttpServletRequest req, @RequestBody Map<String, Object> x) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        long orderId = ((Number) x.get("order_id")).longValue();
        String claimType = String.valueOf(x.getOrDefault("claim_type", "DAMAGE"));
        BigDecimal amount = new BigDecimal(String.valueOf(x.getOrDefault("amount", "0")));
        String evidence = String.valueOf(x.getOrDefault("evidence", ""));
        OrderClaimEntity saved = claimService.submitClaim(orderId, userId, role, claimType, amount, evidence);
        return Map.of("success", true, "claim", saved);
    }

    @PatchMapping("/{id}/arbitrate")
    public Map<String, Object> arbitrate(@PathVariable long id, @RequestBody Map<String, Object> x) {
        String decision = String.valueOf(x.getOrDefault("decision", x.getOrDefault("status", "")));
        BigDecimal payout = x.get("payout_amount") != null && !String.valueOf(x.get("payout_amount")).isBlank()
                ? new BigDecimal(String.valueOf(x.get("payout_amount")))
                : BigDecimal.ZERO;
        String opinion = String.valueOf(x.getOrDefault("admin_opinion", x.getOrDefault("opinion", "")));
        return claimService.arbitrate(id, decision, payout, opinion);
    }
}
