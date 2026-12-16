package main.fitness;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class RepositorioFitness {

    private byte[] derivarClave(String clave, byte[] sal)
            throws GeneralSecurityException {

        PBEKeySpec especificacion = new PBEKeySpec(
                clave.toCharArray(), sal, 600000, 256);

        try {
            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } finally {
            especificacion.clearPassword();
        }
    }

    public void inicializar() throws OperacionFitnessException {

        try {
            ConexionBD.crearTablas();

            try (Connection conexion = ConexionBD.conectar()) {

                conexion.setAutoCommit(false);

                registrarUsuarioInicial(conexion, 1, "Genesis Mora",
                        "genesis", "1234", "Usuario");

                registrarUsuarioInicial(conexion, 2,
                        "Administrador FITNESS",
                        "admin", "admin123", "Administrador");

                CatalogoEjercicios inicial = new CatalogoEjercicios();

                DatosIniciales.cargarEjercicios(inicial);

                String consulta = """
                    INSERT OR IGNORE INTO ejercicios
                    (id_ejercicio, nombre, tipo, descripcion, instrucciones)
                    VALUES (?, ?, ?, ?, ?)
                    """;

                try (PreparedStatement sentencia =
                        conexion.prepareStatement(consulta)) {

                    for (Ejercicio ejercicio : inicial.listaEjercicios()) {

                        completarEjercicio(sentencia, ejercicio);
                        sentencia.executeUpdate();
                    }
                }

                conexion.commit();
            }

        } catch (SQLException | GeneralSecurityException e) {

            throw new OperacionFitnessException(
                    "Error al inicializar la base de datos: "
                    + e.getMessage());
        }
    }

    private void registrarUsuarioInicial(Connection conexion, int id,
            String nombre, String usuario, String clave, String rol)
            throws SQLException, GeneralSecurityException {

        byte[] sal = new byte[16];

        new SecureRandom().nextBytes(sal);

        String hash = Base64.getEncoder().encodeToString(
                derivarClave(clave, sal));

        String salTexto = Base64.getEncoder().encodeToString(sal);

        String consulta = """
            INSERT OR IGNORE INTO usuarios
            (id_usuario, nombre, usuario, contrasena_hash, sal, rol)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement sentencia =
                conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, id);
            sentencia.setString(2, nombre);
            sentencia.setString(3, usuario);
            sentencia.setString(4, hash);
            sentencia.setString(5, salTexto);
            sentencia.setString(6, rol);

            sentencia.executeUpdate();
        }
    }

    public Usuario autenticar(String usuario, String clave)
            throws OperacionFitnessException {

        String consulta = "SELECT * FROM usuarios WHERE usuario = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(1, usuario);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (!resultado.next()) {
                    return null;
                }

                byte[] sal = Base64.getDecoder().decode(
                        resultado.getString("sal"));

                byte[] hash = Base64.getDecoder().decode(
                        resultado.getString("contrasena_hash"));

                if (!MessageDigest.isEqual(hash, derivarClave(clave, sal))) {
                    return null;
                }

                int id = resultado.getInt("id_usuario");
                String nombre = resultado.getString("nombre");

                Usuario encontrado;

                if (resultado.getString("rol").equals("Administrador")) {

                    encontrado = new Administrador(
                            id, nombre, usuario, clave);

                } else {

                    encontrado = new Usuario(
                            id, nombre, usuario, clave);
                }

                encontrado.iniciarSesion(usuario, clave);

                return encontrado;
            }

        } catch (SQLException | GeneralSecurityException e) {

            throw new OperacionFitnessException(
                    "Error al verificar las credenciales: "
                    + e.getMessage());
        }
    }

    public CatalogoEjercicios cargarCatalogo()
            throws OperacionFitnessException {

        CatalogoEjercicios catalogo = new CatalogoEjercicios();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(
                     "SELECT * FROM ejercicios ORDER BY id_ejercicio");
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                catalogo.agregarEjercicio(leerEjercicio(resultado));
            }

            return catalogo;

        } catch (SQLException e) {

            throw new OperacionFitnessException(
                    "Error al consultar el catálogo: " + e.getMessage());
        }
    }

    private Ejercicio leerEjercicio(ResultSet resultado)
            throws SQLException, OperacionFitnessException {

        return new Ejercicio(

                resultado.getInt("id_ejercicio"),
                resultado.getString("nombre"),
                resultado.getString("tipo"),
                resultado.getString("descripcion"),
                resultado.getString("instrucciones")
        );
    }

    private void completarEjercicio(PreparedStatement sentencia,
            Ejercicio ejercicio) throws SQLException {

        sentencia.setInt(1, ejercicio.getIdEjercicio());
        sentencia.setString(2, ejercicio.getNombre());
        sentencia.setString(3, ejercicio.getTipo());
        sentencia.setString(4, ejercicio.getDescripcion());
        sentencia.setString(5, ejercicio.getInstrucciones());
    }

    public void registrarEjercicio(Usuario usuario, Ejercicio ejercicio)
            throws OperacionFitnessException {

        if (usuario == null || !usuario.puedeRegistrarEjercicios()) {

            throw new OperacionFitnessException("No tiene permisos.");
        }

        if (ejercicio == null || ejercicio.getIdEjercicio() <= 0) {

            throw new OperacionFitnessException(
                    "ID de ejercicio inválido.");
        }

        String consulta = """
            INSERT INTO ejercicios
            (id_ejercicio, nombre, tipo, descripcion, instrucciones)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            completarEjercicio(sentencia, ejercicio);

            sentencia.executeUpdate();

        } catch (SQLException e) {

            throw new OperacionFitnessException(
                    "No se pudo registrar el ejercicio: " + e.getMessage());
        }
    }

    public GestorRutinas cargarRutinas(int idUsuario)
            throws OperacionFitnessException {

        GestorRutinas gestor = new GestorRutinas();

        String consulta = """
            SELECT r.id_rutina, r.nombre AS nombre_rutina,
                   e.id_ejercicio, e.nombre, e.tipo,
                   e.descripcion, e.instrucciones
            FROM rutinas r
            LEFT JOIN rutina_ejercicio re
                ON r.id_usuario = re.id_usuario
                AND r.id_rutina = re.id_rutina
            LEFT JOIN ejercicios e
                ON re.id_ejercicio = e.id_ejercicio
            WHERE r.id_usuario = ?
            ORDER BY r.id_rutina, e.id_ejercicio
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    int idRutina = resultado.getInt("id_rutina");

                    Rutina rutina = gestor.buscarRutina(idRutina);

                    if (rutina == null) {

                        rutina = gestor.crearRutina(idRutina,
                                resultado.getString("nombre_rutina"));
                    }

                    if (resultado.getObject("id_ejercicio") != null) {

                        rutina.agregarEjercicio(leerEjercicio(resultado));
                    }
                }
            }

            return gestor;

        } catch (SQLException e) {

            throw new OperacionFitnessException(
                    "Error al cargar las rutinas: " + e.getMessage());
        }
    }

    public void crearRutina(int idUsuario, int idRutina, String nombre)
            throws OperacionFitnessException {

        if (idRutina <= 0) {

            throw new OperacionFitnessException(
                    "ID de rutina inválido.");
        }

        Rutina rutina = new Rutina(idRutina, nombre);

        String consulta = "INSERT INTO rutinas "
                + "(id_usuario, id_rutina, nombre) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, rutina.getIdRutina());
            sentencia.setString(3, rutina.getNombreRutina());

            sentencia.executeUpdate();

        } catch (SQLException e) {

            throw new OperacionFitnessException(
                    "No se pudo crear la rutina: " + e.getMessage());
        }
    }

    public void agregarEjercicioRutina(int idUsuario, int idRutina,
            int idEjercicio) throws OperacionFitnessException {

        String consulta = """
            INSERT INTO rutina_ejercicio
            (id_usuario, id_rutina, id_ejercicio)
            VALUES (?, ?, ?)
            """;

        modificarEjercicioRutina(
                consulta, idUsuario, idRutina, idEjercicio);
    }

    public void eliminarEjercicioRutina(int idUsuario, int idRutina,
            int idEjercicio) throws OperacionFitnessException {

        String consulta = """
            DELETE FROM rutina_ejercicio
            WHERE id_usuario = ?
            AND id_rutina = ?
            AND id_ejercicio = ?
            """;

        modificarEjercicioRutina(
                consulta, idUsuario, idRutina, idEjercicio);
    }

    private void modificarEjercicioRutina(String consulta, int idUsuario,
            int idRutina, int idEjercicio)
            throws OperacionFitnessException {

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, idRutina);
            sentencia.setInt(3, idEjercicio);

            if (sentencia.executeUpdate() == 0) {

                throw new OperacionFitnessException(
                        "No se encontró el ejercicio en la rutina.");
            }

        } catch (SQLException e) {

            throw new OperacionFitnessException(
                    "No se pudo modificar la rutina: " + e.getMessage());
        }
    }
}

