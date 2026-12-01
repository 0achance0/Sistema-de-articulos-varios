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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.tecnm.ventas.componentes.ComboFamilia;
import com.tecnm.ventas.componentes.JTextFieldNumerico;
import com.tecnm.ventas.componentes.JTextFieldValidado;
import com.tecnm.ventas.componentes.PanelBotonesCRUD;
import com.tecnm.ventas.conexion.ConexionBD;
import com.tecnm.ventas.dao.ArticuloDAO;
import com.tecnm.ventas.entidades.Articulo;
import com.tecnm.ventas.utilerias.Mensajes;

//Alta, busqueda, modificacion y baja de articulos. Los campos estan bloqueados hasta presionar Nuevo o elegir un articulo
public class FrmArticulos extends JFrame implements ActionListener, ListSelectionListener {

	private static final long serialVersionUID = 1L;

	private static final Color VERDE = new Color(0x064E40);
	private static final Color TEXTO = new Color(0x1F2937);
	private static final Color LINEA = new Color(0xD1D5DB);
	private static final Font NORMAL = new Font("Tahoma", Font.PLAIN, 13);
	private static final Font NEGRITA = new Font("Tahoma", Font.BOLD, 13);

	private JTextField txtId;
	private JTextFieldValidado txtNombre, txtDescripcion;
	private JRadioButton rbChico, rbMediano, rbGrande;
	private ButtonGroup grupoTamano;
	private JTextFieldNumerico txtPrecio;
	private ComboFamilia cmbFamilia;
	private PanelBotonesCRUD panelBotones;
	private JButton btnConsultas;

	private DefaultTableModel modelo;
	private JTable tblArticulos;
	private JLabel jlblInfo;

	private ArticuloDAO articuloDAO;
	private List<Articulo> listaArticulos; //en el mismo orden que las filas de la tabla
	private int idActual; //0 = articulo nuevo

	public FrmArticulos(String title) throws HeadlessException {
		super(title);
		setSize(1000, 680);
		setMinimumSize(new Dimension(900, 600));
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(Color.WHITE);

		articuloDAO = new ArticuloDAO();
		listaArticulos = new ArrayList<>();
		InitComponents();
		CargaTabla();
		Limpia();
	}

	private void InitComponents() {
		ZonaNorte();
		ZonaCentro();
		ZonaSur();
	}

