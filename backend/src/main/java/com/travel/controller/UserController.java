package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.Report;
import com.travel.entity.User;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.ReportMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;
    private final ReportMapper reportMapper;
    private final AttractionMapper attractionMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo() {
        User current = getCurrentUser();
        return Result.success(current);
    }

    /**
     * 更新当前用户的基础信息（邮箱、电话、头像等）
     */
    @PutMapping("/info")
    public Result<User> updateUserInfo(@RequestBody UpdateUserInfoDTO dto) {
        User current = getCurrentUser();

        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", current.getId());

        User update = new User();
        update.setId(current.getId());
        if (dto.getEmail() != null) {
            update.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            update.setPhone(dto.getPhone());
        }
        if (dto.getAvatar() != null) {
            update.setAvatar(dto.getAvatar());
        }

        userMapper.update(update, wrapper);

        // 返回最新数据
        User refreshed = userMapper.selectById(current.getId());
        return Result.success("更新成功", refreshed);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@Valid @RequestBody UpdatePasswordDTO dto) {
        User current = getCurrentUser();
        if (!passwordEncoder.matches(dto.getOldPassword(), current.getPassword())) {
            return Result.error("原密码不正确");
        }

        User update = new User();
        update.setId(current.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(update);

        return Result.success("密码修改成功", null);
    }

    /**
     * 提交举报
     */
    @PostMapping("/report")
    public Result<?> submitReport(@Valid @RequestBody SubmitReportDTO dto) {
        User current = getCurrentUser();
        if ("banned".equalsIgnoreCase(current.getStatus())) {
            return Result.error("账号已被封禁");
        }
        Report report = new Report();
        report.setReporterId(current.getId());
        report.setSourceType(dto.getSourceType());
        report.setSourceId(dto.getSourceId());
        report.setReason(dto.getReason());
        report.setStatus("pending");
        report.setCreateTime(LocalDateTime.now());
        reportMapper.insert(report);
        return Result.success("举报已提交，管理员将尽快处理");
    }

    /**
     * 路线规划：优化景点参观顺序
     */
    @PostMapping("/plan/optimize")
    public Result<PlanResultVO> optimizeRoute(@RequestBody PlanOptimizeRequest req) {
        if (req.getAttractionIds() == null || req.getAttractionIds().isEmpty()) {
            return Result.error("请至少选择1个景点");
        }
        List<Attraction> attractions = new ArrayList<>();
        for (Long id : req.getAttractionIds()) {
            Attraction a = attractionMapper.selectById(id);
            if (a != null && a.getLatitude() != null && a.getLongitude() != null) {
                attractions.add(a);
            }
        }
        if (attractions.isEmpty()) {
            return Result.error("所选景点暂无坐标数据，无法规划路线");
        }
        List<Attraction> ordered = nearestNeighborTsp(attractions);
        List<WaypointVO> waypoints = new ArrayList<>();
        double totalDist = 0;
        for (int i = 0; i < ordered.size(); i++) {
            Attraction a = ordered.get(i);
            WaypointVO wp = new WaypointVO();
            wp.setOrder(i + 1);
            wp.setAttractionId(a.getId());
            wp.setName(a.getName());
            wp.setLocation(a.getLocation());
            wp.setLatitude(a.getLatitude());
            wp.setLongitude(a.getLongitude());
            if (i > 0) {
                Attraction prev = ordered.get(i - 1);
                totalDist += haversine(prev.getLatitude(), prev.getLongitude(), a.getLatitude(), a.getLongitude());
            }
            waypoints.add(wp);
        }
        PlanResultVO result = new PlanResultVO();
        result.setWaypoints(waypoints);
        result.setTotalDistanceKm(Math.round(totalDist * 100.0) / 100.0);
        return Result.success(result);
    }

    private List<Attraction> nearestNeighborTsp(List<Attraction> attractions) {
        if (attractions.size() <= 1) return new ArrayList<>(attractions);
        List<Attraction> result = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        Attraction current = attractions.get(0);
        result.add(current);
        visited.add(current.getId());
        while (visited.size() < attractions.size()) {
            Attraction nearest = null;
            double minDist = Double.MAX_VALUE;
            for (Attraction a : attractions) {
                if (visited.contains(a.getId())) continue;
                double d = haversine(current.getLatitude(), current.getLongitude(), a.getLatitude(), a.getLongitude());
                if (d < minDist) {
                    minDist = d;
                    nearest = a;
                }
            }
            if (nearest == null) break;
            result.add(nearest);
            visited.add(nearest.getId());
            current = nearest;
        }
        return result;
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * 上传并更新当前用户头像
     */
    @PostMapping("/avatar")
    public Result<User> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        User current = getCurrentUser();

        // 基础上传目录
        String baseDir = uploadPath;
        if (!baseDir.endsWith(File.separator)) {
            baseDir = baseDir + File.separator;
        }
        // 子目录 avatars
        String avatarDirPath = baseDir + "avatars" + File.separator;
        File avatarDir = new File(avatarDirPath);
        if (!avatarDir.exists()) {
            avatarDir.mkdirs();
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dest = new File(avatarDir, newFileName);

        // 保存文件
        file.transferTo(dest);

        // 构造对外访问 URL，例如 /uploads/avatars/xxx.jpg
        String avatarUrl = "/uploads/avatars/" + newFileName;

        // 更新用户头像
        User update = new User();
        update.setId(current.getId());
        update.setAvatar(avatarUrl);
        update.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(update);

        User refreshed = userMapper.selectById(current.getId());
        return Result.success("头像更新成功", refreshed);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("未登录或登录已过期");
        }
        String username = authentication.getName();
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user;
    }

    @Data
    public static class UpdateUserInfoDTO {
        private String email;
        private String phone;
        private String avatar;
    }

    @Data
    public static class UpdatePasswordDTO {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;

        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }

    @Data
    public static class SubmitReportDTO {
        @NotBlank(message = "来源类型不能为空")
        private String sourceType;
        @NotNull(message = "举报对象ID不能为空")
        private Long sourceId;
        private String reason;
    }

    @Data
    public static class PlanOptimizeRequest {
        private List<Long> attractionIds;
    }

    @Data
    public static class PlanResultVO {
        private List<WaypointVO> waypoints;
        private Double totalDistanceKm;
    }

    @Data
    public static class WaypointVO {
        private Integer order;
        private Long attractionId;
        private String name;
        private String location;
        private Double latitude;
        private Double longitude;
    }
}

