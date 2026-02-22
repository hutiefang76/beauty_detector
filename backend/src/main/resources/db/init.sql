-- ================================================================
-- Beauty Detector 数据库初始化脚本
-- 创建时间: 2026-02-22
-- 数据库: MySQL 8.0+
-- ================================================================

CREATE DATABASE IF NOT EXISTS beauty_detector
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE beauty_detector;

-- ================================================================
-- 1. 用户表
-- ================================================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `open_id`     VARCHAR(128) DEFAULT NULL COMMENT '微信openId',
    `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    `avatar_url`  VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `gender`      VARCHAR(10)  DEFAULT NULL COMMENT '性别',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_open_id` (`open_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ================================================================
-- 2. 分析记录表
-- ================================================================
CREATE TABLE IF NOT EXISTS `analysis_record` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分析ID',
    `user_id`         BIGINT       DEFAULT NULL COMMENT '用户ID',
    `session_id`      VARCHAR(64)  NOT NULL COMMENT '会话ID (匿名用户)',
    `image_url`       VARCHAR(512) DEFAULT NULL COMMENT '图片URL',
    `gender`          VARCHAR(10)  DEFAULT NULL COMMENT '检测到的性别',
    `age`             INT          DEFAULT NULL COMMENT '检测到的年龄',
    `main_type`       VARCHAR(32)  DEFAULT NULL COMMENT '主类型代码',
    `main_type_name`  VARCHAR(32)  DEFAULT NULL COMMENT '主类型名称',
    `main_score`      DECIMAL(5,2) DEFAULT NULL COMMENT '主类型得分',
    `sub_type`        VARCHAR(32)  DEFAULT NULL COMMENT '副类型代码',
    `sub_type_name`   VARCHAR(32)  DEFAULT NULL COMMENT '副类型名称',
    `sub_score`       DECIMAL(5,2) DEFAULT NULL COMMENT '副类型得分',
    `total_score`     DECIMAL(5,2) DEFAULT NULL COMMENT '总分',
    `features_json`   JSON         DEFAULT NULL COMMENT '面部特征数据JSON',
    `result_json`     JSON         DEFAULT NULL COMMENT '完整结果JSON',
    `rule_version`    VARCHAR(32)  DEFAULT NULL COMMENT '使用的规则版本',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分析记录表';

-- ================================================================
-- 3. 评分规则配置表 (决策引擎核心)
-- ================================================================
CREATE TABLE IF NOT EXISTS `score_rule` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    `type_code`       VARCHAR(32)   NOT NULL COMMENT '类型代码 (sweet/queen/classical...)',
    `type_name`       VARCHAR(32)   NOT NULL COMMENT '类型名称',
    `version`         VARCHAR(32)   NOT NULL COMMENT '版本号',
    `status`          VARCHAR(16)   NOT NULL DEFAULT 'draft' COMMENT '状态: champion/challenger/draft/archived',
    `traffic_percent` INT           NOT NULL DEFAULT 0 COMMENT '流量比例 (0-100)',
    `config_json`     JSON          NOT NULL COMMENT '评分规则配置JSON',
    `created_by`      VARCHAR(64)   DEFAULT NULL COMMENT '创建人',
    `remark`          VARCHAR(256)  DEFAULT NULL COMMENT '备注',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_type_code` (`type_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评分规则配置表';

-- ================================================================
-- 4. API调用日志表
-- ================================================================
CREATE TABLE IF NOT EXISTS `api_call_log` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `api_name`     VARCHAR(64)  NOT NULL COMMENT 'API名称 (facepp/openai)',
    `request_url`  VARCHAR(256) DEFAULT NULL COMMENT '请求URL',
    `request_body` TEXT         DEFAULT NULL COMMENT '请求体',
    `response_body`TEXT         DEFAULT NULL COMMENT '响应体',
    `status_code`  INT          DEFAULT NULL COMMENT 'HTTP状态码',
    `cost_ms`      BIGINT       DEFAULT NULL COMMENT '耗时(毫秒)',
    `error_msg`    VARCHAR(512) DEFAULT NULL COMMENT '错误信息',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_api_name` (`api_name`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API调用日志表';

-- ================================================================
-- 5. 初始化7种女性类型的冠军评分规则
-- ================================================================

-- 甜美系 (sweet)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('sweet', '甜美系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'sweet',
    'typeName', '甜美系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '🌸',
    'description', '笑起来让人心动的邻家感，亲切温暖',
    'tags', JSON_ARRAY('可爱', '亲和力', '少女感'),
    'color', '#ff9a9e',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','face', 'label','脸型', 'weight',0.20, 'feature','faceRatio', 'scoringMethod','deviation', 'idealValue',0.70, 'penalty',50),
        JSON_OBJECT('name','mid', 'label','中庭', 'weight',0.15, 'feature','midRatio', 'scoringMethod','deviation', 'idealValue',30, 'penalty',0.30),
        JSON_OBJECT('name','eye', 'label','眼睛', 'weight',0.15, 'feature','eyeRatio', 'scoringMethod','deviation', 'idealValue',0.38, 'penalty',20),
        JSON_OBJECT('name','eyeDist', 'label','眼间距', 'weight',0.10, 'feature','eyeDistRatio', 'scoringMethod','deviation', 'idealValue',1.10, 'penalty',10),
        JSON_OBJECT('name','jaw', 'label','下颌', 'weight',0.10, 'feature','jawAngle', 'scoringMethod','deviation', 'idealValue',130, 'penalty',0.2),
        JSON_OBJECT('name','lip', 'label','唇形', 'weight',0.10, 'feature','lipThickness', 'scoringMethod','deviation', 'idealValue',0.13, 'penalty',30),
        JSON_OBJECT('name','symmetry', 'label','对称度', 'weight',0.10, 'feature','symmetry', 'scoringMethod','deviation', 'idealValue',100, 'penalty',0.1),
        JSON_OBJECT('name','apple', 'label','苹果肌', 'weight',0.10, 'feature',NULL, 'scoringMethod','fixed', 'fixedScore',7.5)
    )
), 'system', '初始化甜美系评分规则');

-- 御姐系 (queen)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('queen', '御姐系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'queen',
    'typeName', '御姐系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '👑',
    'description', '自带女王气场，成熟大气',
    'tags', JSON_ARRAY('高冷', '气场强', '成熟'),
    'color', '#a18cd1',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','face', 'label','脸型', 'weight',0.20, 'feature','faceRatio', 'scoringMethod','deviation', 'idealValue',0.58, 'penalty',40),
        JSON_OBJECT('name','mid', 'label','中庭', 'weight',0.15, 'feature','midRatio', 'scoringMethod','deviation', 'idealValue',36, 'penalty',0.25),
        JSON_OBJECT('name','eyeAngle', 'label','眼尾角度', 'weight',0.20, 'feature','eyeAngle', 'scoringMethod','deviation', 'idealValue',-6, 'penalty',0.5),
        JSON_OBJECT('name','eye', 'label','眼型', 'weight',0.10, 'feature','eyeRatio', 'scoringMethod','deviation', 'idealValue',0.30, 'penalty',25),
        JSON_OBJECT('name','brow', 'label','眉眼距', 'weight',0.10, 'feature','browEyeDist', 'scoringMethod','deviation', 'idealValue',0.5, 'penalty',10),
        JSON_OBJECT('name','jaw', 'label','下颌', 'weight',0.10, 'feature','jawAngle', 'scoringMethod','deviation', 'idealValue',100, 'penalty',0.3),
        JSON_OBJECT('name','cheek', 'label','颧骨', 'weight',0.10, 'feature',NULL, 'scoringMethod','fixed', 'fixedScore',7.5),
        JSON_OBJECT('name','symmetry', 'label','对称度', 'weight',0.05, 'feature','symmetry', 'scoringMethod','deviation', 'idealValue',100, 'penalty',0.1)
    )
), 'system', '初始化御姐系评分规则');

