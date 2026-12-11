/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package pkgfinal.project.comprog;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

/**
 *
 * @author ASUS
 */
public class AddpatientTabbed extends javax.swing.JFrame {

    /**
     * Creates new form AddpatientTabbed
     */
    public AddpatientTabbed() {
        initComponents();
        try (Connection connection = dbconnection.connect()) {
            databaseAvailable = true;
            roomCombo();
            docTypez();
            VacantandOccupiedroom();
            autoincrementidappointment();
            autoincrementidpatient();
        } catch (SQLException ex) {
            databaseAvailable = false;
        }

        //DISABLE COMBOBOXES THAT ARE NOT NEEDED
        HidefieldsINcondition();
        HideFieldsonAppointment();

        OfflinePreview.showIfUnavailable(this, databaseAvailable);
    }

    Connection con;
    PreparedStatement ps;
    ResultSet rs;
    private boolean databaseAvailable;

    String db_driver = "com.mysql.cj.jdbc.Driver";

    

    //INITIALIZATION SO I CAN CALL THIS ON OTHER FRAMES
    public void setTab(int index) {
        jTabbedPane1.setSelectedIndex(index);
    }
    //---------------------------------------------

    //FOR AUTOINCREMENTING IDs
    public void autoincrementidappointment() {
        if (!databaseAvailable) {
            return;
        }

        try (Connection con = dbconnection.connect(); Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery("SELECT id FROM patientlista ORDER BY id DESC LIMIT 1")) {

            if (rs.next()) {

                int id = rs.getInt(1);
                int n = id + 1;
                pid2.setText(Integer.toString(n));
            }

        } catch (SQLException ex) {
            Logger.getLogger(AddpatientTabbed.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void autoincrementidpatient() {
        if (!databaseAvailable) {
            return;
        }

        try (Connection con = dbconnection.connect(); Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery("SELECT id FROM patientlist ORDER BY id DESC LIMIT 1")) {

            if (rs.next()) {

                int id = rs.getInt(1);
                int n = id + 1;
                pid1.setText(Integer.toString(n));
            }

        } catch (SQLException ex) {
            Logger.getLogger(AddpatientTabbed.class.getName()).log(Level.SEVERE, null, ex);
        }
    }



    //---------------------------------------------

    //FOR FILLING THE DOCTOR COMBOBOXES IN ALL TABS
    private void roomCombo() {
        if (!databaseAvailable) {
            return;
        }

        String roomQuery = "SELECT types FROM roomlist WHERE status = 'vacant'";

        try (Connection con = dbconnection.connect(); Statement st = con.createStatement()) {


            try (ResultSet rsRoom = st.executeQuery(roomQuery)) {
                while (rsRoom.next()) {
                    roomlizt.addItem(rsRoom.getString("types"));
                    roomliztUPDATE.addItem(rsRoom.getString("types"));
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

        }

    }
    
    private void docTypez() {
    if (!databaseAvailable) {
        return;
    }

    String specializationQuery = "SELECT DISTINCT specialization FROM doctorlist";

    try (Connection con = dbconnection.connect();
         PreparedStatement ps = con.prepareStatement(specializationQuery);
         ResultSet rs = ps.executeQuery()) {

        typesDoc.removeAllItems(); // Clear previous items
        typesDoc.addItem("SELECT");
        typesDoc1.removeAllItems();
        typesDoc1.addItem("SELECT");

        while (rs.next()) {
            String specialization = rs.getString("specialization");
            typesDoc.addItem(specialization);
            typesDoc1.addItem(specialization);
        }

    } catch (Exception e) {
        e.printStackTrace();  // Use a logger in production
    }
}

    private void docCombo() {
        if (!databaseAvailable) {
            return;
        }

        if (typesDoc.getSelectedItem() == null) {
        System.out.println("No specialization selected.");
        return;
    }
        
            String doctorQuery = "SELECT lastname FROM doctorlist WHERE specialization = ?";

            try (Connection con = dbconnection.connect();
                PreparedStatement psDoctor = con.prepareStatement(doctorQuery)) {

                String docspecial= typesDoc.getSelectedItem().toString();
            psDoctor.setString(1, docspecial);

            try (ResultSet rsDoctor = psDoctor.executeQuery()) {
                doclist.removeAllItems();
                doclist.addItem("SELECT");
                

                while (rsDoctor.next()) {
                    String doctor = rsDoctor.getString("lastname");
                    
                    doclist.addItem("Dr."+doctor);
                    
            }
        }

    } catch (Exception e) {
        e.printStackTrace();  // Use a logger in production
    }
}
    
    private void docComboapp(){
        if (!databaseAvailable) {
            return;
        }
        
        if (typesDoc1.getSelectedItem() == null) {
        System.out.println("No specialization selected.");
        return;
    }
        
            String doctorQuery = "SELECT lastname FROM doctorlist WHERE specialization = ?";

            try (Connection con = dbconnection.connect();
                PreparedStatement psDoctor = con.prepareStatement(doctorQuery)) {

                String docspecial= typesDoc1.getSelectedItem().toString();
            psDoctor.setString(1, docspecial);

            try (ResultSet rsDoctor = psDoctor.executeQuery()) {
                
                doclist1.removeAllItems();
                doclist1.addItem("SELECT");

                while (rsDoctor.next()) {
                    String doctor = rsDoctor.getString("lastname");
                    
                    doclist1.addItem("Dr."+doctor);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();  // Use a logger in production
    }
    }

    //---------------------------------------------

    //FOR REFRESHING THE ROOM COMBOBOXES T^T
    private void VacantandOccupiedroom() {
        if (!databaseAvailable) {
            return;
        }

        String occupiedQuery = "UPDATE roomlist SET status = 'Occupied' WHERE roomID IN "
                + "(SELECT roomID FROM beds GROUP BY roomID HAVING COUNT(*) = COUNT(patient))";

        String vacantQuery = "UPDATE roomlist SET status = 'Vacant' WHERE roomID IN "
                + "(SELECT roomID FROM beds GROUP BY roomID HAVING COUNT(*) > COUNT(patient))";

        try (Connection con = dbconnection.connect(); Statement st = con.createStatement();) {

            st.executeUpdate(occupiedQuery);

            st.executeUpdate(vacantQuery);

        } catch (Exception e) {

        }
    }
    //---------------------------------------------

    //FOR FILLING THE BED COMBOBOXES IN PATIENT AND APPOINTMENTUPDATE TAB
    private void bedlistcombo() {
        if (!databaseAvailable) {
            return;
        }

        bedchoice.removeAllItems();
        bedchoice1.removeAllItems();
        bedchoice.addItem("SELECT BED");
        bedchoice1.addItem("SELECT BED");

        try (Connection con = dbconnection.connect(); Statement st = con.createStatement()) {

            // First Room ID Query
            if (!FORroomID.getText().isEmpty()) {
                int roomIDforBed = Integer.parseInt(FORroomID.getText());
                try (ResultSet rs1 = st.executeQuery("SELECT bednumber FROM beds WHERE patient IS NULL AND roomID = " + roomIDforBed)) {
                    while (rs1.next()) {
                        bedchoice.addItem(rs1.getString("bednumber"));
                    }
                }
            }

            // Second Room ID Query
            if (!FORroomID1.getText().isEmpty()) {
                int roomIDforBedU = Integer.parseInt(FORroomID1.getText());
                try (ResultSet rs2 = st.executeQuery("SELECT bednumber FROM beds WHERE patient IS NULL AND roomID = " + roomIDforBedU)) {
                    while (rs2.next()) {
                        bedchoice1.addItem(rs2.getString("bednumber"));
                    }
                }
            }

            // UPDATE UI
            bedchoice.repaint();
            bedchoice1.repaint();

        } catch (SQLException ex) {
            Logger.getLogger(Table.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    //---------------------------------------------
    //---RESET COMBO BOXES
    private void resetcomboboxes() {

        try {

            roomlizt.removeAllItems();
            roomlizt.addItem("SELECT");
            roomliztUPDATE.removeAllItems();
            roomliztUPDATE.addItem("SELECT");
            bedchoice.removeAllItems();
            bedchoice.addItem("SELECT BED");
            bedchoice1.removeAllItems();
            bedchoice1.addItem("SELECT BED");

            bedlistcombo();
            roomCombo();
        } catch (Exception e) {

        }
    }
    //---------------------------------------------

    //FOR ADDING APPOINTMENTS
    private void addpatientA() {
    try (Connection con = dbconnection.connect()) {
        
        
        
        // Get the selected date and time
        java.util.Date spinnerDate = (java.util.Date) picktimeu.getValue();
        java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm:ss");
        String selectedTime = timeFormat.format(spinnerDate);
        String selectedDate = ((JTextField) dateChooseru.getDateEditor().getUiComponent()).getText();

        
        
        if (fnu.getText().equals("first name") || mnu.getText().equals("middle name") || lnu.getText().equals("last name")) {
                JOptionPane.showMessageDialog(null, "Please Enter Patient Name.");
                return;
            }

            // Validate Doctor Selection
            if (doclist1.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(null, "Please Pick a Doctor.");
                return;
            }
            
            if (selectedDate == null || selectedDate.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select a date before proceeding.");
            return; // Exit the method if the date is not selected
        }
            
            
        // Check if the appointment already exists
        String checkAppointmentSQL = "SELECT COUNT(*) FROM patientlista WHERE appointment = ? AND appointment_time = ? AND doctor=?";
        try (PreparedStatement checkPs = con.prepareStatement(checkAppointmentSQL)) {
            checkPs.setString(1, selectedDate);
            checkPs.setString(2, selectedTime);
            checkPs.setString(3, doclist1.getSelectedItem().toString());
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "This Doctor already has this appointment time taken. Please choose a different time.");
                    return; // Exit the method if the appointment exists
                }
            }
        }

        // FOR INSERTING TO APPOINTMENT TABLE
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO patientlista(firstname, middlename, lastname, age, gender, intent, contact, appointment, appointment_time, doctor) values(?,?,?,?,?,?,?,?,?,?)")) {
            

            ps.setString(1, fnu.getText());
            ps.setString(2, mnu.getText());
            ps.setString(3, lnu.getText());
            ps.setString(4, eju.getText());

            if (gen1.isSelected()) {
                ps.setString(5, "Male");
            } else if (gen2.isSelected()) {
                ps.setString(5, "Female");
            } else {
                JOptionPane.showMessageDialog(null, "Please Select a Gender");
                return; // Exit if gender is not selected
            }

            ps.setString(6, rfcu.getSelectedItem().toString());
            ps.setString(7, nou.getText());
            ps.setString(8, selectedDate);
            ps.setString(9, selectedTime);
            ps.setString(10, doclist1.getSelectedItem().toString());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null, "Saved Successfully");

            
            
            
            fnu.setText("");
            mnu.setText("");
            lnu.setText("");
            eju.setText("");
            buttonGroup1.clearSelection();
            rfcu.setSelectedIndex(0);
            nou.setText("");
            doclist1.setSelectedIndex(0);
            dateChooseru.setDateFormatString(null);
            autoincrementidappointment();
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    //---------------------------------------------

    //FOR GETTING ROOM NUMBER BASED IN THE ROOM TYPE SELECTED  "ROOM (NUMB)"
    private void roomIDnumb() {
        if (!databaseAvailable) {
           return;
        }

        String sqlRoom = "select roomID from roomlist WHERE types =?";
        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(sqlRoom)) {

            if (roomlizt.getSelectedIndex() != 0) {

                ps.setString(1, (String) roomlizt.getSelectedItem());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        FORroomID.setText(rs.getString("roomID"));
                    } else {
                        FORroomID.setText("");
                    }
                }
            } else {

                FORroomID.setText("");

            }

            if (roomliztUPDATE.getSelectedIndex() != 0) {

                ps.setString(1, (String) roomliztUPDATE.getSelectedItem());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {

                        FORroomID1.setText(rs.getString("roomID"));

                    } else {
                        FORroomID1.setText("");
                    }
                }
            } else {
                FORroomID1.setText("");
            }

        } catch (Exception e) {

        }

    }
    //---------------------------------------------

    //FOR ADDING PATIEND ID ON BED TABLE 
    private void addpatientBed() {
        String sqlUpdate = "UPDATE beds SET patient=? WHERE bednumber=? AND roomID=?";

        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(sqlUpdate)) {

            if (jButton3.getText().equals("ATTENDED")) {
                int bednumz = Integer.parseInt(bedchoice1.getSelectedItem().toString());
                int foreignroomIDa = Integer.parseInt(FORroomID1.getText());

                ps.setInt(1, Integer.parseInt(pid1.getText()));
                ps.setInt(2, bednumz);
                ps.setInt(3, foreignroomIDa);

            } else {
                int bedid = Integer.parseInt(bedchoice.getSelectedItem().toString());
                int foreignroomID = Integer.parseInt(FORroomID.getText());

                ps.setInt(1, Integer.parseInt(pid1.getText()));
                ps.setInt(2, bedid);
                ps.setInt(3, foreignroomID);
            }

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(null, "Patient assigned to bed successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "Error: Bed assignment failed.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    //---------------------------------------------
    //___________________________________________________________________WORK ON ADDPATIENT AND ADDPATIENT BED IN APPOINTMENTS_____________________
    //FOR ADDING PATIENTS
    private void addpatient() {

        String sqlpatient = "INSERT INTO patientlist(firstname, middlename, lastname, age, gender, address, height, weight, intent, contact, doctor, room, symptoms) values(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        
        
        try (Connection con = dbconnection.connect();
             PreparedStatement ps = con.prepareStatement(sqlpatient, Statement.RETURN_GENERATED_KEYS)) {

            // Validate Name Fields
            if (fnp.getText().equals("first name") || mnp.getText().equals("middle name") || lnp.getText().equals("last name")) {
                JOptionPane.showMessageDialog(null, "Please Enter Patient Name.");
                return;
            }

            // Validate Doctor Selection
            if (doclist.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(null, "Please Pick a Doctor.");
                return;
            }
            
            if(symptomstext.getText().isEmpty()){
                JOptionPane.showMessageDialog(null, "Please enter a symptom");
                return;
            }
            
            if(rfcp.getSelectedItem().equals("ADMITTANCE") && bedchoice.getSelectedIndex()==0){
                JOptionPane.showMessageDialog(null, "Please select a room and bed.");
                return;
                
            }
                
                ps.setString(1, fnp.getText());
                ps.setString(2, mnp.getText());
                ps.setString(3, lnp.getText());
                ps.setString(4, ejp.getText());

                if (male1.isSelected()) {
                    ps.setString(5, "Male");

                } else if (female2.isSelected()) {
                    ps.setString(5, "Female");
                }else {
                JOptionPane.showMessageDialog(null, "Please Select a Gender");
                return; // Exit if gender is not selected
            }

                ps.setString(6, locText.getText());
                ps.setString(7, heightField.getText());
                ps.setString(8, weightField.getText());
                ps.setString(9, rfcp.getSelectedItem().toString());
                ps.setString(10, nop.getText());

                ps.setString(11, doclist.getSelectedItem().toString());

                if (roomlizt.getSelectedIndex() != 0) {
                    ps.setString(12, "Room " + FORroomID.getText());
                }

                if (roomlizt.getSelectedIndex() == 0) {
                    ps.setString(12, "");
                }

                ps.setString(13, symptomstext.getText());
                ps.executeUpdate();
                
                 ResultSet generatedKeys = ps.getGeneratedKeys();
            if (generatedKeys.next()) {
                pid1.setText(String.valueOf(generatedKeys.getInt(1))); // Display the assigned ID
            }

                if (bedchoice.isEnabled() == true) {
                    addpatientBed();
                }

                JOptionPane.showMessageDialog(null, "Saved Succesfully");
                
                int idAdd = Integer.parseInt(pid1.getText()) + 1;
                pid1.setText(Integer.toString(idAdd));


                fnp.setText("first name");
                fnp.setForeground(new Color(102, 102, 102));

                mnp.setText("middle name");
                mnp.setForeground(new Color(102, 102, 102));

                lnp.setText("last name");
                lnp.setForeground(new Color(102, 102, 102));

                ejp.setText("");
                buttonGroup1.clearSelection();
                locText.setText("purok brgy / city / province");
                locText.setForeground(new Color(102, 102, 102));

                heightField.setText("");
                weightField.setText("");
                rfcp.setSelectedIndex(0);
                nop.setText("");
                typesDoc.setSelectedIndex(0);
                roomlizt.setSelectedIndex(0);
                symptomstext.setText("");
                bedchoice.setSelectedIndex(0);

            

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }
    //---------------------------------------------

    private void addpatientfromappointments() {
    String sqlpatienta = "INSERT INTO patientlist (firstname, middlename, lastname, age, gender, address, height, weight, intent, contact, doctor, room, symptoms) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(sqlpatienta)) {
        
        // Validation checks
        if (fnu.getText().equals("first name") || mnu.getText().equals("middle name") || lnu.getText().equals("last name")) {
            JOptionPane.showMessageDialog(null, "Please Enter Patient Name.");
            return;  
            
        } else if (doclist1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(null, "Please Pick a Doctor.");
            return;  
            
        } else if (rfcu.getSelectedItem().equals("ADMITTANCE") && bedchoice1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(null, "Please select a room and bed.");
            return;  
        } else if(SymptomsField.getText().isEmpty()){
             JOptionPane.showMessageDialog(null, "Please enter a symptoms.");
            return;  
        } else if(weightAppUpdate.getText().equals("KG") || heightAppUpdate.getText().equals("FT")){
            
           JOptionPane.showMessageDialog(null, "Please enter a symptoms.");
           return;
        }

        // Setting prepared statement parameters
        ps.setString(1, fnu.getText());
        ps.setString(2, mnu.getText());
        ps.setString(3, lnu.getText());
        ps.setString(4, eju.getText());

        // Gender selection
        if (gen1.isSelected()) {
            ps.setString(5, "Male");
        } else if (gen2.isSelected()) {
            ps.setString(5, "Female");
        } else {
            ps.setString(5, "Not specified"); // Handle if gender is not selected
        }

        ps.setString(6, locTexta.getText());
        ps.setString(7, heightAppUpdate.getText());
        ps.setString(8, weightAppUpdate.getText());
        
        // Correct index
        ps.setString(9, rfcu.getSelectedItem().toString());
        ps.setString(10, nou.getText());
        ps.setString(11, doclist1.getSelectedItem().toString());

        
       if (roomliztUPDATE.getSelectedIndex() != 0) {
                    ps.setString(12, "Room " + FORroomID.getText());
                }

                if (roomliztUPDATE.getSelectedIndex() == 0) {
                    ps.setString(12, "");
                }

        ps.setString(13, SymptomsField.getText());
        ps.executeUpdate();

        // Additional operations
        if (bedchoice1.isEnabled()) {
            addpatientBed();
        }

        JOptionPane.showMessageDialog(null, "Saved Successfully");

            deleteAttended();  
        
        
            pid3.setText("");
            fnu.setText("first name");
            fnu.setForeground(new Color(102, 102, 102));
            mnu.setText("middle name");
            mnu.setForeground(new Color(102, 102, 102));
            lnu.setText("last name");
            lnu.setForeground(new Color(102, 102, 102));
            eju.setText("");
            buttonGroup1.clearSelection();
            locTexta.setText("purok brgy / city / province");
            locTexta.setForeground(new Color(102, 102, 102));
            heightAppUpdate.setText("");
            weightAppUpdate.setText("");
            rfcu.setSelectedIndex(0);
            nou.setText("");
            doclist1.setSelectedIndex(0);
            roomliztUPDATE.setSelectedIndex(0);
            SymptomsField.setText("");
            bedchoice1.setSelectedIndex(0); 

    } catch (Exception e) {
        e.printStackTrace(); 
        JOptionPane.showMessageDialog(null, "An error occurred: " + e.getMessage());
    }
}

// Method to reset fields

    



    //APPOINTMENT RELATED TABS---------------------
    //--//FOR SEARCHING PATIENTS IN APPOINTMENT//--//
    public void searchAppPatient() {
    String SQLquery = "SELECT * FROM patientlista WHERE id=?";
    String SQLdoc = "SELECT specialization FROM doctorlist WHERE surname_w_prefix=?"; // Assuming doctor_name is the column to match
            fnu.setText("");
            mnu.setText("");
            lnu.setText("");
            eju.setText("");
            buttonGroup1.clearSelection();
            rfcu.setSelectedIndex(0);
            nou.setText("");
            doclist1.setSelectedIndex(0);
    try (Connection con = dbconnection.connect(); 
         PreparedStatement ps = con.prepareStatement(SQLquery)) {

        ps.setString(1, pid3.getText());

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                // Populate patient fields
                pid3.setText(rs.getString(1));
                fnu.setText(rs.getString(2));
                mnu.setText(rs.getString(3));
                lnu.setText(rs.getString(4));
                eju.setText(rs.getString(5));

                gen1.setSelected("Male".equals(rs.getString(6)));
                gen2.setSelected(!"Male".equals(rs.getString(6)));

                rfcu.setSelectedItem(rs.getString(7));
                nou.setText(rs.getString(8));
                ((JTextField) dateChooseru.getDateEditor().getUiComponent()).setText(rs.getString(9));

                java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm:ss");
                java.util.Date timeDate = timeFormat.parse(rs.getString(10));
                picktimeu.setValue(timeDate);

                // Prepare to get the doctor's specialization
                try (PreparedStatement ps1 = con.prepareStatement(SQLdoc)) {
                    String string_doc = rs.getString(11);
                    ps1.setString(1, string_doc); 

                    try (ResultSet rs1 = ps1.executeQuery()) { // Execute the correct prepared statement
                        if (rs1.next()) {
                            typesDoc1.setSelectedItem(rs1.getString(1)); // Set specialization
                            doclist1.setSelectedItem(string_doc); // Set the selected doctor
                        } else {
                            // Handle case where no specialization is found
                            JOptionPane.showMessageDialog(null,"No specialization found for the selected doctor.");
                        }
                    }
                }
            } else {
                pid3.setText("");
                JOptionPane.showMessageDialog(null,"No patient found with the given ID.");
            }
        }
    } catch (Exception e) {
        e.printStackTrace(); // Logging the exception for debugging
    }
}


    //--//FOR UPDATING THE APPOINTMENTS IN APPOINTMENTUPDATE TAB//--//
   public void appointmentUpdate() {
       
       if(pid3.getText().isBlank()){
            JOptionPane.showMessageDialog(rootPane, "No ID selected");
            return;
        }
       
    String sqlUpdate = "UPDATE patientlista SET firstname=?, middlename=?, lastname=?, age=?, gender=?, intent=?, contact=?, appointment=?, appointment_time=?, doctor=? WHERE id=?";

    java.util.Date spinnerDate = (java.util.Date) picktimeu.getValue();
    java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm:ss");
    String selectedTime = timeFormat.format(spinnerDate);
    String selectedDate = ((JTextField) dateChooseru.getDateEditor().getUiComponent()).getText();
    
    try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
        
        // Get the ID of the appointment being updated
        String currentAppointmentId = pid3.getText(); // Assuming pid3 holds the ID of the appointment being updated

        if (selectedDate == null || selectedDate.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select a date before proceeding.");
            return; // Exit the method if the date is not selected
        }
        
        
        // Check if the appointment already exists, excluding the current appointment
        String checkAppointmentSQL = "SELECT COUNT(*) FROM patientlista WHERE appointment = ? AND appointment_time = ? AND doctor = ? AND id != ?";
        try (PreparedStatement checkPs = con.prepareStatement(checkAppointmentSQL)) {
            checkPs.setString(1, selectedDate);
            checkPs.setString(2, selectedTime);
            checkPs.setString(3, doclist1.getSelectedItem().toString());
            checkPs.setString(4, currentAppointmentId); // Exclude the current appointment
            
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "This Doctor already has this appointment time taken. Please choose a different time.");
                    return; // Exit the method if the appointment exists
                }
            }
        }
        
        

        // Set values for the update query
        ps.setString(1, fnu.getText());
        ps.setString(2, mnu.getText());
        ps.setString(3, lnu.getText());
        ps.setString(4, eju.getText());

        // Handle gender selection properly
        if (gen1.isSelected()) {
            ps.setString(5, "Male");
        } else if (gen2.isSelected()) {
            ps.setString(5, "Female");
        } else {
            JOptionPane.showMessageDialog(null, "Please select a gender.");
            return;
        }

        ps.setString(6, rfcu.getSelectedItem().toString());
        ps.setString(7, nou.getText());
        ps.setString(8, selectedDate);
        ps.setString(9, selectedTime);
        ps.setString(10, doclist1.getSelectedItem().toString());
        
        // Set the ID of the appointment being updated
        ps.setString(11, currentAppointmentId);

        // Execute the update
        ps.executeUpdate();

        JOptionPane.showMessageDialog(null, "Updated Successfully");

        // Clear input fields
        fnu.setText("");
        mnu.setText("");
        lnu.setText("");
        eju.setText("");
        buttonGroup1.clearSelection();
        rfcu.setSelectedIndex(0);
        nou.setText("");
        doclist1.setSelectedIndex(0);

    } catch (Exception e) {
        e.printStackTrace(); // Show error details in console
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
    }
}


