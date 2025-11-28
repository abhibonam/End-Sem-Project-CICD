package com.naresh.loginapp.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> executeSelect(String query, Object... params) {
        if(params != null && params.length > 0) {
            return jdbcTemplate.queryForList(query, params);
        } else {
            return jdbcTemplate.queryForList(query);
        }
    }

    public int executeUpdate(String query, Object... params) {
        if(params != null && params.length > 0) {
            return jdbcTemplate.update(query, params);
        } else {
            return jdbcTemplate.update(query);
        }
    }
}
