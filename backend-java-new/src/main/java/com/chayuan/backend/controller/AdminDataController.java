package com.chayuan.backend.controller;

import com.chayuan.backend.service.DataManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/data")
@RequiredArgsConstructor
public class AdminDataController {

    private final DataManagementService dataService;

    private static final Map<String, String> TABLE_MAP = new HashMap<>();
    static {
        TABLE_MAP.put("home", "home_data");
        TABLE_MAP.put("monitor", "monitor_data");
        TABLE_MAP.put("sales", "sales_data");
        TABLE_MAP.put("production", "production_data");
    }

    private String resolve(String page) {
        String table = TABLE_MAP.get(page);
        if (table == null) throw new IllegalArgumentException("Unknown page: " + page);
        return table;
    }

    @GetMapping("/{page}")
    public List<Map<String, Object>> list(
            @PathVariable String page,
            @RequestParam Map<String, String> allParams,
            @RequestParam(defaultValue = "0") int pageIndex,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Map<String, Object> filters = new HashMap<>();
        if (allParams != null) {
            for (Map.Entry<String, String> e : allParams.entrySet()) {
                String k = e.getKey();
                if ("pageIndex".equals(k) || "pageSize".equals(k)) continue;
                filters.put(k, e.getValue());
            }
        }
        return dataService.list(resolve(page), filters, pageIndex, pageSize);
    }

    @GetMapping("/{page}/{id}")
    public Map<String, Object> detail(@PathVariable String page, @PathVariable Integer id) {
        return dataService.getById(resolve(page), id);
    }

    @PostMapping("/{page}")
    public Map<String, Object> create(@PathVariable String page, @RequestBody Map<String, Object> payload) {
        int id = dataService.create(resolve(page), payload);
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", id);
        return resp;
    }

    @PutMapping("/{page}/{id}")
    public Map<String, Object> update(@PathVariable String page, @PathVariable Integer id, @RequestBody Map<String, Object> payload) {
        int rows = dataService.update(resolve(page), id, payload);
        Map<String, Object> resp = new HashMap<>();
        resp.put("updated", rows > 0);
        return resp;
    }

    @DeleteMapping("/{page}/{id}")
    public Map<String, Object> delete(@PathVariable String page, @PathVariable Integer id) {
        int rows = dataService.deleteById(resolve(page), id);
        Map<String, Object> resp = new HashMap<>();
        resp.put("deleted", rows > 0);
        return resp;
    }
}