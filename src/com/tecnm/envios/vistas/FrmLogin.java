package com.tecnm.envios.vistas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

import com.tecnm.envios.componentes.JTextFieldValidado;
import com.tecnm.envios.conexion.DBConnection;
import com.tecnm.envios.utilerias.Styles;
import com.tecnm.envios.utilerias.Icons;
import com.tecnm.envios.utilerias.Messages;

// Esta vista es para cuando abres porprimera vez el programa y tienes que hacer el inicio de sesión
public class FrmLogin extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JPanel headerPanel, principalPanel, formPanel;

    private JLabel lblServer, lblDataBase, lblUser, lblPassword, lblValidate;

    private JTextFieldValidado jtfvServer, jtfvDataBase, jtfvUser;
    private JPasswordField jpfPassword;
    private JButton btnConnect;

    public FrmLogin() throws HeadlessException {
        super("Login - Sales System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        Icons.setWindowIcon(this, "super.png");
        initComponents();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        headerWindow();
        connectionWindow();
    }

    // Este método Pone un 'título' a la vista en la parte norte del panel del frame
    private void headerWindow() {
        JLabel lblTitle = new JLabel("Database Connection", JLabel.CENTER);
        lblTitle.setFont(Styles.TITLE_FONT);
        lblTitle.setForeground(java.awt.Color.WHITE);
// Es el panel para poner el título en la parte norte
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Styles.BLUE);
        // El borde se usa para darle un espacio al panel o componente que lo use y no quede pegado al borde del panel donde está
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        headerPanel.add(lblTitle, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    // Método que crea la parte importante del inicio de sesión con el panel que contiene cada componente como los JTextField
    private void connectionWindow() {
        final int cols = 25;

        principalPanel = new JPanel(new GridBagLayout());

        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Se usa el componente que se pidió generar pero como no es necesario que sea en mayúscula pues se desactiva esa parte
        jtfvServer = new JTextFieldValidado(30, true, false);
        jtfvServer.setColumns(cols);
        jtfvServer.setText("localhost");

        jtfvDataBase = new JTextFieldValidado(30, true, false);
        jtfvDataBase.setColumns(cols);
        jtfvDataBase.setText("ventas");

        jtfvUser = new JTextFieldValidado(30, true, false);
        jtfvUser.setColumns(cols);

        // Se usa el componente de contraseña únicamente para experiencia de usuario
        jpfPassword = new JPasswordField(cols);
        jpfPassword.addActionListener(this);

        lblServer = new JLabel("Server:");
        lblDataBase = new JLabel("Database:");
        lblUser = new JLabel("User:");
        lblPassword = new JLabel("Password:");

        addRow(gbc, 0, lblServer, jtfvServer);
        addRow(gbc, 1, lblDataBase, jtfvDataBase);
        addRow(gbc, 2, lblUser, jtfvUser);
        addRow(gbc, 3, lblPassword, jpfPassword);

        btnConnect = new JButton("Connect");
        Styles.primaryButton(btnConnect);
        btnConnect.addActionListener(this);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 1;
        formPanel.add(btnConnect, gbc);

        lblValidate = new JLabel(" ", JLabel.CENTER);
        lblValidate.setForeground(Styles.RED);
        gbc.gridy = 5;
        formPanel.add(lblValidate, gbc);

        principalPanel.add(formPanel);
        add(principalPanel, BorderLayout.CENTER);

        // Esto es para que cuando se de enter desde cualquier campo se 'presione' el botón de conectar e intente meterse o se meta
        getRootPane().setDefaultButton(btnConnect);
    }

    // Método para darle organización al GridBagLayout del panel donde estarán los componentes
    private void addRow(GridBagConstraints gbc, int row, JLabel label, Component field) {
        gbc.gridwidth = 1;
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        formPanel.add(label, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(field, gbc);
    }

    // Método para verificar que hayan llenado todos los campos necesarios para poder iniciar sesión
    private boolean validateAccess() {
        if (!jtfvServer.issValid()) {
            return showError("Enter the server name.", jtfvServer);
        }
        if (!jtfvDataBase.issValid()) {
            return showError("Enter the database name.", jtfvDataBase);
        }
        if (!jtfvUser.issValid()) {
            return showError("Enter the user name.", jtfvUser);
        }
        if (jpfPassword.getPassword().length == 0) {
            return showError("Enter the password.", jpfPassword);
        }
        lblValidate.setText(" ");
        return true;
    }

    // Método de soporte para mostrar el problema que hay como cuando no llenas un campo
    private boolean showError(String message, Component field) {
        lblValidate.setText(message);
        field.requestFocus();
        return false;
    }

    // Método que genera la conexión con la base de datos
    private void connect() {
        if (!validateAccess()) {
            return;
        }

        try {
            DBConnection.configure(getServer(), getDataBase(), getUser(), getPassword());
            DBConnection.testConnection();
        } catch (SQLException ex) {
            Messages.error(this, "Could not connect to the database:\n" + ex.getMessage());
            return;
        }

        // Aquí abre la nueva vista donde se hace lo del CRUD cuando se conecta a la base de datos
        new FrmArticles().setVisible(true);
        dispose();
    }

    // El enter y el botón connect que es el único que hay hacen el evento
    @Override
    public void actionPerformed(ActionEvent e) {
        connect();
    }

    // los getter son para poder recuperar la información de los campos llenados
    public String getServer()   { return jtfvServer.getText().trim(); }
    public String getDataBase() { return jtfvDataBase.getText().trim(); }
    public String getUser()     { return jtfvUser.getText().trim(); }
    public String getPassword() { return new String(jpfPassword.getPassword()); }
}