import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Evento {

    private int id;
    private String titulo;
    private LocalDateTime fechaHora;
    private String ubicacion;
    private String descripcion;

    private final List<Participante> participantes = new ArrayList<>();
    private final List<Recurso> recursos = new ArrayList<>();

    public Evento(int id, String t, LocalDateTime fh, String u, String d) {
        this.id = id;
        titulo = t;
        fechaHora = fh;
        ubicacion = u;
        descripcion = d;
    }

    // getters y setters
    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String t) {
        titulo = t;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fh) {
        fechaHora = fh;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String u) {
        ubicacion = u;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String d) {
        descripcion = d;
    }

    public List<Participante> getParticipantes() {
        return participantes;
    }

    public List<Recurso> getRecursos() {
        return recursos;
    }

    public void agregarParticipante(Participante p) {
        participantes.add(p);
    }

    public void agregarRecurso(Recurso r) {
        recursos.add(r);
    }

    @Override
    public String toString() {
        return id + ". " + titulo + " - " +
                fechaHora.format(Main.FMT_FECHAHORA);
    }
}
