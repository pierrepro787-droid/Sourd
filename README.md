# Blind Deaf Mute Challenge — Fabric 1.21.4 (0.5)

## Ce que contient cette version
- Commandes opérateur pour assigner les rôles.
- Aveugle : calque noir sur l'écran de jeu ET sur les écrans d'interface (inventaire, pause, chat, menus).
- Sourd : blocage des sons Minecraft via mixin + le serveur n'envoie plus aucun paquet voice chat au joueur sourd (proximité, positionnel, groupes) + silence côté client en sécurité.
- Muet : annulation côté serveur des paquets microphone Simple Voice Chat. Ce blocage est côté serveur et ne dépend pas du bouton mute du joueur.
- Les rôles sont répliqués au client par les équipes du scoreboard.
- Cache de rôle serveur reconstruit à la reconnexion depuis l'équipe scoreboard.

## Dépendances
- Minecraft 1.21.4
- Fabric Loader 0.16.10+
- Fabric API 0.119.2+1.21.4
- Java 21
- Simple Voice Chat Fabric 2.5.26 ou plus (testé en dev avec 2.5.30) installé sur le serveur et chaque client.

Simple Voice Chat doit aussi être correctement configuré sur l'hébergeur (port UDP par défaut 24454).

## Commandes (OP)
```text
/handicap assign <joueur> blind
/handicap assign <joueur> deaf
/handicap assign <joueur> mute
/handicap assign <joueur> none
/handicap setup <joueur_aveugle> <joueur_sourd> <joueur_muet>
/handicap draw                                    (TIRAGE AVEC SUSPENSE parmi tous les joueurs connectés)
/handicap draw <joueur1> <joueur2> <joueur3>      (idem, entre 3 joueurs précis)
/handicap draw cancel
/handicap random <joueur1> <joueur2> <joueur3>    (tirage instantané, sans animation)
/handicap reset <joueur>
/handicap roles
```
Alias français : `aveugle`, `sourd`, `muet`, `aucun`.

## Installation
1. Installer Java 21.
2. Installer Fabric Loader 1.21.4.
3. Mettre Fabric API et Simple Voice Chat dans `mods/` du serveur et des trois clients.
4. Mettre le JAR de ce mod dans `mods/` du serveur et des trois clients.
5. Démarrer le serveur et les clients.
6. Attribuer les rôles avec les commandes ci-dessus.

## Compilation Windows
Si `gradle` n'est pas installé ou trop ancien : Loom 1.9.2 demande Gradle 8.10+ (`gradle wrapper --gradle-version 8.12` puis `gradlew build`).
Dans le dossier du projet :
```bat
gradle build
```
Le JAR est dans `build/libs/`. (Le projet fourni n'inclut pas le wrapper Gradle ; Gradle doit être installé sur le PC.)

## Limites / vérifications à faire avant tournage
Ce dossier est un projet source, pas un binaire testé. Je ne peux pas lancer Minecraft ni valider la compilation dans cet environnement. Vérifier la disponibilité exacte des artefacts Simple Voice Chat 2.5.26+1.21.4 et les signatures API lors du premier build.

Le calque noir couvre le rendu du jeu et les écrans d'interface Minecraft après attribution du rôle. L'écran titre avant connexion n'a pas de rôle actif.
Le rôle muet bloque l'audio entrant au serveur, mais ne coupe pas physiquement l'accès au microphone du système d'exploitation. Les autres joueurs ne reçoivent aucun son vocal de ce joueur via Simple Voice Chat.
Les joueurs doivent tous installer le mod : un client modifié ou sans mod peut contourner les restrictions d'affichage local (aveugle/sourd). Le serveur, lui, applique bien l'annulation des paquets vocaux du muet pour les connexions utilisant Simple Voice Chat.


## v0.3 — accessoires 3D
Voir `ACCESSOIRES_3D.md` pour les modèles OBJ et leur état d'intégration.


## v0.4 — voice chat
- build.gradle : coordonnée Modrinth corrigée (`fabric-1.21.4-2.5.30`) et API voicechat passée en `compileOnly` (version 2.5.0).
- Sourd : blocage côté serveur des paquets audio reçus (Entity / Locational / Static).
- SoundSystemMixin : bloque maintenant `play(SoundInstance)` en plus de `play(SoundInstance, int)`.
- Test conseillé : 3 joueurs en voice chat ; le muet ne doit être entendu de personne, le sourd ne doit entendre personne ni aucun bruit du jeu.


## v0.5 — accessoires 3D branchés + finitions
- Accessoires 3D visibles en jeu sur chaque rôle (voir `ACCESSOIRES_3D.md`, aperçu dans `tools/preview.png`).
- Aveugle : le noir passe maintenant par `ScreenEvents` (au-dessus des objets d'inventaire) ; `ScreenMixin` supprimé.
- Commandes : `/handicap random`, `/handicap roles` liste réellement les rôles, suggestions de rôles, message d'annonce à l'écran du joueur.
- Toujours non compilé ni testé en jeu ici : au premier `gradle build`, d'éventuelles signatures Yarn 1.21.4 à ajuster (renderer, mixins).

## v0.6 — tirage au sort de début de partie
`/handicap draw` lance l'animation : les noms défilent en gros titre pour tout le monde en ralentissant
(« Qui sera l'AVEUGLE ? »), puis révélation avec son, puis le SOURD, puis le MUET. Les rôles ne sont appliqués
(écran noir, silence, etc.) qu'à la fin du tirage, pour que tout le monde voie le suspense.
Avec plus de 3 joueurs connectés, 3 sont tirés au sort et les autres restent sans rôle.
Correction : import de `ServerPlayConnectionEvents` (package `networking.v1`).
