
package com.foodrescue;
import java.sql.*;

public class DBConnection {
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3307/food_rescue_organization",
            "root",
            "qwerty890"
        );
    }
}