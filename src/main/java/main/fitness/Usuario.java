package main.fitness;

public class Usuario {
    
    
    private int idUsuario;
    private String nombre;
    private String usuario;
    private String contrasena;
    private boolean sesionActiva;
  
    
    public Usuario (int idUsuario, String nombre, String usuario, String contrasena){
        
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.sesionActiva = false;
        
    }
    
        
    public boolean iniciarSesion(String usuario, String contrasena){
       
        if(this.usuario.equals(usuario) && this.contrasena.equals(contrasena)){
        
            sesionActiva = true;
            return true;
        
        }
        
        return false;
            
    }
        
    public void cerrarSesion() {
        sesionActiva = false;
    }
    
    public String obtenerRol() {
        return "Usuario";
    }
    
    public boolean puedeRegistrarEjercicios() {
        return false;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUsuario() {
        return usuario;
    }

    public boolean isSesionActiva() {
        return sesionActiva;
    }
    
}
