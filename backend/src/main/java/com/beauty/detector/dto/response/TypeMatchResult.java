package com.beauty.detector.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 类型匹配结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypeMatchResult {

    /** 主类型代码 */
    private String mainType;

    /** 主类型名称 */
    private String mainTypeName;

    /** 主类型得分 */
    private BigDecimal mainScore;

    /** 副类型代码 */
    private String subType;

    /** 副类型名称 */
    private String subTypeName;

    /** 副类型得分 */
    private BigDecimal subScore;

    /** Emoji */
    private String emoji;

    /** 类型描述 */
    private String description;

    /** 特征标签 */
    private List<String> tags;

    /** 主题色 */
    private String color;

    /** 所有类型的得分（用于调试） */
    private Map<String, BigDecimal> allTypeScores;
}
