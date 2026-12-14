# TodoApp - Application Android Native (XML, Kotlin & SQLite avec Room)

Une application Android native de gestion de tâches ("TodoApp") développée selon le modèle architectural MVVM avec découpage modulaire en XML, navigation Single Activity / Fragments, persistance locale dans une base **SQLite embarquée via Jetpack Room**, et gestion d'état réactive via `StateFlow` et `ViewBinding`.

---

## 1. Prise en main et Installation

### Prérequis
- **Android Studio** (Ladybug ou ultérieur)
- **JDK 17** ou supérieur
- **Android SDK API 36/37** (Compatible avec Android 14 / 15 / 16)

### Lancer le projet
1. Cloner le dépôt GitHub :
   ```bash
   git clone <URL_DU_REPO>
   cd TodoApp
   ```
2. Ouvrir le projet dans **Android Studio**.
3. Attendre la fin de la synchronisation Gradle.
4. Lancer l'application sur un émulateur Android ou un appareil réel via le bouton **Run** (`Shift + F10`).

---

## 2. Aperçu des Interfaces de l'Application

L'application est découpée en 3 vues principales conformes aux maquettes du tableau blanc :
1. **Écran Liste des Tâches (`TaskListFragment`)** :
   - En-tête avec titre "Todo list".
   - Sous-titre "task title" accompagné du bouton d'action **[Add]**.
   - Liste déroulante `RecyclerView` affichant pour chaque tâche : une case à cocher (statut), le titre, la date/heure d'échéance et l'icône de suppression (poubelle).
2. **Écran Détail de la Tâche (`TaskDetailFragment`)** :
   - Titre de la tâche, badge visuel de statut (*Terminé* en vert, *En cours* en jaune/orange, *À faire* en rouge), icône de suppression.
   - Date et heure d'échéance formatée.
   - Description complète de la tâche.
   - Bouton de changement rapide de statut et bouton d'édition.
3. **Écran Formulaire Ajout / Édition (`AddTaskFragment`)** :
   - Champs de saisie : `Title:`, `Descript:`, `End Date:` (avec sélecteur de date/heure interactif `DatePickerDialog` + `TimePickerDialog`), et `Status:` (sélecteur déroulant Spinner).
   - Bouton d'enregistrement **[Enregistrer]**.

---

## 3. Architecture Layouts (XML Code)

### Rôle de chaque fichier de layout

| Fichier XML | Rôle et Composants |
| :--- | :--- |
| **[`activity_main.xml`](app/src/main/res/layout/activity_main.xml)** | Hôte principal de l'application. Contient un `FragmentContainerView` couvrant tout l'écran dans un `ConstraintLayout` pour permettre la navigation entre fragments. |
| **[`fragment_task_list.xml`](app/src/main/res/layout/fragment_task_list.xml)** | Structure de l'écran principal de liste (`TaskListFragment`). Contient le titre principal "Todo list", la barre de sous-titre "task title" avec le bouton **[Add]**, et la `RecyclerView` (`@+id/rvTasks`). |
| **[`item_task.xml`](app/src/main/res/layout/item_task.xml)** | Template réutilisable pour chaque ligne de tâche dans la `RecyclerView`. Contient un `CheckBox` (`@+id/cbTaskStatus`), un `TextView` pour le titre, un `TextView` pour la date, et un `ImageButton` pour la poubelle. |
| **[`fragment_task_detail.xml`](app/src/main/res/layout/fragment_task_detail.xml)** | Écran d'affichage détaillé (`TaskDetailFragment`). Utilise un `ScrollView` contenant le titre, le badge de statut coloré (`@+id/tvDetailStatusBadge`), la date, le texte de description, et les boutons d'actions. |
| **[`fragment_add_task.xml`](app/src/main/res/layout/fragment_add_task.xml)** | Formulaire de création et modification de tâche (`AddTaskFragment`). Contient les zones d'éditions `EditText` pour le titre et la description, un `EditText` avec `ImageView` (calendrier) pour la date, et un `Spinner` pour le statut. |

