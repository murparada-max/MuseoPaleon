package com.example.museopaleon.dao;

import com.example.museopaleon.conexion.ConexionBD;
import com.example.museopaleon.model.Fosil;
import com.example.museopaleon.model.FosilInvertebrado;
import com.example.museopaleon.model.FosilVertebrado;
import com.example.museopaleon.model.Icnofosil;
import com.example.museopaleon.model.Paleontologo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class FosilDAO implements IFosilDAO {

    private final PaleontologoDAO paleontologoDAO = new PaleontologoDAO();

    public List<Fosil> obtenerTodos() throws PersistenciaException {
        List<Fosil> fosiles = new ArrayList<>();
        String query = "SELECT * FROM fosil ORDER BY id_catalogo ASC";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Paleontologo paleontologo = paleontologoDAO.buscarPorRut(rs.getString("rut_paleontologo"));
                String tipo = rs.getString("tipo_fosil");
                Fosil fosil;

                if ("Vertebrado".equals(tipo)) {
                    fosil = new FosilVertebrado(
                            rs.getString("id_catalogo"),
                            rs.getString("especie"),
                            rs.getInt("antiguedad"),
                            rs.getDouble("peso"),
                            paleontologo,
                            rs.getString("estado"),
                            rs.getString("tipo_estructura"),
                            rs.getInt("porcentaje_completitud")
                    );
                } else if ("Invertebrado".equals(tipo)) {
                    fosil = new FosilInvertebrado(
                            rs.getString("id_catalogo"),
                            rs.getString("especie"),
                            rs.getInt("antiguedad"),
                            rs.getDouble("peso"),
                            paleontologo,
                            rs.getString("estado"),
                            rs.getString("tipo_fosilizacion"),
                            rs.getString("calidad_detalle")
                    );
                } else {
                    fosil = new Icnofosil(
                            rs.getString("id_catalogo"),
                            rs.getString("especie"),
                            rs.getInt("antiguedad"),
                            rs.getDouble("peso"),
                            paleontologo,
                            rs.getString("estado"),
                            rs.getString("tipo_rastro"),
                            rs.getDouble("largo_muestra")
                    );
                }

                fosiles.add(fosil);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener fósiles.", e);
        }

        return fosiles;
    }

    public Fosil buscarPorId(String idCatalogo) throws PersistenciaException {
        String query = "SELECT * FROM fosil WHERE id_catalogo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, idCatalogo.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Paleontologo paleontologo = paleontologoDAO.buscarPorRut(rs.getString("rut_paleontologo"));
                    String tipo = rs.getString("tipo_fosil");

                    if ("Vertebrado".equals(tipo)) {
                        return new FosilVertebrado(
                                rs.getString("id_catalogo"),
                                rs.getString("especie"),
                                rs.getInt("antiguedad"),
                                rs.getDouble("peso"),
                                paleontologo,
                                rs.getString("estado"),
                                rs.getString("tipo_estructura"),
                                rs.getInt("porcentaje_completitud")
                        );
                    } else if ("Invertebrado".equals(tipo)) {
                        return new FosilInvertebrado(
                                rs.getString("id_catalogo"),
                                rs.getString("especie"),
                                rs.getInt("antiguedad"),
                                rs.getDouble("peso"),
                                paleontologo,
                                rs.getString("estado"),
                                rs.getString("tipo_fosilizacion"),
                                rs.getString("calidad_detalle")
                        );
                    } else {
                        return new Icnofosil(
                                rs.getString("id_catalogo"),
                                rs.getString("especie"),
                                rs.getInt("antiguedad"),
                                rs.getDouble("peso"),
                                paleontologo,
                                rs.getString("estado"),
                                rs.getString("tipo_rastro"),
                                rs.getDouble("largo_muestra")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar fósil por catálogo.", e);
        }

        return null;
    }

    public void agregar(Fosil fosil) throws PersistenciaException {
        String query = "INSERT INTO fosil ("
                + "id_catalogo, tipo_fosil, especie, antiguedad, peso, estado, rut_paleontologo, "
                + "tipo_estructura, porcentaje_completitud, "
                + "tipo_fosilizacion, calidad_detalle, "
                + "tipo_rastro, largo_muestra"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, fosil.getIdCatalogo().trim().toUpperCase());
            ps.setString(2, fosil.getTipoFosil());
            ps.setString(3, fosil.getEspecie().trim());
            ps.setInt(4, fosil.getAntiguedad());
            ps.setDouble(5, fosil.getPeso());
            ps.setString(6, fosil.getEstado());
            ps.setString(7, fosil.getPaleontologo().getRut().trim().toUpperCase());

            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.DECIMAL);

            if (fosil instanceof FosilVertebrado fv) {
                ps.setString(8, fv.getTipoEstructura());
                ps.setInt(9, fv.getPorcentajeCompletitud());
            } else if (fosil instanceof FosilInvertebrado fi) {
                ps.setString(10, fi.getTipoFosilizacion());
                ps.setString(11, fi.getCalidadDetalle());
            } else if (fosil instanceof Icnofosil ic) {
                ps.setString(12, ic.getTipoRastro());
                ps.setDouble(13, ic.getLargoMuestra());
            }

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al agregar fósil.", e);
        }
    }

    public void actualizar(Fosil fosil) throws PersistenciaException {
        String query = "UPDATE fosil SET "
                + "tipo_fosil = ?, especie = ?, antiguedad = ?, peso = ?, estado = ?, rut_paleontologo = ?, "
                + "tipo_estructura = ?, porcentaje_completitud = ?, "
                + "tipo_fosilizacion = ?, calidad_detalle = ?, "
                + "tipo_rastro = ?, largo_muestra = ? "
                + "WHERE id_catalogo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, fosil.getTipoFosil());
            ps.setString(2, fosil.getEspecie().trim());
            ps.setInt(3, fosil.getAntiguedad());
            ps.setDouble(4, fosil.getPeso());
            ps.setString(5, fosil.getEstado());
            ps.setString(6, fosil.getPaleontologo().getRut().trim().toUpperCase());

            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.DECIMAL);

            if (fosil instanceof FosilVertebrado fv) {
                ps.setString(7, fv.getTipoEstructura());
                ps.setInt(8, fv.getPorcentajeCompletitud());
            } else if (fosil instanceof FosilInvertebrado fi) {
                ps.setString(9, fi.getTipoFosilizacion());
                ps.setString(10, fi.getCalidadDetalle());
            } else if (fosil instanceof Icnofosil ic) {
                ps.setString(11, ic.getTipoRastro());
                ps.setDouble(12, ic.getLargoMuestra());
            }

            ps.setString(13, fosil.getIdCatalogo().trim().toUpperCase());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar fósil.", e);
        }
    }

    public void eliminar(String idCatalogo) throws PersistenciaException {
        String query = "DELETE FROM fosil WHERE id_catalogo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, idCatalogo.trim().toUpperCase());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar fósil.", e);
        }
    }

    public int contarPorPaleontologo(String rutPaleontologo) throws PersistenciaException {
        String query = "SELECT COUNT(*) FROM fosil WHERE rut_paleontologo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, rutPaleontologo.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar fósiles por paleontólogo.", e);
        }

        return 0;
    }

    public int contarActivosPorTipo(String tipoFosil) throws PersistenciaException {
        String query = "SELECT COUNT(*) FROM fosil WHERE tipo_fosil = ? AND estado <> 'En bóveda'";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, tipoFosil);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar fósiles activos por tipo.", e);
        }

        return 0;
    }
}