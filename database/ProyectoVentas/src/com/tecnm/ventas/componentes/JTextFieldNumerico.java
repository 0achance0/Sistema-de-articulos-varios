/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.componentes;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;

import javax.swing.JTextField;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

import com.tecnm.ventas.utilerias.Validaciones;

//Campo de texto que solo acepta numeros con punto decimal (por default dinero: 10 enteros y 2 decimales)
public class JTextFieldNumerico extends JTextField {

	private static final long serialVersionUID = 1L;

	private int enterosMaximos;
	private int decimalesMaximos;
	private boolean obligatorio;
	private String nombreCampo;
	private String mensajeError;

	public JTextFieldNumerico(int columnas, int enterosMaximos, int decimalesMaximos, boolean obligatorio) {
		super(columnas);
		this.enterosMaximos = enterosMaximos;
		this.decimalesMaximos = decimalesMaximos;
		this.obligatorio = obligatorio;
		nombreCampo = "campo";
		mensajeError = "";

		setFont(new Font("Tahoma", Font.PLAIN, 13));
		setForeground(new Color(0x1F2937));
		setBorder(JTextFieldValidado.BORDE_CAMPO);
		setHorizontalAlignment(JTextField.RIGHT);
		setDocument(new DocumentoNumerico());
	}

	public JTextFieldNumerico(int columnas) {
		this(columnas, 10, 2, true);
	}

	public boolean EsValido() {
		boolean vacio = Validaciones.EsVacio(getText());
		mensajeError = "";
		if (vacio && obligatorio)
			mensajeError = "El campo " + nombreCampo + " es obligatorio";
		else if (!vacio && !Validaciones.EsMontoValido(getText()))
			mensajeError = "El campo " + nombreCampo + " no tiene un formato de dinero valido (ejemplo: 1500.50)";

		boolean valido = mensajeError.isEmpty();
		setBorder(valido ? JTextFieldValidado.BORDE_CAMPO : JTextFieldValidado.BORDE_ERROR);
		return valido;
	}

	//Regresa null si esta vacio o no es valido
	public BigDecimal getValor() {
		if (!Validaciones.EsMontoValido(getText()))
			return null;
		return new BigDecimal(getText().trim());
	}

	public void setValor(BigDecimal valor) {
		setText(valor.toPlainString());
	}

	public void Limpia() {
		setText("");
		mensajeError = "";
		setBorder(JTextFieldValidado.BORDE_CAMPO);
	}

	public void setNombreCampo(String nombreCampo) {
		this.nombreCampo = nombreCampo;
	}

	public String getMensajeError() {
		return mensajeError;
	}

	//Acepta numeros a medias como "12." porque se escribe letra por letra
	private boolean EsNumeroParcial(String texto) {
		int puntos = 0;
		int enteros = 0;
		int decimales = 0;

		for (char letra : texto.toCharArray()) {
			if (letra == '.')
				puntos++;
			else if (Character.isDigit(letra)) {
				if (puntos == 0)
					enteros++;
				else
					decimales++;
			} else
				return false;
		}
		return puntos <= 1 && enteros <= enterosMaximos && decimales <= decimalesMaximos;
	}

	private class DocumentoNumerico extends PlainDocument {

		private static final long serialVersionUID = 1L;

		@Override
		public void insertString(int posicion, String texto, AttributeSet atributos) throws BadLocationException {
			if (texto == null)
				return;
			String actual = getText(0, getLength());
			String nuevo = actual.substring(0, posicion) + texto + actual.substring(posicion);
			if (EsNumeroParcial(nuevo))
				super.insertString(posicion, texto, atributos);
		}
	}
}
