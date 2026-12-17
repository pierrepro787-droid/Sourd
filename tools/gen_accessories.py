#!/usr/bin/env python3
"""
Génère :
  - src/main/resources/assets/blind_deaf_mute/accessories/accessories.json  (lu par le mod en jeu)
  - tools/preview.png                                                         (aperçu des accessoires)

Repère (identique à celui des modèles Minecraft, unités = pixels, 16 px = 1 bloc) :
  x : gauche/droite, y : VERS LE BAS, z : -z = devant le joueur, +z = dos.
  frame "head" : origine = centre de la tête (la tête fait 8x8x8, donc de -4 à +4)
  frame "body" : origine = milieu du haut du torse (torse : y 0..12, x -4..4, z -2..2)
Rotations en degrés, appliquées dans l'ordre X puis Y puis Z.
anim : "bob" (flotte), "wag" (remue).
"""
import json, math, os, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_JSON = os.path.join(ROOT, "src/main/resources/assets/blind_deaf_mute/accessories/accessories.json")
OUT_PNG = os.path.join(ROOT, "tools/preview.png")


def box(frame, pos, size, color, rot=(0, 0, 0), anim=None):
    b = {"frame": frame, "pos": [round(v, 3) for v in pos], "size": [round(v, 3) for v in size],
         "rot": [round(v, 2) for v in rot], "color": color}
    if anim:
        b["anim"] = anim
    return b


# ------------------------------------------------------------------ COMMUN : canard
def duck():
    Y, W, O, K = "#FFD91A", "#FFE866", "#FF8A00", "#111111"
    h = "head"
    return [
        box(h, (0, -5.3, 0.4), (3.2, 2.0, 3.6), Y, anim="bob"),
        box(h, (0, -7.1, -0.9), (2.2, 2.0, 2.2), Y, anim="bob"),
        box(h, (0, -6.8, -2.5), (1.6, 0.7, 1.3), O, anim="bob"),
        box(h, (0.8, -7.5, -1.9), (0.45, 0.45, 0.3), K, anim="bob"),
        box(h, (-0.8, -7.5, -1.9), (0.45, 0.45, 0.3), K, anim="bob"),
        box(h, (0, -6.1, 2.4), (1.2, 1.1, 1.3), Y, rot=(-25, 0, 0), anim="bob"),
        box(h, (1.8, -5.3, 0.5), (0.45, 1.3, 2.4), W, anim="bob"),
        box(h, (-1.8, -5.3, 0.5), (0.45, 1.3, 2.4), W, anim="bob"),
    ]


# ------------------------------------------------------------------ AVEUGLE
def blind():
    h, b = "head", "body"
    out = []
    # bandeau noir tout autour de la tête (yeux = y 0..2) + nœud derrière
    out.append(box(h, (0, 1.0, 0), (8.9, 2.4, 8.9), "#0B0B0D"))
    out.append(box(h, (1.4, 1.0, 4.7), (1.6, 1.6, 1.0), "#0B0B0D", rot=(0, 0, 20)))
    out.append(box(h, (-1.6, 2.4, 4.9), (0.8, 2.2, 0.6), "#0B0B0D", rot=(0, 0, 12)))
    out.append(box(h, (2.0, 2.6, 4.9), (0.8, 2.0, 0.6), "#0B0B0D", rot=(0, 0, -15)))
    # lunettes de soleil démesurées PAR-DESSUS le bandeau (absurde)
    FR, LE = "#FF2D95", "#101018"
    for s in (-1, 1):
        out.append(box(h, (s * 2.4, 1.0, -4.9), (4.6, 3.4, 0.7), FR))
        out.append(box(h, (s * 2.4, 1.0, -5.3), (3.7, 2.5, 0.5), LE))
        out.append(box(h, (s * 2.9, 0.4, -5.65), (1.0, 0.5, 0.2), "#FFFFFF"))  # reflet
        out.append(box(h, (s * 4.9, 1.0, -2.6), (0.6, 0.7, 4.6), FR))          # branche
    out.append(box(h, (0, 0.4, -4.9), (1.4, 0.8, 0.7), FR))                      # pont
    # chien guide sur l'épaule droite (x négatif)
    xs = -6.0
    T, D, R = "#C8913B", "#6B4423", "#E8452C"
    out += [
        box(b, (xs, -2.3, 0), (2.4, 2.2, 4.6), T),
        box(b, (xs, -2.3, -0.4), (2.6, 2.4, 0.9), R),                      # harnais
        box(b, (xs, -3.6, -0.4), (0.5, 0.7, 2.0), R),                      # poignée
        box(b, (xs - 0.8, -0.6, -1.6), (0.8, 1.2, 0.8), D),
        box(b, (xs + 0.8, -0.6, -1.6), (0.8, 1.2, 0.8), D),
        box(b, (xs - 0.8, -0.6, 1.6), (0.8, 1.2, 0.8), D),
        box(b, (xs + 0.8, -0.6, 1.6), (0.8, 1.2, 0.8), D),
        box(b, (xs, -4.1, -3.0), (2.2, 2.0, 2.0), T),
        box(b, (xs, -3.7, -4.4), (1.2, 0.9, 1.0), D),
        box(b, (xs, -4.0, -4.95), (0.6, 0.45, 0.3), "#050505"),
        box(b, (xs - 1.3, -4.4, -2.8), (0.4, 1.5, 0.9), D),
        box(b, (xs + 1.3, -4.4, -2.8), (0.4, 1.5, 0.9), D),
        box(b, (xs, -4.5, -3.95), (2.4, 0.5, 0.35), "#050505"),            # mini lunettes du chien
        box(b, (xs, -3.5, 3.0), (0.5, 0.5, 2.0), T, rot=(35, 0, 0), anim="wag"),
    ]
    # canne blanche à bandes rouges accrochée dans le dos, en diagonale
    a = math.radians(14)
    seg, n = 3.4, 8
    for i in range(n):
        c = (i + 0.5) * seg
        pos = (-2.2 + math.sin(a) * c, 0.5 + math.cos(a) * c, 2.9)
        out.append(box(b, pos, (0.8, seg, 0.8), "#F4F4F4" if i % 2 == 0 else "#D42A2A", rot=(0, 0, -14)))
    out.append(box(b, (-2.2 - 0.4, -0.8, 2.9), (2.0, 0.9, 0.9), "#111111"))  # poignée
    out.append(box(b, (-2.2 + math.sin(a) * (n * seg + 0.5), 0.5 + math.cos(a) * (n * seg + 0.5), 2.9),
                   (0.9, 1.0, 0.9), "#111111", rot=(0, 0, -14)))
    return out


