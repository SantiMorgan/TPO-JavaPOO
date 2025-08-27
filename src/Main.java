import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

//junto con las clases en la carpeta src, deje un archivo README.md que explica el funcionamiento del programa y la estructura de las clases.

public class Main {

    public static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FMT_FECHAHORA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static void main(String[] args) {
        Agenda agenda = new Agenda();
        agenda.cargarDesdeArchivo("eventos.txt");

        javax.swing.SwingUtilities.invokeLater(
                () -> new VentanaPrincipal(agenda).setVisible(true));
    }

    // validaciones y exeepciones
    public static void validarNoVacio(String txt, String campo) throws Exception {
        if (txt == null || txt.trim().isEmpty())
            throw new Exception("Campo '" + campo + "' vacío.");
    }

    public static void validarEmail(String email) throws Exception {
        if (email == null || !email.contains("@"))
            throw new Exception("Email inválido.");
    }

    public static int parseIntSeguro(String n) {
        return Integer.parseInt(n.trim());
    }

    public static LocalDateTime parsearFechaHora(String f, String h) throws Exception {
        try {
            LocalDate fecha = LocalDate.parse(f.trim(), FMT_FECHA);
            LocalTime hora = LocalTime.parse(h.trim(), FMT_HORA);
            return LocalDateTime.of(fecha, hora);
        } catch (Exception ex) {
            throw new Exception("Formato de fecha u hora inválido.");
        }
    }
}
