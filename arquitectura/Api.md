## Api.md
Que puede pedir la app? , como pedirlo? y que recibe?

### Reglas generales

Relacion entre la app Android y el servidor SpringBoot(TomCat), el servidor responde en JSON con los datos pedidos.

| Tema | Regla |
|---|---|
| URL base | `https://<servidor>/api/v1` (en desarrollo, desde el emulador: `http://10.0.2.2:8080/api/v1`) |
| Formato | JSON en peticiones y respuestas: `Content-Type: application/json; charset=utf-8` |


### Endpoints
Direccion concreta del servidor , formada por metodo HTTP y una ruta , que hace una sola cosa cuando la app la llama.

**Cada accion del usuario en una pantalla es una llamada a un Endpoint.**
#### Metodos HTTP
El metodo dice que queremos hacer y la ruta dice con que:

---

|Metodo|Significa|Ejemplo en CoSwipe|
|:---|:---|:---|
|GET|Leer sin cambiar nada|Ver la sala|
|POST|Crear algo nuevo|Votar (crea una fila en la tabla voto)|
|PUT|Sustituir algo entero|Cambiar todos los filtros de golpe|
|DELETE|Borrar|Eliminar la sala|

---


#### Endpoints de salas
En coswipe-core: **src/main/java/com/coswipe/app/domain/Repositories.kt** tenemos la interfaz RoomRepository con las funciones:
 
---
 
|Funciones|Endpoint (método HTTP / ruta)|Qué hace|
|:---|:---|:---|
|create(alias)|POST /salas|Crea una sala; quien la crea es el anfitrión|
|join(code, alias)|POST /salas/{pin}/participantes|Te une a una sala con su PIN|
|get(code)|GET /salas/{pin}|Consulta cómo está la sala|
|configure(code, filters)|PUT /salas/{pin}/filtros|El anfitrión guarda categoría, géneros y plataformas|
|start(code, filters, deck)|POST /salas/{pin}/votacion|El anfitrión empieza la votación; el servidor genera el mazo|
|vote(code, contentId, vote)|POST /salas/{pin}/votos|Guarda un swipe (LIKE o PASS)|
|finalize(code)|POST /salas/{pin}/finalizacion|El anfitrión cierra la votación y sale el ganador|
|delete(code)|DELETE /salas/{pin}|El anfitrión borra la sala|
|leave(code)|DELETE /salas/{pin}/participantes/me|Sales de la sala (me = tú)|
|observe(code)|WebSocket /topic/salas/{pin}|No es un endpoint: el servidor avisa en directo cuando la sala cambia|
|userId()|No necesita endpoint|El servidor ya sabe quién eres|
 
---
 
#### Endpoints de usuario
En coswipe-core: **src/main/java/com/coswipe/app/domain/Usuario.kt** tenemos la interfaz AuthRepository:
 
---
 
|Funciones|Endpoint (método HTTP / ruta)|Qué hace|
|:---|:---|:---|
|registrar(nick, password)|POST /auth/registro|Crea una cuenta|
|iniciarSesion(nick, password)|POST /auth/login|Comprueba nick y contraseña|
|usuarioActual()|GET /usuarios/me|Devuelve tus datos (nick)|
|cerrarSesion()|Sin endpoint por ahora|Cierra la sesión en el móvil|
 
---
 
#### Endpoints nuevos
Salen de los requisitos nuevos:
 
---
 
|Endpoint (metodo HTTP / ruta)|Que hace|Por que lo necesitamos|
|:---|:---|:---|
|POST /auth/invitado|Da acceso sin crear cuenta|Para votar sin registrarse|
|GET /usuarios/me/informes|Devuelve tus likes por género, plataforma y categoría|Los informes de usuario registrado|
|DELETE /usuarios/me|Borra tu cuenta|El RGPD obliga a poder borrar tus datos|
 
---
