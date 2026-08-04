package com.studycafe.service.loyalty;

import com.studycafe.domain.loyalty.Member;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.loyalty.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Thành viên / điểm thưởng — lazy tạo khi cần. */
@Service
@Transactional
public class MemberService {

    private final MemberRepository members;

    public MemberService(MemberRepository members) {
        this.members = members;
    }

    /** Lấy hoặc tạo member cho userId. */
    public Member getOrCreate(Long userId) {
        return members.findByUserId(userId).orElseGet(() -> members.save(new Member(userId)));
    }

    /** Lấy member theo userId — ném lỗi nếu chưa có. */
    public Member getByUserId(Long userId) {
        return members.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleViolationException("Member not found"));
    }

    /** Cộng điểm sau thanh toán. */
    public void awardForPayment(Long userId, int points) {
        getOrCreate(userId).award(points);
    }
}
