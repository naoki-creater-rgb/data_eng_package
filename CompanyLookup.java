package data_eng_package;

import java.util.ArrayList;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 * 電話番号から電話番号、事業者名、コメントを取得する
 */
public class CompanyLookup {

	private class CompanyValues {
		String phoneNumber;
		String companyName;
		ArrayList<String> comments = new ArrayList<>();

		private CompanyValues(String phoneNumber, String companyName) {
			this.phoneNumber = phoneNumber;
			this.companyName = companyName;
		}

		private String getPhoneNumber() {
			return phoneNumber;
		}

		private String getCompanyName() {
			return companyName;
		}

		private void addComment(String comment) {
			comments.add(comment);
		}

		private ArrayList<String> getComments() {
			return comments;
		}
	}

	private CompanyValues values;

	/**
	 * @param phoneNumber 調査したい電話番号
	 */
	public CompanyLookup(String phoneNumber) {
		phoneNumber = phoneNumber.replaceFirst("\\+81", "0");
		String url = "https://www.jpnumber.com/freedial/numberinfo_" + phoneNumber.substring(0, 4) + "_"
				+ phoneNumber.substring(4, 7) + "_" + phoneNumber.substring(7, 10) + ".html#comment";

		try {
			Document doc = Jsoup.connect(url).userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)").get();
			String companyName = doc.select("td:contains(事業者名称) + td").text();

			if (companyName != null) {
				values = new CompanyValues(phoneNumber, companyName);
			} else {
				values = new CompanyValues(phoneNumber, "事業名は不明です");
			}

			Elements comments = doc.select("div.frame-728-gray-l div.content dt");

			for (Element comment : comments) {
				String text = comment.wholeText().trim();
				text = text.replace("\n", "").replace("\r", "");
				values.addComment(text);
			}

		} catch (Exception e) {
			values = new CompanyValues("error", "ソースが取得できませんでした");
			e.printStackTrace();
			System.out.println("error");
		}
	}

	public String getPhoneNumber() {
		return values.getPhoneNumber();
	}

	public String getCompanyName() {
		if (values.getCompanyName() != "") {
			return values.getCompanyName();
		} else {
			return "該当事業名なし";
		}
	}

	public ArrayList<String> getComments() {
		return values.getComments();
	}

	public static void main(String[] args) {
		CompanyLookup company = new CompanyLookup("0120587036");
		System.out.println("電話番号：" + company.getPhoneNumber());
		System.out.println("事業者名：" + company.getCompanyName());
		for(String comment : company.getComments()) {
			System.out.println(comment);
		}
		//company.getComments();
	}

}
