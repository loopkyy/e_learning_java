package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GrafikGuruPanel extends JPanel {

    private int materi = 0;
    private int tugas = 0;
    private int ujian = 0;
    private int siswaHadir = 0;
    private int totalSiswaAbsen = 0;

    private double animFactor = 0.0;
    private Timer timer;

    public GrafikGuruPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(1000, 270));
    }

    public void setStatistikData(int materi, int tugas, int ujian, int hadir, int totalAbsen) {
        this.materi = materi;
        this.tugas = tugas;
        this.ujian = ujian;
        this.siswaHadir = hadir;
        this.totalSiswaAbsen = totalAbsen;
        mulaiAnimasi();
    }

    private void mulaiAnimasi() {
        animFactor = 0.0;
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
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

        // 1. Background Kartu Putih + Border
        RoundRectangle2D bg = new RoundRectangle2D.Float(2, 2, w - 4, h - 4, arc, arc);
        g2.setColor(Color.WHITE);
        g2.fill(bg);
        g2.setColor(new Color(226, 232, 240));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(bg);

        // 2. Header Grafik
        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.drawString("Statistik Aktivitas Pengajaran & Kehadiran Kelas", 28, 36);

        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.drawString("Ringkasan materi dirilis, tugas siswa, jadwal ujian aktif, dan tingkat kehadiran siswa hari ini", 28, 56);

        // 3. Area Bar Chart 2D
        int chartX = 40;
        int chartY = 85;
        int chartW = w - 80;
        int chartH = h - 135;

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i <= 4; i++) {
            int gy = chartY + (chartH * i / 4);
            g2.setColor(new Color(241, 245, 249));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(chartX + 35, gy, chartX + chartW, gy);

            g2.setColor(new Color(148, 163, 184));
            g2.drawString((100 - i * 25) + "%", chartX, gy + 4);
        }

        int totalKonten = materi + tugas + ujian;
        double pctMateri = totalKonten > 0 ? (double) materi / totalKonten : 0;
        double pctTugas  = totalKonten > 0 ? (double) tugas / totalKonten : 0;
        double pctUjian  = totalKonten > 0 ? (double) ujian / totalKonten : 0;
        double pctAbsen  = totalSiswaAbsen > 0 ? (double) siswaHadir / totalSiswaAbsen : 0;

        String[] labels = {
            "Materi (" + materi + ")",
            "Tugas (" + tugas + ")",
            "Ujian (" + ujian + ")",
            "Siswa Hadir (" + siswaHadir + "/" + totalSiswaAbsen + ")"
        };
        double[] values = { pctMateri, pctTugas, pctUjian, pctAbsen };
        Color[] colorsTop = {
            new Color(59, 130, 246),
            new Color(249, 115, 22),
            new Color(139, 92, 246),
            new Color(16, 185, 129)
        };
        Color[] colorsBottom = {
            new Color(29, 78, 216),
            new Color(194, 65, 12),
            new Color(109, 40, 217),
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

            // Track background bar
            g2.setColor(new Color(248, 250, 252));
            g2.fillRoundRect(bx, chartY, barW, chartH, 14, 14);

            // Isi bar bergradasi
            if (barH > 0) {
                GradientPaint gp = new GradientPaint(bx, by, colorsTop[i], bx, chartY + chartH, colorsBottom[i]);
                g2.setPaint(gp);
                g2.fillRoundRect(bx, by, barW, barH, 14, 14);
            }

            // Label persentase di atas bar
            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String teksPersen = String.format("%.0f%%", values[i] * 100);
            FontMetrics fmP = g2.getFontMetrics();
            g2.drawString(teksPersen, bx + (barW - fmP.stringWidth(teksPersen)) / 2, Math.max(chartY - 6, by - 8));

            // Label kategori di bawah bar
            g2.setColor(new Color(71, 85, 105));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fmL = g2.getFontMetrics();
            g2.drawString(labels[i], bx + (barW - fmL.stringWidth(labels[i])) / 2, chartY + chartH + 22);
        }

        g2.dispose();
    }
}