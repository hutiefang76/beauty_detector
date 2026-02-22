package com.beauty.detector.service;

import com.beauty.detector.dto.request.AnalysisRequest;
import com.beauty.detector.dto.response.AnalysisResponse;

/**
 * 分析服务接口
 */
public interface IAnalysisService {

    /**
     * 执行面部分析
     *
     * @param request 分析请求
     * @param sessionId 会话ID（游客模式）
     * @param userId 用户ID（登录模式，可为null）
     * @return 分析结果
     */
    AnalysisResponse analyze(AnalysisRequest request, String sessionId, Long userId);

    /**
     * 根据ID获取分析结果
     *
     * @param analysisId 分析ID
     * @return 分析结果
     */
    AnalysisResponse getAnalysisById(Long analysisId);
}
