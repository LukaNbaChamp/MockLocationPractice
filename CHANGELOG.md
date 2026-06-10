# Changelog

## v0.1

- 建立 Android Studio 專案
- 使用 Kotlin
- 使用 Empty Activity
- 成功在模擬器啟動 App
### 完成標準

- Android Studio 沒有紅色錯誤
- Gradle Sync 成功
- 模擬器可以啟動
- App 可以成功執行

---

## v0.2：加入 Mock Location 基礎功能

### 完成內容

- 新增 `MockLocationController.kt`
- 在 `MainActivity.kt` 加入測試按鈕
- 按鈕可設定固定座標
- 測試座標使用台北 101：
    - Latitude：`25.033964`
    - Longitude：`121.564468`

### 主要檔案分工

| 檔案 | 用途 |
| --- | --- |
| `MainActivity.kt` | 畫面、按鈕、呼叫功能 |
| `MockLocationController.kt` | 處理 mock location 邏輯 |
| `AndroidManifest.xml` | 宣告 mock location 權限 |

### 注意事項

需要在 Android 開發人員選項中設定：

```text
Select mock location app → MockLocationPractice
```

---

## v0.3：改成可輸入座標

### 完成內容

- 將固定台北 101 按鈕改成座標輸入框
- 使用單一輸入框輸入座標
- 支援格式：

```text
25.001,120.002
```

- 按下按鈕後設定 mock location
- 加入基本格式檢查
- 加入狀態文字：
    - 設定成功
    - 格式錯誤
    - 權限錯誤
    - 其他失敗訊息

### 畫面設計

- 輸入框與按鈕置中
- 單一輸入欄位
- 按鈕文字：`設定座標`
- 狀態文字顯示在按鈕下方

## v0.4
- 新增停止模擬按鈕
- 將設定座標按鈕加大
- 兩顆按鈕改為滿版寬度，較容易點選

## v0.5
- 支援 DD / DMS 座標格式
- 貼上後自動轉 Decimal Degrees
- 設定座標可以成功
- 停止模擬可以成功

## v0.6
- 新增持續模擬模式
- 開始模擬後每 2 秒重新送出目前座標
- 停止模擬時取消 Coroutine Job
- 停止模擬時移除 test provider
- 按鈕文字由「設定座標」改為「開始模擬」

## v0.7
- 加入目前狀態顯示
- 加入目前模擬座標顯示
- 顯示更新頻率
- 開始與停止模擬時同步更新畫面狀態

## v0.8
- 新增更新頻率選擇
- 支援 1 秒、2 秒、5 秒、10 秒
- 開始模擬時依照使用者選擇的頻率送出座標
- 畫面顯示目前更新頻率

## v0.8.1
- 新增單點模擬 / 直線步行模式切換
- 單點模擬與直線步行 UI 分開顯示
- 直線步行先建立起點、終點、速度輸入欄位
- 停止模擬按鈕維持固定在畫面底部

## v0.9
- 實作直線步行模擬
- 支援起點與終點座標
- 支援速度 m/s
- 依照更新頻率計算每次移動距離
- 每次更新時同步更新目前座標
- 抵達終點後自動停止

## v0.9.1
- 因應不同裝置調整介面

## v0.9.2
- 將原本集中在 MainActivity.kt 的程式碼拆分
- MainActivity.kt 簡化為 App 入口、初始化 MockLocationController、呼叫主畫面
- 將 SimulationMode 拆到獨立檔案
- 將座標解析與格式化邏輯拆到 CoordinateParser
- 將單點模擬 UI 拆到 PointModeContent
- 將直線步行 UI 拆到 WalkingModeContent
- 將主要畫面狀態與流程集中到 MockLocationScreen
- MockLocationController 保留 mock location 控制邏輯

## v0.9.3
- 單點模擬座標輸入框右側新增清除按鈕
- 只有座標輸入框有內容時才顯示清除按鈕
- 更新頻率由橫向按鈕改為下拉式選單
- 直線步行速度顯示由 m/s 改為 km/h
- 預設移動速度改為 19 km/h
- UI 輸入 km/h，內部送入 MockLocationController 前轉換為 m/s
- 新增 `ClearableOutlinedTextField.kt`
- 將清除按鈕邏輯集中到共用元件
- 所有輸入框右側在有內容時顯示 X
- 點擊 X 後清空該輸入框
- 不使用點擊輸入框自動清空，避免誤刪

## v1.0.1-fix1：修正停止後 provider 被移除造成閃退

### 問題

在某些操作順序下，直線步行 coroutine 仍持續呼叫 `setTestProviderLocation()`，但 `stopMockLocation()` 已經移除 GPS test provider，導致：


```text
IllegalArgumentException: gps provider is not a test provider
```

## v1.0.1-ui1：貼上操作與輸入間距調整
改善 Pixel 4a 實機測試時的座標輸入效率，減少捲動與重複操作。

### 完成內容

- 將座標貼上按鈕移到輸入框右側
- 貼上按鈕改為與輸入框同高的方形按鈕
- 單點模擬與直線步行採用一致的座標輸入排列
- 直線步行的起點與終點座標皆支援右側貼上按鈕
- 縮小輸入框之間的垂直間距
- 單點模擬的「更新並開始模擬」按鈕移到「選擇更新頻率」上方
- 保留輸入框右側 X 清除功能


## v1.0.2：直線步行 Foreground Service 化與來回折返

### 完成內容

- 新增直線步行 Service action
- UI 按下「開始直線步行」後改為啟動 `MockLocationService`
- Service 接收起點、終點、速度、更新頻率與折返設定
- 直線步行位置更新由 Service 內部 coroutine 執行
- App 切到背景後仍可持續直線移動
- 新增「抵達後來回折返」選項
- 關閉折返時：起點 → 終點 → 結束模擬
- 開啟折返時：起點 → 終點 → 起點 → 終點，直到手動停止
- 停止模擬時取消 Service job 並移除 test provider