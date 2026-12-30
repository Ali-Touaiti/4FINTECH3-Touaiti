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

## Livraison avec Jenkins

Le Jenkinsfile est prévu pour un agent Linux de confiance avec Maven, JDK, Docker Compose, jq et curl. Le job existant peut encore utiliser son script intégré. Pour utiliser le fichier, sélectionner Pipeline script from SCM sur la branche devops-work, chemin Jenkinsfile. Le serveur SonarQube doit s’appeler SonarQube. Les identifiants Jenkins attendus sont app-db-credentials et dockerhub-credentials. Les tests Maven ciblent le MySQL de l’agent. Le rapport JUnit est archivé.

La publication ajoute le SHA Git complet aux tags 1.0 et latest. Le paramètre DEPLOY_LOCAL est désactivé par défaut. Son activation suppose le même hôte Docker que le projet Compose backend et un fichier secret Jenkins backend-compose-env correspondant à la configuration locale existante. Ne jamais versionner ce fichier. Le pipeline vérifie l’identité et la santé de MySQL, actualise uniquement le service backend avec l’image du commit, puis vérifie Actuator et l’API. L’application utilise Hibernate update au démarrage. Examiner toute évolution de schéma avant de déployer. Un échec de santé interrompt le job sans restauration automatique.
