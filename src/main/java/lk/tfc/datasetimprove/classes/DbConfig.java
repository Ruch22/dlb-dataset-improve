package lk.tfc.datasetimprove.classes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConfig {
    private static final String JDBC_URL = "jdbc:mysql://10.20.0.174:3306/kapruka";;
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123";
    
    public static Connection getConnection() throws SQLException {
        try {
            //Class.forName("com.mysql.cj.jdbc.Driver");
            Class.forName("com.mysql.jdbc.Driver");
        } 
        catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
            throw new SQLException("MySQL JDBC Driver not found!", e);
        }

        return DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
    }
}
