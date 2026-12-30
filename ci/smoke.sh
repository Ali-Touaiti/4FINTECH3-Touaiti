#!/bin/sh
set -eu
url=${1:?URL required}
for section in entreprises equipes projets projets-detailles; do
    curl -fsS --max-time 10 "$url/$section" | grep -q '<app-root'
done
for endpoint in entreprise equipe projet projet-detaille; do
    curl -fsS --max-time 10 "$url/api/$endpoint/all" | jq -e 'type == "array"' >/dev/null
    echo "GET /api/$endpoint/all OK"
done
