package com.example.inventory_app.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 未ログインなら /login に強制リダイレクト。
 * さらに動的ページへは no-store を付与して履歴復元（bfcache）を抑止。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        String uri = req.getRequestURI();

        boolean isStatic = uri.startsWith("/styles")
                || uri.startsWith("/js")
                || uri.startsWith("/images")
                || uri.equals("/favicon.ico")
                || uri.startsWith("/error");

        // 動的ページはキャッシュ禁止（bfcache対策）
        if (!isStatic) {
            res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            res.addHeader("Cache-Control", "post-check=0, pre-check=0"); // 古い互換系
            res.setHeader("Pragma", "no-cache");
            res.setDateHeader("Expires", 0);
        }

        // ログイン/ログアウト/静的は素通し
        if (uri.startsWith("/login") || uri.startsWith("/logout") || isStatic) {
            return true;
        }

        HttpSession session = req.getSession(false);
        boolean loggedIn = (session != null) && Boolean.TRUE.equals(session.getAttribute("LOGIN_OK"));
        System.out.println("[INTC] uri=" + uri + " loggedIn=" + loggedIn);

        if (!loggedIn) {
            res.sendRedirect("/login");
            return false;
        }
        return true;
    }
}
