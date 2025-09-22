import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// ==================== MODELO ====================
class Tarea {
    private final int id;
    private final String nombre;
    private boolean completada;

    public Tarea(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.completada = false;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    @Override
    public String toString() {
        return id + " - " + nombre + (completada ? " ✅" : "");
    }
}

class GestorTareas {
    private final java.util.List<Tarea> tareas;
    private int contadorId = 1;

    public GestorTareas() {
        tareas = new ArrayList<>();
    }

    public void agregarTarea(String nombre) {
        tareas.add(new Tarea(contadorId++, nombre));
    }

    public void eliminarTarea(int id) {
        tareas.removeIf(t -> t.getId() == id);
    }

    public java.util.List<Tarea> listarTareas() {
        return tareas;
    }
}

// ==================== VISTA ====================
class VistaTareas extends JFrame {
    JTextField campoNombre;
    JButton btnAgregar, btnEliminar;
    DefaultListModel<String> modeloLista;
    JList<String> listaTareas;

    public VistaTareas() {
        setTitle("Gestión de Tareas");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel superior para agregar tareas
        JPanel panelSuperior = new JPanel();
        campoNombre = new JTextField(15);
        btnAgregar = new JButton("Agregar");
        panelSuperior.add(campoNombre);
        panelSuperior.add(btnAgregar);

        // Lista de tareas
        modeloLista = new DefaultListModel<>();
        listaTareas = new JList<>(modeloLista);
        JScrollPane scrollPane = new JScrollPane(listaTareas);

        // Panel inferior para eliminar
        JPanel panelInferior = new JPanel();
        btnEliminar = new JButton("Eliminar");
        panelInferior.add(btnEliminar);

        // Añadir todo a la ventana
        add(panelSuperior, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        setVisible(true);
    }
}

// ==================== CONTROLADOR ====================
record ControladorTareas(GestorTareas modelo, VistaTareas vista) {
    ControladorTareas(GestorTareas modelo, VistaTareas vista) {
        this.modelo = modelo;
        this.vista = vista;

        // Evento de agregar
        vista.btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nombre = vista.campoNombre.getText().trim();
                if (!nombre.isEmpty()) {
                    modelo.agregarTarea(nombre);
                    actualizarLista();
                    vista.campoNombre.setText("");
                }
            }
        });

        // Evento de eliminar
        vista.btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int indice = vista.listaTareas.getSelectedIndex();
                if (indice != -1) {
                    int id = modelo.listarTareas().get(indice).getId();
                    modelo.eliminarTarea(id);
                    actualizarLista();
                }
            }
        });

        actualizarLista();
    }

    private void actualizarLista() {
        vista.modeloLista.clear();
        for (Tarea tarea : modelo.listarTareas()) {
            vista.modeloLista.addElement(tarea.toString());
        }
    }
}

// ==================== MAIN ====================
class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestorTareas modelo = new GestorTareas();
            VistaTareas vista = new VistaTareas();
            new ControladorTareas(modelo, vista);
        });
    }
}
