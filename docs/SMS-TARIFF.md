# Beyond character counts: SMS information capacity, Iranian tariff inference and constrained transport coding

**Engineering research article | MsgFold v5.1.0 | Project: Nima | December 2026**

[فارسی](SMS-TARIFF.fa.md) · [Compression and cryptographic architecture](ENGINEERING.md) · [Wire protocol](../WIRE-PROTOCOL-v5.md)

## Abstract

The cost of a text message is not generally proportional to the number of characters visible on a phone. SMS user-data capacity is limited by an octet budget, the selected encoding and concatenation headers, while the actual monetary charge depends on a separate operator policy. In Iranian prepaid-line experiments conducted during MsgFold development, Unicode messages could receive different nominal tariffs despite identical physical encoding. A deterministic empirical classifier, Tariff V3, combines a Persian/Arabic character gate and a threshold on selected code points. On 82 preserved controlled messages the model reproduces 80 exact charges and all 82 nominal outcomes; the two one-rial deviations cancel in aggregate. MsgFold uses the model not only to estimate costs, but also to construct a reversible high-density textual representation (Hybrid) satisfying the modeled class constraint at each segment boundary. This article distinguishes the telecommunications standard from observed charging behavior, derives the constrained enumerative code, presents numerical counterexamples and explains how to reproduce the experiment without sending new paid SMS. It does not purport to describe every Iranian carrier's billing algorithm.

## 1. Physical capacity of SMS: bits before characters

3GPP TS 23.038 defines alphabets and encoding conventions; TS 23.040 describes SMS realization, including transport protocol data units (TPDUs) and the user data header (UDH) [1–2]. In the usual SMS model the TP-UD field can hold at most 140 octets, i.e. 1,120 bits. An octet is eight bits; a GSM septet is seven. With no UDH, the resulting capacities are

$$\lfloor1120/7\rfloor=160\text{ septets},\qquad\lfloor1120/16\rfloor=70\text{ 16-bit units}.$$

A common concatenation header using an 8-bit reference occupies six octets including the UDH length byte. That leaves 134 octets; GSM septet alignment and Unicode units give modeled multipart limits of 153 septets and 67 units per segment. All parts of a concatenated message use the multipart budget, including the first. A 16-bit reference or extra information elements may change the capacity. The values below represent the common modeled case, not a promise about every device or route.

| Encoding | Single-part capacity | Multipart capacity per part | Common pitfall |
|---|---:|---:|---|
| GSM-7 default alphabet | 160 septets | 153 septets | Extension table symbols use two septets |
| UCS-2/Unicode route modeled as UTF-16 | 70 units | 67 units | Supplementary symbols consume two units |

### 1.1 Character, code point, code unit and septet

A grapheme cluster is a user-perceived character. It can contain several Unicode code points; each code point requires one or two UTF-16 code units. UTF-8 is a different byte representation again. `A` has one code point, one UTF-16 unit and one UTF-8 byte; `س` has one code point, one UTF-16 unit and two UTF-8 bytes; `😀` has one code point, two UTF-16 units and four UTF-8 bytes. `e` plus combining acute accent is two code points but normally appears as one grapheme. The Persian zero-width non-joiner is an additional code point even when invisible. These distinctions matter for exact restoration and billing. The default GSM extension table includes `^`, `{`, `}`, `[`, `]`, `\\`, `~`, `|` and `€` (also form feed); they typically require an escape septet plus the symbol septet. A GSM string of 80 carets fits exactly; 81 does not.

`SmsTariffEngine.estimate` first decides whether every code point belongs to its frozen GSM basic/extension sets. If yes, it counts septets; otherwise, it counts UTF-16 units for the entire string. It walks the string in code-point order, splitting only when the next complete unit group would exceed capacity. Empty text yields zero modeled SMS. It does not split a surrogate pair or the two-septet encoding of a single extension symbol. With supplementary Unicode the engine marks uncertainty because actual UCS-2 routes may not preserve such symbols.

