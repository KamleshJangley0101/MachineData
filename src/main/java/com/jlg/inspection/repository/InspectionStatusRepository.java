package com.jlg.inspection.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionStatus;
@Repository
public interface InspectionStatusRepository extends CrudRepository<InspectionStatus, Long> {

}
