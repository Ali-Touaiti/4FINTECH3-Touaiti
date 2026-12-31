#!/bin/sh
set -eu
url=${1:?URL required}
fetch() {
    curl -fsS --connect-timeout 4 --max-time 10 \
        --retry 5 --retry-all-errors --retry-max-time 45 "$1"
}
for section in entreprises equipes projets projets-detailles; do
    fetch "$url/$section" | grep -q '<app-root'
done
for endpoint in entreprise equipe projet projet-detaille; do
    fetch "$url/api/$endpoint/all" | jq -e 'type == "array"' >/dev/null
    echo "GET /api/$endpoint/all OK"
done
