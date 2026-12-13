package com.example.museopaleon.conexion;

import com.example.museopaleon.dao.PersistenciaException;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) throws PersistenciaException {

        try(Connection conexion= ConexionBD.obtenerConexion()){
            System.out.println("Conexión exitosa a Museo Paleon!");
        }catch (SQLException e){
            System.out.println("Error al conectar a la base de datos: "+e.getMessage());
        }
    }
}
