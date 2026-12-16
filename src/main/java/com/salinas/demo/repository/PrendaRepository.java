package com.salinas.demo.repository;

import com.salinas.demo.dao.IPrendaDao;
import com.salinas.demo.dao.PrendaDao;
import com.salinas.demo.model.Prenda;

import java.sql.SQLException;
import java.util.List;

public class PrendaRepository implements IPrendaRepository {
    private final IPrendaDao prendaDao = new PrendaDao();

    @Override
    public List<Prenda> listar() throws RepositoryException {
        try {
            return prendaDao.listar();
        } catch (SQLException e) {
            throw new RepositoryException("Error al listar las prendas: " + e.getMessage(), e);
        }
    }

    @Override
    public Prenda buscarPorId(Long id) throws RepositoryException {
        try {
            Prenda prenda = prendaDao.buscarPorId(id);
            if (prenda == null) {
                throw new RepositoryException("No existe una prenda con ID " + id + ".");
            }
            return prenda;
        } catch (SQLException e) {
            throw new RepositoryException("Error al buscar la prenda: " + e.getMessage(), e);
        }
    }

    @Override
    public void crear(Prenda prenda) throws RepositoryException {
        try {
            prendaDao.crear(prenda);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RepositoryException("Error al crear la prenda: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Prenda prenda) throws RepositoryException {
        try {
            if (!prendaDao.actualizar(prenda)) {
                throw new RepositoryException("No existe una prenda con ID " + prenda.getId() + ".");
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error al actualizar la prenda: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(Long id) throws RepositoryException {
        try {
            if (!prendaDao.eliminar(id)) {
                throw new RepositoryException("No existe una prenda con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error al eliminar la prenda: " + e.getMessage(), e);
        }
    }
}
