package com.example.entrelibros.model;

public class LibroNuevo extends Libro implements Describible {

    private int garantiaMeses;

    public LibroNuevo(String codigo, String titulo, String autor, int paginas, double precioBase, String editorial, Proveedor proveedor, int garantiaMeses) {

        super(codigo, titulo, autor, paginas,
                precioBase, editorial, proveedor);

        setGarantiaMeses(garantiaMeses);
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioBase() * 1.20;
    }

    @Override
    public String generarDescripcion() {
        return "Libro nuevo: " + getTitulo() + " | Autor: " + getAutor() + " | Garantía: " + garantiaMeses + " meses" + " | Precio: $" + calcularPrecioVenta();
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) {

        if (garantiaMeses < 0 || garantiaMeses > 12) {
            throw new IllegalArgumentException("La garantía debe estar entre 0 y 12 meses.");
        }

        this.garantiaMeses = garantiaMeses;
    }
}
