# プライバシーポリシー — CantorPitch

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh)  
**登録住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先:** maanindersinghsidhu@gmail.com  

## 1. ローカルファーストの音声処理
CantorPitch は、ピッチラボ内で**ライブマイク**モードを有効にした場合にのみ、Android の `RECORD_AUDIO` 権限を使用します。音声バッファは、YIN ピッチおよびビブラートの計算のためにデバイス上の揮発性メモリ内で厳密に処理されます。**マイクの生音声がクラウドストレージに記録されたり、販売されたり、第三者に送信されたりすることは一切ありません。**

## 2. ローカルデータ保存
保存された練習テイク、ボーカル音域プロファイル、およびチューニング設定は、Room と Jetpack DataStore を使用してデバイス上にローカルに保存されます。いつでもテイクのエクスポートや削除が可能です。

## 3. オプションのクラウド同期と AI ボーカルコーチ (Pro)
- **Google サインインと Cloud Firestore:** 完全なオプショナルです。Google Credential Manager を介してサインインすることを選択した場合、プロファイル、練習テイク、およびスタジオ設定は、当社のマルチテナント Firebase Authentication および名前付き Cloud Firestore vault (`cantor-pitch`) 内のオーナー専用アカウントに同期されます。
- **Firebase AI Logic (`gemini-2.5-flash`):** AI ウォームアップ診断をリクエストすると、5分間のドリルを生成するために、構造化された数値テレメトリーのサマリー（音名、セント安定性パーセンテージ、ビブラートの速度/幅、分類されたファッシュ）のみが送信されます。生音声は送信されません。
- **Google Play Billing:** サブスクリプションおよび買い切り購入は、Google Play によって直接処理されます。Northfield Software LTD は、支払いカード番号を収集または保存しません。

## 4. データ削除と連絡先
サインアウト、アプリ内でのローカルテイクの削除、または `maanindersinghsidhu@gmail.com` へのご連絡により、クラウド同期されたレコードの削除をリクエストすることができます。
