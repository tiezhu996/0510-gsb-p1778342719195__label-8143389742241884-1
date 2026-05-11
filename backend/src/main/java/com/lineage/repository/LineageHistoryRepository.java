package com.lineage.repository;

import com.lineage.entity.LineageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 血缘变更历史数据访问层
 */
@Repository
public interface LineageHistoryRepository extends JpaRepository<LineageHistory, Long> {

    /**
     * 根据血缘关系ID查询变更历史，按操作时间倒序排列
     */
    List<LineageHistory> findByLineageIdOrderByOperateTimeDesc(Long lineageId);

    /**
     * 查询所有变更历史，按操作时间倒序排列
     */
    List<LineageHistory> findAllByOrderByOperateTimeDesc();
}
