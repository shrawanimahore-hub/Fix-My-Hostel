
package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/hostel_management";

    private static final String USER = "root";

    // Put your MySQL password here
    private static final String PASSWORD = "Shrawani25#";

    static {
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            System.out.println(
                    "MySQL JDBC Driver loaded successfully."
            );

        } catch (ClassNotFoundException e) {

            System.out.println(
                    "ERROR: MySQL JDBC Driver could not be loaded."
            );

            e.printStackTrace();
        }
    }

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                DB_URL,
                USER,
                PASSWORD
        );
    }
}

