package com.beauty.detector.engine;

import com.beauty.detector.dto.request.FeaturesData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 配置驱动的评分引擎
 *
 * 根据 ScoreRuleConfig (JSON配置) 动态计算类型得分,
 * 支持5种评分方法: deviation / range / threshold / fixed / compound
 */
@Slf4j
@Component
public class ScoringEngine {

    /**
     * 根据规则配置计算类型得分
     *
     * @param features 面部特征数据
     * @param config   评分规则配置
     * @return 评分结果 (包含各维度得分和总分)
     */
    public ScoringResult calculate(FeaturesData features, ScoreRuleConfig config) {
        log.info("[{}] 开始评分, 规则版本: {}, 状态: {}",
                config.getTypeName(), config.getVersion(), config.getStatus());

        ScoringResult result = new ScoringResult();
        result.setTypeCode(config.getTypeCode());
        result.setTypeName(config.getTypeName());
        result.setVersion(config.getVersion());

        BigDecimal totalScore = BigDecimal.ZERO;

        for (ScoreRuleConfig.ScoringDimension dim : config.getDimensions()) {
            BigDecimal dimScore = calculateDimension(features, dim);
            BigDecimal weightedScore = dimScore.multiply(dim.getWeight());

            result.addDimensionResult(dim.getName(), dim.getLabel(), dimScore, dim.getWeight(), weightedScore);
            totalScore = totalScore.add(weightedScore);

            log.debug("[{}] 维度 {} ({}): 原始分={}, 权重={}, 加权分={}",
                    config.getTypeName(), dim.getLabel(), dim.getName(),
                    dimScore, dim.getWeight(), weightedScore);
        }

        BigDecimal finalScore = totalScore
                .min(BigDecimal.TEN).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        result.setFinalScore(finalScore);
        log.info("[{}] 最终得分: {}", config.getTypeName(), finalScore);

        return result;
    }

    /**
     * 计算单个维度得分
     */
    private BigDecimal calculateDimension(FeaturesData features, ScoreRuleConfig.ScoringDimension dim) {
        return switch (dim.getScoringMethod()) {
            case "deviation" -> calculateDeviation(features, dim);
            case "range" -> calculateRange(features, dim);
            case "threshold" -> calculateThreshold(features, dim);
            case "fixed" -> dim.getFixedScore() != null ? dim.getFixedScore() : BigDecimal.valueOf(7.5);
            case "compound" -> calculateCompound(features, dim);
            default -> {
                log.warn("未知评分方法: {}, 使用默认值7.0", dim.getScoringMethod());
                yield BigDecimal.valueOf(7.0);
            }
        };
    }

