#!/usr/bin/env python3
"""
Research only: MKN-derived sparse escape model (not exact interpolated MKN runtime). Adapted from independent review; no wire ID.
- Computes true continuation counts for lower orders (Chen & Goodman 1999).
- Prunes contexts by weighted KL-divergence gain.
- Quantizes interpolated MKN probabilities deterministically to integer SCALE=16384.
- Uses exact Codec.map byte mapping (lossless, zero Unicode normalization).
"""
import argparse, hashlib, math, struct
from collections import defaultdict

SCALE = 16384
MAP_CHARS = 'ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهیآأؤئءةيكةۀ\u200c۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩،؛؟«»ًَُِّٔـ٫٬…–—'
MAP_LUT = {}
for idx, ch in enumerate(MAP_CHARS):
    MAP_LUT.setdefault(ord(ch), 128 + idx)  # Java indexOf uses first match

def codec_map(text: str) -> bytes:
    out = bytearray()
    for ch in text:
        cp = ord(ch)
        if cp < 128:
            out.append(cp)
        elif cp in MAP_LUT:
            out.append(MAP_LUT[cp])
        else:
            for b in ch.encode("utf-8"):
                out.append(255)
                out.append(b)
    return bytes(out)

def to_signed_i16(v: int) -> int:
    v &= 0xFFFF
    return v - 0x10000 if v >= 0x8000 else v

def to_signed_i32(v: int) -> int:
    v &= 0xFFFFFFFF
    return v - 0x100000000 if v >= 0x80000000 else v

def compute_discounts(ngram_counts: dict[tuple[bytes, int], int]) -> tuple[float, float, float]:
    n1 = n2 = n3 = n4 = 0
    for c in ngram_counts.values():
        if c == 1: n1 += 1
        elif c == 2: n2 += 1
        elif c == 3: n3 += 1
        elif c == 4: n4 += 1
    if n1 == 0 or n2 == 0:
        return (0.5, 1.0, 1.5)
    y = n1 / (n1 + 2.0 * n2)
    d1 = max(0.05, min(0.95, 1.0 - 2.0 * y * (n2 / n1)))
    d2 = max(0.05, min(1.95, 2.0 - 3.0 * y * (n3 / n2))) if n3 > 0 else min(1.5, d1 + 0.5)
    d3 = max(0.05, min(2.95, 3.0 - 4.0 * y * (n4 / n3))) if (n3 > 0 and n4 > 0) else min(2.5, d2 + 0.5)
    return (d1, d2, d3)

def quantize_dense_256(probs: list[float]) -> list[int]:
    # Guarantees >= 1 for all 256 symbols and exact sum == SCALE
    rem = SCALE - 256
    raw = [p * rem for p in probs]
    ints = [1 + int(math.floor(x)) for x in raw]
    diff = SCALE - sum(ints)
    order = sorted(range(256), key=lambda i: (raw[i] - math.floor(raw[i]), -i), reverse=True)
    for i in range(diff):
        ints[order[i]] += 1
    assert sum(ints) == SCALE and all(x >= 1 for x in ints)
    return ints

def quantize_sparse(prob_map: dict[int, float], min_q: int = 1):
    # Quantize selected probabilities plus residual escape mass together.
    # One unit per symbol/event, deterministic largest-remainder tie breaking.
    items = [(sym, p) for sym, p in sorted(prob_map.items()) if p * SCALE >= min_q]
    if len(items) < 256:
        items.append((256, max(0.0, 1.0 - sum(p for _, p in items))))
    total = sum(p for _, p in items)
    if not items or total <= 0: raise ValueError("Invalid sparse distribution")
    remaining = SCALE - len(items)
    raw = [p / total * remaining for _, p in items]
    q = [1 + math.floor(x) for x in raw]
    diff = SCALE - sum(q)
    rank = sorted(range(len(q)), key=lambda i: (-(raw[i]-math.floor(raw[i])), items[i][0]))
    if not 0 <= diff <= len(q): raise ValueError("Quantization residual")
    for i in rank[:diff]: q[i] += 1
    esc = q[-1] if items[-1][0] == 256 else 0
    return [(sym, int(freq)) for (sym, _), freq in zip(items, q) if sym != 256], int(esc)

