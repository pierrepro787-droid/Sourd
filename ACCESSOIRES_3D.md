# Accessoires 3D — Blind Deaf Mute Challenge (v0.5)

Les accessoires sont maintenant **branchés en jeu** : chaque joueur ayant un rôle les porte, visibles par tous
(troisième personne, autres joueurs). Ils suivent la tête / le torse (rotation, accroupissement).

| Rôle | Accessoires |
|---|---|
| Commun | Canard en plastique qui flotte sur la tête |
| Aveugle | Bandeau noir + lunettes de soleil roses démesurées par-dessus, chien guide (avec ses propres lunettes) sur l'épaule droite, canne blanche à bandes rouges dans le dos |
| Sourd | Casque anti-bruit avec grosses croix rouges, mégaphone géant inutile dans le dos |
| Muet | Fermeture éclair sur la bouche + gros X rouge, bulle de dialogue barrée au-dessus de la tête |

## Fonctionnement
- `assets/blind_deaf_mute/accessories/accessories.json` : liste de pavés colorés (position, taille, rotation, couleur).
- Ce fichier est **généré** par `tools/gen_accessories.py` (`python3 tools/gen_accessories.py`), qui produit aussi `tools/preview.png`.
  Modifier les accessoires = éditer le script (ou le JSON directement), puis recharger en jeu avec **F3+T**.
- Rendu : `client/render/AccessoryFeatureRenderer` (texture blanche + couleur par pavé). Le rôle de chaque joueur est lu
  depuis son équipe scoreboard (`PlayerEntityRendererMixin`).
- Repère : pixels (16 = 1 bloc), y vers le bas, -z = devant. `head` = centre de la tête, `body` = haut du torse.

Les anciens meshes OBJ du v0.3 (cubes, non branchables) sont dans `docs/obj_prototypes_v0.3/`.

## Limites
- Les accessoires ne tiennent pas compte de l'armure : un casque porté les masque en partie.
- Non testé en jeu (voir README).
