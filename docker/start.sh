#!/bin/bash
# 智能会员权益管理系统 - Docker启动脚本

set -e

echo "=========================================="
echo "  智能会员权益管理系统 - Docker部署"
echo "=========================================="

# 检查Docker
if ! command -v docker &> /dev/null; then
    echo "错误: 未安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "错误: 未安装docker-compose"
    exit 1
fi

# 检查.env文件
if [ ! -f .env ]; then
    echo "未找到.env文件，从模板创建..."
    cp .env.example .env 2>/dev/null || true
    echo "请先修改 .env 文件中的配置，特别是 AI_API_KEY"
fi

# 构建项目
echo ""
echo "[1/3] 构建项目..."
cd ..
mvn clean package -DskipTests -q
cd docker

# 构建镜像
echo ""
echo "[2/3] 构建Docker镜像..."
docker-compose build

# 启动服务
echo ""
echo "[3/3] 启动服务..."
docker-compose up -d

echo ""
echo "=========================================="
echo "  启动完成！"
echo "=========================================="
echo ""
echo "  服务地址："
echo "    会员服务:   http://localhost:8081"
echo "    权益服务:   http://localhost:8082"
echo "    AI服务:     http://localhost:8083"
echo "    订单服务:   http://localhost:8084"
echo "    定时任务:   http://localhost:8085"
echo "    Nginx入口:  http://localhost:80"
echo ""
echo "  接口文档："
echo "    http://localhost:8081/doc.html"
echo ""
echo "  默认管理员："
echo "    用户名: admin"
echo "    密码:   admin123"
echo ""
echo "  查看日志: docker-compose logs -f [服务名]"
echo "  停止服务: docker-compose down"
echo "=========================================="
