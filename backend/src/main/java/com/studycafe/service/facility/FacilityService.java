package com.studycafe.service.facility;

import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.AreaPricingMode;
import com.studycafe.domain.facility.Branch;
import com.studycafe.domain.facility.CafeFloor;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.facility.TableAccessory;
import com.studycafe.domain.facility.TableStatus;
import com.studycafe.dto.facility.request.AccessoryRequest;
import com.studycafe.dto.facility.request.AreaRequest;
import com.studycafe.dto.facility.request.BranchRequest;
import com.studycafe.dto.facility.request.FloorRequest;
import com.studycafe.dto.facility.request.TableRequest;
import com.studycafe.dto.facility.response.AreaResponse;
import com.studycafe.dto.facility.response.CafeTableResponse;
import com.studycafe.dto.facility.response.FloorMapResponse;
import com.studycafe.dto.facility.response.SeatQuoteResponse;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.mapper.facility.FacilityMapper;
import com.studycafe.repository.facility.AreaRepository;
import com.studycafe.repository.facility.BranchRepository;
import com.studycafe.repository.facility.CafeFloorRepository;
import com.studycafe.repository.facility.CafeTableRepository;
import com.studycafe.repository.facility.TableAccessoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Quản lý chi nhánh, tầng, khu vực, bàn và phụ kiện. */
@Service
@Transactional
public class FacilityService {

    private final BranchRepository branches;
    private final CafeFloorRepository floors;
    private final AreaRepository areas;
    private final CafeTableRepository tables;
    private final TableAccessoryRepository accessories;
    private final FacilityMapper mapper;

    public FacilityService(
            BranchRepository branches,
            CafeFloorRepository floors,
            AreaRepository areas,
            CafeTableRepository tables,
            TableAccessoryRepository accessories,
            FacilityMapper mapper
    ) {
        this.branches = branches;
        this.floors = floors;
        this.areas = areas;
        this.tables = tables;
        this.accessories = accessories;
        this.mapper = mapper;
    }

    public List<Branch> listBranches() {
        return branches.findAll();
    }

    public Branch createBranch(BranchRequest request) {
        return branches.save(new Branch(request.code(), request.name(), request.address()));
    }

    public Branch updateBranch(Long id, BranchRequest request) {
        Branch branch = branches.findById(id).orElseThrow();
        branch.update(request.name(), request.address());
        return branch;
    }

    public List<CafeFloor> listFloors() {
        return floors.findAllByOrderBySortOrderAsc();
    }

    public CafeFloor createFloor(FloorRequest request) {
        return floors.save(new CafeFloor(request.branchId(), request.name(), request.sortOrder()));
    }

    public CafeFloor updateFloor(Long id, FloorRequest request) {
        CafeFloor floor = floors.findById(id)
                .orElseThrow(() -> new BusinessRuleViolationException("Floor not found"));
        floor.update(request.name(), request.sortOrder());
        return floor;
    }

    public List<Area> listAreas() {
        return areas.findAll();
    }

    public Area createArea(AreaRequest request) {
        floors.findById(request.floorId())
                .orElseThrow(() -> new BusinessRuleViolationException("Floor not found"));
        Area area = new Area(request.branchId(), request.floorId(), request.name(), request.description());
        applyPricing(area, request);
        return areas.save(area);
    }

    public Area updateArea(Long id, AreaRequest request) {
        Area area = areas.findById(id).orElseThrow();
        area.update(request.name(), request.description(), request.floorId());
        applyPricing(area, request);
        return area;
    }

    /** Xóa khu — không xóa nếu còn bàn. */
    public void deleteArea(Long id) {
        areas.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Area not found"));
        if (tables.existsByAreaId(id)) {
            throw new BusinessRuleViolationException("Cannot delete area that still has tables");
        }
        areas.deleteById(id);
    }

    public List<CafeTableResponse> listTables() {
        return mapTables(tables.findAll());
    }

    public CafeTable createTable(TableRequest request) {
        return tables.save(new CafeTable(
                request.branchId(),
                request.areaId(),
                request.code(),
                request.capacity()
        ));
    }

