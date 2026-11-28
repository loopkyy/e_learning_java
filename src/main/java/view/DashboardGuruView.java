package view;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import model.DataAkademik;

/**
 * Dashboard utama untuk role Guru/Guru.
 * [PBO: Inheritance] Class ini mewarisi javax.swing.JFrame.
 * [PBO: Encapsulation] Komponen GUI diprivat, diakses via getter.
 * [PBO: Interface] Menggunakan ActionListener, MouseListener, CardLayout.
 * 
 * @author Rizky Riaadha Rismandana
 */
public class DashboardGuruView extends javax.swing.JFrame {
private javax.swing.JPanel pageAbsenSaya;
private javax.swing.JTable tableAbsenSaya;
private javax.swing.JButton btnRefreshAbsenSaya;
// ====== Field StatCard & Grafik Java 2D ======
private StatCard cardMateriGuru;
private StatCard cardTugasGuru;
private StatCard cardUjianGuru;
private GrafikGuruPanel grafikGuruUtama;
   
    // KONSTRUKTOR
    public DashboardGuruView() {
        initComponents();            
        this.setLocationRelativeTo(null); 
        
         btnPanggilModalGuru.setText("📅 Absen Saya");
    btnPanggilModalGuru.addActionListener(e -> {
        lblJudulHeader.setText("Absen Saya");
        java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_absen_saya");
        new controller.AbsensiController(this).refreshAbsenSaya();
    });
        // STYLING SIDEBAR BUTTONS (Toggle Buttons)
        javax.swing.JToggleButton[] btnSidebar = {btnDashboard, btnMateri, btnTugas, btnUjian, btnAbsensi, btnRekap};
        for (javax.swing.JToggleButton btn : btnSidebar) {
            btn.setBorderPainted(false);
            btn.putClientProperty("FlatLaf.style", 
                "background: rgba(0,0,0,0); foreground: #FFFFFF; " + 
                "selectedBackground: #2563EB; selectedForeground: #FFFFFF; " + 
                "hoverBackground: rgba(255,255,255,30); hoverForeground: #FFFFFF; " + 
                "margin: 0,15,0,0;"
            );
            
            // Set icons dengan warna yang sesuai
            lblIconGuru.setIcon(gantiWarnaIkon("teacher (1).png", java.awt.Color.WHITE));
            lblIconMateri.setIcon(gantiWarnaIkon("book_icon.png", java.awt.Color.decode("#1E3A8A")));
            lblIconTugas.setIcon(gantiWarnaIkon("edit_icon.png", java.awt.Color.decode("#EA580C")));
            lblIconUjian.setIcon(gantiWarnaIkon("ujian_icon.png", java.awt.Color.decode("#DC2626")));
            lblIconAbsensi.setIcon(gantiWarnaIkon("calendar_icon.png", java.awt.Color.decode("#16A34A")));
            btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        }
        // Disable tombol Edit/Hapus sampai ada baris terpilih di tabel
btnEdit.setEnabled(false);
btnHapus.setEnabled(false);
btnTugasEdit.setEnabled(false);
btnTugasHapus.setEnabled(false);
        // Styling tombol keluar
        btnKeluar.putClientProperty("JButton.buttonType", "borderless"); 
        btnKeluar.setForeground(java.awt.Color.decode("#DC2626")); 
        btnKeluar.putClientProperty("JComponent.outline", "error"); 
        btnKeluar.putClientProperty("JButton.hoverBackground", java.awt.Color.decode("#FEF2F2"));
        
        lblGuru.setBorder(new javax.swing.border.LineBorder(java.awt.Color.decode("#60A5FA"), 1, true));
        
        // STYLING DASHBOARD CARDS (Panel dengan efek hover)
        javax.swing.JPanel[] kotakGuru = {panelKotakAbsen, panelKotakMateri, panelKotakTugas, panelKotakUjian};
        for (javax.swing.JPanel panel : kotakGuru) {
            panel.putClientProperty("FlatLaf.style", "background: #FFFFFF; arc: 16;");
            panel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            // [PBO: Interface] MouseListener untuk efek hover
            panel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { 
                    panel.setBackground(java.awt.Color.decode("#F1F5F9")); 
                }
                public void mouseExited(java.awt.event.MouseEvent e) { 
                    panel.setBackground(java.awt.Color.WHITE); 
                }
            });
        }
        
        // BUTTON GROUP UNTUK SIDEBAR
        javax.swing.ButtonGroup groupSidebar = new javax.swing.ButtonGroup();
        groupSidebar.add(btnDashboard); groupSidebar.add(btnMateri); groupSidebar.add(btnTugas); 
        groupSidebar.add(btnUjian); groupSidebar.add(btnAbsensi); groupSidebar.add(btnRekap);
        btnDashboard.setSelected(true);
        
        // Ikon & Style tambahan
        lblIconGuru.setIcon(gantiWarnaIkon("teacher (1).png", java.awt.Color.WHITE));
        lblIconMateri.setIcon(gantiWarnaIkon("book_icon.png", java.awt.Color.decode("#1E3A8A")));
        lblIconTugas.setIcon(gantiWarnaIkon("edit_icon.png", java.awt.Color.decode("#EA580C")));
        lblIconUjian.setIcon(gantiWarnaIkon("ujian_icon.png", java.awt.Color.decode("#DC2626")));
        lblIconAbsensi.setIcon(gantiWarnaIkon("calendar_icon.png", java.awt.Color.decode("#16A34A")));
        
        btnKeluar.putClientProperty("JButton.buttonType", "borderless"); 
        btnKeluar.setForeground(java.awt.Color.decode("#DC2626")); 
        
        // Setup Awal Form (ComboBox kosong, akan diisi controller)
        cbxMapelGuru.setModel(new DefaultComboBoxModel<>(new String[] {}));
        
// INISIALISASI SEMUA CONTROLLER
        new controller.ModulGuruController(this);
        new controller.TugasGuruController(this);
        new controller.UjianGuruController(this);
        new controller.AbsensiController(this);
        new controller.RekapNilaiController(this);
        tambahHalamanAbsenSaya();

        // GANTI DASHBOARD JADI STATCARD & GRAFIK JAVA 2D
