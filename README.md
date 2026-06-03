# 電話番号信頼性評価システム (Phone Intelligence Analyzer)
未知の電話番号に対するリスクや発信元情報を、複数の外部APIおよびWebスクレイピング技術を用いてリアルタイムに収集・分析し、AIによって信頼性をスコアリング・可視化するバックエンドシステム

## システム概要と特徴
架空請求詐欺や迷惑電話などの被害を防ぐため、入力された電話番号の「有効性」「発信地域」「回線リスク」「ネット上の口コミ・検索結果」を多角的に評価。

マルチソース・データ集約: Twilio、AbstractAPI、Google Custom Search、およびWebスクレイピング（jpnumber）から立体的にデータを収集。

AIによるコンテキスト解析: 収集したテキストデータ（口コミ・検索結果）のコンテキストをGemini（gemini-2.5-flash）に評価させ、高度なリスク判定を実現。

ローカルキャッシュ / ホワイト・ブラックリスト管理: 一度調査、またはユーザーが判定した番号はSQLiteデータベースに蓄積し、2回目以降の高速な照会を可能に。

## アーキテクチャと技術スタック
オブジェクト指向設計を意識し、各データソースへのアクセスを個別のクラスにカプセル化している

技術スタック
言語: Java 17+

データベース: SQLite (JDBC)

データ収集: Twilio SDK, AbstractAPI (Phone Validation), Jsoup (Web Scraping)

検索 / AI: Google Custom Search API, Google GenAI SDK (gemini-2.5-flash)

データ解析: Jackson (JSON Parser), Apache HttpClient Fluent

処理フロー・データ構造

```
[ユーザー入力: 電話番号]
       │
       ├──① SQLite 照会（既存リストに存在すれば早期リターン）
       │
       └──② 新規番号の場合、並列的データ収集・解析
             ├── Twilio (番号形式・有効性検証)
             ├── AbstractAPI (回線ステータス、ディスポーザブル判定、リスクレベル)
             ├── Jsoup Web Scraping (「jpnumber」から事業者名・口コミ抽出)
             └── Google Custom Search (検索上位のタイトル取得)
                   │
                   └──③ Gemini API へのデータ投入
                         ├── 信頼度スコアリング (0〜30点)
                         └── 150文字の概要テキスト生成
       │
       ├──④ 総合信頼度算出 (各コンポーネントの減点・加点方式)
       │
       └──⑤ ユーザーによるホワイト/ブラックリストへの手動登録 (SQLiteへ永続化)
```

## データベース設計
| カラム名 | 型 | 制約 | 説明 |
| :--- | :--- | :--- | :--- |
| `phone_number` | TEXT | PRIMARY KEY | 国際規格または国内形式の一意な電話番号 |
| `name` | TEXT | - | 事業者名またはユーザー指定の名称 |
| `type` | TEXT | `CHECK(type IN ('WHITE', 'BLACK'))` | 安全な番号(WHITE) か 拒否番号(BLACK) か |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 登録・更新日時 |

## 動作方法
1. 環境変数の設定
システムを実行する前に、以下の環境変数を設定してください
```
export TWILIO_ACCOUNT_SID="your_twilio_sid"
export TWILIO_AUTH_TOKEN="your_twilio_token"
export GEMINI_API_KEY="your_gemini_key"
export GOOGLE_CUSTOM_SEARCH_API_KEY="your_google_search_key"
export GOOGLE_CUSTOM_SEARCH_CX="your_custom_search_cx"
export ABSTRACT_PHONE_API_KEY="your_abstract_api_key"
```

## 実行方法
Evaluate.java の main メソッドを実行すると、対話型（CUI）のインターフェースが起動します。
