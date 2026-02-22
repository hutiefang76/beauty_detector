package com.beauty.detector.service;

import com.beauty.detector.engine.ScoreRuleConfig;
import com.beauty.detector.entity.ScoreRule;

import java.util.List;

/**
 * 评分规则管理服务接口
 */
public interface IScoreRuleService {

    /**
     * 获取某类型的冠军模型配置
     */
    ScoreRuleConfig getChampionConfig(String typeCode);

    /**
     * 获取所有冠军模型配置
     */
    List<ScoreRuleConfig> getAllChampionConfigs();

    /**
     * 根据AB测试选择模型
     */
    ScoreRuleConfig selectModelByABTest(String typeCode, String userId);

    /**
     * 创建新规则
     */
    ScoreRule createRule(ScoreRuleConfig config, String createdBy, String remark);

    /**
     * 更新规则
     */
    ScoreRule updateRule(Long ruleId, ScoreRuleConfig config, String remark);

    /**
     * 将挑战者提升为冠军
     */
    void promoteToChampion(Long challengerRuleId);

    /**
     * 归档规则
     */
    void archiveRule(Long ruleId);

    /**
     * 获取所有规则
     */
    List<ScoreRule> listAllRules();

    /**
     * 获取某类型的所有版本
     */
    List<ScoreRule> listRulesByType(String typeCode);

    /**
     * 获取规则详情
     */
    ScoreRule getRuleById(Long ruleId);
}
