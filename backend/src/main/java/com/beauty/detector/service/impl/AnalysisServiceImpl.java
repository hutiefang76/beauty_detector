package com.beauty.detector.service.impl;

import com.beauty.detector.dto.request.AnalysisRequest;
import com.beauty.detector.dto.request.FeaturesData;
import com.beauty.detector.dto.response.AnalysisResponse;
import com.beauty.detector.dto.response.TypeMatchResult;
import com.beauty.detector.service.IAnalysisService;
import com.beauty.detector.service.IScoringService;
import com.beauty.detector.service.ITypeMatcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 分析服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements IAnalysisService {

    private final ITypeMatcherService typeMatcherService;
    private final IScoringService scoringService;

    @Override
    public AnalysisResponse analyze(AnalysisRequest request, String sessionId, Long userId) {
        log.info("开始分析: sessionId={}, userId={}", sessionId, userId);

        FeaturesData features = request.getFeatures();

        // TODO: 调用Face++ API获取性别和年龄
        // 暂时使用模拟数据
        String gender = "Female";
        Integer age = 25;

        // Step 1: 根据性别年龄分流
        TypeMatchResult typeResult;
        if ("Female".equals(gender) && age >= 18 && age <= 55) {
            // 女性成年
            typeResult = typeMatcherService.matchFemaleAdultType(features);
        } else {
            // TODO: 其他分支
            throw new UnsupportedOperationException("暂不支持该性别/年龄段");
        }

        // Step 2: 计算总分
        BigDecimal totalScore = scoringService.calculateTotalScore(features, typeResult, age);

        // Step 3: 计算各维度得分
        Map<String, BigDecimal> dimensionScores = scoringService.calculateDimensionScores(features);

        // Step 4: 生成详细分析
        AnalysisResponse.DetailedAnalysis detailedAnalysis = buildDetailedAnalysis(features, dimensionScores);

        // Step 5: 生成建议
        List<AnalysisResponse.Suggestion> suggestions = buildSuggestions(typeResult, features);

        // Step 6: 保存到数据库
        // TODO: 实现保存逻辑
        Long analysisId = System.currentTimeMillis(); // 暂时用时间戳

        // Step 7: 构建响应
        return AnalysisResponse.builder()
                .analysisId(analysisId)
                .gender(gender)
                .age(age)
                .beautyType(typeResult)
                .totalScore(totalScore)
                .dimensionScores(dimensionScores)
                .detailedAnalysis(detailedAnalysis)
                .suggestions(suggestions)
                .build();
    }

    @Override
    public AnalysisResponse getAnalysisById(Long analysisId) {
        // TODO: 从数据库查询
        throw new UnsupportedOperationException("暂未实现");
    }

    /**
     * 构建详细分析
     */
    private AnalysisResponse.DetailedAnalysis buildDetailedAnalysis(
            FeaturesData features, Map<String, BigDecimal> dimensionScores) {

        // 三庭分析
        String santingAnalysis = analyzeSanTing(features);
        AnalysisResponse.SanTingDetail sanTing = AnalysisResponse.SanTingDetail.builder()
                .upper(features.getUpperRatio())
                .mid(features.getMidRatio())
                .lower(features.getLowerRatio())
                .score(dimensionScores.get("sanTing"))
                .analysis(santingAnalysis)
                .build();

        // 脸型
        AnalysisResponse.FeatureDetail faceShape = AnalysisResponse.FeatureDetail.builder()
                .type(features.getFaceShape())
                .score(features.getFaceShapeScore())
                .description("脸型" + features.getFaceShape())
                .build();

        // 眼睛
        AnalysisResponse.FeatureDetail eye = AnalysisResponse.FeatureDetail.builder()
                .type(features.getEyeType())
                .score(features.getEyeScore())
                .description(describeEye(features.getEyeType()))
                .build();

        // 鼻子
        AnalysisResponse.FeatureDetail nose = AnalysisResponse.FeatureDetail.builder()
                .type(features.getNoseType())
                .score(features.getNoseScore())
                .description(describeNose(features.getNoseType()))
                .build();

        // 嘴唇
        AnalysisResponse.FeatureDetail lip = AnalysisResponse.FeatureDetail.builder()
                .type(features.getLipType())
                .score(features.getLipScore())
                .description(describeLip(features.getLipType()))
                .build();

        // 眉毛
        AnalysisResponse.FeatureDetail brow = AnalysisResponse.FeatureDetail.builder()
                .type(features.getBrowType())
                .score(features.getBrowScore())
                .description("眉形自然，与整体五官协调")
                .build();

        // 对称性
        String symmetryLevel = getSymmetryLevel(features.getSymmetry());
        AnalysisResponse.SymmetryDetail symmetry = AnalysisResponse.SymmetryDetail.builder()
                .score(features.getSymmetry())
                .level(symmetryLevel)
                .build();

        return AnalysisResponse.DetailedAnalysis.builder()
                .sanTing(sanTing)
                .faceShape(faceShape)
                .eye(eye)
                .nose(nose)
                .lip(lip)
                .brow(brow)
                .symmetry(symmetry)
                .build();
    }

    /**
     * 分析三庭
     */
    private String analyzeSanTing(FeaturesData features) {
        double deviation = features.getSantingDeviation().doubleValue();

        if (deviation < 3.0) {
            return "✨ 三庭比例非常标准，接近黄金比例！";
        } else if (deviation < 6.0) {
            return "👍 三庭比例比较均衡，面部协调度高。";
        } else {
            double mid = features.getMidRatio().doubleValue();
            if (mid < 31) {
                return "中庭偏短，显得可爱减龄。";
            } else if (mid > 35) {
                return "中庭偏长，显得成熟大气。";
            } else {
                return "三庭比例各有特色。";
            }
        }
    }

    /**
     * 描述眼型
     */
    private String describeEye(String eyeType) {
        return switch (eyeType) {
            case "圆眼" -> "眼睛圆润，显得天真可爱";
            case "杏眼" -> "眼型标准，眼神明亮";
            case "丹凤眼" -> "眼尾上扬，具有东方韵味";
            case "桃花眼", "下垂眼" -> "眼尾微垂，自带温柔感";
            default -> "眼型比例适中";
        };
    }

    /**
     * 描述鼻型
     */
    private String describeNose(String noseType) {
        return switch (noseType) {
            case "窄鼻" -> "鼻翼窄小，显得精致";
            case "宽鼻" -> "鼻翼偏宽，可通过修容优化";
            case "高挺鼻" -> "鼻梁高挺，立体感强";
            default -> "鼻型比例适中";
        };
    }

    /**
     * 描述唇型
     */
    private String describeLip(String lipType) {
        return switch (lipType) {
            case "厚唇" -> "嘴唇饱满，显得性感";
            case "薄唇" -> "嘴唇偏薄，显得精致";
            default -> "唇形比例适中";
        };
    }

    /**
     * 对称性等级
     */
    private String getSymmetryLevel(BigDecimal symmetry) {
        double value = symmetry.doubleValue();
        if (value > 90) return "极高";
        if (value > 80) return "高";
        if (value > 70) return "良好";
        return "一般";
    }

    /**
     * 构建建议
     */
    private List<AnalysisResponse.Suggestion> buildSuggestions(
            TypeMatchResult typeResult, FeaturesData features) {

        List<AnalysisResponse.Suggestion> suggestions = new ArrayList<>();

        // 根据类型给建议
        String mainType = typeResult.getMainType();

        if ("sweet".equals(mainType)) {
            suggestions.add(new AnalysisResponse.Suggestion(
                    "眼妆建议",
                    "使用粉色或橘色眼影打底，下眼线加珠光提亮，强调眼睛的甜美感"
            ));
            suggestions.add(new AnalysisResponse.Suggestion(
                    "唇妆建议",
                    "选择果汁唇妆或咬唇妆，粉色、橘色系唇膏最适合你"
            ));
        } else if ("queen".equals(mainType)) {
            suggestions.add(new AnalysisResponse.Suggestion(
                    "眼妆建议",
                    "深色眼影晕染，拉长眼尾，眼线可适当加粗，强调气场"
            ));
            suggestions.add(new AnalysisResponse.Suggestion(
                    "修容建议",
                    "加强颧骨和下颌线的修容，突出立体感和成熟感"
            ));
        }

        // 根据具体特征给建议
        if ("宽鼻".equals(features.getNoseType())) {
            suggestions.add(new AnalysisResponse.Suggestion(
                    "鼻部修容",
                    "在鼻翼两侧使用比肤色深一号的修容粉，鼻梁打高光，可显鼻翼收窄"
            ));
        }

        if ("宽眼距".equals(features.getEyeDistType())) {
            suggestions.add(new AnalysisResponse.Suggestion(
                    "眼妆技巧",
                    "眼影和眼线重点在内眼角，使用深色眼影在内眼角晕染，视觉上拉近眼距"
            ));
        } else if ("窄眼距".equals(features.getEyeDistType())) {
            suggestions.add(new AnalysisResponse.Suggestion(
                    "眼妆技巧",
                    "眼影重点在外眼角，内眼角留白或使用浅色提亮，拉宽眼距"
            ));
        }

        return suggestions;
    }
}
