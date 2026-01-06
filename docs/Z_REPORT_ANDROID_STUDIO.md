# Androidクライアント実装レポート

## A1) 外部仕様（機能説明）

**機能概要**
ユーザーは自然言語でクエリを入力してローカルサーバへ問い合わせを行い、検索結果の一覧表示・詳細表示・お気に入り登録を行えるAndroidクライアントを提供します。

**入力方法（自然言語フォーム）**
- 画面上部に自然言語入力フィールドを配置し、ユーザーが文章で検索意図を入力して送信ボタンでリクエストを発行します。

**通信先（ローカルサーバ）**
- クライアントはHTTP POSTでローカルホスト上のAPI（例: http://localhost:9090/api/v1/recommend）へクエリを送信します。

**応答の形式**
- サーバからはJSON配列またはオブジェクトで結果が返却され、各アイテムはID・タイトル・要約・詳細・メタ情報（スコア等）を含みます。

**一覧表示・詳細遷移・お気に入り動作**
- 一覧表示: 取得した結果をスクロール可能なリスト（タイトル・要約・スコア）で表示します。
- 詳細遷移: 一覧アイテムをタップすると詳細画面へ遷移し、フルテキストやメタ情報を表示します。
- お気に入り: 詳細画面または一覧からお気に入りを切り替え可能。お気に入りは端末上に永続化され、専用タブで一覧表示できます。

---

## A2) 実装ポイント整理（内部仕様）
以下は本機能を実装する上で重要なポイントと簡潔なコード例（Kotlin）です。各項目に理由を1行添えています。

### ライブラリ
- **HTTPクライアント: Retrofit + OkHttp + Moshi**
```kotlin
interface ApiService {
  @POST("api/v1/recommend")
  suspend fun recommend(@Body req: RecommendRequest): List<ResultItem>
}
```
理由: RetrofitはAPI定義が簡潔でCoroutinesの`suspend`と相性が良い。MoshiでJSONのシリアライズを簡潔に扱える。

- **画像: Coil**
```kotlin
imageView.load(url) { crossfade(true) }
```
理由: Compose/View両対応で軽量・Kotlinフレンドリー。

### アーキテクチャとパターン
- **MVVM + Repositoryパターン**
```kotlin
class ResultViewModel(private val repo: Repo): ViewModel() {
  val items = repo.getResults().stateIn(viewModelScope)
}
```
理由: UIとデータ層を分離してテストしやすくするため。

- **Navigation（Jetpack Navigation）による詳細遷移**
```kotlin
navController.navigate("detail/${item.id}")
```
理由: 画面遷移の型安全性と戻り値ハンドリングが容易になる。

### データ永続化
- **お気に入り: Room（エンティティ + DAO）**
```kotlin
@Entity data class Favorite(@PrimaryKey val id:String, val title:String)
@Dao interface FavDao { @Insert fun insert(f:Favorite) }
```
理由: 検索/一覧表示・更新が高速でクエリが柔軟に書けるため永続化に適する。

- **軽量設定: DataStore（Preferences）**
```kotlin
val ds = context.createDataStore("prefs")
```
理由: 小さな設定やフラグ管理に適し、非同期で安全に扱える。

### 非同期通信の注意点
- **Kotlin Coroutines + Flow**
```kotlin
suspend fun fetch() = try { api.recommend(req) } catch(e:Exception){ emptyList() }
```
理由: 非同期を簡潔に記述でき、エラーハンドリングがしやすい。

- **OkHttpのタイムアウトとキャッシュ**
```kotlin
val client = OkHttpClient.Builder().connectTimeout(10,SECONDS).build()
```
理由: ローカルサーバでもタイムアウトやキャッシュを明示しておくと堅牢。

### エラーハンドリング
- **Result型またはsealedクラスによる明示的な失敗ハンドリング**
```kotlin
sealed class Result<T>{ data class Ok<T>(val v:T):Result<T>(); data class Err<T>(val e:Throwable):Result<T>() }
```
理由: 成功/失敗を型で表現してUIでの分岐を明確化できる。

