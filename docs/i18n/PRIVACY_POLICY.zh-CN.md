# 隐私政策 — BeatWeave

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**应用程序：** BeatWeave (`com.northfield.beatweave`)  
**支持联络人：** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. 离线优先架构与零强制账号
BeatWeave 默认设计为**完全离线**运行。您的长篇小说、布莱克·斯奈德（Blake Snyder）节拍卡、角色关系图、字数冲刺计时器以及写作连续记录均本地存储在您设备的 Room SQLite 数据库及 Jetpack DataStore 偏好设置中。BeatWeave **不需要强制创建账号**，且**完全没有任何第三方广告**。

## 2. 权限政策
BeatWeave 请求**零敏感运行时权限**（无定位、麦克风、联系人或持久存储权限）。当您选择扫描实体索引卡片或导入/导出书稿文件时，BeatWeave 使用零权限的系统照片选择器（`PickVisualMedia`）和存储访问框架（`OpenDocument` / `FileProvider`），以便仅访问您明确选定的特定文件或图像。

## 3. 可选的 Google 登录与云端同步（Pro）
如果您在 **Studio Vault** 中选择使用 Google 登录，BeatWeave 将通过 Google Credential Manager 和 Firebase Authentication（Identity Platform 租户 `beat-weave-kc2dx`）来验证您的账号，并将您的故事记录（`novels`、`beat_cards`、`character_nodes`、`character_edges`、`word_sprints`、偏好设置及 AI 审核摘要）同步到您私有用户路径 `/users/{uid}/` 下的租户隔离 Cloud Firestore 数据库（`beat-weave`）中。您可以随时登出或继续离线使用。

## 4. 可选的 Gemini 2.5 Flash 连贯性审核员（Pro）
当您明确调用 **Run Beat-Gap Audit** 或 **Scan Index Card** 时，BeatWeave 会将您当前的节拍表 JSON 或选定的索引卡片图像发送给谷歌的 Firebase AI Logic（`gemini-2.5-flash`），仅用于返回连贯性诊断或转录您的卡片。在离线或未配置状态下，BeatWeave 会在设备上执行确定性的本地结构诊断，而不会传输任何数据。

## 5. Google Play 计费
可选订阅（`beatweave_pro_monthly`、`beatweave_pro_yearly`）和永久解锁（`beatweave_pro_lifetime`）均由 Google Play 计费独家处理。Northfield Software LTD 绝不会接收或存储您的支付卡详细信息。

## 6. 数据保留与删除
本地故事数据将一直保留在您的设备上，直到您删除项目或卸载应用。如需请求删除可选的云端同步 Firestore 记录，请联系 `maanindersinghsidhu@gmail.com`。
