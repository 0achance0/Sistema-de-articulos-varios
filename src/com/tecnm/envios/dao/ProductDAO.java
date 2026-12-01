package com.tecnm.envios.dao;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.tecnm.envios.conexion.DBConnection;
import com.tecnm.envios.entidades.Product;

// Aquí accederemos a los datos de la tabla 'artículos'
// cada método abre su conexión y la cierra consigo mismo al final
public class ProductDAO {

    private static final String SELECT_BASE =
            "SELECT a.artid, a.artnombre, a.artdescripcion, a.artprecio, a.artTamano, "
          + "a.famid, f.famnombre "
          + "FROM articulos a INNER JOIN familias f ON f.famid = a.famid";

    // Método para insertar un nuevo producto y mostrar la clave o primarykey generada automáticamente
    public int save(Product product) throws SQLException {
        try (Connection con = DBConnection.open();
             CallableStatement cs = con.prepareCall("{call Sp_Mttoarticulos(?,?,?,?,?,?)}")) {

            fillCall(cs, 0, product); // id 0 does not exist, so the procedure inserts
            executeAll(cs);
            return cs.getInt(1);
        }
    }

    // Método para actualizar o editar un producto ya registrado
    public void update(Product product) throws SQLException {
        try (Connection con = DBConnection.open();
             CallableStatement cs = con.prepareCall("{call Sp_Mttoarticulos(?,?,?,?,?,?)}")) {

            fillCall(cs, product.getId(), product);
            executeAll(cs);
        }
    }

    // Lee cada resultado que se produce en un procedimiento almacenado
    private void executeAll(CallableStatement cs) throws SQLException {
        boolean isResultSet = cs.execute();
        while (true) {
            if (isResultSet) { // Si es verdadero es porque es una tabla y no queremos ese resultado
                cs.getResultSet().close();
            } else if (cs.getUpdateCount() == -1) { // Cuando llega a -1 es porque ya no hay más resultados
                break;
            }
            isResultSet = cs.getMoreResults(); // Leemos la fila que arroja
        }
    }

    // Ponemos los 6 parámetros que lleva el procedimiento almacenado que se llama SP_Mttoarticulos
    private void fillCall(CallableStatement cs, int id, Product p) throws SQLException {
        cs.registerOutParameter(1, Types.INTEGER); // Dice que en este caso el parámetro 1 es de salida
        cs.setInt(1, id); // aquí recibe el parámetro de id en caso de ser nuevo es 0 y si es para actualizarse es el id a actualizar
        cs.setString(2, p.getName());
        cs.setString(3, p.getDescription());
        cs.setBigDecimal(4, BigDecimal.valueOf(p.getPrice()));
        cs.setString(5, String.valueOf(p.getSize()));
        cs.setInt(6, p.getFamilyId());
    }

    // Método para mostrar el producto que se está buscando de acuerdo al id
    public Product search(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE a.artid = ?";

        try (Connection con = DBConnection.open();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // Elimina el artículo de forma física (hard delete)
    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.open();
             PreparedStatement ps = con.prepareStatement("DELETE FROM articulos WHERE artid = ?")) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Combined filters. A null or empty name/description, or a null familyId, means "no filter".
     */
    public List<Product> query(String name, String description, Integer familyId) throws SQLException {
        // Aquí va la consulta fija y el where ayuda a que se le pueda agregar el filtro nuevo (de los if) sin hacer más comparaciones
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        // los parámetros que llevará la consulta los ?
        List<Object> params = new ArrayList<>();

        // Cada if agrega como otra 'instrucción' a lo que hay en 'sql' y le indica el valor al parámetro que le puso
        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND a.artnombre LIKE ?");
            params.add("%" + name.trim() + "%");
        }
        if (description != null && !description.trim().isEmpty()) {
            sql.append(" AND a.artdescripcion LIKE ?");
            params.add("%" + description.trim() + "%");
        }
        if (familyId != null) {
            sql.append(" AND a.famid = ?");
            params.add(familyId);
        }
        // este es el default si no entra en los if
        sql.append(" ORDER BY a.artid");


        List<Product> products = new ArrayList<>();
        // Se llenan los parámetros 
        try (Connection con = DBConnection.open();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) { // Aquí se va registrar cada resultado obtenido de la consulta (cada tupla)
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        }
        return products;
    }

    // Cada tupla que llega del ResultSet se convierte a producto
    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("artid"));
        p.setName(rs.getString("artnombre"));
        p.setDescription(rs.getString("artdescripcion"));
        p.setPrice(rs.getBigDecimal("artprecio").doubleValue());
        p.setSize(rs.getString("artTamano").charAt(0));
        p.setFamilyId(rs.getInt("famid"));
        p.setFamilyName(rs.getString("famnombre"));
        return p;
    }
}