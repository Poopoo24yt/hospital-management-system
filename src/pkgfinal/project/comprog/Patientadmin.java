/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package pkgfinal.project.comprog;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ASUS
 */
public class Patientadmin extends javax.swing.JFrame {

    /**
     * Creates new form Patientadmin
     */
    public Patientadmin() {
        initComponents();
        showTable();
        HidefieldsINcondition();
        docTypez();
        VacantandOccupiedroom();
        OfflinePreview.showIfUnavailable(this);
    }

    
    private void roomIDnumb() {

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

        } catch (Exception e) {

        }

    }
    
    private void bedlistcombo() {
        bedchoice.removeAllItems();
        
        bedchoice.addItem("SELECT BED");
       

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
           
            // UPDATE UI
            bedchoice.repaint();
           

        } catch (SQLException ex) {
            Logger.getLogger(Table.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void docTypez() {
    String specializationQuery = "SELECT DISTINCT specialization FROM doctorlist";

    try (Connection con = dbconnection.connect();
         PreparedStatement ps = con.prepareStatement(specializationQuery);
         ResultSet rs = ps.executeQuery()) {

        typesDoc.removeAllItems(); // Clear previous items
        typesDoc.addItem("SELECT");


        while (rs.next()) {
            String specialization = rs.getString("specialization");
            typesDoc.addItem(specialization);
            
        }

    } catch (Exception e) {
        e.printStackTrace();  // Use a logger in production
    }
    }
    
    private void docCombo() {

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
    
    private void VacantandOccupiedroom() {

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
    
    private void roomCombo() {

       
        String roomQuery = "SELECT types FROM roomlist WHERE status = 'vacant'";

        try (Connection con = dbconnection.connect(); Statement st = con.createStatement()) {


            try (ResultSet rsRoom = st.executeQuery(roomQuery)) {
                while (rsRoom.next()) {
                    roomlizt.addItem(rsRoom.getString("types"));
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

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
    }
    
    public void showTable() {
    String query = "SELECT * FROM patientlist";

    try (Connection con = dbconnection.connect();
         PreparedStatement ps = con.prepareStatement(query);
         ResultSet rs = ps.executeQuery()) {

        DefaultTableModel model = (DefaultTableModel) table1.getModel();
        model.setRowCount(0); 

        while (rs.next()) {
            String id = rs.getString(1);
            String fn = rs.getString(2);
            String mn = rs.getString(3);
            String ln = rs.getString(4);
            String ej = rs.getString(5);
            String gend = rs.getString(6);
            String loc = rs.getString(7);
            String height = rs.getString(8);
            String weight = rs.getString(9);
            String rfc = rs.getString(10);
            String no = rs.getString(11);
            String docz = rs.getString(12);
            String roomz = rs.getString(13);
            String symp = rs.getString(14);
            String diag=rs.getString(15);
            String pres=rs.getString(16);
            String paid= rs.getString(19);

            Object[] content = {
                id,  
                fn, 
                mn, 
                ln, 
                ej,
                gend, 
                loc,
                height,
                weight,
                rfc, 
                no, 
                docz,
                roomz, 
                symp,
                diag,
                pres,
                paid,

            };

            model.addRow(content);
        }

    } catch (SQLException ex) {
        Logger.getLogger(Table.class.getName()).log(Level.SEVERE, null, ex);
    }
}
    
    public void patientWho() {

        DefaultTableModel modelz = (DefaultTableModel) table1.getModel();

        int selectedRowIndex = table1.getSelectedRow();
         
        if(modelz.getValueAt(selectedRowIndex, 2)!=null){
        String patient = modelz.getValueAt(selectedRowIndex, 0).toString();
        
        
        int patientInt = Integer.parseInt(patient);

        String SQLquery = "SELECT * FROM patientlist WHERE id=" + patientInt;
        String SQLdoc = "SELECT specialization FROM doctorlist WHERE surname_w_prefix=?";
        String SQLroom = "SELECT types FROM roomlist WHERE room=?";
        String SQLbed = "SELECT bednumber FROM beds WHERE patient="+patientInt;

        resetAll();
        try (Connection con = dbconnection.connect(); 
         PreparedStatement ps = con.prepareStatement(SQLquery)) {

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                // Populate patient fields
                
                fnp.setText(rs.getString(2));
                mnp.setText(rs.getString(3));
                lnp.setText(rs.getString(4));
                ejp.setText(rs.getString(5));

                male1.setSelected("Male".equals(rs.getString(6)));
                female2.setSelected(!"Male".equals(rs.getString(6)));

                locText.setText(rs.getString(7));
                heightField.setText(rs.getString(8));
                weightField.setText(rs.getString(9));
                rfcp.setSelectedItem(rs.getString(10));
                nop.setText(rs.getString(11));
                symptomstext.setText(rs.getString(14));
                diagtxt.setText(rs.getString(15));
                prestxt.setText(rs.getString(16));

                // Get doctor's specialization
                String doctorSurname = rs.getString(12);
                try (PreparedStatement ps1 = con.prepareStatement(SQLdoc)) {
                    ps1.setString(1, doctorSurname);
                    try (ResultSet rs1 = ps1.executeQuery()) {
                        if (rs1.next()) {
                            typesDoc.setSelectedItem(rs1.getString(1)); // Set specialization
                            doclist.setSelectedItem(rs.getString(12)); // Set the selected doctor
                        } else {
                            System.out.println("No specialization found for the selected doctor.");
                        }
                    }
                }

                // Get room type
                try (PreparedStatement ps2 = con.prepareStatement(SQLroom)) {
                    ps2.setString(1, rs.getString(13)); // Assuming room is in column 13
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        if (rs2.next()) {
                            roomlizt.addItem(rs2.getString(1));
                            roomlizt.setSelectedItem(rs2.getString(1));
                            
                        }
                    }
                }

                // Get bed number
                try (PreparedStatement ps3 = con.prepareStatement(SQLbed)) {
                    
                    try (ResultSet rs3 = ps3.executeQuery()) {
                        if (rs3.next()) {
                            bedID.setText("BED No."+rs3.getString(1));
                            bedchoice.addItem(rs3.getString(1));
                            bedchoice.setSelectedItem(rs3.getString(1));
                        }
                    }
                }
            } else {
                System.out.println("No patient found with the given ID.");
            }
        }
    } catch (Exception e) {
        e.printStackTrace(); // Logging the exception for debugging
    }
        }
    }
    
    public void resetAll(){
        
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
                bedID.setText("");
                diagtxt.setText("");
                prestxt.setText("");
        
        
    }
    
    public void PatientUpdate() {

        DefaultTableModel modelz = (DefaultTableModel) table1.getModel();

        int selectedRowIndex = table1.getSelectedRow();
         
        if (selectedRowIndex == -1) {
        JOptionPane.showMessageDialog(null, "Please select a patient to update.");
        return;
    }
        
        if(modelz.getValueAt(selectedRowIndex, 2)!=null){
        String patient = modelz.getValueAt(selectedRowIndex, 0).toString();
        
        
        int patientInt = Integer.parseInt(patient);
        
        String sqlUpdate = "UPDATE patientlist SET firstname=?, middlename=?, lastname=?, age=?, gender=?, address=?, height=?, weight=?, intent=?, contact=?, doctor=?, room=?, symptoms=?,diagnosis=?, prescription=? WHERE id="+patientInt;

        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(sqlUpdate)) {

            
            if(rfcp.getSelectedItem().equals("ADMITTANCE") && bedchoice.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(null, "Please select a room and bed.");
            return;  
            }else if (doclist.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(null, "Please Pick a Doctor.");
            return; 
        }
            if(symptomstext.getText().isEmpty()){
                JOptionPane.showMessageDialog(null, "Please enter a symptom");
                return;
            }
            
            // Set values for the update query
            ps.setString(1, fnp.getText());
            ps.setString(2, mnp.getText());
            ps.setString(3, lnp.getText());
            ps.setString(4, ejp.getText());

            // Handle gender selection properly
            if (male1.isSelected()) {
                ps.setString(5, "Male");
            } else if (female2.isSelected()) {
                ps.setString(5, "Female");
            } else {
                JOptionPane.showMessageDialog(null, "Select gender");
                return;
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
            ps.setString(14, diagtxt.getText());
            ps.setString(15, prestxt.getText());

            

            ps.executeUpdate();
            
            if (bedchoice.isEnabled() == true) {
                    addpatientBed();
                }

            JOptionPane.showMessageDialog(null, "Updated Succesfully");

            resetAll();
            showTable();

        } catch (Exception e) {
            e.printStackTrace(); // Show error details in console
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());

        }

    }
    }
    
    public void deletepatient(){
        
        DefaultTableModel modelz = (DefaultTableModel) table1.getModel();

        int selectedRowIndex = table1.getSelectedRow();
        
         if (selectedRowIndex == -1) {
        JOptionPane.showMessageDialog(null, "Please select patient to delete.");
        return;
    }
         
        if(modelz.getValueAt(selectedRowIndex, 2)!=null){
        String patient = modelz.getValueAt(selectedRowIndex, 0).toString();
        
        
        int patientInt = Integer.parseInt(patient);
        
        String Sqldel="DELETE FROM patientlist where id="+patientInt;
        int confirm = JOptionPane.showConfirmDialog(rootPane, "Are you sure you want to delete this?");
        if (confirm == JOptionPane.YES_OPTION) {
        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(Sqldel)) {

            
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Delete Successfully");

            
            resetAll();
            showTable();
        } catch (SQLException ex) {
            Logger.getLogger(AddpatientTabbed.class.getName()).log(Level.SEVERE, null, ex);
        }
        }
    }
    }
    
    private void addpatientBed() {
        
        DefaultTableModel modelz = (DefaultTableModel) table1.getModel();

        int selectedRowIndex = table1.getSelectedRow();
        
        if(modelz.getValueAt(selectedRowIndex, 2)!=null){
        String patient = modelz.getValueAt(selectedRowIndex, 0).toString();

        int patientIdint= Integer.parseInt(patient);
        String sqlUpdate = "UPDATE beds SET patient=? WHERE bednumber=? AND roomID=?";
        String sqldelbed= "UPDATE beds SET patient = NULL WHERE patient = ?";
        
     
        try (Connection con = dbconnection.connect()){
            
             try (PreparedStatement ps1 = con.prepareStatement(sqldelbed)) {
                        ps1.setInt(1,patientIdint); // Set the patient ID for the bed update
                        ps1.executeUpdate(); // Execute the update
                    }
            
            
            try(PreparedStatement ps = con.prepareStatement(sqlUpdate)){

            
                int bedid = Integer.parseInt(bedchoice.getSelectedItem().toString());
                int foreignroomID = Integer.parseInt(FORroomID.getText());

                ps.setInt(1, patientIdint);
                ps.setInt(2, bedid);
                ps.setInt(3, foreignroomID);
           

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(null, "Patient assigned to bed successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "Error: Bed assignment failed.");
            }

            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        fnp = new javax.swing.JTextField();
        mnp = new javax.swing.JTextField();
        lnp = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        ejp = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        male1 = new javax.swing.JRadioButton();
        female2 = new javax.swing.JRadioButton();
        jLabel24 = new javax.swing.JLabel();
        locText = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        weightField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        heightField = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        nop = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table1 = new javax.swing.JTable();
        jLabel13 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        diagtxt = new javax.swing.JTextArea();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        prestxt = new javax.swing.JTextArea();
        jLabel2 = new javax.swing.JLabel();
        rfcp = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        typesDoc = new javax.swing.JComboBox<>();
        doclist = new javax.swing.JComboBox<>();
        roomlizt = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        FORroomID = new javax.swing.JLabel();
        bedchoice = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        bedID = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        symptomstext = new javax.swing.JTextArea();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        tableback = new javax.swing.JButton();
        BACKGROUND = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel39.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(0, 0, 0));
        jLabel39.setText("NAME:");
        jPanel1.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 220, -1, 30));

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
        jPanel1.add(fnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 220, 210, 30));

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
        jPanel1.add(mnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 220, 140, 30));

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
        jPanel1.add(lnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 220, 180, 30));

        jLabel12.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("AGE:");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 260, -1, 30));

        ejp.setBackground(new java.awt.Color(204, 204, 204));
        ejp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        ejp.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(ejp, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 260, 40, 30));

        jLabel8.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("GENDER:");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 300, -1, 30));

        male1.setText("MALE");
        jPanel1.add(male1, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 300, 70, 30));

        female2.setText("FEMALE");
        jPanel1.add(female2, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 300, 70, 30));

        jLabel24.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setText("ADDRESS:");
        jPanel1.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 340, -1, 30));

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
        jPanel1.add(locText, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 340, 300, 30));

        jLabel5.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("WEIGHT:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 380, -1, 30));

        weightField.setBackground(new java.awt.Color(204, 204, 204));
        weightField.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        jPanel1.add(weightField, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 380, 60, 30));

        jLabel6.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("HEIGHT:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 380, -1, 30));

        heightField.setBackground(new java.awt.Color(204, 204, 204));
        heightField.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        heightField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                heightFieldActionPerformed(evt);
            }
        });
        jPanel1.add(heightField, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 380, 60, 30));

        jLabel3.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("CONTACT NO.:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 440, -1, 30));

        nop.setBackground(new java.awt.Color(204, 204, 204));
        nop.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        nop.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(nop, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 440, 260, 30));

        jLabel34.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(255, 255, 255));
        jLabel34.setText("PATIENT INFORMATION");
        jPanel1.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 0, 230, 70));

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);

        table1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "First Name", "MIddle Name", "Last Name", "Age", "Gender", "Address", "Height", "Weight", "Intent", "Contact", "Doctor", "Room", "Symptoms", "Diagnosis", "Prescription", "Payment"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table1.setAutoResizeMode(0);
        table1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                table1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(table1);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(13, 70, 670, 130));

        jLabel13.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("DIAGNOSIS:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 640, -1, 30));

        diagtxt.setColumns(20);
        diagtxt.setRows(5);
        jScrollPane2.setViewportView(diagtxt);

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 670, 310, 130));

        jLabel9.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("PRESCRIPTION:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 640, -1, 30));

        prestxt.setColumns(20);
        prestxt.setRows(5);
        jScrollPane3.setViewportView(prestxt);

        jPanel1.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 670, 310, 130));

        jLabel2.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("REASON FOR COMING:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 490, 220, 30));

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
        jPanel1.add(rfcp, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 490, 190, 30));

        jLabel4.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("DOCTORS:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 540, -1, 30));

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

        jLabel7.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("ID:");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 540, 30, 20));

        jLabel1.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("ROOM:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 560, 70, 30));

        jLabel10.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("BEDS:");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 590, 70, 30));

        FORroomID.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        FORroomID.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(FORroomID, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 540, 60, 20));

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

        jLabel11.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("SYMPTOMS:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 260, -1, 30));

        bedID.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jPanel1.add(bedID, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 540, 90, 20));

        symptomstext.setColumns(20);
        symptomstext.setRows(5);
        jScrollPane4.setViewportView(symptomstext);

        jPanel1.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 290, 210, 240));

        jButton2.setText("UPDATE");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton2MouseClicked(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 860, 90, 40));

        jButton3.setText("DELETE ");
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton3MouseClicked(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 810, 90, 40));

        tableback.setBackground(new java.awt.Color(255, 0, 51));
        tableback.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        tableback.setText("Back");
        tableback.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablebackMouseClicked(evt);
            }
        });
        tableback.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tablebackActionPerformed(evt);
            }
        });
        tableback.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tablebackKeyPressed(evt);
            }
        });
        jPanel1.add(tableback, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 20, 100, 30));

        BACKGROUND.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkgfinal/project/comprog/images/Patient Information (250 x 350 px).png"))); // NOI18N
        jPanel1.add(BACKGROUND, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 905, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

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

    private void fnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fnpActionPerformed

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

    private void mnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mnpActionPerformed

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

    private void lnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lnpActionPerformed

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

    private void heightFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_heightFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_heightFieldActionPerformed

    private void rfcpItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rfcpItemStateChanged
        // TODO add your handling code here
        HidefieldsINcondition();
    }//GEN-LAST:event_rfcpItemStateChanged

    private void rfcpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rfcpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rfcpActionPerformed

    private void typesDocItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_typesDocItemStateChanged
        // TODO add your handling code here:
        docCombo();
    }//GEN-LAST:event_typesDocItemStateChanged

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

    private void roomliztItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_roomliztItemStateChanged
        // TODO add your handling code here:
        roomIDnumb();
        bedlistcombo();
    }//GEN-LAST:event_roomliztItemStateChanged

    private void roomliztFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_roomliztFocusGained
        // TODO add your handling code here:

    }//GEN-LAST:event_roomliztFocusGained

    private void roomliztFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_roomliztFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_roomliztFocusLost

    private void roomliztMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_roomliztMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_roomliztMouseClicked

    private void roomliztActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_roomliztActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_roomliztActionPerformed

    private void bedchoiceItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_bedchoiceItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_bedchoiceItemStateChanged

    private void bedchoiceFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_bedchoiceFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_bedchoiceFocusGained

    private void table1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_table1MouseClicked
        // TODO add your handling code here:
        patientWho();
    }//GEN-LAST:event_table1MouseClicked

    private void jButton2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MouseClicked
        // TODO add your handling code here:
        PatientUpdate();
    }//GEN-LAST:event_jButton2MouseClicked

    private void jButton3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MouseClicked
        // TODO add your handling code here:
        deletepatient();
    }//GEN-LAST:event_jButton3MouseClicked

    private void tablebackMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablebackMouseClicked
        // TODO add your handling code here:

        adminmain adminmain= new adminmain();
        adminmain.setVisible(true);
        this.dispose();

        
    }//GEN-LAST:event_tablebackMouseClicked

    private void tablebackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tablebackActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tablebackActionPerformed

    private void tablebackKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tablebackKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_tablebackKeyPressed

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
            java.util.logging.Logger.getLogger(Patientadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Patientadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Patientadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Patientadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Patientadmin().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel BACKGROUND;
    private javax.swing.JLabel FORroomID;
    private javax.swing.JLabel bedID;
    private javax.swing.JComboBox<String> bedchoice;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JTextArea diagtxt;
    private javax.swing.JComboBox<String> doclist;
    private javax.swing.JTextField ejp;
    private javax.swing.JRadioButton female2;
    private javax.swing.JTextField fnp;
    private javax.swing.JTextField heightField;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTextField lnp;
    private javax.swing.JTextField locText;
    private javax.swing.JRadioButton male1;
    private javax.swing.JTextField mnp;
    private javax.swing.JTextField nop;
    private javax.swing.JTextArea prestxt;
    private javax.swing.JComboBox<String> rfcp;
    private javax.swing.JComboBox<String> roomlizt;
    private javax.swing.JTextArea symptomstext;
    private javax.swing.JTable table1;
    private javax.swing.JButton tableback;
    private javax.swing.JComboBox<String> typesDoc;
    private javax.swing.JTextField weightField;
    // End of variables declaration//GEN-END:variables
}
