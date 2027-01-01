#!/bin/bash
# Plays a week in a company with four repositories. Changes nothing outside of build/.
set -euo pipefail
cd "$(dirname "$0")"
gradlew="$(cd ../.. && pwd)/gradlew"
rm -rf build && mkdir -p build && cp -R net pay maps shell build/
cp net-2.0/Net.kt build/net-2.0.kt && cp pay-1.1/Pay.kt build/pay-1.1.kt && cd build
say() { printf '\n== %s\n' "$1"; }
build() { local where=$1; shift; "$gradlew" -q -p "$where" "$@" --console=plain </dev/null; }

say "Monday: three teams publish 1.0, and the shell uses them"
for repo in net pay maps; do build $repo publish; done
build shell run

say "Tuesday: a change in pay, tried in the shell without publishing it"
sed -i.bak 's/"pay: "/"pay (changed five seconds ago): "/' pay/src/main/kotlin/com/example/city/pay/Pay.kt
build shell run -Plocal=pay

say "Wednesday: net 2.0 removes a function, and pay 1.1 needs the new one"
cp net-2.0.kt net/src/main/kotlin/com/example/city/net/Net.kt
build net publish -Prelease=2.0
cp pay-1.1.kt pay/src/main/kotlin/com/example/city/pay/Pay.kt
build pay publish -Prelease=1.1 -Pnet=2.0
build shell compileKotlin -Ppay=1.1 && echo "It compiles."
build shell dependencyInsight --dependency net --configuration runtimeClasspath -Ppay=1.1 | grep -- "->" || true
build shell run -Ppay=1.1 2>&1 | grep -E "^pay|NoSuchMethodError|at com.example" | head -4 || true
