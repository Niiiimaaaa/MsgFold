package ir.parspack.sms;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * Experimental sparse escape arithmetic coder with MKN-derived frequencies. Not a byte-aligned range coder. No wire ID.
 * Overflow-safe 32-bit interval with 64-bit intermediate products (max r*total = 2^32 * 2^14 = 2^46 << 2^63).
 */
final class SparseKnModel {
    static final int LIMIT = 4096;
    private static final int MAGIC = 0x4D464D34; // "MFM4"
    private static final int SCALE = 16384;
    private static final long TOP = 0xffffffffL, HALF = 0x80000000L, Q1 = 0x40000000L, Q3 = 0xc0000000L;

    private final int maxOrder, n1, n2, n3, n4;
    private final int[] rootFreq = new int[256];
    private final int[] idx1 = new int[256];
    private final short[] keys2;
    private final int[] keys3, keys4;
    private final int[] backoffNode, offsets;
    private final int[] escFreq;
    private final byte[] symbols;
    private final short[] freqs;

    private SparseKnModel(DataInputStream in) throws IOException {
        if (in.readInt() != MAGIC) throw new IllegalArgumentException("Bad MFM4 magic");
        int version = in.readUnsignedShort();
        if (version != 1) throw new IllegalArgumentException("Unsupported MFM4 version");
        maxOrder = in.readUnsignedByte();
        if (in.readUnsignedByte() != 0) throw new IllegalArgumentException("Unsupported flags");
        if (maxOrder < 1 || maxOrder > 4) throw new IllegalArgumentException("Bad maxOrder");
        n1 = in.readInt(); n2 = in.readInt(); n3 = in.readInt(); n4 = in.readInt();
        if (n1 < 0 || n1 > 256 || n2 < 0 || n3 < 0 || n4 < 0) throw new IllegalArgumentException("Bad counts");
        long countNodes = (long)n1 + n2 + n3 + n4;
        if (n2 > 65536 || n3 > 16777216 || (maxOrder < 4 && n4 != 0) || (maxOrder < 3 && n3 != 0) || (maxOrder < 2 && n2 != 0) || countNodes > 200_000) throw new IllegalArgumentException("Model budget exceeded");
        int totalNodes = (int)countNodes;

        int rootSum = 0;
        for (int i = 0; i < 256; i++) {
            int f = in.readUnsignedShort();
            if (f < 1) throw new IllegalArgumentException("Zero root frequency");
            rootFreq[i] = f; rootSum += f;
        }
        if (rootSum != SCALE) throw new IllegalArgumentException("Root sum mismatch");

        Arrays.fill(idx1, -1);
        for (int i = 0; i < n1; i++) {
            int k = in.readUnsignedByte();
            if (idx1[k] >= 0) throw new IllegalArgumentException("Duplicate keys1");
            idx1[k] = 1 + i;
        }
        keys2 = new short[n2];
        for (int i = 0; i < n2; i++) {
            keys2[i] = in.readShort();
            if (i > 0 && keys2[i] <= keys2[i - 1]) throw new IllegalArgumentException("Unsorted keys2");
        }
        keys3 = new int[n3];
        for (int i = 0; i < n3; i++) {
            keys3[i] = in.readInt();
            if (keys3[i] < 0 || (i > 0 && keys3[i] <= keys3[i - 1])) throw new IllegalArgumentException("Unsorted keys3");
        }
        keys4 = new int[n4];
        for (int i = 0; i < n4; i++) {
            keys4[i] = in.readInt();
            if (i > 0 && keys4[i] <= keys4[i - 1]) throw new IllegalArgumentException("Unsorted keys4");
        }

        backoffNode = new int[totalNodes];
        for (int i = 0; i < totalNodes; i++) {
            int b = in.readInt();
            if (b < 0 || b >= 1 + i) throw new IllegalArgumentException("Invalid backoff link");
            backoffNode[i] = b;
        }
        escFreq = new int[totalNodes];
        for (int i = 0; i < totalNodes; i++) escFreq[i] = in.readUnsignedShort();

        offsets = new int[totalNodes + 1];
        for (int i = 0; i <= totalNodes; i++) {
            offsets[i] = in.readInt();
            if (i == 0 ? offsets[0] != 0 : offsets[i] < offsets[i - 1]) throw new IllegalArgumentException("Bad offsets");
        }
        int numEntries = offsets[totalNodes];
        if (numEntries > 2_000_000) throw new IllegalArgumentException("Entry budget exceeded");
        symbols = new byte[numEntries];
        in.readFully(symbols);
        freqs = new short[numEntries];
        for (int i = 0; i < numEntries; i++) freqs[i] = in.readShort();

        // Validate every node's CDF sum == SCALE and strict symbol ordering
        for (int i = 0; i < totalNodes; i++) {
            int start = offsets[i], end = offsets[i + 1], sum = escFreq[i], prev = -1;
            int count = end - start;
            if (count > 256 || (count < 256 && escFreq[i] < 1) || (count == 256 && escFreq[i] != 0))
                throw new IllegalArgumentException("Invalid escape mass");
            for (int p = start; p < end; p++) {
                int s = symbols[p] & 255, f = freqs[p] & 0xFFFF;
                if (s <= prev || f < 1) throw new IllegalArgumentException("Malformed sparse node");
                prev = s; sum += f;
            }
            if (sum != SCALE) throw new IllegalArgumentException("Node sum mismatch");
        }
        // Require an actual nearest retained suffix, not merely an earlier node.
        for (int i=0;i<256;i++) if (idx1[i]>0 && backoffNode[idx1[i]-1]!=0) throw new IllegalArgumentException("Invalid order-1 suffix");
        for (int i=0;i<n2;i++) if (backoffNode[n1+i]!=lookupNode(keys2[i]&65535,1)) throw new IllegalArgumentException("Invalid order-2 suffix");
        for (int i=0;i<n3;i++) if (backoffNode[n1+n2+i]!=lookupNode(keys3[i],2)) throw new IllegalArgumentException("Invalid order-3 suffix");
        for (int i=0;i<n4;i++) if (backoffNode[n1+n2+n3+i]!=lookupNode(keys4[i],3)) throw new IllegalArgumentException("Invalid order-4 suffix");
        if (in.read() != -1) throw new IllegalArgumentException("Trailing model bytes");
    }

