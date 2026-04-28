package com.example.massage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.massage.common.R;
import com.example.massage.entity.Room;
import com.example.massage.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomMapper roomMapper;

    @GetMapping
    public R<IPage<Room>> page(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "50") long size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String status) {
        IPage<Room> page = roomMapper.selectPage(new Page<>(current, size),
                Wrappers.<Room>lambdaQuery()
                        .like(StringUtils.hasText(keyword), Room::getName, keyword)
                        .eq(StringUtils.hasText(status), Room::getStatus, status)
                        .orderByAsc(Room::getName));
        return R.ok(page);
    }

    @GetMapping("/available")
    public R<List<Room>> available() {
        return R.ok(roomMapper.selectList(
                Wrappers.<Room>lambdaQuery().eq(Room::getStatus, "FREE").orderByAsc(Room::getName)
        ));
    }

    @PostMapping
    public R<Room> create(@RequestBody Room room) {
        LocalDateTime now = LocalDateTime.now();
        room.setId(null);
        room.setStatus(StringUtils.hasText(room.getStatus()) ? room.getStatus() : "FREE");
        room.setCreateTime(now);
        room.setUpdateTime(now);
        roomMapper.insert(room);
        return R.ok(room);
    }

    @PutMapping("/{id}")
    public R<Room> update(@PathVariable Long id, @RequestBody Room room) {
        room.setId(id);
        room.setUpdateTime(LocalDateTime.now());
        roomMapper.updateById(room);
        return R.ok(roomMapper.selectById(id));
    }

    @PutMapping("/{id}/free")
    public R<Room> markFree(@PathVariable Long id) {
        roomMapper.update(null, Wrappers.<Room>lambdaUpdate()
                .set(Room::getStatus, "FREE")
                .set(Room::getCurrentOrderId, null)
                .set(Room::getUpdateTime, LocalDateTime.now())
                .eq(Room::getId, id));
        return R.ok(roomMapper.selectById(id));
    }
}
