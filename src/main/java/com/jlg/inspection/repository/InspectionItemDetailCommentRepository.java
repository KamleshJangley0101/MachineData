package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionItemDetailComment;
@Repository
public interface InspectionItemDetailCommentRepository extends CrudRepository<InspectionItemDetailComment, Long> {

	@Query(
			value = "SELECT inspection_item_detail_comment_id, inspection_item_detail_id, username, comment, comment_date FROM inspection.inspection_item_detail_comments WHERE inspection_item_detail_id = :inspection_item_detail_id ORDER By comment_date DESC",
			nativeQuery = true
		)
		List<InspectionItemDetailComment> findItemDetailCommentsByItemDetailIdDesc(@Param("inspection_item_detail_id") long inspection_item_detail_id);
}
