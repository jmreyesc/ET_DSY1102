package com.example.entrelibros.controller;

import com.example.entrelibros.model.Libro;
import com.example.entrelibros.model.Proveedor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class mainController {
    @FXML private RadioButton rbLibro;
    @FXML private RadioButton rbProveedor;
    @FXML private VBox formularioLibro;
    @FXML private VBox formularioProveedor;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtPaginas;
    @FXML private TextField publisherField;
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
    @FXML private TableColumn<Libro, String> colEstado;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;

    private final ObservableList<Proveedor> proveedores =
            FXCollections.observableArrayList();
    private final ObservableList<Libro> libros =
            FXCollections.observableArrayList();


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

        cbConservacion.setItems(FXCollections.observableArrayList(
                "EXCELENTE", "BUENO", "REGULAR"));

        cbProveedor.setItems(proveedores);
    }

    private void actualizarCamposPorTipo() {
        boolean esNuevo = "Nuevo".equals(cbTipo.getValue());
        boolean esUsada = "Usado".equals(cbTipo.getValue());
        libroNuevo.setDisable(!esNuevo);
        libroUsado.setDisable(!esUsada);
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
