package com.example.massage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.massage.common.R;
import com.example.massage.entity.Technician;
import com.example.massage.mapper.TechnicianMapper;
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
@RequestMapping("/api/technicians")
public class TechnicianController {
    private final TechnicianMapper technicianMapper;

    @GetMapping
    public R<IPage<Technician>> page(@RequestParam(defaultValue = "1") long current,
                                     @RequestParam(defaultValue = "50") long size,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) String status) {
        IPage<Technician> page = technicianMapper.selectPage(new Page<>(current, size),
                Wrappers.<Technician>lambdaQuery()
                        .and(StringUtils.hasText(keyword), q -> q.like(Technician::getName, keyword)
                                .or().like(Technician::getPhone, keyword))
                        .eq(StringUtils.hasText(status), Technician::getStatus, status)
                        .orderByDesc(Technician::getId));
        return R.ok(page);
    }

    @GetMapping("/available")
    public R<List<Technician>> available() {
        return R.ok(technicianMapper.selectList(
                Wrappers.<Technician>lambdaQuery().eq(Technician::getStatus, "ON_DUTY").orderByDesc(Technician::getId)
        ));
    }

    @PostMapping
    public R<Technician> create(@RequestBody Technician technician) {
        LocalDateTime now = LocalDateTime.now();
        technician.setId(null);
        technician.setStatus(StringUtils.hasText(technician.getStatus()) ? technician.getStatus() : "ON_DUTY");
        technician.setCreateTime(now);
        technician.setUpdateTime(now);
        technicianMapper.insert(technician);
        return R.ok(technician);
    }

    @PutMapping("/{id}")
    public R<Technician> update(@PathVariable Long id, @RequestBody Technician technician) {
        technician.setId(id);
        technician.setUpdateTime(LocalDateTime.now());
        technicianMapper.updateById(technician);
        return R.ok(technicianMapper.selectById(id));
    }
}
