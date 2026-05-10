package com.lineage.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.util.Date;

/**
 * 数据血缘变更历史实体类
 */
@Data
@Entity
@Table(name = "lineage_history")
public class LineageHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long lineageId; // 血缘关系ID

    @Column(nullable = false, length = 20)
    private String operationType; // 操作类型: CREATE(创建), DELETE(删除)

    @Column(nullable = false)
    private Long sourceTableId; // 源表ID

    @Column(nullable = false)
    private Long targetTableId; // 目标表ID

    @Column(length = 50)
    private String lineageType; // 血缘类型: TABLE(表级), COLUMN(列级)

    @Column(length = 1000)
    private String transformRule; // 转换规则

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private Long operatorId; // 操作人ID

    @Column(length = 50)
    private String operatorName; // 操作人姓名（冗余存储，便于查询）

    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(updatable = false)
    private Date operateTime; // 操作时间
}
