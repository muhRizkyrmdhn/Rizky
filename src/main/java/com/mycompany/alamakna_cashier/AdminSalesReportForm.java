package com.mycompany.alamakna_cashier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import javax.sql.DataSource;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class AdminSalesReportForm extends JFrame {

    private final Color COLOR_PRIMARY = new Color(62, 39, 35);
    private final Color COLOR_ACCENT = new Color(141, 110, 99);
    private final Color COLOR_BG = new Color(248, 245, 242);

    private JTable tblTransactions;
    private DefaultTableModel tableModel;
    private TransactionDao transactionDao;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public AdminSalesReportForm() {
        this.transactionDao = main.springContext.getBean(TransactionDao.class);
        setupUI();
        loadTransactions();
        setLocationRelativeTo(null);
    }

    private void setupUI() {
        setTitle("ALAMAKNA — Riwayat Pembelian & Verifikasi Pembayaran");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 600);
        setMinimumSize(new Dimension(920, 520));
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 14));

        // ==================== HEADER ====================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel lblTitle = new JLabel("RIWAYAT PEMBELIAN & VERIFIKASI PEMBAYARAN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Pantau transaksi self-cashier pelanggan, verifikasi pembayaran masuk, dan cetak laporan penjualan");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(215, 204, 200));

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);

        JButton btnKembali = createStyledButton("← Menu Admin", new Color(109, 76, 65));
        btnKembali.addActionListener(e -> {
            new AdminDashboardForm().setVisible(true);
            dispose();
        });

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(btnKembali, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ==================== TABEL TRANSAKSI ====================
        JPanel centerCard = new JPanel(new BorderLayout(0, 12));
        centerCard.setBackground(Color.WHITE);
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(0, 20, 20, 20),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(224, 218, 212), 1),
                        new EmptyBorder(16, 16, 16, 16)
                )
        ));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Daftar Transaksi Pelanggan");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTableTitle.setForeground(COLOR_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton btnVerifikasi = createStyledButton("✓ Verifikasi Pembayaran", new Color(46, 125, 50));
        btnVerifikasi.addActionListener(e -> ubahStatusPembayaran("Terverifikasi"));

        JButton btnTolak = createStyledButton("✕ Tolak", new Color(198, 40, 40));
        btnTolak.addActionListener(e -> ubahStatusPembayaran("Ditolak"));

        JButton btnCetak = createStyledButton("Cetak Laporan Pembelian", COLOR_PRIMARY);
        btnCetak.addActionListener(e -> cetakLaporanPembelian());

        JButton btnRefresh = createStyledButton("Refresh", COLOR_ACCENT);
        btnRefresh.addActionListener(e -> loadTransactions());

        actionPanel.add(btnVerifikasi);
        actionPanel.add(btnTolak);
        actionPanel.add(btnCetak);
        actionPanel.add(btnRefresh);

        topBar.add(lblTableTitle, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);
        centerCard.add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Kode Transaksi", "Pelanggan", "Rincian Pembelian", "Total (Rp)", "Metode", "Status Pembayaran", "Waktu"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblTransactions = new JTable(tableModel);
        tblTransactions.setRowHeight(30);
        tblTransactions.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblTransactions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tblTransactions.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(239, 235, 233));
        header.setForeground(COLOR_PRIMARY);
        header.setPreferredSize(new Dimension(0, 32));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblTransactions.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblTransactions.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblTransactions.getColumnModel().getColumn(1).setPreferredWidth(115);
        tblTransactions.getColumnModel().getColumn(2).setPreferredWidth(115);
        tblTransactions.getColumnModel().getColumn(3).setPreferredWidth(230);
        tblTransactions.getColumnModel().getColumn(4).setPreferredWidth(85);
        tblTransactions.getColumnModel().getColumn(5).setPreferredWidth(70);
        tblTransactions.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        tblTransactions.getColumnModel().getColumn(6).setPreferredWidth(130);
        tblTransactions.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        tblTransactions.getColumnModel().getColumn(7).setPreferredWidth(115);

        centerCard.add(new JScrollPane(tblTransactions), BorderLayout.CENTER);
        add(centerCard, BorderLayout.CENTER);
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);
        List<Transaction> list = transactionDao.findAll();
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{
                t.getId(),
                t.getTransactionCode(),
                t.getCustomerName(),
                t.getItemsSummary(),
                String.format("%,.0f", t.getTotalPrice()),
                t.getPaymentMethod(),
                t.getPaymentStatus(),
                t.getTransactionDate() != null ? t.getTransactionDate().format(dtf) : "-"
            });
        }
    }

    private void ubahStatusPembayaran(String statusBaru) {
        int selectedRow = tblTransactions.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris transaksi pada tabel terlebih dahulu!");
            return;
        }
        Integer id = (Integer) tableModel.getValueAt(selectedRow, 0);
        Transaction trx = transactionDao.findById(id);
        if (trx != null) {
            trx.setPaymentStatus(statusBaru);
            transactionDao.update(trx);
            loadTransactions();
            JOptionPane.showMessageDialog(this, "Status transaksi " + trx.getTransactionCode() + " diubah menjadi: " + statusBaru);
        }
    }

    private void cetakLaporanPembelian() {
        new Thread(() -> {
            try {
                DataSource dataSource = main.springContext.getBean(DataSource.class);
                try (Connection conn = dataSource.getConnection()) {
                    InputStream reportStream = getClass().getResourceAsStream("/reports/laporan_pembelian.jrxml");
                    if (reportStream == null) {
                        File fallbackFile = new File("src/main/resources/reports/laporan_pembelian.jrxml");
                        if (fallbackFile.exists()) {
                            reportStream = new FileInputStream(fallbackFile);
                        }
                    }
                    if (reportStream == null) {
                        EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(this, "File /reports/laporan_pembelian.jrxml belum dibuat!"));
                        return;
                    }
                    JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
                    JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), conn);
                    EventQueue.invokeLater(() -> JasperViewer.viewReport(jasperPrint, false));
                }
            } catch (Exception e) {
                e.printStackTrace();
                EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + e.getMessage()));
            }
        }).start();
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