package com.logistics.api;

import com.logistics.api.service.IAiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AiController {
    private final IAiService aiService;
    private final JdbcTemplate db;

    public AiController(IAiService aiService, JdbcTemplate db) {
        this.aiService = aiService;
        this.db = db;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return aiService.health();
    }

    @GetMapping("/cities")
    public Map<String, Object> cities() {
        return aiService.cities();
    }

    @GetMapping("/benchmarks")
    public Map<String, Object> benchmarks() {
        return aiService.benchmarks();
    }

    @PostMapping("/{type}")
    public Map<String, Object> invoke(HttpServletRequest req, @PathVariable String type,
                                      @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> payload = body != null ? new java.util.LinkedHashMap<>(body) : new java.util.LinkedHashMap<>();
        if ("demand".equals(type) && !payload.containsKey("live_routes")) {
            try {
                List<Map<String, Object>> liveRoutes = db.queryForList(
                    "SELECT origin_city AS origin, destination_city AS dest, " +
                    "SUM(CASE WHEN state='WAITING' THEN 1 ELSE 0 END) AS waiting_cnt, " +
                    "COUNT(*) AS total_cnt " +
                    "FROM t_order GROUP BY origin_city, destination_city " +
                    "ORDER BY waiting_cnt DESC, total_cnt DESC LIMIT 10"
                );
                payload.put("live_routes", liveRoutes);
            } catch (Exception ignored) {}
        }
        Map<String, Object> rawRes = aiService.invoke(type, payload);
        Map<String, Object> res = rawRes != null ? new LinkedHashMap<>(rawRes) : new LinkedHashMap<>();
        if ("chat".equals(type) && req.getAttribute("userId") instanceof Long userId) {
            try {
                String q = String.valueOf(payload.getOrDefault("question", payload.getOrDefault("message", "")));
                String a = String.valueOf(res.getOrDefault("reply", res.getOrDefault("answer", "")));
                Object cites = res.get("citations");
                String citeStr = cites instanceof List<?> l ? String.join(",", l.stream().map(Object::toString).toList()) : "";
                String src = String.valueOf(res.getOrDefault("source", "local_rag_fallback"));
                int handoff = Boolean.TRUE.equals(res.get("handoff_human")) ? 1 : 0;

                if (handoff == 1) {
                    String uname = resolveUserName(userId);
                    List<Map<String, Object>> activeList = db.queryForList(
                        "SELECT id FROM t_chat_session WHERE user_id=? AND handoff_human=1 AND handled=0 ORDER BY id DESC LIMIT 1",
                        userId
                    );
                    long sessionId;
                    if (!activeList.isEmpty()) {
                        sessionId = ((Number) activeList.get(0).get("id")).longValue();
                        db.update(
                            "INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                            sessionId, "USER", uname, q
                        );
                    } else {
                        KeyHolder kh = new GeneratedKeyHolder();
                        db.update(con -> {
                            PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO t_chat_session(user_id,question,answer,citations,source,handoff_human,handled,reply_note) VALUES(?,?,?,?,?,1,0,'')",
                                Statement.RETURN_GENERATED_KEYS
                            );
                            ps.setLong(1, userId);
                            ps.setString(2, q);
                            ps.setString(3, a);
                            ps.setString(4, citeStr);
                            ps.setString(5, src);
                            return ps;
                        }, kh);
                        sessionId = kh.getKey() != null ? kh.getKey().longValue() : 0L;
                        if (sessionId > 0) {
                            db.update(
                                "INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                                sessionId, "USER", uname, q
                            );
                            db.update(
                                "INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                                sessionId, "SYSTEM", "系统提示", "已为您转接平台人工客服，您可继续补充说明，客服专员接入后将实时回复。"
                            );
                        }
                    }
                    res.put("session_id", sessionId);
                } else {
                    db.update(
                        "INSERT INTO t_chat_session(user_id,question,answer,citations,source,handoff_human) VALUES(?,?,?,?,?,0)",
                        userId, q, a, citeStr, src
                    );
                }
            } catch (Exception ignored) {}
        }
        return res;
    }

    private String resolveUserName(Long userId) {
        List<Map<String, Object>> rows = db.queryForList(
            "SELECT COALESCE(NULLIF(real_name,''), username) AS uname FROM t_user WHERE id=?", userId
        );
        return rows.isEmpty() ? "用户" : String.valueOf(rows.get(0).get("uname"));
    }
}
