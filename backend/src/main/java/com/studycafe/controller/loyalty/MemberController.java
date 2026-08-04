package com.studycafe.controller.loyalty;

import com.studycafe.dto.loyalty.request.CreateMemberRequest;
import com.studycafe.dto.loyalty.response.MemberResponse;
import com.studycafe.mapper.loyalty.MemberMapper;
import com.studycafe.service.loyalty.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService service;
    private final MemberMapper mapper;

    public MemberController(MemberService service, MemberMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/me")
    public MemberResponse me(@RequestParam Long userId) {
        return mapper.toResponse(service.getByUserId(userId));
    }

    @GetMapping("/{userId}")
    public MemberResponse get(@PathVariable Long userId) {
        return mapper.toResponse(service.getByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@RequestBody CreateMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toResponse(service.getOrCreate(request.userId())));
    }
}
