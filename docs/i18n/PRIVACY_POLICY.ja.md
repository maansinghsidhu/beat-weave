# プライバシーポリシー — BeatWeave

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**アプリケーション:** BeatWeave (`com.northfield.beatweave`)  
**サポート連絡先:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. オフラインファーストアーキテクチャと強制アカウントなし
BeatWeaveはデフォルトで**100%オフライン**で動作するように設計されています。あなたの小説、ブレイク・スナイダーのビートカード、キャラクター関係グラフ、ワードスプリントタイマー、執筆ストリークは、デバイス上のRoom SQLiteデータベースとJetpack DataStoreの好みに従って、デバイス上にローカルに保存されます。BeatWeaveでは**強制的なアカウント作成は不要**であり、**サードパーティ広告は一切表示されません**。

## 2. 権限ポリシー
BeatWeaveは**機密性の高い実行時権限を一切要求しません**（位置情報、マイク、連絡先、永続的なストレージ権限はありません）。物理的なインデックスカードをスキャンしたり、原稿ファイルをインポート/エクスポートしたりする場合、BeatWeaveは権限不要のシステムフォトピッカー（`PickVisualMedia`）およびストレージアクセスフレームワーク（`OpenDocument` / `FileProvider`）を使用するため、明示的に選択した正確なファイルまたは画像のみにアクセスします。

## 3. オプションのGoogleサインインとクラウド同期（Pro）
**Studio Vault**でオプションでGoogleにサインインすると、BeatWeaveはGoogle Credential ManagerおよびFirebase Authentication（Identity Platformテナント `beat-weave-kc2dx`）を使用してアカウントを認証し、ストーリーレコード（`novels`、`beat_cards`、`character_nodes`、`character_edges`、`word_sprints`、設定、AI監査の要約）をプライベートユーザーパス `/users/{uid}/` の下にあるテナント分離型Cloud Firestoreデータベース（`beat-weave`）に同期します。いつでもサインアウトしたり、オフラインで継続したりできます。

## 4. オプションのGemini 2.5 Flash連続性オーディター（Pro）
**Run Beat-Gap Audit**または**Scan Index Card**を明示的に実行すると、BeatWeaveは、連続性の診断を返すかカードを文字起こしする目的でのみ、現在のビートシートJSONまたは選択したインデックスカード画像をGoogleのFirebase AI Logic（`gemini-2.5-flash`）に送信します。オフラインまたは未設定の場合、BeatWeaveはデータを送信することなく、デバイス上で決定論的なローカル構造診断を実行します。

## 5. Google Play Billing
オプションのサブスクリプション（`beatweave_pro_monthly`、`beatweave_pro_yearly`）および買い切り（`beatweave_pro_lifetime`）は、Google Play Billingによって排他的に処理されます。Northfield Software LTDは、決済カードの詳細を受け取ることも保存することもありません。

## 6. データの保持と削除
ローカルのストーリーデータは、プロジェクトを削除するかアプリをアンインストールするまで、デバイスに残ります。オプションでクラウド同期されたFirestoreレコードの削除をリクエストするには、`maanindersinghsidhu@gmail.com` までご連絡ください。
