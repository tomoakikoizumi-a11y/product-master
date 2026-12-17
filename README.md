# 商品マスター管理システム

Java / Spring Boot / Tomcat / PostgreSQL で作成した、業務システムの「マスター登録画面」のポートフォリオです。
商品マスターの **一覧・検索・登録・編集・削除** を、現場の業務システムでよく使われる画面構成と設計で実装しています。

![商品一覧](docs/images/02_list.png)

## 使用技術

| 分類 | 技術 |
|---|---|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 4.1（Spring MVC / Spring Data JPA / Spring Security / Bean Validation） |
| アプリケーションサーバー | Apache Tomcat 11（組み込み起動・外部TomcatへのWARデプロイの両対応） |
| データベース | PostgreSQL 16（無料のオープンソースDB） |
| DBマイグレーション | Flyway |
| 画面 | Thymeleaf / Bootstrap 5 |
| テスト | JUnit 5 / Mockito / Spring MockMvc / H2（テスト時のみ） |
| ビルド | Maven（Maven Wrapper 同梱） |

## 機能一覧

| 機能 | 内容 |
|---|---|
| ログイン | フォーム認証。管理者（登録・編集・削除可）と一般ユーザー（参照のみ）の権限制御 |
| 一覧・検索 | 商品コード（前方一致）・商品名（部分一致）・カテゴリ・状態で絞り込み、ページング、列見出しクリックでソート |
| 新規登録 | **入力 → 確認 → 完了** の3画面構成。入力チェック・商品コードの重複チェック |
| 詳細 | 登録日時・登録者・更新日時・更新者（監査項目）を表示 |
| 編集 | 登録と同じ3画面構成。商品コードは変更不可 |
| 削除 | 確認ダイアログを表示した上で **論理削除** |
| CSV出力 | 検索結果をExcelで文字化けしない形式（BOM付きUTF-8）でダウンロード |

## 設計で工夫した点（面談でのアピールポイント）

- **3層構成（Controller / Service / Repository）**：画面制御・業務ロジック・データアクセスを分離。トランザクション境界はServiceに設定。
- **フォームクラスとエンティティの分離**：画面の入力値をエンティティに直接バインドしないことで、削除フラグや監査項目などを画面から書き換えられないようにしている。
- **楽観ロック（@Version）**：同じ商品を2人が同時に編集した場合、後から保存した側に「他のユーザーによって更新されています」と表示し、上書きを防止。
- **PRGパターン＋二重送信防止**：登録・更新後はリダイレクトして完了画面を表示し、ブラウザの再読み込みによる二重登録を防止。ボタンもJavaScriptで連打を防止。
- **論理削除**：削除してもデータは残し、一覧・詳細からは除外。削除済みの商品コードは再利用できないようにしている。
- **監査項目**：登録者・登録日時・更新者・更新日時をログインユーザーから自動設定。
- **Flywayによるテーブル管理**：テーブル定義・初期データをSQLファイルでバージョン管理し、起動時に自動作成。JPAは `ddl-auto: validate` でエンティティとの整合性チェックのみ。
- **セキュリティ**：Spring SecurityによるCSRF対策、パスワードのハッシュ化、URL単位の権限制御、LIKE検索のワイルドカードのエスケープ、CSVインジェクション対策、ソート項目のホワイトリスト化。
- **エラー画面**：403 / 404 / 500 の専用画面を用意。
- **テスト**：Service（Mockito）、Repository（@DataJpaTest）、Controller（MockMvc）の3層で計20件の自動テスト。テストはH2を使うためPostgreSQL無しで実行可能。

## ドキュメント

| ドキュメント | 内容 |
|---|---|
| [画面設計書](docs/設計書/画面設計書_商品マスター管理.xlsx) | システム概要・画面一覧・画面遷移図・画面ごとのレイアウト／項目定義／イベント定義・メッセージ一覧・CSVレイアウト・テーブル定義 |
| [単体テスト仕様書兼結果報告書](docs/テスト/単体テスト仕様書兼結果報告書_商品マスター管理.xlsx) | テスト概要・結果集計・画面単体テスト42ケース（全件エビデンス付き）・自動単体テスト20ケース・不具合管理表 |

単体テストは全62ケースすべてOK。テスト中に検出した不具合1件（CSRFエラー時に403ではなく405となる）は修正・再テスト済みです。

## 画面イメージ

| ログイン | 検索・ソート |
|---|---|
| ![](docs/images/01_login.png) | ![](docs/images/03_search.png) |

| 入力チェック | 入力 |
|---|---|
| ![](docs/images/04_validation.png) | ![](docs/images/05_input.png) |

| 確認 | 完了 |
|---|---|
| ![](docs/images/06_confirm.png) | ![](docs/images/07_complete.png) |

| 詳細・削除確認 |
|---|
| ![](docs/images/08_detail_delete.png) |

## 環境構築と起動方法

### 1. 必要なソフトのインストール（すべて無料）

| ソフト | 入手先 |
|---|---|
| JDK 21 | https://adoptium.net/ （Eclipse Temurin 21） |
| PostgreSQL 16 以上 | https://www.postgresql.org/download/ |

**PostgreSQL のインストール**

- **Windows**：上記サイトから「Windows」→ EDB のインストーラーをダウンロードして実行。途中で `postgres` ユーザーのパスワードを決め、ポートは `5432` のままで進めます。
- **Mac**：`brew install postgresql@16` → `brew services start postgresql@16`

### 2. データベースの作成

```bash
# Windows は scripts\windows\1_setup-db.bat をダブルクリックでも可
psql -U postgres -f setup/create_database.sql
```

ユーザー `master_app`（パスワード `master_app`）とデータベース `master_db` が作成されます。
テーブルとサンプルデータ（30件）はアプリ起動時に Flyway が自動で作成します。

