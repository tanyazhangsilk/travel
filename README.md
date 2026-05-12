# 旅游网站毕业设计 - 功能总结文档

## 📋 项目简介

这是一个基于 **Vue 3 + Spring Boot** 的前后端分离旅游网站项目。实现了完整的用户端和管理端功能，包括景点浏览、订单管理、论坛互动、后台数据统计等核心业务模块。

---

## 🎯 管理端 (Admin) 功能详细列表

### **1️⃣ 数据概览 / Dashboard**

| 功能 | 实现方式 |
|------|--------|
| **四大指标卡片展示** | 前端 Vue 3 Computed 数据绑定 + ECharts 图表库显示 |
| 总景点数、总订单数、总用户数、总收入 | 后端 `AdminDashboardController` 调用三个 Mapper（`AttractionMapper`、`OrderMapper`、`UserMapper`）聚合数据 |
| **门票销量柱状图** | ECharts BarChart 组件 + 后端 SQL 从订单表聚合景点销量 |
| **订单趋势折线图** | ECharts LineChart 组件 + 后端 `orderMapper.selectOrderCountByMonth()` 按月聚合 |
| **热门景点排行（TOP 5）** | Element-Plus 表格展示 + 后端从 orders 表计算销量和收入排序 |
| **数据源切换** | Radio-Button 组件可切换"真实数据"或"模拟数据"（测试用） |

**技术栈**：Vue 3 + ECharts 5.4 + Element-Plus + Spring Boot SQL 聚合

---

### **2️⃣ 用户管理**

| 功能 | 实现方式 |
|------|--------|
| **分页查询用户列表** | 前端 El-Table 表格 + El-Pagination 分页 |
| **多条件搜索** | 支持按用户名、邮箱、手机号模糊匹配（`QueryWrapper.like()` 多字段 OR 查询） |
| **用户信息展示** | ID、用户名、邮箱、手机号、角色（admin/user）、状态（正常/禁言/封号）、注册时间 |
| **添加新用户** | Dialog 表单 → `AdminUserController.addUser()`，密码通过 `BCryptPasswordEncoder` 加密存入 users 表 |
| **编辑用户** | 可修改邮箱、手机号、角色，用户名不可变 |
| **重置密码** | 二次确认 Dialog + 新密码 BCrypt 加密 |
| **用户状态管理** | 下拉菜单操作：正常 ↔ 禁言、正常 ↔ 封号（普通用户）；管理员不可禁言/封号 |
| **删除用户** | 硬删除用户及其关联数据 |

**技术栈**：Vue 3 表单 + Element-Plus Dialog + Spring Security BCrypt + MyBatis-Plus 分页

**后端关键类**：
- `AdminUserController.java`：REST API 端点
- `UserMapper.java`：用户数据访问
- `User.java`：用户实体类
- `QueryWrapper`：动态 SQL 构建

---

### **3️⃣ 景点管理**

| 功能 | 实现方式 |
|------|--------|
| **分页查询景点列表** | El-Table + El-Pagination，支持序号、图片缩略图展示 |
| **多条件筛选** | 关键词（景点名称）+ 分类（自然风光/历史文化/主题乐园/海滨沙滩）+ 状态（上架/下架） |
| **快速查看景点统计** | 显示景点门票价格、销量、状态标签 |
| **添加景点** | Dialog 表单包含：景点名称、位置、分类、门票价格、状态（上架/下架）、详情描述 |
| **上传景点多张图片** | El-Upload 组件 + 后端文件上传接口，支持逐张上传/删除 |
| **编辑景点** | 修改所有景点信息及其图片 |
| **删除景点** | 硬删除景点及其所有关联数据 |
| **图片管理** | 支持图片预览、添加、移除，存储在服务器文件系统中 |

**技术栈**：Vue 3 + El-Upload + Element-Plus Dialog + 文件系统存储 + MyBatis-Plus CRUD

**后端关键类**：
- `AdminAttractionController.java`：景点管理 API
- `AttractionMapper.java`：景点数据访问
- `Attraction.java`：景点实体类
- 文件上传处理：`MultipartFile` 处理 + `@Value("${file.upload-path}")` 配置路径

