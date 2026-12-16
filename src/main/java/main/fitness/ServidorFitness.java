package main.fitness;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorFitness {
    

    public static final int PUERTO = 5050;

    public static void main(String[] args) {

        RepositorioFitness repositorio = new RepositorioFitness();

        try {

            repositorio.inicializar();

            iniciar(repositorio);

        } catch (IOException | OperacionFitnessException e) {

            System.err.println(
                    "Error en el servidor: " + e.getMessage());
        }
    }

    private static void iniciar(RepositorioFitness repositorio)
            throws IOException {

        try (ServerSocket servidor = new ServerSocket(
                PUERTO, 50, InetAddress.getByName("127.0.0.1"))) {

            System.out.println("Servidor FITNESS iniciado.");

            System.out.println("Escuchando en 127.0.0.1:" + PUERTO);

            while (true) {

                Socket cliente = servidor.accept();

                Thread hilo = new Thread(
                        () -> atender(cliente, repositorio));

                hilo.start();
            }
        }
    }

    static void atender(Socket cliente,
            RepositorioFitness repositorio) {

        String direccion = cliente.getRemoteSocketAddress().toString();

        System.out.println("Cliente conectado: " + direccion);

        Sesion sesion = new Sesion();

        try (Socket conexion = cliente;
             DataInputStream entrada = new DataInputStream(
                     conexion.getInputStream());
             DataOutputStream salida = new DataOutputStream(
                     conexion.getOutputStream())) {

            while (true) {

                String operacion = entrada.readUTF();

                System.out.println(
                        "Solicitud recibida: " + operacion);

                try {

                    ByteArrayOutputStream bytes =
                            new ByteArrayOutputStream();

                    try (DataOutputStream respuesta =
                            new DataOutputStream(bytes)) {

                        procesar(operacion, entrada, respuesta,
                                sesion, repositorio);
                    }

                    salida.writeBoolean(true);

                    salida.write(bytes.toByteArray());

                } catch (OperacionFitnessException e) {

                    salida.writeBoolean(false);

                    salida.writeUTF(e.getMessage());
                }

                salida.flush();
            }

        } catch (EOFException e) {

            System.out.println("El cliente cerró la conexión.");

        } catch (IOException e) {

            System.err.println(
                    "Comunicación interrumpida: " + e.getMessage());

        } finally {

            sesion.cerrar();

            System.out.println("Cliente desconectado: " + direccion);
        }
    }

    private static void procesar(String operacion,
            DataInputStream entrada,
            DataOutputStream respuesta,
            Sesion sesion,
            RepositorioFitness repositorio)
            throws IOException, OperacionFitnessException {

        switch (operacion) {

            case "PING" -> {

                respuesta.writeUTF("Servidor FITNESS disponible");
            }

            case "LOGIN" -> {

                String nombreUsuario = entrada.readUTF();

                String clave = entrada.readUTF();

                sesion.cerrar();

                Usuario usuario = repositorio.autenticar(
                        nombreUsuario, clave);

                sesion.usuario = usuario;

                respuesta.writeBoolean(usuario != null);

                if (usuario != null) {

                    respuesta.writeInt(usuario.getIdUsuario());
                    respuesta.writeUTF(usuario.getNombre());
                    respuesta.writeUTF(usuario.getUsuario());
                    respuesta.writeUTF(usuario.obtenerRol());
                }
            }

            case "LOGOUT" -> {

                sesion.cerrar();
            }

            case "CATALOGO" -> {

                sesion.verificar();

                ProtocoloFitness.escribirCatalogo(
                        respuesta, repositorio.cargarCatalogo());
            }

            case "RUTINAS" -> {

                int idUsuario = sesion.verificar().getIdUsuario();

                ProtocoloFitness.escribirRutinas(
                        respuesta, repositorio.cargarRutinas(idUsuario));
            }

            case "CREAR_RUTINA" -> {

                int idRutina = entrada.readInt();

                String nombre = entrada.readUTF();

                int idUsuario = sesion.verificar().getIdUsuario();

                repositorio.crearRutina(idUsuario, idRutina, nombre);
            }

            case "AGREGAR_EJERCICIO" -> {

                int idRutina = entrada.readInt();

                int idEjercicio = entrada.readInt();

                int idUsuario = sesion.verificar().getIdUsuario();

                repositorio.agregarEjercicioRutina(
                        idUsuario, idRutina, idEjercicio);
            }

            case "ELIMINAR_EJERCICIO" -> {

                int idRutina = entrada.readInt();

                int idEjercicio = entrada.readInt();

                int idUsuario = sesion.verificar().getIdUsuario();

                repositorio.eliminarEjercicioRutina(
                        idUsuario, idRutina, idEjercicio);
            }

            case "REGISTRAR_EJERCICIO" -> {

                Ejercicio ejercicio =
                        ProtocoloFitness.leerEjercicio(entrada);

                Usuario usuario = sesion.verificar();

                if (!usuario.puedeRegistrarEjercicios()) {

                    throw new OperacionFitnessException(
                            "El usuario no tiene permisos de administrador.");
                }

                repositorio.registrarEjercicio(usuario, ejercicio);
            }

            default -> throw new IOException("Operación desconocida.");
        }
    }

    private static class Sesion {

        private Usuario usuario;

        private Usuario verificar() throws OperacionFitnessException {

            if (usuario == null || !usuario.isSesionActiva()) {

                throw new OperacionFitnessException(
                        "Debe iniciar sesión.");
            }

            return usuario;
        }

        private void cerrar() {

            if (usuario != null) {

                usuario.cerrarSesion();

                usuario = null;
            }
        }
    }
}
