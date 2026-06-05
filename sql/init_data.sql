-- =====================================================
-- 智能会员权益管理系统 - 初始数据
-- =====================================================

USE smart_member;

-- =====================================================
-- 一、默认会员等级
-- =====================================================
INSERT INTO t_member_level (level_name, level_code, level_sort, upgrade_amount, discount_rate, points_rate, month_protect_amount, birthday_bonus_points, free_shipping, priority_service, status) VALUES
('普通会员', 'NORMAL', 1, 0.00, 1.00, 1.0, 0.00, 0, 0, 0, 1),
('银卡会员', 'SILVER', 2, 1000.00, 0.95, 1.5, 500.00, 50, 0, 0, 1),
('金卡会员', 'GOLD', 3, 5000.00, 0.90, 2.0, 2000.00, 100, 1, 0, 1),
('钻石会员', 'DIAMOND', 4, 20000.00, 0.85, 3.0, 10000.00, 200, 1, 1, 1);

-- =====================================================
-- 二、默认管理员(密码: admin123 BCrypt加密)
-- =====================================================
INSERT INTO t_admin (username, password, real_name, status) VALUES
('admin', '$2a$10$29xmVZuLEItFgc2ldHrMf.7n8XTdCb5HaAOkqZkCn3XHF9PL9OaW.', '超级管理员', 1);

-- =====================================================
-- 三、默认积分规则
-- =====================================================
INSERT INTO t_points_rule (rule_name, rule_code, rule_type, points_value, points_rate, max_points, daily_limit, expire_days, status) VALUES
('消费积分', 'CONSUME', 1, 0, 1.00, 0, 0, 365, 1),
('签到积分', 'SIGN_IN', 2, 10, 0, 0, 10, 365, 1),
('连续签到奖励', 'SIGN_STREAK', 2, 20, 0, 0, 20, 365, 1);

-- =====================================================
-- 四、默认储值套餐
-- =====================================================
INSERT INTO t_balance_package (package_name, pay_amount, gift_amount, gift_points, sort_order, status) VALUES
('充100送10', 100.00, 10.00, 20, 1, 1),
('充300送40', 300.00, 40.00, 80, 2, 1),
('充500送80', 500.00, 80.00, 150, 3, 1),
('充1000送200', 1000.00, 200.00, 400, 4, 1);

-- =====================================================
-- 五、默认AI配置
-- =====================================================
INSERT INTO t_ai_config (config_key, config_value, config_desc) VALUES
('ai.provider', 'deepseek', 'AI模型提供商(deepseek/qwen/openai)'),
('ai.model', 'deepseek-chat', 'AI模型名称'),
('ai.api_key', '', 'API密钥'),
('ai.base_url', 'https://api.deepseek.com', 'API地址'),
('ai.temperature', '0.7', '温度参数'),
('ai.max_tokens', '2048', '最大Token数'),
('ai.chunk_size', '400', '文档切片字数'),
('ai.chunk_overlap', '50', '切片重叠字数'),
('ai.top_k', '5', '向量检索返回数量'),
('ai.member_assistant_prompt', '你是会员服务AI助手。你的职责是回答会员关于积分、等级、优惠券、储值余额的问题，指导会员完成操作。回答要简洁友好。', '会员助手提示词'),
('ai.ops_assistant_prompt', '你是会员运营数据分析AI助手。你的职责是理解管理员的数据查询需求，分析会员数据，提供运营建议。', '运营助手提示词'),
('ai.knowledge_prompt', '你是基于企业知识库的智能问答助手。基于参考文档内容回答问题，引用具体文档来源。如果文档中没有相关信息，诚实告知。', '知识库问答提示词');

-- =====================================================
-- 六、默认标签
-- =====================================================
INSERT INTO t_member_tag (tag_name, tag_type, tag_category, color, status) VALUES
('高价值用户', 2, '用户价值', '#ff4d4f', 1),
('活跃用户', 2, '活跃度', '#52c41a', 1),
('流失预警', 2, '活跃度', '#faad14', 1),
('新会员', 2, '生命周期', '#1890ff', 1),
('价格敏感', 2, '消费偏好', '#722ed1', 1);

-- =====================================================
-- 七、默认AI标签规则
-- =====================================================
INSERT INTO t_ai_tag_rule (rule_name, tag_id, rule_type, condition_expr, condition_example, execute_cron, status) VALUES
('高价值用户', 1, 1, '{"field":"total_consume","operator":">=","value":5000}', '累计消费>=5000元', '0 0 2 * * ?', 1),
('活跃用户', 2, 3, '{"field":"last_consume_days","operator":"<=","value":30}', '近30天有消费', '0 0 2 * * ?', 1),
('流失预警', 3, 3, '{"field":"last_consume_days","operator":">","value":60}', '60天无消费', '0 0 2 * * ?', 1),
('新会员', 4, 3, '{"field":"register_days","operator":"<=","value":7}', '注册7天内', '0 0 2 * * ?', 1);
