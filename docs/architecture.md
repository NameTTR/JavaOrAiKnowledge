# Architecture Notes

## Service Map

1. gateway-service: 统一入口、Token 透传、路由
2. auth-service: 账号密码登录、JWT 签发与校验
3. user-service: 用户信息接口
4. content-service: 内容存储(MySQL)、索引同步(Elasticsearch)
5. ai-service: Qwen3.5-plus 调用与长文补全
6. review-service: 字数/术语覆盖/质量评分
7. scheduler-service: 每日定时编排与幂等锁
8. notification-service: 通知占位服务

## Publish Pipeline

1. 定时触发 scheduler
2. 调用 ai-service 生成内容
3. 调用 review-service 审查
4. 通过后调用 content-service 发布
5. content-service 写 MySQL + Elasticsearch

## Reliability

- Sentinel 限流熔断
- Redis 分布式锁避免重复定时任务
- Seata AT 保障发布链路数据库一致性
