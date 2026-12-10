package com.xquant.interceptor;

import com.xquant.common.context.LoginUser;
import com.xquant.common.context.UserContext;
import com.xquant.common.exception.BizException;
import com.xquant.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if (isAnonymous(path, method)) {
            return true;
        }
        String header = request.getHeader("Authorization");
        String token = header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
        LoginUser user = token == null ? null : jwtUtil.parse(token);
        if (user == null) {
            throw new BizException(401, "登录已失效，请重新登录");
        }
        if (path.startsWith("/api/admin") && !"ADMIN".equals(user.role())) {
            throw new BizException(403, "无权限访问");
        }
        UserContext.set(user);
        return true;
    }

    private boolean isAnonymous(String path, String method) {
        if ("/api/auth/login".equals(path) || "/api/auth/register".equals(path)) {
            return true;
        }
        // 前台友链申请：访客投递明信片与上传图标，无需登录
        if ("POST".equals(method) && ("/api/friends/apply".equals(path) || "/api/friends/apply/logo".equals(path))) {
            return true;
        }
        return "GET".equals(method) && (path.startsWith("/api/articles")
                || path.startsWith("/api/music")
                || path.startsWith("/api/gallery")
                || path.startsWith("/api/projects")
                || "/api/moments".equals(path)
                || "/api/friends".equals(path)
                || "/api/categories".equals(path)
                || "/api/tags".equals(path)
                || "/api/settings/hero".equals(path)
                || "/api/settings/theme".equals(path)
                || "/api/settings/author".equals(path)
                || "/api/settings/carousel".equals(path));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
