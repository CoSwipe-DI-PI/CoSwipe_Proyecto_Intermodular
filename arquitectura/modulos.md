## Modulos.md
¿En qué partes se divide CoSwipe y qué hace cada una?

### Arquitectura
CoSwipe tiene tres partes que se comunican entre sí:

- **App Android**: lo que ve y toca el usuario.
- **Servidor Spring Boot**: recibe las peticiones de la app y aplica las reglas.
- **Base de datos MySQL**: guarda los datos. Solo el servidor habla con ella, nunca la app.

Además hay un módulo compartido, **coswipe-core**, con las reglas de la sala. Lo usan la app y el servidor, así que las reglas se escriben una sola vez.

### Patrones
- **App**: MVVM. Las pantallas muestran, el ViewModel decide y el repositorio trae los datos.
- **Servidor**: Controller → Service → Repository. El controller recibe la petición, el service aplica las reglas y el repository habla con MySQL.

### Módulos de la app
Carpeta **CoSwipeAndroid**:

---

|Módulo|Qué hace|
|:---|:---|
|ui/screens|Las pantallas: inicio, configuración, votación, resultados y cuenta|
|ui/navigation|Decide qué pantalla se ve en cada momento|
|ui/components|Piezas visuales de la app (tarjeta de película, código de sala)|
|componentes|Widgets reutilizables (campo del PIN, botones de like y dislike)|
|viewmodel|Guarda el estado de la pantalla y responde a lo que pulsa el usuario|
|data|Repositorios: piden los datos al servidor y guardan el idioma elegido|

---

### Módulo compartido
Carpeta **CoSwipeAndroid/coswipe-core**:

---

|Contiene|Qué hace|
|:---|:---|
|Modelos|Sala, tarjeta, filtros y voto|
|RoomLogic|Las reglas de la sala: unirse, votar, detectar el match|
|Interfaces|RoomRepository y AuthRepository: dicen qué se puede hacer, no cómo|

---

### Módulos del servidor
Carpeta **CoSwipeServer** programar en siguiente Sprint??


### Base de datos
Carpeta **database**: el archivo schema.sql crea todas las tablas en MySQL.