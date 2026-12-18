package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.JLGModel;
@Repository
public interface ModelLookUpRepository extends CrudRepository<JLGModel, String> {
	
	@Query(
			value = "SELECT TOP (10) xa_model,publication_model FROM manuals.jlg_models_look_up ORDER By xa_model desc",
			nativeQuery = true
			)
	List<JLGModel> findTopTenXADesc();
	
	@Query(
			value = "SELECT xa_model,publication_model FROM manuals.jlg_models_look_up WHERE xa_model LIKE :xaModel ORDER By xa_model desc",
			nativeQuery = true
			)
	List<JLGModel> searchXaModelDesc(@Param("xaModel") String xaModel);

}
