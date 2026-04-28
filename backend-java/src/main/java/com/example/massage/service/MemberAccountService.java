package com.example.massage.service;

import com.example.massage.common.BusinessException;
import com.example.massage.dto.RechargeRequest;
import com.example.massage.entity.Member;
import com.example.massage.entity.MemberBalanceLog;
import com.example.massage.mapper.MemberBalanceLogMapper;
import com.example.massage.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MemberAccountService {
    private final MemberMapper memberMapper;
    private final MemberBalanceLogMapper memberBalanceLogMapper;

    @Transactional(rollbackFor = Exception.class)
    public Member recharge(Long memberId, RechargeRequest request) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal balance = safe(member.getBalance()).add(request.getAmount());
        member.setBalance(balance);
        member.setTotalRecharge(safe(member.getTotalRecharge()).add(request.getAmount()));
        member.setUpdateTime(now);
        memberMapper.updateById(member);

        MemberBalanceLog log = new MemberBalanceLog();
        log.setMemberId(memberId);
        log.setChangeType("RECHARGE");
        log.setAmount(request.getAmount());
        log.setBalanceAfter(balance);
        log.setRemark(buildRechargeRemark(request));
        log.setCreateTime(now);
        memberBalanceLogMapper.insert(log);
        return member;
    }

    private String buildRechargeRemark(RechargeRequest request) {
        String method = StringUtils.hasText(request.getPaymentMethod()) ? request.getPaymentMethod() : "CASH";
        String operator = StringUtils.hasText(request.getOperatorName()) ? request.getOperatorName() : "cashier";
        String remark = StringUtils.hasText(request.getRemark()) ? request.getRemark() : "";
        return "payment=" + method + ", operator=" + operator + (remark.length() > 0 ? ", " + remark : "");
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
