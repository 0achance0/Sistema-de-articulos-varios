/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.componentes;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JComboBox;

import com.tecnm.ventas.dao.FamiliaDAO;
import com.tecnm.ventas.entidades.Familia;

//ComboBox de objetos Familia que se llena solo desde la base; con conTodos agrega la opcion "(Todos)" con ID 0
public class ComboFamilia extends JComboBox<Familia> {

	private static final long serialVersionUID = 1L;

	private boolean conTodos;
	private FamiliaDAO familiaDAO = new FamiliaDAO();

	public ComboFamilia() {
		this(false);
	}

	public ComboFamilia(boolean conTodos) {
		this.conTodos = conTodos;
		setFont(new Font("Tahoma", Font.PLAIN, 13));
		setBackground(Color.WHITE);
		CargaFamilias();
	}

	public void CargaFamilias() {
		removeAllItems();
		if (conTodos)
			addItem(new Familia(0, "(Todos)"));
		for (Familia familia : familiaDAO.consultarFamilias())
			addItem(familia);
	}

	public Familia getFamiliaSeleccionada() {
		return (Familia) getSelectedItem();
	}

	public void SeleccionaPorId(int famId) {
		for (int i = 0; i < getItemCount(); i++) {
			if (getItemAt(i).getFamId() == famId)
				setSelectedIndex(i);
		}
	}
}