def train_mkn(records: list[bytes], max_order: int, max_contexts: int, min_count: int):
    # 1) Raw counts for orders 0..max_order
    raw_ctx = [defaultdict(lambda: defaultdict(int)) for _ in range(max_order + 1)]
    ctx_totals = [defaultdict(int) for _ in range(max_order + 1)]
    for rec in records:
        L = len(rec)
        for i in range(L):
            w = rec[i]
            for k in range(0, min(max_order, i) + 1):
                h = rec[i - k:i]
                raw_ctx[k][h][w] += 1
                ctx_totals[k][h] += 1

    # 2) Continuation counts for orders 0..max_order-1
    kn_ctx = [defaultdict(lambda: defaultdict(int)) for _ in range(max_order + 1)]
    kn_ctx[max_order] = raw_ctx[max_order]
    for k in range(max_order - 1, -1, -1):
        # Distinct left-predecessors u for (u + h, w) in raw_ctx[k+1]
        for h_ext, syms in raw_ctx[k + 1].items():
            h = h_ext[1:]
            dst = kn_ctx[k][h]
            for w in syms:
                dst[w] += 1

    # 3) Compute MKN discounts per order 1..max_order
    discounts = [None]
    for k in range(1, max_order + 1):
        flat = {(h, w): c for h, syms in kn_ctx[k].items() for w, c in syms.items()}
        discounts.append(compute_discounts(flat))

    # 4) Order-0 probability (continuation distribution + small uniform floor)
    unigram_cont = kn_ctx[0][b""]
    total_bigrams = sum(unigram_cont.values())
    floor = 1e-4
    p0 = [
        (1.0 - floor) * (unigram_cont.get(s, 0) / total_bigrams if total_bigrams else 1.0 / 256.0)
        + floor / 256.0
        for s in range(256)
    ]

    # 5) Bottom-up exact Interpolated MKN distributions & KL pruning scores
    interp = [{} for _ in range(max_order + 1)]
    interp[0][b""] = {s: p0[s] for s in range(256)}
    candidates = []  # (gain, order, h)

    def get_prob(k: int, h: bytes, w: int) -> float:
        while k > 0:
            d = interp[k].get(h)
            if d is not None:
                if w in d:
                    return d[w]
                # Exact recursive fallback when w not observed in h
                return d[-1] * get_prob(k - 1, h[1:], w)
            k -= 1
            h = h[1:]
        return p0[w]

    for k in range(1, max_order + 1):
        d1, d2, d3 = discounts[k]
        for h, syms in kn_ctx[k].items():
            raw_total = ctx_totals[k][h]
            kn_total = sum(syms.values())
            if kn_total == 0:
                continue
            n1 = sum(1 for c in syms.values() if c == 1)
            n2 = sum(1 for c in syms.values() if c == 2)
            n3p = len(syms) - n1 - n2
            gamma = (d1 * n1 + d2 * n2 + d3 * n3p) / kn_total
            if not 0 < gamma < 1: raise ValueError("Invalid discount mass")
            dist = {-1: gamma}  # store gamma at key -1 for recursive lookup
            gain = 0.0
            lower_seen = 0.0
            suffix = h[1:]
            for w, c in syms.items():
                disc = d1 if c == 1 else (d2 if c == 2 else d3)
                p_low = get_prob(k - 1, suffix, w)
                lower_seen += p_low
                p_cur = max(c - disc, 0.0) / kn_total + gamma * p_low
                dist[w] = p_cur
                if p_cur > 0.0 and p_low > 0.0:
                    gain += p_cur * math.log2(p_cur / p_low)
            gain += gamma * max(0.0, 1.0 - lower_seen) * math.log2(gamma)
            interp[k][h] = dist
            if raw_total >= min_count:
                candidates.append((raw_total * gain, k, h))

    # 6) Select top max_contexts by weighted KL gain
    candidates.sort(key=lambda x: (-x[0], x[1], x[2]))
    kept = [set() for _ in range(max_order + 1)]
    kept[0].add(b"")
    for gain, k, h in candidates:
        if gain <= 0.0:
            break
        if sum(len(kept[o]) for o in range(1, max_order + 1)) >= max_contexts:
            break
        kept[k].add(h)

    return p0, interp, kept

