package com.logistics.api;

import com.logistics.api.common.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Verifies HS256 JWT signature & expiry, then checks t_user.status=1 in real time
 * so frozen accounts are blocked immediately even with a previously issued token.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final JdbcTemplate db;

    public JwtAuthFilter(JwtUtil jwtUtil, JdbcTemplate db) {
        this.jwtUtil = jwtUtil;
        this.db = db;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7).trim();
            Map<String, Object> claims = jwtUtil.parseAndVerify(token);
            if (claims != null && claims.get("sub") instanceof Number num) {
                long userId = num.longValue();
                List<Map<String, Object>> rows = db.queryForList(
                        "select id, username, role, status from t_user where id=?", userId);
                if (!rows.isEmpty()) {
                    Map<String, Object> u = rows.get(0);
                    int status = u.get("status") instanceof Number n ? n.intValue() : 0;
                    if (status == 1) {
                        request.setAttribute("authenticated", true);
                        request.setAttribute("userId", userId);
                        request.setAttribute("username", String.valueOf(u.get("username")));
                        request.setAttribute("role", String.valueOf(u.get("role")));
                    } else {
                        request.setAttribute("frozen", true);
                    }
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
