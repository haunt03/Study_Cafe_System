package com.studycafe.mapper.loyalty;

import com.studycafe.domain.loyalty.Member;
import com.studycafe.dto.loyalty.response.MemberResponse;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {

    public MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getUserId(),
                member.getTier().name(),
                member.getPoints()
        );
    }
}
