# FreelancePilot

> Cockpit financier minimaliste pour freelances français.

FreelancePilot est une application mobile (Flutter) + API backend (Spring Boot) qui aide les freelances français à piloter leur trésorerie en répondant à trois questions simples :

- 💰 Combien je peux réellement me verser ?
- ⚠️ Combien dois-je mettre de côté pour mes charges ?
- 📅 Que va-t-il rentrer dans les prochaines semaines ?

## 📦 Structure du monorepo

```
FreelancePilot/
├── backend/   # API Spring Boot 3 (Java 21) — architecture hexagonale
├── mobile/    # Application Flutter (Riverpod, Dio, Secure Storage)
└── docs/      # Documentation produit et technique
```

## 🚀 Démarrage rapide

### Backend

Prérequis : Java 21, Maven 3.9+, PostgreSQL 15+.

```bash
cd backend
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

L'API est exposée sur `http://localhost:8080`.

Endpoints principaux :
- `POST /api/auth/register` — création de compte
- `POST /api/auth/login` — authentification JWT
- `POST /api/profile` — onboarding (statut, TJM, taux de charges)
- `GET  /api/missions` / `POST /api/missions` — gestion des missions
- `GET  /api/dashboard` — CA encaissé, prévisionnel, charges, net disponible
- `GET  /api/charges/simulation` — simulation URSSAF + impôt
- `GET  /api/alerts` — alertes intelligentes

### Mobile

Prérequis : Flutter 3.24+.

```bash
cd mobile
flutter pub get
flutter run
```

## 🏗 Architecture

### Backend — Hexagonal

```
backend/src/main/java/com/freelancepilot/
├── domain/              # Modèles métier purs + ports (interfaces)
│   ├── model/
│   ├── port/in/         # Use cases (driving ports)
│   └── port/out/        # Repositories (driven ports)
├── application/         # Services implémentant les use cases
└── infrastructure/      # Adaptateurs concrets
    ├── web/             # Controllers REST + DTOs
    ├── persistence/     # JPA entities + adaptateurs repos
    ├── security/        # JWT, filtres, password encoding
    └── config/          # Beans Spring, CORS, etc.
```

### Mobile — Feature-first + Riverpod

```
mobile/lib/
├── core/                # Client HTTP, storage, router, theme
├── features/
│   ├── auth/
│   ├── onboarding/
│   ├── missions/
│   ├── dashboard/
│   ├── charges/
│   └── alerts/
└── shared/              # Widgets et modèles communs
```

## 🎯 MVP

- [x] Onboarding (statut, TJM, taux de charges, date début)
- [x] CRUD missions (client, TJM, jours prévus/réalisés, date paiement, statut)
- [x] Dashboard (CA encaissé, prévisionnel, charges, net dispo)
- [x] Simulation charges micro-entrepreneur (URSSAF + impôt)
- [x] Alertes (seuil micro, missions impayées, rappel déclaration)

## 🚫 Hors scope V1

- Connexion bancaire
- CRM complet
- Export expert-comptable
- Facturation avancée
- Multi-entreprise

## 📄 Licence

Propriétaire — tous droits réservés.
