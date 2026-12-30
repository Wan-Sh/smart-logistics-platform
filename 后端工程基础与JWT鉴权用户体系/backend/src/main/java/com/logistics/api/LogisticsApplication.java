package com.logistics.api;

import com.logistics.api.common.PasswordUtil;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

@SpringBootApplication
@MapperScan("com.logistics.api.mapper")
public class LogisticsApplication {
    public static void main(String[] args) {
        SpringApplication.run(LogisticsApplication.class, args);
    }

    /**
     * Ensure seed demo accounts always have genuine BCryptPasswordEncoder hashes
     * and schema extensions for SERVICE handoff handling exist on startup.
     */
    @Bean
    ApplicationRunner seedBcryptInitializer(JdbcTemplate db, LlmConfigController llmConfigController) {
        return args -> {
            // Ensure t_sys_config table exists for runtime LLM configuration
            try {
                db.execute(
                    "CREATE TABLE IF NOT EXISTS t_sys_config (" +
                    "config_key VARCHAR(64) PRIMARY KEY, " +
                    "config_value TEXT, " +
                    "updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
                );
            } catch (Exception ignored) {}
            // Sync any saved LLM config to ai-service on startup
            try { llmConfigController.syncStoredConfigToAiService(); } catch (Exception ignored) {}

            // Ensure t_chat_session has handled & reply_note columns for existing volumes
            try { db.execute("ALTER TABLE t_chat_session ADD COLUMN handled TINYINT NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
            try { db.execute("ALTER TABLE t_chat_session ADD COLUMN reply_note VARCHAR(500) DEFAULT ''"); } catch (Exception ignored) {}

            // Ensure t_chat_message table exists for multi-turn human customer service chat
            try {
                db.execute(
                    "CREATE TABLE IF NOT EXISTS t_chat_message (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                    "session_id BIGINT NOT NULL, " +
                    "sender_role VARCHAR(20) NOT NULL, " +
                    "sender_name VARCHAR(100) DEFAULT '', " +
                    "content TEXT NOT NULL, " +
                    "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                    "KEY idx_session (session_id, id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
                );
            } catch (Exception ignored) {}

            // Ensure t_order supports 3-decimal precision for KG / cm³ unit conversions
            try { db.execute("ALTER TABLE t_order MODIFY COLUMN weight DECIMAL(10,3) NOT NULL DEFAULT 3.000 COMMENT '重量(吨)'"); } catch (Exception ignored) {}
            try { db.execute("ALTER TABLE t_order MODIFY COLUMN volume DECIMAL(10,3) NOT NULL DEFAULT 10.000 COMMENT '体积(m3)'"); } catch (Exception ignored) {}

            // Ensure trg_order_insert_log trigger exists so every newly created order writes an initial WAITING log
            try {
                Integer trgCnt = db.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA = DATABASE() AND TRIGGER_NAME = 'trg_order_insert_log'",
                    Integer.class
                );
                if (trgCnt == null || trgCnt == 0) {
                    db.execute(
                        "CREATE TRIGGER trg_order_insert_log AFTER INSERT ON t_order FOR EACH ROW " +
                        "INSERT INTO t_order_log (order_id, old_state, new_state, operator_id, remark, created_at) " +
                        "VALUES (NEW.id, NULL, NEW.state, NEW.shipper_id, COALESCE(NULLIF(NEW.remark, ''), '货主发布货源，等待司机报价'), NEW.created_at)"
                    );
                }
            } catch (Exception ignored) {}

            // Backfill initial demo t_wallet_log rows on existing volumes if table is empty and demo orders exist
            try {
                Integer wlCnt = db.queryForObject("SELECT COUNT(*) FROM t_wallet_log", Integer.class);
                Integer demoOrdCnt = db.queryForObject(
                    "SELECT COUNT(*) FROM t_order WHERE id IN (3, 4, 6, 7, 8) AND order_no IN ('SL202612270003','SL202612260004','SL202612280006','SL202612290007','SL202612290008')",
                    Integer.class
                );
                if ((wlCnt == null || wlCnt == 0) && demoOrdCnt != null && demoOrdCnt == 5) {
                    db.execute(
                        "INSERT IGNORE INTO t_wallet_log (id, user_id, order_id, action, amount, balance_before, balance_after, remark, created_at) VALUES " +
                        "(1, 2, 4, 'ESCROW_FREEZE', -4550.00, 69400.00, 64850.00, '选定司机托管运费：SL202612260004', DATE_SUB(NOW(), INTERVAL 70 HOUR)), " +
                        "(2, 5, 4, 'ESCROW_SETTLE',  4550.00,  4850.00,  9400.00, '运单完成结算运费：SL202612260004', DATE_SUB(NOW(), INTERVAL 40 HOUR)), " +
                        "(3, 2, 3, 'ESCROW_FREEZE', -3150.00, 64850.00, 61700.00, '选定司机托管运费：SL202612270003', DATE_SUB(NOW(), INTERVAL 46 HOUR)), " +
                        "(4, 3, 3, 'ESCROW_SETTLE',  3150.00,  9350.00, 12500.00, '运单完成结算运费：SL202612270003', DATE_SUB(NOW(), INTERVAL 24 HOUR)), " +
                        "(5, 2, 6, 'ESCROW_FREEZE', -4200.00, 61700.00, 57500.00, '选定司机托管运费：SL202612280006', DATE_SUB(NOW(), INTERVAL 7 HOUR)), " +
                        "(6, 2, 7, 'ESCROW_FREEZE', -3600.00, 57500.00, 53900.00, '选定司机托管运费：SL202612290007', DATE_SUB(NOW(), INTERVAL 4 HOUR)), " +
                        "(7, 2, 8, 'ESCROW_FREEZE', -3900.00, 53900.00, 50000.00, '选定司机托管运费：SL202612290008', DATE_SUB(NOW(), INTERVAL 17 HOUR))"
                    );
                }
            } catch (Exception ignored) {}

            // Ensure service01 account exists
            Integer svcCnt = db.queryForObject("SELECT COUNT(*) FROM t_user WHERE username='service01'", Integer.class);
            if (svcCnt == null || svcCnt == 0) {
                db.update(
                        "INSERT INTO t_user (username, password_hash, real_name, phone, address, common_goods, role, status, credit_score, wallet_balance) " +
                        "VALUES ('service01', ?, '李四', '13800000006', '上海市浦东新区客服中心', '', 'SERVICE', 1, 100.00, 0.00)",
                        PasswordUtil.hash("123456")
                );
            }

            // Ensure at least one pending handoff demo record exists if table has none
            Integer hCnt = db.queryForObject("SELECT COUNT(*) FROM t_chat_session WHERE handoff_human=1", Integer.class);
            if (hCnt == null || hCnt == 0) {
                db.update(
                        "INSERT INTO t_chat_session (user_id, question, answer, citations, source, handoff_human, handled, reply_note) " +
                        "VALUES (2, '这笔冷链运单出现温控异常我想转人工处理', '已为您转接平台人工客服，客服专员将尽快核实并联系您处理。', '', 'handoff_rule', 1, 0, '')"
                );
            }

            // Backfill initial t_chat_message rows for any handoff sessions that have no messages yet
            try {
                List<Map<String, Object>> emptySessions = db.queryForList(
                    "SELECT c.id, c.question, c.handled, c.reply_note, COALESCE(u.real_name, u.username, '用户') AS uname " +
                    "FROM t_chat_session c LEFT JOIN t_user u ON u.id = c.user_id " +
                    "WHERE c.handoff_human = 1 AND NOT EXISTS (SELECT 1 FROM t_chat_message m WHERE m.session_id = c.id)"
                );
                for (Map<String, Object> s : emptySessions) {
                    long sid = ((Number) s.get("id")).longValue();
                    String q = String.valueOf(s.getOrDefault("question", ""));
                    String uname = String.valueOf(s.getOrDefault("uname", "用户"));
                    db.update("INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                            sid, "USER", uname, q);
                    db.update("INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                            sid, "SYSTEM", "系统提示", "已为您转接平台人工客服，您可继续补充说明，客服专员接入后将实时回复。");
                    int handled = s.get("handled") instanceof Number n ? n.intValue() : 0;
                    String note = String.valueOf(s.getOrDefault("reply_note", "")).trim();
                    if (handled == 1 && !note.isEmpty()) {
                        db.update("INSERT INTO t_chat_message(session_id, sender_role, sender_name, content) VALUES(?,?,?,?)",
                                sid, "SERVICE", "平台客服", note);
                    }
                }
            } catch (Exception ignored) {}

            Map<String, String> seeds = Map.of(
                    "admin", "admin123",
                    "shipper01", "123456",
                    "driver01", "123456",
                    "driver02", "123456",
                    "driver03", "123456",
                    "service01", "123456"
            );
            for (var entry : seeds.entrySet()) {
                List<Map<String, Object>> rows = db.queryForList(
                        "select id, password_hash from t_user where username=?", entry.getKey());
                if (!rows.isEmpty()) {
                    String currentHash = String.valueOf(rows.get(0).get("password_hash"));
                    if (!PasswordUtil.matches(entry.getValue(), currentHash)) {
                        db.update("update t_user set password_hash=? where username=?",
                                PasswordUtil.hash(entry.getValue()), entry.getKey());
                    }
                }
            }
        };
    }
}
