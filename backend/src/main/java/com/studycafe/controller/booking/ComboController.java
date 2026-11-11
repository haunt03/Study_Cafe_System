package com.studycafe.controller.booking;

import com.studycafe.dto.booking.response.ComboResponse;
import com.studycafe.service.booking.ComboService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/combos")
public class ComboController {

    private final ComboService combos;

    public ComboController(ComboService combos) {
        this.combos = combos;
    }

    @GetMapping
    public List<ComboResponse> list(@RequestParam Long branchId) {
        return combos.list(branchId);
    }
}
