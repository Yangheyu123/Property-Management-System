package com.example.spms.controller;

import com.example.spms.common.Result;
import com.example.spms.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class WorkflowController {
    private final JdbcTemplate jdbcTemplate;

    public WorkflowController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PutMapping("/repairs/{id}/status")
    public Result<Void> updateRepairStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String status = required(body, "status");
        if (!status.matches("PENDING|ASSIGNED|PROCESSING|DONE|RATED")) {
            throw new ApiException(400, "报修状态不合法");
        }
        jdbcTemplate.update("""
                update biz_repair
                set status = ?, handler = coalesce(?, handler),
                    finish_time = case when ? in ('DONE', 'RATED') then current_timestamp else finish_time end,
                    update_time = current_timestamp
                where id = ? and is_deleted = 0
                """, status, body.get("handler"), status, id);
        return Result.success();
    }

    @PutMapping("/complaints/{id}/reply")
    public Result<Void> replyComplaint(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String reply = required(body, "reply");
        String handler = String.valueOf(body.getOrDefault("handler", "物业客服"));
        jdbcTemplate.update("""
                update biz_complaint
                set status = 'REPLIED', reply = ?, handler = ?, update_time = current_timestamp
                where id = ? and is_deleted = 0
                """, reply, handler, id);
        return Result.success();
    }

    @Transactional
    @PutMapping("/bills/{id}/pay")
    public Result<Void> payBill(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Map<String, Object> bill = jdbcTemplate.queryForMap(
                "select * from biz_bill where id = ? and is_deleted = 0", id);
        if ("PAID".equals(String.valueOf(bill.get("status")))) {
            throw new ApiException(400, "账单已缴费");
        }
        BigDecimal amount = body.get("amount") == null
                ? (BigDecimal) bill.get("amount")
                : new BigDecimal(String.valueOf(body.get("amount")));
        String payer = String.valueOf(body.getOrDefault("payer", bill.get("owner_name")));
        String method = String.valueOf(body.getOrDefault("payMethod", "线下登记"));
        jdbcTemplate.update("""
                insert into biz_payment(bill_id, payer, amount, pay_method, pay_time, remark)
                values (?, ?, ?, ?, ?, ?)
                """, id, payer, amount, method, LocalDateTime.now(), body.get("remark"));
        jdbcTemplate.update("""
                update biz_bill
                set status = 'PAID', paid_time = current_timestamp, update_time = current_timestamp
                where id = ? and is_deleted = 0
                """, id);
        return Result.success();
    }

    private String required(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || String.valueOf(value).isBlank()) {
            throw new ApiException(400, key + "不能为空");
        }
        return String.valueOf(value);
    }
}

// [bug-paging] fix: 修复工作流接口分页参数与字段映射
