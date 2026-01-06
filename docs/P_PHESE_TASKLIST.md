# CodingAgent 自律実装用タスクリスト

**プロジェクト**: SA Programming Exercises API - Android Client  
**ターゲット**: Android API 35 (Min 28)  
**アーキテクチャ**: MVVM, Clean Architecture, Repository Pattern  
**主要ライブラリ**: Hilt, Room, Retrofit, Coroutines, KSP

---

## Phase 1: プロジェクト基盤と環境構築
**目的**: ビルドが通り、ネットワーク通信とDI（依存性注入）が機能する土台を作る。

- [ ] **1.1 プロジェクト初期化**
    - `Empty Activity` テンプレートでプロジェクト作成。
    - `build.gradle.kts (Project)`: Hilt, KSP のプラグイン設定を追加。
    - `build.gradle.kts (Module)`: Retrofit, OkHttp, Room, Hilt, Lifecycle, Coroutines, Timber の依存関係を追加（バージョンは要件定義書v1.1準拠）。
    - `Sync Gradle`: ビルドが成功することを確認。

- [ ] **1.2 マニフェスト設定**
    - `AndroidManifest.xml` に `INTERNET` パーミッションを追加。
    - `android:usesCleartextTraffic="true"` を `<application>` タグに追加（ローカルサーバー接続用）。

- [ ] **1.3 アプリケーションクラス作成**
    - `HiltApplication.kt` を作成し、`@HiltAndroidApp` を付与。
    - `Timber.plant(Timber.DebugTree())` を `onCreate` に追加。
    - `AndroidManifest.xml` の `android:name` に登録。

- [ ] **1.4 ネットワークモジュール (DI) 実装**
    - `di/NetworkModule.kt` を作成 (`@Module`, `@InstallIn(SingletonComponent::class)`).
    - `provideBaseUrl()`: `BuildConfig.DEBUG` に応じて `http://10.0.2.2:9090/api/v1/` を返すロジックを実装。
    - `provideOkHttpClient()`: LoggingInterceptorを追加。
    - `provideRetrofit()`: GsonConverterFactoryを使用。

---

## Phase 2: データレイヤー実装
**目的**: APIとの通信およびローカルDBへの保存ロジックを確立する。

- [ ] **2.1 APIデータモデル定義**
    - `data/model/BookRecommendation.kt` 作成。
    - JSONフィールド (`book_id`, `matched_aspect` 等) と `@SerializedName` のマッピング。
    - 拡張関数 `getAmazonUrl(): String` の実装。

- [ ] **2.2 APIインターフェース定義**
    - `data/api/BookApiService.kt` 作成。
    - `POST("recommend")` エンドポイント定義。
    - リクエストボディ用のデータクラス `SearchRequest(val query: String)` 定義。
    - レスポンス用のラッパークラス `ApiResponse` 定義。

- [ ] **2.3 Room Entity & DAO 実装**
    - `data/db/SavedBookEntity.kt` 作成（`@Entity`）。
    - `data/db/SavedBookDao.kt` 作成（`@Insert`, `@Query`, `@Delete`）。
    - `data/db/AppDatabase.kt` 作成。

- [ ] **2.4 データベースモジュール (DI) 実装**
    - `di/DatabaseModule.kt` 作成。
    - `provideDatabase()`, `provideSavedBookDao()` を定義。

- [ ] **2.5 Repository 実装**
    - `domain/repository/BookRepository.kt` (Interface) 定義。
    - `data/repository/BookRepositoryImpl.kt` 実装。
    - API呼び出し(`getRecommendations`) と DB操作(`saveBook`, `getFavorites`) をラップする。
    - `di/RepositoryModule.kt` でBinds設定。

---

## Phase 3: 検索機能 (UI & Logic) 実装
**目的**: ユーザーが検索し、結果をリスト表示できるようにする。

- [ ] **3.1 SearchViewModel 実装**
    - `ui/search/SearchViewModel.kt` 作成 (`@HiltViewModel`)。
    - `MutableStateFlow` でUI状態管理 (Loading, Success, Error, Empty)。
    - `searchBooks(query: String)` 関数で Repository を呼び出し、`viewModelScope` で実行。

- [ ] **3.2 リストアイテムレイアウト作成**
    - `res/layout/item_book.xml` 作成。
    - CardViewを使用。
    - タイトル、著者、価格、関連度、ランク、**推薦文（初期はmaxLines=2程度）**を配置。
    - 「推薦文を展開」ボタンまたはタップ領域を確保。

