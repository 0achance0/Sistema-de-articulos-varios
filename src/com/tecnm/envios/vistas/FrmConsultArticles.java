package com.tecnm.envios.vistas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.tecnm.envios.componentes.ComboFamily;
import com.tecnm.envios.componentes.JTextFieldValidado;
import com.tecnm.envios.dao.ProductDAO;
import com.tecnm.envios.entidades.Product;
import com.tecnm.envios.utilerias.Icons;
import com.tecnm.envios.utilerias.Messages;
import com.tecnm.envios.utilerias.Styles;

// Es la pantalla (como diálogo para no poder cerrar el programa si no se cierra primero esta) que muestra
// como tipo reporte de los artículos que hay en una JTable
public class FrmConsultArticles extends JDialog implements ActionListener {

    private static final long serialVersionUID = 1L;

    // Son los títulos de cada columnda de la JTable
    private static final String[] HEADERS =
            { "ID", "Name", "Description", "Price", "Size", "Family" };

    private final ProductDAO productDAO = new ProductDAO();

    private JTextFieldValidado txtName, txtDescription;
    private JCheckBox chkFamily;
    private ComboFamily cmbFamily;
    private JButton btnSearch, btnClear;
    private JTable table;
    private DefaultTableModel model;
    private JLabel lblTotal;
    private JPanel pnlFilters, pnlFields, pnlButtons, pnlSouth, pnlNorth, pnlCenter;

    public FrmConsultArticles(JFrame owner) {
        super(owner, "Search Products", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        Icons.setWindowIcon(this, "super.png");
        initComponents();
        setSize(900, 500);
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
        loadFamilies();
    }

    private void initComponents() {
        // Campos para hacer la búsqueda
        txtName = new JTextFieldValidado(50, false, true);
        txtName.setColumns(14);
        txtDescription = new JTextFieldValidado(500, false, true);
        txtDescription.setColumns(14);
        cmbFamily = new ComboFamily();
        cmbFamily.setEnabled(false);

        chkFamily = new JCheckBox("Filter by family:");
        chkFamily.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        cmbFamily.setEnabled(chkFamily.isSelected());
    }
});
        btnSearch = new JButton("Search");
        btnClear = new JButton("Clear");
        Styles.primaryButton(btnSearch);
        Styles.primaryButton(btnClear);
        btnSearch.addActionListener(this);
        btnClear.addActionListener(this);

        // Este panel es el contenedor de los campos que se usan para hacer la búsqueda filtrada
        pnlFields = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; pnlFields.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; pnlFields.add(txtName, gbc);
        gbc.gridx = 2; gbc.weightx = 0; pnlFields.add(new JLabel("Description:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; pnlFields.add(txtDescription, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; gbc.gridwidth = 1; pnlFields.add(chkFamily, gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.gridwidth = 3; pnlFields.add(cmbFamily, gbc);

        // Este panel contiene los botones que van a permitir hacer la búsqueda de acuerdo a lo que se puso en los campos de arriba
        pnlButtons = new JPanel(new GridLayout(2, 1, 0, 8));
        pnlButtons.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        pnlButtons.add(btnSearch);
        pnlButtons.add(btnClear);

        // Este panel contiene los paneles anteriores
        pnlFilters = new JPanel(new BorderLayout());
        pnlFilters.setBorder(BorderFactory.createTitledBorder("Search Criteria"));
        pnlFilters.add(pnlFields, BorderLayout.CENTER);
        pnlFilters.add(pnlButtons, BorderLayout.EAST);

        // Generación de la tabla
        model = new DefaultTableModel(HEADERS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(280); // description is the widest

        // Panel con la parte informativa que recopila la cantidad de resultados que se obtuvo en la búsqueda
        // es nomás una etiqueta
        lblTotal = new JLabel("Records found: 0");
        pnlSouth = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSouth.add(lblTotal);

        // Este panel es el que contendrá el panel de los filtros
        pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        pnlNorth.add(pnlFilters, BorderLayout.CENTER);

        // Este panel es el que contiene la tabla con los datos ya filtrados
        pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        pnlCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        // Aquí se agregan los paneles principales a la vista de diálogo
        add(pnlNorth, BorderLayout.NORTH);
        add(pnlCenter, BorderLayout.CENTER);
        add(pnlSouth, BorderLayout.SOUTH);
    }
    
    // Método que carga las familias de los artículos (como su categoría) y que se muestre en el combo de filtrado
    private void loadFamilies() {
        try {
            cmbFamily.loadFromDB();
        } catch (Exception ex) {
            Messages.error(this, "Could not load the families:\n" + ex.getMessage());
        }
    }

    // Método que carga la información filtrada en la tabla
    public void loadRows(List<Product> products) {
        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[] {
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    String.format(Locale.US, "%.2f", p.getPrice()),
                    p.getSizeLabel(),
                    p.getFamilyName() });
        }
        lblTotal.setText("Records found: " + products.size());
    }

    // Método que hace la búsqueda de los productos de acuerdo al criterio de búsqueda de los campos del panel de filtros
    private void searchProducts() {
        Integer familyId = null;
        if (chkFamily.isSelected() && cmbFamily.getSelectedFamily() != null) {
            familyId = cmbFamily.getSelectedFamily().getFamId();
        }
        try {
            List<Product> products =
                    productDAO.query(getProductName(), getProductDescription(), familyId);
            loadRows(products);
            if (products.isEmpty()) {
                Messages.info(this, "No products match the search criteria.");
            }
        } catch (Exception ex) {
            Messages.error(this, "Could not search the products:\n" + ex.getMessage());
        }
    }

    // Método que deja en el estado inicial dado a cada componente del panel de filtros, de la tabla y de la etiqueta
    private void clearFilters() {
        txtName.setText("");
        txtDescription.setText("");
        chkFamily.setSelected(false);
        cmbFamily.setEnabled(false);
        model.setRowCount(0);
        lblTotal.setText("Records found: 0");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            searchProducts();
        } else if (e.getSource() == btnClear) {
            clearFilters();
        }
    }

    // Getters para recopilar la infromación que se puso en los campos
    public String getProductName()        { return txtName.getText().trim(); }
    public String getProductDescription() { return txtDescription.getText().trim(); }
    public boolean filterByFamily()       { return chkFamily.isSelected(); }
    public ComboFamily getCmbFamily()     { return cmbFamily; }
}