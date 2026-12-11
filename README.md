# BloodConnect

Application web qui met en relation les donneurs de sang et les centres de collecte : les centres publient leurs campagnes, les donneurs peuvent les consulter et réserver une place.

Projet réalisé en binôme dans le cadre de notre formation, pour apprendre le développement web avec Spring Boot.

## Pourquoi ce projet ?

Il n'est pas toujours facile de savoir où et quand donner son sang, et les centres ou associations n'ont pas toujours un moyen simple de communiquer sur leurs collectes et de suivre les inscriptions. Nous avons voulu regrouper tout cela au même endroit : campagnes, lieux, horaires et réservations.

## Fonctionnalités

**Visiteur**
- Consulter les campagnes et les centres
- Rechercher une campagne par ville

**Donneur**
- Créer un compte et se connecter
- Modifier son profil
- Réserver ou annuler une place pour une campagne
- Consulter l'historique de ses réservations

**Centre de collecte**
- Gérer le profil du centre
- Créer, modifier et supprimer des campagnes
- Voir la liste des donneurs inscrits
- Suivre les statistiques (nombre de réservations, taux de remplissage)

**Administrateur**
- Valider les centres inscrits
- Activer ou désactiver des comptes
- Modérer les campagnes
- Consulter les statistiques globales

### Règles de gestion

- Un donneur ne peut réserver qu'une seule fois par campagne.
- Il est impossible de réserver si la campagne est complète ou déjà passée.
- Un centre doit être validé par l'administrateur avant de pouvoir publier une campagne.

## Captures d'écran

### Page d'accueil
![Page d'accueil](docs/screenshots/accueil.png)

### Liste des campagnes
![Liste des campagnes](docs/screenshots/campagnes.png)

### Détail d'une campagne
![Détail d'une campagne](docs/screenshots/campagne-detail.png)

### Inscription et connexion
![Inscription](docs/screenshots/register.png)
![Connexion](docs/screenshots/login.png)

### Espace donneur
![Espace donneur](docs/screenshots/donor-dashboard.png)

### Espace centre de collecte
![Espace centre](docs/screenshots/center-dashboard.png)
![Création d'une campagne](docs/screenshots/center-campaign-form.png)

### Espace administrateur
![Espace administrateur](docs/screenshots/admin-dashboard.png)

## Technologies utilisées

- Java 17
- Spring Boot 3.3 (Spring Web, Spring Data JPA, Spring Security, Validation)
- Thymeleaf pour les pages HTML
- H2 (base de données locale par défaut), PostgreSQL possible
- Maven

## Organisation du code

Le projet suit une architecture en couches : contrôleur, service, repository, base de données.

```
src/main/java/com/bloodconnect
├── config/        configuration de la sécurité et données de démonstration
├── controller/    gestion des requêtes (public, donneur, centre, admin)
├── dto/           objets des formulaires avec validation
├── exception/     exceptions personnalisées
├── model/         entités JPA (User, BloodCenter, Campaign, Reservation)
├── repository/    accès à la base de données
└── service/       logique métier

src/main/resources
├── templates/     pages Thymeleaf
└── static/css/    feuille de style
```

## Lancer le projet

### Prérequis

- JDK 17 ou plus récent
- Git

Maven n'a pas besoin d'être installé, le projet contient le Maven Wrapper.

### Étapes

```bash
git clone https://github.com/nouhailaazendoure/bloodconnect.git
cd bloodconnect
```

Puis, selon le système :

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

L'application est accessible sur http://localhost:8080

Avec VS Code, il est aussi possible d'ouvrir le dossier et de lancer la classe `BloodConnectApplication` avec le bouton Run.

### Comptes de test

Ces comptes sont créés automatiquement au premier lancement.

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | admin@bloodconnect.ma | admin123 |
| Centre (validé) | center@bloodconnect.ma | center123 |
| Donneur | donor@bloodconnect.ma | donor123 |

Les données sont enregistrées dans le dossier `data/`. Pour repartir de zéro, il suffit d'arrêter l'application et de supprimer ce dossier.

### Utiliser PostgreSQL (facultatif)

1. Créer la base : `CREATE DATABASE bloodconnect;`
2. Définir les variables `DB_USER` et `DB_PASSWORD`
3. Lancer avec le profil `postgres` :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Scénario de test

1. Se connecter en tant que donneur, aller dans « Campagnes » et réserver une place.
2. Créer un nouveau compte centre : il est d'abord en attente de validation.
3. Se connecter en administrateur et valider ce centre.
4. Se reconnecter avec le compte centre, créer une campagne et consulter les inscrits.

## Limites et choix du projet

- L'application ne gère ni les résultats médicaux ni l'éligibilité des donneurs : cette vérification doit être faite par les professionnels de santé sur place.
- Le don de sang est volontaire et gratuit.
- Seules les données nécessaires sont demandées (le groupe sanguin est facultatif).
- Les mots de passe sont chiffrés avec BCrypt.

## Pistes d'amélioration

- Envoi d'emails de rappel avant une campagne
- Réservation par créneau horaire
- Graphiques pour les statistiques
- API REST avec un frontend React
- Authentification JWT
- Tests unitaires pour les services

## Auteure

- Nom Complet : Nouhaila Azendoure - Étudiante en développement logiciel et applicatif ENSA-Agadir
