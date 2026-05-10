package com.lineage.service;

import com.lineage.dto.LineageChangeLogDTO;
import com.lineage.dto.LineageGraphDTO;
import com.lineage.dto.LineageGraphDTO.GraphEdge;
import com.lineage.dto.LineageGraphDTO.GraphNode;
import com.lineage.entity.DataColumn;
import com.lineage.entity.DataLineage;
import com.lineage.entity.DataSource;
import com.lineage.entity.DataTable;
import com.lineage.entity.LineageChangeLog;
import com.lineage.entity.User;
import com.lineage.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据血缘服务类
 */
@Service
public class LineageService {

    private static final Logger logger = LoggerFactory.getLogger(LineageService.class);

    @Autowired
    private DataLineageRepository lineageRepository;

    @Autowired
    private DataTableRepository tableRepository;

    @Autowired
    private DataColumnRepository columnRepository;

    @Autowired
    private DataSourceRepository sourceRepository;

    @Autowired
    private LineageChangeLogRepository changeLogRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取所有血缘关系
     */
    @Transactional(readOnly = true)
    public List<DataLineage> getAllLineages() {
        logger.debug("获取所有血缘关系");
        return lineageRepository.findAll();
    }

    /**
     * 创建血缘关系
     */
    @Transactional
    public DataLineage createLineage(DataLineage lineage, Long userId) {
        logger.info("创建血缘关系");
        lineage.setCreateBy(userId);
        DataLineage saved = lineageRepository.save(lineage);

        LineageChangeLog changeLog = new LineageChangeLog();
        changeLog.setLineageId(saved.getId());
        changeLog.setOperationType("CREATE");
        changeLog.setSourceTableId(saved.getSourceTableId());
        changeLog.setTargetTableId(saved.getTargetTableId());
        changeLog.setLineageType(saved.getLineageType());
        changeLog.setTransformRule(saved.getTransformRule());
        changeLog.setDescription(saved.getDescription());
        changeLog.setOperatorId(userId);
        changeLogRepository.save(changeLog);

        return saved;
    }

    /**
     * 删除血缘关系
     */
    @Transactional
    public void deleteLineage(Long id, Long userId) {
        logger.info("删除血缘关系: {}", id);
        DataLineage lineage = lineageRepository.findById(id).orElse(null);
        if (lineage != null) {
            LineageChangeLog changeLog = new LineageChangeLog();
            changeLog.setLineageId(lineage.getId());
            changeLog.setOperationType("DELETE");
            changeLog.setSourceTableId(lineage.getSourceTableId());
            changeLog.setTargetTableId(lineage.getTargetTableId());
            changeLog.setLineageType(lineage.getLineageType());
            changeLog.setTransformRule(lineage.getTransformRule());
            changeLog.setDescription(lineage.getDescription());
            changeLog.setOperatorId(userId);
            changeLogRepository.save(changeLog);

            lineageRepository.deleteById(id);
        }
    }

    /**
     * 根据表ID获取血缘图谱
     */
    @Transactional(readOnly = true)
    public LineageGraphDTO getLineageGraph(Long tableId) {
        logger.info("获取表{}的血缘图谱", tableId);

        // 获取该表的所有血缘关系
        List<DataLineage> lineages = lineageRepository.findAllByTableId(tableId);

        // 收集所有相关的表ID
        Set<Long> tableIds = new HashSet<>();
        tableIds.add(tableId);
        for (DataLineage lineage : lineages) {
            tableIds.add(lineage.getSourceTableId());
            tableIds.add(lineage.getTargetTableId());
        }

        // 获取所有相关表信息
        Map<Long, DataTable> tableMap = tableRepository.findAllById(tableIds)
                .stream()
                .collect(Collectors.toMap(DataTable::getId, t -> t));

        // 获取数据源信息
        Set<Long> sourceIds = tableMap.values().stream()
                .map(DataTable::getSourceId)
                .collect(Collectors.toSet());
        Map<Long, DataSource> sourceMap = sourceRepository.findAllById(sourceIds)
                .stream()
                .collect(Collectors.toMap(DataSource::getId, s -> s));

        // 构建节点
        List<GraphNode> nodes = new ArrayList<>();
        for (DataTable table : tableMap.values()) {
            DataSource source = sourceMap.get(table.getSourceId());
            String sourceName = source != null ? source.getName() : "未知";

            GraphNode node = new GraphNode(
                    "table_" + table.getId(),
                    table.getTableName(),
                    "table",
                    table.getId(),
                    null,
                    sourceName);
            nodes.add(node);
        }

        // 构建边
        List<GraphEdge> edges = new ArrayList<>();
        for (DataLineage lineage : lineages) {
            GraphEdge edge = new GraphEdge(
                    "lineage_" + lineage.getId(),
                    "table_" + lineage.getSourceTableId(),
                    "table_" + lineage.getTargetTableId(),
                    lineage.getTransformRule(),
                    lineage.getLineageType());
            edges.add(edge);
        }

        return new LineageGraphDTO(nodes, edges);
    }

