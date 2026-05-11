package com.lineage.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "lineage_history")
public class LineageHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long lineageId;

    @Column(nullable = false, length = 20)
    private String operationType;

    @Column(nullable = false)
    private Long sourceTableId;

    @Column(nullable = false, length = 100)
    private String sourceTableName;

    @Column(nullable = false)
    private Long targetTableId;

    @Column(nullable = false, length = 100)
    private String targetTableName;

    @Column(length = 50)
    private String lineageType;

    @Column(length = 1000)
    private String transformRule;

    @Column(length = 500)
    private String description;

    private Long operateBy;

    @Column(length = 50)
    private String operateByName;

    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(updatable = false)
    private Date operateTime;
}
