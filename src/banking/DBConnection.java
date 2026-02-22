package banking;

import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static java.sql.Connection con;

    public static java.sql.Connection getConnection() {
        try {
            String driver = "com.mysql.cj.jdbc.Driver";
            String url = "jdbc:mysql://localhost:3306/BANK";
            String user = "root";
            String pass = "Keerthi@11";

            Class.forName(driver);
            con = DriverManager.getConnection(url, user, pass);

        } catch (Exception e) {
            System.out.println("Database Connection Failed! " + e.getMessage());
        }
        return con;
    }
}