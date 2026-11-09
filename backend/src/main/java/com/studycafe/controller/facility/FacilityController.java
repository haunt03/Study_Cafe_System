package com.studycafe.controller.facility;

import com.studycafe.dto.facility.request.AccessoryRequest;
import com.studycafe.dto.facility.request.AreaRequest;
import com.studycafe.dto.facility.request.BranchRequest;
import com.studycafe.dto.facility.request.FloorRequest;
import com.studycafe.dto.facility.request.TableRequest;
import com.studycafe.dto.facility.request.TableStatusRequest;
import com.studycafe.dto.facility.response.AccessoryResponse;
import com.studycafe.dto.facility.response.AreaResponse;
import com.studycafe.dto.facility.response.BranchResponse;
import com.studycafe.dto.facility.response.CafeTableResponse;
import com.studycafe.dto.facility.response.FloorMapResponse;
import com.studycafe.dto.facility.response.FloorResponse;
import com.studycafe.dto.facility.response.SeatQuoteResponse;
import com.studycafe.mapper.facility.FacilityMapper;
import com.studycafe.service.facility.FacilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class FacilityController {

    private final FacilityService service;
    private final FacilityMapper mapper;

    public FacilityController(FacilityService service, FacilityMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/branches")
    public List<BranchResponse> branches() {
        return mapper.toBranchResponseList(service.listBranches());
    }

    @PostMapping("/branches")
    public BranchResponse createBranch(@RequestBody BranchRequest request) {
        return mapper.toResponse(service.createBranch(request));
    }

    @PutMapping("/branches/{id}")
    public BranchResponse updateBranch(@PathVariable Long id, @RequestBody BranchRequest request) {
        return mapper.toResponse(service.updateBranch(id, request));
    }

    @GetMapping("/floors")
    public List<FloorResponse> floors() {
        return mapper.toFloorResponseList(service.listFloors());
    }

    @GetMapping("/floors/map")
    public List<FloorMapResponse> floorMap() {
        return service.floorMap();
    }

    @PostMapping("/floors")
    public FloorResponse createFloor(@RequestBody FloorRequest request) {
        return mapper.toResponse(service.createFloor(request));
    }

    @PutMapping("/floors/{id}")
    public FloorResponse updateFloor(@PathVariable Long id, @RequestBody FloorRequest request) {
        return mapper.toResponse(service.updateFloor(id, request));
    }

    @GetMapping("/areas")
    public List<AreaResponse> areas() {
        return mapper.toAreaResponseList(service.listAreas());
    }

    @PostMapping("/areas")
    public AreaResponse createArea(@RequestBody AreaRequest request) {
        return mapper.toResponse(service.createArea(request));
    }

    @PutMapping("/areas/{id}")
    public AreaResponse updateArea(@PathVariable Long id, @RequestBody AreaRequest request) {
        return mapper.toResponse(service.updateArea(id, request));
    }

    @DeleteMapping("/areas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArea(@PathVariable Long id) {
        service.deleteArea(id);
    }

    @GetMapping("/tables")
    public List<CafeTableResponse> tables() {
        return service.listTables();
    }

    @PostMapping("/tables")
    public CafeTableResponse createTable(@RequestBody TableRequest request) {
        return service.toTableResponse(service.createTable(request));
    }

    @PutMapping("/tables/{id}")
    public CafeTableResponse updateTable(@PathVariable Long id, @RequestBody TableRequest request) {
        return service.toTableResponse(service.updateTable(id, request));
    }

    @PatchMapping("/tables/{id}/status")
    public CafeTableResponse changeStatus(@PathVariable Long id, @RequestBody TableStatusRequest request) {
        return service.toTableResponse(service.changeTableStatus(id, request.status()));
    }

    @GetMapping("/tables/{id}/quote")
    public SeatQuoteResponse quote(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        return service.quote(id, start, end);
    }

    @GetMapping("/tables/{id}/accessories")
    public List<AccessoryResponse> accessories(@PathVariable Long id) {
        return service.listAccessories(id).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/tables/{id}/accessories")
    public AccessoryResponse addAccessory(@PathVariable Long id, @RequestBody AccessoryRequest request) {
        return mapper.toResponse(service.addAccessory(id, request));
    }
}
