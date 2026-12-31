package com.logistics.api;

import com.logistics.api.common.BizException;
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
@RequestMapping("/api/chat-sessions")
@CrossOrigin
public class ChatSessionController {
    private final JdbcTemplate db;

    public ChatSessionController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping
    public List<Map<String, Object>> listHandoffs() {
        return db.queryForList(
            "SELECT c.id, c.user_id, u.username, u.real_name, u.phone, u.role, " +
            "c.question, c.answer, c.handoff_human, c.handled, c.reply_note, c.created_at, " +
            "(SELECT COUNT(*) FROM t_chat_message m WHERE m.session_id = c.id AND m.sender_role <> 'SYSTEM') AS msg_count, " +
            "(SELECT COUNT(*) FROM t_chat_message m WHERE m.session_id = c.id AND m.sender_role = 'SERVICE') AS service_msg_count, " +
            "(SELECT m.content FROM t_chat_message m WHERE m.session_id = c.id AND m.sender_role <> 'SYSTEM' ORDER BY m.id DESC LIMIT 1) AS last_message " +
            "FROM t_chat_session c LEFT JOIN t_user u ON u.id = c.user_id " +
            "WHERE c.handoff_human = 1 ORDER BY c.id ASC"
        );
    }

    @GetMapping("/my-active")
    public Map<String, Object> myActive(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("userId");
        List<Map<String, Object>> rows = db.queryForList(
            "SELECT id, user_id, question, handled, created_at FROM t_chat_session " +
            "WHERE user_id=? AND handoff_human=1 AND handled=0 ORDER BY id DESC LIMIT 1",
            userId
        );
        if (rows.isEmpty()) {
            return Map.of("active", false);
        }
        Map<String, Object> session = rows.get(0);
        long sid = ((Number) session.get("id")).longValue();
        List<Map<String, Object>> messages = loadMessages(sid);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("active", true);
        out.put("session_id", sid);
        out.put("handled", false);
        out.put("messages", messages);
        return out;
    }

    @GetMapping("/{id}/messages")
    public Map<String, Object> getMessages(HttpServletRequest req, @PathVariable long id) {
        Map<String, Object> session = requireSessionAccess(req, id);
        boolean handled = session.get("handled") instanceof Number n && n.intValue() == 1;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session_id", id);
        out.put("handled", handled);
        out.put("messages", loadMessages(id));
        return out;
    }

    @PostMapping("/{id}/messages")
    public Map<String, Object> postMessage(HttpServletRequest req, @PathVariable long id,
                                           @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> session = requireSessionAccess(req, id);
        boolean handled = session.get("handled") instanceof Number n && n.intValue() == 1;
        if (handled) {
            throw BizException.badRequest("本次人工会话已结束，无法继续发送消息");
        }
        String content = body != null ? String.valueOf(body.getOrDefault("content", "")).trim() : "";
        if (content.isEmpty()) {
            throw BizException.badRequest("消息内容不能为空");
        }
        Long userId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        String senderRole = ("SERVICE".equals(role) || "ADMIN".equals(role)) ? "SERVICE" : "USER";
        String senderName = resolveUserName(userId, "SERVICE".equals(senderRole) ? "平台客服" : "用户");

        KeyHolder kh = new GeneratedKeyHolder();
        db.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setLong(1, id);
            ps.setString(2, senderRole);
            ps.setString(3, senderName);
            ps.setString(4, content);
            return ps;
        }, kh);
        long msgId = kh.getKey() != null ? kh.getKey().longValue() : 0L;

        Map<String, Object> msg = new LinkedHashMap<>();
        msg.put("id", msgId);
        msg.put("session_id", id);
        msg.put("sender_role", senderRole);
        msg.put("sender_name", senderName);
        msg.put("content", content);
        return msg;
    }

    @PatchMapping("/{id}/close")
    public Map<String, Object> closeSession(HttpServletRequest req, @PathVariable long id,
                                            @RequestBody(required = false) Map<String, Object> body) {
        String note = body != null ? String.valueOf(body.getOrDefault("reply_note", "")).trim() : "";
        List<Map<String, Object>> rows = db.queryForList("SELECT id, handled FROM t_chat_session WHERE id=?", id);
        if (rows.isEmpty()) {
            throw BizException.notFound("求助会话不存在");
        }
        boolean alreadyHandled = rows.get(0).get("handled") instanceof Number n && n.intValue() == 1;
        if (!alreadyHandled) {
            String finalNote = note.isEmpty() ? "客服已完成在线接待并结束会话" : note;
            db.update("UPDATE t_chat_session SET handled=1, reply_note=? WHERE id=?", finalNote, id);
            db.update(
                "INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                id, "SYSTEM", "系统提示", "本次人工会话已结束，已为您恢复智能客服模式。"
            );
        }
        return Map.of("success", true, "id", id, "handled", true);
    }

    @PatchMapping("/{id}/handle")
    public Map<String, Object> handle(HttpServletRequest req, @PathVariable long id,
                                      @RequestBody(required = false) Map<String, Object> body) {
        String note = body != null ? String.valueOf(body.getOrDefault("reply_note", "")).trim() : "";
        if (!note.isEmpty()) {
            Long userId = (Long) req.getAttribute("userId");
            String senderName = resolveUserName(userId, "平台客服");
            db.update(
                "INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                id, "SERVICE", senderName, note
            );
        }
        return closeSession(req, id, body);
    }

    private Map<String, Object> requireSessionAccess(HttpServletRequest req, long sessionId) {
        List<Map<String, Object>> rows = db.queryForList(
            "SELECT id, user_id, handled, handoff_human FROM t_chat_session WHERE id=?", sessionId
        );
        if (rows.isEmpty()) {
            throw BizException.notFound("求助会话不存在");
        }
        Map<String, Object> session = rows.get(0);
        Long currentUserId = (Long) req.getAttribute("userId");
        String role = String.valueOf(req.getAttribute("role"));
        long ownerId = ((Number) session.get("user_id")).longValue();
        boolean isStaff = "SERVICE".equals(role) || "ADMIN".equals(role);
        if (!isStaff && (currentUserId == null || ownerId != currentUserId)) {
            throw BizException.forbidden("无权访问该人工会话");
        }
        return session;
    }

    private List<Map<String, Object>> loadMessages(long sessionId) {
        return db.queryForList(
            "SELECT id, session_id, sender_role, sender_name, content, created_at " +
            "FROM t_chat_message WHERE session_id=? ORDER BY id ASC",
            sessionId
        );
    }

    private String resolveUserName(Long userId, String fallback) {
        if (userId == null) return fallback;
        List<Map<String, Object>> rows = db.queryForList(
            "SELECT COALESCE(NULLIF(real_name,''), username) AS uname FROM t_user WHERE id=?", userId
        );
        return rows.isEmpty() ? fallback : String.valueOf(rows.get(0).get("uname"));
    }
}
