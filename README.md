# Gestion de Bibliothèque

Application Java de gestion d'une bibliothèque (livres, magazines, DVD) avec **interface graphique Swing**
et persistance **MySQL via JDBC**. Projet réalisé dans le cadre du TP Java avancé
(POO, interfaces, classes abstraites, DAO, exceptions, JDBC).

## Table des matières

1. [Fonctionnalités](#fonctionnalités)
2. [Architecture](#architecture)
3. [Technologies](#technologies)
4. [Installation](#installation)
5. [Utilisation](#utilisation)
6. [Tests unitaires](#tests-unitaires-junit-5)
7. [Structure du dépôt](#structure-du-dépôt)
8. [Auteur](#auteur)

---

## Fonctionnalités

- **Documents** : ajout, suppression, liste, recherche par titre / auteur (réalisateur, éditeur) / genre
- **Utilisateurs** : inscription avec validation (nom, prénom, e-mail valide et unique)
- **Emprunts** : emprunt avec durée selon le type de document, retour, calcul automatique des pénalités de retard
- **Règles métier** : un document déjà emprunté ne peut pas être ré-emprunté, limite de 3 emprunts simultanés par utilisateur

### Durées d'emprunt et pénalités

| Type | Durée d'emprunt | Pénalité de retard |
|---|---|---|
| Livre | 21 jours | 0,5 DH / jour |
| Magazine | 7 jours | 0,5 DH / jour |
| DVD | 5 jours | 0,5 DH / jour |

---

## Architecture

```
ui (Swing)  ──►  service (logique métier)  ──►  dao (JDBC)  ──►  MySQL
                          │
                       model (entités)
```

### Packages

| Package | Rôle |
|---|---|
| `model` | Entités : `DocumentBibliotheque` (abstraite), `Livre`, `Magazine`, `DVD`, `Utilisateur`, `Emprunt` + interfaces `Empruntable`, `Recherchable` |
| `dao` | Accès aux données : `GenericDAO<T, ID>`, `DocumentDAO`, `UtilisateurDAO`, `EmpruntDAO` |
| `service` | Logique métier et validations : `BibliothequeService` |
| `util` | `DatabaseManager` (connexion, pattern Singleton) |
| `exception` | `BibliothequeException` (exception métier personnalisée) |
| `ui` | Interface graphique Swing (3 onglets) |
| `test` | Scénario de validation en console (`Main`) |

### Diagramme de classes

```mermaid
classDiagram
    class Empruntable {
        <<interface>>
        +emprunter(Utilisateur, Date) boolean
        +retourner(Date) boolean
        +isDisponible() boolean
    }
    class Recherchable {
        <<interface>>
        +rechercherParTitre(String) List
        +rechercherParAuteur(String) List
        +rechercherParGenre(String) List
    }
    class DocumentBibliotheque {
        <<abstract>>
        #Long id
        #String titre
        #int anneePublication
        #boolean disponible
        +getType()* String
        +getDureeEmpruntMax()* int
    }
    class Livre {
        -String auteur
        -String isbn
        -int nombrePages
        -String genre
    }
    class Magazine {
        -int numeroEdition
        -String mois
        -String editeur
    }
    class DVD {
        -String realisateur
        -int duree
        -String genre
        -String classification
    }
    class Utilisateur {
        -Long id
        -String nom
        -String prenom
        -String email
    }
    class Emprunt {
        -Date dateEmprunt
        -Date dateRetourPrevue
        -Date dateRetourEffective
        +calculerJoursRetard() long
        +calculerPenalite() double
    }
    class GenericDAO~T, ID~ {
        <<interface>>
        +create(T)
        +findById(ID) T
        +findAll() List
        +update(T)
        +delete(ID)
    }
    class DocumentDAO
    class UtilisateurDAO
    class EmpruntDAO
    class BibliothequeService

    Empruntable <|.. DocumentBibliotheque
    DocumentBibliotheque <|-- Livre
    DocumentBibliotheque <|-- Magazine
    DocumentBibliotheque <|-- DVD
    GenericDAO <|.. DocumentDAO
    GenericDAO <|.. UtilisateurDAO
    GenericDAO <|.. EmpruntDAO
    Recherchable <|.. DocumentDAO
    Emprunt --> Utilisateur
    Emprunt --> DocumentBibliotheque
    BibliothequeService --> DocumentDAO
    BibliothequeService --> UtilisateurDAO
    BibliothequeService --> EmpruntDAO
```

### Modèle de données

Trois tables : `document` (table unique avec une colonne `type` : LIVRE / MAGAZINE / DVD),
`utilisateur` et `emprunt` (clés étrangères vers les deux autres).

---

## Technologies

Java 17+ · Swing · JDBC · MySQL 8 · IntelliJ IDEA

---

## Installation

### 1. Prérequis

- JDK 17 ou plus
- MySQL (Workbench, XAMPP ou WAMP)
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (fichier `.jar`, option *Platform Independent*)

### 2. Base de données

Dans MySQL Workbench, exécuter dans l'ordre :

1. `sql/bibliotheque.sql` (création de la base et des tables)
2. `sql/donnees_exemple.sql` (optionnel : données de démonstration)

### 3. Configuration de la connexion

Copier `db.properties.example` en `db.properties` (à la racine du projet) et renseigner ses identifiants :

```properties
db.url=jdbc:mysql://localhost:3306/bibliotheque?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=ton_mot_de_passe_ici
```

> `db.properties` est dans le `.gitignore` : le mot de passe n'est jamais publié.
> Les variables d'environnement `DB_URL`, `DB_USER` et `DB_PASSWORD` sont aussi acceptées.

### 4. Ouvrir dans IntelliJ IDEA

1. **File ▸ Open** et choisir le dossier du projet.
2. Clic droit sur `src` ▸ **Mark Directory as ▸ Sources Root**.
3. **File ▸ Project Structure ▸ Libraries ▸ + ▸ Java** et ajouter `mysql-connector-j-x.x.x.jar`.

---

## Utilisation

| Pour… | Lancer |
|---|---|
| Vérifier la connexion | `util/DatabaseManager.java` |
| Ouvrir l'application graphique | `ui/App.java` |
| Exécuter le scénario de tests en console | `test/Main.java` |

---

## Tests unitaires (JUnit 5)

32 tests dans `src/test/` ; **aucune base de données n'est nécessaire** pour les exécuter :

| Classe de test | Ce qui est vérifié |
|---|---|
| `DocumentTest` | héritage, polymorphisme, durées d'emprunt, emprunt / retour, `equals` |
| `EmpruntTest` | jours de retard, pénalités (0,5 DH/jour), retours anticipés |
| `ServiceValidationTest` | validations (nom, e-mail, titre, année) et `LimiteEmpruntDepasseeException` |

Pour les lancer : ajouter la bibliothèque JUnit 5 (`org.junit.jupiter:junit-jupiter`, via **Libraries ▸ + ▸ From Maven**
ou **Alt+Entrée** sur `@Test`), puis clic droit sur le dossier `src/test` ▸ **Run 'All Tests'**.

---

## Structure du dépôt

```
GestionBibliotheque/
├── sql/
│   ├── bibliotheque.sql
│   └── donnees_exemple.sql
├── src/
│   ├── dao/  exception/  model/  service/  test/  ui/  util/
├── db.properties.example
└── README.md
```

---

## Auteur

Projet réalisé par Yahya Tirsi.
