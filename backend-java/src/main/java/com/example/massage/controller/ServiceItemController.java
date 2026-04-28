package com.example.massage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.massage.common.R;
import com.example.massage.entity.ServiceItem;
import com.example.massage.mapper.ServiceItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/services")
public class ServiceItemController {
    private final ServiceItemMapper serviceItemMapper;

    @GetMapping
    public R<IPage<ServiceItem>> page(@RequestParam(defaultValue = "1") long current,
                                      @RequestParam(defaultValue = "20") long size,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        IPage<ServiceItem> page = serviceItemMapper.selectPage(new Page<>(current, size),
                Wrappers.<ServiceItem>lambdaQuery()
                        .and(StringUtils.hasText(keyword), q -> q.like(ServiceItem::getName, keyword)
                                .or().like(ServiceItem::getCategory, keyword))
                        .eq(status != null, ServiceItem::getStatus, status)
                        .orderByDesc(ServiceItem::getId));
        return R.ok(page);
    }

    @GetMapping("/available")
    public R<List<ServiceItem>> available() {
        List<ServiceItem> list = serviceItemMapper.selectList(
                Wrappers.<ServiceItem>lambdaQuery()
                        .eq(ServiceItem::getStatus, 1)
                        .orderByAsc(ServiceItem::getCategory)
                        .orderByDesc(ServiceItem::getId)
        );
        return R.ok(list);
    }

    @PostMapping
    public R<ServiceItem> create(@RequestBody ServiceItem serviceItem) {
        LocalDateTime now = LocalDateTime.now();
        serviceItem.setId(null);
        serviceItem.setStatus(serviceItem.getStatus() == null ? 1 : serviceItem.getStatus());
        serviceItem.setCreateTime(now);
        serviceItem.setUpdateTime(now);
        serviceItemMapper.insert(serviceItem);
        return R.ok(serviceItem);
    }

    @PutMapping("/{id}")
    public R<ServiceItem> update(@PathVariable Long id, @RequestBody ServiceItem serviceItem) {
        serviceItem.setId(id);
        serviceItem.setUpdateTime(LocalDateTime.now());
        serviceItemMapper.updateById(serviceItem);
        return R.ok(serviceItemMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        serviceItemMapper.deleteById(id);
        return R.ok();
    }
}
