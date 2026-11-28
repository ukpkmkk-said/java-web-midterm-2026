# 用户注册、登录与个人信息展示

班级：24软件工程一班  学号：20241819401003  姓名：吴雨航

## 环境与启动

需要 JDK 17、Maven 3.6 以上和 Node.js 20 以上。数据库使用 H2 文件模式，属于关系型数据库；数据保存在 `backend/data/`，重启不会丢失。建表脚本见 `数据库脚本.sql`，启动时会自动建表。首次运行需要联网下载 Maven 和 npm 依赖。

1. 在 `backend` 目录执行 `mvn spring-boot:run`，后端监听 18080 端口。
2. 在 `frontend` 目录执行 `npm install`，然后执行 `npm run dev`。
3. 打开终端显示的地址（通常是 http://localhost:5173）。前端开发服务器将 `/api` 请求代理到后端，Cookie 用于保持会话。

测试账号：系统不预置账号，请在注册页面自行注册，例如登录名 `test001`、昵称 `小吴`、密码 `test1234`，再用该账号登录。不要在公开环境使用此示例密码。

## 接口

均返回 JSON；失败返回 `{ "message": "原因" }`。登录成功后由浏览器保存服务端签发的会话 Cookie。

| 方法和路径 | 请求 JSON | 成功响应 |
|---|---|---|
| POST /api/register | username, password, confirmPassword, nickname | message |
| POST /api/login | username, password | message，设置会话 Cookie |
| GET /api/me | 无，需携带 Cookie | username, nickname, createdAt |
| POST /api/logout | 无，携带 Cookie | message，服务端使会话失效 |

注册数据无效或用户名重复返回 400；登录失败或未登录访问个人信息返回 401。注册密码为 6–32 位，用户名为 3–30 位字母、数字或下划线。服务端也会验证这些条件。

## 自查步骤

注册后重复注册同名用户；使用错误密码登录；使用正确密码登录并检查资料；退出后直接访问 `/api/me` 应返回 401；重启后端后重新登录验证数据仍在。两个浏览器会话可以分别验证身份隔离。服务端会话保存在内存中，因此重启后需要重新登录。

## AI 使用说明

开发过程中使用 AI 编程助手辅助，包含需求梳理、代码与文档整理。


## 本机启动提示

本机已安装 JDK 17，IntelliJ IDEA 自带 Maven，但 `JAVA_HOME` 当前指向 JDK 8。可在后端 PowerShell 窗口临时指定 JDK 17 后启动：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17.0.18.8-hotspot'
& 'D:\hgghidea\IntelliJ IDEA 2025.3.1\plugins\maven\lib\maven3\bin\mvn.cmd' spring-boot:run
```

其他电脑请按实际安装位置配置 JDK 和 Maven。前端在另一个终端运行 `npm install` 和 `npm run dev`。

