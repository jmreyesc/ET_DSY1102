package com.example.entrelibros.controller;

import com.example.entrelibros.dao.LibroDAO;
import com.example.entrelibros.dao.LibroDaoBD;
import com.example.entrelibros.dao.ProveedorDAO;
import com.example.entrelibros.dao.ProveedorDaoBD;
import com.example.entrelibros.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class mainController {
    @FXML private RadioButton rbLibro;
    @FXML private RadioButton rbProveedor;
    @FXML private VBox formularioLibro;
    @FXML private VBox formularioProveedor;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtPaginas;
    @FXML private TextField txtEditorial;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtGarantia;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbConservacion;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private VBox libroNuevo;
    @FXML private VBox libroUsado;
    @FXML private Label lblPrecioVenta;
    @FXML private Label lblMensaje;
    @FXML
    private Label lblDescripcion;

    @FXML private TableView<Libro> tblInventario;
    @FXML private TableColumn<Libro, String> colCodigo;
    @FXML private TableColumn<Libro, String> colTitulo;
    @FXML private TableColumn<Libro, String> colTipo;
    @FXML private TableColumn<Libro, String> colProveedor;
    @FXML private TableColumn<Libro, String> colPrecio;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;

    @FXML private Button btnRegistrar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnRegistrarP;


    private final ObservableList<Proveedor> proveedores =
            FXCollections.observableArrayList();
    private final ObservableList<Libro> libros =
            FXCollections.observableArrayList();

    private Libro libroEnEdicion;

    private final LibroDAO dao = new LibroDaoBD();
    private final ProveedorDAO proveedorDao = new ProveedorDaoBD();


    @FXML
    private void initialize() {
        ToggleGroup grupoRegistro = new ToggleGroup();
        rbLibro.setToggleGroup(grupoRegistro);
        rbProveedor.setToggleGroup(grupoRegistro);
        rbLibro.setSelected(true);

        formularioLibro.disableProperty().bind(rbProveedor.selectedProperty());
        formularioProveedor.disableProperty().bind(rbLibro.selectedProperty());

        cbTipo.setItems(FXCollections.observableArrayList("Nuevo", "Usado"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
        cbTipo.setValue("Nuevo");

        cbConservacion.setItems(FXCollections.observableArrayList(
                "EXCELENTE", "BUENO", "REGULAR"));

        cbProveedor.setItems(proveedores);
        configurarTabla();
        cargarProveedores();
        recargarTabla();

        btnActualizar.setOnAction(event -> onEditar());
        btnEliminar.setOnAction(event -> onEliminar());
        btnRegistrar.setOnAction(event -> onRegistrar());
        btnLimpiar.setOnAction(event -> limpiarFormulario());
        btnRegistrarP.setOnAction(event -> onRegistrarProveedor());

    }

    private void actualizarCamposPorTipo() {
        boolean esNuevo = "Nuevo".equals(cbTipo.getValue());
        boolean esUsada = "Usado".equals(cbTipo.getValue());
        libroNuevo.setDisable(!esNuevo);
        libroUsado.setDisable(!esUsada);
    }
    @FXML
    private void onRegistrar() {
        Libro libro;
        try {
            libro = crearLibroDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        String mensajeExito;
        try {
            if (libroEnEdicion == null) {
                dao.insertar(libro);
                mensajeExito = "Libro registrado correctamente.";
            } else {
                dao.actualizar(libro);
                mensajeExito = "Libro actualizado correctamente.";
            }
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar la información: " + e.getMessage());
            return;
        }

        recargarTabla();
        limpiarFormulario();
        mostrarExito(mensajeExito);
    }

    @FXML
    private void onEditar() {
        Libro seleccionado = tblInventario.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un libro de la tabla para editarlo.");
            return;
        }

        libroEnEdicion = seleccionado;
        txtCodigo.setDisable(true);

        txtCodigo.setText(seleccionado.getCodigo());
        txtTitulo.setText(seleccionado.getTitulo());
        txtAutor.setText(seleccionado.getAutor());
        txtPaginas.setText(String.valueOf(seleccionado.getPaginas()));
        txtPrecio.setText(String.valueOf(seleccionado.getPrecioBase()));
        txtEditorial.setText(seleccionado.getEditorial());
        cbProveedor.setValue(seleccionado.getProveedor());

        if (seleccionado instanceof LibroNuevo) {
            LibroNuevo nuevo = (LibroNuevo) seleccionado;
            cbTipo.setValue("Nuevo");
            txtGarantia.setText(String.valueOf(nuevo.getGarantiaMeses()));
            cbConservacion.getSelectionModel().clearSelection();
        } else if (seleccionado instanceof LibroUsado) {
            LibroUsado usado = (LibroUsado) seleccionado;
            cbTipo.setValue("Usado");
            cbConservacion.setValue(usado.getConservacion());
            txtGarantia.clear();
        }

        actualizarCamposPorTipo();
        mostrarInfo("Edita los datos y pulsa Registrar para guardar los cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Libro seleccionado = tblInventario.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un libro de la tabla para eliminarlo.");
            return;
        }

        try {
            dao.eliminar(seleccionado.getCodigo());
        } catch (PersistenciaException e) {
            mostrarError("Error al eliminar el libro: " + e.getMessage());
            return;
        }

        if (seleccionado == libroEnEdicion) {
            limpiarFormulario();
        }

        recargarTabla();
        mostrarExito("Libro eliminado: " + seleccionado.getTitulo() + ".");
    }

    @FXML
    private void onRegistrarProveedor() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || correo.isEmpty()) {
            mostrarError("Completa el RUT, nombre y correo del proveedor.");
            return;
        }

        boolean rutExiste = proveedores.stream()
                .anyMatch(p -> p.getRut().equalsIgnoreCase(rut));

        if (rutExiste) {
            mostrarError("Ya existe un proveedor con ese RUT.");
            return;
        }

        Proveedor proveedor = new Proveedor(rut, nombre);
        try {
            proveedorDao.insertar(proveedor);
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar el proveedor: " + e.getMessage());
            return;
        }

        cargarProveedores();
        txtRut.clear();
        txtNombre.clear();
        txtCorreo.clear();

        mostrarExito("Proveedor registrado correctamente.");
    }

    private Libro crearLibroDesdeFormulario() {
        String tipo = cbTipo.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: selecciona Nuevo o Usado.");
        }

        String codigo = normalizarCodigo(txtCodigo.getText());
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();
        String editorial = txtEditorial.getText().trim();

        if (titulo.isEmpty()) {
            throw new IllegalArgumentException("Título: no puede estar vacío.");
        }
        if (autor.isEmpty()) {
            throw new IllegalArgumentException("Autor: no puede estar vacío.");
        }
        if (editorial.isEmpty()) {
            throw new IllegalArgumentException("Editorial: no puede estar vacía.");
        }

        int paginas;
        double precioBase;

        try {
            paginas = Integer.parseInt(txtPaginas.getText().trim());
            precioBase = Double.parseDouble(txtPrecio.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Páginas y precio base deben ser números válidos.");
        }

        Proveedor proveedor = cbProveedor.getValue();
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor: selecciona uno.");
        }

        if ("Nuevo".equals(tipo)) {
            int garantia;

            try {
                garantia = Integer.parseInt(txtGarantia.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Garantía: ingresa un número entre 0 y 12.");
            }

            return new LibroNuevo(codigo, titulo, autor, paginas, precioBase, editorial, proveedor, garantia);
        }

        if ("Usado".equals(tipo)) {
            String conservacion = cbConservacion.getValue();

            if (conservacion == null) {
                throw new IllegalArgumentException("Conservación: selecciona EXCELENTE, BUENO o REGULAR.");
            }

            return new LibroUsado(codigo, titulo, autor, paginas, precioBase, editorial, proveedor, conservacion);
        }

        throw new IllegalArgumentException("Tipo de libro no reconocido.");
    }


    // Cambia el codigo al formato esperado
    private String normalizarCodigo(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Código: no puede estar vacío.");
        }

        String codigo = texto.trim().toUpperCase();

        if (codigo.matches("[A-Z]-\\d")) {
            codigo = codigo.substring(0, 2) + "0" + codigo.substring(2);
        }

        return codigo;
    }

    private void limpiarFormulario() {
        libroEnEdicion = null;
        txtCodigo.setDisable(false);
        tblInventario.getSelectionModel().clearSelection();

        txtCodigo.clear();
        txtTitulo.clear();
        txtAutor.clear();
        txtPaginas.clear();
        txtEditorial.clear();
        txtPrecio.clear();
        txtGarantia.clear();

        cbTipo.setValue("Nuevo");
        cbConservacion.getSelectionModel().clearSelection();
        cbProveedor.getSelectionModel().clearSelection();

        actualizarCamposPorTipo();

        lblPrecioVenta.setText("Precio de venta: —");
        lblDescripcion.setText("Descripción: —");
        lblMensaje.setText("");
        lblMensaje.setStyle("");
    }

    private void cargarProveedores() {
        try {
            proveedores.setAll(proveedorDao.obtenerTodos());
        } catch (PersistenciaException e) {
            proveedores.clear();
            mostrarError("Error al cargar proveedores: " + e.getMessage());
        }
    }

    private boolean recargarTabla() {
        try {
            libros.setAll(dao.obtenerTodos());
            return true;
        } catch (PersistenciaException e) {
            libros.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
            return false;
        }
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));

        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));

        colTipo.setCellValueFactory(d -> {
            Libro libro = d.getValue();
            String tipo = libro instanceof LibroNuevo ? "Nuevo" : "Usado";
            return new SimpleStringProperty(tipo);
        });

        colProveedor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProveedor().getNombre()));

        colPrecio.setCellValueFactory(d -> new SimpleStringProperty(formatearPrecio(d.getValue().calcularPrecioVenta())));

        tblInventario.setItems(libros);
    }

    private String formatearPrecio(double precio) {
        NumberFormat formato = NumberFormat.getIntegerInstance(
                Locale.forLanguageTag("es-CL"));
        return "$" + formato.format(precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }

}
