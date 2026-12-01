/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.entidades;

import java.math.BigDecimal;

public class Articulo {

	private int artId; //0 = articulo que todavia no esta en la base
	private String artNombre;
	private String artDescripcion;
	private BigDecimal artPrecio;
	private char artTamano; //C, M o G
	private Familia familia;

	public Articulo() {
		artId = 0;
		artNombre = "";
		artDescripcion = "";
		artPrecio = BigDecimal.ZERO;
		artTamano = 'C';
		familia = new Familia();
	}

	public Articulo(int artId, String artNombre, String artDescripcion, BigDecimal artPrecio, char artTamano,
			Familia familia) {
		this.artId = artId;
		this.artNombre = artNombre;
		this.artDescripcion = artDescripcion;
		this.artPrecio = artPrecio;
		this.artTamano = artTamano;
		this.familia = familia;
	}

	public int getArtId() {
		return artId;
	}

	public void setArtId(int artId) {
		this.artId = artId;
	}

	public String getArtNombre() {
		return artNombre;
	}

	public void setArtNombre(String artNombre) {
		this.artNombre = artNombre;
	}

	public String getArtDescripcion() {
		return artDescripcion;
	}

	public void setArtDescripcion(String artDescripcion) {
		this.artDescripcion = artDescripcion;
	}

	public BigDecimal getArtPrecio() {
		return artPrecio;
	}

	public void setArtPrecio(BigDecimal artPrecio) {
		this.artPrecio = artPrecio;
	}

	public char getArtTamano() {
		return artTamano;
	}

	public void setArtTamano(char artTamano) {
		this.artTamano = artTamano;
	}

	public Familia getFamilia() {
		return familia;
	}

	public void setFamilia(Familia familia) {
		this.familia = familia;
	}

	//Nombre completo del tamaño para las tablas
	public String getTamanoCompleto() {
		if (artTamano == 'C')
			return "Chico";
		if (artTamano == 'M')
			return "Mediano";
		return "Grande";
	}
}
