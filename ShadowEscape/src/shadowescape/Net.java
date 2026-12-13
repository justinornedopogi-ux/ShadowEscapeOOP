/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shadowescape;

/**
 *
 * @author asus 
 */
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

class Net {
    static final int PORT = 5555;

    final ConcurrentLinkedQueue<String> inbox = new ConcurrentLinkedQueue<>();
    volatile boolean connected;
    volatile String error = "";

    private ServerSocket server;
    private Socket sock;
    private PrintWriter out;
    private int session;                       
    
    synchronized void host(int port) {
        close();
        final int id = ++session;
        error = "";
        Thread t = new Thread(() -> {
            try {
                ServerSocket ss = new ServerSocket();
                ss.setReuseAddress(true);
                ss.bind(new InetSocketAddress(port));
                synchronized (Net.this) {
                    if (id != session) { ss.close(); return; }
                    server = ss;
                }
                Socket s = ss.accept();
                run(s, id);
            } catch (IOException e) {
                if (id == session) error = "COULD NOT HOST";
            }
        }, "net-host");
        t.setDaemon(true);
        t.start();
    }

    synchronized void join(String address, int port) {
        close();
        final int id = ++session;
        error = "";
        Thread t = new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(address, port), 5000);
                run(s, id);
            } catch (IOException | RuntimeException e) {
                if (id == session) error = "COULD NOT CONNECT";
            }
        }, "net-join");
        t.setDaemon(true);
        t.start();
    }

    private void run(Socket s, int id) throws IOException {
        BufferedReader in;
        synchronized (this) {
            if (id != session) { s.close(); return; }
            sock = s;
            s.setTcpNoDelay(true);
            out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
            in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            connected = true;
        }
        try {
            String line;
            while ((line = in.readLine()) != null) inbox.add(line);
        } finally {
            synchronized (this) { if (id == session) connected = false; }
            try { s.close(); } catch (IOException ignored) { }
        }
    }

    synchronized void send(String line) {
        if (!connected || out == null) return;
        out.println(line);
        if (out.checkError()) connected = false;
    }

    synchronized void close() {
        session++;
        connected = false;
        error = "";
        inbox.clear();
        out = null;
        try { if (server != null) server.close(); } catch (IOException ignored) { }
        try { if (sock != null) sock.close(); } catch (IOException ignored) { }
        server = null;
        sock = null;
    }
    static List<String> localAddresses() {
        List<String> r = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses()))
                    if (a instanceof Inet4Address && !a.isLoopbackAddress()) r.add(a.getHostAddress());
            }
        } catch (Exception ignored) { }
        if (r.isEmpty()) r.add("127.0.0.1");
        return r;
    }
}
