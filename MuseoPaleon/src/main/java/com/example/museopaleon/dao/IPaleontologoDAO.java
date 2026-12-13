package com.example.museopaleon.dao;

import com.example.museopaleon.model.Paleontologo;
import java.util.List;

public interface IPaleontologoDAO {
    List<Paleontologo> obtenerTodos() throws PersistenciaException;
    Paleontologo buscarPorRut(String rut) throws PersistenciaException;
    void agregar(Paleontologo paleontologo) throws PersistenciaException;
    void actualizar(Paleontologo paleontologo) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}