    static SparseKnModel load(InputStream stream) throws IOException {
        return new SparseKnModel(new DataInputStream(stream));
    }

    private int lookupNode(int hist, int seen) {
        int maxO = Math.min(maxOrder, seen);
        if (maxO >= 4 && n4 > 0) {
            int p = Arrays.binarySearch(keys4, hist);
            if (p >= 0) return 1 + n1 + n2 + n3 + p;
        }
        if (maxO >= 3 && n3 > 0) {
            int p = Arrays.binarySearch(keys3, hist & 0xFFFFFF);
            if (p >= 0) return 1 + n1 + n2 + p;
        }
        if (maxO >= 2 && n2 > 0) {
            int p = Arrays.binarySearch(keys2, (short) (hist & 0xFFFF));
            if (p >= 0) return 1 + n1 + p;
        }
        if (maxO >= 1) {
            int id = idx1[hist & 0xFF];
            if (id >= 0) return id;
        }
        return 0;
    }

    private static final class Range {
        long lo = 0, hi = TOP, value;
        int pending, pos, b, n;
        final byte[] in;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();

        Range(byte[] in, int bitPos) {
            this.in = in; this.pos = bitPos;
            if (in != null) for (int j = 0; j < 32; j++) value = (value << 1) | read();
        }
        int read() { int i = pos++; return i >= in.length * 8 ? 0 : (in[i >>> 3] >>> (7 - (i & 7))) & 1; }
        void putBit(int v) { b = (b << 1) | v; if (++n == 8) { out.write(b); n = 0; } }
        void emit(int v) { putBit(v); while (pending > 0) { putBit(v ^ 1); pending--; } }
        int target(int total) {
            long r = hi - lo + 1;
            long x = ((value - lo + 1) * total - 1) / r;
            if (x < 0 || x >= total) throw new IllegalArgumentException("Range target");
            return (int) x;
        }
        void interval(int low, int high, int total) {
            if (low < 0 || low >= high || high > total) throw new IllegalArgumentException("Range interval");
            long r = hi - lo + 1;
            hi = lo + (r * high) / total - 1;
            lo += (r * low) / total;
            while (true) {
                if (hi < HALF) { if (in == null) emit(0); }
                else if (lo >= HALF) { if (in == null) emit(1); lo -= HALF; hi -= HALF; if (in != null) value -= HALF; }
                else if (lo >= Q1 && hi < Q3) { if (in == null) pending++; lo -= Q1; hi -= Q1; if (in != null) value -= Q1; }
                else break;
                lo <<= 1; hi = (hi << 1) | 1;
                if (in != null) value = (value << 1) | read();
            }
        }
        byte[] finish() {
            pending++; emit(lo < Q1 ? 0 : 1);
            if (n > 0) out.write(b << (8 - n));
            return out.toByteArray();
        }
    }

