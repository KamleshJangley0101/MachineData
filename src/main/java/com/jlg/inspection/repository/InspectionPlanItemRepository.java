package com.jlg.inspection.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionPlanItem;
@Repository
public interface InspectionPlanItemRepository extends CrudRepository<InspectionPlanItem, Long> {
	
	@Query(
			value = "SELECT COALESCE(MAX(sequence), 0) FROM inspection.inspection_plan_items WHERE inspection_plan_id = :inspectionPlanId",
			nativeQuery = true
		)
		int getMaxSequenceByInspectionPlanId(@Param("inspectionPlanId") Long inspectionPlanId);
	
	
	@Query(
			value = "SELECT inspection_plan_item_id, inspection_plan_id, inspection_item_id, sequence, active_flag, create_date FROM inspection.inspection_plan_items WHERE inspection_plan_id = :inspectionPlanId AND inspection_item_id = :inspectionItemId",
			nativeQuery = true
		)
		InspectionPlanItem getInspectionPlanItemByPlanIdAndItemId(@Param("inspectionPlanId") Long inspectionPlanId, @Param("inspectionItemId") Long inspectionItemId);
}
