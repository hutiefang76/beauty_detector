package com.beauty.detector.controller;

import com.beauty.detector.common.Result;
import com.beauty.detector.dto.request.AnalysisRequest;
import com.beauty.detector.dto.response.AnalysisResponse;
import com.beauty.detector.service.IAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 分析接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final IAnalysisService analysisService;

    /**
     * 提交分析
     */
    @PostMapping("/analyze")
    public Result<AnalysisResponse> analyze(
            @RequestBody AnalysisRequest request,
            @RequestHeader(value = "Session-Id", required = false) String sessionId,
            @RequestHeader(value = "User-Id", required = false) Long userId) {

        log.info("收到分析请求: sessionId={}, userId={}", sessionId, userId);

        try {
            AnalysisResponse response = analysisService.analyze(request, sessionId, userId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("分析失败", e);
            return Result.fail("分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取分析结果
     */
    @GetMapping("/{id}")
    public Result<AnalysisResponse> getAnalysis(@PathVariable Long id) {
        log.info("查询分析结果: id={}", id);

        try {
            AnalysisResponse response = analysisService.getAnalysisById(id);
            return Result.success(response);
        } catch (Exception e) {
            log.error("查询失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }
}
