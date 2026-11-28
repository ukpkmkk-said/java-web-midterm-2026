package com.example.userdemo;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }
    record RegisterRequest(String username, String password, String confirmPassword, String nickname) {}
    record LoginRequest(String username, String password) {}
    private ResponseEntity<?> error(int status, String message) { return ResponseEntity.status(status).body(Map.of("message", message)); }
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.password() == null || !req.password().equals(req.confirmPassword())) return error(400, "两次密码不一致");
        String message = service.register(req.username(), req.password(), req.nickname());
        return message == null ? ResponseEntity.ok(Map.of("message", "注册成功")) : error(400, message);
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        var user = service.login(req.username(), req.password());
        if (user == null) return error(401, "登录名或密码错误");
        // 清除旧会话，避免沿用登录前的会话标识。
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        request.getSession(true).setAttribute("username", user.username());
        return ResponseEntity.ok(Map.of("message", "登录成功"));
    }
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) return error(401, "请先登录");
        var user = service.find((String) session.getAttribute("username"));
        if (user == null) { session.invalidate(); return error(401, "请先登录"); }
        return ResponseEntity.ok(Map.of("username", user.username(), "nickname", user.nickname(), "createdAt", user.createdAt()));
    }
    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return Map.of("message", "已退出登录");
    }
}
