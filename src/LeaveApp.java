import java.io.*;
import java.util.*;
import java.sql.*;
import java.time.*;
public class LeaveApp {
      public static void main(String[] args) {
    	  Scanner sc=new Scanner(System.in);
    	  System.out.println("Enter employee id");
    	  int i=sc.nextInt();
    	  Connection con=DatabaseConnection.getConnection();
    	  String erole="";
    	  try {
    		  Statement stmt=con.createStatement();
    		  ResultSet rs=stmt.executeQuery("SELECT * FROM employees WHERE id="+i);
    		  if(rs.next()) {
    		  String ename=rs.getString("name");
    		   erole=rs.getString("role");
    		  System.out.println("Welcome "+ename+" ! Role:"+erole);
    		  }else {
    			  System.out.println("Employee not found");
    		  }
    	  }
    	  catch(Exception e) {
    		  System.out.print("Cant fetch data"+e.getMessage());
    	  }
    	  if(erole.equals("Admin")) {
    		 while(true) {
    			 System.out.println("1.Add new Employee.\n2.Delete Employee.\n3.Assign/Change Manager.\n4.Approve/Reject Manager leave.\n5.View all employees.\n6.View all leave request.\n7.Logout.");
    			 System.out.println("Enter a choice:");
    			 int c2=sc.nextInt();
    			 switch(c2) {
    			 case 1:
    				 sc.nextLine();
    				 System.out.println("Enter name:");
    				 String n=sc.nextLine();
    				 System.out.println("Enter role:");
    				 String r=sc.nextLine();
    				 System.out.println("Enter who they want to report:");
    				 int rt=sc.nextInt();
    				 try {
    					 Statement s2=con.createStatement();
    					 String q="INSERT INTO employees(name,role,leave_balance,reports_to)VALUES('"+n+"','"+r+"',20,"+rt+")";
    					 s2.executeUpdate(q);
    					 System.out.println("Successfully added new employee");
    				 }catch(Exception e) {
    					 System.out.println(e.getMessage());
    				 }
    				 break;
    			 case 2:
    				 sc.nextLine();
    				 try {
    					 Statement s2=con.createStatement();
    					 ResultSet r1=s2.executeQuery("SELECT * FROM employees");
    					 while(r1.next()) {
    						 int id=r1.getInt("id");
    						 String name=r1.getString("name");
    						 System.out.println(id+" | "+name);
    					 }
    					 System.out.println("Enter the id of employee who you want to delete:");
    					 int c=sc.nextInt();
    					 if(c!=1) {
    					 Statement s1=con.createStatement();
    					 String q="DELETE FROM employees WHERE id="+c;
    					 s1.executeUpdate(q);
    					 String q1="DELETE FROM leave_request WHERE employee_id="+c;
    					 s1.executeUpdate(q1);
    					 System.out.println("Deletion succcessful");
    					 ResultSet r2=s1.executeQuery("SELECT name FROM employees WHRE reports_to=NULL AND role='Employee'");
    					 while(r2.next()) {
    						 String name=r2.getString("name");
    						 System.out.println(name+" has no manager");
    					 }
    					 }
    					 else {
    						 System.out.println("Admin cant be deleted");
    					 }}
    				 catch(Exception e) {
    					 System.out.println(e.getMessage());
    				 }
    				 break;
    			 case 3:
    				 sc.nextLine();
    				 try {
    					 Statement s1=con.createStatement();
    					 ResultSet r1=s1.executeQuery("SELECT * FROM employees");
    					 while(r1.next()) {
    						 int id=r1.getInt("id");
    						 String name=r1.getString("name");
    						 int re=r1.getInt("reports_to");
    						 System.out.println(id+" | "+name+" | "+re);	 
    					 }
    					 System.out.println("Enter employee id who you want to change/assign manager:");
    					 int c=sc.nextInt();
    					 Statement s2=con.createStatement();
    					 ResultSet r2=s2.executeQuery("SELECT reports_to FROM employees WHERE id="+c);
    					 if(r2.next()) {
    						 Object  rtt=r2.getObject("reports_to");
    						 if(rtt==null) {
    							 System.out.println("No Manager assigned yet ");
    						 }
    						 else {
    							 System.out.println("Employee reports to Manager id"+rtt);
    						 }
    					 }
    					 Statement s3=con.createStatement();
    					 ResultSet r3=s3.executeQuery("SELECT id,name FROM employees WHERE role='Manager'");
    					 while(r3.next()) {
    						 int id=r3.getInt("id");
    						 String name=r3.getString("name");
    						 System.out.println(id+" | "+name);
    					 }
    					 System.out.println("Enter Manager id who you want to assign to Employee id"+c);
    					 int m=sc.nextInt();
    					 Statement s4=con.createStatement();
    					 String q2="UPDATE employees SET reports_to="+m+" WHERE id="+c;
    					 s4.executeUpdate(q2);
    					
    				 }catch(Exception e) {
    					 System.out.println(e.getMessage());
    				 }
    				 break;
    			 case 4:
    				 sc.nextLine();
   				  try {
   					  Statement s5=con.createStatement();
   					  ResultSet r5=s5.executeQuery("SELECT lr.request_id,e.name,lr.from_date,lr.to_date,lr.status "+
   	    					  "FROM leave_request lr "+
 					  			"JOIN employees e On lr.employee_id=e.id "+
 					  "WHERE e.role='Manager' AND lr.status='Pending'");
   					  while(r5.next()) {
   						  int rid=r5.getInt("request_id");
   						  String name1=r5.getString("name");
   						  String fd2=r5.getString("from_date");
   						  String td2=r5.getString("to_date");
   						  String s1=r5.getString("status");
   						  System.out.println(rid+" Name:"+name1+" From date:"+fd2+" to To Date:"+td2+" Status:"+s1);
   						  
   					  }
   					  System.out.println("Enter request id which you want to Approve/Reject:");
						  int x=sc.nextInt();
						  sc.nextLine();
						  System.out.println("Enter A/R for Accept or Reject:");
						  char ch=sc.next().charAt(0);
						  if(ch=='A') {
							  String q2="UPDATE leave_request SET status='Approved' WHERE request_id="+x;
							  s5.executeUpdate(q2);
							  ResultSet rr=s5.executeQuery("SELECT employee_id,from_date,to_date FROM leave_request WHERE request_id="+x);
							  if(rr.next()) {
								  int ei=rr.getInt("employee_id");
								  String fdd=rr.getString("from_date");
								  String tdd=rr.getString("to_date");
								  long d=java.sql.Date.valueOf(tdd).getTime()-java.sql.Date.valueOf(fdd).getTime();
			    				  int day=(int)(d/(1000*60*60*24))+1;
			    				  Statement s6=con.createStatement();
			    				  String qq="UPDATE employees SET leave_balance=leave_balance-"+day+" WHERE id="+ei;
			    				  s6.executeUpdate(qq);
							  }
							  
						  }
						  else {
							  String q3="UPDATE leave_request SET status='Rejected' WHERE request_id="+x;
							  s5.executeUpdate(q3);
						  }
   					  }catch(Exception e) {
   						  System.out.println(e.getMessage());
   					  
   					  		}
    				 break;
    			 case 5:
    				 sc.nextLine();
    				 try {
    				 Statement s1=con.createStatement();
    				 ResultSet r1=s1.executeQuery("SELECT * FROM employees");
    				 while(r1.next()) {
    					 int id=r1.getInt("id");
    					 String name=r1.getString("name");
    					 String role=r1.getString("role");
    					 System.out.println(id+"-"+name+" Role:"+role);
    				 }
    				 }catch(Exception e) {
    					 System.out.println(e.getMessage());
    				 }
    				 break;
    			 case 6:
    				 sc.nextLine();
    				 try {
    					 Statement s1=con.createStatement();
    					 ResultSet r1=s1.executeQuery("SELECT lr.request_id,e.name,lr.from_date,lr.to_date,lr.status "+
    					 		"FROM leave_request lr "+
    							 "JOIN employees e ON lr.employee_id=e.id");
    					 while(r1.next()) {
    						 int ri=r1.getInt("request_id");
    						 String  name=r1.getString("name");
    						 String fd=r1.getString("from_date");
    						 String td=r1.getString("to_date");
    						 String s=r1.getString("status");
    						 System.out.println(ri+" | "+name+" | "+fd+" | "+td+" | "+s);
    					 }
    				 }catch(Exception e) {
    					 System.out.println(e.getMessage());
    				 }
    				 break;
    			 case 7:
    				 System.exit(0);
    			 }
    		 }
    	  }
    	  else if(erole.equals("Manager")) {
    		  while(true) {
    			  System.out.println("1.Apply Leave.\n2.Cancel Leave Request.\n3.Approve/Reject Leave Request.\n4.View Team Leave Request.\n5.Check Leave Balance.\n6.Logout");
    			  System.out.println("Enter a choice:");
    			  int c1=sc.nextInt();
    			  switch(c1) {
    			  case 1:
    				  sc.nextLine();
    				  System.out.println("Enter from date(YYYY-MM-DD):");
    				  String fd=sc.nextLine();
    				  System.out.println("Enter to date(YYYY-MM-DD):");
    				  String td=sc.nextLine();
    				  java.time.LocalDate today = java.time.LocalDate.now();
    				  java.time.LocalDate fdate=java.time.LocalDate.parse(fd);
    				  if(fdate.isBefore(today)){
    					  System.out.println("Cant apply leave for past days");
    				  }
    				  else {
    				  long d=java.sql.Date.valueOf(td).getTime()-java.sql.Date.valueOf(fd).getTime();
    				  int day=(int)(d/(1000*60*60*24))+1;
    				  try {
    				  Statement s=con.createStatement();
    				  ResultSet r4=s.executeQuery("SELECT leave_balance FROM employees WHERE id="+i);
    				  if(r4.next()) {
    					  int co=r4.getInt("leave_balance");
    					  if(day>co) {
    						  System.out.println("Leave count exceeded! Balance leave count "+co);
    						  
    					  }else {
    						  String q="INSERT INTO leave_request(employee_id,from_date,to_date,status)VALUES("+i+",'"+fd+ "','"+td+"','Pending')";
    	    				  s.executeUpdate(q);
    	    				  System.out.println("Apply for leave successful");
    					  }
    				  }}
    				  catch(Exception e) {
    					  System.out.println("Not applied"+e.getMessage());
    				  }}
    				  break;
    			  case 2:
    				  sc.nextLine();
   				   try {
   					   Statement s1=con.createStatement();
   					   ResultSet r1=s1.executeQuery("SELECT * FROM leave_request WHERE employee_id="+i+ " AND status='Pending'");
   					   while(r1.next()) {
   						   int rid=r1.getInt("request_id");
   						   String fd1=r1.getString("from_date");
   						   String td1=r1.getString("to_date");
   						   System.out.println(rid+":"+fd1+"-"+td1);
   					   }
   					   System.out.println("Enter request id of leave request which you want to cancel:");
   					   int z=sc.nextInt();
   					   String q1="DELETE FROM leave_request WHERE request_id="+z+ " AND status='Pending'";
   					   s1.executeUpdate(q1);
   					   System.out.println("Leave request cancel successful");
   				
   				   }
   				   catch(Exception e) {
   					   System.out.println(e.getMessage());
   				   }
    				  break;
    			  case 3:
    				  sc.nextLine();
    				  try {
    					  Statement s5=con.createStatement();
    					  ResultSet r5=s5.executeQuery("SELECT lr.request_id,e.name,lr.from_date,lr.to_date,lr.status "+
    	    					  "FROM leave_request lr "+
  					  			"JOIN employees e On lr.employee_id=e.id "+
  					  "WHERE e.reports_to="+i+" AND lr.status='Pending'");
    					  while(r5.next()) {
    						  int rid=r5.getInt("request_id");
    						  String name1=r5.getString("name");
    						  String fd2=r5.getString("from_date");
    						  String td2=r5.getString("to_date");
    						  String s1=r5.getString("status");
    						  System.out.println(rid+" Name:"+name1+" From date:"+fd2+" to To Date:"+td2+" Status:"+s1);
    						  
    					  }
    					  System.out.println("Enter request id which you want to Approve/Reject:");
						  int x=sc.nextInt();
						  sc.nextLine();
						  System.out.println("Enter A/R for Accept or Reject:");
						  char ch=sc.next().charAt(0);
						  if(ch=='A') {
							  String q2="UPDATE leave_request SET status='Approved' WHERE request_id="+x;
							  s5.executeUpdate(q2);
							  ResultSet rr=s5.executeQuery("SELECT employee_id,from_date,to_date FROM leave_request WHERE request_id="+x);
							  if(rr.next()) {
								  int ei=rr.getInt("employee_id");
								  String fdd=rr.getString("from_date");
								  String tdd=rr.getString("to_date");
								  long d=java.sql.Date.valueOf(tdd).getTime()-java.sql.Date.valueOf(fdd).getTime();
			    				  int day=(int)(d/(1000*60*60*24))+1;
			    				  //Statement s6=con.createStatement();
			    				  String qq="UPDATE employees SET leave_balance=leave_balance-"+day+" WHERE id="+ei;
			    				  s5.executeUpdate(qq);
							  }
							  
						  }
						  else {
							  String q3="UPDATE leave_request SET status='Rejected' WHERE request_id="+x;
							  s5.executeUpdate(q3);
						  }
    					  }catch(Exception e) {
    						  System.out.println(e.getMessage());
    					  
    					  		}
    				  break;
    			  case 4:
    				  sc.nextLine();
    				  try {
    					  Statement s4=con.createStatement();
    					  ResultSet r4=s4.executeQuery(
    					  	"SELECT lr.request_id,e.name,lr.from_date,lr.to_date,lr.status "+
    					  "FROM leave_request lr "+
    					  			"JOIN employees e On lr.employee_id=e.id "+
    					  "WHERE e.reports_to="+i);
    					  while(r4.next()) {
    						  int rid=r4.getInt("request_id");
    						  String name1=r4.getString("name");
    						  String fd2=r4.getString("from_date");
    						  String td2=r4.getString("to_date");
    						  String s1=r4.getString("status");
    						  System.out.println(rid+" Name:"+name1+" From date:"+fd2+" to To Date:"+td2+" Status:"+s1);
    					  }
    				  }catch(Exception e) {
    					  System.out.print(e.getMessage());
    				  }
    				  break;
    			  case 5:
    				  sc.nextLine();
    				  try {
    					  Statement s3=con.createStatement();
    					  ResultSet r3=s3.executeQuery("SELECT leave_balance FROM employees WHERE id="+i);
    					  if(r3.next()) {
    						  int l=r3.getInt("leave_balance");
    						  System.out.println("Balance leave count:"+l);
    					  }
    				  }catch(Exception e) {
    					  System.out.println(e.getMessage());
    				  }
    				  break;
    			  case 6:
    				  System.exit(0);
    			  }
    				  
    		  }
    	  }
    	  else if(erole.equals("Employee")) {
    		  while(true) {
    			  System.out.println("1.Apply Leave.\n2.Delete/Cancel leave request.\n3.View my request.\n4.Check balance leave count\n5.Logout");
    			  System.out.println("Enter a choice:");
    			  int c=sc.nextInt();
    			  switch(c) {
    			  case 1:
    				  sc.nextLine();
    				  System.out.println("Enter from date(YYYY-MM-DD):");
    				  String fd=sc.nextLine();
    				  System.out.println("Enter to date(YYYY-MM-DD):");
    				  String td=sc.nextLine();
    				  java.time.LocalDate today = java.time.LocalDate.now();
    				  java.time.LocalDate fdate=java.time.LocalDate.parse(fd);
    				  if(fdate.isBefore(today)){
    					  System.out.println("Cant apply leave for past days");
    				  }
    				  else {
    				  long d=java.sql.Date.valueOf(td).getTime()-java.sql.Date.valueOf(fd).getTime();
    				  int day=(int)(d/(1000*60*60*24))+1;
    				  try {
    				  Statement s=con.createStatement();
    				  ResultSet r4=s.executeQuery("SELECT leave_balance FROM employees WHERE id="+i);
    				  if(r4.next()) {
    					  int co=r4.getInt("leave_balance");
    					  if(day>co) {
    						  System.out.println("Leave count exceeded! Balance leave count "+co);
    						  
    					  }else {
    						  String q="INSERT INTO leave_request(employee_id,from_date,to_date,status)VALUES("+i+",'"+fd+ "','"+td+"','Pending')";
    	    				  s.executeUpdate(q);
    	    				  System.out.println("Apply for leave successful");
    					  }
    				  }}
    				  catch(Exception e) {
    					  System.out.println("Not applied"+e.getMessage());
    				  }}
    				  break;
    			  case 2:
    				   sc.nextLine();
    				   try {
    					   Statement s1=con.createStatement();
    					   ResultSet r1=s1.executeQuery("SELECT * FROM leave_request WHERE employee_id="+i+ " AND status='Pending'");
    					   while(r1.next()) {
    						   int rid=r1.getInt("request_id");
    						   String fd1=r1.getString("from_date");
    						   String td1=r1.getString("to_date");
    						   System.out.println(rid+":"+fd1+"-"+td1);
    					   }
    					   System.out.println("Enter request id of leave request which you want to cancel:");
    					   int z=sc.nextInt();
    					   String q1="DELETE FROM leave_request WHERE request_id="+z+ " AND status='Pending'";
    					   s1.executeUpdate(q1);
    					   System.out.println("Leave request cancel successful");
    				
    				   }
    				   catch(Exception e) {
    					   System.out.println(e.getMessage());
    				   }
    				  break;
    			  case 3:
    				  sc.nextLine();
    				  try {
    				  Statement s2=con.createStatement();
    				  ResultSet r2=s2.executeQuery("SELECT * FROM leave_request WHERE employee_id="+i+"");
    				  while(r2.next()) {
    					  int rq=r2.getInt("request_id");
    					  String f1=r2.getString("from_date");
    					  String t1=r2.getString("to_date");
    					  String status=r2.getString("status");
    					  System.out.println(rq+":"+f1+" to "+t1+" Status:"+status);
    				  }
    				  }catch(Exception e) {
    					  System.out.println(e.getMessage());
    				  }
    				  break;
    			  case 4:
    				  sc.nextLine();
    				  try {
    					  Statement s3=con.createStatement();
    					  ResultSet r3=s3.executeQuery("SELECT leave_balance FROM employees WHERE id="+i);
    					  if(r3.next()) {
    						  int l=r3.getInt("leave_balance");
    						  System.out.println("Balance leave count:"+l);
    					  }
    				  }catch(Exception e) {
    					  System.out.println(e.getMessage());
    				  }
    				  break;
    			  case 5:
    				  System.exit(0);
    			  }
    			  
    		  }
    	  }
    			  
      }
}
