/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

//Los cinco botones de un CRUD. No sabe que hace cada uno: cada ventana les agrega su ActionListener
public class PanelBotonesCRUD extends JPanel {

	private static final long serialVersionUID = 1L;

	private JButton btnNuevo, btnGuardar, btnBuscar, btnEliminar, btnLimpiar;

	public PanelBotonesCRUD() {
		super(new BorderLayout());
		setOpaque(false);

		btnNuevo = CreaBoton("Nuevo", new Color(0x0F766E), "nuevo.png");
		btnGuardar = CreaBoton("Guardar", new Color(0x064E40), "guardar.png");
		btnBuscar = CreaBoton("Buscar", new Color(0x0369A1), "buscar.png");
		btnEliminar = CreaBoton("Eliminar", new Color(0x991B1B), "eliminar.png");

		//Limpiar es un cuadrado de 36 x 36 solo con el icono
		btnLimpiar = CreaBoton("", new Color(0x6B7280), "limpiar.png");
		btnLimpiar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		btnLimpiar.setPreferredSize(new Dimension(36, 36));
		btnLimpiar.setToolTipText("Limpiar");

		JPanel jpIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
		jpIzquierda.setOpaque(false);
		jpIzquierda.add(btnEliminar);
		jpIzquierda.add(btnBuscar);
		jpIzquierda.add(btnLimpiar);

		JPanel jpDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		jpDerecha.setOpaque(false);
		jpDerecha.add(btnNuevo);
		jpDerecha.add(btnGuardar);

		add(jpIzquierda, BorderLayout.WEST);
		add(jpDerecha, BorderLayout.EAST);
	}

	private JButton CreaBoton(String texto, Color color, String archivoIcono) {
		JButton boton = new JButton(texto);
		boton.setFont(new Font("Tahoma", Font.BOLD, 13));
		boton.setBackground(color);
		boton.setForeground(Color.WHITE);
		boton.setFocusPainted(false);
		boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

		URL ruta = getClass().getResource("/com/tecnm/ventas/recursos/iconos/" + archivoIcono);
		if (ruta != null)
			boton.setIcon(new ImageIcon(ruta));
		return boton;
	}

	//Los cinco botones usan el mismo listener; la ventana revisa evento.getSource()
	public void AgregaListener(ActionListener listener) {
		btnNuevo.addActionListener(listener);
		btnGuardar.addActionListener(listener);
		btnBuscar.addActionListener(listener);
		btnEliminar.addActionListener(listener);
		btnLimpiar.addActionListener(listener);
	}

	public JButton getBtnNuevo() {
		return btnNuevo;
	}

	public JButton getBtnGuardar() {
		return btnGuardar;
	}

	public JButton getBtnBuscar() {
		return btnBuscar;
	}

	public JButton getBtnEliminar() {
		return btnEliminar;
	}

	public JButton getBtnLimpiar() {
		return btnLimpiar;
	}
}