# ------------------------------------------------------------------ SOURD
def deaf():
    h, b = "head", "body"
    out = []
    G, RD = "#2B2B33", "#E02020"
    # casque anti-bruit : arceau + écouteurs avec grosses croix rouges
    out.append(box(h, (0, -4.6, 0), (10.2, 0.8, 1.4), G))
    for s in (-1, 1):
        out.append(box(h, (s * 4.75, -2.2, 0), (0.8, 5.0, 1.4), G))
        out.append(box(h, (s * 5.0, 0.6, 0.2), (1.8, 4.4, 4.4), G))
        out.append(box(h, (s * 5.1, 0.6, 0.2), (1.9, 3.4, 3.4), "#4A4A55"))
        out.append(box(h, (s * 6.1, 0.6, 0.2), (0.6, 4.4, 0.9), RD, rot=(45, 0, 0)))
        out.append(box(h, (s * 6.1, 0.6, 0.2), (0.6, 4.4, 0.9), RD, rot=(-45, 0, 0)))
    # mégaphone géant (totalement inutile) dans le dos, pointé vers l'arrière et vers le haut
    # construit le long de l'axe z puis incliné autour de (0, 5, 2.4)
    tilt = math.radians(20)
    def mp(zl, size, color):
        # point local (0,0,zl) tourné autour de X de +tilt : y' = -sin*z, z' = cos*z
        y = 5.0 - math.sin(tilt) * zl
        z = 2.4 + math.cos(tilt) * zl
        return box(b, (0, y, z), size, color, rot=(20, 0, 0))
    out.append(mp(1.0, (1.8, 1.8, 2.2), "#444450"))
    out.append(mp(-0.4, (0.8, 2.6, 1.2), "#111111"))   # poignée
    rings = [(2.6, 2.6, "#E02020"), (4.0, 3.8, "#F4F4F4"), (5.4, 5.0, "#E02020"),
             (6.8, 6.2, "#F4F4F4"), (8.2, 7.4, "#E02020")]
    for zl, w, c in rings:
        out.append(mp(zl, (w, w, 1.5), c))
    return out


# ------------------------------------------------------------------ MUET
def mute():
    h = "head"
    out = []
    RD = "#E02020"
    # fermeture éclair sur la bouche (bouche ~ y=2.5)
    out.append(box(h, (0, 2.5, -4.35), (6.4, 0.9, 0.6), "#B8BCC4"))
    for i in range(9):
        x = -3.0 + i * 0.75
        out.append(box(h, (x, 2.5 + (0.38 if i % 2 else -0.38), -4.7), (0.55, 0.5, 0.4), "#3A3D45"))
    out.append(box(h, (3.5, 3.3, -4.6), (0.9, 1.9, 0.5), "#E0B020"))
    out.append(box(h, (3.5, 4.5, -4.6), (1.3, 0.5, 0.5), "#E0B020"))
    # gros X rouge par-dessus
    out.append(box(h, (0, 2.5, -5.2), (1.0, 5.6, 0.7), RD, rot=(0, 0, 45)))
    out.append(box(h, (0, 2.5, -5.2), (1.0, 5.6, 0.7), RD, rot=(0, 0, -45)))
    # "bulle de dialogue" barrée qui flotte au-dessus de la tête
    out.append(box(h, (0, -11.0, 0), (7.0, 4.2, 1.0), "#FFFFFF"))
    out.append(box(h, (-1.5, -7.9, 0), (1.4, 1.6, 1.0), "#FFFFFF", rot=(0, 0, 25)))
    out.append(box(h, (0, -11.0, -0.8), (0.9, 6.0, 0.7), RD, rot=(0, 0, 55)))
    return out


