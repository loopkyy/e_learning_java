package view;

import javax.swing.DefaultComboBoxModel;
import model.DataAkademik;
import model.SesiLogin;

public class DashboardSiswaView extends javax.swing.JFrame {
private StatCard cardModulSiswa;
private StatCard cardTugasSiswa;
private StatCard cardKehadiranSiswa;
private GrafikSiswaPanel grafikSiswaUtama;
    public DashboardSiswaView() {
        initComponents();      
        this.setLocationRelativeTo(null);
        
        btnKerjakanTugas = new javax.swing.JButton("📝 Kerjakan Tugas");
        btnKerjakanTugas.setBackground(new java.awt.Color(34, 197, 94));
        btnKerjakanTugas.setForeground(java.awt.Color.WHITE);
        btnKerjakanTugas.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        btnKerjakanTugas.setPreferredSize(new java.awt.Dimension(200, 40));
        btnKerjakanTugas.setEnabled(false);

        javax.swing.JPanel panelKiriAksi = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));
        panelKiriAksi.setOpaque(false);
        panelKiriAksi.add(btnKerjakanTugas);

        panelAksiTugas.setLayout(new java.awt.BorderLayout());
        panelAksiTugas.add(panelKiriAksi, java.awt.BorderLayout.WEST);
        
        // =========================================================
        // LOGIKA BARU: Tombol Raport cuma muncul kalau raport udah terbit
        // =========================================================
        updateStatusRaport(); 
        
        // Timer buat cek terus-terusan tiap 5 detik (kalau kepala baru terbitin)
        javax.swing.Timer timer = new javax.swing.Timer(5000, e -> updateStatusRaport());
        timer.start();
        // =========================================================

        javax.swing.JToggleButton[] btnSidebar = {btnDashboard, btnMateri, btnTugas, btnUjian, btnAbsensi, btnRaport};
        for (javax.swing.JToggleButton btn : btnSidebar) {
            btn.setBorderPainted(false);
            btn.putClientProperty("FlatLaf.style", 
                "background: rgba(0,0,0,0); " + 
                "foreground: #FFFFFF; " + 
                "selectedBackground: #2563EB; " + 
                "selectedForeground: #FFFFFF; " + 
                "hoverBackground: rgba(255,255,255,30); " + 
                "hoverForeground: #FFFFFF; " + 
                "margin: 0,15,0,0;" 
            );
            btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        }

        javax.swing.ButtonGroup groupSidebar = new javax.swing.ButtonGroup();
        groupSidebar.add(btnDashboard);
        groupSidebar.add(btnMateri);
        groupSidebar.add(btnTugas);
        groupSidebar.add(btnUjian);
        groupSidebar.add(btnAbsensi);
        groupSidebar.add(btnRaport);
        btnDashboard.setSelected(true); 
        
        // =========================================================
        // GANTI ICON PAKE METHOD gantiWarnaIkon (BIAR GAK NULL)
        // =========================================================
        lblIconSiswa.setIcon(gantiWarnaIkon("student_icon.png", java.awt.Color.WHITE));
        lblIconMateri.setIcon(gantiWarnaIkon("book_icon.png", java.awt.Color.decode("#1E3A8A")));
        lblIconTugas.setIcon(gantiWarnaIkon("edit_icon.png", java.awt.Color.decode("#EA580C")));
        lblIconUjian.setIcon(gantiWarnaIkon("ujian_icon.png", java.awt.Color.decode("#DC2626")));
        lblIconAbsensi.setIcon(gantiWarnaIkon("calendar_icon.png", java.awt.Color.decode("#16A34A")));
        
        btnKeluar.putClientProperty("JButton.buttonType", "borderless"); 
        btnKeluar.setForeground(java.awt.Color.decode("#DC2626")); 
        btnKeluar.putClientProperty("JComponent.outline", "error"); 
        btnKeluar.putClientProperty("JButton.hoverBackground", java.awt.Color.decode("#FEF2F2"));
        
        lblSiswa.setBorder(new javax.swing.border.LineBorder(java.awt.Color.decode("#60A5FA"), 1, true));
        
        javax.swing.DefaultComboBoxModel<String> modelMapel = new javax.swing.DefaultComboBoxModel<>();
        modelMapel.addElement("-- Pilih Mata Pelajaran --");

        String[] daftarMapel = model.DataAkademik.getMapelByPaket(model.SesiLogin.TINGKAT_AKTIF);
        for (String mapel : daftarMapel) {
            modelMapel.addElement(mapel);
        }

        cbxMapel.setModel(modelMapel);
        cbxMapel.setSelectedIndex(0);
        
        tableUjian.setRowHeight(45); 
        tableUjian.setShowHorizontalLines(true);
        tableUjian.setGridColor(java.awt.Color.decode("#334155")); 
        
        tableAbsensi.setRowHeight(45); 
        tableAbsensi.setShowHorizontalLines(true);
        tableAbsensi.setGridColor(java.awt.Color.decode("#CBD5E1"));
        
        new controller.ModulController(this);
        new controller.TugasController(this);
        new controller.UjianController(this); 
        new controller.AbsensiController(this); 
        
        setupDashboardSiswa2D();
        refreshStatistikDashboardSiswa();
        
        btnProfil = new javax.swing.JButton();
        btnProfil.setText("👤 Profil Saya");
        btnProfil.putClientProperty("JButton.buttonType", "borderless");
        btnProfil.setForeground(new java.awt.Color(30, 64, 175));
        btnProfil.addActionListener(e -> {
            ProfilView profil = new ProfilView(this, true);
            profil.setVisible(true);
        });

        javax.swing.JPanel panelRight = new javax.swing.JPanel();
        panelRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 18));
        panelRight.setOpaque(false);
        panelRight.add(btnProfil);
        panelRight.add(btnKeluar);

        panelHeader.remove(btnKeluar);
        panelHeader.setLayout(new java.awt.BorderLayout());
        panelHeader.add(lblJudulHeader, java.awt.BorderLayout.WEST);
        panelHeader.add(panelRight, java.awt.BorderLayout.EAST);
        panelHeader.add(jSeparator1, java.awt.BorderLayout.SOUTH);

        panelHeader.revalidate();
        panelHeader.repaint();
    }

    private void setupDashboardSiswa2D() {
    pageDashboard.removeAll();
    pageDashboard.setLayout(new java.awt.BorderLayout(0, 20));
    pageDashboard.setBackground(new java.awt.Color(248, 250, 252));

    javax.swing.JPanel panelTopCards = new javax.swing.JPanel(new java.awt.GridLayout(1, 3, 20, 0));
    panelTopCards.setOpaque(false);
    panelTopCards.setPreferredSize(new java.awt.Dimension(1000, 185));

    cardModulSiswa = new StatCard("Modul Pembelajaran", StatCard.Tipe.SISWA, new java.awt.Color(37, 99, 235));
    cardModulSiswa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    cardModulSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            btnMateri.doClick();
        }
    });
    panelTopCards.add(cardModulSiswa);

    cardTugasSiswa = new StatCard("Progres Tugas Saya", StatCard.Tipe.GURU, new java.awt.Color(234, 88, 12));
    cardTugasSiswa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    cardTugasSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            btnTugas.doClick();
        }
    });
    panelTopCards.add(cardTugasSiswa);

    cardKehadiranSiswa = new StatCard("Tingkat Kehadiran", StatCard.Tipe.NILAI, new java.awt.Color(16, 185, 129));
    cardKehadiranSiswa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    cardKehadiranSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            btnAbsensi.doClick();
        }
    });
    panelTopCards.add(cardKehadiranSiswa);

    grafikSiswaUtama = new GrafikSiswaPanel();

    pageDashboard.add(panelTopCards, java.awt.BorderLayout.NORTH);
    pageDashboard.add(grafikSiswaUtama, java.awt.BorderLayout.CENTER);
    pageDashboard.revalidate();
    pageDashboard.repaint();
}

