package com.jlg.inspection.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionItem;
@Repository
public interface InspectionItemRepository extends CrudRepository<InspectionItem, Long> {

}
