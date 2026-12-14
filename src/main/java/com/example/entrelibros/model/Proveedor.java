package com.example.entrelibros.model;

public class Proveedor {
    private int rut;
    private String nombre;

    public Proveedor(int rut, String nombre) {
        setRut(rut);
        setNombre(nombre);
    }

    public void setRut(int rut) {
        if (rut <= 0) {
            throw new IllegalArgumentException("El RUT debe ser mayor a cero.");
        }
        this.rut = rut;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proveedor no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public int getRut() {
        return rut;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
