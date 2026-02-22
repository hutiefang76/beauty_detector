package com.beauty.detector.dto.request;

import lombok.Data;
import java.util.List;

/**
 * 分析请求
 */
@Data
public class AnalysisRequest {

    /** 图片URL（已上传到OSS） */
    private String imageUrl;

    /** MediaPipe 468个关键点 */
    private List<LandmarkPoint> landmarks;

    /** 前端计算的特征数据 */
    private FeaturesData features;

    @Data
    public static class LandmarkPoint {
        /** x坐标（归一化0-1） */
        private Double x;

        /** y坐标（归一化0-1） */
        private Double y;

        /** z坐标（深度，归一化） */
        private Double z;
    }
}