- **UI側での再試行・エラーメッセージ表示**
```kotlin
viewModelScope.launch{ val r = repo.fetch(); if(r is Err) _uiState.value = UiState.Error(r.e.message)}
```
理由: ネットワーク不安定時のユーザー体験を向上させるため。

### テストとデバッグ
- **MockWebServerでAPIをモック**
```kotlin
val server = MockWebServer(); server.enqueue(MockResponse().setBody("[]"))
```
理由: ローカルサーバの挙動に依存せずユニットテストが可能になる。

---

## A3) スクリーンショットおよび実験手順チェックリスト
以下はレポート提出用にAndroidクライアントで撮るべきスクリーンショットと、動作確認のための実験手順チェックリストです。各スクショについて期待される観察結果を1行ずつ記載します。

### スクリーンショット（撮影対象と期待観察）
1. **起動直後のホーム画面（入力フォームが見える状態）**
   - 期待: 自然言語入力フィールドと送信ボタンが見えること。
2. **クエリ送信後の一覧表示（複数結果）**
   - 期待: タイトル・要約・スコアがリスト形式で表示され、スクロール可能であること。
3. **一覧で結果が0件の場合の空状態表示**
   - 期待: 「結果がありません」等の説明と再試行ボタンが表示されること。
4. **詳細画面（アイテムのフルテキスト・メタ情報）**
   - 期待: タイトル、フルテキスト、スコア、送信元日時などのメタ情報が確認できること。
5. **お気に入り登録操作（トグル後の状態）**
   - 期待: お気に入りボタンの状態変化（例: 塗りつぶし）と、永続化後に専用タブへ反映されること。
6. **エラーダイアログ（サーバ未接続やタイムアウト）**
   - 期待: ユーザーに分かりやすいエラーメッセージと再試行オプションが表示されること。

### 実験手順チェックリスト（5〜8項目）
1. **起動確認** — アプリを起動し、入力フォームと送信ボタンが正しく表示されることを確認する。
   - 期待: UI要素が崩れていないこと。
2. **正常系クエリ送信** — 既知のクエリを入力して送信、一覧に結果が表示されることを確認する。
   - 期待: サーバからのJSONが正しくパースされ、複数アイテムが表示されること。
3. **詳細遷移検証** — 一覧のアイテムをタップして詳細画面へ遷移し、フルテキスト等を確認する。
   - 期待: 遷移がスムーズで情報が欠落していないこと。
4. **お気に入り永続化検証** — アイテムをお気に入り登録してアプリを再起動し、専用タブに残っていることを確認する。
   - 期待: Roomに保存され、再起動後も反映されること。
5. **エラー／タイムアウト挙動** — サーバを停止または遅延させ、タイムアウト／エラー表示と再試行が機能するか確認する。
   - 期待: 適切なエラーメッセージが表示され、再試行で回復すること。
6. **空結果ハンドリング** — クエリで0件が返るシナリオを実行し、空状態表示とユーザー導線を確認する。
   - 期待: 空状態の表示とユーザーへの次アクション（例: クエリ修正）の案内があること。

---

## A4) レポート本文（Androidクライアント実装）

本実装では、自然言語入力によるローカルAPIへの問い合わせ、取得結果の一覧表示・詳細遷移・お気に入り永続化をAndroid上で実装した。アーキテクチャはMVVMとRepositoryを採用し、通信はRetrofit/OkHttp、永続化はRoomとDataStore、画像はCoilを利用した。実装で苦労した点は非同期処理とエラーハンドリング（タイムアウトやサーバ非応答）で、Coroutines/FlowとResult型による統一的な失敗表現、OkHttpのタイムアウト設定、MockWebServerを用いたテストで解決した。詳細遷移ではNavigationで型安全なパラメータ受け渡しを実現し、お気に入りはRoomで永続化して再起動後も正しく復元されることを確認した。本実装を通じて、ローカルAPI連携でも明確な型設計と自動テストを組み合わせることで信頼性とユーザビリティが向上することを学んだ。

---

*注: ドキュメントへの追記が完了しました。*