### 3. 起動

```bash
mvnw.cmd spring-boot:run      # Mac / Linux は ./mvnw spring-boot:run
```

ブラウザで http://localhost:8080 を開き、以下のデモ用アカウントでログインします。

| ユーザーID | パスワード | 権限 |
|---|---|---|
| admin | admin123 | 管理者（登録・編集・削除可） |
| user | user123 | 一般（参照のみ） |

DBの接続先は環境変数で変更できます（`DB_URL` / `DB_USERNAME` / `DB_PASSWORD`）。

### 4. テスト

```bash
mvnw.cmd test      # Mac / Linux は ./mvnw test
```

## Windows のローカル Tomcat で起動する

`scripts\windows` のバッチファイルで、プロジェクト内に Tomcat 11 を用意してデプロイ・起動できます。
Maven は Maven Wrapper（`mvnw.cmd`）を使うため、別途インストールは不要です（JDK 21 と PostgreSQL は必要）。

### 初回だけ行うこと

| 手順 | 実行するファイル | 内容 |
|---|---|---|
| 1 | `scripts\windows\1_setup-db.bat` | PostgreSQL にユーザー `master_app` とデータベース `master_db` を作成（postgres ユーザーのパスワードを聞かれます） |
| 2 | `scripts\windows\2_setup-tomcat.bat` | Tomcat 11 をダウンロードしてプロジェクト内の `tomcat` フォルダに展開し、起動オプション（setenv.bat）を設定 |

### 起動・停止

| 操作 | 実行するファイル | 内容 |
|---|---|---|
| ビルドして起動 | `scripts\windows\run-local.bat` | 下の3と4をまとめて実行 |
| 3. ビルド・デプロイ | `scripts\windows\3_build-deploy.bat` | WAR を作成して Tomcat の `webapps` に配置（起動中なら自動で再読み込み） |
| 4. 起動 | `scripts\windows\4_start-tomcat.bat` | Tomcat をこのウィンドウで起動し、20秒後にブラウザで http://localhost:8080/product-master/ を開く |
| 停止 | `Ctrl + C`、または `scripts\windows\stop-tomcat.bat` | |

ポート番号・DB の接続先・Tomcat のバージョンは `scripts\windows\config.bat` で変更できます。
Tomcat の JVM オプション（メモリ・文字コード・タイムゾーン）は `tomcat-config\setenv.bat` で設定しています。

```
product-master
├── scripts\windows      起動用バッチファイル
├── tomcat-config        Tomcat の設定（setenv.bat / setenv.sh）
└── tomcat               2_setup-tomcat.bat が作成（Git 管理外）
    └── apache-tomcat-11.0.30
        ├── bin\setenv.bat
        ├── logs           ログ（catalina.yyyy-mm-dd.log など）
        └── webapps\product-master.war
```

### IDE から起動する場合

- **Eclipse（Pleiades）**：「サーバー」ビューで Tomcat 11 を追加 → プロジェクトを右クリック →「実行」→「サーバーで実行」。DB の接続先を変える場合は、サーバーの起動構成の「環境」タブに `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` を追加します。
- **IntelliJ IDEA Ultimate**：「実行構成の編集」→「Tomcat Server」→「Local」を追加し、Application server に `tomcat\apache-tomcat-11.0.30` を指定 → Deployment タブで `product-master:war` を追加（アプリケーションコンテキスト `/product-master`）。
- **IntelliJ IDEA Community / VS Code**：Tomcat 連携が無いため、`ProductMasterApplication` を実行して組み込み Tomcat で起動してください（http://localhost:8080/）。

### 組み込み Tomcat で起動する場合（java -jar）

```bash
mvnw.cmd package
java -jar target\product-master.war
```

### Mac / Linux の Tomcat にデプロイする場合

1. Tomcat 11 を https://tomcat.apache.org/ からダウンロードして展開
2. `tomcat-config/setenv.sh` を Tomcat の `bin` にコピー
3. `./mvnw package` で作成した `target/product-master.war` を `webapps` にコピー
4. `bin/startup.sh` で起動し、http://localhost:8080/product-master/ を開く

※ Spring Boot 4 は Jakarta EE 11 対応のため、Tomcat 11 以上が必要です。

## ディレクトリ構成

```
src/main/java/com/portfolio/master
├── ProductMasterApplication.java   起動クラス（WARデプロイ対応）
├── config        セキュリティ設定・共通Bean
├── controller    画面コントローラー・CSV出力
├── domain        エンティティ（商品・カテゴリ）
├── exception     業務例外・共通例外ハンドラー
├── form          画面入力フォーム・検索条件
├── repository    データアクセス・検索条件の組み立て
└── service       業務ロジック
src/main/resources
├── db/migration  テーブル定義・初期データ（Flyway）
├── templates     画面（Thymeleaf）
└── static        CSS / JavaScript
```

## テーブル定義（m_product）

| カラム | 型 | 説明 |
|---|---|---|
| id | BIGINT | 主キー（自動採番） |
| product_code | VARCHAR(20) | 商品コード（一意） |
| product_name | VARCHAR(100) | 商品名 |
| category | VARCHAR(20) | カテゴリ（FOOD / DRINK / DAILY / APPLIANCE / STATIONERY） |
| unit_price | INTEGER | 単価（0以上） |
| stock | INTEGER | 在庫数（0以上） |
| description | VARCHAR(500) | 説明 |
| active | BOOLEAN | 有効フラグ |
| deleted | BOOLEAN | 論理削除フラグ |
| version | INTEGER | 楽観ロック用バージョン |
| created_at / created_by | TIMESTAMP / VARCHAR | 登録日時 / 登録者 |
| updated_at / updated_by | TIMESTAMP / VARCHAR | 更新日時 / 更新者 |
