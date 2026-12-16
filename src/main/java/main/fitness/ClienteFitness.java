package main.fitness;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ClienteFitness {

    private final String host;
    private final int puerto;

    private Socket socket;
    private DataInputStream entrada;
    private DataOutputStream salida;

    public ClienteFitness() {

        this("127.0.0.1", 5050);
    }

    ClienteFitness(String host, int puerto) {

        this.host = host;
        this.puerto = puerto;
    }

    public void inicializar() throws OperacionFitnessException {

        if (socket != null && !socket.isClosed()) {
            return;
        }

        try {

            socket = new Socket();

            socket.connect(new InetSocketAddress(host, puerto), 5000);
            socket.setSoTimeout(15000);

            entrada = new DataInputStream(socket.getInputStream());

            salida = new DataOutputStream(socket.getOutputStream());

            String mensaje = solicitar("PING", stream -> {},
                    stream -> stream.readUTF());

            System.out.println(mensaje);

        } catch (IOException e) {

            desconectar();

            throw new OperacionFitnessException(
                    "No se pudo conectar al servidor FITNESS. "
                    + "Ejecute ServidorFitness primero.");
        }
    }

    public Usuario autenticar(String usuario, String clave)
            throws OperacionFitnessException {

        inicializar();

        return solicitar("LOGIN", stream -> {

            stream.writeUTF(usuario);
            stream.writeUTF(clave);

        }, stream -> {

            if (!stream.readBoolean()) {

                return null;
            }

            int id = stream.readInt();

            String nombre = stream.readUTF();

            String nombreUsuario = stream.readUTF();

            String rol = stream.readUTF();

            Usuario encontrado;

            if (rol.equals("Administrador")) {

                encontrado = new Administrador(
                        id, nombre, nombreUsuario, clave);

            } else {

                encontrado = new Usuario(
                        id, nombre, nombreUsuario, clave);
            }

            encontrado.iniciarSesion(nombreUsuario, clave);

            return encontrado;
        });
    }

    public void cerrarSesion() throws OperacionFitnessException {

        if (socket != null && !socket.isClosed()) {

            solicitar("LOGOUT", stream -> {}, stream -> null);
        }
    }

    public CatalogoEjercicios cargarCatalogo()
            throws OperacionFitnessException {

        return solicitar("CATALOGO", stream -> {},
                ProtocoloFitness::leerCatalogo);
    }

    public GestorRutinas cargarRutinas()
            throws OperacionFitnessException {

        return solicitar("RUTINAS", stream -> {},
                ProtocoloFitness::leerRutinas);
    }

    public void crearRutina(int idRutina, String nombre)
            throws OperacionFitnessException {

        solicitar("CREAR_RUTINA", stream -> {

            stream.writeInt(idRutina);

            stream.writeUTF(nombre);

        }, stream -> null);
    }

    public void agregarEjercicioRutina(int idRutina, int idEjercicio)
            throws OperacionFitnessException {

        solicitar("AGREGAR_EJERCICIO", stream -> {

            stream.writeInt(idRutina);
            stream.writeInt(idEjercicio);

        }, stream -> null);
    }

    public void eliminarEjercicioRutina(int idRutina, int idEjercicio)
            throws OperacionFitnessException {

        solicitar("ELIMINAR_EJERCICIO", stream -> {

            stream.writeInt(idRutina);
            stream.writeInt(idEjercicio);

        }, stream -> null);
    }

    public void registrarEjercicio(Ejercicio ejercicio)
            throws OperacionFitnessException {

        solicitar("REGISTRAR_EJERCICIO", stream ->
                ProtocoloFitness.escribirEjercicio(stream, ejercicio),
                stream -> null);
    }

    private <T> T solicitar(String operacion, Escritura escritura,
            Lectura<T> lectura) throws OperacionFitnessException {

        if (socket == null || socket.isClosed()) {

            throw new OperacionFitnessException(
                    "No hay conexión con el servidor. "
                    + "Inicie sesión nuevamente.");
        }

        try {

            salida.writeUTF(operacion);

            escritura.escribir(salida);

            salida.flush();

            boolean correcta = entrada.readBoolean();

            if (!correcta) {

                throw new OperacionFitnessException(entrada.readUTF());
            }

            return lectura.leer(entrada);

        } catch (IOException e) {

            desconectar();

            throw new OperacionFitnessException(
                    "Se perdió la comunicación con el servidor: "
                    + e.getMessage());
        }
    }

    public void desconectar() {

        if (socket != null) {

            try {

                socket.close();

            } catch (IOException e) {

                System.err.println("Error al cerrar la conexión.");
            }
        }

        socket = null;

        entrada = null;

        salida = null;
    }

    @FunctionalInterface
    private interface Escritura {

        void escribir(DataOutputStream stream) throws IOException;
    }

    @FunctionalInterface
    private interface Lectura<T> {

        T leer(DataInputStream stream)
                throws IOException, OperacionFitnessException;
    }
}
