# 课程资料智能问答系统接口文档

## 一、统一返回格式

系统所有接口统一返回如下格式：

```json
{
  "code": 1,
  "message": "success",
  "data": {}
}
```

字段说明：

| 字段 | 类型 | 说明 |
|---|---|---|
| code | Integer | 状态码，1 表示成功，0 表示失败 |
| message | String | 返回提示信息 |
| data | Object | 返回数据 |

成功示例：

```json
{
  "code": 1,
  "message": "success",
  "data": "回答内容"
}
```

失败示例：

```json
{
  "code": 0,
  "message": "问题不能为空",
  "data": null
}
```

---

## 二、AI 单轮问答接口

### 1. 接口说明

普通 AI 问答接口，用户输入问题，系统调用大模型返回回答。

### 2. 请求地址

```http
POST /ai/chat
```

### 3. 请求参数

```json
{
  "question": "什么是 RAG？"
}
```

### 4. 参数说明

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| question | String | 是 | 用户问题 |

### 5. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "RAG 是检索增强生成，指先从知识库中检索相关资料，再结合大模型生成回答。"
}
```

### 6. 失败示例

```json
{
  "code": 0,
  "message": "问题不能为空",
  "data": null
}
```

---

## 三、文档问答接口

### 1. 接口说明

用户直接传入资料内容和问题，系统根据资料内容进行回答。

### 2. 请求地址

```http
POST /ai/doc-chat
```

### 3. 请求参数

```json
{
  "context": "实验三要求使用 MATLAB 完成决策树分类实验，并提交 Word 格式实验报告。",
  "question": "实验三要提交什么？"
}
```

### 4. 参数说明

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| context | String | 是 | 资料内容 |
| question | String | 是 | 用户问题 |

### 5. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "根据资料内容，实验三需要提交 Word 格式实验报告。"
}
```

### 6. 失败示例

```json
{
  "code": 0,
  "message": "资料内容不能为空",
  "data": null
}
```

---

## 四、文件问答接口

### 1. 接口说明

用户上传文件并输入问题，系统根据文件内容进行问答。

### 2. 请求地址

```http
POST /ai/file-chat
```

### 3. 请求类型

```text
multipart/form-data
```

### 4. 请求参数

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| file | File | 是 | 上传的资料文件 |
| question | String | 是 | 用户问题 |

### 5. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "根据文件内容，实验三需要提交 Word 格式实验报告。"
}
```

### 6. 失败示例

```json
{
  "code": 0,
  "message": "上传文件不能为空",
  "data": null
}
```

---

## 五、上传知识库文档接口

### 1. 接口说明

上传课程资料文件，将文件内容保存到知识库中。

### 2. 请求地址

```http
POST /ai/knowledge/upload
```

### 3. 请求类型

```text
multipart/form-data
```

### 4. 请求参数

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| file | File | 是 | 课程资料文件 |

### 5. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "文档上传成功"
}
```

### 6. 失败示例

```json
{
  "code": 0,
  "message": "上传文件不能为空",
  "data": null
}
```

### 7. 备注

上传文档成功后，系统会清理知识库问答缓存，避免旧答案继续生效。

---

## 六、查询知识库文档列表接口

### 1. 接口说明

查询当前知识库中所有已经上传的文档。

### 2. 请求地址

```http
GET /ai/knowledge/list
```

### 3. 请求参数

无。

### 4. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": [
    {
      "id": 1,
      "fileName": "course.txt",
      "content": "实验三要求使用 MATLAB 完成决策树分类实验，并提交 Word 格式实验报告。",
      "createTime": "2026-05-18T10:30:00"
    }
  ]
}
```

---

## 七、查询知识库文档详情接口

### 1. 接口说明

根据文档 ID 查询某一篇知识库文档详情。

### 2. 请求地址

```http
GET /ai/knowledge/{id}
```

### 3. 路径参数

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | Long | 是 | 文档 ID |

### 4. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": {
    "id": 1,
    "fileName": "course.txt",
    "content": "实验三要求使用 MATLAB 完成决策树分类实验，并提交 Word 格式实验报告。",
    "createTime": "2026-05-18T10:30:00"
  }
}
```

### 5. 失败示例

```json
{
  "code": 0,
  "message": "文档不存在",
  "data": null
}
```

---

## 八、删除知识库文档接口

### 1. 接口说明

根据文档 ID 删除指定知识库文档。删除文档后，系统会清理相关 Redis 缓存，避免旧答案继续生效。

### 2. 请求地址

```http
DELETE /ai/knowledge/{id}
```

### 3. 路径参数

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | Long | 是 | 文档 ID |

### 4. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "文档删除成功"
}
```

### 5. 失败示例

```json
{
  "code": 0,
  "message": "文档不存在",
  "data": null
}
```

---

## 九、知识库问答接口

### 1. 接口说明

系统根据用户问题，从数据库知识库中检索相关资料，再结合大模型生成回答。

该接口是系统核心接口，体现 RAG 检索增强生成流程。

### 2. 请求地址

```http
POST /ai/knowledge/chat
```

### 3. 请求参数

```json
{
  "question": "实验三要提交什么？"
}
```

### 4. 参数说明

| 参数名 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| question | String | 是 | 用户问题 |

### 5. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "根据资料内容，实验三需要提交 Word 格式实验报告。"
}
```

