# MoneyBook

Android 支出記帳 app（純支出，不含收入）。Jetpack Compose + Material 3 + Room + MVVM。

## Commands

```bash
# 執行 unit test
./gradlew test

# 編譯 debug build
./gradlew assembleDebug

# 清除 build cache
./gradlew clean
```

## Architecture

MVVM + Repository pattern，Koin 負責 DI：

```
UI (Screen) → ViewModel → Repository → DAO → Room DB
                 ↑
              Koin DI (AppModule)
```

- **DI**: `di/AppModule.kt` — 所有依賴在此宣告（Database、DAO、Repository、ViewModel）
- **Data layer**: `data/` — `Expense`（Entity）、`ExpenseDao`、`ExpenseDatabase`、`ExpenseCategory`（Enum）
- **Repository**: `repository/ExpenseRepository.kt` — ViewModel 唯一的資料存取入口
- **ViewModel**: `viewmodel/ExpenseViewModel.kt` — 所有業務邏輯在此，無 Factory class
- **UI**: `ui/screen/` — 3 個畫面（Home、AddExpense、History）
- **Navigation**: `ui/navigation/AppNavigation.kt` — 路由定義

## Key Design Decisions

- `ExpenseCategory` 的顯示名稱透過 `nameResId`（string resource ID）取得，UI 用 `stringResource(category.nameResId)` — 不要在 enum 裡硬寫中文字串
- `thisMonthTotal` 與 `historyMonth` 是分開的 StateFlow：首頁永遠顯示當月，不受歷史頁月份切換影響
- `ExpenseItem` 和 `formatAmount` 定義在 `HomeScreen.kt`，`HistoryScreen.kt` 同 package 直接使用

## i18n

- `res/values/strings.xml` — 英文（預設）
- `res/values-b+zh+Hant/strings.xml` — 繁體中文

新增任何 UI 字串時，必須同時更新兩個 strings.xml。

## Common Tasks

| 任務 | 位置 |
|------|------|
| 新增依賴/服務 | `di/AppModule.kt` 新增 `single { }` 或 `viewModel { }` |
| 新增支出類別 | `ExpenseCategory.kt` + 兩個 `strings.xml` |
| 修改首頁 UI | `ui/screen/HomeScreen.kt` |
| 修改支出卡片樣式 | `HomeScreen.kt` → `ExpenseItem` |
| 修改歷史頁 | `ui/screen/HistoryScreen.kt` |
| 修改新增表單 | `ui/screen/AddExpenseScreen.kt` |
| 新增 DB 欄位 | `Expense.kt` → 升 `ExpenseDatabase` 版號 + 寫 migration |
| 新增畫面 | `ui/screen/` 新增 → `AppNavigation.kt` 加路由 |
| 修改主題色 | `ui/theme/Color.kt` |
| 修改金額格式 | `HomeScreen.kt` → `formatAmount()` |

## Testing

- `FakeExpenseDao` — 測試用假 DAO，不需真實 DB
- `MainDispatcherRule` — 協程測試必須套用此 Rule
- 測試 StateFlow 需用 `backgroundScope.launch(UnconfinedTestDispatcher(...))` 啟動收集
