# Love App - 情侣专属应用

## 项目简介

《Love》是一款专为情侣设计的Android应用，提供实时状态共享、应用锁定、定位共享等功能，帮助情侣之间建立更紧密的联系。

## 技术栈

### 前端 (App端)
- 原生 Android (Kotlin 语言)
- Jetpack Compose 现代UI框架
- Socket.io 客户端
- 高德地图 API

### 后端服务
- Node.js (Express)
- MongoDB
- Socket.io 服务器

## 核心功能

1. **双向绑定与实时通信**：通过情侣配对码实现两台设备的绑定，建立稳定的实时通信通道
2. **应用使用时长共享**：实时查看对方正在使用的APP及使用时长
3. **远程APP锁定**：可以远程锁定对方的特定APP，如游戏、社交媒体等
4. **实时定位与地图集成**：实时查看对方位置，计算距离
5. **私密微聊与互动**：专属聊天界面，支持已读/未读状态和"戳一戳"功能
6. **时光记录**：情侣相册、共享日记、恋爱纪念日等功能

## 项目结构

```
love-app/
├── android/            # Android前端项目
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/loveapp/    # Kotlin源代码
│   │   │   │   ├── MainActivity.kt  # 主Activity
│   │   │   │   ├── services/        # 服务类
│   │   │   │   │   ├── SocketService.kt
│   │   │   │   │   ├── AccessibilityMonitorService.kt
│   │   │   │   │   └── LocationService.kt
│   │   │   │   └── ui/theme/        # UI主题
│   │   │   ├── res/                 # 资源文件
│   │   │   │   ├── layout/          # 布局文件
│   │   │   │   ├── xml/             # 配置文件
│   │   │   │   └── values/          # 字符串资源
│   │   │   └── AndroidManifest.xml  # 应用配置
│   │   └── build.gradle             # 应用依赖配置
│   └── build.gradle                 # 项目依赖配置
├── backend/            # Node.js后端项目
│   ├── package.json    # 项目依赖
│   └── server.js       # 服务器代码
└── README.md           # 项目说明
```

## 运行说明

### 环境搭建

