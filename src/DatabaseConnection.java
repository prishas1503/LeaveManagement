import java.sql.*;
public class DatabaseConnection {
     static Connection getConnection(){
    	 Connection con=null;
    	 try {
    		 Class.forName("com.mysql.cj.jdbc.Driver");
    		 con=DriverManager.getConnection(
    				 "jdbc:mysql://localhost:3306/leavemanagement",
    					"root",
    					"root@29");
    		 System.out.println("Database connected");
    				 
    	 }
    	 catch(Exception e) {
    		 System.out.print("Database not connected"+e.getMessage());
    	 }
    	return con;
     }
}
