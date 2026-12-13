package com.example.entrelibros.model;

public class LibroUsado extends Libro implements Describible {

    private String conservacion;

    public LibroUsado(String codigo, String titulo, String autor, int paginas, double precioBase,String editorial, Proveedor proveedor, String conservacion) {

        super(codigo, titulo, autor, paginas,
                precioBase, editorial, proveedor);

        setConservacion(conservacion);
    }

    @Override
    public double calcularPrecioVenta() {

        double porcentaje;

        switch (conservacion) {
            case "EXCELENTE":
                porcentaje = 0.80;
                break;

            case "BUENO":
                porcentaje = 0.60;
                break;

            case "REGULAR":
                porcentaje = 0.40;
                break;

            default:
                throw new IllegalArgumentException(
                        "Conservación inválida."
                );
        }

        return getPrecioBase() * porcentaje;
    }

    @Override
    public String generarDescripcion() {
        return "Libro usado: " + getTitulo() + " | Autor: " + getAutor() + " | Conservación: " + conservacion + " | Precio: $" + calcularPrecioVenta();
    }

    public String getConservacion() {
        return conservacion;
    }

    public void setConservacion(String conservacion) {
        if (conservacion == null || !(conservacion.equalsIgnoreCase("EXCELENTE") || conservacion.equalsIgnoreCase("BUENO") || conservacion.equalsIgnoreCase("REGULAR"))) {
            throw new IllegalArgumentException("Debe ser EXCELENTE, BUENO o REGULAR.");
        }

        this.conservacion = conservacion.toUpperCase();
    }
}
