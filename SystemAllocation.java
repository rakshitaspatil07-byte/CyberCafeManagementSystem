import java.sql.*;

public class SystemAllocation {
    public static int allocateSystem(int userId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM systems WHERE is_allocated = FALSE LIMIT 1");
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            int systemId = rs.getInt("id");
            PreparedStatement update = conn.prepareStatement("UPDATE systems SET is_allocated = TRUE WHERE id = ?");
            update.setInt(1, systemId);
            update.executeUpdate();
            conn.close();
            return systemId;
        }
        conn.close();
        return -1;
    }

    public static void freeSystem(int systemId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        PreparedStatement update = conn.prepareStatement("UPDATE systems SET is_allocated = FALSE WHERE id = ?");
        update.setInt(1, systemId);
        update.executeUpdate();
        conn.close();
    }
}
