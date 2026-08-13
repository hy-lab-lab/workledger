# DB設計

## projectsテーブル（MVP）

| カラム | PostgreSQL型 | 制約・用途 |
| --- | --- | --- |
| id | BIGSERIAL | 主キー |
| name | VARCHAR(100) | 必須、案件名 |
| client_name | VARCHAR(100) | 必須、架空の取引先名 |
| status | VARCHAR(20) | 必須、相談中・進行中・保留・完了 |
| start_date | DATE | 必須、開始日 |
| due_date | DATE | 任意、期限 |
| reward_amount | NUMERIC(12, 0) | 必須、0円以上 |
| description | VARCHAR(1000) | 任意、案件メモ |
| created_at | TIMESTAMPTZ | 必須、登録日時 |
| updated_at | TIMESTAMPTZ | 必須、更新日時 |

## work_logsテーブル（MVP公開後）

| カラム | PostgreSQL型 | 制約・用途 |
| --- | --- | --- |
| id | BIGSERIAL | 主キー |
| project_id | BIGINT | projects.idへの外部キー |
| work_date | DATE | 必須、作業日 |
| minutes | INTEGER | 必須、1分以上 |
| note | VARCHAR(500) | 任意、作業内容 |
| created_at | TIMESTAMPTZ | 必須、登録日時 |

案件を削除した場合は、紐づく作業時間も削除する。実質時給は「案件の報酬額 ÷ 作業時間合計（時間）」で計算し、作業時間が0分の場合は表示しない。
