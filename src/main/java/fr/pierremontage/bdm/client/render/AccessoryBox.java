package fr.pierremontage.bdm.client.render;

/**
 * Un pavé d'accessoire. Unités en pixels de modèle (16 = 1 bloc), y vers le bas, -z = devant.
 * frame : "head" (origine = centre de la tête) ou "body" (origine = haut du torse).
 */
public record AccessoryBox(
    boolean onHead,
    float x, float y, float z,
    float sx, float sy, float sz,
    float rx, float ry, float rz,
    int argb,
    Anim anim
) {
    public enum Anim { NONE, BOB, WAG }
}
