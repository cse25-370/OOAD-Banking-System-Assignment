import java.sql.*;

public class CheckDatabase {
    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.JDBC");

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:banking.db");
             Statement s = c.createStatement()) {

            for (String table : new String[]{
                    "customers", "accounts", "transactions", "interest_payments"}) {

                try (ResultSet r = s.executeQuery(
                        "SELECT COUNT(*) FROM " + table)) {
                    r.next();
                    System.out.println(table + ": " + r.getInt(1) + " records");
                }
            }
        }
    }
}