package com.jlg.inspection.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.DefectTree;

@Repository
public interface DefectTreeRepository extends CrudRepository<DefectTree, Long> {

	@Query(
			value = "SELECT TOP (1) tree_version FROM inspection.defect_tree_james ORDER BY tree_version DESC",
			nativeQuery = true
		)
		Long getLatestDefectVersionNumber();
	
	@Query(
			value = "SELECT TOP (1) tree_id, tree_version, tree_json, create_date FROM inspection.defect_tree_james WHERE tree_version = :version ORDER By create_date DESC",
			nativeQuery = true
		)
		DefectTree getDefectTreeByVersion(@Param("version") int version);
}
