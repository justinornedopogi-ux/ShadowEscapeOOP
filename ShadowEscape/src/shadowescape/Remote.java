/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shadowescape;

/**
 *
 * @author asus 
 */
class Remote {
    double x, y, tx, ty, emoteT;
    int type;
    boolean present, left, hidden, escaped, moving;
    String emoteS = "";

    void reset(double px, double py) {
        x = tx = px; y = ty = py;
        left = hidden = escaped = moving = false;
        emoteS = ""; emoteT = 0;
    }

    void setTarget(double nx, double ny) {
        tx = nx; ty = ny;
        if (Math.hypot(tx - x, ty - y) > 48) { x = tx; y = ty; }
    }

    void smooth(double dt) {
        double f = Math.min(1, dt * 14), ox = x, oy = y;
        x += (tx - x) * f; y += (ty - y) * f;
        moving = Math.hypot(x - ox, y - oy) > 0.05;
    }
}
