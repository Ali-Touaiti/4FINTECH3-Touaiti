#!/usr/bin/env bash
# Run after two scrapes. Requires curl and jq.
set -euo pipefail
cd "$(dirname "$0")"
base=http://localhost:9090
dashboard=grafana/dashboards/spring.json
if [[ ${1:-} == --grafana ]]; then
  grafana=${GRAFANA_URL:-http://localhost:3000}
  base="$grafana/api/datasources/proxy/uid/esprit-spring-prom"
fi
fetch() {
  curl -fsS --max-time 10 "$@"
}
if [[ ${1:-} == --grafana ]]; then
  fetch "$grafana/api/dashboards/uid/esprit-gestion-spring" | jq -e --slurpfile expected "$dashboard" \
    '[.dashboard.panels[].targets[0].expr] == [$expected[0].panels[].targets[0].expr]' >/dev/null
fi
query() {
  fetch -G "$base/api/v1/query" --data-urlencode "query=$1" |
    jq -er '.data.result[0].value[1] | tonumber | select(isfinite)'
}
counter='sum(http_server_requests_seconds_count{job="spring-boot",uri="/entreprise/all",status="200"}) or vector(0)'
before=$(query "$counter")
for i in {1..5}; do curl -fsS --max-time 10 localhost:8081/entreprise/all -o /dev/null; done
for i in {1..8}; do
  sleep 5
  after=$(query "$counter")
  if (( after >= before + 5 )); then break; fi
done
echo "GET /entreprise/all 200: $before -> $after"
(( after >= before + 5 ))
while IFS=$'\t' read -r id title expr; do
  value=$(query "$expr")
  printf '%s = %s\n' "$title" "$value"
  if [[ "$id" == 1 ]]; then test "$value" = 1; fi
done < <(jq -r '.panels[] | [.id,.title,.targets[0].expr] | @tsv' "$dashboard")
