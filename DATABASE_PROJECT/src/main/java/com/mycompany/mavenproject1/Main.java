package com.mycompany.mavenproject1;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("Table.font", AppConfig.FONT_NORMAL);
            UIManager.put("TableHeader.font", AppConfig.FONT_HEADER);
            UIManager.put("Label.font", AppConfig.FONT_HEADER);
        } catch (Exception e) {}

        // Splash ekranını aç, o da işi bitince MainDashboard'ı açacak.
        SplashFrame.getInstance();
        
    }
}