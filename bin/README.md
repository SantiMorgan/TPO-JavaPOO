Aplicación de Gestión de eventos - TPO Integrador
Materia: Programación Orientada a Objetos.
Profesor: Tobalños, Diego Sebastian
Alumno: Morganti, Santiago
LE: 1199492



Descripción:
Permite crear, modificar, eliminar y listar eventos, y a esos eventos podemos crear, eliminar o ver asistentes al evento y los recursos que van a ser necesarios.
Los datos se guardan en un único archivo de texto llamado eventos.txt usando las marcas EVENT, PART y RECURSO.

Funcionalidades del programa:
Alta, modificación y eliminación de eventos.
Listado diferenciado de eventos futuros y pasados.
Alta y baja de asistentes
Alta y baja de recursos
Informes de participacion
Persistencia automática en eventos.txt al cerrar la ventana.

Estructura:
Main.java - punto de entrada y utilidades
VentanaPrincipal.java - interfaz y diálogos Swing
Agenda.java - crud / persistencia en eventos.txt
Evento.java - modelo de datos para un evento con asistentes y recursos
Participante.java - modelo de asistentes al evento
Recurso.java - modelo de recursos (salón, proyector, etc.)