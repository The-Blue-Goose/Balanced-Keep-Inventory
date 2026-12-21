#!/bin/bash
set -eu
cd "$(dirname "$0")"
if [ "$#" = 0 ]; then
    set -- fabric15 fabric19 fabric20 fabric21 forge19 forge20 forge21 neo20 neo21 legacy fabricUpdates fabric26
fi
for target in "$@"; do
    case "$target" in
        fabricUpdates) python3 build21.py ;;
        fabric26)
            if [ -n "${JAVA25_HOME:-}" ]; then
                PATH="$JAVA25_HOME/bin:$PATH" python3 build26.py
            else
                python3 build26.py
            fi ;;
        legacy) python3 legacy/build.py ;;
        forge21) (cd forge21 && ./gradlew --max-workers 3 -Dorg.gradle.jvmargs=-Xmx3G build) ;;
        fabric15|fabric19|fabric20|fabric21|forge19|forge20|neo20|neo21)
            ./gradlew -p "$target" --max-workers 3 -Dorg.gradle.jvmargs=-Xmx3G build ;;
        *) echo "Unknown build target $target" >&2; exit 1 ;;
    esac
done
