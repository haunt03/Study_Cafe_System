package com.studycafe.repository.facility;

import com.studycafe.domain.facility.TableAccessory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TableAccessoryRepository extends JpaRepository<TableAccessory, Long> {

    List<TableAccessory> findByTableId(Long tableId);
}
