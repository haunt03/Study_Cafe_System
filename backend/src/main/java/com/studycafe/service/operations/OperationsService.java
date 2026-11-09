package com.studycafe.service.operations;

import com.studycafe.domain.booking.BookingStatus;
import com.studycafe.domain.visit.VisitStatus;
import com.studycafe.dto.operations.response.OperationsBoardResponse;
import com.studycafe.mapper.booking.BookingMapper;
import com.studycafe.mapper.visit.VisitMapper;
import com.studycafe.repository.booking.BookingRepository;
import com.studycafe.repository.visit.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Bảng đơn hàng vận hành: sắp tới / đang ngồi / đã hoàn thành. */
@Service
@Transactional(readOnly = true)
public class OperationsService {

    private final BookingRepository bookings;
    private final VisitRepository visits;
    private final BookingMapper bookingMapper;
    private final VisitMapper visitMapper;

    public OperationsService(
            BookingRepository bookings,
            VisitRepository visits,
            BookingMapper bookingMapper,
            VisitMapper visitMapper
    ) {
        this.bookings = bookings;
        this.visits = visits;
        this.bookingMapper = bookingMapper;
        this.visitMapper = visitMapper;
    }

    /**
     * upcoming: booking PENDING/CONFIRMED chưa tới giờ bắt đầu.
     * inProgress: visit ACTIVE.
     * completed: visit COMPLETED trong ngày.
     */
    public OperationsBoardResponse board() {
        LocalDateTime now = LocalDateTime.now();
        var upcoming = bookings.findByStatusIn(List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)).stream()
                .filter(b -> b.getStartAt().isAfter(now))
                .toList();
        var inProgress = visits.findByStatus(VisitStatus.ACTIVE);
        var completed = visits.findByStatusAndCheckedOutAtGreaterThanEqual(
                VisitStatus.COMPLETED,
                LocalDate.now().atStartOfDay()
        );
        return new OperationsBoardResponse(
                bookingMapper.toResponseList(upcoming),
                inProgress.stream().map(visitMapper::toResponse).toList(),
                completed.stream().map(visitMapper::toResponse).toList()
        );
    }
}
