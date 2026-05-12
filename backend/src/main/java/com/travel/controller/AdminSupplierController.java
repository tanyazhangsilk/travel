package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.Supplier;
import com.travel.entity.User;
import com.travel.mapper.SupplierMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/suppliers")
@RequiredArgsConstructor
public class AdminSupplierController {

    private final SupplierMapper supplierMapper;
    private final UserMapper userMapper;

    @GetMapping
    public Result<Map<String, Object>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String auditStatus) {
        Page<Supplier> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Supplier> q = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            q.and(w -> w.like("supplier_name", keyword)
                    .or().like("contact_person", keyword)
                    .or().like("email", keyword));
        }
        if (auditStatus != null && !auditStatus.trim().isEmpty()) {
            q.eq("audit_status", auditStatus);
        }
        q.orderByDesc("create_time");
        Page<Supplier> result = supplierMapper.selectPage(page, q);
        List<SupplierAdminVO> voList = new ArrayList<>();
        for (Supplier s : result.getRecords()) {
            SupplierAdminVO vo = new SupplierAdminVO();
            vo.setId(s.getId());
            vo.setUserId(s.getUserId());
            User u = userMapper.selectById(s.getUserId());
            vo.setUsername(u != null ? u.getUsername() : "-");
            vo.setSupplierType(s.getSupplierType());
            vo.setSupplierName(s.getSupplierName());
            vo.setEmail(s.getEmail());
            vo.setWorkLocation(s.getWorkLocation());
            vo.setContactPerson(s.getContactPerson());
            vo.setContactPhone(s.getContactPhone());
            vo.setAuditStatus(s.getAuditStatus());
            vo.setSupplierStatus(s.getSupplierStatus());
            vo.setCreateTime(s.getCreateTime());
            voList.add(vo);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", voList);
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @PutMapping("/{id}/audit")
    public Result<?> audit(@PathVariable Long id, @RequestBody AuditDTO dto) {
        Supplier s = supplierMapper.selectById(id);
        if (s == null) return Result.error("申请不存在");
        s.setAuditStatus(dto.getAuditStatus()); // approved, rejected
        if ("approved".equals(dto.getAuditStatus())) {
            s.setSupplierStatus("active");
        }
        s.setUpdateTime(LocalDateTime.now());
        supplierMapper.updateById(s);
        return Result.success("审核完成");
    }

    @Data
    public static class AuditDTO {
        private String auditStatus; // approved, rejected
    }

    @Data
    public static class SupplierAdminVO {
        private Long id;
        private Long userId;
        private String username;
        private String supplierType;
        private String supplierName;
        private String email;
        private String workLocation;
        private String contactPerson;
        private String contactPhone;
        private String auditStatus;
        private String supplierStatus;
        private LocalDateTime createTime;
    }
}
