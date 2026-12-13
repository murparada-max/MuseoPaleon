package com.example.museopaleon.dao;

import com.example.museopaleon.model.Fosil;
import java.util.List;

public interface IFosilDAO {
    List<Fosil> obtenerTodos() throws PersistenciaException;
    Fosil buscarPorId(String idCatalogo) throws PersistenciaException;
    void agregar(Fosil fosil) throws PersistenciaException;
    void actualizar(Fosil fosil) throws PersistenciaException;
    void eliminar(String idCatalogo) throws PersistenciaException;
    int contarPorPaleontologo(String rutPaleontologo) throws PersistenciaException;
    int contarActivosPorTipo(String tipoFosil) throws PersistenciaException;
}
