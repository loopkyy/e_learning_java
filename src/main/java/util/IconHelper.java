package util;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Helper terpusat untuk memuat dan mewarnai ikon/gambar dari classpath resources.
 */
public class IconHelper {

    private static final String RESOURCE_BASE = "/elearning/resources/images/";
    private static final String FALLBACK_DIR = "src/main/resources/elearning/resources/images/";

    private IconHelper() {
    }

    /**
     * Membuka InputStream untuk file gambar dari classpath, dengan fallback ke direktori sumber.
     */
    public static InputStream getImageStream(String namaFile) {
        InputStream stream = IconHelper.class.getResourceAsStream(RESOURCE_BASE + namaFile);
        if (stream != null) {
            return stream;
        }
        File fallback = new File(FALLBACK_DIR + namaFile);
        if (fallback.exists()) {
            try {
                return new FileInputStream(fallback);
            } catch (IOException e) {
                System.err.println("Gagal membuka file gambar fallback: " + e.getMessage());
            }
        }
        System.out.println("WARNING: File gambar tidak ditemukan: " + namaFile);
        return null;
    }

    /**
     * Memuat ImageIcon asli tanpa resize.
     */
    public static ImageIcon loadIcon(String namaFile) {
        try (InputStream is = getImageStream(namaFile)) {
            if (is == null) return null;
            BufferedImage img = ImageIO.read(is);
            return img != null ? new ImageIcon(img) : null;
        } catch (IOException e) {
            System.err.println("Error baca gambar " + namaFile + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Memuat ImageIcon dan mengubah ukurannya secara halus.
     */
    public static ImageIcon loadScaledIcon(String namaFile, int width, int height) {
        ImageIcon icon = loadIcon(namaFile);
        if (icon == null) return null;
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /**
     * Memuat ikon PNG dan mengganti warnanya menggunakan AlphaComposite.SrcAtop.
     */
    public static ImageIcon gantiWarnaIkon(String namaFile, Color warnaBaru) {
        try (InputStream is = getImageStream(namaFile)) {
            if (is == null) return null;
            BufferedImage imgAsli = ImageIO.read(is);
            if (imgAsli == null) return null;

            BufferedImage imgHasil = new BufferedImage(
                imgAsli.getWidth(), imgAsli.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = imgHasil.createGraphics();
            g2.drawImage(imgAsli, 0, 0, null);
            g2.setComposite(AlphaComposite.SrcAtop);
            g2.setColor(warnaBaru);
            g2.fillRect(0, 0, imgAsli.getWidth(), imgAsli.getHeight());
            g2.dispose();
            return new ImageIcon(imgHasil);
        } catch (IOException e) {
            System.err.println("Error mewarnai gambar " + namaFile + ": " + e.getMessage());
            return null;
        }
    }
}
