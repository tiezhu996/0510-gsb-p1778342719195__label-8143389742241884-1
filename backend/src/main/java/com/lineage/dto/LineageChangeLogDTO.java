package com.lineage.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class LineageChangeLogDTO {

    private Long id;

    private Long lineageId;

    private String operationType;

    private Long sourceTableId;

    private String sourceTableName;

    private Long targetTableId;

    private String targetTableName;

    private String lineageType;

    private String transformRule;

    private String description;

    private Long operatorId;

    private String operatorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operationTime;
}
