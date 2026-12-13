/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shadowescape;

/**
 *
 * @author asus 
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class ShadowEscape extends JPanel implements KeyListener {

    static final int T = 16, VW = 320, VH = 240;
    static final int MW = 31, MH = 23;                    
    static final int FLOOR = 0, WALL = 1, GATE = 2, PORTAL = 3, SPIKE = 4, LOCKER = 5, TERM = 6;
    static final int TEAL = 0x40E0D0, PURPLE = 0xA78BFA, AMBER = 0xFFC15E, PINK = 0xF0558A,
            WHITE = 0xF0F0F8, GRAY = 0x8890A8, NAVY = 0x0E1220, CARD = 0x1A2036, GOLD = 0xE8B84A;
    static final int[][] D4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    enum State { TITLE, HOWTO, MULTI, LOBBY, SELECT, CUSTOMIZE, DIFFSEL, MAPSEL, UNLOCKMAP, WAIT, PLAY, PUZZLE, WIN, LOSE }
    enum Role { OFF, HOST, GUEST }
    enum MState { PATROL, CHASE, SEARCH }

    static final int NUM_HEROES = 5;
    static final String[] NAMES = {"JUSTIN", "ADRIAN", "RON", "CLEER", "CHRISTOPHER"};
    static final String[] ROLES = {"SCOUT", "ADVENTURER", "MEDIC", "STALKER", "CHRONO"};
    static final String[][] DESC = {
        {"FAST EXPLORER WHO", "SPOTS HIDDEN PATHS."},
        {"CALM THINKER WHO ENJOYS", "DECODING PATTERNS."},
        {"TEAM-FOCUSED PLAYER WHO", "SUPPORTS THE GROUP."},
        {"STEALTH EXPERT WHO", "SLIPS PAST THE SHADOW."},
        {"TIME BENDER WHO", "MANIPULATES THE CLOCK."}};
    static final String[][] SKILL = {
        {"Q: HIGHLIGHT NEARBY", "CLUES FOR A FEW SECONDS"},
        {"Q: GET A HINT ON ONE", "PUZZLE PER ROUND"},
        {"Q: REVIVE A CAUGHT", "TEAMMATE (COOLDOWN)"},
        {"Q: BECOME INVISIBLE", "TO SHADOW FOR 4 SEC"},
        {"Q: FREEZE TIMER &", "SLOW SHADOW FOR 5 SEC"}};
    static final String[] PERK = {
        "PERK: FASTEST RUNNER",
        "PERK: SHORTER PUZZLES",
        "PERK: FAST RECOVERY",
        "PERK: LONGER LOCKER HIDE",
        "PERK: +15S ROUND TIMER"};
    static final String[] UNLOCK_TASK = {
        "",
        "",
        "",
        "WIN 1 ROUND TO UNLOCK",
        "COLLECT 10 COINS TO UNLOCK"};
    static final int[] BASE_COL = {TEAL, PURPLE, AMBER, PINK, 0x60A5FA};
    static final int[] HAIR_COLS = {0x2B1B12, 0xD4A843, 0xA83232, 0xE8EEF5, 0x2563EB, 0x8B5CF6};
    static final String[] HAIR_NAMES = {"DARK BROWN", "BLONDE", "CRIMSON", "SILVER", "COBALT", "VIOLET"};
    static final int[] SKIN_COLS = {0xF2C9A0, 0xFFDFC4, 0xD8A47F, 0x8D5524, 0x523218};
    static final String[] SKIN_NAMES = {"WARM", "FAIR", "TAN", "DEEP", "ESPRESSO"};
    static final int[] SHIRT_COLS = {TEAL, PURPLE, AMBER, 0xF0558A, 0x4ADE80, 0x60A5FA, 0xF87171, 0xE2E8F0};
    static final String[] SHIRT_NAMES = {"TEAL", "PURPLE", "AMBER", "PINK", "EMERALD", "SKY BLUE", "CORAL", "WHITE"};
    static final int[] PANTS_COLS = {0x33406B, 0x1E293B, 0x4B5563, 0x5C3A21, 0x1E3A2F, 0x4C1D95};
    static final String[] PANTS_NAMES = {"NAVY", "CHARCOAL", "SLATE", "LEATHER", "FOREST", "ROYAL"};
    static final String[] ACC_NAMES = {"NONE", "HEADBAND", "VISOR", "CROWN"};
    static final String[][] BOT_LINES = {
        {"I SEE A PATH!", "FOLLOW ME!", "WATCH THE CORNERS!"},
        {"THE PATTERN IS SHORT.", "THINK, DONT RUN.", "I FOUND A CLUE!"},
        {"IVE GOT YOUR BACK!", "STAY TOGETHER!", "WE CAN DO THIS!"},
        {"STAY IN THE SHADOWS...", "QUIET STEPS NOW.", "I SEE THE MONSTER!"},
        {"TIME IS ON OUR SIDE.", "KEEP MOVING!", "TICK TOCK, HURRY!"}};
    static final String[] EMOTES = {"TAKBO RON HAHA!", "TAKBO ADRIAN!", "TULONG", "GG"};

    static final String[] DIFF_NAMES = {"EASY", "MEDIUM", "HARD"};
    static final String[][] DIFF_DESC = {
        {"RELAXED SHADOW PACE", "SHORT SPRINT, LONG REST", "FOR NEW ESCAPISTS"},
        {"BALANCED SHADOW PACE", "FAST SPRINT WITH COOLDOWN", "STANDARD CHALLENGE"},
        {"RELENTLESS SHADOW PACE", "BLAZING SPRINT & COOLDOWN", "SURVIVAL NIGHTMARE"}};
    static final int[] DIFF_COLS = {0x4ADE80, AMBER, PINK};
    static final double[] DIFF_PATROL_SP = {0.52, 0.65, 0.80};
    static final double[] DIFF_CHASE_MULT = {0.88, 1.12, 1.38};
    static final double[] DIFF_SPRINT_DUR = {2.5, 3.5, 4.5};
    static final double[] DIFF_SPRINT_CD = {7.0, 5.5, 4.0};

    static final int MIXED = 5;
    static final String[][] MAP_DESC = {
        {"OLD STONE CORRIDORS", "THE ORIGINAL NIGHTMARE", "LIGHT: NORMAL"},
        {"GLOWING GREEN TOMBS", "DAMP AND SILENT", "LIGHT: NORMAL"},
        {"HOT STONE CELLARS", "RED GLOW EVERYWHERE", "LIGHT: NORMAL"},
        {"TANGLED TREES, NO MOON", "YOU CAN BARELY SEE", "LIGHT: LOW"},
        {"SHIMMERING ICE WALLS", "CRYSTAL CLEAR VISION", "LIGHT: HIGH"},
        {"A NEW MAP EACH ROUND", "ALL FIVE IN ORDER", "SURPRISE ME"}};

    static final String[] HERO = {
        "....OOOO....",
        "...OHHHHO...",
        "..OHHHHHHO..",
        "..OHSSSSHO..",
        "..OSESSESO..",
        "..OSSSSSSO..",
        "...OSSSSO...",
        "..OOTTTTOO..",
        ".OTTTTTTTTO.",
        ".OSTTTTTTSO.",
        ".OSTTTTTTSO.",
        "..OPPPPPPO..",
        "..OPPOOPPO..",
        "..OOO..OOO.."};
    static final String[] HERO_HEADBAND = {
        "....OOOO....",
        "...OHHHHO...",
        "..AAAAAAAA..",
        "..OHSSSSHO..",
        "..OSESSESO..",
        "..OSSSSSSO..",
        "...OSSSSO...",
        "..OOTTTTOO..",
        ".OTTTTTTTTO.",
        ".OSTTTTTTSO.",
        ".OSTTTTTTSO.",
        "..OPPPPPPO..",
        "..OPPOOPPO..",
        "..OOO..OOO.."};
    static final String[] HERO_VISOR = {
        "....OOOO....",
        "...OHHHHO...",
        "..OHHHHHHO..",
        "..OHSSSSHO..",
        "..OAAAAAAO..",
        "..OSSSSSSO..",
        "...OSSSSO...",
        "..OOTTTTOO..",
        ".OTTTTTTTTO.",
        ".OSTTTTTTSO.",
        ".OSTTTTTTSO.",
        "..OPPPPPPO..",
        "..OPPOOPPO..",
        "..OOO..OOO.."};
    static final String[] HERO_CROWN = {
        "..A..AA..A..",
        "..AAAAAAAA..",
        "..OHHHHHHO..",
        "..OHSSSSHO..",
        "..OSESSESO..",
        "..OSSSSSSO..",
        "...OSSSSO...",
        "..OOTTTTOO..",
        ".OTTTTTTTTO.",
        ".OSTTTTTTSO.",
        ".OSTTTTTTSO.",
        "..OPPPPPPO..",
        "..OPPOOPPO..",
        "..OOO..OOO.."};
    static final String[] MONSTER = {
        "....PPPPPP....",
        "..PPKKKKKKPP..",
        ".PKKKKKKKKKKP.",
        ".PKKKKKKKKKKP.",
        ".PKKRRKKRRKKP.",
        ".PKKRRKKRRKKP.",
        ".PKKKKKKKKKKP.",
        "..PKKKKKKKKP..",
        ".PPKKKKKKKKPP.",
        "PKKKKKKKKKKKKP",
        "PKKKKKKKKKKKKP",
        "PKKKKKKKKKKKKP",
        "PKKKKKKKKKKKKP",
        ".PKKKKKKKKKKP.",
        ".PKKPKKKKPKKP.",
        "..P..PKKP..P.."};
    static final String[] KEY = {
        "..YYY...",
        ".YyyyY..",
        ".Yy.yY..",
        "..YYY...",
        "...Y....",
        "...YY...",
        "...Y....",
        "...YY..."};
    static final String[] BOOTS = {
        "........",
        "..BB....",
        "..BB....",
        "..BB....",
        "..BBBB..",
        ".BBBBBB.",
        ".WWWWWW.",
        "........"};
    static final String[] CLOCK = {
        "..KKKK..",
        ".KWWWWK.",
        "KWWWKWWK",
        "KWWWKWWK",
        "KWWKKWWK",
        "KWWWWWWK",
        ".KWWWWK.",
        "..KKKK.."};
    static final String[] STAR = {
        "...Y...",
        "...Y...",
        "YYYYYYY",
        ".YYYYY.",
        "..YYY..",
        ".YY.YY.",
        ".Y...Y."};

    class Monster extends Mover {
        MState st = MState.PATROL; int lastX, lastY, patX = -1, patY = -1; double searchT;
        double sprintT, sprintCd;
        void newPatrol() {
            for (int i = 0; i < 25; i++) {
                int[] t = floorTiles.get(rnd.nextInt(floorTiles.size()));
                boolean near = Math.abs(t[0] - (int) (px / T)) + Math.abs(t[1] - (int) (py / T)) < 14;
                if (near || i == 24 || rnd.nextInt(10) < 3) { patX = t[0]; patY = t[1]; return; }
            }
        }
        void think() {
            int gx, gy;
            if (st == MState.PATROL) {
                if (patX < 0 || (cx == patX && cy == patY)) newPatrol();
                gx = patX; gy = patY;
            } else { gx = lastX; gy = lastY; }
            if (cx == gx && cy == gy) { nx = cx; ny = cy; return; }
            int[] s = bfsStep(cx, cy, gx, gy);
            if (s == null) { if (st == MState.PATROL) newPatrol(); nx = cx; ny = cy; }
            else { nx = s[0]; ny = s[1]; }
        }
    }

    class Bot extends Mover {
        int type; boolean alive = true, left, warned; int gx = -1, gy = -1; double tx, ty;   
        double emoteT, chatT = 5 + rnd.nextInt(6); String emoteS = "";
    }

    final Random rnd = new Random();
    final BufferedImage view = new BufferedImage(VW, VH, BufferedImage.TYPE_INT_RGB);
    final Graphics2D g = view.createGraphics();
    final boolean[] down = new boolean[600];
    final Map<String, BufferedImage> cache = new HashMap<>();
    Theme[] themes; Theme th;
    BufferedImage mask, keyImg, bootsImg, clockImg, starOn, starOff;

    State state = State.TITLE; boolean paused;
    double anim, lastNano = System.nanoTime();
    int sel = 0, custRow = 0;
    int[] custHair = {0, 0, 0, 2, 3};
    int[] custSkin = {0, 0, 0, 2, 1};
    int[] custShirt = {0, 1, 2, 3, 5};
    int[] custPants = {0, 0, 0, 1, 0};
    int[] custAcc = {0, 0, 0, 1, 2};
    int[] remoteCust = {0, 0, 1, 0, 0};
    int hero = 0, round = 1, score = 0, totalCoins = 0;
    int careerWins = loadIntPref("careerWins", 0);
    int careerCoins = loadIntPref("careerCoins", 0);
    String selMsg = ""; double selMsgT;

    int[][] map = new int[MH][MW]; boolean[][] termDone = new boolean[MH][MW];
    int[][] distStart = new int[MH][MW];
    List<int[]> floorTiles = new ArrayList<>();
    List<Item> items = new ArrayList<>();
    List<Bot> bots = new ArrayList<>();
    List<Chat> chat = new ArrayList<>();
    Monster mon = new Monster();
    int exitX, exitY;

    double px, py, timeLeft, timeMax, stun, trapCd, boost, scoutT, stealthT, chronoT, skillCd, hideCd, hideLeft, emoteT, introT, flashT;
    boolean faceLeft, moving, hidden, hintUsed;
    String emoteS = "";
    int keys, needKeys = 3, puzzles, needPuz = 2, roundCoins, stars, lastGain, saved;
    String toast = "", loseReason = ""; double toastT;

    final Map<Theme, BufferedImage> masks = new HashMap<>();
    final List<Rectangle> hot = new ArrayList<>();            
    int menuSel, multiSel, diffSel = 1, difficulty = 1, msel = 0, mapChoice = 0, guestHero = -1;
    boolean[] mapUnlocked = loadMapUnlocks();
    int unlockSel = 1, lastUnlockedMap = -1;
    String mapSelMsg = ""; double mapSelMsgT;
    Role netRole = Role.OFF; final Net net = new Net(); final Remote remote = new Remote();
    boolean hostReady, wasUp, escaped;
    long netSeed; double netAcc, monTx, monTy;
    String titleMsg = "", lastIp = "192.168.1.", joinAddr = ""; double titleMsgT;
    List<String> hostIps = new ArrayList<>();

    int[] pzSeq = new int[4]; int pzPhase, pzIn, pzTx, pzTy, pzFlash; double pzT, pzMsgT, pzFlashT; String pzMsg = "";

    public ShadowEscape() { this(true); }

    ShadowEscape(boolean autoRun) {
        setPreferredSize(new Dimension(VW * 3, VH * 3));
        setFocusable(true); setBackground(Color.BLACK); addKeyListener(this);
        themes = new Theme[]{
            new Theme("HAUNTED HALL", 0x1B2138, 0x232A47, 0x4A5586, 0x333B66, 0x1E2342, 1),
            new Theme("TOXIC CRYPT", 0x15261F, 0x1D3329, 0x4C7A5A, 0x2F5240, 0x16291F, 2),
            new Theme("EMBER CELLAR", 0x2A1A22, 0x38222C, 0x8A4A4A, 0x5E3038, 0x2E181E, 3),
            new Theme("DARK FOREST", 0x1E1A12, 0x2A2418, 0x3F7A46, 0x1F4A2A, 0x0C2412, 4, 1),
            new Theme("FROZEN CAVERN", 0x1A2C40, 0x24405C, 0xBFE4F5, 0x6FA8CC, 0x3F7098, 5, 2)};
        themes[3].lightIn = 34; themes[3].lightOut = 80;      
        themes[4].lightIn = 54; themes[4].lightOut = 112;    
        th = themes[0];
        keyImg = PixelArt.sprite(KEY, PixelArt.pal('Y', GOLD, 'y', 0xB8862E));
        bootsImg = PixelArt.sprite(BOOTS, PixelArt.pal('B', 0x5EA8FF, 'W', 0xF0F0F8));
        clockImg = PixelArt.sprite(CLOCK, PixelArt.pal('K', 0x151225, 'W', 0xF0F0F8));
        starOn = PixelArt.sprite(STAR, PixelArt.pal('Y', GOLD));
        starOff = PixelArt.sprite(STAR, PixelArt.pal('Y', 0x2E3550));
        mask = maskFor(th);
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { int i = hit(e); if (i >= 0) setHover(i); }
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                int i = hit(e);
                if (i >= 0) {
                    if (state == State.CUSTOMIZE && i < 5) {
                        custRow = i;
                        cycleCustom(1);
                    } else {
                        if (state == State.CUSTOMIZE && i == 5) custRow = 5;
                        setHover(i);
                        onPress(KeyEvent.VK_ENTER);
                    }
                }
            }
        };
        addMouseListener(ma); addMouseMotionListener(ma);
        if (autoRun) new javax.swing.Timer(15, e -> { tick(); repaint(); }).start();
    }

    boolean isMaximized() {
        Window w = SwingUtilities.getWindowAncestor(this);
        return w instanceof Frame && (((Frame) w).getExtendedState() & Frame.MAXIMIZED_BOTH) != 0;
    }

    int hit(MouseEvent e) {
        int vx, vy;
        if (isMaximized()) {
            vx = (int) (e.getX() * (double) VW / getWidth());
            vy = (int) (e.getY() * (double) VH / getHeight());
        } else {
            double sc = Math.min(getWidth() / (double) VW, getHeight() / (double) VH);
            int w = (int) (VW * sc), h = (int) (VH * sc);
            vx = (int) ((e.getX() - (getWidth() - w) / 2) / sc);
            vy = (int) ((e.getY() - (getHeight() - h) / 2) / sc);
        }
        for (int i = 0; i < hot.size(); i++) if (hot.get(i).contains(vx, vy)) return i;
        return -1;
    }

    void setHover(int i) {
        switch (state) {
            case TITLE: menuSel = i; break;
            case MULTI: multiSel = i; break;
            case SELECT: {
                int startIdx = Math.max(0, Math.min(NUM_HEROES - 3, sel - 1));
                sel = startIdx + i;
                break;
            }
            case CUSTOMIZE:
                if (i <= 5) custRow = i;
                break;
            case DIFFSEL: diffSel = i; break;
            case MAPSEL: msel = i; break;
            case UNLOCKMAP: {
                List<Integer> locked = lockedMapIndices();
                if (i >= 0 && i < locked.size()) unlockSel = locked.get(i);
                break;
            }
            default: break;
        }
    }

    void addHot(int x, int y, int w, int h) { hot.add(new Rectangle(x, y, w, h)); }

    static int loadIntPref(String key, int def) {
        try {
            return java.util.prefs.Preferences.userNodeForPackage(ShadowEscape.class).getInt(key, def);
        } catch (Throwable ignored) {
            return def;
        }
    }

    static void saveIntPref(String key, int val) {
        try {
            java.util.prefs.Preferences.userNodeForPackage(ShadowEscape.class).putInt(key, val);
        } catch (Throwable ignored) { }
    }

    static boolean[] loadMapUnlocks() {
        boolean[] u = new boolean[MIXED + 1];
        u[0] = true;
        try {
            String saved = java.util.prefs.Preferences.userNodeForPackage(ShadowEscape.class)
                    .get("unlockedMaps", "0");
            for (String part : saved.split(",")) {
                int idx = Integer.parseInt(part.trim());
                if (idx >= 0 && idx < u.length) u[idx] = true;
            }
        } catch (Throwable ignored) { }
        updateMixedUnlock(u);
        return u;
    }

    static void updateMixedUnlock(boolean[] u) {
        boolean allFive = true;
        for (int i = 0; i < MIXED; i++) if (!u[i]) allFive = false;
        u[MIXED] = allFive;
    }

    void saveMapUnlocks() {
        updateMixedUnlock(mapUnlocked);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mapUnlocked.length; i++) {
            if (mapUnlocked[i]) {
                if (sb.length() > 0) sb.append(',');
                sb.append(i);
            }
        }
        try {
            java.util.prefs.Preferences.userNodeForPackage(ShadowEscape.class)
                    .put("unlockedMaps", sb.toString());
        } catch (Throwable ignored) { }
    }

    List<Integer> lockedMapIndices() {
        List<Integer> list = new ArrayList<>();
        for (int i = 1; i < MIXED; i++) if (!mapUnlocked[i]) list.add(i);
        return list;
    }

    boolean hasLockedIndividualMaps() {
        return !lockedMapIndices().isEmpty();
    }

    int firstLockedMap() {
        List<Integer> list = lockedMapIndices();
        return list.isEmpty() ? 1 : list.get(0);
    }

    void unlockChosenMap(int idx) {
        if (idx < 1 || idx >= MIXED || mapUnlocked[idx]) return;
        mapUnlocked[idx] = true;
        lastUnlockedMap = idx;
        saveMapUnlocks();
        toast("UNLOCKED MAP: " + themes[idx].name + "!");
    }

    boolean isMapUnlocked(int idx) {
        return idx >= 0 && idx < mapUnlocked.length && mapUnlocked[idx];
    }

    boolean isHeroUnlocked(int idx) {
        if (idx < 3) return true;
        if (idx == 3) return careerWins >= 1;
        if (idx == 4) return careerCoins >= 10;
        return false;
    }

    String heroUnlockProgress(int idx) {
        if (idx == 3) return "WINS: " + Math.min(1, careerWins) + "/1";
        if (idx == 4) return "COINS: " + Math.min(10, careerCoins) + "/10";
        return "";
    }

    BufferedImage maskFor(Theme t) {
        BufferedImage cached = masks.get(t);
        if (cached != null) return cached;
        BufferedImage mk = new BufferedImage(VW * 2, VH * 2, BufferedImage.TYPE_INT_ARGB);
        int[][] bayer = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};
        double in = t.lightIn, out = t.lightOut;
        for (int y = 0; y < VH * 2; y++) for (int x = 0; x < VW * 2; x++) {
            double d = Math.hypot(x - VW, y - VH);
            double v = d < in ? 0 : d > out ? 1 : (d - in) / (out - in);
            double q = v * 4, th2 = (bayer[y & 3][x & 3] + 0.5) / 16;
            int lv = (int) q + ((q - (int) q) > th2 ? 1 : 0);
            double a = Math.min(1, lv / 4.0) * 0.94;
            mk.setRGB(x, y, ((int) (a * 255) << 24) | 0x05060F);
        }
        masks.put(t, mk);
        return mk;
    }

    BufferedImage customHeroImg(int hIdx, int sIdx, int tIdx, int pIdx, int aIdx) {
        String key = "ch_" + hIdx + "_" + sIdx + "_" + tIdx + "_" + pIdx + "_" + aIdx;
        return cache.computeIfAbsent(key, k -> {
            String[] spr = aIdx == 1 ? HERO_HEADBAND : aIdx == 2 ? HERO_VISOR : aIdx == 3 ? HERO_CROWN : HERO;
            int accCol = aIdx == 1 ? PINK : aIdx == 2 ? TEAL : GOLD;
            return PixelArt.sprite(spr, PixelArt.pal(
                'O', 0x151225,
                'H', HAIR_COLS[hIdx % HAIR_COLS.length],
                'S', SKIN_COLS[sIdx % SKIN_COLS.length],
                'E', 0x151225,
                'T', SHIRT_COLS[tIdx % SHIRT_COLS.length],
                'P', PANTS_COLS[pIdx % PANTS_COLS.length],
                'A', accCol));
        });
    }

    BufferedImage heroImg(int type) {
        if (remote.present && type == remote.type) {
            return customHeroImg(remoteCust[0], remoteCust[1], remoteCust[2], remoteCust[3], remoteCust[4]);
        }
        return customHeroImg(custHair[type], custSkin[type], custShirt[type], custPants[type], custAcc[type]);
    }

    BufferedImage monImg(boolean angry) {
        return cache.computeIfAbsent("m" + angry, k ->
            PixelArt.sprite(MONSTER, PixelArt.pal('P', 0x7A4FD0, 'K', 0x07070F, 'R', angry ? 0xFF5A8A : 0x9A3060)));
    }

    boolean solid(int x, int y) {
        if (x < 0 || y < 0 || x >= MW || y >= MH) return true;
        int t = map[y][x];
        return t == WALL || t == GATE;
    }

    int[][] bfs(int sx, int sy) {
        int[][] dist = new int[MH][MW];
        for (int[] r : dist) Arrays.fill(r, -1);
        ArrayDeque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sx, sy}); dist[sy][sx] = 0;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int[] d : D4) {
                int a = c[0] + d[0], b = c[1] + d[1];
                if (!solid(a, b) && dist[b][a] < 0) { dist[b][a] = dist[c[1]][c[0]] + 1; q.add(new int[]{a, b}); }
            }
        }
        return dist;
    }

    int[] bfsStep(int sx, int sy, int gx, int gy) {
        int start = sy * MW + sx;
        int[] par = new int[MW * MH]; Arrays.fill(par, -1);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(start); par[start] = start;
        while (!q.isEmpty()) {
            int c = q.poll(); int x = c % MW, y = c / MW;
            if (x == gx && y == gy) break;
            for (int[] d : D4) {
                int a = x + d[0], b = y + d[1];
                if (!solid(a, b) && par[b * MW + a] < 0) { par[b * MW + a] = c; q.add(b * MW + a); }
            }
        }
        int goal = gy * MW + gx;
        if (par[goal] < 0) return null;
        int c = goal;
        while (par[c] != start) c = par[c];
        return new int[]{c % MW, c / MW};
    }

    int openNeighbours(int x, int y) {
        int n = 0;
        for (int[] d : D4) if (!solid(x + d[0], y + d[1])) n++;
        return n;
    }

    void genMap() {
        while (true) {
            for (int[] r : map) Arrays.fill(r, WALL);
            for (boolean[] r : termDone) Arrays.fill(r, false);
            int cw = (MW - 1) / 2, ch = (MH - 1) / 2;
            boolean[][] vis = new boolean[ch][cw];
            ArrayDeque<int[]> st = new ArrayDeque<>();
            st.push(new int[]{0, 0}); vis[0][0] = true; map[1][1] = FLOOR;
            while (!st.isEmpty()) {
                int[] c = st.peek(); List<int[]> opts = new ArrayList<>();
                for (int[] d : D4) {
                    int a = c[0] + d[0], b = c[1] + d[1];
                    if (a >= 0 && b >= 0 && a < cw && b < ch && !vis[b][a]) opts.add(new int[]{a, b, d[0], d[1]});
                }
                if (opts.isEmpty()) { st.pop(); continue; }
                int[] o = opts.get(rnd.nextInt(opts.size()));
                vis[o[1]][o[0]] = true;
                map[c[1] * 2 + 1 + o[3]][c[0] * 2 + 1 + o[2]] = FLOOR;
                map[o[1] * 2 + 1][o[0] * 2 + 1] = FLOOR;
                st.push(new int[]{o[0], o[1]});
            }
            for (int i = 0; i < 26; i++) {                      
                int x = 1 + rnd.nextInt(MW - 2), y = 1 + rnd.nextInt(MH - 2);
                if (((x & 1) == 1) != ((y & 1) == 1)) map[y][x] = FLOOR;
            }
            distStart = bfs(1, 1);
            int bx = -1, by = -1, bd = -1;
            for (int y = 1; y < MH - 1; y++) for (int x = 1; x < MW - 1; x++)
                if (map[y][x] == FLOOR && openNeighbours(x, y) == 1 && distStart[y][x] > bd) { bd = distStart[y][x]; bx = x; by = y; }
            if (bd < 22) continue;                              
            exitX = bx; exitY = by;
            map[by][bx] = GATE;
            break;
        }
        floorTiles.clear();
        for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++) if (map[y][x] == FLOOR) floorTiles.add(new int[]{x, y});
        List<int[]> free = new ArrayList<>();
        for (int[] t : floorTiles) if (distStart[t[1]][t[0]] >= 4) free.add(t);
        Collections.shuffle(free, rnd);
        items.clear();
        for (int i = 0; i < needKeys; i++) addItem(free, 0);
        for (int i = 0; i < 12; i++) addItem(free, 1);
        for (int i = 0; i < 2; i++) addItem(free, 2);
        for (int i = 0; i < 2; i++) addItem(free, 3);
        int placed = 0;
        for (int i = 0; i < free.size() && placed < needPuz; i++) {
            int[] t = free.get(i);
            if (distStart[t[1]][t[0]] >= 6) { map[t[1]][t[0]] = TERM; free.remove(i); placed++; i--; }
        }
        for (int i = 0; i < 8 && !free.isEmpty(); i++) { int[] t = free.remove(free.size() - 1); map[t[1]][t[0]] = LOCKER; }
        for (int i = 0; i < 9 + round && !free.isEmpty(); i++) { int[] t = free.remove(free.size() - 1); map[t[1]][t[0]] = SPIKE; }
        floorTiles.clear();
        for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++) if (!solid(x, y)) floorTiles.add(new int[]{x, y});
    }

    void addItem(List<int[]> free, int type) {
        if (free.isEmpty()) return;
        int[] t = free.remove(0);
        Item it = new Item(); it.x = t[0]; it.y = t[1]; it.type = type; items.add(it);
    }

    void startRound() {
        long seed = netRole == Role.GUEST ? netSeed : new Random().nextLong();
        rnd.setSeed(seed);                                   
        th = mapChoice >= themes.length ? themes[(round - 1) % themes.length] : themes[mapChoice];
        mask = maskFor(th);
        needKeys = 3 + (round >= 3 ? 1 : 0); needPuz = 2;
        timeMax = 240 + (hero == 4 ? 15 : 0); timeLeft = timeMax;
        genMap();
        px = 1 * T + T / 2.0; py = 1 * T + T / 2.0;
        hidden = false; stun = trapCd = boost = scoutT = stealthT = chronoT = skillCd = hideCd = emoteT = 0;
        hideLeft = hero == 3 ? 9 : 6;
        hintUsed = false; keys = puzzles = roundCoins = 0; introT = 7; paused = false; moving = false; escaped = false;
        remote.present = netRole != Role.OFF;
        remote.reset(1 * T + T / 2.0, 1 * T + T / 2.0);
        bots.clear();
        int maxBots = remote.present ? 1 : 2;
        for (int t = 0; t < NUM_HEROES && bots.size() < maxBots; t++) {
            if (t != hero && !(remote.present && t == remote.type) && isHeroUnlocked(t)) {
                Bot b = new Bot(); b.type = t; b.place(1, 1); b.tx = b.x; b.ty = b.y; bots.add(b);
            }
        }
        List<int[]> far = new ArrayList<>();
        for (int[] t : floorTiles) if (distStart[t[1]][t[0]] >= 16) far.add(t);
        int[] mt = far.isEmpty() ? floorTiles.get(floorTiles.size() - 1) : far.get(rnd.nextInt(far.size()));
        mon = new Monster(); mon.place(mt[0], mt[1]); mon.newPatrol(); mon.think();
        mon.sprintT = 0; mon.sprintCd = 2.0;
        monTx = mon.x; monTy = mon.y; netAcc = 0;
        state = State.PLAY;
        sayLocal(NAMES[hero], "WE MADE IT THROUGH THE PORTAL...");
        toast(th.name + " [" + DIFF_NAMES[difficulty] + "] - ROUND " + round);
        if (netRole == Role.HOST) net.send("START " + seed + " " + round + " " + hero + " " + remote.type + " " + mapChoice + " " + difficulty + " " + customString(hero));
    }

    double heroSpeed() { return (hero == 0 ? 1.4 : 1.2) + (boost > 0 ? 0.35 : 0); }
    double chaseSpeed() {
        double base = Math.min(1.15, 0.95 + 0.04 * (round - 1));
        return base * DIFF_CHASE_MULT[difficulty];
    }

    void toast(String s) { toast = s; toastT = 2.4; }
    void sayLocal(String who, String msg) { chat.add(new Chat(who + ": " + msg)); while (chat.size() > 4) chat.remove(0); }
    void say(String who, String msg) { sayLocal(who, msg); if (netRole == Role.HOST) net.send("SAY " + who + ": " + msg); }
    void teamToast(String s) { toast(s); if (netRole == Role.HOST) net.send("TOAST " + s); }
    int teamTotal() { return bots.size() + (remote.present ? 1 : 0); }
    double dist(double x1, double y1, double x2, double y2) { return Math.hypot(x1 - x2, y1 - y2); }

    boolean los(double x1, double y1, double x2, double y2) {
        double d = dist(x1, y1, x2, y2); int n = (int) (d / 4) + 1;
        for (int i = 1; i < n; i++) {
            double t = i / (double) n;
            if (solid((int) ((x1 + (x2 - x1) * t) / T), (int) ((y1 + (y2 - y1) * t) / T))) return false;
        }
        return true;
    }

    boolean spikeUp(int x, int y) { return (((long) (anim / 45.0) + x + y) & 1) == 0; }

    boolean collides(double cx, double cy) {
        double h = 4.5;
        return solid((int) Math.floor((cx - h) / T), (int) Math.floor((cy - h) / T))
            || solid((int) Math.floor((cx + h) / T), (int) Math.floor((cy - h) / T))
            || solid((int) Math.floor((cx - h) / T), (int) Math.floor((cy + h) / T))
            || solid((int) Math.floor((cx + h) / T), (int) Math.floor((cy + h) / T));
    }
    void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastNano) / 1e9);
        lastNano = now;
        step(dt);
    }

    void step(double dt) {
        anim += dt * 60;
        if (toastT > 0) toastT -= dt;
        for (Iterator<Chat> it = chat.iterator(); it.hasNext(); ) { Chat c = it.next(); c.t -= dt; if (c.t <= 0) it.remove(); }
        if (titleMsgT > 0) titleMsgT -= dt;
        if (mapSelMsgT > 0) mapSelMsgT -= dt;
        if (selMsgT > 0) selMsgT -= dt;
        pollNet();
        boolean live = state == State.PLAY || state == State.PUZZLE;
        if (remote.present) { remote.smooth(dt); remote.emoteT -= dt; }
        if (live && netRole == Role.GUEST) smoothGuest(dt);
        if (live && (!paused || netRole != Role.OFF)) { updateWorld(dt); netSync(dt); }
    }

    void smoothGuest(double dt) {
        double f = Math.min(1, dt * 14);
        mon.x += (monTx - mon.x) * f; mon.y += (monTy - mon.y) * f;
        for (Bot b : bots) { b.x += (b.tx - b.x) * f; b.y += (b.ty - b.y) * f; }
    }

    void updateWorld(double dt) {
        double k = dt * 60;
        if (chronoT <= 0) timeLeft -= dt;
        if (timeLeft <= 0) { timeLeft = 0; if (netRole != Role.GUEST) { lose("TIME IS UP!"); return; } }
        introT -= dt; flashT -= dt;
        stun = Math.max(0, stun - dt); trapCd -= dt; boost -= dt; scoutT -= dt;
        stealthT = Math.max(0, stealthT - dt); chronoT = Math.max(0, chronoT - dt);
        skillCd -= dt; hideCd -= dt; emoteT -= dt;
        if (state == State.PUZZLE) updatePuzzle(dt);

        moving = false;
        if (state == State.PLAY && !hidden && !escaped && !paused && stun <= 0) {
            double dx = 0, dy = 0;
            if (down[KeyEvent.VK_LEFT] || down[KeyEvent.VK_A]) dx -= 1;
            if (down[KeyEvent.VK_RIGHT] || down[KeyEvent.VK_D]) dx += 1;
            if (down[KeyEvent.VK_UP] || down[KeyEvent.VK_W]) dy -= 1;
            if (down[KeyEvent.VK_DOWN] || down[KeyEvent.VK_S]) dy += 1;
            if (dx != 0 || dy != 0) {
                if (dx != 0 && dy != 0) { dx *= 0.7071; dy *= 0.7071; }
                double sp = heroSpeed() * k;
                px += dx * sp; if (collides(px, py)) px -= dx * sp;
                py += dy * sp; if (collides(px, py)) py -= dy * sp;
                moving = true;
                if (dx < 0) faceLeft = true; else if (dx > 0) faceLeft = false;
            }
        }
        if (hidden) {
            hideLeft -= dt;
            if (hideLeft <= 0) { hidden = false; hideCd = 3; toast("OUT OF BREATH!"); }
        }
        int ptx = (int) (px / T), pty = (int) (py / T);
        if (map[pty][ptx] == SPIKE && spikeUp(ptx, pty) && trapCd <= 0 && !hidden && !escaped) {
            stun = hero == 2 ? 0.5 : 1.0; trapCd = 2; timeLeft = Math.max(1, timeLeft - 4); flashT = 0.3;
            if (netRole == Role.GUEST) net.send("PEN 4");
            toast("OUCH! SPIKES! -4 SEC");
        }
        if (map[pty][ptx] == PORTAL && !escaped) {
            escaped = true;
            if (netRole == Role.OFF) { win(); return; }
            toast("THROUGH! WAITING FOR YOUR TEAMMATE");
        }
      
        if (netRole == Role.HOST && escaped && remote.escaped) { win(); return; }
        if (!escaped) for (Item it : items) if (!it.taken && it.x == ptx && it.y == pty) pickup(it);

        if (netRole == Role.GUEST) return;                  
        updateMonster(dt, k);
        if (state == State.LOSE) return;
        updateBots(dt, k);
    }

    void pickup(Item it) {
        it.taken = true;
        if (netRole == Role.GUEST) {                          
            net.send("PICK " + items.indexOf(it));
            if (it.type == 2) { boost = 6; toast("SPEED BOOTS!"); }
            return;
        }
        switch (it.type) {
            case 0: keys++; teamToast("KEY FOUND " + keys + "/" + needKeys); checkGate(); break;
            case 1:
                roundCoins++;
                careerCoins++;
                saveIntPref("careerCoins", careerCoins);
                if (careerCoins == 10) teamToast("NEW HERO UNLOCKED: KAI!");
                break;
            case 2: boost = 6; toast("SPEED BOOTS!"); break;
            default: timeLeft += 10; teamToast("+10 SECONDS"); break;
        }
    }

    void remotePick(int idx) {
        if (idx < 0 || idx >= items.size()) return;
        Item it = items.get(idx);
        if (it.taken) return;
        it.taken = true;
        switch (it.type) {
            case 0: keys++; teamToast("KEY FOUND " + keys + "/" + needKeys); checkGate(); break;
            case 1:
                roundCoins++;
                careerCoins++;
                saveIntPref("careerCoins", careerCoins);
                if (careerCoins == 10) teamToast("NEW HERO UNLOCKED: KAI!");
                break;
            case 2: break;                                  
            default: timeLeft += 10; teamToast("+10 SECONDS"); break;
        }
    }

    void checkGate() {
        if (keys >= needKeys && puzzles >= needPuz && map[exitY][exitX] == GATE) {
            map[exitY][exitX] = PORTAL;
            teamToast("THE GATE IS OPEN! RUN TO THE PORTAL!");
            say(NAMES[hero], "THE EXIT IS OPEN!");
        }
    }

    void updateMonster(double dt, double k) {
        boolean seen = false; double bd = 1e9, sx = 0, sy = 0, vis = 7.5 * T;
        if (!hidden && !escaped && stealthT <= 0) {
            double d = dist(mon.x, mon.y, px, py);
            if (d < vis && los(mon.x, mon.y, px, py)) { seen = true; bd = d; sx = px; sy = py; }
        }
        if (remote.present && !remote.hidden && !remote.escaped) {
            double d = dist(mon.x, mon.y, remote.x, remote.y);
            if (d < vis && d < bd && los(mon.x, mon.y, remote.x, remote.y)) { seen = true; bd = d; sx = remote.x; sy = remote.y; }
        }
        for (Bot b : bots) if (b.alive) {
            double d = dist(mon.x, mon.y, b.x, b.y);
            if (d < vis && d < bd && los(mon.x, mon.y, b.x, b.y)) { seen = true; bd = d; sx = b.x; sy = b.y; }
        }
        if (seen) { mon.st = MState.CHASE; mon.lastX = (int) (sx / T); mon.lastY = (int) (sy / T); mon.searchT = 0; }
        else if (mon.st == MState.CHASE) { mon.st = MState.SEARCH; mon.searchT = 0; }
        if (mon.st == MState.SEARCH && mon.cx == mon.lastX && mon.cy == mon.lastY) {
            mon.searchT += dt;
            if (mon.searchT > 2) { mon.st = MState.PATROL; mon.newPatrol(); }
        }
        if (mon.sprintT > 0) {
            mon.sprintT = Math.max(0, mon.sprintT - dt);
            if (mon.sprintT == 0) mon.sprintCd = DIFF_SPRINT_CD[difficulty];
        } else if (mon.sprintCd > 0) {
            mon.sprintCd = Math.max(0, mon.sprintCd - dt);
        } else if (mon.st == MState.CHASE) {
            mon.sprintT = DIFF_SPRINT_DUR[difficulty];
        }
        double burst = mon.sprintT > 0 ? (1.22 + 0.08 * difficulty) : 1.0;
        double baseSp = mon.st == MState.CHASE ? chaseSpeed() * burst : DIFF_PATROL_SP[difficulty];
        double sp = baseSp * (chronoT > 0 ? 0.5 : 1.0);
        if (mon.advance(sp, k)) {
            mon.think();
        }
        if (!hidden && !escaped && stealthT <= 0 && dist(mon.x, mon.y, px, py) < 10) lose("CAUGHT BY THE SHADOW!");
        else if (remote.present && !remote.hidden && !remote.escaped && dist(mon.x, mon.y, remote.x, remote.y) < 10) lose(NAMES[remote.type] + " WAS CAUGHT!");
    }

    void updateBots(double dt, double k) {
        for (Bot b : bots) {
            b.emoteT -= dt; b.chatT -= dt;
            if (!b.alive) continue;
            double d = dist(b.x, b.y, mon.x, mon.y);
            boolean fear = d < 6 * T && los(b.x, b.y, mon.x, mon.y);
            if (fear && !b.warned) { b.warned = true; b.emoteS = "RUN!!"; b.emoteT = 1.8; say(NAMES[b.type], "THE SHADOW IS HERE!"); }
            if (!fear && d > 9 * T) b.warned = false;
            double ox = b.x;
            if (b.advance(fear ? 1.0 : 0.85, k)) botThink(b, fear);
            if (b.x < ox) b.left = true; else if (b.x > ox) b.left = false;
            if (dist(b.x, b.y, mon.x, mon.y) < 10) {
                b.alive = false; b.emoteS = "AAAH!"; b.emoteT = 2;
                say(NAMES[b.type], "I GOT CAUGHT!");
            }
            if (b.chatT <= 0) {
                b.chatT = 9 + rnd.nextInt(8);
                String[] l = BOT_LINES[b.type]; say(NAMES[b.type], l[rnd.nextInt(l.length)]);
            }
        }
    }

    void botThink(Bot b, boolean fear) {
        if (fear) {
            int bx = b.cx, by = b.cy, md = -1;
            for (int[] d : D4) {
                int a = b.cx + d[0], c = b.cy + d[1];
                if (solid(a, c)) continue;
                int dm = Math.abs(a - mon.cx) + Math.abs(c - mon.cy) + rnd.nextInt(2);
                if (dm > md) { md = dm; bx = a; by = c; }
            }
            b.nx = bx; b.ny = by; return;
        }
        if (b.gx < 0 || (b.cx == b.gx && b.cy == b.gy) || rnd.nextInt(60) == 0) {
            int ptx = (int) (px / T), pty = (int) (py / T);
            for (int i = 0; i < 30; i++) {
                int[] t = floorTiles.get(rnd.nextInt(floorTiles.size()));
                if (Math.abs(t[0] - ptx) + Math.abs(t[1] - pty) < 12) { b.gx = t[0]; b.gy = t[1]; break; }
            }
        }
        int[] s = b.gx < 0 ? null : bfsStep(b.cx, b.cy, b.gx, b.gy);
        if (s != null) { b.nx = s[0]; b.ny = s[1]; } else { b.gx = -1; b.nx = b.cx; b.ny = b.cy; }
    }

    void win() {
        lastUnlockedMap = -1;
        int alive = remote.present ? 1 : 0;
        for (Bot b : bots) if (b.alive) { alive++; say(NAMES[b.type], "GG!"); }
        double ratio = timeLeft / timeMax;
        stars = ratio > 0.5 ? 3 : ratio > 0.25 ? 2 : 1;
        saved = alive;
        lastGain = roundCoins * 10 + (int) timeLeft * 2 + alive * 50 + round * 100;
        score += lastGain; totalCoins += roundCoins;
        boolean hadMaya = isHeroUnlocked(3);
        careerWins++;
        saveIntPref("careerWins", careerWins);
        if (!hadMaya && isHeroUnlocked(3)) toast("NEW HERO UNLOCKED: MAYA!");
        if (netRole == Role.HOST) net.send("WIN " + stars + " " + saved + " " + lastGain + " " + score + " " + totalCoins);
        if (hasLockedIndividualMaps()) {
            unlockSel = firstLockedMap();
            state = State.UNLOCKMAP;
        } else {
            state = State.WIN;
        }
    }

    void lose(String why) {
        state = State.LOSE; loseReason = why; hidden = false;
        if (netRole == Role.HOST) net.send("LOSE " + why);
    }

    void interact() {
        int ptx = (int) (px / T), pty = (int) (py / T);
        if (escaped) return;
        if (hidden) { hidden = false; return; }
        if (map[pty][ptx] == LOCKER) {
            if (hideCd > 0) { toast("CATCH YOUR BREATH..."); return; }
            if (mon.st == MState.CHASE && dist(mon.x, mon.y, px, py) < 4 * T) { toast("TOO CLOSE TO HIDE!"); return; }
            hidden = true; hideLeft = hero == 3 ? 9 : 6; px = ptx * T + T / 2.0; py = pty * T + T / 2.0;
            return;
        }
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            int tx = ptx + dx, ty = pty + dy;
            if (tx >= 0 && ty >= 0 && tx < MW && ty < MH && map[ty][tx] == TERM && !termDone[ty][tx]) { startPuzzle(tx, ty); return; }
        }
    }

    void useSkill() {
        if (hero == 0) {
            if (skillCd > 0) { toast("SKILL RECHARGING " + (int) Math.ceil(skillCd) + "S"); return; }
            scoutT = 3.5; skillCd = 14; toast("SCOUT VISION!");
        } else if (hero == 1) {
            if (state == State.PUZZLE) {
                if (pzPhase == 1 && !hintUsed) { hintUsed = true; pzPhase = 0; pzT = 0; pzIn = 0; toast("HINT: PATTERN REPLAYED"); }
                else if (hintUsed) toast("NO HINTS LEFT THIS ROUND");
            } else toast(hintUsed ? "NO HINTS LEFT THIS ROUND" : "USE Q INSIDE A PUZZLE");
        } else if (hero == 2) {
            if (skillCd > 0) { toast("SKILL RECHARGING " + (int) Math.ceil(skillCd) + "S"); return; }
            for (Bot b : bots) if (!b.alive) {
                b.alive = true; b.place((int) (px / T), (int) (py / T)); b.gx = -1; skillCd = 20;
                b.emoteS = "THANKS!"; b.emoteT = 2; toast(NAMES[b.type] + " IS BACK ON HIS FEET!"); return;
            }
            toast("NO ONE NEEDS HELP");
        } else if (hero == 3) {
            if (skillCd > 0) { toast("SKILL RECHARGING " + (int) Math.ceil(skillCd) + "S"); return; }
            stealthT = 4.0; skillCd = 16; toast("SHADOW CLOAK ACTIVE!");
        } else if (hero == 4) {
            if (skillCd > 0) { toast("SKILL RECHARGING " + (int) Math.ceil(skillCd) + "S"); return; }
            chronoT = 5.0; skillCd = 18; toast("TIME FREEZE ACTIVE!");
        }
    }

    void emote(int i) {
        emoteS = EMOTES[i]; emoteT = 2.2;
        if (netRole == Role.GUEST) { net.send("EMO " + i); return; }    
        say(NAMES[hero], EMOTES[i]);
        if (netRole == Role.HOST) net.send("EB " + EMOTES[i]);
    }

    void startPuzzle(int tx, int ty) {
        int len = Math.min(6, 4 + Math.min(round - 1, 2)) - (hero == 1 ? 1 : 0);
        pzSeq = new int[len];
        for (int i = 0; i < len; i++) pzSeq[i] = rnd.nextInt(4);
        pzPhase = 0; pzT = 0; pzIn = 0; pzTx = tx; pzTy = ty; pzMsg = ""; pzMsgT = 0; state = State.PUZZLE;
    }

    void updatePuzzle(double dt) {
        pzT += dt; pzMsgT -= dt; pzFlashT -= dt;
        if (pzPhase == 0 && (int) (pzT / 0.8) >= pzSeq.length) { pzPhase = 1; pzIn = 0; }
    }

    void puzzleInput(int dir) {
        if (pzPhase != 1) return;
        pzFlash = dir; pzFlashT = 0.25;
        if (dir == pzSeq[pzIn]) {
            pzIn++;
            if (pzIn >= pzSeq.length) {
                boolean first = !termDone[pzTy][pzTx];
                termDone[pzTy][pzTx] = true; state = State.PLAY;
                if (netRole == Role.GUEST) net.send("PUZ " + pzTx + " " + pzTy);    
                else if (first) {
                    puzzles++;
                    if (netRole == Role.HOST) net.send("TERM " + pzTx + " " + pzTy);
                    teamToast("PUZZLE SOLVED " + puzzles + "/" + needPuz); checkGate();
                }
            }
        } else {
            if (netRole == Role.GUEST) net.send("PEN 3");
            timeLeft = Math.max(1, timeLeft - 3); pzPhase = 0; pzT = 0; pzIn = 0; pzMsg = "WRONG! -3 SEC"; pzMsgT = 1.6;
        }
    }

    @Override public void keyPressed(KeyEvent e) {
        int c = e.getKeyCode();
        boolean was = c < down.length && down[c];
        if (c < down.length) down[c] = true;
        if (!was) onPress(c);
    }
    @Override public void keyReleased(KeyEvent e) { int c = e.getKeyCode(); if (c < down.length) down[c] = false; }
    @Override public void keyTyped(KeyEvent e) { }

    boolean isLeft(int c) { return c == KeyEvent.VK_LEFT || c == KeyEvent.VK_A; }
    boolean isRight(int c) { return c == KeyEvent.VK_RIGHT || c == KeyEvent.VK_D; }
    boolean isEnter(int c) { return c == KeyEvent.VK_ENTER || c == KeyEvent.VK_SPACE; }

    boolean isUp(int c) { return c == KeyEvent.VK_UP || c == KeyEvent.VK_W; }
    boolean isDown(int c) { return c == KeyEvent.VK_DOWN || c == KeyEvent.VK_S; }

    void cycleCustom(int dir) {
        switch (custRow) {
            case 0: custHair[hero] = (custHair[hero] + dir + HAIR_COLS.length) % HAIR_COLS.length; break;
            case 1: custSkin[hero] = (custSkin[hero] + dir + SKIN_COLS.length) % SKIN_COLS.length; break;
            case 2: custShirt[hero] = (custShirt[hero] + dir + SHIRT_COLS.length) % SHIRT_COLS.length; break;
            case 3: custPants[hero] = (custPants[hero] + dir + PANTS_COLS.length) % PANTS_COLS.length; break;
            case 4: custAcc[hero] = (custAcc[hero] + dir + ACC_NAMES.length) % ACC_NAMES.length; break;
            default: break;
        }
    }

    String customString(int h) {
        return custHair[h] + " " + custSkin[h] + " " + custShirt[h] + " " + custPants[h] + " " + custAcc[h];
    }

    void onPress(int c) {
        switch (state) {
            case TITLE:
                if (isUp(c)) menuSel = (menuSel + 2) % 3;
                else if (isDown(c)) menuSel = (menuSel + 1) % 3;
                else if (c == KeyEvent.VK_H) state = State.HOWTO;
                else if (isEnter(c)) {
                    if (menuSel == 0) { net.close(); netRole = Role.OFF; remote.present = false; state = State.SELECT; }
                    else if (menuSel == 1) { multiSel = 0; state = State.MULTI; }
                    else state = State.HOWTO;
                }
                break;
            case HOWTO:
                if (isEnter(c) || c == KeyEvent.VK_ESCAPE || c == KeyEvent.VK_H) state = State.TITLE;
                break;
            case MULTI:
                if (isUp(c)) multiSel = (multiSel + 2) % 3;
                else if (isDown(c)) multiSel = (multiSel + 1) % 3;
                else if (c == KeyEvent.VK_ESCAPE) state = State.TITLE;
                else if (isEnter(c)) {
                    if (multiSel == 0) startHosting(); else if (multiSel == 1) startJoining(); else state = State.TITLE;
                }
                break;
            case LOBBY:
                if (c == KeyEvent.VK_ESCAPE) { net.close(); netRole = Role.OFF; wasUp = false; state = State.MULTI; }
                break;
            case WAIT:
                if (c == KeyEvent.VK_ESCAPE) leaveNet("");
                break;
            case SELECT:
                if (isLeft(c)) sel = (sel + NUM_HEROES - 1) % NUM_HEROES;
                else if (isRight(c)) sel = (sel + 1) % NUM_HEROES;
                else if (c == KeyEvent.VK_ESCAPE) { if (netRole != Role.OFF) leaveNet(""); else state = State.TITLE; }
                else if (isEnter(c)) {
                    if (!isHeroUnlocked(sel)) {
                        selMsg = "LOCKED! " + UNLOCK_TASK[sel] + " (" + heroUnlockProgress(sel) + ")";
                        selMsgT = 2.5;
                        break;
                    }
                    hero = sel;
                    custRow = 0;
                    state = State.CUSTOMIZE;
                }
                break;
            case CUSTOMIZE:
                if (isUp(c)) custRow = (custRow + 5) % 6;
                else if (isDown(c)) custRow = (custRow + 1) % 6;
                else if (isLeft(c)) { if (custRow < 5) cycleCustom(-1); }
                else if (isRight(c)) { if (custRow < 5) cycleCustom(1); }
                else if (c == KeyEvent.VK_ESCAPE) state = State.SELECT;
                else if (isEnter(c)) {
                    if (custRow < 5) {
                        cycleCustom(1);
                    } else {
                        if (netRole == Role.GUEST) {
                            net.send("HERO " + hero + " " + customString(hero));
                            state = State.WAIT;
                        } else {
                            diffSel = difficulty;
                            state = State.DIFFSEL;
                        }
                    }
                }
                break;
            case DIFFSEL:
                if (isLeft(c)) diffSel = (diffSel + 2) % 3;
                else if (isRight(c)) diffSel = (diffSel + 1) % 3;
                else if (c == KeyEvent.VK_ESCAPE) state = State.CUSTOMIZE;
                else if (isEnter(c)) {
                    difficulty = diffSel;
                    state = State.MAPSEL;
                }
                break;
            case MAPSEL:
                if (isLeft(c)) msel = (msel + 5) % 6;
                else if (isRight(c)) msel = (msel + 1) % 6;
                else if (isUp(c) || isDown(c)) msel = (msel + 3) % 6;
                else if (c == KeyEvent.VK_ESCAPE) state = State.DIFFSEL;
                else if (isEnter(c)) {
                    if (!isMapUnlocked(msel)) {
                        mapSelMsg = "COMPLETE A GAME FIRST TO UNLOCK!";
                        mapSelMsgT = 2.5;
                        break;
                    }
                    mapChoice = msel; round = 1; score = 0; totalCoins = 0;
                    if (netRole == Role.HOST) {
                        hostReady = true;
                        if (guestHero >= 0) hostBegin(); else state = State.WAIT;
                    } else startRound();
                }
                break;
            case UNLOCKMAP: {
                List<Integer> locked = lockedMapIndices();
                if (locked.isEmpty()) { state = State.WIN; break; }
                int pos = locked.indexOf(unlockSel);
                if (pos < 0) pos = 0;
                if (isLeft(c) || isUp(c)) {
                    unlockSel = locked.get((pos + locked.size() - 1) % locked.size());
                } else if (isRight(c) || isDown(c)) {
                    unlockSel = locked.get((pos + 1) % locked.size());
                } else if (isEnter(c)) {
                    unlockChosenMap(unlockSel);
                    state = State.WIN;
                }
                break;
            }
            case PLAY:
                if (c == KeyEvent.VK_ESCAPE || c == KeyEvent.VK_P) { paused = !paused; break; }
                if (paused) {
                    if (c == KeyEvent.VK_ENTER) { paused = false; if (netRole != Role.OFF) leaveNet(""); else state = State.TITLE; }
                    break;
                }
                if (c == KeyEvent.VK_E) interact();
                else if (c == KeyEvent.VK_Q) useSkill();
                else if (c >= KeyEvent.VK_1 && c <= KeyEvent.VK_4) emote(c - KeyEvent.VK_1);
                break;
            case PUZZLE:
                if (c == KeyEvent.VK_ESCAPE) state = State.PLAY;
                else if (c == KeyEvent.VK_Q) useSkill();
                else if (c == KeyEvent.VK_UP || c == KeyEvent.VK_W) puzzleInput(0);
                else if (isRight(c)) puzzleInput(1);
                else if (c == KeyEvent.VK_DOWN || c == KeyEvent.VK_S) puzzleInput(2);
                else if (isLeft(c)) puzzleInput(3);
                break;
            case WIN:
                if (netRole != Role.GUEST && (c == KeyEvent.VK_ENTER || c == KeyEvent.VK_SPACE)) { round++; startRound(); }
                else if (c == KeyEvent.VK_ESCAPE) { if (netRole != Role.OFF) leaveNet(""); else state = State.TITLE; }
                break;
            case LOSE:
                if (netRole != Role.GUEST && (c == KeyEvent.VK_ENTER || c == KeyEvent.VK_SPACE)) startRound();
                else if (c == KeyEvent.VK_ESCAPE) { if (netRole != Role.OFF) leaveNet(""); else state = State.TITLE; }
                break;
        }
    }

    void startHosting() {
        net.close(); wasUp = false; guestHero = -1; hostReady = false;
        netRole = Role.HOST; hostIps = Net.localAddresses();
        net.host(Net.PORT); state = State.LOBBY;
    }

    void startJoining() {
        Object r = JOptionPane.showInputDialog(this, "Host IP address (add :port if the host changed it):", "Join a game",
                JOptionPane.QUESTION_MESSAGE, null, null, lastIp);
        Arrays.fill(down, false);                            
        requestFocusInWindow();
        if (r == null) return;
        String a = r.toString().trim();
        if (a.isEmpty()) return;
        int port = Net.PORT, ci = a.lastIndexOf(':');
        if (ci > 0) {
            try { port = Integer.parseInt(a.substring(ci + 1).trim()); a = a.substring(0, ci).trim(); } catch (NumberFormatException ignored) { }
        }
        lastIp = a; joinAddr = a + ":" + port;
        net.close(); wasUp = false; netRole = Role.GUEST;
        net.join(a, port); state = State.LOBBY;
    }

    void leaveNet(String msg) {
        net.close(); netRole = Role.OFF; wasUp = false; remote.present = false;
        hostReady = false; guestHero = -1; paused = false;
        state = State.TITLE; titleMsg = msg; titleMsgT = msg.isEmpty() ? 0 : 4;
    }

    void hostBegin() {
        if (guestHero == hero) guestHero = (hero + 1) % NUM_HEROES;    
        remote.type = guestHero; hostReady = false;
        startRound();
    }

    void pollNet() {
        if (netRole == Role.OFF) return;
        String m;
        while ((m = net.inbox.poll()) != null) handleNet(m);
        if (net.connected) {
            wasUp = true;
            if (state == State.LOBBY) state = State.SELECT;
        } else if (wasUp) leaveNet("CONNECTION LOST");
    }

    void netSync(double dt) {
        if (netRole == Role.OFF || !net.connected || (state != State.PLAY && state != State.PUZZLE)) return;
        netAcc += dt;
        if (netAcc < 0.05) return;
        netAcc = 0;
        if (netRole == Role.GUEST)
            net.send("POS " + (int) px + " " + (int) py + " " + (faceLeft ? 1 : 0) + " " + (hidden ? 1 : 0) + " " + (escaped ? 1 : 0));
        else net.send(snapshot());
    }

    String snapshot() {
        StringBuilder sb = new StringBuilder("S ");
        sb.append((int) (timeLeft * 10)).append(' ').append(keys).append(' ').append(puzzles).append(' ')
          .append(map[exitY][exitX] == PORTAL ? 1 : 0).append(' ').append(roundCoins).append(' ')
          .append((int) mon.x).append(' ').append((int) mon.y).append(' ').append(mon.st.ordinal()).append(' ')
          .append((int) px).append(' ').append((int) py).append(' ').append(faceLeft ? 1 : 0).append(' ')
          .append(hidden ? 1 : 0).append(' ').append(escaped ? 1 : 0).append(' ').append(bots.size());
        for (Bot b : bots)
            sb.append(' ').append(b.type).append(' ').append((int) b.x).append(' ').append((int) b.y)
              .append(' ').append(b.alive ? 1 : 0).append(' ').append(b.left ? 1 : 0);
        sb.append(' ');
        for (Item it : items) sb.append(it.taken ? '1' : '0');
        return sb.toString();
    }

    static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    void handleNet(String m) {
        int sp = m.indexOf(' ');
        String cmd = sp < 0 ? m : m.substring(0, sp), rest = sp < 0 ? "" : m.substring(sp + 1);
        String[] p = rest.isEmpty() ? new String[0] : rest.split(" ");
        try {
            if (netRole == Role.HOST) hostMsg(cmd, p); else guestMsg(cmd, rest, p);
        } catch (RuntimeException ignored) {}
    }

    void hostMsg(String cmd, String[] p) {
        switch (cmd) {
            case "HERO":
                guestHero = clamp(Integer.parseInt(p[0]), 0, NUM_HEROES - 1);
                if (p.length >= 6) {
                    for (int i = 0; i < 5; i++) remoteCust[i] = clamp(Integer.parseInt(p[1 + i]), 0, 10);
                } else {
                    remoteCust = new int[]{0, 0, guestHero, 0, 0};
                }
                if (hostReady) hostBegin();
                break;
            case "POS":
                remote.setTarget(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
                remote.left = p[2].equals("1"); remote.hidden = p[3].equals("1"); remote.escaped = p[4].equals("1");
                break;
            case "PICK": remotePick(Integer.parseInt(p[0])); break;
            case "PUZ": {
                int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]);
                if (x >= 0 && y >= 0 && x < MW && y < MH && map[y][x] == TERM && !termDone[y][x]) {
                    termDone[y][x] = true; puzzles++;
                    net.send("TERM " + x + " " + y);
                    teamToast("PUZZLE SOLVED " + puzzles + "/" + needPuz); checkGate();
                }
                break; }
            case "PEN": timeLeft = Math.max(1, timeLeft - clamp(Integer.parseInt(p[0]), 0, 10)); break;
            case "EMO": {
                int i = Integer.parseInt(p[0]);
                if (i >= 0 && i < EMOTES.length) { remote.emoteS = EMOTES[i]; remote.emoteT = 2.2; say(NAMES[remote.type], EMOTES[i]); }
                break; }
            default: break;
        }
    }

    void guestMsg(String cmd, String rest, String[] p) {
        switch (cmd) {
            case "START":
                netSeed = Long.parseLong(p[0]); round = Integer.parseInt(p[1]);
                remote.type = clamp(Integer.parseInt(p[2]), 0, NUM_HEROES - 1); hero = clamp(Integer.parseInt(p[3]), 0, NUM_HEROES - 1);
                mapChoice = clamp(Integer.parseInt(p[4]), 0, MIXED);
                if (p.length >= 11) {
                    difficulty = clamp(Integer.parseInt(p[5]), 0, 2);
                    for (int i = 0; i < 5; i++) remoteCust[i] = clamp(Integer.parseInt(p[6 + i]), 0, 10);
                } else if (p.length >= 10) {
                    for (int i = 0; i < 5; i++) remoteCust[i] = clamp(Integer.parseInt(p[5 + i]), 0, 10);
                } else {
                    remoteCust = new int[]{0, 0, remote.type, 0, 0};
                }
                startRound();
                break;
            case "S": applySnapshot(p); break;
            case "TOAST": toast(rest); break;
            case "TERM": {
                int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]);
                if (x >= 0 && y >= 0 && x < MW && y < MH) termDone[y][x] = true;
                break; }
            case "SAY": chat.add(new Chat(rest)); while (chat.size() > 4) chat.remove(0); break;
            case "EB": remote.emoteS = rest; remote.emoteT = 2.2; break;
            case "WIN":
                if (state == State.PLAY || state == State.PUZZLE) {
                    lastUnlockedMap = -1;
                    stars = Integer.parseInt(p[0]); saved = Integer.parseInt(p[1]); lastGain = Integer.parseInt(p[2]);
                    score = Integer.parseInt(p[3]); totalCoins = Integer.parseInt(p[4]);
                    careerWins++;
                    careerCoins += roundCoins;
                    saveIntPref("careerWins", careerWins);
                    saveIntPref("careerCoins", careerCoins);
                    if (hasLockedIndividualMaps()) {
                        unlockSel = firstLockedMap();
                        state = State.UNLOCKMAP;
                    } else {
                        state = State.WIN;
                    }
                }
                break;
            case "LOSE":
                if (state == State.PLAY || state == State.PUZZLE) { loseReason = rest; hidden = false; state = State.LOSE; }
                break;
            default: break;
        }
    }

    void applySnapshot(String[] p) {
        if (state != State.PLAY && state != State.PUZZLE) return;
        timeLeft = Integer.parseInt(p[0]) / 10.0; keys = Integer.parseInt(p[1]); puzzles = Integer.parseInt(p[2]);
        if (p[3].equals("1") && map[exitY][exitX] == GATE) map[exitY][exitX] = PORTAL;
        roundCoins = Integer.parseInt(p[4]);
        monTx = Integer.parseInt(p[5]); monTy = Integer.parseInt(p[6]);
        int ms = Integer.parseInt(p[7]);
        if (ms >= 0 && ms < MState.values().length) mon.st = MState.values()[ms];
        if (dist(mon.x, mon.y, monTx, monTy) > 48) { mon.x = monTx; mon.y = monTy; }
        remote.setTarget(Integer.parseInt(p[8]), Integer.parseInt(p[9]));
        remote.left = p[10].equals("1"); remote.hidden = p[11].equals("1"); remote.escaped = p[12].equals("1");
        int nb = Integer.parseInt(p[13]);
        for (int i = 0; i < nb && i < bots.size(); i++) {
            int o = 14 + i * 5; Bot b = bots.get(i);
            b.tx = Integer.parseInt(p[o + 1]); b.ty = Integer.parseInt(p[o + 2]);
            b.alive = p[o + 3].equals("1"); b.left = p[o + 4].equals("1");
            if (dist(b.x, b.y, b.tx, b.ty) > 48) { b.x = b.tx; b.y = b.ty; }
        }
        String tk = p[14 + nb * 5];
        for (int i = 0; i < items.size() && i < tk.length(); i++) if (tk.charAt(i) == '1') items.get(i).taken = true;
    }

    void c(int rgb) { g.setColor(new Color(rgb)); }
    void fr(int x, int y, int w, int h, int rgb) { c(rgb); g.fillRect(x, y, w, h); }
    void fa(int x, int y, int w, int h, int rgb, int alpha) { g.setColor(new Color((alpha << 24) | rgb, true)); g.fillRect(x, y, w, h); }
    static class TextDraw {
        final String s; final int x, y, rgb, sc;
        TextDraw(String s, int x, int y, int rgb, int sc) {
            this.s = s; this.x = x; this.y = y; this.rgb = rgb; this.sc = sc;
        }
    }
    final List<TextDraw> textQueue = new ArrayList<>();

    Font fontFor(int sc) {
        int size = sc == 1 ? 6 : sc * 6;
        return new Font("Arial", sc >= 2 ? Font.BOLD : Font.PLAIN, size);
    }

    Font screenFontFor(int sc, double scaleY) {
        int baseSize = sc == 1 ? 6 : sc * 6;
        int pt = Math.max(10, (int) Math.round(baseSize * scaleY));
        return new Font("Arial", Font.BOLD, pt);
    }

    int tw(String s, int sc) {
        g.setFont(fontFor(sc));
        return g.getFontMetrics().stringWidth(s.toUpperCase());
    }

    void text(String s, int x, int y, int rgb, int sc) {
        textQueue.add(new TextDraw(s.toUpperCase(), x, y, rgb, sc));
    }
    void stext(String s, int x, int y, int rgb, int sc) { text(s, x + 1, y + 1, 0x05060F, sc); text(s, x, y, rgb, sc); }
    void textC(String s, int y, int rgb, int sc) { stext(s, (VW - tw(s, sc)) / 2, y, rgb, sc); }

    void renderTextOverlay(Graphics2D g2, int ox, int oy, int w, int h) {
        double sx = w / (double) VW, sy = h / (double) VH;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        for (TextDraw td : textQueue) {
            g2.setFont(screenFontFor(td.sc, sy));
            FontMetrics fm = g2.getFontMetrics();
            int dx = ox + (int) Math.round(td.x * sx);
            int dy = oy + (int) Math.round(td.y * sy) + fm.getAscent() - 1;
            g2.setColor(new Color(td.rgb));
            g2.drawString(td.s, dx, dy);
        }
    }

    void img(BufferedImage im, int x, int y) { g.drawImage(im, x, y, null); }
    void img(BufferedImage im, int x, int y, boolean flip) {
        if (flip) g.drawImage(im, x + im.getWidth(), y, -im.getWidth(), im.getHeight(), null); else g.drawImage(im, x, y, null);
    }
    void imgScaled(BufferedImage im, int x, int y, int sc) { g.drawImage(im, x, y, im.getWidth() * sc, im.getHeight() * sc, null); }

    void arrow(int cx, int cy, int dir, int s, int rgb) {
        c(rgb);
        int[] xs, ys;
        switch (dir) {
            case 0: xs = new int[]{cx, cx - s, cx + s}; ys = new int[]{cy - s, cy, cy}; g.fillPolygon(xs, ys, 3); g.fillRect(cx - s / 2, cy, s, s); break;
            case 2: xs = new int[]{cx, cx - s, cx + s}; ys = new int[]{cy + s, cy, cy}; g.fillPolygon(xs, ys, 3); g.fillRect(cx - s / 2, cy - s, s, s); break;
            case 3: xs = new int[]{cx - s, cx, cx}; ys = new int[]{cy, cy - s, cy + s}; g.fillPolygon(xs, ys, 3); g.fillRect(cx, cy - s / 2, s, s); break;
            default: xs = new int[]{cx + s, cx, cx}; ys = new int[]{cy, cy - s, cy + s}; g.fillPolygon(xs, ys, 3); g.fillRect(cx - s, cy - s / 2, s, s); break;
        }
    }

    void panel(int x, int y, int w, int h, int border) {
        fr(x - 1, y - 1, w + 2, h + 2, border); fr(x, y, w, h, CARD);
    }

    void render() {
        hot.clear();
        textQueue.clear();
        switch (state) {
            case TITLE: drawTitle(); break;
            case HOWTO: drawHowTo(); break;
            case MULTI: drawMulti(); break;
            case LOBBY: drawLobby(); break;
            case WAIT: drawWait(); break;
            case SELECT: drawSelect(); break;
            case CUSTOMIZE: drawCustomize(); break;
            case DIFFSEL: drawDiffSel(); break;
            case MAPSEL: drawMapSel(); break;
            case UNLOCKMAP: drawUnlockMap(); break;
            default:
                drawWorld(); drawHud();
                if (state == State.PUZZLE) drawPuzzle();
                if (state == State.WIN) drawWin();
                if (state == State.LOSE) drawLose();
                if (paused && state == State.PLAY) {
                    fa(0, 0, VW, VH, 0x000000, netRole != Role.OFF ? 110 : 150);
                    textC("PAUSED", 90, WHITE, 3);
                    if (netRole != Role.OFF) textC("THE GAME KEEPS RUNNING ONLINE", 118, PINK, 1);
                    textC("ESC: RESUME     ENTER: " + (netRole != Role.OFF ? "LEAVE GAME" : "QUIT TO TITLE"), 130, GRAY, 1);
                }
        }
    }

    void drawBackdrop() {
        for (int y = 0; y < VH; y += 6) {
            double f = y / (double) VH;
            int r = (int) (10 + 34 * f), gg = (int) (13 + 14 * f), b = (int) (28 + 44 * f);
            fr(0, y, VW, 6, (r << 16) | (gg << 8) | b);
        }
        Random r = new Random(7);
        for (int i = 0; i < 60; i++) {
            int x = r.nextInt(VW), y = r.nextInt(150);
            if (((int) (anim / 20) + i) % 7 != 0) fr(x, y, 1, 1, i % 3 == 0 ? TEAL : 0xB8BCD8);
        }
    }

    void drawTitle() {
        drawBackdrop();
        fr(0, 0, VW, 3, TEAL);
        c(0xE6E2F4); g.fillOval(262, 22, 28, 28); c(0xC5C0DC); g.fillOval(270, 30, 6, 6); g.fillOval(278, 38, 4, 4);
        fr(0, 176, VW, 64, 0x0A0C18);
        for (int i = 0; i < 9; i++) { int h = 14 + (i * 37) % 22; fr(i * 38 + 6, 176 - h, 10, h, 0x0A0C18); fr(i * 38 + 4, 176 - h, 14, 3, 0x0A0C18); }
        for (int x = 0; x < VW; x += 16) for (int y = 192; y < VH; y += 16) fr(x, y, 15, 1, 0x141830);
        imgScaled(themes[0].portal[(int) (anim / 8) % 4], 210, 96, 5);
        double bob = Math.sin(anim / 25) * 3;
        imgScaled(monImg(true), 140, 118 + (int) bob, 3);
        for (int i = 0; i < 3; i++) {
            int x = 24 + i * 22 + (int) ((anim / 3) % 6), y = 168 + ((int) (anim / 6 + i) % 2 == 0 ? -1 : 0);
            imgScaled(heroImg(i), x, y, 2);
        }
        stext("ADVENTURE - SURVIVAL - PUZZLE", 24, 14, TEAL, 1);
        stext("SHADOW", 22, 30, WHITE, 6);
        stext("ESCAPE", 22, 66, WHITE, 6);
        String[] items = {"SINGLE PLAYER", "MULTIPLAYER", "HOW TO PLAY"};
        for (int i = 0; i < items.length; i++) {
            int bx = 100, by = 181 + i * 16, bw = 120, bh = 13;
            boolean on = i == menuSel;
            fr(bx - 1, by - 1, bw + 2, bh + 2, on ? TEAL : 0x2A3150); fr(bx, by, bw, bh, on ? 0x1F3A44 : CARD);
            text(items[i], bx + (bw - tw(items[i], 1)) / 2, by + 4, on ? WHITE : GRAY, 1);
            addHot(bx, by, bw, bh);
        }
        textC("ARROWS + ENTER OR CLICK", 231, GRAY, 1);
        if (titleMsgT > 0) stext(titleMsg, 22, 102, PINK, 1);
    }

    void drawMulti() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("MULTIPLAYER", 12, WHITE, 3);
        textC("TWO PLAYERS ESCAPE TOGETHER ONLINE", 44, TEAL, 1);
        String[] it = {"HOST A GAME", "JOIN A GAME", "BACK"};
        String[] sub = {"YOU PICK THE MAP AND SHARE YOUR IP", "TYPE THE IP ADDRESS OF THE HOST", ""};
        for (int i = 0; i < 3; i++) {
            int bx = 50, by = 66 + i * 40, bw = 220, bh = 32;
            boolean on = i == multiSel;
            panel(bx, by, bw, bh, on ? TEAL : 0x2A3150);
            if (sub[i].isEmpty()) text(it[i], bx + (bw - tw(it[i], 2)) / 2, by + 9, on ? WHITE : GRAY, 2);
            else {
                text(it[i], bx + (bw - tw(it[i], 2)) / 2, by + 5, on ? WHITE : GRAY, 2);
                text(sub[i], bx + (bw - tw(sub[i], 1)) / 2, by + 21, on ? TEAL : GRAY, 1);
            }
            addHot(bx, by, bw, bh);
        }
        textC("PLAY ON THE SAME WIFI/LAN OR FORWARD PORT " + Net.PORT, 196, AMBER, 1);
        textC("THE THIRD HERO JOINS YOU AS AN AI SQUADMATE", 208, GRAY, 1);
        textC("IF YOU PICK THE SAME HERO THE HOST KEEPS IT", 218, GRAY, 1);
    }

    void drawLobby() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        boolean host = netRole == Role.HOST;
        textC(host ? "HOSTING A GAME" : "JOINING A GAME", 16, WHITE, 2);
        panel(30, 50, 260, 110, PURPLE);
        String dots = "...".substring(0, 1 + (int) (anim / 20) % 3);
        if (!net.error.isEmpty()) {
            textC(net.error, 84, PINK, 1);
            textC(host ? "THE PORT MAY ALREADY BE IN USE" : "CHECK THE IP AND THAT THE HOST IS WAITING", 100, GRAY, 1);
        } else if (host) {
            text("WAITING FOR A PLAYER" + dots, 42, 60, WHITE, 1);
            text("YOUR FRIEND JOINS WITH THIS ADDRESS:", 42, 78, TEAL, 1);
            for (int i = 0; i < Math.min(3, hostIps.size()); i++) text(hostIps.get(i), 42, 92 + i * 16, AMBER, 2);
            text("PORT " + Net.PORT, 42, 144, GRAY, 1);
        } else text("CONNECTING TO " + joinAddr + dots, 42, 84, WHITE, 1);
        textC("ESC: BACK", 180, GRAY, 1);
    }

    void drawWait() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("ONLINE LOBBY", 20, WHITE, 2);
        textC(netRole == Role.GUEST ? "WAITING FOR THE HOST TO PICK A MAP" : "WAITING FOR YOUR TEAMMATE TO PICK A HERO", 96, TEAL, 1);
        imgScaled(heroImg(hero), 148, 114, 2);
        textC("YOU ARE " + NAMES[hero], 150, BASE_COL[hero], 1);
        textC("ESC: LEAVE", 200, GRAY, 1);
    }

    void drawLockIcon(int cx, int cy, int rgb) {
        fr(cx - 3, cy - 6, 6, 1, rgb);
        fr(cx - 4, cy - 5, 1, 4, rgb);
        fr(cx + 3, cy - 5, 1, 4, rgb);
        fr(cx - 5, cy - 1, 10, 7, rgb);
        fr(cx - 1, cy + 1, 2, 3, 0x0E1220);
    }

    void drawDiffSel() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("SELECT DIFFICULTY", 10, WHITE, 2);
        textC("ROUND TIME: 4:00   SHADOW SPRINT + COOLDOWN", 28, TEAL, 1);
        String[] speedStats = {
            "SPEED: 0.88X  |  SPRINT: 2.5S",
            "SPEED: 1.12X  |  SPRINT: 3.5S",
            "SPEED: 1.38X  |  SPRINT: 4.5S"
        };
        String[] cdStats = {
            "COOLDOWN: 7.0S REST",
            "COOLDOWN: 5.5S REST",
            "COOLDOWN: 4.0S REST"
        };
        for (int i = 0; i < 3; i++) {
            int x = 8 + i * 104, y = 44, w = 96, h = 132;
            boolean on = i == diffSel;
            int col = DIFF_COLS[i];
            panel(x, y, w, h, on ? col : 0x2A3150);
            addHot(x, y, w, h);
            if (on) fr(x, y, w, 2, col);
            int by = on && (int) (anim / 10) % 2 == 0 ? -2 : 0;
            imgScaled(monImg(i == 2), x + 28, y + 10 + by, 3);
            text(DIFF_NAMES[i], x + (w - tw(DIFF_NAMES[i], 2)) / 2, y + 62, on ? col : WHITE, 2);
            text(DIFF_DESC[i][0], x + 4, y + 80, WHITE, 1);
            text(DIFF_DESC[i][1], x + 4, y + 90, GRAY, 1);
            text(speedStats[i], x + 4, y + 104, col, 1);
            text(cdStats[i], x + 4, y + 114, AMBER, 1);
        }
        textC("< >  CHOOSE     ENTER  NEXT: MAP SELECT", 190, WHITE, 1);
        textC("ESC  BACK TO CUSTOMIZE", 204, GRAY, 1);
    }

    void drawMapSel() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("CHOOSE YOUR MAP", 9, WHITE, 2);
        int pf = (int) (anim / 8) % 4;
        for (int i = 0; i <= MIXED; i++) {
            int x = 8 + (i % 3) * 104, y = 24 + (i / 3) * 78, w = 96, h = 72;
            boolean on = i == msel;
            boolean unlocked = isMapUnlocked(i);
            int border = on ? (unlocked ? TEAL : PINK) : 0x2A3150;
            panel(x, y, w, h, border);
            addHot(x, y, w, h);
            for (int t = 0; t < 6; t++) {
                Theme a = i < MIXED ? themes[i] : themes[t % MIXED];
                img(a.wall, x + t * T, y);
                BufferedImage under = t == 5 ? a.portal[pf] : t == 1 ? a.term : t == 3 ? a.locker : t == 4 ? a.spikeOn : a.floor;
                img(under, x + t * T, y + T);
            }
            if (!unlocked) {
                fa(x, y, w, h, 0x05060F, 165);
                drawLockIcon(x + w / 2, y + 16, on ? PINK : GOLD);
            } else if (!on) {
                fa(x, y, w, 2 * T, 0x000000, 100);
            }
            String nm = i < MIXED ? themes[i].name : "MIXED MAPS";
            text(nm, x + (w - tw(nm, 1)) / 2, y + 36, !unlocked ? (on ? PINK : GRAY) : (on ? WHITE : GRAY), 1);
            if (!unlocked) {
                String lk = "LOCKED";
                text(lk, x + (w - tw(lk, 1)) / 2, y + 48, on ? PINK : AMBER, 1);
                String unlockHint = (i == MIXED) ? "UNLOCK ALL 5 MAPS FIRST" : "WIN A GAME TO UNLOCK";
                text(unlockHint, x + 4, y + 60, GRAY, 1);
            } else {
                text(MAP_DESC[i][0], x + 4, y + 46, GRAY, 1);
                text(MAP_DESC[i][1], x + 4, y + 54, GRAY, 1);
                text(MAP_DESC[i][2], x + 4, y + 63, on ? AMBER : GRAY, 1);
            }
        }
        if (mapSelMsgT > 0) {
            textC(mapSelMsg, 184, PINK, 1);
        } else {
            textC(isMapUnlocked(msel) ? "ARROWS  CHOOSE     ENTER  START" : "LOCKED - WIN A GAME FIRST TO UNLOCK",
                  184, isMapUnlocked(msel) ? WHITE : PINK, 1);
        }
        textC(netRole == Role.HOST ? "YOUR TEAMMATE PLAYS THIS MAP WITH YOU" : "ESC  BACK", 196, netRole == Role.HOST ? TEAL : GRAY, 1);
    }

    void drawUnlockMap() {
        drawBackdrop(); fr(0, 0, VW, 3, GOLD);
        textC("VICTORY REWARD!", 10, GOLD, 2);
        textC("CHOOSE ONE NEW MAP TO UNLOCK", 28, TEAL, 1);

        List<Integer> locked = lockedMapIndices();
        int count = locked.size();
        int w = 96, h = 84, gap = 8;
        int cols = Math.min(2, count);
        int rows = (count + 1) / 2;
        int startY = rows == 1 ? 74 : 44;

        int pf = (int) (anim / 8) % 4;
        for (int idx = 0; idx < count; idx++) {
            int m = locked.get(idx);
            int col = idx % cols;
            int row = idx / cols;
            int rowItems = (row == rows - 1 && count % 2 == 1) ? 1 : cols;
            int rowW = rowItems * w + (rowItems - 1) * gap;
            int x = (VW - rowW) / 2 + col * (w + gap);
            int y = startY + row * (h + 10);

            boolean on = (m == unlockSel);
            panel(x, y, w, h, on ? GOLD : 0x2A3150);
            addHot(x, y, w, h);
            if (on) fr(x, y, w, 2, GOLD);

            Theme a = themes[m];
            for (int t = 0; t < 6; t++) {
                img(a.wall, x + t * T, y + 2);
                BufferedImage under = t == 5 ? a.portal[pf] : t == 1 ? a.term : t == 3 ? a.locker : t == 4 ? a.spikeOn : a.floor;
                img(under, x + t * T, y + 2 + T);
            }
            if (!on) fa(x, y + 2, w, 2 * T, 0x000000, 110);

            text(a.name, x + (w - tw(a.name, 1)) / 2, y + 38, on ? GOLD : WHITE, 1);
            text(MAP_DESC[m][0], x + 4, y + 50, GRAY, 1);
            text(MAP_DESC[m][1], x + 4, y + 60, GRAY, 1);
            text(MAP_DESC[m][2], x + 4, y + 71, on ? TEAL : GRAY, 1);
        }

        textC("ARROWS  SELECT     ENTER / CLICK  UNLOCK MAP", 218, WHITE, 1);
    }

    void drawHowTo() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("HOW TO PLAY", 10, WHITE, 2);
        panel(12, 30, 296, 100, 0x2A3150);
        text("OBJECTIVES", 20, 36, TEAL, 1);
        String[] o = {"ESCAPE BEFORE THE TIMER REACHES ZERO", "FIND KEYS AND SOLVE THE PUZZLE TERMINALS",
            "THE EXIT GATE OPENS WHEN YOU HAVE BOTH", "AVOID THE SHADOW - HIDE IN LOCKERS OR RUN!",
            "WATCH FOR SPIKE TRAPS - THEY COST TIME", "GRAB COINS, BOOTS AND CLOCKS ALONG THE WAY",
            "EVERY ROUND HAS A NEW MAP, ITEMS AND TRAPS"};
        for (int i = 0; i < o.length; i++) text("- " + o[i], 20, 47 + i * 11, WHITE, 1);
        panel(12, 136, 296, 74, 0x2A3150);
        text("CONTROLS", 20, 142, PURPLE, 1);
        String[] k = {"WASD / ARROWS  MOVE (ARROWS ALSO ANSWER PUZZLES)", "E  USE TERMINAL / HIDE IN LOCKER / LEAVE LOCKER",
            "Q  CHARACTER SKILL      1-4  EMOTES AND CHAT", "P / ESC  PAUSE",
            "MULTIPLAYER: HOST OR JOIN ON YOUR NETWORK"};
        for (int i = 0; i < k.length; i++) text(k[i], 20, 153 + i * 11, WHITE, 1);
        textC("WORK TOGETHER. SOLVE THE MYSTERY. MAKE IT HOME.", 218, AMBER, 1);
        textC("PRESS ENTER TO GO BACK", 229, GRAY, 1);
    }

    void drawSelect() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("CHOOSE YOUR ESCAPIST (" + (sel + 1) + "/" + NUM_HEROES + ")", 9, WHITE, 2);
        int startIdx = Math.max(0, Math.min(NUM_HEROES - 3, sel - 1));
        for (int slot = 0; slot < 3; slot++) {
            int i = startIdx + slot;
            int x = 8 + slot * 104, y = 28, w = 96, h = 148;
            boolean on = i == sel;
            boolean unlocked = isHeroUnlocked(i);
            int characterColor = unlocked ? BASE_COL[i] : (on ? PINK : 0x2A3150);
            panel(x, y, w, h, on ? characterColor : 0x2A3150);
            addHot(x, y, w, h);
            if (on) { fr(x, y, w, 2, characterColor); }
            int by = on && unlocked && (int) (anim / 12) % 2 == 0 ? -2 : 0;
            imgScaled(heroImg(i), x + 24, y + 8 + by, 4);
            if (!unlocked) {
                fa(x, y, w, 64, 0x05060F, 175);
                drawLockIcon(x + w / 2, y + 32, on ? PINK : GOLD);
            }
            int nc = !unlocked ? (on ? PINK : GRAY) : (on ? characterColor : GRAY);
            text(NAMES[i], x + (w - tw(NAMES[i], 2)) / 2, y + 68, unlocked ? WHITE : GRAY, 2);
            text(unlocked ? ROLES[i] : "LOCKED", x + (w - tw(unlocked ? ROLES[i] : "LOCKED", 1)) / 2, y + 84, nc, 1);
            if (!unlocked) {
                text("TASK TO UNLOCK:", x + 4, y + 98, AMBER, 1);
                text(UNLOCK_TASK[i], x + 4, y + 109, WHITE, 1);
                text(heroUnlockProgress(i), x + 4, y + 123, TEAL, 1);
            } else {
                for (int j = 0; j < DESC[i].length; j++) text(DESC[i][j], x + 4, y + 96 + j * 7, GRAY, 1);
                for (int j = 0; j < SKILL[i].length; j++) text(SKILL[i][j], x + 4, y + 113 + j * 7, WHITE, 1);
                text(PERK[i], x + 4, y + 134, AMBER, 1);
            }
        }
        for (int i = 0; i < NUM_HEROES; i++) {
            int dx = VW / 2 - (NUM_HEROES * 8) / 2 + i * 8;
            fr(dx, 179, 5, 3, i == sel ? TEAL : (isHeroUnlocked(i) ? GRAY : 0x2A3150));
        }
        if (selMsgT > 0) {
            textC(selMsg, 186, PINK, 1);
        } else {
            textC(isHeroUnlocked(sel) ? "< >  CHOOSE     ENTER  CUSTOMIZE LOOK" : "LOCKED - COMPLETE TASK TO UNLOCK",
                  186, isHeroUnlocked(sel) ? WHITE : PINK, 1);
        }
        textC(netRole != Role.OFF ? "IF YOU PICK THE SAME HERO THE HOST KEEPS IT" : "TEAMMATES JOIN YOU AS AI SQUADMATES", 200, TEAL, 1);
        textC("THE SHADOW HUNTS THE NEAREST ONE IT SEES", 210, PINK, 1);
    }

    void drawCustomize() {
        drawBackdrop(); fr(0, 0, VW, 3, TEAL);
        textC("CUSTOMIZE " + NAMES[hero], 9, WHITE, 2);

        int px0 = 14, py0 = 28, pw = 96, ph = 152;
        panel(px0, py0, pw, ph, SHIRT_COLS[custShirt[hero]]);
        fr(px0, py0, pw, 2, SHIRT_COLS[custShirt[hero]]);
        int by = (int) (anim / 12) % 2 == 0 ? -2 : 0;
        imgScaled(heroImg(hero), px0 + 24, py0 + 18 + by, 4);
        text(NAMES[hero], px0 + (pw - tw(NAMES[hero], 2)) / 2, py0 + 86, WHITE, 2);
        text(ROLES[hero], px0 + (pw - tw(ROLES[hero], 1)) / 2, py0 + 104, BASE_COL[hero], 1);
        text(PERK[hero], px0 + 6, py0 + 124, AMBER, 1);
        text("READY FOR ESCAPE", px0 + 12, py0 + 138, GRAY, 1);

        String[] labels = {"HAIR COLOR", "SKIN TONE", "OUTFIT", "PANTS", "ACCESSORY"};
        String[] vals = {
            HAIR_NAMES[custHair[hero]],
            SKIN_NAMES[custSkin[hero]],
            SHIRT_NAMES[custShirt[hero]],
            PANTS_NAMES[custPants[hero]],
            ACC_NAMES[custAcc[hero]]
        };
        int[] swatches = {
            HAIR_COLS[custHair[hero]],
            SKIN_COLS[custSkin[hero]],
            SHIRT_COLS[custShirt[hero]],
            PANTS_COLS[custPants[hero]],
            custAcc[hero] == 0 ? GRAY : custAcc[hero] == 1 ? PINK : custAcc[hero] == 2 ? TEAL : GOLD
        };

        for (int r = 0; r < 5; r++) {
            int rx = 118, ry = 28 + r * 24, rw = 188, rh = 20;
            boolean on = r == custRow;
            panel(rx, ry, rw, rh, on ? TEAL : 0x2A3150);
            addHot(rx, ry, rw, rh);
            text(labels[r], rx + 6, ry + 7, on ? WHITE : GRAY, 1);
            fr(rx + 88, ry + 5, 10, 10, 0x05060F);
            fr(rx + 89, ry + 6, 8, 8, swatches[r]);
            String valStr = "< " + vals[r] + " >";
            text(valStr, rx + rw - tw(valStr, 1) - 6, ry + 7, on ? AMBER : WHITE, 1);
        }

        int bx = 118, by2 = 152, bw = 188, bh = 28;
        boolean onStart = custRow == 5;
        panel(bx, by2, bw, bh, onStart ? TEAL : PURPLE);
        fr(bx, by2, bw, bh, onStart ? 0x1F3A44 : 0x232946);
        String btnText = netRole == Role.GUEST ? "CONFIRM & WAIT FOR HOST" : "CONFIRM & CHOOSE MAP";
        text(btnText, bx + (bw - tw(btnText, 1)) / 2, by2 + 10, onStart ? WHITE : TEAL, 1);
        addHot(bx, by2, bw, bh);

        textC("UP/DOWN  SELECT     LEFT/RIGHT  CHANGE     ENTER  CONFIRM", 192, WHITE, 1);
        textC("ESC  BACK TO CHARACTER SELECT", 204, GRAY, 1);
    }

    void drawWorld() {
        int camX = (int) Math.max(0, Math.min(MW * T - VW, px - VW / 2.0));
        int camY = (int) Math.max(0, Math.min(MH * T - VH, py - VH / 2.0));
        fr(0, 0, VW, VH, NAVY);
        int pf = (int) (anim / 8) % 4;
        for (int ty = camY / T; ty <= Math.min(MH - 1, (camY + VH) / T); ty++)
            for (int tx = camX / T; tx <= Math.min(MW - 1, (camX + VW) / T); tx++) {
                BufferedImage im;
                switch (map[ty][tx]) {
                    case WALL: im = th.wall; break;
                    case GATE: im = th.gate; break;
                    case PORTAL: im = th.portal[pf]; break;
                    case SPIKE: im = spikeUp(tx, ty) ? th.spikeOn : th.spikeOff; break;
                    case LOCKER: im = th.locker; break;
                    case TERM: im = termDone[ty][tx] ? th.termDone : th.term; break;
                    default: im = th.floor;
                }
                img(im, tx * T - camX, ty * T - camY);
            }
        for (Item it : items) if (!it.taken) drawItem(it, camX, camY);

        for (Bot b : bots) drawBot(b, camX, camY);
        drawRemote(camX, camY);
        drawPlayer(camX, camY);
        int mx = (int) mon.x - camX, my = (int) mon.y - camY;
        int mb = (int) Math.round(Math.sin(anim / 12) * 1.5);
        fa(mx - 6, my + 6, 12, 3, 0x000000, 110);
        img(monImg(mon.st == MState.CHASE), mx - 7, my - 12 + mb);

        g.drawImage(mask, (int) px - camX - VW, (int) py - camY - VH, null);

        if (dist(mon.x, mon.y, px, py) > 70 && dist(mon.x, mon.y, px, py) < 16 * T && (int) (anim / 40) % 5 != 0) {
            int ex = mx - 3, ey = my - 8 + mb;
            fr(ex, ey, 2, 2, PINK); fr(ex + 4, ey, 2, 2, PINK);
        }
        if (scoutT > 0) {
            int pulse = 1 + (int) (anim / 6) % 2;
            for (Item it : items) if (!it.taken && (it.type == 0 || it.type == 2 || it.type == 3)
                    && dist(it.x * T, it.y * T, px, py) < 11 * T) outline(it.x * T - camX - pulse, it.y * T - camY - pulse, T + pulse * 2, GOLD);
            for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++)
                if (map[y][x] == TERM && !termDone[y][x] && dist(x * T, y * T, px, py) < 11 * T) outline(x * T - camX - pulse, y * T - camY - pulse, T + pulse * 2, TEAL);
            if (map[exitY][exitX] == PORTAL || map[exitY][exitX] == GATE)
                if (dist(exitX * T, exitY * T, px, py) < 11 * T) outline(exitX * T - camX - pulse, exitY * T - camY - pulse, T + pulse * 2, PINK);
        }
        if (map[exitY][exitX] == PORTAL) {
            double a = Math.atan2(exitY * T + 8 - py, exitX * T + 8 - px);
            int ax = (int) (px - camX + Math.cos(a) * 26), ay = (int) (py - camY + Math.sin(a) * 26);
            int[] xs = {(int) (ax + Math.cos(a) * 5), (int) (ax + Math.cos(a + 2.5) * 4), (int) (ax + Math.cos(a - 2.5) * 4)};
            int[] ys = {(int) (ay + Math.sin(a) * 5), (int) (ay + Math.sin(a + 2.5) * 4), (int) (ay + Math.sin(a - 2.5) * 4)};
            c((int) (anim / 8) % 2 == 0 ? PINK : WHITE); g.fillPolygon(xs, ys, 3);
        }
        if (mon.st == MState.CHASE && dist(mon.x, mon.y, px, py) < 9 * T && !hidden) {
            int a = 60 + (int) (40 * Math.sin(anim / 5));
            fa(0, 0, VW, 3, PINK, a); fa(0, VH - 3, VW, 3, PINK, a); fa(0, 0, 3, VH, PINK, a); fa(VW - 3, 0, 3, VH, PINK, a);
        }
        if (flashT > 0) fa(0, 0, VW, VH, 0xFF3050, 90);
        drawEmote(emoteS, emoteT, (int) px - camX, (int) py - camY - 20);
    }

    void outline(int x, int y, int s, int rgb) { c(rgb); g.drawRect(x, y, s - 1, s - 1); }

    void drawItem(Item it, int camX, int camY) {
        int cx = it.x * T + 8 - camX, cy = it.y * T + 8 - camY;
        int bob = (int) Math.round(Math.sin(anim / 10 + it.x) * 1.5);
        switch (it.type) {
            case 0: fa(cx - 5, cy + 4, 10, 2, GOLD, 70); img(keyImg, cx - 4, cy - 4 + bob); break;
            case 1: {
                int w = new int[]{6, 4, 2, 4}[(int) (anim / 10) % 4];
                fr(cx - w / 2 - 1, cy - 4 + bob, w + 2, 8, 0xB8862E);
                fr(cx - w / 2, cy - 3 + bob, w, 6, GOLD);
                if (w > 2) fr(cx - w / 2, cy - 3 + bob, w, 1, 0xFFF0A0);
                break; }
            case 2: img(bootsImg, cx - 4, cy - 4 + bob); break;
            default: img(clockImg, cx - 4, cy - 4 + bob);
        }
    }

    void drawPlayer(int camX, int camY) {
        int sx = (int) px - camX, sy = (int) py - camY;
        if (escaped) return;                                  
        if (hidden) {                                         
            fr(sx - 2, sy - 3, 1, 1, TEAL); fr(sx + 1, sy - 3, 1, 1, TEAL);
            return;
        }
        if (stun > 0 && (int) (anim / 3) % 2 == 0) return;    
        int bob = moving && (int) (anim / 6) % 2 == 0 ? -1 : 0;
        fa(sx - 5, sy + 4, 10, 3, 0x000000, 120);
        if (stealthT > 0) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            img(heroImg(hero), sx - 6, sy - 9 + bob, faceLeft);
            g.setComposite(old);
        } else {
            img(heroImg(hero), sx - 6, sy - 9 + bob, faceLeft);
        }
        if (boost > 0) { fr(sx + (faceLeft ? 5 : -6), sy + 3, 1, 1, 0x5EA8FF); }
    }

    void drawRemote(int camX, int camY) {
        if (!remote.present || remote.escaped || remote.hidden) return;
        int sx = (int) remote.x - camX, sy = (int) remote.y - camY;
        if (sx < -30 || sy < -40 || sx > VW + 30 || sy > VH + 30) return;
        int bob = remote.moving && (int) (anim / 6) % 2 == 0 ? -1 : 0;
        fa(sx - 5, sy + 4, 10, 3, 0x000000, 120);
        img(heroImg(remote.type), sx - 6, sy - 9 + bob, remote.left);
        String n = NAMES[remote.type];
        stext(n, sx - tw(n, 1) / 2, sy - 18, BASE_COL[remote.type], 1);
        drawEmote(remote.emoteS, remote.emoteT, sx, sy - 31);
    }

    void drawBot(Bot b, int camX, int camY) {
        int sx = (int) b.x - camX, sy = (int) b.y - camY;
        if (sx < -20 || sy < -20 || sx > VW + 20 || sy > VH + 20) return;
        if (b.alive) {
            int bob = (int) (anim / 7 + b.type) % 2 == 0 ? -1 : 0;
            fa(sx - 5, sy + 4, 10, 3, 0x000000, 120);
            img(heroImg(b.type), sx - 6, sy - 9 + bob, b.left);
        } else {
            int fy = (int) Math.round(Math.sin(anim / 15 + b.type) * 2);
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            img(heroImg(b.type), sx - 6, sy - 12 + fy, b.left);
            g.setComposite(old);
        }
        drawEmote(b.emoteS, b.emoteT, sx, sy - 20);
    }

    void drawEmote(String s, double t, int cx, int cy) {
        if (t <= 0 || s == null || s.isEmpty()) return;
        int w = tw(s, 1) + 6;
        fr(cx - w / 2 - 1, cy - 1, w + 2, 11, 0x151225);
        fr(cx - w / 2, cy, w, 9, WHITE);
        fr(cx - 1, cy + 9, 3, 2, WHITE);
        text(s, cx - w / 2 + 3, cy + 2, 0x151225, 1);
    }

    void drawHud() {
        fa(0, 0, VW, 11, 0x05060F, 200);
        int tl = (int) Math.ceil(timeLeft);
        String ts = String.format("TIME %02d:%02d", tl / 60, tl % 60);
        text(ts, 4, 3, timeLeft < 20 && (int) (anim / 10) % 2 == 0 ? PINK : WHITE, 1);
        text("KEYS " + keys + "/" + needKeys, 52, 3, GOLD, 1);
        text("PUZ " + puzzles + "/" + needPuz, 92, 3, TEAL, 1);
        text("COIN " + roundCoins, 128, 3, AMBER, 1);
        String rn = "R" + round + " " + DIFF_NAMES[difficulty] + " " + th.name;
        text(rn, VW - tw(rn, 1) - 4, 3, GRAY, 1);

        fa(0, VH - 10, VW, 10, 0x05060F, 200);
        String sk;
        if (hero == 0) sk = scoutT > 0 ? "SCOUTING..." : skillCd > 0 ? "Q SKILL " + (int) Math.ceil(skillCd) + "S" : "Q SKILL READY";
        else if (hero == 1) sk = hintUsed ? "HINT USED" : "Q HINT (IN PUZZLE)";
        else if (hero == 2) sk = skillCd > 0 ? "Q REVIVE " + (int) Math.ceil(skillCd) + "S" : "Q REVIVE READY";
        else if (hero == 3) sk = stealthT > 0 ? "CLOAKED " + (int) Math.ceil(stealthT) + "S" : skillCd > 0 ? "Q CLOAK " + (int) Math.ceil(skillCd) + "S" : "Q CLOAK READY";
        else sk = chronoT > 0 ? "FROZEN " + (int) Math.ceil(chronoT) + "S" : skillCd > 0 ? "Q FREEZE " + (int) Math.ceil(skillCd) + "S" : "Q FREEZE READY";
        text(sk, 4, VH - 7, BASE_COL[hero], 1);
        int alive = remote.present ? 1 : 0;
        for (Bot b : bots) if (b.alive) alive++;
        text("TEAM " + alive + "/" + teamTotal(), 100, VH - 7, WHITE, 1);
        if (netRole != Role.OFF) text("ONLINE", 140, VH - 7, TEAL, 1);
        if (hidden) {
            text("HIDING", 190, VH - 7, TEAL, 1);
            fr(222, VH - 7, 40, 5, 0x2A3150); fr(222, VH - 7, (int) (40 * Math.max(0, hideLeft) / 6), 5, TEAL);
        } else if (boost > 0) text("SPEED UP " + (int) Math.ceil(boost) + "S", 190, VH - 7, 0x5EA8FF, 1);
        else if (hideCd > 0) text("LOCKER COOLDOWN", 190, VH - 7, GRAY, 1);
        if (mon.st == MState.CHASE) {
            if (mon.sprintT > 0) text("SURGE!", VW - 34, VH - 7, PINK, 1);
            else text("COOLING", VW - 38, VH - 7, AMBER, 1);
        } else if (mon.st == MState.SEARCH) text("SEARCHING", VW - 40, VH - 7, AMBER, 1);

        for (int i = 0; i < chat.size(); i++) {
            String s = chat.get(chat.size() - 1 - i).s;
            fa(2, VH - 22 - i * 9, tw(s, 1) + 4, 8, 0x05060F, 170);
            text(s, 4, VH - 21 - i * 9, i == 0 ? WHITE : GRAY, 1);
        }
        if (escaped && state == State.PLAY) textC("YOU MADE IT! WAITING FOR YOUR TEAMMATE...", 100, TEAL, 1);
        if (introT > 0 && state == State.PLAY) textC("WASD MOVE   E USE   Q SKILL   1-4 EMOTES", 30, WHITE, 1);
        if (toastT > 0) {
            int w = tw(toast, 1) + 8;
            fr((VW - w) / 2, 15, w, 11, 0x151225); fr((VW - w) / 2, 15, w, 1, TEAL);
            text(toast, (VW - tw(toast, 1)) / 2, 18, WHITE, 1);
        }
    }
    void drawPuzzle() {
        fa(0, 0, VW, VH, 0x000000, 120);
        panel(50, 44, 220, 132, PURPLE);
        textC("DECODE THE PATTERN", 52, WHITE, 2);
        int n = pzSeq.length, x0 = 160 - n * 7;
        for (int i = 0; i < n; i++) fr(x0 + i * 14, 72, 11, 5, pzPhase == 1 && i < pzIn ? 0x6BFF9B : 0x2E3550);

        fr(130, 84, 60, 40, 0x0B0E1C);
        if (pzPhase == 0) {
            int idx = (int) (pzT / 0.8);
            if (idx < n && (pzT % 0.8) < 0.55) arrow(160, 104 - 4, pzSeq[idx], 8, TEAL);
        } else text("?", 156, 100, PINK, 2);

        for (int d = 0; d < 4; d++) {
            boolean lit = pzFlashT > 0 && pzFlash == d;
            fr(96 + d * 32, 130, 24, 20, lit ? PURPLE : 0x2E3550);
            arrow(108 + d * 32, 138, d, 5, lit ? WHITE : GRAY);
        }
        String status = pzMsgT > 0 ? pzMsg : pzPhase == 0 ? "WATCH THE PATTERN..." : "YOUR TURN - REPEAT IT!";
        textC(status, 156, pzMsgT > 0 ? PINK : AMBER, 1);
        textC("ESC: LEAVE" + (hero == 1 && !hintUsed ? "   Q: HINT" : ""), 166, GRAY, 1);
        if (mon.st == MState.CHASE && (int) (anim / 8) % 2 == 0) textC("THE SHADOW IS COMING!", 180, PINK, 1);
    }

    void drawWin() {
        fa(0, 0, VW, VH, 0x000000, 170);
        panel(50, 24, 220, 192, TEAL);
        textC("ESCAPED!", 32, TEAL, 3);
        textC(th.name + " CLEARED", 56, GRAY, 1);
        for (int i = 0; i < 3; i++) img(i < stars ? starOn : starOff, 133 + i * 18 - 4, 68);
        int tl = (int) timeLeft;
        String[] l = {String.format("TIME LEFT   %02d:%02d", tl / 60, tl % 60), "COINS       " + roundCoins + " (+" + roundCoins * 10 + ")",
            "TEAM SAVED  " + saved + "/" + teamTotal() + " (+" + saved * 50 + ")", "ROUND BONUS +" + round * 100};
        for (int i = 0; i < l.length; i++) text(l[i], 80, 88 + i * 11, WHITE, 1);
        textC("ROUND SCORE +" + lastGain, 136, AMBER, 1);
        textC("TOTAL SCORE " + score, 148, WHITE, 2);
        String rank = score < 500 ? "ROOKIE" : score < 1500 ? "ESCAPIST" : score < 3000 ? "SHADOW DODGER" : "SHADOW BEATER";
        textC("RANK: " + rank, 170, PURPLE, 1);
        textC("TOTAL COINS " + totalCoins, 182, AMBER, 1);
        if (lastUnlockedMap >= 0) textC("NEW MAP UNLOCKED: " + themes[lastUnlockedMap].name + "!", 190, GOLD, 1);
        else if (!hasLockedIndividualMaps()) textC("ALL MAPS UNLOCKED!", 190, GOLD, 1);
        if (netRole == Role.GUEST) textC("WAITING FOR THE HOST...", 198, TEAL, 1);
        else if ((int) (anim / 30) % 2 == 0) textC("ENTER: NEXT ROUND", 198, WHITE, 1);
        textC("ESC: TITLE", 207, GRAY, 1);
    }

    void drawLose() {
        fa(0, 0, VW, VH, 0x10000A, 190);
        panel(50, 60, 220, 120, PINK);
        textC("GAME OVER", 70, PINK, 3);
        textC(loseReason, 100, WHITE, 1);
        textC("ROUND " + round + "   SCORE " + score, 116, GRAY, 1);
        textC("KEYS " + keys + "/" + needKeys + "   PUZZLES " + puzzles + "/" + needPuz, 128, GRAY, 1);
        if (netRole == Role.GUEST) textC("WAITING FOR THE HOST...", 148, TEAL, 1);
        else if ((int) (anim / 30) % 2 == 0) textC("ENTER: TRY AGAIN", 148, WHITE, 1);
        textC("ESC: TITLE", 160, GRAY, 1);
    }

    @Override protected void paintComponent(Graphics gr) {
        super.paintComponent(gr);
        render();
        Graphics2D g2 = (Graphics2D) gr;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int ox, oy, w, h;
        if (isMaximized()) {
            ox = 0; oy = 0; w = getWidth(); h = getHeight();
        } else {
            double s = Math.min(getWidth() / (double) VW, getHeight() / (double) VH);
            w = (int) (VW * s); h = (int) (VH * s);
            ox = (getWidth() - w) / 2; oy = (getHeight() - h) / 2;
        }
        g2.drawImage(view, ox, oy, w, h, null);
        renderTextOverlay(g2, ox, oy, w, h);
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--selftest")) { selfTest(args.length > 1 ? args[1] : "."); return; }
        if (args.length > 0 && args[0].equals("--nettest")) { netTest(); return; }
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Shadow Escape");
            ShadowEscape p = new ShadowEscape();
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { p.net.close(); } });
            f.add(p); f.pack(); f.setLocationRelativeTo(null); f.setVisible(true);
            p.requestFocusInWindow();
        });
    }

    static void shot(ShadowEscape p, String dir, String name) throws Exception {
        p.render();
        BufferedImage big = new BufferedImage(VW * 3, VH * 3, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = big.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(p.view, 0, 0, VW * 3, VH * 3, null);
        p.renderTextOverlay(g2, 0, 0, VW * 3, VH * 3);
        g2.dispose();
        javax.imageio.ImageIO.write(big, "png", new java.io.File(dir, name + ".png"));
    }

    static void selfTest(String dir) throws Exception {
        ShadowEscape p = new ShadowEscape(false);
        p.anim = 40; shot(p, dir, "1_title");
        p.state = State.HOWTO; shot(p, dir, "2_howto");
        p.state = State.SELECT; p.sel = 1; shot(p, dir, "3_select");
        p.hero = 0; p.round = 1; p.startRound();
        for (int i = 0; i < 30; i++) p.step(1 / 60.0);
        shot(p, dir, "4_start");
        outer:
        for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++) if (p.map[y][x] == TERM) {
            p.px = x * T + 8; p.py = y * T + 8; break outer;
        }
        p.mon.place(1, 1); p.interact();
        for (int i = 0; i < 30; i++) p.step(1 / 60.0);
        p.scoutT = 3; shot(p, dir, "5_puzzle");
        for (int d : p.pzSeq.clone()) { for (int i = 0; i < 80; i++) p.step(1 / 60.0); }
        p.state = State.PLAY;
        Random r = new Random(5);
        int[] keysDown = {KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D};
        for (int h = 0; h < 3; h++) {
            p.hero = h; p.round = 1; p.startRound();
            for (int i = 0; i < 40000; i++) {
                if (i % 20 == 0) {
                    Arrays.fill(p.down, false);
                    p.down[keysDown[r.nextInt(4)]] = true; p.down[keysDown[r.nextInt(4)]] = true;
                    int act = r.nextInt(12);
                    if (act == 0) p.onPress(KeyEvent.VK_E); else if (act == 1) p.onPress(KeyEvent.VK_Q);
                    else if (act == 2) p.onPress(KeyEvent.VK_1 + r.nextInt(4));
                    else if (act == 3 && p.state == State.PUZZLE) p.onPress(new int[]{KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT}[r.nextInt(4)]);
                }
                p.step(1 / 60.0);
                if (i % 500 == 0) p.render();
                if (p.state == State.WIN) { p.round++; p.startRound(); }
                if (p.state == State.LOSE) p.startRound();
            }
        }
        p.hero = 2; p.round = 2; p.startRound();
        p.mon.place(p.mon.cx, p.mon.cy);
        for (int i = 0; i < 200; i++) p.step(1 / 60.0);
        p.px = p.mon.x - 40; p.py = p.mon.y; if (p.collides(p.px, p.py)) { p.px = p.mon.x; p.py = p.mon.y; }
        p.step(1 / 60.0); shot(p, dir, "6_play_r2");
        p.round = 3; p.startRound();
        for (int i = 0; i < 60; i++) p.step(1 / 60.0);
        shot(p, dir, "7_play_r3");
        p.keys = 3; p.puzzles = 2; p.checkGate(); p.px = p.exitX * T - 0.0 + 8; p.py = p.exitY * T + 8;
        for (int i = 0; i < 5; i++) p.step(1 / 60.0);
        shot(p, dir, "8_win");
        p.lose("CAUGHT BY THE SHADOW!"); shot(p, dir, "9_lose");
        for (int m = 0; m < MIXED; m++) {
            p.mapChoice = m; p.round = 1; p.hero = m % 3; p.startRound();
            for (int i = 0; i < 30; i++) p.step(1 / 60.0);
            shot(p, dir, "map_" + m + "_" + p.th.name.replace(' ', '_'));
        }
        java.util.Arrays.fill(p.mapUnlocked, false); p.mapUnlocked[0] = true;
        p.msel = 3; p.state = State.MAPSEL; shot(p, dir, "10_mapselect_locked");
        java.util.Arrays.fill(p.mapUnlocked, true);
        p.mapChoice = MIXED;
        p.msel = 5; shot(p, dir, "10b_mapselect_unlocked");
        p.state = State.MULTI; p.multiSel = 0; shot(p, dir, "11_multi");
        p.state = State.TITLE; p.menuSel = 1; shot(p, dir, "12_title");
        System.out.println("SELFTEST OK");
        System.exit(0);
    }

    static void pump(ShadowEscape a, ShadowEscape b, int maxIter, java.util.function.BooleanSupplier until, String what) throws Exception {
        for (int i = 0; i < maxIter; i++) {
            if (until.getAsBoolean()) return;
            a.step(1 / 60.0); b.step(1 / 60.0);
            Thread.sleep(3);
        }
        if (!until.getAsBoolean()) throw new IllegalStateException("net test timed out waiting for: " + what);
    }

    static void netTest() throws Exception {
        int port = 5599;
        ShadowEscape h = new ShadowEscape(false), g = new ShadowEscape(false);
        h.netRole = Role.HOST; h.net.host(port); h.state = State.LOBBY;
        Thread.sleep(300);
        g.netRole = Role.GUEST; g.net.join("127.0.0.1", port); g.state = State.LOBBY;
        pump(h, g, 500, () -> h.state == State.SELECT && g.state == State.SELECT, "connection");

        g.sel = 0; g.onPress(KeyEvent.VK_ENTER); g.custRow = 5; g.onPress(KeyEvent.VK_ENTER); 
        h.sel = 0; h.onPress(KeyEvent.VK_ENTER); h.custRow = 5; h.onPress(KeyEvent.VK_ENTER);
        java.util.Arrays.fill(h.mapUnlocked, true);
        h.msel = 3; h.onPress(KeyEvent.VK_ENTER);                   
        pump(h, g, 500, () -> h.state == State.PLAY && g.state == State.PLAY, "round start");
        if (h.hero != 0 || g.hero != 1 || h.remote.type != 1 || g.remote.type != 0) throw new IllegalStateException("hero assignment wrong");
        if (g.th != g.themes[3] || h.th != h.themes[3]) throw new IllegalStateException("map choice not applied");
        if (!Arrays.deepEquals(h.map, g.map)) throw new IllegalStateException("maps differ");
        if (h.items.size() != g.items.size() || h.bots.size() != 1 || g.bots.size() != 1 || h.bots.get(0).type != 2 || g.bots.get(0).type != 2)
            throw new IllegalStateException("items/bots differ");

        int ki = -1;
        for (int i = 0; i < h.items.size(); i++) if (h.items.get(i).type == 0) { ki = i; break; }
        final int key = ki;
        h.mon.place(h.mon.cx, h.mon.cy);
        g.px = g.items.get(key).x * T + 8; g.py = g.items.get(key).y * T + 8;
        pump(h, g, 500, () -> h.items.get(key).taken && h.keys == 1 && g.keys == 1, "key pickup sync");

        int tx = -1, ty = -1;
        outer:
        for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++) if (h.map[y][x] == TERM) { tx = x; ty = y; break outer; }
        g.px = tx * T + 8; g.py = ty * T + 8; g.interact();
        if (g.state != State.PUZZLE) throw new IllegalStateException("guest puzzle did not open");
        for (int i = 0; i < 400; i++) { g.step(1 / 60.0); h.step(1 / 60.0); }   
        if (g.pzPhase != 1) throw new IllegalStateException("puzzle never reached input phase");
        for (int d : g.pzSeq.clone()) g.puzzleInput(d);
        final int fx = tx, fy = ty;
        pump(h, g, 500, () -> h.puzzles == 1 && g.puzzles == 1 && h.termDone[fy][fx] && g.termDone[fy][fx], "puzzle sync");

        Random r = new Random(11);
        int[] kd = {KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D};
        for (int i = 0; i < 20000; i++) {
            if (i % 20 == 0) for (ShadowEscape p : new ShadowEscape[]{h, g}) {
                Arrays.fill(p.down, false);
                p.down[kd[r.nextInt(4)]] = true; p.down[kd[r.nextInt(4)]] = true;
                int act = r.nextInt(10);
                if (act == 0) p.onPress(KeyEvent.VK_E); else if (act == 1) p.onPress(KeyEvent.VK_Q);
                else if (act == 2) p.onPress(KeyEvent.VK_1 + r.nextInt(4));
                else if (act == 3 && p.state == State.PUZZLE) p.onPress(new int[]{KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT}[r.nextInt(4)]);
            }
            h.step(1 / 60.0); g.step(1 / 60.0);
            if (i % 10 == 0) Thread.sleep(1);
            if (i % 300 == 0) { h.render(); g.render(); }
            if (h.state == State.LOSE) { h.onPress(KeyEvent.VK_ENTER); }
            if (h.state == State.WIN) { h.onPress(KeyEvent.VK_ENTER); }
        }
        pump(h, g, 500, () -> g.state == h.state || h.state == State.PLAY, "post-chaos settle");

        h.round = 1; h.startRound();
        pump(h, g, 500, () -> g.state == State.PLAY && g.round == 1 && Arrays.deepEquals(h.map, g.map), "restart sync");
        h.keys = h.needKeys; h.puzzles = h.needPuz; h.checkGate();
        pump(h, g, 500, () -> g.map[g.exitY][g.exitX] == PORTAL, "gate sync");
        for (int[] t : h.floorTiles)                                   
            if (h.distStart[t[1]][t[0]] >= 10 && Math.abs(t[0] - h.exitX) + Math.abs(t[1] - h.exitY) > 12) { h.mon.place(t[0], t[1]); break; }
        h.mon.st = MState.PATROL;
        h.px = h.exitX * T + 8; h.py = h.exitY * T + 8;
        for (int i = 0; i < 5; i++) { h.step(1 / 60.0); g.step(1 / 60.0); }
        if (h.state != State.PLAY) throw new IllegalStateException("host won before the guest was through");
        g.px = g.exitX * T + 8; g.py = g.exitY * T + 8;
        pump(h, g, 500, () -> h.state == State.WIN && g.state == State.WIN, "team win");
        if (g.score != h.score || g.score <= 0) throw new IllegalStateException("score not synced");
        h.render(); g.render();
        h.onPress(KeyEvent.VK_ENTER);                                 
        pump(h, g, 500, () -> h.state == State.PLAY && g.state == State.PLAY && g.round == 2, "next round");

        g.net.close();
        pump(h, g, 500, () -> h.state == State.TITLE, "disconnect handling");
        System.out.println("NETTEST OK");
        System.exit(0);
    }
}
