# プライバシーポリシー — KilnMark (`com.northfield.kilnmark`)

**発効日:** 2026年12月28日  
**発行者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** support@northfieldsoftware.co.uk  
**ウェブ参照:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark

## 1. オフラインファーストアーキテクチャ
KilnMarkのコアである銀試金エクスプローラー、英国登録ダイヤモンド解読器、磁器裏印マッチャー、メッキガード、フリマ利益計算機、およびローカルRoomデータベースは、サインインやインターネット接続を必要とせず、デバイス上で100%オフラインで動作します。

## 2. カメラと写真へのアクセス
- **カメラ (`android.permission.CAMERA`) & Android写真ピッカー：** ホールマークや裏印のマクロ写真を明示的に撮影または選択し、ローカルの発見品レコードに添付したり、オプションのAIマクロ解読を実行したりする場合にのみ使用されます。
- ローカル元帳に保存された写真は、明示的にエクスポートまたは共有しない限り、デバイス内に留まります。

## 3. オプションのProサービス（Firebase AIロジック & クラウド同期）
- **Gemini 2.5 Flash マクロ解読（Pro）：** オンライン中にライブAIマクロ解読をトリガーした場合、選択したマクロ画像とオプションのテキスト手がかりのみが、マークを解読するためにFirebase AI Logicを介して送信されます。画像が販売されたり、サードパーティの広告に使用されたりすることはありません。
- **オプションのGoogleサインイン & Cloud Firestore Vault（Pro）：** アカウントサインインは設定で完全にオプションです。有効にすると、保存した発見品、メーカーウォッチリスト、遺品ロットは、テナント分離されたCloud Firestoreデータベース（`kiln-mark`）内の認証済みユーザーID（`/users/{uid}/...`）の下にのみ同期されます。
- **Google Play課金：** サブスクリプションおよび生涯アンロックはGoogle Playによって直接処理されます。KilnMarkは支払いカードの詳細を収集または保存しません。

## 4. データの削除とエクスポート
CSV、プレーンテキスト、PDF（Pro）、またはJSONバックアップを通じていつでもローカル元帳全体をエクスポートしたり、アプリ内の個別のレコードを削除したり、`support@northfieldsoftware.co.uk` に連絡してオプションのクラウド同期レコードの削除を依頼したりできます。