    /**
     * 搜索血缘关系
     */
    @Transactional(readOnly = true)
    public LineageGraphDTO searchLineage(String tableName) {
        logger.info("搜索血缘关系: {}", tableName);

        // 查找匹配的表
        List<DataTable> tables = tableRepository.findByTableNameContaining(tableName);
        if (tables.isEmpty()) {
            return new LineageGraphDTO(new ArrayList<>(), new ArrayList<>());
        }

        // 返回第一个匹配表的血缘图谱
        return getLineageGraph(tables.get(0).getId());
    }

    @Transactional(readOnly = true)
    public List<LineageChangeLogDTO> getChangeLogsByLineageId(Long lineageId) {
        logger.info("获取血缘关系{}的变更历史", lineageId);
        List<LineageChangeLog> logs = changeLogRepository.findByLineageIdOrderByOperationTimeDesc(lineageId);
        return convertToDTO(logs);
    }

    @Transactional(readOnly = true)
    public List<LineageChangeLogDTO> getAllChangeLogs() {
        logger.info("获取所有变更历史");
        List<LineageChangeLog> logs = changeLogRepository.findAllByOrderByOperationTimeDesc();
        return convertToDTO(logs);
    }

    private List<LineageChangeLogDTO> convertToDTO(List<LineageChangeLog> logs) {
        Set<Long> tableIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        for (LineageChangeLog log : logs) {
            tableIds.add(log.getSourceTableId());
            tableIds.add(log.getTargetTableId());
            userIds.add(log.getOperatorId());
        }

        Map<Long, DataTable> tableMap = tableIds.isEmpty() ? new HashMap<>()
                : tableRepository.findAllById(tableIds).stream()
                        .collect(Collectors.toMap(DataTable::getId, t -> t));

        Map<Long, User> userMap = userIds.isEmpty() ? new HashMap<>()
                : userRepository.findAllById(userIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u));

        return logs.stream().map(log -> {
            LineageChangeLogDTO dto = new LineageChangeLogDTO();
            dto.setId(log.getId());
            dto.setLineageId(log.getLineageId());
            dto.setOperationType(log.getOperationType());
            dto.setSourceTableId(log.getSourceTableId());
            dto.setTargetTableId(log.getTargetTableId());
            dto.setLineageType(log.getLineageType());
            dto.setTransformRule(log.getTransformRule());
            dto.setDescription(log.getDescription());
            dto.setOperatorId(log.getOperatorId());
            dto.setOperationTime(log.getOperationTime());

            DataTable sourceTable = tableMap.get(log.getSourceTableId());
            dto.setSourceTableName(sourceTable != null ? sourceTable.getTableName() : "未知表");
            DataTable targetTable = tableMap.get(log.getTargetTableId());
            dto.setTargetTableName(targetTable != null ? targetTable.getTableName() : "未知表");

            User operator = userMap.get(log.getOperatorId());
            dto.setOperatorName(operator != null ? operator.getRealName() : "未知用户");

            return dto;
        }).collect(Collectors.toList());
    }
}
