package com.mycompany.alamakna_cashier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import java.awt.EventQueue;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class MainFrame extends JFrame {

    private final Color COLOR_PRIMARY = new Color(62, 39, 35);
    private final Color COLOR_ACCENT = new Color(141, 110, 99);
    private final Color COLOR_BG = new Color(248, 245, 242);

    private ProductDao productDao;
    private TransactionDao transactionDao;

    // Komponen Tab Katalog & Kasir
    private JTable tblKatalog;
    private DefaultTableModel modelKatalog;
    private JSpinner spnQty;

    // Komponen Tab Simulasi Blend
    private JSlider sliderArabika;
    private JLabel lblRasioInfo;
    private JTextArea txtProfilCupping;
    private JComboBox<String> cmbBlendGrind;
    private JComboBox<Integer> cmbBlendBerat;

    // Komponen Keranjang & Pembayaran
    private JTable tblKeranjang;
    private DefaultTableModel modelKeranjang;
    private JLabel lblTotalBayar;
    private JTextField txtNamaPelanggan;
    private JComboBox<String> cmbMetodeBayar;

    private final List<CartItem> cartItems = new ArrayList<>();
    private List<Product> availableProducts = new ArrayList<>();

    private static class CartItem {
        Integer productId; // null jika item berasal dari Custom Blend
        String namaItem;
        String grindSize;
        int beratGram;
        int qty;
        double hargaSatuan;

        double getSubtotal() {
            return qty * hargaSatuan;
        }
    }

    public MainFrame() {
        this.productDao = main.springContext.getBean(ProductDao.class);
        this.transactionDao = main.springContext.getBean(TransactionDao.class);
        setupUI();
        loadKatalogProduk();
        updateSimulasiCupping();
        setLocationRelativeTo(null);
    }

    private void setupUI() {
        setTitle("ALAMAKNA — Simulasi Blend & Self-Cashier Pelanggan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(1020, 600));
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 12));

        // ==================== HEADER ====================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel lblTitle = new JLabel("ALAMAKNA — SIMULASI BLEND & SELF-CASHIER");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Racik rasio biji kopi pilihan Anda atau pilih langsung dari katalog roastery kami");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(215, 204, 200));

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);

        JPanel navRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navRight.setOpaque(false);

        JButton btnUtama = createStyledButton("← Halaman Utama", new Color(109, 76, 65));
        btnUtama.addActionListener(e -> {
            new LandingFrame().setVisible(true);
            dispose();
        });

        JButton btnAdmin = createStyledButton("Portal Admin", new Color(78, 52, 46));
        btnAdmin.addActionListener(e -> {
            new loginForm().setVisible(true);
            dispose();
        });

        navRight.add(btnUtama);
        navRight.add(btnAdmin);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(navRight, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ==================== BODY SPLIT (KIRI: TAB PRODUK/SIMULASI | KANAN: KERANJANG & BAYAR) ====================
        JPanel mainBody = new JPanel(new GridLayout(1, 2, 16, 0));
        mainBody.setOpaque(false);
        mainBody.setBorder(new EmptyBorder(0, 20, 20, 20));

        // PANEL KIRI: JTabbedPane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("1. Katalog Produk Kopi", createKatalogPanel());
        tabbedPane.addTab("2. Simulasi Blend & Grind Size", createSimulasiPanel());

        // PANEL KANAN: KERANJANG & PEMBAYARAN
        JPanel rightPanel = createCartAndPaymentPanel();

        mainBody.add(tabbedPane);
        mainBody.add(rightPanel);
        add(mainBody, BorderLayout.CENTER);
    }

    private JPanel createKatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblInfo = new JLabel("Pilih biji kopi tersedia untuk ditambahkan ke keranjang:");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfo.setForeground(COLOR_PRIMARY);

        JButton btnReload = createStyledButton("Refresh Stok", COLOR_ACCENT);
        btnReload.addActionListener(e -> loadKatalogProduk());

        top.add(lblInfo, BorderLayout.WEST);
        top.add(btnReload, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Biji Kopi", "Kategori", "Gilingan", "Berat", "Harga (Rp)", "Stok"};
        modelKatalog = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblKatalog = new JTable(modelKatalog);
        tblKatalog.setRowHeight(28);
        tblKatalog.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKatalog.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblKatalog.getColumnModel().getColumn(1).setPreferredWidth(145);

        panel.add(new JScrollPane(tblKatalog), BorderLayout.CENTER);

        JPanel bottomAdd = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomAdd.setOpaque(false);
        bottomAdd.add(new JLabel("Jumlah (pack):"));
        spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        spnQty.setPreferredSize(new Dimension(60, 30));
        bottomAdd.add(spnQty);

        JButton btnTambahKeranjang = createStyledButton("+ Tambah ke Keranjang", new Color(46, 125, 50));
        btnTambahKeranjang.addActionListener(e -> tambahProdukKeKeranjang());
        bottomAdd.add(btnTambahKeranjang);

        panel.add(bottomAdd, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSimulasiPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblSliderTitle = new JLabel("Atur Persentase Racikan Arabika vs. Robusta:");
        lblSliderTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        formPanel.add(lblSliderTitle, gbc);

        gbc.gridy = 1;
        sliderArabika = new JSlider(0, 100, 70);
        sliderArabika.setMajorTickSpacing(25);
        sliderArabika.setPaintTicks(true);
        sliderArabika.setPaintLabels(true);
        sliderArabika.setOpaque(false);
        sliderArabika.addChangeListener(e -> updateSimulasiCupping());
        formPanel.add(sliderArabika, gbc);

        gbc.gridy = 2;
        lblRasioInfo = new JLabel("Rasio: 70% Arabika Gayo : 30% Robusta Temanggung", SwingConstants.CENTER);
        lblRasioInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRasioInfo.setForeground(COLOR_PRIMARY);
        formPanel.add(lblRasioInfo, gbc);

        gbc.gridy = 3;
        txtProfilCupping = new JTextArea(6, 30);
        txtProfilCupping.setEditable(false);
        txtProfilCupping.setLineWrap(true);
        txtProfilCupping.setWrapStyleWord(true);
        txtProfilCupping.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtProfilCupping.setBackground(new Color(250, 248, 246));
        txtProfilCupping.setBorder(BorderFactory.createTitledBorder("Estimasi Profil Rasa (Cupping Notes)"));
        formPanel.add(txtProfilCupping, gbc);

        gbc.gridy = 4;
        JPanel optRow = new JPanel(new GridLayout(1, 2, 12, 0));
        optRow.setOpaque(false);

        JPanel pGrind = new JPanel(new BorderLayout(0, 4));
        pGrind.setOpaque(false);
        pGrind.add(new JLabel("Pilih Varian Gilingan:"), BorderLayout.NORTH);
        cmbBlendGrind = new JComboBox<>(new String[]{
            "Whole Bean (Tanpa Digiling)",
            "Coarse (Giling Kasar)",
            "Medium (Giling Sedang)",
            "Fine (Giling Halus)"
        });
        pGrind.add(cmbBlendGrind, BorderLayout.CENTER);

        JPanel pBerat = new JPanel(new BorderLayout(0, 4));
        pBerat.setOpaque(false);
        pBerat.add(new JLabel("Berat Kemasan (gram):"), BorderLayout.NORTH);
        cmbBlendBerat = new JComboBox<>(new Integer[]{250, 500, 1000});
        pBerat.add(cmbBlendBerat, BorderLayout.CENTER);

        optRow.add(pGrind);
        optRow.add(pBerat);
        formPanel.add(optRow, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        JButton btnPesanBlend = createStyledButton("+ Masukkan Custom Blend ke Keranjang", COLOR_PRIMARY);
        btnPesanBlend.setPreferredSize(new Dimension(0, 40));
        btnPesanBlend.addActionListener(e -> tambahCustomBlendKeKeranjang());
        panel.add(btnPesanBlend, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCartAndPaymentPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 218, 212), 1),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JPanel topCart = new JPanel(new BorderLayout());
        topCart.setOpaque(false);
        JLabel lblCartTitle = new JLabel("Keranjang Pembelian & Checkout");
        lblCartTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblCartTitle.setForeground(COLOR_PRIMARY);

        JButton btnHapusItem = createStyledButton("Hapus Item", new Color(198, 40, 40));
        btnHapusItem.addActionListener(e -> hapusItemKeranjang());

        topCart.add(lblCartTitle, BorderLayout.WEST);
        topCart.add(btnHapusItem, BorderLayout.EAST);
        card.add(topCart, BorderLayout.NORTH);

        String[] cartCols = {"Item Biji Kopi", "Gilingan", "Berat", "Qty", "Subtotal (Rp)"};
        modelKeranjang = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblKeranjang = new JTable(modelKeranjang);
        tblKeranjang.setRowHeight(28);
        card.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);

        // Panel Pembayaran di Bawah Keranjang
        JPanel payPanel = new JPanel(new GridBagLayout());
        payPanel.setBackground(new Color(250, 248, 246));
        payPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 215, 210), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        payPanel.add(new JLabel("Nama Pelanggan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        txtNamaPelanggan = new JTextField();
        payPanel.add(txtNamaPelanggan, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        payPanel.add(new JLabel("Metode Pembayaran:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        cmbMetodeBayar = new JComboBox<>(new String[]{
            "QRIS",
            "Transfer Bank",
            "Tunai"
        });
        payPanel.add(cmbMetodeBayar, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        lblTotalBayar = new JLabel("Total Pembayaran: Rp 0", SwingConstants.RIGHT);
        lblTotalBayar.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotalBayar.setForeground(new Color(46, 125, 50));
        lblTotalBayar.setBorder(new EmptyBorder(6, 0, 6, 0));
        payPanel.add(lblTotalBayar, gbc);

        gbc.gridy = 3;
        JButton btnBayar = createStyledButton("PROSES PEMBAYARAN & BUAT PESANAN", new Color(46, 125, 50));
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBayar.setPreferredSize(new Dimension(0, 42));
        btnBayar.addActionListener(e -> prosesPembayaran());
        payPanel.add(btnBayar, gbc);

        card.add(payPanel, BorderLayout.SOUTH);
        return card;
    }

    private void loadKatalogProduk() {
        modelKatalog.setRowCount(0);
        availableProducts.clear();
        for (Product p : productDao.findAll()) {
            if (p.isAvailable() && p.getStock() != null && p.getStock() > 0) {
                availableProducts.add(p);
                modelKatalog.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getGrindSize(),
                    p.getWeightGram() + " gr",
                    String.format("%,.0f", p.getPrice()),
                    p.getStock()
                });
            }
        }
    }

    private void updateSimulasiCupping() {
        int arabika = sliderArabika.getValue();
        int robusta = 100 - arabika;
        lblRasioInfo.setText("Rasio: " + arabika + "% Arabika : " + robusta + "% Robusta");

        String karakter;
        if (arabika >= 80) {
            karakter = "• Body: Ringan – Sedang (Clean)\n"
                     + "• Acidity (Keasaman): Tinggi & Cerah (Fruity / Citrus)\n"
                     + "• Sweetness: Manis karamel & floral dominan\n"
                     + "• Rekomendasi Seduh: Manual Brew V60, Kalita, Japanese Iced Coffee";
        } else if (arabika >= 50) {
            karakter = "• Body: Sedang – Tebal dengan crema seimbang\n"
                     + "• Acidity (Keasaman): Sedang (Balanced)\n"
                     + "• Sweetness: Dark chocolate, nutty, brown sugar\n"
                     + "• Rekomendasi Seduh: Espresso modern, Americano, Moka Pot";
        } else {
            karakter = "• Body: Sangat Tebal & Pekat (Rich Crema)\n"
                     + "• Acidity (Keasaman): Rendah (Nyaman di lambung)\n"
                     + "• Sweetness: Pahit manis cokelat hitam & kacang sangrai\n"
                     + "• Rekomendasi Seduh: Es Kopi Susu Gula Aren, Espresso klasik, Tubruk";
        }
        txtProfilCupping.setText(karakter);
    }

    private void tambahProdukKeKeranjang() {
        int row = tblKatalog.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk kopi pada tabel katalog terlebih dahulu!");
            return;
        }
        Product selected = availableProducts.get(row);
        int qty = (Integer) spnQty.getValue();
        if (qty > selected.getStock()) {
            JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa stok: " + selected.getStock());
            return;
        }

        CartItem item = new CartItem();
        item.productId = selected.getId();
        item.namaItem = selected.getName();
        item.grindSize = selected.getGrindSize();
        item.beratGram = selected.getWeightGram();
        item.qty = qty;
        item.hargaSatuan = selected.getPrice();

        cartItems.add(item);
        refreshKeranjang();
    }

    private void tambahCustomBlendKeKeranjang() {
        int arabika = sliderArabika.getValue();
        int robusta = 100 - arabika;
        int berat = (Integer) cmbBlendBerat.getSelectedItem();
        String grind = cmbBlendGrind.getSelectedItem().toString();

        // Hitung harga berdasarkan rasio & berat kemasan
        double hargaPerGram = ((arabika / 100.0) * 340.0) + ((robusta / 100.0) * 220.0);
        double hargaTotal = Math.round((hargaPerGram * berat) / 1000.0) * 1000.0;

        CartItem item = new CartItem();
        item.productId = null;
        item.namaItem = "Custom Blend (" + arabika + "% Arabika : " + robusta + "% Robusta)";
        item.grindSize = grind;
        item.beratGram = berat;
        item.qty = 1;
        item.hargaSatuan = hargaTotal;

        cartItems.add(item);
        refreshKeranjang();
        JOptionPane.showMessageDialog(this, "Custom Blend berhasil ditambahkan ke keranjang!");
    }

    private void hapusItemKeranjang() {
        int row = tblKeranjang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item di keranjang yang ingin dihapus!");
            return;
        }
        cartItems.remove(row);
        refreshKeranjang();
    }

    private void refreshKeranjang() {
        modelKeranjang.setRowCount(0);
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
            modelKeranjang.addRow(new Object[]{
                item.namaItem,
                item.grindSize,
                item.beratGram + " gr",
                item.qty,
                String.format("%,.0f", item.getSubtotal())
            });
        }
        lblTotalBayar.setText("Total Pembayaran: Rp " + String.format("%,.0f", total));
    }

    private void prosesPembayaran() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!");
            return;
        }
        String nama = txtNamaPelanggan.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nama pelanggan terlebih dahulu!");
            txtNamaPelanggan.requestFocus();
            return;
        }

        double total = 0;
        StringBuilder rincian = new StringBuilder();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            total += item.getSubtotal();
            rincian.append(item.namaItem)
                   .append(" [").append(item.grindSize).append(", ").append(item.beratGram).append("gr]")
                   .append(" x").append(item.qty);
            if (i < cartItems.size() - 1) {
                rincian.append("; ");
            }

            // Kurangi stok produk standar di database
            if (item.productId != null) {
                Product p = productDao.findById(item.productId);
                if (p != null) {
                    int sisa = Math.max(0, p.getStock() - item.qty);
                    p.setStock(sisa);
                    if (sisa == 0) {
                        p.setIsAvailable(false);
                    }
                    productDao.update(p);
                }
            }
        }

        String kodeTrx = "TRX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String metode = cmbMetodeBayar.getSelectedItem().toString();

        Transaction trx = new Transaction();
        trx.setTransactionCode(kodeTrx);
        trx.setCustomerName(nama);
        trx.setItemsSummary(rincian.toString());
        trx.setTotalPrice(total);
        trx.setPaymentMethod(metode);
        trx.setPaymentStatus("Menunggu Verifikasi");
        trx.setTransactionDate(LocalDateTime.now());

        transactionDao.save(trx);

        tampilkanPopupStruk(trx);

        cartItems.clear();
        txtNamaPelanggan.setText("");
        refreshKeranjang();
        loadKatalogProduk();

        cartItems.clear();
        txtNamaPelanggan.setText("");
        refreshKeranjang();
        loadKatalogProduk();
        
        try {
            transactionDao.save(trx);
            tampilkanPopupStruk(trx);

            cartItems.clear();
            txtNamaPelanggan.setText("");
            refreshKeranjang();
            loadKatalogProduk();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memproses transaksi:\n" + ex.getMessage(), "Error Pembayaran", JOptionPane.ERROR_MESSAGE);
        }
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
    
    private void tampilkanPopupStruk(Transaction trx) {
        JDialog dialog = new JDialog(this, "Struk & Instruksi Pembayaran ALAMAKNA", true);
        dialog.setSize(480, 640);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.WHITE);
        dialog.setLayout(new BorderLayout(0, 12));

        // ==================== HEADER STRUK ====================
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(COLOR_PRIMARY);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel lblJudul = new JLabel("STRUK PEMESANAN ALAMAKNA COFFEE", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblKode = new JLabel("Kode Transaksi: " + trx.getTransactionCode(), SwingConstants.CENTER);
        lblKode.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblKode.setForeground(new Color(215, 204, 200));

        header.add(lblJudul, BorderLayout.NORTH);
        header.add(lblKode, BorderLayout.SOUTH);
        dialog.add(header, BorderLayout.NORTH);

        // ==================== ISI STRUK, QRIS & REKENING ====================
        JPanel content = new JPanel();
        content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(8, 20, 8, 20));

        // Detail Pesanan
        JTextArea txtDetail = new JTextArea(
                "Atas Nama   : " + trx.getCustomerName() + "\n" +
                "Metode      : " + trx.getPaymentMethod() + "\n" +
                "Status      : " + trx.getPaymentStatus() + "\n" +
                "Item Dibeli : " + trx.getItemsSummary() + "\n" +
                "------------------------------------------------------\n" +
                "TOTAL BAYAR : Rp " + String.format("%,.0f", trx.getTotalPrice())
        );
        txtDetail.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);
        txtDetail.setBackground(new Color(250, 248, 246));
        txtDetail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 215, 210)),
                new EmptyBorder(10, 12, 10, 12)
        ));
        txtDetail.setAlignmentX(CENTER_ALIGNMENT);
        content.add(txtDetail);

        content.add(javax.swing.Box.createVerticalStrut(12));

        // Panel QRIS Dummy
        JPanel qrisPanel = new JPanel(new BorderLayout(0, 4));
        qrisPanel.setBackground(Color.WHITE);
        qrisPanel.setBorder(BorderFactory.createTitledBorder("Scan QRIS ALAMAKNA (Dummy)"));

        JLabel lblQrisImg = new JLabel(new ImageIcon(generateDummyQrisImage(145)), SwingConstants.CENTER);
        JLabel lblNmid = new JLabel("NMID: ID1020260088991 — ALAMAKNA ROASTERY", SwingConstants.CENTER);
        lblNmid.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNmid.setForeground(new Color(90, 90, 90));

        qrisPanel.add(lblQrisImg, BorderLayout.CENTER);
        qrisPanel.add(lblNmid, BorderLayout.SOUTH);
        qrisPanel.setAlignmentX(CENTER_ALIGNMENT);
        content.add(qrisPanel);

        content.add(javax.swing.Box.createVerticalStrut(10));

        // Panel Nomor Rekening Bank Dummy
        JTextArea txtRekening = new JTextArea(
                "TRANSFER BANK (a.n. ALAMAKNA COFFEE ROASTERY):\n" +
                "• BCA     : 8830-1928-4410\n" +
                "• BRI     : 0341-0100-9921-532\n" +
                "• Mandiri : 156-00-1829304-7\n" +
                "• BNI     : 0892-7712-33"
        );
        txtRekening.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtRekening.setEditable(false);
        txtRekening.setBackground(new Color(245, 248, 245));
        txtRekening.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 200)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        txtRekening.setAlignmentX(CENTER_ALIGNMENT);
        content.add(txtRekening);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // ==================== TOMBOL CETAK STRUK & SELESAI ====================
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(6, 0, 14, 0));

        JButton btnCetakStruk = createStyledButton("Cetak Struk", COLOR_PRIMARY);
        btnCetakStruk.setPreferredSize(new Dimension(170, 38));
        btnCetakStruk.addActionListener(e -> cetakStrukJasper(trx.getTransactionCode(), dialog));

        JButton btnSelesai = createStyledButton("Selesai", new Color(46, 125, 50));
        btnSelesai.setPreferredSize(new Dimension(170, 38));
        btnSelesai.addActionListener(e -> dialog.dispose());

        footer.add(btnCetakStruk);
        footer.add(btnSelesai);

        dialog.add(footer, BorderLayout.SOUTH);

        // Pastikan scroll bar mulai dari bagian paling atas struk
        EventQueue.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));

        dialog.setVisible(true);
    }

    private BufferedImage generateDummyQrisImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, size, size);

        g.setColor(Color.BLACK);
        g.drawRect(2, 2, size - 5, size - 5);

        // Pola kotak matriks QR dummy deterministik
        int cell = 6;
        int margin = 12;
        for (int y = margin; y < size - margin; y += cell) {
            for (int x = margin; x < size - margin; x += cell) {
                boolean isCornerFinder =
                        (x < margin + 24 && y < margin + 24) ||
                        (x > size - margin - 28 && y < margin + 24) ||
                        (x < margin + 24 && y > size - margin - 28);
                if (isCornerFinder || ((x * 7 + y * 13) % 5 == 0) || ((x + y) % 11 == 0)) {
                    g.fillRect(x, y, cell - 1, cell - 1);
                }
            }
        }

        // Badge label "QRIS" di tengah
        int badgeW = 42, badgeH = 18;
        int bx = (size - badgeW) / 2;
        int by = (size - badgeH) / 2;
        g.setColor(Color.WHITE);
        g.fillRect(bx, by, badgeW, badgeH);
        g.setColor(new Color(198, 40, 40));
        g.drawRect(bx, by, badgeW, badgeH);
        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.drawString("QRIS", bx + 8, by + 13);

        g.dispose();
        return img;
    }
    
    private void cetakStrukJasper(String kodeTransaksi, JDialog parentDialog) {
        new Thread(() -> {
            try {
                DataSource dataSource = main.springContext.getBean(DataSource.class);
                try (Connection conn = dataSource.getConnection()) {
                    InputStream reportStream = getClass().getResourceAsStream("/reports/struk_pembelian.jrxml");
                    if (reportStream == null) {
                        File fallbackFile = new File("src/main/resources/reports/struk_pembelian.jrxml");
                        if (fallbackFile.exists()) {
                            reportStream = new FileInputStream(fallbackFile);
                        }
                    }
                    if (reportStream == null) {
                        EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(parentDialog, "File /reports/struk_pembelian.jrxml tidak ditemukan!"));
                        return;
                    }

                    Map<String, Object> params = new HashMap<>();
                    params.put("KODE_TRANSAKSI", kodeTransaksi);

                    JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
                    JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, conn);

                    EventQueue.invokeLater(() -> {
                        parentDialog.dispose(); // Tutup dialog popup agar JasperViewer tampil di depan
                        JasperViewer.viewReport(jasperPrint, false);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(parentDialog, "Gagal mencetak struk: " + e.getMessage()));
            }
        }).start();
    }
}