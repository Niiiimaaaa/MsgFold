#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac --release 17 -encoding UTF-8 -d "$OUT" app/src/main/java/ir/parspack/sms/{Codec,Compact,BitText,ArithmeticText}.java tests/{CoreTest,ReleaseTest}.java
java -Xmx512m -cp "$OUT" ir.parspack.sms.CoreTest
java -Xmx512m -cp "$OUT" ir.parspack.sms.ReleaseTest
