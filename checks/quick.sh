#!/usr/bin/env bash
# Exercise the shared policy without Gradle, Minecraft or network access.
set -eu
cd "$(dirname "$0")/.."
scratch=$(mktemp -d)
trap 'rm -rf "$scratch"' EXIT
javac --release 17 -proc:none -d "$scratch" common/{DurabilityTax,Policy,PortableItems,Soulbound,ItemSplit}.java \
    legacy/{Legacy,LegacyEditor,LegacyCheck}.java checks/{SharedCheck,PolicyCheck}.java
cp legacy/defaults.properties "$scratch/balancedkeep-defaults.properties"
(cd "$scratch" && java -ea dev.balanced.PolicyCheck && java -ea dev.balanced.LegacyCheck)
