package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Hotel;
import com.travel.entity.RoomType;
import com.travel.mapper.HotelMapper;
import com.travel.mapper.RoomTypeMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelMapper hotelMapper;
    private final RoomTypeMapper roomTypeMapper;

    /**
     * 酒店列表（支持关键词搜索）
     */
    @GetMapping("/list")
    public Result<List<HotelVO>> list(@RequestParam(required = false) String keyword) {
        QueryWrapper<Hotel> q = new QueryWrapper<>();
        q.eq("status", "active").orderByDesc("create_time");
        if (keyword != null && !keyword.trim().isEmpty()) {
            q.and(w -> w.like("name", keyword.trim()).or().like("address", keyword.trim()).or().like("location", keyword.trim()));
        }
        List<Hotel> list = hotelMapper.selectList(q);
        List<HotelVO> voList = new ArrayList<>();
        for (Hotel h : list) {
            HotelVO vo = toVO(h);
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 酒店详情（含房型）
     */
    @GetMapping("/detail/{id}")
    public Result<HotelDetailVO> detail(@PathVariable Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        if (hotel == null) {
            return Result.error("酒店不存在");
        }
        HotelDetailVO vo = new HotelDetailVO();
        vo.setId(hotel.getId());
        vo.setName(hotel.getName());
        vo.setDescription(hotel.getDescription());
        vo.setAddress(hotel.getAddress());
        vo.setLocation(hotel.getLocation());
        vo.setImage(extractFirstImage(hotel.getImages()));
        vo.setImages(parseImages(hotel.getImages()));
        vo.setStatus(hotel.getStatus());

        QueryWrapper<RoomType> q = new QueryWrapper<>();
        q.eq("hotel_id", id).eq("status", "active").orderByAsc("price");
        List<RoomType> roomTypes = roomTypeMapper.selectList(q);
        List<RoomTypeVO> roomVOs = new ArrayList<>();
        for (RoomType rt : roomTypes) {
            RoomTypeVO rvo = new RoomTypeVO();
            rvo.setId(rt.getId());
            rvo.setName(rt.getName());
            rvo.setDescription(rt.getDescription());
            rvo.setPrice(rt.getPrice());
            rvo.setStock(rt.getStock());
            rvo.setImage(extractFirstImage(rt.getImages()));
            roomVOs.add(rvo);
        }
        vo.setRoomTypes(roomVOs);
        return Result.success(vo);
    }

    private HotelVO toVO(Hotel h) {
        HotelVO vo = new HotelVO();
        vo.setId(h.getId());
        vo.setName(h.getName());
        vo.setAddress(h.getAddress());
        vo.setLocation(h.getLocation());
        vo.setLatitude(h.getLatitude());
        vo.setLongitude(h.getLongitude());
        vo.setImage(extractFirstImage(h.getImages()));
        return vo;
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    private List<String> parseImages(String images) {
        List<String> list = new ArrayList<>();
        if (images == null || images.isEmpty()) return list;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        for (String p : parts) {
            String s = p.trim();
            if (!s.isEmpty()) list.add(s);
        }
        return list;
    }

    @Data
    public static class HotelVO {
        private Long id;
        private String name;
        private String address;
        private String location;
        private Double latitude;
        private Double longitude;
        private String image;
    }

    @Data
    public static class HotelDetailVO {
        private Long id;
        private String name;
        private String description;
        private String address;
        private String location;
        private String image;
        private List<String> images;
        private String status;
        private List<RoomTypeVO> roomTypes;
    }

    @Data
    public static class RoomTypeVO {
        private Long id;
        private String name;
        private String description;
        private java.math.BigDecimal price;
        private Integer stock;
        private String image;
    }
}
