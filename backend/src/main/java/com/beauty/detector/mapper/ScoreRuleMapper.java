package com.beauty.detector.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.beauty.detector.entity.ScoreRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评分规则 Mapper
 */
@Mapper
public interface ScoreRuleMapper extends BaseMapper<ScoreRule> {

    /**
     * 查询某类型的冠军模型
     */
    @Select("SELECT * FROM score_rule WHERE type_code = #{typeCode} AND status = 'champion' AND is_deleted = 0 LIMIT 1")
    ScoreRule selectChampion(@Param("typeCode") String typeCode);

    /**
     * 查询某类型的所有活跃模型 (champion + challenger)
     */
    @Select("SELECT * FROM score_rule WHERE type_code = #{typeCode} AND status IN ('champion', 'challenger') AND is_deleted = 0")
    List<ScoreRule> selectActiveModels(@Param("typeCode") String typeCode);

    /**
     * 查询所有冠军模型
     */
    @Select("SELECT * FROM score_rule WHERE status = 'champion' AND is_deleted = 0")
    List<ScoreRule> selectAllChampions();
}
