package view;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class GrafikStatistik2D extends JPanel {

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

        // Hitung persentase tiap kategori agar skalanya seragam (0 - 100%)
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