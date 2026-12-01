/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.tecnm.ventas.conexion.ConexionBD;
import com.tecnm.ventas.entidades.Articulo;
import com.tecnm.ventas.entidades.Familia;
import com.tecnm.ventas.utilerias.Mensajes;

public class ArticuloDAO {

	//El JOIN trae el nombre de la familia junto con cada articulo
	private static final String SQL_SELECT = "SELECT a.artid, a.artnombre, a.artdescripcion, a.artprecio, "
			+ "a.artTamaño AS tamano, a.famid, f.famnombre "
			+ "FROM dbo.articulos a INNER JOIN dbo.familias f ON f.famid = a.famid ";

	//Abre una conexion con los datos del login y revisa que el usuario tenga los permisos que usa el programa
	//HAS_PERMS_BY_NAME regresa 1 si tiene el permiso, 0 si no y NULL si el objeto no existe
	public boolean tienePermisos() {
		Connection conexion = ConexionBD.GetConnection();
		if (conexion == null)
			return false;

		String sql = "SELECT HAS_PERMS_BY_NAME('dbo.familias', 'OBJECT', 'SELECT'), "
				+ "HAS_PERMS_BY_NAME('dbo.articulos', 'OBJECT', 'SELECT'), "
				+ "HAS_PERMS_BY_NAME('dbo.articulos', 'OBJECT', 'DELETE'), "
				+ "HAS_PERMS_BY_NAME('dbo.Sp_Mttoarticulos', 'OBJECT', 'EXECUTE')";
		String[] permisos = { "SELECT sobre la tabla familias", "SELECT sobre la tabla articulos",
				"DELETE sobre la tabla articulos", "EXECUTE sobre el procedimiento Sp_Mttoarticulos" };
		String faltantes = "";

		try (Statement consulta = conexion.createStatement(); ResultSet resultado = consulta.executeQuery(sql)) {
			resultado.next();
			for (int i = 0; i < permisos.length; i++) {
				if (resultado.getInt(i + 1) != 1)
					faltantes += "\n- " + permisos[i];
			}
		} catch (SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
			return false;
		} finally {
			ConexionBD.CierraConexion(conexion);
		}

		if (!faltantes.isEmpty())
			Mensajes.MuestraError(null, "Al usuario le faltan permisos (o ejecuta primero los scripts de la carpeta sql):" + faltantes);
		return faltantes.isEmpty();
	}

	//El trigger no deja insertar directo, por eso guardar y actualizar usan el procedimiento
	public boolean guardar(Articulo articulo) {
		articulo.setArtId(0);
		return EjecutaProcedimiento(articulo);
	}

	public boolean actualizar(Articulo articulo) {
		return EjecutaProcedimiento(articulo);
	}

	//El primer parametro es de entrada y salida: entra con 0 (insertar) o con el ID (actualizar) y sale con el ID
	private boolean EjecutaProcedimiento(Articulo articulo) {
		Connection conexion = ConexionBD.GetConnection();
		if (conexion == null)
			return false;

		try (CallableStatement llamada = conexion.prepareCall("{call dbo.Sp_Mttoarticulos(?, ?, ?, ?, ?, ?)}")) {
			llamada.setInt(1, articulo.getArtId());
			llamada.registerOutParameter(1, Types.INTEGER);
			llamada.setString(2, articulo.getArtNombre());
			llamada.setString(3, articulo.getArtDescripcion());
			llamada.setBigDecimal(4, articulo.getArtPrecio());
			llamada.setString(5, String.valueOf(articulo.getArtTamano()));
			llamada.setInt(6, articulo.getFamilia().getFamId());
			llamada.execute();
			articulo.setArtId(llamada.getInt(1));
			return true;
		} catch (SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
			return false;
		} finally {
			ConexionBD.CierraConexion(conexion);
		}
	}

	//Regresa null si no existe o si hubo un error
	public Articulo buscar(int artId) {
		Connection conexion = ConexionBD.GetConnection();
		if (conexion == null)
			return null;

		try (PreparedStatement consulta = conexion.prepareStatement(SQL_SELECT + "WHERE a.artid = ?")) {
			consulta.setInt(1, artId);
			try (ResultSet resultado = consulta.executeQuery()) {
				if (resultado.next())
					return CreaArticulo(resultado);
			}
			Mensajes.MuestraInformacion(null, "No existe un articulo con el ID " + artId);
		} catch (SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
		} finally {
			ConexionBD.CierraConexion(conexion);
		}
		return null;
	}

	public boolean eliminar(int artId) {
		Connection conexion = ConexionBD.GetConnection();
		if (conexion == null)
			return false;

		try (PreparedStatement consulta = conexion.prepareStatement("DELETE FROM dbo.articulos WHERE artid = ?")) {
			consulta.setInt(1, artId);
			consulta.executeUpdate();
			return true;
		} catch (SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
			return false;
		} finally {
			ConexionBD.CierraConexion(conexion);
		}
	}

	public List<Articulo> consultar() {
		return consultar("", "", 0);
	}

	//Nombre y descripcion buscan el texto dentro del campo; si famId es 0 no se filtra por familia
	public List<Articulo> consultar(String nombre, String descripcion, int famId) {
		List<Articulo> articulos = new ArrayList<>();
		Connection conexion = ConexionBD.GetConnection();
		if (conexion == null)
			return articulos;

		String sql = SQL_SELECT + "WHERE a.artnombre LIKE ? AND a.artdescripcion LIKE ? AND (? = 0 OR a.famid = ?) "
				+ "ORDER BY a.artid";
		try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
			consulta.setString(1, "%" + nombre + "%");
			consulta.setString(2, "%" + descripcion + "%");
			consulta.setInt(3, famId);
			consulta.setInt(4, famId);
			try (ResultSet resultado = consulta.executeQuery()) {
				while (resultado.next())
					articulos.add(CreaArticulo(resultado));
			}
		} catch (SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
		} finally {
			ConexionBD.CierraConexion(conexion);
		}
		return articulos;
	}

	private Articulo CreaArticulo(ResultSet resultado) throws SQLException {
		Familia familia = new Familia(resultado.getInt("famid"), resultado.getString("famnombre"));
		return new Articulo(resultado.getInt("artid"), resultado.getString("artnombre"),
				resultado.getString("artdescripcion"), resultado.getBigDecimal("artprecio"),
				resultado.getString("tamano").charAt(0), familia);
	}
}
