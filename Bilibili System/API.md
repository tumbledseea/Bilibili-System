# B站舆情分析系统 API 文档

## 基础信息
- 基础URL: `http://localhost:3000/api`
- 所有请求和响应均使用 JSON 格式
- 认证方式: JWT Token (在请求头中添加 `Authorization: Bearer <token>`)

## 认证相关接口

### 1. 用户注册
- **URL**: `/auth/register`
- **方法**: POST
- **请求体**:
```json
{
  "username": "string",
  "email": "string",
  "password": "string"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "token": "string",
    "user": {
      "id": "string",
      "username": "string",
      "email": "string"
    }
  }
}
```

### 2. 用户登录
- **URL**: `/auth/login`
- **方法**: POST
- **请求体**:
```json
{
  "username": "string",
  "password": "string"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "string",
    "user": {
      "id": "string",
      "username": "string",
      "email": "string"
    }
  }
}
```

## 数据统计接口

### 1. 获取仪表盘概览数据
- **URL**: `/dashboard/overview`
- **方法**: GET
- **响应**:
```json
{
  "code": 200,
  "data": {
    "totalVideos": "number",
    "topLikedVideo": {
      "title": "string",
      "author": "string",
      "likes": "number"
    },
    "mostActiveCity": "string"
  }
}
```

### 2. 获取视频发布时间趋势
- **URL**: `/dashboard/video-trends`
- **方法**: GET
- **查询参数**:
  - `startDate`: 开始日期 (YYYY-MM-DD)
  - `endDate`: 结束日期 (YYYY-MM-DD)
- **响应**:
```json
{
  "code": 200,
  "data": {
    "dates": ["string"],
    "counts": ["number"]
  }
}
```

### 3. 获取视频分区占比
- **URL**: `/dashboard/video-categories`
- **方法**: GET
- **响应**:
```json
{
  "code": 200,
  "data": [
    {
      "category": "string",
      "count": "number",
      "percentage": "number"
    }
  ]
}
```

### 4. 获取评论用户弹幕词云
- **URL**: `/dashboard/comment-wordcloud`
- **方法**: GET
- **响应**:
```json
{
  "code": 200,
  "data": [
    {
      "text": "string",
      "value": "number"
    }
  ]
}
```

### 5. 获取评论用户活跃时段
- **URL**: `/dashboard/user-activity`
- **方法**: GET
- **响应**:
```json
{
  "code": 200,
  "data": {
    "hours": ["number"],
    "counts": ["number"]
  }
}
```

## 评论分析接口

### 1. 获取评论列表
- **URL**: `/comments`
- **方法**: GET
- **查询参数**:
  - `page`: 页码 (默认: 1)
  - `pageSize`: 每页数量 (默认: 10)
  - `search`: 搜索关键词
  - `sortBy`: 排序字段 (likes, time)
  - `sortOrder`: 排序方式 (asc, desc)
- **响应**:
```json
{
  "code": 200,
  "data": {
    "total": "number",
    "items": [
      {
        "title": "string",
        "tags": ["string"],
        "type": "string",
        "author": "string",
        "time": "string",
        "location": "string",
        "likes": "number",
        "content": "string"
      }
    ]
  }
}
```

### 2. 获取热门评论
- **URL**: `/comments/top`
- **方法**: GET
- **查询参数**:
  - `limit`: 返回数量 (默认: 5)
- **响应**:
```json
{
  "code": 200,
  "data": [
    {
      "user": "string",
      "text": "string",
      "likes": "number"
    }
  ]
}
```

## 错误响应格式
```json
{
  "code": "number",
  "message": "string",
  "errors": [
    {
      "field": "string",
      "message": "string"
    }
  ]
}
```

## 状态码说明
- 200: 请求成功
- 400: 请求参数错误
- 401: 未认证或认证失败
- 403: 权限不足
- 404: 资源不存在
- 500: 服务器内部错误 