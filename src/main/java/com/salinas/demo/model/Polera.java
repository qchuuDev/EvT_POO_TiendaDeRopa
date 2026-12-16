package com.salinas.demo.model;

import java.util.List;

public class Polera extends Prenda {
    public static final List<String> TALLAS = List.of("S", "M", "L", "XL");

    private boolean mangaLarga;
    private String talla; // (S, M, L ,XL)

    public Polera() {
    }

    @Override
    public String getTipo() {
        return "Polera";
    }

    @Override
    public String getDetalle() {
        return super.getDetalle() + "\n"
                + "Manga larga: " + (mangaLarga ? "Sí" : "No") + "\n"
                + "Talla: " + talla;
    }

    public boolean isMangaLarga() {
        return mangaLarga;
    }

    public void setMangaLarga(boolean mangaLarga) {
        this.mangaLarga = mangaLarga;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        if (talla == null || !TALLAS.contains(talla)) {
            throw new IllegalArgumentException("Talla inválida. Opciones: " + TALLAS);
        }
        this.talla = talla;
    }
}