- [ ] **3.3 RecyclerView Adapter 実装**
    - `ui/search/BookAdapter.kt` 作成 (DiffUtil使用)。
    - 推薦文の展開/折り畳みロジックを実装。
    - クリックリスナー（詳細画面遷移用）を設定。

- [ ] **3.4 SearchFragment レイアウト作成**
    - `res/layout/fragment_search.xml` 作成。
    - 検索バー (`EditText` + `Button` または `TextInputLayout`)。
    - `RecyclerView`。
    - `ProgressBar` (Loading用)。
    - `TextView` (Error/Emptyメッセージ用)。

- [ ] **3.5 SearchFragment 実装**
    - `ui/search/SearchFragment.kt` 作成 (`@AndroidEntryPoint`)。
    - ViewModelのStateをcollectしてUI更新。
    - キーボードのEnterキーアクション処理 (`EditorInfo.IME_ACTION_SEARCH`)。

---

## Phase 4: 詳細表示とお気に入り機能
**目的**: 書籍の詳細を確認し、Amazonへ遷移またはお気に入り保存を行えるようにする。

- [ ] **4.1 詳細画面レイアウト作成**
    - `res/layout/fragment_detail.xml` 作成。
    - ScrollView内に配置。
    - 全情報（ISBN, 出版社, BookID含む）を表示。
    - 推薦文用TextViewには `android:justificationMode="inter_word"` を設定。
    - 「Amazonで購入」ボタン、「お気に入り(☆)」トグルボタン配置。

- [ ] **4.2 Navigation設定**
    - `res/navigation/nav_graph.xml` (あれば) または FragmentManager での遷移設定。
    - SearchFragment から DetailFragment へ `BookRecommendation` オブジェクト（またはID）を渡す引数設定。

- [ ] **4.3 DetailViewModel 実装**
    - `ui/detail/DetailViewModel.kt` 作成。
    - お気に入り状態の確認 (`isFavorite`) と トグル処理 (`toggleFavorite`)。
    - `BookRecommendation` -> `SavedBookEntity` 変換ロジック。

- [ ] **4.4 DetailFragment 実装**
    - `ui/detail/DetailFragment.kt` 作成。
    - 受け取った引数をUIにバインド。
    - **Amazonボタン処理**: `book.getAmazonUrl()` でURL取得し、`Intent(Intent.ACTION_VIEW)` でブラウザ起動。
    - お気に入りボタンのアイコン切り替え実装。

---

## Phase 5: お気に入り一覧と履歴機能 (Refinement)
**目的**: 保存した書籍の閲覧と、UX向上のための検索履歴機能を実装する。

- [ ] **5.1 FavoritesFragment 実装**
    - `ui/favorite/FavoritesFragment.kt` 作成。
    - `SavedBookDao` から `Flow<List<SavedBookEntity>>` を取得して表示。
    - `BookAdapter` を再利用するか、専用Adapterを作成。

- [ ] **5.2 検索履歴ロジック実装**
    - `data/repository/SearchHistoryRepository.kt` 作成 (SharedPreferences または DataStore 使用)。
    - 検索実行時に履歴保存、履歴取得、履歴削除メソッド実装。

- [ ] **5.3 検索画面への履歴UI統合**
    - 検索バーフォーカス時またはボタンタップで履歴リスト（PopupMenu または RecyclerView）を表示。
    - 履歴タップで検索実行。

- [ ] **5.4 エラーハンドリングとUI調整**
    - ネットワークエラー時に Snackbar 表示。
    - 検索結果0件時の表示 ("No results found")。
    - Loading中の画面操作ブロック（必要であれば）。

---

## Phase 6: 最終検証 (Self-Correction)
**目的**: 要件定義書との整合性を確認する。

- [ ] **6.1 接続テスト**
    - エミュレーター (`10.0.2.2:9090`) で検索が通るか？
    - 実機 (`adb reverse` + `localhost:9090`) で検索が通るか？

- [ ] **6.2 機能テスト**
    - 日本語クエリで正しい結果が返るか？
    - Amazonリンクは正しいISBNでブラウザを開くか？
    - アプリ再起動後もお気に入りは残っているか？

- [ ] **6.3 コード品質チェック**
    - 未使用なインポート削除。
    - コードフォーマット (ktlint等)。