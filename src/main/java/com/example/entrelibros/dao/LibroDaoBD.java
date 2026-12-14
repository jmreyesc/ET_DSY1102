package com.example.entrelibros.dao;

import com.example.entrelibros.config.ConexionBD;
import com.example.entrelibros.model.Libro;
import com.example.entrelibros.model.LibroNuevo;
import com.example.entrelibros.model.LibroUsado;
import com.example.entrelibros.model.PersistenciaException;
import com.example.entrelibros.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LibroDaoBD implements LibroDAO {

    @Override
    public List<Libro> obtenerTodos() {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT l.codigo, l.titulo, l.autor, l.paginas, l.precio_base, " +
                "l.estado, l.editorial, l.rut_proveedor, p.nombre AS nombre_proveedor, " +
                "l.tipo_libro, l.garantia_meses, l.conservacion " +
                "FROM libro l " +
                "JOIN proveedor p ON l.rut_proveedor = p.rut " +
                "ORDER BY l.codigo ASC";
        try (Connection con = ConexionBD.conn();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String titulo = rs.getString("titulo");
                String autor = rs.getString("autor");
                int paginas = rs.getInt("paginas");
                double precioBase = rs.getDouble("precio_base");
                String estado = rs.getString("estado");
                String editorial = rs.getString("editorial");
                String rutProveedor = rs.getString("rut_proveedor");
                String nombreProveedor = rs.getString("nombre_proveedor");
                String tipo = rs.getString("tipo_libro");

                Proveedor proveedor = new Proveedor(rutProveedor, nombreProveedor);

                if ("NUEVO".equals(tipo)) {
                    int garantiaMeses = rs.getInt("garantia_meses");
                    LibroNuevo libroNuevo = new LibroNuevo(codigo, titulo, autor, paginas, precioBase, editorial, proveedor, garantiaMeses);
                    libroNuevo.setEstado(estado);
                    libros.add(libroNuevo);
                } else if ("USADO".equals(tipo)) {
                    String conservacion = rs.getString("conservacion");
                    LibroUsado libroUsado = new LibroUsado(codigo, titulo, autor, paginas, precioBase, editorial, proveedor, conservacion);
                    libroUsado.setEstado(estado);
                    libros.add(libroUsado);
                } else {
                    throw new SQLException("Tipo desconocido: " + tipo);
                }
            }
            return libros;
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al obtener los libros desde la base de datos.", ex);
        }
    }

    @Override
    public void insertar(Libro libro) {
        String sql = "INSERT INTO libro " +
                "(codigo, titulo, autor, paginas, precio_base, estado, editorial, rut_proveedor, tipo_libro, garantia_meses, conservacion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.conn();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            if (libro instanceof LibroNuevo nuevo) {
                ps.setString(1, libro.getCodigo());
                ps.setString(2, libro.getTitulo());
                ps.setString(3, libro.getAutor());
                ps.setInt(4, libro.getPaginas());
                ps.setDouble(5, libro.getPrecioBase());
                ps.setString(6, libro.getEstado());
                ps.setString(7, libro.getEditorial());
                ps.setString(8, libro.getProveedor().getRut());
                ps.setString(9, "NUEVO");
                ps.setInt(10, nuevo.getGarantiaMeses());
                ps.setNull(11, Types.VARCHAR);
            } else if (libro instanceof LibroUsado usado) {
                ps.setString(1, libro.getCodigo());
                ps.setString(2, libro.getTitulo());
                ps.setString(3, libro.getAutor());
                ps.setInt(4, libro.getPaginas());
                ps.setDouble(5, libro.getPrecioBase());
                ps.setString(6, libro.getEstado());
                ps.setString(7, libro.getEditorial());
                ps.setString(8, libro.getProveedor().getRut());
                ps.setString(9, "USADO");
                ps.setNull(10, Types.NUMERIC);
                ps.setString(11, usado.getConservacion());
            } else {
                throw new IllegalArgumentException("Tipo de libro no válido.");
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al insertar el libro en la base de datos.", ex);
        }
    }

    @Override
    public void actualizar(Libro libro) {
        String sql = "UPDATE libro SET titulo = ?, autor = ?, paginas = ?, precio_base = ?, estado = ?, editorial = ?, rut_proveedor = ?, tipo_libro = ?, garantia_meses = ?, conservacion = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.conn();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setInt(3, libro.getPaginas());
            ps.setDouble(4, libro.getPrecioBase());
            ps.setString(5, libro.getEstado());
            ps.setString(6, libro.getEditorial());
            ps.setString(7, libro.getProveedor().getRut());

            if (libro instanceof LibroNuevo nuevo) {
                ps.setString(8, "NUEVO");
                ps.setInt(9, nuevo.getGarantiaMeses());
                ps.setNull(10, Types.VARCHAR);
                ps.setString(11, libro.getCodigo());
                ps.executeUpdate();
            } else if (libro instanceof LibroUsado usado) {
                ps.setString(8, "USADO");
                ps.setNull(9, Types.NUMERIC);
                ps.setString(10, usado.getConservacion());
                ps.setString(11, libro.getCodigo());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el libro en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM libro WHERE codigo = ?";
        try (Connection con = ConexionBD.conn();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible eliminar", ex);
        }
    }
}
