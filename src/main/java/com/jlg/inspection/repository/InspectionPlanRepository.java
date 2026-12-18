package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionPlan;
@Repository
public interface InspectionPlanRepository extends CrudRepository<InspectionPlan, Long> {
	
	@Query(
			value = "SELECT inspection_plan_id, name, description_ocid, text_ocid, active_flag, create_date, inspection_type_id, created_by FROM inspection.inspection_plan WHERE active_flag = 'Y'",
			nativeQuery = true
		)
		List<InspectionPlan> getActiveInspectionPlans();

}
