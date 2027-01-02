# Changelog

## 1.5.0

### Nuevo

- Tres familiares permanentes: fuego fatuo para atacar, tomo para regenerar maná y gólem pequeño para defenderte. Puedes vincular los tres y tener uno fuera a la vez.
- Tres rituales de vínculo en el altar, con Sello de vínculo, Página viva y Tinta viva. El Tomo errante y el Gólem de tinta sueltan los materiales nuevos.
- Tecla H para llamar o guardar al familiar; agachado y H cambia entre los vinculados. Cada uno sube hasta el nivel 3 y vuelve 60 segundos después de caer.
- HUD del familiar, capítulo nuevo en el Grimorio, dos logros y comando `/grimoria familiar <jugadores> <wisp|tome|golem> <1-3>`.
- Sección `familiars` en la configuración.

### Correcciones

- Los ojos y los detalles brillantes del Tomo errante, el Gólem de tinta y el Archivista brillan en Minecraft 1.21.11, 26.1.2, 26.3 y 26.4. Antes se veían apagados.
- En Minecraft 26.3 y 26.4, el botín de la biblioteca, el Tomo errante, el Gólem de tinta y el Archivista respeta sus cantidades y probabilidades. Antes el juego las ignoraba.
- En Forge para Minecraft 1.21.11, 26.1.2, 26.3 y 26.4, cada página del Grimorio muestra su criatura. Antes las dos páginas abiertas mostraban la misma.
- Con ImmediatelyFast en Minecraft 1.21.1, el HUD vuelve a oscurecer los hechizos sin elegir, los que no puedes pagar, los que se enfrían y el familiar en reposo.

## 1.4.3

### Correcciones

- Las criaturas del mod se ven bien con Sodium en Minecraft 1.21.11, 26.1.2, 26.3 y 26.4. Antes quedaban casi invisibles y con la textura rota.
- El mod abre con Fabric en Minecraft 26.4.1. Antes el juego se detenía con un error al iniciar.

## 1.4.2

### Cambios

- Iconos nuevos para las cuatro reliquias: Pluma del archivista, Lente de la verdad, Marcapáginas de plata y Tintero sin fondo.

## 1.4.1

### Cambios

- Modelos y texturas nuevos para el Tomo errante, el Gólem de tinta y el Archivista.
- Huevos de aparición nuevos para las tres criaturas desde 1.21.11. En las versiones anteriores, el del Archivista cambia de color para combinar con su túnica.
- La página del Tomo errante en el Grimorio ajusta el tamaño de la criatura.
- El proyecto pasa a SSF Studio: cambian el autor y los enlaces del mod.

### Correcciones

- La barra del Archivista aparece en cuanto despierta. Antes solo salía si te alejabas y volvías.

## 1.4.0

### Nuevo

- Biblioteca enterrada: estructura subterránea con sala, galería, pozo de entrada con escalera, marcador en la superficie y cuatro cofres.
- Tomo errante: libro volador que orbita y dispara chispas. Gólem de tinta: guardián resistente cuyos golpes ralentizan y que deja charcos de tinta.
- El Archivista, segundo jefe, duerme en la biblioteca. Su Égida elemental rota entre fuego, escarcha y arcano: los hechizos de otra escuela y el daño que no es de hechizo hacen solo el 20%. Tiene tres fases, con Censura (silencia tu hechizo seleccionado), runas explosivas e invocaciones.
- Cuatro reliquias, de mano secundaria: Pluma del archivista (-10% de enfriamiento), Lente de la verdad (muestra enemigos helados o marcados), Marcapáginas de plata (cada combo devuelve 5 de maná) y Tintero sin fondo (+25% de regeneración de maná).
- Huevos de aparición de las tres criaturas nuevas; desde 1.21.11 tienen la forma de cada mob.
- Páginas nuevas en el Grimorio y dos logros: reunir las cuatro reliquias y derrotar al Archivista.
- Secciones `relics`, `library` y `archivist` en la configuración.

## 1.3.0

### Nuevo

