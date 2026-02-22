package com.beauty.detector.engine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评分规则配置 (JSON序列化/反序列化)
 *
 * 示例JSON结构:
 * {
 *   "typeCode": "sweet",
 *   "typeName": "甜美系",
 *   "version": "1.0.0",
 *   "status": "champion",
 *   "emoji": "🌸",
 *   "description": "笑起来让人心动的邻家感",
 *   "tags": ["可爱", "亲和力", "少女感"],
 *   "color": "#ff9a9e",
 *   "dimensions": [...]
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreRuleConfig {

    /** 类型代码 (sweet/queen/classical...) */
    private String typeCode;

    /** 类型名称 (甜美系/御姐系...) */
    private String typeName;

    /** 规则版本号 */
    private String version;

    /** 模型状态: champion(冠军) / challenger(挑战者) / draft(草稿) / archived(归档) */
    private String status;

    /** Emoji图标 */
    private String emoji;

    /** 类型描述 */
    private String description;

    /** 特征标签 */
    private List<String> tags;

    /** 主题色 */
    private String color;

    /** 流量比例 (0-100), champion默认100, challenger如10表示10%流量 */
    private Integer trafficPercent;

    /** 评分维度列表 */
    private List<ScoringDimension> dimensions;

    /**
     * 单个评分维度
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoringDimension {

        /** 维度标识 (face, mid, eye...) */
        private String name;

        /** 维度显示名 (脸型, 中庭, 眼睛...) */
        private String label;

        /** 权重 (0.0 ~ 1.0, 所有维度权重之和应为1.0) */
        private BigDecimal weight;

        /** 对应FeaturesData的字段名 */
        private String feature;

        /**
         * 评分方法:
         * - deviation: 偏差法, score = 10 - |actual - idealValue| * penalty
         * - range: 区间法, 根据ranges数组匹配
         * - threshold: 阈值法, 超过阈值得满分否则低分
         * - fixed: 固定分, 使用fixedScore
         * - compound: 复合条件, 使用conditions数组
         */
        private String scoringMethod;

        /** 偏差法: 理想值 */
        private BigDecimal idealValue;

        /** 偏差法: 惩罚系数 */
        private BigDecimal penalty;

        /** 阈值法: 阈值 */
        private BigDecimal threshold;

        /** 阈值法: 方向 (gt=大于阈值得高分, lt=小于阈值得高分) */
        private String thresholdDirection;

        /** 阈值法: 满足时得分 */
        private BigDecimal highScore;

        /** 阈值法: 不满足时得分 */
        private BigDecimal lowScore;

        /** 固定分 */
        private BigDecimal fixedScore;

        /** 区间法: 分段规则 */
        private List<ScoreRange> ranges;

        /** 复合条件法: 条件列表 */
        private List<CompoundCondition> conditions;
    }

    /**
     * 区间评分规则
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreRange {

        /** 区间下界 (包含) */
        private BigDecimal min;

        /** 区间上界 (不包含) */
        private BigDecimal max;

        /** 该区间得分 */
        private BigDecimal score;

        /** 区间标签 (最优/良好/一般) */
        private String label;
    }

    /**
     * 复合条件 (多字段联合判断)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompoundCondition {

        /** 条件表达式列表 (AND关系) */
        private List<FieldCondition> fieldConditions;

        /** 满足所有条件时的得分 */
        private BigDecimal score;

        /** 条件描述 */
        private String label;
    }

    /**
     * 单字段条件
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldCondition {

        /** FeaturesData字段名 */
        private String feature;

        /** 比较运算符: gt, gte, lt, lte, eq, in */
        private String operator;

        /** 比较值 */
        private BigDecimal value;

        /** in运算符的值列表 (字符串匹配) */
        private List<String> values;
    }
}
