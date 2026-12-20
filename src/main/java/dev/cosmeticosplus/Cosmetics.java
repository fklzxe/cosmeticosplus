package dev.cosmeticosplus;

public final class Cosmetics {
    public static final String[] WINGS = {"Murciélago", "Dragón", "Ángel", "Demonio", "Cristal", "Mariposa", "Fénix"};
    public static final String[] AURAS = {"Espiral", "Llamas", "Estelar", "Anillo", "Gotas de agua", "Nieve", "Rayos", "Orbes"};
    public static final String[] CAPES = {"Galaxia", "Fuego", "Ondas", "Agua", "Nieve", "Rayo"};

    /** Colores por defecto {Color1, Color2} al elegir un estilo. */
    public static final int[][] WING_COLORS = {
            {0x08080C, 0xE9ECF4}, {0x4A0612, 0xFF8A1F}, {0xFFD36B, 0xFFFFFF}, {0x20000A, 0xFF2D2D},
            {0x2E6FD0, 0xBDF4FF}, {0x3A1C7A, 0xFF9AE0}, {0xFF3D00, 0xFFE066}};
    public static final int[][] AURA_COLORS = {
            {0xA855F7, 0x38BDF8}, {0xFF3B00, 0xFFD000}, {0xFFF2A8, 0x8AB4FF}, {0x00E5FF, 0xFF00E5},
            {0x1E90FF, 0x9BE7FF}, {0xFFFFFF, 0xBFE8FF}, {0xFFF04D, 0x7DD3FC}, {0x9D4EDD, 0xFF6EC7}};
    public static final int[][] CAPE_COLORS = {
            {0x14083F, 0xE9D5FF}, {0xB01000, 0xFFE066}, {0x7B2FFF, 0x00F5FF},
            {0x0B3D91, 0xA5F3FF}, {0x3A5FA0, 0xFFFFFF}, {0x0B1033, 0xFFF35C}};

    private Cosmetics() {}
}