---

### **4️⃣ 订单管理**

| 功能 | 实现方式 |
|------|--------|
| **统一订单列表** | 前端 El-Table 表格展示所有订单（景点门票 + 酒店订单）|
| **订单类型筛选** | 全部/景区门票/酒店订单（三态切换） |
| **订单搜索** | 按订单号模糊查询 |
| **订单状态筛选** | 待支付/已支付/已完成/已取消 |
| **退款状态筛选** | 全部/申请中/已退款/已拒绝（景点订单特有） |
| **订单详情展示** | 订单号、用户名、订单类型、项目名称、数量、总价、订单状态、支付状态、退款状态、创建时间 |
| **修改订单** | Dialog 可修改：订单状态、支付状态、数量、总价 |
| **退款处理** | 三种操作：<br/>1. "申请中" → 同意退款（状态变已退款）<br/>2. "申请中" → 拒绝退款（状态变已拒绝）<br/>3. 已支付订单可"直接退款" |
| **后端订单统一视图** | `UnifiedOrderVO` 统一景点和酒店订单数据结构，便于前端展示 |

**技术栈**：Vue 3 + El-Table 多类型数据聚合 + Element-Plus Dialog + 两个 Mapper（`OrderMapper`、`HotelOrderMapper`）+ 动态查询逻辑

**后端关键类**：
- `AdminOrderController.java`：订单管理 API（包含景点订单和酒店订单聚合逻辑）
- `OrderMapper.java`：景点订单数据访问
- `HotelOrderMapper.java`：酒店订单数据访问
- `UnifiedOrderVO.java`：统一订单视图对象
- `LambdaQueryWrapper`：Lambda 风格动态查询

---

### **5️⃣ 论坛管理**

| 功能 | 实现方式 |
|------|--------|
| **帖子列表** | El-Table 分页显示，支持关键词搜索（标题/内容）+ 状态筛选（正常/已删除） |
| **帖子信息展示** | ID、发布者、标题、内容、回复数、状态、发布时间 |
| **查看帖子** | 可在弹窗中查看完整帖子内容和所有回复 |
| **管理帖子回复** | Dialog 弹窗显示该帖的所有回复，支持：<br/>1. 删除单条回复<br/>2. 删除整个帖子<br/>3. 恢复已删除帖子 |
| **软删除帖子** | 帖子状态改为 `deleted`，用户端不再显示（保留历史数据） |
| **恢复帖子** | 将状态从 `deleted` 改回 `normal` |

**技术栈**：Vue 3 + Element-Plus Dialog/Table + 两个 Mapper（`ForumPostMapper`、`ForumReplyMapper`）

**后端关键类**：
- `AdminForumController.java`：论坛管理 API
- `ForumPostMapper.java`：帖子数据访问
- `ForumReplyMapper.java`：回复数据访问
- `ForumPost.java` / `ForumReply.java`：实体类
- 软删除：通过 status 字段（normal/deleted）实现

---

### **6️⃣ 评论管理（景点 + 论坛）**

| 功能 | 实现方式 |
|------|--------|
| **统一评论视图** | 合并景点评论（comments 表）+ 论坛回复（forum_replies 表）|
| **评论来源筛选** | 全部/景点评论/论坛回复 |
| **用户名搜索** | 按评论者用户名模糊查询 |
| **景点 ID 筛选** | 景点评论可按景点 ID 过滤 |
| **评论信息展示** | ID、用户、来源、关联项目、内容、是否为回复、评论时间 |
| **删除评论** | 支持删除景点评论和论坛回复 |
| **分页展示** | 支持 10/20/50 条分页 |

**技术栈**：Vue 3 + 多 Mapper 聚合（`CommentMapper`、`ForumReplyMapper`） + MyBatis-Plus 分页

**后端关键类**：
- `AdminCommentController.java`：评论管理 API（包含两种评论类型聚合）
- `CommentMapper.java`：景点评论数据访问
- `ForumReplyMapper.java`：论坛回复数据访问
- `Comment.java` / `ForumReply.java`：实体类
- `CommentVO.java`：统一评论视图对象

---

### **7️⃣ 意见反馈管理**

