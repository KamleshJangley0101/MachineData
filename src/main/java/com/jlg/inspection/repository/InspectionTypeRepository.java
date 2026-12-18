package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionType;
@Repository
public interface InspectionTypeRepository extends CrudRepository<InspectionType, Long> {
	
	@Query(
			value = "SELECT inspection_type_id, name, description, active_flag, internal_inspection, customer_inspection FROM inspection.inspection_type WHERE active_flag = 'Y'",
			nativeQuery = true
		)
		List<InspectionType> getActiveInspectionTypes();
}