    public CafeTable updateTable(Long id, TableRequest request) {
        CafeTable table = tables.findById(id).orElseThrow();
        table.update(request.areaId(), request.code(), request.capacity());
        return table;
    }

    public CafeTable changeTableStatus(Long id, TableStatus status) {
        CafeTable table = tables.findById(id).orElseThrow();
        table.changeStatus(status);
        return table;
    }

    /** Gắn phụ kiện vào bàn. */
    public TableAccessory addAccessory(Long tableId, AccessoryRequest request) {
        tables.findById(tableId).orElseThrow(() -> new BusinessRuleViolationException("Table not found"));
        return accessories.save(new TableAccessory(tableId, request.name(), request.kind()));
    }

    public List<TableAccessory> listAccessories(Long tableId) {
        return accessories.findByTableId(tableId);
    }

    /** Sơ đồ tầng > khu > bàn cho UI vận hành. */
    public List<FloorMapResponse> floorMap() {
        List<CafeFloor> floorList = floors.findAllByOrderBySortOrderAsc();
        Map<Long, List<Area>> areasByFloor = areas.findAll().stream()
                .collect(Collectors.groupingBy(Area::getFloorId));
        List<CafeTableResponse> tableResponses = mapTables(tables.findAll());
        Map<Long, List<CafeTableResponse>> tablesByArea = tableResponses.stream()
                .collect(Collectors.groupingBy(CafeTableResponse::areaId));
        List<FloorMapResponse> result = new ArrayList<>();
        for (CafeFloor floor : floorList) {
            List<FloorMapResponse.AreaMapResponse> areaMaps = new ArrayList<>();
            for (Area area : areasByFloor.getOrDefault(floor.getId(), List.of())) {
                AreaResponse areaResponse = mapper.toResponse(area);
                areaMaps.add(new FloorMapResponse.AreaMapResponse(
                        areaResponse,
                        tablesByArea.getOrDefault(area.getId(), List.of())
                ));
            }
            result.add(new FloorMapResponse(
                    floor.getId(),
                    floor.getBranchId(),
                    floor.getName(),
                    floor.getSortOrder(),
                    areaMaps
            ));
        }
        return result;
    }

    public CafeTableResponse toTableResponse(CafeTable table) {
        return mapTables(List.of(table)).getFirst();
    }

    public CafeTableResponse tableResponseOrNull(Long tableId) {
        return tables.findById(tableId).map(this::toTableResponse).orElse(null);
    }

    /** Báo giá phí ngồi theo khu của bàn và khung giờ khách chọn. */
    public SeatQuoteResponse quote(Long tableId, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BusinessRuleViolationException("Quote end must be after start");
        }
        CafeTable table = tables.findById(tableId)
                .orElseThrow(() -> new BusinessRuleViolationException("Table not found"));
        Area area = areas.findById(table.getAreaId())
                .orElseThrow(() -> new BusinessRuleViolationException("Area not found"));
        return new SeatQuoteResponse(
                table.getId(),
                table.getCode(),
                area.getName(),
                area.getPricingMode().name(),
                area.getHourlyRate(),
                java.time.Duration.between(start, end).toMinutes(),
                area.calculateSeatFee(start, end)
        );
    }

    private void applyPricing(Area area, AreaRequest request) {
        AreaPricingMode mode = request.pricingMode() == null ? AreaPricingMode.HOURLY : request.pricingMode();
        area.updatePricing(
                mode,
                request.hourlyRate(),
                request.comboPrice(),
                request.comboDurationMinutes(),
                request.comboIncludesDrink(),
                request.comboDrinkNote()
        );
    }

    private List<CafeTableResponse> mapTables(List<CafeTable> tableList) {
        Map<Long, Area> areasById = areas.findAll().stream().collect(Collectors.toMap(Area::getId, a -> a));
        Map<Long, CafeFloor> floorsById = floors.findAll().stream().collect(Collectors.toMap(CafeFloor::getId, f -> f));
        Map<Long, List<TableAccessory>> accessoriesByTable = accessories.findAll().stream()
                .collect(Collectors.groupingBy(TableAccessory::getTableId));
        return mapper.toTableResponseList(tableList, areasById, floorsById, accessoriesByTable);
    }
}
