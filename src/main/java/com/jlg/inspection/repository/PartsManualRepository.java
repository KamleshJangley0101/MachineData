package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.PartsManual;
@Repository
public interface PartsManualRepository extends CrudRepository<PartsManual, String> {
	
	List<PartsManual> findAll(Pageable pageable);
	
	@Query(
			value = "SELECT TOP (10) serial_number,model,manual,brand_code FROM manuals.parts_manual_serial_number_look_up ORDER By serial_number desc",
			nativeQuery = true
			)
	List<PartsManual> findSerialNumberDesc();
	
	@Query(
			value = "SELECT serial_number,model,manual,brand_code FROM manuals.parts_manual_serial_number_look_up WHERE serial_number LIKE :serialSearch ORDER By serial_number desc",
			nativeQuery = true
			)
	List<PartsManual> serialNumberSearchDesc(@Param("serialSearch") String serialSearch);
	
	@Query(
			value = "SELECT serial_number,model,manual,brand_code FROM manuals.parts_manual_serial_number_look_up WHERE brand_code = :brandCode ORDER By serial_number desc",
			nativeQuery = true
			)
	List<PartsManual> brandSearchDesc(@Param("brandCode") String brandCode);

}
