package com.jlg.inspection.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.Inspection;

import jakarta.transaction.Transactional;
@Repository
public interface InspectionRepository extends CrudRepository<Inspection, Long> {

	@Query(
			value = "UPDATE inspection.inspections SET inspection_status_id = :inspection_status_id WHERE inspection_id = :inspection_id",
			nativeQuery = true
		)
	@Modifying
    @Transactional
	void updateInspectionStatusByInspectionId(@Param("inspection_id") Long inspection_id, @Param("inspection_status_id") Long inspection_status_id);
	
	@Query(
			value = "UPDATE inspection.inspections SET inspection_status_id = 3, inspection_completed_date = GETDATE() WHERE inspection_id = :inspection_id",
			nativeQuery = true
		)
	@Modifying
    @Transactional
	void completeInspectionByInspectionId(@Param("inspection_id") Long inspection_id); //, @Param("inspection_pdf_name") String inspection_pdf_name);
	
	@Query(
			value = "UPDATE inspection.inspections SET inspection_status_id = 2, inspection_pdf_name = :inspection_pdf_name WHERE inspection_id = :inspection_id",
			nativeQuery = true
		)
	@Modifying
    @Transactional
	void submitInspectionByInspectionId(@Param("inspection_id") Long inspection_id, @Param("inspection_pdf_name") String inspection_pdf_name);
}
