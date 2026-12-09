#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac --release 17 -encoding UTF-8 -d "$OUT" app/src/main/java/ir/parspack/sms/{Codec,Compact,BitText,ArithmeticText,SparseKnModel,V4Models,SmsTariffEngine,HighDensityTransport,NextFrame,Optimizer5,LegacyCodec,LegacyCompact,LegacyBitText,LegacyArithmeticText,UiText,SmsSendPlan,SmsSendState}.java tests/{CoreTest,ReleaseTest,FinalBenchmark,ResearchBenchmark,ResearchTest,V3Benchmark,V3Test,V31Benchmark,V31Test,AuditRegressionTest,V4IntegrationTest,TariffIntegrationTest,V5Test,HistoricalTest,SmsSendPlanTest,SmsSendStateTest,OutputFamilyTest,IndependentAuditTest}.java desktop/src/ir/parspack/sms/{DesktopApp,DesktopTest}.java
java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.CoreTest
java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.ReleaseTest
java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.ResearchTest
java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.V3Test
java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.V31Test
java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.V31Benchmark

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.AuditRegressionTest
java -Xmx512m -Djava.awt.headless=true -cp "$OUT:app/src/main/resources" ir.parspack.sms.DesktopApp --self-test

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.V4IntegrationTest

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.TariffIntegrationTest

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.V5Test

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.HistoricalTest

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.SmsSendPlanTest

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.SmsSendStateTest

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.OutputFamilyTest

java -Xmx512m -cp "$OUT:app/src/main/resources" ir.parspack.sms.IndependentAuditTest
