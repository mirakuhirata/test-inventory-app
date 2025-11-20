package com.example.inventory_app.service;

import org.springframework.jdbc.core.JdbcTemplate;                     
import org.springframework.dao.EmptyResultDataAccessException;      
import org.springframework.stereotype.Service;                      

@Service
public class LoginService {

    private final JdbcTemplate jdbc;

    public LoginService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean authenticate(String username, String password) {
        try {
            // 予約語 user はバッククォートで囲む
            String dbPass = jdbc.queryForObject(
                "SELECT user_password FROM `user` WHERE user_name = ?",
                String.class, username
            );
            return password.equals(dbPass);
        } catch (EmptyResultDataAccessException e) {
            // ユーザーがいない
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
