package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Komponen Statistik Dashboard murni Java 2D (Graphics2D)
 * Dilengkapi Donut Ring, Progress Bar, Semi-Circle Gauge, Split Comparison Bar,
 * dan animasi transisi mulus.
 */
public class StatCard extends JPanel {

    public enum Tipe { SISWA, GURU, NILAI, GENERIC, TUGAS }

    private final Tipe tipe;
    private final String judul;
    private String nilaiUtama = "-";
    private String nilaiSekunder = "";
    private double targetProgress = 0;
    private double currentProgress = 0;
    private final Color accentColor;
    private Timer animTimer;

    public StatCard(String judul, Tipe tipe, Color accentColor) {
        this.judul = judul;
        this.tipe = tipe;
        this.accentColor = accentColor;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 170));
        setMinimumSize(new Dimension(240, 150));
        setLayout(null);
    }

    public void setData(String utama, String sekunder, double progress) {
        SwingUtilities.invokeLater(() -> {
            this.nilaiUtama = utama;
            this.nilaiSekunder = sekunder;
            this.targetProgress = Math.max(0, Math.min(1, progress));
            mulaiAnimasi();
        });
    }

    public void setNilaiUtama(String v) { setData(v, nilaiSekunder, targetProgress); }
    public void setNilaiSekunder(String v) { setData(nilaiUtama, v, targetProgress); }
    public void setProgress(double p) { setData(nilaiUtama, nilaiSekunder, p); }

    private void mulaiAnimasi() {
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(16, e -> {
            double selisih = targetProgress - currentProgress;
            if (Math.abs(selisih) < 0.005) {
                currentProgress = targetProgress;
                ((Timer) e.getSource()).stop();
            } else {
                currentProgress += selisih * 0.18;
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int pad = 4;
        int arc = 22;

        // 1. Drop Shadow halus bertingkat
        for (int i = 5; i >= 1; i--) {
            g2.setColor(new Color(15, 23, 42, 4));
            g2.fillRoundRect(pad + i / 2, pad + i, w - pad * 2 - i, h - pad * 2 - i, arc, arc);
        }

        // 2. Card Background
        RoundRectangle2D card = new RoundRectangle2D.Float(pad, pad, w - pad * 2, h - pad * 2, arc, arc);
        g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, h, new Color(248, 250, 252)));
        g2.fill(card);

        // 3. Border tipis
        g2.setColor(new Color(226, 232, 240));
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(card);

        // 4. Accent Strip kiri
        g2.setColor(accentColor);
        g2.fillRoundRect(pad + 2, pad + 20, 5, h - 40 - pad, 5, 5);

        // 5. Ikon Badge kiri atas
        int iconSize = 42;
        int iconX = 22;
        int iconY = 18;
        paintIconCircle(g2, iconX, iconY, iconSize);

        // 6. Judul Kartu
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fmJudul = g2.getFontMetrics();
        g2.drawString(judul, iconX + iconSize + 12,
                iconY + iconSize / 2 + fmJudul.getAscent() / 2 - 2);

        // 7. Nilai Utama
        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
        FontMetrics fmUtama = g2.getFontMetrics();
        int nilaiY = iconY + iconSize + fmUtama.getAscent() + 12;
        g2.drawString(nilaiUtama, 22, nilaiY);

        // 8. Keterangan Sekunder
        if (nilaiSekunder != null && !nilaiSekunder.isEmpty()) {
            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            FontMetrics fmSek = g2.getFontMetrics();
            g2.drawString(nilaiSekunder, 22, nilaiY + fmSek.getHeight() + 4);
        }

        // 9. Grafik Statistik Java 2D sesuai tipe
        switch (tipe) {
            case SISWA   -> paintDonutRing(g2, w - 102, h / 2 - 36, 76);
            case GURU    -> paintProgressBar(g2, w, h, "Hadir");
            case TUGAS   -> paintProgressBar(g2, w, h, "Selesai");
            case NILAI   -> paintSemiCircleGauge(g2, w - 135, h - 92, 110);
            case GENERIC -> paintSplitComparisonBar(g2, w, h);
        }

        g2.dispose();
    }

    private void paintIconCircle(Graphics2D g2, int x, int y, int size) {
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 35));
        g2.fillOval(x - 4, y - 4, size + 8, size + 8);

        GradientPaint gp = new GradientPaint(x, y, accentColor.brighter(), x + size, y + size, accentColor.darker());
        g2.setPaint(gp);
        g2.fillOval(x, y, size, size);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size / 2;
        int cy = y + size / 2;

        switch (tipe) {
            case SISWA -> {
                g2.drawOval(cx - 5, cy - 9, 10, 10);
                g2.drawArc(cx - 10, cy + 1, 20, 16, 0, 180);
            }
            case GURU -> {
                g2.drawRect(cx - 10, cy - 8, 20, 13);
                g2.drawLine(cx - 7, cy + 9, cx + 7, cy + 9);
                g2.drawLine(cx, cy + 5, cx, cy + 9);
            }
            case TUGAS -> {
                // Ikon dokumen tugas mini
                g2.drawRoundRect(cx - 7, cy - 9, 14, 18, 3, 3);
                g2.drawLine(cx - 4, cy - 3, cx + 4, cy - 3);
                g2.drawLine(cx - 4, cy + 2, cx + 4, cy + 2);
            }
            case NILAI -> drawStar(g2, cx, cy, 10, 5);
            case GENERIC -> {
                // Ikon bar chart mini
                g2.drawLine(cx - 7, cy + 7, cx - 7, cy);
                g2.drawLine(cx, cy + 7, cx, cy - 7);
                g2.drawLine(cx + 7, cy + 7, cx + 7, cy - 3);
            }
        }
    }

    private void drawStar(Graphics2D g2, int cx, int cy, int r, int n) {
        Path2D.Double path = new Path2D.Double();
        for (int i = 0; i < n * 2; i++) {
            double rad = Math.PI * i / n - Math.PI / 2;
            double rr = (i % 2 == 0) ? r : r / 2.4;
            double px = cx + Math.cos(rad) * rr;
            double py = cy + Math.sin(rad) * rr;
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.closePath();
        g2.draw(path);
    }

    // ==== 1. DONUT CHART 2D (Proporsi Siswa) ====
    private void paintDonutRing(Graphics2D g2, int x, int y, int size) {
        int thickness = 10;

        g2.setColor(new Color(226, 232, 240));
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));

        g2.setColor(accentColor);
        g2.draw(new Arc2D.Double(x, y, size, size, 90, -currentProgress * 360, Arc2D.OPEN));

        String teks = String.format("%.0f%%", currentProgress * 100);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(15, 23, 42));
        int tx = x + (size - fm.stringWidth(teks)) / 2;
        int ty = y + (size + fm.getAscent()) / 2 - 2;
        g2.drawString(teks, tx, ty);
    }

    // ==== 2. PROGRESS BAR 2D (Kehadiran Guru / Progres Tugas) ====
    private void paintProgressBar(Graphics2D g2, int w, int h, String labelSuffix) {
        int barX = 22;
        int barW = w - 44;
        int barH = 10;
        int barY = h - 26;

        g2.setColor(new Color(226, 232, 240));
        g2.fillRoundRect(barX, barY, barW, barH, barH, barH);

        int fillW = (int) (barW * currentProgress);
        if (fillW > 0) {
            GradientPaint gp = new GradientPaint(barX, barY, accentColor.brighter(), barX + fillW, barY, accentColor);
            g2.setPaint(gp);
            g2.fillRoundRect(barX, barY, fillW, barH, barH, barH);
        }

        // Label persen di kanan atas bar
        String pct = String.format("%.0f%% %s", currentProgress * 100, labelSuffix);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(accentColor.darker());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(pct, barX + barW - fm.stringWidth(pct), barY - 6);
    }

    // ==== 3. SEMI-CIRCLE GAUGE 180° 2D (Nilai Rata-Rata PKBM) ====
    private void paintSemiCircleGauge(Graphics2D g2, int x, int y, int size) {
        int thickness = 11;

        // Track busur 180 derajat
        g2.setColor(new Color(226, 232, 240));
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(x, y, size, size, 180, -180, Arc2D.OPEN));

        // Warna dinamis berdasarkan skor nilai
        Color gaugeColor = (currentProgress >= 0.80) ? new Color(16, 185, 129)
                : (currentProgress >= 0.65) ? new Color(245, 158, 11)
                : new Color(239, 68, 68);

        g2.setColor(gaugeColor);
        g2.draw(new Arc2D.Double(x, y, size, size, 180, -currentProgress * 180, Arc2D.OPEN));

        // Jarum indikator Java 2D
        double cx = x + size / 2.0;
        double cy = y + size / 2.0;
        double angleRad = Math.toRadians(180 - (currentProgress * 180));
        double radiusJarum = (size / 2.0) - 14;
        double nx = cx + Math.cos(angleRad) * radiusJarum;
        double ny = cy - Math.sin(angleRad) * radiusJarum;

        g2.setColor(new Color(30, 41, 59));
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(cx, cy, nx, ny));
        g2.fillOval((int) cx - 4, (int) cy - 4, 8, 8);
    }

    // ==== 4. SPLIT COMPARISON BAR 2D (Perbandingan Paket B vs Paket C) ====
    private void paintSplitComparisonBar(Graphics2D g2, int w, int h) {
        int barX = 22;
        int barW = w - 44;
        int barH = 10;
        int barY = h - 26;

        // Bagian Paket C (kanan - biru muda)
        g2.setColor(new Color(59, 130, 246, 70));
        g2.fillRoundRect(barX, barY, barW, barH, barH, barH);

        // Bagian Paket B (kiri - ungu aksen)
        int splitW = (int) (barW * currentProgress);
        if (splitW > 0) {
            g2.setColor(accentColor);
            g2.fillRoundRect(barX, barY, splitW, barH, barH, barH);
        }

        // Legenda mini di atas bar
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        int pctB = (int) Math.round(currentProgress * 100);
        int pctC = 100 - pctB;
        String legend = "Paket B: " + pctB + "%  |  Paket C: " + pctC + "%";
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(71, 85, 105));
        g2.drawString(legend, barX + barW - fm.stringWidth(legend), barY - 6);
    }
}