-- 古典系 (classical)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('classical', '古典系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'classical',
    'typeName', '古典系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '🏯',
    'description', '从古画里走出来的东方美人',
    'tags', JSON_ARRAY('端庄', '温婉', '韵味'),
    'color', '#fbc2eb',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','face', 'label','脸型(黄金比例)', 'weight',0.15, 'feature','faceRatio', 'scoringMethod','deviation', 'idealValue',0.618, 'penalty',30),
        JSON_OBJECT('name','wuyan', 'label','五眼比例', 'weight',0.15, 'feature','eyeDistRatio', 'scoringMethod','deviation', 'idealValue',1.0, 'penalty',10),
        JSON_OBJECT('name','symmetry', 'label','对称度', 'weight',0.20, 'feature','symmetry', 'scoringMethod','deviation', 'idealValue',100, 'penalty',0.1),
        JSON_OBJECT('name','nose', 'label','鼻翼比', 'weight',0.10, 'feature','noseEyeRatio', 'scoringMethod','deviation', 'idealValue',1.0, 'penalty',20),
        JSON_OBJECT('name','mouth', 'label','嘴宽比', 'weight',0.05, 'feature','mouthPupilRatio', 'scoringMethod','deviation', 'idealValue',0.95, 'penalty',10),
        JSON_OBJECT('name','eyeType', 'label','眼型', 'weight',0.10, 'feature','eyeType', 'scoringMethod','compound',
            'conditions', JSON_ARRAY(
                JSON_OBJECT('fieldConditions', JSON_ARRAY(JSON_OBJECT('feature','eyeType','operator','in','values',JSON_ARRAY('杏眼','柳叶眼'))), 'score',10.0, 'label','古典眼型'),
                JSON_OBJECT('fieldConditions', JSON_ARRAY(JSON_OBJECT('feature','eyeRatio','operator','gt','value',0)), 'score',7.0, 'label','其他眼型')
            )
        ),
        JSON_OBJECT('name','santing', 'label','三庭偏差', 'weight',0.25, 'feature','santingDeviation', 'scoringMethod','deviation', 'idealValue',0, 'penalty',0.3)
    )
), 'system', '初始化古典系评分规则');

