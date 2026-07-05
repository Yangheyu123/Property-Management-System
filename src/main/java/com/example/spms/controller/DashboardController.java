package com.example.spms.controller;

import com.example.spms.common.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final JdbcTemplate jdbcTemplate;

    public DashboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        long houseCount = count("biz_house");
        long occupied = countWhere("biz_house", "status = 'OCCUPIED'");
        long repairCount = count("biz_repair");
        long pendingRepair = countWhere("biz_repair", "status <> 'DONE'");
        long billCount = count("biz_bill");
        long paidBill = countWhere("biz_bill", "status = 'PAID'");
        BigDecimal income = jdbcTemplate.queryForObject(
                "select coalesce(sum(amount), 0) from biz_payment where is_deleted = 0", BigDecimal.class);

        data.put("cards", List.of(
                card("房屋总数", houseCount, "套"),
                card("入住率", houseCount == 0 ? 0 : Math.round(occupied * 1000.0 / houseCount) / 10.0, "%"),
                card("待处理报修", pendingRepair, "单"),
                card("已收款", income, "元")
        ));
        data.put("repairStatus", jdbcTemplate.queryForList("""
                select status, count(*) as total
                from biz_repair
                where is_deleted = 0
                group by status
                order by status
                """));
        data.put("billStatus", List.of(
                Map.of("name", "已缴费", "value", paidBill),
                Map.of("name", "未缴费", "value", Math.max(0, billCount - paidBill))
        ));
        data.put("latestRepairs", jdbcTemplate.queryForList("""
                select id, owner_name, category, status, create_time
                from biz_repair
                where is_deleted = 0
                order by create_time desc
                limit 6
                """));
        return Result.success(data);
    }

    private Map<String, Object> card(String label, Object value, String unit) {
        return Map.of("label", label, "value", value, "unit", unit);
    }

    private long count(String table) {
        Long value = jdbcTemplate.queryForObject("select count(*) from " + table + " where is_deleted = 0", Long.class);
        return value == null ? 0 : value;
    }

    private long countWhere(String table, String where) {
        Long value = jdbcTemplate.queryForObject(
                "select count(*) from " + table + " where is_deleted = 0 and " + where, Long.class);
        return value == null ? 0 : value;
    }
}
