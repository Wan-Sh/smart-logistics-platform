package com.logistics.api;

import com.logistics.api.common.BizException;
import com.logistics.api.service.IAiService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/llm-config")
@CrossOrigin
public class LlmConfigController {
    private static final String KEY_ENABLED = "llm_enabled";
    private static final String KEY_PROVIDER = "llm_provider";
    private static final String KEY_BASE_URL = "llm_base_url";
    private static final String KEY_MODEL = "llm_model";
    private static final String KEY_API_KEY = "llm_api_key";

    private final JdbcTemplate db;
    private final IAiService aiService;

    public LlmConfigController(JdbcTemplate db, IAiService aiService) {
        this.db = db;
        this.aiService = aiService;
    }

    @GetMapping
    public Map<String, Object> getConfig() {
        Map<String, String> cfg = loadRawConfig();
        String rawKey = cfg.getOrDefault(KEY_API_KEY, "");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("enabled", "true".equalsIgnoreCase(cfg.getOrDefault(KEY_ENABLED, "false")));
        out.put("provider", cfg.getOrDefault(KEY_PROVIDER, "deepseek"));
        out.put("base_url", cfg.getOrDefault(KEY_BASE_URL, "https://api.deepseek.com/v1"));
        out.put("model", cfg.getOrDefault(KEY_MODEL, "deepseek-chat"));
        out.put("has_api_key", !rawKey.isEmpty());
        out.put("api_key_masked", maskKey(rawKey));
        return out;
    }

    @PutMapping
    public Map<String, Object> saveConfig(@RequestBody Map<String, Object> body) {
        boolean enabled = Boolean.TRUE.equals(body.get("enabled"));
        String provider = String.valueOf(body.getOrDefault("provider", "deepseek")).trim();
        String baseUrl = String.valueOf(body.getOrDefault("base_url", "")).trim();
        String model = String.valueOf(body.getOrDefault("model", "")).trim();
        String incomingKey = body.get("api_key") != null ? String.valueOf(body.get("api_key")).trim() : "";
        boolean clearKey = Boolean.TRUE.equals(body.get("clear_api_key"));

        if (baseUrl.isEmpty() || model.isEmpty()) {
            throw BizException.badRequest("请完整填写接口地址和模型名称");
        }

        Map<String, String> existing = loadRawConfig();
        String finalKey;
        if (clearKey) {
            finalKey = "";
        } else if (!incomingKey.isEmpty()) {
            finalKey = incomingKey;
        } else {
            finalKey = existing.getOrDefault(KEY_API_KEY, "");
        }

        if (enabled && finalKey.isEmpty()) {
            throw BizException.badRequest("启用外部大模型前请填写 API 密钥");
        }

        upsert(KEY_ENABLED, String.valueOf(enabled));
        upsert(KEY_PROVIDER, provider.isEmpty() ? "custom" : provider);
        upsert(KEY_BASE_URL, baseUrl);
        upsert(KEY_MODEL, model);
        upsert(KEY_API_KEY, finalKey);

        pushToAiService(enabled, baseUrl, model, finalKey);

        Map<String, Object> res = new LinkedHashMap<>(getConfig());
        res.put("success", true);
        res.put("message", enabled ? "配置已保存并立即生效" : "配置已保存，外部大模型已关闭");
        return res;
    }

    @PostMapping("/test")
    public Map<String, Object> testConfig(@RequestBody(required = false) Map<String, Object> body) {
        Map<String, String> existing = loadRawConfig();
        String baseUrl = body != null && body.get("base_url") != null
                ? String.valueOf(body.get("base_url")).trim()
                : existing.getOrDefault(KEY_BASE_URL, "https://api.deepseek.com/v1");
        String model = body != null && body.get("model") != null
                ? String.valueOf(body.get("model")).trim()
                : existing.getOrDefault(KEY_MODEL, "deepseek-chat");
        String incomingKey = body != null && body.get("api_key") != null
                ? String.valueOf(body.get("api_key")).trim()
                : "";
        String useKey = !incomingKey.isEmpty() ? incomingKey : existing.getOrDefault(KEY_API_KEY, "");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("base_url", baseUrl);
        payload.put("model", model);
        payload.put("api_key", useKey);
        return aiService.invoke("llm-test", payload);
    }

    public void syncStoredConfigToAiService() {
        Map<String, String> cfg = loadRawConfig();
        if (cfg.isEmpty()) return;
        boolean enabled = "true".equalsIgnoreCase(cfg.getOrDefault(KEY_ENABLED, "false"));
        String baseUrl = cfg.getOrDefault(KEY_BASE_URL, "https://api.deepseek.com/v1");
        String model = cfg.getOrDefault(KEY_MODEL, "deepseek-chat");
        String apiKey = cfg.getOrDefault(KEY_API_KEY, "");
        pushToAiService(enabled, baseUrl, model, apiKey);
    }

    private void pushToAiService(boolean enabled, String baseUrl, String model, String apiKey) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("enabled", enabled);
            payload.put("base_url", baseUrl);
            payload.put("model", model);
            payload.put("api_key", apiKey);
            aiService.invoke("llm-config", payload);
        } catch (Exception ignored) {}
    }

    private Map<String, String> loadRawConfig() {
        Map<String, String> map = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> rows = db.queryForList(
                "SELECT config_key, config_value FROM t_sys_config WHERE config_key LIKE 'llm_%'"
            );
            for (Map<String, Object> r : rows) {
                map.put(String.valueOf(r.get("config_key")), r.get("config_value") == null ? "" : String.valueOf(r.get("config_value")));
            }
        } catch (Exception ignored) {}
        return map;
    }

    private void upsert(String key, String value) {
        db.update(
            "INSERT INTO t_sys_config(config_key, config_value) VALUES(?, ?) " +
            "ON DUPLICATE KEY UPDATE config_value = VALUES(config_value)",
            key, value
        );
    }

    private static String maskKey(String key) {
        if (key == null || key.isEmpty()) return "";
        if (key.length() <= 8) return "****";
        return key.substring(0, 4) + "****" + key.substring(key.length() - 4);
    }
}
