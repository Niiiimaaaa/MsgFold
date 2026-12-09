#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
PREFS=$(mktemp -d)
trap 'rm -rf "$OUT" "$PREFS"' EXIT
javac --release 17 -encoding UTF-8 -d "$OUT" app/src/main/java/ir/parspack/sms/{Codec,Compact,BitText,ArithmeticText,SparseKnModel,V4Models,SmsTariffEngine,HighDensityTransport,NextFrame,Optimizer5,LegacyCodec,LegacyCompact,LegacyBitText,LegacyArithmeticText,UiText}.java desktop/src/ir/parspack/sms/{DesktopApp,DesktopTest}.java desktop/tests/UiTest.java
xvfb-run -a java -Djava.util.prefs.userRoot="$PREFS" -cp "$OUT:app/src/main/resources:desktop/assets" ir.parspack.sms.UiTest
