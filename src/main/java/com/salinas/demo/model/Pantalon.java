package com.salinas.demo.model;

import java.util.List;

public class Pantalon extends Prenda {
    public static final List<String> CORTES = List.of("Slim", "Regular", "Holgado");
    private boolean tieneBolsillos;
    private String corte; // (Slim, Regular, Holgado)

    public Pantalon() {
    }

    @Override
    public String getTipo() {
        return "Pantalon";
    }

    @Override
    public String getDetalle() {
        return super.getDetalle() + "\n"
                + "Tiene bolsillos: " + (tieneBolsillos ? "Sí" : "No") + "\n"
                + "Corte: " + corte;
    }

    public boolean isTieneBolsillos() {
        return tieneBolsillos;
    }

    public void setTieneBolsillos(boolean tieneBolsillos) {
        this.tieneBolsillos = tieneBolsillos;
    }

    public String getCorte() {
        return corte;
    }

    public void setCorte(String corte) {
        if (corte == null || !CORTES.contains(corte)) {
            throw new IllegalArgumentException("Corte inválido. Opciones: " + CORTES);
        }
        this.corte = corte;
    }
}
