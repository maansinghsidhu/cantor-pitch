# 隐私政策 — CantorPitch

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  

## 1. 本地优先的音频处理
CantorPitch 仅在您启用音高实验室内的**实时麦克风**模式时使用 Android 的 `RECORD_AUDIO` 权限。音频缓冲区严格在您设备的易失性内存中处理，用于计算 YIN 音高和颤音。**麦克风原始音频绝不会录制到云端存储、出售或传输给第三方。**

## 2. 本地数据存储
保存的练习录音、声乐音域档案和调音设置使用 Room 和 Jetpack DataStore 本地存储在您的设备上。您可以随时导出或删除录音。

## 3. 可选云端同步与 AI 声乐教练 (Pro)
- **Google 登录与 Cloud Firestore：** 纯属可选。当您选择通过 Google Credential Manager 登录时，您的档案、练习录音和工作室设置将同步到我们的多租户 Firebase Authentication 和指定的 Cloud Firestore 资料库 (`cantor-pitch`) 中的所有者专属账号中。
- **Firebase AI Logic (`gemini-2.5-flash`):** 当您请求 AI 热身诊断时，仅发送结构化的数值遥测摘要（音名字面、音分稳定性百分比、颤音速率/幅度、分类声部）以生成 5 分钟热身训练。绝不传输原始音频。
- **Google Play Billing：** 订阅和买断购买由 Google Play 直接处理。Northfield Software LTD 不收集或存储支付卡号。

## 4. 数据删除与联系方式
您可以通过登出、在应用内删除本地录音，或通过联系 `maanindersinghsidhu@gmail.com` 请求删除云端同步的记录。
