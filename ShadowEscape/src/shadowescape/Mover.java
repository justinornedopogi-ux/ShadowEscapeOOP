/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shadowescape;

/**
 *
 * @author asus 
 */
class Mover {
        double x, y; int cx, cy, nx, ny;
        void place(int tx, int ty) { cx = nx = tx; cy = ny = ty; x = tx * ShadowEscape.T + ShadowEscape.T / 2.0; y = ty * ShadowEscape.T + ShadowEscape.T / 2.0; }
        boolean advance(double speed, double k) {               
            double tx = nx * ShadowEscape.T + ShadowEscape.T / 2.0, ty = ny * ShadowEscape.T + ShadowEscape.T / 2.0, dx = tx - x, dy = ty - y;
            double d = Math.hypot(dx, dy), s = speed * k;
            if (d <= s) { x = tx; y = ty; cx = nx; cy = ny; return true; }
            x += dx / d * s; y += dy / d * s; return false;
        }
    }
