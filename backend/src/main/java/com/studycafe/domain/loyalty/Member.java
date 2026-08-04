package com.studycafe.domain.loyalty;

import com.studycafe.domain.shared.BaseAggregate;
import jakarta.persistence.*;

@Entity
@Table(name = "member")
public class Member extends BaseAggregate {
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberTier tier;
    @Column(nullable = false)
    private int points;

    protected Member() {
    }

    public Member(Long userId) {
        this.userId = userId;
        tier = MemberTier.SILVER;
    }

    public void award(int earned) {
        if (earned > 0)
            points += earned;
    }

    public Long getUserId() {
        return userId;
    }

    public MemberTier getTier() {
        return tier;
    }

    public int getPoints() {
        return points;
    }
}
