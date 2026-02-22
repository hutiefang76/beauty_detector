package com.beauty.detector.service.impl;

import com.beauty.detector.dto.request.FeaturesData;
import com.beauty.detector.dto.response.TypeMatchResult;
import com.beauty.detector.engine.ScoreRuleConfig;
import com.beauty.detector.engine.ScoringEngine;
import com.beauty.detector.service.IScoreRuleService;
import com.beauty.detector.service.ITypeMatcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 类型匹配服务实现 (配置驱动)
 *
 * 评分算法完全由数据库中的 JSON 配置驱动，
 * 支持可视化编辑、冠军挑战者模型、版本管理。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TypeMatcherServiceImpl implements ITypeMatcherService {

    private final ScoringEngine scoringEngine;
    private final IScoreRuleService scoreRuleService;

    /** 氛围系 fallback 阈值 - 所有类型得分都低于此值时判定为氛围系 */
    private static final BigDecimal UNIQUE_THRESHOLD = BigDecimal.valueOf(6.5);

    /** 副类型阈值 - 次高分/最高分 > 此值时有副类型 */
    private static final BigDecimal SUB_TYPE_RATIO = BigDecimal.valueOf(0.7);

    // ========== 类型常量 ==========
    private static final String TYPE_UNIQUE = "unique";

    @Override
    public TypeMatchResult matchFemaleAdultType(FeaturesData features) {
        log.info("开始女性成年类型匹配 (配置驱动模式)");

        // 从数据库加载所有冠军模型配置
        List<ScoreRuleConfig> configs = scoreRuleService.getAllChampionConfigs();

        if (configs == null || configs.isEmpty()) {
            log.warn("数据库中无评分规则配置，返回氛围系默认结果");
            return buildUniqueTypeResult();
        }

        // 使用评分引擎计算每个类型的得分
        Map<String, BigDecimal> allScores = new LinkedHashMap<>();
        Map<String, ScoreRuleConfig> configMap = new HashMap<>();
        Map<String, ScoringEngine.ScoringResult> resultMap = new HashMap<>();

        for (ScoreRuleConfig config : configs) {
            ScoringEngine.ScoringResult result = scoringEngine.calculate(features, config);
            allScores.put(config.getTypeCode(), result.getFinalScore());
            configMap.put(config.getTypeCode(), config);
            resultMap.put(config.getTypeCode(), result);
        }

        log.info("各类型得分: {}", allScores);

        // 找出最高分类型
        Map.Entry<String, BigDecimal> maxEntry = allScores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (maxEntry == null || maxEntry.getValue().compareTo(UNIQUE_THRESHOLD) < 0) {
            return buildUniqueTypeResult();
        }

        String mainType = maxEntry.getKey();
        BigDecimal mainScore = maxEntry.getValue();

        // 找出副类型
        String subType = null;
        BigDecimal subScore = null;

        List<Map.Entry<String, BigDecimal>> sortedScores = allScores.entrySet().stream()
                .filter(e -> !e.getKey().equals(mainType))
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .toList();

        if (!sortedScores.isEmpty()) {
            Map.Entry<String, BigDecimal> secondEntry = sortedScores.get(0);
            BigDecimal ratio = secondEntry.getValue().divide(mainScore, 2, RoundingMode.HALF_UP);
            if (ratio.compareTo(SUB_TYPE_RATIO) > 0) {
                subType = secondEntry.getKey();
                subScore = secondEntry.getValue();
            }
        }

        // 构建结果
        ScoreRuleConfig mainConfig = configMap.get(mainType);
        ScoreRuleConfig subConfig = subType != null ? configMap.get(subType) : null;

        return TypeMatchResult.builder()
                .mainType(mainType)
                .mainTypeName(mainConfig.getTypeName())
                .mainScore(mainScore)
                .subType(subType)
                .subTypeName(subConfig != null ? subConfig.getTypeName() : null)
                .subScore(subScore)
                .emoji(mainConfig.getEmoji())
                .description(mainConfig.getDescription())
                .tags(mainConfig.getTags())
                .color(mainConfig.getColor())
                .allTypeScores(allScores)
                .build();
    }

    /**
     * 构建氛围系 fallback 结果
     */
    private TypeMatchResult buildUniqueTypeResult() {
        return TypeMatchResult.builder()
                .mainType(TYPE_UNIQUE)
                .mainTypeName("氛围系")
                .mainScore(BigDecimal.valueOf(7.5))
                .emoji("✨")
                .description("独特的个人风格，辨识度极高")
                .tags(Arrays.asList("独特", "个性", "辨识度"))
                .color("#cfd9df")
                .build();
    }

    @Override
    public TypeMatchResult matchMaleAdultType(FeaturesData features) {
        // TODO: 后续实现男性类型 (同样从数据库加载配置)
        throw new UnsupportedOperationException("男性类型匹配暂未实现");
    }

    @Override
    public TypeMatchResult analyzeChild(FeaturesData features, String gender) {
        throw new UnsupportedOperationException("儿童分析暂未实现");
    }

    @Override
    public TypeMatchResult analyzeElder(FeaturesData features, String gender) {
        throw new UnsupportedOperationException("中老年分析暂未实现");
    }
}
