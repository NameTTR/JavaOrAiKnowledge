# JavaOrAIKnowledge

Spring Cloud Alibaba + Vue + UniApp + MySQL + Docker + Nginx 微服务脚手架。

## 核心能力

- 微服务：Gateway/Auth/User/Content/AI/Review/Scheduler/Notification
- 服务治理：OpenFeign + Spring Cloud LoadBalancer + Sentinel
- 分布式事务：Seata AT
- 鉴权：Spring Security + JWT
- 搜索：Elasticsearch
- 可观测：Micrometer Tracing(替代 Sleuth) + Zipkin + Prometheus
- 前端：Vue3 Web 用户端 + UniApp Android 用户端
- AI：阿里云百炼 Qwen3.5-plus（环境变量注入 Key）
- 调度：每日 3 次自动生成 -> 自审 -> 自动发布

## 目录

- `backend/` 后端多模块 Maven 项目
- `frontend-web/` Vue3 用户端
- `frontend-uniapp/` UniApp Android 用户端骨架
- `infra/docker/docker-compose.yml` 全套容器编排
- `infra/nginx/nginx.conf` 对外反向代理入口
- `infra/sql/init-content.sql` 初始化脚本

## 本地启动

1. 复制环境变量：

```bash
cd infra/docker
cp .env.example .env
```

2. 在 `.env` 中配置：

- `JWT_SECRET`
- `BAILIAN_API_KEY`

3. 启动：

```bash
docker compose -f docker-compose.yml --env-file .env up -d --build
```

4. 访问：

- Nginx: `http://localhost`
- Nacos: `http://localhost:8848`
- Sentinel: `http://localhost:8858`
- Zipkin: `http://localhost:9411`
- Prometheus: `http://localhost:9090`

## 默认测试账号

- `mobile / mobile123456`
- `admin / admin123456`

## 关键接口

- `POST /api/auth/login`
- `GET /api/content/feed`
- `GET /api/content/{id}`
- `POST /api/ai/jobs/trigger?topic=javaweb+ai`
- `GET /api/ai/jobs/{jobId}`

## ACR 推送/服务器拉取

- 本地构建后可按服务打 tag 推送 ACR
- 服务器执行 `docker compose pull && docker compose up -d`

## Maven 中国源

Docker 构建阶段已强制加载 `infra/docker/maven-settings.xml`（阿里云镜像）。
