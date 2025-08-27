# Aplicación de Gestión de Eventos – TP Integrador (Java, Swing + Archivos)

**Materia:** Programación Orientada a Objetos  

Aplicación de escritorio (Swing) para **crear, modificar, eliminar y listar eventos**, administrar **asistentes** y **recursos**, y generar **informes de participación**. 
La información se guarda en un **único archivo de texto (`eventos.txt`)** utilizando marcas **`EVENT`**, **`PART`** y **`RECURSO`**.

---

## ✨ Funcionalidades
- **ABM de eventos** (crear, editar, eliminar).  
- **Listado diferenciado de eventos próximos y pasados**.  
- **Alta y baja de asistentes** por evento.  
- **Alta y baja de recursos** (salón, proyector, etc.).  
- **Informes de participación**.  
- **Persistencia automática** en `eventos.txt` al cerrar la ventana. :contentReference[oaicite:1]{index=1}

---

## 🧱 Arquitectura (archivos/clases)
- `Main.java` — punto de entrada y utilidades.  
- `VentanaPrincipal.java` — interfaz y diálogos **Swing**.  
- `Agenda.java` — **CRUD** y **persistencia** sobre `eventos.txt`.  
- `Evento.java` — modelo de evento (incluye asistentes y recursos).  
- `Participante.java` — modelo de asistentes.  
- `Recurso.java` — modelo de recursos. :contentReference[oaicite:2]{index=2}

> Diseño orientado a objetos con **bajo acoplamiento y alta cohesión**.

---

## 💾 Persistencia
- Archivo: eventos.txt (creado en la carpeta del proyecto).
- Formato basado en marcas:
- EVENT … datos del evento
- PART … datos del participante asociado a un evento
- RECURSO … datos del recurso asociado a un evento
- La aplicación guarda automáticamente al cerrarse.

## 🔒 Validaciones
Campos obligatorios: título, fecha, hora, ubicación.
Capacidad > 0.
Evitar duplicados de asistentes por evento.
No exceder la capacidad del evento.

---

## 🛠 Requisitos
- **JDK 17** (o superior).

