# E-Bank — demandes de crédit

Extension du projet E-Bank Spring Cloud et Angular. Le client dépose une demande depuis Angular ou Telegram. Le conseiller prend une décision motivée. Les notifications arrivent par Kafka.

## Architecture

```mermaid
flowchart LR
  U[Client / conseiller] --> A[Angular]
  A --> K[Keycloak OIDC]
  A --> G[Gateway JWT]
  G --> C[Credit Service]
  G --> N[Notification Service]
  G --> L[Customer / EBank / assistant existants]
  T[Telegram privé] --> B[Credit Bot]
  B -->|MCP authentifié| C
  C --> D[(Base crédit + outbox)]
  C -->|référence comme clé| Q[Kafka credit-events]
  Q --> N
  N --> S[(Base notifications)]
  E[Eureka / Config Server] -. découverte et configuration .-> G
```

Les services crédit et notifications possèdent chacun leur base H2 persistante. Les jetons JWT sont vérifiés côté serveur. La référence et l’identité du client proviennent du service et du jeton. Le code de liaison Telegram est aléatoire, valable cinq minutes et utilisable une seule fois. Le bot reçoit les messages privés de Telegram et transmet l’identifiant de leur auteur au serveur MCP. Le brouillon reste en mémoire et seul `/confirm` déclenche la création.

Les événements sont enregistrés dans l’outbox dans la transaction métier. Un traitement planifié les publie après validation de cette transaction. Un nouvel envoi peut survenir après une panne. La notification utilise donc l’identifiant d’événement comme clé primaire.

## Prérequis

Java 21, Maven 3.9, Node.js compatible Angular 20, npm et Docker avec Compose. Les comptes ci-dessous sont fictifs et destinés au poste de démonstration uniquement. Les ports sont réservés à la machine locale. Ne pas exposer cette configuration de développement sur Internet.

## Démarrage

Depuis la racine du projet, démarrer les dépendances.

```powershell
docker compose -p sd-projet-suite up -d
docker compose -p sd-projet-suite ps
mvn package
```

Attendre que Keycloak réponde sur <http://localhost:8080/realms/glsid> et Kafka soit healthy. Le realm est importé au premier démarrage. Pour les services Java, ouvrir un terminal par commande, depuis la racine du projet.

```powershell
java -jar discovery-service/target/discovery-service-1.0.0.jar
java -jar config-server/target/config-server-1.0.0.jar
java -jar credit-service/target/credit-service-1.0.0.jar
java -jar notification-service/target/notification-service-1.0.0.jar
java -jar credit-bot/target/credit-bot-1.0.0.jar
java -jar gateway/target/gateway-1.0.0.jar
```

Attendre l’enregistrement des services dans Eureka sur <http://localhost:8761>. Les modules historiques `customer-service`, `ebank-service` et `ebankbot` peuvent être lancés de la même manière. L’assistant historique demande une clé `OPENAI_API_KEY` pour les réponses du modèle.

```powershell
cd frontend
npm ci
npm start
```

Ouvrir <http://localhost:4200>. Les comptes `client1` et `client2` utilisent `client-demo`. Le compte `conseiller` utilise `advisor-demo`. Le rôle de chaque compte est défini dans `infra/glsid-realm.json`.

Pour activer Telegram, définir `TELEGRAM_ENABLED=true` et `TELEGRAM_BOT_TOKEN` dans l’environnement du processus credit-bot. Définir aussi un `BOT_SHARED_SECRET` identique pour le bot et le service crédit. La valeur par défaut sert uniquement à la démonstration locale. Ne jamais publier les jetons ni les secrets.

## Scénarios

1. Connecter `client1`, saisir montant et durée, confirmer et noter la référence.
2. Générer un code de liaison dans Angular, puis envoyer `/link CODE` au bot en conversation privée.
3. Envoyer `/credit 25000 36`, vérifier le récapitulatif et envoyer `/confirm`. La référence reçue doit apparaître dans Angular après actualisation. `/status` affiche les demandes liées.
4. Envoyer un autre `/credit`, puis `/cancel` et `/confirm`. Aucune demande supplémentaire ne doit apparaître.
5. Arrêter notification-service, connecter le conseiller, traiter la demande Telegram avec un motif et contrôler le tableau de bord. Le filtre utilise la période de dépôt, avec une borne de fin exclusive côté API.
6. Redémarrer notification-service. Actualiser l’espace client et vérifier la notification et le statut. Avec `client2`, la référence de `client1` doit répondre 404. Un client doit recevoir 403 sur les routes conseiller.
7. Rejouer l’événement de décision avec le script ci-dessous et vérifier qu’une seule notification subsiste.

Pour les contrôles HTTP automatisés sur des données fictives, activer le simulateur local avant de lancer credit-bot avec `CREDIT_SIMULATOR_ENABLED=true`. Il utilise le même gestionnaire de conversation que l’adaptateur Telegram. Il reste désactivé par défaut.

```powershell
python scripts/demo.py setup
# Arrêter notification-service, puis traiter la demande
python scripts/demo.py decide
# Redémarrer notification-service
python scripts/demo.py verify
python scripts/demo.py replay
# Attendre la consommation du message rejoué
python scripts/demo.py verify
```

Le fichier d’état local est écrit dans le dossier parent. Le script utilise les comptes fictifs du realm. La preuve visuelle peut être prise sur le formulaire client, le récapitulatif Telegram, le tableau conseiller et les notifications après reprise. Conserver les captures séparément, sans mot de passe ni jeton.

## Configuration et arrêt

Kafka est accessible sur `localhost:19092` depuis l’hôte. `KAFKA_BOOTSTRAP` permet de changer cette adresse. `KEYCLOAK_ISSUER`, `EUREKA_URL` et `CREDIT_MCP_URL` permettent d’adapter les services. Les données H2 sont sous `data/` dans le répertoire de lancement.

```powershell
docker compose -p sd-projet-suite down
```

Arrêter auparavant les processus Java et Angular lancés pour cette démonstration. Les tests unitaires se lancent avec `mvn test`. Le build Angular se lance avec `npm run build` dans `frontend`.
