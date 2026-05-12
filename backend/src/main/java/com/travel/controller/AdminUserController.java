package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.User;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表（支持关键词搜索）
     */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like("username", keyword.trim())
                    .or().like("email", keyword.trim())
                    .or().like("phone", keyword.trim()));
        }

        Page<User> pageParam = new Page<>(page, size);
        Page<User> pageResult = userMapper.selectPage(pageParam, wrapper);

        // 返回时去掉密码
        pageResult.getRecords().forEach(u -> u.setPassword(null));

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageResult.getRecords());
        data.put("total", pageResult.getTotal());
        return Result.success(data);
    }

    /**
     * 管理员添加用户
     */
    @PostMapping
    public Result<UserVO> addUser(@Valid @RequestBody AddUserDTO dto) {
        if (userMapper.selectByUsername(dto.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole() != null ? dto.getRole() : "user");
        user.setStatus("active");
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        return Result.success("添加成功", toVO(user));
    }

    /**
     * 管理员更新用户信息（邮箱、手机、角色）
     */
    @PutMapping("/{id}")
    public Result<UserVO> updateUser(@PathVariable Long id, @RequestBody UpdateUserDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getRole() != null) user.setRole(dto.getRole());
        if (dto.getStatus() != null) user.setStatus(dto.getStatus());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        user.setPassword(null);
        return Result.success("更新成功", toVO(user));
    }

    /**
     * 管理员重置用户密码
     */
    @PutMapping("/{id}/password")
    public Result<?> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success("密码已重置", null);
    }

    /**
     * 管理员删除用户（不能删除自己）
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String currentUsername = getCurrentUsername();
        if (currentUsername != null && currentUsername.equals(user.getUsername())) {
            return Result.error("不能删除当前登录的管理员账号");
        }
        if ("admin".equalsIgnoreCase(user.getRole())) {
            return Result.error("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.getPrincipal() != null) ? auth.getName() : null;
    }

    private UserVO toVO(User u) {
        UserVO vo = new UserVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setEmail(u.getEmail());
        vo.setPhone(u.getPhone());
        vo.setAvatar(u.getAvatar());
        vo.setRole(u.getRole());
        vo.setStatus(u.getStatus() != null ? u.getStatus() : "active");
        vo.setCreateTime(u.getCreateTime());
        vo.setUpdateTime(u.getUpdateTime());
        return vo;
    }

    @Data
    public static class AddUserDTO {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
        private String email;
        private String phone;
        private String role; // user, admin
    }

    @Data
    public static class UpdateUserDTO {
        private String email;
        private String phone;
        private String role;
        private String status; // active, banned, muted
    }

    @Data
    public static class ResetPasswordDTO {
        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }

    @Data
    public static class UserVO {
        private Long id;
        private String username;
        private String email;
        private String phone;
        private String avatar;
        private String role;
        private String status;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
    }
}
