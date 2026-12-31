package com.logistics.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AiServiceImpl implements IAiService {
    private final String baseUrl;
    private final RestTemplate http;

    public AiServiceImpl(@Value("${ai.service.url:http://localhost:8000}") String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
        rf.setConnectTimeout(4000);
        rf.setReadTimeout(15000);
        this.http = new RestTemplate(rf);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> health() {
        try {
            return http.getForObject(baseUrl + "/health", Map.class);
        } catch (Exception e) {
            return Map.of("status", "degraded", "service", "ai-service", "error", e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> cities() {
        return http.getForObject(baseUrl + "/ai/cities", Map.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> benchmarks() {
        try {
            return http.getForObject(baseUrl + "/ai/benchmarks", Map.class);
        } catch (Exception e) {
            return Map.of("status", "unavailable", "error", e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> invoke(String type, Map<String, Object> payload) {
        try {
            Map<String, Object> res = http.postForObject(baseUrl + "/ai/" + type, payload, Map.class);
            return res != null ? res : Map.of("fallback", true);
        } catch (Exception e) {
            return fallback(type, payload, e.getMessage());
        }
    }

    private Map<String, Object> fallback(String type, Map<String, Object> req, String err) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fallback", true);
        out.put("source", "backend_circuit_fallback");
        out.put("error", err);
        if ("pricing".equals(type)) {
            double w = req.get("weight") instanceof Number n ? n.doubleValue() : 3.0;
            double est = Math.max(300.0, 1800.0 + w * 280.0);
            out.put("price_low", Math.round(est * 0.9));
            out.put("price_mid", Math.round(est));
            out.put("price_high", Math.round(est * 1.15));
            out.put("distance_km", 800.0);
        } else if ("chat".equals(type)) {
            out.put("reply", "AI 服务暂时繁忙，请查看平台帮助中心或点击转人工客服。");
            out.put("handoff_human", true);
        } else if ("sentiment".equals(type)) {
            int score = req.get("score") instanceof Number n ? n.intValue() : 5;
            boolean neg = score <= 2;
            out.put("sentiment", neg ? "negative" : "positive");
            out.put("sentiment_score", neg ? 0.2 : 0.85);
            out.put("tags", neg ? java.util.List.of("待人工核查") : java.util.List.of("服务满意"));
            out.put("need_callback", neg);
        }
        return out;
    }
}
