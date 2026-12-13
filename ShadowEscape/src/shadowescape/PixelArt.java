/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shadowescape;

/**
 *
 * @author asus 
 */
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

class PixelArt {

    static BufferedImage blank() {
        return new BufferedImage(ShadowEscape.T, ShadowEscape.T,
                BufferedImage.TYPE_INT_ARGB);
    }

    static BufferedImage copy(BufferedImage source) {
        BufferedImage result = new BufferedImage(
                source.getWidth(), source.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = result.createGraphics();
        g.drawImage(source, 0, 0, null);
        g.dispose();
        return result;
    }

    static void put(BufferedImage image, int x, int y, int rgb) {
        if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
            image.setRGB(x, y, 0xFF000000 | (rgb & 0xFFFFFF));
        }
    }

    static void rect(BufferedImage image, int x, int y, int width, int height, int rgb) {
        int color = 0xFF000000 | (rgb & 0xFFFFFF);
        for (int py = Math.max(0, y); py < Math.min(image.getHeight(), y + height); py++) {
            for (int px = Math.max(0, x); px < Math.min(image.getWidth(), x + width); px++) {
                image.setRGB(px, py, color);
            }
        }
    }

    static Map<Character, Integer> pal(Object... values) {
        Map<Character, Integer> palette = new HashMap<>();
        for (int i = 0; i + 1 < values.length; i += 2) {
            palette.put((Character) values[i], (Integer) values[i + 1]);
        }
        return palette;
    }

    static BufferedImage sprite(String[] rows, Map<Character, Integer> palette) {
        int width = 0;
        for (String row : rows) {
            width = Math.max(width, row.length());
        }

        BufferedImage image = new BufferedImage(
                width, rows.length, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            for (int x = 0; x < row.length(); x++) {
                char symbol = row.charAt(x);
                if (symbol == '.') {
                    continue;
                }
                Integer color = palette.get(symbol);
                if (color != null) {
                    put(image, x, y, color);
                }
            }
        }
        return image;
    }
}
