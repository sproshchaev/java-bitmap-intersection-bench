#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"

mvn -q package
java -cp target/benchmarks.jar dev.prosoft.bitmap.Report verify > target/verify.txt
diff -u expected.txt target/verify.txt
cat target/verify.txt
java -javaagent:target/benchmarks.jar -cp target/benchmarks.jar \
  dev.prosoft.bitmap.Report memory
