# UDistritalMarket (Avance 2 – Pantallas y navegación)

App Android (Kotlin + Jetpack Compose + MVVM) para comprar, vender, prestar e intercambiar materiales académicos.

## Cómo abrirlo
1. Android Studio (Ladybug o superior) → *Open* → carpeta `UDistritalMarket`.
2. Esperar el *Gradle Sync* (necesita internet la primera vez).
3. Ejecutar en un emulador o dispositivo (minSdk 24).

Para entrar: escribir cualquier correo y contraseña (aún no hay backend).

## Pantallas (12)
Login · Registro · Recuperar contraseña · Home · Detalle · Publicar · Mensajes · Chat · Perfil · Mis transacciones · Notificaciones · Configuración (idioma)

## Estructura
- `model/`      clases de datos
- `data/`       datos de ejemplo + repositorio en memoria
- `viewmodel/`  ViewModels (MVVM)
- `navigation/` rutas y NavHost con barra inferior
- `ui/`         tema, componentes y pantallas
- `res/values` (EN) y `res/values-es` (ES): textos en dos idiomas

## Siguiente avance
Firebase Auth, Firestore, Storage, FCM y consumo de REST API.