    //--//FOR DELETING THE APPOINTMENTS//--//
    private void deleteAttended() {
        
        if(pid3.getText().isBlank()){
            JOptionPane.showMessageDialog(rootPane, "No ID selected");
            return;
        }
        String sqldelete = "DELETE FROM patientlista where id='" + pid3.getText() + "'";
        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(sqldelete)) {

            pid3.setText("");
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Removed Successfully");

            
            fnu.setText("");
            mnu.setText("");
            lnu.setText("");
            eju.setText("");
            buttonGroup1.clearSelection();
            rfcu.setSelectedIndex(0);
            nou.setText("");
            doclist1.setSelectedIndex(0);
            dateChooseru.setDateFormatString(null);
            
            
           
            autoincrementidappointment();
        } catch (SQLException ex) {
            Logger.getLogger(AddpatientTabbed.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    //--//FOR AUTOMATICALLY NOT SHOWING FIELDS THAT ARE NOT NEEDED //--//
    public void HideFieldsonAppointment() {

        if (appointmentcombo.getSelectedIndex() == 0) {
            SymptomsField.setEnabled(false);
            weightAppUpdate.setEnabled(false);
            heightAppUpdate.setEnabled(false);
            appbutt.setVisible(true);
            Adelbutt.setVisible(true);
            locTexta.setEnabled(false);

            rfcu.removeAllItems();
            rfcu.addItem("CHECK UP");
            jButton3.setText("ENTER");
        }
        if (appointmentcombo.getSelectedIndex() == 1) {

            SymptomsField.setEnabled(true);
            weightAppUpdate.setEnabled(true);
            heightAppUpdate.setEnabled(true);
            appbutt.setVisible(false);
            Adelbutt.setVisible(false);
            
            locTexta.setEnabled(true);
            rfcu.removeAllItems();
            rfcu.addItem("CHECK UP");
            rfcu.addItem("ADMITTANCE");
            jButton3.setText("ATTENDED");
        }
    }

    public void HidefieldsINcondition() {

        if (rfcp.getSelectedIndex() == 2) {

            roomlizt.setEnabled(true);
            bedchoice.setEnabled(true);

            roomlizt.removeAllItems();
            roomlizt.addItem("SELECT");

            bedchoice.removeAllItems();
            bedchoice.addItem("SELECT BED");

            if (roomlizt.getItemCount() > 1) {
                roomlizt.removeItemAt(roomlizt.getItemCount() - 1);
            }

            if (roomlizt.isEnabled()) {
                roomCombo();
            }
        }
        if (rfcp.getSelectedIndex() == 0 || rfcp.getSelectedIndex() == 1) {

            roomlizt.removeAllItems();
            bedchoice.removeAllItems();

            roomlizt.addItem("SELECT");

            roomlizt.setEnabled(false);
            bedchoice.setEnabled(false);

        }

        if (rfcu.getSelectedIndex() == 1) {

            roomliztUPDATE.setEnabled(true);
            bedchoice1.setEnabled(true);

            roomliztUPDATE.removeAllItems();
            roomliztUPDATE.addItem("SELECT");

            bedchoice1.removeAllItems();
            bedchoice1.addItem("SELECT BED");

            if (roomliztUPDATE.getItemCount() > 1) {
                roomliztUPDATE.removeItemAt(roomliztUPDATE.getItemCount() - 1);
            }

            if (roomliztUPDATE.isEnabled()) {
                roomCombo();
            }
            
            

        }

        if (rfcu.getSelectedIndex() == 0) {

            roomliztUPDATE.removeAllItems();
            roomliztUPDATE.addItem("SELECT");

            bedchoice1.removeAllItems();
            bedchoice1.addItem("SELECT BED");

            roomliztUPDATE.setEnabled(false);
            bedchoice1.setEnabled(false);

        }
        
       
    
    }

    
    
    /*
        //FOR SHOWING THE ROOM OPTIONS IF ADMITTANCE IS SELECTED IN THE REASON FOR COMING
    public void showRoom(){
        
        
        try{
            
            
            
            if(rfcp.getSelectedIndex()==2){
                roomlizt.setVisible(true);
            
            bedchoice.setVisible(true);
            }else if(rfcp.getSelectedIndex()==1){
                roomlizt.setVisible(false);
                roomtext.setVisible(false);
                bedchoice.setVisible(false);
            }else if(rfcp.getSelectedIndex()==0){
                roomlizt.setVisible(false);
                roomtext.setVisible(false);
                bedchoice.setVisible(false);
            }
            
            
            
            
        }catch(Exception e){
            
        }
    
    }
     */
 /*
    //FOR HIDING THE ROOM OPTION IF THE ADMITTANCE OPTION IN REASON FOR COMING IS NOT CHOSEN
    private void hideroom(){
        
        roomlizt.setVisible(false);
        roomtext.setVisible(false);
        roomliztUPDATE.setVisible(false);
        roomUpdateText.setVisible(false);
        bedchoice.setVisible(false);
        bedchoice1.setVisible(false);
        
    }
    //---------------------------------------------
     */

    //FOR FILLING THE ROOM COMBOBOXES IN PATIENT AND APPOINTMENTUPDATE TAB
    /*
    private void roomlistcombo(){
        
        try{
            
           Class.forName(db_driver);
           con=DriverManager.getConnection("jdbc:mysql://localhost:3306/login_hm?allowPublicKeyRetrieval=true&useSSL=false", "root", "Chromeimplant");
            Statement st=con.createStatement();
          
            rs = st.executeQuery("SELECT types FROM roomlist WHERE status = 'vacant'");

            while(rs.next()){
                
                
                roomlizt.addItem(rs.getString("types"));
                roomliztUPDATE.addItem(rs.getString("types"));
            }
            
            if(rfcp.getSelectedIndex()==1 || rfcp.getSelectedIndex()==0){
                
                roomlizt.removeAllItems();
                roomlizt.addItem("SELECT");
            }
            
             st.executeUpdate("UPDATE roomlist SET status = 'occupied' WHERE roomID IN "
            + "(SELECT roomID FROM beds GROUP BY roomID HAVING COUNT(*) = COUNT(patient))");

        st.executeUpdate("UPDATE roomlist SET status = 'vacant' WHERE roomID IN "
            + "(SELECT roomID FROM beds GROUP BY roomID HAVING COUNT(*) > COUNT(patient))");
            
        }catch(Exception e){
            
        }   
    }
     */
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jCalendar1 = new com.toedter.calendar.JCalendar();
        buttonGroup3 = new javax.swing.ButtonGroup();
        jCalendar2 = new com.toedter.calendar.JCalendar();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        lnp = new javax.swing.JTextField();
        fnp = new javax.swing.JTextField();
        mnp = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        female2 = new javax.swing.JRadioButton();
        male1 = new javax.swing.JRadioButton();
        nop = new javax.swing.JTextField();
        ejp = new javax.swing.JTextField();
        typesDoc = new javax.swing.JComboBox<>();
        rfcp = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        symptomstext = new javax.swing.JTextArea();
        heightField = new javax.swing.JTextField();
        weightField = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        roomlizt = new javax.swing.JComboBox<>();
        bedchoice = new javax.swing.JComboBox<>();
        roomnumbz = new javax.swing.JLabel();
        FORroomID = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        doclist = new javax.swing.JComboBox<>();
        jLabel39 = new javax.swing.JLabel();
        jButton6 = new javax.swing.JButton();
        pid1 = new javax.swing.JLabel();
        tablePatient = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        locText = new javax.swing.JTextField();
        jButton4 = new javax.swing.JButton();
        PATIENTBACKGROUND = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        pid3 = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        eju = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        nou = new javax.swing.JTextField();
        jLabel32 = new javax.swing.JLabel();
        gen1 = new javax.swing.JRadioButton();
        gen2 = new javax.swing.JRadioButton();
        roomUpdateText = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        dateChooseru = new com.toedter.calendar.JDateChooser();
        appbutt = new javax.swing.JButton();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        searchB = new javax.swing.JLabel();
        rfcu = new javax.swing.JComboBox<>();
        jLabel38 = new javax.swing.JLabel();
        picktimeu = new javax.swing.JSpinner(new SpinnerDateModel() );
        jLabel21 = new javax.swing.JLabel();
        doclist1 = new javax.swing.JComboBox<>();
        jLabel42 = new javax.swing.JLabel();
        jLabel43 = new javax.swing.JLabel();
        weightAppUpdate = new javax.swing.JTextField();
        heightAppUpdate = new javax.swing.JTextField();
        jLabel44 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        SymptomsField = new javax.swing.JTextArea();
        FORroomID1 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        roomliztUPDATE = new javax.swing.JComboBox<>();
        bedchoice1 = new javax.swing.JComboBox<>();
        jLabel33 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        fnu = new javax.swing.JTextField();
        mnu = new javax.swing.JTextField();
        lnu = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        pid2 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        appointmentcombo = new javax.swing.JComboBox<>();
        locTexta = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        typesDoc1 = new javax.swing.JComboBox<>();
        Adelbutt = new javax.swing.JButton();
        BACKGROUND1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lnp.setBackground(new java.awt.Color(204, 204, 204));
        lnp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        lnp.setForeground(new java.awt.Color(102, 102, 102));
        lnp.setText("last name");
        lnp.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                lnpFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                lnpFocusLost(evt);
            }
        });
        lnp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                lnpActionPerformed(evt);
            }
        });
        jPanel1.add(lnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 180, 180, 30));

        fnp.setBackground(new java.awt.Color(204, 204, 204));
        fnp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        fnp.setForeground(new java.awt.Color(102, 102, 102));
        fnp.setText("first name");
        fnp.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                fnpFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                fnpFocusLost(evt);
            }
        });
        fnp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fnpActionPerformed(evt);
            }
        });
        jPanel1.add(fnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 180, 210, 30));

        mnp.setBackground(new java.awt.Color(204, 204, 204));
        mnp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        mnp.setForeground(new java.awt.Color(102, 102, 102));
        mnp.setText("middle name");
        mnp.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                mnpFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                mnpFocusLost(evt);
            }
        });
        mnp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mnpActionPerformed(evt);
            }
        });
        jPanel1.add(mnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 180, 140, 30));

        jLabel7.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("ID:");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 540, 30, 20));

        buttonGroup1.add(female2);
        female2.setText("FEMALE");
        jPanel1.add(female2, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 260, 70, 30));

        buttonGroup1.add(male1);
        male1.setText("MALE");
        jPanel1.add(male1, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 260, 70, 30));

        nop.setBackground(new java.awt.Color(204, 204, 204));
        nop.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        nop.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(nop, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 400, 260, 30));

        ejp.setBackground(new java.awt.Color(204, 204, 204));
        ejp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        ejp.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(ejp, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 220, 40, 30));

        typesDoc.setBackground(new java.awt.Color(204, 204, 204));
        typesDoc.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        typesDoc.setForeground(new java.awt.Color(0, 0, 0));
        typesDoc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT" }));
        typesDoc.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                typesDocItemStateChanged(evt);
            }
        });
        typesDoc.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                typesDocFocusGained(evt);
            }
        });
        typesDoc.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent evt) {
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {
                typesDocPopupMenuWillBecomeInvisible(evt);
            }
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {
                typesDocPopupMenuWillBecomeVisible(evt);
            }
        });
        typesDoc.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                typesDocMouseClicked(evt);
            }
        });
        typesDoc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                typesDocActionPerformed(evt);
            }
        });
        jPanel1.add(typesDoc, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 540, 170, 30));

        rfcp.setBackground(new java.awt.Color(204, 204, 204));
        rfcp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        rfcp.setForeground(new java.awt.Color(0, 0, 0));
        rfcp.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT", "CHECK UP", "ADMITTANCE" }));
        rfcp.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rfcpItemStateChanged(evt);
            }
        });
        rfcp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rfcpActionPerformed(evt);
            }
        });
        jPanel1.add(rfcp, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 500, 190, 30));

        symptomstext.setColumns(20);
        symptomstext.setRows(5);
        jScrollPane1.setViewportView(symptomstext);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 640, 410, 210));

        heightField.setBackground(new java.awt.Color(204, 204, 204));
        heightField.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        heightField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                heightFieldActionPerformed(evt);
            }
        });
        jPanel1.add(heightField, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 340, 60, 30));

        weightField.setBackground(new java.awt.Color(204, 204, 204));
        weightField.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        jPanel1.add(weightField, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 340, 60, 30));

        jButton2.setText("ENTER");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton2MouseClicked(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 800, 90, 40));

        roomlizt.setBackground(new java.awt.Color(204, 204, 204));
        roomlizt.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        roomlizt.setForeground(new java.awt.Color(0, 0, 0));
        roomlizt.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT" }));
        roomlizt.setToolTipText("");
        roomlizt.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                roomliztItemStateChanged(evt);
            }
        });
        roomlizt.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                roomliztFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                roomliztFocusLost(evt);
            }
        });
        roomlizt.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                roomliztMouseClicked(evt);
            }
        });
        roomlizt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                roomliztActionPerformed(evt);
            }
        });
        jPanel1.add(roomlizt, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 560, 180, -1));

        bedchoice.setBackground(new java.awt.Color(204, 204, 204));
        bedchoice.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        bedchoice.setForeground(new java.awt.Color(0, 0, 0));
        bedchoice.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT BED" }));
        bedchoice.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                bedchoiceItemStateChanged(evt);
            }
        });
        bedchoice.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                bedchoiceFocusGained(evt);
            }
        });
        jPanel1.add(bedchoice, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 590, 180, 30));

        roomnumbz.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        roomnumbz.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(roomnumbz, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 355, 80, 20));

        FORroomID.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        FORroomID.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(FORroomID, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 540, 60, 20));

        jLabel1.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("ROOM:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 560, 70, 30));

        jLabel2.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("REASON FOR COMING:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 500, 220, 30));

        jLabel3.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("CONTACT NO.:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 400, -1, 30));

        jLabel4.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("DOCTORS:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 540, -1, 30));

        jLabel5.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("WEIGHT:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 340, -1, 30));

        jLabel6.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("HEIGHT:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 340, -1, 30));

        jLabel8.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("GENDER:");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, -1, 30));

        jLabel9.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("SYMPTOMS:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 640, -1, 30));

        jLabel10.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("BEDS:");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 590, 70, 30));

        jLabel11.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("PATIENT ID:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, 40));

        jLabel12.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("AGE:");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 220, -1, 30));

        jLabel24.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setText("ADDRESS:");
        jPanel1.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, -1, 30));

        jLabel34.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(255, 255, 255));
        jLabel34.setText("PATIENT INFORMATION");
        jPanel1.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 0, 230, 70));

        doclist.setBackground(new java.awt.Color(204, 204, 204));
        doclist.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        doclist.setForeground(new java.awt.Color(0, 0, 0));
        doclist.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT" }));
        doclist.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                doclistFocusGained(evt);
            }
        });
        doclist.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent evt) {
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {
                doclistPopupMenuWillBecomeInvisible(evt);
            }
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {
                doclistPopupMenuWillBecomeVisible(evt);
            }
        });
        doclist.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                doclistMouseClicked(evt);
            }
        });
        doclist.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                doclistActionPerformed(evt);
            }
        });
        jPanel1.add(doclist, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 570, 170, 30));

        jLabel39.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(0, 0, 0));
        jLabel39.setText("NAME:");
        jPanel1.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, -1, 30));

        jButton6.setText("Update Existing Patient");
        jButton6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton6MouseClicked(evt);
            }
        });
        jPanel1.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 80, -1, -1));

        pid1.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jPanel1.add(pid1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 80, -1, 40));

        tablePatient.setText("TABLE");
        tablePatient.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablePatientMouseClicked(evt);
            }
        });
        jPanel1.add(tablePatient, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 20, -1, 30));

        jPanel3.setBackground(new java.awt.Color(0, 0, 102));
        jPanel3.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 470, 680, 5));

        locText.setBackground(new java.awt.Color(204, 204, 204));
        locText.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        locText.setForeground(new java.awt.Color(102, 102, 102));
        locText.setText("purok brgy / city / province");
        locText.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                locTextFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                locTextFocusLost(evt);
            }
        });
        jPanel1.add(locText, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 300, 300, 30));

        jButton4.setText("MAIN MENU");
        jButton4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton4MouseClicked(evt);
            }
        });
        jPanel1.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 820, -1, -1));

        PATIENTBACKGROUND.setBackground(new java.awt.Color(102, 102, 102));
        PATIENTBACKGROUND.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        PATIENTBACKGROUND.setForeground(new java.awt.Color(0, 0, 0));
        PATIENTBACKGROUND.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkgfinal/project/comprog/images/Patient Information (250 x 350 px).png"))); // NOI18N
        jPanel1.add(PATIENTBACKGROUND, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 700, 1210));

        jTabbedPane1.addTab("PATIENT", jPanel1);

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pid3.setBackground(new java.awt.Color(204, 204, 204));
        pid3.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        pid3.setForeground(new java.awt.Color(0, 0, 0));
        pid3.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        pid3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pid3ActionPerformed(evt);
            }
        });
        jPanel2.add(pid3, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 80, 130, 30));

        jLabel30.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(0, 0, 0));
        jLabel30.setText("REASON FOR COMING:");
        jPanel2.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 530, 250, 30));

        eju.setBackground(new java.awt.Color(204, 204, 204));
        eju.setForeground(new java.awt.Color(0, 0, 0));
        jPanel2.add(eju, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 220, 40, 30));

        jLabel31.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(0, 0, 0));
        jLabel31.setText("CONTACT NO.:");
        jPanel2.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 390, 160, 30));

        nou.setBackground(new java.awt.Color(204, 204, 204));
        nou.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        nou.setForeground(new java.awt.Color(0, 0, 0));
        jPanel2.add(nou, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 390, 260, 30));

        jLabel32.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(0, 0, 0));
        jLabel32.setText("GENDER:");
        jPanel2.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, 90, 30));

        buttonGroup1.add(gen1);
        gen1.setText("MALE");
        jPanel2.add(gen1, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 260, -1, 30));

        buttonGroup1.add(gen2);
        gen2.setText("FEMALE");
        jPanel2.add(gen2, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 260, -1, 30));

        roomUpdateText.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        roomUpdateText.setForeground(new java.awt.Color(0, 0, 0));
        roomUpdateText.setText("ROOM:");
        jPanel2.add(roomUpdateText, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 530, 80, 30));

        jButton3.setText("ENTER");
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton3MouseClicked(evt);
            }
        });
        jPanel2.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 790, 110, 40));

        dateChooseru.setDateFormatString("yyyy-MM-dd");
        jPanel2.add(dateChooseru, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 440, 200, 30));

        appbutt.setText("UPDATE");
        appbutt.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                appbuttMouseClicked(evt);
            }
        });
        appbutt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                appbuttActionPerformed(evt);
            }
        });
        jPanel2.add(appbutt, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 740, 110, 40));

        jLabel35.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(0, 0, 0));
        jLabel35.setText(" ID:");
        jPanel2.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 80, 40, 30));

        jLabel36.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(0, 0, 0));
        jLabel36.setText("AGE:");
        jPanel2.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, 50, 30));

        searchB.setFont(new java.awt.Font("Arial Black", 3, 14)); // NOI18N
        searchB.setForeground(new java.awt.Color(0, 0, 0));
        searchB.setText("SEARCH");
        searchB.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                searchBMouseClicked(evt);
            }
        });
        jPanel2.add(searchB, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 80, 80, 30));

        rfcu.setBackground(new java.awt.Color(204, 204, 204));
        rfcu.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        rfcu.setForeground(new java.awt.Color(0, 0, 0));
        rfcu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CHECK UP" }));
        rfcu.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rfcuItemStateChanged(evt);
            }
        });
        rfcu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rfcuActionPerformed(evt);
            }
        });
        jPanel2.add(rfcu, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 530, 170, 30));

        jLabel38.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(0, 0, 0));
        jLabel38.setText("TIME:");
        jPanel2.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 440, 70, 30));

        picktimeu.setModel(new javax.swing.SpinnerDateModel());
        picktimeu.setEditor(new javax.swing.JSpinner.DateEditor(picktimeu, "hh:mm a"));
        jPanel2.add(picktimeu, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 440, 90, 30));

        jLabel21.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 0));
        jLabel21.setText("DOCTOR:");
        jPanel2.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 570, 100, 30));

        doclist1.setBackground(new java.awt.Color(204, 204, 204));
        doclist1.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        doclist1.setForeground(new java.awt.Color(0, 0, 0));
        doclist1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT" }));
        doclist1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                doclist1FocusGained(evt);
            }
        });
        doclist1.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent evt) {
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {
                doclist1PopupMenuWillBecomeInvisible(evt);
            }
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {
                doclist1PopupMenuWillBecomeVisible(evt);
            }
        });
        doclist1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                doclist1MouseClicked(evt);
            }
        });
        doclist1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                doclist1ActionPerformed(evt);
            }
        });
        jPanel2.add(doclist1, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 600, 170, 30));

        jLabel42.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(0, 0, 0));
        jLabel42.setText("WEIGHT:");
        jPanel2.add(jLabel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 340, 100, 30));

        jLabel43.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(0, 0, 0));
        jLabel43.setText("HEIGHT:");
        jPanel2.add(jLabel43, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 340, 100, 30));

        weightAppUpdate.setBackground(new java.awt.Color(204, 204, 204));
        weightAppUpdate.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        weightAppUpdate.setForeground(new java.awt.Color(102, 102, 102));
        weightAppUpdate.setText("KG");
        weightAppUpdate.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                weightAppUpdateFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                weightAppUpdateFocusLost(evt);
            }
        });
        jPanel2.add(weightAppUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 340, 60, 30));

        heightAppUpdate.setBackground(new java.awt.Color(204, 204, 204));
        heightAppUpdate.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        heightAppUpdate.setForeground(new java.awt.Color(102, 102, 102));
        heightAppUpdate.setText("FT");
        jPanel2.add(heightAppUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 340, 60, 30));

        jLabel44.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(0, 0, 0));
        jLabel44.setText("SYMPTOMS:");
        jPanel2.add(jLabel44, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 640, 140, -1));

        SymptomsField.setColumns(20);
        SymptomsField.setRows(5);
        jScrollPane2.setViewportView(SymptomsField);

        jPanel2.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 640, 300, 170));

        FORroomID1.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        FORroomID1.setForeground(new java.awt.Color(0, 0, 0));
        jPanel2.add(FORroomID1, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 510, 60, 20));

        jLabel46.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(0, 0, 0));
        jLabel46.setText("DATE:");
        jPanel2.add(jLabel46, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 440, 70, 30));

        roomliztUPDATE.setBackground(new java.awt.Color(204, 204, 204));
        roomliztUPDATE.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        roomliztUPDATE.setForeground(new java.awt.Color(0, 0, 0));
        roomliztUPDATE.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT" }));
        roomliztUPDATE.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                roomliztUPDATEItemStateChanged(evt);
            }
        });
        jPanel2.add(roomliztUPDATE, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 530, 180, 30));

        bedchoice1.setBackground(new java.awt.Color(204, 204, 204));
        bedchoice1.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        bedchoice1.setForeground(new java.awt.Color(0, 0, 0));
        bedchoice1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT BED" }));
        bedchoice1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bedchoice1ActionPerformed(evt);
            }
        });
        jPanel2.add(bedchoice1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 570, 180, 30));

        jLabel33.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(0, 0, 0));
        jLabel33.setText("PATIENT ID:");
        jPanel2.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, 40));

        jLabel40.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(0, 0, 0));
        jLabel40.setText("NAME:");
        jPanel2.add(jLabel40, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, -1, 30));

        fnu.setBackground(new java.awt.Color(204, 204, 204));
        fnu.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        fnu.setForeground(new java.awt.Color(102, 102, 102));
        fnu.setText("first name");
        fnu.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                fnuFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                fnuFocusLost(evt);
            }
        });
        fnu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fnuActionPerformed(evt);
            }
        });
        jPanel2.add(fnu, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 180, 210, 30));

        mnu.setBackground(new java.awt.Color(204, 204, 204));
        mnu.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        mnu.setForeground(new java.awt.Color(102, 102, 102));
        mnu.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        mnu.setText("middle name");
        mnu.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                mnuFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                mnuFocusLost(evt);
            }
        });
        mnu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mnuActionPerformed(evt);
            }
        });
        jPanel2.add(mnu, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 180, 140, 30));

        lnu.setBackground(new java.awt.Color(204, 204, 204));
        lnu.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        lnu.setForeground(new java.awt.Color(102, 102, 102));
        lnu.setText("last name");
        lnu.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                lnuFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                lnuFocusLost(evt);
            }
        });
        lnu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                lnuActionPerformed(evt);
            }
        });
        jPanel2.add(lnu, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 180, 180, 30));

        jLabel25.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(0, 0, 0));
        jLabel25.setText("ADDRESS:");
        jPanel2.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, -1, 30));

        jPanel5.setBackground(new java.awt.Color(0, 0, 102));
        jPanel5.setForeground(new java.awt.Color(255, 255, 255));
        jPanel2.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 500, 680, 5));

        pid2.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jPanel2.add(pid2, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 80, -1, 40));

        jLabel45.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(255, 255, 255));
        jLabel45.setText("APPOINTMENT");
        jPanel2.add(jLabel45, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 0, 140, 70));

        jButton1.setText("TABLE");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        jPanel2.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 20, -1, 30));

        appointmentcombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "appointments", "attended" }));
        appointmentcombo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                appointmentcomboItemStateChanged(evt);
            }
        });
        appointmentcombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                appointmentcomboActionPerformed(evt);
            }
        });
        jPanel2.add(appointmentcombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 110, 130, -1));

        locTexta.setBackground(new java.awt.Color(204, 204, 204));
        locTexta.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        locTexta.setForeground(new java.awt.Color(102, 102, 102));
        locTexta.setText("purok brgy / city / province");
        locTexta.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                locTextaFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                locTextaFocusLost(evt);
            }
        });
        jPanel2.add(locTexta, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 300, 280, 30));

        jLabel13.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("ID:");
        jPanel2.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 510, 30, 20));

        jButton5.setText("MAIN MENU");
        jButton5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton5MouseClicked(evt);
            }
        });
        jPanel2.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 820, -1, -1));

        typesDoc1.setBackground(new java.awt.Color(204, 204, 204));
        typesDoc1.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        typesDoc1.setForeground(new java.awt.Color(0, 0, 0));
        typesDoc1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECT" }));
        typesDoc1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                typesDoc1ItemStateChanged(evt);
            }
        });
        typesDoc1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                typesDoc1FocusGained(evt);
            }
        });
        typesDoc1.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent evt) {
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {
                typesDoc1PopupMenuWillBecomeInvisible(evt);
            }
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {
                typesDoc1PopupMenuWillBecomeVisible(evt);
            }
        });
        typesDoc1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                typesDoc1MouseClicked(evt);
            }
        });
        typesDoc1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                typesDoc1ActionPerformed(evt);
            }
        });
        jPanel2.add(typesDoc1, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 570, 170, 30));

        Adelbutt.setText("DELETE");
        Adelbutt.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AdelbuttMouseClicked(evt);
            }
        });
        jPanel2.add(Adelbutt, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 690, 110, 40));

        BACKGROUND1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkgfinal/project/comprog/images/Patient Information (250 x 350 px).png"))); // NOI18N
        jPanel2.add(BACKGROUND1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 1210));

        jTabbedPane1.addTab("APPOINTMENTUPDATE", jPanel2);

        getContentPane().add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 690, 890));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void lnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lnpActionPerformed

    private void fnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fnpActionPerformed

    private void mnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mnpActionPerformed

    private void typesDocFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_typesDocFocusGained
        // TODO add your handling code here:

    }//GEN-LAST:event_typesDocFocusGained

    private void typesDocPopupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_typesDocPopupMenuWillBecomeInvisible
        // TODO add your handling code here:

    }//GEN-LAST:event_typesDocPopupMenuWillBecomeInvisible

    private void typesDocPopupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_typesDocPopupMenuWillBecomeVisible
        // TODO add your handling code here:

    }//GEN-LAST:event_typesDocPopupMenuWillBecomeVisible

    private void typesDocMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_typesDocMouseClicked
        // TODO add your handling code here:

    }//GEN-LAST:event_typesDocMouseClicked

    private void typesDocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_typesDocActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_typesDocActionPerformed

    private void appbuttMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_appbuttMouseClicked
        // TODO add your handling code here:
        appointmentUpdate();
    }//GEN-LAST:event_appbuttMouseClicked

    private void searchBMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_searchBMouseClicked
        // TODO add your handling code here:
        searchAppPatient();
    }//GEN-LAST:event_searchBMouseClicked

    private void doclist1FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_doclist1FocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_doclist1FocusGained

    private void doclist1PopupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_doclist1PopupMenuWillBecomeInvisible
        // TODO add your handling code here:
    }//GEN-LAST:event_doclist1PopupMenuWillBecomeInvisible

    private void doclist1PopupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_doclist1PopupMenuWillBecomeVisible
        // TODO add your handling code here:
    }//GEN-LAST:event_doclist1PopupMenuWillBecomeVisible

    private void doclist1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_doclist1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_doclist1MouseClicked

    private void doclist1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_doclist1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_doclist1ActionPerformed

    private void appbuttActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_appbuttActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_appbuttActionPerformed

    private void rfcpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rfcpActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_rfcpActionPerformed

    private void jButton2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MouseClicked
        // TODO add your handling code here:
        addpatient();
        VacantandOccupiedroom();
        resetcomboboxes();
    }//GEN-LAST:event_jButton2MouseClicked

    private void roomliztActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_roomliztActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_roomliztActionPerformed

    private void rfcuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rfcuActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_rfcuActionPerformed

    private void roomliztMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_roomliztMouseClicked
        // TODO add your handling code here:

    }//GEN-LAST:event_roomliztMouseClicked

    private void rfcpItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rfcpItemStateChanged
        // TODO add your handling code here     
        HidefieldsINcondition();

    }//GEN-LAST:event_rfcpItemStateChanged

    private void bedchoice1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bedchoice1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_bedchoice1ActionPerformed

    private void rfcuItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rfcuItemStateChanged
        // TODO add your handling code here:
        HidefieldsINcondition();
    }//GEN-LAST:event_rfcuItemStateChanged

    private void roomliztItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_roomliztItemStateChanged
        // TODO add your handling code here:
        roomIDnumb();
        bedlistcombo();
    }//GEN-LAST:event_roomliztItemStateChanged

    private void heightFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_heightFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_heightFieldActionPerformed

    private void pid3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pid3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_pid3ActionPerformed

    private void fnuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fnuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fnuActionPerformed

    private void mnuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mnuActionPerformed

    private void lnuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lnuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lnuActionPerformed

    private void fnuFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_fnuFocusGained
        // TODO add your handling code here:
        if (fnu.getText().equals("first name")) {

            fnu.setText("");
            fnu.setForeground(new Color(0, 0, 0));
        }

    }//GEN-LAST:event_fnuFocusGained

    private void fnuFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_fnuFocusLost
        // TODO add your handling code here:
        if (fnu.getText().equals("")) {

            fnu.setText("first name");
            fnu.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_fnuFocusLost

    private void mnuFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_mnuFocusGained
        // TODO add your handling code here:
        if (mnu.getText().equals("middle name")) {

            mnu.setText("");
            mnu.setForeground(new Color(0, 0, 0));
        }
    }//GEN-LAST:event_mnuFocusGained

    private void mnuFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_mnuFocusLost
        // TODO add your handling code here:
        if (mnu.getText().equals("")) {

            mnu.setText("middle name");
            mnu.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_mnuFocusLost

    private void lnuFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_lnuFocusGained
        // TODO add your handling code here:
        if (lnu.getText().equals("last name")) {

            lnu.setText("");
            lnu.setForeground(new Color(0, 0, 0));
        }
    }//GEN-LAST:event_lnuFocusGained

    private void lnuFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_lnuFocusLost
        // TODO add your handling code here:
        if (lnu.getText().equals("")) {

            lnu.setText("last name");
            lnu.setForeground(new Color(102, 102, 102));
        }

    }//GEN-LAST:event_lnuFocusLost

    private void weightAppUpdateFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_weightAppUpdateFocusGained
        // TODO add your handling code here:
        if (weightAppUpdate.getText().equals("KG")) {

            weightAppUpdate.setText("");
            weightAppUpdate.setForeground(new Color(0, 0, 0));
        }
    }//GEN-LAST:event_weightAppUpdateFocusGained

    private void weightAppUpdateFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_weightAppUpdateFocusLost
        // TODO add your handling code here:
        if (weightAppUpdate.getText().equals("")) {

            weightAppUpdate.setText("KG");
            weightAppUpdate.setForeground(new Color(102, 102, 102));

        }
    }//GEN-LAST:event_weightAppUpdateFocusLost

    private void jButton3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MouseClicked
        // TODO add your handling code here:
        if (jButton3.getText().equals("ENTER")) {
            addpatientA();
        }
        if (jButton3.getText().equals("ATTENDED")) {
            addpatientfromappointments();
        }
    }//GEN-LAST:event_jButton3MouseClicked

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
        // TODO add your handling code here:

        Table Table = new Table();
        Table.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton1MouseClicked

    private void tablePatientMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablePatientMouseClicked
        // TODO add your handling code here:
        
        PatientTable PatientTable = new PatientTable();
        PatientTable.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_tablePatientMouseClicked

    private void appointmentcomboItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_appointmentcomboItemStateChanged
        // TODO add your handling code here:
        HideFieldsonAppointment();
    }//GEN-LAST:event_appointmentcomboItemStateChanged

    private void bedchoiceItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_bedchoiceItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_bedchoiceItemStateChanged

    private void roomliztFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_roomliztFocusGained
        // TODO add your handling code here:


    }//GEN-LAST:event_roomliztFocusGained

    private void bedchoiceFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_bedchoiceFocusGained
        // TODO add your handling code here:

    }//GEN-LAST:event_bedchoiceFocusGained

    private void roomliztFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_roomliztFocusLost
        // TODO add your handling code here:

    }//GEN-LAST:event_roomliztFocusLost

    private void fnpFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_fnpFocusGained
        // TODO add your handling code here:

        if (fnp.getText().equals("first name")) {

            fnp.setText("");
            fnp.setForeground(new Color(0, 0, 0));
        }
    }//GEN-LAST:event_fnpFocusGained

    private void fnpFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_fnpFocusLost
        // TODO add your handling code here:

        if (fnp.getText().equals("")) {

            fnp.setText("first name");
            fnp.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_fnpFocusLost

    private void mnpFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_mnpFocusGained
        // TODO add your handling code here:

        if (mnp.getText().equals("middle name")) {

            mnp.setText("");
            mnp.setForeground(new Color(0, 0, 0));
        }
    }//GEN-LAST:event_mnpFocusGained

    private void mnpFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_mnpFocusLost
        // TODO add your handling code here:

        if (mnp.getText().equals("")) {

            mnp.setText("middle name");
            mnp.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_mnpFocusLost

    private void lnpFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_lnpFocusGained
        // TODO add your handling code here:

        if (lnp.getText().equals("last name")) {

            lnp.setText("");
            lnp.setForeground(new Color(0, 0, 0));
        }
    }//GEN-LAST:event_lnpFocusGained

    private void lnpFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_lnpFocusLost
        // TODO add your handling code here:

        if (lnp.getText().equals("")) {

            lnp.setText("last name");
            lnp.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_lnpFocusLost

    private void locTextaFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_locTextaFocusGained
        // TODO add your handling code here:

        if (locTexta.getText().equals("purok brgy / city / province")) {

            locTexta.setText("");
            locTexta.setForeground(new Color(0, 0, 0));

        }
    }//GEN-LAST:event_locTextaFocusGained

    private void locTextaFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_locTextaFocusLost
        // TODO add your handling code here:

        if (locTexta.getText().equals("")) {

            locTexta.setText("purok brgy / city / province");
            locTexta.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_locTextaFocusLost

    private void locTextFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_locTextFocusGained
        // TODO add your handling code here:
        if (locText.getText().equals("purok brgy / city / province")) {

            locText.setText("");
            locText.setForeground(new Color(0, 0, 0));

        }
    }//GEN-LAST:event_locTextFocusGained

    private void locTextFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_locTextFocusLost
        // TODO add your handling code here:

        if (locText.getText().equals("")) {

            locText.setText("purok brgy / city / province");
            locText.setForeground(new Color(102, 102, 102));
        }
    }//GEN-LAST:event_locTextFocusLost

    private void roomliztUPDATEItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_roomliztUPDATEItemStateChanged
        // TODO add your handling code here:
        roomIDnumb();
        bedlistcombo();
    }//GEN-LAST:event_roomliztUPDATEItemStateChanged

    private void appointmentcomboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_appointmentcomboActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_appointmentcomboActionPerformed

    private void jButton5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton5MouseClicked
        // TODO add your handling code here:
        mainpage mainpage = new mainpage();
        mainpage.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton5MouseClicked

    private void jButton4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton4MouseClicked
        // TODO add your handling code here:
        mainpage mainpage = new mainpage();
        mainpage.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton4MouseClicked

    private void jButton6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton6MouseClicked
        // TODO add your handling code here:
        UpdatePatient UpdatePatient= new UpdatePatient();
        UpdatePatient.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton6MouseClicked

    private void doclistFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_doclistFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_doclistFocusGained

    private void doclistPopupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_doclistPopupMenuWillBecomeInvisible
        // TODO add your handling code here:
    }//GEN-LAST:event_doclistPopupMenuWillBecomeInvisible

    private void doclistPopupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_doclistPopupMenuWillBecomeVisible
        // TODO add your handling code here:
    }//GEN-LAST:event_doclistPopupMenuWillBecomeVisible

    private void doclistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_doclistMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_doclistMouseClicked

    private void doclistActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_doclistActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_doclistActionPerformed

    private void typesDoc1FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_typesDoc1FocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_typesDoc1FocusGained

    private void typesDoc1PopupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_typesDoc1PopupMenuWillBecomeInvisible
        // TODO add your handling code here:
    }//GEN-LAST:event_typesDoc1PopupMenuWillBecomeInvisible

    private void typesDoc1PopupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent evt) {//GEN-FIRST:event_typesDoc1PopupMenuWillBecomeVisible
        // TODO add your handling code here:
    }//GEN-LAST:event_typesDoc1PopupMenuWillBecomeVisible

    private void typesDoc1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_typesDoc1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_typesDoc1MouseClicked

    private void typesDoc1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_typesDoc1ActionPerformed
        // TODO add your handling code here:
  
    }//GEN-LAST:event_typesDoc1ActionPerformed

    private void typesDoc1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_typesDoc1ItemStateChanged
        // TODO add your handling code here:
        docComboapp();
    }//GEN-LAST:event_typesDoc1ItemStateChanged

    private void typesDocItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_typesDocItemStateChanged
        // TODO add your handling code here:
        docCombo();
    }//GEN-LAST:event_typesDocItemStateChanged

    private void AdelbuttMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AdelbuttMouseClicked
        // TODO add your handling code here:
        deleteAttended();
        
        
    }//GEN-LAST:event_AdelbuttMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AddpatientTabbed.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AddpatientTabbed.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AddpatientTabbed.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AddpatientTabbed.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AddpatientTabbed().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Adelbutt;
    private javax.swing.JLabel BACKGROUND1;
    private javax.swing.JLabel FORroomID;
    private javax.swing.JLabel FORroomID1;
    private javax.swing.JLabel PATIENTBACKGROUND;
    private javax.swing.JTextArea SymptomsField;
    private javax.swing.JButton appbutt;
    private javax.swing.JComboBox<String> appointmentcombo;
    private javax.swing.JComboBox<String> bedchoice;
    private javax.swing.JComboBox<String> bedchoice1;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private com.toedter.calendar.JDateChooser dateChooseru;
    private javax.swing.JComboBox<String> doclist;
    private javax.swing.JComboBox<String> doclist1;
    private javax.swing.JTextField ejp;
    private javax.swing.JTextField eju;
    private javax.swing.JRadioButton female2;
    private javax.swing.JTextField fnp;
    private javax.swing.JTextField fnu;
    private javax.swing.JRadioButton gen1;
    private javax.swing.JRadioButton gen2;
    private javax.swing.JTextField heightAppUpdate;
    private javax.swing.JTextField heightField;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private com.toedter.calendar.JCalendar jCalendar1;
    private com.toedter.calendar.JCalendar jCalendar2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField lnp;
    private javax.swing.JTextField lnu;
    private javax.swing.JTextField locText;
    private javax.swing.JTextField locTexta;
    private javax.swing.JRadioButton male1;
    private javax.swing.JTextField mnp;
    private javax.swing.JTextField mnu;
    private javax.swing.JTextField nop;
    private javax.swing.JTextField nou;
    private javax.swing.JSpinner picktimeu;
    private javax.swing.JLabel pid1;
    private javax.swing.JLabel pid2;
    private javax.swing.JTextField pid3;
    private javax.swing.JComboBox<String> rfcp;
    private javax.swing.JComboBox<String> rfcu;
    private javax.swing.JLabel roomUpdateText;
    private javax.swing.JComboBox<String> roomlizt;
    private javax.swing.JComboBox<String> roomliztUPDATE;
    private javax.swing.JLabel roomnumbz;
    private javax.swing.JLabel searchB;
    private javax.swing.JTextArea symptomstext;
    private javax.swing.JButton tablePatient;
    private javax.swing.JComboBox<String> typesDoc;
    private javax.swing.JComboBox<String> typesDoc1;
    private javax.swing.JTextField weightAppUpdate;
    private javax.swing.JTextField weightField;
    // End of variables declaration//GEN-END:variables
}
