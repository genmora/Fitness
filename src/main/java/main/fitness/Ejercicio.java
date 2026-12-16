package main.fitness;

public class Ejercicio {
    
    private int idEjercicio;
    private String nombre;
    private String tipo;
    private String descripcion;
    private String instrucciones;
    
    
public Ejercicio(int idEjercicio, String nombre, String tipo, String descripcion,
        String instrucciones) 
        throws OperacionFitnessException {
    
    if(nombre == null || nombre.trim().isEmpty()) {
            
        throw new OperacionFitnessException(
        "El nombre del ejercicio no puede estar vacío");
    
    }
    
    this.idEjercicio = idEjercicio;
    this.nombre = nombre;
    this.tipo = tipo;
    this.instrucciones = instrucciones;
    this.descripcion = descripcion;
    
    }

    public String mostrarInformación() {
        
        return "ID: " + idEjercicio +
                "Nombre: "+ nombre +
                "Tipo: "+ tipo +
                "Descripcion: "+ descripcion +
                "Instrucciones: "+ instrucciones;
    }

    
    public String obtenerTipo(){
        
        return tipo;
    }

    public int getIdEjercicio() {
        return idEjercicio;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getInstrucciones() {
        return instrucciones;
    }
    
}