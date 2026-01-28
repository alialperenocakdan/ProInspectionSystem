package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.util.Vector; 

public class DetailedRegistrationPanel extends JPanel {
    private static DetailedRegistrationPanel instance;
    ThemeDecorator theme = ThemeDecorator.getInstance();
    
    // Ortak Araç Alanları
    JTextField txtPlate, txtChassis, txtEngine, txtYear, txtColor;
    
    // Bireysel Alanlar
    JTextField txtName, txtSurname, txtTC;
    
    // Kurumsal Alanlar
    JTextField txtTaxNo, txtCompanyName, txtTaxOffice, txtContactPerson;
    
    // Ortak İletişim
    JTextField txtPhone, txtEmail;
    
    // Araç ComboBox Yapıları
    JComboBox<ComboItem> cmbBrand; 
    JComboBox<ComboItem> cmbModel;
    JComboBox<ComboItem> cmbType; 
    
    // Randevu/Muayene Seçim ComboBox'ları
    JComboBox<ComboItem> cmbStation;
    JComboBox<ComboItem> cmbInspector;
    
    // Müşteri Tipi Seçimi
    JRadioButton rdoIndividual, rdoCompany;
    JPanel pnlOwnerFields; 

    public static DetailedRegistrationPanel getInstance() {
        if (instance == null) {
            instance = new DetailedRegistrationPanel();
        }
        return instance;
    }

