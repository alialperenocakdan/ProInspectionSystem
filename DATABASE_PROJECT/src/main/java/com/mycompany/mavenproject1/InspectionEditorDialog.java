package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class InspectionEditorDialog extends JDialog {
    private int inspectionId;
    
    // UI Bileşenleri
    private JTable tblTests;
    private JTable tblDefects;
    private DefaultTableModel modelTests;
    private DefaultTableModel modelDefects;
    
    // Kategori ve Kusur Seçimi
    private JComboBox<ComboItem> cmbCategory; 
    private JComboBox<ComboItem> cmbDefect;
    private JLabel lblSeverityDisplay; 
    
    private JTextArea txtNotes;

    public InspectionEditorDialog(int id) {
        this.inspectionId = id;
        setTitle("Muayene İşlem Merkezi - ID: " + id);
        setSize(1000, 750);
        setLocationRelativeTo(null);
        setModal(true);
        setLayout(new BorderLayout(10, 10));

        // 1. ÜST PANEL
        JPanel pnlInfo = new JPanel(new GridLayout(2, 4, 10, 10));
        pnlInfo.setBorder(new CompoundBorder(new EmptyBorder(10,10,0,10), new TitledBorder("Araç ve Ruhsat Bilgileri")));
        pnlInfo.setBackground(new Color(245, 245, 245));
        loadInfo(pnlInfo);
        add(pnlInfo, BorderLayout.NORTH);

        // 2. ORTA PANEL
        JSplitPane splitCenter = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitCenter.setDividerLocation(350);

        // --- A. TEST SONUÇLARI ---
        JPanel pnlTests = new JPanel(new BorderLayout());
        pnlTests.setBorder(new TitledBorder("1. ADIM: TEST ÖLÇÜM DEĞERLERİ"));
        
        modelTests = new DefaultTableModel(new Object[]{"ID", "Test Parametresi", "Min", "Max", "Birim", "Ölçülen Değer", "GEÇTİ Mİ?"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return col == 5 || col == 6; }
            @Override
            public Class<?> getColumnClass(int col) { return col == 6 ? Boolean.class : String.class; }
        };
        
        tblTests = new JTable(modelTests);
        tblTests.setRowHeight(25);
        tblTests.getColumnModel().getColumn(0).setMaxWidth(40); 
        tblTests.getColumnModel().getColumn(6).setPreferredWidth(80);
        
        loadTestParams(); 
        pnlTests.add(new JScrollPane(tblTests), BorderLayout.CENTER);
        splitCenter.setTopComponent(pnlTests);

        // --- B. KUSUR YÖNETİMİ ---
        JPanel pnlDefects = new JPanel(new BorderLayout(10, 10));
        pnlDefects.setBorder(new TitledBorder("2. ADIM: TESPİT EDİLEN KUSURLAR (Defects)"));

        JPanel pnlSelection = new JPanel(new GridLayout(2, 3, 10, 5));
        pnlSelection.setBorder(new EmptyBorder(5, 5, 5, 5));
        pnlSelection.add(new JLabel("1. Kategori Seçiniz:"));
        pnlSelection.add(new JLabel("2. Kusur Tanımı Seçiniz:"));
        pnlSelection.add(new JLabel("Kusur Derecesi:"));

        cmbCategory = new JComboBox<>();
        loadCategoriesManually();
        pnlSelection.add(cmbCategory);

        cmbDefect = new JComboBox<>();
        cmbCategory.addActionListener(e -> {
            ComboItem selectedCat = (ComboItem) cmbCategory.getSelectedItem();
            if (selectedCat != null) loadDefectsByCodePrefix(String.valueOf(selectedCat.getId())); 
        });
        pnlSelection.add(cmbDefect);

        lblSeverityDisplay = new JLabel("-");
        lblSeverityDisplay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSeverityDisplay.setForeground(Color.BLUE);
        pnlSelection.add(lblSeverityDisplay);

        cmbDefect.addActionListener(e -> {
            ComboItem selected = (ComboItem) cmbDefect.getSelectedItem();
            if (selected != null) {
                String text = selected.getName(); 
                String severity = "-";
                if (text.contains("AĞIR KUSUR")) { severity = "AĞIR KUSUR"; lblSeverityDisplay.setForeground(Color.RED); }
                else if (text.contains("EMNİYETSİZ")) { severity = "EMNİYETSİZ"; lblSeverityDisplay.setForeground(new Color(139, 0, 0)); }
                else if (text.contains("HAFİF KUSUR")) { severity = "HAFİF KUSUR"; lblSeverityDisplay.setForeground(new Color(39, 174, 96)); }
                else { lblSeverityDisplay.setForeground(Color.BLACK); }
                lblSeverityDisplay.setText(severity);
            } else { lblSeverityDisplay.setText("-"); }
        });

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAddDefect = new JButton(" + Listeye Ekle");
        btnAddDefect.addActionListener(e -> addDefectToTable());
        JButton btnRemoveDefect = new JButton("- Seçileni Çıkar");
        btnRemoveDefect.setBackground(new Color(231, 76, 60));
        btnRemoveDefect.setForeground(Color.WHITE);
        btnRemoveDefect.addActionListener(e -> removeDefectFromTable());

        pnlButtons.add(btnAddDefect);
        pnlButtons.add(btnRemoveDefect);

        JPanel pnlNorthGroup = new JPanel(new BorderLayout());
        pnlNorthGroup.add(pnlSelection, BorderLayout.CENTER);
        pnlNorthGroup.add(pnlButtons, BorderLayout.SOUTH);
        pnlDefects.add(pnlNorthGroup, BorderLayout.NORTH);

        modelDefects = new DefaultTableModel(new Object[]{"Defect ID", "Kusur Kodu", "Açıklama", "Derece", "Notlar"}, 0) {
             @Override public boolean isCellEditable(int row, int col) { return col == 4; }
        };
        tblDefects = new JTable(modelDefects);
        loadExistingDefects();
        pnlDefects.add(new JScrollPane(tblDefects), BorderLayout.CENTER);
        splitCenter.setBottomComponent(pnlDefects);
        add(splitCenter, BorderLayout.CENTER);

        // 3. ALT PANEL
        JPanel pnlBottom = new JPanel(new BorderLayout(10, 10));
        pnlBottom.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlNotes = new JPanel(new BorderLayout());
        pnlNotes.add(new JLabel("Teknisyen Genel Notu:"), BorderLayout.NORTH);
        txtNotes = new JTextArea(3, 50);
        pnlNotes.add(new JScrollPane(txtNotes), BorderLayout.CENTER);
        pnlBottom.add(pnlNotes, BorderLayout.CENTER);

        JButton btnSave = new JButton("💾 MUAYENEYİ TAMAMLA VE KAYDET");
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(300, 60));
        btnSave.addActionListener(e -> saveFullInspectionData());
        pnlBottom.add(btnSave, BorderLayout.EAST);

        add(pnlBottom, BorderLayout.SOUTH);
        
        if (cmbCategory.getItemCount() > 0) cmbCategory.setSelectedIndex(0);
    }

    // --- MANUEL KATEGORİLEME ---
    private void loadCategoriesManually() {
            cmbCategory.removeAllItems();
            cmbCategory.addItem(new ComboItem(1, "1. Fren Sistemi"));
            cmbCategory.addItem(new ComboItem(2, "2. Direksiyon Sistemi"));
            cmbCategory.addItem(new ComboItem(3, "3. Görüş (Camlar/Aynalar)"));
            cmbCategory.addItem(new ComboItem(4, "4. Aydınlatma Tertibatı"));
            cmbCategory.addItem(new ComboItem(5, "5. Dingil, Tekerlekler, Lastikler"));
            cmbCategory.addItem(new ComboItem(6, "6. Şasi ve Gövde"));
            cmbCategory.addItem(new ComboItem(7, "7. Diğer Ekipmanlar"));
            cmbCategory.addItem(new ComboItem(8, "8. Motor ve Performans"));
    }

    private void loadDefectsByCodePrefix(String prefix) {
        cmbDefect.removeAllItems();
        String sql = "SELECT defect_id, defect_code, description, severity FROM defect_catalog WHERE defect_code LIKE ? ORDER BY defect_code";
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + ".%"); 
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String label = String.format("[%s] %s (%s)", rs.getString("defect_code"), rs.getString("description"), rs.getString("severity"));
                cmbDefect.addItem(new ComboItem(rs.getInt("defect_id"), label));
            }
            if (cmbDefect.getItemCount() > 0) cmbDefect.setSelectedIndex(0); 
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- DB METODLARI ---
    private void loadInfo(JPanel p) {
        try (Connection conn = DBHelper.getConnection(); Statement stmt = conn.createStatement()) {
            String sql = "SELECT l.plate_number, v.chassis_number, m.model_name, b.brand_name, " +
                         "COALESCE(ind.first_name || ' ' || ind.last_name, co.company_name) as owner_name, i.technician_notes " +
                         "FROM inspection i JOIN appointment a ON i.appointment_id=a.appointment_id " +
                         "JOIN vehicle v ON a.vehicle_id=v.vehicle_id JOIN license_registration l ON v.vehicle_id=l.vehicle_id " +
                         "JOIN model m ON v.model_id=m.model_id JOIN brand b ON m.brand_id=b.brand_id " +
                         "JOIN vehicle_owner vo ON v.vehicle_id=vo.vehicle_id JOIN owner o ON vo.owner_id=o.owner_id " +
                         "LEFT JOIN individual_owner ind ON o.owner_id=ind.owner_id LEFT JOIN company_owner co ON o.owner_id=co.owner_id " +
                         "WHERE i.inspection_id=" + inspectionId;
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                p.add(new JLabel("Plaka: " + rs.getString(1)));
                p.add(new JLabel("Araç: " + rs.getString(4) + " " + rs.getString(3)));
                p.add(new JLabel("Şasi No: " + rs.getString(2)));
                p.add(new JLabel("Müşteri: " + rs.getString("owner_name")));
                if (txtNotes != null) txtNotes.setText(rs.getString("technician_notes"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadTestParams() {
        try (Connection conn = DBHelper.getConnection(); Statement stmt = conn.createStatement()) {
            String sql = "SELECT tp.test_parameter_id, tp.test_name, tp.min_limit, tp.max_limit, tp.unit, tr.measured_value, tr.is_passed " +
                         "FROM test_parameter tp LEFT JOIN test_result tr ON tp.test_parameter_id=tr.test_parameter_id AND tr.inspection_id=" + inspectionId + 
                         " ORDER BY tp.test_parameter_id";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                modelTests.addRow(new Object[]{
                    rs.getInt("test_parameter_id"), rs.getString("test_name"), rs.getBigDecimal("min_limit"), rs.getBigDecimal("max_limit"),
                    rs.getString("unit"), rs.getObject("measured_value"), rs.getObject("is_passed") != null ? rs.getBoolean("is_passed") : Boolean.FALSE
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadExistingDefects() {
        try (Connection conn = DBHelper.getConnection(); Statement stmt = conn.createStatement()) {
            String sql = "SELECT d.defect_id, d.defect_code, d.description, d.severity, id.location_note " +
                         "FROM inspection_defect id JOIN defect_catalog d ON id.defect_id = d.defect_id WHERE id.inspection_id=" + inspectionId;
            ResultSet rs = stmt.executeQuery(sql);
            while(rs.next()) {
                modelDefects.addRow(new Object[]{ rs.getInt("defect_id"), rs.getString("defect_code"), rs.getString("description"), rs.getString("severity"), rs.getString("location_note") });
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void addDefectToTable() {
        ComboItem selected = (ComboItem) cmbDefect.getSelectedItem();
        if (selected == null) return;
        for (int i = 0; i < modelDefects.getRowCount(); i++) {
            if ((int)modelDefects.getValueAt(i, 0) == selected.getId()) {
                JOptionPane.showMessageDialog(this, "Bu kusur zaten listeye eklenmiş!");
                return;
            }
        }
        String rawText = selected.getName();
        String code = rawText.substring(rawText.indexOf("[") + 1, rawText.indexOf("]"));
        String desc = rawText.substring(rawText.indexOf("]") + 2, rawText.lastIndexOf("(")).trim();
        String severity = "BELİRSİZ";
        if (rawText.lastIndexOf("(") != -1 && rawText.lastIndexOf(")") != -1) {
            severity = rawText.substring(rawText.lastIndexOf("(") + 1, rawText.lastIndexOf(")"));
        }
        modelDefects.addRow(new Object[]{ selected.getId(), code, desc, severity, "" });
    }

    private void removeDefectFromTable() {
        int row = tblDefects.getSelectedRow();
        if (row != -1) modelDefects.removeRow(row);
    }

    // --- KAYDETME VE TAMAMLAMA (TRIGGER UYUMLU) ---
    private void saveFullInspectionData() {
        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Test Sonuçları (is_passed'i TRIGGER hesaplar)
                conn.createStatement().executeUpdate("DELETE FROM test_result WHERE inspection_id=" + inspectionId);
                String insertTestSQL = "INSERT INTO test_result (inspection_id, test_parameter_id, measured_value) VALUES (?, ?, ?)";
                PreparedStatement psTest = conn.prepareStatement(insertTestSQL);

                for (int i = 0; i < modelTests.getRowCount(); i++) {
                    Object valObj = modelTests.getValueAt(i, 5);
                    if (valObj != null && !valObj.toString().trim().isEmpty()) {
                        int paramId = (int) modelTests.getValueAt(i, 0);
                        psTest.setInt(1, inspectionId);
                        psTest.setInt(2, paramId);
                        psTest.setBigDecimal(3, new java.math.BigDecimal(valObj.toString()));
                        psTest.addBatch();
                    }
                }
                psTest.executeBatch();

                // 2. Kusurlar
                conn.createStatement().executeUpdate("DELETE FROM inspection_defect WHERE inspection_id=" + inspectionId);
                String insertDefectSQL = "INSERT INTO inspection_defect (inspection_id, defect_id, location_note) VALUES (?, ?, ?)";
                PreparedStatement psDefect = conn.prepareStatement(insertDefectSQL);

                for (int i = 0; i < modelDefects.getRowCount(); i++) {
                    int defectId = (int) modelDefects.getValueAt(i, 0);
                    String note = (String) modelDefects.getValueAt(i, 4);
                    psDefect.setInt(1, inspectionId);
                    psDefect.setInt(2, defectId);
                    psDefect.setString(3, note);
                    psDefect.addBatch();
                }
                psDefect.executeBatch();

                // 3. Muayeneyi Tamamla (Result Status'ü TRIGGER hesaplar, end_time güncellenince appointment trigger ile kapanır)
                PreparedStatement psUpdate = conn.prepareStatement("UPDATE inspection SET technician_notes = ?, end_time = NOW() WHERE inspection_id = ?");
                psUpdate.setString(1, txtNotes.getText());
                psUpdate.setInt(2, inspectionId);
                psUpdate.executeUpdate();

                conn.commit();
                
                // 4. Sonucu DB'den öğrenip gösterelim
                Statement stmtCheck = conn.createStatement();
                ResultSet rsCheck = stmtCheck.executeQuery("SELECT result_status FROM inspection WHERE inspection_id=" + inspectionId);
                String finalStatus = "BİLİNMİYOR";
                if(rsCheck.next()) finalStatus = rsCheck.getString(1);

                JOptionPane.showMessageDialog(this, "Muayene Kaydedildi!\nVeritabanı Tarafından Hesaplanan Sonuç: " + finalStatus);
                dispose();

            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}