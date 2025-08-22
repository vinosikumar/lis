package com.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.registration.model.GroupTaskDetail;
import java.util.List;

@Repository
public interface GroupTaskDetailRepository extends JpaRepository<GroupTaskDetail, Long> {
    List<GroupTaskDetail> findByGroupTaskCodeAndSectionCode(String groupTaskCode, String sectionCode);
} 