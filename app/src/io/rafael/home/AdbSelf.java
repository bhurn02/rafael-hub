package io.rafael.home;

import android.content.Context;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.Cipher;

/**
 * Talks to the TV's own adbd over 127.0.0.1:5555, the way the PC does, to run shell commands
 * (am force-stop, pm trim-caches) that a normal app may not. The first connection makes the TV ask
 * "Allow USB debugging?" for RAFAEL's key; tick "Always allow". Call from a background thread.
 */
final class AdbSelf {
    private static final int CNXN = 0x4e584e43, AUTH = 0x48545541, OPEN = 0x4e45504f, OKAY = 0x59414b4f, CLSE = 0x45534c43, WRTE = 0x45545257;
    private static final int VERSION = 0x01000000, MAX_DATA = 4096;
    private static final int TOKEN = 1, SIGNATURE = 2, RSAPUBLICKEY = 3;
    private static final int PORT = 5555;

    private final Context ctx;
    private KeyPair keys;

    AdbSelf(Context c) { ctx = c.getApplicationContext(); }

    /** Runs one shell command and returns its output. Throws if adbd cannot be reached or the key is refused. */
    String shell(String cmd, int authWaitMs) throws Exception {
        loadKeys();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("127.0.0.1", PORT), 3000);
            s.setSoTimeout(authWaitMs);
            InputStream in = s.getInputStream();
            OutputStream out = s.getOutputStream();
            send(out, CNXN, VERSION, MAX_DATA, "host::\0".getBytes(StandardCharsets.UTF_8));
            boolean signed = false, sentKey = false;
            while (true) {
                Msg m = read(in);
                if (m.cmd == CNXN) break;
                if (m.cmd != AUTH || m.arg0 != TOKEN) throw new Exception("adb: unexpected reply");
                if (!signed) { signed = true; send(out, AUTH, SIGNATURE, 0, sign(m.data)); continue; }
                if (sentKey) throw new Exception("adb: key refused");
                sentKey = true;   // the TV now shows "Allow USB debugging?"
                send(out, AUTH, RSAPUBLICKEY, 0, publicKeyBlob());
            }
            s.setSoTimeout(120000);
            send(out, OPEN, 1, 0, ("shell:" + cmd + "\0").getBytes(StandardCharsets.UTF_8));
            ByteArrayOutputStream res = new ByteArrayOutputStream();
            int remote = 0;
            while (true) {
                Msg m = read(in);
                if (m.cmd == OKAY) { remote = m.arg0; continue; }
                if (m.cmd == WRTE) { res.write(m.data); send(out, OKAY, 1, m.arg0, new byte[0]); continue; }
                if (m.cmd == CLSE) { send(out, CLSE, 1, remote, new byte[0]); break; }
            }
            return res.toString("UTF-8");
        }
    }

    /** True when adbd answers and already trusts RAFAEL's key (no prompt pending). */
    boolean ready() {
        try { return shell("echo ok", 4000).trim().equals("ok"); } catch (Exception e) { return false; }
    }

    /** Forgets RAFAEL's key so the next connection asks "Allow USB debugging?" again. */
    void resetKey() {
        keys = null;
        new File(ctx.getFilesDir(), "adbkey.pub.der").delete();
        new File(ctx.getFilesDir(), "adbkey.der").delete();
    }

    // ---------- wire format ----------
    private static final class Msg { int cmd, arg0, arg1; byte[] data; }

    private static void send(OutputStream out, int cmd, int a0, int a1, byte[] data) throws Exception {
        ByteBuffer b = ByteBuffer.allocate(24 + data.length).order(ByteOrder.LITTLE_ENDIAN);
        int sum = 0;
        for (byte x : data) sum += x & 0xff;
        b.putInt(cmd).putInt(a0).putInt(a1).putInt(data.length).putInt(sum).putInt(~cmd).put(data);
        out.write(b.array());
        out.flush();
    }

    private static Msg read(InputStream in) throws Exception {
        DataInputStream d = new DataInputStream(in);
        byte[] h = new byte[24];
        d.readFully(h);
        ByteBuffer b = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);
        Msg m = new Msg();
        m.cmd = b.getInt(); m.arg0 = b.getInt(); m.arg1 = b.getInt();
        int len = b.getInt();
        m.data = new byte[len];
        d.readFully(m.data);
        return m;
    }

    // ---------- key (2048-bit RSA, kept in app storage) ----------
    private void loadKeys() throws Exception {
        if (keys != null) return;
        File pub = new File(ctx.getFilesDir(), "adbkey.pub.der"), pri = new File(ctx.getFilesDir(), "adbkey.der");
        KeyFactory kf = KeyFactory.getInstance("RSA");
        if (pub.exists() && pri.exists()) {
            keys = new KeyPair(kf.generatePublic(new X509EncodedKeySpec(readAll(pub))), kf.generatePrivate(new PKCS8EncodedKeySpec(readAll(pri))));
            return;
        }
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        keys = g.generateKeyPair();
        try (FileOutputStream o = new FileOutputStream(pub)) { o.write(keys.getPublic().getEncoded()); }
        try (FileOutputStream o = new FileOutputStream(pri)) { o.write(keys.getPrivate().getEncoded()); }
    }

    private static byte[] readAll(File f) throws Exception {
        try (FileInputStream i = new FileInputStream(f)) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            for (int n; (n = i.read(buf)) > 0; ) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    /** adbd checks an RSA PKCS#1 v1.5 signature of the 20-byte token taken as a SHA-1 digest. */
    private byte[] sign(byte[] token) throws Exception {
        byte[] prefix = {0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14};
        int k = 256;
        byte[] block = new byte[k];
        block[0] = 0; block[1] = 1;
        int pad = k - 3 - prefix.length - token.length;
        for (int i = 0; i < pad; i++) block[2 + i] = (byte) 0xff;
        block[2 + pad] = 0;
        System.arraycopy(prefix, 0, block, 3 + pad, prefix.length);
        System.arraycopy(token, 0, block, 3 + pad + prefix.length, token.length);
        Cipher c = Cipher.getInstance("RSA/ECB/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, (PrivateKey) keys.getPrivate());
        return c.doFinal(block);
    }

    /** Android's own public key format (mincrypt RSAPublicKey, base64) followed by a name, NUL-terminated. */
    private byte[] publicKeyBlob() {
        RSAPublicKey k = (RSAPublicKey) keys.getPublic();
        BigInteger r32 = BigInteger.ZERO.setBit(32), n = k.getModulus();
        BigInteger rr = BigInteger.ZERO.setBit(2048).modPow(BigInteger.valueOf(2), n);
        BigInteger n0inv = n.remainder(r32).modInverse(r32);
        ByteBuffer b = ByteBuffer.allocate(524).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(64);
        b.putInt(n0inv.negate().intValue());
        int[] nw = new int[64], rw = new int[64];
        for (int i = 0; i < 64; i++) {
            BigInteger[] x = n.divideAndRemainder(r32); n = x[0]; nw[i] = x[1].intValue();
            BigInteger[] y = rr.divideAndRemainder(r32); rr = y[0]; rw[i] = y[1].intValue();
        }
        for (int v : nw) b.putInt(v);
        for (int v : rw) b.putInt(v);
        b.putInt(k.getPublicExponent().intValue());
        String s = Base64.encodeToString(b.array(), Base64.NO_WRAP) + " rafael@tv\0";
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