setupDashboardGuru2D();
refreshStatistikDashboardGuru();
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

    // METHOD - GANTI WARNA IKON
   
    /**
     * Mengganti warna ikon PNG dengan warna yang diinginkan.
     * [PBO: Encapsulation] Method private untuk manipulasi gambar internal.
     * 
     * @param namaFile Nama file ikon di folder resources
     * @param warnaBaru Warna target untuk ikon
     * @return ImageIcon dengan warna baru
     */
    private void setupDashboardGuru2D() {
    pageDashboard.removeAll();
    pageDashboard.setLayout(new java.awt.BorderLayout(0, 20));
    pageDashboard.setBackground(new java.awt.Color(248, 250, 252));

    javax.swing.JPanel panelTopCards = new javax.swing.JPanel(new java.awt.GridLayout(1, 3, 20, 0));
    panelTopCards.setOpaque(false);
    panelTopCards.setPreferredSize(new java.awt.Dimension(1000, 185));

    cardMateriGuru = new StatCard("Modul Materi Dirilis", StatCard.Tipe.SISWA, new java.awt.Color(37, 99, 235));
    cardMateriGuru.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    cardMateriGuru.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            btnMateri.doClick();
        }
    });
    panelTopCards.add(cardMateriGuru);

    cardTugasGuru = new StatCard("Tugas Siswa Aktif", StatCard.Tipe.GURU, new java.awt.Color(234, 88, 12));
    cardTugasGuru.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    cardTugasGuru.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            btnTugas.doClick();
        }
    });
    panelTopCards.add(cardTugasGuru);

    cardUjianGuru = new StatCard("Jadwal Ujian (UTS/UAS)", StatCard.Tipe.NILAI, new java.awt.Color(16, 185, 129));
    cardUjianGuru.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    cardUjianGuru.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            btnUjian.doClick();
        }
    });
    panelTopCards.add(cardUjianGuru);

    grafikGuruUtama = new GrafikGuruPanel();

    pageDashboard.add(panelTopCards, java.awt.BorderLayout.NORTH);
    pageDashboard.add(grafikGuruUtama, java.awt.BorderLayout.CENTER);
    pageDashboard.revalidate();
    pageDashboard.repaint();
}

public void refreshStatistikDashboardGuru() {
    int jmlMateri = tblMateriGuru != null ? tblMateriGuru.getRowCount() : 0;
    int jmlTugas  = tableTugasGuru != null ? tableTugasGuru.getRowCount() : 0;
    int jmlUjian  = tableUjian != null ? tableUjian.getRowCount() : 0;

    int hadir = 0, totalAbsen = 0;
    try {
        String tglDB = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        int[] rekap = dao.AbsensiDAO.rekapSiswa(tglDB);
        hadir = rekap[0];
        totalAbsen = rekap[0] + rekap[1] + rekap[2] + rekap[3] + rekap[4];
    } catch (Exception e) {
        // Abaikan jika belum ada sesi absen hari ini
    }

    int maxItem = Math.max(10, Math.max(jmlMateri, Math.max(jmlTugas, jmlUjian)));

    if (cardMateriGuru != null) {
        cardMateriGuru.setData(String.valueOf(jmlMateri), "Klik untuk kelola modul materi", Math.min(1.0, (double) jmlMateri / maxItem));
    }
    if (cardTugasGuru != null) {
        cardTugasGuru.setData(String.valueOf(jmlTugas), "Klik untuk kelola & nilai tugas", Math.min(1.0, (double) jmlTugas / maxItem));
    }
    if (cardUjianGuru != null) {
        cardUjianGuru.setData(String.valueOf(jmlUjian), "Klik untuk kelola UTS & UAS", Math.min(1.0, (double) jmlUjian / maxItem));
    }
    if (grafikGuruUtama != null) {
        grafikGuruUtama.setStatistikData(jmlMateri, jmlTugas, jmlUjian, hadir, totalAbsen);
    }
}
       private javax.swing.ImageIcon gantiWarnaIkon(String namaFile, java.awt.Color warnaBaru) {
        try {
            // PAKE CARA INI (Nembak langsung folder fisik)
            String folderUtama = "src/main/java/elearning/resources/images/";
            java.io.File fileGambar = new java.io.File(folderUtama + namaFile);
            
            if (!fileGambar.exists()) {
                System.out.println("WARNING: File icon gak ketemu di: " + fileGambar.getAbsolutePath());
                return null;
            }
            
            java.awt.image.BufferedImage imgAsli = javax.imageio.ImageIO.read(fileGambar);
            java.awt.image.BufferedImage imgSihir = new java.awt.image.BufferedImage(
                imgAsli.getWidth(), imgAsli.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2 = imgSihir.createGraphics();
            g2.drawImage(imgAsli, 0, 0, null);
            g2.setComposite(java.awt.AlphaComposite.SrcAtop);
            g2.setColor(warnaBaru);
            g2.fillRect(0, 0, imgAsli.getWidth(), imgAsli.getHeight());
            g2.dispose();
            return new javax.swing.ImageIcon(imgSihir);
        } catch (Exception e) { 
            System.out.println("Error baca gambar: " + e.getMessage());
            return null; 
        }
    }
    // ==================== PANEL ABSEN SAYA (Opsi C) ====================
private void tambahHalamanAbsenSaya() {
    pageAbsenSaya = new javax.swing.JPanel(new java.awt.BorderLayout());
    pageAbsenSaya.setBackground(java.awt.Color.WHITE);

    // Panel atas: judul + tombol refresh
    javax.swing.JPanel panelTop = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 15, 10));
    panelTop.setBackground(java.awt.Color.WHITE);
    panelTop.setBorder(javax.swing.BorderFactory.createTitledBorder("📅 Absen Saya Hari Ini"));

    btnRefreshAbsenSaya = new javax.swing.JButton("🔄 Refresh");
    btnRefreshAbsenSaya.setBackground(new java.awt.Color(37, 99, 235));
    btnRefreshAbsenSaya.setForeground(java.awt.Color.WHITE);
    btnRefreshAbsenSaya.addActionListener(e -> new controller.AbsensiController(this).refreshAbsenSaya());
    panelTop.add(btnRefreshAbsenSaya);

    // Tabel absen
    tableAbsenSaya = new javax.swing.JTable();
    tableAbsenSaya.setModel(new javax.swing.table.DefaultTableModel(
        new Object[][]{},
        new String[]{"ID", "Jam Jadwal", "Mapel", "Paket", "Status", "Keterangan", "HADIR", "IZIN", "SAKIT"}
    ) {
        @Override public boolean isCellEditable(int r, int c) { return c >= 6; }
    });
    tableAbsenSaya.setRowHeight(32);

    // Renderer & editor tombol aksi
    tableAbsenSaya.getColumn("HADIR").setCellRenderer(new TombolAksiRenderer(new java.awt.Color(34, 197, 94)));
    tableAbsenSaya.getColumn("HADIR").setCellEditor(new TombolAksiEditor(this, "HADIR"));
    tableAbsenSaya.getColumn("IZIN").setCellRenderer(new TombolAksiRenderer(new java.awt.Color(234, 179, 8)));
    tableAbsenSaya.getColumn("IZIN").setCellEditor(new TombolAksiEditor(this, "IZIN"));
    tableAbsenSaya.getColumn("SAKIT").setCellRenderer(new TombolAksiRenderer(new java.awt.Color(220, 38, 38)));
    tableAbsenSaya.getColumn("SAKIT").setCellEditor(new TombolAksiEditor(this, "SAKIT"));

    pageAbsenSaya.add(panelTop, java.awt.BorderLayout.NORTH);
    pageAbsenSaya.add(new javax.swing.JScrollPane(tableAbsenSaya), java.awt.BorderLayout.CENTER);

    panelKonten.add(pageAbsenSaya, "card_absen_saya");
    panelKonten.revalidate();
    panelKonten.repaint();
}

