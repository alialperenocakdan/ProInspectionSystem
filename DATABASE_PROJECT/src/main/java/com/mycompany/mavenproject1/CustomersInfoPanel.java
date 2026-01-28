package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CustomersInfoPanel extends JPanel {
    private static CustomersInfoPanel instance;
   
    private JTable tblCustomers;
    private DefaultTableModel modelCustomers;
    private JTextField txtSearch;
    private JComboBox<String> cmbTypeFilter;
    private JButton btnSearch, btnRefresh;

    public static CustomersInfoPanel getInstance() {
        if (instance == null) {
            instance = new CustomersInfoPanel();
        }
        return instance;
    }

    private CustomersInfoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. ÜST PANEL: ARAMA ve FİLTRE
        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlTop.setBorder(createStyledBorder("Müşteri Sorgulama"));
        pnlTop.setBackground(Color.WHITE);

        pnlTop.add(new JLabel("🔍 Ara (İsim/No):"));
        txtSearch = new JTextField(20);
        pnlTop.add(txtSearch);

        pnlTop.add(new JLabel("Müşteri Tipi:"));
        cmbTypeFilter = new JComboBox<>(new String[]{"Tümü", "Bireysel", "Kurumsal"});
        pnlTop.add(cmbTypeFilter);

        btnSearch = new JButton("Bul");
        btnSearch.setBackground(AppConfig.COLOR_BTN_ACTION);
        btnSearch.setForeground(Color.WHITE);
        pnlTop.add(btnSearch);

        btnRefresh = new JButton("Yenile");
        pnlTop.add(btnRefresh);

        add(pnlTop, BorderLayout.NORTH);

        // 2. ORTA PANEL: TABLO
        // Tüm alanları kapsayacak sütunlar (Hem Bireysel Hem Kurumsal için ortak yapı)
        String[] columns = {"ID", "Tip", "Müşteri Adı / Ünvan", "TC / Vergi No", "Vergi Dairesi", "İlgili Kişi", "Kayıt Tarihi"};
        
        modelCustomers = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; } // Sadece izleme modu
        };

        tblCustomers = new JTable(modelCustomers);
        DBHelper.styleTable(tblCustomers);
        
        // Sütun genişlik ayarları
        tblCustomers.getColumnModel().getColumn(0).setMaxWidth(50); // ID
        tblCustomers.getColumnModel().getColumn(1).setPreferredWidth(80); // Tip (Bireysel/Kurumsal)
        tblCustomers.getColumnModel().getColumn(2).setPreferredWidth(200); // İsim alanı geniş olsun

        add(new JScrollPane(tblCustomers), BorderLayout.CENTER);

        // 3. EVENTS (OLAYLAR)
        btnSearch.addActionListener(e -> loadData());
        
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbTypeFilter.setSelectedIndex(0);
            loadData();
        });
        
        txtSearch.addActionListener(e -> loadData()); // Enter tuşu ile arama

        // İlk açılışta verileri çek
        loadData();
    }

    private void loadData() {
        modelCustomers.setRowCount(0);
        String search = txtSearch.getText().trim();
        String typeFilter = (String) cmbTypeFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder();
        
        // --- KRİTİK SQL SORGU --- 
        // Hem individual_owner hem company_owner tablolarını LEFT JOIN ile bağlıyoruz.
        // CASE WHEN ile hangi tipse onun verisini "customer_name" ve "identifier" sütununa çekiyoruz.
        
        sql.append("SELECT o.owner_id, o.owner_type, o.created_date, ");
        
        // 1. İsim Birleştirme: Bireysel ise Ad+Soyad, Kurumsal ise Şirket Adı
        sql.append("CASE WHEN o.owner_type = 'INDIVIDUAL' THEN (i.first_name || ' ' || i.last_name) ");
        sql.append("     ELSE c.company_name END AS customer_name, ");
        
        // 2. Kimlik No Birleştirme: TC veya Vergi No
        sql.append("CASE WHEN o.owner_type = 'INDIVIDUAL' THEN i.national_id ");
        sql.append("     ELSE c.tax_number END AS identifier, ");
        
        // 3. Diğer alanlar
        sql.append("c.tax_office, c.contact_person ");
        
        sql.append("FROM owner o ");
        sql.append("LEFT JOIN individual_owner i ON o.owner_id = i.owner_id ");
        sql.append("LEFT JOIN company_owner c ON o.owner_id = c.owner_id ");
        sql.append("WHERE 1=1 ");

        // Filtreler
        if (!search.isEmpty()) {
            sql.append("AND (");
            sql.append("i.first_name ILIKE '%").append(search).append("%' OR ");
            sql.append("i.last_name ILIKE '%").append(search).append("%' OR ");
            sql.append("i.national_id LIKE '%").append(search).append("%' OR ");
            sql.append("c.company_name ILIKE '%").append(search).append("%' OR ");
            sql.append("c.tax_number LIKE '%").append(search).append("%'");
            sql.append(") ");
        }

        if ("Bireysel".equals(typeFilter)) {
            sql.append("AND o.owner_type = 'INDIVIDUAL' ");
        } else if ("Kurumsal".equals(typeFilter)) {
            sql.append("AND o.owner_type = 'COMPANY' ");
        }

        sql.append("ORDER BY o.owner_id DESC");

        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {

            while (rs.next()) {
                String typeRaw = rs.getString("owner_type");
                String typeDisplay = "INDIVIDUAL".equals(typeRaw) ? "Bireysel" : "Kurumsal";
                
                // Verileri tabloya ekle
                modelCustomers.addRow(new Object[]{
                    rs.getInt("owner_id"),
                    typeDisplay,
                    rs.getString("customer_name"),
                    rs.getString("identifier"), // TC veya Vergi No
                    rs.getString("tax_office") != null ? rs.getString("tax_office") : "-", // Sadece kurumsalda dolu gelir
                    rs.getString("contact_person") != null ? rs.getString("contact_person") : "-", // Sadece kurumsalda dolu gelir
                    rs.getTimestamp("created_date")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Veri yüklenirken hata: " + e.getMessage());
        }
    }

    private TitledBorder createStyledBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), 
                title, 
                TitledBorder.LEFT, 
                TitledBorder.TOP, 
                new Font("Segoe UI", Font.BOLD, 14));
    }
}