package com.example.entrelibros.dao;

import com.example.entrelibros.config.ConexionBD;
import com.example.entrelibros.model.PersistenciaException;
import com.example.entrelibros.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDaoBD implements ProveedorDAO {

    @Override
    public List<Proveedor> obtenerTodos() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT rut, nombre FROM proveedor ORDER BY nombre ASC";
        try (Connection con = ConexionBD.conn();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String rut = rs.getString("rut");
                String nombre = rs.getString("nombre");
                proveedores.add(new Proveedor(rut, nombre));
            }
            return proveedores;
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al obtener los proveedores desde la base de datos.", ex);
        }
    }

    @Override
    public void insertar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedor (rut, nombre) VALUES (?, ?)";
        try (Connection conexion = ConexionBD.conn();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getNombre());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al insertar el proveedor en la base de datos.", ex);
        }
    }

    @Override
    public void actualizar(Proveedor proveedor) {
        String sql = "UPDATE proveedor SET nombre = ? WHERE rut = ?";
        try (Connection con = ConexionBD.conn();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el proveedor en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String rut) {
        String sql = "DELETE FROM proveedor WHERE rut = ?";
        try (Connection con = ConexionBD.conn();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible eliminar", ex);
        }
    }
}
