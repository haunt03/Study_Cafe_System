package com.studycafe.repository.facility;

import com.studycafe.domain.facility.Area;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AreaRepository extends JpaRepository<Area, Long> {

    List<Area> findByFloorId(Long floorId);
}
