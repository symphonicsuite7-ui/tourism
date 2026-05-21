# SpringBoot旅游后端项目学习指南

## 📚 项目概述

这是一个基于SpringBoot 3.4.3的旅游后端管理系统，主要功能包括：
- 用户注册、登录、信息管理
- 城市信息查询
- 旅游论坛（文章、评论）
- 旅游计划管理
- 管理员功能

## 🎯 学习步骤（从入门到精通）

### 第一阶段：环境准备与项目启动（1-2天）

#### 步骤1：理解项目技术栈
**目标**：了解项目使用了哪些技术

**需要学习的知识点**：
- **SpringBoot 3.4.3**：主框架
- **MyBatis-Plus 3.5.5**：数据库ORM框架
- **MySQL**：关系型数据库
- **Druid**：数据库连接池
- **JWT (jjwt 0.12.3)**：用户认证
- **Lombok**：简化Java代码
- **FastJSON2**：JSON处理
- **Hutool**：Java工具类库

**实践**：
1. 打开 `pom.xml` 文件，查看所有依赖
2. 了解每个依赖的作用（可以搜索文档）

#### 步骤2：配置开发环境
**目标**：让项目能够运行起来

**需要做的事情**：
1. **安装JDK 17**（项目要求Java 17）
   - 检查：`java -version`
   
2. **安装Maven**（用于管理依赖）
   - 检查：`mvn -version`
   
3. **安装MySQL数据库**
   - 创建数据库：`travel`
   - 执行SQL脚本：`src/main/resources/数据库.sql`

4. **配置数据库连接**
   - 打开 `src/main/resources/application.yml`
   - 修改数据库连接信息：
     ```yaml
     url: jdbc:mysql://你的IP:端口/travel?useUnicode=true&characterEncoding=utf-8&serverTimezone=UTC
     username: 你的用户名
     password: 你的密码
     ```

5. **启动项目**
   - 找到主类：`src/main/java/com/travel/TravelApplication.java`
   - 运行 `main` 方法
   - 看到 "Started TravelApplication" 表示启动成功

**验证**：
- 访问 `http://localhost:8020`（查看是否启动）

---

### 第二阶段：理解SpringBoot核心概念（2-3天）

#### 步骤3：理解项目结构（MVC架构）
**目标**：理解SpringBoot项目的标准分层结构

**项目结构说明**：
```
com.travel
├── TravelApplication.java          # 主启动类（程序入口）
├── config/                         # 配置类
│   ├── WebConfig.java             # Web配置（拦截器、静态资源）
│   ├── MybatisPlusConfig.java     # MyBatis-Plus配置
│   └── Response.java              # 响应封装
├── controller/                     # 控制器层（接收HTTP请求）
│   ├── user/                      # 用户相关接口
│   └── admin/                     # 管理员相关接口
├── service/                        # 业务逻辑层
│   ├── UserService.java           # 服务接口
│   └── impl/                      # 服务实现类
├── mapper/                         # 数据访问层（DAO）
├── entity/                         # 实体类
│   ├── po/                        # 持久化对象（对应数据库表）
│   ├── dto/                       # 数据传输对象（接收前端数据）
│   └── vo/                        # 视图对象（返回给前端）
├── common/                         # 公共类
│   └── UserContext.java           # 用户上下文（ThreadLocal）
├── interceptor/                    # 拦截器
├── handler/                        # 异常处理器
├── exception/                      # 自定义异常
├── result/                         # 统一响应结果
└── utils/                          # 工具类
```

**学习任务**：
1. 理解每一层的作用
2. 理解数据流向：Controller → Service → Mapper → Database

#### 步骤4：理解主启动类
**目标**：理解SpringBoot如何启动

**文件**：`src/main/java/com/travel/TravelApplication.java`

**关键注解**：
- `@SpringBootApplication`：SpringBoot应用标识
- `@EnableScheduling`：启用定时任务
- `@EnableConfigurationProperties`：启用配置属性

**学习任务**：
1. 理解 `SpringApplication.run()` 的作用
2. 了解SpringBoot自动配置原理

#### 步骤5：理解配置文件
**目标**：理解如何配置项目

