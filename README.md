# SYSTÈME DE GESTION DE PAIE DU PERSONNEL

## Description
Application Java robuste et orientée objet pour la gestion complète de la paie du personnel avec interface graphique ergonomique.

## Fonctionnalités Principales

### 1. Gestion du Personnel
- Ajout et suppression de personnel
- Modification des informations (nom, fonction, salaire, etc.)
- Liste complète des employés actifs
- Inscription complète avec date d'embauche

### 2. Calcul des Salaires
- Calcul automatique du salaire brut
- Gestion des primes et gratifications
- Retenues automatiques (CNSS 8%, IPR progressif)
- Calcul du salaire net
- Historique des salaires par mois/année

### 3. Gestion des Primes
- Attribution de primes (production, rendement, annuelles, etc.)
- Suivi du statut des primes (En attente, Approuvée, Versée)
- Intégration dans le calcul de salaire

### 4. Gestion des Congés
- Demande de congés (payés, maladie, sans solde, etc.)
- Calcul automatique du nombre de jours
- Suivi du statut des demandes
- Impact sur le salaire

### 5. Bulletins de Paie
- Affichage formaté des bulletins
- Impression directe
- Export en PDF (à configurer)
- Historique complet

## Architecture

### Classes Métier
- **Personnel**: Représente un employé
- **Salaire**: Gestion des bulletins de paie et calculs
- **Prime**: Primes accordées aux employés
- **Conge**: Gestion des congés
- **Retenues**: Gestion des retenues supplémentaires

### Classes Interface
- **Main**: Point d'entrée JavaFX
- **PersonnelPane**: Interface gestion personnel
- **SalairePane**: Interface calcul salaires
- **PrimePane**: Interface gestion primes
- **CongePane**: Interface gestion congés
- **BulletinPane**: Interface bulletins de paie

### Base de Données
- **BDConnexion**: Classe de gestion de la connexion et CRUD
- Tables: personnel, salaire, prime, conge, retenues_supplementaires

## Installation et Configuration

### 1. Configuration de la Base de Données

Exécutez le script SQL fourni:
```sql
-- Importez creation_bd.sql dans MySQL/MariaDB
-- Ou exécutez manuellement les commandes
mysql -u root -p < creation_bd.sql
```

### 2. Dépendances

Assurez-vous d'avoir installé:
- Java 11 ou supérieur
- JavaFX SDK
- MySQL Driver (mysql-connector-java-8.0.x ou plus récent)

### 3. Configuration de NetBeans

1. Ouvrez le projet dans NetBeans
2. Allez à Properties > Libraries
3. Ajoutez les JARs:
   - mysql-connector-java-x.x.x.jar
   - javafx-fxml-x.x.x.jar
   - javafx-controls-x.x.x.jar
   - javafx-base-x.x.x.jar
   - javafx-graphics-x.x.x.jar

### 4. Configuration des Variables JavaFX

Dans les options de compilation/exécution, ajoutez:
```
--module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
```

## Utilisation

### Démarrage de l'Application

```bash
java -cp . paie.Main
```

### Workflow Typique

1. **Ajouter du Personnel**
   - Onglet "Gestion Personnel"
   - Remplissez les champs (matricule, nom, fonction, salaire)
   - Cliquez "Ajouter"

2. **Attribuer une Prime**
   - Onglet "Gestion Primes"
   - Sélectionnez le personnel
   - Entrez le montant et le motif
   - Cliquez "Ajouter Prime"

3. **Gérer les Congés**
   - Onglet "Gestion Congés"
   - Sélectionnez le personnel et type de congé
   - Définissez les dates
   - Cliquez "Demander Congé"

4. **Calculer le Salaire**
   - Onglet "Calcul Salaires"
   - Sélectionnez le personnel
   - Entrez le mois et l'année
   - Ajoutez primes/gratifications si nécessaire
   - Cliquez "Calculer" puis "Enregistrer"

5. **Afficher/Imprimer Bulletin**
   - Onglet "Bulletins de Paie"
   - Sélectionnez le personnel et la période
   - Cliquez "Afficher"
   - Cliquez "Imprimer" pour impression directe

## Règles de Calcul

### CNSS (Caisse Nationale de Sécurité Sociale)
- 8% du salaire brut

### IPR (Impôt sur le Revenu des Personnes)
- 0% si salaire net < 25,000 FC
- 10% sur tranche 25,000 - 50,000 FC
- 20% sur tranche 50,000 - 100,000 FC
- 30% au-delà de 100,000 FC

### Salaire Brut
= Salaire de base + Primes + Gratifications

### Salaire Net
= Salaire Brut - (CNSS + IPR + Autres retenues)

## Améliorations Futures

1. Export PDF pour bulletins de paie (iText ou Apache PDFBox)
2. Rapport d'analyse des salaires
3. Gestion des avances de salaire
4. Authentification utilisateurs
5. Audit trail complet
6. Backup automatique de la BD
7. Connecteur avec systèmes externes (RH, Comptabilité)
8. Mobile App pour consultation
9. Notifications automatiques
10. Graphiques et statistiques

## Sécurité

- Utilisation de PreparedStatement contre les injections SQL
- Gestion appropriée des ressources (try-with-resources)
- Validation des entrées utilisateur
- Gestion des exceptions

## Support

Pour plus d'informations ou rapports de bogues, veuillez contacter l'administrateur système.

---
**Développé par**: Gaelm
**Date**: Février 2026
**Version**: 1.0
