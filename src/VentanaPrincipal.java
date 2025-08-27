import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;

public class VentanaPrincipal extends JFrame {

    private final Agenda agenda;

    public VentanaPrincipal(Agenda agenda) {
        super("Gestión de Eventos");
        this.agenda = agenda;

        setSize(700, 550);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                agenda.guardarEnArchivo("eventos.txt");
                dispose();
            }
        });

        JButton b1 = new JButton("Gestión de Eventos");
        JButton b2 = new JButton("Gestión de Asistentes");
        JButton b3 = new JButton("Gestión de Recursos");
        JButton b4 = new JButton("Informes de participación");

        b1.addActionListener(e -> dialogoEventos());
        b2.addActionListener(e -> dialogoAsistentes());
        b3.addActionListener(e -> dialogoRecursos());
        b4.addActionListener(e -> dialogoInformes());

        add(b1);
        add(b2);
        add(b3);
        add(b4);
    }

    // eventos
    private void dialogoEventos() {
        String[] op = { "Ver", "Crear", "Modificar", "Eliminar" };
        int i = JOptionPane.showOptionDialog(this, "Seleccione acción", "Eventos",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, op, op[0]);
        switch (i) {
            case 0:
                listaEventos();
                break;
            case 1:
                formularioEvento(null);
                break;
            case 2:
                seleccionarEvento("Modificar");
                break;
            case 3:
                seleccionarEvento("Eliminar");
                break;
        }
    }

    private void listaEventos() {
        StringBuilder sb = new StringBuilder();
        sb.append("PRÓXIMOS EVENTOS:\n\n");
        agenda.obtenerEventosFuturos().forEach(e -> sb.append(e).append('\n'));
        sb.append("\nEVENTOS PASADOS:\n\n");
        agenda.obtenerEventosPasados().forEach(e -> sb.append(e).append('\n'));
        JOptionPane.showMessageDialog(this,
                sb.length() == 0 ? "No hay eventos." : sb.toString());
    }

    private void seleccionarEvento(String accion) {
        String idT = JOptionPane.showInputDialog(this,
                "ID del evento a " + accion.toLowerCase() + ":");
        if (idT == null)
            return;
        try {
            int id = Main.parseIntSeguro(idT);
            Evento ev = agenda.buscarEvento(id);
            if (ev == null) {
                JOptionPane.showMessageDialog(this, "Evento no encontrado.");
                return;
            }
            if ("Modificar".equals(accion))
                formularioEvento(ev);
            else {
                agenda.eliminarEvento(id);
                JOptionPane.showMessageDialog(this, "Evento eliminado.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        }
    }

    private void formularioEvento(Evento editar) {
        JTextField tTit = new JTextField(20);
        JTextField tF = new JTextField(10);
        JTextField tH = new JTextField(5);
        JTextField tUb = new JTextField(20);
        JTextArea tDe = new JTextArea(3, 20);
        if (editar != null) {
            tTit.setText(editar.getTitulo());
            tF.setText(editar.getFechaHora().format(Main.FMT_FECHA));
            tH.setText(editar.getFechaHora().format(Main.FMT_HORA));
            tUb.setText(editar.getUbicacion());
            tDe.setText(editar.getDescripcion());
        }
        JPanel p = new JPanel(new GridLayout(5, 2, 4, 4));
        p.add(new JLabel("Título:"));
        p.add(tTit);
        p.add(new JLabel("Fecha (dd-MM-yyyy):"));
        p.add(tF);
        p.add(new JLabel("Hora  (HH:mm):"));
        p.add(tH);
        p.add(new JLabel("Ubicación:"));
        p.add(tUb);
        p.add(new JLabel("Descripción:"));
        p.add(new JScrollPane(tDe));

        if (JOptionPane.showConfirmDialog(this, p, (editar == null ? "Crear" : "Modificar") + " Evento",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Main.validarNoVacio(tTit.getText(), "Título");
                LocalDateTime fh = Main.parsearFechaHora(tF.getText(), tH.getText());
                if (editar == null) {
                    if (fh.isBefore(LocalDateTime.now()))
                        throw new Exception("No se puede crear un evento en el pasado.");
                    agenda.crearEvento(tTit.getText().trim(), fh,
                            tUb.getText().trim(), tDe.getText().trim());
                } else {
                    agenda.modificarEvento(editar.getId(), tTit.getText().trim(), fh,
                            tUb.getText().trim(), tDe.getText().trim());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // asistentes
    private void dialogoAsistentes() {
        String idT = JOptionPane.showInputDialog(this, "ID del evento:");
        if (idT == null)
            return;
        Evento ev = agenda.buscarEvento(Main.parseIntSeguro(idT));
        if (ev == null) {
            JOptionPane.showMessageDialog(this, "Evento no encontrado.");
            return;
        }

        String[] op = { "Ver", "Crear", "Marcar asistencia", "Eliminar" };
        int i = JOptionPane.showOptionDialog(this, "Evento: " + ev.getTitulo(),
                "Asistentes", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, op, op[0]);
        switch (i) {
            case 0:
                StringBuilder sb = new StringBuilder("ASISTENTES:\n\n");
                ev.getParticipantes().forEach(a -> sb.append(a).append('\n'));
                JOptionPane.showMessageDialog(this,
                        sb.length() == 0 ? "No hay asistentes." : sb.toString());
                break;
            case 1:
                nuevoAsistente(ev);
                break;
            case 2:
                marcarAsistencia(ev);
                break;
            case 3:
                String em = JOptionPane.showInputDialog(this, "Email a eliminar:");
                if (em != null && !em.trim().isEmpty())
                    agenda.eliminarAsistente(ev.getId(), em.trim());
                break;
        }
    }

    private void nuevoAsistente(Evento ev) {
        JTextField n = new JTextField(15), e = new JTextField(15), ed = new JTextField(5);
        JPanel p = new JPanel(new GridLayout(3, 2, 4, 4));
        p.add(new JLabel("Nombre:"));
        p.add(n);
        p.add(new JLabel("Email:"));
        p.add(e);
        p.add(new JLabel("Edad:"));
        p.add(ed);
        if (JOptionPane.showConfirmDialog(this, p, "Nuevo Asistente",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Main.validarNoVacio(n.getText(), "Nombre");
                Main.validarEmail(e.getText());
                int edad = Main.parseIntSeguro(ed.getText());
                if (edad < 0)
                    throw new Exception("Edad negativa");
                agenda.agregarAsistente(ev.getId(),
                        new Participante(n.getText().trim(), e.getText().trim(), edad));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void marcarAsistencia(Evento ev) {
        String em = JOptionPane.showInputDialog(this, "Email del asistente:");
        if (em == null || em.trim().isEmpty())
            return;
        Participante p = ev.getParticipantes().stream()
                .filter(a -> a.getEmail().equalsIgnoreCase(em.trim()))
                .findFirst().orElse(null);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Asistente no encontrado.");
            return;
        }

        JCheckBox chk = new JCheckBox("Asistió", p.isAsistio());
        Integer[] est = { 0, 1, 2, 3, 4, 5 };
        JComboBox<Integer> cal = new JComboBox<>(est);
        cal.setSelectedItem(p.getCalificacion());
        JTextArea cmt = new JTextArea(3, 20);
        cmt.setText(p.getComentario());

        JPanel pan = new JPanel(new GridLayout(4, 2, 4, 4));
        pan.add(new JLabel("Presencia:"));
        pan.add(chk);
        pan.add(new JLabel("Calificación (0-5):"));
        pan.add(cal);
        pan.add(new JLabel("Comentario:"));
        pan.add(new JScrollPane(cmt));

        if (JOptionPane.showConfirmDialog(this, pan, "Actualizar asistencia",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            p.setAsistio(chk.isSelected());
            p.setCalificacion((Integer) cal.getSelectedItem());
            p.setComentario(cmt.getText().trim());
        }
    }

    // recursos
    private void dialogoRecursos() {
        String idT = JOptionPane.showInputDialog(this, "ID del evento:");
        if (idT == null)
            return;
        Evento ev = agenda.buscarEvento(Main.parseIntSeguro(idT));
        if (ev == null) {
            JOptionPane.showMessageDialog(this, "Evento no encontrado.");
            return;
        }

        String[] op = { "Ver", "Crear", "Eliminar" };
        int i = JOptionPane.showOptionDialog(this, "Evento: " + ev.getTitulo(),
                "Recursos", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, op, op[0]);
        if (i == 0) {
            StringBuilder sb = new StringBuilder("RECURSOS:\n\n");
            ev.getRecursos().forEach(r -> sb.append(r).append('\n'));
            JOptionPane.showMessageDialog(this,
                    sb.length() == 0 ? "No hay recursos." : sb.toString());
        } else if (i == 1) {
            JTextField t = new JTextField(12), d = new JTextField(18);
            JPanel pan = new JPanel(new GridLayout(2, 2, 4, 4));
            pan.add(new JLabel("Tipo:"));
            pan.add(t);
            pan.add(new JLabel("Descripción:"));
            pan.add(d);
            if (JOptionPane.showConfirmDialog(this, pan, "Nuevo Recurso",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    Main.validarNoVacio(t.getText(), "Tipo");
                    Main.validarNoVacio(d.getText(), "Descripción");
                    agenda.agregarRecurso(ev.getId(),
                            new Recurso(t.getText().trim(), d.getText().trim()));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (i == 2) {
            String tipo = JOptionPane.showInputDialog(this, "Tipo de recurso a quitar:");
            if (tipo != null && !tipo.trim().isEmpty())
                agenda.eliminarRecurso(ev.getId(), tipo.trim());
        }
    }

    // informes
    private void dialogoInformes() {
        if (agenda.obtenerTodosLosEventos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay eventos cargados.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#0.0");

        for (Evento ev : agenda.obtenerTodosLosEventos()) {
            double pct = agenda.porcentajeAsistencia(ev.getId());
            double avg = agenda.calificacionPromedio(ev.getId());

            sb.append(ev.getId()).append(". ").append(ev.getTitulo())
                    .append(" - ").append(df.format(pct)).append("% asistencia");

            if (avg > 0) {
                sb.append(" - promedio ").append(df.format(avg)).append(" / 5");
            }
            sb.append('\n');
        }

        JOptionPane.showMessageDialog(this, sb.toString(),
                "Informe de participación", JOptionPane.INFORMATION_MESSAGE);
    }
}