// Renderer tombol
class TombolAksiRenderer extends javax.swing.JButton implements javax.swing.table.TableCellRenderer {
    public TombolAksiRenderer(java.awt.Color warna) {
        setOpaque(true);
        setBackground(warna);
        setForeground(java.awt.Color.WHITE);
    }
    @Override
    public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
            boolean sel, boolean foc, int r, int c) {
        setText(v == null ? "" : v.toString());
        setEnabled(v != null && !"-".equals(v));
        return this;
    }
}

class TombolAksiEditor extends javax.swing.DefaultCellEditor {
    private final javax.swing.JButton button;
    private final String aksi;
    private final DashboardGuruView view;
    private int row;

    public TombolAksiEditor(DashboardGuruView view, String aksi) {
        super(new javax.swing.JCheckBox());
        this.view = view;
        this.aksi = aksi;
        this.button = new javax.swing.JButton(aksi);
        this.button.setForeground(java.awt.Color.WHITE);
    }

    @Override
    public java.awt.Component getTableCellEditorComponent(javax.swing.JTable t, Object v,
            boolean sel, int r, int c) {
        this.row = r;   // ← set row di sini
        button.setText(v == null ? "" : v.toString());
        button.setEnabled(v != null && !"-".equals(v));

        // Hapus listener lama (biar nggak numpuk) lalu pasang baru
        for (java.awt.event.ActionListener al : button.getActionListeners()) {
            button.removeActionListener(al);
        }
        button.addActionListener(e -> {
            try {
                int absensiId = Integer.parseInt(view.tableAbsenSaya.getValueAt(row, 0).toString());
                String tglDB = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());

                if ("HADIR".equals(aksi)) {
                    String err = dao.AbsensiDAO.absenGuruHadir(absensiId, tglDB);
                    if (err != null) javax.swing.JOptionPane.showMessageDialog(view, err, "Info", javax.swing.JOptionPane.WARNING_MESSAGE);
                    else javax.swing.JOptionPane.showMessageDialog(view, "✅ HADIR tercatat!");
                } else {
                    String ket = javax.swing.JOptionPane.showInputDialog(view, "Keterangan " + aksi + ":");
                    if (ket == null) return;
                   String err = dao.AbsensiDAO.absenGuruIzinSakit(absensiId, aksi, ket);
                    if (err != null) javax.swing.JOptionPane.showMessageDialog(view, err, "Info", javax.swing.JOptionPane.WARNING_MESSAGE);
                    else javax.swing.JOptionPane.showMessageDialog(view, "✅ " + aksi + " tercatat!");
                }
                new controller.AbsensiController(view).refreshAbsenSaya();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
            }
        });
        return button;
    }

    @Override public Object getCellEditorValue() { return ""; }
}

