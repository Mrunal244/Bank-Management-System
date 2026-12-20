
package bankmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conn {

    public Connection connection;

    public conn() {
        try {
            String url =
                "jdbc:mysql://localhost:3306/BankManagementSystem";

            String username = "root";
            String password = "your_actual_password";

            connection = DriverManager.getConnection(
                url, username, password
            );

            System.out.println("Database Connected Successfully!");

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}

