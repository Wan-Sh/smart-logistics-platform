package com.logistics.api;

import com.logistics.api.common.BizException;
import com.logistics.api.service.IAiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin
public class ReviewController {
    private final JdbcTemplate db;
    private final IAiService aiService;

    public ReviewController(JdbcTemplate db, IAiService aiService) {
        this.db = db;
        this.aiService = aiService;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) Boolean negativeOnly) {
        String sql = "SELECT r.*, o.order_no, u.real_name AS reviewer_name, u.phone AS reviewer_phone FROM t_order_review r " +
                     "LEFT JOIN t_order o ON o.id=r.order_id LEFT JOIN t_user u ON u.id=r.reviewer_id ";
        if (Boolean.TRUE.equals(negativeOnly)) {
            sql += "WHERE r.need_callback=1 ";
        }
        sql += "ORDER BY r.id ASC";
        return db.queryForList(sql);
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest req, @RequestBody Map<String, Object> x) {
        long userId = (Long) req.getAttribute("userId");
        long orderId = ((Number) x.get("order_id")).longValue();
        int score = x.get("score") instanceof Number n ? n.intValue() : 5;
        String content = String.valueOf(x.getOrDefault("content", "")).trim();
        if (content.isEmpty()) throw BizException.badRequest("评价内容不能为空");

        List<Map<String, Object>> ords = db.queryForList("SELECT shipper_id, driver_id, state FROM t_order WHERE id=?", orderId);
        if (ords.isEmpty()) throw BizException.notFound("运单不存在");
        Map<String, Object> ord = ords.get(0);
        Long targetId = userId == ((Number) ord.get("shipper_id")).longValue()
                ? (ord.get("driver_id") instanceof Number n ? n.longValue() : null)
                : ((Number) ord.get("shipper_id")).longValue();

        Map<String, Object> ai = aiService.invoke("sentiment", Map.of("content", content, "score", score));
        String sentiment = String.valueOf(ai.getOrDefault("sentiment", score <= 2 ? "negative" : "positive"));
        double sScore = ai.get("sentiment_score") instanceof Number n ? n.doubleValue() : (score <= 2 ? 0.2 : 0.9);
        Object tagsObj = ai.get("tags");
        String tags = tagsObj instanceof List<?> l ? String.join(",", l.stream().map(Object::toString).toList()) : String.valueOf(tagsObj != null ? tagsObj : "");
        int needCallback = (Boolean.TRUE.equals(ai.get("need_callback")) || "negative".equals(sentiment) || score <= 2) ? 1 : 0;

        db.update(
            "INSERT INTO t_order_review(order_id,reviewer_id,target_user_id,score,content,sentiment,sentiment_score,tags,need_callback) VALUES(?,?,?,?,?,?,?,?,?)",
            orderId, userId, targetId, score, content, sentiment, sScore, tags, needCallback
        );
        return Map.of(
            "success", true,
            "sentiment", sentiment,
            "sentiment_score", sScore,
            "tags", tags,
            "need_callback", needCallback == 1
        );
    }

    @PatchMapping("/{id}/callback")
    public Map<String, Object> handleCallback(@PathVariable long id, @RequestBody(required = false) Map<String, String> x) {
        String note = x != null ? String.valueOf(x.getOrDefault("callback_note", "")).trim() : "";
        if (note.isEmpty()) throw BizException.badRequest("请填写回访说明");
        int n = db.update("UPDATE t_order_review SET callback_handled=1, callback_note=? WHERE id=?", note, id);
        if (n != 1) throw BizException.notFound("评价记录不存在");
        return Map.of("success", true, "message", "差评回访已记录闭环");
    }
}
