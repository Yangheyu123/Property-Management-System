package com.example.spms.controller;

import com.example.spms.common.PageResult;
import com.example.spms.common.Result;
import com.example.spms.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

@RestController
@RequestMapping("/api/v1")
public class CrudController {
    private final NamedParameterJdbcTemplate namedJdbcTemplate;
    private final JdbcTemplate jdbcTemplate;
    private final Map<String, TableMeta> tables;

    public CrudController(NamedParameterJdbcTemplate namedJdbcTemplate, JdbcTemplate jdbcTemplate) {
        this.namedJdbcTemplate = namedJdbcTemplate;
        this.jdbcTemplate = jdbcTemplate;
        this.tables = createTables();
    }

    @GetMapping("/{resource}")
    public Result<PageResult> list(@PathVariable String resource,
                                   @RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam Map<String, String> params) {
        TableMeta table = table(resource);
        int current = Math.max(page, 1);
        int pageSize = Math.min(Math.max(size, 1), 100);
        MapSqlParameterSource sqlParams = new MapSqlParameterSource();
        String where = buildWhere(table, keyword, params, sqlParams);

        Long total = namedJdbcTemplate.queryForObject(
                "select count(*) from " + table.tableName + " " + table.alias + where,
                sqlParams,
                Long.class);
        sqlParams.addValue("limit", pageSize);
        sqlParams.addValue("offset", (current - 1) * pageSize);
        List<Map<String, Object>> rows = namedJdbcTemplate.queryForList(
                table.selectSql + where + " order by " + table.orderBy + " limit :limit offset :offset",
                sqlParams);
        return Result.success(new PageResult(total == null ? 0 : total, current, pageSize, rows));
    }

