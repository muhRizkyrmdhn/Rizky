package com.mycompany.alamakna_cashier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class LandingFrame extends JFrame {

    private final Color COLOR_PRIMARY = new Color(62, 39, 35);   // Espresso Dark Brown
    private final Color COLOR_BG = new Color(248, 245, 242);     // Cream Latte
    private final Color COLOR_CARD = Color.WHITE;

    public LandingFrame() {
        setupUI();
        setLocationRelativeTo(null);
    }

    private void setupUI() {
        setTitle("ALAMAKNA — Coffee Education & Self-Cashier System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 480);
        setResizable(false);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 24));

        // ==================== HEADER HERO ====================
        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        headerPanel.setBackground(COLOR_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(28, 32, 28, 32));

        JLabel lblBrand = new JLabel("ALAMAKNA COFFEE ROASTERY & SELF-CASHIER", SwingConstants.CENTER);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblTagline = new JLabel("Eksplorasi Karakter Biji Kopi Nusantara, Simulasi Racikan Blend, dan Pemesanan Mandiri", SwingConstants.CENTER);
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTagline.setForeground(new Color(215, 204, 200));

        headerPanel.add(lblBrand, BorderLayout.NORTH);
        headerPanel.add(lblTagline, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // ==================== 3 KARTU MENU UTAMA ====================
        JPanel menuPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(10, 32, 10, 32));

        // 1. Halaman Edukasi Kopi
        JButton btnEdukasi = createNavCard(
                "EDUKASI KOPI",
                "Pelajari perbedaan karakteristik Arabika & Robusta, profil cupping, serta panduan ukuran gilingan (Grind Size)",
                new Color(109, 76, 65)
        );
        btnEdukasi.addActionListener(e -> {
            new CoffeeEducationForm().setVisible(true);
            dispose();
        });

        // 2. Halaman Simulasi & Kasir
        JButton btnSimulasiKasir = createNavCard(
                "SIMULASI & KASIR",
                "Racik custom blend Arabika-Robusta, pilih varian gilingan, dan lakukan pemesanan self-cashier",
                new Color(46, 125, 50)
        );
        btnSimulasiKasir.addActionListener(e -> {
            try {
                new MainFrame().setVisible(true);
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal membuka Simulasi & Kasir:\n" + ex.toString());
            }
        });

        // 3. Halaman Login Admin
        JButton btnLoginAdmin = createNavCard(
                "LOGIN ADMIN",
                "Portal pengelola kedai untuk manajemen stok biji kopi, verifikasi pembayaran, dan laporan",
                new Color(62, 39, 35)
        );
        btnLoginAdmin.addActionListener(e -> {
            new loginForm().setVisible(true);
            dispose();
        });

        menuPanel.add(btnEdukasi);
        menuPanel.add(btnSimulasiKasir);
        menuPanel.add(btnLoginAdmin);
        add(menuPanel, BorderLayout.CENTER);

        // ==================== FOOTER ====================
        JLabel lblFooter = new JLabel("Selamat Datang di ALAMAKNA — Silakan pilih menu di atas untuk memulai", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFooter.setForeground(new Color(120, 110, 105));
        lblFooter.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(lblFooter, BorderLayout.SOUTH);
    }

    private JButton createNavCard(String title, String desc, Color accentColor) {
        JButton card = new JButton();
        card.setLayout(new BorderLayout(0, 12));
        card.setBackground(COLOR_CARD);
        card.setFocusPainted(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(6, 1, 1, 1, accentColor),
                new EmptyBorder(24, 18, 24, 18)
        ));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(accentColor);

        JLabel lblDesc = new JLabel("<html><div style='text-align:center;'>" + desc + "</div></html>", SwingConstants.CENTER);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDesc.setForeground(new Color(95, 95, 95));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);
        return card;
    }
}