# 茶园智能检测与运营平台

本仓库包含一套面向茶园场景的多模块系统，覆盖大屏数据可视化、茶叶病虫害检测、叶龄分级、视频/摄像头识别、AI 建议生成和后台管理等能力。

## 仓库结构

```text
.
├── chayuan-main/                # Vue 3 + Vite 大屏/业务前端
├── TeaDiseasesDetection_flask/  # Flask + YOLO 推理服务
├── TeaDiseasesDetection_vue/    # Vue 管理后台
└── backend-java-new/            # 仅保留了构建产物，未包含可直接阅读的源码
```

## 模块说明

### 1. `chayuan-main`

这是一个基于 Vue 3、Vite、Element Plus、ECharts 的业务前端，主要页面包括：

- 首页大屏 `home`
- 生产管理 `production`
- 销售分析 `sales`
- 茶园环境监测 `monitor`
- 病虫害和叶龄预测 `prediction`
- 数据管理 `admin/data`

从代码看，它更像茶园运营展示端，聚合了图表、监测、排行、预警和预测结果展示。

### 2. `TeaDiseasesDetection_flask`

这是核心推理后端，使用 Flask + Flask-SocketIO + Ultralytics YOLO 实现：

- 单张图片检测
- 批量图片检测
- 茶叶叶龄分级
- 视频检测
- 摄像头实时检测
- DeepSeek / Qwen AI 建议生成

模型权重存放在 `TeaDiseasesDetection_flask/weights/` 下，当前可见的权重包括：

- `Teadisease.pt`
- `Leafage.pt`
- `best.onnx`

### 3. `TeaDiseasesDetection_vue`

这是一个基于 `vue-next-admin` 风格的后台管理系统，包含：

- 登录 / 注册
- 首页 / 数据看板
- 图片预测
- 批量图片预测
- 叶龄预测
- 视频预测
- 摄像头预测
- 图片记录、视频记录、摄像头记录
- 用户管理、个人中心、智能聊天等功能

## 技术栈

- 前端：Vue 3、Vite、Vue Router、Pinia、Element Plus、ECharts
- 后端：Flask、Flask-SocketIO、OpenCV、Ultralytics YOLO
- AI 服务：DeepSeek API、Qwen API
- 传输与存储：Axios / Requests、Qiniu 上传、Socket.IO
- 视频处理：OpenCV、FFmpeg

## 运行前准备

### 通用要求

- Node.js 16+（前端项目）
- Python 3.8+（Flask 项目）
- 安装 FFmpeg，并确保命令行可直接调用 `ffmpeg`
- 如果要使用 AI 建议功能，需要可用的 DeepSeek 或 Qwen 接口密钥
- 如果要跑完整数据流，还需要一个 `http://localhost:3000` 的配套数据服务，当前仓库中没有提供这部分源码

## 启动方式

### 1. 启动 `TeaDiseasesDetection_flask`

```bash
cd TeaDiseasesDetection_flask
pip install -r requirements.txt
python main.py
```

默认监听：

- `0.0.0.0:5000`

### 2. 启动 `chayuan-main`

```bash
cd chayuan-main
npm install
npm run dev
```

常用脚本：

- `npm run dev`：开发模式启动
- `npm run build`：构建生产包
- `npm run build-qiniu`：构建后执行七牛云相关脚本
- `npm run preview`：本地预览构建结果

### 3. 启动 `TeaDiseasesDetection_vue`

```bash
cd TeaDiseasesDetection_vue
npm install
npm run dev
```

这是独立后台项目，主要用于管理和查看检测流程数据。

## Flask 接口说明

`TeaDiseasesDetection_flask/main.py` 中暴露的主要接口如下：

- `GET /file_names`
  - 获取 `weights/` 目录下的模型文件列表

- `POST /predictImgBatch`
  - 批量图片预测
  - 请求体字段：`imgFolderUrl`、`username`、`weight`、`conf`

- `POST /predictImg`
  - 单张图片预测
  - 请求体字段：`username`、`weight`、`conf`、`startTime`、`inputImg`、`ai`

- `POST /predictLeafAge`
  - 叶龄分级预测
  - 请求体字段与单图预测一致

- `GET /predictVideo`
  - 视频流检测
  - 查询参数：`username`、`weight`、`conf`、`startTime`、`inputVideo`

- `GET /predictCamera`
  - 摄像头实时检测
  - 查询参数：`username`、`weight`、`conf`、`startTime`

- `GET /stopCamera`
  - 停止摄像头检测

Socket 事件：

- `connect`
- `disconnect`
- `message`
- `progress`

## 数据流

### 图片检测

1. 前端上传图片或图片地址
2. Flask 下载或读取图片
3. YOLO 模型推理
4. 返回检测标签、置信度、耗时和结果图
5. 可选生成 AI 建议

### 视频 / 摄像头检测

1. 读取视频流或摄像头画面
2. 每帧执行检测
3. 生成预览流
4. 转换为 MP4 后上传
5. 将记录保存到 `http://localhost:3000/videoRecords` 或 `http://localhost:3000/cameraRecords`

### 批量检测

1. 下载图片压缩包并解压
2. 遍历目录逐张检测
3. 结果图上传
4. 检测记录保存到：
   - `http://localhost:3000/imgRecords`
   - `http://localhost:3000/leafGradeRecords`

## 代码中需要注意的配置

- `TeaDiseasesDetection_flask/main.py`
  - 这里直接写了 DeepSeek 和 Qwen 的密钥位，实际使用时应替换为你自己的密钥，建议改成环境变量

- `TeaDiseasesDetection_flask/utils/Fun.py`
  - 默认上传地址是 `http://localhost:3000/files/upload`
  - 默认记录接口也指向 `localhost:3000`

- `chayuan-main/src/config/config.js`
  - 生产环境地址由 `qiniu-upload-prefiex.js` 决定

## 目录内已有数据和资源

仓库中已经包含一些可直接用于测试的数据和模型文件，例如：

- `chayuan-main/sales_demo_data.json`
- `chayuan-main/完整销售数据.json`
- `chayuan-main/扩展销售数据.json`
- `TeaDiseasesDetection_flask/weights/`
- `TeaDiseasesDetection_flask/runs/`

## 建议的使用顺序

1. 先启动 Flask 推理服务
2. 再启动前端页面
3. 如果需要记录落库或上传文件，最后把 `3000` 端口的数据服务一并启动

## 备注

- `backend-java-new` 当前仅看到构建产物，没有完整源码，README 未把它作为可独立运行模块展开。
- 如果你只想给某个子项目单独生成 README，也可以继续按子目录拆分。

