# Anagnosis

Anagnosis est une application de bureau JavaFX pour gérer une liste de lecture personnelle.

## Fonctionnalités

- Ajouter, modifier et supprimer des livres
- Séparer le filtre de possession du filtre de lecture
- Statuts de lecture : À lire, En cours, Lu
- Possession : Possédé ou Non possédé
- Recherche par titre ou auteur
- Tri par titre, auteur, date d'ajout ou année
- Affichage des couvertures dans les cartes et dans les détails
- Copie automatique des images importées dans le dossier local `covers`
- Sauvegarde locale des livres dans `~/.anagnosis/books.json`

## Lancer le projet

```bash
mvn javafx:run
```

Le projet utilise Java 21 et JavaFX 21.

Dev by Hermocrate