| 功能 | 实现方式 |
|------|--------|
| **意见列表** | El-Table 无分页展示所有意见反馈 |
| **意见信息展示** | ID、用户名、相关景点、反馈内容、图片、状态、提交时间 |
| **状态筛选** | 待处理/处理中/已处理（三态） |
| **景点筛选** | 按景点 ID 过滤相关意见 |
| **关键词搜索** | 内容模糊查询 |
| **状态流转** | 管理员可依次推动：待处理 → 处理中 → 已处理 → 待处理（循环） |

**技术栈**：Vue 3 + Element-Plus + `SuggestionMapper` + `QueryWrapper` 动态条件查询

**后端关键类**：
- `AdminSuggestionController.java`：意见管理 API
- `SuggestionMapper.java`：意见数据访问
- `Suggestion.java`：意见实体类
- `SuggestionVO.java`：意见视图对象

---

### **8️⃣ 举报管理**

| 功能 | 实现方式 |
|------|--------|
| **举报列表** | El-Table 分页显示所有举报记录 |
| **举报信息展示** | ID、举报人、来源（景点评论/论坛回复）、被举报人、评论内容、举报理由、状态、举报时间 |
| **状态筛选** | 待处理/已处理/已驳回 |
| **来源筛选** | 全部/景点评论/论坛回复 |
| **举报处理** | 对"待处理"举报可执行两种操作：<br/>1. **删除评论**：删除被举报的评论内容 + 标记举报为"已处理"<br/>2. **驳回举报**：标记举报为"已驳回"，保留评论 |
| **添加处理备注** | 删除/驳回时可填写处理备注说明 |
| **级联删除** | 删除评论时，级联删除该评论的所有子回复 |

**技术栈**：Vue 3 + Element-Plus Dialog + `ReportMapper` + 级联删除逻辑

**后端关键类**：
- `AdminReportController.java`：举报管理 API（包含级联删除逻辑）
- `ReportMapper.java`：举报数据访问
- `Report.java`：举报实体类
- `CommentMapper.java` / `ForumReplyMapper.java`：用于删除被举报内容
- 级联删除：通过 SQL 条件查询并删除关联数据

---

### **9️⃣ 轮播图管理**

| 功能 | 实现方式 |
|------|--------|
| **轮播图列表** | El-Table 展示，分别显示图片预览、关联景点、位置、销量、排序 |
| **快速初始化** | "从销量前5初始化"按钮自动创建前5大热销景点的轮播图 |
| **添加轮播图** | Dialog 选择景点 + 上传图片 + 设置排序 |
| **图片来源** | 支持上传自定义图片，或选择景点后使用其首图 |
| **编辑轮播图** | 修改关联景点、图片、排序 |
| **删除轮播图** | 软删除（标记为非活跃） |
| **排序管理** | 通过 `sort_order` 字段控制轮播顺序 |
| **状态控制** | status 字段控制轮播图显示/隐藏 |

**技术栈**：Vue 3 + El-Upload 图片上传 + Element-Plus + `BannerMapper` 和 `AttractionMapper` 关联查询

**后端关键类**：
- `AdminBannerController.java`：轮播图管理 API
- `BannerMapper.java`：轮播图数据访问
- `AttractionMapper.java`：用于获取景点信息
- `Banner.java` / `BannerVO.java`：实体类和视图对象

---

### **🔟 酒店管理**

| 功能 | 实现方式 |
|------|--------|
| **酒店分页列表** | El-Table 展示序号、ID、酒店名称、位置、房型数量、状态 |
| **搜索酒店** | 按酒店名称/位置模糊查询 |
| **添加酒店** | Dialog 表单：酒店名称、地址、位置/城市、描述、状态（启用/停用） |
| **编辑酒店** | 修改所有酒店基本信息 |
| **删除酒店** | 硬删除酒店及其所有房型 |
| **房型管理** | 独立 Dialog 弹窗，支持：<br/>1. 查看该酒店的所有房型<br/>2. 添加新房型（名称、描述、价格/晚、库存）<br/>3. 编辑房型<br/>4. 删除房型 |
| **房型价格显示** | 以"价格/晚"形式展示 |

