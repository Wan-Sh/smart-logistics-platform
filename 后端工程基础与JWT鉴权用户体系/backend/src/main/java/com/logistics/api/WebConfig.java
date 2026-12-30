package com.logistics.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final JwtAuthFilter filter;

    public WebConfig(JwtAuthFilter filter) {
        this.filter = filter;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
                if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
                    return true;
                }
                String p = req.getRequestURI();
                String method = req.getMethod();
                if (p.startsWith("/api/auth")
                        || p.equals("/api/ai/health")
                        || p.equals("/api/ai/cities")
                        || p.equals("/api/ai/benchmarks")
                        || p.startsWith("/error")) {
                    return true;
                }
                if (Boolean.TRUE.equals(req.getAttribute("frozen"))) {
                    writeJson(res, 401, "账号已被冻结，请联系平台管理员");
                    return false;
                }
                if (!Boolean.TRUE.equals(req.getAttribute("authenticated"))) {
                    writeJson(res, 401, "未登录或登录已过期，请重新登录");
                    return false;
                }
                String role = String.valueOf(req.getAttribute("role"));
                // Admin-only routes
                boolean adminOnly = p.startsWith("/api/users")
                        || p.startsWith("/api/stats")
                        || p.startsWith("/api/llm-config")
                        || (p.startsWith("/api/kb") && !"GET".equalsIgnoreCase(method))
                        || p.equals("/api/orders/close-timeout");
                if (adminOnly && !"ADMIN".equals(role)) {
                    writeJson(res, 403, "权限不足，仅管理员可执行此操作");
                    return false;
                }
                // Service or Admin routes (claims arbitration, review callback, human handoff list & close)
                boolean serviceOrAdmin = (p.startsWith("/api/claims") && "PATCH".equalsIgnoreCase(method))
                        || (p.startsWith("/api/reviews") && "PATCH".equalsIgnoreCase(method))
                        || (p.equals("/api/chat-sessions") && "GET".equalsIgnoreCase(method))
                        || (p.startsWith("/api/chat-sessions/") && "PATCH".equalsIgnoreCase(method));
                if (serviceOrAdmin && !"SERVICE".equals(role) && !"ADMIN".equals(role)) {
                    writeJson(res, 403, "权限不足，仅客服或管理员可执行此操作");
                    return false;
                }
                return true;
            }
        });
    }

    private static void writeJson(HttpServletResponse res, int status, String msg) throws Exception {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"success\":false,\"code\":" + status + ",\"message\":\"" + msg + "\"}");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins("*").allowedMethods("*").allowedHeaders("*");
    }
}
