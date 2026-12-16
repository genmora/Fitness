package main.fitness;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;

public class ProtocoloFitness {

    static void escribirEjercicio(DataOutputStream salida,
            Ejercicio ejercicio) throws IOException {

        salida.writeInt(ejercicio.getIdEjercicio());
        salida.writeUTF(texto(ejercicio.getNombre()));
        salida.writeUTF(texto(ejercicio.getTipo()));
        salida.writeUTF(texto(ejercicio.getDescripcion()));
        salida.writeUTF(texto(ejercicio.getInstrucciones()));
    }

    static Ejercicio leerEjercicio(DataInputStream entrada)
            throws IOException, OperacionFitnessException {

        return new Ejercicio(
                entrada.readInt(),
                entrada.readUTF(),
                entrada.readUTF(),
                entrada.readUTF(),
                entrada.readUTF());
    }

    static void escribirCatalogo(DataOutputStream salida,
            CatalogoEjercicios catalogo) throws IOException {

        ArrayList<Ejercicio> ejercicios = catalogo.listaEjercicios();

        salida.writeInt(ejercicios.size());

        for (Ejercicio ejercicio : ejercicios) {

            escribirEjercicio(salida, ejercicio);
        }
    }

    static CatalogoEjercicios leerCatalogo(DataInputStream entrada)
            throws IOException, OperacionFitnessException {

        CatalogoEjercicios catalogo = new CatalogoEjercicios();

        int cantidad = entrada.readInt();

        if (cantidad < 0) {
            throw new IOException("Cantidad de ejercicios inválida.");
        }

        for (int i = 0; i < cantidad; i++) {

            catalogo.agregarEjercicio(leerEjercicio(entrada));
        }

        return catalogo;
    }

    static void escribirRutinas(DataOutputStream salida,
            GestorRutinas gestor) throws IOException {

        ArrayList<Rutina> rutinas = gestor.listarRutinas();

        salida.writeInt(rutinas.size());

        for (Rutina rutina : rutinas) {

            salida.writeInt(rutina.getIdRutina());
            salida.writeUTF(rutina.getNombreRutina());

            ArrayList<Ejercicio> ejercicios = rutina.listarEjercicios();

            salida.writeInt(ejercicios.size());

            for (Ejercicio ejercicio : ejercicios) {

                escribirEjercicio(salida, ejercicio);
            }
        }
    }

    static GestorRutinas leerRutinas(DataInputStream entrada)
            throws IOException, OperacionFitnessException {

        GestorRutinas gestor = new GestorRutinas();

        int cantidad = entrada.readInt();

        if (cantidad < 0) {
            throw new IOException("Cantidad de rutinas inválida.");
        }

        for (int i = 0; i < cantidad; i++) {

            Rutina rutina = gestor.crearRutina(
                    entrada.readInt(), entrada.readUTF());

            int cantidadEjercicios = entrada.readInt();

            if (cantidadEjercicios < 0) {

                throw new IOException("Cantidad de ejercicios inválida.");
            }

            for (int j = 0; j < cantidadEjercicios; j++) {

                rutina.agregarEjercicio(leerEjercicio(entrada));
            }
        }

        return gestor;
    }

    private static String texto(String valor) {

        return valor == null ? "" : valor;
    }
}
