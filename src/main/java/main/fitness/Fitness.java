package main.fitness;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JFileChooser;

import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;

public class Fitness extends JFrame {

    private CatalogoEjercicios catalogo;
    private GestorRutinas gestor;
    private ArrayList<Usuario> usuarios;

    private Usuario usuarioActual;

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;

    private JComboBox<String> cmbCategoria;
    private JTextArea txtEjercicios;
    private JButton btnBuscar;
    private JButton btnVerDetalle;
    private JButton btnRegresar;

    private JTextField txtIdRutina;
    private JTextField txtNombreRutina;
    private JTextArea txtRutinas;

    private JButton btnCrearRutina;
    private JButton btnAgregarEjercicio;
    private JButton btnEliminarEjercicio;
    private JButton btnVerRutina;
    private JButton btnExportarRutina;

    public Fitness() throws OperacionFitnessException {

        catalogo = new CatalogoEjercicios();
        gestor = new GestorRutinas();
        usuarios = new ArrayList<>();

        DatosIniciales.cargarEjercicios(catalogo);

        setTitle("FITNESS - Sistema de Gimnasio");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cargarUsuarios();
        mostrarLogin();
    }

    private void cargarUsuarios() {

        Usuario usuario1 = new Usuario(
                1,
                "Genesis Mora",
                "genesis",
                "1234"
        );

        Administrador administrador1 = new Administrador(
                2,
                "Administrador FITNESS",
                "admin",
                "admin123"
        );

        usuarios.add(usuario1);
        usuarios.add(administrador1);
    }

