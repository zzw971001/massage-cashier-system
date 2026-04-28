package com.example.massage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.massage.common.R;
import com.example.massage.dto.RechargeRequest;
import com.example.massage.entity.Member;
import com.example.massage.mapper.MemberMapper;
import com.example.massage.service.MemberAccountService;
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

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/members")
public class MemberController {
    private final MemberMapper memberMapper;
    private final MemberAccountService memberAccountService;

    @GetMapping
    public R<IPage<Member>> page(@RequestParam(defaultValue = "1") long current,
                                 @RequestParam(defaultValue = "20") long size,
                                 @RequestParam(required = false) String keyword) {
        IPage<Member> page = memberMapper.selectPage(new Page<>(current, size),
                Wrappers.<Member>lambdaQuery()
                        .and(StringUtils.hasText(keyword), q -> q.like(Member::getName, keyword)
                                .or().like(Member::getPhone, keyword)
                                .or().like(Member::getMemberNo, keyword))
                        .orderByDesc(Member::getId));
        return R.ok(page);
    }

    @PostMapping
    public R<Member> create(@RequestBody Member member) {
        LocalDateTime now = LocalDateTime.now();
        member.setId(null);
        member.setMemberNo(StringUtils.hasText(member.getMemberNo()) ? member.getMemberNo() : "MB" + System.currentTimeMillis());
        member.setLevelName(StringUtils.hasText(member.getLevelName()) ? member.getLevelName() : "普通会员");
        member.setBalance(member.getBalance() == null ? BigDecimal.ZERO : member.getBalance());
        member.setTotalRecharge(member.getTotalRecharge() == null ? BigDecimal.ZERO : member.getTotalRecharge());
        member.setTotalConsume(member.getTotalConsume() == null ? BigDecimal.ZERO : member.getTotalConsume());
        member.setStatus(member.getStatus() == null ? 1 : member.getStatus());
        member.setCreateTime(now);
        member.setUpdateTime(now);
        memberMapper.insert(member);
        return R.ok(member);
    }

    @PutMapping("/{id}")
    public R<Member> update(@PathVariable Long id, @RequestBody Member member) {
        member.setId(id);
        member.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(member);
        return R.ok(memberMapper.selectById(id));
    }

    @PostMapping("/{id}/recharge")
    public R<Member> recharge(@PathVariable Long id, @Valid @RequestBody RechargeRequest request) {
        return R.ok(memberAccountService.recharge(id, request));
    }
}