-- 盐系 (salt)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('salt', '盐系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'salt',
    'typeName', '盐系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '🧊',
    'description', '不食人间烟火的清冷感，高级疏离',
    'tags', JSON_ARRAY('清爽', '疏离', '高级感'),
    'color', '#a8edea',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','density', 'label','五官浓淡度', 'weight',0.30, 'feature','eyeRatio', 'scoringMethod','compound',
            'conditions', JSON_ARRAY(
                JSON_OBJECT('fieldConditions', JSON_ARRAY(
                    JSON_OBJECT('feature','eyeRatio','operator','lt','value',0.30),
                    JSON_OBJECT('feature','lipThickness','operator','lt','value',0.10)
                ), 'score',10.0, 'label','淡颜(细眼+薄唇)'),
                JSON_OBJECT('fieldConditions', JSON_ARRAY(JSON_OBJECT('feature','eyeRatio','operator','gt','value',0)), 'score',7.0, 'label','默认')
            )
        ),
        JSON_OBJECT('name','face', 'label','脸型', 'weight',0.15, 'feature','faceRatio', 'scoringMethod','threshold', 'threshold',0.60, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',7.0),
        JSON_OBJECT('name','eye', 'label','眼型', 'weight',0.15, 'feature','eyeRatio', 'scoringMethod','threshold', 'threshold',0.30, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','lip', 'label','唇形', 'weight',0.10, 'feature','lipThickness', 'scoringMethod','threshold', 'threshold',0.10, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',7.0),
        JSON_OBJECT('name','bone', 'label','骨骼感', 'weight',0.15, 'feature',NULL, 'scoringMethod','fixed', 'fixedScore',7.5),
        JSON_OBJECT('name','space', 'label','面部留白', 'weight',0.10, 'feature','featureAreaRatio', 'scoringMethod','threshold', 'threshold',0.40, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','skin', 'label','肤色', 'weight',0.05, 'feature',NULL, 'scoringMethod','fixed', 'fixedScore',7.0)
    )
), 'system', '初始化盐系评分规则');

-- 淡颜系 (light)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('light', '淡颜系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'light',
    'typeName', '淡颜系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '🌿',
    'description', '五官不争不抢却越看越舒服',
    'tags', JSON_ARRAY('柔和', '协调', '耐看'),
    'color', '#fed6e3',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','density', 'label','五官浓淡度', 'weight',0.30, 'feature','eyeRatio', 'scoringMethod','compound',
            'conditions', JSON_ARRAY(
                JSON_OBJECT('fieldConditions', JSON_ARRAY(
                    JSON_OBJECT('feature','eyeRatio','operator','lt','value',0.32),
                    JSON_OBJECT('feature','lipThickness','operator','lt','value',0.11),
                    JSON_OBJECT('feature','noseEyeRatio','operator','lt','value',0.95)
                ), 'score',10.0, 'label','淡颜(细眼+薄唇+小鼻)'),
                JSON_OBJECT('fieldConditions', JSON_ARRAY(JSON_OBJECT('feature','eyeRatio','operator','gt','value',0)), 'score',7.0, 'label','默认')
            )
        ),
        JSON_OBJECT('name','face', 'label','脸型', 'weight',0.15, 'feature','faceRatio', 'scoringMethod','deviation', 'idealValue',0.70, 'penalty',40),
        JSON_OBJECT('name','eye', 'label','眼型', 'weight',0.15, 'feature','eyeRatio', 'scoringMethod','threshold', 'threshold',0.32, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','lip', 'label','唇形', 'weight',0.10, 'feature','lipThickness', 'scoringMethod','threshold', 'threshold',0.11, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','area', 'label','五官占比', 'weight',0.10, 'feature','featureAreaRatio', 'scoringMethod','threshold', 'threshold',0.42, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','symmetry', 'label','对称度', 'weight',0.10, 'feature','symmetry', 'scoringMethod','deviation', 'idealValue',100, 'penalty',0.1),
        JSON_OBJECT('name','harmony', 'label','协调度', 'weight',0.10, 'feature','noseEyeRatio', 'scoringMethod','deviation', 'idealValue',1.0, 'penalty',15)
    )
), 'system', '初始化淡颜系评分规则');

