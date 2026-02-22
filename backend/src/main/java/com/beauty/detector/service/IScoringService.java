package com.beauty.detector.service;

import com.beauty.detector.dto.request.FeaturesData;
import com.beauty.detector.dto.response.TypeMatchResult;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 评分服务接口
 */
public interface IScoringService {

    /**
     * 计算颜值总分
     *
     * @param features 面部特征
     * @param typeResult 类型匹配结果
     * @param age 年龄
     * @return 总分（0-10）
     */
    BigDecimal calculateTotalScore(FeaturesData features, TypeMatchResult typeResult, Integer age);

    /**
     * 计算各维度评分
     *
     * @param features 面部特征
     * @return 各维度得分 Map
     */
    Map<String, BigDecimal> calculateDimensionScores(FeaturesData features);
}
