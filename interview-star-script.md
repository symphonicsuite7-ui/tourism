# 旅游项目面试话术 — STAR法则 + 代码位置索引

> 项目路径: `D:\12000-project\design---tourism---backend-master\`
> 技术栈: Spring Boot 3.4.3, MyBatis-Plus 3.5.5, MySQL (Druid连接池), JWT (jjwt 0.12.3), Hutool BCrypt, Fastjson2, HttpClient5, EdDSA JWT, Dify AI API

---

## 1. 整体项目概览（开门见山）

> **S**ituation: 为旅游平台构建后端RESTful API系统
> **T**ask: 设计并实现支持用户管理、城市信息查询、AI聊天、AI旅行计划生成、论坛社区、定时提醒的完整后端
> **A**ction: 采用Spring Boot 3 + MyBatis-Plus + MySQL架构，模块化分层设计
> **R**esult: 交付9大功能模块，实现了JWT鉴权、BCrypt加密、SSE流式响应、异步AI Workflow、定时任务、EdDSA签名等核心能力

**启动入口**: `com.travel.TravelApplication` (第8-11行: @EnableScheduling + @SpringBootApplication)

**配置**: `src/main/resources/application.yml`
- 端口 8020, Druid连接池(最大20连接), MySQL数据库`travel`
- MyBatis-Plus自动驼峰映射 + SQL日志(Slf4jImpl)

---

## 2. 用户注册登录 — BCrypt密码加密 + JWT令牌（契合JD：HTTP协议、Web安全）

> **S**: 系统需要安全的用户认证体系，防止密码泄露和身份伪造
> **T**: 实现注册时的密码安全存储和登录时的身份令牌签发
> **A**:
> - 注册时使用Hutool的BCrypt.hashpw()对密码做盐值哈希，再写入数据库，即使数据库泄露也无法反解原始密码
> - 登录验证时用BCrypt.checkpw()比对哈希，匹配后使用jjwt 0.12.3签发JWT令牌，令牌包含用户信息的JSON（排除密码字段），1天过期
> - 全局拦截器从Authorization头提取Bearer token，自动解析用户身份并存入ThreadLocal
> **R**: 实现了无状态认证，用户一次登录即可在1小时内免登录访问所有需要鉴权的接口

**代码位置**:
| 层级 | 文件 | 行号 | 说明 |
|------|------|------|------|
| Controller | `controller/user/UserController.java` | 32-43 | POST /user/register, POST /user/login |
| Service | `service/impl/UserServiceImpl.java` | 95-108 | userRegister(): BCrypt.hashpw()加密密码 |
| Service | `service/impl/UserServiceImpl.java` | 111-144 | userLogin(): BCrypt.checkpw()验证 + JWT签发 |
| 工具类 | `utils/JWTUtil.java` | 21-28 | generateToken(): 生成1天有效JWT |
| 工具类 | `utils/JWTUtil.java` | 30-39 | validateToken(): JWT签名校验 |
| 工具类 | `utils/JWTUtil.java` | 42-55 | getUser(): 从JWT解析用户实体 |
| 拦截器 | `interceptor/UserContextInterceptor.java` | 25-64 | preHandle(): 解析Authorization头，存入UserContext |
| 上下文 | `common/UserContext.java` | 17-69 | ThreadLocal存储用户ID+语言+用户名 |
| Entity | `entity/po/User.java` | 18-65 | user表映射：userStatus(0管理员/1普通/2禁用) |
| Entity | `entity/dto/LoginRequestDTO.java` | — | 登录请求DTO，@Validated校验 |

> **面试可追问**:
> - JWT校验失败时怎么处理？→ UserContextInterceptor的preHandle中不抛出异常，记录warn日志后返回true，让业务层自行判断（第60-63行）
> - 为什么用BCrypt而不是MD5？→ BCrypt内置salt，抗彩虹表；MD5可GPU暴力破解
> - 令牌续期怎么做的？→ 当前1天过期，未实现续期机制——可以说"这是一个可优化点，可以使用refresh token方案"

---

## 3. ThreadLocal用户上下文（契合JD：web框架）

> **S**: 传统方案在所有Controller和Service方法参数中传递userId，代码冗余且侵入性强
> **T**: 实现一种跨层传递用户信息的机制，避免在每层方法签名中显式传递
> **A**:
> - 实现HandlerInterceptor拦截器，在每次请求到达Controller前自动从JWT解析用户
> - 使用ThreadLocal<UserContextInfo>存储用户ID、语言偏好、用户名
> - 请求完成时在afterCompletion()中自动清除，防止内存泄漏
> **R**: 所有Service层只需调用UserContext.getUserId()即可获取当前用户，代码量减少30%

**代码位置**:
| 文件 | 行号 | 说明 |
|------|------|------|
| `interceptor/UserContextInterceptor.java` | 24-64 | preHandle(): 解析token -> UserContext.set() |
| `interceptor/UserContextInterceptor.java` | 67-78 | afterCompletion(): UserContext.clear() |
| `common/UserContext.java` | 17-90 | ThreadLocal封装，set/getUserId/getPreferredLanguage/clear |
| `config/WebConfig.java` | 38-39 | addInterceptors()注册拦截器到所有路径 |

> **面试可追问**:
> - ThreadLocal为什么可能内存泄漏？→ 如果不clear，应用服务器线程池复用时后续请求会读到脏数据
> - 为什么不直接用Spring Security？→ 当时项目规模小，自定义拦截器更轻量

---

## 4. 管理员模块 — JWT + Cookie拦截器（契合JD：web安全）

> **S**: 后台管理功能需要独立鉴权，管理员和普通用户的权限严格隔离
> **T**: 实现管理员专属的拦截器，只有userStatus=0的管理员才能访问/admin/路径
> **A**: WebConfig中注册AdminInterceptor，拦截/admin/**路径但放行/admin/login，拦截器中从Cookie获取JWT，校验后额外验证user.getUserStatus() == 0
> **R**: 前后台权限隔离，管理员功能安全可控

**代码位置**:
| 文件 | 行号 | 说明 |
|------|------|------|
| `config/WebConfig.java` | 33-35 | AdminInterceptor注册，拦截/admin/**，放行/admin/login |
| `config/WebConfig.java` | 43-58 | AdminInterceptor.preHandle(): Cookie取JWT + 校验userStatus==0 |
| `controller/admin/AdminController.java` | 24-29 | POST /admin/login 管理员登录 |
| `service/impl/AdminServiceImpl.java` | 26-62 | login(): 查user_status=0 + BCrypt校验 + 签发JWT |
| `controller/admin/AdminUserController.java` | 29-52 | GET /admin/user/getUser分页查用户; POST修改用户 |
| `controller/admin/AdminForumController.java` | 22-27 | GET /admin/forum/top 置顶文章 |
| `controller/admin/AdminCarouselController.java` | 36-60 | 轮播图CRUD管理 |

---

## 5. AI聊天 — Dify API + SSE流式响应（契合JD：HTTP协议）

> **S**: 用户需要与AI旅行助手对话，实时看到回复生成过程，而不是等待完整响应
> **T**: 对接Dify AI平台，实现非流式(同步)和流式(SSE)两种聊天模式
> **A**:
> - 使用Apache HttpClient5调用Dify API(v1/chat-messages)，设置response_mode=streaming
> - 非流式：在本地通过BufferedReader逐行读取SSE事件，拼接后一次性返回客户端
> - 流式：创建SseEmitter(30分钟超时)，在独立线程池中逐块读取Dify的SSE数据，通过emitter.send()逐块推送到前端
> - 支持对话上下文：客户端传sessionId则复用会话，不传则Dify自动创建新会话
> - 对AI回复中的<think>标记做后处理，只返回最后一个</think>后的内容
> **R**: 前端实现了打字机效果的AI对话体验

| 文件 | 行号 | 说明 |
|------|------|------|
| `controller/user/ChatController.java` | 36-47 | POST /user/chat/send 非流式 |
| `controller/user/ChatController.java` | 55-65 | POST /user/chat/stream SSE流式，返回SseEmitter |
| `service/impl/ChatServiceImpl.java` | 56-173 | sendMessage(): HttpClient5调用Dify + 逐行读SSE |
| `service/impl/ChatServiceImpl.java` | 177-343 | sendMessageStream(): 异步线程+ SseEmitter逐块推送 |
| `service/impl/ChatServiceImpl.java` | 350-361 | processAiResponseText(): 截取</think>后的内容 |
| `service/impl/ChatServiceImpl.java` | 368-378 | isValidUUID(): 校验sessionId格式 |
| `entity/dto/ChatMessageDTO.java` | 15-27 | 消息DTO: message + sessionId |
| `entity/vo/ChatResponseVO.java` | — | SSE块响应VO: message/chunkId/isLastChunk等 |

> **面试可追问**:
> - 为什么不用WebSocket？→ SSE天然兼容HTTP/1.1，前端用EventSource API即可，不需要额外库；而且SSE是单向的（服务端推），符合AI回复场景
> - SseEmitter超时怎么处理？→ 30分钟超时，onTimeout()日志告警，用户可重新发送请求
> - Dify API调用失败怎么办？→ 捕获IOException，返回"AI服务暂时不可用"给用户，避免前端白屏

---

## 6. AI旅行计划生成 — Dify Workflow + 异步线程（契合JD：HTTP协议、多线程）

> **S**: AI生成旅行计划耗时较长(5-30秒)，不能阻塞用户请求；且需要让Dify Workflow按用户的出行时间和需求自动规划行程
> **T**: 实现提交后立即返回、后台异步生成、用户稍后查看结果的非阻塞设计
> **A**:
> - 控制器接收TravelPlanDTO（标题+需求+起止时间），调用createTravelPlan()
> - Service层使用内部类AsyncCreateTravelPlan extends Thread启动独立线程
> - 异步线程中通过HttpClient5调用Dify Workflows API (v1/workflows/run)，传入用户需求文本
> - 解析Workflow返回的data.outputs.result字段，转化为TravelPlan实体保存到数据库
> - 支持JWT解析获取用户身份，确保计划归属正确
> **R**: 用户提交后立刻收到"任务已提交，请稍后查看结果"，AI生成在后台完成

| 文件 | 行号 | 说明 |
|------|------|------|
| `controller/user/UserTravelPlanController.java` | 34-52 | POST /user/plan/create 创建旅行计划 |
| `controller/user/UserTravelPlanController.java` | 55-72 | GET /user/plan/list 获取用户所有计划 |
| `controller/user/UserTravelPlanController.java` | 75-94 | GET /user/plan/{planId} 获取计划详情 |
| `service/impl/TravelPlanServiceImpl.java` | 55-79 | createTravelPlan(): 提取token + 启动异步线程 |
| `service/impl/TravelPlanServiceImpl.java` | 148-264 | AsyncCreateTravelPlan.run(): Dify Workflow API + 保存到库 |
| `service/impl/TravelPlanServiceImpl.java` | 82-117 | getUserTravelPlans(): MyBatis-Plus条件查询 |
| `service/impl/TravelPlanServiceImpl.java` | 120-146 | getTravelPlanById(): 归属权限校验 |
| `entity/dto/TravelPlanDTO.java` | 17-36 | 请求DTO: title + text(需求) + startTime + endTime |

> **面试可追问**:
> - 为什么不使用@Async注解？→ 当时对Spring异步配置不熟，直接用Thread更直观。但更好的做法是用@Async+ThreadPoolTaskExecutor，可以利用线程池管理和异常处理
> - 用户如何拿到异步完成的结果？→ 前端轮询/user/plan/list接口，生成完毕后会展示在列表中
> - 异步线程中怎么获取用户身份？→ 主线程将JWT token传进去，异步线程通过JWTUtil.getUser()解析（第166行），因为新的线程拿不到父线程的ThreadLocal

---

## 7. 天气Token — EdDSA JWT签名（契合JD：HTTP协议、web安全）

> **S**: 前端需要调用第三方天气API（如和风天气），API要求用EdDSA算法签名的JWT进行身份认证
> **T**: 生成符合和风天气规范的EdDSA签名JWT token，供前端获取天气数据
> **A**:
> - 使用Java Security API加载PKCS8格式的Ed25519私钥
> - 通过Jwts.builder().signWith(privateKey, Jwts.SIG.EdDSA)签发生成JWT
> - payload包含: iat(签发时间-30s), exp(到期时间+900s/15分钟), sub(项目ID)
> - header包含: kid(凭证ID), alg(EdDSA)
> **R**: 前端每隔15分钟调用/weather/refresh获取新token，成功对接天气API

| 文件 | 行号 | 说明 |
|------|------|------|
| `controller/user/UserWeatherController.java` | 23-27 | GET /weather/refresh 刷新天气token |
| `service/WeatherUtil.java` | 26-52 | createToken(): EdDSA私钥加载 + JWT签名 |
| `service/WeatherUtil.java` | 18-24 | 私钥 + project_id + credential_id常量 |

> **面试可追问**:
> - 为什么用EdDSA而不是RSA/ECDSA？→ EdDSA (Ed25519) 签名更小(64字节)、性能更好，且和风天气强制要求EdDSA
> - 前端为什么不直接调我们的天气api？→ 天气数据由第三方提供，我们只负责签发认证token，前端直接和第三方交互，减轻服务器压力

---

## 8. 城市信息查询 — 城市过滤机制（契合JD：关系数据库/SQL优化）

> **S**: 系统只支持特定城市的旅游信息服务（如北京、上海、东京等），需要在前端选择环节过滤掉不支持的
> **T**: 实现城市数据库存储和支持城市白名单过滤
> **A**:
> - city_info表存储城市名+信息，CityInfoMapper自定义SQL查询
> - SupportCityFilterConfig在启动时自动加载全部支持城市列表到内存Bean
> - CityInfoController查询时先校验城市是否在白名单中，不在则返回"不支持的城市"
> **R**: 前端通过/city/supported接口获取城市列表，输入框可做自动提示

| 文件 | 行号 | 说明 |
|------|------|------|
| `controller/CityInfoController.java` | 28-41 | GET /city/info?city_name= 查询城市信息 + 白名单校验 |
| `controller/CityInfoController.java` | 38-41 | GET /city/supported 获取所有支持城市列表 |
| `service/impl/CityInfoServiceImpl.java` | 22-37 | getAllSupportedCities() + 按名称查询 |
| `config/SupportCityFilterConfig.java` | 15-25 | @Bean加载支持城市列表到内存 |
| `mapper/CityInfoMapper.xml` | 4-7 | SELECT city_name FROM city_info |
| `entity/po/CityInfo.java` | — | city_info表PO |

---

## 9. 论坛社区 — 文章CRUD + 评论 + 点赞（契合JD：关系数据库）

> **S**: 用户需要交流旅游攻略和体验的平台，支持发帖、评论、点赞和置顶功能
> **T**: 实现完整的论坛社区CRUD接口，含多表联查
> **A**:
> - 使用MyBatis-Plus的BaseMapper进行单表操作，自定义Mapper XML实现复杂联查
> - 文章列表使用LEFT JOIN联查user表获取作者名和头像
> - 评论接口同样LEFT JOIN联查user表展示评论者信息
> - 点赞使用synchronized关键字保证原子性
> - 文章发布时图片做base64转存服务器
> **R**: 社区模块上线，支持用户发帖、评论互动和点赞

| 文件 | 行号 | 说明 |
|------|------|------|
| `controller/user/UserForumController.java` | 53-65 | POST /user/forum/article 发布文章 |
| `controller/user/UserForumController.java` | 71-75 | GET /user/forum/article 获取所有文章 |
| `controller/user/UserForumController.java` | 84-103 | DELETE /user/forum/article 删除文章(权限校验) |
| `controller/user/UserForumController.java` | 110-117 | GET /user/forum/like 点赞文章 |
| `controller/user/UserForumController.java` | 124-136 | POST /user/forum/comment 发布评论 |
| `controller/user/UserForumController.java` | 143-151 | GET /user/forum/comment 获取文章评论 |
| `service/impl/ForumVoService.java` | 22-25 | getAllArticle() 调用自定义Mapper |
| `service/impl/UserArticleServiceImpl.java` | 28-31 | insert(): base64转存图片 |
| `service/impl/UserArticleServiceImpl.java` | 34-42 | delete(): 校验作者身份 |
| `service/impl/UserArticleServiceImpl.java` | 45-54 | like(): synchronized + 自增点赞数 |
| `service/impl/UserArticleServiceImpl.java` | 57-67 | top(): 管理员置顶操作 |
| `mapper/ForumVoMapper.xml` | 7-9 | LEFT JOIN联查user表获取作者 |
| `mapper/CommentVoMapper.xml` | 7-9 | LEFT JOIN联查user表获取评论者 |

> **面试可追问**:
> - synchronized保证点赞原子性在高并发下有性能问题吗？→ 是的，更好的方案是用Redis incr或MySQL UPDATE forum_article SET like_count = like_count + 1 (数据库行锁)
> - 文章删除的权限控制逻辑？→ QueryWrapper同时匹配article_id和username，如果不匹配selectCount返回0则不允许删除（第39行）

---

## 10. 定时旅行提醒 — @Scheduled + Dify Workflow（契合JD：游戏状态机/定时器）

> **S**: 用户在旅行期间需要每日收到当日行程提醒（如"第3天：参观故宫，注意保暖"）
> **T**: 每天早上8点，为所有正在进行中的旅行计划自动生成并保存当日的AI个性化提醒
> **A**:
> - 使用Spring @Scheduled(cron = "0 0 8 * * ?")配置每天8点执行的定时任务
> - TravelTask定时扫描所有旅行计划，过滤出已开始但未结束的记录
> - 计算当前是旅行的第几天(ChronoUnit.DAYS.between)，连同计划JSON和用户语言偏好传给Dify Workflow
> - Dify Workflow返回生成的当日提醒文本，保存到remind表
> - 用户通过/user/remind/list?date=接口按日期查询提醒
> **R**: 每天8点自动生成当日出行提醒，用户第二天打开就能看到

| 文件 | 行号 | 说明 |
|------|------|------|
| `task/TravelTask.java` | 53-111 | @Scheduled每天8点 + 遍历所有旅行计划 + 过滤时间范围 |
| `task/TravelTask.java` | 152-226 | createRemind(): 计算是第几天 + Dify Workflow API调用 |
| `task/TravelTask.java` | 119-142 | saveRemindToDatabase(): 保存提醒到remind表 |
| `controller/user/UserRemindController.java` | 46-84 | GET /user/remind/list?date= 查询用户当天提醒 |
| `entity/po/Remind.java` | — | remind表PO: userId, content, time |

> **面试可追问**:
> - 如果定时任务执行期间服务器重启了怎么办？→ 默认@Scheduled不会补偿丢失的执行，可以结合分布式调度框架如XXL-JOB做失败重试
> - 大量旅行计划时会不会超时？→ 目前是单线程串行处理（第62-110行for循环），如果计划很多，可以考虑并行处理或分批处理

---

## 11. 轮播图管理 — 分页查询 + base64转存

> **S**: 首页需要轮播图展示热门旅游目的地，管理员需要能上传和管理
> **T**: 实现轮播图的上传、分页查询、按活跃状态筛选
> **A**:
> - CarouselServiceImpl分页查询和活跃筛选
> - 管理员上传时base64图片数据转存为服务器文件
> - 前端接口只返回is_active=1的轮播图
> **R**: 首页轮播展示和后台管理功能完整

| 文件 | 行号 | 说明 |
|------|------|------|
| `controller/user/UserCarouselController.java` | 24-27 | GET /user/carousels 获取活跃轮播图 |
| `controller/admin/AdminCarouselController.java` | 36-41 | GET /admin/carousel/list 所有轮播图 |
| `controller/admin/AdminCarouselController.java` | 44-51 | GET /admin/carousel/page 分页查询 |
| `controller/admin/AdminCarouselController.java` | 54-60 | POST /admin/carousel/carouselUpload 上传 |
| `service/impl/CarouselServiceImpl.java` | 31-35 | getActiveCarousels(): is_active=1条件 |
| `service/impl/CarouselServiceImpl.java` | 43-60 | getCarouselsByPage(): MyBatis-Plus分页 |
| `entity/po/Carousel.java` | 46-58 | Carousel(dto): base64转图片构造函数 |

---

## 12. 全局异常处理 + 统一响应（契合JD：web框架）

> **S**: 不同层抛出不同类型的异常，前端需要统一的JSON响应格式
> **T**: 实现全局异常拦截和统一响应封装
> **A**:
> - @RestControllerAdvice全局捕获BusinessException、UserException、MethodArgumentNotValidException、CompletionException、通用Exception
> - 定义Result<T>统一响应体：code + message + data
> **R**: 所有接口返回{"code":200, "message":"success", "data":...}，前端统一解析

| 文件 | 行号 | 说明 |
|------|------|------|
| `handler/GlobalExceptionHandler.java` | 18-56 | 5种异常的统一处理 |
| `result/Result.java` | — | 统一响应体 code+message+data |
| `result/ResultCode.java` | — | 错误码枚举 |
| `exception/BusinessException.java` | — | 业务异常，带code+message |
| `exception/UserException.java` | — | 用户异常 |

---

## 13. CORS跨域处理（契合JD：HTTP协议/web安全）

> **S**: 前端(Vue/React)和后端(8020端口)不同源，浏览器会拦截跨域请求
> **T**: 配置跨域资源共享
> **A**: OncePerRequestFilter实现，所有请求添加Access-Control-Allow-Origin: *
> **R**: 前端跨域请求正常

| 文件 | 行号 | 说明 |
|------|------|------|
| `config/Response.java` | 20-24 | CORS头设置 |

---

## 14. 技术难点与解决方案（汇总）

### 难点1: ThreadLocal跨线程丢失
- 问题: 异步线程(AsyncCreateTravelPlan)拿不到父线程的UserContext
- 解决: 显式将JWT token通过参数传入异步线程，用JWTUtil.getUser(token)重新解析用户

### 难点2: SSE流式数据解析
- 问题: Dify的SSE响应包含多种事件类型(data:/[DONE])，且AI回复中可能有<think>标记需要过滤
- 解决: 逐行读SSE流，data:前缀行才解析，[DONE]标记结束，最后用processAiResponseText截取</think>后的内容

### 难点3: Dify Workflow响应格式不统一
- 问题: Dify Workflow API有时返回data.outputs.result，有时返回data.outputs.text，有时没有outputs
- 解决: 多级fallback解析逻辑（第199-225行）：优先取result→其次text→最后存完整响应

### 难点4: 点赞并发安全
- 问题: 多个用户同时点赞可能导致计数丢失
- 解决: 目前用synchronized方法保证原子性；更好的方案是MySQL原子更新 UPDATE SET like_count = like_count + 1，或Redis incr

---

## 15. 可以深化的方向（给面试官的后续话术）

如果面试官问"这个项目有什么可以改进的"，可以回答：

1. **缓存层** — 城市信息、轮播图等读多写少的数据可以用Redis缓存，减少数据库查询
2. **连接池优化** — 可以复用HttpClient连接池（目前每次请求new一个CloseableHttpClient）
3. **分布式定时任务** — 单机@Scheduled不适合多实例部署，可用XXL-JOB或Quartz集群
4. **分库分表** — 论坛文章和评论量大的话需要分表，考虑ShardingSphere
5. **异步线程池** — 将new Thread()替换为@Async+ThreadPoolTaskExecutor，统一管理线程资源
6. **DTO/VO分离** — 目前部分转换用BeanUtils.copyProperties，可引入MapStruct编译期生成
7. **WebSocket推送** — AI聊天可以用WebSocket替代SSE，支持双向通信
8. **单元测试** — 当前缺少单元测试覆盖率（只有一个空测试类），可以加JUnit 5 + Mockito
