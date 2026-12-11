/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgfinal.project.comprog;

/**
 *
 * @author ASUS
 */
public class SessionManager {
   
    private static int loggedInEmployeeId;

    public static void setEmployeeId(int employeeId) {
        loggedInEmployeeId = employeeId;
    }

    public static int getEmployeeId() {
        return loggedInEmployeeId;
    }
    
    private static String loggedinDoctorName;
    
    public static void setDocName(String dc){
        loggedinDoctorName = dc;
    }
    
    public static String getDocName(){
        return loggedinDoctorName;
    }
}

