# WorkLedger

個人事業主向けの案件・工数・売上管理Webアプリです。Java／Spring Bootの個人開発として、要件整理、画面・DB設計、実装、テスト、デバッグ、デプロイまで一通り経験することを目的に開発しています。

ポートフォリオ内の案件名、取引先名、金額、日付はすべて架空です。実際の業務情報は使用していません。

## 現在の機能

- 案件の登録
- 案件一覧とサマリー表示
- 案件詳細
- 案件編集
- 案件削除
- ステータス管理
- 報酬額の登録と合計表示
- 必須項目、文字数、金額、日付範囲の入力値チェック
- 存在しない案件への404応答
- PC／スマートフォン対応の画面

## 使用技術

| 分類 | 技術 |
| --- | --- |
| バックエンド | Java 17、Spring Boot 4.1、Spring MVC |
| DB操作 | Spring Data JPA、Hibernate |
| DB | PostgreSQL（公開環境）、H2（ローカル・テスト） |
| 画面 | Thymeleaf、HTML、CSS |
| テスト | JUnit、Spring Boot Test、MockMvc |
| ビルド | Maven Wrapper |
| 実行環境 | Docker、Render |
| CI | GitHub Actions |

## 構成

```text
ブラウザ
  ↓ HTTPリクエスト
Controller ─ 画面遷移と入力受付
  ↓
Service ───── 登録・更新・削除の処理
  ↓
Repository ── DBへの保存・検索
  ↓
PostgreSQL / H2
```

- `ProjectController`：URLごとのリクエストを受け、表示する画面を決めます。
- `ProjectService`：案件の登録、更新、削除をまとめます。
- `ProjectRepository`：JPAを利用してDBを操作します。
- `Project`：`projects`テーブルと対応するJavaクラスです。
- `ProjectForm`：入力値を受け取り、保存前にチェックします。
- `templates`：Thymeleafで表示するHTMLです。

## ローカルで起動する方法

必要なものはJava 17です。Mavenはプロジェクトに含まれるMaven Wrapperが取得するため、別途インストールする必要はありません。

macOS／Linux：

```bash
./mvnw spring-boot:run
```

Windows：

```powershell
mvnw.cmd spring-boot:run
```

起動後、`http://localhost:8080` を開きます。ローカルではPostgreSQL互換モードのH2を使い、データは `data/` に保存されます。このディレクトリはGitの対象外です。

## テスト

```bash
./mvnw test
```

テストでは本番データと分離したメモリ上のH2を使います。現在は起動、一覧表示、登録、入力値チェック、詳細表示、編集、削除、404応答を検証しています。

## PostgreSQLで起動する設定

`.env.example` を参考に、次の環境変数を公開環境へ登録します。実際の接続情報をGitへ追加しないでください。

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_DEMO_DATA_ENABLED=true`

`SPRING_DATASOURCE_URL` は `jdbc:postgresql://` から始まるJDBC形式を使用します。

## 設計資料

- [MVP要件](docs/01-requirements.md)
- [画面設計](docs/02-screen-design.md)
- [DB設計](docs/03-database-design.md)
- [デバッグ記録](docs/04-debug-log.md)

## 実装上の判断

- 最短で公開するため、バックエンドと画面を1つのSpring Bootアプリにまとめました。
- MVPではログイン機能を省き、CRUD、DB接続、入力値チェックを優先しました。
- ローカルと自動テストはH2、公開環境はPostgreSQLとし、開発のしやすさと公開データの永続性を両立しています。
- ControllerからDBを直接操作せず、Serviceを挟んで役割を分けました。
- ChatGPTをコード生成、調査、レビューの支援に利用し、テスト結果とエラー原因を確認しながら実装しています。

## 現在の制約

- MVPにはログイン機能がなく、公開デモのデータは閲覧者間で共有されます。
- Renderの無料Webサービスは無通信状態が続くと停止するため、初回表示に時間がかかる場合があります。
- DBのスキーマ更新は現在Hibernateが行います。実務向けの次段階ではFlywayなどのマイグレーション管理を追加する想定です。

## 公開後の追加候補

- 作業時間の登録
- 売上・稼働時間の集計
- 実質時給の計算
- ステータス、案件名、期間による検索・絞り込み
- CSV出力
