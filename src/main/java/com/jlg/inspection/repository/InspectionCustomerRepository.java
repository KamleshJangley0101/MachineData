package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionCustomer;
@Repository
public interface InspectionCustomerRepository extends CrudRepository<InspectionCustomer, String> {
	
	@Query(
			value = "SELECT customer_number, customer_name, contact_email, notification_email, street_address, city, state, zip_code, country, active_flag  FROM inspection.customer WHERE active_flag = 'Y'",
			nativeQuery = true
		)
		List<InspectionCustomer> getActiveCustomers();

}