### Pourquoi ce découpage ?
1. **Modularité et Réutilisabilité** : Isoler l'item (`item_task.xml`) permet à la `RecyclerView` de recycler efficacement les éléments d'affichage sans surcharger le layout principal.
2. **Respect des Principes Single-Activity** : `activity_main.xml` sert uniquement de conteneur, déléguant la gestion d'affichage aux fragments autonomes.
3. **Maintenabilité et Lisibilité** : Chaque écran possède son propre layout dédié, facilitant la maintenance, l'adaptation graphique et le débogage.

---

## 4. Persistance Locale SQLite avec Jetpack Room

Toutes les tâches sont persistées localement sur l'appareil dans une base de données **SQLite** (`todo_database.db`) via l'architecture Jetpack Room :

- **`TaskEntity`** ([`TaskEntity.kt`](app/src/main/java/com/example/todoapp/data/local/TaskEntity.kt)) : Entité représentant la table `tasks` dans la base SQLite.
- **`TaskStatusConverter`** ([`TaskStatusConverter.kt`](app/src/main/java/com/example/todoapp/data/local/TaskStatusConverter.kt)) : Convertisseur `@TypeConverter` pour la sérialisation des enums `TaskStatus`.
- **`TaskDao`** ([`TaskDao.kt`](app/src/main/java/com/example/todoapp/data/local/TaskDao.kt)) : Interface DAO définissant les requêtes SQL réactives (`SELECT`, `INSERT`, `UPDATE`, `DELETE`).
- **`AppDatabase`** ([`AppDatabase.kt`](app/src/main/java/com/example/todoapp/data/local/AppDatabase.kt)) : Base de données SQLite configurée avec un pré-remplissage automatique des données initiales.

---

## 5. Flux de Mise à Jour du Statut d'une Tâche (SQLite & Coroutines)

Le changement de statut d'une tâche s'effectue de manière réactive entre l'interface utilisateur et la base SQLite :

```
[ Écran / Fragment UI ]
       │  (Clic Checkbox / Bouton Statut)
       ▼
[ TaskViewModel ]  ──▶  viewModelScope.launch { ... }
       │
       ▼
[ TaskRepository ] ──▶  taskDao.updateTaskStatus(taskId, nextStatus)
       │
       ▼
[ SQLite Database (Room) ]
       │  (Notification réactive automatique via Flow)
       ▼
[ TaskDao.getAllTasks() ] (Flow<List<TaskEntity>>)
       │
       ▼
[ TaskViewModel.tasks ] (StateFlow<List<Task>>)
       │
       ▼
[ UI Update (RecyclerView) ] ──▶ (Item redessiné avec titre barré si terminé)
```

### Décomposition du Code Impliqué

#### 1. Définition DAO SQLite (`TaskDao.kt`)
```kotlin
@Query("UPDATE tasks SET status = :status WHERE id = :taskId")
suspend fun updateTaskStatus(taskId: String, status: TaskStatus)
```

#### 2. Dépôt de données (`TaskRepository.kt`)
```kotlin
suspend fun toggleTaskStatus(taskId: String) {
    val entity = taskDao.getTaskById(taskId) ?: return
    val nextStatus = if (entity.status == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
    taskDao.updateTaskStatus(taskId, nextStatus)
}
```

#### 3. ViewModel (`TaskViewModel.kt`)
```kotlin
fun toggleTaskStatus(taskId: String) {
    viewModelScope.launch {
        repository.toggleTaskStatus(taskId)
    }
}
```

#### 4. Observation Réactive dans l'UI (`TaskListFragment.kt`)
```kotlin
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.tasks.collect { tasks ->
            adapter.submitList(tasks) // Met à jour l'affichage SQLite instantanément
        }
    }
}
```
**Vidéo de Presentation*:*https://drive.google.com/file/d/1mMWdw3JF_GdjJwEsxuxQXd8qxJctGdxV/view?usp=drive_link