    private DetailedRegistrationPanel() {
        setLayout(new BorderLayout());
        
        // Ana Grid Panel
        JPanel pnlMain = new JPanel(new GridBagLayout());
        pnlMain.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        // ============================================================
        // 1. SOL TARAF: ARAÇ BİLGİLERİ
        // ============================================================
        JPanel pnlVehicle = new JPanel(new GridLayout(0, 2, 5, 10));
        pnlVehicle.setBorder(new TitledBorder(new LineBorder(AppConfig.COLOR_BTN_ACTION), "ARAÇ BİLGİLERİ ", TitledBorder.CENTER, TitledBorder.TOP, AppConfig.FONT_HEADER));
        
        // Marka (DB'den)
        pnlVehicle.add(new JLabel("Marka:")); 
        cmbBrand = new JComboBox<>(DBHelper.getBrandsModel()); 
        pnlVehicle.add(cmbBrand);

        // Model (DB'den)
        pnlVehicle.add(new JLabel("Model:")); 
        cmbModel = new JComboBox<>(); 
        pnlVehicle.add(cmbModel);

        // Marka seçildiğinde Modelleri getir
        cmbBrand.addActionListener(e -> {
            ComboItem selectedBrand = (ComboItem) cmbBrand.getSelectedItem();
            if (selectedBrand != null) {
                DefaultComboBoxModel<ComboItem> newModel = DBHelper.getModelsByBrandId(selectedBrand.getId());
                cmbModel.setModel(newModel);
                if (cmbModel.getItemCount() > 0) cmbModel.setSelectedIndex(0);
            }
        });
        
        if (cmbBrand.getItemCount() > 0) cmbBrand.setSelectedIndex(0);

        // Kasa Tipi (DB'den)
        pnlVehicle.add(new JLabel("Kasa Tipi:"));
        cmbType = new JComboBox<>(DBHelper.getVehicleTypesModel());
        pnlVehicle.add(cmbType);

        pnlVehicle.add(new JLabel("Plaka:")); txtPlate = new JTextField(); pnlVehicle.add(txtPlate);
        pnlVehicle.add(new JLabel("Şasi No:")); txtChassis = new JTextField(); pnlVehicle.add(txtChassis);
        pnlVehicle.add(new JLabel("Motor No:")); txtEngine = new JTextField(); pnlVehicle.add(txtEngine);
        pnlVehicle.add(new JLabel("Renk:")); txtColor = new JTextField(); pnlVehicle.add(txtColor);
        pnlVehicle.add(new JLabel("Yıl:")); txtYear = new JTextField(); pnlVehicle.add(txtYear);


        // ============================================================
        // 2. SAĞ TARAF: MÜŞTERİ BİLGİLERİ
        // ============================================================
        JPanel pnlOwner = new JPanel(new BorderLayout(5, 5));
        pnlOwner.setBorder(new TitledBorder(new LineBorder(new Color(155, 89, 182)), " RUHSAT SAHİBİ ", TitledBorder.CENTER, TitledBorder.TOP, AppConfig.FONT_HEADER));
        
        // Tip Seçimi (Radio Buttonlar)
        JPanel pnlType = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ButtonGroup grpType = new ButtonGroup();
        rdoIndividual = new JRadioButton("Bireysel Müşteri", true);
        rdoCompany = new JRadioButton("Kurumsal (Şirket)");
        grpType.add(rdoIndividual); grpType.add(rdoCompany);
        pnlType.add(rdoIndividual); pnlType.add(rdoCompany);
        pnlOwner.add(pnlType, BorderLayout.NORTH);

        // Değişken Alanlar Paneli
        pnlOwnerFields = new JPanel(new GridLayout(0, 2, 5, 10));
        
        // Alanları Tanımla
        txtTC = new JTextField(); txtName = new JTextField(); txtSurname = new JTextField();
        txtTaxNo = new JTextField(); txtCompanyName = new JTextField(); txtTaxOffice = new JTextField(); txtContactPerson = new JTextField();
        txtPhone = new JTextField(); txtEmail = new JTextField();

        // Varsayılan Bireysel
        updateOwnerFields(true);

        // Seçim Değişince Alanları Güncelle
        rdoIndividual.addActionListener(e -> updateOwnerFields(true));
        rdoCompany.addActionListener(e -> updateOwnerFields(false));

        pnlOwner.add(pnlOwnerFields, BorderLayout.CENTER);

        // ============================================================
        // 3. ALT TARAF: RANDEVU VE İSTASYON SEÇİMİ
        // ============================================================
        JPanel pnlAppointment = new JPanel(new GridLayout(0, 4, 10, 10)); // 4 Sütunlu yapı
        pnlAppointment.setBorder(new TitledBorder(new LineBorder(new Color(46, 204, 113)), " RANDEVU DETAYLARI ", TitledBorder.CENTER, TitledBorder.TOP, AppConfig.FONT_HEADER));

        pnlAppointment.add(new JLabel("İstasyon Seçiniz:", SwingConstants.RIGHT));
        cmbStation = new JComboBox<>();
        pnlAppointment.add(cmbStation);

        pnlAppointment.add(new JLabel("Muayene Uzmanı:", SwingConstants.RIGHT));
        cmbInspector = new JComboBox<>();
        pnlAppointment.add(cmbInspector);
        
        // İstasyonları Yükle
        loadStations();
        
        // --- GÜNCELLEME: İSTASYON SEÇİLİNCE FİLTRELEME YAP ---
        cmbStation.addActionListener(e -> {
            ComboItem selectedStation = (ComboItem) cmbStation.getSelectedItem();
            if (selectedStation != null) {
                // Seçilen istasyonun ID'sini göndererek filtreli yükleme yap
                loadInspectors(selectedStation.getId());
            } else {
                // İstasyon seçili değilse listeyi temizle
                cmbInspector.removeAllItems();
            }
        });
        
        // Başlangıçta ilk istasyonun personellerini yükle (Eğer istasyon varsa)
        if (cmbStation.getItemCount() > 0) {
            cmbStation.setSelectedIndex(0);
            loadInspectors(((ComboItem) cmbStation.getSelectedItem()).getId());
        }

        // ============================================================
        // 4. LAYOUT YERLEŞİMİ
        // ============================================================
        
        // Sol Panel (Araç)
        gbc.gridx = 0; gbc.gridy = 0; 
        gbc.weightx = 0.5; 
        pnlMain.add(pnlVehicle, gbc);

        // Sağ Panel (Müşteri)
        gbc.gridx = 1; 
        pnlMain.add(pnlOwner, gbc);

        // Alt Panel (Randevu) - İki sütuna yayılacak
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2; // Genişlik 2 kolon
        pnlMain.add(pnlAppointment, gbc);

        // Kaydet Butonu
        JButton btnSave = new JButton("KAYDET VE RANDEVU OLUŞTUR");
        btnSave.setBackground(AppConfig.COLOR_SUCCESS);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSave.setPreferredSize(new Dimension(300, 50));
        btnSave.addActionListener(e -> saveFullData());

        add(new JScrollPane(pnlMain), BorderLayout.CENTER);
        JPanel pnlBtn = new JPanel(); pnlBtn.add(btnSave);
        add(pnlBtn, BorderLayout.SOUTH);
    }

