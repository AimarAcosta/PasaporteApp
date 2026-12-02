# PasaporteApp

App de Android hecha en Kotlin para el reto de PMDM de 2º de DAM. Sirve para ver países del mundo, llevar tu propio pasaporte con los sitios que has visitado, calcular presupuestos de viaje y jugar a un quiz de banderas.

Todos los datos de los países salen de la API gratuita de countries.dev y tus datos personales se guardan en el propio móvil.

## Qué incluye la app

- **Lista de países**: carga todos los países al abrir la app y los enseña en rejilla de 1 o 2 columnas. Puedes buscar por nombre y filtrar por región a la vez, se acuerda de tu última búsqueda y marca qué países tienes guardados.
- **Detalle del país**: muestra la bandera y la ficha completa con capital, región, subregión, población, superficie, idiomas y monedas. Desde aquí puedes marcar el país como visitado o abrir el planificador.
- **Mi pasaporte**: lista tus países visitados ordenados alfabéticamente y funciona sin conexión. En cada tarjeta puedes escribir o editar una nota del viaje y borrar el país si quieres.
- **Planificador de viaje**: eliges días, viajeros, estilo de viaje y si añades seguro. Calcula el presupuesto según la región y en la siguiente pantalla te enseña el total, la categoría con color y el desglose.
- **Quiz de banderas**: 10 preguntas al azar con banderas de países independientes. Te marca al momento si aciertas o fallas, guarda tu mejor puntuación y puedes echar otra partida sin volver a descargar nada.
- **Ajustes**: activa el modo oscuro, cambia las columnas de la lista, muestra tus contadores y deja borrar el récord o vaciar el pasaporte pidiendo confirmación antes.

Todas las pantallas llevan arriba la misma barra con acceso directo a Inicio, Mi pasaporte, Quiz y Ajustes.

## Cómo está organizado el código

El proyecto está dividido por paquetes dentro de `com.dam.pasaporteapp`:

- `adapter`: adaptadores de las listas de países y del pasaporte.
- `database`: entidad, DAO y base de datos local con Room.
- `model`: modelos de la API, clase `Pais` y lógica del presupuesto.
- `network`: configuración de Retrofit, llamadas a la API y carga de banderas.
- `preferences`: guardado de ajustes, últimos filtros y récord del quiz con DataStore.
- `repository`: `CountryRepository`, que centraliza las llamadas a la API y a Room.
- `ui`: las pantallas de la app, los ViewModels y la barra de navegación común.

## Qué se ha usado

- Kotlin, layouts XML y ViewBinding
- Retrofit, Gson y corrutinas
- Room y Preferences DataStore
- Glide para cargar las banderas
- Material 3 con modo claro y modo oscuro
