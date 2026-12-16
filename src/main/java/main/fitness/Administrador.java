package main.fitness;

public class Administrador extends Usuario {
    
   public Administrador(int idUsuario, String nombre, String usuario,
           String contrasena){
       
       super(idUsuario, nombre, usuario, contrasena);
       
   }
   
   public String obtenerRol() {
       return "Administrador";
   }
   
   public boolean puedeRegistrarEjercicios() {
       return true;
   }
}
