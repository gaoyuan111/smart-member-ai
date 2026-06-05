# 智能会员权益管理系统 SmartMember

> 企业级会员精细化运营管理平台 + AI智能赋能层

## 项目简介

一套面向线下门店、连锁品牌、线上商城的全场景会员精细化运营管理平台，集成AI智能问答、数据分析能力。

**核心特性：**
- 会员全生命周期管理（注册→消费→积分→升级→权益）
- 积分/优惠券/储值完整营销体系
- AI智能助手（会员问答/运营分析/知识库问答）
- Redis+分布式锁防超卖、MQ异步解耦
- 支持单体和微服务两种部署模式
- AI赋能层可独立抽离，接入老系统

## 技术栈

| 组件 | 技术 |
|------|------|
| 后端框架 | SpringBoot 2.7 + MyBatis-Plus |
| 微服务 | SpringCloud + Nacos + Gateway + OpenFeign |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis + Redisson |
| 消息队列 | RabbitMQ |
| AI能力 | DeepSeek/通义千问（可切换） |
| 文档解析 | Apache Tika |
| 接口文档 | Knife4j (Swagger) |
| 部署 | Docker + Nginx |

## 项目结构

```
smart-member/
├── smart-member-common/        公共模块
│   ├── common-core             核心工具（统一响应/异常/分页）
│   ├── common-redis            Redis工具/分布式锁
│   ├── common-security         JWT认证/鉴权拦截器
│   └── common-ai               AI能力SDK（可独立复用）
├── smart-member-member/        会员服务
├── smart-member-rights/        权益服务（积分/优惠券/储值）
├── smart-member-order/         订单服务
├── smart-member-ai/            AI服务（可独立部署）
├── smart-member-job/           定时任务
├── smart-member-gateway/       API网关
├── sql/                        数据库脚本
├── docker/                     Docker部署配置
└── docs/                       项目文档
```

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0
- Redis 6.x+
- Docker (可选)

### 方式一：本地开发

```bash
# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE smart_member DEFAULT CHARACTER SET utf8mb4;"

# 2. 导入数据
mysql -u root -p smart_member < sql/smart_member.sql
mysql -u root -p smart_member < sql/init_data.sql
mysql -u root -p smart_member < sql/demo_data.sql

# 3. 修改配置
# 编辑各模块的 application.yml 中的数据库和Redis连接信息

# 4. 编译
mvn clean package -DskipTests

# 5. 启动(单体模式，直接运行会员服务即可)
cd smart-member-member
mvn spring-boot:run
```

### 方式二：Docker部署

```bash
cd docker

# 1. 修改环境变量
cp .env.example .env
# 编辑 .env，设置 AI_API_KEY 等

# 2. 一键启动
chmod +x start.sh
./start.sh
```

### 验证

```bash
# 管理员登录
curl -X POST http://localhost:8081/api/admin/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 会员注册
curl -X POST http://localhost:8081/api/member/auth/register \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800000001","smsCode":"123456","nickname":"测试用户"}'
```

## 接口文档

启动服务后访问：http://localhost:8081/doc.html

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 演示会员 | 13800138001 | 123456 |

## 核心业务流程

### 会员注册→消费→升级

```
注册 → 初始等级(普通) → 消费 → 积分发放 → 累计消费达标 → 自动升级
                                                    → 触发权益
```

### 优惠券防超卖

```
领取 → Redis预扣库存 → 分布式锁 → DB扣减 → 发放成功
       ↓库存不足                ↓获取锁失败
       直接返回                 回滚Redis，重试
```

### AI问答

```
用户提问 → 意图识别 → 知识库检索 → 上下文组装 → 大模型生成 → 返回回答+引用
```

## 接单场景

1. **整套系统交付** - 连锁门店/品牌会员系统
2. **AI改造接单** - 老系统接入AI问答/数据分析能力
3. **单模块定制** - 只做积分/优惠券/储值某一块
4. **简历项目** - 微服务架构、高并发防超卖、AI赋能

## 文档

- [项目总览与架构设计](docs/01-项目总览与架构设计.md)
- [数据库设计](docs/02-数据库设计.md)
- [接口设计](docs/03-接口设计.md)
- [AI赋能层详细设计](docs/04-AI赋能层详细设计.md)
- [部署与交付方案](docs/05-部署与交付方案.md)

## License

MIT
