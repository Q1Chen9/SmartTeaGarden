package com.chayuan.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import java.time.LocalDateTime;
import com.chayuan.backend.entity.*;

@Service
@RequiredArgsConstructor
public class DataManagementService {
    private final JdbcService jdbcService;
    private final JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> list(String table, Map<String, Object> filters, int page, int size) {
        StringBuilder sql = new StringBuilder("SELECT * FROM " + table + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (filters != null) {
            for (Map.Entry<String, Object> e : filters.entrySet()) {
                String key = e.getKey();
                if ("pageIndex".equals(key) || "pageSize".equals(key)) continue; // 兜底忽略
                sql.append(" AND ").append(key).append(" = ?");
                params.add(e.getValue());
            }
        }
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(page * size);
        return jdbcService.queryForRows(sql.toString(), params.toArray());
    }

    public Map<String, Object> getById(String table, Integer id) {
        List<Map<String, Object>> list = jdbcService.queryForRows("SELECT * FROM " + table + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int deleteById(String table, Integer id) {
        int rows = jdbcTemplate.update("DELETE FROM " + table + " WHERE id = ?", id);
        // 如果表已空，则重置自增ID，从1重新开始
        if (rows > 0) {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
            if (count != null && count == 0) {
                jdbcTemplate.execute("ALTER TABLE " + table + " AUTO_INCREMENT = 1");
            }
        }
        return rows;
    }

    public int create(String table, Map<String, Object> payload) {
        StringBuilder cols = new StringBuilder();
        StringBuilder q = new StringBuilder();
        List<Object> params = new ArrayList<>();
        for (String k : payload.keySet()) {
            if (cols.length() > 0) { cols.append(","); q.append(","); }
            cols.append(k);
            q.append("?");
            params.add(payload.get(k));
        }
        String sql = "INSERT INTO " + table + " (" + cols + ") VALUES (" + q + ")";
        return jdbcService.insertAndReturnId(sql, params.toArray());
    }

    public int update(String table, Integer id, Map<String, Object> payload) {
        payload.put("updated_at", LocalDateTime.now());
        StringBuilder set = new StringBuilder();
        List<Object> params = new ArrayList<>();
        for (Map.Entry<String, Object> e : payload.entrySet()) {
            if (set.length() > 0) set.append(",");
            set.append(e.getKey()).append(" = ?");
            params.add(e.getValue());
        }
        params.add(id);
        String sql = "UPDATE " + table + " SET " + set + " WHERE id = ?";
        return jdbcTemplate.update(sql, params.toArray());
    }
}