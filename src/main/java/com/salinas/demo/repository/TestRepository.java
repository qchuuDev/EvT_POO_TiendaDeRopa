package com.salinas.demo.repository;

import com.salinas.demo.database.TablaPrenda;
import com.salinas.demo.model.Polera;

public class TestRepository {
    public static void main(String[] args) throws Exception {
        TablaPrenda.inicializar();
        PrendaRepository repo = new PrendaRepository();

        Polera p = new Polera();
        p.setDescripcion("Polera básica");
        p.setEsTemporada(false);
        p.setStock(10);
        p.setPrecio(10000);
        p.setMangaLarga(true);
        p.setTalla("M");
        repo.crear(p);
        System.out.println("Talla antes de guardar: " + p.getTalla());

        System.out.println("Creada con ID: " + p.getId());
    }
}