    @GetMapping("/{resource}/{id}")
    public Result<Map<String, Object>> get(@PathVariable String resource, @PathVariable Long id) {
        TableMeta table = table(resource);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                table.selectSql + " where " + table.alias + ".id = ? and " + table.alias + ".is_deleted = 0", id);
        if (rows.isEmpty()) {
            throw new ApiException(404, "数据不存在");
        }
        return Result.success(rows.get(0));
    }

    @PostMapping("/{resource}")
    public Result<Map<String, Object>> create(@PathVariable String resource,
                                              @RequestBody Map<String, Object> body) {
        TableMeta table = table(resource);
        Map<String, Object> data = sanitize(table, body, false);
        if (data.isEmpty()) {
            throw new ApiException(400, "提交数据不能为空");
        }
        StringJoiner columns = new StringJoiner(", ");
        StringJoiner values = new StringJoiner(", ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        data.forEach((key, value) -> {
            columns.add(key);
            values.add(":" + key);
            params.addValue(key, value);
        });
        namedJdbcTemplate.update(
                "insert into " + table.tableName + "(" + columns + ") values (" + values + ")",
                params);
        Long id = jdbcTemplate.queryForObject("select max(id) from " + table.tableName, Long.class);
        return get(resource, id == null ? 0 : id);
    }

    @PutMapping("/{resource}/{id}")
    public Result<Map<String, Object>> update(@PathVariable String resource,
                                              @PathVariable Long id,
                                              @RequestBody Map<String, Object> body) {
        TableMeta table = table(resource);
        Map<String, Object> data = sanitize(table, body, true);
        if (data.isEmpty()) {
            throw new ApiException(400, "没有可更新字段");
        }
        StringJoiner sets = new StringJoiner(", ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        data.forEach((key, value) -> {
            sets.add(key + " = :" + key);
            params.addValue(key, value);
        });
        sets.add("update_time = current_timestamp");
        params.addValue("id", id);
        int count = namedJdbcTemplate.update(
                "update " + table.tableName + " set " + sets + " where id = :id and is_deleted = 0",
                params);
        if (count == 0) {
            throw new ApiException(404, "数据不存在");
        }
        return get(resource, id);
    }

    @DeleteMapping("/{resource}/{id}")
    public Result<Void> delete(@PathVariable String resource, @PathVariable Long id) {
        TableMeta table = table(resource);
        int count = jdbcTemplate.update(
                "update " + table.tableName + " set is_deleted = 1, update_time = current_timestamp where id = ?",
                id);
        if (count == 0) {
            throw new ApiException(404, "数据不存在");
        }
        return Result.success();
    }

    private String buildWhere(TableMeta table,
                              String keyword,
                              Map<String, String> params,
                              MapSqlParameterSource sqlParams) {
        List<String> clauses = new ArrayList<>();
        clauses.add(table.alias + ".is_deleted = 0");
        if (keyword != null && !keyword.isBlank() && !table.searchFields.isEmpty()) {
            List<String> likes = new ArrayList<>();
            for (String field : table.searchFields) {
                likes.add(table.alias + "." + field + " like :keyword");
            }
            clauses.add("(" + String.join(" or ", likes) + ")");
            sqlParams.addValue("keyword", "%" + keyword.trim() + "%");
        }
        for (String filter : table.filterFields) {
            String camel = toCamel(filter);
            String value = params.getOrDefault(filter, params.get(camel));
            if (value != null && !value.isBlank()) {
                clauses.add(table.alias + "." + filter + " = :" + filter);
                sqlParams.addValue(filter, value);
            }
        }
        return " where " + String.join(" and ", clauses);
    }

    private Map<String, Object> sanitize(TableMeta table, Map<String, Object> body, boolean update) {
        Map<String, Object> data = new LinkedHashMap<>();
        body.forEach((key, value) -> {
            String column = toSnake(key);
            if (table.writeFields.contains(column)) {
                data.put(column, value);
            }
        });
        if (!update && table.tableName.equals("sys_user") && !data.containsKey("password")) {
            data.put("password", "123456");
        }
        return data;
    }

    private TableMeta table(String resource) {
        TableMeta table = tables.get(resource);
        if (table == null) {
            throw new ApiException(404, "资源不存在：" + resource);
        }
        return table;
    }

    private Map<String, TableMeta> createTables() {
        Map<String, TableMeta> map = new LinkedHashMap<>();
        map.put("users", new TableMeta("sys_user", "u",
                "select u.id, u.username, u.nickname, u.phone, u.email, u.role_id, r.role_name, u.enabled, u.create_time, u.update_time from sys_user u left join sys_role r on r.id = u.role_id",
                "u.id desc",
                set("username", "nickname", "phone"),
                set("username", "password", "nickname", "phone", "email", "role_id", "enabled"),
                set("role_id", "enabled")));
        map.put("roles", new TableMeta("sys_role", "r",
                "select r.* from sys_role r",
                "r.id desc",
                set("role_code", "role_name"),
                set("role_code", "role_name", "description"),
                set()));
        map.put("communities", new TableMeta("biz_community", "c",
                "select c.* from biz_community c",
                "c.id desc",
                set("name", "address", "manager", "phone"),
                set("name", "address", "manager", "phone", "building_count"),
                set()));
        map.put("buildings", new TableMeta("biz_building", "b",
                "select b.*, c.name as community_name from biz_building b left join biz_community c on c.id = b.community_id",
                "b.id desc",
                set("name"),
                set("community_id", "name", "floors", "unit_count"),
                set("community_id")));
        map.put("houses", new TableMeta("biz_house", "h",
                "select h.*, b.name as building_name, c.name as community_name from biz_house h left join biz_building b on b.id = h.building_id left join biz_community c on c.id = b.community_id",
                "h.id desc",
                set("room_no", "status"),
                set("building_id", "room_no", "area", "status"),
                set("building_id", "status")));
        map.put("owners", new TableMeta("biz_owner", "o",
                "select o.* from biz_owner o",
                "o.id desc",
                set("name", "phone", "id_card"),
                set("name", "phone", "id_card", "gender"),
                set("gender")));
        map.put("owner-houses", new TableMeta("biz_owner_house", "oh",
                "select oh.*, o.name as owner_name, h.room_no as room_no from biz_owner_house oh left join biz_owner o on o.id = oh.owner_id left join biz_house h on h.id = oh.house_id",
                "oh.id desc",
                set("relation_type"),
                set("owner_id", "house_id", "relation_type"),
                set("owner_id", "house_id")));
        map.put("repairs", new TableMeta("biz_repair", "r",
                "select r.* from biz_repair r",
                "r.id desc",
                set("owner_name", "phone", "house_address", "category", "content", "handler"),
                set("owner_name", "phone", "house_address", "category", "content", "status", "handler", "appointment_time", "finish_time", "evaluate_score", "evaluate_content"),
                set("status", "category")));
        map.put("complaints", new TableMeta("biz_complaint", "c",
                "select c.* from biz_complaint c",
                "c.id desc",
                set("owner_name", "phone", "content", "reply", "handler"),
                set("owner_name", "phone", "content", "status", "reply", "handler"),
                set("status")));
        map.put("fee-items", new TableMeta("biz_fee_item", "f",
                "select f.* from biz_fee_item f",
                "f.id desc",
                set("name", "charge_type", "description"),
                set("name", "charge_type", "unit_price", "description", "enabled"),
                set("enabled")));
        map.put("bills", new TableMeta("biz_bill", "b",
                "select b.* from biz_bill b",
                "b.id desc",
                set("owner_name", "house_address", "fee_item", "bill_month"),
                set("owner_name", "house_address", "fee_item", "amount", "bill_month", "status", "due_date", "paid_time"),
                set("status", "bill_month")));
        map.put("payments", new TableMeta("biz_payment", "p",
                "select p.* from biz_payment p",
                "p.id desc",
                set("payer", "pay_method", "remark"),
                set("bill_id", "payer", "amount", "pay_method", "pay_time", "remark"),
                set("bill_id", "pay_method")));
        return map;
    }

    private Set<String> set(String... values) {
        return new LinkedHashSet<>(List.of(values));
    }

    private String toSnake(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (Character.isUpperCase(ch)) {
                builder.append('_').append(Character.toLowerCase(ch));
            } else {
                builder.append(ch);
            }
        }
        return builder.toString();
    }

    private String toCamel(String value) {
        StringBuilder builder = new StringBuilder();
        boolean upper = false;
        for (char ch : value.toCharArray()) {
            if (ch == '_') {
                upper = true;
            } else if (upper) {
                builder.append(Character.toUpperCase(ch));
                upper = false;
            } else {
                builder.append(ch);
            }
        }
        return builder.toString();
    }

    private record TableMeta(String tableName,
                             String alias,
                             String selectSql,
                             String orderBy,
                             Set<String> searchFields,
                             Set<String> writeFields,
                             Set<String> filterFields) {
    }
}