### 6. 没有检索到资料时的返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": "资料中没有找到相关信息。"
}
```

### 7. 失败示例

```json
{
  "code": 0,
  "message": "问题不能为空",
  "data": null
}
```

### 8. 缓存说明

该接口接入 Redis 缓存：

1. 第一次提问时，系统会查询数据库、检索资料、调用大模型；
2. 系统会将问题和回答写入 Redis；
3. 用户再次提出相同问题时，优先从 Redis 返回答案；
4. 上传或删除知识库文档后，系统会清理知识库问答缓存。

---

## 十、查询最近问答记录接口

### 1. 接口说明

查询最近 10 条问答记录。

### 2. 请求地址

```http
GET /ai/records/recent
```

### 3. 请求参数

无。

### 4. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": [
    {
      "id": 1,
      "question": "实验三要提交什么？",
      "answer": "实验三需要提交 Word 格式实验报告。",
      "chatType": "knowledge_chat",
      "durationMs": 2300,
      "createTime": "2026-05-18T10:30:00"
    }
  ]
}
```

---

## 十一、查询全部问答记录接口

### 1. 接口说明

查询系统保存的全部问答记录。

### 2. 请求地址

```http
GET /ai/records
```

### 3. 请求参数

无。

### 4. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": [
    {
      "id": 1,
      "question": "什么是 RAG？",
      "answer": "RAG 是检索增强生成。",
      "chatType": "chat",
      "durationMs": 1800,
      "createTime": "2026-05-18T10:20:00"
    },
    {
      "id": 2,
      "question": "实验三要提交什么？",
      "answer": "实验三需要提交 Word 格式实验报告。",
      "chatType": "knowledge_chat",
      "durationMs": 2300,
      "createTime": "2026-05-18T10:30:00"
    }
  ]
}
```

---

## 十二、项目信息接口

### 1. 接口说明

返回项目名称、技术栈、核心功能和项目亮点，便于前端展示和项目答辩。

### 2. 请求地址

```http
GET /project/info
```

### 3. 请求参数

无。

### 4. 返回示例

```json
{
  "code": 1,
  "message": "success",
  "data": {
    "name": "课程资料智能问答系统",
    "description": "基于 Spring Boot + 大模型 + RAG + Redis 的课程资料智能问答系统",
    "techStack": [
      "Spring Boot",
      "MyBatis",
      "MySQL",
      "Redis",
      "大模型 API",
      "RAG"
    ],
    "features": [
      "支持课程资料上传",
      "支持知识库问答",
      "支持 Redis 缓存",
      "支持 AOP 日志"
    ],
    "highlights": [
      "后端采用分层架构设计",
      "使用 RAG 思路解决课程资料问答问题",
      "通过 Redis 缓存提升重复问题响应速度",
      "通过 AOP 实现接口日志记录"
    ]
  }
}
```

---

## 十三、核心业务流程

### 1. 知识库文档上传流程

```text
用户上传文件
 ↓
Controller 接收 MultipartFile
 ↓
参数校验
 ↓
Service 读取文件内容
 ↓
保存到 MySQL 知识库文档表
 ↓
清理 Redis 知识库问答缓存
 ↓
返回上传结果
```

### 2. 知识库问答流程

```text
用户提问
 ↓
参数校验
 ↓
查询 Redis 缓存
 ↓
缓存命中：直接返回答案
 ↓
缓存未命中：查询 MySQL 知识库文档
 ↓
检索相关资料片段
 ↓
拼接 Prompt
 ↓
调用大模型
 ↓
保存问答记录
 ↓
写入 Redis 缓存
 ↓
返回回答
```

### 3. 删除知识库文档流程

```text
用户传入文档 ID
 ↓
校验文档是否存在
 ↓
删除 MySQL 中的文档记录
 ↓
清理 Redis 知识库问答缓存
 ↓
返回删除结果
```

---

## 十四、异常返回说明

| 场景 | 返回信息 |
|---|---|
| 问题为空 | 问题不能为空 |
| 上传文件为空 | 上传文件不能为空 |
| 文档不存在 | 文档不存在 |
| 知识库为空 | 知识库中暂无文档，请先上传资料 |
| 缺少普通参数 | 请求参数错误：缺少 xxx 参数 |
| 缺少文件参数 | 请求参数错误：缺少 xxx 文件参数 |
| 系统异常 | 系统异常：具体错误信息 |

---

## 十五、接口模块划分

| 模块 | Controller | 说明 |
|---|---|---|
| AI 问答模块 | AiChatController | 负责普通问答、文档问答、文件问答 |
| 知识库模块 | KnowledgeController | 负责知识库上传、列表、详情、删除和知识库问答 |
| 问答记录模块 | ChatRecordController | 负责查询问答记录 |
| 项目信息模块 | ProjectController | 负责返回项目展示信息 |

---

## 十六、项目亮点说明

1. 使用 Spring Boot 构建后端服务，采用 Controller、Service、Mapper 分层架构。
2. 接入大模型 API，实现基础 AI 问答能力。
3. 使用 RAG 思路，将课程资料内容作为上下文传入大模型，提升回答准确性。
4. 支持知识库文档上传、列表查询、详情查看和删除。
5. 支持问答记录保存，记录问题、回答、问答类型和接口耗时。
6. 使用 Redis 对知识库问答结果进行缓存，减少重复问题的大模型调用次数。
7. 上传或删除知识库文档后主动清理缓存，避免旧答案污染。
8. 使用统一返回结果 `Result`，提升前后端交互规范性。
9. 使用 `BusinessException` 和全局异常处理器统一处理业务异常。
10. 使用 Spring AOP 实现接口访问日志记录，便于排查接口耗时和异常问题。