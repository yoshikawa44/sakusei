# HabitStep Quest ｜ スマホ版の起動と公開

Spring BootとThymeleafで作った画面を、スマホのホーム画面から開くPWAとして使います。端末にDockerを入れる必要はありません。外出先からの利用には、次の手順でサーバーを公開してください。ZIPを解凍しただけでは公開されません。

## 1　まずPCで確認する

WindowsでDocker Desktopを起動し、ZIPを元のプロジェクトと別の場所に展開します。例えば C:\Class\HabitStep-Quest です。pom.xml と compose.yaml が並ぶフォルダを開き、エクスプローラー上部のアドレス欄に cmd と入力してEnterを押します。

```cmd
java -version
javac -version
docker compose version
```

JDK 17または21、Docker Compose v2を使います。次のメールアドレスは実際の管理用連絡先に置き換えてください。通知配信サービスに渡るため、学校のルールに合った連絡先を使います。

```cmd
java tools/Setup.java your@example.com
docker compose up -d --build
docker compose logs -f app
```

最初のコマンドは初回だけです。通知用の鍵、定時実行の合言葉、ローカルDBのパスワードを .env に生成します。既存の .env は上書きしません。秘密情報なのでGitHubやチャット、スクリーンショットで共有しないでください。

「Started HabitStepApplication」が出たら Ctrl+C でログ表示を終了し、PCで http://localhost:8080/login を開きます。新規登録でサンプルを追加すると通知を試せます。Docker版ではデモユーザーを作りません。設定後、下の「この端末の通知設定」を開きます。テスト送信にはインターネット接続が必要です。

- 終了は docker compose down です。DBは名前付きボリュームに保持します。-v を付けると消えるため注意してください。
- 修正後は docker compose up -d --build です。初回は依存ライブラリの取得に時間がかかります。
- 8080が使用中なら、.env の最後に LOCAL_PORT=8081 を追記し、再起動して http://localhost:8081/login にアクセスします。起動時の独自メッセージは8080固定です。
- Eclipseから直接開発する場合は「既存 Maven プロジェクト」でインポートし、HabitStepApplication.java を実行します。標準は従来のH2と demo / demo1234 です。Eclipseは .env を自動で読み込まないため、通知の動作確認はDocker版が簡単です。
- ローカルDockerはPC内だけに公開します。スマホでは手順4のHTTPSのURLを使います。H2・ローカルPostgreSQL・Neonのデータは別々です。

## 2　共同開発用のGitHubに反映する

既存の共有リポジトリでは、相方の変更を取り込んだうえで作業ブランチに差分を反映し、レビュー後に既定ブランチに統合してください。別のGit履歴を上書きする必要はありません。新規の場合は非公開リポジトリを使えます。

リポジトリ直下に Dockerfile、pom.xml、src、.github/workflows/reminders.yml、.gitignore、.dockerignore、compose.yaml、tools がある構成を想定しています。.github がアップロードされていること、.env や data が含まれないことを確認してください。定時実行は設定完了までGitHubのActionsで無効にしても構いません。

## 3　NeonとRenderを接続する

1. https://neon.com/ で新しいPostgreSQLプロジェクトを作成し、Connect からホスト、DB名、ユーザー名、パスワードを控えます。既存の大事なDBとは分けてください。起動時にテーブルが自動作成・更新されます。
2. https://render.com/ で New → Web Service を選びGitHubと連携します。対象ブランチとDockerを選び、Dockerfileのある場所をルートにします。料金設定と公開範囲を確認します。
3. RenderのEnvironmentに次の7項目を設定します。鍵の値は .env の各行の最初の = より右側だけをコピーします。ローカル用の LOCAL_DB_PASSWORD は使いません。

|変数|設定値|
|---|---|
|DB_URL|jdbc:postgresql://実際のホスト名/実際のDB名?sslmode=require|
|DB_USER|Neonのユーザー名|
|DB_PASS|Neonのパスワード|
|PUSH_PUBLIC|.env の同名の値|
|PUSH_PRIVATE|.env の同名の値。秘密鍵|
|PUSH_SUBJECT|mailto: で始まる連絡先|
|CRON_SECRET|.env の同名の値。定時実行の認証用|

