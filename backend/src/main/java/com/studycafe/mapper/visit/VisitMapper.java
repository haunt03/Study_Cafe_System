package com.studycafe.mapper.visit;

import com.studycafe.domain.visit.Visit;
import com.studycafe.dto.visit.response.VisitResponse;
import org.springframework.stereotype.Component;

@Component
public class VisitMapper {

    public VisitResponse toResponse(Visit visit) {
        return new VisitResponse(
                visit.getId(),
                visit.getBranchId(),
                visit.getTableId(),
                visit.getCustomerId(),
                visit.getBookingId(),
                visit.getCheckedInAt(),
                visit.getCheckedOutAt(),
                visit.getStatus().name()
        );
    }
}
