package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.Favorite;
import com.travel.entity.User;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.FavoriteMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteMapper favoriteMapper;
    private final AttractionMapper attractionMapper;
    private final UserMapper userMapper;

    /**
     * 当前用户的收藏列表
     */
    @GetMapping
    public Result<List<FavoriteVO>> listMyFavorites() {
        User current = getCurrentUser();
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", current.getId())
               .orderByDesc("create_time");

        List<Favorite> favorites = favoriteMapper.selectList(wrapper);
        List<FavoriteVO> list = new ArrayList<>();
        for (Favorite f : favorites) {
            Attraction a = attractionMapper.selectById(f.getAttractionId());
            if (a == null) continue;

            FavoriteVO vo = new FavoriteVO();
            vo.setId(f.getId());
            vo.setAttractionId(a.getId());
            vo.setAttractionName(a.getName());
            vo.setAttractionLocation(a.getLocation());
            vo.setAttractionPrice(a.getPrice());
            vo.setAttractionImage(extractFirstImage(a.getImages()));
            vo.setCreateTime(f.getCreateTime());
            list.add(vo);
        }

        return Result.success(list);
    }

    /**
     * 添加收藏
     */
    @PostMapping("/{attractionId}")
    public Result<?> addFavorite(@PathVariable Long attractionId) {
        User current = getCurrentUser();

        // 如果已经收藏则直接返回成功
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", current.getId())
               .eq("attraction_id", attractionId);
        Favorite exists = favoriteMapper.selectOne(wrapper);
        if (exists != null) {
            return Result.success("已收藏", null);
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(current.getId());
        favorite.setAttractionId(attractionId);
        favorite.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(favorite);

        return Result.success("收藏成功", null);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{attractionId}")
    public Result<?> removeFavorite(@PathVariable Long attractionId) {
        User current = getCurrentUser();
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", current.getId())
               .eq("attraction_id", attractionId);
        int rows = favoriteMapper.delete(wrapper);
        if (rows == 0) {
            return Result.error("未找到收藏记录");
        }
        return Result.success("已取消收藏", null);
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

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        // 简单处理 ["url1","url2"] -> url1
        String cleaned = images.replace("[", "")
                .replace("]", "")
                .replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    @Data
    public static class FavoriteVO {
        private Long id;
        private Long attractionId;
        private String attractionName;
        private String attractionLocation;
        private BigDecimal attractionPrice;
        private String attractionImage;
        private LocalDateTime createTime;
    }
}

