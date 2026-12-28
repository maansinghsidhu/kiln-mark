# 隐私政策 — KilnMark (`com.northfield.kilnmark`)

**生效日期：** 2026年12月28日  
**发布者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** support@northfieldsoftware.co.uk  
**网页参考：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark

## 1. 离线优先架构
KilnMark 的核心白银检测浏览器、英国注册钻石解码器、瓷器底款匹配器、电镀防护、转手利润计算器及本地 Room 数据库在您的设备上 100% 离线运行，无需登录或联网。

## 2. 相机与照片访问
- **相机 (`android.permission.CAMERA`) 与安卓照片选择器：** 仅用于您主动拍摄或选择 hallmark 或底款的微距照片，以便将其附加到本地淘货记录中或运行可选的 AI 微距解码。
- 存储在您本地账本中的照片将保留在您的设备上，除非您主动导出或分享它们。

## 3. 可选的 Pro 服务（Firebase AI 逻辑与云同步）
- **Gemini 2.5 Flash 微距解码（Pro）：** 当您在联网状态下触发实时 AI 微距解码时，仅会将选定的微距图像和可选的文本线索通过 Firebase AI Logic 发送以解码印记。图像绝不会被出售或用于第三方广告。
- **可选的 Google 登录与 Cloud Firestore 云库（Pro）：** 账户登录在设置中完全可选。如果启用，您保存的淘货发现、制造商关注列表和遗产批次将仅在我们的租户隔离 Cloud Firestore 数据库 (`kiln-mark`) 中、在您的已验证用户 ID (`/users/{uid}/...`) 下进行同步。
- **Google Play 计费：** 订阅和永久解锁由 Google Play 直接处理。KilnMark 不会收集或存储任何支付卡明细。

## 4. 数据删除与导出
您可以随时通过 CSV、纯文本、PDF (Pro) 或 JSON 备份导出您的整个本地账本，在应用中删除单个记录，或联系 `support@northfieldsoftware.co.uk` 请求删除可选的云同步记录。
