# SESALI - Connecteur EUDI Wallet & Verifier Kereval
## Démonstrateur d'acquisition d'identité patient via l'EUDI Wallet (European Digital Identity Wallet) avec le Verifier Kereval en protocole OpenID4VP / DCQL.

### Prérequis
- Java 21 & Maven

- Node.js (v18+) & npm

### Lancement rapide
1. Démarrer le Backend (Spring Boot)
Dans un premier terminal :
cd backend
mvn spring-boot:run

Le serveur démarre sur http://localhost:8080.

2. Démarrer le Frontend (React / Vite)
Dans un second terminal :
```
cd frontend
npm install
npm run dev
```

L'interface est accessible sur http://localhost:5173.

### Utilisation
Ouvrir http://localhost:5173 dans le navigateur.

Cliquer sur "Demander l'identité du patient (PID)".

Scanner le QR code généré avec l'application mobile de test EUDI Wallet.

Les données transmises par le patient (Nom, Prénom, Date de naissance) s'affichent automatiquement à l'écran dès validation.
