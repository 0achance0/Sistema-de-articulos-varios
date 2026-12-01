/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.tecnm.ventas.conexion.ConexionBD;
import com.tecnm.ventas.entidades.Familia;
import com.tecnm.ventas.utilerias.Mensajes;

public class FamiliaDAO {

	public List<Familia> consultarFamilias() {
		List<Familia> familias = new ArrayList<>();
		Connection conexion = ConexionBD.GetConnection();
		if (conexion == null)
			return familias;

		String sql = "SELECT famid, famnombre FROM dbo.familias ORDER BY famid";
		try (PreparedStatement consulta = conexion.prepareStatement(sql); ResultSet resultado = consulta.executeQuery()) {
			while (resultado.next())
				familias.add(new Familia(resultado.getInt("famid"), resultado.getString("famnombre")));
		} catch (SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
		} finally {
			ConexionBD.CierraConexion(conexion);
		}
		return familias;
	}
}
