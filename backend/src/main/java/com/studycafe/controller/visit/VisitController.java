package com.studycafe.controller.visit;

import com.studycafe.dto.visit.request.CheckInRequest;
import com.studycafe.dto.visit.response.VisitResponse;
import com.studycafe.mapper.visit.VisitMapper;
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

    public VisitController(VisitService service, VisitMapper mapper) {
        this.service = service;
        this.mapper = mapper;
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
}
