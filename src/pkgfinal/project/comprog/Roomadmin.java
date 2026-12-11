/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package pkgfinal.project.comprog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import pkgfinal.project.comprog.dbconnection;

/**
 *
 * @author ASUS
 */
public class Roomadmin extends javax.swing.JFrame {

    /**
     * Creates new form Room
     */
    public Roomadmin() {
        initComponents();
        Roomtable();
        OfflinePreview.showIfUnavailable(this);
    }

    public void Roomtable() {

        
        String query = "SELECT * FROM roomlist";

        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);

            while (rs.next()) {

                String id = rs.getString(1);
                String types = rs.getString(2);
                String no = rs.getString(3);
                String status = rs.getString(4);
                String price = rs.getString(5);

                Object[] content = {
                    id,
                    types,
                    no,
                    status,
                    price,
                };

                model.addRow(content);

            }

        } catch (SQLException ex) {
            Logger.getLogger(Table.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void BedTable() {

        DefaultTableModel model = (DefaultTableModel) table.getModel();

        int selectedRowIndex = table.getSelectedRow();

        String roomz = model.getValueAt(selectedRowIndex, 0).toString();

        int roomIDnum = Integer.parseInt(roomz);

        String query = "SELECT bedID, bednumber, patient from beds where roomID=" + roomIDnum;

        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            DefaultTableModel modelz = (DefaultTableModel) table2.getModel();

            modelz.setRowCount(0);

            while (rs.next()) {

                String id = rs.getString(1);
                String types = rs.getString(2);
                String no = rs.getString(3);

                Object[] content = {
                    id,
                    types,
                    no,};

                modelz.addRow(content);

            }

        } catch (SQLException ex) {
            Logger.getLogger(Table.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    
        public void patientWho() {

        DefaultTableModel modelz = (DefaultTableModel) table2.getModel();

        int selectedRowIndex = table2.getSelectedRow();
         
        if(modelz.getValueAt(selectedRowIndex, 2)!=null){
        String patient = modelz.getValueAt(selectedRowIndex, 2).toString();
        
        
        int patientInt = Integer.parseInt(patient);

        String query = "SELECT firstname, lastname, patient_date from patientlist WHERE id=" + patientInt;

        try (Connection con = dbconnection.connect(); PreparedStatement ps = con.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                if(patient != null){
                String fn =rs.getString(1);
                String ln =rs.getString(2);
                String dt =rs.getString(3);
                
                namePatient.setText(" ");
                dateAdd.setText(" ");
                dateAdd.setText(dt);
                namePatient.setText(fn+" "+ln);
                }else if(patient ==null){
                    JOptionPane.showMessageDialog(null, "No patient in this bed");
                }
                
                
            }
            

        } catch (SQLException ex) {
            Logger.getLogger(Table.class.getName()).log(Level.SEVERE, null, ex);
        }
        }else{
            JOptionPane.showMessageDialog(null, "No patient in this bed");
        }
    }
    
        
        public void billz(){
            
            
            
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            int selectedRowIndex = table.getSelectedRow();
            
            
            Double dayStayed = Double.parseDouble(styd.getText());
            String prcS = model.getValueAt(selectedRowIndex, 4).toString();
            Double prc = Double.parseDouble(prcS);
            
            
            Double total = prc * dayStayed;
            
            
            Rbill.setText(total.toString());
            
        }
        

        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSpinField1 = new com.toedter.components.JSpinField();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        table2 = new javax.swing.JTable();
        namePatient = new javax.swing.JTextField();
        dateAdd = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        Rbill = new javax.swing.JTextField();
        styd = new javax.swing.JTextField();
        BACKGROUND = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Room ID", "Room type", "Room no.", "Status", "Price"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(table);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, 520, 100));

        table2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "BedID", "Bed no.", "Patient"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                table2MouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(table2);

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 290, 520, 270));

        namePatient.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        namePatient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                namePatientActionPerformed(evt);
            }
        });
        jPanel1.add(namePatient, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 210, 280, 40));

        dateAdd.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        dateAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dateAddActionPerformed(evt);
            }
        });
        jPanel1.add(dateAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 280, 280, 40));

        jButton1.setBackground(new java.awt.Color(255, 0, 51));
        jButton1.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton1.setText("RETURN");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 20, 90, 30));

        jLabel2.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Occupant's Name");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 190, -1, -1));

        jLabel3.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Date Admitted");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 260, -1, -1));

        jLabel4.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Days Stayed");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 330, -1, -1));

        jLabel5.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Room Bill");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 330, -1, -1));

        Rbill.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RbillActionPerformed(evt);
            }
        });
        jPanel1.add(Rbill, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 350, 130, 40));

        styd.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                stydMouseClicked(evt);
            }
        });
        styd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                stydActionPerformed(evt);
            }
        });
        styd.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                stydKeyPressed(evt);
            }
        });
        jPanel1.add(styd, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 350, 130, 40));

        BACKGROUND.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkgfinal/project/comprog/images/roompage.png"))); // NOI18N
        BACKGROUND.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BACKGROUNDMouseClicked(evt);
            }
        });
        jPanel1.add(BACKGROUND, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 859, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void table2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_table2MouseClicked
        // TODO add your handling code here:
        patientWho();
    }//GEN-LAST:event_table2MouseClicked

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        // TODO add your handling code here:
        BedTable();
    }//GEN-LAST:event_tableMouseClicked

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
        // TODO add your handling code here:
        adminmain adminmain= new adminmain();
        adminmain.setVisible(true);
        this.dispose();
        
    }//GEN-LAST:event_jButton1MouseClicked

    private void namePatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_namePatientActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_namePatientActionPerformed

    private void dateAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dateAddActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_dateAddActionPerformed

    private void RbillActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RbillActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RbillActionPerformed

    private void stydActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stydActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_stydActionPerformed

    private void stydMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_stydMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_stydMouseClicked

    private void stydKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_stydKeyPressed
        // TODO add your handling code here:
        
        billz();
        
        
    }//GEN-LAST:event_stydKeyPressed

    private void BACKGROUNDMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BACKGROUNDMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_BACKGROUNDMouseClicked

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
            java.util.logging.Logger.getLogger(Roomadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Roomadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Roomadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Roomadmin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Roomadmin().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel BACKGROUND;
    private javax.swing.JTextField Rbill;
    private javax.swing.JTextField dateAdd;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private com.toedter.components.JSpinField jSpinField1;
    private javax.swing.JTextField namePatient;
    private javax.swing.JTextField styd;
    private javax.swing.JTable table;
    private javax.swing.JTable table2;
    // End of variables declaration//GEN-END:variables
}
