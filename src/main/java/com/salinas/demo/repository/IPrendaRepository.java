package com.salinas.demo.repository;

import com.salinas.demo.model.Prenda;
import java.util.List;

public interface IPrendaRepository {
    List<Prenda> listar() throws RepositoryException;
    Prenda buscarPorId(Long id) throws RepositoryException;
    void crear(Prenda prenda) throws RepositoryException;
    void actualizar(Prenda prenda) throws RepositoryException;
    void eliminar(Long id) throws RepositoryException;
}
