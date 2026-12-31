#!/bin/bash
# Bootstrap only. Later releases use ci/deploy.sh.
set -euo pipefail
cd "$(dirname "$0")/.."
profile=esprit-devops
k() { kubectl --context="$profile" -n esprit "$@"; }
minikube -p "$profile" status
k get namespace esprit >/dev/null 2>&1 || k create namespace esprit
for secret in mysql-root mysql-app; do
    if [ -z "$(k get secret "$secret" --ignore-not-found -o name)" ]; then
        # Never rotate a missing credential against a pre-existing database.
        test -z "$(k get pvc mysql-data --ignore-not-found -o name)" || exit 1
        openssl rand -hex 32 | tr -d '\n' | k create secret generic "$secret" --from-file=password=/dev/stdin
    fi
done
if [ -n "$(k get deployment backend frontend --ignore-not-found -o name)" ]; then
    echo "Applications already present. Use the release pipeline." >&2
    exit 1
fi
for image in mysql:8.0 alitouaiti/touaitiali-4fintech3-appgestiondesprojets-backend:local alitouaiti/touaitiali-4fintech3-appgestiondesprojets-frontend:local; do
    minikube -p "$profile" image load "$image" --daemon
done
k apply -f k8s/mysql.yaml
k rollout status deployment/mysql --timeout=240s
k apply -f k8s/apps.yaml
k rollout status deployment/backend --timeout=300s
k rollout status deployment/frontend --timeout=120s
sh ci/smoke.sh "http://$(minikube -p "$profile" ip):30080"
k apply -f k8s/jenkins.yaml
