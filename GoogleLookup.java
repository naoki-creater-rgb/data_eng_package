package data_eng_package;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import org.apache.http.client.fluent.Request;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/*
 * Web検索を行い、上位の検索結果を変換する
 */
public class GoogleLookup {
	// 環境変数からGoogleカスタム検索の情報を取得
	private static final String API_KEY = System.getenv("GOOGLE_CUSTOM_SEARCH_API_KEY");
	private static final String CX = System.getenv("GOOGLE_CUSTOM_SEARCH_CX");

	private ArrayList<String> topResultTitle = new ArrayList<>();

	public GoogleLookup(String phoneNumber) {
		try {
			if (API_KEY == null || CX == null) {
				throw new IllegalStateException("環境変数 'GOOGLE_CUSTOM_SEARCH_API_KEY' または 'GOOGLE_CUSTOM_SEARCH_CX' が設定されていません。");
			}

			String query = "\"" + phoneNumber + "\"";

			String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);

			String url = String.format("https://www.googleapis.com/customsearch/v1?key=%s&cx=%s&q=%s&gl=jp&hl=ja",
					API_KEY, CX, encodedQuery);

			String jsonResponse = Request.Get(url).execute().returnContent().asString();

			ObjectMapper mapper = new ObjectMapper();
			JsonNode root = mapper.readTree(jsonResponse);

			JsonNode items = root.get("items");
			if (items != null && items.isArray() && items.size() > 0) {
				for (int i = 0; i < items.size(); i++) {
					this.topResultTitle.add(items.get(i).get("title").asText());
				}
			} else {
				this.topResultTitle.add("検索結果なし");
			}
		} catch (Exception e) {
			this.topResultTitle.add("エラー: 検索に失敗しました");
			e.printStackTrace();
		}
	}

	public ArrayList<String> getTopResultTitle() {
		return topResultTitle;
	}

	public static void main(String[] args) {
		GoogleLookup lookup = new GoogleLookup("+818003009676");
		System.out.println("Web検索結果トップ: " + lookup.getTopResultTitle());
	}
}