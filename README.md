<div align="center">
<img width="125" height="125" src="https://gitee.com/lyc486/legado/raw/main/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="ThothRead"/>
<br>
<h1>ThothRead</h1>
<br>
优雅、沉浸的阅读体验
</div>

## 项目来源

ThothRead 是基于以下开源项目修改而来：

- **[阅读Sigma (legado-E)](https://github.com/Luoyacheng/legado-E)** — 在功能上做了大量增强和扩展
- **[Legado (gedoor/legado)](https://github.com/gedoor/legado)** — 开源阅读项目的基石

ThothRead 继承了上游项目的核心能力，并在此基础上进行定制和优化。

### 主要变更

- 项目重命名为 ThothRead
- （后续修改将在此列出）

---

## 技术架构

### 模块划分

```
ThothRead/
├── app/                    # Android 主应用
│   └── src/main/java/io/legado/app/
│       ├── api/            # HTTP REST + Content Provider API
│       ├── data/           # Room 数据库（实体、DAO、迁移）
│       ├── help/           # 核心辅助层（缓存、备份、WebView 渲染、更新）
│       ├── lib/            # 第三方集成（Cronet、WebDav、WebSocket）
│       ├── model/          # 业务逻辑（书源解析、在线阅读、本地书籍）
│       ├── ui/             # 界面（Activity、Fragment、Widget、Dialog）
│       ├── utils/          # 通用工具类
│       └── web/            # 内置 HTTP 服务（NanoHTTPD）
├── modules/
│   ├── book/               # 电子书解析（EPUB、UMD 格式）
│   ├── rhino/              # JavaScript 引擎封装（书源规则执行沙箱）
│   └── web/                # Web 管理面板（Vue 3 + Element Plus）
└── gradle/                 # 构建配置（Version Catalog）
```

### 技术栈

| 层面 | 技术 |
|------|------|
| **语言** | Kotlin 2.3 + Java |
| **Android** | Material Design、AppCompat、Room 2.7 |
| **网络** | OkHttp 5、Cronet（Chromium 网络栈） |
| **脚本引擎** | Mozilla Rhino 1.8（ClassShutter 沙箱隔离） |
| **HTML 解析** | Jsoup + JsoupXpath + JsonPath |
| **图片** | Glide 5（支持 AVIF、SVG） |
| **视频** | Media3 ExoPlayer + GSY VideoPlayer + 弹幕 |
| **音频** | Media3 ExoPlayer + LyricViewX（歌词同步） |
| **内置服务** | NanoHTTPD（HTTP + WebSocket） |
| **云备份** | WebDAV 协议 |
| **Web 面板** | Vue 3 + Element Plus + Pinia + Vite 5 |
| **构建** | AGP 8.13 + Gradle 8.x + KSP |

---

## 功能

### 核心阅读

- **自定义书源** — 基于规则引擎抓取网页数据，语法简单易懂，内置规则说明
- **书架管理** — 列表/网格视图自由切换，支持分组、排序、自定义封面
- **搜索发现** — 书源规则支持搜索及发现，全部自定义
- **订阅内容（RSS）** — 订阅任意内容，支持订阅源规则
- **替换净化** — 替换规则净化内容，去除广告
- **本地阅读** — 支持 TXT、EPUB、UMD 格式，手动导入和智能扫描
- **阅读定制** — 字体、颜色、背景、行距、段距、加粗、简繁转换
- **翻页模式** — 覆盖、仿真、滑动、滚动等多种翻页效果

### 增强功能

- **音频播放** — TTS 朗读、本地音频文件播放，支持歌词同步显示
- **视频播放** — 在线视频播放 + 弹幕支持
- **书源编辑器** — 内置代码编辑器（Sora Editor），方便调试和编辑书源
- **漫画阅读** — 支持图片/漫画模式阅读
- **WebDAV 备份** — 备份和恢复书源、配置、阅读进度
- **开放 API** — HTTP RESTful API + Android Content Provider API

### JavaScript 规则引擎

书源规则执行基于 Mozilla Rhino 引擎，运行在沙箱环境中：

- **ClassShutter 隔离** — 屏蔽 Runtime、ProcessBuilder、File、反射 API 等 100+ 敏感类
- **指令限制** — 每 10000 条指令检查一次，防止死循环
- **栈深度限制** — 最大解释器栈深度 1000
- **协程集成** — 支持挂起函数和异步操作

---

## 快速开始

### 环境要求

- Android Studio（推荐 Ladybug 或更新版本）
- JDK 17+
- Android SDK API 36
- Gradle 8.x（wrapper 自带）

### Android 构建

```bash
# Debug APK
./gradlew assembleDebug

# Release APK（需配置签名）
./gradlew assembleRelease

# 安装到设备
./gradlew installDebug
```

### Web 面板开发

```bash
cd modules/web

# 安装依赖（需要 pnpm 9+）
pnpm install

# 开发模式
pnpm dev

# 构建生产版本
pnpm build

# 代码检查
pnpm lint:fix
pnpm format
```

---

# API [![](https://img.shields.io/badge/-API-F5F5F5.svg)](#API-)

提供两种方式的 API 供第三方集成，详见 [api.md](api.md)。

### Web API（HTTP）

基于 NanoHTTPD 的内置 HTTP 服务，需要在设置中启用"Web 服务"。

**主要接口：**

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/saveBookSource` | 插入单个书源 |
| POST | `/saveBookSources` | 批量插入书源 |
| GET | `/getBookSources` | 获取所有书源 |
| POST | `/saveRssSources` | 批量插入订阅源 |
| GET | `/getRssSources` | 获取所有订阅源 |
| POST | `/saveBook` | 插入书籍 |
| GET | `/getBookshelf` | 获取书架 |
| GET | `/getChapterList?url=xxx` | 获取章节列表 |
| GET | `/getBookContent?url=xxx&index=1` | 获取章节内容 |
| GET | `/cover?path=xxx` | 获取封面 |
| WS | `/searchBook` | 搜索在线书籍 |
| WS | `/bookSourceDebug` | 调试书源 |

### Content Provider API

通过 Android Content Provider 暴露，需声明 `io.legado.READ_WRITE` 权限。
Provider Host 格式：`{包名}.readerProvider`

### URL Scheme

一键导入：
```
legado://import/{path}?src={url}
```

支持的 path 类型：`bookSource`, `rssSource`, `replaceRule`, `textTocRule`, `httpTTS`, `theme`, `readConfig`, `dictRule`

---

# Other-其他 [![](https://img.shields.io/badge/-Other-F5F5F5.svg)](#Other-其他-)

##### 免责声明

本软件依赖系统 WebView 提供网页访问功能，通过用户自定义的第三方网页书源返回阅读内容，本软件对其返回内容概不负责，亦不承担任何法律责任。任何第三方网页书源均系他人制作或提供，非软件作者，本软件对其合法性概不负责，亦不承担任何法律责任。

任何单位或个人认为第三方网页书源内容可能涉嫌侵犯其信息网络传播权，应及时提出书面权利通知，并提供身份证明、权属证明及详细侵权情况证明。本软件在收到上述法律文件后，将会依法尽快屏蔽相关内容。

##### 相关资源
* [书源规则教程](https://mgz0227.github.io/The-tutorial-of-Legado/)
* [帮助文档](/app/src/main/assets/web/help/md/appHelp.md)

<a href="#readme">
    <img src="https://img.shields.io/badge/-返回顶部-orange.svg" alt="#" align="right">
</a>

# Dependencies-依赖 [![](https://img.shields.io/badge/-Dependencies-F5F5F5.svg)](#Dependencies-依赖-)

### Android 端

| 库 | 用途 |
|----|------|
| OkHttp 5 | HTTP 客户端 |
| Jsoup + JsoupXpath | HTML 解析与 XPath |
| JsonPath | JSON 数据提取 |
| Mozilla Rhino 1.8 | JavaScript 规则引擎 |
| Room 2.7 | SQLite ORM |
| Glide 5 | 图片加载（AVIF、SVG 支持） |
| Media3 ExoPlayer | 音频/视频播放 |
| GSY VideoPlayer | 视频播放器封装 |
| DanmakuFlameMaster | 弹幕引擎 |
| NanoHTTPD | 内置 HTTP + WebSocket 服务 |
| libarchive | 压缩文件解压（RAR 等） |
| Markwon | Markdown 渲染 |
| Sora Editor | 代码编辑器组件 |
| LyricViewX | 歌词同步显示 |
| zxing-lite | 二维码扫描 |
| Cronet | Chromium 网络栈 |
| Hutool | 加解密等工具函数 |
| Firebase Analytics | 统计分析（可选） |

### Web 面板

| 库 | 用途 |
|----|------|
| Vue 3 | 前端框架 |
| Element Plus | 组件库 |
| Pinia | 状态管理 |
| Vue Router | 路由 |
| Axios | HTTP 客户端 |
| VueUse | Composition API 工具集 |
| Vite 5 | 构建工具 |

<a href="#readme">
    <img src="https://img.shields.io/badge/-返回顶部-orange.svg" alt="#" align="right">
</a>

# Interface-界面 [![](https://img.shields.io/badge/-Interface-F5F5F5.svg)](#Interface-界面-)
<img src="https://channel.qpic.cn/psc?/channel/NaDwC23LjvXqrn3RH.9z8bdVVU8X7gejuELokmv2DGfJwQpP2UFcwHqqFK4nzfgNUTL6Wij4QqsJySkoPfQuCB1l5MstXCXWjmH5Mm6PGkU!/b=&bo=UQRICVEESAkWADA!&ek=1&tl=1" width="270">  <img src="https://channel.qpic.cn/psc?/channel/NaDwC23LjvXqrn3RH.9z8epqbe*Bzro*ybEEVmlLpuD9E14zFMjtRx2JeZJdVzNYeSZqCm5Kv0MruAumEe0tJ77n*agIEzJIaSN9VHAen2I!/b=&bo=UQRICVEESAkWADA!&ek=1&tl=1" width="270">  
<img src="https://channel.qpic.cn/psc?/channel/NaDwC23LjvXqrn3RH.9z8SQggDiubhwWyktI5v48VluvK1vwdY2OV9RauO04TcXb4425kVcBiAz2DhpfnrDZKnSpwp8SLnDtKOxtLm1yP9I!/b=&bo=UQRICVEESAkWADA!&ek=1&tl=1" width="270">  <img src="https://channel.qpic.cn/psc?/channel/NaDwC23LjvXqrn3RH.9z8Tx.7oqZyCeAdzSVQa6ZgtXKE*EaUCdEJ3zm2ynIrgem10TqY8aKvSbG3v5FNNHtwSFyN5QfLW*Zd14gUetfsC8!/b=&bo=UgRKCVIESgkWADA!&ek=1&tl=1" width="270">

<a href="#readme">
    <img src="https://img.shields.io/badge/-返回顶部-orange.svg" alt="#" align="right">
</a>

# License [![](https://img.shields.io/badge/-License-F5F5F5.svg)](#License-)

本项目基于 **GNU General Public License v3.0 (GPL v3)** 发布。

- 上游项目 [Legado](https://github.com/gedoor/legado) 和 [阅读Sigma](https://github.com/Luoyacheng/legado-E) 同样采用 GPL v3 协议
- 完整许可证文本见 [LICENSE](./LICENSE)
- 根据 GPL v3 协议，您有权使用、修改和分发本代码，但必须保持相同的许可证

<a href="#readme">
    <img src="https://img.shields.io/badge/-返回顶部-orange.svg" alt="#" align="right">
</a>
