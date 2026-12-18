package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.ProductCode;
@Repository
public interface ProductCodeRepository extends CrudRepository<ProductCode, String> {
	
	@Query(
			value = "SELECT product_code, product_code_description, inspection_plan_id, active_flag FROM inspection.product_code_lookup WHERE active_flag = 'Y'",
			nativeQuery = true
		)
		List<ProductCode> getActiveProductCodes();

}
