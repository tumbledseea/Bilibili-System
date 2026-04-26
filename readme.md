# Bilibili Review System

> 基于 Spring Boot、Vue 3 / uni-app、MySQL 和 Python 的 B 站评论舆情分析系统。

本项目围绕 B 站视频与评论数据，完成数据采集、清洗入库、后端统计分析、前端可视化展示等流程，支持视频分析、评论分析、情感统计、IP 地域分布、热门标签、关键词共现和 LDA 主题分析等功能。

## 目录

- [项目简介](#项目简介)
- [功能展示](#功能展示)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [数据库初始化](#数据库初始化)
- [后端配置与启动](#后端配置与启动)
- [前端安装与启动](#前端安装与启动)
- [Python 爬虫与数据处理](#python-爬虫与数据处理)
- [后端接口说明](#后端接口说明)
- [数据模型说明](#数据模型说明)

## 项目简介

系统由三部分组成：

| 模块 | 目录 | 说明 |
| --- | --- | --- |
| 后端服务 | `backbone` | Spring Boot 后端，负责用户登录注册、视频统计、评论统计、情感分析、LDA 调用等接口 |
| 前端页面 | `Bilibili System` | uni-app / Vue 前端，负责数据可视化和用户交互 |
| 数据采集 | `spider` | Python 爬虫和入库脚本，负责抓取 B 站视频与评论数据并写入 MySQL |

核心能力包括：

- 用户注册与登录：基于 `users` 表完成简单账号注册、登录。
- 仪表盘统计：展示视频总量、点赞最高 UP 主、评论活跃地区、视频发布时间趋势、分区分布、评论时间分布和评论词云。
- 视频分析：支持视频分页检索、排序、发布时间趋势、分区分布、热门标签统计、标签词云，以及播放、点赞、弹幕、评论、收藏等指标统计。
- 评论分析：支持评论分页检索、关键词过滤、排序、评论词云、评论时间趋势、点赞与情感趋势。
- 情感分析：统计正面、中性、负面评论占比，展示分区情感分布、情感趋势和不同情感类型的词云。
- IP 地域分析：按评论 IP 属地统计评论量和情感分布，并在中国地图上按地区展示评论数量。
- 关键词洞察：基于 TF-IDF 计算关键词权重，并展示关键词共现网络。
- LDA 主题分析：后端调用 Python 脚本对评论文本进行主题建模，并通过静态 HTML 展示主题分析结果。
- 数据采集脚本：`spider` 目录提供 B 站视频 URL 抓取、评论抓取和 MySQL 入库脚本。

## 功能展示

### 仪表盘

展示系统核心指标、视频趋势、分区分布、评论趋势和评论词云。

![仪表盘统计](img/static.png)

### 视频分析

展示视频列表、播放量、点赞量、弹幕数、评论数、收藏数等指标。

![视频分析](img/video.png)

### 评论分析

支持评论分页、关键词检索、排序和评论内容统计分析。

![评论分析](img/image-2.png)

### 情感分析

展示正面、中性、负面评论占比，以及情感趋势和分布情况。

![情感分析](img/senti.png)

### IP 地域分析

按照评论 IP 属地统计各地区评论数量，并展示地区情感分布。

![IP 地域分析](img/image-3.png)

### 关键词洞察

展示关键词权重、关键词共现网络等评论文本洞察结果。

![关键词洞察](img/image-4.png)

### LDA 主题分析

对评论文本进行 LDA 主题建模，并展示主题关键词和可视化结果。

![LDA 主题分析](img/image-5.png)

![LDA 可视化结果](img/image-6.png)

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.2.3、Spring Web、Spring Data JPA、MySQL Connector/J |
| 文本处理 | Jieba Analysis、HanLP、Python LDA 脚本 |
| 前端 | Vue 3、uni-app、Vite、Element Plus、ECharts、echarts-wordcloud |
| 数据库 | MySQL 8.x |
| 爬虫与数据处理 | Python、requests、pandas、pymysql、SQLAlchemy、openpyxl |

## 项目结构

```text
bilibili Review System/
├─ backbone/                         # Spring Boot 后端
│  ├─ pom.xml
│  ├─ src/main/java/
│  │  ├─ com/bilibili_review/backbone/
│  │  │  ├─ controller/              # REST API 控制器
│  │  │  ├─ service/                 # 业务分析逻辑
│  │  │  ├─ repository/              # JPA Repository
│  │  │  ├─ entity/                  # comments、videos、users 实体
│  │  │  └─ model/                   # LDA 返回模型
│  │  └─ com/bilibili/config/        # 静态资源映射配置
│  ├─ src/main/python/               # LDA Python 脚本
│  └─ src/main/resources/
│     ├─ application.properties      # 数据库、端口、Python 路径配置
│     └─ static/                     # 停用词、LDA 可视化 HTML
├─ Bilibili System/                  # uni-app 前端
│  ├─ package.json
│  ├─ vite.config.js
│  └─ src/
│     ├─ pages/                      # 登录、仪表盘、评论、视频、情感、LDA 等页面
│     ├─ static/
│     ├─ assets/
│     └─ utils/                      # 前端侧保留的数据处理脚本和示例数据
├─ spider/                           # 独立爬虫与入库脚本
│  ├─ 1spider_urls.py                # 抓取视频列表
│  ├─ 2spider_comments.py            # 抓取评论
│  ├─ 3save_to_sql.py                # 保存到 MySQL
│  ├─ requirements.txt               # Python 依赖
│  └─ 词库/、评论/、*.xlsx           # 词库和样例数据
├─ img/                              # README 截图资源
├─ bilibili_review.sql               # MySQL 建表和样例数据
└─ readme.md
```

## 环境要求

建议使用以下版本或兼容版本：

| 环境 | 建议版本 |
| --- | --- |
| JDK | 17 或 21 |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.x |
| Python | 3.9+ |

推荐开发工具：

- IntelliJ IDEA：后端项目开发与启动
- VS Code：前端和 Python 脚本编辑
- Navicat / DataGrip：MySQL 数据库导入和查看

## 数据库初始化

### 1. 创建数据库

```sql
CREATE DATABASE bilibili_review
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
```

### 2. 导入 SQL 文件

使用 Navicat、DataGrip 或其他 MySQL 客户端导入根目录下的：

```text
bilibili_review.sql
```

### 3. 检查核心表

导入完成后应包含以下表：

| 表名 | 说明 |
| --- | --- |
| `users` | 登录与注册用户 |
| `videos` | 视频基础信息、播放量、点赞数、弹幕数、收藏数、发布时间等 |
| `comments` | 评论内容、评论作者、评论时间、IP 属地、点赞数、情感分数、情感类别等 |

## 后端配置与启动

后端目录：

```text
backbone
```

### 1. 修改本地配置

打开：

```text
backbone/src/main/resources/application.properties
```

按本机环境修改数据库账号、密码和 Python 路径：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bilibili_review?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=你的数据库密码

python.executable.path=D:\master\web\bilibili Review System\.venv\Scripts\python.exe
```

`python.executable.path` 用于 LDA 接口调用：

```text
backbone/src/main/python/lda_model.py
```

请改成本机真实 Python 可执行文件路径，例如：

```properties
python.executable.path=C:\\Users\\你的用户名\\anaconda3\\python.exe
```

### 2. 启动后端

使用 IntelliJ IDEA 打开 `backbone/pom.xml`，等待 Maven 依赖加载完成后，运行 Spring Boot 启动类。

启动成功后，接口基础地址为：

```text
http://localhost:8080
```

可访问以下接口验证后端是否正常：

```text
http://localhost:8080/api/statistics/dashboard
http://localhost:8080/api/video-analysis/analysis
http://localhost:8080/api/comment-analysis/analysis
```

## 前端安装与启动

前端目录：

```text
Bilibili System
```

由于目录名中包含空格，PowerShell 中需要使用英文双引号：

```powershell
cd "Bilibili System"
npm install
npm run dev:h5
```

启动后，终端会输出本地访问地址，通常类似：

```text
http://localhost:5173
```

### 页面说明

前端页面位于：

```text
Bilibili System/src/pages
```

| 页面 | 说明 |
| --- | --- |
| `login.vue` | 登录 |
| `register.vue` | 注册 |
| `dashboard.vue` | 仪表盘 |
| `comment.vue` | 评论列表与评论分析 |
| `video.vue` | 视频列表 |
| `videoanalysis.vue` | 视频指标分析 |
| `hottag.vue` | 热门标签分析 |
| `sentistat.vue` | 情感统计 |
| `sentinsight.vue` | 情感洞察与关键词分析 |
| `ipanalysis.vue` | IP 属地分析 |
| `lda.vue` | LDA 主题分析 |

## Python 爬虫与数据处理

独立脚本位于：

```text
spider
```

前端 `src/utils` 中也保留了一份相近脚本，建议以根目录下的 `spider` 作为数据采集入口。

### 1. 安装依赖

在项目根目录执行：

```powershell
python -m venv .venv
.\.venv\Scripts\activate
pip install -r spider/requirements.txt
```

如果 `lda_model.py` 使用了其他包，请按报错继续安装。

### 2. 脚本用途

| 脚本 | 用途 |
| --- | --- |
| `1spider_urls.py` | 按关键词搜索 B 站视频并导出 Excel |
| `2spider_comments.py` | 根据视频 URL / BV 号抓取评论 |
| `3save_to_sql.py` | 清洗评论和视频数据并写入 MySQL |
| `asd.py` | 辅助处理脚本，具体以脚本内容为准 |

### 3. 运行顺序

```powershell
python spider/1spider_urls.py
python spider/2spider_comments.py
python spider/3save_to_sql.py
```

运行前需要检查脚本中的 MySQL 连接参数：

```python
host = 'localhost'
user = 'root'
password = os.getenv('MYSQL_PASSWORD', '')
database = 'bilibili_review'
```

请把密码改为本机数据库密码。

> 爬虫脚本中包含 B 站 Cookie、请求头和反爬等待逻辑。实际使用时需要替换为自己的有效 Cookie，并遵守目标网站的 robots、频率限制和数据使用规范。

## 后端接口说明

### 用户接口

基础路径：

```text
/api/users
```

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/users/login` | 用户登录 |
| POST | `/api/users/register` | 用户注册 |

### 仪表盘接口

基础路径：

```text
/api/statistics
```

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/statistics/dashboard` | 获取视频总量、点赞最高 UP 主、活跃地区等概览数据 |

### 视频分析接口

基础路径：

```text
/api/video-analysis
```

| 方法 | 路径 | 参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/analysis` | 无 | 视频总量、最高点赞视频、最高点赞 UP 主 |
| GET | `/videos` | `page`、`size`、`keyword`、`sort` | 视频分页列表 |
| GET | `/time-trend` | `period=daily/monthly/yearly`、`limit` | 视频发布时间趋势 |
| GET | `/category-distribution` | 无 | 视频分区分布 |
| GET | `/hottags_table` | `page`、`size`、`keyword`、`sort` | 热门标签表格数据 |
| GET | `/hottags_stat` | 无 | 标签总量、最热门标签、平均热度 |
| GET | `/hottag_wordcloud` | 无 | 热门标签词云 |
| GET | `/video_stats` | 无 | 视频播放、点赞、弹幕、评论、收藏等统计 |

示例：

```text
GET http://localhost:8080/api/video-analysis/videos?page=0&size=10&keyword=财经&sort=publishTime,desc
```

### 评论分析接口

基础路径：

```text
/api/comment-analysis
```

| 方法 | 路径 | 参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/analysis` | 无 | 评论总量、作者统计、时间分布、内容长度、点赞统计、最新评论 |
| GET | `/comments` | `page`、`size`、`keyword`、`sort` | 评论分页列表 |
| GET | `/commentTime` | 无 | 按日期统计评论数量 |
| GET | `/CommentWordCloud` | `topN` | 评论内容词云 |
| GET | `/getsentimentStats` | 无 | 正面、中性、负面评论占比 |
| GET | `/getsentimentTrend` | 无 | 热门评论点赞与情感趋势 |
| GET | `/getIPData` | 无 | IP 属地评论量与情感分布 |
| GET | `/ALLSentiTend` | 无 | 全量评论情感趋势 |
| GET | `/getsentimentDistribution` | 无 | 不同视频分区的情感分布 |
| GET | `/getwordweights` | 无 | 关键词及权重 |
| GET | `/getKeywordCoOccurrence` | 无 | 关键词共现网络 |
| GET | `/getPositiveWordCloud` | 无 | 正面评论词云 |
| GET | `/getNegativeWordCloud` | 无 | 负面评论词云 |
| GET | `/getNeutralWordCloud` | 无 | 中性评论词云 |
| GET | `/getUserSentimentActivity` | 无 | 用户活跃度与情感倾向 |
| GET | `/predictLDA` | `numTopics` | 调用 Python 进行 LDA 主题分析 |
| GET | `/lda_vis.html` | 无 | 访问静态 LDA 可视化页面 |

示例：

```text
GET http://localhost:8080/api/comment-analysis/comments?page=0&size=10&keyword=美国&sort=commentTime,desc
GET http://localhost:8080/api/comment-analysis/CommentWordCloud?topN=100
GET http://localhost:8080/api/comment-analysis/predictLDA?numTopics=4
```

## 数据模型说明

### `videos`

| 字段 | 说明 |
| --- | --- |
| `id` | 主键 |
| `title` | 视频标题 |
| `tags` | 视频标签 |
| `category` | 视频分区 |
| `author` | UP 主 |
| `author_id` | UP 主 ID |
| `description` | 视频描述 |
| `publish_time` | 发布时间 |
| `send_time` | 投稿时间 |
| `url` | 视频链接 |
| `view_count` | 播放量 |
| `danmu_count` | 弹幕数 |
| `comment_count` | 评论数 |
| `favorite_count` | 收藏数 |
| `like_count` | 点赞数 |
| `score` | 评分或排序分 |
| `duration` | 视频时长 |
| `aid` | B 站 aid |
| `bvid` | B 站 bvid |

### `comments`

| 字段 | 说明 |
| --- | --- |
| `id` | 主键 |
| `video_title` | 所属视频标题 |
| `video_tags` | 所属视频标签 |
| `video_category` | 所属视频分区 |
| `video_link` | 所属视频链接 |
| `comment_author` | 评论作者 |
| `comment_time` | 评论时间 |
| `ip_location` | IP 属地 |
| `like_count` | 评论点赞数 |
| `comment_content` | 评论内容 |
| `sentiment` | 情感分数 |
| `sentiment_category` | 情感类别 |

### `users`

| 字段 | 说明 |
| --- | --- |
| `id` | 主键 |
| `username` | 用户名 |
| `password` | 密码 |
