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
import java.util.Random;

class Theme {
    String name;
    int style;                          
    int lightIn = 46, lightOut = 100;   
    BufferedImage floor, wall, gate, spikeOff, spikeOn, locker, term, termDone;
    BufferedImage[] portal = new BufferedImage[4];

    Theme(String name, int fa, int fb, int wa, int wb, int wc, long seed) {
        this(name, fa, fb, wa, wb, wc, seed, 0);
    }

    Theme(String name, int fa, int fb, int wa, int wb, int wc, long seed, int style) {
        final int T = ShadowEscape.T;
        this.name = name;
        this.style = style;
        Random r = new Random(seed);

        floor = PixelArt.blank(); PixelArt.rect(floor, 0, 0, T, T, fa);
        for (int i = 0; i < (style == 1 ? 30 : 16); i++) PixelArt.put(floor, r.nextInt(T), r.nextInt(T), fb);
        if (style == 1) {                                 
            for (int i = 0; i < 7; i++) {
                int gx = 1 + r.nextInt(13), gy = 3 + r.nextInt(11);
                PixelArt.put(floor, gx, gy, 0x2E6A36); PixelArt.put(floor, gx, gy - 1, 0x2E6A36); PixelArt.put(floor, gx + 1, gy - 2, 0x2E6A36);
            }
        } else {
            PixelArt.rect(floor, 0, 0, T, 1, fb); PixelArt.rect(floor, 0, 0, 1, T, fb);
        }
        if (style == 2) {                            
            for (int i = 0; i < 3; i++) {
                int cx = r.nextInt(11), cy = r.nextInt(11);
                for (int k = 0; k < 4; k++) PixelArt.put(floor, cx + k, cy + k / 2, 0x3E5F80);
            }
        }

        wall = PixelArt.blank();
        if (style == 1) {                                
            PixelArt.rect(wall, 0, 0, T, T, wc);
            int[][] blobs = {{4, 4, 4}, {11, 4, 4}, {7, 10, 5}, {13, 12, 3}, {2, 12, 3}};
            for (int[] b : blobs) for (int y = 0; y < T; y++) for (int x = 0; x < T; x++)
                if (Math.hypot(x - b[0], y - b[1]) <= b[2]) PixelArt.put(wall, x, y, wb);
            for (int[] b : blobs) {
                PixelArt.put(wall, b[0] - 1, b[1] - 2, wa); PixelArt.put(wall, b[0], b[1] - 2, wa); PixelArt.put(wall, b[0] - 2, b[1] - 1, wa);
            }
            for (int i = 0; i < 10; i++) PixelArt.put(wall, r.nextInt(T), r.nextInt(T), wc);
        } else {                                            
            PixelArt.rect(wall, 0, 0, T, T, wb);
            for (int b = 0; b < 3; b++) {
                int y0 = b * 5 + 1, xo = (b % 2) * 4;
                PixelArt.rect(wall, 0, y0, T, 1, wa);
                PixelArt.rect(wall, xo % T, y0, 1, 4, wc);
                PixelArt.rect(wall, (xo + 8) % T, y0, 1, 4, wc);
            }
            for (int y = 0; y < T; y += 5) PixelArt.rect(wall, 0, y, T, 1, wc);
            if (style == 2) for (int i = 0; i < 8; i++) PixelArt.put(wall, r.nextInt(T), r.nextInt(T), 0xE4F6FF);
        }

        int gateBody = style == 1 ? 0x5B3A22 : style == 2 ? 0x6FA8CC : 0x3A3F55;
        int gateBars = style == 1 ? 0x2A1A10 : style == 2 ? 0x2F5878 : 0x1B1E2E;
        gate = PixelArt.copy(floor);
        PixelArt.rect(gate, 1, 0, 14, 16, gateBody);
        for (int x = 3; x < 14; x += 3) PixelArt.rect(gate, x, 0, 1, 16, gateBars);
        PixelArt.rect(gate, 6, 6, 5, 5, ShadowEscape.GOLD); PixelArt.rect(gate, 8, 7, 1, 3, 0x201810);

        int[][] sp = {{3, 4}, {11, 4}, {3, 11}, {11, 11}};
        spikeOff = PixelArt.copy(floor); spikeOn = PixelArt.copy(floor);
        for (int[] p : sp) {
            int cx = p[0], cy = p[1];

            PixelArt.rect(spikeOff, cx - 1, cy + 1, 4, 2, 0x0B0D18);
            PixelArt.rect(spikeOff, cx, cy + 1, 2, 1, 0x3A4055);

            PixelArt.rect(spikeOn, cx - 2, cy + 2, 6, 2, 0x0B0D18);    
            PixelArt.rect(spikeOn, cx - 1, cy + 1, 4, 2, 0x8A92A8);     
            PixelArt.rect(spikeOn, cx, cy - 1, 2, 2, 0xC8CCD8);         
            PixelArt.put(spikeOn, cx, cy - 1, 0xFFFFFF);                
            PixelArt.put(spikeOn, cx, cy, 0xFFFFFF);
            PixelArt.put(spikeOn, cx, cy - 2, 0xFF6070);                
            PixelArt.put(spikeOn, cx + 1, cy - 2, 0xD03048);            
        }

        locker = PixelArt.copy(floor);
        if (style == 1) {                                   
            int[][] bl = {{5, 6, 4}, {10, 6, 4}, {8, 10, 5}, {4, 11, 3}, {12, 11, 3}};
            for (int[] b : bl) for (int y = 0; y < T; y++) for (int x = 0; x < T; x++)
                if (Math.hypot(x - b[0], y - b[1]) <= b[2]) PixelArt.put(locker, x, y, 0x1F5A2A);
            for (int[] b : bl) { PixelArt.put(locker, b[0] - 1, b[1] - 2, 0x3E8A44); PixelArt.put(locker, b[0], b[1] - 2, 0x3E8A44); }
            PixelArt.rect(locker, 6, 9, 4, 5, 0x07100A);
            PixelArt.put(locker, 12, 8, ShadowEscape.PINK); PixelArt.put(locker, 3, 9, ShadowEscape.PINK);
        } else {
            int l1 = style == 2 ? 0x2A4A6A : 0x2A3350, l2 = style == 2 ? 0x7FB6D8 : 0x5A6A85, l3 = style == 2 ? 0x9AD0EE : 0x7384A3;
            PixelArt.rect(locker, 3, 0, 10, 16, l1); PixelArt.rect(locker, 4, 1, 8, 14, l2);
            PixelArt.rect(locker, 4, 1, 8, 1, l3);
            for (int y = 3; y <= 7; y += 2) PixelArt.rect(locker, 6, y, 4, 1, 0x1B2233);
            PixelArt.rect(locker, 10, 10, 1, 3, ShadowEscape.GOLD);
        }

        term = PixelArt.copy(floor); termDone = PixelArt.copy(floor);
        for (BufferedImage t : new BufferedImage[]{term, termDone}) {
            PixelArt.rect(t, 2, 3, 12, 10, 0x2B3150); PixelArt.rect(t, 6, 13, 4, 2, 0x2B3150);
            PixelArt.rect(t, 3, 12, 10, 1, 0x4A5280);
        }
        PixelArt.rect(term, 3, 4, 10, 7, 0x0B1A22);
        PixelArt.rect(term, 4, 5, 6, 1, ShadowEscape.TEAL); PixelArt.rect(term, 4, 7, 4, 1, ShadowEscape.TEAL); PixelArt.rect(term, 4, 9, 7, 1, ShadowEscape.TEAL);
        PixelArt.rect(term, 11, 5, 1, 1, ShadowEscape.PINK);
        PixelArt.rect(termDone, 3, 4, 10, 7, 0x0F2A1A);
        int[][] ck = {{5, 8}, {6, 9}, {7, 8}, {8, 7}, {9, 6}, {10, 5}};
        for (int[] c : ck) PixelArt.put(termDone, c[0], c[1], 0x6BFF9B);

        for (int f = 0; f < 4; f++) {
            BufferedImage p = PixelArt.copy(floor);
            for (int y = 0; y < T; y++) for (int x = 0; x < T; x++) {
                double dx = x - 7.5, dy = y - 7.5, d = Math.hypot(dx, dy);
                if (d > 7.6) continue;
                double v = Math.sin(Math.atan2(dy, dx) * 3 + d * 0.9 - f * 1.5708);
                int c;
                if (d < 2) c = 0xE8E8FF; else if (d > 6.4) c = ShadowEscape.TEAL;
                else if (v > 0.5) c = ShadowEscape.PINK; else if (v > 0) c = ShadowEscape.PURPLE;
                else if (v > -0.5) c = 0x5B3FB0; else c = 0x1A1038;
                PixelArt.put(p, x, y, c);
            }
            portal[f] = p;
        }
    }
}