**技术栈**：Vue 3 + El-Table 嵌套弹窗 + Element-Plus Dialog + 两个 Mapper（`HotelMapper`、`RoomTypeMapper`）

**后端关键类**：
- `AdminHotelController.java`：酒店管理 API
- `HotelMapper.java`：酒店数据访问
- `RoomTypeMapper.java`：房型数据访问
- `Hotel.java` / `RoomType.java`：实体类
- 一对多关系：酒店关联多个房型

---

### **1️⃣1️⃣ 供应商管理**

| 功能 | 实现方式 |
|------|--------|
| **供应商申请列表** | El-Table 分页展示 |
| **供应商信息展示** | ID、申请用户、类型（酒店/景区）、供应商名称、邮箱、工作地点、联系人、联系电话、审核状态、供应商状态 |
| **搜索供应商** | 按供应商名称/联系人/邮箱模糊查询 |
| **审核状态筛选** | 待审核/已通过/已拒绝 |
| **审核操作** | 对"待审核"申请：<br/>1. **通过**：审核状态改为 approved，供应商状态改为 active<br/>2. **拒绝**：审核状态改为 rejected |

**技术栈**：Vue 3 + Element-Plus + `SupplierMapper` + 两态审核流程

**后端关键类**：
- `AdminSupplierController.java`：供应商管理 API
- `SupplierMapper.java`：供应商数据访问
- `Supplier.java`：供应商实体类
- `UserMapper.java`：用于关联用户信息

---

### **1️⃣2️⃣ 公告管理**

| 功能 | 实现方式 |
|------|--------|
| **公告列表** | El-Table 分页展示，显示序号、ID、标题、状态、发布时间 |
| **搜索公告** | 按标题模糊查询 |
| **发布公告** | Dialog 表单：标题（必填）、内容（长文本）、状态（已发布/已下架） |
| **编辑公告** | 修改标题、内容、状态 |
| **删除公告** | 硬删除公告 |
| **状态控制** | status 字段控制公告在前端用户端的显示/隐藏 |

**技术栈**：Vue 3 + El-Input Textarea + Element-Plus Dialog + `AnnouncementMapper` CRUD

**后端关键类**：
- `AdminAnnouncementController.java`：公告管理 API
- `AnnouncementMapper.java`：公告数据访问
- `Announcement.java`：公告实体类
- 简单 CRUD：Create / Read / Update / Delete

---

### **1️⃣3️⃣ 数据统计 (Reports 页面)**

| 功能 | 实现方式 |
|------|--------|
| **统计数据来源** | 在 Dashboard 中已通过 OrderMapper SQL 聚合实现 |
| **可视化呈现** | ECharts 柱状图（销量）+ 折线图（订单趋势） |
| **真实数据计算** | 从 orders 表按景点分组统计销量和收入 |
| **按月聚合** | 后端 `selectOrderCountByMonth()` 按 yyyy-MM 分组，支持最近 6 个月对比 |

**技术栈**：ECharts 5.4 + MySQL DATE_FORMAT + Spring Boot 数据聚合

---

## 📊 管理端核心实现架构

```
前端（Vue 3 + Element-Plus + ECharts）
    ↓ Axios REST API 调用
后端（Spring Boot）
    ↓
控制器层（AdminXxxController）
    ↓ 业务逻辑
Service 层（可选）
    ↓ ORM 操作
数据访问层（MyBatis-Plus Mapper）
    ↓
MySQL 数据库（users, attractions, orders, forum_*, comments, suggestions, reports, banners, hotels, suppliers, announcements 等）

认证：Spring Security + JWT Token
密码加密：BCrypt
分页：MyBatis-Plus Page
跨域：@CrossOrigin 配置
```

---

## 🛠 关键技术点总结

| 技术 | 用途 |
|------|------|
| **Vue 3 + TypeScript** | 前端组件化开发、类型安全 |
| **Element-Plus** | UI 表格、对话框、表单、标签、分页等 |
| **ECharts 5.4** | 数据可视化（柱状图、折线图） |
| **Axios** | HTTP 请求库，统一 API 调用 |
| **Spring Boot 2.7** | 后端框架 |
| **Spring Security + JWT** | 身份认证与权限控制 |
| **MyBatis-Plus** | ORM，简化 SQL + 分页 |
| **MySQL 8.0** | 关系型数据库 |
| **BCrypt** | 密码加密算法 |
| **文件系统** | 景点/轮播图图片存储 |

