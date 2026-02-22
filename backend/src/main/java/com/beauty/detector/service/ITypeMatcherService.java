package com.beauty.detector.service;

import com.beauty.detector.dto.request.FeaturesData;
import com.beauty.detector.dto.response.TypeMatchResult;

/**
 * 类型匹配服务接口
 * 根据面部特征匹配美人类型
 */
public interface ITypeMatcherService {

    /**
     * 女性成年类型匹配
     *
     * @param features 面部特征数据
     * @return 类型匹配结果
     */
    TypeMatchResult matchFemaleAdultType(FeaturesData features);

    /**
     * 男性成年类型匹配
     *
     * @param features 面部特征数据
     * @return 类型匹配结果
     */
    TypeMatchResult matchMaleAdultType(FeaturesData features);

    /**
     * 儿童可爱度分析
     *
     * @param features 面部特征数据
     * @param gender   性别
     * @return 分析结果
     */
    TypeMatchResult analyzeChild(FeaturesData features, String gender);

    /**
     * 中老年分析
     *
     * @param features 面部特征数据
     * @param gender   性别
     * @return 分析结果
     */
    TypeMatchResult analyzeElder(FeaturesData features, String gender);
}
