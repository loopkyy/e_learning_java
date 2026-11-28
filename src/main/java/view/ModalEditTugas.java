package view;

import javax.swing.*;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;
import model.TugasModel;

public class ModalEditTugas extends JDialog {

    private TugasModel tugas;
    private boolean saved = false;

    private JTextField txtJudul;
    private JTextField txtDeadline;
    private JTextArea txtSoal;

    public ModalEditTugas(Frame parent, boolean modal, TugasModel tugas) {
        super(parent, modal);
        this.tugas = tugas;
        setTitle("Edit Tugas");
        setSize(600, 580);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(234, 179, 8));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel lblTitle = new JLabel("✏️ Edit Tugas");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        panelHeader.add(lblTitle, BorderLayout.WEST);
        add(panelHeader, BorderLayout.NORTH);

        // Form
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Paket (readonly)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(new JLabel("Paket:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtPaket = new JTextField(tugas.getPaket());
        txtPaket.setEditable(false);
        txtPaket.setBackground(new Color(241, 245, 249));
        panelForm.add(txtPaket, gbc);

        // Mapel (readonly)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(new JLabel("Mata Pelajaran:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtMapel = new JTextField(tugas.getMapel());
        txtMapel.setEditable(false);
        txtMapel.setBackground(new Color(241, 245, 249));
        panelForm.add(txtMapel, gbc);

        // Tipe (readonly)
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(new JLabel("Tipe Tugas:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtTipe = new JTextField(tugas.getTipeTugas());
        txtTipe.setEditable(false);
        txtTipe.setBackground(new Color(241, 245, 249));
        panelForm.add(txtTipe, gbc);

        // Judul (editable)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panelForm.add(new JLabel("Judul Tugas:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtJudul = new JTextField(tugas.getJudulTugas());
        panelForm.add(txtJudul, gbc);

        // Deadline (editable)
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panelForm.add(new JLabel("Deadline:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDeadline = new JTextField(tugas.getDeadline());
        panelForm.add(txtDeadline, gbc);

        // Info
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        JLabel lblInfo = new JLabel("Format: EEEE, dd MMMM yyyy · HH:mm 'WIB' (contoh: Senin, 15 November 2026 · 15:30 WIB)");
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(100, 116, 139));
        panelForm.add(lblInfo, gbc);
        gbc.gridwidth = 1;

        // Soal (readonly)
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        panelForm.add(new JLabel("Soal:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtSoal = new JTextArea(tugas.getSoalDetail(), 8, 30);
        txtSoal.setLineWrap(true);
        txtSoal.setWrapStyleWord(true);
        txtSoal.setEditable(false);
        txtSoal.setBackground(new Color(241, 245, 249));
        JScrollPane scrollSoal = new JScrollPane(txtSoal);
        panelForm.add(scrollSoal, gbc);

        add(new JScrollPane(panelForm), BorderLayout.CENTER);

        // Footer
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panelFooter.setBackground(Color.WHITE);
        panelFooter.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        JButton btnBatal = new JButton("❌ Batal");
        btnBatal.addActionListener(e -> dispose());

        JButton btnSimpan = new JButton("💾 Simpan");
        btnSimpan.setBackground(new Color(34, 197, 94));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSimpan.addActionListener(e -> simpanPerubahan());

        panelFooter.add(btnBatal);
        panelFooter.add(btnSimpan);
        add(panelFooter, BorderLayout.SOUTH);
    }

    private void simpanPerubahan() {
        String judulBaru = txtJudul.getText().trim();
        if (judulBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tugas tidak boleh kosong!");
            return;
        }

        String deadlineBaru = txtDeadline.getText().trim();
        if (deadlineBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Deadline tidak boleh kosong!");
            return;
        }

        // Validasi format deadline
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));
            sdf.setLenient(false);
            sdf.parse(deadlineBaru);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Format deadline salah!\n\n" +
                "Format yang benar: EEEE, dd MMMM yyyy · HH:mm 'WIB'\n" +
                "Contoh: Senin, 15 November 2026 · 15:30 WIB",
                "Format Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tugas.setJudulTugas(judulBaru);
        tugas.setDeadline(deadlineBaru);

        saved = true;
        dispose();
    }

    public boolean isSaved() { return saved; }
    public TugasModel getTugas() { return tugas; }
}