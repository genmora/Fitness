package main.fitness;

import java.util.ArrayList;

public class Rutina {
    
    private int idRutina;
    private String nombreRutina;
    private ArrayList<Ejercicio> listaEjercicios;

    public Rutina(int idRutina, String nombreRutina)
            throws OperacionFitnessException {

        if (nombreRutina == null || nombreRutina.trim().isEmpty()) {

            throw new OperacionFitnessException(
                "El nombre de la rutina no puede estar vacío."
            );
        }

        this.idRutina = idRutina;
        this.nombreRutina = nombreRutina;
        this.listaEjercicios = new ArrayList<>();
    }

    public void agregarEjercicio(Ejercicio ejercicio)
            throws OperacionFitnessException {

        if (ejercicio == null) {

            throw new OperacionFitnessException(
                "No se puede agregar un ejercicio vacío."
            );
        }

        if (buscarEjercicio(ejercicio.getIdEjercicio()) != null) {

            throw new OperacionFitnessException(
                "Este ejercicio ya está en la rutina."
            );
        }

        listaEjercicios.add(ejercicio);
    }

    public Ejercicio buscarEjercicio(int idEjercicio) {

        for (Ejercicio ejercicio : listaEjercicios) {

            if (ejercicio.getIdEjercicio() == idEjercicio) {

                return ejercicio;
            }
        }

        return null;
    }

    public void eliminarEjercicio(int idEjercicio)
            throws OperacionFitnessException {

        Ejercicio ejercicio = buscarEjercicio(idEjercicio);

        if (ejercicio == null) {

            throw new OperacionFitnessException(
                "El ejercicio no existe en esta rutina."
            );
        }

        listaEjercicios.remove(ejercicio);
    }

    public ArrayList<Ejercicio> listarEjercicios() {

        return new ArrayList<>(listaEjercicios);
    }

    public String mostrarRutina() {

        String informacion = "Rutina: " + nombreRutina + "\n";

        informacion += "-------------------------\n";

        if (listaEjercicios.isEmpty()) {

            informacion += "No hay ejercicios registrados.\n";

        } else {

            for (Ejercicio ejercicio : listaEjercicios) {

                informacion += ejercicio.getIdEjercicio()
                        + " - " + ejercicio.getNombre()
                        + " (" + ejercicio.getTipo() + ")\n";
            }
        }

        return informacion;
    }

    public int getIdRutina() {

        return idRutina;
    }

    public String getNombreRutina() {

        return nombreRutina;
    }
}

