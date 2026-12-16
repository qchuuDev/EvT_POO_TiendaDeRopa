package com.salinas.demo.model;

public class Chaqueta extends Prenda {
    public static final int MAX_BOLSILLOS = 10;
    public static final double PESO_MAX_KG = 10.0;

    private String material;
    private boolean tieneCapucha;
    private int numeroBolsillos;
    private double pesoKg;

    public Chaqueta() {
    }

    @Override
    public String getTipo() {
        return "Chaqueta";
    }

    @Override
    public String getDetalle() {
        return super.getDetalle() + "\n"
                + "Material: " + material + "\n"
                + "Tiene capucha: " + (tieneCapucha ? "Sí" : "No") + "\n"
                + "N° de bolsillos: " + numeroBolsillos + "\n"
                + "Peso: " + String.format("%.2f", pesoKg) + " kg";
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("El material es obligatorio.");
        }
        String limpio = material.trim();
        if (limpio.length() < 3 || limpio.length() > 30) {
            throw new IllegalArgumentException("El material debe tener entre 3 y 30 caracteres.");
        }
        if (!limpio.matches("[\\p{L} ]+")) {
            throw new IllegalArgumentException("El material solo puede contener letras y espacios.");
        }
        this.material = limpio;
    }

    public boolean isTieneCapucha() {
        return tieneCapucha;
    }

    public void setTieneCapucha(boolean tieneCapucha) {
        this.tieneCapucha = tieneCapucha;
    }

    public int getNumeroBolsillos() {
        return numeroBolsillos;
    }

    public void setNumeroBolsillos(int numeroBolsillos) {
        if (numeroBolsillos < 0 || numeroBolsillos > MAX_BOLSILLOS) {
            throw new IllegalArgumentException("El número de bolsillos debe estar entre 0 y " + MAX_BOLSILLOS + ".");
        }
        this.numeroBolsillos = numeroBolsillos;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (Double.isNaN(pesoKg) || Double.isInfinite(pesoKg) || pesoKg <= 0 || pesoKg > PESO_MAX_KG) {
            throw new IllegalArgumentException("El peso debe ser mayor a 0 y como máximo " + PESO_MAX_KG + " kg.");
        }
        this.pesoKg = pesoKg;
    }
}
