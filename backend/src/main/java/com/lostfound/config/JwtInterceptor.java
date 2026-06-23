package com.lostfound.config;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.exception.BusinessException;
import com.lostfound.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        // 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 非控制器方法直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = extractToken(request);
        if (token == null) {
            throw new BusinessException(401, "未登录，请先登录");
        }

        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        } catch (MalformedJwtException | IllegalArgumentException e) {
            throw new BusinessException(401, "无效的登录凭证");
        }

        // 存入 request 属性，Controller 可通过 @RequestAttribute 获取
        request.setAttribute("userId", jwtUtil.getUserId(claims));
        request.setAttribute("username", jwtUtil.getUsername(claims));
        request.setAttribute("role", jwtUtil.getRole(claims));

        // 检查 @AdminRequired 注解（方法级别优先，其次类级别）
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        AdminRequired adminRequired = handlerMethod.getMethodAnnotation(AdminRequired.class);
        if (adminRequired == null) {
            adminRequired = handlerMethod.getBeanType().getAnnotation(AdminRequired.class);
        }
        if (adminRequired != null) {
            Integer role = jwtUtil.getRole(claims);
            if (role == null || role != 1) {
                throw new BusinessException(403, "权限不足，仅管理员可操作");
            }
        }

        return true;
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
