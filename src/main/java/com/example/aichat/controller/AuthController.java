package com.example.aichat.controller;

import com.example.aichat.dto.AuthRequest;
import com.example.aichat.dto.AuthResponse;
import com.example.aichat.dto.MessageResponse;
import com.example.aichat.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private static final String SESSION_KEY = "loggedInUsername";

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public MessageResponse register(@Valid @RequestBody AuthRequest request) {
        authService.register(request);
        return new MessageResponse("注册成功");
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        AuthResponse resp = authService.login(request);
        // 登录成功，将用户名写入 Session（由后端管理，前端无感知）
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SESSION_KEY, resp.getUsername());
        session.setMaxInactiveInterval(86400);
        return resp;
    }

    @GetMapping("/me")
    public AuthResponse me(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new IllegalStateException("未登录");
        }
        String username = (String) session.getAttribute(SESSION_KEY);
        if (username == null) {
            throw new IllegalStateException("未登录");
        }
        return new AuthResponse(username);
    }

    @PostMapping("/logout")
    public MessageResponse logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return new MessageResponse("已退出");
    }
}