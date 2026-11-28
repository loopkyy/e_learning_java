package view;

import java.util.List;
import javax.swing.Timer;
import javax.swing.JOptionPane;
import java.util.Arrays;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JFrame;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class ModalUjianView extends javax.swing.JDialog { 

    // ATRIBUT
    private List<String[]> listPaketSoal;  
    private int indeksSoalAktif = 0;         
    private String[] jawabanSiswaPerNomor;   
    
    private javax.swing.JButton btnPrevSoal;
    private javax.swing.JButton btnNextSoal;
    private Timer timerUjianSiswa;           
    private int sisaDetikUjian;
    private javax.swing.JLabel lblTimerSiswa;
    private javax.swing.JTextArea txtJawabanEssay;
    private boolean isEssayMode = false;
    private String[] jawabanEssayPerNomor;
    private javax.swing.JLabel lblNomorSoal;

    // BARU: field UjianModel untuk cek tanggal tutup
    private model.UjianModel ujian;

    // KONSTRUKTOR — tambah parameter UjianModel
    public ModalUjianView(java.awt.Frame parent, boolean modal, String mapelTerpilih, 
                          List<String[]> dataListSoal, String durasiMenitStr,
                          model.UjianModel ujian) {
        super(parent, modal);
        this.ujian = ujian;
        initComponents();
        this.setLocationRelativeTo(parent);
        this.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        System.out.println("\n=== MODAL UJIAN DIBUKA ===");
        System.out.println("Mapel: " + mapelTerpilih);
        System.out.println("Jumlah soal: " + dataListSoal.size());
        System.out.println("Tanggal tutup: " + ujian.getTanggalTutup());

        this.listPaketSoal = dataListSoal;
        this.jawabanSiswaPerNomor = new String[listPaketSoal.size()];
        this.jawabanEssayPerNomor = new String[listPaketSoal.size()];
        Arrays.fill(this.jawabanSiswaPerNomor, "");
        Arrays.fill(this.jawabanEssayPerNomor, "");

        jLabel1.setText("✍️ Lembar Ujian: " + mapelTerpilih);

        rbA.setVisible(false);
        rbB.setVisible(false);
        rbC.setVisible(false);
        rbD.setVisible(false);

        rakitKomponenOtomatisLive();
        tampilkanButirSoalAktif();
        inisialisasiHitungMundurLive(durasiMenitStr);
    }

    // Konstruktor dummy untuk NetBeans
    private ModalUjianView(JFrame jFrame, boolean b) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private void inisialisasiHitungMundurLive(String durasiStr) {
        try {
            int menitAsli = Integer.parseInt(durasiStr.replaceAll("[^0-9]", "").trim());
            this.sisaDetikUjian = menitAsli * 60;
        } catch (Exception e) { 
            this.sisaDetikUjian = 30 * 60;
        }

        timerUjianSiswa = new Timer(1000, e -> {
            sisaDetikUjian--;

            // ========== AUTO-CLOSE: cek waktu tutup dari UjianModel ==========
            if (ujian != null && new java.util.Date().after(ujian.getTanggalTutup())) {
                timerUjianSiswa.stop();
                kunciSemuaInput();
                JOptionPane.showMessageDialog(this,
                    "🔒 WAKTU UJIAN TELAH HABIS!\n\n" +
                    "Jawaban Anda akan dikirim otomatis.");
                triggerSubmitOtomatis();
                return;
            }
            // ===================================================================

            if (lblTimerSiswa != null) {
                int jam = sisaDetikUjian / 3600;
                int menit = (sisaDetikUjian % 3600) / 60;
                int detik = sisaDetikUjian % 60;
                lblTimerSiswa.setText(String.format("⏱️ Sisa Waktu: %02d:%02d:%02d", jam, menit, detik));

                if (sisaDetikUjian == 300) {
                    JOptionPane.showMessageDialog(this, "⏰ Peringatan! Waktu tersisa 5 menit lagi!");
                }
            }

            if (sisaDetikUjian <= 0) {
                timerUjianSiswa.stop();
                kunciSemuaInput();
                JOptionPane.showMessageDialog(this, "⛔ Waktu habis! Jawaban akan dikirim otomatis.");
                triggerSubmitOtomatis();
            }
        });
        timerUjianSiswa.start();
    }
    
    private void rakitKomponenOtomatisLive() {
        panelHeader.setLayout(new FlowLayout(FlowLayout.RIGHT));
        lblTimerSiswa = new javax.swing.JLabel("⏱️ Sisa Waktu: --:--:-- ");
        lblTimerSiswa.setFont(new Font("SansSerif", 1, 16));
        lblTimerSiswa.setForeground(Color.RED);
        panelHeader.add(lblTimerSiswa);

        btnPrevSoal = new javax.swing.JButton("⬅️ Sebelumnya");
        btnNextSoal = new javax.swing.JButton("➡️ Berikutnya");
        
        btnNextSoal.addActionListener(e -> {
            simpanJawabanSaatIni();
            if (indeksSoalAktif < listPaketSoal.size() - 1) {
                indeksSoalAktif++;
                tampilkanButirSoalAktif();
            }
        });
        
        btnPrevSoal.addActionListener(e -> {
            simpanJawabanSaatIni();
            if (indeksSoalAktif > 0) {
                indeksSoalAktif--;
                tampilkanButirSoalAktif();
            }
        });

        panelFooter.add(btnPrevSoal); 
        panelFooter.add(btnNextSoal);
        
        lblNomorSoal = new javax.swing.JLabel("Soal 1 / 1");
        lblNomorSoal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblNomorSoal.setForeground(Color.GRAY);
        panelFooter.add(lblNomorSoal);
    }
    
    private void simpanJawabanSaatIni() {
        if (isEssayMode) {
            if (txtJawabanEssay != null) {
                jawabanEssayPerNomor[indeksSoalAktif] = txtJawabanEssay.getText();
                jawabanSiswaPerNomor[indeksSoalAktif] = txtJawabanEssay.getText();
            }
        } else {
            if (rbA.isSelected()) jawabanSiswaPerNomor[indeksSoalAktif] = "A";
            else if (rbB.isSelected()) jawabanSiswaPerNomor[indeksSoalAktif] = "B";
            else if (rbC.isSelected()) jawabanSiswaPerNomor[indeksSoalAktif] = "C";
            else if (rbD.isSelected()) jawabanSiswaPerNomor[indeksSoalAktif] = "D";
        }
    }
    
    private boolean isEssaySoal(String[] soal) {
        boolean hasPilihan = (soal.length > 1 && soal[1] != null && !soal[1].isEmpty()) ||
                             (soal.length > 2 && soal[2] != null && !soal[2].isEmpty()) ||
                             (soal.length > 3 && soal[3] != null && !soal[3].isEmpty()) ||
                             (soal.length > 4 && soal[4] != null && !soal[4].isEmpty());
        return !hasPilihan;
    }
    
    private void tampilkanButirSoalAktif() {
        String[] soal = listPaketSoal.get(indeksSoalAktif);
        isEssayMode = isEssaySoal(soal);
        
        String soalText = "SOAL NO " + (indeksSoalAktif + 1) + " DARI " + listPaketSoal.size() + "\n\n";
        soalText += soal[0];
        txtSoalSiswa.setText(soalText);
        
        jPanel1.removeAll();
        jPanel1.setLayout(new BoxLayout(jPanel1, BoxLayout.Y_AXIS));
        
        if (isEssayMode) {
            rbA.setVisible(false); rbB.setVisible(false); rbC.setVisible(false); rbD.setVisible(false);
            
            txtJawabanEssay = new JTextArea(8, 50);
            txtJawabanEssay.setLineWrap(true);
            txtJawabanEssay.setWrapStyleWord(true);
            txtJawabanEssay.setFont(new Font("SansSerif", Font.PLAIN, 13));
            txtJawabanEssay.setBorder(BorderFactory.createTitledBorder("✏️ Tulis Jawaban Essay Anda di sini"));
            
            if (jawabanEssayPerNomor[indeksSoalAktif] != null && !jawabanEssayPerNomor[indeksSoalAktif].isEmpty()) {
                txtJawabanEssay.setText(jawabanEssayPerNomor[indeksSoalAktif]);
            }
            
            JScrollPane scrollEssay = new JScrollPane(txtJawabanEssay);
            scrollEssay.setPreferredSize(new Dimension(500, 200));
            jPanel1.add(scrollEssay);
            
            JLabel lblPetunjuk = new JLabel("💡 Tulis jawaban dengan jelas dan lengkap");
            lblPetunjuk.setFont(new Font("SansSerif", Font.ITALIC, 11));
            lblPetunjuk.setForeground(Color.GRAY);
            jPanel1.add(Box.createVerticalStrut(5));
            jPanel1.add(lblPetunjuk);
            
        } else {
            rbA.setVisible(true); rbB.setVisible(true); rbC.setVisible(true); rbD.setVisible(true);
            
            rbA.setText("A. " + (soal.length > 1 ? soal[1].replace("A. ", "").replace("A.", "") : ""));
            rbB.setText("B. " + (soal.length > 2 ? soal[2].replace("B. ", "").replace("B.", "") : ""));
            rbC.setText("C. " + (soal.length > 3 ? soal[3].replace("C. ", "").replace("C.", "") : ""));
            rbD.setText("D. " + (soal.length > 4 ? soal[4].replace("D. ", "").replace("D.", "") : ""));
            
            groupJawabanSiswa.clearSelection();
            
            String jwb = jawabanSiswaPerNomor[indeksSoalAktif];
            if (jwb.equals("A")) rbA.setSelected(true);
            else if (jwb.equals("B")) rbB.setSelected(true);
            else if (jwb.equals("C")) rbC.setSelected(true);
            else if (jwb.equals("D")) rbD.setSelected(true);
            
            jPanel1.add(rbA);
            jPanel1.add(Box.createVerticalStrut(5));
            jPanel1.add(rbB);
            jPanel1.add(Box.createVerticalStrut(5));
            jPanel1.add(rbC);
            jPanel1.add(Box.createVerticalStrut(5));
            jPanel1.add(rbD);
        }
        
        btnPrevSoal.setEnabled(indeksSoalAktif > 0);
        btnNextSoal.setEnabled(indeksSoalAktif < listPaketSoal.size() - 1);
        
        if (lblNomorSoal != null) {
            lblNomorSoal.setText("Soal " + (indeksSoalAktif + 1) + " / " + listPaketSoal.size() + 
                                 " (" + (isEssayMode ? "ESSAY" : "PILIHAN GANDA") + ")");
        }
        
        jPanel1.revalidate();
        jPanel1.repaint();
    }
    
    public void kunciSemuaInput() {
        rbA.setEnabled(false); rbB.setEnabled(false); rbC.setEnabled(false); rbD.setEnabled(false);
        btnPrevSoal.setEnabled(false); btnNextSoal.setEnabled(false); btnKirimJawaban.setEnabled(false);
        if (txtJawabanEssay != null) txtJawabanEssay.setEnabled(false);
    }
    
    public void triggerSubmitOtomatis() {
        simpanJawabanSaatIni();
        for (java.awt.event.ActionListener al : btnKirimJawaban.getActionListeners()) {
            al.actionPerformed(new java.awt.event.ActionEvent(
                btnKirimJawaban, 
                java.awt.event.ActionEvent.ACTION_PERFORMED, 
                "AutoSubmit"
            ));
        }
    }
    
    public int getSisaDetikUjian() { return this.sisaDetikUjian; }
    public void matikanMesinTimer() { if (timerUjianSiswa != null) timerUjianSiswa.stop(); }
    public java.util.List<String> getJawabanSiswa() {
        simpanJawabanSaatIni();
        return java.util.Arrays.asList(jawabanSiswaPerNomor);
    }
    public boolean isEssayMode() { return isEssayMode; }
    public javax.swing.JTextArea getTxtJawabanEssay() { return txtJawabanEssay; }
    public javax.swing.JButton getBtnKirimJawaban() { return btnKirimJawaban; }
    public javax.swing.JButton getBtnPrevSoal() { return btnPrevSoal; }
    public javax.swing.JButton getBtnNextSoal() { return btnNextSoal; }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        groupJawabanSiswa = new javax.swing.ButtonGroup();
        panelHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtSoalSiswa = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        rbA = new javax.swing.JRadioButton();
        rbB = new javax.swing.JRadioButton();
        rbC = new javax.swing.JRadioButton();
        rbD = new javax.swing.JRadioButton();
        panelFooter = new javax.swing.JPanel();
        btnKirimJawaban = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Lembar Pengerjaan Ujian Pilihan Ganda");
        setMinimumSize(new java.awt.Dimension(800, 600));
        setModal(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setText("LEMBAR JAWABAN SISWA");
        panelHeader.add(jLabel1);

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        panelUtama.setLayout(new java.awt.GridLayout(2, 0));

        txtSoalSiswa.setEditable(false);
        txtSoalSiswa.setColumns(20);
        txtSoalSiswa.setLineWrap(true);
        txtSoalSiswa.setRows(5);
        txtSoalSiswa.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtSoalSiswa);

        panelUtama.add(jScrollPane1);

        jPanel1.setPreferredSize(new java.awt.Dimension(600, 250));

        groupJawabanSiswa.add(rbA);
        rbA.setText("A");

        groupJawabanSiswa.add(rbB);
        rbB.setText("B");

        groupJawabanSiswa.add(rbC);
        rbC.setText("C");

        groupJawabanSiswa.add(rbD);
        rbD.setText("D");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rbD)
                    .addComponent(rbC)
                    .addComponent(rbB)
                    .addComponent(rbA))
                .addContainerGap(545, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(rbA)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(rbB)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(rbC)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(rbD)
                .addContainerGap(180, Short.MAX_VALUE))
        );

        panelUtama.add(jPanel1);

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        panelFooter.setPreferredSize(new java.awt.Dimension(85, 50));

        btnKirimJawaban.setBackground(new java.awt.Color(16, 185, 129));
        btnKirimJawaban.setText("KIRIM JAWABAN");
        panelFooter.add(btnKirimJawaban);

        getContentPane().add(panelFooter, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/Guruial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ModalUjianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ModalUjianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ModalUjianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ModalUjianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                ModalUjianView dialog = new ModalUjianView(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKirimJawaban;
    private javax.swing.ButtonGroup groupJawabanSiswa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JRadioButton rbA;
    private javax.swing.JRadioButton rbB;
    private javax.swing.JRadioButton rbC;
    private javax.swing.JRadioButton rbD;
    private javax.swing.JTextArea txtSoalSiswa;
    // End of variables declaration//GEN-END:variables
}