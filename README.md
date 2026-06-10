DOCUMENTACIÓN ADM PERROS 2026

Este proyecto es una aplicación móvil desarrollada en Kotlin con Jetpack Compose para la materia Aplicaciones Móviles. Permite explorar imágenes de razas de perros utilizando la API pública Dog CEO, gestionar una base de datos local de favoritos y realizar descargas.

ARQUITECTURA

La aplicación utiliza el patrón MVVM (Model-View-ViewModel). Esta estructura separa la lógica de negocio de la interfaz de usuario, facilitando el mantenimiento y el testing.

- Capa de Datos: Gestiona el acceso a la red y la persistencia local.
- Capa de UI: Construida íntegramente con Jetpack Compose y Material Design 3.
- Capa de ViewModel: Procesa los datos y gestiona el estado de cada pantalla.

ESTRUCTURA Y CLASES PRINCIPALES

- MainActivity: Punto de entrada que contiene el contenedor principal y la navegación.
- DogRepository: Clase mediadora entre la base de datos local y el acceso a datos de red.
- DogApiService: Encargado de realizar las peticiones HTTP a la API externa.
- DogDatabase y DogFavoriteDao: Definen la estructura de persistencia local con Room.
- BreedsViewModel y HomeViewModel: Gestionan el estado de las pantallas de razas e inicio.
- DownloadService: Servicio que procesa descargas de imágenes en segundo plano.
- NetworkReceiver: Receptor de difusión para detectar cambios en el sistema.
- DogProvider: Proveedor de contenido para la exposición de datos según requerimiento.

MANUAL DE USUARIO

- Inicio: Pantalla principal con carruseles de fotos y acceso a las funcionalidades.
- Fotos: Cuadrícula de imágenes aleatorias. Permite ampliar, compartir y marcar favoritos.
- Razas: Permite elegir una raza específica y navegar entre sus fotografías.
- Favoritos: Sección donde se visualizan y gestionan los favoritos guardados.
- About: Información sobre el contexto del desarrollo.

COMPILACIÓN Y EJECUCIÓN

Requisitos: Android Studio Ladybug o superior, JDK 17.

Pasos:
1. Clonar el repositorio.
2. Sincronizar el proyecto con los archivos de Gradle.
3. Conectar un dispositivo o iniciar un emulador.
4. Ejecutar la tarea assembleDebug o presionar Run en Android Studio.

SEGURIDAD Y CALIDAD

Se utiliza OWASP Dependency Check para la detección de vulnerabilidades en las librerías. El reporte se genera en formato HTML en la ruta app/build/reports/dependency-check-report.html.

APARTADO DE TESTING

Se han implementado y verificado un total de 9 tests para asegurar la calidad del código:

Tests Unitarios (Locales):
- BreedsViewModelTest: 2 tests pasados.
- HomeViewModelTest: 2 tests pasados.
- ExampleUnitTest: 1 test pasado.
Total unitarios: 5 pasados.

Tests Instrumentados (Dispositivo):
- DogDatabaseTest: 2 tests pasados.
- BreedsScreenTest: 1 test pasado.
- ExampleInstrumentedTest: 1 test pasado.
Total instrumentados: 4 pasados.

Ejecutar los tests:

Usando Fastlane (Requerimiento CI/CD)
- Para pasar los tests unitarios: fastlane test
- Para el análisis de seguridad: fastlane security

Usando Gradle
- Tests Unitarios: ./gradlew test
- Tests Instrumentados: ./gradlew connectedAndroidTest
- Análisis de Vulnerabilidades: ./gradlew dependencyCheckAnalyze


Link del Drive para visualizar presentación, mockups y video demostrativo:
https://drive.google.com/drive/folders/1U4idec7fIgl3LyR2TImOIC2LuZD4R4xx?usp=sharing