package com.example.entrelibros.dao;

import com.example.entrelibros.model.Proveedor;

import java.util.List;

public interface ProveedorDAO {
    List<Proveedor> obtenerTodos();

    void insertar(Proveedor proveedor);

    void actualizar(Proveedor proveedor);

    void eliminar(String rut);
}
