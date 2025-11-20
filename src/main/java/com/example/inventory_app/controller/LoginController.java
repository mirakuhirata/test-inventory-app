package com.example.inventory_app.controller;

import com.example.inventory_app.service.LoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    /** 
     * ログイン画面表示：
     * - ブラウザキャッシュを無効化
     * - /login に来た時点で強制ログアウト（戻る→進む対策）
     */
    @GetMapping("/login")
    public String showLogin(HttpServletRequest req, HttpServletResponse res) {
        // キャッシュ禁止
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        // 強制ログアウト
        HttpSession s = req.getSession(false);
        if (s != null) {
            try { s.invalidate(); } catch (IllegalStateException ignore) {}
        }
        return "login"; // templates/login.html
    }

    /**
     * ログイン処理：
     * - 認証OK → セッションID再発行 + LOGIN_OK 保存 → /products
     * - 認証NG → フラッシュメッセージ → /login
     */
    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          RedirectAttributes ra,
                          HttpServletRequest req) {

        boolean ok = loginService.authenticate(username, password);
        System.out.println("[AUTH] user=" + username + " ok=" + ok);

        if (!ok) {
            ra.addFlashAttribute("loginError", "ユーザー名またはパスワードが間違っています");
            return "redirect:/login";
        }

        // 旧セッション破棄 → 新セッション発行（固定化対策）
        HttpSession old = req.getSession(false);
        if (old != null) {
            try { old.invalidate(); } catch (IllegalStateException ignore) {}
        }
        HttpSession session = req.getSession(true);
        session.setAttribute("LOGIN_OK", true);

        return "redirect:/products";
    }

    /** 任意：明示的なログアウトエンドポイント */
    @GetMapping("/logout")
    public String logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) {
            try { s.invalidate(); } catch (IllegalStateException ignore) {}
        }
        return "redirect:/login";
    }
}