| Example | Total units | Model segmentation |
|---|---:|---|
| 160 `A` | 160 GSM | 1 × 160 |
| 161 `A` | 161 GSM | 153 + 8 |
| 80 `^` | 160 GSM | 1 × 160 |
| 81 `^` | 162 GSM | 152 + 10 (complete extension pairs) |
| 70 `س` | 70 Unicode | 1 × 70 |
| 71 `س` | 71 Unicode | 67 + 4 |
| 66 `س` + `😀` + 3 `س` | 71 Unicode | 66 + 5 (surrogate pair kept together) |

The ceiling formula `ceil(units/cap)` is exact for fixed one-unit symbols, but can underestimate when an escape pair or surrogate pair cannot be split at a boundary. The algorithm therefore uses actual ordered traversal. The Android sender additionally calls `SmsManager.divideMessage` [3] and checks that joining its parts gives the exact input. The estimator models the common UDH; system division and carrier behavior can differ. This is ordinary text SMS, not binary SMS, MMS or a replacement for the cellular protocol.

## 2. Research question: encoding class is not billing class

The central observation was that the physical alphabet alone failed to predict the charge on the tested Iranian line. A Unicode Braille-only string could cost the nominal English price, while a mixed string with a sufficiently qualified Persian character set could cost the nominal Persian price. Accordingly, the model keeps two questions separate:

1. How many physical SMS segments does the string occupy under the assumed encoding rules?
2. How is each of those segments classified for monetary charging on the empirically tested line?

The editable default rates are `r_P = 234 IRR` and `r_E = 524 IRR` per segment. They are experimental nominal rates, not a current national tariff schedule. IRR denotes rials, not tomans. The nominal low rate is 55.34% below the high rate; it is not correct to say all users save 55.34% because segments and tariffs can both differ.

## 3. Experimental evidence and the V3 model

The controlled dataset is preserved as [`tests/tariff-v3-controlled.tsv`](../tests/tariff-v3-controlled.tsv). Each row contains an experiment ID, Base64 of the original UTF-8 test text and the observed monetary charge in IRR. Base64 preserves exact code points, whitespace and line endings in the fixture; it is not the alphabet necessarily sent in the experiment. Tests varied script, numbers, punctuation, threshold lengths, non-GSM symbols and multipart structure. Inference proceeded by testing boundary cases rather than assuming that a fixed percentage of visible Persian letters always determined a price.

Define `G` as the implementation's explicit set of Arabic-block letters plus Arabic-Indic digits `U+0660..0669` and Persian digits `U+06F0..06F9`. Define `Q = G ∪ {ASCII digits, ?, !, ., ,, -}`. The code defines `G` with a frozen explicit membership list, not the entire Arabic Unicode block. Some listed letters were inferred rather than tested individually. For one already-segmented string `s`, set

$$N=\#\text{code points},\quad F=\sum_{c\in s}\mathbf{1}_{c\in G},\quad S=\sum_{c\in s}\mathbf{1}_{c\in Q}.$$

The rule implemented by V3 is

$$\operatorname{PersianClass}(s)=(F>0)\land\left(S\ge\left\lfloor N/5\right\rfloor\right).$$

The entire message cost is

$$\widehat C=\sum_{j=1}^{m}r(s_j)=m_P r_P+m_E r_E,\qquad m=m_P+m_E.$$

The floor matters: it is not equivalent to a strict 20% threshold for every length. A single qualified character among nine has threshold one, among ten threshold two. Even if the threshold is zero, the gate must still be satisfied. Digits alone in ASCII can score highly yet fail the gate. Arabic question mark `؟` and comma `،` are not ASCII `?` and `,`, and are not scored by the ASCII subset. A visual resemblance does not imply identical treatment.

### 3.1 Representative measured boundary cases

The following rows are selected from the released fixture, with notation `A×k` meaning k literal repetitions. The score/gate columns are derived from the published rule, and the final two columns distinguish prediction and observation.

