package data_eng_package;

import com.twilio.Twilio;
import com.twilio.rest.lookups.v2.PhoneNumber;

/*
 * getPhoneNumber +81などの国際番号へ電話番号を成形する
 * getValidation falseの場合は日本の番号ではない
 */

public class FetchwithTwilio {
	// 環境変数からTwilioの認証情報を取得
	private static final String ACCOUNT_SID = System.getenv("TWILIO_ACCOUNT_SID");
	private static final String AUTH_TOKEN = System.getenv("TWILIO_AUTH_TOKEN");

	public PhoneNumber phoneNumber;

	public FetchwithTwilio(String number) {
		// 環境変数が設定されているかチェック
		if (ACCOUNT_SID == null || AUTH_TOKEN == null) {
			throw new IllegalStateException("環境変数 'TWILIO_ACCOUNT_SID' または 'TWILIO_AUTH_TOKEN'が設定されていません。");
		}
		
		Twilio.init(ACCOUNT_SID, AUTH_TOKEN);

		phoneNumber = PhoneNumber.fetcher(number).setCountryCode("JP").setFields("validation").fetch();
	}

	public String getPhoneNumber() {
		return phoneNumber.getPhoneNumber().toString();
	}

	//電話番号の有効性を確認する
	public boolean getValidation() {
		return phoneNumber.getValid();
	}
	
	public int returnPoint() {
		int point = 0;
		if(this.getValidation() == false) {
			point += 0;
		}else {
			point += 10;
		}
		System.out.println("番号有効性チェック:" + (float)point/10 * 100 + "%");
		return point;
	}

	public static void main(String[] args) {
		FetchwithTwilio twilio = new FetchwithTwilio("08003009676");
		System.out.println("電話番号：" + twilio.getPhoneNumber() + "\n有効性；" + twilio.getValidation());
		twilio.returnPoint();
	}
}