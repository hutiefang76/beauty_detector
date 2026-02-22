package com.beauty.detector.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评分规则配置表
 */
@Data
@TableName("score_rule")
public class ScoreRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 类型代码 (sweet/queen/classical/salt/light/dark/loli/unique) */
    private String typeCode;

    /** 类型名称 */
    private String typeName;

    /** 规则版本号 */
    private String version;

    /**
     * 模型状态:
     * champion  - 冠军模型 (生产使用)
     * challenger - 挑战者模型 (AB测试)
     * draft     - 草稿
     * archived  - 已归档
     */
    private String status;

    /** 流量比例 (0-100), champion默认100 */
    private Integer trafficPercent;

    /** 规则配置JSON (ScoreRuleConfig) */
    private String configJson;

    /** 创建人 */
    private String createdBy;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
