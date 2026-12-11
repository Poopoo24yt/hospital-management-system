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
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 *
 * @author ASUS
 */
public class DoctorDiag extends javax.swing.JFrame {

    /**
     * Creates new form DoctorDiag
     */
    public DoctorDiag() {
        initComponents();
        Hidebutton();
        OfflinePreview.showIfUnavailable(this);
    }

    public void searchAppPatient(){
        
     //   String SQLquery= "SELECT * FROM patientlista WHERE id=? AND doctor=?";
     
     String SQLquery= "SELECT * FROM patientlist WHERE id=?";
        try (Connection con = dbconnection.connect();
     PreparedStatement ps = con.prepareStatement(SQLquery)) {
    
    ps.setString(1, searchfield.getText());
    
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            searchfield.setText(rs.getString(1));
            fnp.setText(rs.getString(2));
            mnp.setText(rs.getString(3));
            lnp.setText(rs.getString(4));
            ejp.setText(rs.getString(5));

            
            gend.setText(rs.getString(6));

            String rfc= rs.getString(10);
            if(rfc.equals("CHECK UP")){
                
                rfcp.setSelectedIndex(1);
            }else{
                rfcp.setSelectedIndex(2);
            }

            weightField.setText(rs.getString(9));
            heightField.setText(rs.getString(8));
            symptomstext.setText(rs.getString(14));
            diag.setText(rs.getString(15));
            pres.setText(rs.getString(16));
            
        }else{
            searchfield.setText("");
                JOptionPane.showMessageDialog(null,"No patient found with the given ID.");
        }
    }
} catch (Exception e) {
    e.printStackTrace(); // Logging the exception for debugging
}
    }
    
    public void Adddiagandpre(){
        
        String sqladd="UPDATE patientlist SET diagnosis=?, prescription=? WHERE id=? ";
        
        try(Connection con = dbconnection.connect(); PreparedStatement ps= con.prepareStatement(sqladd)){
            
            ps.setString(1, diag.getText());
            ps.setString(2, pres.getText());
            int ids= Integer.parseInt(searchfield.getText());
            ps.setInt(3, ids);
            
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Added Successfully");
            
            searchfield.setText("");
            fnp.setText("");
            mnp.setText("");
            lnp.setText("");
            ejp.setText("");
            gend.setText("");
            weightField.setText("");
            heightField.setText("");
            symptomstext.setText("");
            diag.setText("");
            pres.setText("");
            rfcp.setSelectedIndex(0);
            
            
        }catch(Exception e){
            
        }
    }
    
    public void Hidebutton(){
        
        if(rfcp.getSelectedIndex()==2){
            
            dischargebut.setVisible(true);
            donebutt.setVisible(false);
            
        }else{
            dischargebut.setVisible(false);
            donebutt.setVisible(true);
        }
    }
    
    public void deletecheckup(){
        
        String sqldelete = "DELETE FROM patientlist where id='" + searchfield.getText() + "'";
        String sqldelbed = "UPDATE beds SET patient = NULL WHERE patient ='"+searchfield.getText() + "'";
        
        int confirm = JOptionPane.showConfirmDialog(rootPane, "Are you sure you want to delete this from your records?");
        if (confirm == JOptionPane.YES_OPTION) {
        try (Connection con = dbconnection.connect();) {

            
            try(PreparedStatement ps1 = con.prepareStatement(sqldelbed)){
                
                ps1.executeUpdate();
            }
            
            try(PreparedStatement ps = con.prepareStatement(sqldelete)){
            
            searchfield.setText("");
            ps.executeUpdate();
            }
            
            
            JOptionPane.showMessageDialog(null, "Delete Successfully");

        } catch (SQLException ex) {
            Logger.getLogger(AddpatientTabbed.class.getName()).log(Level.SEVERE, null, ex);
        }
        }
        
    }
    
    public void dischargeReq(){
        
        
        
        String sqldizcharge= "UPDATE patientlist SET discharge='REQUEST' WHERE id=?";
        
        try(Connection con= dbconnection.connect(); PreparedStatement ps= con.prepareStatement(sqldizcharge)){
            
            int ids= Integer.parseInt(searchfield.getText());
            ps.setInt(1, ids);
            
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Patient discharge request has been sent to the admin.");
            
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

        jLabel11 = new javax.swing.JLabel();
        tablePatient = new javax.swing.JButton();
        jLabel39 = new javax.swing.JLabel();
        fnp = new javax.swing.JTextField();
        mnp = new javax.swing.JTextField();
        lnp = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        gend = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        weightField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        heightField = new javax.swing.JTextField();
        rfcp = new javax.swing.JComboBox<>();
        ejp = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        pres = new javax.swing.JTextArea();
        jScrollPane2 = new javax.swing.JScrollPane();
        diag = new javax.swing.JTextArea();
        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        symptomstext = new javax.swing.JTextArea();
        dischargebut = new javax.swing.JButton();
        searchfield = new javax.swing.JTextField();
        donebutt = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        BACKGROUND = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(690, 890));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel11.setText("PATIENT ID:");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, 30));

        tablePatient.setBackground(new java.awt.Color(255, 0, 51));
        tablePatient.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        tablePatient.setForeground(new java.awt.Color(255, 255, 255));
        tablePatient.setText("BACK");
        tablePatient.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablePatientMouseClicked(evt);
            }
        });
        getContentPane().add(tablePatient, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 20, -1, 30));

        jLabel39.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel39.setText("NAME:");
        getContentPane().add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, -1, 30));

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
        getContentPane().add(fnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 180, 210, 30));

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
        getContentPane().add(mnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 180, 140, 30));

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
        getContentPane().add(lnp, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 180, 180, 30));

        jLabel12.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel12.setText("AGE:");
        getContentPane().add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 220, -1, 30));

        gend.setBackground(new java.awt.Color(204, 204, 204));
        gend.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        getContentPane().add(gend, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 260, 180, 30));

        jLabel8.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel8.setText("GENDER:");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, -1, 30));

        jLabel5.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel5.setText("WEIGHT:");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 220, -1, 30));

        weightField.setBackground(new java.awt.Color(204, 204, 204));
        weightField.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        getContentPane().add(weightField, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 220, 60, 30));

        jLabel6.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel6.setText("HEIGHT:");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 220, -1, 30));

        heightField.setBackground(new java.awt.Color(204, 204, 204));
        heightField.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        heightField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                heightFieldActionPerformed(evt);
            }
        });
        getContentPane().add(heightField, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 220, 60, 30));

        rfcp.setBackground(new java.awt.Color(204, 204, 204));
        rfcp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        rfcp.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Reason for Coming", "CHECK UP", "ADMITTANCE" }));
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
        getContentPane().add(rfcp, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 80, 190, 30));

        ejp.setBackground(new java.awt.Color(204, 204, 204));
        ejp.setFont(new java.awt.Font("Arial Black", 1, 12)); // NOI18N
        getContentPane().add(ejp, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 220, 40, 30));

        jLabel9.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel9.setText("PRESCRIPTION:");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 640, -1, 30));

        jLabel10.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel10.setText("SYMPTOMS:");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 330, -1, 30));

        jLabel13.setFont(new java.awt.Font("Arial Black", 1, 16)); // NOI18N
        jLabel13.setText("DIAGNOSIS:");
        getContentPane().add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 470, -1, 30));

        pres.setColumns(20);
        pres.setRows(5);
        jScrollPane3.setViewportView(pres);

        getContentPane().add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 670, 640, 110));

        diag.setColumns(20);
        diag.setRows(5);
        jScrollPane2.setViewportView(diag);

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 500, 640, 130));

        jButton1.setText("ENTER");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 800, 100, 40));

        symptomstext.setColumns(20);
        symptomstext.setRows(5);
        jScrollPane1.setViewportView(symptomstext);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 360, 640, 100));

        dischargebut.setText("DISCHARGE");
        dischargebut.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dischargebutMouseClicked(evt);
            }
        });
        getContentPane().add(dischargebut, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 800, 110, 40));

        searchfield.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchfieldActionPerformed(evt);
            }
        });
        searchfield.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                searchfieldKeyTyped(evt);
            }
        });
        getContentPane().add(searchfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 80, 100, 30));

        donebutt.setText("DONE");
        donebutt.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                donebuttMouseClicked(evt);
            }
        });
        getContentPane().add(donebutt, new org.netbeans.lib.awtextra.AbsoluteConstraints(436, 800, 100, 40));

        jLabel14.setFont(new java.awt.Font("Dialog", 3, 12)); // NOI18N
        jLabel14.setText("SEARCH");
        jLabel14.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel14MouseClicked(evt);
            }
        });
        jLabel14.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jLabel14KeyPressed(evt);
            }
        });
        getContentPane().add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 80, 60, 40));

        BACKGROUND.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkgfinal/project/comprog/images/Patient Information (250 x 350 px).png"))); // NOI18N
        getContentPane().add(BACKGROUND, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 1200));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void tablePatientMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablePatientMouseClicked
        // TODO add your handling code here:
        
        DoctorMainpage DoctorMainpage= new DoctorMainpage();
        DoctorMainpage.setVisible(true);
        this.dispose();
        
    }//GEN-LAST:event_tablePatientMouseClicked

    private void fnpFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_fnpFocusGained
        // TODO add your handling code here:

        if(fnp.getText().equals("first name")){

            fnp.setText("");
            fnp.setForeground(new Color(0,0,0));
        }
    }//GEN-LAST:event_fnpFocusGained

    private void fnpFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_fnpFocusLost
        // TODO add your handling code here:

        if(fnp.getText().equals("")){

            fnp.setText("first name");
            fnp.setForeground(new Color(102,102,102));
        }
    }//GEN-LAST:event_fnpFocusLost

    private void fnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fnpActionPerformed

    private void mnpFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_mnpFocusGained
        // TODO add your handling code here:

        if(mnp.getText().equals("middle name")){

            mnp.setText("");
            mnp.setForeground(new Color(0,0,0));
        }
    }//GEN-LAST:event_mnpFocusGained

    private void mnpFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_mnpFocusLost
        // TODO add your handling code here:

        if(mnp.getText().equals("")){

            mnp.setText("middle name");
            mnp.setForeground(new Color(102,102,102));
        }
    }//GEN-LAST:event_mnpFocusLost

    private void mnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mnpActionPerformed

    private void lnpFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_lnpFocusGained
        // TODO add your handling code here:

        if(lnp.getText().equals("last name")){

            lnp.setText("");
            lnp.setForeground(new Color(0,0,0));
        }
    }//GEN-LAST:event_lnpFocusGained

    private void lnpFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_lnpFocusLost
        // TODO add your handling code here:

        if(lnp.getText().equals("")){

            lnp.setText("last name");
            lnp.setForeground(new Color(102,102,102));
        }
    }//GEN-LAST:event_lnpFocusLost

    private void lnpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lnpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lnpActionPerformed

    private void heightFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_heightFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_heightFieldActionPerformed

    private void rfcpItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rfcpItemStateChanged
        // TODO add your handling code here
