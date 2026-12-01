/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.entidades;

public class Familia {

	private int famId;
	private String famNombre;

	public Familia() {
		famId = 0;
		famNombre = "";
	}

	public Familia(int famId, String famNombre) {
		this.famId = famId;
		this.famNombre = famNombre;
	}

	public int getFamId() {
		return famId;
	}

	public void setFamId(int famId) {
		this.famId = famId;
	}

	public String getFamNombre() {
		return famNombre;
	}

	public void setFamNombre(String famNombre) {
		this.famNombre = famNombre;
	}

	//El ComboBox muestra lo que regresa toString()
	@Override
	public String toString() {
		return famNombre;
	}
}