**文件**：`src/main/resources/application.yml`

**配置内容**：
- **server**：服务器配置（端口8020）
- **spring.datasource**：数据库连接配置
- **mybatis-plus**：MyBatis-Plus配置

**学习任务**：
1. 理解YAML格式
2. 理解每个配置项的作用
3. 尝试修改端口号，重启项目验证

---

### 第三阶段：理解核心功能模块（3-5天）

#### 步骤6：理解实体类（Entity）
**目标**：理解数据模型

**学习路径**：
1. **查看PO类**（持久化对象）
   - 位置：`src/main/java/com/travel/entity/po/`
   - 文件：`User.java`, `UserArticle.java`, `CityInfo.java` 等
   - 理解：这些类对应数据库表

2. **查看DTO类**（数据传输对象）
   - 位置：`src/main/java/com/travel/entity/dto/`
   - 理解：用于接收前端传来的数据

3. **查看VO类**（视图对象）
   - 位置：`src/main/java/com/travel/entity/vo/`
   - 理解：用于返回给前端的数据

**学习任务**：
1. 对比 `User.java`（PO）和 `UserVo.java`（VO）的区别
2. 理解为什么需要DTO和VO
3. 查看数据库表结构，对比PO类

#### 步骤7：理解数据访问层（Mapper）
**目标**：理解如何操作数据库

**学习路径**：
1. **查看Mapper接口**
   - 位置：`src/main/java/com/travel/mapper/`
   - 文件：`UserMapper.java`, `CityInfoMapper.java` 等
   - 理解：定义数据库操作方法

2. **查看Mapper XML**
   - 位置：`src/main/resources/mapper/`
   - 理解：SQL语句定义

3. **理解MyBatis-Plus**
   - 查看：`src/main/java/com/travel/config/MybatisPlusConfig.java`
   - 理解：MyBatis-Plus提供了很多便捷方法，不需要写SQL

**学习任务**：
1. 查看 `UserMapper.java`，理解继承 `BaseMapper<User>` 的作用
2. 查看一个Mapper XML文件，理解SQL映射
3. 尝试理解MyBatis-Plus的常用方法（selectById, insert, update等）

#### 步骤8：理解业务逻辑层（Service）
**目标**：理解业务逻辑处理

**学习路径**：
1. **查看Service接口**
   - 位置：`src/main/java/com/travel/service/`
   - 文件：`UserService.java`, `CityInfoService.java` 等

2. **查看Service实现类**
   - 位置：`src/main/java/com/travel/service/impl/`
   - 文件：`UserServiceImpl.java` 等

**学习任务**：
1. 打开 `UserServiceImpl.java`
2. 理解一个完整的业务方法（如 `userLogin`）
3. 追踪数据流：接收DTO → 调用Mapper → 返回VO

#### 步骤9：理解控制器层（Controller）
**目标**：理解如何接收HTTP请求

**学习路径**：
1. **查看Controller类**
   - 位置：`src/main/java/com/travel/controller/`
   - 文件：`UserController.java` 等

**关键注解**：
- `@RestController`：标识RESTful控制器
- `@RequestMapping`：映射URL路径
- `@GetMapping`, `@PostMapping`：HTTP方法映射
- `@RequestBody`：接收JSON请求体
- `@Validated`：参数校验

**学习任务**：
1. 打开 `UserController.java`
2. 理解一个完整的接口（如 `/user/login`）
3. 理解请求流程：HTTP请求 → Controller → Service → Mapper → 数据库

---

### 第四阶段：理解高级特性（3-5天）

#### 步骤10：理解拦截器（Interceptor）
**目标**：理解请求拦截机制

**学习路径**：
1. **查看拦截器**
   - 位置：`src/main/java/com/travel/interceptor/UserContextInterceptor.java`
   - 理解：在请求处理前/后执行

2. **查看拦截器配置**
   - 位置：`src/main/java/com/travel/config/WebConfig.java`
   - 理解：如何注册拦截器

**学习任务**：
1. 理解 `UserContextInterceptor` 的作用（设置用户上下文）
2. 理解 `AdminInterceptor` 的作用（管理员权限验证）
3. 理解拦截器的执行时机

