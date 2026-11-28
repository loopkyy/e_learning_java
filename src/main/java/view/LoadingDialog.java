package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

public class LoadingDialog extends JDialog {

    private final String pesan;
    private final Timer timerAnimasi;
    private float sudut = 0f;

    public LoadingDialog(Frame parent, String pesan) {
        super(parent, "Memproses...", true);
        this.pesan = pesan;

        setUndecorated(true);
        setSize(320, 160);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0)); // transparan
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // background rounded + shadow
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 20, 20);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);

                // ==== SPINNER JAVA 2D ====
                int cx = getWidth() / 2;
                int cy = 55;
                int r = 22;

                // track
                g2.setColor(new Color(229, 231, 235));
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 0, 360, Arc2D.OPEN));

                // arc berputar
                g2.setColor(new Color(16, 185, 129));
                g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2,
                        sudut, 100, Arc2D.OPEN));

                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblPesan = new JLabel(pesan, SwingConstants.CENTER);
        lblPesan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPesan.setForeground(new Color(31, 41, 55));
        lblPesan.setBorder(BorderFactory.createEmptyBorder(80, 0, 10, 0));

        panel.add(lblPesan, BorderLayout.CENTER);
        setContentPane(panel);

        // animasi spinner
        timerAnimasi = new Timer(30, e -> {
            sudut = (sudut + 12f) % 360f;
            repaint();
        });
        timerAnimasi.start();
    }

    @Override
    public void dispose() {
        if (timerAnimasi != null) timerAnimasi.stop();
        super.dispose();
    }
}