package com.beauty.detector.dto.request;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 面部特征数据（前端计算后传入）
 */
@Data
public class FeaturesData {

    // ========== 脸型相关 ==========
    /** 脸宽/脸长比 */
    private BigDecimal faceRatio;

    /** 脸型类型 */
    private String faceShape;

    // ========== 三庭相关 ==========
    /** 上庭比例 (%) */
    private BigDecimal upperRatio;

    /** 中庭比例 (%) */
    private BigDecimal midRatio;

    /** 下庭比例 (%) */
    private BigDecimal lowerRatio;

    /** 三庭偏差值 */
    private BigDecimal santingDeviation;

    // ========== 眼睛相关 ==========
    /** 眼高宽比 */
    private BigDecimal eyeRatio;

    /** 眼型 */
    private String eyeType;

    /** 眼间距比 (眼距/眼宽) */
    private BigDecimal eyeDistRatio;

    /** 眼间距类型 */
    private String eyeDistType;

    /** 眼尾角度 */
    private BigDecimal eyeAngle;

    /** 眼睛单项评分 */
    private BigDecimal eyeScore;

    // ========== 鼻子相关 ==========
    /** 鼻翼宽度/眼距比 */
    private BigDecimal noseEyeRatio;

    /** 鼻型 */
    private String noseType;

    /** 鼻长比 */
    private BigDecimal noseLengthRatio;

    /** 鼻子单项评分 */
    private BigDecimal noseScore;

    // ========== 嘴唇相关 ==========
    /** 唇厚比 */
    private BigDecimal lipThickness;

    /** 唇型 */
    private String lipType;

    /** 嘴宽 */
    private BigDecimal mouthWidth;

    /** 嘴宽/两瞳距比 */
    private BigDecimal mouthPupilRatio;

    /** 嘴唇单项评分 */
    private BigDecimal lipScore;

    // ========== 眉毛相关 ==========
    /** 眉型 */
    private String browType;

    /** 眉眼距 */
    private BigDecimal browEyeDist;

    /** 眉毛单项评分 */
    private BigDecimal browScore;

    // ========== 骨骼相关 ==========
    /** 下颌角度 */
    private BigDecimal jawAngle;

    /** 下颌宽度 */
    private BigDecimal jawWidth;

    // ========== 对称性 ==========
    /** 对称度 (%) */
    private BigDecimal symmetry;

    // ========== 其他 ==========
    /** 五官面积占比 */
    private BigDecimal featureAreaRatio;

    /** 脸型单项评分 */
    private BigDecimal faceShapeScore;
}
