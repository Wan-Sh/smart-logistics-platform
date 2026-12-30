# 最终提交版使用说明

## 一键启动

```bash
docker compose up --build
```

## 访问

- 前端 http://localhost:5173
- AI 接口文档 http://localhost:8000/docs
- MySQL 端口 3307

## 演示流程

1. 使用 admin/admin123 登录
2. 在运营概览查看订单统计
3. 在货源订单页面新建订单
4. 推进订单状态 WAITING → SELECTED → IN_TRANSIT → ARRIVED → COMPLETED
5. 在五项 AI 页面依次运行 matching、pricing、route-eta、chat、demand
6. 使用接口文档展示 FastAPI 五项 AI 接口

## 课程提交注意

资金托管、退款和理赔属于虚拟账本模拟，不接入真实支付渠道。AI 服务提供可运行的降级算法，模型训练文件和真实外部大模型密钥可以在答辩前按条件替换。正式部署前应将数据库演示密码改为 BCrypt 哈希，并替换 JwtService 的密钥。
