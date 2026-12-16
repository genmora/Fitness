package main.fitness;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:fitness.db";

    public static Connection conectar() throws SQLException {

        Connection conexion = DriverManager.getConnection(URL);

        try (Statement sentencia = conexion.createStatement()) {

            sentencia.execute("PRAGMA foreign_keys = ON");

        } catch (SQLException e) {

            conexion.close();
            throw e;
        }
        
        return conexion;
    }

    public static void crearTablas() throws SQLException {

        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id_usuario INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    usuario TEXT UNIQUE NOT NULL,
                    contrasena_hash TEXT NOT NULL,
                    sal TEXT NOT NULL,
                    rol TEXT NOT NULL
                )
                """);

            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS ejercicios (
                    id_ejercicio INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    descripcion TEXT,
                    instrucciones TEXT
                )
                """);

            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS rutinas (
                    id_usuario INTEGER,
                    id_rutina INTEGER,
                    nombre TEXT NOT NULL,
                    PRIMARY KEY (id_usuario, id_rutina),
                    FOREIGN KEY (id_usuario)
                        REFERENCES usuarios(id_usuario)
                )
                """);

            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS rutina_ejercicio (
                    id_usuario INTEGER,
                    id_rutina INTEGER,
                    id_ejercicio INTEGER,
                    PRIMARY KEY (
                        id_usuario, id_rutina, id_ejercicio
                    ),
                    FOREIGN KEY (id_usuario, id_rutina)
                        REFERENCES rutinas(id_usuario, id_rutina),
                    FOREIGN KEY (id_ejercicio)
                        REFERENCES ejercicios(id_ejercicio)
                )
                """);

            System.out.println(
                    "Base de datos creada correctamente.");
        }
    }

    public static void main(String[] args) throws SQLException {
        crearTablas();
    }
}
