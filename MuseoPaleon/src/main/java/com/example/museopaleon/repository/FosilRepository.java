package com.example.museopaleon.repository;

import com.example.museopaleon.dao.FosilDAO;
import com.example.museopaleon.dao.IFosilDAO;
import com.example.museopaleon.dao.PersistenciaException;
import com.example.museopaleon.model.Fosil;

import java.util.ArrayList;
import java.util.List;

public class FosilRepository {

    private final IFosilDAO fosilDAO;

    public FosilRepository() {
        this.fosilDAO = new FosilDAO();
    }

    public FosilRepository(IFosilDAO fosilDAO) {
        this.fosilDAO = fosilDAO;
    }

    public List<Fosil> obtenerTodos() throws PersistenciaException {
        return fosilDAO.obtenerTodos();
    }

    public Fosil buscar(String idCatalogo) throws PersistenciaException {
        return fosilDAO.buscarPorId(idCatalogo);
    }

    // Sobrecarga funcional (IE 1.2.1): búsqueda por criterio textual y tipo
    public List<Fosil> buscar(String criterio, String tipoFosil) throws PersistenciaException {
        List<Fosil> filtrados = new ArrayList<>();
        String texto = (criterio == null) ? "" : criterio.trim().toLowerCase();

        for (Fosil f : fosilDAO.obtenerTodos()) {
            boolean coincideTexto = texto.isEmpty()
                    || f.getIdCatalogo().toLowerCase().contains(texto)
                    || f.getEspecie().toLowerCase().contains(texto)
                    || f.getEstado().toLowerCase().contains(texto)
                    || (f.getPaleontologo() != null
                    && f.getPaleontologo().getNombreCompleto().toLowerCase().contains(texto));

            boolean coincideTipo = tipoFosil == null
                    || tipoFosil.isBlank()
                    || "Todos".equalsIgnoreCase(tipoFosil)
                    || f.getTipoFosil().equalsIgnoreCase(tipoFosil);

            if (coincideTexto && coincideTipo) {
                filtrados.add(f);
            }
        }
        return filtrados;
    }

    public void agregar(Fosil fosil) throws PersistenciaException {
        fosilDAO.agregar(fosil);
    }

    public void actualizar(Fosil fosil) throws PersistenciaException {
        fosilDAO.actualizar(fosil);
    }

    public void eliminar(String idCatalogo) throws PersistenciaException {
        fosilDAO.eliminar(idCatalogo);
    }

    public int contarPorPaleontologo(String rutPaleontologo) throws PersistenciaException {
        return fosilDAO.contarPorPaleontologo(rutPaleontologo);
    }

    public int contarActivosPorTipo(String tipoFosil) throws PersistenciaException {
        return fosilDAO.contarActivosPorTipo(tipoFosil);
    }
}
