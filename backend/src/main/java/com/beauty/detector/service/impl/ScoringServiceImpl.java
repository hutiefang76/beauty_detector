package com.beauty.detector.service.impl;

import com.beauty.detector.dto.request.FeaturesData;
import com.beauty.detector.dto.response.TypeMatchResult;
import com.beauty.detector.service.IScoringService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 评分服务实现
 */
@Slf4j
@Service
public class ScoringServiceImpl implements IScoringService {

    @Override
    public BigDecimal calculateTotalScore(FeaturesData features, TypeMatchResult typeResult, Integer age) {
        log.info("计算颜值总分");

        // 类型匹配分（权重60%）
        BigDecimal typeScore = typeResult.getMainScore();

        // 基础客观分（权重40%）
        BigDecimal baseScore = calculateBaseScore(features);

        // 综合得分
        BigDecimal totalScore = typeScore.multiply(BigDecimal.valueOf(0.60))
                .add(baseScore.multiply(BigDecimal.valueOf(0.40)));

        // 年龄校正（25岁为基准，每偏离1岁减0.02分）
        BigDecimal agePenalty = BigDecimal.valueOf(Math.abs(age - 25) * 0.02);
        totalScore = totalScore.subtract(agePenalty);

        BigDecimal result = totalScore
                .min(BigDecimal.TEN)
                .max(BigDecimal.ZERO)
                .setScale(1, RoundingMode.HALF_UP);

        log.info("颜值总分: {} (类型分:{} 基础分:{} 年龄校正:-{})",
                result, typeScore, baseScore, agePenalty);

        return result;
    }

    /**
     * 计算基础客观分
     */
    private BigDecimal calculateBaseScore(FeaturesData features) {
        // 1. 对称度（30%）
        BigDecimal symmetryScore = features.getSymmetry()
                .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);

        // 2. 三庭比例（20%）
        BigDecimal santingScore = BigDecimal.TEN
                .subtract(features.getSantingDeviation().multiply(BigDecimal.valueOf(2)))
                .max(BigDecimal.ZERO);

        // 3. 面部清晰度（10%） - 暂时固定
        BigDecimal qualityScore = BigDecimal.valueOf(8.0);

        // 4. 皮肤状态（15%） - 暂时固定，后续可接入LLM
        BigDecimal skinScore = BigDecimal.valueOf(7.5);

        // 5. 五官平均分（25%）
        BigDecimal avgFeatureScore = features.getEyeScore()
                .add(features.getNoseScore())
                .add(features.getLipScore())
                .add(features.getBrowScore())
                .add(features.getFaceShapeScore())
                .divide(BigDecimal.valueOf(5), 2, RoundingMode.HALF_UP);

        // 加权求和
        BigDecimal baseScore = symmetryScore.multiply(BigDecimal.valueOf(0.30))
                .add(santingScore.multiply(BigDecimal.valueOf(0.20)))
                .add(qualityScore.multiply(BigDecimal.valueOf(0.10)))
                .add(skinScore.multiply(BigDecimal.valueOf(0.15)))
                .add(avgFeatureScore.multiply(BigDecimal.valueOf(0.25)));

        return baseScore.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Map<String, BigDecimal> calculateDimensionScores(FeaturesData features) {
        Map<String, BigDecimal> scores = new LinkedHashMap<>();

        // 三庭
        BigDecimal santingScore = BigDecimal.TEN
                .subtract(features.getSantingDeviation().multiply(BigDecimal.valueOf(2)))
                .max(BigDecimal.ZERO)
                .setScale(1, RoundingMode.HALF_UP);
        scores.put("sanTing", santingScore);

        // 对称度
        BigDecimal symmetryScore = features.getSymmetry()
                .divide(BigDecimal.TEN, 1, RoundingMode.HALF_UP);
        scores.put("symmetry", symmetryScore);

        // 眼睛
        scores.put("eye", features.getEyeScore().setScale(1, RoundingMode.HALF_UP));

        // 鼻子
        scores.put("nose", features.getNoseScore().setScale(1, RoundingMode.HALF_UP));

        // 嘴唇
        scores.put("lip", features.getLipScore().setScale(1, RoundingMode.HALF_UP));

        // 脸型
        scores.put("faceShape", features.getFaceShapeScore().setScale(1, RoundingMode.HALF_UP));

        return scores;
    }
}
