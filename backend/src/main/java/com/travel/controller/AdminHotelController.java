package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.Hotel;
import com.travel.entity.RoomType;
import com.travel.mapper.HotelMapper;
import com.travel.mapper.RoomTypeMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/hotels")
@RequiredArgsConstructor
public class AdminHotelController {

    private final HotelMapper hotelMapper;
    private final RoomTypeMapper roomTypeMapper;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword) {
        Page<Hotel> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Hotel> q = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            q.and(w -> w.like("name", keyword).or().like("location", keyword));
        }
        q.orderByDesc("create_time");
        Page<Hotel> result = hotelMapper.selectPage(page, q);
        List<HotelAdminVO> voList = new ArrayList<>();
        for (Hotel h : result.getRecords()) {
            HotelAdminVO vo = new HotelAdminVO();
            vo.setId(h.getId());
            vo.setName(h.getName());
            vo.setAddress(h.getAddress());
            vo.setLocation(h.getLocation());
            vo.setStatus(h.getStatus());
            vo.setCreateTime(h.getCreateTime());
            vo.setRoomCount(roomTypeMapper.selectCount(new QueryWrapper<RoomType>().eq("hotel_id", h.getId())).intValue());
            voList.add(vo);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", voList);
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Hotel h = hotelMapper.selectById(id);
        if (h == null) return Result.error("酒店不存在");
        HotelDetailAdminVO vo = new HotelDetailAdminVO();
        vo.setId(h.getId());
        vo.setName(h.getName());
        vo.setDescription(h.getDescription());
        vo.setAddress(h.getAddress());
        vo.setLocation(h.getLocation());
        vo.setImages(h.getImages());
        vo.setStatus(h.getStatus());
        QueryWrapper<RoomType> q = new QueryWrapper<>();
        q.eq("hotel_id", id).orderByAsc("price");
        List<RoomType> rooms = roomTypeMapper.selectList(q);
        vo.setRoomTypes(rooms);
        return Result.success(vo);
    }

    @PostMapping
    public Result<?> create(@RequestBody HotelSaveDTO dto) {
        Hotel h = new Hotel();
        h.setName(dto.getName());
        h.setDescription(dto.getDescription());
        h.setAddress(dto.getAddress());
        h.setLocation(dto.getLocation());
        h.setImages(dto.getImages());
        h.setStatus(dto.getStatus() != null ? dto.getStatus() : "active");
        hotelMapper.insert(h);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody HotelSaveDTO dto) {
        Hotel h = hotelMapper.selectById(id);
        if (h == null) return Result.error("酒店不存在");
        h.setName(dto.getName());
        h.setDescription(dto.getDescription());
        h.setAddress(dto.getAddress());
        h.setLocation(dto.getLocation());
        h.setImages(dto.getImages());
        if (dto.getStatus() != null) h.setStatus(dto.getStatus());
        hotelMapper.updateById(h);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        hotelMapper.deleteById(id);
        roomTypeMapper.delete(new QueryWrapper<RoomType>().eq("hotel_id", id));
        return Result.success("删除成功");
    }

    @PostMapping("/{hotelId}/rooms")
    public Result<?> addRoom(@PathVariable Long hotelId, @RequestBody RoomSaveDTO dto) {
        Hotel h = hotelMapper.selectById(hotelId);
        if (h == null) return Result.error("酒店不存在");
        RoomType rt = new RoomType();
        rt.setHotelId(hotelId);
        rt.setName(dto.getName());
        rt.setDescription(dto.getDescription());
        rt.setPrice(dto.getPrice() != null ? dto.getPrice() : BigDecimal.ZERO);
        rt.setStock(dto.getStock() != null ? dto.getStock() : 10);
        rt.setImages(dto.getImages());
        rt.setStatus("active");
        roomTypeMapper.insert(rt);
        return Result.success("房型添加成功");
    }

    @PutMapping("/rooms/{roomId}")
    public Result<?> updateRoom(@PathVariable Long roomId, @RequestBody RoomSaveDTO dto) {
        RoomType rt = roomTypeMapper.selectById(roomId);
        if (rt == null) return Result.error("房型不存在");
        rt.setName(dto.getName());
        rt.setDescription(dto.getDescription());
        if (dto.getPrice() != null) rt.setPrice(dto.getPrice());
        if (dto.getStock() != null) rt.setStock(dto.getStock());
        if (dto.getImages() != null) rt.setImages(dto.getImages());
        roomTypeMapper.updateById(rt);
        return Result.success("更新成功");
    }

    @DeleteMapping("/rooms/{roomId}")
    public Result<?> deleteRoom(@PathVariable Long roomId) {
        roomTypeMapper.deleteById(roomId);
        return Result.success("删除成功");
    }

    @Data
    public static class HotelSaveDTO {
        private String name;
        private String description;
        private String address;
        private String location;
        private String images;
        private String status;
    }

    @Data
    public static class RoomSaveDTO {
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private String images;
    }

    @Data
    public static class HotelAdminVO {
        private Long id;
        private String name;
        private String address;
        private String location;
        private String status;
        private Integer roomCount;
        private java.time.LocalDateTime createTime;
    }

    @Data
    public static class HotelDetailAdminVO {
        private Long id;
        private String name;
        private String description;
        private String address;
        private String location;
        private String images;
        private String status;
        private List<RoomType> roomTypes;
    }
}
