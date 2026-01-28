package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class ReportPreviewDialog extends JDialog {
    private static ReportPreviewDialog instance;

    private JTable tableTests;
    private DefaultTableModel modelTests;
    private JTextArea txtDefects; // Kusurları göstermek için alan

    public static ReportPreviewDialog getInstance(JFrame parent, int inspectionId, String plate, String ownerName) {
        if (instance == null) {
            instance = new ReportPreviewDialog(parent, inspectionId, plate, ownerName);
        }
        return instance;
    }

    private ReportPreviewDialog(JFrame parent, int inspectionId, String plate, String ownerName) {
        super(parent, "Rapor Önizleme", true);
        setSize(900, 750); // Biraz daha büyüttük
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // --- ANA PANEL ---
        JPanel pnlContent = new JPanel();
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));
        pnlContent.setBackground(Color.WHITE);
        pnlContent.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. BAŞLIK
        JLabel lblHeader = new JLabel("ARAÇ MUAYENE DETAYLI RAPORU");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(new Color(41, 128, 185));
        lblHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(1000, 2));
        sep.setForeground(new Color(41, 128, 185));

        // 2. BİLGİ KUTULARI
        JPanel pnlInfo = createInfoPanel("Muayene Bilgileri", 
                "<html><b>Rapor No:</b> " + inspectionId + "<br><b>Tarih:</b> " + new java.util.Date().toString() + "</html>");

        JPanel pnlVehicle = createInfoPanel("Araç & Müşteri", 
                "<html><b>Plaka:</b> " + plate + "<br><b>Sahip:</b> " + ownerName + "</html>");

        // 3. TEST SONUÇLARI TABLOSU
        JLabel lblTableTitle = new JLabel("Test Parametreleri ve Ölçümler");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTableTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTableTitle.setBorder(new EmptyBorder(10, 0, 5, 0));

        // Tablo Modeli
        String[] columns = {"Test Adı", "Ölçülen Değer", "Referans Aralığı", "Durum"};
        modelTests = new DefaultTableModel(columns, 0);
        tableTests = new JTable(modelTests);
        styleTable(tableTests);
        
        JScrollPane scrollPane = new JScrollPane(tableTests);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(850, 200));
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // 4. KUSURLAR BÖLÜMÜ (Defect Catalog'dan gelenler)
        JLabel lblDefectsTitle = new JLabel("Tespit Edilen Kusurlar (Defect List)");
        lblDefectsTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDefectsTitle.setForeground(new Color(192, 57, 43)); // Kırmızı başlık
        lblDefectsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblDefectsTitle.setBorder(new EmptyBorder(15, 0, 5, 0));

        txtDefects = new JTextArea();
        txtDefects.setEditable(false);
        txtDefects.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDefects.setBackground(new Color(255, 245, 245)); // Hafif kırmızımsı
        txtDefects.setBorder(new LineBorder(Color.LIGHT_GRAY));
        
        JScrollPane scrollDefects = new JScrollPane(txtDefects);
        scrollDefects.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollDefects.setPreferredSize(new Dimension(850, 100));

        // 5. GENEL SONUÇ
        JPanel pnlResult = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlResult.setBackground(Color.WHITE);
        pnlResult.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlResult.setMaximumSize(new Dimension(1000, 60));
        
        JLabel lblResult = new JLabel("GENEL SONUÇ HESAPLANIYOR...");
        lblResult.setFont(new Font("Segoe UI", Font.BOLD, 24));
        pnlResult.add(lblResult);

        // --- BİLEŞENLERİ EKLE ---
        pnlContent.add(lblHeader);
        pnlContent.add(Box.createVerticalStrut(5));
        pnlContent.add(sep);
        pnlContent.add(Box.createVerticalStrut(15));
        pnlContent.add(pnlInfo);
        pnlContent.add(Box.createVerticalStrut(5));
        pnlContent.add(pnlVehicle);
        pnlContent.add(Box.createVerticalStrut(15));
        pnlContent.add(lblTableTitle);
        pnlContent.add(scrollPane);
        pnlContent.add(lblDefectsTitle);     // Yeni: Kusur Başlığı
        pnlContent.add(scrollDefects);       // Yeni: Kusur Listesi
        pnlContent.add(Box.createVerticalStrut(10));
        pnlContent.add(pnlResult);

        // --- VERİLERİ ÇEK ---
        loadRealData(inspectionId, lblResult);

        // --- ALT BUTON ---
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("Kapat");
        btnOk.addActionListener(e -> dispose());
        pnlBottom.add(btnOk);

        add(new JScrollPane(pnlContent), BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);
    }

    // ==========================================
    // KRİTİK BÖLÜM: VERİTABANINDAN ÇEKME
    // ==========================================
    private void loadRealData(int inspectionId, JLabel lblResultLabel) {
        boolean isAllPassed = true;
        
        try (Connection conn = DBHelper.getConnection()) {
            
            // 1. TEST SONUÇLARINI ÇEK (TestParameter + TestResult)
            String sqlTests = 
                "SELECT tp.test_name, tr.measured_value, tp.unit, tp.min_limit, tp.max_limit, tr.is_passed " +
                "FROM test_result tr " +
                "JOIN test_parameter tp ON tr.test_parameter_id = tp.test_parameter_id " +
                "WHERE tr.inspection_id = ?";
            
            PreparedStatement psTest = conn.prepareStatement(sqlTests);
            psTest.setInt(1, inspectionId);
            ResultSet rsTest = psTest.executeQuery();

            while (rsTest.next()) {
                String name = rsTest.getString("test_name");
                String val = rsTest.getString("measured_value") + " " + rsTest.getString("unit");
                
                String min = rsTest.getString("min_limit");
                String max = rsTest.getString("max_limit");
                String ref = (min != null ? min : "0") + " - " + (max != null ? max : "∞");
                
                boolean passed = rsTest.getBoolean("is_passed");
                if (!passed) isAllPassed = false;

                modelTests.addRow(new Object[]{ name, val, ref, passed ? "GEÇTİ" : "KALDI" });
            }

            // 2. KUSURLARI ÇEK (DefectCatalog + InspectionDefect)
            String sqlDefects = 
                "SELECT d.defect_code, d.description, d.severity " +
                "FROM inspection_defect id " +
                "JOIN defect_catalog d ON id.defect_id = d.defect_id " +
                "WHERE id.inspection_id = ?";
                
            PreparedStatement psDefect = conn.prepareStatement(sqlDefects);
            psDefect.setInt(1, inspectionId);
            ResultSet rsDefect = psDefect.executeQuery();
            
            StringBuilder sbDefects = new StringBuilder();
            boolean hasDefects = false;
            while(rsDefect.next()) {
                hasDefects = true;
                isAllPassed = false; // Kusur varsa kalmıştır (veya kusurlu geçmiştir)
                sbDefects.append(String.format("[%s] %s - (%s)\n", 
                    rsDefect.getString("defect_code"), 
                    rsDefect.getString("description"), 
                    rsDefect.getString("severity")));
            }
            
            if (!hasDefects) {
                txtDefects.setText("Kusur kaydı bulunmamaktadır.");
                txtDefects.setForeground(new Color(39, 174, 96)); // Yeşil yazı
            } else {
                txtDefects.setText(sbDefects.toString());
                txtDefects.setForeground(Color.BLACK);
            }

            // 3. GENEL SONUCU YAZDIR
            if (isAllPassed) {
                lblResultLabel.setText("GENEL SONUÇ: MUAYENEDEN GEÇTİ");
                lblResultLabel.setForeground(new Color(39, 174, 96)); // Yeşil
            } else {
                lblResultLabel.setText("GENEL SONUÇ: MUAYENEDEN KALDI / KUSURLU");
                lblResultLabel.setForeground(new Color(192, 57, 43)); // Kırmızı
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Veri çekme hatası: " + e.getMessage());
        }
    }

    // --- YARDIMCI METODLAR ---
    private JPanel createInfoPanel(String title, String htmlContent) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(new Color(250, 250, 250));
        pnl.setBorder(new CompoundBorder(
                new LineBorder(Color.LIGHT_GRAY, 1),
                new EmptyBorder(10, 15, 10, 15)
        ));
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnl.setMaximumSize(new Dimension(1000, 80));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JLabel lblContent = new JLabel(htmlContent);
        lblContent.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblContent.setBorder(new EmptyBorder(5, 0, 0, 0));

        pnl.add(lblTitle, BorderLayout.NORTH);
        pnl.add(lblContent, BorderLayout.CENTER);
        return pnl;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(44, 62, 80)); 
        table.getTableHeader().setForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        
        // "Durum" kolonu için özel renklendirme (Hücre Boyayıcı)
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) value;
                if ("GEÇTİ".equals(status)) {
                    c.setForeground(new Color(39, 174, 96));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });
    }
}