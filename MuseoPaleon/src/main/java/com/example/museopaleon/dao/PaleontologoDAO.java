package com.example.museopaleon.dao;

import com.example.museopaleon.conexion.ConexionBD;
import com.example.museopaleon.model.Paleontologo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaleontologoDAO implements IPaleontologoDAO {

    public List<Paleontologo> obtenerTodos() throws PersistenciaException {
        List<Paleontologo> lista = new ArrayList<>();
        String query = "SELECT * FROM paleontologo ORDER BY nombre_completo ASC";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Paleontologo p = new Paleontologo(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("especialidad"),
                        rs.getString("correo_institucional")
                );
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener paleontólogos.", e);
        }

        return lista;
    }

    public Paleontologo buscarPorRut(String rut) throws PersistenciaException {
        String query = "SELECT * FROM paleontologo WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, rut.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Paleontologo(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("especialidad"),
                            rs.getString("correo_institucional")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar paleontólogo por RUT.", e);
        }

        return null;
    }

    public void agregar(Paleontologo paleontologo) throws PersistenciaException {
        String query = "INSERT INTO paleontologo (rut, nombre_completo, especialidad, correo_institucional) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, paleontologo.getRut().trim().toUpperCase());
            ps.setString(2, paleontologo.getNombreCompleto().trim());
            ps.setString(3, paleontologo.getEspecialidad());
            ps.setString(4, paleontologo.getCorreoInstitucional().trim());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar paleontólogo.", e);
        }
    }

    public void actualizar(Paleontologo paleontologo) throws PersistenciaException {
        String query = "UPDATE paleontologo SET nombre_completo = ?, especialidad = ?, correo_institucional = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, paleontologo.getNombreCompleto().trim());
            ps.setString(2, paleontologo.getEspecialidad());
            ps.setString(3, paleontologo.getCorreoInstitucional().trim());
            ps.setString(4, paleontologo.getRut().trim().toUpperCase());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar paleontólogo.", e);
        }
    }

    public void eliminar(String rut) throws PersistenciaException {
        String query = "DELETE FROM paleontologo WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, rut.trim().toUpperCase());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No se puede eliminar el paleontólogo porque tiene fósiles asignados.", e);
        }
    }
}