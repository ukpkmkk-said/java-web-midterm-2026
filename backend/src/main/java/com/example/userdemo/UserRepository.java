package com.example.userdemo;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
@Repository
public class UserRepository {
    private final JdbcTemplate jdbc;
    public UserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public record User(long id, String username, String passwordHash, String nickname, String createdAt) {}
    public User findByName(String name) {
        List<User> users = jdbc.query("SELECT id, username, password_hash, nickname, created_at FROM app_user WHERE username = ?",
            (rs, n) -> new User(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"), rs.getString("nickname"), rs.getString("created_at")), name);
        return users.isEmpty() ? null : users.get(0);
    }
    public void insert(String name, String hash, String nickname) {
        jdbc.update("INSERT INTO app_user(username, password_hash, nickname) VALUES (?, ?, ?)", name, hash, nickname);
    }
}
