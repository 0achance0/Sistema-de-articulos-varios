/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.utilerias;

import java.awt.Component;
import java.sql.SQLException;

import javax.swing.JOptionPane;

public class Mensajes {

	private static final String TITULO = "Sistema de Articulos - Ventas";

	public static void MuestraInformacion(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.INFORMATION_MESSAGE);
	}

	public static void MuestraAdvertencia(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.WARNING_MESSAGE);
	}

	public static void MuestraError(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.ERROR_MESSAGE);
	}

	public static boolean Confirma(Component padre, String pregunta) {
		int respuesta = JOptionPane.showConfirmDialog(padre, pregunta, TITULO, JOptionPane.YES_NO_OPTION);
		return respuesta == JOptionPane.YES_OPTION;
	}

	//Regresa null si el usuario cancela
	public static String PideTexto(Component padre, String mensaje) {
		return JOptionPane.showInputDialog(padre, mensaje, TITULO, JOptionPane.QUESTION_MESSAGE);
	}

	//getErrorCode es el numero de error de SQL Server: 18456 login fallido, 4060 base sin acceso, 50000 o mas mensajes propios
	public static void MuestraErrorSQL(Component padre, SQLException ex) {
		String texto = String.valueOf(ex.getMessage());
		String mensaje = "Error de base de datos: " + texto;

		if (ex.getErrorCode() == 18456)
			mensaje = "Usuario o contraseña incorrectos.";
		else if (ex.getErrorCode() == 4060)
			mensaje = "La base de datos no existe o el usuario no tiene acceso a ella.";
		else if (ex.getErrorCode() >= 50000)
			mensaje = texto;
		else if (texto.contains("TCP/IP"))
			mensaje = "No se pudo conectar con el servidor. Revisa el nombre o el puerto y que SQL Server este encendido.";

		MuestraError(padre, mensaje);
	}
}
