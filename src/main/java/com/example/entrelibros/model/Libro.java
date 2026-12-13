package com.example.entrelibros.model;

public abstract class Libro {
    private String codigo;
    private String titulo;
    private String autor;
    private int paginas;
    private double precioBase;
    private String estado;
    private String editorial;
    private Proveedor proveedor;

    public Libro(String codigo, String titulo, String autor,
                 int paginas, double precioBase,
                 String editorial, Proveedor proveedor) {

        setCodigo(codigo);
        setTitulo(titulo);
        setAutor(autor);
        setPaginas(paginas);
        setPrecioBase(precioBase);
        setEditorial(editorial);
        setProveedor(proveedor);
        setEstado("DISPONIBLE");
    }

    public abstract double calcularPrecioVenta();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {

        if (codigo == null || !codigo.matches("[A-Za-z]-\\d{2,}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato L-01, L-02 o L-100."
            );
        }

        this.codigo = codigo.toUpperCase();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }

        this.titulo = titulo.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {

        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor no puede estar vacío.");
        }

        this.autor = autor.trim();
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {

        if (paginas <= 0) {
            throw new IllegalArgumentException("La cantidad de páginas debe ser mayor a cero.");
        }

        this.paginas = paginas;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {

        if (precioBase <= 0 || !Double.isFinite(precioBase)) {
            throw new IllegalArgumentException("El precio base debe ser mayor a cero.");
        }

        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {

        if (editorial == null || editorial.trim().isEmpty()) {
            throw new IllegalArgumentException("La editorial no puede estar vacía.");
        }

        this.editorial = editorial.trim();
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {

        if (proveedor == null) {
            throw new IllegalArgumentException("El libro debe tener un proveedor.");
        }

        this.proveedor = proveedor;
    }
}
