#!/usr/bin/env bash
set -euo pipefail
if [[ $# != 3 ]]; then echo 'Usage: bash tools/run-corpus-research.sh train.txt test.txt output-directory' >&2; exit 2; fi
TRAIN=$(realpath "$1"); TEST=$(realpath "$2"); OUT=$(realpath -m "$3")
cd "$(dirname "$0")/.."
CLASSES=$(mktemp -d); trap 'rm -rf "$CLASSES"' EXIT
javac --release 17 -encoding UTF-8 -d "$CLASSES" app/src/main/java/ir/parspack/sms/{Codec,Compact,BitText,ArithmeticText}.java tests/{ReleaseTest,FinalBenchmark,ResearchBenchmark,V3Benchmark,CorpusResearch}.java
java -Xmx768m -cp "$CLASSES" ir.parspack.sms.CorpusResearch "$TRAIN" "$TEST" "$OUT" 16384
