# 记鹿本 (JiLuBen)

一个简洁美观的 Android 记账应用，使用 Jetpack Compose 构建，帮助您轻松管理日常收支。

## 功能特性

### 📝 账单管理
- **添加记录**：快速添加收入和支出记录
- **编辑删除**：支持修改和删除已有账单
- **分类管理**：预设多种分类（餐饮、购物、交通、娱乐、通讯、医疗、超市、居住、教育、数码、旅行、宠物、礼金、其他）
- **自动分类**：根据交易名称智能推荐分类
- **备注功能**：为每笔交易添加备注信息

### 📊 数据统计
- **月度统计**：按月份查看账单列表
- **收支汇总**：实时显示当月收入和支出总额
- **分类占比**：通过饼图可视化展示各分类的支出/收入占比
- **日期筛选**：支持选择任意月份查看历史账单

### 💾 数据导出与备份
- **CSV 导出**：导出当前月份的账单数据为 CSV 格式
- **JSON 备份**：完整备份所有账单数据为 JSON 格式
- **JSON 恢复**：从备份文件恢复账单数据

## 技术栈

- **开发语言**：Kotlin
- **UI 框架**：Jetpack Compose
- **数据库**：Room Database
- **架构模式**：MVVM (ViewModel + Compose)
- **图表库**：MPAndroidChart
- **数据格式**：Gson (JSON 处理), OpenCSV (CSV 处理), Apache POI (Excel 处理)

## 系统要求

- Android 8.0 (API 26) 或更高版本
- 目标 SDK：36

## 项目结构

```
app/src/main/java/com/example/jiluben/
├── db/                    # 数据库相关
│   ├── AppDatabase.kt    # Room 数据库定义
│   ├── DatabaseProvider.kt
│   └── TransactionDao.kt # 数据访问对象
├── model/                 # 数据模型
│   ├── Transaction.kt    # 交易实体
│   └── CategorySum.kt    # 分类汇总模型
├── ui/                    # UI 组件
│   ├── HomeScreen.kt     # 主界面
│   └── theme/            # 主题配置
├── util/                  # 工具类
│   ├── Categories.kt     # 分类预设
│   ├── CategoryMapper.kt # 分类映射
│   ├── CategoryRules.kt  # 分类规则
│   ├── CsvExporter.kt    # CSV 导出
│   ├── JsonBackup.kt     # JSON 备份
│   ├── CsvParsers.kt     # CSV 解析
│   └── ExcelParsers.kt   # Excel 解析
└── viewmodel/            # 视图模型
    └── TransactionViewModel.kt
```

## 构建与运行

### 前置条件
- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 11 或更高版本
- Android SDK

### 构建步骤

1. 克隆仓库
```bash
git clone <repository-url>
cd JiLuBen
```

2. 使用 Android Studio 打开项目

3. 同步 Gradle 依赖

4. 连接 Android 设备或启动模拟器

5. 点击运行按钮或执行：
```bash
./gradlew installDebug
```

## 使用说明

### 添加账单
1. 点击右下角的 `+` 按钮
2. 选择「收入」或「支出」
3. 选择分类（可选，系统会根据名称自动推荐）
4. 输入名称/对方
5. 输入金额
6. 选择日期（默认为今天）
7. 添加备注（可选）
8. 点击「保存」

### 编辑/删除账单
1. 点击列表中的任意账单项
2. 在弹出对话框中修改信息
3. 点击「保存」保存修改，或点击「删除」删除该账单

### 查看统计
1. 在主界面点击「查看比例」按钮
2. 查看支出和收入的分类占比饼图

### 导出数据
1. 点击右上角的「更多」菜单（三个点）
2. 选择「导出CSV」导出当前月份的 CSV 文件
3. 选择「备份JSON」备份所有数据为 JSON 文件

### 恢复数据
1. 点击右上角的「更多」菜单
2. 选择「恢复JSON」
3. 选择之前导出的 JSON 备份文件

### 切换月份
1. 点击右上角的「更多」菜单
2. 选择「选择月份」选择特定月份
3. 或选择「本月」快速回到当前月份

## 主要依赖

- `androidx.compose.*` - Jetpack Compose UI 框架
- `androidx.room:*` - Room 数据库
- `com.github.PhilJay:MPAndroidChart` - 图表库
- `com.opencsv:opencsv` - CSV 处理
- `com.google.code.gson:gson` - JSON 处理
- `org.apache.poi:poi-ooxml` - Excel 文件处理

## 许可证

本项目仅供学习和个人使用。

## 贡献

欢迎提交 Issue 和 Pull Request！

## 版本信息

- **当前版本**：1.0
- **版本代码**：1

---

**注意**：本应用不收集用户隐私数据，所有数据均存储在本地设备上。

