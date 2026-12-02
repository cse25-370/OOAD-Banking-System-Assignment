import java.sql.*;

public class ShowTransactions {
    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.JDBC");

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:banking.db");
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM transactions")) {

            ResultSetMetaData m = r.getMetaData();

            for (int i = 1; i <= m.getColumnCount(); i++)
                System.out.print(m.getColumnName(i) + " | ");

            System.out.println();

            while (r.next()) {
                for (int i = 1; i <= m.getColumnCount(); i++)
                    System.out.print(r.getString(i) + " | ");
                System.out.println();
            }
        }
    }
}
