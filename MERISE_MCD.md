# Modélisation MERISE - Système de Gestion de Paie

## 1. Modèle Conceptuel de Données (MCD)

### 1.1 Entités

| Entité | Identifiant | Attributs |
|--------|-------------|-----------|
| **PERSONNEL** | matricule | nom, postnom, prenom, fonction, telephone, mail, salaire_mensuel, date_embauche, statut, date_creation |
| **BULLETIN** | id (auto) | matricule (FK), mois, annee, salaire_mensuel, primes, gratification, cnss, ipr, autres_retenues, date_calcul, date_creation |
| **PRIME** | id (auto) | matricule (FK), montant, type, motif, date_attribution, statut, date_creation |
| **CONGE** | id (auto) | matricule (FK), date_debut, date_fin, type, motif, statut, impact_salaire, date_creation |
| **RETENUE_SUPPLEMENTAIRE** | id (auto) | matricule (FK), montant, type, motif, mois, annee, date_creation |

### 1.2 Associations (cardinalités)

```
                    (1,1)
    PERSONNEL ──────────────────┬────────────────── (0,n) BULLETIN
                    reçoit     │     bulletin de
                              │
                    (1,1)      │      (0,n)
    PERSONNEL ─────────────────┼────────────────── PRIME
                    reçoit     │     prime
                              │
                    (1,1)      │      (0,n)
    PERSONNEL ─────────────────┼────────────────── CONGE
                    prend      │     congé
                              │
                    (1,1)      │      (0,n)
    PERSONNEL ─────────────────┴────────────────── RETENUE_SUPPLEMENTAIRE
                    subit            retenue supplémentaire
```

- **PERSONNEL – BULLETIN** : Un personnel reçoit 0 à n bulletins de paie ; un bulletin concerne 1 et 1 seul personnel.
- **PERSONNEL – PRIME** : Un personnel peut recevoir 0 à n primes ; une prime concerne 1 et 1 seul personnel.
- **PERSONNEL – CONGE** : Un personnel peut avoir 0 à n congés ; un congé concerne 1 et 1 seul personnel.
- **PERSONNEL – RETENUE_SUPPLEMENTAIRE** : Un personnel peut avoir 0 à n retenues supplémentaires ; une retenue concerne 1 et 1 seul personnel.

### 1.3 Règles de gestion

- **BULLETIN** : Un bulletin est unique pour un couple (matricule, mois, annee). CNSS = 8 % du salaire brut ; IPR selon barème progressif (calcul métier).
- **PRIME** : Une prime est affectée à un matricule ; statut = En attente | Approuvée | Versée.
- **CONGE** : date_fin ≥ date_debut ; statut = En attente | Approuvé | Rejeté.
- **PERSONNEL** : statut = Actif | Inactif (suppression logique).

---

## 2. Modèle Logique de Données (MLD)

Tables dérivées du MCD (clés étrangères et contraintes d’unicité) :

- **personnel** (matricule PK, nom, postnom, prenom, fonction, telephone, mail, salaire_mensuel, date_embauche, statut, date_creation)
- **salaire** (id PK, matricule FK→personnel, mois, annee, salaire_mensuel, primes, gratification, cnss, ipr, autres_retenues, date_calcul, date_creation) — UNIQUE(matricule, mois, annee)
- **prime** (id PK, matricule FK→personnel, montant, type, motif, date_attribution, statut, date_creation)
- **conge** (id PK, matricule FK→personnel, date_debut, date_fin, type, motif, statut, impact_salaire, date_creation)
- **retenues_supplementaires** (id PK, matricule FK→personnel, montant, type, motif, mois, annee, date_creation)

---

## 3. Dépendances et cohérence

- Les montants (salaire_mensuel, primes, gratification, cnss, ipr, autres_retenues, montant) sont stockés en DECIMAL(12,2) ≥ 0 où pertinent.
- Les dates sont en DATE ou TIMESTAMP selon le besoin.
- Toutes les tables liées au personnel référencent **personnel(matricule)** avec contrainte FOREIGN KEY et suppression/logique gérée par le statut du personnel.
