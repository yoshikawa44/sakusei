# ⚔️ HabitStep Quest v3.0（クラウド公開・スマホPWA完全対応版）

RPGの育成・達成快感・遊び心を融合させた習慣＆目標管理アプリ **HabitStep Quest v3.0** の、クラウド公開（GitHub + Neon + Render）およびスマホアプリ化（PWA）完全対応パッケージです。

---

## 1. ローカルPC（Eclipse）での起動手順
1. このZIPを解凍します。
2. Eclipse のメニューから **「ファイル」→「インポート」→「Maven」→「既存の Maven プロジェクト」** を選び、解凍した `HabitStep-Quest` フォルダを指定して **「完了」** を押します。
3. `src/main/java/com/habitstep/HabitStepApplication.java` を右クリック → **「実行」→「Java アプリケーション」**。
4. ブラウザで `http://localhost:8080` にアクセスします（初期デモアカウント: `demo` / `demo1234`）。

※ H2コンソール確認時のテーブル名は PostgreSQL 互換のため `USERS`（`SELECT * FROM USERS;`）になっています。

---

## 2. スマホ＆外出先から使えるようにする公開手順（無料）

### ステップ1：GitHubへアップロード
1. GitHub で新しいプライベートリポジトリ（例：`habitstep-quest`）を作成します。
2. 作成画面の **`uploading an existing file`** をクリックし、解凍した `HabitStep-Quest` フォルダの中にある以下をすべてドラッグ＆ドロップして **`Commit changes`** を押します。
   - `src` フォルダ
   - `pom.xml`
   - `Dockerfile`
   - `.gitignore`
   - `README.md`

### ステップ2：Neon（無料PostgreSQL）でデータベース作成
1. [Neon](https://neon.tech/) に GitHub アカウントでログインし、プロジェクトを作成します（Region: **AWS Asia Pacific (Singapore)** 推奨）。
2. 表示される接続文字列 `postgresql://ユーザー名:パスワード@ホスト名/DB名?sslmode=require` を確認し、以下の3つに分けます。
   - `DB_URL`：`jdbc:postgresql://ホスト名/DB名?sslmode=require`
   - `DB_USER`：ユーザー名
   - `DB_PASS`：パスワード

### ステップ3：Render（無料Webサーバー）で公開
1. [Render](https://render.com/) に GitHub アカウントでログインし、**`+ New` → `Web Service`** を選択します。
2. 作成した GitHub リポジトリを連携し、以下を設定します。
   - **Region**：`Singapore`
   - **Language / Runtime**：`Docker`
   - **Instance Type**：`Free`
3. **Environment Variables** に以下の3つを追加し、**`Deploy Web Service`** をクリックします（`SPRING_PROFILES_ACTIVE=prod` は Dockerfile 側で自動設定済みです）。
   - `DB_URL`
   - `DB_USER`
   - `DB_PASS`

### ステップ4：スマホのホーム画面に追加（アプリ化）
公開完了後に発行される `https://〜.onrender.com` をスマホで開きます。
- **iPhone（Safari）**：共有ボタン（□↑）→ **「ホーム画面に追加」**
- **Android（Chrome）**：メニュー（︙）→ **「アプリをインストール」**（または「ホーム画面に追加」）
