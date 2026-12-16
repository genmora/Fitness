package main.fitness;

import java.util.ArrayList;

public class CatalogoEjercicios {
    
    private ArrayList<Ejercicio> listarEjercicios;
    
    public CatalogoEjercicios() {
        
        listarEjercicios = new ArrayList<>();
    }
    
    public void agregarEjercicio(Ejercicio ejercicio)
            throws OperacionFitnessException {
        
        if(ejercicio == null) {
                
                throw new OperacionFitnessException(
                "No se puede agregar un ejercicio vacío");
            }
    
        listarEjercicios.add(ejercicio);
}

    public void eliminarEjercicio(int idEjercicio)
            throws OperacionFitnessException {
        
        Ejercicio ejercicio = buscarEjercicio(idEjercicio);
        
        if(ejercicio == null){
            
            throw new OperacionFitnessException(
            "No se encontro el ejercicio");
        }
        
        listarEjercicios.remove(ejercicio);
    }
    
    public Ejercicio buscarEjercicio(int idEjercicio) {
        
        for (Ejercicio ejercicio : listarEjercicios){
            
            if (ejercicio.getIdEjercicio() == idEjercicio){
                
                return ejercicio;
            }
        }
        
        return null;
    }
    
    public ArrayList<Ejercicio> buscarPorTipo(String tipo){
        
        ArrayList<Ejercicio> resultados = new ArrayList<>();
        
        for (Ejercicio ejercicio : listarEjercicios){
            
            if (ejercicio.obtenerTipo().equalsIgnoreCase(tipo)){
                
                resultados.add(ejercicio);
            }
        }
        
        return resultados;
    }
    
    public ArrayList<Ejercicio> listaEjercicios(){
        
        return new ArrayList<>(listarEjercicios);
    }
    
    public String mostrarCatalogo(){
        
        String informacion = "";
        
        for (Ejercicio ejercicio : listarEjercicios){
            
            informacion += ejercicio.getIdEjercicio()
                    + " - " + ejercicio.getNombre()
                    + " ( " + ejercicio.getTipo() + " ) ";
        }
        
        return informacion;
    }
    
}
    
