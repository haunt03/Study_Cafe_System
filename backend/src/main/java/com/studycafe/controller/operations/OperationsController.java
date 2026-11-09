package com.studycafe.controller.operations;

import com.studycafe.dto.operations.response.OperationsBoardResponse;
import com.studycafe.service.operations.OperationsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Danh sách đơn: chưa tới giờ / đang ngồi / đã xong trong ngày. */
@RestController
@RequestMapping("/api/v1/operations")
public class OperationsController {

    private final OperationsService service;

    public OperationsController(OperationsService service) {
        this.service = service;
    }

    @GetMapping("/board")
    public OperationsBoardResponse board() {
        return service.board();
    }
}