def export_mfm4(out_path: str, max_order: int, p0: list[float], interp, kept) -> str:
    root_q = quantize_dense_256(p0)

    def key_int(k: int, h: bytes) -> int:
        val = int.from_bytes(h, "big")
        if k == 1: return val
        if k == 2: return to_signed_i16(val)
        if k == 3: return val
        return to_signed_i32(val)

    # Sort contexts in exact Java binarySearch order per order
    ordered = [None]
    node_id_map = {b"": 0}
    next_id = 1
    for k in range(1, max_order + 1):
        hs = sorted(kept[k], key=lambda h: key_int(k, h))
        ordered.append(hs)
        for h in hs:
            node_id_map[h] = next_id
            next_id += 1

    backoff_nodes, esc_freqs, offsets = [], [], [0]
    all_syms, all_freqs = bytearray(), []

    for k in range(1, max_order + 1):
        for h in ordered[k]:
            # Nearest kept suffix
            suf = h[1:]
            while suf not in node_id_map:
                suf = suf[1:]
            backoff_nodes.append(node_id_map[suf])
            dist = {w: p for w, p in interp[k][h].items() if w >= 0}
            q_items, esc = quantize_sparse(dist)
            esc_freqs.append(esc)
            for sym, q in q_items:
                all_syms.append(sym)
                all_freqs.append(q)
            offsets.append(len(all_freqs))

    if len(all_freqs) > 2_000_000: raise ValueError("Entry budget exceeded")
    buf = bytearray()
    buf += struct.pack(">4sHBB4i", b"MFM4", 1, max_order, 0,
                       len(ordered[1]), len(ordered[2]), len(ordered[3]), len(ordered[4]))
    buf += struct.pack(f">{len(root_q)}H", *root_q)
    buf += bytes(key_int(1, h) for h in ordered[1])
    if ordered[2]: buf += struct.pack(f">{len(ordered[2])}h", *(key_int(2, h) for h in ordered[2]))
    if ordered[3]: buf += struct.pack(f">{len(ordered[3])}i", *(key_int(3, h) for h in ordered[3]))
    if ordered[4]: buf += struct.pack(f">{len(ordered[4])}i", *(key_int(4, h) for h in ordered[4]))
    if backoff_nodes:
        buf += struct.pack(f">{len(backoff_nodes)}i", *backoff_nodes)
        buf += struct.pack(f">{len(esc_freqs)}H", *esc_freqs)
    buf += struct.pack(f">{len(offsets)}i", *offsets)
    buf += all_syms
    if all_freqs:
        buf += struct.pack(f">{len(all_freqs)}H", *all_freqs)

    with open(out_path, "wb") as f:
        f.write(buf)
    return hashlib.sha256(buf).hexdigest()

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--train", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--max-contexts", type=int, default=32768)
    ap.add_argument("--min-count", type=int, default=3)
    ap.add_argument("--max-bytes", type=int, default=2_000_000)
    ap.add_argument("--order", type=int, choices=[4], default=4)
    args = ap.parse_args()
    with open(args.train, encoding="utf-8") as f:
        records = [codec_map(line.rstrip("\r\n")) for line in f if line.strip()]
    if not records or sum(map(len, records)) > args.max_bytes: raise ValueError("Empty or over-budget mapped training corpus")
    if not 1 <= args.max_contexts <= 100000: raise ValueError("Invalid context budget")
    p0, interp, kept = train_mkn(records, args.order, args.max_contexts, args.min_count)
    sha = export_mfm4(args.out, 4, p0, interp, kept)
    print(f"Exported {args.out} | contexts={sum(len(kept[k]) for k in range(1,5))} | SHA256={sha}")

if __name__ == "__main__":
    main()