def build():
    return {"_doc": "Généré par tools/gen_accessories.py. Unités en pixels (16 = 1 bloc), y vers le bas, -z = devant.",
            "common": duck(), "roles": {"blind": blind(), "deaf": deaf(), "mute": mute()}}


# ------------------------------------------------------------------ aperçu
def preview(data):
    import numpy as np
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from mpl_toolkits.mplot3d.art3d import Poly3DCollection

    def R(rx, ry, rz):
        rx, ry, rz = map(math.radians, (rx, ry, rz))
        cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
        Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
        Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
        Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
        return Rz @ Ry @ Rx

    def cube(center, size, rot=(0, 0, 0), frame_off=(0, 0, 0)):
        hs = np.array(size) / 2
        v = np.array([[sx, sy, sz] for sx in (-1, 1) for sy in (-1, 1) for sz in (-1, 1)]) * hs
        v = (R(*rot) @ v.T).T + np.array(center) + np.array(frame_off)
        idx = [(0, 1, 3, 2), (4, 5, 7, 6), (0, 1, 5, 4), (2, 3, 7, 6), (0, 2, 6, 4), (1, 3, 7, 5)]
        return [[v[i] for i in f] for f in idx]

    def to_plot(p):  # model (x, y-down, z) -> plot (X, Y=depth, Z=up)
        return (p[0], p[2], -p[1])

    def hexc(c):
        return tuple(int(c[i:i + 2], 16) / 255 for i in (1, 3, 5))

    def draw(ax, boxes, skel=True):
        if skel:
            for c, s, col in [((0, -4, 0), (8, 8, 8), "#d8b08c"), ((0, 6, 0), (8, 12, 4), "#4a7fb5"),
                              ((-6, 6, 0), (4, 12, 4), "#d8b08c"), ((6, 6, 0), (4, 12, 4), "#d8b08c"),
                              ((-2, 18, 0), (4, 12, 4), "#2f3f8f"), ((2, 18, 0), (4, 12, 4), "#2f3f8f")]:
                polys = [[to_plot(p) for p in f] for f in cube(c, s)]
                ax.add_collection3d(Poly3DCollection(polys, facecolors=col, edgecolors="#00000030", alpha=0.35, linewidths=0.3))
        for bx in boxes:
            off = (0, -4, 0) if bx["frame"] == "head" else (0, 0, 0)
            polys = [[to_plot(p) for p in f] for f in cube(bx["pos"], bx["size"], bx["rot"], off)]
            ax.add_collection3d(Poly3DCollection(polys, facecolors=hexc(bx["color"]), edgecolors="#00000055", linewidths=0.25))

    roles = [("Aveugle", "blind"), ("Sourd", "deaf"), ("Muet", "mute")]
    views = [("Face", 0, -90), ("Profil", 0, 0), ("Dos", 0, 90), ("3/4", 18, -35)]
    fig = plt.figure(figsize=(4 * len(views), 4.2 * len(roles)), dpi=90)
    for r, (title, key) in enumerate(roles):
        boxes = data["common"] + data["roles"][key]
        for c, (vn, el, az) in enumerate(views):
            ax = fig.add_subplot(len(roles), len(views), r * len(views) + c + 1, projection="3d")
            draw(ax, boxes)
            ax.set_xlim(-14, 14); ax.set_ylim(-14, 14); ax.set_zlim(-26, 14)
            ax.set_box_aspect((28, 28, 40))
            ax.view_init(elev=el, azim=az)
            ax.set_axis_off()
            ax.set_title(f"{title} — {vn}", fontsize=9)
    fig.tight_layout()
    fig.savefig(OUT_PNG)
    print("aperçu :", OUT_PNG)


if __name__ == "__main__":
    data = build()
    os.makedirs(os.path.dirname(OUT_JSON), exist_ok=True)
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=1, ensure_ascii=False)
    print("écrit :", OUT_JSON, {k: len(v) for k, v in data["roles"].items()}, "commun", len(data["common"]))
    if "--no-preview" not in sys.argv:
        preview(data)
