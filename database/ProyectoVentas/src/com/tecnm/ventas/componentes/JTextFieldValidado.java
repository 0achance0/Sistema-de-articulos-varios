/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

import com.tecnm.ventas.utilerias.Validaciones;

//Campo de texto que pasa a mayusculas, limita la longitud y puede ser obligatorio
public class JTextFieldValidado extends JTextField {

	private static final long serialVersionUID = 1L;

	public static final Border BORDE_CAMPO = BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(0xBEC4CC)), BorderFactory.createEmptyBorder(4, 6, 4, 6));
	public static final Border BORDE_ERROR = BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(0x991B1B), 2), BorderFactory.createEmptyBorder(3, 5, 3, 5));

	private int longitudMaxima; //0 = sin limite
	private boolean obligatorio;
	private boolean mayusculas;
	private String nombreCampo;
	private String mensajeError;
	private String placeholder = ""; //texto gris de ejemplo mientras el campo esta vacio

	public JTextFieldValidado(int columnas, int longitudMaxima, boolean obligatorio) {
		super(columnas);
		this.longitudMaxima = longitudMaxima;
		this.obligatorio = obligatorio;
		mayusculas = true;
		nombreCampo = "campo";
		mensajeError = "";

		setFont(new Font("Tahoma", Font.PLAIN, 13));
		setForeground(new Color(0x1F2937));
		setBorder(BORDE_CAMPO);
		setDocument(new DocumentoValidado());
	}

	public boolean EsValido() {
		boolean valido = !(obligatorio && Validaciones.EsVacio(getText()));
		mensajeError = valido ? "" : "El campo " + nombreCampo + " es obligatorio";
		setBorder(valido ? BORDE_CAMPO : BORDE_ERROR);
		return valido;
	}

	public void Limpia() {
		setText("");
		mensajeError = "";
		setBorder(BORDE_CAMPO);
	}

	public String getTextoLimpio() {
		return getText().trim();
	}

	public void setMayusculas(boolean mayusculas) {
		this.mayusculas = mayusculas;
	}

	public void setNombreCampo(String nombreCampo) {
		this.nombreCampo = nombreCampo;
	}

	public String getMensajeError() {
		return mensajeError;
	}

	public void setPlaceholder(String placeholder) {
		this.placeholder = placeholder;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		PintaPlaceholder(this, g, placeholder);
	}

	//Es estatico para que tambien lo use el campo de contraseña, que no es un JTextFieldValidado
	public static void PintaPlaceholder(JTextField campo, Graphics g, String texto) {
		if (texto.isEmpty() || campo.getDocument().getLength() > 0)
			return;

		FontMetrics medidas = g.getFontMetrics(campo.getFont());
		((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setFont(campo.getFont());
		g.setColor(new Color(0x9CA3AF));
		g.drawString(texto, campo.getInsets().left, (campo.getHeight() - medidas.getHeight()) / 2 + medidas.getAscent());
	}

	//Todo el texto que entra (al escribir, pegar o con setText) pasa por insertString
	private class DocumentoValidado extends PlainDocument {

		private static final long serialVersionUID = 1L;

		@Override
		public void insertString(int posicion, String texto, AttributeSet atributos) throws BadLocationException {
			if (texto == null)
				return;
			if (mayusculas)
				texto = texto.toUpperCase();
			if (longitudMaxima > 0 && getLength() + texto.length() > longitudMaxima)
				texto = texto.substring(0, longitudMaxima - getLength());
			super.insertString(posicion, texto, atributos);
		}
	}
}