// Getter
public javax.swing.JTable getTableAbsenSaya() { return tableAbsenSaya; }
public javax.swing.JPanel getPageAbsenSaya() { return pageAbsenSaya; }

    // GETTER METHODS - ENCAPSULATION
    // [PBO: Encapsulation] Method publik untuk mengakses komponen private
    // (Getter untuk semua komponen yang dibutuhkan Controller)
    
    public javax.swing.JComboBox<String> getCbxMapelGuru() { return cbxMapelGuru; }
    public javax.swing.JTextField getTxtJudulMateri() { return txtJudulMateri; }
    public javax.swing.JComboBox<String> getCbxTipeMateri() { return cbxTipeMateri; }
    public javax.swing.JTextField getTxtNamaFileMateri() { return txtNamaFileMateri; }
    public javax.swing.JButton getBtnBrowseMateri() { return btnBrowseFile; } 
    public javax.swing.JTextField getTxtLinkMateri() { return txtLinkMateri; }
    public javax.swing.JButton getBtnRilisMateri() { return btnRilisMateri; }
    public javax.swing.JTable getTableMateriGuru() { return tblMateriGuru; }
    public javax.swing.JComboBox<String> getCbxPaketMateri() { return cbxPaketMateri; }
    public javax.swing.JButton getBtnEdit() { return btnEdit; }
    public javax.swing.JButton getBtnHapus() { return btnHapus; }
    
    // Tugas
    public javax.swing.JComboBox<String> getCbxPaketTugas() { return cbxPaketTugas1; }
    public javax.swing.JComboBox<String> getCbxMapelTugas() { return cbxMapelTugas; }
    public javax.swing.JTextField getTxtJudulTugas() { return txtJudulTugas; }
    public javax.swing.JComboBox<String> getCbxCaraInputTugas() { return cbxCaraInputTugas; }
    public javax.swing.JTextArea getTxtSoalTugas() { return txtSoalTugas; }
    public javax.swing.JTextField getTxtNamaFileTugas() { return txtNamaFileTugas; }
    public javax.swing.JButton getBtnBrowseTugas() { return btnBrowseTugas; }
    public com.toedter.calendar.JDateChooser getJdDeadline() { return jdDeadline; }
    public javax.swing.JSpinner getJsWaktu() { return jsWaktu; }
    public javax.swing.JButton getBtnTugasEdit() { return btnTugasEdit; }
    public javax.swing.JButton getBtnTugasHapus() { return btnTugasHapus; }
    public javax.swing.JTable getTableTugasGuru() { return tableTugasGuru; }
    public javax.swing.JButton getBtnRilisTugas() { return btnRilisTugas; }
    
    // Ujian
    public javax.swing.JComboBox<String> getCbxPaketUjian() { return cbxPaketUjian; }
    public javax.swing.JComboBox<String> getCbxCaraInputUjian() { return cbxCaraInputUjian; }
    public javax.swing.JSpinner getSpinWaktuUjian() { return spinWaktu; }
    public com.toedter.calendar.JDateChooser getJdTanggalMulai() { return jdTanggalMulai; }
    public com.toedter.calendar.JDateChooser getJdTanggalBerakhir() { return jdTanggalBerakhir; }
    public javax.swing.JButton getBtnRilisUjian() { return btnRilisUjian; }
    public javax.swing.JTable getTableUjian() { return tableUjian; }
    public javax.swing.JToggleButton getBtnUts() { return btnUts; }
    public javax.swing.JToggleButton getBtnUas() { return btnUas; }
    public javax.swing.JPanel getPanelAksiUjian() { return panelAksiUjian; }
    public javax.swing.JTextField getTxtNamaFileUjian() { return txtNamaFileUjian; }
    public javax.swing.JButton getBtnBrowseUjian() { return btnBrowseUjian; }
    public javax.swing.JButton getBtnSetupManualUjian() { return btnSetupManualUjian; }
    public javax.swing.JComboBox<String> getCbxMapelUjian() { return cbxMapelUjian; }
    public javax.swing.JSpinner getSpinWaktuBerakhir() { return spinBerakhir; }
    
    // Absensi
    public javax.swing.JButton getBtnPanggilModalSiswa() { return btnPanggilModalSiswa; }
    public javax.swing.JButton getBtnPanggilModalGuru() { return btnPanggilModalGuru; }
    public javax.swing.JButton getBtnRekapNilai() { return btnRekapNilai; }
    public javax.swing.JTable getTableAbsensiSiswa() { return tableAbsensiSiswa; }
    public javax.swing.JComboBox<String> getCbxFilterPaketGuru() { return cbxFilterPaketGuru; }
    public javax.swing.JComboBox<String> getCbxFilterMapelGuru() { return cbxFilterMapelGuru; }
    
    // Rekap Nilai
    public javax.swing.JComboBox<String> getCbxPilihPaket() { return cbxPilihPaket; }
    public javax.swing.JComboBox<String> getCbxPilihMapel() { return cbxPilihMapel; }
    public javax.swing.JTable getTableRekapNilai() { return tableRekapNilai; }
    public javax.swing.JButton getBtnKirimLaporan() { return btnRilisLaporan; }
    public javax.swing.JButton getBtnRilisLaporan() {
        return btnRilisLaporan;
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        groupJenisUjian = new javax.swing.ButtonGroup();
        panelSidebar = new javax.swing.JPanel();
        lblIconGuru = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblGuru = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        btnDashboard = new javax.swing.JToggleButton();
        btnMateri = new javax.swing.JToggleButton();
        btnTugas = new javax.swing.JToggleButton();
        btnUjian = new javax.swing.JToggleButton();
        btnAbsensi = new javax.swing.JToggleButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        btnRekap = new javax.swing.JToggleButton();
        PanelUtama = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        lblJudulHeader = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        panelKonten = new javax.swing.JPanel();
        pageDashboard = new javax.swing.JPanel();
        panelKotakMateri = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblIconMateri = new javax.swing.JLabel();
        panelKotakTugas = new javax.swing.JPanel();
        lblIconTugas = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        panelKotakUjian = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        lblIconUjian = new javax.swing.JLabel();
        panelKotakAbsen = new javax.swing.JPanel();
        lblIconAbsensi = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        pageMateri = new javax.swing.JPanel();
        panelFormMateri = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cbxMapelGuru = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        txtJudulMateri = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cbxTipeMateri = new javax.swing.JComboBox<>();
        txtNamaFileMateri = new javax.swing.JTextField();
        btnBrowseFile = new javax.swing.JButton();
        txtLinkMateri = new javax.swing.JTextField();
        btnRilisMateri = new javax.swing.JButton();
        cbxPaketMateri = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        btnHapus = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMateriGuru = new javax.swing.JTable();
        pageTugas = new javax.swing.JPanel();
        panelFormTugas = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        cbxMapelTugas = new javax.swing.JComboBox<>();
        txtJudulTugas = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        txtSoalTugas = new javax.swing.JTextArea();
        txtNamaFileTugas = new javax.swing.JTextField();
        btnBrowseTugas = new javax.swing.JButton();
        btnRilisTugas = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        cbxCaraInputTugas = new javax.swing.JComboBox<>();
        jLabel25 = new javax.swing.JLabel();
        cbxPaketTugas1 = new javax.swing.JComboBox<>();
        jdDeadline = new com.toedter.calendar.JDateChooser();
        jsWaktu = jsWaktu = new javax.swing.JSpinner();
        jsWaktu.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.MINUTE));
        jsWaktu.setEditor(new javax.swing.JSpinner.DateEditor(jsWaktu, "HH:mm"));
        btnTugasEdit = new javax.swing.JButton();
        btnTugasHapus = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableTugasGuru = new javax.swing.JTable();
        pageUjian = new javax.swing.JPanel();
        panelTabUjian = new javax.swing.JPanel();
        btnUts = new javax.swing.JToggleButton();
        btnUas = new javax.swing.JToggleButton();
        panelAksiUjian = new javax.swing.JPanel();
        panelFormUjian = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        cbxPaketUjian = new javax.swing.JComboBox<>();
        jLabel21 = new javax.swing.JLabel();
        cbxCaraInputUjian = new javax.swing.JComboBox<>();
        jLabel22 = new javax.swing.JLabel();
        spinWaktu = new javax.swing.JSpinner();
        btnRilisUjian = new javax.swing.JButton();
        txtNamaFileUjian = new javax.swing.JTextField();
        btnBrowseUjian = new javax.swing.JButton();
        btnSetupManualUjian = new javax.swing.JButton();
        cbxMapelUjian = new javax.swing.JComboBox<>();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        spinBerakhir = new javax.swing.JSpinner();
        jdTanggalMulai = new com.toedter.calendar.JDateChooser();
        jdTanggalBerakhir = new com.toedter.calendar.JDateChooser();
        jScrollPane3 = new javax.swing.JScrollPane();
        tableUjian = new javax.swing.JTable();
        pageAbsensi = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        btnPanggilModalSiswa = new javax.swing.JButton();
        btnPanggilModalGuru = new javax.swing.JButton();
        cbxFilterPaketGuru = new javax.swing.JComboBox<>();
        cbxFilterMapelGuru = new javax.swing.JComboBox<>();
        jScrollPane6 = new javax.swing.JScrollPane();
        tableAbsensiSiswa = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        btnRekapNilai = new javax.swing.JButton();
        pageRekapNilai = new javax.swing.JPanel();
        panelFilter = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        cbxPilihPaket = new javax.swing.JComboBox<>();
        jLabel29 = new javax.swing.JLabel();
        cbxPilihMapel = new javax.swing.JComboBox<>();
        jScrollPane4 = new javax.swing.JScrollPane();
        tableRekapNilai = new javax.swing.JTable();
        panelFooter = new javax.swing.JPanel();
        btnRilisLaporan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1280, 720));

        panelSidebar.setBackground(new java.awt.Color(30, 58, 138));
        panelSidebar.setPreferredSize(new java.awt.Dimension(155, 720));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("PKBM ALIMMUTAMAD");

        lblGuru.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblGuru.setForeground(new java.awt.Color(255, 255, 255));
        lblGuru.setText("Guru");

        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDashboardActionPerformed(evt);
            }
        });

        btnMateri.setText("Kelola Materi");
        btnMateri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMateriActionPerformed(evt);
            }
        });

        btnTugas.setText("Kelola Tugas");
        btnTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTugasActionPerformed(evt);
            }
        });

        btnUjian.setText("Kelola Ujian");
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

        btnRekap.setText("Laporan Akhir");
        btnRekap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRekapActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelSidebarLayout = new javax.swing.GroupLayout(panelSidebar);
        panelSidebar.setLayout(panelSidebarLayout);
        panelSidebarLayout.setHorizontalGroup(
            panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSidebarLayout.createSequentialGroup()
                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator2)
                    .addComponent(btnDashboard, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnTugas, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnUjian, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAbsensi, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jSeparator4)
                    .addGroup(panelSidebarLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelSidebarLayout.createSequentialGroup()
                                .addComponent(lblIconGuru)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(panelSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(lblGuru)))
                            .addComponent(jLabel4)
                            .addGroup(panelSidebarLayout.createSequentialGroup()
                                .addGap(25, 25, 25)
                                .addComponent(jLabel2)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(btnMateri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRekap, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                        .addComponent(lblGuru))
                    .addComponent(lblIconGuru))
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
                .addComponent(btnRekap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 316, Short.MAX_VALUE)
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

        panelKotakMateri.setBackground(new java.awt.Color(243, 243, 243));
        panelKotakMateri.setMaximumSize(new java.awt.Dimension(500, 250));
        panelKotakMateri.setMinimumSize(new java.awt.Dimension(500, 250));
        panelKotakMateri.setPreferredSize(new java.awt.Dimension(500, 250));
        panelKotakMateri.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelKotakMateriMouseClicked(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel5.setText("Kelola Materi");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(153, 153, 153));
        jLabel6.setText("<html>Buat daftar tugas baru, <br>tentukan batas waktu pengumpulan, <br>dan periksa berkas jawaban tugas yang dikirim oleh siswa.</html>\n");

        lblIconMateri.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconMateri.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        javax.swing.GroupLayout panelKotakMateriLayout = new javax.swing.GroupLayout(panelKotakMateri);
        panelKotakMateri.setLayout(panelKotakMateriLayout);
        panelKotakMateriLayout.setHorizontalGroup(
            panelKotakMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakMateriLayout.createSequentialGroup()
                .addComponent(lblIconMateri)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKotakMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8))
        );
        panelKotakMateriLayout.setVerticalGroup(
            panelKotakMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakMateriLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(panelKotakMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelKotakMateriLayout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconMateri))
                .addContainerGap(126, Short.MAX_VALUE))
        );

        pageDashboard.add(panelKotakMateri);

        panelKotakTugas.setBackground(new java.awt.Color(243, 243, 243));
        panelKotakTugas.setMaximumSize(new java.awt.Dimension(500, 250));
        panelKotakTugas.setMinimumSize(new java.awt.Dimension(500, 250));
        panelKotakTugas.setPreferredSize(new java.awt.Dimension(500, 250));
        panelKotakTugas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelKotakTugasMouseClicked(evt);
            }
        });

        lblIconTugas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconTugas.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel7.setText("Kelola & Rilis Tugas");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(153, 153, 153));
        jLabel10.setText("<html>Buat daftar tugas baru, <br>tentukan batas waktu pengumpulan, <br>dan periksa berkas jawaban tugas yang dikirim oleh siswa.</html>\n");

        javax.swing.GroupLayout panelKotakTugasLayout = new javax.swing.GroupLayout(panelKotakTugas);
        panelKotakTugas.setLayout(panelKotakTugasLayout);
        panelKotakTugasLayout.setHorizontalGroup(
            panelKotakTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakTugasLayout.createSequentialGroup()
                .addComponent(lblIconTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKotakTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(1, 1, 1))
        );
        panelKotakTugasLayout.setVerticalGroup(
            panelKotakTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakTugasLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(panelKotakTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(lblIconTugas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(126, Short.MAX_VALUE))
        );

        pageDashboard.add(panelKotakTugas);

        panelKotakUjian.setBackground(new java.awt.Color(243, 243, 243));
        panelKotakUjian.setMaximumSize(new java.awt.Dimension(500, 250));
        panelKotakUjian.setMinimumSize(new java.awt.Dimension(500, 250));
        panelKotakUjian.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelKotakUjianMouseClicked(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(153, 153, 153));
        jLabel11.setText("<html>Input soal UTS/UAS tipe essay baru serta lakukan penilaian <br> pada lembar jawaban essay yang telah dikerjakan murid.</html>\n");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel12.setText("Kelola & Koreksi Ujian");

        lblIconUjian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconUjian.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        javax.swing.GroupLayout panelKotakUjianLayout = new javax.swing.GroupLayout(panelKotakUjian);
        panelKotakUjian.setLayout(panelKotakUjianLayout);
        panelKotakUjianLayout.setHorizontalGroup(
            panelKotakUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakUjianLayout.createSequentialGroup()
                .addComponent(lblIconUjian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKotakUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9))
        );
        panelKotakUjianLayout.setVerticalGroup(
            panelKotakUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakUjianLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(panelKotakUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelKotakUjianLayout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconUjian))
                .addContainerGap(151, Short.MAX_VALUE))
        );

        pageDashboard.add(panelKotakUjian);

        panelKotakAbsen.setBackground(new java.awt.Color(243, 243, 243));
        panelKotakAbsen.setMaximumSize(new java.awt.Dimension(500, 250));
        panelKotakAbsen.setMinimumSize(new java.awt.Dimension(500, 250));
        panelKotakAbsen.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelKotakAbsenMouseClicked(evt);
            }
        });

        lblIconAbsensi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconAbsensi.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabel19.setText("Kelola & Buka Absensi");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(153, 153, 153));
        jLabel20.setText("<html>Lakukan presensi harian mengajar,<br> aktifkan gerbang absen kelas, <br>serta pantau rekap kehadiran seluruh murid secara live.</html> ");

        javax.swing.GroupLayout panelKotakAbsenLayout = new javax.swing.GroupLayout(panelKotakAbsen);
        panelKotakAbsen.setLayout(panelKotakAbsenLayout);
        panelKotakAbsenLayout.setHorizontalGroup(
            panelKotakAbsenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakAbsenLayout.createSequentialGroup()
                .addComponent(lblIconAbsensi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKotakAbsenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19)
                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(70, 82, Short.MAX_VALUE))
        );
        panelKotakAbsenLayout.setVerticalGroup(
            panelKotakAbsenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKotakAbsenLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(panelKotakAbsenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelKotakAbsenLayout.createSequentialGroup()
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconAbsensi))
                .addContainerGap(126, Short.MAX_VALUE))
        );

        pageDashboard.add(panelKotakAbsen);

        panelKonten.add(pageDashboard, "card_dashboard");

        pageMateri.setLayout(new java.awt.GridLayout(1, 2));

        panelFormMateri.setBackground(new java.awt.Color(255, 255, 255));
        panelFormMateri.setPreferredSize(new java.awt.Dimension(552, 300));

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setText("Judul Bab / Materi Baru");

        cbxMapelGuru.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Paket --", "Ipa", "Ips", "Bahasa Indonesia", "Matematika", " " }));

        jLabel8.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel8.setText("Pilih Tingkat Paket:");

        jLabel9.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel9.setText("Tipe Sumber Konten:");

        cbxTipeMateri.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Tipe --", "File Dokumen (PDF/Word)", "Link Video (YouTube/Drive)" }));

        txtNamaFileMateri.setEditable(false);

        btnBrowseFile.setText("Cari File...");

        btnRilisMateri.setText("➕ Rilis Modul Materi");
        btnRilisMateri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRilisMateriActionPerformed(evt);
            }
        });

        cbxPaketMateri.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Paket --", "Paket B", "Paket C" }));

        jLabel14.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel14.setText("Pilih Mata Pelajaran:");

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");

        javax.swing.GroupLayout panelFormMateriLayout = new javax.swing.GroupLayout(panelFormMateri);
        panelFormMateri.setLayout(panelFormMateriLayout);
        panelFormMateriLayout.setHorizontalGroup(
            panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormMateriLayout.createSequentialGroup()
                .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelFormMateriLayout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, 631, Short.MAX_VALUE)
                                .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 631, Short.MAX_VALUE)
                                .addComponent(cbxMapelGuru, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtJudulMateri, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(panelFormMateriLayout.createSequentialGroup()
                                        .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(txtLinkMateri, javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelFormMateriLayout.createSequentialGroup()
                                            .addComponent(txtNamaFileMateri, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(btnBrowseFile, javax.swing.GroupLayout.DEFAULT_SIZE, 282, Short.MAX_VALUE))
                                        .addComponent(cbxTipeMateri, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                            .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cbxPaketMateri, javax.swing.GroupLayout.Alignment.LEADING, 0, 500, Short.MAX_VALUE))))
                    .addGroup(panelFormMateriLayout.createSequentialGroup()
                        .addGap(138, 138, 138)
                        .addComponent(btnRilisMateri, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelFormMateriLayout.setVerticalGroup(
            panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormMateriLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxPaketMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel14)
                .addGap(12, 12, 12)
                .addComponent(cbxMapelGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtJudulMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbxTipeMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNamaFileMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBrowseFile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtLinkMateri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnRilisMateri)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelFormMateriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus))
                .addContainerGap(240, Short.MAX_VALUE))
        );

        pageMateri.add(panelFormMateri);

        tblMateriGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Mata Pelajaran", "Judul Bab", "Tingkat Paket", "Tipe Sumber", "Tanggal Rilis"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblMateriGuru);

        pageMateri.add(jScrollPane1);

        panelKonten.add(pageMateri, "card_materi");

        pageTugas.setLayout(new java.awt.GridLayout(1, 2));

        panelFormTugas.setBackground(new java.awt.Color(255, 255, 255));

        jLabel13.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel13.setText("Pilih Mata Pelajaran:");

        cbxMapelTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxMapelTugasActionPerformed(evt);
            }
        });

        jLabel16.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel16.setText("Judul Tugas Baru:");

        jLabel17.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel17.setText("Batas Waktu Pengumpulan (Deadline):");

        txtSoalTugas.setColumns(20);
        txtSoalTugas.setRows(5);
        jScrollPane5.setViewportView(txtSoalTugas);

        txtNamaFileTugas.setEditable(false);

        btnBrowseTugas.setText("Cari File...");

        btnRilisTugas.setText("➕ Rilis Tugas Baru");
        btnRilisTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRilisTugasActionPerformed(evt);
            }
        });

        jLabel18.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel18.setText("Metode Input Soal:");

        cbxCaraInputTugas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Cara --", "Ketik Soal Manual", "Upload Berkas File Saja" }));

        jLabel25.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel25.setText("Pilih Tingkat Paket:");

        cbxPaketTugas1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Paket B", "Paket C" }));
        cbxPaketTugas1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxPaketTugas1ActionPerformed(evt);
            }
        });

        btnTugasEdit.setText("Edit");
        btnTugasEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTugasEditActionPerformed(evt);
            }
        });

        btnTugasHapus.setText("Hapus");

        javax.swing.GroupLayout panelFormTugasLayout = new javax.swing.GroupLayout(panelFormTugas);
        panelFormTugas.setLayout(panelFormTugasLayout);
        panelFormTugasLayout.setHorizontalGroup(
            panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFormTugasLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRilisTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 343, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(88, 88, 88))
            .addGroup(panelFormTugasLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbxPaketTugas1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane5)
                    .addComponent(cbxMapelTugas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtJudulTugas)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbxCaraInputTugas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelFormTugasLayout.createSequentialGroup()
                        .addComponent(txtNamaFileTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBrowseTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelFormTugasLayout.createSequentialGroup()
                        .addComponent(jdDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jsWaktu))
                    .addGroup(panelFormTugasLayout.createSequentialGroup()
                        .addComponent(btnTugasEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTugasHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        panelFormTugasLayout.setVerticalGroup(
            panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormTugasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbxPaketTugas1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxMapelTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtJudulTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxCaraInputTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNamaFileTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBrowseTugas))
                .addGap(18, 18, 18)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jdDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jsWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(btnRilisTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelFormTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTugasEdit)
                    .addComponent(btnTugasHapus))
                .addContainerGap(100, Short.MAX_VALUE))
        );

        pageTugas.add(panelFormTugas);

        tableTugasGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "No", "Tingkat Paket", "Mata Pelajaran", "Judul Tugas", "Deadline"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tableTugasGuru);

        pageTugas.add(jScrollPane2);

        panelKonten.add(pageTugas, "card_tugas");

        pageUjian.setLayout(new java.awt.BorderLayout());

        panelTabUjian.setOpaque(false);
        panelTabUjian.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        groupJenisUjian.add(btnUts);
        btnUts.setSelected(true);
        btnUts.setText("UTS");
        panelTabUjian.add(btnUts);

        groupJenisUjian.add(btnUas);
        btnUas.setText("UAS");
        panelTabUjian.add(btnUas);

        pageUjian.add(panelTabUjian, java.awt.BorderLayout.PAGE_START);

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

        panelFormUjian.setLayout(new java.awt.GridLayout(1, 2));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setText("Metode Input Soal Ujian:");

        cbxPaketUjian.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Paket --", "Paket B", "Paket C" }));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel21.setText("Pilih Mata Pelajaran");

        cbxCaraInputUjian.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Tipe Soal --", "PG (Pilihan Ganda)", "Essay", "Campuran (PG + Essay)" }));

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setText("Waktu & Tanggal Pelaksanaan:");

        spinWaktu.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.MINUTE));
        spinWaktu.setEditor(new javax.swing.JSpinner.DateEditor(spinWaktu, "HH:mm"));

        btnRilisUjian.setText("🚀 Rilis Jadwal Ujian Baru");

        txtNamaFileUjian.setEditable(false);

        btnBrowseUjian.setText("Cari Berkas Bank Soal...");
        btnBrowseUjian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBrowseUjianActionPerformed(evt);
            }
        });

        btnSetupManualUjian.setText("⚙️ Setup Soal & Kunci Manual");

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel26.setText("Pilih Tingkat Paket:");

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel27.setText("Waktu & Tanggal Berakhir:");

        spinBerakhir.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.MINUTE));
        spinBerakhir.setEditor(new javax.swing.JSpinner.DateEditor(spinBerakhir, "HH:mm"));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jdTanggalBerakhir, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(spinBerakhir, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cbxPaketUjian, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cbxCaraInputUjian, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnSetupManualUjian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(txtNamaFileUjian, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnBrowseUjian, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(cbxMapelUjian, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel27, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jdTanggalMulai, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(spinWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(39, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRilisUjian, javax.swing.GroupLayout.PREFERRED_SIZE, 242, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(148, 148, 148))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel26)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxPaketUjian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxMapelUjian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxCaraInputUjian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNamaFileUjian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBrowseUjian))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSetupManualUjian)
                .addGap(18, 18, 18)
                .addComponent(jLabel22)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(spinWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jdTanggalMulai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel27)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jdTanggalBerakhir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spinBerakhir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(btnRilisUjian)
                .addContainerGap(45, Short.MAX_VALUE))
        );

        panelFormUjian.add(jPanel1);

        tableUjian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mata Pelajaran", "Tingkat Paket", "Tanggal / Waktu", "Durasi", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tableUjian);

        panelFormUjian.add(jScrollPane3);

        pageUjian.add(panelFormUjian, java.awt.BorderLayout.CENTER);

        panelKonten.add(pageUjian, "card_ujian");

        pageAbsensi.setLayout(new java.awt.BorderLayout());

        jLabel24.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel24.setText("PANEL UTAMA MANAJEMEN & MONITORING ABSENSI PKBM");
        jPanel2.add(jLabel24);

        pageAbsensi.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel7.setPreferredSize(new java.awt.Dimension(1125, 50));
        jPanel7.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 10));

        btnPanggilModalSiswa.setText("👥 Buka Sesi Absen Murid");
        jPanel7.add(btnPanggilModalSiswa);

        btnPanggilModalGuru.setText("📷 Absen Saya");
        jPanel7.add(btnPanggilModalGuru);

        jPanel7.add(cbxFilterPaketGuru);

        jPanel7.add(cbxFilterMapelGuru);

        jPanel3.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        tableAbsensiSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "NISN", "Nama Siswa", "Tanggal", "Waktu Check - In", "Status Kehadiran", "Nilai"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane6.setViewportView(tableAbsensiSiswa);

        jPanel3.add(jScrollPane6, java.awt.BorderLayout.CENTER);

        pageAbsensi.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel4.setPreferredSize(new java.awt.Dimension(1125, 50));

        btnRekapNilai.setText("🖨️ Sinkronisasi Nilai");
        btnRekapNilai.setPreferredSize(new java.awt.Dimension(1125, 50));
        jPanel4.add(btnRekapNilai);

        pageAbsensi.add(jPanel4, java.awt.BorderLayout.PAGE_END);

        panelKonten.add(pageAbsensi, "card_absensi");

        pageRekapNilai.setLayout(new java.awt.BorderLayout());

        panelFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 10));

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel28.setText("Pilih Tingkat Paket:");
        panelFilter.add(jLabel28);

        panelFilter.add(cbxPilihPaket);

        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel29.setText("Pilih Mata Pelajaran:");
        panelFilter.add(jLabel29);

        panelFilter.add(cbxPilihMapel);

        pageRekapNilai.add(panelFilter, java.awt.BorderLayout.PAGE_START);

        tableRekapNilai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Nama Siswa", "Kehadiran (10%)", "UTS (20%)", "UAS (30%)", "Tugas (40%)", "Total Nilai"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tableRekapNilai);

        pageRekapNilai.add(jScrollPane4, java.awt.BorderLayout.CENTER);

        panelFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnRilisLaporan.setText("🖨️ Kirim Laporan");
        panelFooter.add(btnRilisLaporan);

        pageRekapNilai.add(panelFooter, java.awt.BorderLayout.PAGE_END);

        panelKonten.add(pageRekapNilai, "card_rekap");

        PanelUtama.add(panelKonten, java.awt.BorderLayout.CENTER);

        getContentPane().add(PanelUtama, java.awt.BorderLayout.CENTER);

        setSize(new java.awt.Dimension(1294, 727));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
