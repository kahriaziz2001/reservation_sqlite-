# Système de Réservation de Billets — SQLite Edition

## Ce qui a changé
- Les événements et réservations sont maintenant **sauvegardés dans SQLite** (`reservation.db`)
- Les données persistent entre chaque exécution de l'application
- La structure du code reste exactement la même (mêmes classes, même UI JavaFX)

## Fichiers modifiés / ajoutés
| Fichier | Changement |
|---|---|
| `src/database/DatabaseHelper.java` | **NOUVEAU** — gère la connexion SQLite et crée les tables |
| `src/service/EventService.java` | Réécrit pour lire/écrire dans SQLite |
| `src/service/ReservationService.java` | Réécrit pour lire/écrire dans SQLite |
| Tous les autres fichiers | **Inchangés** |

## Structure de la base de données (3 tables)
```
events        → id, name, location, category, date
tickets       → id, event_id, type, quantity, price
reservations  → id, event_id, ticket_type, quantity, total_price, client_name, reservation_date
```

## Setup dans IntelliJ IDEA

### Étape 1 — Télécharger le driver SQLite JDBC
1. Va sur : https://github.com/xerial/sqlite-jdbc/releases
2. Télécharge `sqlite-jdbc-3.45.x.x.jar`
3. Place-le dans le dossier `lib/` du projet

### Étape 2 — Ajouter le JAR dans IntelliJ
1. `File` → `Project Structure` → `Modules`
2. Onglet `Dependencies` → clic `+` → `JARs or directories`
3. Sélectionne `lib/sqlite-jdbc.jar`
4. Clic `OK`

### Étape 3 — Lancer
- Lance `MainApp.java` (interface JavaFX)
- Le fichier `reservation.db` sera créé automatiquement dans le dossier du projet
- Les 2 événements exemple sont insérés une seule fois au premier lancement

## Ce que SQLite apporte concrètement
- ✅ Les événements ajoutés par le gestionnaire sont sauvegardés
- ✅ Les réservations restent après fermeture de l'app
- ✅ Le stock de billets décrémente réellement et persiste
- ✅ Pas de serveur, pas de configuration — juste un fichier `.db`
