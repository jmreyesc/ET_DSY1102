package com.example.entrelibros.dao;

import com.example.entrelibros.model.Libro;

import java.util.List;

public interface LibroDAO {
    List<Libro> obtenerTodos();

    void insertar(Libro equipo);

    void actualizar(Libro equipo);

    void eliminar(String codigo);

}
