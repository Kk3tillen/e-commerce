#!/usr/bin/env bash
# Uso: proxima-tag-release.sh <branch-de-origem-do-PR>
# Imprime a próxima tag rel-X.Y.Z com base nas tags rel-* do repositório atual.
set -euo pipefail

origem="${1:?informe a branch de origem}"

# maior tag rel-X.Y.Z; sort -V compara por número (1.10.0 > 1.9.0)
ultima=$(git tag -l 'rel-*' | grep -E '^rel-[0-9]+\.[0-9]+\.[0-9]+$' | sed 's/^rel-//' | sort -V | tail -n1 || true)

if [ -z "$ultima" ]; then
  echo "rel-1.0.0"
  exit 0
fi

IFS=. read -r x y z <<< "$ultima"

case "$origem" in
  release/*) echo "rel-${x}.$((y + 1)).0" ;;
  hotfix/*)  echo "rel-${x}.${y}.$((z + 1))" ;;
  *) echo "Origem '$origem' não é release/* nem hotfix/*" >&2; exit 1 ;;
esac
