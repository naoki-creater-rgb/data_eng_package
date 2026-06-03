package data_eng_package;

import java.util.ArrayList;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

//geminiを使用して信頼性評価を行わせる
public class GenerateTextFromTextInput {
	ArrayList<String> comments;
	ArrayList<String> searchResult;
	
	// 環境変数からGemini APIキーを取得
	private static final String GEMINI_API_KEY = System.getenv("GEMINI_API_KEY");

	public GenerateTextFromTextInput(ArrayList<String> comments, ArrayList<String> searchResult) {
		try {
			this.comments = comments;
			this.searchResult = searchResult;

		} catch (Exception e) {
			System.err.println("エラーが発生しました: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public int returnPoint() {
		if (GEMINI_API_KEY == null) {
			System.err.println("環境変数 'GEMINI_API_KEY' が設定されていません。");
			return 0;
		}

		int point = 0;
		Client client = Client.builder().apiKey(GEMINI_API_KEY).build();

		GenerateContentResponse response = client.models.generateContent(
				"gemini-2.5-flash",
				"以下の口コミと検索結果から、この電話番号の信頼性を0点（詐欺確定）から30点（非常に安全）で採点し、数字のみを出力してください。口コミがない場合は検索結果のみで判定すること ただし、口コミがないということはやや信頼性があるという前提で進めてください 口コミ：" + comments + "検索結果："
						+ searchResult,
				null);

		if (response != null) {
			// 数字以外の文字が含まれていた場合のクラッシュを防ぐ対策を推奨（簡易的なパース）
			try {
				point = Integer.valueOf(response.text().trim());
			} catch (NumberFormatException e) {
				System.err.println("Geminiからの出力が数値に変換できませんでした: " + response.text());
			}
		}
		
		System.out.println("口コミ判定" + (float)point/30 * 100 + "%");
		
		return point;
	}

	public String returnOverview() {
		if (GEMINI_API_KEY == null) {
			return "環境変数 'GEMINI_API_KEY' が設定されていないため、概要を取得できません";
		}

		Client client = Client.builder().apiKey(GEMINI_API_KEY).build();

		GenerateContentResponse response = client.models.generateContent(
				"gemini-2.5-flash",
				"以下の電話番号に対する口コミや、検索結果上位10個の検索結果からその概要を150文字程度でまとめてください　30文字目程度で改行すること　また、特に要素がない場合は口コミに報告されていないことを報告してください　口コミ：" + comments + "検索結果："
						+ searchResult,
				null);
		if (response != null) {
			return response.text();
		} else {
			return "geminiの出力でエラーが発生しました、概要を取得できません";
		}
	}

	public static void main(String[] args) {
		CompanyLookup lookup = new CompanyLookup("+818003009676");
		GoogleLookup google = new GoogleLookup("+818003009676");
		GenerateTextFromTextInput input = new GenerateTextFromTextInput(lookup.getComments(),
				google.getTopResultTitle());
		System.out.println(input.returnOverview());
		System.out.println(input.returnPoint());
	}
}