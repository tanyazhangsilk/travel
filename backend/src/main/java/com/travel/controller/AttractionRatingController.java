package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.AttractionRating;
import com.travel.entity.User;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.AttractionRatingMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/attractions")
@RequiredArgsConstructor
public class AttractionRatingController {

    private final AttractionRatingMapper ratingMapper;
    private final AttractionMapper attractionMapper;
    private final UserMapper userMapper;

    /**
     * 获取景点评分信息（平均分、评分人数、当前用户评分）
     */
    @GetMapping("/detail/{id}/rating")
    public Result<RatingVO> getRating(@PathVariable Long id) {
        Attraction a = attractionMapper.selectById(id);
        if (a == null) {
            return Result.error(404, "景点不存在");
        }
        Double avg = ratingMapper.selectAvgScoreByAttractionId(id);
        long count = ratingMapper.selectCount(new QueryWrapper<AttractionRating>().eq("attraction_id", id));
        double avgScore = avg != null ? avg : 4.5;
        if (count == 0) {
            avgScore = 4.5; // 无评分时显示默认值
        }

        RatingVO vo = new RatingVO();
        vo.setAvgScore(BigDecimal.valueOf(avgScore).setScale(1, RoundingMode.HALF_UP).doubleValue());
        vo.setCount((int) count);

        User current = getCurrentUserOrNull();
        if (current != null) {
            AttractionRating my = ratingMapper.selectOne(
                new QueryWrapper<AttractionRating>()
                    .eq("user_id", current.getId())
                    .eq("attraction_id", id)
            );
            if (my != null && my.getScore() != null) {
                vo.setMyScore(my.getScore().doubleValue());
            }
        }
        return Result.success(vo);
    }

    /**
     * 提交评分（需登录）
     */
    @PostMapping("/detail/{id}/rate")
    public Result<RatingVO> submitRating(@PathVariable Long id, @RequestBody RateDTO dto) {
        User current = getCurrentUser();
        Attraction a = attractionMapper.selectById(id);
        if (a == null) {
            return Result.error("景点不存在");
        }
        double score = dto.getScore();
        if (score < 1 || score > 5) {
            return Result.error("评分需在 1～5 之间");
        }

        AttractionRating existing = ratingMapper.selectOne(
            new QueryWrapper<AttractionRating>()
                .eq("user_id", current.getId())
                .eq("attraction_id", id)
        );
        BigDecimal scoreBd = BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP);
        if (existing != null) {
            existing.setScore(scoreBd);
            ratingMapper.updateById(existing);
        } else {
            AttractionRating rating = new AttractionRating();
            rating.setUserId(current.getId());
            rating.setAttractionId(id);
            rating.setScore(scoreBd);
            ratingMapper.insert(rating);
        }
        return getRating(id);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new RuntimeException("未登录或登录已过期");
        }
        User user = userMapper.selectByUsername(auth.getName());
        if (user == null) throw new RuntimeException("用户不存在");
        return user;
    }

    private User getCurrentUserOrNull() {
        try {
            return getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    @Data
    public static class RateDTO {
        private Double score;
    }

    @Data
    public static class RatingVO {
        private Double avgScore;
        private Integer count;
        private Double myScore;
    }
}
