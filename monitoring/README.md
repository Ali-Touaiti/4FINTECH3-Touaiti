# Supervision de Gestion des projets

Depuis la racine du dépôt, avec le backend actif sur le port 8081, Docker Compose, Bash, curl et jq disponibles, lancer les commandes suivantes.

```sh
docker compose -f monitoring/compose.yaml config -q
docker compose -f monitoring/compose.yaml up -d
docker compose -f monitoring/compose.yaml exec -T prometheus promtool check config /etc/prometheus/prometheus.yml
bash monitoring/verify.sh
```

Attendre au moins deux collectes de 15 secondes avant le test. Celui-ci envoie cinq GET en lecture seule à l’API, vérifie l’augmentation du compteur de réponses 200 puis exécute les huit expressions du tableau. Une sortie non nulle indique un échec.

- [Cible Spring Boot](http://localhost:9090/targets) via le port publié de Spring et la passerelle Docker.
- [Tableau Spring Boot](http://localhost:3000/d/esprit-gestion-spring) dans le dossier ESPRIT après connexion. La source ESPRIT Spring Prometheus utilise http://prometheus:9090 sur le réseau Compose.
- Les panneaux HTTP excluent Actuator. La latence reste vide en l’absence de requêtes sur les deux dernières minutes. Les connexions actives correspondent au pool Hikari de l’application.

Le JSON versionné définit le tableau. Pour conserver une variante personnelle, l’enregistrer sous un autre nom dans Grafana. Les données persistent dans les volumes Compose.

Le tableau local cible Spring sous Compose. Voir [le guide Kubernetes](../k8s/README.md) pour la livraison via Jenkins.
