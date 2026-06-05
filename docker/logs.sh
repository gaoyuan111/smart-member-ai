#!/bin/bash
# 查看日志

if [ -n "$1" ]; then
    docker-compose logs -f "$1"
else
    echo "用法: ./logs.sh [服务名]"
    echo ""
    echo "可用服务:"
    echo "  mysql          数据库"
    echo "  redis          缓存"
    echo "  member-service 会员服务"
    echo "  rights-service 权益服务"
    echo "  order-service  订单服务"
    echo "  ai-service     AI服务"
    echo "  job-service    定时任务"
    echo "  nginx          网关"
fi
