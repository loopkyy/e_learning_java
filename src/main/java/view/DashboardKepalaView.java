package view;

import dao.AbsensiDAO;
import dao.SesiAbsensiDAO;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class DashboardKepalaView extends javax.swing.JFrame {

    // ====== Field halaman Absensi Guru ======
    private javax.swing.JPanel pageAbsensiGuru;
    private javax.swing.JScrollPane scrollAbsensiGuru;
    private javax.swing.JTable tableAbsensiGuru;
    private javax.swing.JButton btnFilterAbsenGuru, btnRekapAbsenGuru, btnBukaSesiGuru;
    private javax.swing.JTextField txtFilterTanggalGuru, txtJamMulaiSesi, txtJamSelesaiSesi;
    private javax.swing.JToggleButton btnAbsensiGuru;

    // ====== Field StatCard & Grafik (Java 2D) ======
    private StatCard cardSiswa;
    private StatCard cardGuru;
    private StatCard cardNilai;
    private GrafikStatistik2D grafikUtama;

    private int statPaketB = 0, statPaketC = 0;
    private int statGuruHadir = 0, statTotalGuru = 0;
    private double statRataNilai = 0;

    public DashboardKepalaView() {
        initComponents();
        this.setLocationRelativeTo(null);
        resetSesiJikaGantiHari();
        tambahHalamanAbsensiGuru();
        setupSidebar();

        lblIconKepala.setIcon(gantiWarnaIkon("headmaster.png", Color.WHITE));

        btnKeluar.putClientProperty("JButton.buttonType", "borderless");
        btnKeluar.setForeground(Color.decode("#DC2626"));
        btnKeluar.putClientProperty("JComponent.outline", "error");
        btnKeluar.putClientProperty("JButton.hoverBackground", Color.decode("#FEF2F2"));

        lblSiswa.setBorder(new javax.swing.border.LineBorder(Color.decode("#60A5FA"), 1, true));

        setupStatCards();

        new controller.KepalaPKBMController(this);
        new controller.JadwalKepalaController(this);

        btnProfil = new javax.swing.JButton();
        btnProfil.setText("👤 Profil Saya");
        btnProfil.putClientProperty("JButton.buttonType", "borderless");
        btnProfil.setForeground(new Color(30, 64, 175));
        btnProfil.addActionListener(e -> {
            ProfilView profil = new ProfilView(this, true);
            profil.setVisible(true);
        });

        javax.swing.JPanel panelRight = new javax.swing.JPanel();
        panelRight.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        panelRight.setOpaque(false);
        panelRight.add(btnProfil);
        panelRight.add(btnKeluar);

        panelHeader.remove(btnKeluar);
        panelHeader.setLayout(new BorderLayout());
        panelHeader.add(lblJudulHeader, BorderLayout.WEST);
        panelHeader.add(panelRight, BorderLayout.EAST);
        panelHeader.add(jSeparator1, BorderLayout.SOUTH);

        panelHeader.revalidate();
        panelHeader.repaint();

        // isi tabel absensi awal
        refreshTabelAbsensiGuru();
    }

    // =====================================================================
    // HALAMAN ABSENSI GURU
    // =====================================================================
    private void tambahHalamanAbsensiGuru() {
        pageAbsensiGuru = new javax.swing.JPanel();
        pageAbsensiGuru.setLayout(new BorderLayout());
        pageAbsensiGuru.setBackground(Color.WHITE);

        javax.swing.JPanel panelBukaSesi = new javax.swing.JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        panelBukaSesi.setBackground(Color.WHITE);
        panelBukaSesi.setBorder(javax.swing.BorderFactory.createTitledBorder("📌 Buka Sesi Absensi Guru"));

        panelBukaSesi.add(new javax.swing.JLabel("Jam Mulai:"));
        txtJamMulaiSesi = new javax.swing.JTextField(8);
        txtJamMulaiSesi.putClientProperty("JTextField.placeholderText", "08:00");
        panelBukaSesi.add(txtJamMulaiSesi);

        panelBukaSesi.add(new javax.swing.JLabel("Jam Selesai:"));
        txtJamSelesaiSesi = new javax.swing.JTextField(8);
        txtJamSelesaiSesi.putClientProperty("JTextField.placeholderText", "08:30");
        panelBukaSesi.add(txtJamSelesaiSesi);

        btnBukaSesiGuru = new javax.swing.JButton("🔓 Buka Sesi Absen Guru");
        btnBukaSesiGuru.setBackground(new Color(37, 99, 235));
        btnBukaSesiGuru.setForeground(Color.WHITE);
        btnBukaSesiGuru.setPreferredSize(new Dimension(200, 35));
        btnBukaSesiGuru.addActionListener(e -> bukaSesiAbsenGuru());
        panelBukaSesi.add(btnBukaSesiGuru);

        javax.swing.JPanel panelFilterGuru = new javax.swing.JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        panelFilterGuru.setBackground(Color.WHITE);

        javax.swing.JLabel lblFilter = new javax.swing.JLabel("Filter Tanggal:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelFilterGuru.add(lblFilter);

        txtFilterTanggalGuru = new javax.swing.JTextField(15);
        txtFilterTanggalGuru.putClientProperty("JTextField.placeholderText", "DD-MM-YYYY");
        panelFilterGuru.add(txtFilterTanggalGuru);

        btnFilterAbsenGuru = new javax.swing.JButton("Filter");
        btnFilterAbsenGuru.setBackground(new Color(37, 99, 235));
        btnFilterAbsenGuru.setForeground(Color.WHITE);
        btnFilterAbsenGuru.addActionListener(e -> filterTabelAbsensiGuru());
        panelFilterGuru.add(btnFilterAbsenGuru);

        btnRekapAbsenGuru = new javax.swing.JButton("📊 Rekap Absensi Guru");
        btnRekapAbsenGuru.setBackground(new Color(16, 185, 129));
        btnRekapAbsenGuru.setForeground(Color.WHITE);
        btnRekapAbsenGuru.addActionListener(e -> rekapAbsensiGuru());
        panelFilterGuru.add(btnRekapAbsenGuru);

        scrollAbsensiGuru = new javax.swing.JScrollPane();
        tableAbsensiGuru = new javax.swing.JTable();
        tableAbsensiGuru.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Nama Guru", "Mapel", "Tanggal", "Status", "Jam Masuk", "Keterangan"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tableAbsensiGuru.setRowHeight(35);
        scrollAbsensiGuru.setViewportView(tableAbsensiGuru);

        javax.swing.JPanel panelNorth = new javax.swing.JPanel(new BorderLayout());
        panelNorth.setBackground(Color.WHITE);
        panelNorth.add(panelBukaSesi, BorderLayout.NORTH);
        panelNorth.add(panelFilterGuru, BorderLayout.CENTER);

        pageAbsensiGuru.add(panelNorth, BorderLayout.NORTH);
        pageAbsensiGuru.add(scrollAbsensiGuru, BorderLayout.CENTER);

        panelKonten.add(pageAbsensiGuru, "card_absen_guru");
    }

    private void bukaSesiAbsenGuru() {
        String jamMulai = txtJamMulaiSesi.getText().trim();
        String jamSelesai = txtJamSelesaiSesi.getText().trim();

        if (jamMulai.isEmpty() || jamSelesai.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi jam mulai dan jam selesai!");
            return;
        }

        try {
            LocalTime mulai = LocalTime.parse(jamMulai);
            LocalTime selesai = LocalTime.parse(jamSelesai);
            if (!selesai.isAfter(mulai)) {
                JOptionPane.showMessageDialog(this, "Jam selesai harus lebih akhir dari jam mulai!");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Format jam salah! Gunakan HH:MM (contoh: 08:00)");
            return;
        }

        String tanggalHariIni = new SimpleDateFormat("dd-MM-yyyy").format(new Date());

        if (SesiAbsensiDAO.isGuruAktif()) {
            Object[] sesi = SesiAbsensiDAO.getGuru();
            JOptionPane.showMessageDialog(this,
                    "❌ GAGAL MEMBUKA SESI!\n\n"
                    + "Sesi absen guru sudah aktif.\n"
                    + "Jam sesi: " + sesi[1] + " - " + sesi[2],
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SesiAbsensiDAO.setGuruAktif(jamMulai, jamSelesai, true, tanggalHariIni);

        JOptionPane.showMessageDialog(this,
                "✅ SESI ABSEN GURU DIBUKA!\n\n"
                + "📅 Tanggal: " + tanggalHariIni + "\n"
                + "⏰ Jam Mulai: " + jamMulai + "\n"
                + "⏰ Jam Selesai: " + jamSelesai + "\n\n"
                + "📌 ATURAN:\n"
                + "• 0-20 menit: HADIR, IZIN, SAKIT\n"
                + "• 20-30 menit: IZIN, SAKIT, TIDAK HADIR\n"
                + "• Lewat 30 menit: Otomatis TIDAK HADIR");

        refreshTabelAbsensiGuru();
    }

    private void resetSesiJikaGantiHari() {
        String hariIni = new SimpleDateFormat("dd-MM-yyyy").format(new Date());
        Object[] sesiGuru = SesiAbsensiDAO.getGuru();
        String tanggalSesi = (String) sesiGuru[4];

        if (tanggalSesi == null || !tanggalSesi.equals(hariIni)) {
            SesiAbsensiDAO.setGuruAktif("", "", false, "");
            System.out.println("🔄 Sesi absen guru direset untuk hari baru: " + hariIni);
        }
    }

    private void refreshTabelAbsensiGuru() {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tableAbsensiGuru.getModel();
        model.setRowCount(0);
        String tglDB = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<model.AbsensiGuruModel> semuaGuru = AbsensiDAO.getAbsensiGuruByTanggal(tglDB);
        for (model.AbsensiGuruModel absen : semuaGuru) {
            model.addRow(new Object[]{
                absen.getGuru() != null ? absen.getGuru() : "-",
                absen.getMapel() != null ? absen.getMapel() : "-",
                absen.getTanggal() != null ? absen.getTanggal() : tglDB,
                absen.getStatus() != null ? absen.getStatus() : "-",
                absen.getJamAbsen() != null ? absen.getJamAbsen() : "-",
                absen.getKeterangan() != null ? absen.getKeterangan() : "-"
            });
        }
    }

    private void filterTabelAbsensiGuru() {
        String filterTanggal = txtFilterTanggalGuru.getText().trim();
        String tglDB;
        if (filterTanggal.isEmpty()) {
            tglDB = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        } else {
            try {
                tglDB = new SimpleDateFormat("yyyy-MM-dd")
                        .format(new SimpleDateFormat("dd-MM-yyyy").parse(filterTanggal));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Format tanggal salah! Gunakan dd-MM-yyyy");
                return;
            }
        }

        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tableAbsensiGuru.getModel();
        model.setRowCount(0);

        for (model.AbsensiGuruModel absen : AbsensiDAO.getAbsensiGuruByTanggal(tglDB)) {
            model.addRow(new Object[]{
                absen.getGuru() != null ? absen.getGuru() : "-",
                absen.getMapel() != null ? absen.getMapel() : "-",
                absen.getTanggal() != null ? absen.getTanggal() : tglDB,
                absen.getStatus() != null ? absen.getStatus() : "-",
                absen.getJamAbsen() != null ? absen.getJamAbsen() : "-",
                absen.getKeterangan() != null ? absen.getKeterangan() : "-"
            });
        }

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data absen pada tanggal " + filterTanggal);
        }
    }

    private void rekapAbsensiGuru() {
        String tglDB = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        int[] r = AbsensiDAO.rekapGuru(tglDB);
        int hadir = r[0], izin = r[1], sakit = r[2], alpha = r[3], belum = r[4];
        int total = hadir + izin + sakit + alpha + belum;
        double persenKehadiran = total > 0 ? ((double) hadir / total) * 100 : 0;

        String rekap = String.format(
                "📊 REKAP ABSENSI GURU\n\n"
                + "✅ Hadir  : %d\n"
                + "📝 Izin   : %d\n"
                + "🤒 Sakit  : %d\n"
                + "❌ Alpha  : %d\n"
                + "⏳ Belum  : %d\n"
                + "────────────────\n"
                + "📈 Total  : %d\n\n"
                + "📊 Persentase Kehadiran: %.1f%%",
                hadir, izin, sakit, alpha, belum, total, persenKehadiran
        );

        JOptionPane.showMessageDialog(this, rekap, "Rekap Absensi Guru", JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================================
    // SIDEBAR & STATISTIK JAVA 2D (3 STATCARD + 1 GRAFIK BATANG 2D)
    // =====================================================================
    private void setupSidebar() {
        javax.swing.JToggleButton[] btnSidebar = {btnDashboard, btnManajemen, btnRekap, btnAbsenGuru, btnJadwal};
        javax.swing.ButtonGroup group = new javax.swing.ButtonGroup();
        for (javax.swing.JToggleButton btn : btnSidebar) {
            group.add(btn);
            btn.setBorderPainted(false);
            btn.putClientProperty("FlatLaf.style",
                    "background: rgba(0,0,0,0); foreground: #FFFFFF; selectedBackground: #2563EB; margin: 0,15,0,0;");
            btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        }
        btnDashboard.setSelected(true);
    }

    private void setupStatCards() {
        pageDashboard.removeAll();
        pageDashboard.setLayout(new BorderLayout(0, 20));

        // Bagian Atas: 3 Kartu Statistik Java 2D
        javax.swing.JPanel panelTopCards = new javax.swing.JPanel(new GridLayout(1, 3, 20, 0));
        panelTopCards.setOpaque(false);
        panelTopCards.setPreferredSize(new Dimension(1000, 185));

        cardSiswa = new StatCard("Total Siswa Aktif", StatCard.Tipe.SISWA, new Color(37, 99, 235));
        panelTopCards.add(cardSiswa);

        cardGuru = new StatCard("Guru Mengajar Hari Ini", StatCard.Tipe.GURU, new Color(234, 88, 12));
        panelTopCards.add(cardGuru);

        cardNilai = new StatCard("Nilai Rata-Rata PKBM", StatCard.Tipe.NILAI, new Color(16, 185, 129));
        panelTopCards.add(cardNilai);

        // Bagian Bawah: Grafik Batang Java 2D
        grafikUtama = new GrafikStatistik2D();

        pageDashboard.add(panelTopCards, BorderLayout.NORTH);
        pageDashboard.add(grafikUtama, BorderLayout.CENTER);

        pageDashboard.revalidate();
        pageDashboard.repaint();
    }

    // =====================================================================
    // SETTER STATISTIK (dipanggil KepalaPKBMController.refreshDashboard)
    // =====================================================================
    public void setStatSiswa(int paketB, int paketC) {
        this.statPaketB = paketB;
        this.statPaketC = paketC;
        int total = paketB + paketC;
        double progress = total > 0 ? (double) paketB / total : 0;

        if (cardSiswa != null) {
            cardSiswa.setData(
                    String.valueOf(total),
                    "Paket B: " + paketB + "  •  Paket C: " + paketC,
                    progress);
        }
        updateGrafik2D();
    }

    public void setStatGuru(int hadir, int totalGuru) {
        this.statGuruHadir = hadir;
        this.statTotalGuru = totalGuru;
        double progress = totalGuru > 0 ? (double) hadir / totalGuru : 0;

        if (cardGuru != null) {
            cardGuru.setData(
                    hadir + " / " + totalGuru,
                    "Hadir hari ini",
                    progress);
        }
        updateGrafik2D();
    }

    public void setStatNilai(double rataRata) {
        this.statRataNilai = rataRata;
        if (cardNilai != null) {
            cardNilai.setData(
                    String.format("%.2f", rataRata),
                    "Rata-rata seluruh siswa",
                    rataRata / 100.0);
        }
        updateGrafik2D();
    }

    private void updateGrafik2D() {
        if (grafikUtama != null) {
            grafikUtama.setStatistikData(statPaketB, statPaketC, statGuruHadir, statTotalGuru, statRataNilai);
        }
    }

    // =====================================================================
    // INNER CLASS GRAFIK STATISTIK MURNI JAVA 2D
    // =====================================================================
    private static class GrafikStatistik2D extends JPanel {

        private int siswaPaketB = 0;
        private int siswaPaketC = 0;
        private int guruHadir = 0;
        private int totalGuru = 0;
        private double rataNilai = 0;

        private double animFactor = 0.0;
        private Timer timer;

        public GrafikStatistik2D() {
            setOpaque(false);
            setPreferredSize(new Dimension(1000, 270));
        }

        public void setStatistikData(int paketB, int paketC, int hadir, int totGuru, double nilai) {
            this.siswaPaketB = paketB;
            this.siswaPaketC = paketC;
            this.guruHadir = hadir;
            this.totalGuru = totGuru;
            this.rataNilai = nilai;
            mulaiAnimasi();
        }

        private void mulaiAnimasi() {
            animFactor = 0.0;
            if (timer != null && timer.isRunning()) timer.stop();
            timer = new Timer(16, e -> {
                animFactor += 0.06;
                if (animFactor >= 1.0) {
                    animFactor = 1.0;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 22;

            // 1. Background Kartu Putih Modern + Border Tipis
            RoundRectangle2D bg = new RoundRectangle2D.Float(2, 2, w - 4, h - 4, arc, arc);
            g2.setColor(Color.WHITE);
            g2.fill(bg);
            g2.setColor(new Color(226, 232, 240));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(bg);

            // 2. Header Grafik
            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Visualisasi Ringkasan Akademik & Kehadiran PKBM", 28, 36);

            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString("Perbandingan populasi siswa, tingkat kehadiran guru hari ini, dan indeks nilai rata-rata", 28, 56);

            // 3. Area Grafik Batang (Bar Chart 2D)
            int chartX = 40;
            int chartY = 85;
            int chartW = w - 80;
            int chartH = h - 135;

            // Garis Grid Horizontal (0%, 25%, 50%, 75%, 100%)
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                int gy = chartY + (chartH * i / 4);
                g2.setColor(new Color(241, 245, 249));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(chartX + 35, gy, chartX + chartW, gy);

                g2.setColor(new Color(148, 163, 184));
                String labelGrid = (100 - i * 25) + "%";
                g2.drawString(labelGrid, chartX, gy + 4);
            }

            int totalSiswa = siswaPaketB + siswaPaketC;
            double pctPaketB = totalSiswa > 0 ? (double) siswaPaketB / totalSiswa : 0;
            double pctPaketC = totalSiswa > 0 ? (double) siswaPaketC / totalSiswa : 0;
            double pctGuru   = totalGuru > 0 ? (double) guruHadir / totalGuru : 0;
            double pctNilai  = Math.min(1.0, rataNilai / 100.0);

            String[] labels = {
                "Siswa Paket B (" + siswaPaketB + ")",
                "Siswa Paket C (" + siswaPaketC + ")",
                "Guru Hadir (" + guruHadir + "/" + totalGuru + ")",
                "Indeks Nilai (" + String.format("%.1f", rataNilai) + ")"
            };
            double[] values = { pctPaketB, pctPaketC, pctGuru, pctNilai };
            Color[] colorsTop = {
                new Color(59, 130, 246),
                new Color(139, 92, 246),
                new Color(249, 115, 22),
                new Color(16, 185, 129)
            };
            Color[] colorsBottom = {
                new Color(29, 78, 216),
                new Color(109, 40, 217),
                new Color(194, 65, 12),
                new Color(5, 150, 105)
            };

            int areaBarsX = chartX + 55;
            int areaBarsW = chartW - 65;
            int colW = areaBarsW / labels.length;
            int barW = Math.min(72, colW - 40);

            for (int i = 0; i < labels.length; i++) {
                double val = values[i] * animFactor;
                int barH = (int) (chartH * val);
                int bx = areaBarsX + (i * colW) + (colW - barW) / 2;
                int by = chartY + chartH - barH;

                // Track batang abu-abu muda di belakang
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(bx, chartY, barW, chartH, 14, 14);

                // Batang utama dengan GradientPaint
                if (barH > 0) {
                    GradientPaint gp = new GradientPaint(bx, by, colorsTop[i], bx, chartY + chartH, colorsBottom[i]);
                    g2.setPaint(gp);
                    g2.fillRoundRect(bx, by, barW, barH, 14, 14);
                }

                // Nilai persen di atas batang
                g2.setColor(new Color(15, 23, 42));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String teksPersen = String.format("%.0f%%", values[i] * 100);
                FontMetrics fmP = g2.getFontMetrics();
                g2.drawString(teksPersen, bx + (barW - fmP.stringWidth(teksPersen)) / 2, Math.max(chartY - 6, by - 8));

                // Label kategori di bawah sumbu X
                g2.setColor(new Color(71, 85, 105));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fmL = g2.getFontMetrics();
                g2.drawString(labels[i], bx + (barW - fmL.stringWidth(labels[i])) / 2, chartY + chartH + 22);
            }

            g2.dispose();
        }
    }

    // =====================================================================
    // UTIL IKON
    // =====================================================================
    private javax.swing.ImageIcon gantiWarnaIkon(String namaFile, Color warnaBaru) {
        try {
            String folderUtama = "src/main/java/elearning/resources/images/";
            java.io.File fileGambar = new java.io.File(folderUtama + namaFile);

            if (!fileGambar.exists()) {
                System.out.println("WARNING: Icon gak ketemu di: " + fileGambar.getAbsolutePath());
                return null;
            }

            java.awt.image.BufferedImage imgAsli = javax.imageio.ImageIO.read(fileGambar);
            java.awt.image.BufferedImage res = new java.awt.image.BufferedImage(
                    imgAsli.getWidth(), imgAsli.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = res.createGraphics();
            g.drawImage(imgAsli, 0, 0, null);
            g.setComposite(java.awt.AlphaComposite.SrcAtop);
            g.setColor(warnaBaru);
            g.fillRect(0, 0, imgAsli.getWidth(), imgAsli.getHeight());
            g.dispose();
            return new javax.swing.ImageIcon(res);
        } catch (Exception e) {
            System.out.println("Error baca gambar: " + e.getMessage());
            return null;
        }
    }

    // =====================================================================
    // GETTER (dipakai controller lain)
    // =====================================================================
    public javax.swing.JTable getTableSiswa() { return tableSiswa; }
    public javax.swing.JTable getTableGuru() { return tableGuru; }
    public javax.swing.JButton getBtnTambahUser() { return btnTambahUser; }
    public javax.swing.JTabbedPane getJTabbedPaneUser() { return jTabbedPaneUser; }
    public javax.swing.JTextField getTxtCari() { return txtCari; }
    public javax.swing.JButton getBtnHapus() { return btnHapus; }
    public javax.swing.JComboBox<String> getCbxFilter() { return cbxFilter; }
    public javax.swing.JComboBox<String> getCbxPilihPaket() { return cbxPilihPaket; }
    public javax.swing.JComboBox<String> getCbxPilihMapel() { return cbxPilihMapel; }
    public javax.swing.JButton getBtnTampilkanRekap() { return btnTampilkanRekap; }
    public javax.swing.JTable getTableRekapGlobal() { return tableRekapGlobal; }
    public javax.swing.JButton getBtnEdit() { return btnEdit; }
    public javax.swing.JPanel getPanelKonten() { return panelKonten; }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelSidebar = new javax.swing.JPanel();
        lblIconKepala = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblSiswa = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        btnDashboard = new javax.swing.JToggleButton();
        btnManajemen = new javax.swing.JToggleButton();
        btnRekap = new javax.swing.JToggleButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        btnAbsenGuru = new javax.swing.JToggleButton();
        btnJadwal = new javax.swing.JToggleButton();
        PanelUtama = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        lblJudulHeader = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        panelKonten = new javax.swing.JPanel();
        pageDashboard = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblIconSiswa = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        lblIconTutor = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        lblIconNilai = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        pageManajemen = new javax.swing.JPanel();
        panelFilter = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        cbxFilter = new javax.swing.JComboBox<>();
        jTabbedPaneUser = new javax.swing.JTabbedPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableSiswa = new javax.swing.JTable();
        jScrollPane6 = new javax.swing.JScrollPane();
        tableGuru = new javax.swing.JTable();
        panelFooter = new javax.swing.JPanel();
        btnTambahUser = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        pageRekapNilai = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cbxPilihPaket = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        cbxPilihMapel = new javax.swing.JComboBox<>();
        btnTampilkanRekap = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableRekapGlobal = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1280, 720));

        panelSidebar.setBackground(new java.awt.Color(30, 58, 138));
        panelSidebar.setPreferredSize(new java.awt.Dimension(155, 720));

        lblIconKepala.setMaximumSize(new java.awt.Dimension(30, 30));
        lblIconKepala.setMinimumSize(new java.awt.Dimension(30, 30));
        lblIconKepala.setPreferredSize(new java.awt.Dimension(30, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("PKBM ALIMMUTAMAD");

        lblSiswa.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblSiswa.setForeground(new java.awt.Color(255, 255, 255));
        lblSiswa.setText("Kepala Pkbm");

        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDashboardActionPerformed(evt);
            }
        });

        btnManajemen.setText("Manajemen User");
        btnManajemen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManajemenActionPerformed(evt);
            }
        });

        btnRekap.setText("Rekap Nilai Global");
        btnRekap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRekapActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 8)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(153, 153, 153));
        jLabel2.setText("E-Learning System v1.0");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(153, 153, 153));
        jLabel4.setText("© 2026 PKBM Alimmutamad");

        btnAbsenGuru.setText("Absen Guru");
        btnAbsenGuru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbsenGuruActionPerformed(evt);
            }
        });

        btnJadwal.setText("Penjadwalan");
        btnJadwal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnJadwalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelSidebarLayout = new javax.swing.GroupLayout(panelSidebar);
        panelSidebar.setLayout(panelSidebarLayout);
        panelSidebarLayout.setHorizontalGroup(
            panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addGroup(panelSidebarLayout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jLabel2)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator2)
                    .addComponent(btnDashboard, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnManajemen, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRekap, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelSidebarLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblIconKepala, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(lblSiswa))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jSeparator4)
                    .addComponent(btnAbsenGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelSidebarLayout.setVerticalGroup(
            panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panelSidebarLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblSiswa))
                    .addComponent(lblIconKepala, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDashboard)
                .addGap(18, 18, 18)
                .addComponent(btnManajemen)
                .addGap(18, 18, 18)
                .addComponent(btnJadwal)
                .addGap(18, 18, 18)
                .addComponent(btnAbsenGuru)
                .addGap(18, 18, 18)
                .addComponent(btnRekap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 356, Short.MAX_VALUE)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addGap(41, 41, 41))
        );

        getContentPane().add(panelSidebar, java.awt.BorderLayout.LINE_START);

        PanelUtama.setLayout(new java.awt.BorderLayout());

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));
        panelHeader.setPreferredSize(new java.awt.Dimension(1180, 70));

        lblJudulHeader.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblJudulHeader.setText("Dashboard Utama");

        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKeluarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addComponent(jSeparator1))
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudulHeader)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 826, Short.MAX_VALUE)
                .addComponent(btnKeluar)
                .addGap(18, 18, 18))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudulHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnKeluar))
                .addGap(19, 19, 19)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        PanelUtama.add(panelHeader, java.awt.BorderLayout.PAGE_START);

        panelKonten.setLayout(new java.awt.CardLayout());

        pageDashboard.setBackground(new java.awt.Color(248, 250, 252));
        pageDashboard.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 30, 20));
        pageDashboard.setMaximumSize(new java.awt.Dimension(1030, 520));
        pageDashboard.setMinimumSize(new java.awt.Dimension(1030, 520));
        pageDashboard.setPreferredSize(new java.awt.Dimension(1030, 520));
        pageDashboard.setLayout(new java.awt.GridLayout(2, 2, 20, 20));

        jPanel2.setBackground(new java.awt.Color(243, 243, 243));
        jPanel2.setMaximumSize(new java.awt.Dimension(500, 250));
        jPanel2.setMinimumSize(new java.awt.Dimension(500, 250));
        jPanel2.setPreferredSize(new java.awt.Dimension(500, 250));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel5.setText("Total Siswa Aktif");

        lblIconSiswa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconSiswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lblIconSiswa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(lblIconSiswa))
                .addGap(92, 92, 92)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(65, Short.MAX_VALUE))
        );

        pageDashboard.add(jPanel2);

        jPanel1.setBackground(new java.awt.Color(243, 243, 243));
        jPanel1.setMaximumSize(new java.awt.Dimension(500, 250));
        jPanel1.setMinimumSize(new java.awt.Dimension(500, 250));
        jPanel1.setPreferredSize(new java.awt.Dimension(500, 250));

        lblIconTutor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconTutor.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel7.setText("Tutor Mengajar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblIconTutor)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(49, 49, 49)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(lblIconTutor))
                .addGap(92, 92, 92)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(93, Short.MAX_VALUE))
        );

        pageDashboard.add(jPanel1);

        jPanel4.setBackground(new java.awt.Color(243, 243, 243));
        jPanel4.setMaximumSize(new java.awt.Dimension(500, 250));
        jPanel4.setMinimumSize(new java.awt.Dimension(500, 250));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel12.setText("Nilai Rata-Rata PKBM");

        lblIconNilai.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconNilai.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(lblIconNilai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel12))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(lblIconNilai))
                .addGap(92, 92, 92)
                .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(93, Short.MAX_VALUE))
        );

        pageDashboard.add(jPanel4);

        panelKonten.add(pageDashboard, "card_dashboard");

        pageManajemen.setLayout(new java.awt.BorderLayout());

        panelFilter.setBackground(new java.awt.Color(255, 255, 255));
        panelFilter.setPreferredSize(new java.awt.Dimension(1125, 75));
        panelFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 10));

        txtCari.setText("Cari Nama atau NISN");
        panelFilter.add(txtCari);

        cbxFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih --", "Tampilkan Semua", "Siswa Paket B", "Siswa Paket C" }));
        panelFilter.add(cbxFilter);

        pageManajemen.add(panelFilter, java.awt.BorderLayout.PAGE_START);

        tableSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "NISN", "Nama Siswa", "Tingkat Paket (B/C)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tableSiswa);

        jTabbedPaneUser.addTab("Siswa", jScrollPane1);

        tableGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Username", "Nama Guru", "Tingkat Paket", "Mapel"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane6.setViewportView(tableGuru);

        jTabbedPaneUser.addTab("Guru", jScrollPane6);

        pageManajemen.add(jTabbedPaneUser, java.awt.BorderLayout.CENTER);

        panelFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnTambahUser.setBackground(new java.awt.Color(37, 99, 235));
        btnTambahUser.setText("Tambah User");
        btnTambahUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahUserActionPerformed(evt);
            }
        });
        panelFooter.add(btnTambahUser);

        btnEdit.setText("Edit User");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        panelFooter.add(btnEdit);

        btnHapus.setText("Hapus data");
        panelFooter.add(btnHapus);

        pageManajemen.add(panelFooter, java.awt.BorderLayout.PAGE_END);

        panelKonten.add(pageManajemen, "card_manajemen");

        pageRekapNilai.setLayout(new java.awt.BorderLayout());

        jPanel3.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 10));

        jLabel1.setText("Pilih Paket:");
        jPanel3.add(jLabel1);

        cbxPilihPaket.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Paket --", "Paket B", "Paket C" }));
        jPanel3.add(cbxPilihPaket);

        jLabel6.setText("Pilih Mapel:");
        jPanel3.add(jLabel6);

        jPanel3.add(cbxPilihMapel);

        btnTampilkanRekap.setText("Tampilkan Rekap");
        jPanel3.add(btnTampilkanRekap);

        pageRekapNilai.add(jPanel3, java.awt.BorderLayout.PAGE_START);

        jPanel5.setLayout(new java.awt.GridLayout(1, 3));

        tableRekapGlobal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "NISN", "Nama Siswa", "Rata-Rata", "Predikat"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tableRekapGlobal);

        jPanel5.add(jScrollPane2);

        pageRekapNilai.add(jPanel5, java.awt.BorderLayout.CENTER);

        panelKonten.add(pageRekapNilai, "card_rekap");

        PanelUtama.add(panelKonten, java.awt.BorderLayout.CENTER);

        getContentPane().add(PanelUtama, java.awt.BorderLayout.CENTER);

        setSize(new java.awt.Dimension(1294, 727));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
      lblJudulHeader.setText("Dashboard Utama");
       
        java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_dashboard");
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnManajemenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManajemenActionPerformed
        lblJudulHeader.setText("Manajemen User");
       
    // Panggil kartu manajemen
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_manajemen");
    }//GEN-LAST:event_btnManajemenActionPerformed

    private void btnRekapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRekapActionPerformed
        lblJudulHeader.setText("Rekap");
       
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_rekap");
    }//GEN-LAST:event_btnRekapActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKeluarActionPerformed
     int konfirmasi = javax.swing.JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin logout?", 
            "Konfirmasi Logout", 
            javax.swing.JOptionPane.YES_NO_OPTION);
            
    if (konfirmasi == javax.swing.JOptionPane.YES_OPTION) {
        this.dispose();
        LoginForm login = new LoginForm();
        login.setVisible(true);
    }
    }//GEN-LAST:event_btnKeluarActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void btnAbsenGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbsenGuruActionPerformed

    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_absen_guru");
    refreshTabelAbsensiGuru();
    lblJudulHeader.setText("Manajemen Absensi Guru");

    }//GEN-LAST:event_btnAbsenGuruActionPerformed

    private void btnTambahUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahUserActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnJadwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJadwalActionPerformed

        btnJadwal.setSelected(true);          // ← tambah ini
    lblJudulHeader.setText("Penjadwalan");
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_jadwal");


    }//GEN-LAST:event_btnJadwalActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

        // Memanggil FlatLaf Light agar tampilan modern
    try {
        com.formdev.flatlaf.FlatLightLaf.setup();
    } catch( Exception ex ) {
        System.err.println( "Gagal memuat FlatLaf" );
    }
    
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DashboardKepalaView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel PanelUtama;
    private javax.swing.JToggleButton btnAbsenGuru;
    private javax.swing.JToggleButton btnDashboard;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JToggleButton btnJadwal;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JToggleButton btnManajemen;
    private javax.swing.JToggleButton btnRekap;
    private javax.swing.JButton btnTambahUser;
    private javax.swing.JButton btnTampilkanRekap;
    private javax.swing.JComboBox<String> cbxFilter;
    private javax.swing.JComboBox<String> cbxPilihMapel;
    private javax.swing.JComboBox<String> cbxPilihPaket;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JTabbedPane jTabbedPaneUser;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JLabel lblIconKepala;
    private javax.swing.JLabel lblIconNilai;
    private javax.swing.JLabel lblIconSiswa;
    private javax.swing.JLabel lblIconTutor;
    public javax.swing.JLabel lblJudulHeader;
    private javax.swing.JLabel lblSiswa;
    private javax.swing.JPanel pageDashboard;
    private javax.swing.JPanel pageManajemen;
    private javax.swing.JPanel pageRekapNilai;
    private javax.swing.JPanel panelFilter;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelSidebar;
    private javax.swing.JTable tableGuru;
    private javax.swing.JTable tableRekapGlobal;
    private javax.swing.JTable tableSiswa;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
private javax.swing.JButton btnProfil;

}