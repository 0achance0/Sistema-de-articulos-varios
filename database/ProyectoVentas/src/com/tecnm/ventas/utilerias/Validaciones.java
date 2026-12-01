/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.utilerias;

import java.math.BigDecimal;

public class Validaciones {

	public static boolean EsVacio(String texto) {
		return texto == null || texto.trim().isEmpty();
	}

	//Monto valido un numero que no sea negativo
	public static boolean EsMontoValido(String texto) {
		try {
			BigDecimal monto = new BigDecimal(texto.trim());
			return monto.signum() >= 0;
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
