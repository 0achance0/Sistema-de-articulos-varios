package com.tecnm.envios.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tecnm.envios.conexion.DBConnection;
import com.tecnm.envios.entidades.Family;

// Acceso a los datos de la tabla 'familias'
public class FamilyDAO {

    // Regresa cada familia ordenada por nombre
    public List<Family> getAll() throws SQLException {
        String sql = "SELECT famid, famnombre FROM familias ORDER BY famnombre";
        List<Family> families = new ArrayList<>();

        try (Connection con = DBConnection.open();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                families.add(new Family(rs.getInt("famid"), rs.getString("famnombre")));
            }
        }
        return families;
    }
}