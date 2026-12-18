package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionItemDetail;
@Repository
public interface InspectionItemDetailRepository extends CrudRepository<InspectionItemDetail, Long> {
	
	@Query(
			value = "SELECT inspection_item_detail_id, inspection_id, inspection_item_status_id, defect_composite_code, inspection_item_id, sequence, inspection_item_detail_img_name, inspection_item_detail_input_value FROM inspection.inspection_item_details WHERE inspection_id = :inspectionId",
			nativeQuery = true
		)
		List<InspectionItemDetail> getItemDetailsByInspectionId(@Param("inspectionId") String inspectionId);

}
