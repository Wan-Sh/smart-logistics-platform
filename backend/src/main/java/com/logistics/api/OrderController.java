package com.logistics.api;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.OrderBidEntity;
import com.logistics.api.entity.OrderEntity;
import com.logistics.api.service.IAiService;
import com.logistics.api.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {
    private final JdbcTemplate db;
    private final OrderService orderService;
    private final IAiService aiService;

    public OrderController(JdbcTemplate db, OrderService orderService, IAiService aiService) {
        this.db = db;
        this.orderService = orderService;
        this.aiService = aiService;
    }

    @GetMapping
    public List<Map<String, Object>> list(HttpServletRequest req,
                                          @RequestParam(required = false) String scope,
                                          @RequestParam(required = false) String state,
                                          @RequestParam(required = false) String origin,
                                          @RequestParam(required = false) String dest,
                                          @RequestParam(required = false) String cargoType,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer days) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        StringBuilder sql = new StringBuilder(
            "SELECT o.*, u1.real_name AS shipper_name, u2.real_name AS driver_name, " +
            "(SELECT COUNT(*) FROM t_order_bid b WHERE b.order_id=o.id AND b.status='PENDING') AS bid_count " +
            "FROM t_order o LEFT JOIN t_user u1 ON u1.id=o.shipper_id LEFT JOIN t_user u2 ON u2.id=o.driver_id WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if ("SHIPPER".equals(role)) {
            sql.append("AND o.shipper_id=? ");
            params.add(userId);
        } else if ("DRIVER".equals(role)) {
            if ("mine".equalsIgnoreCase(scope)) {
                sql.append("AND o.driver_id=? ");
                params.add(userId);
            } else if ("hall".equalsIgnoreCase(scope)) {
                sql.append("AND o.state='WAITING' ");
            } else {
                sql.append("AND (o.state='WAITING' OR o.driver_id=?) ");
                params.add(userId);
            }
        }
        if (state != null && !state.isBlank()) { sql.append("AND o.state=? "); params.add(state.trim()); }
        if (origin != null && !origin.isBlank()) { sql.append("AND o.origin_city LIKE ? "); params.add("%" + origin.trim() + "%"); }
        if (dest != null && !dest.isBlank()) { sql.append("AND o.destination_city LIKE ? "); params.add("%" + dest.trim() + "%"); }
        if (cargoType != null && !cargoType.isBlank()) { sql.append("AND o.cargo_type=? "); params.add(cargoType.trim()); }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (o.cargo_name LIKE ? OR o.order_no LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
        }
        if (days != null && days > 0) {
            sql.append("AND o.created_at >= NOW() - INTERVAL ? DAY ");
            params.add(days);
        }
        sql.append("ORDER BY o.id DESC");
        return db.queryForList(sql.toString(), params.toArray());
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable long id) {
        List<Map<String, Object>> rows = db.queryForList("SELECT * FROM t_order WHERE id=?", id);
        if (rows.isEmpty()) throw BizException.notFound("运单不存在");
        Map<String, Object> out = new LinkedHashMap<>(rows.get(0));
        out.put("logs", db.queryForList("SELECT * FROM t_order_log WHERE order_id=? ORDER BY id ASC", id));
        out.put("bids", getBidsEnriched(id));
        return out;
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest req, @RequestBody Map<String, Object> x) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        OrderEntity o = new OrderEntity();
        o.setOriginCity(str(x.get("origin_city"), "上海"));
        o.setDestinationCity(str(x.get("destination_city"), "北京"));
        o.setCargoName(str(x.get("cargo_name"), str(x.get("cargo_type"), "标准货物")));
        o.setCargoType(str(x.get("cargo_type"), "普货"));
        o.setWeight(dec(x.get("weight"), 3.0));
        o.setVolume(dec(x.get("volume"), 12.0));
        o.setDistanceKm(dec(x.get("distance_km"), 800.0));
        o.setEstimatedPrice(dec(x.get("estimated_price"), 2500.0));
        o.setAiPriceLow(dec(x.get("ai_price_low"), o.getEstimatedPrice().doubleValue() * 0.9));
        o.setAiPriceHigh(dec(x.get("ai_price_high"), o.getEstimatedPrice().doubleValue() * 1.15));
        o.setEtaHours(dec(x.get("eta_hours"), 14.0));
        o.setDelayRisk(str(x.get("delay_risk"), "LOW"));
        OrderEntity saved = orderService.createOrder(userId, role, o);
        return Map.of("success", true, "order", saved);
    }

    @GetMapping("/{id}/bids")
    public List<Map<String, Object>> bids(@PathVariable long id) {
        return getBidsEnriched(id);
    }

    private List<Map<String, Object>> getBidsEnriched(long orderId) {
        List<Map<String, Object>> bids = db.queryForList(
            "SELECT b.*, u.username, u.real_name AS driver_name, u.phone, u.credit_score, " +
            "d.vehicle_type, d.plate_no, d.max_load, d.max_volume, d.current_city, d.return_region, d.rating, d.ontime_rate " +
            "FROM t_order_bid b " +
            "LEFT JOIN t_user u ON u.id=b.driver_id " +
            "LEFT JOIN t_driver_profile d ON d.user_id=b.driver_id " +
            "WHERE b.order_id=? ORDER BY b.ai_score DESC, b.id ASC", orderId
        );
        if (bids.isEmpty()) return bids;
        List<Map<String, Object>> ordRows = db.queryForList("SELECT * FROM t_order WHERE id=?", orderId);
        if (ordRows.isEmpty()) return bids;
        Map<String, Object> ord = ordRows.get(0);
        if (!"WAITING".equals(ord.get("state"))) return bids;
        try {
            List<Map<String, Object>> cands = new ArrayList<>();
            for (Map<String, Object> b : bids) {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("bid_id", b.get("id"));
                c.put("driver_id", b.get("driver_id"));
                c.put("driver_name", b.get("driver_name"));
                c.put("vehicle_type", b.getOrDefault("vehicle_type", "厢式货车"));
                c.put("max_weight_kg", num(b.get("max_load"), 10.0) * 1000.0);
                c.put("max_volume_m3", num(b.get("max_volume"), 35.0));
                c.put("current_city", b.getOrDefault("current_city", "上海"));
                c.put("return_region", b.getOrDefault("return_region", "华东"));
                c.put("avg_rating", num(b.get("rating"), 4.8));
                c.put("ontime_rate", num(b.get("ontime_rate"), 0.95));
                c.put("bid_price", num(b.get("bid_price"), 3000.0));
                cands.add(c);
            }
            Map<String, Object> aiRes = aiService.invoke("matching", Map.of(
                "mode", "drivers_for_order",
                "order", Map.of(
                    "origin_city", ord.get("origin_city"),
                    "dest_city", ord.get("destination_city"),
                    "weight_kg", num(ord.get("weight"), 3.0) * 1000.0,
                    "volume_m3", num(ord.get("volume"), 12.0),
                    "goods_type", ord.get("cargo_type"),
                    "amount", num(ord.get("estimated_price"), 3000.0)
                ),
                "candidates", cands
            ));
            Object itemsObj = aiRes.get("items");
            if (itemsObj instanceof List<?> items) {
                Map<Long, Map<?, ?>> scoreMap = new HashMap<>();
                for (Object it : items) {
                    if (it instanceof Map<?, ?> m && m.get("bid_id") instanceof Number n) {
                        scoreMap.put(n.longValue(), m);
                    }
                }
                for (Map<String, Object> b : bids) {
                    long bidId = ((Number) b.get("id")).longValue();
                    Map<?, ?> m = scoreMap.get(bidId);
                    if (m != null) {
                        double sc = num(m.get("ai_score"), num(b.get("ai_score"), 80.0));
                        Object rs = m.get("reasons");
                        String reasonStr = rs instanceof List<?> l ? String.join(",", l.stream().map(Object::toString).toList()) : String.valueOf(rs);
                        b.put("ai_score", sc);
                        b.put("reason", reasonStr);
                        db.update("UPDATE t_order_bid SET ai_score=?, reason=? WHERE id=?", sc, reasonStr, bidId);
                    }
                }
                bids.sort((a, b) -> Double.compare(num(b.get("ai_score"), 0), num(a.get("ai_score"), 0)));
            }
        } catch (Exception ignored) {}
        return bids;
    }

    @PostMapping("/{id}/bids")
    public Map<String, Object> placeBid(HttpServletRequest req, @PathVariable long id, @RequestBody Map<String, Object> x) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        BigDecimal price = dec(x.get("bid_price"), 0);
        String note = str(x.get("note"), str(x.get("reason"), "司机报价承运"));
        OrderBidEntity bid = orderService.placeBid(id, userId, role, price, note);
        return Map.of("success", true, "bid", bid);
    }

    @PostMapping("/{id}/select-bid")
    public Map<String, Object> selectBid(HttpServletRequest req, @PathVariable long id, @RequestBody Map<String, Object> x) {
        long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        long bidId = x.get("bid_id") instanceof Number n ? n.longValue()
                : (x.get("bidId") instanceof Number n2 ? n2.longValue() : 0L);
        return orderService.selectBid(id, bidId, userId, role);
    }

    @PostMapping("/{id}/start")
    public Map<String, Object> start(HttpServletRequest req, @PathVariable long id) {
        return orderService.startTransport(id, (Long) req.getAttribute("userId"), String.valueOf(req.getAttribute("role")));
    }

    @PostMapping("/{id}/arrive")
    public Map<String, Object> arrive(HttpServletRequest req, @PathVariable long id) {
        return orderService.arriveOrder(id, (Long) req.getAttribute("userId"), String.valueOf(req.getAttribute("role")));
    }

    @PostMapping("/{id}/confirm")
    public Map<String, Object> confirm(HttpServletRequest req, @PathVariable long id) {
        return orderService.confirmReceipt(id, (Long) req.getAttribute("userId"), String.valueOf(req.getAttribute("role")));
    }

    @PostMapping("/{id}/cancel")
    public Map<String, Object> cancel(HttpServletRequest req, @PathVariable long id, @RequestBody(required = false) Map<String, String> x) {
        String reason = x != null ? x.getOrDefault("reason", "") : "";
        return orderService.cancelOrder(id, (Long) req.getAttribute("userId"), String.valueOf(req.getAttribute("role")), reason);
    }

    @PostMapping("/{id}/breach")
    public Map<String, Object> breach(HttpServletRequest req, @PathVariable long id, @RequestBody(required = false) Map<String, String> x) {
        String reason = x != null ? x.getOrDefault("reason", "司机未按约定装车爽约") : "司机爽约";
        return orderService.reportDriverBreach(id, (Long) req.getAttribute("userId"), String.valueOf(req.getAttribute("role")), reason);
    }

    @PostMapping("/close-timeout")
    public Map<String, Object> closeTimeout() {
        return orderService.closeTimeoutOrders();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
            "total", db.queryForObject("SELECT COUNT(*) FROM t_order", Integer.class),
            "waiting", db.queryForObject("SELECT COUNT(*) FROM t_order WHERE state='WAITING'", Integer.class),
            "completed", db.queryForObject("SELECT COUNT(*) FROM t_order WHERE state='COMPLETED'", Integer.class)
        );
    }

    private static String str(Object o, String def) {
        return (o == null || String.valueOf(o).isBlank()) ? def : String.valueOf(o).trim();
    }

    private static BigDecimal dec(Object o, double def) {
        return BigDecimal.valueOf(num(o, def));
    }

    private static double num(Object o, double def) {
        if (o instanceof Number n) return n.doubleValue();
        try { return o != null ? Double.parseDouble(String.valueOf(o)) : def; } catch (Exception e) { return def; }
    }
}
