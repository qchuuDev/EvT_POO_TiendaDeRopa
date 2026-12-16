package com.salinas.demo.dao;

import com.salinas.demo.database.ConexionDB;
import com.salinas.demo.model.Chaqueta;
import com.salinas.demo.model.Pantalon;
import com.salinas.demo.model.Polera;
import com.salinas.demo.model.Prenda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PrendaDao implements IPrendaDao {
    private static final String LISTAR = "SELECT * FROM prendas ORDER BY id";
    private static final String BUSCAR = "SELECT * FROM prendas WHERE id = ?";
    private static final String CREAR = """
            INSERT INTO prendas (tipo, es_temporada, descripcion, stock, precio,
                                 manga_larga, talla, tiene_bolsillos, corte,
                                 material, tiene_capucha, num_bolsillos, peso_kg)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String ACTUALIZAR = """
            UPDATE prendas SET tipo = ?, es_temporada = ?, descripcion = ?, stock = ?, precio = ?,
                   manga_larga = ?, talla = ?, tiene_bolsillos = ?, corte = ?,
                   material = ?, tiene_capucha = ?, num_bolsillos = ?, peso_kg = ?
            WHERE id = ?
            """;
    private static final String ELIMINAR = "DELETE FROM prendas WHERE id = ?";

    @Override
    public List<Prenda> listar() throws SQLException {
        List<Prenda> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Prenda buscarPorId(Long id) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(BUSCAR)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public void crear(Prenda prenda) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(CREAR, new String[]{"ID"})) {
            asignarParametros(ps, prenda);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    prenda.setId(keys.getLong(1));   // devuelve el ID generado
                }
            }
        }
    }

    @Override
    public boolean actualizar(Prenda prenda) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(ACTUALIZAR)) {
            asignarParametros(ps, prenda);
            ps.setLong(14, prenda.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(Long id) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(ELIMINAR)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Llena los 13 parámetros comunes a INSERT y UPDATE
    private void asignarParametros(PreparedStatement ps, Prenda p) throws SQLException {
        ps.setInt(2, p.isEsTemporada() ? 1 : 0);
        ps.setString(3, p.getDescripcion());
        ps.setInt(4, p.getStock());
        ps.setDouble(5, p.getPrecio());

        ps.setNull(6, Types.NUMERIC);   // manga_larga
        ps.setNull(7, Types.VARCHAR);   // talla
        ps.setNull(8, Types.NUMERIC);   // tiene_bolsillos
        ps.setNull(9, Types.VARCHAR);   // corte
        ps.setNull(10, Types.VARCHAR);  // material
        ps.setNull(11, Types.NUMERIC);  // tiene_capucha
        ps.setNull(12, Types.NUMERIC);  // num_bolsillos
        ps.setNull(13, Types.NUMERIC);  // peso_kg

        if (p instanceof Polera pol) {
            ps.setString(1, "POLERA");
            ps.setInt(6, pol.isMangaLarga() ? 1 : 0);
            ps.setString(7, pol.getTalla());
        } else if (p instanceof Pantalon pan) {
            ps.setString(1, "PANTALON");
            ps.setInt(8, pan.isTieneBolsillos() ? 1 : 0);
            ps.setString(9, pan.getCorte());
        } else if (p instanceof Chaqueta cha) {
            ps.setString(1, "CHAQUETA");
            ps.setString(10, cha.getMaterial());
            ps.setInt(11, cha.isTieneCapucha() ? 1 : 0);
            ps.setInt(12, cha.getNumeroBolsillos());
            ps.setDouble(13, cha.getPesoKg());
        } else {
            throw new SQLException("Tipo de prenda no soportado");
        }
    }

    private Prenda mapear(ResultSet rs) throws SQLException {
        Prenda prenda;
        String tipo = rs.getString("tipo");

        if ("POLERA".equals(tipo)) {
            Polera pol = new Polera();
            pol.setMangaLarga(rs.getInt("manga_larga") == 1);
            pol.setTalla(rs.getString("talla"));
            prenda = pol;
        } else if ("CHAQUETA".equals(tipo)) {
            Chaqueta cha = new Chaqueta();
            cha.setMaterial(rs.getString("material"));
            cha.setTieneCapucha(rs.getInt("tiene_capucha") == 1);
            cha.setNumeroBolsillos(rs.getInt("num_bolsillos"));
            cha.setPesoKg(rs.getDouble("peso_kg"));
            prenda = cha;
        } else {
            Pantalon pan = new Pantalon();
            pan.setTieneBolsillos(rs.getInt("tiene_bolsillos") == 1);
            pan.setCorte(rs.getString("corte"));
            prenda = pan;
        }
        prenda.setId(rs.getLong("id"));
        prenda.setEsTemporada(rs.getInt("es_temporada") == 1);
        prenda.setDescripcion(rs.getString("descripcion"));
        prenda.setStock(rs.getInt("stock"));
        prenda.setPrecio(rs.getDouble("precio"));
        return prenda;
    }
}