4. デプロイしてログで起動を確認します。PORTはRenderが渡し、prodはDockerfileで指定済みです。発行された https://〜.onrender.com/login を開き、新規登録します。PCとスマホから同じ公開URL・同じアカウントでログインするとタスクを共有できます。
5. 公開URLは外部からアクセス可能です。デモ自動作成は停止しましたが、既存DBのデモユーザーは削除しません。元の自由登録、短いパスワードを許す仕様、秘密の質問だけでの再設定は残っています。授業用に架空データと専用パスワードで試し、不特定多数に案内する前に本人確認・登録制限・依存ライブラリの更新を検討してください。

## 4　スマホで通知を試す

- iPhoneはiOS 16.4以降のSafariで公開URLを開き、共有 → ホーム画面に追加。追加したアイコンから起動してログインします。
- AndroidはChromeで公開URLを開き、メニューの「アプリをインストール」または「ホーム画面に追加」から起動します。
- クエストボードの「この端末の通知設定」→「通知をオン」→「許可」→「テスト送信」。通知をタップすると /tasks を開きます。セッション切れの場合はログインしてください。
- ログアウト後も通知は継続します。共有端末はログアウト前に「通知をオフ」にします。機種変更や鍵の変更時も一度オフにして再登録します。通知先は主にiPhoneのSafari、AndroidのChromeを想定しています。
- 表示されなければ端末の通知許可、集中モード、HTTPS、ホーム画面からの起動、Renderの鍵3項目を確認します。「送信を受け付けました」は配信サービスが受理した意味です。端末への到着を保証しません。

## 5　PCを閉じても毎日通知を送る

GitHubの対象リポジトリで Settings → Secrets and variables → Actions → New repository secret を開き、次の2項目を登録します。

|名前|値|
|---|---|
|APP_URL|Renderの https://〜.onrender.com の部分のみ。/login は付けません|
|CRON_SECRET|Renderに入れたものと同じ値|

Actions → HabitStep reminders → Run workflow で手動実行します。実行時点の対象者全員に送信されるので、最初はテスト用DBで確認してください。定期実行は既定ブランチ上の .github/workflows/reminders.yml が担当します。ローカルのCompose単体には定期実行機能はありません。

- 日本時間20時17分ごろ、未完了の習慣または期限まで7日以内・期限切れの長期タスクがある場合にまとめて通知します。該当なしなら送信しません。通知受理済みの端末には同日再実行しても送りません。テスト送信は別です。
- 時刻は暫定です。例として日本時間21時30分にするには cron の '17 11 * * *' を '30 12 * * *' に変更します。GitHub ActionsはUTC基準です。混雑やサーバー休止からの復帰により遅延・未実行の可能性があります。
- 403なら両方のCRON_SECRET、503なら鍵の設定や端末の再登録、404ならAPP_URLやブランチを確認します。秘密鍵や合言葉をログに出さないでください。

## 変更箇所と検証範囲

- compose.yaml と tools/Setup.java でローカル環境を準備します。
- PushDevice と PushDeviceRepository が通知先を管理します。設計書には push_device テーブル（id、user_id、endpoint、p256dh、auth、last_sent）とユーザー1対複数端末の関係を追記できます。
- PushController が端末登録・解除・テスト送信・定時実行、ReminderService が条件判定とWeb Pushの送信を担当します。端末ごとの登録はログイン必須で、定時実行は専用の合言葉で認証します。
- tasks.html、app.css、push.js、sw.js が画面と通知受信を担当します。オフラインでのタスク操作は未対応です。
- Java 21の環境でJava 17向けMavenビルド、PostgreSQL 16でprod起動、登録・ログイン・タスク画面、端末登録APIと解除、定時実行の認証、暗号化と署名付き送信リクエストの生成を確認しました。Dockerエンジンでの起動・外部サービスへの公開・スマホへの実配信は未検証です。
