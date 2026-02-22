package com.beauty.detector.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.beauty.detector.engine.ScoreRuleConfig;
import com.beauty.detector.entity.ScoreRule;
import com.beauty.detector.mapper.ScoreRuleMapper;
import com.beauty.detector.service.IScoreRuleService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 评分规则管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreRuleServiceImpl implements IScoreRuleService {

    private final ScoreRuleMapper scoreRuleMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String CACHE_KEY_PREFIX = "score_rule:champion:";
    private static final long CACHE_EXPIRE_MINUTES = 30;

    @Override
    public ScoreRuleConfig getChampionConfig(String typeCode) {
        String cacheKey = CACHE_KEY_PREFIX + typeCode;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return parseConfig(cached);
        }

        ScoreRule rule = scoreRuleMapper.selectChampion(typeCode);
        if (rule == null) {
            log.warn("类型 {} 未找到冠军模型", typeCode);
            return null;
        }

        ScoreRuleConfig config = parseConfig(rule.getConfigJson());
        redisTemplate.opsForValue().set(cacheKey, rule.getConfigJson(),
                CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return config;
    }

    @Override
    public List<ScoreRuleConfig> getAllChampionConfigs() {
        return scoreRuleMapper.selectAllChampions().stream()
                .map(rule -> parseConfig(rule.getConfigJson()))
                .toList();
    }

    @Override
    public ScoreRuleConfig selectModelByABTest(String typeCode, String userId) {
        List<ScoreRule> activeModels = scoreRuleMapper.selectActiveModels(typeCode);
        if (activeModels.isEmpty()) return null;
        if (activeModels.size() == 1) {
            return parseConfig(activeModels.getFirst().getConfigJson());
        }

        int hash = Math.abs(userId.hashCode()) % 100;
        int cumulative = 0;
        for (ScoreRule model : activeModels) {
            cumulative += model.getTrafficPercent();
            if (hash < cumulative) {
                return parseConfig(model.getConfigJson());
            }
        }

        return parseConfig(activeModels.getFirst().getConfigJson());
    }

    @Override
    @Transactional
    public ScoreRule createRule(ScoreRuleConfig config, String createdBy, String remark) {
        ScoreRule rule = new ScoreRule();
        rule.setTypeCode(config.getTypeCode());
        rule.setTypeName(config.getTypeName());
        rule.setVersion(config.getVersion());
        rule.setStatus(config.getStatus() != null ? config.getStatus() : "draft");
        rule.setTrafficPercent(config.getTrafficPercent() != null ? config.getTrafficPercent() : 0);
        rule.setConfigJson(toJson(config));
        rule.setCreatedBy(createdBy);
        rule.setRemark(remark);

        scoreRuleMapper.insert(rule);
        log.info("创建评分规则: type={}, version={}, status={}",
                config.getTypeCode(), config.getVersion(), rule.getStatus());

        return rule;
    }

    @Override
    @Transactional
    public ScoreRule updateRule(Long ruleId, ScoreRuleConfig config, String remark) {
        ScoreRule rule = scoreRuleMapper.selectById(ruleId);
        if (rule == null) throw new RuntimeException("规则不存在: " + ruleId);

        rule.setConfigJson(toJson(config));
        rule.setVersion(config.getVersion());
        rule.setRemark(remark);
        scoreRuleMapper.updateById(rule);

        redisTemplate.delete(CACHE_KEY_PREFIX + rule.getTypeCode());
        return rule;
    }

    @Override
    @Transactional
    public void promoteToChampion(Long challengerRuleId) {
        ScoreRule challenger = scoreRuleMapper.selectById(challengerRuleId);
        if (challenger == null) throw new RuntimeException("规则不存在");

        ScoreRule currentChampion = scoreRuleMapper.selectChampion(challenger.getTypeCode());
        if (currentChampion != null) {
            currentChampion.setStatus("archived");
            currentChampion.setTrafficPercent(0);
            scoreRuleMapper.updateById(currentChampion);
        }

        challenger.setStatus("champion");
        challenger.setTrafficPercent(100);
        scoreRuleMapper.updateById(challenger);

        redisTemplate.delete(CACHE_KEY_PREFIX + challenger.getTypeCode());
        log.info("模型提升: type={}, 新冠军version={}", challenger.getTypeCode(), challenger.getVersion());
    }

    @Override
    @Transactional
    public void archiveRule(Long ruleId) {
        ScoreRule rule = scoreRuleMapper.selectById(ruleId);
        if (rule == null) return;

        rule.setStatus("archived");
        rule.setTrafficPercent(0);
        scoreRuleMapper.updateById(rule);

        redisTemplate.delete(CACHE_KEY_PREFIX + rule.getTypeCode());
    }

    @Override
    public List<ScoreRule> listAllRules() {
        return scoreRuleMapper.selectList(
                new LambdaQueryWrapper<ScoreRule>().orderByDesc(ScoreRule::getCreateTime));
    }

    @Override
    public List<ScoreRule> listRulesByType(String typeCode) {
        return scoreRuleMapper.selectList(
                new LambdaQueryWrapper<ScoreRule>()
                        .eq(ScoreRule::getTypeCode, typeCode)
                        .orderByDesc(ScoreRule::getCreateTime));
    }

    @Override
    public ScoreRule getRuleById(Long ruleId) {
        return scoreRuleMapper.selectById(ruleId);
    }

    private ScoreRuleConfig parseConfig(String json) {
        try {
            return objectMapper.readValue(json, ScoreRuleConfig.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("评分规则JSON解析失败", e);
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }
}
