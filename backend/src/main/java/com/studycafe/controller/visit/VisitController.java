package com.studycafe.controller.visit;

import com.studycafe.dto.operations.response.VisitDetailResponse;
import com.studycafe.dto.visit.request.CheckInRequest;
import com.studycafe.dto.visit.request.InspectionRequest;
import com.studycafe.dto.visit.response.InspectionResponse;
import com.studycafe.dto.visit.response.VisitResponse;
import com.studycafe.mapper.visit.VisitMapper;
import com.studycafe.service.operations.TicketDetailService;
import com.studycafe.service.visit.InspectionService;
import com.studycafe.service.visit.VisitService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/visits")
public class VisitController {

    private final VisitService service;
    private final VisitMapper mapper;
    private final InspectionService inspectionService;
    private final TicketDetailService ticketDetail;

    public VisitController(
            VisitService service,
            VisitMapper mapper,
            InspectionService inspectionService,
            TicketDetailService ticketDetail
    ) {
        this.service = service;
        this.mapper = mapper;
        this.inspectionService = inspectionService;
        this.ticketDetail = ticketDetail;
    }

    @PostMapping("/check-in")
    public VisitResponse checkIn(@RequestBody CheckInRequest request) {
        return mapper.toResponse(service.checkIn(
                request.tableId(),
                request.customerId(),
                request.bookingId()
        ));
    }

    @GetMapping("/active/{tableId}")
    public VisitResponse active(@PathVariable Long tableId) {
        return mapper.toResponse(service.active(tableId));
    }

    @GetMapping("/{visitId}/detail")
    public VisitDetailResponse detail(@PathVariable Long visitId) {
        return ticketDetail.visitDetail(visitId);
    }

    @PostMapping("/{visitId}/inspection")
    public InspectionResponse inspect(
            @PathVariable Long visitId,
            @RequestBody InspectionRequest request
    ) {
        return inspectionService.submit(visitId, request);
    }

    @GetMapping("/{visitId}/inspection")
    public InspectionResponse getInspection(@PathVariable Long visitId) {
        return inspectionService.getByVisit(visitId);
    }
}
