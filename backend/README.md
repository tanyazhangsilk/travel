# 旅游网站后端

## 技术栈
- Spring Boot 2.7.18
- Spring Security + JWT
- MyBatis Plus
- MySQL 8.0
- Redis

## 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

## 配置说明
1. 修改 `application.yml` 中的数据库连接信息
2. 修改 `application.yml` 中的 Redis 连接信息
3. 执行 `database/schema.sql` 创建数据库和表

## 运行
```bash
mvn spring-boot:run
```

## API文档
启动后访问：http://localhost:8080
