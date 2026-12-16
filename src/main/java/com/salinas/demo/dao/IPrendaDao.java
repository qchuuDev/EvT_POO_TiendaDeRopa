package com.salinas.demo.dao;

import com.salinas.demo.model.Prenda;
import java.sql.SQLException;
import java.util.List;

public interface IPrendaDao {
    List<Prenda> listar() throws SQLException;
    Prenda buscarPorId(Long id) throws SQLException;
    void crear(Prenda prenda) throws SQLException;
    boolean actualizar(Prenda prenda) throws SQLException;
    boolean eliminar(Long id) throws SQLException;
}