#### 步骤11：理解用户上下文（UserContext）
**目标**：理解ThreadLocal的使用

**文件**：`src/main/java/com/travel/common/UserContext.java`

**核心概念**：
- **ThreadLocal**：每个线程独立的变量副本
- **作用**：在请求处理过程中，任何地方都能获取当前用户信息

**学习任务**：
1. 理解ThreadLocal的原理
2. 理解为什么需要UserContext
3. 查看拦截器如何设置UserContext
4. 查看Controller如何获取UserContext

#### 步骤12：理解JWT认证
**目标**：理解用户认证机制

**学习路径**：
1. **查看JWT工具类**
   - 位置：`src/main/java/com/travel/utils/JWTUtil.java`
   - 理解：JWT的生成和验证

2. **查看登录流程**
   - 在 `UserServiceImpl.userLogin` 中查看如何使用JWT

**学习任务**：
1. 理解JWT的组成（Header, Payload, Signature）
2. 理解登录流程：验证密码 → 生成JWT → 返回给前端
3. 理解拦截器如何验证JWT

#### 步骤13：理解异常处理
**目标**：理解统一异常处理

**学习路径**：
1. **查看自定义异常**
   - 位置：`src/main/java/com/travel/exception/`
   - 文件：`BusinessException.java`, `UserException.java`

2. **查看全局异常处理器**
   - 位置：`src/main/java/com/travel/handler/GlobalExceptionHandler.java`
   - 理解：`@ExceptionHandler` 的作用

**学习任务**：
1. 理解为什么要统一异常处理
2. 查看 `GlobalExceptionHandler` 如何处理异常
3. 理解异常如何转换为统一的响应格式

#### 步骤14：理解统一响应结果
**目标**：理解API响应格式

**学习路径**：
1. **查看Result类**
   - 位置：`src/main/java/com/travel/result/Result.java`
   - 理解：统一的响应格式

2. **查看ResultCode**
   - 位置：`src/main/java/com/travel/result/ResultCode.java`
   - 理解：响应码定义

**学习任务**：
1. 理解为什么需要统一响应格式
2. 查看Controller中如何使用 `Result.success()` 和 `Result.fail()`
3. 理解响应格式：`{code: 200, message: "成功", data: {...}}`

---

### 第五阶段：深入理解业务功能（3-5天）

#### 步骤15：理解用户模块
**目标**：完整理解用户相关功能

**功能点**：
1. **用户注册** (`/user/register`)
   - 查看：`UserController.register()`
   - 理解：接收注册信息 → 密码加密 → 保存到数据库

2. **用户登录** (`/user/login`)
   - 查看：`UserController.login()`
   - 理解：验证用户名密码 → 生成JWT → 返回用户信息

3. **获取用户信息** (`/user/info`)
   - 查看：`UserController.getUserInfo()`
   - 理解：从UserContext获取用户ID → 查询用户信息

4. **更新用户信息** (`/user/update`)
   - 查看：`UserController.updateUserInfo()`
   - 理解：从UserContext获取用户ID → 更新信息

**学习任务**：
1. 完整追踪一个接口的调用链
2. 理解数据在各个层的转换（DTO → PO → VO）
3. 理解密码加密（查看Service实现）

#### 步骤16：理解城市信息模块
**目标**：理解城市信息查询功能

**学习路径**：
1. 查看 `CityInfoController.java`
2. 查看 `CityInfoService.java`
3. 查看 `CityInfoMapper.java`

**学习任务**：
1. 理解城市信息的查询逻辑
2. 理解如何支持多语言（preferred_language）

#### 步骤17：理解论坛模块
**目标**：理解论坛文章和评论功能

**学习路径**：
1. 查看 `UserArticleController.java`（文章相关）
2. 查看 `UserCommentController.java`（评论相关）
3. 理解文章和评论的关系

**学习任务**：
1. 理解文章的发布、查询、点赞功能
2. 理解评论的发布、查询功能
3. 理解数据库表之间的关系（外键）

#### 步骤18：理解旅游计划模块
**目标**：理解旅游计划功能