| Test ID | Input pattern | N | F | S | Threshold | Predicted IRR | Observed IRR |
|---:|---|---:|---:|---:|---:|---:|---:|
| 1 | `س` + A×9 | 10 | 1 | 1 | 2 | 524 | 524 |
| 2 | `س` + A×8 | 9 | 1 | 1 | 1 | 234 | 234 |
| 53 | `سلا??` + A×24 | 29 | 3 | 5 | 5 | 234 | 234 |
| 54 | `سلا??` + A×25 | 30 | 3 | 5 | 6 | 524 | 524 |
| 55 | `سلا` + 2 spaces + A×24 | 29 | 3 | 3 | 5 | 524 | 524 |
| 58 | `س123` + A×16 | 20 | 1 | 4 | 4 | 234 | 234 |
| 59 | `۱۲۳۴۵۶` + A×24 | 30 | 6 | 6 | 6 | 234 | 234 |
| 61 | `؟؟؟؟؟؟` + A×24 | 30 | 0 | 0 | 6 | 524 | 524 |
| 67 | `س؟؟؟` + A×16 | 20 | 1 | 1 | 4 | 524 | 523 |
| 68 | `س,,,` + A×16 | 20 | 1 | 4 | 4 | 234 | 235 |
| 69 | `س،،،` + A×16 | 20 | 1 | 1 | 4 | 524 | 524 |
| 71 | `س---` + A×16 | 20 | 1 | 4 | 4 | 234 | 234 |
| 78 | Persian digit `۱` + ASCII `1`×69 | 70 | 1 | 70 | 14 | 234 | 234 |

The two one-rial deviations must remain in the data. Their sum is 758 IRR under both observed and predicted values; the cause is unknown. A nominal replay maps those two observations to their respective nominal classes, not to changed observations.

### 3.2 Per-segment, not global, classification

Test 82 is 134 code points arranged as two 67-unit segments. Its recorded charge is 758 IRR, consistent with one low and one high segment. This illustrates why applying the threshold to the concatenated text as a whole is not sufficient. In general, a valid global score may be concentrated in a single segment. In the first segment of a hypothetical 134-symbol Unicode string containing 67 Persian letters followed by 67 Braille symbols, the first part qualifies and the second lacks the gate. Its estimated cost is `234 + 524 = 758 IRR`, even though the entire string has 50% qualified letters.

### 3.3 Statistical interpretation of the results

| Quantity | Controlled set |
|---|---:|
| Messages | 82 |
| Exact predicted monetary charge | 80 (97.56%) |
| Nominal outcome replay | 82 (100%) |
| Total observed | 36,140 IRR |
| Total predicted | 36,140 IRR |
| Sum of absolute prediction errors | 2 IRR |
| Mean absolute error | 0.02439 IRR/message |
| Maximum absolute error | 1 IRR |

These are in-sample fit/replay metrics on deliberately constructed test strings, not confidence intervals or independent accuracy guarantees. Equal total cost alone would be insufficient; positive and negative errors can cancel. Earlier exploratory measurements are not merged into this reproducible subset. Without independent carrier/time/plan samples it would be invalid to claim a nationwide 100% accuracy. Possible future variables include taxes, bundles, destination policies, rounding, changed tariffs, carrier transformations, UDH variants and handset behavior. The user may change the rates; that does not change the inferred V3 classification logic. No further paid experiments are needed to reproduce the released test suite.

## 4. Transport density: from binary to text

After compression and optional encryption the payload is a binary frame. It cannot safely be pasted as arbitrary bytes into a text message. Radix coding interprets blocks of bytes as integers and expresses those integers in an allowed character alphabet. For an unconstrained alphabet of size `M`, `log2(M)` is the ideal bits per symbol; fixed blocks, prefixes and partial tails cost some capacity. The application's five transports have different alphabets, physical encodings and modeled billing classes.

| Transport | Alphabet | Ideal bits/symbol | Modeled route | Nominal class |
|---|---|---:|---|---|
| GSM85 | 85 single-septet ASCII symbols | 6.409 | GSM-7 | High |
| Persian Base32 | 32 Persian letters | 5.000 | Unicode | Low |
| Persian Base42 | 32 letters + 10 Persian digits | 5.392 | Unicode | Low |
| Ultra | 255 nonblank Braille symbols | 7.994 | Unicode | High |
| Hybrid | 255 Braille + 15 scored ASCII + 42 Persian | Variable constrained capacity | Unicode | Low per modeled part |

These are reversible representations, not encryption. A pure Braille string exploits nearly eight bits per symbol but fails the tariff gate. Persian Base42 qualifies easily but has lower symbol density. Hybrid uses a larger alphabet while requiring enough qualified symbols in every part. Its density cannot be obtained by treating all 312 symbols as freely available.