    /**
     * 偏差法: score = 10 - |actual - idealValue| * penalty
     */
    private BigDecimal calculateDeviation(FeaturesData features, ScoreRuleConfig.ScoringDimension dim) {
        BigDecimal actual = getFeatureValue(features, dim.getFeature());
        if (actual == null) return BigDecimal.valueOf(7.0);

        BigDecimal deviation = actual.subtract(dim.getIdealValue()).abs();
        BigDecimal score = BigDecimal.TEN
                .subtract(deviation.multiply(dim.getPenalty()))
                .max(BigDecimal.ZERO);

        return score.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 区间法: 按区间匹配得分
     */
    private BigDecimal calculateRange(FeaturesData features, ScoreRuleConfig.ScoringDimension dim) {
        BigDecimal actual = getFeatureValue(features, dim.getFeature());
        if (actual == null) return BigDecimal.valueOf(7.0);

        for (ScoreRuleConfig.ScoreRange range : dim.getRanges()) {
            if (actual.compareTo(range.getMin()) >= 0 && actual.compareTo(range.getMax()) < 0) {
                return range.getScore();
            }
        }

        // 没有匹配的区间，使用最后一个区间的分数或默认值
        if (!dim.getRanges().isEmpty()) {
            return dim.getRanges().get(dim.getRanges().size() - 1).getScore();
        }
        return BigDecimal.valueOf(5.0);
    }

    /**
     * 阈值法: 超过/低于阈值得高分，否则低分
     */
    private BigDecimal calculateThreshold(FeaturesData features, ScoreRuleConfig.ScoringDimension dim) {
        BigDecimal actual = getFeatureValue(features, dim.getFeature());
        if (actual == null) return BigDecimal.valueOf(7.0);

        BigDecimal highScore = dim.getHighScore() != null ? dim.getHighScore() : BigDecimal.TEN;
        BigDecimal lowScore = dim.getLowScore() != null ? dim.getLowScore() : BigDecimal.valueOf(6.0);

        boolean meets;
        if ("lt".equals(dim.getThresholdDirection())) {
            meets = actual.compareTo(dim.getThreshold()) < 0;
        } else {
            meets = actual.compareTo(dim.getThreshold()) > 0;
        }

        return meets ? highScore : lowScore;
    }

    /**
     * 复合条件法: 多字段联合判断
     */
    private BigDecimal calculateCompound(FeaturesData features, ScoreRuleConfig.ScoringDimension dim) {
        if (dim.getConditions() == null || dim.getConditions().isEmpty()) {
            return BigDecimal.valueOf(7.0);
        }

        // 从前到后匹配，第一个满足的条件生效
        for (ScoreRuleConfig.CompoundCondition condition : dim.getConditions()) {
            boolean allMatch = true;
            for (ScoreRuleConfig.FieldCondition fc : condition.getFieldConditions()) {
                if (!evaluateFieldCondition(features, fc)) {
                    allMatch = false;
                    break;
                }
            }
            if (allMatch) {
                return condition.getScore();
            }
        }

        // 没有条件匹配，使用默认值
        return BigDecimal.valueOf(7.0);
    }

    /**
     * 评估单个字段条件
     */
    private boolean evaluateFieldCondition(FeaturesData features, ScoreRuleConfig.FieldCondition fc) {
        if ("in".equals(fc.getOperator())) {
            // 字符串匹配
            String strValue = getFeatureStringValue(features, fc.getFeature());
            return strValue != null && fc.getValues() != null && fc.getValues().contains(strValue);
        }

        BigDecimal actual = getFeatureValue(features, fc.getFeature());
        if (actual == null) return false;

        return switch (fc.getOperator()) {
            case "gt" -> actual.compareTo(fc.getValue()) > 0;
            case "gte" -> actual.compareTo(fc.getValue()) >= 0;
            case "lt" -> actual.compareTo(fc.getValue()) < 0;
            case "lte" -> actual.compareTo(fc.getValue()) <= 0;
            case "eq" -> actual.compareTo(fc.getValue()) == 0;
            default -> false;
        };
    }

    /**
     * 反射获取FeaturesData数值字段
     */
    private BigDecimal getFeatureValue(FeaturesData features, String fieldName) {
        try {
            Field field = FeaturesData.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(features);
            if (value instanceof BigDecimal) {
                return (BigDecimal) value;
            }
            return null;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.warn("无法获取特征字段: {}", fieldName);
            return null;
        }
    }

    /**
     * 反射获取FeaturesData字符串字段
     */
    private String getFeatureStringValue(FeaturesData features, String fieldName) {
        try {
            Field field = FeaturesData.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(features);
            return value != null ? value.toString() : null;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.warn("无法获取特征字段: {}", fieldName);
            return null;
        }
    }

    /**
     * 评分结果
     */
    @lombok.Data
    public static class ScoringResult {
        private String typeCode;
        private String typeName;
        private String version;
        private BigDecimal finalScore = BigDecimal.ZERO;
        private List<DimensionResult> dimensionResults = new ArrayList<>();

        public void addDimensionResult(String name, String label,
                                       BigDecimal score, BigDecimal weight, BigDecimal weightedScore) {
            dimensionResults.add(new DimensionResult(name, label, score, weight, weightedScore));
        }
    }

    /**
     * 维度评分结果
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class DimensionResult {
        private String name;
        private String label;
        private BigDecimal score;
        private BigDecimal weight;
        private BigDecimal weightedScore;
    }
}