**学习路径**：
1. 查看 `TravelPlanController.java`
2. 查看 `TravelPlanService.java`
3. 查看定时任务 `TravelTask.java`

**学习任务**：
1. 理解旅游计划的创建、查询、更新
2. 理解定时任务的作用

---

### 第六阶段：实践与扩展（持续学习）

#### 步骤19：使用Postman/Apifox测试API
**目标**：实际调用接口，理解请求响应

**实践任务**：
1. 安装Postman或Apifox
2. 测试用户注册接口
3. 测试用户登录接口（获取token）
4. 使用token测试需要认证的接口

**学习要点**：
- 理解HTTP请求的组成（URL、方法、Header、Body）
- 理解Cookie和Header中传递token的区别
- 理解不同HTTP方法的使用场景（GET、POST、PUT、DELETE）

#### 步骤20：阅读数据库设计
**目标**：理解数据库表结构

**文件**：`src/main/resources/数据库.sql`

**学习任务**：
1. 理解每个表的作用
2. 理解表之间的关系（外键）
3. 理解索引的作用
4. 尝试画ER图

#### 步骤21：代码调试
**目标**：通过调试理解代码执行流程

**实践任务**：
1. 在 `UserController.login()` 方法打断点
2. 启动项目，调用登录接口
3. 单步调试，观察：
   - 参数的值
   - 方法调用栈
   - 变量的变化
   - 数据库查询结果

#### 步骤22：尝试修改和扩展功能
**目标**：通过实践加深理解

**实践任务**：
1. **添加一个新接口**
   - 在Controller中添加方法
   - 在Service中添加业务逻辑
   - 测试接口

2. **修改现有功能**
   - 修改用户注册逻辑（如添加手机号验证）
   - 观察修改后的效果

3. **添加新功能**
   - 如：用户收藏功能
   - 需要：创建表、PO、DTO、VO、Mapper、Service、Controller

---

## 📖 推荐学习资源

### SpringBoot官方文档
- https://spring.io/projects/spring-boot

### MyBatis-Plus文档
- https://baomidou.com/

### 视频教程
- B站搜索"SpringBoot入门"
- B站搜索"MyBatis-Plus教程"

### 书籍推荐
- 《Spring Boot实战》
- 《深入理解Spring Boot》

---

## 🎓 学习检查清单

完成以下任务，说明你已经理解了这个项目：

- [ ] 能够独立启动项目
- [ ] 理解项目的分层架构（Controller-Service-Mapper）
- [ ] 理解一个完整接口的调用流程
- [ ] 理解JWT认证机制
- [ ] 理解拦截器的作用
- [ ] 理解UserContext的作用
- [ ] 理解统一异常处理
- [ ] 能够使用Postman测试接口
- [ ] 能够调试代码
- [ ] 能够添加新功能

---

## 💡 常见问题

### Q1: 项目启动失败怎么办？
**A**: 
1. 检查JDK版本是否为17
2. 检查数据库是否启动
3. 检查数据库连接配置是否正确
4. 查看控制台错误信息

### Q2: 如何理解某个类的作用？
**A**: 
1. 查看类的注释
2. 查看类被哪些地方使用（IDE的"Find Usages"）
3. 查看类的继承和实现关系

### Q3: 如何理解数据流向？
**A**: 
1. 从Controller开始，追踪方法调用
2. 使用IDE的调试功能，单步执行
3. 查看日志输出

### Q4: 如何学习SpringBoot？
**A**: 
1. 先理解Spring基础（IoC、AOP）
2. 理解SpringBoot的自动配置
3. 通过实践项目加深理解

---

## 🚀 下一步学习方向

1. **深入学习SpringBoot**
   - 自动配置原理
   - 启动流程
   - 常用注解深入理解

2. **学习数据库优化**
   - SQL优化
   - 索引设计
   - 连接池调优

3. **学习微服务**
   - Spring Cloud
   - 服务注册与发现
   - 分布式事务

4. **学习前端**
   - 理解前后端分离
   - 学习Vue/React
   - 理解RESTful API设计

---

**祝你学习愉快！有问题随时查阅文档或搜索相关资源。** 🎉

