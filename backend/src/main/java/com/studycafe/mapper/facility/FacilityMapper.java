package com.studycafe.mapper.facility;

import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.Branch;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.dto.facility.response.AreaResponse;
import com.studycafe.dto.facility.response.BranchResponse;
import com.studycafe.dto.facility.response.CafeTableResponse;
import org.springframework.stereotype.Component;

import java.util.List;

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

    public AreaResponse toResponse(Area area) {
        return new AreaResponse(
                area.getId(),
                area.getBranchId(),
                area.getName(),
                area.getDescription()
        );
    }

    public List<AreaResponse> toAreaResponseList(List<Area> areas) {
        return areas.stream().map(this::toResponse).toList();
    }

    public CafeTableResponse toResponse(CafeTable table) {
        return new CafeTableResponse(
                table.getId(),
                table.getBranchId(),
                table.getAreaId(),
                table.getCode(),
                table.getCapacity(),
                table.getStatus().name()
        );
    }

    public List<CafeTableResponse> toTableResponseList(List<CafeTable> tables) {
        return tables.stream().map(this::toResponse).toList();
    }
}
