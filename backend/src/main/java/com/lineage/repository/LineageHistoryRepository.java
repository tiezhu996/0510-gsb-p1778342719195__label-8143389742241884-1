package com.lineage.repository;

import com.lineage.entity.LineageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineageHistoryRepository extends JpaRepository<LineageHistory, Long> {

    List<LineageHistory> findByLineageIdOrderByOperateTimeDesc(Long lineageId);

    List<LineageHistory> findBySourceTableIdOrTargetTableIdOrderByOperateTimeDesc(Long sourceTableId, Long targetTableId);

    List<LineageHistory> findAllByOrderByOperateTimeDesc();
}
