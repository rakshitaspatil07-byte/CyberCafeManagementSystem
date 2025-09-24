import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.println("Enter username:");
            String username = sc.nextLine();
            System.out.println("Enter password:");
            String password = sc.nextLine();

            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                System.out.println("Login successful!");

                int systemId = SystemAllocation.allocateSystem(userId);
                if (systemId != -1) {
                    System.out.println("System allocated: " + systemId);
                    PreparedStatement sessionPS = conn.prepareStatement(
                        "INSERT INTO sessions(user_id, system_id) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
                    sessionPS.setInt(1, userId);
                    sessionPS.setInt(2, systemId);
                    sessionPS.executeUpdate();
                    ResultSet keys = sessionPS.getGeneratedKeys();
                    keys.next();
                    int sessionId = keys.getInt(1);

                    System.out.println("Press Enter to end session...");
                    sc.nextLine();
                    double cost = Billing.endSession(sessionId);
                    SystemAllocation.freeSystem(systemId);
                    System.out.println("Session ended. Total Bill: Rs." + cost);
                } else {
                    System.out.println("No system available!");
                }
            } else {
                System.out.println("Invalid credentials!");
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        sc.close();
    }
}
