package com.example.museopaleon.repository;

import com.example.museopaleon.dao.IPaleontologoDAO;
import com.example.museopaleon.dao.PaleontologoDAO;
import com.example.museopaleon.dao.PersistenciaException;
import com.example.museopaleon.model.Paleontologo;

import java.util.List;

public class PaleontologoRepository {

    private final IPaleontologoDAO paleontologoDAO;

    public PaleontologoRepository() {
        this.paleontologoDAO = new PaleontologoDAO();
    }

    public PaleontologoRepository(IPaleontologoDAO paleontologoDAO) {
        this.paleontologoDAO = paleontologoDAO;
    }

    public List<Paleontologo> obtenerTodos() throws PersistenciaException {
        return paleontologoDAO.obtenerTodos();
    }

    public Paleontologo buscarPorRut(String rut) throws PersistenciaException {
        return paleontologoDAO.buscarPorRut(rut);
    }

    public void agregar(Paleontologo paleontologo) throws PersistenciaException {
        paleontologoDAO.agregar(paleontologo);
    }

    public void actualizar(Paleontologo paleontologo) throws PersistenciaException {
        paleontologoDAO.actualizar(paleontologo);
    }

    public void eliminar(String rut) throws PersistenciaException {
        paleontologoDAO.eliminar(rut);
    }
}
