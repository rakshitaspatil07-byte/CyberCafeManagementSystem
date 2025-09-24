import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;

public class Billing {
    public static double endSession(int sessionId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM sessions WHERE id = ?");
        ps.setInt(1, sessionId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            Timestamp start = rs.getTimestamp("start_time");
            LocalDateTime startTime = start.toLocalDateTime();
            LocalDateTime endTime = LocalDateTime.now();
            long minutes = Duration.between(startTime, endTime).toMinutes();
            double cost = minutes * 2.0; // Rs.2 per minute

            PreparedStatement update = conn.prepareStatement("UPDATE sessions SET end_time=?, cost=? WHERE id=?");
            update.setTimestamp(1, Timestamp.valueOf(endTime));
            update.setDouble(2, cost);
            update.setInt(3, sessionId);
            update.executeUpdate();
            conn.close();
            return cost;
        }
        conn.close();
        return 0;
    }
}