#### 后端环境
1. **安装Node.js**：
   - 访问 [Node.js官网](https://nodejs.org/) 下载并安装最新版本的Node.js
   - 验证安装：打开命令行，运行 `node -v` 和 `npm -v` 确认版本信息

2. **安装MongoDB**：
   - 访问 [MongoDB官网](https://www.mongodb.com/) 下载并安装MongoDB Community Edition
   - 启动MongoDB服务：
     - Windows：通过服务管理器启动MongoDB服务
     - macOS/Linux：运行 `sudo systemctl start mongodb` 或 `mongod --dbpath /path/to/data`
   - 验证安装：运行 `mongo` 命令进入MongoDB shell

3. **安装Git**（可选）：
   - 用于版本控制和代码管理

#### 前端环境
1. **安装Android Studio**：
   - 访问 [Android Studio官网](https://developer.android.com/studio) 下载并安装最新版本
   - 安装过程中确保勾选"Android SDK"、"Android SDK Platform"、"Android Virtual Device"等选项

2. **配置Android SDK**：
   - 打开Android Studio，进入"File > Settings > Appearance & Behavior > System Settings > Android SDK"
   - 确保安装了API Level 34（或更高版本）的SDK
   - 安装"SDK Tools"中的"Android SDK Build-Tools"、"Android SDK Platform-Tools"等必要工具

### 后端服务启动

1. **克隆项目**（如果从版本控制系统获取）：
   ```bash
   git clone <项目地址>
   cd love-app/backend
   ```

2. **安装依赖**：
   ```bash
   npm install
   ```

3. **配置MongoDB连接**：
   - 默认连接地址为 `mongodb://localhost:27017/love-app`
   - 如果需要修改连接地址，编辑 `server.js` 文件中的MongoDB连接字符串

4. **启动服务器**：
   ```bash
   # 开发模式（支持热重载）
   npm run dev
   
   # 生产模式
   npm start
   ```

5. **验证服务器启动**：
   - 服务器启动后，会在控制台输出 "Server running on port 3000"
   - 可以通过浏览器访问 `http://localhost:3000` 验证服务器是否正常运行

### Android应用安装与配置

1. **打开项目**：
   - 启动Android Studio，选择"Open an existing project"
   - 导航到 `love-app/android` 目录，点击"OK"

2. **同步项目依赖**：
   - Android Studio会自动检测并提示同步依赖
   - 点击"Sync Now"按钮完成依赖同步
   - 同步过程中会下载所需的库文件，可能需要一些时间

3. **配置API密钥**：
   - 高德地图API Key已在AndroidManifest.xml中配置
   - 和风天气API需要在 `WeatherService.kt` 文件中替换 `your_api_key` 为实际的API密钥

4. **构建项目**：
   - 点击"Build > Make Project"或使用快捷键 `Ctrl+F9` 构建项目
   - 确保构建过程没有错误

5. **运行应用**：
   - 连接Android设备到电脑（开启USB调试模式），或启动Android模拟器
   - 点击"Run > Run 'app'"或使用快捷键 `Shift+F10` 运行应用
   - 首次运行时，Android Studio会提示选择运行设备，选择已连接的设备或模拟器

### 权限配置

首次启动应用时，需要开启以下权限：

1. **使用情况访问权限**：
   - 应用会自动跳转到设置页面
   - 找到"Love"应用，开启"允许访问使用情况数据"

2. **无障碍服务**：
   - 应用会自动跳转到无障碍设置页面
   - 找到"Love App 无障碍服务"，开启服务
   - 系统会提示此服务的权限，点击"确定"

3. **悬浮窗权限**：
   - 当应用需要显示锁定覆盖层时，会自动请求此权限
   - 按照系统提示开启权限

4. **位置权限**：
   - 应用启动时会请求位置权限
   - 选择"始终允许"以支持后台定位

### 情侣绑定流程

1. **设备A操作**：
   - 打开应用，输入名字（例如："小明"）
   - 输入情侣配对码（默认：123456）
   - 点击"绑定并开始使用"按钮
   - 等待提示"等待对方连接..."

2. **设备B操作**：
   - 打开应用，输入名字（例如："小红"）
   - 输入相同的情侣配对码（123456）
   - 点击"绑定并开始使用"按钮

3. **绑定成功**：
   - 两台设备都会收到"绑定成功"的提示
   - 提示信息会显示对方的名字

### 功能测试

#### 应用使用时长共享
1. 在设备A上使用其他应用（如微信、抖音等）
2. 在设备B上查看应用使用时长排行榜
3. 确认能看到设备A的应用使用情况

#### 远程应用锁定
1. 在设备A上，从对方的应用列表中选择一个应用（如抖音）
2. 点击"锁定"按钮
3. 在设备B上尝试打开被锁定的应用
4. 确认会显示锁定覆盖层，无法使用该应用

#### 实时定位
1. 确保两台设备都开启了位置权限
2. 在应用的地图页面查看对方的位置
3. 确认能看到对方的实时位置和距离

#### 私密聊天
1. 在设备A上发送消息给设备B
2. 在设备B上查看消息并回复
3. 确认消息能实时传递，并且显示已读/未读状态

### 常见问题与解决方案

1. **后端服务启动失败**：
   - 检查MongoDB服务是否运行
   - 检查端口3000是否被占用
   - 查看控制台错误信息，针对性解决

2. **应用无法绑定**：
   - 确保两台设备使用相同的情侣配对码
   - 确保后端服务正常运行
   - 检查网络连接是否正常

3. **应用锁定功能不生效**：
   - 检查无障碍服务是否开启
   - 检查悬浮窗权限是否开启
   - 重启应用后再次尝试

4. **定位不准确**：
   - 确保开启了GPS定位
   - 尝试在开阔地带使用，避免信号遮挡
   - 检查网络连接是否稳定

5. **天气信息获取失败**：
   - 确保和风天气API密钥正确配置
   - 检查网络连接是否正常
   - 查看Logcat中的错误信息

### 部署建议

#### 本地部署
- 适合家庭网络环境，两台设备在同一网络下
- 后端服务运行在本地电脑，通过内网IP访问

#### 远程部署
1. 将后端服务部署到云服务器
2. 修改 `SocketService.kt` 中的服务器地址为云服务器IP
3. 确保云服务器开放3000端口
4. 两台设备通过互联网连接到后端服务

## 注意事项

- 本应用仅供情侣两人使用，不支持大规模并发
- 后端服务需要在本地运行，或部署到服务器并修改Socket连接地址
- 应用需要获取多项系统权限以实现核心功能，请确保授权
- 为了保证实时通信稳定，建议保持应用在后台运行
- **API密钥配置**：
  - 高德地图API Key已配置为：cf99c6997fe6c93a7c3c9ffa4068081d
  - 和风天气API需要在 `WeatherService.kt` 文件中替换 `your_api_key` 为实际的API密钥
  - 和风天气API域名已配置为：jp54e5er46.re.qweatherapi.com

## 后续开发计划

- 完善时光记录功能
- 添加更多互动小游戏
- 优化UI设计和用户体验
- 增加更多安全措施，保护用户隐私
