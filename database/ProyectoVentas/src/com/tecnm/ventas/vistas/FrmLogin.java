/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import com.tecnm.ventas.componentes.JTextFieldValidado;
import com.tecnm.ventas.conexion.ConexionBD;
import com.tecnm.ventas.dao.ArticuloDAO;
import com.tecnm.ventas.utilerias.Mensajes;

//Pantalla de acceso: pide los datos de conexion y entra al sistema si la conexion y los permisos estan bien
public class FrmLogin extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final Color VERDE = new Color(0x064E40);
	private static final Color AZUL = new Color(0x0369A1);
	private static final Color ROJO = new Color(0x991B1B);
	private static final Color TEXTO = new Color(0x1F2937);
	private static final Color LINEA = new Color(0xD1D5DB);
	private static final Font NORMAL = new Font("Tahoma", Font.PLAIN, 13);
	private static final Font NEGRITA = new Font("Tahoma", Font.BOLD, 13);

	private JTextFieldValidado txtServidor, txtBase, txtUsuario;
	private JPasswordField txtPassword;
	private JButton btnConectar;
	private JLabel jlblInfo, jlblEstado;

	public FrmLogin(String title) throws HeadlessException {
		super(title);
		setSize(560, 440);
		setMinimumSize(new Dimension(500, 420));
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(Color.WHITE);
		InitComponents();
	}

	private void InitComponents() {
		ZonaNorte();
		ZonaCentro();
		ZonaSur();
	}

	private void ZonaNorte() {
		JLabel jlblTitulo = new JLabel("CONEXION A BASE DE DATOS - VENTAS", SwingConstants.CENTER);
		jlblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		jlblTitulo.setForeground(Color.WHITE);

		JPanel jpBanner = new JPanel(new BorderLayout());
		jpBanner.setBackground(VERDE);
		jpBanner.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
		jpBanner.add(jlblTitulo, BorderLayout.CENTER);
		add(jpBanner, BorderLayout.NORTH);
	}

	private void ZonaCentro() {
		txtServidor = CreaCampo("Servidor", "localhost:1433");
		txtBase = CreaCampo("Base de datos", "ventas");
		txtUsuario = CreaCampo("Usuario", "sa");
		txtPassword = new JPasswordField(22) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				JTextFieldValidado.PintaPlaceholder(this, g, "Tu contraseña");
			}
		};
		txtPassword.setFont(NORMAL);
		txtPassword.setBorder(JTextFieldValidado.BORDE_CAMPO);

		JPanel jpFormulario = new JPanel(new GridBagLayout());
		jpFormulario.setBackground(new Color(0xEFECE6));
		jpFormulario.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINEA),
				BorderFactory.createEmptyBorder(20, 24, 20, 24)));

		AgregaFila(jpFormulario, 0, "Servidor:", txtServidor);
		AgregaFila(jpFormulario, 1, "Base de datos:", txtBase);
		AgregaFila(jpFormulario, 2, "Usuario:", txtUsuario);
		AgregaFila(jpFormulario, 3, "Contraseña:", txtPassword);

		btnConectar = new JButton("Conectar");
		btnConectar.setFont(NEGRITA);
		btnConectar.setBackground(VERDE);
		btnConectar.setForeground(Color.WHITE);
		btnConectar.setFocusPainted(false);
		btnConectar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
		btnConectar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnConectar.addActionListener(this);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 5;
		gbc.gridwidth = 2;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(18, 8, 0, 8);
		jpFormulario.add(btnConectar, gbc);

		// Para que dandole enter le de al boton de conectar
		getRootPane().setDefaultButton(btnConectar);

		JPanel jpCentro = new JPanel(new GridBagLayout());
		jpCentro.setBackground(Color.WHITE);
		jpCentro.add(jpFormulario);
		add(jpCentro, BorderLayout.CENTER);
	}

	private void ZonaSur() {
		jlblInfo = new JLabel("Servidor: (sin conexion)");
		jlblInfo.setFont(NEGRITA);
		jlblInfo.setForeground(TEXTO);

		jlblEstado = new JLabel("Captura los datos de conexion", JLabel.RIGHT);
		jlblEstado.setFont(NORMAL);
		jlblEstado.setForeground(AZUL);

		JPanel jpSur = new JPanel(new BorderLayout(16, 0));
		jpSur.setBackground(new Color(0xF3F4F6));
		jpSur.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINEA),
				BorderFactory.createEmptyBorder(7, 14, 7, 14)));
		jpSur.add(jlblInfo, BorderLayout.WEST);
		jpSur.add(jlblEstado, BorderLayout.CENTER);
		add(jpSur, BorderLayout.SOUTH);
	}

	private JTextFieldValidado CreaCampo(String nombreCampo, String placeholder) {
		JTextFieldValidado campo = new JTextFieldValidado(22, 128, true);
		campo.setMayusculas(false);
		campo.setNombreCampo(nombreCampo);
		campo.setPlaceholder(placeholder);
		return campo;
	}

	private void AgregaFila(JPanel panel, int fila, String texto, JComponent campo) {
		JLabel jlblEtiqueta = new JLabel(texto);
		jlblEtiqueta.setFont(NEGRITA);
		jlblEtiqueta.setForeground(TEXTO);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridy = fila;
		gbc.insets = new Insets(6, 8, 6, 8);

		gbc.gridx = 0;
		gbc.anchor = GridBagConstraints.EAST;
		panel.add(jlblEtiqueta, gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		panel.add(campo, gbc);
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		if (evento.getSource() == btnConectar)
			Conecta();
	}

	private void Conecta() {
		//Se revisan los cuatro campos para que se marquen en rojo todos los que esten vacios
		boolean servidorOk = txtServidor.EsValido();
		boolean baseOk = txtBase.EsValido();
		boolean usuarioOk = txtUsuario.EsValido();
		String password = new String(txtPassword.getPassword());
		boolean passwordOk = !password.isEmpty();
		txtPassword.setBorder(passwordOk ? JTextFieldValidado.BORDE_CAMPO : JTextFieldValidado.BORDE_ERROR);

		if (!(servidorOk && baseOk && usuarioOk && passwordOk)) {
			MuestraError("Faltan datos por capturar");
			Mensajes.MuestraAdvertencia(this, "Captura servidor, base de datos, usuario y contraseña.");
			return;
		}

		ConexionBD.setServidor(txtServidor.getTextoLimpio());
		ConexionBD.setDB(txtBase.getTextoLimpio());
		ConexionBD.setUsuarioDB(txtUsuario.getTextoLimpio());
		ConexionBD.setPasswordDB(password);

		setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
		boolean conectado = new ArticuloDAO().tienePermisos();
		setCursor(Cursor.getDefaultCursor());

		if (conectado) {
			new FrmArticulos("Sistema de Administracion de Articulos - Ventas").setVisible(true);
			dispose();
		} else {
			MuestraError("No se pudo conectar");
			txtPassword.setText("");
		}
	}

	private void MuestraError(String texto) {
		jlblEstado.setForeground(ROJO);
		jlblEstado.setText(texto);
	}
}
