# Cosméticos+ (Fabric 1.20.1)

Alas 3D, auras, capas animadas y HUD personalizable. Tecla **K** para abrir el menú.

## Compilar
1. JDK 17 + Gradle (`gradle wrapper` para generar el wrapper).
2. `./gradlew build` → el .jar queda en `build/libs/`.
3. Cópialo a `.minecraft/mods/` junto con Fabric API 0.92.2+1.20.1.

## Colores (todos los cosméticos)
Cada cosmético tiene **Color 1** (el "negro" de la referencia) y **Color 2** (el "blanco").
Las texturas están en escala de grises y el mod las tiñe con un degradado Color 1 → Color 2.
Selector con tono / saturación / brillo + colores rápidos (negro, blanco, etc.) y modo Arcoíris.

## Contenido
- Alas: Murciélago, Dragón, Ángel, Demonio, Cristal, Mariposa, Fénix.
- Auras: Espiral, Llamas, Estelar, Anillo, Gotas de agua, Nieve, Rayos, Orbes.
- Capas animadas: Galaxia, Fuego, Ondas, Agua, Nieve, Rayo.
- HUD movible (arrastrar), con escala, opacidad y color.

## Notas
- Solo cliente: únicamente tú ves tus cosméticos.
- Texturas: `tools_gen_textures.py` las regenera. Alas: `wing_tones.png` (3 tonos: Color 1 / mezcla / Color 2).
  Capas: 64x32, arte en (1,1) y (12,1) de 10x16, 8 fotogramas por estilo.
