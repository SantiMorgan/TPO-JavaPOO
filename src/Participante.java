public class Participante {

    private String nombre;
    private String email;
    private int edad;

    private boolean asistio;
    private int calificacion;
    private String comentario;

    public Participante(String n, String e, int edad) {
        this(n, e, edad, false, 0, "");
    }

    public Participante(String n, String e, int edad,
            boolean asistio, int calif, String com) {
        if (edad < 0)
            throw new IllegalArgumentException("Edad negativa");
        this.nombre = n;
        this.email = e;
        this.edad = edad;
        this.asistio = asistio;
        this.calificacion = calif;
        this.comentario = com == null ? "" : com;
    }

    // getters y setters
    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public int getEdad() {
        return edad;
    }

    public boolean isAsistio() {
        return asistio;
    }

    public void setAsistio(boolean b) {
        asistio = b;
    }

    public int getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(int c) {
        calificacion = c;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String c) {
        comentario = c;
    }

    @Override
    public String toString() {
        String txt = nombre + " (" + edad + " años, " + email + ")";
        txt += asistio ? " [✔]" : " [✖]";
        if (calificacion > 0)
            txt += " ★" + calificacion;
        return txt;
    }
}
