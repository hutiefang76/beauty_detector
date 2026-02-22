package com.beauty.detector.controller;

import com.beauty.detector.common.Result;
import com.beauty.detector.engine.ScoreRuleConfig;
import com.beauty.detector.entity.ScoreRule;
import com.beauty.detector.service.IScoreRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评分规则管理 API
 * 提供可视化决策引擎的 CRUD 接口
 */
@Tag(name = "评分规则管理", description = "评分规则的增删改查、冠军挑战者管理")
@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
public class ScoreRuleController {

    private final IScoreRuleService scoreRuleService;

    @Operation(summary = "获取所有规则")
    @GetMapping
    public Result<List<ScoreRule>> listAll() {
        return Result.ok(scoreRuleService.listAllRules());
    }

    @Operation(summary = "获取某类型的所有版本")
    @GetMapping("/type/{typeCode}")
    public Result<List<ScoreRule>> listByType(@PathVariable String typeCode) {
        return Result.ok(scoreRuleService.listRulesByType(typeCode));
    }

    @Operation(summary = "获取规则详情")
    @GetMapping("/{ruleId}")
    public Result<ScoreRule> getById(@PathVariable Long ruleId) {
        return Result.ok(scoreRuleService.getRuleById(ruleId));
    }

    @Operation(summary = "获取某类型的冠军模型配置")
    @GetMapping("/champion/{typeCode}")
    public Result<ScoreRuleConfig> getChampion(@PathVariable String typeCode) {
        return Result.ok(scoreRuleService.getChampionConfig(typeCode));
    }

    @Operation(summary = "获取所有冠军模型配置")
    @GetMapping("/champions")
    public Result<List<ScoreRuleConfig>> getAllChampions() {
        return Result.ok(scoreRuleService.getAllChampionConfigs());
    }

    @Operation(summary = "创建新规则")
    @PostMapping
    public Result<ScoreRule> create(
            @RequestBody ScoreRuleConfig config,
            @RequestParam(defaultValue = "admin") String createdBy,
            @RequestParam(required = false) String remark) {
        return Result.ok(scoreRuleService.createRule(config, createdBy, remark));
    }

    @Operation(summary = "更新规则配置")
    @PutMapping("/{ruleId}")
    public Result<ScoreRule> update(
            @PathVariable Long ruleId,
            @RequestBody ScoreRuleConfig config,
            @RequestParam(required = false) String remark) {
        return Result.ok(scoreRuleService.updateRule(ruleId, config, remark));
    }

    @Operation(summary = "将挑战者提升为冠军")
    @PostMapping("/{ruleId}/promote")
    public Result<Void> promote(@PathVariable Long ruleId) {
        scoreRuleService.promoteToChampion(ruleId);
        return Result.ok(null);
    }

    @Operation(summary = "归档规则")
    @PostMapping("/{ruleId}/archive")
    public Result<Void> archive(@PathVariable Long ruleId) {
        scoreRuleService.archiveRule(ruleId);
        return Result.ok(null);
    }
}