	private void ZonaNorte() {
		JLabel jlblTitulo = new JLabel("ADMINISTRACION DE ARTICULOS", SwingConstants.CENTER);
		jlblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		jlblTitulo.setForeground(Color.WHITE);

		JPanel jpBanner = new JPanel(new BorderLayout());
		jpBanner.setBackground(VERDE);
		jpBanner.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
		jpBanner.add(jlblTitulo, BorderLayout.CENTER);

		//El ID lo genera el procedimiento almacenado, solo se muestra
		txtId = new JTextField(8);
		txtId.setFont(NORMAL);
		txtId.setBorder(JTextFieldValidado.BORDE_CAMPO);
		txtId.setBackground(new Color(0xE5E7EB));
		txtId.setHorizontalAlignment(JTextField.CENTER);
		txtId.setEditable(false);

		//Sin mayusculas automaticas para no cambiar el texto de los articulos que ya existen
		txtNombre = new JTextFieldValidado(20, 50, true);
		txtNombre.setMayusculas(false);
		txtNombre.setNombreCampo("Nombre");
		txtDescripcion = new JTextFieldValidado(20, 500, true);
		txtDescripcion.setMayusculas(false);
		txtDescripcion.setNombreCampo("Descripcion");

		rbChico = CreaRadio("C - Chico");
		rbMediano = CreaRadio("M - Mediano");
		rbGrande = CreaRadio("G - Grande");
		grupoTamano = new ButtonGroup();
		grupoTamano.add(rbChico);
		grupoTamano.add(rbMediano);
		grupoTamano.add(rbGrande);
		JPanel jpTamano = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		jpTamano.setOpaque(false);
		jpTamano.add(rbChico);
		jpTamano.add(rbMediano);
		jpTamano.add(rbGrande);

		txtPrecio = new JTextFieldNumerico(20);
		txtPrecio.setNombreCampo("Precio");
		cmbFamilia = new ComboFamilia();

		//Dos columnas: ID, Nombre y Descripcion a la izquierda; Tamaño, Precio y Familia a la derecha
		JPanel jpFormulario = new JPanel(new GridBagLayout());
		jpFormulario.setBackground(new Color(0xEFECE6));
		jpFormulario.setBorder(BorderFactory.createEmptyBorder(16, 24, 4, 24));
		AgregaCampo(jpFormulario, 0, 0, "ID:", txtId);
		AgregaCampo(jpFormulario, 1, 0, "Nombre:", txtNombre);
		AgregaCampo(jpFormulario, 2, 0, "Descripcion:", txtDescripcion);
		AgregaCampo(jpFormulario, 0, 2, "Tamaño:", jpTamano);
		AgregaCampo(jpFormulario, 1, 2, "Precio:", txtPrecio);
		AgregaCampo(jpFormulario, 2, 2, "Familia:", cmbFamilia);

		panelBotones = new PanelBotonesCRUD();
		panelBotones.AgregaListener(this);

		JPanel jpBotones = new JPanel(new BorderLayout());
		jpBotones.setBackground(new Color(0xEFECE6));
		jpBotones.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINEA),
				BorderFactory.createEmptyBorder(4, 24, 4, 24)));
		jpBotones.add(panelBotones, BorderLayout.CENTER);

		JPanel jpNorte = new JPanel(new BorderLayout());
		jpNorte.add(jpBanner, BorderLayout.NORTH);
		jpNorte.add(jpFormulario, BorderLayout.CENTER);
		jpNorte.add(jpBotones, BorderLayout.SOUTH);
		add(jpNorte, BorderLayout.NORTH);
	}

	private void ZonaCentro() {
		String[] columnas = { "ID", "Nombre", "Descripcion", "Tamaño", "Precio", "Familia" };
		modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tblArticulos = new JTable(modelo);
		tblArticulos.setRowHeight(25);
		tblArticulos.setFont(NORMAL);
		tblArticulos.setBackground(Color.WHITE);
		tblArticulos.setForeground(TEXTO);
		tblArticulos.setGridColor(new Color(0xE5E7EB));
		tblArticulos.setSelectionBackground(new Color(0xD1FAE5));
		tblArticulos.setSelectionForeground(TEXTO);
		tblArticulos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tblArticulos.setFillsViewportHeight(true);
		tblArticulos.setFocusable(false);
		UIManager.put("Table.cellNoFocusBorder", BorderFactory.createEmptyBorder(1, 8, 1, 8));

		JTableHeader encabezado = tblArticulos.getTableHeader();
		encabezado.setReorderingAllowed(false);
		encabezado.setBackground(VERDE);
		encabezado.setForeground(Color.WHITE);
		encabezado.setFont(NEGRITA);
		encabezado.setPreferredSize(new Dimension(100, 30));
		((DefaultTableCellRenderer) encabezado.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

		//ID y Tamaño centrados, Precio a la derecha
		DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
		centrado.setHorizontalAlignment(SwingConstants.CENTER);
		DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
		derecha.setHorizontalAlignment(SwingConstants.RIGHT);
		tblArticulos.getColumnModel().getColumn(0).setCellRenderer(centrado);
		tblArticulos.getColumnModel().getColumn(3).setCellRenderer(centrado);
		tblArticulos.getColumnModel().getColumn(4).setCellRenderer(derecha);

		int[] anchos = { 50, 170, 210, 80, 120, 130 };
		for (int i = 0; i < anchos.length; i++)
			tblArticulos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);

		tblArticulos.getSelectionModel().addListSelectionListener(this);

		JScrollPane jspCentro = new JScrollPane(tblArticulos);
		jspCentro.getViewport().setBackground(Color.WHITE);
		jspCentro.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12),
				BorderFactory.createLineBorder(LINEA)));
		add(jspCentro, BorderLayout.CENTER);
	}

	private void ZonaSur() {
		jlblInfo = new JLabel("Servidor: " + ConexionBD.getServidor() + " | BD: " + ConexionBD.getDB());
		jlblInfo.setFont(NEGRITA);
		jlblInfo.setForeground(TEXTO);

		btnConsultas = new JButton("Ir a consultas");
		btnConsultas.setFont(NEGRITA);
		btnConsultas.setBackground(VERDE);
		btnConsultas.setForeground(Color.WHITE);
		btnConsultas.setFocusPainted(false);
		btnConsultas.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
		btnConsultas.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnConsultas.addActionListener(this);

		JPanel jpSur = new JPanel(new BorderLayout(16, 0));
		jpSur.setBackground(new Color(0xF3F4F6));
		jpSur.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINEA),
				BorderFactory.createEmptyBorder(7, 14, 7, 14)));
		jpSur.add(jlblInfo, BorderLayout.WEST);
		jpSur.add(btnConsultas, BorderLayout.EAST);
		add(jpSur, BorderLayout.SOUTH);
	}

	//columna es 0 para la izquierda y 2 para la derecha
	private void AgregaCampo(JPanel panel, int fila, int columna, String texto, JComponent campo) {
		JLabel jlblEtiqueta = new JLabel(texto);
		jlblEtiqueta.setFont(NEGRITA);
		jlblEtiqueta.setForeground(TEXTO);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridy = fila;
		gbc.insets = new Insets(6, 10, 6, 10);

		gbc.gridx = columna;
		gbc.anchor = GridBagConstraints.EAST;
		panel.add(jlblEtiqueta, gbc);

		gbc.gridx = columna + 1;
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		panel.add(campo, gbc);
	}

	private JRadioButton CreaRadio(String texto) {
		JRadioButton radio = new JRadioButton(texto);
		radio.setFont(NORMAL);
		radio.setForeground(TEXTO);
		radio.setOpaque(false);
		radio.setFocusPainted(false);
		return radio;
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		if (evento.getSource() == panelBotones.getBtnNuevo())
			Nuevo();

		if (evento.getSource() == panelBotones.getBtnGuardar())
			Guarda();

		if (evento.getSource() == panelBotones.getBtnBuscar())
			Busca();

		if (evento.getSource() == panelBotones.getBtnEliminar())
			Elimina();

		if (evento.getSource() == panelBotones.getBtnLimpiar())
			Limpia();

		if (evento.getSource() == btnConsultas)
			new FrmConsultaArticulos("Consulta y filtrado de articulos").setVisible(true);
	}

	//Al elegir una fila de la tabla se carga ese articulo en el formulario
	@Override
	public void valueChanged(ListSelectionEvent evento) {
		int fila = tblArticulos.getSelectedRow();
		if (!evento.getValueIsAdjusting() && fila >= 0)
			MuestraArticulo(listaArticulos.get(fila));
	}

	private void Nuevo() {
		Limpia();
		HabilitaCaptura(true);
		txtId.setText("(nuevo)");
		panelBotones.getBtnGuardar().setEnabled(true);
		txtNombre.requestFocus();
	}

	private void Guarda() {
		if (!ValidaCampos())
			return;

		Articulo articulo = LeeArticulo();
		boolean guardado;
		String mensaje;
		if (idActual == 0) {
			guardado = articuloDAO.guardar(articulo);
			mensaje = "Articulo guardado con el ID " + articulo.getArtId();
		} else {
			guardado = articuloDAO.actualizar(articulo);
			mensaje = "Articulo " + idActual + " modificado correctamente";
		}

		if (guardado) {
			CargaTabla();
			Limpia();
			Mensajes.MuestraInformacion(this, mensaje);
		}
	}

	//Revisa campo por campo: avisa del primero que falle y se detiene
	private boolean ValidaCampos() {
		if (!txtNombre.EsValido()) {
			Mensajes.MuestraAdvertencia(this, txtNombre.getMensajeError());
			return false;
		}
		if (!txtDescripcion.EsValido()) {
			Mensajes.MuestraAdvertencia(this, txtDescripcion.getMensajeError());
			return false;
		}
		if (!rbChico.isSelected() && !rbMediano.isSelected() && !rbGrande.isSelected()) {
			Mensajes.MuestraAdvertencia(this, "Selecciona el tamaño");
			return false;
		}
		if (!txtPrecio.EsValido()) {
			Mensajes.MuestraAdvertencia(this, txtPrecio.getMensajeError());
			return false;
		}
		if (cmbFamilia.getFamiliaSeleccionada() == null) {
			Mensajes.MuestraAdvertencia(this, "Selecciona la familia");
			return false;
		}
		return true;
	}

	private void Busca() {
		String texto = Mensajes.PideTexto(this, "Escribe el ID del articulo que quieres buscar:");
		if (texto == null)
			return;

		int id;
		try {
			id = Integer.parseInt(texto.trim());
		} catch (NumberFormatException ex) {
			Mensajes.MuestraAdvertencia(this, "El ID debe ser un numero entero");
			return;
		}

		Articulo articulo = articuloDAO.buscar(id);
		if (articulo != null)
			MuestraArticulo(articulo);
	}

	private void Elimina() {
		String pregunta = "Seguro que quieres eliminar el articulo " + idActual + " (" + txtNombre.getTextoLimpio()
				+ ")?";
		if (!Mensajes.Confirma(this, pregunta))
			return;

		if (articuloDAO.eliminar(idActual)) {
			String mensaje = "Articulo " + idActual + " eliminado correctamente";
			CargaTabla();
			Limpia();
			Mensajes.MuestraInformacion(this, mensaje);
		}
	}

	//Deja la pantalla como al abrirla: campos vacios y bloqueados
	private void Limpia() {
		idActual = 0;
		txtId.setText("");
		txtNombre.Limpia();
		txtDescripcion.Limpia();
		grupoTamano.clearSelection();
		txtPrecio.Limpia();
		cmbFamilia.setSelectedIndex(-1);
		tblArticulos.clearSelection();

		HabilitaCaptura(false);
		panelBotones.getBtnGuardar().setEnabled(false);
		panelBotones.getBtnEliminar().setEnabled(false);
	}

	private void HabilitaCaptura(boolean activo) {
		txtNombre.setEnabled(activo);
		txtDescripcion.setEnabled(activo);
		rbChico.setEnabled(activo);
		rbMediano.setEnabled(activo);
		rbGrande.setEnabled(activo);
		txtPrecio.setEnabled(activo);
		cmbFamilia.setEnabled(activo);
	}

	//Pasa el articulo al formulario y habilita Guardar (modificar) y Eliminar
	private void MuestraArticulo(Articulo articulo) {
		idActual = articulo.getArtId();
		txtId.setText(String.valueOf(idActual));
		txtNombre.Limpia();
		txtNombre.setText(articulo.getArtNombre());
		txtDescripcion.Limpia();
		txtDescripcion.setText(articulo.getArtDescripcion());
		if (articulo.getArtTamano() == 'C')
			rbChico.setSelected(true);
		else if (articulo.getArtTamano() == 'M')
			rbMediano.setSelected(true);
		else
			rbGrande.setSelected(true);
		txtPrecio.Limpia();
		txtPrecio.setValor(articulo.getArtPrecio());
		cmbFamilia.SeleccionaPorId(articulo.getFamilia().getFamId());

		HabilitaCaptura(true);
		panelBotones.getBtnGuardar().setEnabled(true);
		panelBotones.getBtnEliminar().setEnabled(true);
	}

	private Articulo LeeArticulo() {
		char tamano = 'G';
		if (rbChico.isSelected())
			tamano = 'C';
		else if (rbMediano.isSelected())
			tamano = 'M';

		Articulo articulo = new Articulo();
		articulo.setArtId(idActual);
		articulo.setArtNombre(txtNombre.getTextoLimpio());
		articulo.setArtDescripcion(txtDescripcion.getTextoLimpio());
		articulo.setArtPrecio(txtPrecio.getValor());
		articulo.setArtTamano(tamano);
		articulo.setFamilia(cmbFamilia.getFamiliaSeleccionada());
		return articulo;
	}

	private void CargaTabla() {
		listaArticulos = articuloDAO.consultar();
		modelo.setRowCount(0);
		for (Articulo a : listaArticulos) {
			modelo.addRow(new Object[] { a.getArtId(), a.getArtNombre(), a.getArtDescripcion(), a.getTamanoCompleto(),
					"$" + String.format("%,.2f", a.getArtPrecio()), a.getFamilia().getFamNombre() });
		}
	}
}