    private void mostrarLogin() {

        getContentPane().removeAll();

        setSize(500, 350);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 10, 10));

        JLabel lblTitulo = new JLabel(
                "Bienvenido a FITNESS",
                JLabel.CENTER
        );

        txtUsuario = new JTextField();
        txtContrasena = new JPasswordField();

        btnIngresar = new JButton("Iniciar sesión");

        panel.add(lblTitulo);
        panel.add(txtUsuario);
        panel.add(txtContrasena);
        panel.add(btnIngresar);

        add(panel);

        btnIngresar.addActionListener(e -> iniciarSesion());

        revalidate();
        repaint();
    }

    private void iniciarSesion() {

        String nombreUsuario = txtUsuario.getText().trim();

        String contrasena = new String(
                txtContrasena.getPassword()
        );

        for (Usuario usuario : usuarios) {

            if (usuario.iniciarSesion(
                    nombreUsuario, contrasena)) {

                usuarioActual = usuario;

                JOptionPane.showMessageDialog(
                        this,
                        "Bienvenido, " + usuario.getNombre()
                );

                mostrarPrincipal();
                return;
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "Usuario o contraseña incorrectos."
        );
    }

    private void mostrarPrincipal() {

        getContentPane().removeAll();

        setSize(500, 350);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 1, 10, 10));

        JLabel lblBienvenida = new JLabel(
                "Hola, " + usuarioActual.getNombre(),
                JLabel.CENTER
        );

        JLabel lblRol = new JLabel(
                "Rol: " + usuarioActual.obtenerRol(),
                JLabel.CENTER
        );

        JButton btnCatalogo = new JButton(
                "Ver catálogo de ejercicios"
        );

        JButton btnRutinas = new JButton("Mis rutinas");

        JButton btnAdministrador = new JButton(
                "Registrar nuevo ejercicio"
        );

        JButton btnSalir = new JButton("Cerrar sesión");

        panel.add(lblBienvenida);
        panel.add(lblRol);
        panel.add(btnCatalogo);
        panel.add(btnRutinas);

        if (usuarioActual.puedeRegistrarEjercicios()) {
            panel.add(btnAdministrador);
        }

        panel.add(btnSalir);

        add(panel);

        btnCatalogo.addActionListener(
                e -> mostrarCatalogo()
        );

        btnRutinas.addActionListener(
                e -> mostrarRutinas()
        );

        btnAdministrador.addActionListener(
                e -> registrarEjercicio()
        );

        btnSalir.addActionListener(e -> {

            usuarioActual.cerrarSesion();
            usuarioActual = null;

            mostrarLogin();
        });

        revalidate();
        repaint();
    }

    private void mostrarCatalogo() {

        getContentPane().removeAll();

        setSize(650, 550);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 1, 10, 10));

        JLabel lblTitulo = new JLabel(
                "CATÁLOGO DE EJERCICIOS",
                JLabel.CENTER
        );

        cmbCategoria = new JComboBox<>();

        cmbCategoria.addItem("Todas");
        cmbCategoria.addItem("Piernas");
        cmbCategoria.addItem("Pecho");
        cmbCategoria.addItem("Brazos");
        cmbCategoria.addItem("Espalda");
        cmbCategoria.addItem("Core");

        btnBuscar = new JButton("Buscar ejercicios");

        txtEjercicios = new JTextArea();
        txtEjercicios.setEditable(false);

        JScrollPane scrollEjercicios = new JScrollPane(
                txtEjercicios
        );

        btnVerDetalle = new JButton(
                "Ver detalle de ejercicio"
        );

        btnRegresar = new JButton("Regresar al menú");

        panel.add(lblTitulo);
        panel.add(cmbCategoria);
        panel.add(btnBuscar);
        panel.add(scrollEjercicios);
        panel.add(btnVerDetalle);
        panel.add(btnRegresar);

        add(panel);

        btnBuscar.addActionListener(
                e -> filtrarEjercicios()
        );

        btnVerDetalle.addActionListener(
                e -> consultarEjercicio()
        );

        btnRegresar.addActionListener(
                e -> mostrarPrincipal()
        );

        filtrarEjercicios();

        revalidate();
        repaint();
    }

    private void filtrarEjercicios() {

        String categoria = cmbCategoria
                .getSelectedItem().toString();

        ArrayList<Ejercicio> resultados;

        if (categoria.equals("Todas")) {

            resultados = catalogo.listaEjercicios();

        } else {

            resultados = catalogo.buscarPorTipo(categoria);
        }

        txtEjercicios.setText("");

        if (resultados.isEmpty()) {

            txtEjercicios.setText(
                    "No se encontraron ejercicios."
            );

        } else {

            for (Ejercicio ejercicio : resultados) {

                txtEjercicios.append(
                        ejercicio.getIdEjercicio()
                        + " - " + ejercicio.getNombre()
                        + " (" + ejercicio.getTipo() + ")\n"
                );
            }
        }
    }

    private void consultarEjercicio() {

        String entrada = JOptionPane.showInputDialog(
                this,
                "Ingrese el ID del ejercicio:"
        );

        if (entrada == null) {
            return;
        }

        try {

            int idEjercicio = Integer.parseInt(
                    entrada.trim()
            );

            Ejercicio ejercicio = catalogo.buscarEjercicio(
                    idEjercicio
            );

            if (ejercicio == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró el ejercicio."
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    ejercicio.mostrarInformación(),
                    "Detalle del ejercicio",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar un número válido."
            );
        }
    }

    private void mostrarRutinas() {

        getContentPane().removeAll();

        setSize(650, 650);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(12, 1, 10, 10));

        JLabel lblTitulo = new JLabel(
                "MIS RUTINAS",
                JLabel.CENTER
        );

        JLabel lblId = new JLabel("ID de la rutina:");

        txtIdRutina = new JTextField();

        JLabel lblNombre = new JLabel(
                "Nombre de la rutina:"
        );

        txtNombreRutina = new JTextField();

        btnCrearRutina = new JButton("Crear rutina");

        txtRutinas = new JTextArea();
        txtRutinas.setEditable(false);

        JScrollPane scrollRutinas = new JScrollPane(
                txtRutinas
        );

        btnAgregarEjercicio = new JButton(
                "Agregar ejercicio"
        );

        btnEliminarEjercicio = new JButton(
                "Eliminar ejercicio"
        );

        btnVerRutina = new JButton("Consultar rutina");

        btnExportarRutina = new JButton(
                "Exportar rutina a TXT"
        );

        JButton btnVolver = new JButton(
                "Regresar al menú"
        );

        panel.add(lblTitulo);
        panel.add(lblId);
        panel.add(txtIdRutina);
        panel.add(lblNombre);
        panel.add(txtNombreRutina);
        panel.add(btnCrearRutina);
        panel.add(scrollRutinas);
        panel.add(btnAgregarEjercicio);
        panel.add(btnEliminarEjercicio);
        panel.add(btnVerRutina);
        panel.add(btnExportarRutina);
        panel.add(btnVolver);

        add(panel);

        btnCrearRutina.addActionListener(
                e -> crearRutina()
        );

        btnAgregarEjercicio.addActionListener(
                e -> agregarEjercicioRutina()
        );

        btnEliminarEjercicio.addActionListener(
                e -> eliminarEjercicioRutina()
        );

        btnVerRutina.addActionListener(
                e -> consultarRutina()
        );

        btnExportarRutina.addActionListener(
                e -> exportarRutina()
        );

        btnVolver.addActionListener(
                e -> mostrarPrincipal()
        );

        actualizarListaRutinas();

        revalidate();
        repaint();
    }

    private void crearRutina() {

        try {

            int idRutina = Integer.parseInt(
                    txtIdRutina.getText().trim()
            );

            String nombre = txtNombreRutina
                    .getText().trim();

            gestor.crearRutina(idRutina, nombre);

            JOptionPane.showMessageDialog(
                    this,
                    "Rutina creada correctamente."
            );

            txtIdRutina.setText("");
            txtNombreRutina.setText("");

            actualizarListaRutinas();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar un ID numérico válido."
            );

        } catch (OperacionFitnessException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    private void actualizarListaRutinas() {

        txtRutinas.setText("");

        ArrayList<Rutina> rutinas = gestor.listarRutinas();

        if (rutinas.isEmpty()) {

            txtRutinas.setText(
                    "No hay rutinas registradas."
            );

            return;
        }

        for (Rutina rutina : rutinas) {

            txtRutinas.append(
                    "ID: " + rutina.getIdRutina()
                    + " - " + rutina.getNombreRutina()
                    + "\n"
            );
        }
    }

    private void agregarEjercicioRutina() {

        try {

            String entradaRutina = JOptionPane.showInputDialog(
                    this,
                    "Ingrese el ID de la rutina:"
            );

            if (entradaRutina == null) {
                return;
            }

            int idRutina = Integer.parseInt(
                    entradaRutina.trim()
            );

            Rutina rutina = gestor.buscarRutina(idRutina);

            if (rutina == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró la rutina."
                );

                return;
            }

            String entradaEjercicio = JOptionPane.showInputDialog(
                    this,
                    "Ingrese el ID del ejercicio:\n\n"
                    + catalogo.mostrarCatalogo()
            );

            if (entradaEjercicio == null) {
                return;
            }

            int idEjercicio = Integer.parseInt(
                    entradaEjercicio.trim()
            );

            Ejercicio ejercicio = catalogo.buscarEjercicio(
                    idEjercicio
            );

            rutina.agregarEjercicio(ejercicio);

            JOptionPane.showMessageDialog(
                    this,
                    "Ejercicio agregado correctamente."
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar identificadores numéricos."
            );

        } catch (OperacionFitnessException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    private void eliminarEjercicioRutina() {

        try {

            String entradaRutina = JOptionPane.showInputDialog(
                    this,
                    "Ingrese el ID de la rutina:"
            );

            if (entradaRutina == null) {
                return;
            }

            int idRutina = Integer.parseInt(
                    entradaRutina.trim()
            );

            Rutina rutina = gestor.buscarRutina(idRutina);

            if (rutina == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró la rutina."
                );

                return;
            }

            String entradaEjercicio = JOptionPane.showInputDialog(
                    this,
                    rutina.mostrarRutina()
                    + "\nIngrese el ID del ejercicio a eliminar:"
            );

            if (entradaEjercicio == null) {
                return;
            }

            int idEjercicio = Integer.parseInt(
                    entradaEjercicio.trim()
            );

            rutina.eliminarEjercicio(idEjercicio);

            JOptionPane.showMessageDialog(
                    this,
                    "Ejercicio eliminado correctamente."
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar identificadores numéricos."
            );

        } catch (OperacionFitnessException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    private void consultarRutina() {

        String entrada = JOptionPane.showInputDialog(
                this,
                "Ingrese el ID de la rutina:"
        );

        if (entrada == null) {
            return;
        }

        try {

            int idRutina = Integer.parseInt(
                    entrada.trim()
            );

            Rutina rutina = gestor.buscarRutina(idRutina);

            if (rutina == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró la rutina."
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    rutina.mostrarRutina(),
                    "Detalle de la rutina",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar un ID numérico válido."
            );
        }
    }

    private void exportarRutina() {

        String entrada = JOptionPane.showInputDialog(
                this,
                "Ingrese el ID de la rutina que desea exportar:"
        );

        if (entrada == null) {
            return;
        }

        try {

            int idRutina = Integer.parseInt(
                    entrada.trim()
            );

            Rutina rutina = gestor.buscarRutina(idRutina);

            if (rutina == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró la rutina."
                );

                return;
            }

            JFileChooser selector = new JFileChooser();

            selector.setSelectedFile(
                    new File("rutina_" + idRutina + ".txt")
            );

            int resultado = selector.showSaveDialog(this);

            if (resultado != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File archivo = selector.getSelectedFile();

            if (!archivo.getName().toLowerCase().endsWith(".txt")) {

                archivo = new File(
                        archivo.getAbsolutePath() + ".txt"
                );
            }

            if (archivo.exists()) {

                int confirmar = JOptionPane.showConfirmDialog(
                        this,
                        "El archivo ya existe. ¿Desea reemplazarlo?",
                        "Confirmar exportación",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmar != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            gestor.exportarRutina(
                    idRutina,
                    archivo.getAbsolutePath()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Rutina exportada correctamente.\n"
                    + archivo.getAbsolutePath()
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar un ID numérico válido."
            );

        } catch (OperacionFitnessException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    private void registrarEjercicio() {

        if (usuarioActual == null
                || !usuarioActual.puedeRegistrarEjercicios()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No tiene permisos para registrar ejercicios."
            );

            return;
        }

        try {

            String entradaId = JOptionPane.showInputDialog(
                    this,
                    "Ingrese el ID del nuevo ejercicio:"
            );

            if (entradaId == null) {
                return;
            }

            int idEjercicio = Integer.parseInt(
                    entradaId.trim()
            );

            if (catalogo.buscarEjercicio(idEjercicio) != null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Ya existe un ejercicio con ese ID."
                );

                return;
            }

            String nombre = JOptionPane.showInputDialog(
                    this,
                    "Ingrese el nombre del ejercicio:"
            );

            if (nombre == null) {
                return;
            }

            String[] categorias = {
                "Piernas",
                "Pecho",
                "Brazos",
                "Espalda",
                "Core"
            };

            String tipo = (String) JOptionPane.showInputDialog(
                    this,
                    "Seleccione la categoría:",
                    "Categoría",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    categorias,
                    categorias[0]
            );

            if (tipo == null) {
                return;
            }

            String descripcion = JOptionPane.showInputDialog(
                    this,
                    "Ingrese la descripción del ejercicio:"
            );

            if (descripcion == null) {
                return;
            }

            String instrucciones = JOptionPane.showInputDialog(
                    this,
                    "Ingrese las instrucciones del ejercicio:"
            );

            if (instrucciones == null) {
                return;
            }

            Ejercicio nuevoEjercicio = new Ejercicio(
                    idEjercicio,
                    nombre,
                    tipo,
                    descripcion,
                    instrucciones
            );

            catalogo.agregarEjercicio(nuevoEjercicio);

            JOptionPane.showMessageDialog(
                    this,
                    "Ejercicio registrado correctamente."
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar un ID numérico válido."
            );

        } catch (OperacionFitnessException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                Fitness app = new Fitness();

                app.setVisible(true);

            } catch (OperacionFitnessException e) {

                JOptionPane.showMessageDialog(
                        null,
                        "Error al iniciar FITNESS: "
                        + e.getMessage()
                );
            }
        });
    }
}