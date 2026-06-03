package data_eng_package;

import java.util.ArrayList;
import java.util.Scanner;

public class Evaluate {
	public static void evaluate() {
		try(Scanner scanner = new Scanner(System.in);) {
			boolean stop = false;

			int point = 0;

			
			System.out.println("調査したい電話番号を入力してください");
			String phoneNumber_before = scanner.next();

			DatabaseManager db = new DatabaseManager();

			if (db.checkNumber(phoneNumber_before) != null) {
				System.out.println("この番号は登録済みの番号です	" + db.checkNumber(phoneNumber_before));
				stop = true;
			}

			if (!stop) {
				FetchwithTwilio twilio = new FetchwithTwilio(phoneNumber_before);
				String phoneNumber = twilio.getPhoneNumber();

				GoogleLookup googleLookUp = new GoogleLookup(phoneNumber);
				ArrayList<String> searchResult = googleLookUp.getTopResultTitle();

				CompanyLookup companyLookup = new CompanyLookup(phoneNumber);
				String companyName = companyLookup.getCompanyName();
				System.out.println("事業者名：" + companyName);
				ArrayList<String> comments = companyLookup.getComments();
				
				//System.out.println(phoneNumber);

				PhonenumberSearcher numberSearcher = new PhonenumberSearcher(phoneNumber);
				System.out.println(numberSearcher.getRegion() + "からの発信");

				GenerateTextFromTextInput gemini = new GenerateTextFromTextInput(comments, searchResult);

				point += twilio.returnPoint();
				point += numberSearcher.returnPoint();
				point += gemini.returnPoint();

				System.out.println("信頼度：" + point + "%");
				System.out.println("概要：" + gemini.returnOverview());

				System.out.println("この番号を登録しますか？ y/n");
				String answer = scanner.next().toUpperCase();

				if (answer.equals("Y")) {
					while (true) {
						System.out.println("ホワイトリストに登録する場合は'WHITE'を、ブラックリストに登録する場合は'BLACK'を入力してください(登録をキャンセルの場合はqを入力)");
						answer = scanner.next().toUpperCase();

						scanner.nextLine();

						if (answer.equals("WHITE")) {
							System.out.println("事業名を変更する場合は希望する事業名を入力してください");
							answer = scanner.nextLine();
							if (!answer.isEmpty()) {
								companyName = answer;
							}
							db.addNumber(phoneNumber_before, companyName, "WHITE");
							break;
						} else if (answer.equals("BLACK")) {
							System.out.println("事業名を変更する場合は希望する事業名を入力してください");
							answer = scanner.nextLine();
							if (!answer.isEmpty()) {
								companyName = answer;
							}
							db.addNumber(phoneNumber_before, companyName, "BLACK");
							break;
						} else if (answer.equals("Q")) {
							break;
						} else {
							System.out.println("'WHITE'か'BLACK'を入力してください");
						}
					}
				}
			}
		} catch (Exception e) {
			System.out.println("不正な値が検出されました。正しい値を入力してください");
		}

		System.out.println("システムを終了します");

	}

	public static void main(String[] args) {
		Evaluate.evaluate();
	}
}
