package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionAuditLog;
@Repository
public interface InspectionAuditLogRepository extends CrudRepository<InspectionAuditLog, Long> {
	
	@Query(
		value = "SELECT log_id, serial_number, log_message, log_error_code, log_timestamp FROM inspection.inspection_audit_log WHERE serial_number = :serial_number ORDER By log_timestamp DESC",
		nativeQuery = true
	)
	List<InspectionAuditLog> findLogsBySerialNumberDesc(@Param("serial_number") String serial_number);

}
