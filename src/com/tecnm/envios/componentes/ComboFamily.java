package com.tecnm.envios.componentes;

import java.sql.SQLException;
import java.util.List;

import javax.swing.JComboBox;

import com.tecnm.envios.dao.FamilyDAO;
import com.tecnm.envios.entidades.Family;

// Es el combo de la talba Familias que se carga directamente de la base de datos
public class ComboFamily extends JComboBox<Family> {

    private static final long serialVersionUID = 1L;

    // carga aquí todas las familias de la tabla por medio de la clase de FamilyDAO
    public void loadFromDB() throws SQLException {
        load(new FamilyDAO().getAll());
    }

    // Aquí llena el combo con los datos que trae de la base de datos
    public void load(List<Family> families) {
        removeAllItems();
        for (Family c : families) {
            addItem(c);
        }
    }

    // Manda lo que se seleccionó del combo de familia
    public Family getSelectedFamily() {
        return (Family) getSelectedItem();
    }

    // Selecciona la familia que hay con el id que se pasa si existiera en la tabla
    public void selectById(int id) {
        for (int i = 0; i < getItemCount(); i++) {
            if (getItemAt(i).getFamId() == id) {
                setSelectedIndex(i);
                return;
            }
        }
    }
}