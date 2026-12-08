### Jerarquia app
<pre>
app/
├── build.gradle.kts                              dependencias del módulo
├── google-services.json                          configuración de Firebase
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── java/com/coswipe/app/
    │   │   ├── <b>MainActivity</b>                      punto de entrada de la app
    │   │   ├── data/                             MODEL
    │   │   │   ├── local/
    │   │   │   │   └── <b>Preferences</b>               idioma guardado (DataStore)
    │   │   │   ├── remote/
    │   │   │   │   └── <b>FirebaseService</b>           acceso a Auth y Firestore
    │   │   │   └── repository/
    │   │   │       ├── <b>ContentRepository</b>         catálogo TMDB + IGDB
    │   │   │       ├── <b>DemoRoomRepository</b>        salas en local (modo demo)
    │   │   │       └── <b>FirebaseRoomRepository</b>    salas online en Firestore
    │   │   ├── servicio/
    │   │   │   └── <b>SalaService</b>                   lógica de salas
    │   │   ├── viewmodel/                        VIEWMODEL
    │   │   │   └── <b>CoSwipeViewModel</b>              estado de la UI y acciones
    │   │   └── ui/                               VIEW
    │   │       ├── <b>Language</b>                      textos ES / EN
    │   │       ├── components/
    │   │       │   └── <b>Components</b>                componentes propios de la app
    │   │       ├── navigation/
    │   │       │   └── <b>CoSwipeNavigation</b>         rutas entre pantallas
    │   │       ├── screens/
    │   │       │   ├── <b>HomeScreen</b>                crear o unirse a sala
    │   │       │   ├── <b>ResultsScreen</b>             match / resultado
    │   │       │   ├── <b>SetupScreen</b>               filtros de la sala
    │   │       │   ├── <b>StatusScreens</b>             cargando / error
    │   │       │   └── <b>VotingScreen</b>              votación con swipe
    │   │       └── theme/
    │   │           └── <b>Theme</b>                     modo oscuro
    │   └── res/                                  iconos y temas
    ├── test/java/com/coswipe/app/                tests unitarios
    │   ├── <b>EndlessCatalogTest</b>
    │   └── <b>UiStateTest</b>
    └── androidTest/java/com/coswipe/app/         tests en dispositivo
        └── <b>SalaRepositoryTest</b>
</pre>

### coswipe-core
librería que guarda las reglas de negocio de la aplicación sin depender de Android. Es Kotlin puro: no conoce pantallas, ni Firebase, ni el móvil.

Contiene tres cosas:

Los modelos de datos: qué es una sala (Room), un contenido (Content) o los filtros (Filters).
Las reglas: cómo se detecta un match, cómo se genera y valida el PIN de una sala o cómo se carga el catálogo poco a poco.
Los "contratos" (interfaces): dicen qué operaciones existen, como crear sala, votar u obtener el catálogo, pero no cómo se hacen. El cómo lo implementa app: con Firebase en FirebaseRoomRepository o en memoria en DemoRoomRepository.

### Jerarquia componentes
<pre>
componentes/
├── build.gradle.kts                                 librería Android + Compose
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   └── java/com/coswipe/componentes/            VIEW (componentes UI)
    │       ├── <b>BarraDinero</b>                          rango de presupuesto mín. / máx.
    │       ├── <b>BarraJugador</b>                         selector de nº de jugadores
    │       ├── <b>BotonLikeDislike</b>                     botones de voto
    │       ├── <b>CampoPin</b>                             campo para el código de sala
    │       ├── <b>IndicadorParticipantesSala</b>           participantes conectados
    │       ├── <b>PanelEstadoSala</b>                      código, estado y miembros
    │       └── <b>ReglasComponentes</b>                    validaciones compartidas
    ├── test/java/com/coswipe/componentes/           tests unitarios
    │   ├── <b>BarraDineroTest</b>
    │   ├── <b>BarraJugadorTest</b>
    │   ├── <b>BotonLikeDislikeTest</b>
    │   ├── <b>CampoPinTest</b>
    │   ├── <b>IndicadorParticipantesSalaTest</b>
    │   └── <b>PanelEstadoSalaTest</b>
    └── androidTest/java/com/coswipe/componentes/    tests de interfaz
        └── <b>ComponentesUiTest</b>
</pre>
 
