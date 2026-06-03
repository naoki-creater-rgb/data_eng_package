package data_eng_package;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
	private static final String DB_URL = "jdbc:sqlite:phone_intelligence.db";
	
	public DatabaseManager() {
		String createTableSQL = "CREATE TABLE IF NOT EXISTS security_list ("
                + "phone_number TEXT PRIMARY KEY, "
                + "name TEXT, "
                + "type TEXT CHECK(type IN ('WHITE', 'BLACK')), "
                + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";
		
		try(Connection conn = DriverManager.getConnection(DB_URL);
		Statement stmt = conn.createStatement()){
			stmt.execute(createTableSQL);
		}catch(SQLException e) {
			e.printStackTrace();
		}
	}
	
	public String checkNumber(String phoneNumber) {
		String sql = "SELECT type, name FROM security_list WHERE phone_number = ?";
		try(Connection conn = DriverManager.getConnection(DB_URL);
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			pstmt.setString(1, phoneNumber);
			ResultSet rs = pstmt.executeQuery();
			if(rs.next()) {
				return rs.getString("type") + ":" + rs.getString("name");
			}
		}catch(SQLException e) {
			e.printStackTrace();
		}
		
		return null;
	}
	
	public void addNumber(String phoneNumber, String name, String type) {
        String sql = "INSERT OR REPLACE INTO security_list(phone_number, name, type) VALUES(?,?,?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, phoneNumber);
            pstmt.setString(2, name);
            pstmt.setString(3, type);
            pstmt.executeUpdate();
            System.out.println("DBに登録しました: " + phoneNumber + " (" + type + ")");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
	
	public static void main(String[] args) {
		DatabaseManager database = new DatabaseManager();
		database.addNumber("0492265599", "自宅の電話番号", "WHITE");
		System.out.println(database.checkNumber("0492265599"));
	}
}