-- 浓颜系 (dark)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('dark', '浓颜系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'dark',
    'typeName', '浓颜系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '🔥',
    'description', '五官浓烈，自带混血感',
    'tags', JSON_ARRAY('深邃', '立体', '异域感'),
    'color', '#ffd89b',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','density', 'label','五官浓淡度', 'weight',0.30, 'feature','eyeRatio', 'scoringMethod','compound',
            'conditions', JSON_ARRAY(
                JSON_OBJECT('fieldConditions', JSON_ARRAY(
                    JSON_OBJECT('feature','eyeRatio','operator','gt','value',0.40),
                    JSON_OBJECT('feature','lipThickness','operator','gt','value',0.15),
                    JSON_OBJECT('feature','noseEyeRatio','operator','gt','value',1.05)
                ), 'score',10.0, 'label','浓颜(大眼+厚唇+挺鼻)'),
                JSON_OBJECT('fieldConditions', JSON_ARRAY(JSON_OBJECT('feature','eyeRatio','operator','gt','value',0)), 'score',7.0, 'label','默认')
            )
        ),
        JSON_OBJECT('name','face', 'label','脸型', 'weight',0.15, 'feature','faceRatio', 'scoringMethod','threshold', 'threshold',0.60, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','eye', 'label','眼型', 'weight',0.20, 'feature','eyeRatio', 'scoringMethod','deviation', 'idealValue',0.42, 'penalty',20),
        JSON_OBJECT('name','lip', 'label','唇形', 'weight',0.10, 'feature','lipThickness', 'scoringMethod','threshold', 'threshold',0.15, 'thresholdDirection','gt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','area', 'label','五官占比', 'weight',0.10, 'feature','featureAreaRatio', 'scoringMethod','threshold', 'threshold',0.48, 'thresholdDirection','gt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','nose', 'label','鼻子', 'weight',0.10, 'feature','noseEyeRatio', 'scoringMethod','threshold', 'threshold',1.05, 'thresholdDirection','gt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','depth', 'label','立体度', 'weight',0.05, 'feature',NULL, 'scoringMethod','fixed', 'fixedScore',7.5)
    )
), 'system', '初始化浓颜系评分规则');

-- 幼态系 (loli)
INSERT INTO `score_rule` (`type_code`, `type_name`, `version`, `status`, `traffic_percent`, `config_json`, `created_by`, `remark`)
VALUES ('loli', '幼态系', '1.0.0', 'champion', 100, JSON_OBJECT(
    'typeCode', 'loli',
    'typeName', '幼态系',
    'version', '1.0.0',
    'status', 'champion',
    'emoji', '🎀',
    'description', '天生的少女感，越看越年轻',
    'tags', JSON_ARRAY('可爱', '减龄', '娃娃脸'),
    'color', '#ffecd2',
    'trafficPercent', 100,
    'dimensions', JSON_ARRAY(
        JSON_OBJECT('name','face', 'label','脸型', 'weight',0.20, 'feature','faceRatio', 'scoringMethod','deviation', 'idealValue',0.75, 'penalty',40),
        JSON_OBJECT('name','upper', 'label','上庭', 'weight',0.15, 'feature','upperRatio', 'scoringMethod','threshold', 'threshold',31, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','mid', 'label','中庭', 'weight',0.20, 'feature','midRatio', 'scoringMethod','threshold', 'threshold',29, 'thresholdDirection','lt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','lower', 'label','下庭', 'weight',0.10, 'feature','lowerRatio', 'scoringMethod','threshold', 'threshold',40, 'thresholdDirection','gt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','eye', 'label','眼睛', 'weight',0.15, 'feature','eyeRatio', 'scoringMethod','deviation', 'idealValue',0.42, 'penalty',20),
        JSON_OBJECT('name','jaw', 'label','下颌', 'weight',0.10, 'feature','jawAngle', 'scoringMethod','threshold', 'threshold',135, 'thresholdDirection','gt', 'highScore',10.0, 'lowScore',6.0),
        JSON_OBJECT('name','apple', 'label','苹果肌', 'weight',0.10, 'feature',NULL, 'scoringMethod','fixed', 'fixedScore',8.0)
    )
), 'system', '初始化幼态系评分规则');
