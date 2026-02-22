package com.beauty.detector.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 分析响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {

    /** 分析记录ID */
    private Long analysisId;

    /** 性别 */
    private String gender;

    /** 年龄 */
    private Integer age;

    /** 美人类型结果 */
    private TypeMatchResult beautyType;

    /** 颜值总分 */
    private BigDecimal totalScore;

    /** 各维度评分 */
    private Map<String, BigDecimal> dimensionScores;

    /** 详细分析 */
    private DetailedAnalysis detailedAnalysis;

    /** 建议 */
    private List<Suggestion> suggestions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetailedAnalysis {
        /** 三庭分析 */
        private SanTingDetail sanTing;

        /** 脸型 */
        private FeatureDetail faceShape;

        /** 眼睛 */
        private FeatureDetail eye;

        /** 鼻子 */
        private FeatureDetail nose;

        /** 嘴唇 */
        private FeatureDetail lip;

        /** 眉毛 */
        private FeatureDetail brow;

        /** 对称性 */
        private SymmetryDetail symmetry;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SanTingDetail {
        /** 上庭比例 */
        private BigDecimal upper;

        /** 中庭比例 */
        private BigDecimal mid;

        /** 下庭比例 */
        private BigDecimal lower;

        /** 得分 */
        private BigDecimal score;

        /** 分析文字 */
        private String analysis;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FeatureDetail {
        /** 类型 */
        private String type;

        /** 得分 */
        private BigDecimal score;

        /** 描述 */
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SymmetryDetail {
        /** 对称度 */
        private BigDecimal score;

        /** 等级 */
        private String level;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Suggestion {
        /** 建议标题 */
        private String title;

        /** 建议内容 */
        private String content;
    }
}