---

## 📂 重要后端文件列表

### 控制器层（Controller）
- `AdminDashboardController.java` - 数据概览
- `AdminUserController.java` - 用户管理
- `AdminAttractionController.java` - 景点管理
- `AdminOrderController.java` - 订单管理（景点+酒店）
- `AdminForumController.java` - 论坛管理
- `AdminCommentController.java` - 评论管理
- `AdminSuggestionController.java` - 意见管理
- `AdminReportController.java` - 举报管理
- `AdminBannerController.java` - 轮播图管理
- `AdminHotelController.java` - 酒店管理
- `AdminSupplierController.java` - 供应商管理
- `AdminAnnouncementController.java` - 公告管理

### 数据访问层（Mapper）
- `UserMapper.java`
- `AttractionMapper.java`
- `OrderMapper.java`
- `HotelOrderMapper.java`
- `ForumPostMapper.java`
- `ForumReplyMapper.java`
- `CommentMapper.java`
- `SuggestionMapper.java`
- `ReportMapper.java`
- `BannerMapper.java`
- `HotelMapper.java`
- `RoomTypeMapper.java`
- `SupplierMapper.java`
- `AnnouncementMapper.java`

### 实体类（Entity）
- `User.java`
- `Attraction.java`
- `Order.java`
- `HotelOrder.java`
- `ForumPost.java`
- `ForumReply.java`
- `Comment.java`
- `Suggestion.java`
- `Report.java`
- `Banner.java`
- `Hotel.java`
- `RoomType.java`
- `Supplier.java`
- `Announcement.java`

---

## 💡 核心业务流程示例

### 订单管理流程
```
用户发起订单 → 后端保存到 orders 表 → 管理员查询订单列表
                          ↓
                    修改订单状态
                          ↓
              申请退款 ← 用户要求退款
                    ↓
          管理员审批（同意/拒绝）
                    ↓
              更新订单和退款状态
```

### 举报处理流程
```
用户举报评论 → Report 表记录举报信息
                    ↓
          管理员查看举报列表
                    ↓
        选择"删除评论"或"驳回举报"
                    ↓
    处理评论（级联删除子回复）
                    ↓
      更新 Report 状态为已处理
```

---

## 🔐 安全性考虑

1. **认证**：使用 JWT Token 验证管理员身份
2. **密码安全**：用户密码使用 BCrypt 加密存储
3. **权限隔离**：管理员端和用户端数据分离（不同的 Controller）
4. **软删除**：论坛帖子、轮播图等敏感数据使用软删除保留审计日志
5. **跨域配置**：通过 `@CrossOrigin` 配置允许的前端源

---

## 📈 扩展性设计

- **统一视图对象（VO）**：如 `UnifiedOrderVO`、`CommentVO`，便于数据转换和前端展示
- **灵活的查询条件**：使用 `QueryWrapper` 和 `LambdaQueryWrapper` 支持动态 SQL
- **分页机制**：MyBatis-Plus 内置分页，易于扩展大数据场景
- **模块化控制器**：每个功能独立一个 Controller，便于维护和扩展

---

## 📝 使用说明

### 默认管理员账户
- 用户名：`admin`
- 密码：`admin123`

### API 基础路径
- 后端服务：`http://localhost:8080`
- 管理员 API：`/admin/**`
- 用户 API：`/user/**` 或其他前缀

### 数据库初始化
执行 `database/schema.sql` 和相关迁移脚本完成数据库初始化和示例数据导入。

---

## 🎁 总结

本项目实现了一个**功能完整、设计合理的旅游网站后台管理系统**，覆盖了用户、景点、订单、内容（论坛/评论/意见）、合作商（供应商/酒店）、运营（轮播图/公告）等 **12 大核心功能模块**。通过 Vue 3 + Spring Boot 的技术组合，实现了前后端清晰分离，代码结构合理，可维护性强，为后续功能扩展奠定了良好基础。

