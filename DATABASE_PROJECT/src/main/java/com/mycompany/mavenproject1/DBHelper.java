package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.sql.*;
import java.util.Vector;

public class DBHelper {

// Seçilen Markaya Göre Modelleri Getir (model tablosundan)
public static DefaultComboBoxModel<ComboItem> getModelsByBrandId(int brandId) {
    DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
    
    // SQL Düzeltildi: 'name' değil 'model_name'
    String sql = "SELECT model_id, model_name FROM model WHERE brand_id = ? ORDER BY model_name";
    
    try (Connection conn = getConnection(); 
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, brandId);
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                // Sütun isimleri senin şemana göre ayarlandı
                model.addElement(new ComboItem(rs.getInt("model_id"), rs.getString("model_name")));
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return model;
}
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(AppConfig.DB_URL, AppConfig.USER, AppConfig.PASS);
    }

    public static void fillTable(JTable table, String sql) {
        try (Connection c = getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            ResultSetMetaData m = r.getMetaData();
            Vector<String> col = new Vector<>();
            for (int i = 1; i <= m.getColumnCount(); i++) col.add(m.getColumnLabel(i));
            
            Vector<Vector<Object>> d = new Vector<>();
            while (r.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= m.getColumnCount(); i++) row.add(r.getObject(i));
                d.add(row);
            }
            
            table.setModel(new DefaultTableModel(d, col) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            });
            styleTable(table); // Tablo dolunca stil ver
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Veri çekme hatası: " + e.getMessage());
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
        if (table.getTableHeader() != null) {
            table.getTableHeader().setFont(AppConfig.FONT_HEADER);
            ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);
        }
    }

      public static DefaultComboBoxModel<ComboItem> getBrandsModel() {
        DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
        String sql = "SELECT brand_id, brand_name FROM brand ORDER BY brand_name";
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                model.addElement(new ComboItem(rs.getInt("brand_id"), rs.getString("brand_name")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    public static DefaultComboBoxModel<ComboItem> getVehicleTypesModel() {
        DefaultComboBoxModel<ComboItem> model = new DefaultComboBoxModel<>();
        String sql = "SELECT vehicle_type_id, type_name FROM vehicle_type ORDER BY type_name";
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                model.addElement(new ComboItem(rs.getInt("vehicle_type_id"), rs.getString("type_name")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }
}