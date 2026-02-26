# Documentation Technique - Système de Gestion de Paie

## Table des Matières
1. [Présentation Générale du Projet](#1-présentation-générale-du-projet)
2. [Architecture du Projet](#2-architecture-du-projet)
3. [Base de Données](#3-base-de-données)
4. [Structure des Classes Java](#4-structure-des-classes-java)
5. [Interface Utilisateur (GUI)](#5-interface-utilisateur-gui)
6. [Fonctionnalités](#6-fonctionnalités)
7. [Calculs de Paie](#7-calculs-de-paie)
8. [Comment Exécuter le Projet](#8-comment-exécuter-le-projet)
9. [Dépendances](#9-dépendances)
10. [Prochaines Améliorations](#10-prochaines-améliorations)

---

## 1. Présentation Générale du Projet

### 1.1 Description
Le **Système de Gestion de Paie** (Paie Personnel) est une application de gestion des ressources humaines développée en Java avec une interface graphique Swing. Cette application permet de gérer efficacement les informations relatives aux employés, aux salaires, aux primes, aux congés et à la génération des bulletins de paie.

### 1.2 Objectifs
- Centraliser les informations du personnel
- Automatiser le calcul des salaires nets
- Gérer les primes et gratifications
- Suivre les congés des employés
- Générer des bulletins de paie détaillés

### 1.3 Technologies Utilisées
| Technologie | Description |
|-------------|-------------|
| **Java** | Langage de programmation principal |
| **Swing** | Bibliothèque pour l'interface graphique |
| **MySQL** | Système de gestion de base de données |
| **JDBC** | Connecteur MySQL pour Java |
| **JavaFX** | Bibliothèque graphique optionnelle (présente mais non utilisée) |

### 1.4 Auteur
- **Auteur** : Gaelm
- **Date de création** : 2024

---

## 2. Architecture du Projet

### 2.1 Structure des Répertoires

```
Paie_personnel/
├── src/
│   └── paie/
│       ├── MainSwing.java           # Point d'entrée principal
│       ├── Main.java                # Classe principale alternative
│       ├── BDConnexion.java         # Gestion de la base de données
│       ├── Personnel.java           # Classe entité Personnel
│       ├── Salaire.java             # Classe entité Salaire
│       ├── Prime.java               # Classe entité Prime
│       ├── Conge.java               # Classe entité Congé
│       ├── Retenues.java            # Classe entité Retenues
│       ├── PersonnelPaneSwing.java  # Interface Gestion Personnel
│       ├── SalairePaneSwing.java    # Interface Calcul Salaires
│       ├── PrimePaneSwing.java      # Interface Gestion Primes
│       ├── CongePaneSwing.java      # Interface Gestion Congés
│       ├── PersonnelPane.java       # Interface alternative Personnel
│       ├── SalairePane.java         # Interface alternative Salaires
│       ├── PrimePane.java           # Interface alternative Primes
│       ├── CongePane.java           # Interface alternative Congés
│       └── BulletinPane.java        # Interface Bulletins de Paie
├── lib/                            # Bibliothèques externes
├── bin/                            # Fichiers compilés
├── build/                          # Répertoire de build
├── nbproject/                      # Projet NetBeans
├── creation_bd.sql                # Script de création de la base de données
├── build.xml                       # Script de build Ant
├── run.bat                         # Script de lancement Windows
└── run_swing.bat                   # Script de lancement Swing
```

### 2.2 Modèle de Conception
Le projet utilise une architecture **MVC (Model-View-Controller)** simplifiée :

- **Model** : Classes entités (Personnel, Salaire, Prime, Conge, Retenues)
- **View** : Classes Swing (panels et interfaces)
- **Controller** : BDConnexion (gestion des données et logique de persistance)

### 2.3 Architecture des Packages
```
paie (package principal)
├── Entités (Model)
│   ├── Personnel
│   ├── Salaire
│   ├── Prime
│   ├── Conge
│   └── Retenues
├── Vue (Swing)
│   ├── PersonnelPaneSwing
│   ├── SalairePaneSwing
│   ├── PrimePaneSwing
│   ├── CongePaneSwing
│   └── BulletinPane
└── Contrôleur
    └── BDConnexion
```

---

## 3. Base de Données

### 3.1 Schéma de la Base de Données

La base de données s'appelle `paie` et contient les tables suivantes :

#### 3.1.1 Table `personnel`
Cette table stocke les informations des employés.

```
sql
CREATE TABLE personnel (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) UNIQUE NOT NULL,
    nom VARCHAR(50) NOT NULL,
    postnom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    fonction VARCHAR(100) NOT NULL,
    telephone VARCHAR(15),
    mail VARCHAR(100),
    salaire_mensuel DECIMAL(12,2) NOT NULL,
    date_embauche DATE NOT NULL,
    statut VARCHAR(20) DEFAULT 'Actif',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

**Champs说明 :**
| Champ | Type | Description |
|-------|------|-------------|
| `id` | INT | Identifiant unique auto-incrémenté |
| `matricule` | VARCHAR(20) | Numéro unique d'identification de l'employé |
| `nom` | VARCHAR(50) | Nom de famille |
| `postnom` | VARCHAR(50) | Postnom (nom de famille secondaire) |
| `prenom` | VARCHAR(50) | Prénom |
| `fonction` | VARCHAR(100) | Poste/Fonction occupée |
| `telephone` | VARCHAR(15) | Numéro de téléphone |
| `mail` | VARCHAR(100) | Adresse email |
| `salaire_mensuel` | DECIMAL(12,2) | Salaire mensuel de base |
| `date_embauche` | DATE | Date d'embauche |
| `statut` | VARCHAR(20) | Statut (Actif/Inactif) |

#### 3.1.2 Table `salaire`
Cette table stocke les informations de paie mensuelle.

```
sql
CREATE TABLE salaire (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    mois VARCHAR(20) NOT NULL,
    annee VARCHAR(4) NOT NULL,
    salaire_mensuel DECIMAL(12,2) NOT NULL,
    primes DECIMAL(12,2) DEFAULT 0,
    gratification DECIMAL(12,2) DEFAULT 0,
    cnss DECIMAL(12,2) DEFAULT 0,
    ipr DECIMAL(12,2) DEFAULT 0,
    autres_retenues DECIMAL(12,2) DEFAULT 0,
    date_calcul DATE NOT NULL,
    FOREIGN KEY (matricule) REFERENCES personnel(matricule),
    UNIQUE(matricule, mois, annee)
);
```

**Champs说明 :**
| Champ | Type | Description |
|-------|------|-------------|
| `matricule` | VARCHAR(20) | Référence vers l'employé |
| `mois` | VARCHAR(20) | Mois du salaire (Janvier, Février, etc.) |
| `annee` | VARCHAR(4) | Année du salaire |
| `salaire_mensuel` | DECIMAL(12,2) | Salaire de base mensuel |
| `primes` | DECIMAL(12,2) | Total des primes du mois |
| `gratification` | DECIMAL(12,2) | Gratifications diverses |
| `cnss` | DECIMAL(12,2) | Cotisation CNSS (8%) |
| `ipr` | DECIMAL(12,2) | Impôt sur le Revenu des Personnes |
| `autres_retenues` | DECIMAL(12,2) | Autres retenues |
| `date_calcul` | DATE | Date du calcul |

#### 3.1.3 Table `prime`
Cette table stocke les primes accordées aux employés.

```
sql
CREATE TABLE prime (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    montant DECIMAL(12,2) NOT NULL,
    type VARCHAR(100) NOT NULL,
    motif VARCHAR(255),
    date_attribution DATE NOT NULL,
    statut VARCHAR(20) DEFAULT 'En attente',
    FOREIGN KEY (matricule) REFERENCES personnel(matricule)
);
```

**Types de primes possibles :**
- Prime de production
- Prime de rendement
- Prime annuelle
- Prime de fin d'année
- Prime d'ancienneté

**Statuts possibles :**
- En attente
- Approuvée
- Versée
- Rejetée

#### 3.1.4 Table `conge`
Cette table stocke les informations sur les congés.

```
sql
CREATE TABLE conge (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    type VARCHAR(50) NOT NULL,
    motif VARCHAR(255),
    statut VARCHAR(20) DEFAULT 'En attente',
    impact_salaire DECIMAL(12,2) DEFAULT 0,
    FOREIGN KEY (matricule) REFERENCES personnel(matricule)
);
```

**Types de congés possibles :**
- Congé payé
- Congé maladie
- Congé sans solde
- Congé de paternité
- Congé de maternité

**Statuts possibles :**
- En attente
- Approuvé
- Rejeté
- Terminé

#### 3.1.5 Table `retenues_supplementaires`
Cette table stocke les retenues supplémentaires.

```
sql
CREATE TABLE retenues_supplementaires (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    montant DECIMAL(12,2) NOT NULL,
    type VARCHAR(100) NOT NULL,
    motif VARCHAR(255),
    mois VARCHAR(20) NOT NULL,
    annee VARCHAR(4) NOT NULL,
    FOREIGN KEY (matricule) REFERENCES personnel(matricule)
);
```

### 3.2 Configuration de la Connexion

La connexion à la base de données est configurée dans la classe `BDConnexion.java` :

```
java
private static final String URL = "jdbc:mysql://localhost:3306/paie";
private static final String USER = "root";
private static final String PASSWORD = "";
```

**Paramètres de connexion par défaut :**
- **Hôte** : localhost
- **Port** : 3306
- **Base de données** : paie
- **Utilisateur** : root
- **Mot de passe** : (vide)

---

## 4. Structure des Classes Java

### 4.1 Classes Entités (Model)

#### 4.1.1 Personnel.java
Représente un membre du personnel.

```
java
public class Personnel implements Serializable {
    private String matricule;
    private String nom;
    private String postnom;
    private String prenom;
    private String fonction;
    private String telephone;
    private String mail;
    private double salaireMensuel;
    private String dateEmbauche;
    private String statut;
}
```

**Méthodes principales :**
- `getNomComplet()` : Retourne le nom complet (nom + postnom + prénom)
- `toString()` : Représentation textuelle

#### 4.1.2 Salaire.java
Représente le salaire et les calculs de paie.

```
java
public class Salaire implements Serializable {
    private String matriculePersonnel;
    private String mois;
    private String annee;
    private double salaireMensuel;
    private double primes;
    private double gratification;
    private double cnss;
    private double ipr;
    private double autresRetenues;
    private LocalDate dateCalcul;
}
```

**Méthodes de calcul :**
- `getSalaireBrut()` : Salaire brut = salaireMensuel + primes + gratification
- `getTotalRetenues()` : Total des retenues = cnss + ipr + autresRetenues
- `getSalaireNet()` : Salaire net = Salaire brut - Total retenues
- `calculerRetenues()` : Calcule automatiquement les retenues CNSS et IPR

#### 4.1.3 Prime.java
Représente les primes accordées au personnel.

```
java
public class Prime implements Serializable {
    private String matriculePersonnel;
    private double montant;
    private String type;
    private String motif;
    private LocalDate dateAttribution;
    private String statut;
}
```

#### 4.1.4 Conge.java
Représente les congés du personnel.

```
java
public class Conge implements Serializable {
    private String matriculePersonnel;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String type;
    private String motif;
    private String statut;
    private double impactSalaire;
}
```

**Méthodes :**
- `getNombreJours()` : Calcule le nombre de jours de congé

#### 4.1.5 Retenues.java
Gère les retenues sur salaire.

```
java
public class Retenues implements Serializable {
    private String matriculePersonnel;
    private double cnss;
    private double ipr;
    private double autres;
    private String mois;
    private String annee;
}
```

**Méthodes :**
- `getTotalRetenues()` : Retourne le total des retenues

### 4.2 Classe de Connexion (BDConnexion.java)

C'est la classe principale qui gère toutes les interactions avec la base de données.

**Responsabilités :**
- Établir la connexion MySQL
- Exécuter les requêtes CRUD (Create, Read, Update, Delete)
- Gérer les transactions

**Méthodes principales :**

| Méthode | Description |
|---------|-------------|
| `connect()` | Établit la connexion à la base de données |
| `disconnect()` | Ferme la connexion |
| `isConnected()` | Vérifie l'état de la connexion |
| `ajouterPersonnel()` | Ajoute un nouvel employé |
| `getListePersonnel()` | Liste tous les employés actifs |
| `getPersonnel()` | Récupère un employé par matricule |
| `mettreAJourPersonnel()` | Met à jour les informations d'un employé |
| `supprimerPersonnel()` | Désactive un employé (soft delete) |
| `enregistrerSalaire()` | Enregistre un salaire mensuel |
| `getSalaire()` | Récupère un salaire spécifique |
| `ajouterPrime()` | Ajoute une prime à un employé |
| `getPrimesPersonnel()` | Liste les primes d'un employé |
| `ajouterConge()` | Ajoute un congé |
| `getCongesPersonnel()` | Liste les congés d'un employé |

---

## 5. Interface Utilisateur (GUI)

### 5.1 MainSwing.java - Fenêtre Principale

La classe `MainSwing` constitue le point d'entrée de l'interface graphique Swing.

**Caractéristiques :**
- Fenêtre principale avec onglets
- Barre de titre personnalisée
- Barre de statut
- Connexion automatique à la base de données

**Structure de l'interface :**

```
┌─────────────────────────────────────────────────────────────┐
│  SYSTÈME DE GESTION DE PAIE                    [Quitter]   │
├─────────────────────────────────────────────────────────────┤
│  [Gestion Personnel] [Calcul Salaires] [Gestion Primes]    │
│  [Gestion Congés] [Bulletins de Paie]                      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│                    Zone de contenu                          │
│                    (Onglet actif)                           │
│                                                             │
├─────────────────────────────────────────────────────────────┤
│  Statut: Application démarrée - Connexion BD: OK           │
└─────────────────────────────────────────────────────────────┘
```

### 5.2 PersonnelPaneSwing.java - Gestion du Personnel

Interface de gestion des employés avec :
- Formulaire de saisie (matricule, nom, postnom, prénom, fonction, téléphone, mail, salaire, date d'embauche)
- Tableau affichant la liste des employés
- Boutons d'action : Ajouter, Modifier, Supprimer, Effacer, Rafraîchir

### 5.3 SalairePaneSwing.java - Calcul des Salaires

Interface de calcul et d'enregistrement des salaires :
- Sélection du mois et de l'année
- Saisie du salaire de base, primes, gratifications
- Affichage des retenues (CNSS, IPR, autres)
- Calcul automatique du salaire net
- Tableau des salaires enregistrés

### 5.4 PrimePaneSwing.java - Gestion des Primes

Interface de gestion des primes :
- Ajout de nouvelles primes
- Types de primes (production, rendement, annuelle, etc.)
- Statut des primes (en attente, approuvée, versée)
- Motif de la prime

### 5.5 CongePaneSwing.java - Gestion des Congés

Interface de gestion des congés :
- Enregistrement des congés
- Types de congés (payé, maladie, sans solde, etc.)
- Dates de début et de fin
- Calcul automatique du nombre de jours

### 5.6 BulletinPane.java - Bulletins de Paie

Interface de génération des bulletins de paie (en cours de développement).

---

## 6. Fonctionnalités

### 6.1 Gestion du Personnel
- ➕ Ajout de nouveaux employés
- ✏️ Modification des informations
- ➖ Désactivation (soft delete) d'employés
- 🔍 Recherche et affichage
- 📋 Liste complète avec filtres

### 6.2 Calcul des Salaires
- 💰 Saisie du salaire mensuel
- 💵 Ajout de primes et gratifications
- 📊 Calcul automatique des retenues
- 💵 Calcul du salaire net
- 💾 Enregistrement historique

### 6.3 Gestion des Primes
- ➕ Attribution de primes
- 📋 Types de primes multiples
- ✅ Workflow d'approbation
- 📜 Historique des primes

### 6.4 Gestion des Congés
- 📅 Enregistrement des congés
- 📆 Calcul des jours de congés
- ⚠️ Impact sur le salaire
- 📋 Suivi historique

### 6.5 Bulletins de Paie (En développement)
- 📄 Génération des bulletins
- 📊 Détail des rémunération
- 💳 Détail des retenues

---

## 7. Calculs de Paie

### 7.1 Salaire Brut
```
Salaire Brut = Salaire Mensuel + Primes + Gratifications
```

### 7.2 Retenues

#### 7.2.1 CNSS (Caisse Nationale de Sécurité Sociale)
- **Taux** : 8% du salaire brut
- **Formule** : `CNSS = Salaire Brut × 0.08`

#### 7.2.2 IPR (Impôt sur le Revenu des Personnes)
Système d'imposition progressif :

| Tranche de salaire net | Taux |
|------------------------|------|
| ≤ 25 000 | 0% |
| 25 001 - 50 000 | 10% |
| 50 001 - 100 000 | 20% |
| > 100 000 | 30% |

**Exemple de calcul IPR :**
```
Si salaire net avant IPR = 80 000 :
- Tranche 1 (0-25 000) : 25 000 × 0% = 0
- Tranche 2 (25 001-50 000) : 25 000 × 10% = 2 500
- Tranche 3 (50 001-80 000) : 30 000 × 20% = 6 000
- Total IPR = 8 500
```

### 7.3 Salaire Net
```
Salaire Net = Salaire Brut - (CNSS + IPR + Autres Retenues)
```

---

## 8. Comment Exécuter le Projet

### 8.1 Prérequis

1. **Java Development Kit (JDK)** version 8 ou supérieure
2. **MySQL Server** version 5.7 ou supérieure
3. **NetBeans** (optionnel, pour le développement)

### 8.2 Configuration de la Base de Données

1. Ouvrez MySQL (via phpMyAdmin, MySQL Workbench ou ligne de commande)
2. Exécutez le script `creation_bd.sql` :

```
bash
mysql -u root -p < creation_bd.sql
```

Ou copiez le contenu du fichier `creation_bd.sql` et exécutez-le dans phpMyAdmin.

### 8.3 Lancement avec les Scripts Batch

#### Pour Windows :
Exécutez l'un des scripts suivants :

```
bash
# Lancement de la version principale
run.bat

# Lancement de la version Swing
run_swing.bat
```

### 8.4 Lancement Manuel

1. Compilez le projet :
```
bash
# Avec Ant
ant compile

# Ou manuellement
javac -d bin -cp "lib/*" src/paie/*.java
```

2. Exécutez l'application :
```
bash
java -cp "bin;lib/*" paie.MainSwing
```

### 8.5 Configuration dans NetBeans

1. Ouvrez le projet dans NetBeans
2. Configurez la connexion MySQL dans `BDConnexion.java` si nécessaire
3. Exécutez le projet (F6 ou Run)

---

## 9. Dépendances

### 9.1 Bibliothèques Requises

Le répertoire `lib/` contient les bibliothèques suivantes :

| Fichier | Description |
|---------|-------------|
| `mysql-connector-j-8.4.0.jar` | Connecteur MySQL pour Java |
| `javafx-swt.jar` | JavaFX SWA Integration |
| `javafx.base.jar` | JavaFX Base |
| `javafx.controls.jar` | JavaFX Controls |
| `javafx.fxml.jar` | JavaFX FXML |
| `javafx.graphics.jar` | JavaFX Graphics |
| `javafx.media.jar` | JavaFX Media |
| `javafx.swing.jar` | JavaFX Swing |
| `javafx.web.jar` | JavaFX WebView |

### 9.2 Ajout de Dépendances

Si vous utilisez Maven, ajoutez les dépendances suivantes :

```
xml
<dependencies>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.4.0</version>
    </dependency>
</dependencies>
```

---

## 10. Prochaines Améliorations

### 10.1 Fonctionnalités Prévues

1. **Génération de PDF**
   - Export des bulletins de paie en PDF
   - Modèles de documents personnalisables

2. **Module RH Complet**
   - Gestion des contrats
   - Évaluation des performances
   - Formation du personnel

3. **Rapports et Statistiques**
   - Graphiques de masse salariale
   - Rapports mensuels/annuels
   - Export Excel

4. **Authentification**
   - Système de connexion
   - Gestion des rôles (admin, RH, employé)

5. **Sauvegarde et Restauration**
   - Sauvegarde automatique
   - Export/Import de données

### 10.2 Améliorations Techniques

1. **Refactoring**
   - Utilisation de框架 (Spring, Hibernate)
   - Architecture microservices

2. **Performance**
   - Optimisation des requêtes SQL
   - Mise en cache

3. **Interface**
   - Modernisation de l'UI
   - Version mobile

---

## Annexe : Glossaire

| Terme | Description |
|-------|-------------|
| **CNSS** | Caisse Nationale de Sécurité Sociale - Organisme de sécurité sociale |
| **IPR** | Impôt sur le Revenu des Personnes - Impôt sur le revenu |
| **Matricule** | Numéro d'identification unique d'un employé |
| **Salaire Brut** | Salaire avant déductions |
| **Salaire Net** | Salaire après déductions |
| **Prime** | Rémunération supplémentaire |
| **Gratification** | Bonus ou récompense exceptionnelle |
| **Congé Payé** | Congé avec maintien du salaire |
| **Soft Delete** | Suppression logique (marquage comme inactif) |

---

## Contact et Support

Pour toute question ou suggestion concernant ce projet, veuillez contacter l'auteur.

---

*Document généré le 25 janvier 2025*
*Version du projet : 1.0*
