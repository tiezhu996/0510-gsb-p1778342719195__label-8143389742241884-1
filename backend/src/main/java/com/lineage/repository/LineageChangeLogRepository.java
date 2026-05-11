package com.lineage.repository;

import com.lineage.entity.LineageChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineageChangeLogRepository extends JpaRepository<LineageChangeLog, Long> {

    List<LineageChangeLog> findByLineageIdOrderByOperationTimeDesc(Long lineageId);

    List<LineageChangeLog> findAllByOrderByOperationTimeDesc();
}
