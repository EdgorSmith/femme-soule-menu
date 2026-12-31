#!/bin/bash
# Rewrites the download table in both READMEs, only jars that are already in the release get a link.
# usage: update-readme.sh <mod version> <file with the names of the published jars>
set -e
url="https://github.com/EdgorSmith/femme-soule-menu/releases/download/v$1"
oldest=
: > table.txt
for mc in $(sed -n 's/\.java=.*//p' gradle/versions.properties | tac); do
  row="| **$mc** |"
  found=
  for loader in Fabric Forge NeoForge; do
    jar="femme-soule-menu-$1-${loader,,}-mc$mc.jar"
    if grep -qxF "$jar" "$2"; then
      row+=" [$loader $mc]($url/$jar) |"
      found=1
    else
      row+=" — |"
    fi
  done
  if [ -n "$found" ]; then
    echo "$row" >> table.txt
    oldest=$mc
  fi
done
for readme in README.md README.ru.md; do
  sed -i -E -e '/^\| \*\*[0-9]/d' -e '/^\|:---:\|:---:\|:---:\|:---:\|$/r table.txt' \
    -e "s/Minecraft [0-9.]+ - /Minecraft $oldest - /; s/Minecraft-[0-9.]+%20/Minecraft-$oldest%20/" \
    -e "s/Java 21 (for|для) [0-9.]+( - [0-9.]+)?/Java 21 \1 $oldest - 1.21.11/" $readme
done
rm table.txt