    private int codeSymbol(Range r, int hist, int seen, int wanted, boolean[] excl) {
        int node = lookupNode(hist, seen);
        boolean hasExcl = false;
        while (node > 0) {
            int idx = node - 1, start = offsets[idx], end = offsets[idx + 1], esc = escFreq[idx];
            if (!hasExcl) {
                if (wanted >= 0) {
                    int low = 0;
                    for (int p = start; p < end; p++) {
                        int s = symbols[p] & 255, f = freqs[p] & 0xFFFF;
                        if (s == wanted) { r.interval(low, low + f, SCALE); return wanted; }
                        low += f;
                    }
                    r.interval(SCALE - esc, SCALE, SCALE);
                } else {
                    int t = r.target(SCALE);
                    if (t < SCALE - esc) {
                        int low = 0;
                        for (int p = start; p < end; p++) {
                            int f = freqs[p] & 0xFFFF;
                            if (t < low + f) { r.interval(low, low + f, SCALE); return symbols[p] & 255; }
                            low += f;
                        }
                        throw new IllegalArgumentException("Sparse symbol");
                    }
                    r.interval(SCALE - esc, SCALE, SCALE);
                }
                Arrays.fill(excl, false);
                for (int p = start; p < end; p++) excl[symbols[p] & 255] = true;
                hasExcl = true;
            } else {
                int total = esc, unexcl = 0, low = 0, wLow = -1, wFreq = 0;
                for (int p = start; p < end; p++) {
                    int s = symbols[p] & 255;
                    if (excl[s]) continue;
                    int f = freqs[p] & 0xFFFF;
                    if (s == wanted) { wLow = low; wFreq = f; }
                    low += f; total += f; unexcl++;
                }
                if (unexcl > 0) {
                    if (wanted >= 0) {
                        if (wLow >= 0) { r.interval(wLow, wLow + wFreq, total); return wanted; }
                        r.interval(total - esc, total, total);
                    } else {
                        int t = r.target(total);
                        if (t < total - esc) {
                            int cum = 0;
                            for (int p = start; p < end; p++) {
                                int s = symbols[p] & 255;
                                if (excl[s]) continue;
                                int f = freqs[p] & 0xFFFF;
                                if (t < cum + f) { r.interval(cum, cum + f, total); return s; }
                                cum += f;
                            }
                            throw new IllegalArgumentException("Sparse backed-off symbol");
                        }
                        r.interval(total - esc, total, total);
                    }
                    for (int p = start; p < end; p++) excl[symbols[p] & 255] = true;
                }
            }
            node = backoffNode[idx];
        }
        // Order-0 dense root (guaranteed non-zero for all unexcluded symbols)
        int total = 0, wLow = 0;
        for (int s = 0; s < 256; s++) {
            if (hasExcl && excl[s]) continue;
            if (s < wanted) wLow += rootFreq[s];
            total += rootFreq[s];
        }
        if (total <= 0) throw new IllegalArgumentException("Exhausted exclusion set");
        if (wanted >= 0) {
            if (hasExcl && excl[wanted]) throw new IllegalStateException("Excluded target");
            r.interval(wLow, wLow + rootFreq[wanted], total);
            return wanted;
        }
        int t = r.target(total), cum = 0;
        for (int s = 0; s < 256; s++) {
            if (hasExcl && excl[s]) continue;
            int f = rootFreq[s];
            if (t < cum + f) { r.interval(cum, cum + f, total); return s; }
            cum += f;
        }
        throw new IllegalArgumentException("Root fallback");
    }

    byte[] encode(byte[] data) {
        if (data.length > LIMIT) throw new IllegalArgumentException("MKN limit");
        Range r = new Range(null, 0);
        boolean[] excl = new boolean[256];
        int hist = 0, seen = 0;
        for (byte b : data) {
            int s = b & 255;
            codeSymbol(r, hist, seen, s, excl);
            hist = (hist << 8) | s; seen++;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int len = data.length;
        while (len >= 128) { out.write((len & 127) | 128); len >>>= 7; }
        out.write(len);
        byte[] body = r.finish();
        out.write(body, 0, body.length);
        return out.toByteArray();
    }

    byte[] decode(byte[] input) {
        int i = 0, len = 0, shift = 0;
        while (true) {
            if (i >= input.length || shift > 14) throw new IllegalArgumentException("MKN length");
            int b = input[i++] & 255;
            len |= (b & 127) << shift;
            if ((b & 128) == 0) break;
            shift += 7;
        }
        if (len > LIMIT || input.length > 20000 || i >= input.length) throw new IllegalArgumentException("MKN length");
        Range r = new Range(input, i * 8);
        boolean[] excl = new boolean[256];
        byte[] out = new byte[len];
        int hist = 0, seen = 0;
        for (int j = 0; j < len; j++) {
            int s = codeSymbol(r, hist, seen, -1, excl);
            out[j] = (byte) s;
            hist = (hist << 8) | s; seen++;
        }
        // Proven exact termination & canonicality verification (varint + trailing bits/bytes)
        if (!Arrays.equals(input, encode(out)))
            throw new IllegalArgumentException("Invalid or noncanonical MKN stream");
        return out;
    }
}

