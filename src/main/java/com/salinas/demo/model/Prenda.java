package com.salinas.demo.model;

public abstract class Prenda {
    private long id;
    private boolean esTemporada;
    private String descripcion;
    private int stock;
    private double precio;

    public Prenda() {
    }

    public abstract String getTipo();

    public String getDetalle() {
        return "ID: " + id + "\n"
                + "Tipo: " + getTipo() + "\n"
                + "Descripción: " + descripcion + "\n"
                + "De temporada: " + (esTemporada ? "Sí" : "No") + "\n"
                + "Stock: " + stock + " unidades\n"
                + "Precio: " + String.format("%.2f", precio) + "\n"
                + "Precio final: " + String.format("%.2f", getPrecioFinal());
    }

    // GETTERS Y SETTERS

    public long getId() {
        return id;
    }

    public void setId(long id) {

        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public boolean isEsTemporada() {
        return esTemporada;
    }

    public void setEsTemporada(boolean esTemporada) {
        this.esTemporada = esTemporada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (descripcion.length() > 200) {
            throw new IllegalArgumentException("La descripción no puede superar los 200 caracteres.");
        }
        this.descripcion = descripcion;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock no puede ser negativo");
        }
        this.stock = stock;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("Precio debe ser mayor a 0");
        }
        this.precio = precio;
    }

    public double getPrecioFinal() {
        return esTemporada ? precio : precio * 0.8;
    }
}
