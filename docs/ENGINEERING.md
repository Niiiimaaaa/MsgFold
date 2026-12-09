# MsgFold: from information theory to an offline, cost-aware text communication system

**Engineering white paper | MsgFold v5.1.0 | Project: Nima | December 2026**

[فارسی](ENGINEERING.fa.md) · [SMS engineering and tariff study](SMS-TARIFF.md) · [Wire specification](../WIRE-PROTOCOL-v5.md) · [Source and downloads](https://github.com/Niiiimaaaa/MsgFold/releases/latest)

## Abstract

Short messages pose a different compression problem from large files. A compressor must save enough information to justify its metadata; a protected message must also accommodate a salt and authentication tag; and a binary result must survive a text-only channel. A cellular billing system introduces yet another objective: the shortest textual representation need not cost the least. MsgFold addresses these constraints with a local, adaptive lossless codec, optional authenticated encryption, five reversible text transports and a configurable economic optimizer. The production registry contains 42 method identifiers, including language-specific context models trained offline. The system selects an eligible combination for one of four user-defined objectives while keeping incoming decoding independent of outgoing preferences. This article derives the principal metrics, explains the implementation, presents selected reproducible results and defines the limits of the security and compression claims. It is an engineering account of a released open-source implementation, not a peer-reviewed paper, certification or claim of a universally optimal codec.

## 1. Why short text is a difficult source-coding problem

An ordinary file compressor can spread a header or dictionary across thousands of bytes. An SMS may contain a greeting, a URL, a few Persian sentences, or a structured configuration fragment. A header of six bytes matters when the original is eight bytes; a cryptographic envelope of 34 bytes matters even more. Repetition within a message is also limited. On the other hand, natural languages have strong prior structure: common words, character sequences, punctuation and spelling patterns. A decoder with the same fixed model can exploit that structure without receiving a separate model with each message.

Shannon's source-coding theory [1] provides the conceptual starting point. For a discrete source with probabilities $p_i$, its entropy is

$$H(X)=-\sum_i p_i\log_2 p_i.$$

A model assigning conditional probability $q(x_t\mid h_t)$ to the next symbol gives an ideal coding length of approximately

$$L_q(x)=-\sum_{t=1}^{n}\log_2 q(x_t\mid h_t).$$

A symbol with probability 1/2 costs about one bit; one with probability 1/16 costs about four. Real coders add termination, finite-precision and format overhead. Better prediction reduces expected coding length only when predictions match the source. A good Persian model may be a poor model of a random password, and no lossless compressor can shorten every possible input: there are fewer shorter binary strings than original strings of a given length. Thus MsgFold retains an uncompressed RAW candidate rather than promising a universal ratio.

### 1.1 What exactly is preserved?

The contract is exact restoration, not semantic similarity. Let `x` be a valid Unicode string and `D` the corresponding decoder:

$$D(E(x))=x.$$

The UTF-8 bytes represent the exact original content. Persian half-space (`U+200C`), Arabic and Persian variants of letters, combining marks, emoji, leading/trailing whitespace and CR/LF must survive. For instance, `می‌روم` (with a zero-width non-joiner) must not turn into `میروم`; `é` and `e` followed by a combining acute accent may look similar but are distinct inputs. Malformed UTF-16 is rejected rather than silently replaced. The core limits original/payload byte lengths to 100,000, not 100,000 visible characters. This is a resource bound, not an SMS network capability.

### 1.2 Measure the correct quantity

Let $B$ be original UTF-8 bytes, $P$ compressed payload bytes, $F$ framed bytes, $L$ encoded characters, $m$ modeled SMS segments and $C$ estimated price.

$$R_{payload}=B/P,\qquad S_{payload}=100(1-P/B)\%.$$

Ratios apply to nonempty denominators. A compression ratio of 4:1 means the payload is 25% of original bytes, not that four SMS necessarily become one. Transport size, byte savings and cost savings answer different questions. For example, an illustrative 160-byte input compressed to 40 bytes has a 4:1 payload ratio. Plain framing yields 46 bytes, while protected framing yields 74 bytes. The transmitted strings then depend on the chosen alphabet. An empty input does not have a meaningful compression ratio.

## 2. System architecture: four independent layers

```mermaid
flowchart TD
  A[Exact Unicode input] --> B[Lossless compressor candidates]
  B --> C[Predict frame sizes]
  C --> D[Enumerate allowed text transports]
  D --> E[Rank by objective and tariff]
  E --> F[Selected codec and transport]
  F --> G[CRC32 or optional AEAD framing]
  G --> H[Canonical text encoding]
  H --> I[Recheck length, parts and estimated cost]
  I --> J[Copy or confirmed Android SMS]
  J --> K[Decode transport]
  K --> L[Verify CRC or authenticate]
  L --> M[Decode identified codec]
  M --> N[Exact original text]
```

This distinction is essential. Compression removes statistical redundancy; cryptography protects content using a secret; transport encoding represents binary data using a constrained alphabet; economic optimization chooses among representations. Transport encoding is not cryptography, and a tariff heuristic is not an entropy coder. The planner uses predicted sizes before encryption; only the selected candidate is sealed with fresh randomness. It does not repeatedly generate ciphertext until a cheap-looking result appears. Final metrics are checked against the actual encoded text.

## 3. The 42-entry production codec registry

The identifiers are a protocol contract, not 42 unrelated inventions. Several are combinations of reversible transforms, context predictors and entropy coders. The exact immutable names are listed in the [wire specification](../WIRE-PROTOCOL-v5.md).

| IDs | Production family | Source of savings | Typical limitation |
|---|---|---|---|
| 0–6 | RAW, DEFLATE, dictionary, phrase, compact and structural combinations | Repeated substrings, known phrases and recognizable structures | Header and token overhead on very short or novel input |
| 7–15 | Bit packing, arithmetic coding and reversible Unicode mapping, including combined paths | Small alphabets and unequal symbol probabilities | Escape overhead for uncommon characters |
| 16–27 | PPM orders 0–3 and Persian/English-specific variants | Conditional probabilities from recent symbols and priors | Context sparsity and escape cost |
| 28–35 | Context mixtures and revised language-specific mixtures | Combining complementary predictions | More computation; imperfect model calibration |
| 36–39 | Word tokens and word-context combinations | Recurring words and phrases | Out-of-vocabulary tokens and case/spacing |
| 40–41 | Frozen sparse statistical models (FA and EN) | Trained byte-context probabilities and backoff | Domain shift and model footprint |

### 3.1 Dictionary and structural transforms

DEFLATE [2] combines LZ-style backward references with entropy coding. If a sequence repeats, a length/distance reference may be cheaper than repeating literal bytes. A fixed dictionary can provide useful matches even near the start of a small input. Phrase and compact representations further exploit known text patterns and structured substrings. The cost of the token, any escape and the framing must be counted; replacing a short literal with a longer token is not automatically beneficial. Exact restoration must include delimiters and capitalization.

A reversible Unicode mapping can make common Persian letters one byte in an internal representation instead of the two UTF-8 bytes normally required for those characters. The trainer's mapping preserves ASCII, maps listed common symbols to designated byte values and represents other UTF-8 bytes with an escape. It never normalizes text. This is a representation transform, not by itself a general-purpose entropy coder. Combining mapping with arithmetic or dictionary coding can create gains where direct UTF-8 coding cannot.

### 3.2 Arithmetic and context coding

Arithmetic coding [3] encodes an entire sequence as a progressively narrowed interval. In the ideal real-number description, if the current range is `[a,b)` and the next symbol has cumulative probability bounds `l,u`, update it to `[a+(b-a)l, a+(b-a)u)`. Frequent symbols occupy wider subintervals. For example, with probabilities A=1/2, B=1/4, C=1/4, the illustrative sequence `AB` occupies `[0.25,0.375)` under a fixed model, a range of width 1/8, corresponding to three ideal bits. A practical coder uses integer intervals, renormalization and a reproducible termination scheme. Model and coder must agree exactly, even when implementations run on different operating systems.

Prediction by partial matching (PPM) [4] conditions a symbol on a recent context. A context of order three uses up to three preceding symbols; order zero ignores preceding context. When a symbol is unavailable in a higher-order distribution, an escape allows a lower-order distribution to encode it. High orders may capture strong language patterns but have more sparse counts. Context mixtures combine information from complementary predictors; these are statistical methods rather than generative large language models. No semantic approximation or cloud inference is involved.

### 3.3 Sparse Kneser–Ney-derived language models

For general intuition, an interpolated discounted n-gram distribution has the form

$$p(w\mid h)=\frac{\max(c(hw)-D(c(hw)),0)}{c(h)}+\lambda(h)p(w\mid h'),$$

where `h'` is a shorter context. The first term discounts observed events; the second allocates leftover probability to lower-order evidence. Kneser–Ney smoothing uses continuation statistics rather than relying solely on raw lower-order frequency; modified discounts depend on count classes [5].

MsgFold's trainer (`research-v4/train_mkn_v4.py`) uses MKN-derived weights, continuation counts, weighted KL-divergence-based context pruning, an order-four limit, a 32,768-context cap and minimum count 3. Probabilities are quantized to a scale of 16,384. The runtime (`SparseKnModel.java`) uses integer range coding and sparse escape/backoff tables. This is **not** a claim that the runtime evaluates the full interpolated MKN formula exactly. Floating-point training and deterministic integer decoding are separated. The model loader validates table structure, sorted symbols, probability mass and retained suffix links. The same binary tables must be available to both endpoints.

| Training provenance | Persian (ID 40) | English (ID 41) |
|---|---:|---:|
| Training records | 12,003 | 12,025 |
| Development records | 1,480 | 1,456 |
| Test records | 1,517 | 1,519 |
| Mapped training bytes | 419,302 | 949,992 |
| Frozen model size | 675,436 bytes | 938,880 bytes |

Source: [R1 provenance](../research-v4/R1-provenance.json), [model notice](../MODEL-NOTICE.txt). UCI SMS Spam Collection (ham subset) supplied 3,000 English out-of-domain evaluation records, not training. Persian source IDs and 195 matching usernames were reconstructed for all 12,003 training records. The original corpora are not bundled. The Persian source is documented under Tatoeba's default CC BY 2.0 FR terms and the English source is a CC0-designated export; the notice separates these from the MIT application code. Attribution recovery is not a legal determination for the trained binary.

A future retrained model must use a new protocol identifier/version. Replacing the binary under ID 40 or 41 would change the probability intervals and could make existing messages undecodable. The frozen model is part of the wire contract, just as a fixed dictionary is. Research experiments such as BPE are not automatically additional production codec IDs.

## 4. Cryptographic framing: security is separate from compression

### 4.1 Plain mode

| Field | Bytes for present codec IDs |
|---|---:|
| Header `F0` | 1 |
| Canonical codec varint | 1 |
| Compressed payload | P |
| CRC32, big-endian | 4 |

Thus `F = P + 6`. CRC32 covers the preceding bytes and helps detect accidental corruption. It is public and recomputable, so it cannot authenticate a sender or resist intentional modification. Without encryption the encoded text is not confidential.

### 4.2 Protected mode

```
F1 | random salt (16 bytes) | encrypted(codec-id || payload) | GCM tag (16 bytes)
```

For IDs 0–41, `F = P + 34`. The protected profile uses AES-256-GCM [6], a 96-bit nonce and 128-bit authentication tag. Associated authenticated data (AAD) is the header byte `F1`. The exact password is encoded as strict UTF-8, then standard padded Base64 to produce an unambiguous ASCII input for the platform KDF. This preprocessing neither strengthens the password nor encrypts it. The derivation is

$$K=\operatorname{PBKDF2}_{HMAC-SHA256}(\operatorname{Base64}(\operatorname{UTF8}(password)),\ domain\Vert salt,600000,32\ bytes).$$

The domain string is `MsgFold-v5-PBKDF2-GCM128`; the 16-byte salt comes from `SecureRandom`. The first 12 salt bytes form the GCM nonce. Since a per-salt key is derived, the construction relies on fresh salts and correct randomness; do not reuse a salt/key/nonce combination. This project-specific profile is documented in [NextFrame.java](../app/src/main/java/ir/parspack/sms/NextFrame.java). Standard primitives do not establish that the overall custom protocol is certified or formally verified. PBKDF2's definition is described in RFC 8018 [7].

A recipient must authenticate before decompressing protected data. Invalid tags, wrong passwords, malformed frames, noncanonical varints and unsupported codec IDs fail rather than being returned as authenticated content. A captured message allows offline password guessing: the attacker can derive a trial key and test the tag without interacting with the recipient. Six hundred thousand iterations raise the cost per guess but cannot create entropy in a weak password. Use a unique high-entropy shared passphrase distributed through a separate authenticated secure channel. An authentication tag proves knowledge of a shared secret, not a unique person's identity; both parties can create valid messages.

### 4.3 Threat model and non-goals

| Threat or requirement | What the v5 profile provides / does not provide |
|---|---|
| Passive content interception | Confidentiality with a sufficiently strong secret and correct implementation |
| Accidental corruption | CRC in plain mode; authentication in protected mode |
| Unauthorized modification | Protected tags checked before decompression; plaintext CRC is not protection |
| Metadata, sender/recipient numbers, timing and length | Not hidden by payload encryption |
| Replay | No anti-replay sequence or replay database |
| Device compromise, keyboard, clipboard, accessibility, screenshots | Not solved by the wire protocol |
| Key agreement, identity, forward secrecy | Not implemented |
| Compression-length side channel | Length remains observable; do not combine attacker-chosen material with secrets under repeated observation |

Android optionally saves a passphrase wrapped with Android Keystore and can block screenshots. Selected temporary buffers are cleared; immutable strings and platform copies cannot be guaranteed to be erased. The desktop does not promise a hardware-backed vault. No Internet or incoming-SMS permission is needed by the app; direct SMS and explicit SIM selection use optional `SEND_SMS` and `READ_PHONE_STATE`. The system contact picker avoids address-book permission. Preferences and an unfinished-send flag may persist, and the OS messaging provider may store outgoing messages. Offline processing is not anonymity or carrier privacy. Legacy encryption profiles differ from v5 and must not be described as equally strong.

## 5. Transport coding and discrete optimization

An alphabet of size $M$ has an ideal radix information density of $\log_2M$ bits per symbol; fixed markers, block alignment and restricted ranks reduce real capacity. A Base32 Persian alphabet yields five bits per symbol; Base42 increases that to about 5.39. GSM-85 uses single-septet ASCII symbols; Ultra uses 255 nonblank Braille characters. Hybrid additionally satisfies the empirical Persian tariff rule per segment by enumerating valid strings. Its combinatorial construction and the distinction between SMS encoding and billing are derived in the companion [SMS article](SMS-TARIFF.md).

Let `A` be the set of eligible compressors, `W` the allowed transports, `T` the receiver compatibility profile. The planner searches the allowed pairs `(a,w)` in their intersection. In full automatic mode it evaluates eligible generated codec candidates, while custom-auto restricts the masks and manual requires exactly one method and transport. Output family is a hard independent restriction: Auto permits all five, Persian permits Base32/Base42, English permits GSM85, and Unicode permits Ultra/Hybrid. An impossible intersection fails, not silently falls back. Incoming decode is unconstrained by these outgoing selections.

The primary minimization quantity is one of `C`, `m`, `L`, or `P`. After the primary comparison the stable tie-break order is segments, cost, characters, payload bytes, codec ID and transport order (with the primary already compared). This is a finite discrete search, not a proof of globally minimal compressed representation across arbitrary algorithms. Changing only the rates can change the winner without changing compression or encryption. See [Optimizer5.java](../app/src/main/java/ir/parspack/sms/Optimizer5.java).

## 6. Reproducible results, not marketing ratios

The following selected payload measurements are from the project's JVM `ReleaseTest` benchmark output recorded during final stable validation. These are individual examples, not corpus-average results; the benchmark includes historical encoder paths. They report the compression layer only, excluding framing and transport overhead.

| Sample | UTF-8 bytes | Payload bytes | Ratio | Selected method |
|---|---:|---:|---:|---|
| Persian casual C | 209 | 44 | 4.75:1 | FA-SPARSE-KN-R1 |
| Persian formal | 224 | 38 | 5.89:1 | FA-WORD-MIX |
| English B | 109 | 27 | 4.04:1 | EN-SPARSE-KN-R1 |
| Mixed text | 125 | 31 | 4.03:1 | COMPACT-PPM2 |
| URL | 43 | 21 | 2.05:1 | COMPACT |
| Random password example | 16 | 16 | 1.00:1 | RAW |
| Unicode and whitespace | 66 | 45 | 1.47:1 | ARITHMETIC |
| Repeated text (synthetic extreme) | 900 | 5 | 180:1 | COMPACT-PPM2 |

The last row is deliberately not representative of normal language: extreme repetition is easy to compress. The RAW row is equally important evidence that the optimizer must handle incompressible inputs. A fair comparison must publish corpus selection, numerator, denominator, header policy, encryption state, receiver compatibility, per-sample or aggregate ratios, and runtime/memory. An aggregate byte ratio `sum(B)/sum(P)` differs from the arithmetic mean of individual ratios. No latency or throughput claim is made here because timing depends on hardware, warm-up, input and selected modes.

### 6.1 Regression evidence

| Recorded final JVM suite check | Coverage / result |
|---|---|
| Historical fixtures | 285 source-generated frames from 18 archives; exact restoration and protection detection |
| Goal/family/security matrix | 160 round trips (5 inputs × 4 goals × 4 families × 2 protection states) |
| Candidate-ranking comparisons | 14,720 |
| Planned vs actual transport metrics | 1,840 checks; synthetic secure-size frames used for metric-only checks |
| Transport regression | 904 round trips, including large and leading-zero frames; 900 particular mutations rejected |
| Manual selections | 210 compressor/transport combinations |
| Additional audit regression | 125 round trips plus malformed Unicode, incompatible family, CRC/GCM tamper and cancellation checks |
| Trained model direct tests | 1,000 randomized round trips with appended-stream rejection checks |
| SMS planning | 27 cases with simulated divider, exact reassembly and boundaries |
| Tariff replay | 80/82 exact, 82/82 nominal, aggregate 36,140 IRR |

These categories overlap in purpose and must not be summed into a count of independent security tests. Synthetic corruption tests do not prove all corruptions are detected, and the replay is not a statistically independent billing validation. The stable JVM suite and Swing checks ran successfully; Android compile/signing and Windows packaging are separate build workflows. Source UI checks are not device-rendering tests. No new paid SMS was sent by these automated tests.

## 7. Interoperability, lifecycle and reproducibility

Transport markers identify modern wire profiles: ASCII `S`, Persian `۰` (Base42), Braille `⠂` (Ultra) and Persian `۲` (Hybrid); Base32 uses its alphabet and binary header. Legacy Ultra/Hybrid markers `⠁` and `۱` keep their outer CRC, unlike new v5 transport where the frame already has CRC or AEAD. Old raw-key CTR/HMAC and GCM profiles retain their own verification rules. The historical 0x20–0x2B header ambiguity needs successful legacy authentication where the original key is available; an ambiguous parse must never be reported as authenticated without verification. Original raw keys may be necessary for historical messages. The 285 fixtures cover included cases, not every possible older message. See [WIRE-PROTOCOL-v5.md](../WIRE-PROTOCOL-v5.md).

The Android direct sender snapshots exact content, recipient, subscription, predicted parts and cost and asks for confirmation. It checks the system divider and exact join. A sent callback is distinct from a delivery report. There is no automatic retry or switching SIM; already-submitted parts cannot be recalled. The user can instead copy text or use the system compose app. The separate send-original action is plaintext even if the encryption toggle is active. Java desktop uses the same codec, not direct cellular SMS.

To reproduce, clone the immutable release tag and run with JDK 17+ and Bash:

```bash
git clone --branch v5.1.0 https://github.com/Niiiimaaaa/MsgFold.git
cd MsgFold
bash tests/run-core.sh
python3 tests/check-android-ui.py
```

The historical manifest documents fixture origins. Check model hashes against the [model notice](../MODEL-NOTICE.txt) and release assets against `SHA256SUMS.txt`. Building an APK requires the Android SDK and Gradle configuration; official signing keys are not public. See the [README](../README.md) for platform-specific build steps. Suggested further research includes held-out real-world corpora, controlled comparisons of BPE/context/structural variants, latency and memory profiling, malformed input fuzzing, independently reviewed protocol analysis, and route-specific SMS integrity tests. New research should preserve historical model IDs and distinguish measured results from hypotheses.

## Conclusion

MsgFold demonstrates why a text communication system cannot be evaluated solely by the number of characters it produces. Prediction and reversible coding determine payload information, authenticated framing determines protection overhead, text transport determines channel fit, and segmentation plus empirical tariffs determine price. Keeping those layers independent allows each to improve without invalidating the others. The system is useful precisely because its choices and limitations can be inspected and reproduced; it does not promise universal compression, unbreakable encryption or guaranteed carrier delivery.

## References

1. C. E. Shannon, *A Mathematical Theory of Communication*, Bell System Technical Journal, 1948. [DOI](https://doi.org/10.1002/j.1538-7305.1948.tb01338.x).
2. P. Deutsch, *DEFLATE Compressed Data Format Specification*, RFC 1951, 1996. [RFC](https://www.rfc-editor.org/rfc/rfc1951).
3. I. H. Witten, R. M. Neal, J. G. Cleary, *Arithmetic Coding for Data Compression*, Communications of the ACM 30(6), 1987. [DOI](https://doi.org/10.1145/214762.214771).
4. J. G. Cleary, I. H. Witten, *Data Compression Using Adaptive Coding and Partial String Matching*, IEEE Transactions on Communications, 1984. [DOI](https://doi.org/10.1109/TCOM.1984.1096090).
5. S. F. Chen, J. Goodman, *An Empirical Study of Smoothing Techniques for Language Modeling*, ACL 1996; extended journal study, 1999. [ACL Anthology](https://aclanthology.org/P96-1041/).
6. NIST, *Recommendation for Block Cipher Modes of Operation: GCM and GMAC*, SP 800-38D. [Official publication](https://csrc.nist.gov/pubs/sp/800/38/d/final).
7. IETF, *PKCS #5: Password-Based Cryptography Specification Version 2.1*, RFC 8018, 2017. [RFC](https://www.rfc-editor.org/rfc/rfc8018).
8. [Tatoeba](https://tatoeba.org/en/terms_of_use), [UCI SMS Spam Collection](https://archive.ics.uci.edu/dataset/228/sms+spam+collection), and MsgFold's reproducible source and fixtures. References explain the underlying methods; they do not imply endorsement or certification of MsgFold.
