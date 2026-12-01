package com.tecnm.envios.vistas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import com.tecnm.envios.componentes.ComboFamily;
import com.tecnm.envios.componentes.JTextFieldNumerico;
import com.tecnm.envios.componentes.JTextFieldValidado;
import com.tecnm.envios.componentes.PanelBotonesCRUD;
import com.tecnm.envios.dao.ProductDAO;
import com.tecnm.envios.entidades.Product;
import com.tecnm.envios.utilerias.Icons;
import com.tecnm.envios.utilerias.Messages;
import com.tecnm.envios.utilerias.Styles;
import com.tecnm.envios.utilerias.Validations;

// Pantalla en donde se hace toda la administración de los productos (agregar, checar y modificar, etc)
public class FrmArticles extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final ProductDAO productDAO = new ProductDAO();

    private JTextField txtId;
    private JTextFieldValidado txtName, txtDescription;
    private JRadioButton rbSmall, rbMedium, rbLarge;
    private JTextFieldNumerico txtPrice;
    private ComboFamily cmbFamily;
    private PanelBotonesCRUD buttonsPanel;
    private JMenuBar menuBar;
    private JMenu fileMenu;
    private JMenuItem miSearch, miExit;
    private JPanel pnlSize, container, pnlForm;

    public FrmArticles() {
        super("Product Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        Icons.setWindowIcon(this, "super.png");
        initComponents();
        pack();
        setLocationRelativeTo(null);
        loadFamilies();
    }

    private void initComponents() {
        // Menu
        menuBar = new JMenuBar();
        menuBar.setBackground(Styles.BLUE);
        fileMenu = new JMenu("File");
        miSearch = new JMenuItem("Search Products");
        miSearch.setIcon(Icons.load("products.png", 25));
        miExit = new JMenuItem("Exit");
        miExit.setIcon(Icons.load("exit.png", 25));
        miSearch.addActionListener(this);
        miExit.addActionListener(this);
        fileMenu.add(miSearch);
        fileMenu.addSeparator();
        fileMenu.add(miExit);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // Campos para registrar la información
        txtId = new JTextField(8);
        txtId.setEditable(false); // la clave la regresa Sp_Mttoarticulos
        txtName = new JTextFieldValidado(50);
        txtName.setColumns(30);
        txtDescription = new JTextFieldValidado(500);
        txtDescription.setColumns(30);
        txtPrice = new JTextFieldNumerico(10, 2);
        cmbFamily = new ComboFamily();

        rbSmall = new JRadioButton("Small", true);
        rbMedium = new JRadioButton("Medium");
        rbLarge = new JRadioButton("Large");
        ButtonGroup sizeGroup = new ButtonGroup();
        sizeGroup.add(rbSmall);
        sizeGroup.add(rbMedium);
        sizeGroup.add(rbLarge);
        pnlSize = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlSize.add(rbSmall);
        pnlSize.add(rbMedium);
        pnlSize.add(rbLarge);

        // panel en donde aparecerán los campos para registrar la información
        pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Product Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        row(pnlForm, gbc, 0, "ID:", txtId);
        row(pnlForm, gbc, 1, "Name:", txtName);
        row(pnlForm, gbc, 2, "Description:", txtDescription);
        row(pnlForm, gbc, 3, "Size:", pnlSize);
        row(pnlForm, gbc, 4, "Price:", txtPrice);
        row(pnlForm, gbc, 5, "Family:", cmbFamily);

        // Botones que forman lo que lleva el CRUD (de los componentes que pide el PDF)
        buttonsPanel = new PanelBotonesCRUD();
        buttonsPanel.setListener(this);

        container = new JPanel(new BorderLayout());
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        container.add(pnlForm, BorderLayout.CENTER);

        add(container, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    // Método para darle organización al GridBagLayout del panel donde estarán los componentes
    private void row(JPanel p, GridBagConstraints gbc, int row, String text, Component field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        p.add(new JLabel(text), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, gbc);
    }

    // Método que carga las 'familias' de la tabla 'Familias' de la base de datos
    private void loadFamilies() {
        try {
            cmbFamily.loadFromDB();
        } catch (Exception ex) {
            Messages.error(this, "Could not load the families:\n" + ex.getMessage());
        }
    }

    // Método que realiza el comportamiento de limpiar los campos que se llenaron
    public void clean() {
        txtId.setText("");
        txtName.setText("");
        txtDescription.setText("");
        txtPrice.setText("");
        rbSmall.setSelected(true);
        if (cmbFamily.getItemCount() > 0) {
            cmbFamily.setSelectedIndex(0);
        }
        txtName.requestFocus();
    }

    // Método para validar que los campos de la vista tengan datos para poder hacer el guardado por ejemplo
    private boolean checkFields() {
        Validations v = new Validations()
                .check(txtName.issValid(), "Name is required")
                .check(txtDescription.issValid(), "Description is required")
                .check(txtPrice.issValid(), "Price is required")
                .check(cmbFamily.getSelectedFamily() != null, "Select a family");

        if (!v.isValid()) {
            Messages.warning(this, v.getErrors());
            return false;
        }
        return true;
    }

    /** Builds a Product from the form controls (the form must be valid). */
    // 
    private Product buildProduct() {
        Product p = new Product();
        p.setName(getProductName());
        p.setDescription(getProductDescription());
        p.setPrice(getPrice());
        p.setSize(getArtSize());
        p.setFamilyId(cmbFamily.getSelectedFamily().getFamId());
        if (!txtId.getText().isEmpty()) {
            p.setId(Integer.parseInt(txtId.getText()));
        }
        return p;
    }

    // Método que al recuperar la información del producto la muestra en los campos del panel
    private void fillForm(Product p) {
        txtId.setText(String.valueOf(p.getId()));
        txtName.setText(p.getName());
        txtDescription.setText(p.getDescription());
        txtPrice.setText(String.format(Locale.US, "%.2f", p.getPrice()));
        switch (p.getSize()) {
            case 'M': rbMedium.setSelected(true); break;
            case 'G': rbLarge.setSelected(true);  break;
            default:  rbSmall.setSelected(true);  break;
        }
        cmbFamily.selectById(p.getFamilyId());
    }

    // Método que guarda el producto descrito, en la base de datos
    private void saveProduct() {
        if (!checkFields()) {
            return;
        }
        try {
            Product p = buildProduct();
            if (txtId.getText().isEmpty()) {
                int newId = productDAO.save(p);
                txtId.setText(String.valueOf(newId));
                Messages.info(this, "Product saved with ID " + newId + ".");
            } else {
                productDAO.update(p);
                Messages.info(this, "Product updated.");
            }
        } catch (Exception ex) {
            Messages.error(this, "Could not save the product:\n" + ex.getMessage());
        }
    }

    // Método que realiza el proceso de buscar un producto de acuerdo al ID
    private void searchProduct() {
        String input = Messages.input(this, "Enter the product ID:");
        if (input == null) {
            return;
        }
        int id;
        try {
            id = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            Messages.warning(this, "The ID must be a whole number.");
            return;
        }
        try {
            Product p = productDAO.search(id);
            if (p == null) {
                Messages.info(this, "No product found with ID " + id + ".");
            } else {
                fillForm(p);
            }
        } catch (Exception ex) {
            Messages.error(this, "Could not search the product:\n" + ex.getMessage());
        }
    }

    // Método que permite hacer la eliminación de un producto, siendo una eliminación simple en la que realmente se cambia el estatus
    private void deleteProduct() {
        if (txtId.getText().isEmpty()) {
            Messages.warning(this, "Search for a product first.");
            return;
        }
        if (!Messages.confirm(this, "Are you sure you want to delete this product?")) {
            return;
        }
        try {
            if (productDAO.delete(Integer.parseInt(txtId.getText()))) {
                Messages.info(this, "Product deleted.");
                clean();
            } else {
                Messages.warning(this, "The product no longer exists.");
            }
        } catch (Exception ex) {
            Messages.error(this, "Could not delete the product:\n" + ex.getMessage());
        }
    }

    // Aquí se generan los comportamientos de acuerdo a los eventos conforme a la fuente del evento
    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();

        if (o == buttonsPanel.getBtnNew() || o == buttonsPanel.getBtnClean()) {
            clean();
        } else if (o == buttonsPanel.getBtnSave()) {
            saveProduct();
        } else if (o == buttonsPanel.getBtnSearch()) {
            searchProduct();
        } else if (o == buttonsPanel.getBtnDelete()) {
            deleteProduct();
        } else if (o == miSearch) {
            new FrmConsultArticles(this).setVisible(true);
        } else if (o == miExit) {
            System.exit(0);
        }
    }

    // Los getters son para obtener los datos que el usuario escribe en los campos 
    public String getProductName()        { return txtName.getText().trim(); }
    public String getProductDescription() { return txtDescription.getText().trim(); }
    public double getPrice()              { return txtPrice.gettValue(); }

    // Método simplemente para indicar el tamaño del artículo de acuerdo a la opción del radio button seleccionado
    public char getArtSize() {
        if (rbMedium.isSelected()) return 'M';
        if (rbLarge.isSelected())  return 'G';
        return 'C';
    }

    // Método que regresa los grupos que se tienen en la base de datos por como 'departamento' de la tienda
    public ComboFamily getCmbFamily() { return cmbFamily; }
}