- Escuelas de magia: fuego, escarcha y arcano. Se elige con un emblema (clic derecho) y se puede cambiar usando otro. Cada escuela mejora los hechizos de su tipo: fuego da más potencia y menor coste, escarcha da potencia, menor coste y menor enfriamiento, y arcano da menor coste, más alcance y más regeneración de maná.
- Cuatro hechizos nuevos, dieciséis en total: Estallido de brasas (fuego), Lanza de hielo (escarcha), Pulso arcano y Marca arcana (arcano).
- Combos entre hechizos: Conducción (rayo sobre un enemigo helado), Fusión (fuego sobre un enemigo helado), Astillado (escarcha sobre un enemigo helado), Choque térmico (escarcha sobre un enemigo en llamas) y Detonación arcana (cualquier hechizo sobre un enemigo marcado).
- Emblemas de fuego, escarcha y arcano, con receta propia.
- Comando `/grimoria school <jugadores> <escuela|none>`.
- Recetas y avances para los tomos y emblemas nuevos, y los tomos nuevos aparecen en los cofres.
- Secciones `schools` y `combos` en la configuración.
- Compatibilidad con Minecraft 26.4 en Fabric, Forge y NeoForge.

### Cambios

- Los iconos de hechizo pasan a 32×32, con arte nuevo para los cuatro hechizos y los tres emblemas.
- Los hechizos que no pertenecen a ninguna escuela concreta cuentan como arcanos.

## 1.2.0

### Nuevo

- Pedestal arcano: cuatro pedestales a dos bloques del altar forman un círculo ritual.
- Cinco rituales: del cielo, del alba, de llamada, de cosecha y de urdimbre.
- Cuatro núcleos para las varitas: de brasa, de cristal, de viento y de tiempo. Se ponen y se quitan en el altar sin perderlos.
- Túnica urdida: el ritual de urdimbre mejora cada prenda de mago una vez.
- Páginas nuevas en el Grimorio y dos logros.
- Secciones `rituals`, `cores` y `robes` en la configuración.

### Cambios

- La pantalla del altar tiene una ranura de núcleo.
- Clic derecho en el altar con una varita realiza el ritual si las ofrendas coinciden; si no, abre el altar.

## 1.1.0

### Nuevo

- Seis hechizos más, doce en total: Rayo en cadena, Drenaje vital, Raíces, Paso de pluma, Imán y Familiar.
- Cetro del archimago, que admite ocho hechizos.
- Grimorio: libro guía ilustrado que se entrega al entrar por primera vez.
- Criaturas: fuego fatuo, hechicero renegado y el jefe Guardián del Grimorio, que se invoca con un sello arcano sobre el altar.
- Torres en ruinas con altar, cofre de tomos y obelisco de maná.
- Túnicas de mago, elixires de maná y cultivo de flor lunar.
- Obelisco de maná y bloques de construcción arcanos.
- Recetas para fabricar los tomos.
- Pestaña propia en el inventario creativo.
- Tecla R para cambiar de hechizo (con Shift, al revés).
- Logros nuevos.
- Opción `giveGuideOnFirstJoin` en la configuración.

### Cambios

- La barra de maná pasa abajo a la derecha y muestra el icono de cada hechizo.
- Pantalla del altar rediseñada, con una tarjeta por hechizo.
- Mensajes más claros cuando un lanzamiento falla.

### Correcciones

- Formato del paquete de recursos y datos corregido en Minecraft 1.21.11, 26.1.2 y 26.3.

## 1.0.0

- Maná por jugador con barra en pantalla.
- Varita de aprendiz, Varita de adepto y Bastón maestro.
- Seis hechizos: Dardo de fuego, Nova de escarcha, Salto arcano, Remedio, Ráfaga y Égida.
- Altar arcano con pantalla para estudiar tomos e imbuir varitas.
- Tomos de hechizo en cofres de estructuras.
- Mena de éter, mena de éter de pizarra profunda, fragmento de éter y polvo arcano.
- Dominio de hechizos hasta el nivel 3.
- Configuración en `config/grimoria.json` y comandos `/grimoria reload`, `learn` y `forget`.
- Logros y textos en español e inglés.
- Disponible para Minecraft 26.3, 26.1.2, 1.21.11 y 1.21.1 en Fabric, Forge y NeoForge, y para 1.20.1, 1.18.2 y 1.16.5 en Fabric y Forge.
