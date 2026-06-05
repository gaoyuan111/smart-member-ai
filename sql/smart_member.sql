-- =====================================================
-- 智能会员权益管理系统 - 数据库DDL
-- 数据库: smart_member
-- 字符集: utf8mb4
-- =====================================================

CREATE DATABASE IF NOT EXISTS smart_member DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE smart_member;

-- =====================================================
-- 一、会员模块
-- =====================================================

-- 会员等级表
CREATE TABLE IF NOT EXISTS t_member_level (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '等级ID',
    level_name VARCHAR(32) NOT NULL COMMENT '等级名称',
    level_code VARCHAR(32) NOT NULL COMMENT '等级编码',
    level_icon VARCHAR(256) DEFAULT '' COMMENT '等级图标',
    level_sort INT DEFAULT 0 COMMENT '排序',
    upgrade_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '升级所需累计消费',
    upgrade_points BIGINT DEFAULT 0 COMMENT '升级所需累计积分',
    discount_rate DECIMAL(3,2) DEFAULT 1.00 COMMENT '消费折扣率',
    points_rate DECIMAL(3,1) DEFAULT 1.0 COMMENT '积分倍率',
    month_protect_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '月度保级消费额',
    birthday_bonus_points BIGINT DEFAULT 0 COMMENT '生日赠送积分',
    free_shipping TINYINT DEFAULT 0 COMMENT '是否包邮 0-否 1-是',
    priority_service TINYINT DEFAULT 0 COMMENT '是否优先客服 0-否 1-是',
    status TINYINT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    remark VARCHAR(256) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_level_code (level_code),
    KEY idx_sort (level_sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级表';

-- 会员基础表
CREATE TABLE IF NOT EXISTS t_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会员ID',
    member_no VARCHAR(32) NOT NULL COMMENT '会员编号',
    nickname VARCHAR(64) DEFAULT '' COMMENT '昵称',
    avatar VARCHAR(256) DEFAULT '' COMMENT '头像URL',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    phone_hash VARCHAR(64) NOT NULL COMMENT '手机号哈希',
    password VARCHAR(128) DEFAULT '' COMMENT '密码(BCrypt)',
    real_name VARCHAR(32) DEFAULT '' COMMENT '真实姓名',
    id_card VARCHAR(64) DEFAULT '' COMMENT '身份证号',
    gender TINYINT DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
    birthday DATE DEFAULT NULL COMMENT '生日',
    email VARCHAR(128) DEFAULT '' COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态 1-正常 2-冻结 3-注销',
    level_id BIGINT DEFAULT 1 COMMENT '当前等级ID',
    points BIGINT DEFAULT 0 COMMENT '当前积分余额',
    total_points BIGINT DEFAULT 0 COMMENT '累计获得积分',
    total_consume DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计消费金额',
    month_consume DECIMAL(12,2) DEFAULT 0.00 COMMENT '本月消费金额',
    balance DECIMAL(12,2) DEFAULT 0.00 COMMENT '储值余额',
    register_source TINYINT DEFAULT 1 COMMENT '注册来源 1-APP 2-小程序 3-H5 4-后台',
    register_time DATETIME NOT NULL COMMENT '注册时间',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    last_login_ip VARCHAR(64) DEFAULT '' COMMENT '最后登录IP',
    remark VARCHAR(512) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_phone_hash (phone_hash),
    UNIQUE KEY uk_member_no (member_no),
    KEY idx_status (status),
    KEY idx_level (level_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员基础表';

-- 会员等级变更记录
CREATE TABLE IF NOT EXISTS t_member_level_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    old_level_id BIGINT NOT NULL COMMENT '原等级',
    new_level_id BIGINT NOT NULL COMMENT '新等级',
    change_type TINYINT NOT NULL COMMENT '变更类型 1-消费升级 2-手动调整 3-月度降级 4-保级',
    change_reason VARCHAR(256) DEFAULT '' COMMENT '变更原因',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_member_id (member_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级变更记录';

-- 会员标签表
CREATE TABLE IF NOT EXISTS t_member_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tag_name VARCHAR(64) NOT NULL COMMENT '标签名称',
    tag_type TINYINT DEFAULT 1 COMMENT '标签类型 1-手动 2-AI自动',
    tag_category VARCHAR(32) DEFAULT '' COMMENT '标签分类',
    color VARCHAR(16) DEFAULT '' COMMENT '标签颜色',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_tag_type (tag_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签表';

-- 会员-标签关联表
CREATE TABLE IF NOT EXISTS t_member_tag_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    source TINYINT DEFAULT 1 COMMENT '来源 1-手动 2-AI',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_member_tag (member_id, tag_id),
    KEY idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签关联表';

-- =====================================================
-- 二、积分模块
-- =====================================================

-- 积分规则表
CREATE TABLE IF NOT EXISTS t_points_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_name VARCHAR(64) NOT NULL COMMENT '规则名称',
    rule_code VARCHAR(32) NOT NULL COMMENT '规则编码',
    rule_type TINYINT NOT NULL COMMENT '规则类型 1-消费积分 2-签到 3-活动',
    points_value BIGINT DEFAULT 0 COMMENT '固定积分值',
    points_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '积分倍率',
    max_points BIGINT DEFAULT 0 COMMENT '单次最大积分',
    daily_limit BIGINT DEFAULT 0 COMMENT '每日上限',
    expire_days INT DEFAULT 365 COMMENT '积分有效期(天)',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_rule_code (rule_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- 积分流水表
CREATE TABLE IF NOT EXISTS t_points_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    points BIGINT NOT NULL COMMENT '积分数量',
    points_type TINYINT NOT NULL COMMENT '积分类型 1-消费 2-签到 3-活动 4-生日 5-兑换 6-抵扣 7-过期 8-调整',
    biz_type VARCHAR(32) DEFAULT '' COMMENT '业务类型',
    biz_id VARCHAR(64) DEFAULT '' COMMENT '关联业务ID',
    before_points BIGINT NOT NULL COMMENT '变动前积分',
    after_points BIGINT NOT NULL COMMENT '变动后积分',
    remark VARCHAR(256) DEFAULT '' COMMENT '备注',
    expire_time DATETIME DEFAULT NULL COMMENT '过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_member_id (member_id),
    KEY idx_points_type (points_type),
    KEY idx_create_time (create_time),
    KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水表';

-- =====================================================
-- 三、优惠券模块
-- =====================================================

-- 优惠券模板表
CREATE TABLE IF NOT EXISTS t_coupon_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_name VARCHAR(128) NOT NULL COMMENT '券模板名称',
    coupon_type TINYINT NOT NULL COMMENT '券类型 1-满减 2-折扣 3-无门槛 4-兑换',
    discount_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    discount_rate DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣率',
    min_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '最低消费金额',
    max_discount DECIMAL(12,2) DEFAULT 0.00 COMMENT '最大优惠金额',
    total_count INT DEFAULT 0 COMMENT '发行总量',
    issued_count INT DEFAULT 0 COMMENT '已发放数量',
    used_count INT DEFAULT 0 COMMENT '已使用数量',
    per_limit INT DEFAULT 1 COMMENT '每人限领',
    use_scope TINYINT DEFAULT 1 COMMENT '使用范围 1-全场 2-指定分类 3-指定商品',
    scope_ids VARCHAR(1024) DEFAULT '' COMMENT '适用范围ID',
    valid_type TINYINT DEFAULT 1 COMMENT '有效期类型 1-固定 2-领取后N天',
    valid_start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    valid_end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    valid_days INT DEFAULT 0 COMMENT '有效天数',
    receive_level_ids VARCHAR(256) DEFAULT '' COMMENT '可领取等级',
    use_description VARCHAR(512) DEFAULT '' COMMENT '使用说明',
    status TINYINT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_coupon_type (coupon_type),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS t_member_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    template_id BIGINT NOT NULL COMMENT '券模板ID',
    coupon_code VARCHAR(32) NOT NULL COMMENT '券码',
    coupon_status TINYINT DEFAULT 1 COMMENT '状态 1-未使用 2-已使用 3-已过期 4-已退回',
    used_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '使用时订单金额',
    used_discount DECIMAL(12,2) DEFAULT 0.00 COMMENT '实际优惠金额',
    order_id BIGINT DEFAULT NULL COMMENT '使用订单ID',
    receive_time DATETIME NOT NULL COMMENT '领取时间',
    use_time DATETIME DEFAULT NULL COMMENT '使用时间',
    expire_time DATETIME NOT NULL COMMENT '过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_coupon_code (coupon_code),
    KEY idx_member_id (member_id),
    KEY idx_template_id (template_id),
    KEY idx_coupon_status (coupon_status),
    KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- =====================================================
-- 四、储值模块
-- =====================================================

-- 储值套餐表
CREATE TABLE IF NOT EXISTS t_balance_package (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    package_name VARCHAR(64) NOT NULL COMMENT '套餐名称',
    pay_amount DECIMAL(12,2) NOT NULL COMMENT '支付金额',
    gift_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '赠送金额',
    gift_points BIGINT DEFAULT 0 COMMENT '赠送积分',
    level_id BIGINT DEFAULT NULL COMMENT '赠送等级',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储值套餐表';

-- 储值流水表
CREATE TABLE IF NOT EXISTS t_balance_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    amount DECIMAL(12,2) NOT NULL COMMENT '变动金额',
    balance_type TINYINT NOT NULL COMMENT '类型 1-充值 2-消费 3-退款 4-赠送 5-调整',
    before_balance DECIMAL(12,2) NOT NULL COMMENT '变动前余额',
    after_balance DECIMAL(12,2) NOT NULL COMMENT '变动后余额',
    biz_type VARCHAR(32) DEFAULT '' COMMENT '业务类型',
    biz_id VARCHAR(64) DEFAULT '' COMMENT '关联业务ID',
    remark VARCHAR(256) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_member_id (member_id),
    KEY idx_balance_type (balance_type),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储值流水表';

-- =====================================================
-- 五、订单模块
-- =====================================================

-- 充值订单表
CREATE TABLE IF NOT EXISTS t_recharge_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL COMMENT '订单号',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    package_id BIGINT NOT NULL COMMENT '套餐ID',
    pay_amount DECIMAL(12,2) NOT NULL COMMENT '支付金额',
    gift_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '赠送金额',
    gift_points BIGINT DEFAULT 0 COMMENT '赠送积分',
    pay_type TINYINT DEFAULT 1 COMMENT '支付方式 1-微信 2-支付宝 3-线下',
    order_status TINYINT DEFAULT 0 COMMENT '状态 0-待支付 1-已支付 2-已取消 3-已退款',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    third_trade_no VARCHAR(64) DEFAULT '' COMMENT '第三方交易号',
    remark VARCHAR(256) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_member_id (member_id),
    KEY idx_order_status (order_status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值订单表';

-- 幂等表
CREATE TABLE IF NOT EXISTS t_idempotent_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    idempotent_key VARCHAR(128) NOT NULL COMMENT '幂等键',
    biz_type VARCHAR(32) NOT NULL COMMENT '业务类型',
    biz_id VARCHAR(64) NOT NULL COMMENT '业务ID',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    status TINYINT DEFAULT 1 COMMENT '状态 1-处理中 2-成功 3-失败',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    expire_time DATETIME NOT NULL COMMENT '过期时间',
    UNIQUE KEY uk_idempotent_key (idempotent_key),
    KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='幂等表';

-- =====================================================
-- 六、AI模块
-- =====================================================

-- AI知识库文档表
CREATE TABLE IF NOT EXISTS t_ai_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_name VARCHAR(256) NOT NULL COMMENT '文档名称',
    doc_type VARCHAR(16) NOT NULL COMMENT '文档类型',
    file_url VARCHAR(512) NOT NULL COMMENT '文件URL',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小',
    category VARCHAR(64) DEFAULT '' COMMENT '文档分类',
    chunk_count INT DEFAULT 0 COMMENT '切片数量',
    parse_status TINYINT DEFAULT 0 COMMENT '解析状态 0-待解析 1-解析中 2-已解析 3-失败',
    parse_error VARCHAR(512) DEFAULT '' COMMENT '解析失败原因',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_by BIGINT DEFAULT NULL COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_category (category),
    KEY idx_parse_status (parse_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI知识库文档表';

-- AI文档切片表
CREATE TABLE IF NOT EXISTS t_ai_document_chunk (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL COMMENT '文档ID',
    chunk_index INT NOT NULL COMMENT '切片序号',
    content TEXT NOT NULL COMMENT '切片内容',
    content_hash VARCHAR(64) NOT NULL COMMENT '内容哈希',
    token_count INT DEFAULT 0 COMMENT 'Token数量',
    vector_id VARCHAR(64) DEFAULT '' COMMENT '向量ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_document_id (document_id),
    KEY idx_content_hash (content_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI文档切片表';

-- AI问答记录表
CREATE TABLE IF NOT EXISTS t_ai_chat_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    member_id BIGINT DEFAULT NULL COMMENT '会员ID',
    admin_id BIGINT DEFAULT NULL COMMENT '管理员ID',
    chat_scene TINYINT NOT NULL COMMENT '场景 1-会员助手 2-运营助手 3-知识库',
    question TEXT NOT NULL COMMENT '问题',
    answer TEXT COMMENT '回答',
    context_docs VARCHAR(1024) DEFAULT '' COMMENT '引用文档',
    context_chunks VARCHAR(2048) DEFAULT '' COMMENT '引用切片',
    model_name VARCHAR(64) DEFAULT '' COMMENT '模型',
    prompt_tokens INT DEFAULT 0 COMMENT '输入Token',
    completion_tokens INT DEFAULT 0 COMMENT '输出Token',
    duration_ms INT DEFAULT 0 COMMENT '耗时',
    satisfaction TINYINT DEFAULT 0 COMMENT '满意度',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_session_id (session_id),
    KEY idx_member_id (member_id),
    KEY idx_chat_scene (chat_scene),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI问答记录表';

-- AI智能标签规则表
CREATE TABLE IF NOT EXISTS t_ai_tag_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_name VARCHAR(64) NOT NULL COMMENT '规则名称',
    tag_id BIGINT NOT NULL COMMENT '关联标签ID',
    rule_type TINYINT NOT NULL COMMENT '规则类型 1-消费金额 2-消费频次 3-活跃度 4-自定义SQL',
    condition_expr TEXT NOT NULL COMMENT '条件表达式',
    condition_example VARCHAR(256) DEFAULT '' COMMENT '条件说明',
    execute_cron VARCHAR(32) DEFAULT '' COMMENT '执行cron',
    last_execute_time DATETIME DEFAULT NULL COMMENT '上次执行时间',
    match_count INT DEFAULT 0 COMMENT '匹配数',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI智能标签规则表';

-- AI配置表
CREATE TABLE IF NOT EXISTS t_ai_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(64) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_desc VARCHAR(256) DEFAULT '' COMMENT '配置说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI配置表';

-- =====================================================
-- 七、系统管理
-- =====================================================

-- 管理员表
CREATE TABLE IF NOT EXISTS t_admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL COMMENT '用户名',
    password VARCHAR(128) NOT NULL COMMENT '密码',
    real_name VARCHAR(32) DEFAULT '' COMMENT '真实姓名',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    email VARCHAR(128) DEFAULT '' COMMENT '邮箱',
    avatar VARCHAR(256) DEFAULT '' COMMENT '头像',
    role_ids VARCHAR(256) DEFAULT '' COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态',
    last_login_time DATETIME DEFAULT NULL,
    last_login_ip VARCHAR(64) DEFAULT '',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS t_sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_group VARCHAR(32) NOT NULL COMMENT '配置分组',
    config_key VARCHAR(64) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_desc VARCHAR(256) DEFAULT '' COMMENT '配置说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_group_key (config_group, config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';
