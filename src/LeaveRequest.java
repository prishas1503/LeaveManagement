import java.sql.Date;
public class LeaveRequest {
     int request_id;
     int employee_id;
     Date from_date;
     Date to_date;
     String status;
     LeaveRequest(int request_id,int employee_id,Date from_date,Date to_date,String status){
    	 this.request_id=request_id;
    	 this.employee_id=employee_id;
    	 this.from_date=from_date;
    	 this.to_date=to_date;
    	 this.status=status;
     }
     
}
