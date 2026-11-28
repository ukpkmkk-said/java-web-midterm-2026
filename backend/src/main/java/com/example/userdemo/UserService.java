package com.example.userdemo;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class UserService {
    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public UserService(UserRepository repository) { this.repository = repository; }
    public String register(String username, String password, String nickname) {
        if (username == null || !username.matches("[a-zA-Z0-9_]{3,30}")) return "登录名须为 3-30 位字母、数字或下划线";
        if (password == null || password.length() < 6 || password.length() > 32) return "密码须为 6-32 位";
        if (nickname == null || nickname.isBlank() || nickname.trim().length() > 30) return "昵称不能为空且不能超过 30 字";
        try {
            // BCrypt 每次编码都会生成随机盐，数据库只保存哈希值。
            repository.insert(username, encoder.encode(password), nickname.trim());
            return null;
        } catch (DuplicateKeyException e) { return "登录名已存在"; }
    }
    public UserRepository.User login(String username, String password) {
        if (username == null || password == null || password.length() > 32) return null;
        var user = repository.findByName(username);
        return user != null && encoder.matches(password, user.passwordHash()) ? user : null;
    }
    public UserRepository.User find(String name) { return repository.findByName(name); }
}
