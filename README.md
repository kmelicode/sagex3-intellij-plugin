# Sage X3 4GL pour IntelliJ IDEA

Ce plugin associe les fichiers `.src` au langage Sage X3 4GL et applique une coloration syntaxique inspirée de `NPP__SAGE_4GL.xml` : commentaires `#`, nombres, opérateurs, chaînes entre guillemets, mots-clés des quatre groupes et mots de blocs (`If`, `For`, `Endif`, etc.). La correspondance des mots-clés respecte la casse comme dans la définition Notepad++.

## Construire et lancer

Prérequis : JDK 21 et Gradle 8.13 ou supérieur.

```shell
gradle build
gradle runIde
```

La configuration utilise IntelliJ IDEA Community 2024.3 comme plateforme de compilation. Pour installer le plugin, construisez l’archive avec `gradle buildPlugin`, puis installez l’archive générée dans `build/distributions` depuis les paramètres des plugins d’IntelliJ IDEA.
