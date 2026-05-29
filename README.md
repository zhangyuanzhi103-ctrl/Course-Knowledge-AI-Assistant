# 课程资料智能问答系统

## 一、项目简介

课程资料智能问答系统是一个基于 Spring Boot + 大模型 + RAG + Redis 的后端项目，主要用于解决课程资料检索和智能问答问题。

用户可以上传课程资料文档，系统会将文档内容保存到知识库中。当用户提出问题时，系统会先从知识库中检索相关内容，再结合大模型生成回答，从而实现基于课程资料的智能问答。

本项目适合作为 Java 后端方向的 AI 应用开发项目，可用于课程设计、项目实训、毕业设计或简历项目展示。

---

## 二、技术栈

### 后端技术

- Java 21
- Spring Boot 3.5.14
- Spring MVC
- MyBatis
- MySQL
- Redis
- Docker
- Lombok
- AOP
- Validation
- Hutool
- Fastjson2

### AI 能力

- 大模型 API 调用
- RAG 检索增强生成
- 文档切片与相关度召回
- 知识库问答
- 上下文拼接优化

### 前端技术

- HTML
- CSS
- JavaScript
- Fetch API

---

## 三、核心功能

### 1. AI 单轮问答

用户输入普通问题，系统调用大模型接口生成回答。

### 2. 多轮问答

系统支持维护上下文消息，实现连续对话。

### 3. 文件问答

用户上传课程资料文件后，可以直接针对文件内容进行提问。

### 4. 知识库管理

支持课程资料上传、查询文档列表、删除文档等功能。

### 5. 知识库问答

系统会从数据库中的课程资料中检索相关内容，再结合大模型生成答案。

当前检索流程：

1. 将 txt 文档按段落、换行和句子切分为小片段。
2. 对用户问题进行轻量分词，兼容中文短语和英文/数字关键词。
3. 对每个片段计算相关度分数，召回 TopK 片段。
4. 将片段来源、相关度和内容拼接到 Prompt 中，再交给大模型回答。

### 6. 问答记录保存

系统会保存用户的问题、AI 回答、问答类型、耗时等信息。

### 7. Redis 缓存优化

针对知识库问答结果进行 Redis 缓存，重复问题可以直接从缓存中返回，提高响应速度。

### 8. AOP 接口日志

通过 AOP 统一记录接口访问日志，包括请求方式、请求地址、调用方法、耗时和返回结果。

### 9. 统一返回结果

所有接口统一使用 Result 返回，提升前后端交互规范性。

### 10. 统一异常处理

通过全局异常处理器统一处理参数异常、业务异常和系统异常，提高系统稳定性。

---

## 四、项目亮点

1. 使用 Spring Boot 构建后端服务，采用 Controller、Service、Mapper 分层架构，结构清晰。
2. 接入大模型 API，实现基础 AI 问答能力。
3. 使用 RAG 思路解决大模型无法直接读取课程资料的问题。
4. 支持知识库文档上传、检索、问答和管理。
5. 使用 Redis 对高频知识库问答进行缓存优化，提高重复问题响应速度。
6. 使用 AOP 实现接口日志记录，便于后期排查问题。
7. 使用统一返回结果和统一异常处理，提高接口规范性和系统稳定性。
8. 提供前端演示页面，方便展示项目功能。

---

## 五、运行前配置

大模型密钥不要硬编码在 `application.yml` 中，建议使用环境变量：

```powershell
$env:DEEPSEEK_API_KEY="你的 DeepSeek API Key"
```

默认大模型配置：

```yaml
ai:
  base-url: https://api.deepseek.com/v1/chat/completions
  model: deepseek-v4-flash
```

如果需要切换模型或代理地址，可配置：

```powershell
$env:DEEPSEEK_MODEL="deepseek-v4-pro"
$env:DEEPSEEK_BASE_URL="https://api.deepseek.com/v1/chat/completions"
```

---

## 六、项目结构

```text
src/main/java/com/example/aiqa
├── aspect              # AOP 日志切面
├── common              # 通用返回结果
├── config              # 配置类
├── controller          # 控制层
├── dto                 # 请求参数对象
├── entity              # 实体类
├── exception           # 自定义异常与全局异常处理
├── mapper              # MyBatis 数据访问层
├── service             # 业务逻辑层
└── AiDemoApplication   # 项目启动类
