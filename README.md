# Mi Menú: Aplicación móvil para la gestión de citas

**Autor:** Dany Molina

## Resumen

**Mi Menú** es una aplicación móvil desarrollada para Android que permite registrar y organizar citas mediante una interfaz sencilla e intuitiva. El proyecto presenta un flujo de inicio de sesión básico, una pantalla principal con el listado de citas y una actividad dedicada a agregar nuevos registros.

Cada cita puede incluir un motivo, una especialidad, una fecha y una hora. La aplicación permite visualizar el estado de las citas, clasificarlas como confirmadas o pendientes, eliminarlas, compartirlas y seleccionar varias de ellas al mismo tiempo.

## Objetivo del proyecto

El objetivo principal es aplicar los fundamentos del desarrollo móvil en Android mediante Kotlin, componentes de Android Jetpack, Material Design y RecyclerView. Como trabajo práctico, también busca demostrar el uso de distintas formas de interacción: menú de opciones, menú emergente, menú contextual flotante y barra contextual.

## Funcionalidades

### Inicio de sesión

- Solicita el nombre de usuario.
- Valida que el campo no esté vacío.
- Envía el usuario a la pantalla principal.
- Permite iniciar sesión usando el botón o la acción **Listo** del teclado.

### Gestión de citas

- Muestra citas programadas en una lista adaptable.
- Diferencia las citas confirmadas de las pendientes.
- Permite confirmar una cita o marcarla nuevamente como pendiente.
- Permite cancelar o eliminar una cita.
- Permite eliminar varias citas seleccionadas.
- Permite compartir la información de una cita o de varias citas seleccionadas.
- Presenta un resumen con el número total de citas programadas.

### Registro de nuevas citas

- Solicita el motivo de la cita.
- Permite seleccionar o escribir una especialidad.
- Incluye selectores de fecha y hora.
- Impide guardar registros incompletos mediante validaciones visuales.
- Agrega la nueva cita al inicio del listado y muestra una confirmación mediante Snackbar.
- Conserva la fecha y la hora seleccionadas si la actividad cambia su estado.

### Menús disponibles

La aplicación incorpora varios tipos de menú propios de Android:

- **Menú de opciones:** perfil, agendamiento, alertas, información y cierre de sesión.
- **Menú emergente:** reprogramar, compartir y cancelar una cita.
- **Menú contextual flotante:** opciones específicas para cada cita y para el mensaje de bienvenida.
- **Barra contextual:** selección múltiple con acciones para compartir o eliminar.

## Tecnologías utilizadas

- **Kotlin**
- **Android SDK**
- **AndroidX Activity**
- **AndroidX AppCompat**
- **AndroidX Core KTX**
- **ConstraintLayout**
- **RecyclerView**
- **Material Components**
- **Gradle con Kotlin DSL**
- **Java 11**
- **JUnit y Espresso** para pruebas de unidad e instrumentación

## Requisitos

- Android Studio con soporte para Kotlin.
- JDK compatible con Java 11.
- Dispositivo Android o emulador con Android 8.0 (API 26) o una versión posterior.
- Conexión a Internet para descargar las dependencias la primera vez.

## Instalación y ejecución

1. Abra Android Studio.
2. Seleccione **Open** y abra la carpeta raíz del proyecto.
3. Espere a que Gradle sincronice las dependencias.
4. Conecte un dispositivo o cree un emulador.
5. Ejecute la aplicación con **Run 'app'** o presione `Shift + F10`.

Desde una terminal de Windows, también puede usar:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

El APK generado se encontrará en `app\build\outputs\apk\debug\`.

## Estructura del proyecto

```text
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/mimenu/
│   │   │   ├── LoginActivity.kt
│   │   │   ├── MainActivity.kt
│   │   │   ├── AgendarCitaActivity.kt
│   │   │   ├── Cita.kt
│   │   │   └── CitaAdapter.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── menu/
│   │   │   ├── drawable/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   ├── test/
│   └── androidTest/
└── build.gradle.kts
```

## Organización técnica

El proyecto se divide en tres actividades principales:

- **`LoginActivity`:** controla el acceso básico mediante el nombre de usuario.
- **`MainActivity`:** administra el listado, los menús y las acciones sobre las citas.
- **`AgendarCitaActivity`:** recoge y valida los datos requeridos para crear una cita.

La clase **`Cita`** representa el modelo de datos de cada registro. **`CitaAdapter`** conecta los datos con `RecyclerView`, administra la selección múltiple y actualiza visualmente el estado de las citas.

Las citas iniciales se cargan como datos de demostración dentro de `MainActivity`. Actualmente no existe una base de datos ni una API, por lo que los cambios permanecen únicamente durante la ejecución de la aplicación.

## Navegación

```text
Inicio de sesión
       ↓
Pantalla principal
       ├── Menú de opciones
       ├── Menú contextual
       ├── Selección múltiple
       └── Agendar cita
              ↓
       Validación y regreso a la pantalla principal
```

## Pruebas

El proyecto incluye estructuras iniciales para pruebas unitarias e instrumentadas:

- `app/src/test`
- `app/src/androidTest`

Para ejecutarlas desde Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

La prueba instrumentada requiere un dispositivo o emulador conectado.

## Consideraciones futuras

Como mejoras posteriores podrían incorporarse las siguientes funciones:

- Persistencia local con Room o SharedPreferences.
- Sincronización con una API o servicio en la nube.
- Autenticación con usuarios y contraseñas.
- Funciones reales de reprogramación.
- Recordatorios mediante notificaciones.
- Calendario integrado.
- Pruebas automatizadas centradas en los principales recorridos de usuario.

## Evidencia académica

Este proyecto permite relacionar la teoría de programación móvil con su implementación práctica. Entre los conceptos abordados se encuentran el ciclo de vida de las actividades, el diseño adaptable, los componentes visuales de Material Design, la comunicación entre actividades, la validación de entradas, los recursos de Android, las listas con RecyclerView y los diferentes tipos de menú.
