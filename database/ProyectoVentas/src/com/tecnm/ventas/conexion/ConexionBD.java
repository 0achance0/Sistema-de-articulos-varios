/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.tecnm.ventas.utilerias.Mensajes;

public class ConexionBD {

	public static String ControladorSQLServer = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

	private static String servidor;
	private static String DB;
	private static String usuarioDB;
	private static String passwordDB;

	@SuppressWarnings("finally")
	public static Connection GetConnection() {
		Connection conexion=null;
		try {
			Class.forName(ControladorSQLServer);
			String cadena = "jdbc:sqlserver://"+servidor+";databaseName="+DB+";encrypt=true;trustServerCertificate=true;loginTimeout=30";
			conexion=DriverManager.getConnection(cadena, usuarioDB, passwordDB);
		} catch(ClassNotFoundException ex) {
			Mensajes.MuestraError(null, "Error con la clase del driver de SQL Server: "+ex.getMessage());
			conexion=null;
		} catch(SQLException ex) {
			Mensajes.MuestraErrorSQL(null, ex);
			conexion=null;
		} catch(Exception ex) {
			Mensajes.MuestraError(null, "Error del programa: "+ex.getMessage());
			conexion=null;
		} finally {
			return conexion;
		}
	}

	public static void CierraConexion(Connection conexion) {
		try {
			if (conexion != null)
				conexion.close();
		} catch(Exception ex) {
			Mensajes.MuestraError(null, "Error al cerrar la conexion: "+ex.getMessage());
		}
	}

	public static String getServidor() {
		return servidor;
	}

	public static void setServidor(String servidor) {
		ConexionBD.servidor = servidor;
	}

	public static String getDB() {
		return DB;
	}

	public static void setDB(String DB) {
		ConexionBD.DB = DB;
	}

	public static void setUsuarioDB(String usuarioDB) {
		ConexionBD.usuarioDB = usuarioDB;
	}

	public static void setPasswordDB(String passwordDB) {
		ConexionBD.passwordDB = passwordDB;
	}
}
