# KilnMark — 陶瓷与白银 Hallmark 图谱

在古玩集市中离线解码英国及欧洲大陆白银 hallmark、1842–1883年专利局注册钻石、电镀伪印记（EPNS/WMF/Christofle）以及瓷器窑口代码。

## 核心功能

- **互动检测盾牌与注册钻石画布**：探索 1842–1930+ 年代周期，具有动态盾牌演变（伦敦、伯明翰、谢菲尔德、切斯特、爱丁堡、都柏林、欧洲大陆）以及英国注册钻石（第1期与第2期）象限实时解码。
- **EPNS 与电镀防护**：在将物品按纯银定价前，识别镀银仿品（`EPNS`、`EPBM`、`A1`、`WMF 90`、`Christofle`）。
- **瓷器与陶艺底款矩阵**：搜索皇冠、船锚、交叉之剑、斯塔福德郡结以及压印标记（Wedgwood 三字母代码、1884年后 `Rd. No.` 年代估计、皇家伍斯特、梅森、斯波德、明顿、洛克伍德、日本占领时期）。
- **离线淘货利润计算器与账本**：计算涵盖 eBay、Etsy、Chairish、拍卖行及摊位费用的净利润、投资回报率与盈亏平衡点；通过照片选择器记录淘货发现并导出 CSV、纯文本或 JSON 备份。
- **Hallmark 微距快捷设置磁贴与小组件**：直接从安卓快捷设置面板启动底款拍摄，或在主屏幕上追踪您的最新发现。
- **KilnMark Pro**：可选的带有仿品警告的 Gemini 2.5 Flash 微距 hallmark/底款 OCR、客户级遗产鉴别 PDF 档案、制造商关注列表、分类转手分析，以及可选的 Google 登录多设备 Cloud Firestore 同期。

## 从源码构建

```bash
./gradlew assembleDebug testDebugUnitTest
```

## 隐私与许可

- 离线优先：核心 hallmark、钻石和利润计算工具无需账户，也无需任何互联网连接。
- 参见 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md) 和 [LICENSE](LICENSE)。
