# Empleados Firebase — CRUD con Realtime Database (Android, Java)

Aplicación Android (Java) que administra **empleados** guardados en la nube con
**Firebase Realtime Database**. Tarea 3.1: Investigación de Firebase y CRUD de empleados.

## Qué hace

| Operación | Cómo se implementa |
|-----------|--------------------|
| **Crear** | Formulario con validación de campos obligatorios. `push()` genera la clave y `setValue()` guarda el empleado. |
| **Leer** | Lista (`RecyclerView`) que se actualiza sola en tiempo real con `addValueEventListener`. |
| **Actualizar** | Al tocar un empleado se abre su ficha; se guarda con `updateChildren()`. |
| **Eliminar** | Con diálogo de confirmación, usando `removeValue()`. |
| **Búsqueda** | Filtro por nombre, apellido o departamento (sin distinguir mayúsculas ni acentos). |
| **Mensajes** | Mensajes de éxito y de error, y aviso de «Sin conexión» cuando no hay Internet. |

Cada empleado tiene: `id`, `nombre`, `apellido`, `puesto`, `departamento`, `correo`,
`telefono`, `salario` y `fechaIngreso`.

### Estructura de los datos (árbol JSON)

```json
{
  "empleados": {
    "-Nabc123": {
      "id": "-Nabc123",
      "nombre": "Ana",
      "apellido": "López",
      "puesto": "Analista",
      "departamento": "Finanzas",
      "correo": "ana@empresa.com",
      "telefono": "98765432",
      "salario": 18500.0,
      "fechaIngreso": "15/03/2024"
    }
  }
}
```

## Estructura del proyecto

```
app/src/main/java/com/example/tareainvefirebase/
├── MainActivity.java          Lista en tiempo real, búsqueda y eliminar
├── EmpleadoFormActivity.java  Formulario para crear / editar / eliminar
├── EmpleadoAdapter.java       Adaptador del RecyclerView
├── Empleado.java              Modelo de datos
├── EmpleadosRepositorio.java  Operaciones CRUD contra Firebase
└── UiUtils.java               Utilidades (red, insets, texto)
```

## Cómo ejecutarlo

Por seguridad, el archivo `google-services.json` (con las claves del proyecto de Firebase)
**no está en el repositorio**. Para correr la app con tu propia base de datos:

1. Crea un proyecto en la [consola de Firebase](https://console.firebase.google.com/)
   y crea una **Realtime Database**.
2. Registra una app Android con el paquete `com.example.tareainvefirebase`.
3. Descarga `google-services.json` y cópialo dentro de la carpeta `app/`
   (hay un ejemplo de su forma en `app/google-services.json.example`).
4. En la pestaña **Reglas** de la Realtime Database permite leer y escribir
   (solo para pruebas):
   ```json
   {
     "rules": {
       ".read": true,
       ".write": true
     }
   }
   ```
5. Abre el proyecto en Android Studio, sincroniza Gradle y ejecuta la app.

> **Ojo:** las reglas abiertas del paso 4 dejan la base accesible a cualquiera que conozca
> su URL. Sirven para practicar; una app real debe usar Firebase Authentication y reglas
> por usuario.

## Tecnologías

- Java 11, Android Studio, `minSdk 24`
- Firebase Realtime Database (con Firebase BoM)
- Plugin Google Services
- Material Components, RecyclerView
