# 汽配城仓库管理系统

基于 Spring Boot + Angular 的动态货位调配管理系统。

## 系统架构

### 后端技术栈
- **Spring Boot 3.2** - 应用框架
- **Spring Data JPA** - 数据持久层
- **WebSocket (STOMP)** - 实时通信
- **H2 Database** - 内存数据库
- **Lombok** - 简化代码

### 前端技术栈
- **Angular 17** - 前端框架 (Standalone Components)
- **STOMP.js + SockJS** - WebSocket 客户端
- **RxJS** - 响应式编程

## 核心功能

### 1. 动态货位调配
- 支持从现有货位转移到新货位
- 支持待上架商品直接入库
- 自动校验货位容量
- 转移流程：待处理 → 进行中 → 已完成

### 2. 实时进度展示
- WebSocket 实时推送转移状态
- 前台自动更新转移进度列表
- 状态标签可视化展示

### 3. 货位拓扑图
- 按区域(A/B/C/D)展示货位分布
- 实时刷新货位占用状态
- 显示货位容量使用情况和品类

## 项目结构

```
af04/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/warehouse/
│   │   ├── WarehouseApplication.java      # 启动类
│   │   ├── config/
│   │   │   ├── WebSocketConfig.java       # WebSocket 配置
│   │   │   └── DataInitializer.java       # 数据初始化
│   │   ├── entity/
│   │   │   ├── Inventory.java             # 库存实体
│   │   │   ├── ShelfLocation.java         # 货位实体
│   │   │   └── StockMovement.java         # 转移记录实体
│   │   ├── repository/                     # 数据访问层
│   │   ├── service/                        # 业务逻辑层
│   │   ├── controller/                     # API 控制层
│   │   └── dto/                            # 数据传输对象
│   └── pom.xml
└── frontend/                   # Angular 前端
    ├── src/app/
    │   ├── app.component.ts    # 主组件
    │   ├── models/             # 数据模型
    │   └── services/           # 服务层
    └── package.json
```

## 快速开始

### 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

后端服务启动在 `http://localhost:8080`

- H2 控制台: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:warehousedb`
- 用户名: `sa`，密码: 空

### 启动前端服务

```bash
cd frontend
npm install
npm start
```

前端服务启动在 `http://localhost:4200`

## API 接口

### 库存管理
- `GET /api/inventory` - 获取所有库存
- `GET /api/inventory/{id}` - 获取单个库存
- `POST /api/inventory` - 创建库存
- `PUT /api/inventory/{id}` - 更新库存

### 货位管理
- `GET /api/locations` - 获取所有货位
- `GET /api/locations/available` - 获取可用货位
- `GET /api/locations/zone/{zone}` - 按区域获取货位

### 货位转移
- `POST /api/movements` - 创建转移任务
- `PUT /api/movements/{id}/start` - 开始转移
- `PUT /api/movements/{id}/complete` - 完成转移
- `GET /api/movements/pending` - 获取待处理转移
- `GET /api/movements/in-progress` - 获取进行中转移

## WebSocket 推送

- 连接端点: `/ws`
- 订阅转移更新: `/topic/movements`
- 订阅货位更新: `/topic/locations`

## 初始化数据

系统启动时自动初始化：
- 144 个货位 (4 区域 × 3 排 × 4 列 × 3 层)
- 4 个示例库存商品
