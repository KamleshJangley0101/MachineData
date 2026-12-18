package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.Location;
@Repository
public interface LocationRepository extends CrudRepository<Location, String> {
	
	@Query(
			value = "SELECT location_code, location_name, warehouse_code, contact_name, contact_email, active_flag, create_date, created_by FROM inspection.location WHERE active_flag = 'Y'",
			nativeQuery = true
		)
		List<Location> getActiveLocations();
}
