# Livraison Spring et Angular sur Minikube

Le job AppGestionDesProjets-CD utilise Pipeline script from SCM, la branche devops-work et le Jenkinsfile racine. Le job historique reste indépendant. Après son premier lancement, le nouveau job consulte Git toutes les cinq minutes. Le réserver à une branche de confiance. Jenkins exécute les tests Maven et Angular, attend le Quality Gate SonarQube, puis publie les deux images avec le SHA Git. Les tags latest et le tag 1.0 du backend restent disponibles. Un échec de publication empêche le déploiement.

## Premier démarrage sur un poste Linux

Prérequis locaux et Jenkins : Docker, Git, JDK 21, Maven, Node.js compatible Angular 22, npm, jq, curl et kubectl compatible avec le serveur. Minikube et OpenSSL sont nécessaires sur le poste. Le premier déploiement utilise des images locales. Les commandes supposent un JAR déjà construit dans backend/target et le répertoire racine du projet.

```sh
minikube start -p esprit-devops --driver=docker --cpus=2 --memory=3072 --keep-context
docker pull mysql:8.0
docker build -t alitouaiti/touaitiali-4fintech3-appgestiondesprojets-backend:local backend
(cd frontend && npm ci && npm test -- --watch=false && npm run build)
docker build -t alitouaiti/touaitiali-4fintech3-appgestiondesprojets-frontend:local frontend
bash k8s/bootstrap.sh
```

Le script initialise le namespace esprit, deux secrets MySQL distincts et un PVC de 2 Gio. La base projets est indépendante de la base Compose. Les changements de schéma produits par Hibernate ne sont pas annulés lors d’un retour de version. Ne pas supprimer le profil ou le PVC pour mettre à jour les applications.

## Jenkins

Conserver les identifiants app-db-credentials et dockerhub-credentials et la configuration SonarQube déjà en place. Le compte Docker Hub doit pouvoir publier les deux dépôts alitouaiti/touaitiali-4fintech3-appgestiondesprojets-backend et alitouaiti/touaitiali-4fintech3-appgestiondesprojets-frontend, lisibles par le cluster. Jenkins attend un fichier secret esprit-kubeconfig avec une configuration dédiée au compte de service jenkins-release et le certificat public du cluster intégré. Ne jamais y placer la configuration administrateur. Renouveler les jetons temporaires avant expiration. Le rôle permet uniquement get et patch sur les deux Deployments applicatifs. Les changements de modèle de Pod sont puissants, réserver ce job aux contributeurs de confiance.

Le déploiement attend la disponibilité de Spring puis d’Angular et teste les quatre pages et API via le NodePort. Un échec déclenche une tentative de restauration des deux images précédentes. Le script n’administre ni MySQL ni les volumes. L’URL de l’API Kubernetes dans le fichier Jenkins doit utiliser l’IP du nœud Docker Minikube, accessible depuis l’agent.

```sh
kubectl --context esprit-devops -n esprit get deployments,pods,svc,pvc
sh ci/smoke.sh "http://$(minikube -p esprit-devops ip):30080"
```

## Variante locale avec Compose

Lancer les services backend existants puis, après la compilation Angular, exécuter `docker compose -f frontend/compose.yaml up -d --build`. L’application est sur http://localhost:4200. Les requêtes /api passent par Nginx et le réseau backend_default. En développement, npm start utilise le proxy Angular vers le port 8081. Le port 8080 reste réservé à Jenkins.