   // --- DİNAMİK ALAN GÜNCELLEME ---
    private void updateOwnerFields(boolean isIndividual) {
        pnlOwnerFields.removeAll(); 
        
        if (isIndividual) {
            pnlOwnerFields.add(new JLabel("TC Kimlik:")); pnlOwnerFields.add(txtTC);
            pnlOwnerFields.add(new JLabel("Ad:")); pnlOwnerFields.add(txtName);
            pnlOwnerFields.add(new JLabel("Soyad:")); pnlOwnerFields.add(txtSurname);
        } else {
            pnlOwnerFields.add(new JLabel("Vergi No:")); pnlOwnerFields.add(txtTaxNo);
            pnlOwnerFields.add(new JLabel("Şirket Adı:")); pnlOwnerFields.add(txtCompanyName);
            pnlOwnerFields.add(new JLabel("Vergi Dairesi:")); pnlOwnerFields.add(txtTaxOffice);
            pnlOwnerFields.add(new JLabel("İlgili Kişi:")); pnlOwnerFields.add(txtContactPerson);
        }
        
        pnlOwnerFields.add(new JLabel("Telefon:")); pnlOwnerFields.add(txtPhone);
        pnlOwnerFields.add(new JLabel("E-Posta:")); pnlOwnerFields.add(txtEmail);
        
        // --- KRİTİK EKLEME BURASI ---
        // Yeni eklenen bileşenleri anında boyuyoruz:
        ThemeDecorator.getInstance().applyTheme(pnlOwnerFields); 
        
        pnlOwnerFields.revalidate();
        pnlOwnerFields.repaint();
    }

    // --- VERİTABANI YARDIMCI METODLARI ---
    
    private void loadStations() {
        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT station_id, station_name FROM inspection_station ORDER BY station_name")) {
            
            Vector<ComboItem> items = new Vector<>();
            while (rs.next()) {
                items.add(new ComboItem(rs.getInt("station_id"), rs.getString("station_name")));
            }
            cmbStation.setModel(new DefaultComboBoxModel<>(items));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- GÜNCELLENEN METOD: İstasyona Göre Personel Getir ---
    // stationId parametresi alarak filtreleme yapar
    private void loadInspectors(int stationId) {
        cmbInspector.removeAllItems(); // Önce temizle
        
        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // station_personnel tablosunu kullanarak filtreleme yapıyoruz
            String sql = "SELECT i.personnel_id, p.first_name, p.last_name, i.stamp_number " +
                         "FROM inspector i " +
                         "JOIN personnel p ON i.personnel_id = p.personnel_id " +
                         "JOIN station_personnel sp ON p.personnel_id = sp.personnel_id " + // İlişki tablosu
                         "WHERE sp.station_id = " + stationId + " " + // Filtre
                         "ORDER BY p.first_name";
                         
            ResultSet rs = stmt.executeQuery(sql);
            Vector<ComboItem> items = new Vector<>();
            while (rs.next()) {
                String fullName = rs.getString("first_name") + " " + rs.getString("last_name") + " (" + rs.getString("stamp_number") + ")";
                items.add(new ComboItem(rs.getInt("personnel_id"), fullName));
            }
            cmbInspector.setModel(new DefaultComboBoxModel<>(items));
            
        } catch (Exception e) { 
            // Tablo yoksa veya veri yoksa hata bas, ancak programı durdurma
            System.err.println("Personel listesi yüklenemedi (SQL hatası veya tablo eksik): " + e.getMessage());
        }
    }

