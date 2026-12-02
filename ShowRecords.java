import java.sql.*;

public class ShowRecords {
    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.JDBC");

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:banking.db");
             Statement s = c.createStatement()) {

            String[] tables = {"customers", "accounts"};

            for (String table : tables) {
                System.out.println("\n===== " + table.toUpperCase() + " =====");

                try (ResultSet r = s.executeQuery("SELECT * FROM " + table)) {
                    ResultSetMetaData m = r.getMetaData();

                    while (r.next()) {
                        for (int i = 1; i <= m.getColumnCount(); i++) {
                            System.out.print(m.getColumnName(i) + ": " + r.getString(i) + " | ");
                        }
                        System.out.println();
                    }
                }
            }
        }
    }
}
