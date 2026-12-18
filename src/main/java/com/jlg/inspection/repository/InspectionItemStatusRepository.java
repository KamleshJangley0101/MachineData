package com.jlg.inspection.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionItemStatus;
@Repository
public interface InspectionItemStatusRepository extends CrudRepository<InspectionItemStatus, Long> {

}
