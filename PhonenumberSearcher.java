package data_eng_package;

import org.apache.http.client.fluent.Request;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class PhonenumberSearcher {
	JsonNode phoneLocation;
	JsonNode phoneCarrier;
	JsonNode phoneMessaging;
	JsonNode phoneValidation;
	JsonNode phoneRisk;
	JsonNode phoneBreaches;
	
	private String lineType; //フリーダイヤル(toll free)の場合フリーダイヤル
	private String countryName; //国名
	private String region; //地域名
	private String lineStatus; //回線が今も生きているか(active)の場合は生きている
	private String riskLevel; //過去にスパムやサイバー攻撃が行われたことがあるか
	private boolean isDisposable; //使い捨てでないか(falseの場合使い捨てでない)
	private boolean isAbuseDetected; //フィッシング詐欺などが検出されていないか
	private int totalBreaches; //過去のWebサイト等の個人情報流出事件のリストに含まれていないか
	
	// 環境変数からAbstractAPIのキーを取得
	private static final String ABSTRACT_API_KEY = System.getenv("ABSTRACT_PHONE_API_KEY");

	public PhonenumberSearcher(String phoneNumber) {
		try{
			if (ABSTRACT_API_KEY == null) {
				throw new IllegalStateException("環境変数 'ABSTRACT_PHONE_API_KEY' が設定されていません。");
			}

			// URL部分を環境変数変数で動的に組み立てる
			String url = "https://phoneintelligence.abstractapi.com/v1/?api_key=" + ABSTRACT_API_KEY + "&phone=" + phoneNumber;
			String content = String.valueOf(Request.Get(url).execute().returnContent());
			
			ObjectMapper mapper = new ObjectMapper();
			JsonNode root = mapper.readTree(content);
			
			phoneCarrier = root.get("phone_carrier");
			lineType = phoneCarrier.get("line_type").asText();
			
			phoneLocation = root.get("phone_location");
			countryName = phoneLocation.get("country_name").asText();
			region = phoneLocation.get("region").asText();
			
			phoneValidation = root.get("phone_validation");
			lineStatus = phoneValidation.get("line_status").asText();
			
			phoneRisk = root.get("phone_risk");
			riskLevel = phoneRisk.get("risk_level").asText();
			isDisposable = phoneRisk.get("is_disposable").asBoolean();
			isAbuseDetected = phoneRisk.get("is_abuse_detected").asBoolean();
			
			phoneBreaches = root.get("phone_breaches");
			totalBreaches = phoneBreaches.get("total_breaches").asInt();
			
		}catch(Exception e) {
			System.out.println("error");
			e.printStackTrace();
		}
	}
	
	public String getRegion() {
		if(countryName.equals("JP") || countryName.equals("Japan")) {
			return region;
		}else {
			return "海外からの発信";
		}
	}
	
	public int returnPoint() {
		int point = 40;
		
		if(lineStatus.equals("active")) {
			point += 10;
		}
		
		if(lineType.equals("toll free")) {
			point -= 10;
		}
		
		if(riskLevel.equals("high")) {
			point -= 30;
		}else if(riskLevel.equals("medium")) {
			point -= 15;
		}
		
		if(isDisposable == true) {
			point -= 20;
		}
		
		if(isAbuseDetected == true) {
			point -= 40;
		}
		
		if(totalBreaches >= 1) {
			point -= 10;
		}
		
		System.out.println("回線リスク分析" + (float)point/50 * 100 + "%");
		
		return point;
	}


	public static void main(String[] args) {
		PhonenumberSearcher searcher = new PhonenumberSearcher("+81492265599");
		System.out.println(searcher.getRegion());
	}
}