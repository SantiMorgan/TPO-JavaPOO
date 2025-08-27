import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class Agenda {

    private final List<Evento> lista = new ArrayList<>();
    private int siguienteId = 1;

    // eventos
    public Evento crearEvento(String t, LocalDateTime fh,
            String u, String d) {
        Evento e = new Evento(siguienteId++, t, fh, u, d);
        lista.add(e);
        return e;
    }

    public boolean modificarEvento(int id, String t, LocalDateTime fh,
            String u, String d) {
        Evento e = buscarEvento(id);
        if (e == null)
            return false;
        e.setTitulo(t);
        e.setFechaHora(fh);
        e.setUbicacion(u);
        e.setDescripcion(d);
        return true;
    }

    public boolean eliminarEvento(int id) {
        return lista.removeIf(e -> e.getId() == id);
    }

    public Evento buscarEvento(int id) {
        return lista.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Evento> obtenerTodosLosEventos() {
        return lista;
    }

    // asistentes
    public boolean agregarAsistente(int idEvento, Participante p) {
        Evento e = buscarEvento(idEvento);
        if (e == null)
            return false;
        e.agregarParticipante(p);
        return true;
    }

    public boolean eliminarAsistente(int idEvento, String email) {
        Evento e = buscarEvento(idEvento);
        return e != null &&
                e.getParticipantes()
                        .removeIf(a -> a.getEmail().equalsIgnoreCase(email));
    }

    // recursos
    public boolean agregarRecurso(int idEvento, Recurso r) {
        Evento e = buscarEvento(idEvento);
        if (e == null)
            return false;
        e.agregarRecurso(r);
        return true;
    }

    public boolean eliminarRecurso(int idEvento, String tipo) {
        Evento e = buscarEvento(idEvento);
        return e != null &&
                e.getRecursos()
                        .removeIf(rc -> rc.getTipo().equalsIgnoreCase(tipo));
    }

    // eventos futuros y pasados
    public List<Evento> obtenerEventosFuturos() {
        LocalDateTime ahora = LocalDateTime.now();
        return lista.stream()
                .filter(e -> e.getFechaHora().isAfter(ahora))
                .sorted(Comparator.comparing(Evento::getFechaHora))
                .collect(Collectors.toList());
    }

    public List<Evento> obtenerEventosPasados() {
        LocalDateTime ahora = LocalDateTime.now();
        return lista.stream()
                .filter(e -> !e.getFechaHora().isAfter(ahora))
                .sorted(Comparator.comparing(Evento::getFechaHora).reversed())
                .collect(Collectors.toList());
    }

    // estadisticas de asistencias
    public double porcentajeAsistencia(int id) {
        Evento e = buscarEvento(id);
        if (e == null || e.getParticipantes().isEmpty())
            return 0;
        long presentes = e.getParticipantes()
                .stream()
                .filter(Participante::isAsistio)
                .count();
        return presentes * 100.0 / e.getParticipantes().size();
    }

    public double calificacionPromedio(int id) {
        Evento e = buscarEvento(id);
        if (e == null)
            return 0;

        List<Participante> conNota = e.getParticipantes()
                .stream()
                .filter(p -> p.getCalificacion() > 0)
                .collect(Collectors.toList());
        if (conNota.isEmpty())
            return 0;

        int suma = conNota.stream()
                .mapToInt(Participante::getCalificacion)
                .sum();
        return suma / (double) conNota.size();
    }

    // persistencia
    public void guardarEnArchivo(String ruta) {
        try (PrintWriter out = new PrintWriter(new FileWriter(ruta))) {
            for (Evento e : lista) {
                out.println("EVENT:" + e.getId() + "|" + e.getTitulo() + "|" +
                        e.getFechaHora().format(Main.FMT_FECHAHORA) + "|" +
                        e.getUbicacion() + "|" + e.getDescripcion());

                for (Participante p : e.getParticipantes()) {
                    out.println("PART:" + p.getNombre() + "|" + p.getEmail() + "|" +
                            p.getEdad() + "|" + p.isAsistio() + "|" +
                            p.getCalificacion() + "|" + p.getComentario());
                }
                for (Recurso r : e.getRecursos()) {
                    out.println("RECURSO:" + r.getTipo() + "|" + r.getDescripcion());
                }
            }
        } catch (IOException ex) {
            System.out.println("Error al guardar: " + ex.getMessage());
        }
    }

    public void cargarDesdeArchivo(String ruta) {
        lista.clear();
        siguienteId = 1;
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String ln;
            Evento actual = null;
            while ((ln = br.readLine()) != null) {
                if (ln.startsWith("EVENT:")) {
                    String[] p = ln.substring(6).split("\\|", -1);
                    int id = Integer.parseInt(p[0]);
                    actual = new Evento(id, p[1],
                            LocalDateTime.parse(p[2], Main.FMT_FECHAHORA),
                            p[3], p[4]);
                    lista.add(actual);
                    if (id >= siguienteId)
                        siguienteId = id + 1;

                } else if (ln.startsWith("PART:") && actual != null) {
                    String[] p = ln.substring(5).split("\\|", -1);
                    if (p.length < 6) {
                        actual.agregarParticipante(
                                new Participante(p[0], p[1], Integer.parseInt(p[2])));
                    } else {
                        actual.agregarParticipante(
                                new Participante(p[0], p[1], Integer.parseInt(p[2]),
                                        Boolean.parseBoolean(p[3]),
                                        Integer.parseInt(p[4]), p[5]));
                    }

                } else if (ln.startsWith("RECURSO:") && actual != null) {
                    String[] p = ln.substring(8).split("\\|", -1);
                    actual.agregarRecurso(new Recurso(p[0], p[1]));
                }
            }
        } catch (FileNotFoundException ignored) {
        } catch (Exception ex) {
            System.out.println("Error al leer: " + ex.getMessage());
        }
    }
}
