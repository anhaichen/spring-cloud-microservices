# Spring Cloud 微服务架构项目

## 项目结构

```
spring-cloud-projects/
├── pom.xml                          # 父POM，统一管理版本
├── user-service/                    # 用户服务 (端口: 8001)
├── order-service/                   # 订单服务 (端口: 8002)
├── product-service/                 # 商品服务 (端口: 8003)
├── gateway-service/                 # API网关服务 (端口: 8000)
└── README.md
```

## 架构图

```
                            ┌─────────────────┐
                            │   API Gateway   │
                            │   (8000端口)    │
                            │  路由+负载均衡   │
                            └────────┬────────┘
                                     │
         ┌───────────────────────────┼───────────────────────────┐
         │                           │                           │
    ┌────▼────┐                ┌────▼────┐                ┌────▼────┐
    │用户服务  │                │订单服务  │                │商品服务  │
    │8001端口 │◀───────────────▶│8002端口 │                │8003端口 │
    └────┬────┘     Feign调用   └────────┘                └────────┘
         │                         │
    ┌────┴────┐                ┌────┴────┐
    │ 模拟数据 │                │ 模拟数据 │
    └─────────┘                └─────────┘
         │
    ┌────┴──────────────────────────────────────┐
    │         Nacos 服务注册中心 (8848端口)        │
    │      服务发现 + 配置中心 + 熔断保护          │
    └─────────────────────────────────────────────┘
```

## 核心技术栈

| 组件 | 技术 | 说明 |
|------|------|------|
| 服务注册与发现 | Alibaba Nacos | 替代Netflix Eureka |
| API网关 | Spring Cloud Gateway | 路由、负载均衡 |
| 服务间调用 | OpenFeign | 声明式HTTP客户端 |
| 熔断器 | Alibaba Sentinel | 服务保护、限流 |
| 容器化 | Docker | (可选) |

## 启动顺序

### 1. 启动 Nacos 服务注册中心

**方式一：Docker 启动（推荐）**
```bash
docker run --name nacos -e MODE=standalone -p 8848:8848 -p 9848:9848 -d nacos/nacos-server:v2.2.3
```

**方式二：下载 Nacos 服务器**
```bash
# 下载
wget https://github.com/alibaba/nacos/releases/download/2.2.3/nacos-server-2.2.3.tar.gz
tar -xvf nacos-server-2.2.3.tar.gz
cd nacos/bin

# Linux启动（单机模式）
./startup.sh -m standalone

# 访问控制台
# http://localhost:8848/nacos
# 用户名/密码: nacos/nacos
```

### 2. 启动各个微服务

在项目根目录执行：
```bash
cd /root/workspace/spring-cloud-projects

# 编译整个项目
mvn clean install -DskipTests

# 启动用户服务
cd user-service && mvn spring-boot:run &
sleep 10

# 启动商品服务
cd ../product-service && mvn spring-boot:run &
sleep 10

# 启动订单服务
cd ../order-service && mvn spring-boot:run &
sleep 10

# 启动网关服务
cd ../gateway-service && mvn spring-boot:run &
```

## 访问地址

| 服务 | 直接访问 | 通过网关访问 |
|------|----------|--------------|
| 用户服务 | http://localhost:8001 | http://localhost:8000/user/api/users |
| 订单服务 | http://localhost:8002 | http://localhost:8000/order/api/orders |
| 商品服务 | http://localhost:8003 | http://localhost:8000/product/api/products |
| Nacos控制台 | http://localhost:8848/nacos | - |

## API 测试

### 通过网关访问所有服务

```bash
# 获取所有用户
curl http://localhost:8000/user/api/users

# 获取所有订单（订单服务会通过Feign调用用户服务）
curl http://localhost:8000/order/api/orders

# 获取所有商品
curl http://localhost:8000/product/api/products
```

### 直接访问微服务

```bash
# 用户服务
curl http://localhost:8001/api/users
curl http://localhost:8001/api/users/1

# 订单服务
curl http://localhost:8002/api/orders
curl http://localhost:8002/api/orders/1

# 商品服务
curl http://localhost:8003/api/products
```

## 微服务介绍

### 1. Gateway Service (API网关)
- 统一入口
- 路由转发
- 负载均衡

### 2. User Service (用户服务)
- 用户管理
- 提供用户信息服务给其他服务调用

### 3. Order Service (订单服务)
- 订单管理
- 通过 OpenFeign 调用用户服务获取用户信息

### 4. Product Service (商品服务)
- 商品管理
- 提供商品信息服务

## 下一步扩展

1. **配置中心**：使用 Nacos 作为配置中心，统一管理配置文件
2. **熔断器**：使用 Sentinel 实现服务熔断和限流
3. **认证授权**：使用 Spring Security + JWT 实现统一认证
4. **消息队列**：使用 RabbitMQ/RocketMQ 实现异步通信
5. **分布式事务**：使用 Seata 实现分布式事务
6. **容器化部署**：使用 Docker + Kubernetes 部署
