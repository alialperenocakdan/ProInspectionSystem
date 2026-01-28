package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.sql.*;
import java.util.Vector;
import java.util.ArrayList;

public class UltimateInspectionAppV5_OLD {

    // --- VERİTABANI AYARLARI ---
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/DatabaseProject";
    private static final String USER = "postgres";
    private static final String PASS = "+";

    // --- STİL AYARLARI (MEVCUT TASARIM KORUNDU) ---
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Color COLOR_BG_FILTER = new Color(240, 242, 245);
    public static final Color COLOR_BTN_ACTION = new Color(52, 152, 219);
    public static final Color COLOR_DANGER = new Color(231, 76, 60);
    public static final Color COLOR_SUCCESS = new Color(46, 204, 113);
    public static final Color COLOR_WARNING = new Color(241, 196, 15); // Düzenle butonu için

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("Table.font", FONT_NORMAL);
            UIManager.put("TableHeader.font", FONT_HEADER);
            UIManager.put("Label.font", FONT_HEADER);
        } catch (Exception e) {}

        new SplashFrame();
    }

    // ==========================================
    // SPLASH SCREEN
    // ==========================================
    static class SplashFrame extends JWindow {
        public SplashFrame() {
            JPanel content = (JPanel) getContentPane();
            content.setBackground(new Color(44, 62, 80));
            content.setLayout(new BorderLayout());
            ((JComponent) getContentPane()).setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

            JLabel lblTitle = new JLabel("PRO INSPECTION SYSTEM v5.0", JLabel.CENTER);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
            lblTitle.setForeground(Color.WHITE);
            lblTitle.setBorder(new EmptyBorder(30, 10, 30, 10));

            JProgressBar bar = new JProgressBar();
            bar.setForeground(COLOR_SUCCESS);
            bar.setStringPainted(true);
            bar.setString("Sistem Başlatılıyor...");

            content.add(lblTitle, BorderLayout.CENTER);
            content.add(bar, BorderLayout.SOUTH);

            setSize(450, 200);
            setLocationRelativeTo(null);
            setVisible(true);

            new Thread(() -> {
                try {
                    for (int i = 0; i <= 100; i++) {
                        Thread.sleep(10); // Hızlandırıldı
                        bar.setValue(i);
                    }
                    SwingUtilities.invokeLater(() -> {
                        dispose();
                        new MainDashboard().setVisible(true);
                    });
                } catch (Exception e) {}
            }).start();
        }
    }

    // ==========================================
    // ANA PENCERE
    // ==========================================
    static class MainDashboard extends JFrame {
        public MainDashboard() {
            setTitle("ProInspection - İstasyon Yönetimi v5.0");
            setSize(1200, 750);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            tabbedPane.addTab("Muayene İşlemleri", new AdvancedInspectionPanel());
            // YENİLİK 2: ARTIK DETAYLI KAYIT EKRANI VAR
            tabbedPane.addTab("Yeni Kayıt", new DetailedRegistrationPanel()); 
            tabbedPane.addTab("Ayarlar", new JPanel());   

            add(tabbedPane);
        }
    }

    // ==========================================
    // MUAYENE PANELİ (LİSTELEME)
    // ==========================================
    static class AdvancedInspectionPanel extends JPanel {
        
        JTextField txtSearch;
        JComboBox<String> cmbSearchCriteria;
        JComboBox<String> cmbFilterBrand;
        JCheckBox chkPassed, chkFailed, chkPending;
        JSpinner spinYearMin, spinYearMax;
        JTable tblMaster, tblDetail;
        
        // Butonlar
        JButton btnReport, btnHTML, btnDelete, btnEdit; // btnEdit eklendi
        
        public AdvancedInspectionPanel() {
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(10, 10, 10, 10));

            add(createSearchPanel(), BorderLayout.NORTH);
            add(createFilterPanel(), BorderLayout.WEST);

            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
            
            // Master Tablo
            tblMaster = new JTable();
            styleTable(tblMaster);
            JPanel pnlMaster = new JPanel(new BorderLayout());
            pnlMaster.setBorder(new TitledBorder("SONUÇ LİSTESİ (Düzenlemek için Çift Tıklayın)"));
            pnlMaster.add(new JScrollPane(tblMaster));

            // Detay Paneli
            JPanel pnlBottomContainer = new JPanel(new BorderLayout());
            tblDetail = new JTable();
            styleTable(tblDetail);
            JPanel pnlDetail = new JPanel(new BorderLayout());
            pnlDetail.setBorder(new TitledBorder("HIZLI GÖRÜNÜM (Salt Okunur)"));
            pnlDetail.add(new JScrollPane(tblDetail));
            
            // Buton Paneli
            JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            pnlActions.setBackground(new Color(245, 245, 245));
            pnlActions.setBorder(new MatteBorder(1,0,0,0, Color.LIGHT_GRAY));

            // YENİLİK: DÜZENLE BUTONU
            btnEdit = new JButton("Düzenle / Test Gir");
            btnReport = new JButton("Önizle");
            btnHTML = new JButton("PDF/HTML Kaydet"); 
            btnDelete = new JButton("Sil");

            btnEdit.setBackground(COLOR_WARNING); btnEdit.setForeground(Color.WHITE);
            btnReport.setBackground(COLOR_SUCCESS); btnReport.setForeground(Color.WHITE);
            btnHTML.setBackground(COLOR_BTN_ACTION); btnHTML.setForeground(Color.WHITE);
            btnDelete.setBackground(COLOR_DANGER); btnDelete.setForeground(Color.WHITE);
            
            btnEdit.setEnabled(false); btnReport.setEnabled(false); btnHTML.setEnabled(false); btnDelete.setEnabled(false);

            pnlActions.add(btnEdit);
            pnlActions.add(Box.createHorizontalStrut(15));
            pnlActions.add(btnReport);
            pnlActions.add(btnHTML);
            pnlActions.add(Box.createHorizontalStrut(15)); 
            pnlActions.add(btnDelete);

            pnlBottomContainer.add(pnlDetail, BorderLayout.CENTER);
            pnlBottomContainer.add(pnlActions, BorderLayout.SOUTH);

            split.setTopComponent(pnlMaster);
            split.setBottomComponent(pnlBottomContainer);
            split.setDividerLocation(400); 
            
            add(split, BorderLayout.CENTER);

            // OLAYLAR
            tblMaster.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && tblMaster.getSelectedRow() != -1) {
                    int id = Integer.parseInt(tblMaster.getValueAt(tblMaster.getSelectedRow(), 0).toString());
                    loadDetailData(id);
                    btnEdit.setEnabled(true); btnReport.setEnabled(true); btnHTML.setEnabled(true); btnDelete.setEnabled(true);
                } else {
                    btnEdit.setEnabled(false); btnReport.setEnabled(false); btnHTML.setEnabled(false); btnDelete.setEnabled(false);
                }
            });

            // YENİLİK 1: ÇİFT TIKLAMA İLE EDİTÖR AÇMA
            tblMaster.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && tblMaster.getSelectedRow() != -1) {
                        int id = Integer.parseInt(tblMaster.getValueAt(tblMaster.getSelectedRow(), 0).toString());
                        // Editör Penceresini Aç
                        new InspectionEditorDialog(id).setVisible(true);
                        // Kapanınca listeyi yenile (Değişiklikler görünsün)
                        executeFullQuery();
                    }
                }
            });

            btnEdit.addActionListener(e -> {
                int id = Integer.parseInt(tblMaster.getValueAt(tblMaster.getSelectedRow(), 0).toString());
                new InspectionEditorDialog(id).setVisible(true);
                executeFullQuery();
            });

            btnReport.addActionListener(e -> showReportPreview());
            btnHTML.addActionListener(e -> saveAsHTML()); 
            btnDelete.addActionListener(e -> deleteSelectedRecord());

            executeFullQuery();
        }

        // --- SQL SORGULARI ---
        private void executeFullQuery() {
            String searchText = txtSearch.getText().trim(); String searchCriteria = (String) cmbSearchCriteria.getSelectedItem(); StringBuilder sql = new StringBuilder();
            sql.append("SELECT i.inspection_id AS \"Muayene No\", l.plate_number AS \"Plaka\", (ind.first_name || ' ' || ind.last_name) AS \"Müşteri\", b.brand_name AS \"Marka\", v.production_year AS \"Yıl\", v.chassis_number AS \"Şasi No\", CASE WHEN EXISTS (SELECT 1 FROM test_result tr WHERE tr.inspection_id = i.inspection_id AND tr.is_passed = FALSE) THEN 'KALDI' WHEN (SELECT COUNT(*) FROM test_result tr WHERE tr.inspection_id = i.inspection_id) < (SELECT COUNT(*) FROM test_parameter) THEN 'SÜRÜYOR' ELSE 'GEÇTİ' END AS \"Sonuç\" FROM inspection i JOIN appointment a ON i.appointment_id = a.appointment_id JOIN vehicle v ON a.vehicle_id = v.vehicle_id JOIN license_registration l ON v.vehicle_id = l.vehicle_id JOIN model m ON v.model_id = m.model_id JOIN brand b ON m.brand_id = b.brand_id JOIN vehicle_owner vo ON v.vehicle_id = vo.vehicle_id JOIN owner o ON vo.owner_id = o.owner_id LEFT JOIN individual_owner ind ON o.owner_id = ind.owner_id WHERE 1=1 ");
            if (!searchText.isEmpty()) { if (searchCriteria.equals("Müşteri Adı")) sql.append("AND (ind.first_name ILIKE '%").append(searchText).append("%' OR ind.last_name ILIKE '%").append(searchText).append("%') "); else if (searchCriteria.equals("Plaka")) sql.append("AND l.plate_number ILIKE '%").append(searchText).append("%' "); else if (searchCriteria.equals("Şasi No")) sql.append("AND v.chassis_number ILIKE '%").append(searchText).append("%' "); else if (searchCriteria.equals("Muayene No")) try { sql.append("AND i.inspection_id = ").append(Integer.parseInt(searchText)).append(" "); } catch(Exception e){} }
            String selectedBrand = (String) cmbFilterBrand.getSelectedItem(); if (selectedBrand != null && !selectedBrand.equals("Tümü")) sql.append("AND b.brand_name = '").append(selectedBrand).append("' ");
            sql.append("AND v.production_year BETWEEN ").append((int)spinYearMin.getValue()).append(" AND ").append((int)spinYearMax.getValue()).append(" ");
            ArrayList<String> statuses = new ArrayList<>(); if (chkPassed.isSelected()) statuses.add("'GEÇTİ'"); if (chkFailed.isSelected()) statuses.add("'KALDI'"); if (chkPending.isSelected()) statuses.add("'SÜRÜYOR'");
            if (statuses.isEmpty()) sql.append("AND 1=0 "); else sql.append("AND (CASE WHEN EXISTS (SELECT 1 FROM test_result tr WHERE tr.inspection_id = i.inspection_id AND tr.is_passed = FALSE) THEN 'KALDI' WHEN (SELECT COUNT(*) FROM test_result tr WHERE tr.inspection_id = i.inspection_id) < (SELECT COUNT(*) FROM test_parameter) THEN 'SÜRÜYOR' ELSE 'GEÇTİ' END) IN (").append(String.join(",", statuses)).append(") ");
            sql.append("ORDER BY i.start_time DESC LIMIT 100");
            DBHelper.fillTable(tblMaster, sql.toString()); ((DefaultTableModel) tblDetail.getModel()).setRowCount(0);
        }
        private void loadDetailData(int inspectionId) { DBHelper.fillTable(tblDetail, "SELECT tp.test_name AS \"Test Adı\", COALESCE(CAST(tr.measured_value AS VARCHAR), '-') AS \"Ölçülen Değer\", tp.unit AS \"Birim\", (tp.min_limit || ' - ' || tp.max_limit) AS \"Referans\", CASE WHEN tr.test_result_id IS NULL THEN 'YAPILMADI' WHEN tr.is_passed THEN 'GEÇTİ' ELSE 'KALDI' END AS \"Durum\", COALESCE(tr.comments, '') AS \"Yorum\" FROM test_parameter tp LEFT JOIN test_result tr ON tp.test_parameter_id = tr.test_parameter_id AND tr.inspection_id = " + inspectionId + " ORDER BY tp.test_parameter_id"); }
        
        // Rapor ve Silme
        private String generateHTMLReport(int id) { StringBuilder sb = new StringBuilder(); try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); Statement stmt = conn.createStatement()) { String infoSql = "SELECT i.inspection_id, i.start_time, l.plate_number, v.chassis_number, v.engine_number, m.model_name, b.brand_name, ind.first_name, ind.last_name, ind.national_id FROM inspection i JOIN appointment a ON i.appointment_id=a.appointment_id JOIN vehicle v ON a.vehicle_id=v.vehicle_id JOIN license_registration l ON v.vehicle_id=l.vehicle_id JOIN model m ON v.model_id=m.model_id JOIN brand b ON m.brand_id=b.brand_id JOIN vehicle_owner vo ON v.vehicle_id=vo.vehicle_id JOIN owner o ON vo.owner_id=o.owner_id LEFT JOIN individual_owner ind ON o.owner_id=ind.owner_id WHERE i.inspection_id=" + id; ResultSet rs = stmt.executeQuery(infoSql); sb.append("<html><head><style>body { font-family: Arial, sans-serif; padding: 20px; } h1 { color: #2c3e50; border-bottom: 2px solid #3498db; } .box { background: #f9f9f9; padding: 15px; border: 1px solid #ddd; margin-bottom: 20px; } table { width: 100%; border-collapse: collapse; margin-top: 10px; } th, td { border: 1px solid #ddd; padding: 8px; text-align: left; } th { background-color: #2c3e50; color: white; } .pass { color: green; font-weight: bold; } .fail { color: red; font-weight: bold; }</style></head><body>"); if (rs.next()) { sb.append("<h1>ARAÇ MUAYENE DETAYLI RAPORU</h1><div class='box'><h3>Muayene Bilgileri</h3><b>Rapor No:</b> ").append(rs.getInt("inspection_id")).append("<br><b>Tarih:</b> ").append(rs.getTimestamp("start_time")).append("<br></div><div class='box'><h3>Araç & Müşteri</h3><b>Plaka:</b> ").append(rs.getString("plate_number")).append(" | <b>Araç:</b> ").append(rs.getString("brand_name")).append(" ").append(rs.getString("model_name")).append("<br><b>Şasi No:</b> ").append(rs.getString("chassis_number")).append("<br><b>Sahip:</b> ").append(rs.getString("first_name")).append(" ").append(rs.getString("last_name")).append(" (TC: ").append(rs.getString("national_id")).append(")</div>"); } sb.append("<h3>Test Sonuçları</h3><table><tr><th>Test Adı</th><th>Ölçülen</th><th>Referans</th><th>Durum</th></tr>"); String testSql = "SELECT tp.test_name, tr.measured_value, tp.min_limit, tp.max_limit, tr.is_passed FROM test_result tr JOIN test_parameter tp ON tr.test_parameter_id=tp.test_parameter_id WHERE tr.inspection_id="+id; ResultSet rs2 = stmt.executeQuery(testSql); boolean genelDurum = true; while(rs2.next()) { boolean gecti = rs2.getBoolean("is_passed"); if(!gecti) genelDurum = false; sb.append("<tr><td>").append(rs2.getString(1)).append("</td><td>").append(rs2.getString(2)).append("</td><td>").append(rs2.getString(3)).append("-").append(rs2.getString(4)).append("</td><td class='").append(gecti ? "pass" : "fail").append("'>").append(gecti ? "GEÇTİ" : "KALDI").append("</td></tr>"); } sb.append("</table><br><div class='box' style='text-align:center; font-size:18px;'>GENEL SONUÇ: ").append(genelDurum ? "<span class='pass'>MUAYENEDEN GEÇTİ</span>" : "<span class='fail'>MUAYENEDEN KALDI</span>").append("</div></body></html>"); } catch (Exception ex) { return "<html><body>Hata: " + ex.getMessage() + "</body></html>"; } return sb.toString(); }
        private void showReportPreview() { int id = Integer.parseInt(tblMaster.getValueAt(tblMaster.getSelectedRow(), 0).toString()); JEditorPane editorPane = new JEditorPane("text/html", generateHTMLReport(id)); editorPane.setEditable(false); editorPane.setCaretPosition(0); JScrollPane scrollPane = new JScrollPane(editorPane); scrollPane.setPreferredSize(new Dimension(800, 600)); JOptionPane.showMessageDialog(this, scrollPane, "Rapor Önizleme", JOptionPane.INFORMATION_MESSAGE); }
        private void saveAsHTML() { int id = Integer.parseInt(tblMaster.getValueAt(tblMaster.getSelectedRow(), 0).toString()); JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new File("Muayene_Raporu_" + id + ".html")); if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) { try (FileWriter fw = new FileWriter(fc.getSelectedFile())) { fw.write(generateHTMLReport(id)); JOptionPane.showMessageDialog(this, "Kaydedildi!"); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); } } }
        private void deleteSelectedRecord() { int id = Integer.parseInt(tblMaster.getValueAt(tblMaster.getSelectedRow(), 0).toString()); if(JOptionPane.showConfirmDialog(this, "Silme Onayı", "Emin misiniz?", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); Statement stmt = conn.createStatement()) { stmt.executeUpdate("DELETE FROM test_result WHERE inspection_id=" + id); stmt.executeUpdate("DELETE FROM inspection WHERE inspection_id=" + id); JOptionPane.showMessageDialog(this, "Silindi."); executeFullQuery(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); } } }

        // UI Helpers (v4.3 aynı)
        private JPanel createSearchPanel() { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10)); p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY)); p.setBackground(Color.WHITE); p.add(new JLabel("🔍 Detaylı Arama:")); cmbSearchCriteria = new JComboBox<>(new String[]{"Müşteri Adı", "Plaka", "Şasi No", "Muayene No", "Ruhsat Seri No"}); cmbSearchCriteria.setPreferredSize(new Dimension(150, 35)); p.add(cmbSearchCriteria); txtSearch = new JTextField(30); txtSearch.setPreferredSize(new Dimension(300, 35)); txtSearch.addActionListener(e -> executeFullQuery()); p.add(txtSearch); JButton btnSearch = new JButton("BUL"); btnSearch.setBackground(COLOR_BTN_ACTION); btnSearch.setForeground(Color.WHITE); btnSearch.setPreferredSize(new Dimension(80, 35)); btnSearch.addActionListener(e -> executeFullQuery()); p.add(btnSearch); JButton btnReset = new JButton("Temizle"); btnReset.addActionListener(e -> { txtSearch.setText(""); cmbFilterBrand.setSelectedIndex(0); chkPassed.setSelected(true); chkFailed.setSelected(true); chkPending.setSelected(true); executeFullQuery(); }); p.add(btnReset); return p; }
        private JPanel createFilterPanel() { JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBorder(new CompoundBorder(new MatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY), new EmptyBorder(10, 10, 10, 10))); p.setBackground(COLOR_BG_FILTER); p.setPreferredSize(new Dimension(220, 0)); JLabel lblTitle = new JLabel("FİLTRELER"); lblTitle.setFont(FONT_TITLE); lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(lblTitle); p.add(Box.createVerticalStrut(15)); addFilterLabel(p, "Araç Markası:"); cmbFilterBrand = new JComboBox<>(); cmbFilterBrand.addItem("Tümü"); loadBrandsToCombo(); cmbFilterBrand.setMaximumSize(new Dimension(200, 30)); cmbFilterBrand.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(cmbFilterBrand); p.add(Box.createVerticalStrut(15)); addFilterLabel(p, "Muayene Durumu:"); chkPassed = new JCheckBox("GEÇTİ (Başarılı)", true); chkFailed = new JCheckBox("KALDI (Hatalı)", true); chkPending = new JCheckBox("SÜRÜYOR (Bekleyen)", true); p.add(chkPassed); p.add(chkFailed); p.add(chkPending); p.add(Box.createVerticalStrut(15)); addFilterLabel(p, "Model Yılı Aralığı:"); JPanel pnlYear = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); pnlYear.setOpaque(false); spinYearMin = new JSpinner(new SpinnerNumberModel(2000, 1980, 2025, 1)); spinYearMax = new JSpinner(new SpinnerNumberModel(2025, 1980, 2025, 1)); spinYearMin.setPreferredSize(new Dimension(70, 25)); spinYearMax.setPreferredSize(new Dimension(70, 25)); pnlYear.add(spinYearMin); pnlYear.add(new JLabel(" - ")); pnlYear.add(spinYearMax); pnlYear.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(pnlYear); p.add(Box.createVerticalStrut(20)); JButton btnApply = new JButton("Filtreleri Uygula"); btnApply.setAlignmentX(Component.LEFT_ALIGNMENT); btnApply.setMaximumSize(new Dimension(200, 35)); btnApply.addActionListener(e -> executeFullQuery()); p.add(btnApply); return p; }
        private void addFilterLabel(JPanel p, String text) { JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 12)); l.setForeground(Color.GRAY); l.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(l); p.add(Box.createVerticalStrut(5)); }
        private void loadBrandsToCombo() { try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT DISTINCT brand_name FROM brand ORDER BY brand_name")) { while (rs.next()) cmbFilterBrand.addItem(rs.getString(1)); } catch (Exception e) {} }
    }

    // ==========================================
    // YENİLİK 1: DETAYLI EDİTÖR PENCERESİ
    // ==========================================
    static class InspectionEditorDialog extends JDialog {
        int inspectionId;
        JTable tblTests;
        JTextArea txtNotes;

        public InspectionEditorDialog(int id) {
            this.inspectionId = id;
            setTitle("Muayene Kartı & Test Girişi - ID: " + id);
            setSize(900, 600);
            setLocationRelativeTo(null);
            setModal(true);
            setLayout(new BorderLayout());

            // Üst Bilgi
            JPanel pnlInfo = new JPanel(new GridLayout(2, 4, 10, 10));
            pnlInfo.setBorder(new TitledBorder("Araç Bilgileri"));
            pnlInfo.setBackground(new Color(240, 240, 240));
            loadInfo(pnlInfo);
            add(pnlInfo, BorderLayout.NORTH);

            // Test Tablosu
            tblTests = new JTable();
            tblTests.setRowHeight(30);
            // Model: ID, Test Adı, Min, Max, Değer, Geçti (Checkbox)
            DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Test Adı", "Min", "Max", "Ölçülen Değer", "Geçti"}, 0) {
                public boolean isCellEditable(int row, int col) { return col == 4 || col == 4; }
                public Class<?> getColumnClass(int col) { return col == 5 ? Boolean.class : String.class; }
            };
            tblTests.setModel(model);
            loadTestParams(model);
            
            JPanel pnlCenter = new JPanel(new BorderLayout());
            pnlCenter.setBorder(new TitledBorder("TEST SONUÇLARI (Düzenlenebilir)"));
            pnlCenter.add(new JScrollPane(tblTests), BorderLayout.CENTER);
            
            txtNotes = new JTextArea(3, 20);
            pnlCenter.add(new JScrollPane(txtNotes), BorderLayout.SOUTH);
            pnlCenter.add(new JLabel("Teknisyen Notu:"), BorderLayout.NORTH); // Ufak düzeltme
            add(pnlCenter, BorderLayout.CENTER);

            // Kaydet
            JButton btnSave = new JButton("💾 DEĞİŞİKLİKLERİ VE TEST SONUÇLARINI KAYDET");
            btnSave.setBackground(COLOR_SUCCESS);
            btnSave.setForeground(Color.WHITE);
            btnSave.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btnSave.addActionListener(e -> saveChanges());
            add(btnSave, BorderLayout.SOUTH);
        }

        private void loadInfo(JPanel p) {
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); Statement stmt = conn.createStatement()) {
                String sql = "SELECT l.plate_number, v.chassis_number, m.model_name, b.brand_name, ind.first_name, ind.last_name, i.technician_notes FROM inspection i JOIN appointment a ON i.appointment_id=a.appointment_id JOIN vehicle v ON a.vehicle_id=v.vehicle_id JOIN license_registration l ON v.vehicle_id=l.vehicle_id JOIN model m ON v.model_id=m.model_id JOIN brand b ON m.brand_id=b.brand_id JOIN vehicle_owner vo ON v.vehicle_id=vo.vehicle_id JOIN owner o ON vo.owner_id=o.owner_id LEFT JOIN individual_owner ind ON o.owner_id=ind.owner_id WHERE i.inspection_id=" + inspectionId;
                ResultSet rs = stmt.executeQuery(sql);
                if(rs.next()) {
                    p.add(new JLabel("Plaka: " + rs.getString(1)));
                    p.add(new JLabel("Model: " + rs.getString(4) + " " + rs.getString(3)));
                    p.add(new JLabel("Şasi: " + rs.getString(2)));
                    p.add(new JLabel("Sahip: " + rs.getString(5) + " " + rs.getString(6)));
                    if(txtNotes != null) txtNotes.setText(rs.getString(7));
                }
            } catch(Exception e) {}
        }

        private void loadTestParams(DefaultTableModel model) {
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); Statement stmt = conn.createStatement()) {
                String sql = "SELECT tp.test_parameter_id, tp.test_name, tp.min_limit, tp.max_limit, tr.measured_value, tr.is_passed FROM test_parameter tp LEFT JOIN test_result tr ON tp.test_parameter_id=tr.test_parameter_id AND tr.inspection_id=" + inspectionId + " ORDER BY tp.test_parameter_id";
                ResultSet rs = stmt.executeQuery(sql);
                while(rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getBigDecimal(3), rs.getBigDecimal(4), 
                        rs.getObject(5), // Değer
                        rs.getObject(6) != null ? rs.getBoolean(6) : Boolean.FALSE // Geçti
                    });
                }
            } catch(Exception e) {}
        }

        private void saveChanges() {
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
                conn.setAutoCommit(false);
                // Önceki sonuçları sil
                conn.createStatement().executeUpdate("DELETE FROM test_result WHERE inspection_id=" + inspectionId);
                
                String insertSQL = "INSERT INTO test_result (inspection_id, test_parameter_id, measured_value, is_passed) VALUES (?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(insertSQL);
                DefaultTableModel model = (DefaultTableModel) tblTests.getModel();
                
                for(int i=0; i<model.getRowCount(); i++) {
                    Object val = model.getValueAt(i, 4);
                    if(val != null && !val.toString().trim().isEmpty()) {
                        ps.setInt(1, inspectionId);
                        ps.setInt(2, (int) model.getValueAt(i, 0));
                        ps.setBigDecimal(3, new java.math.BigDecimal(val.toString()));
                        ps.setBoolean(4, (Boolean) model.getValueAt(i, 5));
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
                
                PreparedStatement psN = conn.prepareStatement("UPDATE inspection SET technician_notes = ? WHERE inspection_id = ?");
                psN.setString(1, txtNotes.getText());
                psN.setInt(2, inspectionId);
                psN.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Değişiklikler Kaydedildi!");
                dispose();
            } catch(Exception e) { JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage()); }
        }
    }

    // ==========================================
    // YENİLİK 2: DETAYLI YENİ KAYIT PENCERESİ
    // ==========================================
    static class DetailedRegistrationPanel extends JPanel {
        JTextField txtPlate, txtChassis, txtEngine, txtYear, txtColor;
        JTextField txtName, txtSurname, txtTC, txtPhone, txtEmail;
        JComboBox<ComboItem> cmbModel;

        public DetailedRegistrationPanel() {
            setLayout(new BorderLayout());
            
            // Ana Panel (GridBag)
            JPanel pnlMain = new JPanel(new GridBagLayout());
            pnlMain.setBorder(new EmptyBorder(20, 40, 20, 40));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.NORTH;

            // SOL: Araç
            JPanel pnlVehicle = new JPanel(new GridLayout(0, 2, 5, 10));
            pnlVehicle.setBorder(new TitledBorder(new LineBorder(COLOR_BTN_ACTION), " 🚗 ARAÇ BİLGİLERİ ", TitledBorder.CENTER, TitledBorder.TOP, FONT_HEADER));
            pnlVehicle.add(new JLabel("Marka/Model:")); cmbModel = new JComboBox<>(); loadModels(); pnlVehicle.add(cmbModel);
            pnlVehicle.add(new JLabel("Plaka:")); txtPlate = new JTextField(); pnlVehicle.add(txtPlate);
            pnlVehicle.add(new JLabel("Şasi No:")); txtChassis = new JTextField(); pnlVehicle.add(txtChassis);
            pnlVehicle.add(new JLabel("Motor No:")); txtEngine = new JTextField(); pnlVehicle.add(txtEngine);
            pnlVehicle.add(new JLabel("Renk:")); txtColor = new JTextField(); pnlVehicle.add(txtColor);
            pnlVehicle.add(new JLabel("Yıl:")); txtYear = new JTextField(); pnlVehicle.add(txtYear);

            // SAĞ: Müşteri
            JPanel pnlOwner = new JPanel(new GridLayout(0, 2, 5, 10));
            pnlOwner.setBorder(new TitledBorder(new LineBorder(new Color(155, 89, 182)), " 👤 RUHSAT SAHİBİ ", TitledBorder.CENTER, TitledBorder.TOP, FONT_HEADER));
            pnlOwner.add(new JLabel("TC Kimlik:")); txtTC = new JTextField(); pnlOwner.add(txtTC);
            pnlOwner.add(new JLabel("Ad:")); txtName = new JTextField(); pnlOwner.add(txtName);
            pnlOwner.add(new JLabel("Soyad:")); txtSurname = new JTextField(); pnlOwner.add(txtSurname);
            pnlOwner.add(new JLabel("Telefon:")); txtPhone = new JTextField(); pnlOwner.add(txtPhone);
            pnlOwner.add(new JLabel("E-Posta:")); txtEmail = new JTextField(); pnlOwner.add(txtEmail);

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5;
            pnlMain.add(pnlVehicle, gbc);
            gbc.gridx = 1; 
            pnlMain.add(pnlOwner, gbc);

            JButton btnSave = new JButton("KAYDET VE RANDEVU OLUŞTUR");
            btnSave.setBackground(COLOR_SUCCESS);
            btnSave.setForeground(Color.WHITE);
            btnSave.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btnSave.setPreferredSize(new Dimension(300, 50));
            btnSave.addActionListener(e -> saveFullData());

            add(new JScrollPane(pnlMain), BorderLayout.CENTER);
            JPanel pnlBtn = new JPanel(); pnlBtn.add(btnSave);
            add(pnlBtn, BorderLayout.SOUTH);
        }

        private void loadModels() { try(Connection c=DriverManager.getConnection(DB_URL,USER,PASS); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT model_id, b.brand_name || ' - ' || m.model_name FROM model m JOIN brand b ON m.brand_id=b.brand_id ORDER BY b.brand_name")) { while(r.next()) cmbModel.addItem(new ComboItem(r.getInt(1), r.getString(2))); }catch(Exception e){} }
        
        private void saveFullData() {
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
                conn.setAutoCommit(false);
                try {
                    PreparedStatement psO = conn.prepareStatement("INSERT INTO owner(owner_type) VALUES('INDIVIDUAL') RETURNING owner_id");
                    ResultSet rsO = psO.executeQuery(); rsO.next(); int oId = rsO.getInt(1);
                    PreparedStatement psI = conn.prepareStatement("INSERT INTO individual_owner(owner_id, national_id, first_name, last_name) VALUES(?,?,?,?)");
                    psI.setInt(1, oId); psI.setString(2, txtTC.getText()); psI.setString(3, txtName.getText()); psI.setString(4, txtSurname.getText()); psI.executeUpdate();
                    
                    PreparedStatement psV = conn.prepareStatement("INSERT INTO vehicle(model_id, chassis_number, engine_number, color, production_year) VALUES(?,?,?,?,?) RETURNING vehicle_id");
                    psV.setInt(1, ((ComboItem)cmbModel.getSelectedItem()).id); psV.setString(2, txtChassis.getText()); psV.setString(3, txtEngine.getText()); psV.setString(4, txtColor.getText()); psV.setInt(5, Integer.parseInt(txtYear.getText()));
                    ResultSet rsV = psV.executeQuery(); rsV.next(); int vId = rsV.getInt(1);
                    
                    conn.createStatement().executeUpdate("INSERT INTO vehicle_owner(vehicle_id, owner_id) VALUES("+vId+","+oId+")");
                    PreparedStatement psL = conn.prepareStatement("INSERT INTO license_registration(vehicle_id, plate_number, license_serial_code, registration_date) VALUES(?,?,?,CURRENT_DATE)");
                    psL.setInt(1, vId); psL.setString(2, txtPlate.getText()); psL.setString(3, "SERI-"+vId); psL.executeUpdate();
                    
                    conn.createStatement().executeUpdate("INSERT INTO appointment(vehicle_id, station_id, appointment_date, status) VALUES("+vId+", (SELECT MIN(station_id) FROM inspection_station), NOW(), 'ACTIVE')");
                    conn.createStatement().executeUpdate("INSERT INTO inspection(appointment_id, inspector_id, start_time, result_status) VALUES((SELECT MAX(appointment_id) FROM appointment), (SELECT MIN(personnel_id) FROM personnel), NOW(), 'PENDING')");
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "Kayıt Başarılı!");
                } catch(Exception ex) { conn.rollback(); JOptionPane.showMessageDialog(this, "Hata: "+ex.getMessage()); }
            } catch(Exception e){}
        }
    }

    
    // YARDIMCILAR (V4.3 ile Aynı)
    static class ComboItem { int id; String v; public ComboItem(int id, String v){this.id=id;this.v=v;} public String toString(){return v;} }
    public static void styleTable(JTable table) { table.setRowHeight(28); table.setShowGrid(true); table.setGridColor(Color.LIGHT_GRAY); table.getTableHeader().setFont(FONT_HEADER); ((DefaultTableCellRenderer)table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER); }
    static class DBHelper { public static void fillTable(JTable table, String sql) { try(Connection c=DriverManager.getConnection(DB_URL,USER,PASS);Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){ResultSetMetaData m=r.getMetaData();Vector<String> col=new Vector<>();for(int i=1;i<=m.getColumnCount();i++)col.add(m.getColumnLabel(i));Vector<Vector<Object>> d=new Vector<>();while(r.next()){Vector<Object> row=new Vector<>();for(int i=1;i<=m.getColumnCount();i++)row.add(r.getObject(i));d.add(row);}table.setModel(new DefaultTableModel(d,col){@Override public boolean isCellEditable(int r,int c){return false;}});}catch(Exception e){e.printStackTrace();}} }
}