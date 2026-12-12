## Api.md
¿Qué puede pedir la app? ¿Cómo lo pide? ¿Qué recibe?

### Reglas generales

Relación entre la app Android y el servidor Spring Boot (Tomcat)

| Tema | Regla |
|---|---|
| URL base | https://[servidor]/api/v1 (en desarrollo, desde el emulador: http://10.0.2.2:8080/api/v1) |
| Formato | JSON en peticiones y respuestas: Content-Type: application/json; charset=utf-8 |
| Respuesta | El servidor devuelve en JSON los datos pedidos (por ejemplo, la sala actualizada después de votar) |


### Endpoints
Dirección concreta del servidor, formada por un método HTTP y una ruta, que hace una sola cosa cuando la app la llama.

**Cada acción del usuario en una pantalla es una llamada a un endpoint.**

### Métodos HTTP
El método dice qué quieres hacer y la ruta dice con qué:

---

|Método|Significa|Ejemplo en CoSwipe|
|:---|:---|:---|
|GET|Leer sin cambiar nada|Ver la sala|
|POST|Crear algo nuevo|Votar (crea una fila en la tabla voto)|
|PUT|Sustituir algo entero|Cambiar todos los filtros de golpe|
|DELETE|Borrar|Eliminar la sala|

---


### Endpoints de salas
En coswipe-core: **src/main/java/com/coswipe/app/domain/Repositories.kt** tenemos la interfaz RoomRepository con las funciones:

---

|Funciones|Endpoint (método HTTP / ruta)|Qué hace|Codigos|
|:---|:---|:---|:---|
|create(alias)|POST /salas|Crea una sala; quien la crea es el anfitrión|201, 400|
|join(code, alias)|POST /salas/{pin}/participantes|Te une a una sala con su PIN|201, 404, 409|
|get(code)|GET /salas/{pin}|Consulta cómo está la sala|200, 404|
|configure(code, filters)|PUT /salas/{pin}/filtros|El anfitrión guarda categoría, géneros y plataformas|200, 403, 409|
|start(code, filters, deck)|POST /salas/{pin}/votacion|El anfitrión empieza la votación; el servidor genera el mazo|201, 403, 409|
|vote(code, contentId, vote)|POST /salas/{pin}/votos|Guarda un swipe (LIKE o PASS)|201, 409|
|finalize(code)|POST /salas/{pin}/finalizacion|El anfitrión cierra la votación y sale el ganador|200, 403, 409|
|delete(code)|DELETE /salas/{pin}|El anfitrión borra la sala|204, 403|
|leave(code)|DELETE /salas/{pin}/participantes/me|Sales de la sala (me = tú)|204|
|observe(code)|WebSocket /topic/salas/{pin}|No es un endpoint: el servidor avisa en directo cuando la sala cambia|—|
|userId()|No necesita endpoint|El servidor ya sabe quién eres|—|

---

### Endpoints de usuario
En coswipe-core: **src/main/java/com/coswipe/app/domain/Usuario.kt** tenemos la interfaz AuthRepository con las funciones:

---

|Funciones|Endpoint (método HTTP / ruta)|Qué hace|Códigos|
|:---|:---|:---|:---|
|registrar(nick, password)|POST /auth/registro|Crea una cuenta|201, 400, 409|
|iniciarSesion(nick, password)|POST /auth/login|Comprueba nick y contraseña|200, 401|
|usuarioActual()|GET /usuarios/me|Devuelve tus datos (nick)|200, 401|
|cerrarSesion()|Sin endpoint por ahora|Cierra la sesión en el móvil|—|

---

### Endpoints nuevos
Salen de los requisitos nuevos:

---

|Endpoint (método HTTP / ruta)|Qué hace|Por que lo necesitamos|Codigos|
|:---|:---|:---|:---|
|POST /auth/invitado|Da acceso sin crear cuenta|Para votar sin registrarse|201|
|GET /usuarios/me/informes|Devuelve tus likes por género, plataforma y categoría|Los informes de usuario registrado|200, 401|
|DELETE /usuarios/me|Borra tu cuenta|El RGPD obliga a poder borrar tus datos|204, 401|

---

### Codigos de estado
Numero que devuelve el servidor para decir cómo ha ido la petición. En las tablas de endpoints, el primer código es el de cuando todo va bien y los demás son los errores posibles. El 500 puede salir en cualquiera:

---

|Codigo|Que significa|
|:---|:---|
|200|Todo bien|
|201|Todo bien, se ha creado algo (una sala, un voto)|
|204|Todo bien, no hay nada que devolver (al borrar)|
|400|Los datos enviados están mal|
|401|No has iniciado sesión|
|403|No tienes permiso (por ejemplo, no eres el anfitrión)|
|404|No existe (por ejemplo, una sala con ese PIN)|
|409|No se puede hacer ahora (por ejemplo, la votación ya ha empezado)|
|500|Error del servidor|

---
