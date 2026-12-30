#!/bin/sh
set -eu
: "${KUBECONFIG:?Jenkins file credential required}" "${REVISION:?}" "${IMAGE:?}" "${WEB_IMAGE:?}"
k() { kubectl --namespace=esprit --request-timeout=15s "$@"; }
image() { k get deployment "$1" -o jsonpath='{.spec.template.spec.containers[0].image}'; }
wait_image() {
    for i in $(seq 1 90); do
        status=$(k get deployment "$1" -o json)
        if printf '%s' "$status" | jq -e --arg expected "$2" '
          .spec.template.spec.containers[0].image == $expected and
          .metadata.generation == .status.observedGeneration and
          .status.updatedReplicas == .spec.replicas and
          .status.replicas == .spec.replicas and
          .status.availableReplicas == .spec.replicas' >/dev/null; then return 0; fi
        sleep 3
    done
    echo "Rollout timeout: $1" >&2
    return 1
}
old_backend=$(image backend)
old_frontend=$(image frontend)
rollback() {
    trap - EXIT
    set +e
    echo 'Release failed, restoring previous application images' >&2
    if [ "$(image frontend)" = "$WEB_IMAGE:$REVISION" ]; then
        k set image deployment/frontend "frontend=$old_frontend"
    fi
    if [ "$(image backend)" = "$IMAGE:$REVISION" ]; then
        k set image deployment/backend "backend=$old_backend"
    fi
    exit 1
}
trap rollback EXIT
k set image deployment/backend "backend=$IMAGE:$REVISION"
wait_image backend "$IMAGE:$REVISION"
k set image deployment/frontend "frontend=$WEB_IMAGE:$REVISION"
wait_image frontend "$WEB_IMAGE:$REVISION"
# The Linux Docker driver exposes the NodePort on the Minikube node IP.
node=$(kubectl config view --minify -o jsonpath='{.clusters[0].cluster.server}' | cut -d/ -f3 | cut -d: -f1)
sh ci/smoke.sh "http://$node:30080"
trap - EXIT
