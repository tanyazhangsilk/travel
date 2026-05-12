package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Supplier;
import com.travel.entity.User;
import com.travel.mapper.SupplierMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierMapper supplierMapper;
    private final UserMapper userMapper;

    /**
     * 提交供应商申请
     */
    @PostMapping("/apply")
    public Result<?> apply(@RequestBody SupplierApplyDTO dto) {
        User current = getCurrentUser();
        if (dto.getSupplierType() == null || !Arrays.asList("hotel", "attraction").contains(dto.getSupplierType())) {
            return Result.error("请选择供应商类型：酒店或景区");
        }
        if (dto.getSupplierName() == null || dto.getSupplierName().trim().isEmpty())
            return Result.error("请填写供应商名称");
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) return Result.error("请填写邮箱");
        if (dto.getWorkLocation() == null || dto.getWorkLocation().trim().isEmpty()) return Result.error("请填写工作地点");
        if (dto.getContactPerson() == null || dto.getContactPerson().trim().isEmpty()) return Result.error("请填写联系人");
        if (dto.getContactPhone() == null || dto.getContactPhone().trim().isEmpty()) return Result.error("请填写联系电话");

        Supplier s = new Supplier();
        s.setUserId(current.getId());
        s.setSupplierType(dto.getSupplierType());
        s.setSupplierName(dto.getSupplierName().trim());
        s.setEmail(dto.getEmail().trim());
        s.setWorkLocation(dto.getWorkLocation().trim());
        s.setContactPerson(dto.getContactPerson().trim());
        s.setContactPhone(dto.getContactPhone().trim());
        s.setAuditStatus("pending");
        s.setSupplierStatus("inactive");
        s.setCreateTime(LocalDateTime.now());
        s.setUpdateTime(LocalDateTime.now());
        supplierMapper.insert(s);
        return Result.success("申请已提交，请等待审核");
    }

    /**
     * 我的申请列表
     */
    @GetMapping("/my")
    public Result<List<SupplierVO>> myApplications() {
        User current = getCurrentUser();
        QueryWrapper<Supplier> q = new QueryWrapper<>();
        q.eq("user_id", current.getId()).orderByDesc("create_time");
        List<Supplier> list = supplierMapper.selectList(q);
        List<SupplierVO> voList = new ArrayList<>();
        for (Supplier s : list) {
            SupplierVO vo = new SupplierVO();
            vo.setId(s.getId());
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
        return Result.success(voList);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) throw new RuntimeException("未登录");
        User user = userMapper.selectByUsername(auth.getName());
        if (user == null) throw new RuntimeException("用户不存在");
        return user;
    }

    @Data
    public static class SupplierApplyDTO {
        private String supplierType; // hotel, attraction
        private String supplierName;
        private String email;
        private String workLocation;
        private String contactPerson;
        private String contactPhone;
    }

    @Data
    public static class SupplierVO {
        private Long id;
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