    // --- KAYDETME İŞLEMİ ---
    private void saveFullData() {
        // 1. Validasyonlar
        ComboItem selectedModel = (ComboItem) cmbModel.getSelectedItem();
        ComboItem selectedType = (ComboItem) cmbType.getSelectedItem();
        ComboItem selectedStation = (ComboItem) cmbStation.getSelectedItem();
        ComboItem selectedInspector = (ComboItem) cmbInspector.getSelectedItem();

        if (selectedModel == null || selectedType == null) {
            JOptionPane.showMessageDialog(this, "Lütfen araç modelini ve kasa tipini seçiniz!", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedStation == null || selectedInspector == null) {
            JOptionPane.showMessageDialog(this, "Lütfen İstasyon ve Muayene Uzmanı seçiniz!\n(Uzman listesi boş geliyorsa, veritabanında bu istasyona atanmış personel yoktur.)", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false); // Transaction Başlat
            try {
                int ownerId;

                // A: MÜŞTERİ OLUŞTURMA / BULMA
                if (rdoIndividual.isSelected()) {
                    ownerId = getOrCreateOwnerId(conn, txtTC.getText(), txtName.getText(), txtSurname.getText());
                } else {
                    ownerId = getOrCreateCompanyId(conn, txtTaxNo.getText(), txtCompanyName.getText(), txtTaxOffice.getText(), txtContactPerson.getText());
                }

                // --- İLETİŞİM BİLGİLERİ ---
                saveContactInfo(conn, ownerId, "PHONE", txtPhone.getText());
                saveContactInfo(conn, ownerId, "EMAIL", txtEmail.getText());
                // --------------------------

                // B: ARAÇ OLUŞTURMA / BULMA
                int modelId = selectedModel.getId();
                int vId = getOrCreateVehicleId(conn, modelId, txtChassis.getText(), txtEngine.getText(), txtColor.getText(), txtYear.getText());

                // C: ARAÇ-SAHİP İLİŞKİSİ
                if (!checkVehicleOwnerExists(conn, vId, ownerId)) {
                    conn.createStatement().executeUpdate("INSERT INTO vehicle_owner(vehicle_id, owner_id) VALUES(" + vId + "," + ownerId + ")");
                }
                
                // D: RUHSAT
                upsertLicense(conn, vId, txtPlate.getText());

                // E: RANDEVU VE MUAYENE
                
                // 1. Appointment Ekle
                PreparedStatement psApp = conn.prepareStatement(
                    "INSERT INTO appointment(vehicle_id, station_id, appointment_date, status) VALUES(?, ?, NOW(), 'ACTIVE') RETURNING appointment_id");
                psApp.setInt(1, vId);
                psApp.setInt(2, selectedStation.getId()); 
                ResultSet rsApp = psApp.executeQuery();
                rsApp.next();
                int appointmentId = rsApp.getInt(1);

                // 2. Inspection Ekle
                PreparedStatement psInsp = conn.prepareStatement(
                "INSERT INTO inspection(appointment_id, inspector_id, start_time, result_status) VALUES(?, ?, NOW(), 'DEVAM EDİYOR')");
                psInsp.setInt(1, appointmentId);
                psInsp.setInt(2, selectedInspector.getId()); 
                psInsp.executeUpdate();

                conn.commit(); 
                JOptionPane.showMessageDialog(this, "Kayıt Başarılı! \nRandevu İstasyonu: " + selectedStation.getName());
                
            } catch (SQLException ex) { 
                conn.rollback(); 
                
                if (ex.getMessage().contains("zaten aktif bir randevu var")) {
                     int choice = JOptionPane.showConfirmDialog(this, 
                        "Bu araç için askıda kalmış (tamamlanmamış) eski bir randevu bulundu.\nTemizleyip devam edelim mi?", 
                        "Çakışma", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                    if (choice == JOptionPane.YES_OPTION) fixZombieAppointment(txtChassis.getText());
                } else if (ex.getMessage().contains("günlük kapasite dolu")) {
                    JOptionPane.showMessageDialog(this, "HATA: İstasyon kapasitesi dolu! [Trigger-22]", "Kapasite Hatası", JOptionPane.ERROR_MESSAGE);
                } else {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Veritabanı Hatası: " + ex.getMessage()); 
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- YARDIMCI METODLAR ---

    private void fixZombieAppointment(String chassis) {
        try (Connection conn = DBHelper.getConnection()) {
            String sql = "DELETE FROM appointment WHERE status = 'ACTIVE' AND vehicle_id = (SELECT vehicle_id FROM vehicle WHERE chassis_number = ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, chassis);
            int count = ps.executeUpdate();
            
            if (count > 0) JOptionPane.showMessageDialog(this, "Eski randevu temizlendi! \nLütfen 'KAYDET' butonuna tekrar basınız.", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            else JOptionPane.showMessageDialog(this, "Temizlenecek kayıt bulunamadı.", "Uyarı", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Temizleme hatası: " + e.getMessage());
        }
    }

    private void saveContactInfo(Connection conn, int ownerId, String type, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) return;
        String checkSql = "SELECT 1 FROM owner_contact WHERE owner_id = ? AND contact_type = ? AND contact_value = ?";
        try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
            psCheck.setInt(1, ownerId); psCheck.setString(2, type); psCheck.setString(3, value);
            if (psCheck.executeQuery().next()) return; 
        }
        String insertSql = "INSERT INTO owner_contact (owner_id, contact_type, contact_value, is_primary) VALUES (?, ?, ?, TRUE)";
        try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
            psInsert.setInt(1, ownerId); psInsert.setString(2, type); psInsert.setString(3, value); psInsert.executeUpdate();
        }
    }

    private int getOrCreateOwnerId(Connection conn, String tc, String name, String surname) throws SQLException {
        PreparedStatement psCheck = conn.prepareStatement("SELECT owner_id FROM individual_owner WHERE national_id = ?");
        psCheck.setString(1, tc);
        ResultSet rs = psCheck.executeQuery();
        if (rs.next()) return rs.getInt(1);

        PreparedStatement psO = conn.prepareStatement("INSERT INTO owner(owner_type) VALUES('INDIVIDUAL') RETURNING owner_id");
        ResultSet rsO = psO.executeQuery(); rsO.next(); int oId = rsO.getInt(1);
        
        PreparedStatement psI = conn.prepareStatement("INSERT INTO individual_owner(owner_id, national_id, first_name, last_name) VALUES(?,?,?,?)");
        psI.setInt(1, oId); psI.setString(2, tc); psI.setString(3, name); psI.setString(4, surname); 
        psI.executeUpdate();
        return oId;
    }

    private int getOrCreateCompanyId(Connection conn, String taxNo, String compName, String taxOffice, String contactPerson) throws SQLException {
        PreparedStatement psCheck = conn.prepareStatement("SELECT owner_id FROM company_owner WHERE tax_number = ?");
        psCheck.setString(1, taxNo);
        ResultSet rs = psCheck.executeQuery();
        if (rs.next()) return rs.getInt(1);

        PreparedStatement psO = conn.prepareStatement("INSERT INTO owner(owner_type) VALUES('COMPANY') RETURNING owner_id");
        ResultSet rsO = psO.executeQuery(); rsO.next(); int oId = rsO.getInt(1);
        
        PreparedStatement psC = conn.prepareStatement("INSERT INTO company_owner(owner_id, company_name, tax_number, tax_office, contact_person) VALUES(?,?,?,?,?)");
        psC.setInt(1, oId); psC.setString(2, compName); psC.setString(3, taxNo); psC.setString(4, taxOffice); psC.setString(5, contactPerson);
        psC.executeUpdate();
        return oId;
    }

    private int getOrCreateVehicleId(Connection conn, int modelId, String chassis, String engine, String color, String yearStr) throws SQLException {
        PreparedStatement psCheck = conn.prepareStatement("SELECT vehicle_id FROM vehicle WHERE chassis_number = ?");
        psCheck.setString(1, chassis);
        ResultSet rs = psCheck.executeQuery();
        if (rs.next()) return rs.getInt(1);

        PreparedStatement psV = conn.prepareStatement("INSERT INTO vehicle(model_id, chassis_number, engine_number, color, production_year) VALUES(?,?,?,?,?) RETURNING vehicle_id");
        psV.setInt(1, modelId); psV.setString(2, chassis); psV.setString(3, engine); psV.setString(4, color); psV.setInt(5, Integer.parseInt(yearStr));
        ResultSet rsV = psV.executeQuery(); rsV.next(); 
        return rsV.getInt(1);
    }

    private boolean checkVehicleOwnerExists(Connection conn, int vId, int oId) throws SQLException {
        ResultSet rs = conn.createStatement().executeQuery("SELECT 1 FROM vehicle_owner WHERE vehicle_id="+vId+" AND owner_id="+oId);
        return rs.next();
    }

    private void upsertLicense(Connection conn, int vId, String plate) throws SQLException {
        PreparedStatement psCheck = conn.prepareStatement("SELECT registration_id FROM license_registration WHERE vehicle_id = ?");
        psCheck.setInt(1, vId);
        if (!psCheck.executeQuery().next()) {
            PreparedStatement psL = conn.prepareStatement("INSERT INTO license_registration(vehicle_id, plate_number, license_serial_code, registration_date) VALUES(?,?,?,CURRENT_DATE)");
            psL.setInt(1, vId); psL.setString(2, plate); psL.setString(3, "SERI-" + vId); 
            psL.executeUpdate();
        }
    }
}