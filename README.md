# Mintory 📦

**Mintory** es una aplicación móvil nativa para Android diseñada para que los coleccionistas (de libros, videojuegos, vinilos, etc.) puedan centralizar y gestionar su inventario de forma profesional, rápida y eficiente. 

Este proyecto constituye el **Proyecto de Fin de Ciclo (PFC)** para el Grado Superior en Desarrollo de Aplicaciones Multiplataforma (DAM) - Curso 2024/2025.

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![SQLite Room](https://img.shields.io/badge/SQLite_Room-003B57?style=for-the-badge&logo=sqlite&logoColor=white)

## ✨ Funcionalidades Principales

* **Sistema Multicuenta (Aislamiento de datos):** Autenticación segura gestionada mediante Firebase Auth. Cada usuario dispone de un inventario privado y aislado en el mismo dispositivo gracias a la vinculación del UID con la base de datos local.
* **Sincronización con APIs Externas:** Autorrelleno automático de datos técnicos, carátulas y fechas mediante la integración asíncrona con **Google Books API** (literatura) y **RAWG API** (videojuegos).
* **Prevención de Duplicados:** Validación asíncrona en base de datos que impide añadir accidentalmente un artículo que ya existe en la colección del usuario activo.
* **Persistencia "Local-First":** Almacenamiento ágil utilizando Room (SQLite) para garantizar que el catálogo esté siempre disponible y fluido, incluso sin conexión a internet.
* **Filtros Inteligentes en Tiempo Real:** Clasificación inmediata del inventario según el estado del artículo (ej. Libro / Videojuego) sin latencia ni llamadas extra al servidor.
* **Interfaz Moderna e Intuitiva:** Diseño fluido basado en Material Design 3, utilizando *RecyclerViews* optimizados, gestos de borrado (*Swipe-to-delete*), carga eficiente de imágenes con Glide y previsualización de valoraciones por estrellas.

## 🏗️ Arquitectura y Tecnologías

El proyecto está estructurado bajo el patrón **MVVM (Model-View-ViewModel)**, separando claramente la lógica de negocio, el acceso a datos y la interfaz de usuario.

* **Frontend:** Java, XML (Android Nativo).
* **Autenticación:** Firebase Authentication SDK.
* **Almacenamiento Local:** Room Persistence Library (DAO, Repository, ExecutorService para concurrencia).
* **Networking:** Retrofit2 y Gson para el consumo y mapeo de las APIs REST.
* **Procesamiento de Imágenes:** Glide.

## 📱 Requisitos del Sistema

* **Sistema Operativo:** Android 7.0 (Nougat, API 24) o superior.
* **Memoria:** Mínimo 2 GB de RAM.
* **Almacenamiento:** 50 MB de espacio libre.
* **Conexión:** Requerida para el inicio de sesión inicial y la búsqueda/añadido de nuevos artículos en las APIs. El modo consulta de catálogo funciona 100% offline.

## ⚙️ Instalación y Configuración para Desarrollo

Si deseas clonar y compilar este proyecto en Android Studio:

1. Clona el repositorio: `git clone https://github.com/TU_USUARIO/Mintory.git`
2. Abre el proyecto en **Android Studio** (versión Ladybug o superior recomendada).
3. Asegúrate de tener el archivo `google-services.json` configurado en el directorio `app/` para que la autenticación de Firebase funcione correctamente.
4. Las *API Keys* de Google Books y RAWG se encuentran integradas en las clases de Retrofit para facilitar la corrección del proyecto.
5. Sincroniza Gradle y ejecuta la aplicación en un emulador (API 24+) o dispositivo físico.

## 👨‍💻 Autor

**Óscar Pillado Villaverde** *Desarrollado como proyecto de cierre para evidenciar los conocimientos de arquitectura de software, persistencia de datos e integración de APIs adquiridos durante el ciclo formativo.*
