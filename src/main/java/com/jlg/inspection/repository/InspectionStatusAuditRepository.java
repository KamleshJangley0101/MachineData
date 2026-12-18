package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionStatusAudit;
@Repository
public interface InspectionStatusAuditRepository extends CrudRepository<InspectionStatusAudit, Long> {
	
	@Query(
			value = "SELECT inspection_status_audit_id, inspection_id, auditor_username, inspector_username, comment, status_modified_date FROM inspection.inspection_status_audit WHERE inspection_id = :inspection_id ORDER By status_modified_date DESC",
			nativeQuery = true
		)
		List<InspectionStatusAudit> findAllInspectionStatusAuditsByInspectionIdDesc(@Param("inspection_id") long inspection_id);
	
	@Query(
			value = "SELECT TOP (1) inspection_status_audit_id, inspection_id, from_inspection_status_id, to_inspection_status_id, auditor_username, inspector_username, comment, status_modified_date FROM inspection.inspection_status_audit WHERE inspection_id = :inspection_id AND to_inspection_status_id = 2 ORDER BY status_modified_date DESC",
			nativeQuery = true
		)
		InspectionStatusAudit getInspectorUsernameByInspectionId(@Param("inspection_id") long inspection_id);

}
