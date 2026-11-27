package com.mycompany.alamakna_cashier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class CoffeeEducationForm extends JFrame {

    private final Color COLOR_PRIMARY = new Color(62, 39, 35);
    private final Color COLOR_ACCENT = new Color(141, 110, 99);
    private final Color COLOR_BG = new Color(248, 245, 242);

    public CoffeeEducationForm() {
        setupUI();
        setLocationRelativeTo(null);
    }

    private void setupUI() {
        setTitle("ALAMAKNA — Edukasi Kopi (Detail Arabika & Robusta)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setMinimumSize(new Dimension(880, 540));
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 16));

        // ==================== HEADER ====================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel lblTitle = new JLabel("EDUKASI BIJI KOPI NUSANTARA");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Mengenal Karakteristik Cupping Arabika vs. Robusta & Panduan Tingkat Gilingan (Grind Size)");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(215, 204, 200));

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navButtons.setOpaque(false);

        JButton btnKembali = createStyledButton("← Halaman Utama", new Color(109, 76, 65));
        btnKembali.addActionListener(e -> {
            new LandingFrame().setVisible(true);
            dispose();
        });

        JButton btnKeSimulasi = createStyledButton("Coba Simulasi & Kasir →", new Color(46, 125, 50));
        btnKeSimulasi.addActionListener(e -> {
            new MainFrame().setVisible(true);
            dispose();
        });

        navButtons.add(btnKembali);
        navButtons.add(btnKeSimulasi);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(navButtons, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ==================== KONTEN EDUKASI ====================
        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        contentGrid.setOpaque(false);
        contentGrid.setBorder(new EmptyBorder(0, 24, 0, 24));

        // Kartu 1: Detail Arabika
        String teksArabika =
                "Nama Ilmiah: Coffea arabica\n" +
                "Ketinggian Tanam: 1.000 – 2.000 mdpl\n" +
                "Kadar Kafein: ± 0,8% – 1,4% (Lebih rendah, nyaman di lambung)\n\n" +
                "PROFIL RASA & CUPPING:\n" +
                "• Memiliki spektrum rasa kompleks: floral, fruity (jeruk, beri), karamel, hingga cokelat.\n" +
                "• Tingkat keasaman (Acidity) cerah dan menyegarkan.\n" +
                "• Body (kekentalan) cenderung ringan hingga sedang (clean aftertaste).\n\n" +
                "CONTOH VARIETAS POPULER DI ALAMAKNA:\n" +
                "• Arabika Aceh Gayo (Earthy, herbal, dark chocolate)\n" +
                "• Arabika Toraja Sapan (Spices, nutty, balanced acidity)\n" +
                "• Arabika Kintamani Bali (Citrus, fresh fruity, sweet)\n" +
                "• Arabika Java Preanger (Brown sugar, floral, smooth)";

        contentGrid.add(createDetailCard(
                "DETAIL KOPI ARABIKA (Coffea arabica)",
                new Color(141, 110, 99),
                teksArabika
        ));

        // Kartu 2: Detail Robusta
        String teksRobusta =
                "Nama Ilmiah: Coffea canephora\n" +
                "Ketinggian Tanam: 200 – 800 mdpl\n" +
                "Kadar Kafein: ± 1,7% – 2,7% (Dua kali lebih tinggi dari Arabika)\n\n" +
                "PROFIL RASA & CUPPING:\n" +
                "• Karakter rasa tegas (bold), pahit khas cokelat hitam, kacang sangrai (nutty), dan earthy.\n" +
                "• Tingkat keasaman (Acidity) sangat rendah.\n" +
                "• Body tebal dan pekat, menghasilkan crema emas yang kaya untuk basis Espresso & Kopi Susu.\n\n" +
                "CONTOH VARIETAS POPULER DI ALAMAKNA:\n" +
                "• Robusta Temanggung Fine (Dark cocoa, roasted almond, bold)\n" +
                "• Robusta Lampung Gold (Full body, caramel, low acidity)\n" +
                "• House Blend 70:30 (Perpaduan crema tebal Robusta & aroma Arabika)";

        contentGrid.add(createDetailCard(
                "DETAIL KOPI ROBUSTA (Coffea canephora)",
                new Color(78, 52, 46),
                teksRobusta
        ));

        add(contentGrid, BorderLayout.CENTER);

        // ==================== PANDUAN GRIND SIZE (FOOTER INFO) ====================
        JPanel grindPanel = new JPanel(new BorderLayout(0, 6));
        grindPanel.setBackground(Color.WHITE);
        grindPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(0, 24, 20, 24),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(224, 218, 212), 1),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));

        JLabel lblGrindTitle = new JLabel("PANDUAN VARIAN GILINGAN (GRIND SIZE) SAAT PEMBELIAN:");
        lblGrindTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblGrindTitle.setForeground(COLOR_PRIMARY);

        JLabel lblGrindDesc = new JLabel(
                "<html><b>1. Whole Bean (Tanpa Digiling):</b> Kesegaran aroma bertahan paling lama, giling sendiri sesaat sebelum seduh. &nbsp;&nbsp;|&nbsp;&nbsp; " +
                "<b>2. Coarse (Kasar):</b> French Press & Cold Brew. &nbsp;&nbsp;|&nbsp;&nbsp; " +
                "<b>3. Medium (Sedang):</b> V60, Kalita Wave, Aeropress & Drip. &nbsp;&nbsp;|&nbsp;&nbsp; " +
                "<b>4. Fine (Halus):</b> Mesin Espresso, Moka Pot & Kopi Tubruk.</html>"
        );
        lblGrindDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGrindDesc.setForeground(new Color(70, 70, 70));

        grindPanel.add(lblGrindTitle, BorderLayout.NORTH);
        grindPanel.add(lblGrindDesc, BorderLayout.CENTER);
        add(grindPanel, BorderLayout.SOUTH);
    }

    private JPanel createDetailCard(String title, Color accentColor, String content) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 1, 1, 1, accentColor),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(accentColor);

        JTextArea txtContent = new JTextArea(content);
        txtContent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtContent.setForeground(new Color(55, 55, 55));
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setEditable(false);
        txtContent.setOpaque(false);

        JScrollPane scroll = new JScrollPane(txtContent);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}