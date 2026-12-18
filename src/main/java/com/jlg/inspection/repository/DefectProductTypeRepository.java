package com.jlg.inspection.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.DefectProductType;
@Repository
public interface DefectProductTypeRepository extends CrudRepository<DefectProductType, Long> {

}
