package com.studycafe.service.visit;

import com.studycafe.domain.facility.AccessoryCheckResult;
import com.studycafe.domain.facility.TableAccessory;
import com.studycafe.domain.visit.Visit;
import com.studycafe.domain.visit.VisitInspection;
import com.studycafe.domain.visit.VisitInspectionItem;
import com.studycafe.domain.visit.VisitStatus;
import com.studycafe.dto.visit.request.InspectionRequest;
import com.studycafe.dto.visit.response.InspectionResponse;
import com.studycafe.exception.BusinessRuleViolationException;
import com.studycafe.repository.facility.TableAccessoryRepository;
import com.studycafe.repository.visit.VisitInspectionItemRepository;
import com.studycafe.repository.visit.VisitInspectionRepository;
import com.studycafe.repository.visit.VisitRepository;
import com.studycafe.service.audit.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Kiểm tra phụ kiện bàn trước khi checkout. */
@Service
@Transactional
public class InspectionService {

    private final VisitRepository visits;
    private final TableAccessoryRepository accessories;
    private final VisitInspectionRepository inspections;
    private final VisitInspectionItemRepository items;
    private final AuditService audit;

    public InspectionService(
            VisitRepository visits,
            TableAccessoryRepository accessories,
            VisitInspectionRepository inspections,
            VisitInspectionItemRepository items,
            AuditService audit
    ) {
        this.visits = visits;
        this.accessories = accessories;
        this.inspections = inspections;
        this.items = items;
        this.audit = audit;
    }

    /**
     * Lưu phiếu kiểm tra: phải cover đủ phụ kiện của bàn.
     * DAMAGED được ghi nhận để bàn không EMPTY sau checkout.
     */
    public InspectionResponse submit(Long visitId, InspectionRequest request) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Visit not found"));
        if (visit.getStatus() != VisitStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Can only inspect an active visit");
        }
        if (inspections.existsByVisitId(visitId)) {
            throw new BusinessRuleViolationException("Visit already inspected");
        }
        List<TableAccessory> required = accessories.findByTableId(visit.getTableId());
        if (required.isEmpty()) {
            VisitInspection emptyOk = inspections.save(new VisitInspection(
                    visitId, request.inspectorId(), true, LocalDateTime.now()));
            audit.record(request.inspectorId(), "INSPECT", "VISIT", visitId, "No accessories — marked OK");
            return toResponse(emptyOk);
        }
        if (request.items() == null || request.items().size() != required.size()) {
            throw new BusinessRuleViolationException("Must inspect every table accessory");
        }
        Set<Long> requiredIds = required.stream().map(TableAccessory::getId).collect(Collectors.toSet());
        Set<Long> submittedIds = new HashSet<>();
        boolean allOk = true;
        for (InspectionRequest.Item item : request.items()) {
            if (!requiredIds.contains(item.accessoryId()) || !submittedIds.add(item.accessoryId())) {
                throw new BusinessRuleViolationException("Inspection items must match table accessories exactly");
            }
            if (item.result() == AccessoryCheckResult.DAMAGED) {
                allOk = false;
            }
        }
        VisitInspection inspection = inspections.save(new VisitInspection(
                visitId,
                request.inspectorId(),
                allOk,
                LocalDateTime.now()
        ));
        for (InspectionRequest.Item item : request.items()) {
            items.save(new VisitInspectionItem(inspection.getId(), item.accessoryId(), item.result(), item.note()));
        }
        audit.record(request.inspectorId(), "INSPECT", "VISIT", visitId, allOk ? "Inspection OK" : "Inspection found damage");
        return toResponse(inspection);
    }

    public InspectionResponse getByVisit(Long visitId) {
        VisitInspection inspection = inspections.findByVisitId(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Inspection not found"));
        return toResponse(inspection);
    }

    public InspectionResponse findByVisitOrNull(Long visitId) {
        return inspections.findByVisitId(visitId).map(this::toResponse).orElse(null);
    }

    public VisitInspection requiredForCheckout(Long visitId) {
        return inspections.findByVisitId(visitId)
                .orElseThrow(() -> new BusinessRuleViolationException("Cannot checkout without accessory inspection"));
    }

    private InspectionResponse toResponse(VisitInspection inspection) {
        Map<Long, String> names = accessories.findAll().stream()
                .collect(Collectors.toMap(TableAccessory::getId, TableAccessory::getName));
        List<InspectionResponse.Item> itemResponses = items.findByInspectionId(inspection.getId()).stream()
                .map(i -> new InspectionResponse.Item(
                        i.getAccessoryId(),
                        names.getOrDefault(i.getAccessoryId(), "#"),
                        i.getResult().name(),
                        i.getNote()
                ))
                .toList();
        return new InspectionResponse(
                inspection.getId(),
                inspection.getVisitId(),
                inspection.getInspectedAt(),
                inspection.getInspectorId(),
                inspection.isAllOk(),
                itemResponses
        );
    }
}
