package com.studycafe.mapper.facility;

import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.Branch;
import com.studycafe.domain.facility.CafeFloor;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.facility.TableAccessory;
import com.studycafe.dto.facility.response.AccessoryResponse;
import com.studycafe.dto.facility.response.AreaResponse;
import com.studycafe.dto.facility.response.BranchResponse;
import com.studycafe.dto.facility.response.CafeTableResponse;
import com.studycafe.dto.facility.response.FloorResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class FacilityMapper {

    public BranchResponse toResponse(Branch branch) {
        return new BranchResponse(
                branch.getId(),
                branch.getCode(),
                branch.getName(),
                branch.getAddress(),
                branch.getStatus()
        );
    }

    public List<BranchResponse> toBranchResponseList(List<Branch> branches) {
        return branches.stream().map(this::toResponse).toList();
    }

    public FloorResponse toResponse(CafeFloor floor) {
        return new FloorResponse(floor.getId(), floor.getBranchId(), floor.getName(), floor.getSortOrder());
    }

    public List<FloorResponse> toFloorResponseList(List<CafeFloor> floors) {
        return floors.stream().map(this::toResponse).toList();
    }

    public AreaResponse toResponse(Area area) {
        return new AreaResponse(
                area.getId(),
                area.getBranchId(),
                area.getFloorId(),
                area.getName(),
                area.getDescription(),
                area.getPricingMode(),
                area.getHourlyRate(),
                area.getComboPrice(),
                area.getComboDurationMinutes(),
                area.isComboIncludesDrink(),
                area.getComboDrinkNote()
        );
    }

    public List<AreaResponse> toAreaResponseList(List<Area> areas) {
        return areas.stream().map(this::toResponse).toList();
    }

    public AccessoryResponse toResponse(TableAccessory accessory) {
        return new AccessoryResponse(
                accessory.getId(),
                accessory.getTableId(),
                accessory.getName(),
                accessory.getKind().name()
        );
    }

    public CafeTableResponse toResponse(
            CafeTable table,
            Area area,
            CafeFloor floor,
            List<TableAccessory> accessories
    ) {
        return new CafeTableResponse(
                table.getId(),
                table.getBranchId(),
                table.getAreaId(),
                area == null ? null : area.getName(),
                floor == null ? null : floor.getId(),
                floor == null ? null : floor.getName(),
                table.getCode(),
                table.getCapacity(),
                table.getStatus().name(),
                accessories.stream().map(this::toResponse).toList()
        );
    }

    public List<CafeTableResponse> toTableResponseList(
            List<CafeTable> tables,
            Map<Long, Area> areasById,
            Map<Long, CafeFloor> floorsById,
            Map<Long, List<TableAccessory>> accessoriesByTable
    ) {
        return tables.stream()
                .map(table -> {
                    Area area = areasById.get(table.getAreaId());
                    CafeFloor floor = area == null ? null : floorsById.get(area.getFloorId());
                    List<TableAccessory> accessories = accessoriesByTable.getOrDefault(table.getId(), List.of());
                    return toResponse(table, area, floor, accessories);
                })
                .toList();
    }
}
