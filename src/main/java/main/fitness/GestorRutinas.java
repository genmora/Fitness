package main.fitness;

import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;

public class GestorRutinas {

    private ArrayList<Rutina> listaRutinas;

    public GestorRutinas() {
        listaRutinas = new ArrayList<>();
    }

    public Rutina crearRutina(int idRutina, String nombreRutina)
            throws OperacionFitnessException {

        if (buscarRutina(idRutina) != null) {
            throw new OperacionFitnessException(
                    "Ya existe una rutina con ese ID.");
        }

        Rutina nuevaRutina = new Rutina(idRutina, nombreRutina);
        listaRutinas.add(nuevaRutina);

        return nuevaRutina;
    }

    public Rutina buscarRutina(int idRutina) {

        for (Rutina rutina : listaRutinas) {

            if (rutina.getIdRutina() == idRutina) {
                return rutina;
            }
        }

        return null;
    }

    public void guardarRutina(Rutina rutina)
            throws OperacionFitnessException {

        if (rutina == null) {
            throw new OperacionFitnessException(
                    "No se puede guardar una rutina vacía.");
        }

        if (buscarRutina(rutina.getIdRutina()) != null) {
            throw new OperacionFitnessException(
                    "Esta rutina ya se encuentra registrada.");
        }

        listaRutinas.add(rutina);
    }

    public ArrayList<Rutina> listarRutinas() {
        return new ArrayList<>(listaRutinas);
    }

    public void exportarRutina(int idRutina, String rutaArchivo)
            throws OperacionFitnessException {

        Rutina rutina = buscarRutina(idRutina);

        if (rutina == null) {
            throw new OperacionFitnessException(
                    "No se encontró la rutina para exportar.");
        }

        try (FileWriter escritor = new FileWriter(rutaArchivo)) {

            escritor.write(rutina.mostrarRutina());

        } catch (IOException e) {

            throw new OperacionFitnessException(
                    "Error al exportar la rutina.");
        }
    }
}