## 5. Hybrid: a constructive constrained code, not a padding trick

The central algorithm in [`HighDensityTransport.java`](../app/src/main/java/ir/parspack/sms/HighDensityTransport.java) counts all permissible completions of a prefix. It uses three disjoint groups: `B` (255 nonblank Braille characters, score zero), `D` (15 ASCII digits/punctuation, score one but no gate), and `G_H` (42 Persian letters/digits, score one and gate). The latter is a transport-specific subset of the full tariff gate set.

Let `C(n,k,f)` count strings of n remaining positions requiring at least k more scored symbols, where `f=1` means at least one Persian gate symbol is still required. The exact recurrence is

$$C(0,k,f)=\begin{cases}1&k=0\land f=0\\0&\text{otherwise}\end{cases}$$

$$C(n,k,f)=255C(n-1,k,f)+15C(n-1,\max(0,k-1),f)+42C(n-1,\max(0,k-1),0).$$

Every valid next character belongs to exactly one group, so the three terms partition the completion space. The base case accepts only satisfied constraints. For a first part of total length `N`, the Persian v5 marker `۲` occupies one position and supplies one scored character and the gate; therefore `C(N-1,max(0,floor(N/5)-1),0)` is the count. Later parts have no prefix and use `C(N,floor(N/5),1)`. Ultra instead uses powers of 255 with its own first marker.

A simplified counting example: for a hypothetical later segment of length one, `floor(1/5)=0` but the gate is mandatory. The only valid strings are the 42 Persian symbols, so `C(1,0,1)=42`, not 312. For two positions with a gate requirement and no score requirement, the number is `312²-270²=24,444` (subtract strings containing only B and D). These are explanatory small states of the same recurrence.

### 5.1 Rank and unrank

The code fixes the group order and the order of characters within each group. Each possible next character corresponds to a block of valid completions of size given by the recurrence. To encode, interpret bytes as a nonnegative integer rank, subtract complete blocks preceding the selected group/character, output that character, and continue with the residual rank. To decode, accumulate the sizes of all preceding blocks and reverse the integer representation. The implementation uses `BigInteger`, not floating-point estimates. Thus a message is encoded directly into the constrained set; the encoder does not append arbitrary filler characters after encryption or hope that random ciphertext happens to meet a tariff condition.

The whole-byte capacity of a state with `C` valid strings is `floor(log2(C)/8)`. Leading zero bytes and variable-size final blocks are handled with length-dependent rank offsets; canonical re-encoding checks reject unused/noncanonical representations. The test suite checks that the sum of ranks reserved for alternative tail byte lengths fits the available count. The first marker and per-part boundaries are part of the capacity calculation, not afterthoughts. The current frame transport omits the redundant historical outer CRC; its binary frame already contains CRC or AEAD. Legacy transport retains its historical CRC and distinct markers.

### 5.2 Actual capacity in bytes

| Segment under the modeled UDH | Ultra | Hybrid |
|---|---:|---:|
| First/only part (70 symbols) | 68 | 71 |
| First concatenated part (67 symbols) | 65 | 68 |
| Subsequent full part (67 symbols) | 66 | 69 |

Source: capacity function and `TariffIntegrationTest.java`. These are total frame-space capacities before subtracting any legacy outer checksum. For v5, a 71-byte Hybrid single frame leaves at most 65 plain payload bytes or 37 protected payload bytes. Ultra's 68-byte frame leaves at most 62 or 34 respectively. The boundary change from 70 to 67 applies to every concatenated part. These figures do not predict live network preservation of Braille or mixed Unicode.

## 6. Why the minimum SMS count may not minimize cost

The optimizer considers frame size, output length, segments and price for each eligible compressor/transport pair. It chooses the minimum under one explicit goal: price, parts, characters or payload bytes. User output family and historical target restrict the candidate set. The actual generated string is rated again. Encryption uses fresh randomness once after the plan is chosen.

A real protected fixture from `OutputFamilyTest.java` demonstrates the difference. Its compressed payload is 40 bytes and its v5 protected frame is 74 bytes. With default rates, two candidate transports produce:

| Metric | Hybrid | GSM85 |
|---|---:|---:|
| Compressed payload | 40 B | 40 B |
| Protected frame | 74 B | 74 B |
| Output length | 73 | 94 |
| Estimated SMS parts | 2 | 1 |
| Estimated price | 468 IRR | 524 IRR |

The cost goal selects Hybrid: 56 IRR less (10.69% relative to the GSM85 price). The parts goal selects GSM85. The characters goal selects Hybrid; maximum payload compression can select GSM85 under its segment-count tie-breaker when payload sizes are equal. No cryptographic parameter or compressed bytes need to change to explain the difference. In general, two low-rate parts beat one high-rate part only when `2r_P < r_E`. With the tested rates, three low-rate parts cost 702 IRR and do not beat one high-rate part. With inverted or equal rates, the result may change. The optimizer is tariff-parameterized, not a hardcoded preference for Hybrid.

## 7. Practical transport and the Android sending state machine

Text transport assumes exact code-point preservation. SMS gateways may substitute or normalize characters; the receiving endpoint must paste the complete string without changing it. English mode restricts the alphabet to GSM85 and is an alternative when a route does not preserve non-GSM symbols, not a delivery guarantee. Tests of one route cannot certify another.

The direct sender uses the Android system divider and exact reassembly validation, asks the user to confirm recipient, SIM, part count and estimated cost, and applies a configurable safety cap (20 by default, configurable 1–255, not a guarantee of network support). Independent numbered plaintext splitting is separate from concatenated frame transport: numbering consumes capacity, may alter billing, and parts can arrive out of order. Encoded frames require exact reassembly. Android callbacks report submission and potentially delivery; delivery reports can be absent, delayed or charged. The app does not automatically retry uncertain sends or switch SIM. The desktop codec prepares the text but does not directly send SMS. Copy/paste or system compose remains an alternative. The send-original action is plaintext even if encryption is enabled elsewhere.

## 8. Reproducibility and limitations

Clone the released tag, use JDK 17+ and run `bash tests/run-core.sh`. `TariffIntegrationTest.java` replays each exact fixture, checks the observed/predicted sum, verifies boundary behavior and exercises the constrained rank capacities and transport. `OutputFamilyTest.java` validates the goal/family/crypto matrix, enumerated ranking and actual output metrics. No real SMS is sent during the suite. The 82 data rows are a reproducible record of the tested line, not a public carrier API or independent randomized validation. Useful future work would separate training and holdout billing cases, test other tariffs and routes, and distinguish transport corruption from billing discrepancies. Existing published measurements do not justify inventing a more precise national price.

## Conclusion

Information density, physical message segmentation and money are distinct dimensions. Hybrid uses combinatorial coding to satisfy an empirically inferred cost constraint while retaining a high-capacity reversible text representation. Its benefit depends on the network preserving the text and the tariff model remaining applicable. The result is a transparent, testable engineering approach to cost-aware text transport rather than a universal billing or delivery guarantee.

## References and implementation

1. 3GPP TS 23.038, *Alphabets and language-specific information*: https://www.3gpp.org/dynareport/23038.htm
2. 3GPP TS 23.040, *Technical realization of the Short Message Service (SMS)*: https://www.3gpp.org/dynareport/23040.htm
3. Android Developers, [SmsManager](https://developer.android.com/reference/android/telephony/SmsManager) and [SmsMessage](https://developer.android.com/reference/android/telephony/SmsMessage).
4. [SmsTariffEngine.java](../app/src/main/java/ir/parspack/sms/SmsTariffEngine.java), [HighDensityTransport.java](../app/src/main/java/ir/parspack/sms/HighDensityTransport.java), [Optimizer5.java](../app/src/main/java/ir/parspack/sms/Optimizer5.java), [SmsSendPlan.java](../app/src/main/java/ir/parspack/sms/SmsSendPlan.java).
5. [Controlled data](../tests/tariff-v3-controlled.tsv), [TariffIntegrationTest.java](../tests/TariffIntegrationTest.java), [OutputFamilyTest.java](../tests/OutputFamilyTest.java). The tariff rule is project research, not a 3GPP or Android standard.
