package com.tecnm.envios.componentes;

import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;

import com.tecnm.envios.utilerias.Styles;

// clase para general el panel con los botones crud que se necesitarán en el programa
public class PanelBotonesCRUD extends JPanel {

    private static final long serialVersionUID = 1L;

    private JButton btnNew, btnSave, btnSearch, btnDelete, btnClean;

    public PanelBotonesCRUD() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        btnNew = createButton("New");
        btnSave = createButton("Save");
        btnSearch = createButton("Search");
        btnDelete = createButton("Delete");
        btnClean = createButton("Clear");

        add(btnNew);
        add(btnSave);
        add(btnSearch);
        add(btnDelete);
        add(btnClean);
    }

    // Genera el botón con el diseño establecido para todo el programa
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        Styles.primaryButton(button);
        return button;
    }

    // Asigna escuchador a cada botón para cuando sea usado desencadene  un evento
    public void setListener(ActionListener al) {
        btnNew.addActionListener(al);
        btnSave.addActionListener(al);
        btnSearch.addActionListener(al);
        btnDelete.addActionListener(al);
        btnClean.addActionListener(al);
    }

    // Getters para obtener los botones
    public JButton getBtnNew()    { return btnNew; }
    public JButton getBtnSave()   { return btnSave; }
    public JButton getBtnSearch() { return btnSearch; }
    public JButton getBtnDelete() { return btnDelete; }
    public JButton getBtnClean()  { return btnClean; }
}