Hidebutton();
    }//GEN-LAST:event_rfcpItemStateChanged

    private void rfcpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rfcpActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_rfcpActionPerformed

    private void searchfieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchfieldActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_searchfieldActionPerformed

    private void searchfieldKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchfieldKeyTyped
        // TODO add your handling code here:
       
    }//GEN-LAST:event_searchfieldKeyTyped

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
        // TODO add your handling code here:
        Adddiagandpre();
    }//GEN-LAST:event_jButton1MouseClicked

    private void dischargebutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_dischargebutMouseClicked
        // TODO add your handling code here:
        dischargeReq();
    }//GEN-LAST:event_dischargebutMouseClicked

    private void donebuttMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_donebuttMouseClicked
        // TODO add your handling code here:
        deletecheckup();
    }//GEN-LAST:event_donebuttMouseClicked

    private void jLabel14MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel14MouseClicked
        // TODO add your handling code here:
        searchAppPatient();
    }//GEN-LAST:event_jLabel14MouseClicked

    private void jLabel14KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jLabel14KeyPressed

    }//GEN-LAST:event_jLabel14KeyPressed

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
            java.util.logging.Logger.getLogger(DoctorDiag.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DoctorDiag.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DoctorDiag.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DoctorDiag.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DoctorDiag().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel BACKGROUND;
    private javax.swing.JTextArea diag;
    private javax.swing.JButton dischargebut;
    private javax.swing.JButton donebutt;
    private javax.swing.JTextField ejp;
    private javax.swing.JTextField fnp;
    private javax.swing.JTextField gend;
    private javax.swing.JTextField heightField;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField lnp;
    private javax.swing.JTextField mnp;
    private javax.swing.JTextArea pres;
    private javax.swing.JComboBox<String> rfcp;
    private javax.swing.JTextField searchfield;
    private javax.swing.JTextArea symptomstext;
    private javax.swing.JButton tablePatient;
    private javax.swing.JTextField weightField;
    // End of variables declaration//GEN-END:variables
}
