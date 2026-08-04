package com.studycafe.service.facility;

import com.studycafe.domain.facility.Area;
import com.studycafe.domain.facility.Branch;
import com.studycafe.domain.facility.CafeTable;
import com.studycafe.domain.facility.TableStatus;
import com.studycafe.dto.facility.request.AreaRequest;
import com.studycafe.dto.facility.request.BranchRequest;
import com.studycafe.dto.facility.request.TableRequest;
import com.studycafe.repository.facility.AreaRepository;
import com.studycafe.repository.facility.BranchRepository;
import com.studycafe.repository.facility.CafeTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Quản lý chi nhánh, khu vực và bàn. */
@Service
@Transactional
public class FacilityService {

    private final BranchRepository branches;
    private final AreaRepository areas;
    private final CafeTableRepository tables;

    public FacilityService(
            BranchRepository branches,
            AreaRepository areas,
            CafeTableRepository tables
    ) {
        this.branches = branches;
        this.areas = areas;
        this.tables = tables;
    }

    /** Danh sách chi nhánh. */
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

    /** Danh sách khu vực. */
    public List<Area> listAreas() {
        return areas.findAll();
    }

    public Area createArea(AreaRequest request) {
        return areas.save(new Area(request.branchId(), request.name(), request.description()));
    }

    public Area updateArea(Long id, AreaRequest request) {
        Area area = areas.findById(id).orElseThrow();
        area.update(request.name(), request.description());
        return area;
    }

    /** Danh sách bàn (POS / booking UI). */
    public List<CafeTable> listTables() {
        return tables.findAll();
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

    /** Đổi trạng thái bàn thủ công (quản lý). */
    public CafeTable changeTableStatus(Long id, TableStatus status) {
        CafeTable table = tables.findById(id).orElseThrow();
        table.changeStatus(status);
        return table;
    }
}