lblJudulHeader.setText("Dashboard Utama");
    refreshStatistikDashboardGuru();
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_dashboard");
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnMateriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMateriActionPerformed
        lblJudulHeader.setText("Menu Kelola Materi");
        
    // Panggil kartu materi
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_materi");
    }//GEN-LAST:event_btnMateriActionPerformed

    private void btnTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTugasActionPerformed
        lblJudulHeader.setText("Menu Pengelolaan Tugas Siswa");
    
    // Panggil kartu materi
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_tugas");
    }//GEN-LAST:event_btnTugasActionPerformed

    private void btnUjianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUjianActionPerformed
        lblJudulHeader.setText("Menu Pengelolaan Ujian Siswa");
       
    // Panggil kartu ujian
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_ujian");
    }//GEN-LAST:event_btnUjianActionPerformed

    private void btnAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbsensiActionPerformed
       lblJudulHeader.setText("Menu Absensi");
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_absensi");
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

    private void panelKotakMateriMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelKotakMateriMouseClicked
        java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_materi");
        btnMateri.setSelected(true); 
        lblJudulHeader.setText("Menu Pengelolaan Materi");
    }//GEN-LAST:event_panelKotakMateriMouseClicked

    private void panelKotakTugasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelKotakTugasMouseClicked
        java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_tugas");
        btnTugas.setSelected(true); 
        lblJudulHeader.setText("Menu Pengelolaan Tugas Siswa");
    }//GEN-LAST:event_panelKotakTugasMouseClicked

    private void panelKotakUjianMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelKotakUjianMouseClicked
        java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
        cl.show(panelKonten, "card_ujian");
        btnUjian.setSelected(true); 
        lblJudulHeader.setText("Menu Pengelolaan Ujian Siswa");
    }//GEN-LAST:event_panelKotakUjianMouseClicked

    private void panelKotakAbsenMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelKotakAbsenMouseClicked
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_absensi");
    btnAbsensi.setSelected(true);
    lblJudulHeader.setText("Menu Absensi");
    }//GEN-LAST:event_panelKotakAbsenMouseClicked

    private void btnRekapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRekapActionPerformed
        lblJudulHeader.setText("Menu Rekap");
       
   
    java.awt.CardLayout cl = (java.awt.CardLayout) panelKonten.getLayout();
    cl.show(panelKonten, "card_rekap");
    }//GEN-LAST:event_btnRekapActionPerformed

    private void cbxMapelTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxMapelTugasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxMapelTugasActionPerformed

    private void cbxPaketTugas1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxPaketTugas1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxPaketTugas1ActionPerformed

    private void txtDurasiUjianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDurasiUjianActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDurasiUjianActionPerformed

    private void btnBrowseUjianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBrowseUjianActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBrowseUjianActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnRilisMateriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRilisMateriActionPerformed
        
    }//GEN-LAST:event_btnRilisMateriActionPerformed

    private void btnRilisTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRilisTugasActionPerformed
       
    }//GEN-LAST:event_btnRilisTugasActionPerformed

    private void btnTugasEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTugasEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTugasEditActionPerformed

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
                new DashboardGuruView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel PanelUtama;
    private javax.swing.JToggleButton btnAbsensi;
    private javax.swing.JButton btnBrowseFile;
    private javax.swing.JButton btnBrowseTugas;
    private javax.swing.JButton btnBrowseUjian;
    private javax.swing.JToggleButton btnDashboard;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JToggleButton btnMateri;
    private javax.swing.JButton btnPanggilModalGuru;
    private javax.swing.JButton btnPanggilModalSiswa;
    private javax.swing.JToggleButton btnRekap;
    private javax.swing.JButton btnRekapNilai;
    private javax.swing.JButton btnRilisLaporan;
    private javax.swing.JButton btnRilisMateri;
    private javax.swing.JButton btnRilisTugas;
    private javax.swing.JButton btnRilisUjian;
    private javax.swing.JButton btnSetupManualUjian;
    private javax.swing.JToggleButton btnTugas;
    private javax.swing.JButton btnTugasEdit;
    private javax.swing.JButton btnTugasHapus;
    public javax.swing.JToggleButton btnUas;
    private javax.swing.JToggleButton btnUjian;
    public javax.swing.JToggleButton btnUts;
    private javax.swing.JComboBox<String> cbxCaraInputTugas;
    private javax.swing.JComboBox<String> cbxCaraInputUjian;
    private javax.swing.JComboBox<String> cbxFilterMapelGuru;
    private javax.swing.JComboBox<String> cbxFilterPaketGuru;
    private javax.swing.JComboBox<String> cbxMapelGuru;
    private javax.swing.JComboBox<String> cbxMapelTugas;
    private javax.swing.JComboBox<String> cbxMapelUjian;
    private javax.swing.JComboBox<String> cbxPaketMateri;
    private javax.swing.JComboBox<String> cbxPaketTugas1;
    private javax.swing.JComboBox<String> cbxPaketUjian;
    private javax.swing.JComboBox<String> cbxPilihMapel;
    private javax.swing.JComboBox<String> cbxPilihPaket;
    private javax.swing.JComboBox<String> cbxTipeMateri;
    private javax.swing.ButtonGroup groupJenisUjian;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator4;
    private com.toedter.calendar.JDateChooser jdDeadline;
    private com.toedter.calendar.JDateChooser jdTanggalBerakhir;
    private com.toedter.calendar.JDateChooser jdTanggalMulai;
    private javax.swing.JSpinner jsWaktu;
    private javax.swing.JLabel lblGuru;
    private javax.swing.JLabel lblIconAbsensi;
    private javax.swing.JLabel lblIconGuru;
    private javax.swing.JLabel lblIconMateri;
    private javax.swing.JLabel lblIconTugas;
    private javax.swing.JLabel lblIconUjian;
    public javax.swing.JLabel lblJudulHeader;
    private javax.swing.JPanel pageAbsensi;
    private javax.swing.JPanel pageDashboard;
    private javax.swing.JPanel pageMateri;
    private javax.swing.JPanel pageRekapNilai;
    private javax.swing.JPanel pageTugas;
    private javax.swing.JPanel pageUjian;
    public javax.swing.JPanel panelAksiUjian;
    private javax.swing.JPanel panelFilter;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelFormMateri;
    private javax.swing.JPanel panelFormTugas;
    private javax.swing.JPanel panelFormUjian;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelKotakAbsen;
    private javax.swing.JPanel panelKotakMateri;
    private javax.swing.JPanel panelKotakTugas;
    private javax.swing.JPanel panelKotakUjian;
    private javax.swing.JPanel panelSidebar;
    private javax.swing.JPanel panelTabUjian;
    public javax.swing.JSpinner spinBerakhir;
    public javax.swing.JSpinner spinWaktu;
    private javax.swing.JTable tableAbsensiSiswa;
    private javax.swing.JTable tableRekapNilai;
    private javax.swing.JTable tableTugasGuru;
    private javax.swing.JTable tableUjian;
    private javax.swing.JTable tblMateriGuru;
    private javax.swing.JTextField txtJudulMateri;
    private javax.swing.JTextField txtJudulTugas;
    private javax.swing.JTextField txtLinkMateri;
    private javax.swing.JTextField txtNamaFileMateri;
    private javax.swing.JTextField txtNamaFileTugas;
    private javax.swing.JTextField txtNamaFileUjian;
    private javax.swing.JTextArea txtSoalTugas;
    // End of variables declaration//GEN-END:variables
   
    private javax.swing.JButton btnProfil;
}
