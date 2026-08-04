package com.studycafe.repository.loyalty;

import com.studycafe.domain.loyalty.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByUserId(Long userId);
}
