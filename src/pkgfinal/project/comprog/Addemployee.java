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
public class Addemployee extends javax.swing.JFrame {

    /**
     * Creates new form Addemployee
     */
    public Addemployee() {
        initComponents();
        autoincrement();
        hidefields();
        OfflinePreview.showIfUnavailable(this);
    }
    
     public void autoincrement() {

        try (Connection con = dbconnection.connect(); Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery("SELECT employee_id FROM employee ORDER BY employee_id DESC LIMIT 1")) {

            if (rs.next()) {

                int id = rs.getInt(1);
                int n = id + 1;
                eid.setText(Integer.toString(n));
            }

        } catch (SQLException ex) {
            Logger.getLogger(AddpatientTabbed.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void hidefields(){
     
        
                if(typesChoice.getSelectedIndex()==0){
                    docSpec.setVisible(false);
                    docStxt.setVisible(false);
                    licenselabel.setVisible(false);
                    licensetxt.setVisible(false);
                }
                if(typesChoice.getSelectedIndex()==1){

                    docSpec.setVisible(true);
                    docStxt.setVisible(true);
                    licenselabel.setVisible(true);
                    licensetxt.setVisible(true);
                }

            }

    public void createAcc() {

            String sqlAdd = "INSERT INTO employee (firstname, middlename, lastname, users, passwords, types) VALUES (?, ?, ?, ?, ?, ?)";

            if(fn.getText().isEmpty() || mn.getText().isEmpty()|| ln.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(null, "Please Enter a Name");
                return;
                
            } else if(accname.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(null, "Please Enter a Username");
                return;
                
            } else if(accpass.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(null, "Please Enter a Password");
                return;
                
            } else if(docStxt.isVisible() && docStxt.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(null, "Please Enter a Specialization");
                return;
                
            } else if(licensetxt.isVisible() && licensetxt.getText().isEmpty()) {
                
                JOptionPane.showMessageDialog(null, "Please Enter the License Number");
                return;
                
            } else {
                
                 int confirm = JOptionPane.showConfirmDialog(rootPane, "Are all the information correct?");
        if (confirm == JOptionPane.YES_OPTION) {
                    try (Connection con = dbconnection.connect(); 
                         PreparedStatement ps = con.prepareStatement(sqlAdd)) {

                        // Check if username exists
                        String checkUSER = "SELECT COUNT(*) FROM employee WHERE users = ?";
                        try (PreparedStatement checkPs = con.prepareStatement(checkUSER)) {
                            checkPs.setString(1, accname.getText());
                            try (ResultSet rs = checkPs.executeQuery()) {
                                if (rs.next() && rs.getInt(1) > 0) {
                                    JOptionPane.showMessageDialog(null, "This username is already taken. Please choose a different one.");
                                    return; // Exit the method if username exists
                                }
                            }
                        }

                    // Set parameters for employee insertion
                    ps.setString(1, fn.getText());
                    ps.setString(2, mn.getText());
                    ps.setString(3, ln.getText());
                    ps.setString(4, accname.getText());
                    ps.setString(5, accpass.getText());
                    ps.setString(6, typesChoice.getSelectedItem().toString()); 

                    // Execute the insert
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(null, "CREATED SUCCESSFULLY");

                    rawrAdd();

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "An error occurred while creating the account. Please try again.");
        }
        }
    }
}

    
    public void rawrAdd(){
        
        String sqlID = "SELECT employee_id FROM employee WHERE users=? AND passwords=?";
        String sqlDoc = "INSERT INTO doctorlist (employee_id, firstname, middlename, lastname, specialization, license_number, surname_w_prefix) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlRec = "INSERT INTO receptionist (employee_id, firstname, middlename, lastname) VALUES (?, ?, ?, ?)";
        
        try (Connection con= dbconnection.connect();PreparedStatement psID = con.prepareStatement(sqlID)) {
            psID.setString(1, accname.getText());
            psID.setString(2, accpass.getText());
            
            try (ResultSet rsID = psID.executeQuery()) { 
                if (rsID.next()) {
                    String EID = rsID.getString("employee_id");

                    
                    if (typesChoice.getSelectedItem().equals("doctor")) { 
                        try (PreparedStatement ps1 = con.prepareStatement(sqlDoc)) {
                            ps1.setString(1, EID);
                            ps1.setString(2, fn.getText());
                            ps1.setString(3, mn.getText());
                            ps1.setString(4, ln.getText());
                            ps1.setString(5, docStxt.getText()); 
                            ps1.setString(6, licensetxt.getText()); 
                            ps1.setString(7, "Dr." + ln.getText()); 
                            ps1.executeUpdate();
                            
                            fn.setText("");
                            mn.setText("");
                            ln.setText("");
                            accname.setText("");
                            accpass.setText("");
                            docStxt.setText("");
                            licensetxt.setText("");
                        }
                    } else { 
                        try (PreparedStatement ps2 = con.prepareStatement(sqlRec)) {
                            ps2.setString(1, EID);
                            ps2.setString(2, fn.getText());
                            ps2.setString(3, mn.getText());
                            ps2.setString(4, ln.getText());
                            ps2.executeUpdate();
                            
                            fn.setText("");
                            mn.setText("");
                            ln.setText("");
                            accname.setText("");
                            accpass.setText("");
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to retrieve employee ID.");
                }
            }
            
            
            
        }catch(Exception e){
            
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

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        eid = new javax.swing.JLabel();
        mn = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        docStxt = new javax.swing.JTextField();
        ln = new javax.swing.JTextField();
        typesChoice = new javax.swing.JComboBox<>();
        licensetxt = new javax.swing.JTextField();
        fn = new javax.swing.JTextField();
        accname = new javax.swing.JTextField();
        docSpec = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        licenselabel = new javax.swing.JLabel();
        back = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        accpass = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        BACKGROUND = new javax.swing.JLabel();

        jLabel1.setText("jLabel1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("ADD EMPLOYEE");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 20, -1, -1));

        eid.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        eid.setForeground(new java.awt.Color(0, 0, 0));
        jPanel1.add(eid, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, 170, 40));
        jPanel1.add(mn, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 140, 170, 40));

        jLabel5.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("ID:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 70, 40, 40));
        jPanel1.add(docStxt, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 380, 350, 40));
        jPanel1.add(ln, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 140, 190, 40));

        typesChoice.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "receptionist", "doctor" }));
        typesChoice.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                typesChoiceItemStateChanged(evt);
            }
        });
        jPanel1.add(typesChoice, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 20, 140, 30));
        jPanel1.add(licensetxt, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 460, 350, 40));
        jPanel1.add(fn, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 140, 230, 40));
        jPanel1.add(accname, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, 350, 40));

        docSpec.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        docSpec.setForeground(new java.awt.Color(0, 0, 0));
        docSpec.setText("Doctor Specialization:");
        jPanel1.add(docSpec, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 340, 260, 40));

        jLabel4.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Account Name:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 200, 40));

        jLabel3.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("NAME:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 100, 90, 40));

        licenselabel.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        licenselabel.setForeground(new java.awt.Color(0, 0, 0));
        licenselabel.setText("Doc License No.:");
        jPanel1.add(licenselabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 420, 200, 40));

        back.setBackground(new java.awt.Color(255, 0, 51));
        back.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        back.setText("Back");
        back.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                backMouseClicked(evt);
            }
        });
        back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backActionPerformed(evt);
            }
        });
        back.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                backKeyPressed(evt);
            }
        });
        jPanel1.add(back, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 20, 100, 30));

        jLabel6.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Account Pass:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 260, 200, 40));
        jPanel1.add(accpass, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 300, 350, 40));

        jButton1.setText("CREATE ");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 380, 100, 40));

        BACKGROUND.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkgfinal/project/comprog/images/Patient Information (250 x 350 px).png"))); // NOI18N
        jPanel1.add(BACKGROUND, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 526, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void typesChoiceItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_typesChoiceItemStateChanged
        // TODO add your handling code here:
        hidefields();
    }//GEN-LAST:event_typesChoiceItemStateChanged

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
        // TODO add your handling code here:
        createAcc();
    }//GEN-LAST:event_jButton1MouseClicked

    private void backMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_backMouseClicked
        // TODO add your handling code here:

        adminmain adminmain= new adminmain();
        adminmain.setVisible(true);
        

        this.dispose();
    }//GEN-LAST:event_backMouseClicked

    private void backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_backActionPerformed

    private void backKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_backKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_backKeyPressed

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
            java.util.logging.Logger.getLogger(Addemployee.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Addemployee.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Addemployee.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Addemployee.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Addemployee().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel BACKGROUND;
    private javax.swing.JTextField accname;
    private javax.swing.JTextField accpass;
    private javax.swing.JButton back;
    private javax.swing.JLabel docSpec;
    private javax.swing.JTextField docStxt;
    private javax.swing.JLabel eid;
    private javax.swing.JTextField fn;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel licenselabel;
    private javax.swing.JTextField licensetxt;
    private javax.swing.JTextField ln;
    private javax.swing.JTextField mn;
    private javax.swing.JComboBox<String> typesChoice;
    // End of variables declaration//GEN-END:variables
}
