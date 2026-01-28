package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PersonelInfoPanel extends JPanel {
    private static PersonelInfoPanel instance;
    
    private JTable tblPersonel;
    private DefaultTableModel modelPersonel;
    private JTextField txtName, txtSurname, txtDepartment, txtDetail, txtSearch;
    private JComboBox<String> cmbType;
    private JLabel lblDetail; // Dinamik değişecek (Damga No / Uzmanlık)
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;
    
    // Seçili ID
    private int selectedPersonelId = -1;

    public static PersonelInfoPanel getInstance() {
        if (instance == null) {
            instance = new PersonelInfoPanel();
        }
        return instance;
    }

    private PersonelInfoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. FORM ALANI
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(createStyledBorder("Personel Yönetimi"));
        pnlForm.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- Satır 1 ---
        gbc.gridx = 0; gbc.gridy = 0; pnlForm.add(new JLabel("Ad:"), gbc);
        gbc.gridx = 1; txtName = new JTextField(15); pnlForm.add(txtName, gbc);
        
        gbc.gridx = 2; pnlForm.add(new JLabel("Soyad:"), gbc);
        gbc.gridx = 3; txtSurname = new JTextField(15); pnlForm.add(txtSurname, gbc);
        
        // --- Satır 2 ---
        gbc.gridx = 0; gbc.gridy = 1; pnlForm.add(new JLabel("Departman:"), gbc);
        gbc.gridx = 1; txtDepartment = new JTextField(15); pnlForm.add(txtDepartment, gbc);
        
        gbc.gridx = 2; pnlForm.add(new JLabel("Personel Tipi:"), gbc);
        gbc.gridx = 3; 
        // Veritabanındaki CHECK constraint'e göre değerler: INSPECTOR, TECHNICIAN, OFFICE
        cmbType = new JComboBox<>(new String[]{"INSPECTOR", "TECHNICIAN", "OFFICE"});
        pnlForm.add(cmbType, gbc);

        // --- Satır 3 (Dinamik Alan) ---
        gbc.gridx = 0; gbc.gridy = 2; 
        lblDetail = new JLabel("Damga No:"); // Varsayılan INSPECTOR olduğu için
        pnlForm.add(lblDetail, gbc);
        
        gbc.gridx = 1; 
        txtDetail = new JTextField(15); 
        pnlForm.add(txtDetail, gbc);

        // Tip değişince Label değişsin
        cmbType.addActionListener(e -> updateDetailLabel());

        // Butonlar
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtns.setOpaque(false);
        btnAdd = new JButton("Ekle"); btnAdd.setBackground(AppConfig.COLOR_SUCCESS); btnAdd.setForeground(Color.WHITE);
        btnUpdate = new JButton("Güncelle"); btnUpdate.setBackground(AppConfig.COLOR_WARNING); btnUpdate.setForeground(Color.WHITE);
        btnDelete = new JButton("Sil"); btnDelete.setBackground(AppConfig.COLOR_DANGER); btnDelete.setForeground(Color.WHITE);
        btnClear = new JButton("Temizle");

        // Başlangıç durumu
        btnUpdate.setEnabled(false); btnDelete.setEnabled(false);

        pnlBtns.add(btnAdd); pnlBtns.add(btnUpdate); pnlBtns.add(btnDelete); pnlBtns.add(btnClear);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        pnlForm.add(pnlBtns, gbc);
        add(pnlForm, BorderLayout.NORTH);

        // 2. TABLO VE ARAMA
        JPanel pnlCenter = new JPanel(new BorderLayout(5, 5));
        
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSearch.add(new JLabel("🔍 Ara:"));
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Bul");
        pnlSearch.add(txtSearch); pnlSearch.add(btnSearch);
        pnlCenter.add(pnlSearch, BorderLayout.NORTH);

        modelPersonel = new DefaultTableModel(new Object[]{"ID", "Ad", "Soyad", "Departman", "Tip", "Detay (Damga/Uzmanlık)"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblPersonel = new JTable(modelPersonel);
        DBHelper.styleTable(tblPersonel);
        pnlCenter.add(new JScrollPane(tblPersonel), BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        // 3. EVENTS
        loadData("");
        
        tblPersonel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPersonel.getSelectedRow() != -1) {
                fillFormFromSelection();
            }
        });

        btnAdd.addActionListener(e -> addRecord());
        btnUpdate.addActionListener(e -> updateRecord()); // Basitleştirildi, sadece ana bilgileri günceller
        btnDelete.addActionListener(e -> deleteRecord());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
    }

    // --- MANTIK METODLARI ---

    private void updateDetailLabel() {
        String type = (String) cmbType.getSelectedItem();
        if ("INSPECTOR".equals(type)) {
            lblDetail.setText("Damga No:");
            txtDetail.setEnabled(true);
        } else if ("TECHNICIAN".equals(type)) {
            lblDetail.setText("Uzmanlık Alanı:");
            txtDetail.setEnabled(true);
        } else {
            lblDetail.setText("-");
            txtDetail.setText("");
            txtDetail.setEnabled(false);
        }
    }

    private void loadData(String search) {
        modelPersonel.setRowCount(0);
        // Senin SQL yapına göre JOIN'li sorgu
        // Personnel + Inspector (Stamp) + Technician (Expertise)
        String sql = "SELECT p.personnel_id, p.first_name, p.last_name, p.department, p.personnel_type, " +
                     "COALESCE(i.stamp_number, t.expertise_area, '-') as detail_info " +
                     "FROM personnel p " +
                     "LEFT JOIN inspector i ON p.personnel_id = i.personnel_id " +
                     "LEFT JOIN technician t ON p.personnel_id = t.personnel_id " +
                     "WHERE 1=1 ";
        
        if (!search.isEmpty()) {
            sql += "AND (p.first_name ILIKE '%"+search+"%' OR p.last_name ILIKE '%"+search+"%') ";
        }
        sql += "ORDER BY p.first_name";

        try (Connection conn = DBHelper.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while(rs.next()) {
                modelPersonel.addRow(new Object[]{
                    rs.getInt("personnel_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("department"),
                    rs.getString("personnel_type"),
                    rs.getString("detail_info")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addRecord() {
        String type = (String) cmbType.getSelectedItem();
        
        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Ana Tabloya Ekle (personnel)
                String sqlP = "INSERT INTO personnel (first_name, last_name, department, personnel_type, hire_date) VALUES (?, ?, ?, ?, CURRENT_DATE) RETURNING personnel_id";
                PreparedStatement psP = conn.prepareStatement(sqlP);
                psP.setString(1, txtName.getText());
                psP.setString(2, txtSurname.getText());
                psP.setString(3, txtDepartment.getText());
                psP.setString(4, type);
                
                ResultSet rs = psP.executeQuery();
                rs.next();
                int pId = rs.getInt(1);

                // 2. Alt Tabloya Ekle
                if ("INSPECTOR".equals(type)) {
                    PreparedStatement psI = conn.prepareStatement("INSERT INTO inspector (personnel_id, stamp_number) VALUES (?, ?)");
                    psI.setInt(1, pId);
                    psI.setString(2, txtDetail.getText());
                    psI.executeUpdate();
                } else if ("TECHNICIAN".equals(type)) {
                    PreparedStatement psT = conn.prepareStatement("INSERT INTO technician (personnel_id, expertise_area) VALUES (?, ?)");
                    psT.setInt(1, pId);
                    psT.setString(2, txtDetail.getText());
                    psT.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Personel eklendi!");
                clearForm();
                loadData("");
            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateRecord() {
        if (selectedPersonelId == -1) return;
        // Basit güncelleme: Sadece ana bilgiler (Tip değişimi karmaşık olduğu için burada yapmıyoruz)
        try (Connection conn = DBHelper.getConnection()) {
            String sql = "UPDATE personnel SET first_name=?, last_name=?, department=? WHERE personnel_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtName.getText());
            ps.setString(2, txtSurname.getText());
            ps.setString(3, txtDepartment.getText());
            ps.setInt(4, selectedPersonelId);
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Temel bilgiler güncellendi.");
            loadData("");
            clearForm();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void deleteRecord() {
        if (selectedPersonelId == -1) return;
        if (JOptionPane.showConfirmDialog(this, "Silmek istediğine emin misin?", "Onay", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBHelper.getConnection()) {
            // Önce alt tablolardan, sonra ana tablodan sil (Foreign Key hatası almamak için)
            // Aslında DB'de ON DELETE CASCADE varsa direkt personnel silmek yeterli ama garanti olsun.
            conn.createStatement().executeUpdate("DELETE FROM inspector WHERE personnel_id=" + selectedPersonelId);
            conn.createStatement().executeUpdate("DELETE FROM technician WHERE personnel_id=" + selectedPersonelId);
            conn.createStatement().executeUpdate("DELETE FROM personnel WHERE personnel_id=" + selectedPersonelId);
            
            JOptionPane.showMessageDialog(this, "Kayıt silindi.");
            loadData("");
            clearForm();
        } catch (Exception e) { 
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Silinemedi: " + e.getMessage());
        }
    }

    private void fillFormFromSelection() {
        int row = tblPersonel.getSelectedRow();
        selectedPersonelId = Integer.parseInt(tblPersonel.getValueAt(row, 0).toString());
        txtName.setText(tblPersonel.getValueAt(row, 1).toString());
        txtSurname.setText(tblPersonel.getValueAt(row, 2).toString());
        txtDepartment.setText(tblPersonel.getValueAt(row, 3) != null ? tblPersonel.getValueAt(row, 3).toString() : "");
        
        String type = tblPersonel.getValueAt(row, 4).toString();
        cmbType.setSelectedItem(type);
        
        txtDetail.setText(tblPersonel.getValueAt(row, 5).toString());
        
        btnAdd.setEnabled(false);
        btnUpdate.setEnabled(true);
        btnDelete.setEnabled(true);
        cmbType.setEnabled(false); // Güncellemede tip değişimini kapattık karışıklık olmasın diye
    }

    private void clearForm() {
        txtName.setText(""); txtSurname.setText(""); txtDepartment.setText(""); txtDetail.setText("");
        cmbType.setSelectedIndex(0);
        selectedPersonelId = -1;
        tblPersonel.clearSelection();
        btnAdd.setEnabled(true); btnUpdate.setEnabled(false); btnDelete.setEnabled(false);
        cmbType.setEnabled(true);
        updateDetailLabel();
    }
    
    private TitledBorder createStyledBorder(String title) {
        return BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), title, TitledBorder.CENTER, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14));
    }
}