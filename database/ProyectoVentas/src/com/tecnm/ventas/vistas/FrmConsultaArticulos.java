/*INTEGRANTES:
Nuñez Beltran Karina Jazmin
Rodriguez Gomez Iker Faustino
Sotelo Izaguirre José Angel
Zamora Ruiz Luis Enrique*/

package com.tecnm.ventas.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.HeadlessException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.tecnm.ventas.componentes.ComboFamilia;
import com.tecnm.ventas.componentes.JTextFieldValidado;
import com.tecnm.ventas.componentes.PanelBotonesCRUD;
import com.tecnm.ventas.dao.ArticuloDAO;
import com.tecnm.ventas.entidades.Articulo;
import com.tecnm.ventas.entidades.Familia;

//Consulta de articulos filtrando por nombre, descripcion y familia, solos o combinados. Sin filtros muestra todos
public class FrmConsultaArticulos extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final Color VERDE = new Color(0x064E40);
	private static final Color TEXTO = new Color(0x1F2937);
	private static final Color LINEA = new Color(0xD1D5DB);
	private static final Font NORMAL = new Font("Tahoma", Font.PLAIN, 13);
	private static final Font NEGRITA = new Font("Tahoma", Font.BOLD, 13);

	private JTextFieldValidado txtNombre, txtDescripcion;
	private ComboFamilia cmbFamilia;
	private PanelBotonesCRUD panelBotones;

	private DefaultTableModel modelo;
	private JTable tblArticulos;
	private JLabel jlblInfo;

	private ArticuloDAO articuloDAO;

	public FrmConsultaArticulos(String title) throws HeadlessException {
		super(title);
		setSize(980, 600);
		setMinimumSize(new Dimension(820, 480));
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(Color.WHITE);

		articuloDAO = new ArticuloDAO();
		InitComponents();
		Busca();
	}

	private void InitComponents() {
		ZonaNorte();
		ZonaCentro();
		ZonaSur();
	}

	private void ZonaNorte() {
		JLabel jlblTitulo = new JLabel("CONSULTA Y FILTRADO DE ARTICULOS", SwingConstants.CENTER);
		jlblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		jlblTitulo.setForeground(Color.WHITE);

		JPanel jpBanner = new JPanel(new BorderLayout());
		jpBanner.setBackground(VERDE);
		jpBanner.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
		jpBanner.add(jlblTitulo, BorderLayout.CENTER);

		//Con Enter en los campos tambien se busca
		txtNombre = new JTextFieldValidado(12, 50, false);
		txtNombre.setMayusculas(false);
		txtNombre.addActionListener(this);
		txtDescripcion = new JTextFieldValidado(14, 500, false);
		txtDescripcion.setMayusculas(false);
		txtDescripcion.addActionListener(this);
		cmbFamilia = new ComboFamilia(true);

		//Del panel solo se usan Buscar y Limpiar
		panelBotones = new PanelBotonesCRUD();
		panelBotones.getBtnNuevo().setVisible(false);
		panelBotones.getBtnGuardar().setVisible(false);
		panelBotones.getBtnEliminar().setVisible(false);
		panelBotones.AgregaListener(this);

		JPanel jpFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
		jpFiltros.setBackground(Color.WHITE);
		jpFiltros.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINEA));
		jpFiltros.add(CreaEtiqueta("Nombre:"));
		jpFiltros.add(txtNombre);
		jpFiltros.add(CreaEtiqueta("Descripcion:"));
		jpFiltros.add(txtDescripcion);
		jpFiltros.add(CreaEtiqueta("Familia:"));
		jpFiltros.add(cmbFamilia);
		jpFiltros.add(panelBotones);

		JPanel jpNorte = new JPanel(new BorderLayout());
		jpNorte.add(jpBanner, BorderLayout.NORTH);
		jpNorte.add(jpFiltros, BorderLayout.CENTER);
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

		JScrollPane jspCentro = new JScrollPane(tblArticulos);
		jspCentro.getViewport().setBackground(Color.WHITE);
		jspCentro.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12),
				BorderFactory.createLineBorder(LINEA)));
		add(jspCentro, BorderLayout.CENTER);
	}

	private void ZonaSur() {
		jlblInfo = new JLabel("Total de articulos mostrados: 0");
		jlblInfo.setFont(NEGRITA);
		jlblInfo.setForeground(TEXTO);

		JPanel jpSur = new JPanel(new BorderLayout(16, 0));
		jpSur.setBackground(new Color(0xF3F4F6));
		jpSur.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINEA),
				BorderFactory.createEmptyBorder(7, 14, 7, 14)));
		jpSur.add(jlblInfo, BorderLayout.WEST);
		add(jpSur, BorderLayout.SOUTH);
	}

	private JLabel CreaEtiqueta(String texto) {
		JLabel jlblEtiqueta = new JLabel(texto);
		jlblEtiqueta.setFont(NEGRITA);
		jlblEtiqueta.setForeground(TEXTO);
		return jlblEtiqueta;
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		if (evento.getSource() == panelBotones.getBtnBuscar() || evento.getSource() == txtNombre
				|| evento.getSource() == txtDescripcion)
			Busca();

		if (evento.getSource() == panelBotones.getBtnLimpiar())
			Limpia();
	}

	private void Busca() {
		Familia familia = cmbFamilia.getFamiliaSeleccionada();
		int famId = 0; //0 = todas las familias
		if (familia != null)
			famId = familia.getFamId();

		List<Articulo> articulos = articuloDAO.consultar(txtNombre.getTextoLimpio(), txtDescripcion.getTextoLimpio(), famId);

		modelo.setRowCount(0);
		for (Articulo a : articulos) {
			modelo.addRow(new Object[] { a.getArtId(), a.getArtNombre(), a.getArtDescripcion(), a.getTamanoCompleto(),
					"$" + String.format("%,.2f", a.getArtPrecio()), a.getFamilia().getFamNombre() });
		}
		jlblInfo.setText("Total de articulos mostrados: " + articulos.size());
	}

	private void Limpia() {
		txtNombre.Limpia();
		txtDescripcion.Limpia();
		if (cmbFamilia.getItemCount() > 0)
			cmbFamilia.setSelectedIndex(0);
		Busca();
	}
}