public void refreshStatistikDashboardSiswa() {
    String paketAktif = model.SesiLogin.TINGKAT_AKTIF;
    String nisnAktif = model.SesiLogin.USERNAME_AKTIF;

    // 1. Hitung total modul sesuai paket siswa
    int jmlModul = 0;
    try {
        jmlModul = dao.ModulDAO.getByPaket(paketAktif).size();
    } catch (Exception e) {}

    // 2. Hitung tugas dari tabel tugas siswa
    int totalTugas = tableTugas != null ? tableTugas.getRowCount() : 0;
    int tugasSelesai = 0;
    if (tableTugas != null) {
        for (int i = 0; i < totalTugas; i++) {
            Object st = tableTugas.getValueAt(i, 3);
            if (st != null && (st.toString().toLowerCase().contains("selesai")
                    || st.toString().toLowerCase().contains("dikumpul")
                    || st.toString().toLowerCase().contains("dinilai"))) {
                tugasSelesai++;
            }
        }
    }

    // 3. Hitung ujian dari tabel ujian siswa
    int totalUjian = tableUjian != null ? tableUjian.getRowCount() : 0;
    int ujianSelesai = 0;
    if (tableUjian != null) {
        for (int i = 0; i < totalUjian; i++) {
            Object st = tableUjian.getValueAt(i, 3);
            if (st != null && (st.toString().toLowerCase().contains("selesai")
                    || st.toString().toLowerCase().contains("dinilai"))) {
                ujianSelesai++;
            }
        }
    }

    // 4. Hitung kehadiran pribadi siswa dari AbsensiDAO
    int hadir = 0, totalAbsen = 0;
    try {
        for (model.AbsensiModel a : dao.AbsensiDAO.getAllSiswa()) {
            if (nisnAktif != null && nisnAktif.equals(a.getNisn())) {
                totalAbsen++;
                if ("HADIR".equalsIgnoreCase(a.getStatusSiswa())) {
                    hadir++;
                }
            }
        }
    } catch (Exception e) {}

    double pctTugas = totalTugas > 0 ? (double) tugasSelesai / totalTugas : 0.0;
    double pctHadir = totalAbsen > 0 ? (double) hadir / totalAbsen : 0.0;

    if (cardModulSiswa != null) {
        cardModulSiswa.setData(
                jmlModul + " Bab",
                "Tersedia di " + (paketAktif != null ? paketAktif : "Kelas"),
                Math.min(1.0, (double) jmlModul / Math.max(10, jmlModul))
        );
    }
    if (cardTugasSiswa != null) {
        cardTugasSiswa.setData(
                tugasSelesai + " / " + totalTugas,
                "Tugas selesai dikumpulkan",
                pctTugas
        );
    }
    if (cardKehadiranSiswa != null) {
        cardKehadiranSiswa.setData(
                String.format("%.0f%%", pctHadir * 100),
                hadir + " dari " + totalAbsen + " sesi hadir",
                pctHadir
        );
    }
    if (grafikSiswaUtama != null) {
        grafikSiswaUtama.setStatistikData(jmlModul, tugasSelesai, totalTugas, ujianSelesai, totalUjian, hadir, totalAbsen);
    }
}
    public void updateStatusRaport() {
        boolean sudahTerbit = model.DataAkademik.isRaportDiterbitkan();
        btnRaport.setVisible(sudahTerbit);
        panelSidebar.revalidate();
        panelSidebar.repaint();
    }
    // =========================================================

    private javax.swing.ImageIcon gantiWarnaIkon(String namaFile, java.awt.Color warnaBaru) {
        try {
            String folderUtama = "src/main/java/elearning/resources/images/";
            java.io.File fileGambar = new java.io.File(folderUtama + namaFile);
            if (!fileGambar.exists()) {
                System.out.println("Icon gak ketemu: " + fileGambar.getAbsolutePath());
                return null;
            }
            java.awt.Image imgAsli = javax.imageio.ImageIO.read(fileGambar);
            int w = imgAsli.getWidth(null);
            int h = imgAsli.getHeight(null);
            java.awt.image.BufferedImage imgSihir = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2 = imgSihir.createGraphics();
            g2.drawImage(imgAsli, 0, 0, null);
            g2.setComposite(java.awt.AlphaComposite.SrcAtop);
            g2.setColor(warnaBaru);
            g2.fillRect(0, 0, w, h);
            g2.dispose();
            return new javax.swing.ImageIcon(imgSihir);
        } catch (Exception e) { 
            return null; 
        }
    }
    // GETTER METHODS - ENCAPSULATION
    // [PBO: Encapsulation] Method publik untuk mengakses komponen private
    // yang dibutuhkan oleh Controller
    
    public javax.swing.JComboBox<String> getComboxMapel() { 
        return cbxMapel; 
    }
    
    public javax.swing.JList<String> getListBab() { 
        return listBab; 
    }
    
    public javax.swing.JPanel getPanelPratinjau() { 
        return panelPratinjau; 
    }
    
    public javax.swing.JTable getTableTugas() { 
        return tableTugas; 
    }
    public javax.swing.JButton getBtnKerjakanTugas() { 
    return btnKerjakanTugas; 
}
    
    public javax.swing.JPanel getPanelAksiTugas() { 
        return panelAksiTugas; 
    }
    
    public javax.swing.JTable getTableAbsensi() { 
        return tableAbsensi; 
    }
    
    public javax.swing.JButton getAbsenbtn() { 
        return Absenbtn; 
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelSidebar = new javax.swing.JPanel();
        lblIconSiswa = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblSiswa = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        btnDashboard = new javax.swing.JToggleButton();
        btnMateri = new javax.swing.JToggleButton();
        btnTugas = new javax.swing.JToggleButton();
        btnUjian = new javax.swing.JToggleButton();
        btnAbsensi = new javax.swing.JToggleButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        btnRaport = new javax.swing.JToggleButton();
        PanelUtama = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        lblJudulHeader = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        panelKonten = new javax.swing.JPanel();
        pageDashboard = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        Materibtn = new javax.swing.JButton();
        lblIconMateri = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblIconTugas = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        Tugasbtn = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        Ujianbtn = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        lblIconUjian = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        lblIconAbsensi = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        Absenbtn = new javax.swing.JButton();
        pageMateri = new javax.swing.JPanel();
        panelFilter = new javax.swing.JPanel();
        cbxMapel = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        panelMainKonten = new javax.swing.JPanel();
        jSplitPane1 = new javax.swing.JSplitPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        listBab = new javax.swing.JList<>();
        panelPratinjau = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        pageTugas = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableTugas = new javax.swing.JTable();
        panelAksiTugas = new javax.swing.JPanel();
        pageUjian = new javax.swing.JPanel();
        panelTabUjian = new javax.swing.JPanel();
        btnUts = new javax.swing.JToggleButton();
        btnUas = new javax.swing.JToggleButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tableUjian = new javax.swing.JTable();
        panelAksiUjian = new javax.swing.JPanel();
        pageAbsensi = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tableAbsensi = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1280, 720));

        panelSidebar.setBackground(new java.awt.Color(30, 58, 138));
        panelSidebar.setPreferredSize(new java.awt.Dimension(155, 720));

        lblIconSiswa.setMaximumSize(new java.awt.Dimension(30, 30));
        lblIconSiswa.setMinimumSize(new java.awt.Dimension(30, 30));
        lblIconSiswa.setPreferredSize(new java.awt.Dimension(30, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("PKBM ALIMMUTAMAD");

        lblSiswa.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblSiswa.setForeground(new java.awt.Color(255, 255, 255));
        lblSiswa.setText("Siswa");

        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDashboardActionPerformed(evt);
            }
        });

        btnMateri.setText("Materi");
        btnMateri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMateriActionPerformed(evt);
            }
        });

        btnTugas.setText("Tugas");
        btnTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTugasActionPerformed(evt);
            }
        });

        btnUjian.setText("Ujian");
        btnUjian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUjianActionPerformed(evt);
            }
        });

        btnAbsensi.setText("Absensi");
        btnAbsensi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbsensiActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 8)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(153, 153, 153));
        jLabel2.setText("E-Learning System v1.0");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(153, 153, 153));
        jLabel4.setText("© 2026 PKBM Alimmutamad");

        btnRaport.setText("Raport");
        btnRaport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRaportActionPerformed(evt);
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
                    .addComponent(btnMateri, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnTugas, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnUjian, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAbsensi, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelSidebarLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblIconSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(lblSiswa))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jSeparator4)
                    .addComponent(btnRaport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelSidebarLayout.setVerticalGroup(
            panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panelSidebarLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblSiswa))
                    .addComponent(lblIconSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDashboard)
                .addGap(18, 18, 18)
                .addComponent(btnMateri)
                .addGap(18, 18, 18)
                .addComponent(btnTugas)
                .addGap(18, 18, 18)
                .addComponent(btnUjian)
                .addGap(18, 18, 18)
                .addComponent(btnAbsensi)
                .addGap(18, 18, 18)
                .addComponent(btnRaport)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 336, Short.MAX_VALUE)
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

        btnKeluar.setIcon(new javax.swing.ImageIcon("C:\\Semester 2\\PBO\\PrakPBO_20250810067\\project\\src\\main\\java\\elearning\\resources\\images\\exit.png")); // NOI18N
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
            .addComponent(jSeparator1)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudulHeader)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 802, Short.MAX_VALUE)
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
        jLabel5.setText("Lihat & Download Materi");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(153, 153, 153));
        jLabel6.setText("<html>Akses modul pembelajaran, slide presentasi, <br> dan referensi bacaan untuk semua mata pelajaran.</html>\n");

        Materibtn.setBackground(new java.awt.Color(30, 58, 138));
        Materibtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Materibtn.setForeground(new java.awt.Color(255, 255, 255));
        Materibtn.setText("Buka");
        Materibtn.setPreferredSize(new java.awt.Dimension(80, 40));
        Materibtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MateribtnActionPerformed(evt);
            }
        });

        lblIconMateri.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconMateri.setIcon(new javax.swing.ImageIcon("C:\\Semester 2\\PBO\\PrakPBO_20250810067\\project\\src\\main\\java\\elearning\\resources\\images\\book_icon.png")); // NOI18N
        lblIconMateri.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(Materibtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblIconMateri)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(63, 63, 63))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconMateri))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 64, Short.MAX_VALUE)
                .addComponent(Materibtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        pageDashboard.add(jPanel2);

        jPanel1.setBackground(new java.awt.Color(243, 243, 243));
        jPanel1.setMaximumSize(new java.awt.Dimension(500, 250));
        jPanel1.setMinimumSize(new java.awt.Dimension(500, 250));
        jPanel1.setPreferredSize(new java.awt.Dimension(500, 250));

        lblIconTugas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconTugas.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel7.setText("Kerjakan & Upload Tugas");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(153, 153, 153));
        jLabel10.setText("<html>Lihat daftar tugas aktif, batas waktu pengumpulan, <br>dan unggah file jawaban Anda di sini.</html>\n");

        Tugasbtn.setBackground(new java.awt.Color(30, 58, 138));
        Tugasbtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Tugasbtn.setForeground(new java.awt.Color(255, 255, 255));
        Tugasbtn.setText("Buka");
        Tugasbtn.setPreferredSize(new java.awt.Dimension(80, 40));
        Tugasbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TugasbtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(lblIconTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(69, 69, 69))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(Tugasbtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(lblIconTugas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 71, Short.MAX_VALUE)
                .addComponent(Tugasbtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );

        pageDashboard.add(jPanel1);

        jPanel4.setBackground(new java.awt.Color(243, 243, 243));
        jPanel4.setMaximumSize(new java.awt.Dimension(500, 250));
        jPanel4.setMinimumSize(new java.awt.Dimension(500, 250));

        Ujianbtn.setBackground(new java.awt.Color(30, 58, 138));
        Ujianbtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Ujianbtn.setForeground(new java.awt.Color(255, 255, 255));
        Ujianbtn.setText("Buka");
        Ujianbtn.setPreferredSize(new java.awt.Dimension(80, 40));
        Ujianbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UjianbtnActionPerformed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(153, 153, 153));
        jLabel11.setText("<html>Masuk ke ruang ujian online yang sedang berlangsung. <BR>Pastikan koneksi internet stabil.</html>\n");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel12.setText("Ujian UTS/UAS");

        lblIconUjian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconUjian.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(lblIconUjian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addComponent(Ujianbtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconUjian))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 72, Short.MAX_VALUE)
                .addComponent(Ujianbtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42))
        );

        pageDashboard.add(jPanel4);

        jPanel5.setBackground(new java.awt.Color(243, 243, 243));
        jPanel5.setMaximumSize(new java.awt.Dimension(500, 250));
        jPanel5.setMinimumSize(new java.awt.Dimension(500, 250));

        lblIconAbsensi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconAbsensi.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel19.setText("Absensi Kehadiran");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(153, 153, 153));
        jLabel20.setText("<html>Lakukan presensi harian dan<br> cek rekap kehadiran Anda selama semester ini.</html> ");

        Absenbtn.setBackground(new java.awt.Color(30, 58, 138));
        Absenbtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Absenbtn.setForeground(new java.awt.Color(255, 255, 255));
        Absenbtn.setText("Buka");
        Absenbtn.setPreferredSize(new java.awt.Dimension(80, 40));
        Absenbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AbsenbtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(lblIconAbsensi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19)
                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(100, 100, 100))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addComponent(Absenbtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconAbsensi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 67, Short.MAX_VALUE)
                .addComponent(Absenbtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44))
        );

        pageDashboard.add(jPanel5);

        panelKonten.add(pageDashboard, "card_dashboard");

        pageMateri.setLayout(new java.awt.BorderLayout());

        panelFilter.setBackground(new java.awt.Color(255, 255, 255));
        panelFilter.setPreferredSize(new java.awt.Dimension(1125, 75));

        cbxMapel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxMapelActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("Filter Mata Pelajaran");

        javax.swing.GroupLayout panelFilterLayout = new javax.swing.GroupLayout(panelFilter);
        panelFilter.setLayout(panelFilterLayout);
        panelFilterLayout.setHorizontalGroup(
            panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFilterLayout.createSequentialGroup()
                .addGap(268, 268, 268)
                .addGroup(panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbxMapel, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(740, Short.MAX_VALUE))
        );
        panelFilterLayout.setVerticalGroup(
            panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFilterLayout.createSequentialGroup()
                .addContainerGap(9, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxMapel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        pageMateri.add(panelFilter, java.awt.BorderLayout.PAGE_START);

        panelMainKonten.setLayout(new java.awt.BorderLayout());

        jSplitPane1.setDividerLocation(300);
        jSplitPane1.setResizeWeight(0.3);

        jScrollPane1.setViewportView(listBab);

        jSplitPane1.setLeftComponent(jScrollPane1);

        panelPratinjau.setLayout(new java.awt.GridBagLayout());

        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Pilih bab dari panel kiri untuk melihat pratinjau materi");
        jLabel13.setAlignmentX(0.5F);
        panelPratinjau.add(jLabel13, new java.awt.GridBagConstraints());

        jSplitPane1.setRightComponent(panelPratinjau);

        panelMainKonten.add(jSplitPane1, java.awt.BorderLayout.CENTER);

        pageMateri.add(panelMainKonten, java.awt.BorderLayout.CENTER);

        panelKonten.add(pageMateri, "card_materi");

        pageTugas.setLayout(new java.awt.BorderLayout());

        tableTugas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Mata Pelajaran", "Judul Tugas", "Deadline", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tableTugas);

        pageTugas.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        panelAksiTugas.setBackground(new java.awt.Color(204, 204, 204));
        panelAksiTugas.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 20, 1, 20));
        panelAksiTugas.setMaximumSize(new java.awt.Dimension(1125, 120));
        panelAksiTugas.setMinimumSize(new java.awt.Dimension(1125, 120));
        panelAksiTugas.setOpaque(false);
        panelAksiTugas.setPreferredSize(new java.awt.Dimension(1125, 120));
        panelAksiTugas.setLayout(new java.awt.BorderLayout());
        pageTugas.add(panelAksiTugas, java.awt.BorderLayout.PAGE_END);

        panelKonten.add(pageTugas, "card_tugas");

        pageUjian.setLayout(new java.awt.BorderLayout());

        panelTabUjian.setOpaque(false);
        panelTabUjian.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        btnUts.setSelected(true);
        btnUts.setText("UTS");
        panelTabUjian.add(btnUts);

        btnUas.setText("UAS");
        panelTabUjian.add(btnUas);

        pageUjian.add(panelTabUjian, java.awt.BorderLayout.PAGE_START);

        tableUjian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Mata Pelajaran", "Tanggal / Waktu", "Durasi", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tableUjian);

        pageUjian.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        panelAksiUjian.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(51, 65, 85), 1, true));
        panelAksiUjian.setMaximumSize(new java.awt.Dimension(1125, 80));
        panelAksiUjian.setMinimumSize(new java.awt.Dimension(1125, 80));
        panelAksiUjian.setOpaque(false);
        panelAksiUjian.setPreferredSize(new java.awt.Dimension(1125, 80));

        javax.swing.GroupLayout panelAksiUjianLayout = new javax.swing.GroupLayout(panelAksiUjian);
        panelAksiUjian.setLayout(panelAksiUjianLayout);
        panelAksiUjianLayout.setHorizontalGroup(
            panelAksiUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1123, Short.MAX_VALUE)
        );
        panelAksiUjianLayout.setVerticalGroup(
            panelAksiUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 78, Short.MAX_VALUE)
        );

        pageUjian.add(panelAksiUjian, java.awt.BorderLayout.PAGE_END);

        panelKonten.add(pageUjian, "card_ujian");

        pageAbsensi.setLayout(new java.awt.BorderLayout());

        tableAbsensi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Jam Pelajaran", "Waktu Pelajaran", "Waktu Akses", "Status Kehadiran"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tableAbsensi);

        pageAbsensi.add(jScrollPane4, java.awt.BorderLayout.CENTER);

        panelKonten.add(pageAbsensi, "card_absensi");

        PanelUtama.add(panelKonten, java.awt.BorderLayout.CENTER);

        getContentPane().add(PanelUtama, java.awt.BorderLayout.CENTER);

        setSize(new java.awt.Dimension(1294, 727));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
    lblJudulHeader.setText("Dashboard Utama");
    refreshStatistikDashboardSiswa();
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_dashboard");
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnMateriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMateriActionPerformed
        lblJudulHeader.setText("Modul Materi Pembelajaran");
      
    
    //  Panggil kartu materi
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_materi");
    }//GEN-LAST:event_btnMateriActionPerformed

    private void cbxMapelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxMapelActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxMapelActionPerformed

    private void btnTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTugasActionPerformed
        lblJudulHeader.setText("Daftar Tugas Siswa");
       
    // Panggil kartu tugas
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_tugas");
    }//GEN-LAST:event_btnTugasActionPerformed

    private void btnUjianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUjianActionPerformed
        lblJudulHeader.setText("Ujian Online");
    
    // Panggil kartu ujian
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_ujian");
    }//GEN-LAST:event_btnUjianActionPerformed

    private void btnAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbsensiActionPerformed
        lblJudulHeader.setText("Presensi & Kehadiran Siswa");
      
    // Panggil kartu absensi
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_absensi");
    new controller.AbsensiController(this).tampilkanDataTabelSiswa();
    
    }//GEN-LAST:event_btnAbsensiActionPerformed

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

    private void MateribtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MateribtnActionPerformed
     java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_materi");
      
        
        btnMateri.setSelected(true); 
        // Update Judul Header
        lblJudulHeader.setText("Modul Materi Pembelajaran");
    }//GEN-LAST:event_MateribtnActionPerformed

    private void TugasbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TugasbtnActionPerformed
     java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_tugas");
      
        
        btnTugas.setSelected(true);
        // Update Judul Header
        lblJudulHeader.setText("Daftar Tugas Siswa");
    }//GEN-LAST:event_TugasbtnActionPerformed

    private void UjianbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UjianbtnActionPerformed
     java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_ujian");
        
        btnUjian.setSelected(true);
        // Update Judul Header
        lblJudulHeader.setText("Ujian Online");
    }//GEN-LAST:event_UjianbtnActionPerformed

    private void AbsenbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AbsenbtnActionPerformed
        java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_absensi");
        
        
        btnAbsensi.setSelected(true);
        // Update Judul Header
        lblJudulHeader.setText("Presensi & Kehadiran Siswa");
        new controller.AbsensiController(this).tampilkanDataTabelSiswa();
    }//GEN-LAST:event_AbsenbtnActionPerformed

    private void btnRaportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRaportActionPerformed
       btnRaport.addActionListener(e -> {
    new view.RaportView(this, true, model.SesiLogin.USERNAME_AKTIF).setVisible(true);
});
    }//GEN-LAST:event_btnRaportActionPerformed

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
                new DashboardSiswaView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Absenbtn;
    private javax.swing.JButton Materibtn;
    private javax.swing.JPanel PanelUtama;
    private javax.swing.JButton Tugasbtn;
    private javax.swing.JButton Ujianbtn;
    private javax.swing.JToggleButton btnAbsensi;
    private javax.swing.JToggleButton btnDashboard;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JToggleButton btnMateri;
    private javax.swing.JToggleButton btnRaport;
    private javax.swing.JToggleButton btnTugas;
    public javax.swing.JToggleButton btnUas;
    private javax.swing.JToggleButton btnUjian;
    public javax.swing.JToggleButton btnUts;
    public javax.swing.JComboBox<String> cbxMapel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    public javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JLabel lblIconAbsensi;
    private javax.swing.JLabel lblIconMateri;
    private javax.swing.JLabel lblIconSiswa;
    private javax.swing.JLabel lblIconTugas;
    private javax.swing.JLabel lblIconUjian;
    public javax.swing.JLabel lblJudulHeader;
    private javax.swing.JLabel lblSiswa;
    public javax.swing.JList<String> listBab;
    private javax.swing.JPanel pageAbsensi;
    private javax.swing.JPanel pageDashboard;
    private javax.swing.JPanel pageMateri;
    private javax.swing.JPanel pageTugas;
    private javax.swing.JPanel pageUjian;
    private javax.swing.JPanel panelAksiTugas;
    public javax.swing.JPanel panelAksiUjian;
    private javax.swing.JPanel panelFilter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelMainKonten;
    public javax.swing.JPanel panelPratinjau;
    private javax.swing.JPanel panelSidebar;
    private javax.swing.JPanel panelTabUjian;
    public javax.swing.JTable tableAbsensi;
    private javax.swing.JTable tableTugas;
    public javax.swing.JTable tableUjian;
    // End of variables declaration//GEN-END:variables
    private javax.swing.JButton btnKerjakanTugas;
    private javax.swing.JButton btnProfil;
}