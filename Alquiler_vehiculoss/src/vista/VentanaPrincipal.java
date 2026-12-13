package vista;

import modelo.Alquiler;
import modelo.Auto;
import modelo.Camioneta;
import modelo.Cliente;
import modelo.GestorAlquileres;
import modelo.Moto;
import modelo.Vehiculo;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Interfaz gráfica principal del Sistema de Gestión de Alquiler de Vehículos.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    // Paleta de colores moderna
    private static final Color COLOR_HEADER = new Color(15, 23, 42);
    private static final Color COLOR_BG = new Color(241, 245, 249);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(226, 232, 240);
    private static final Color COLOR_TEXT = new Color(30, 41, 59);
    private static final Color COLOR_MUTED = new Color(100, 116, 139);

    private static final Color COLOR_PRIMARY = new Color(37, 99, 235);
    private static final Color COLOR_PRIMARY_HOVER = new Color(29, 78, 216);
    private static final Color COLOR_SUCCESS = new Color(5, 150, 105);
    private static final Color COLOR_SUCCESS_HOVER = new Color(4, 120, 87);
    private static final Color COLOR_WARNING = new Color(217, 119, 6);
    private static final Color COLOR_WARNING_HOVER = new Color(180, 83, 9);
    private static final Color COLOR_DANGER = new Color(220, 38, 38);
    private static final Color COLOR_DANGER_HOVER = new Color(185, 28, 28);
    private static final Color COLOR_SECONDARY = new Color(71, 85, 105);
    private static final Color COLOR_SECONDARY_HOVER = new Color(51, 65, 85);

    private static final Color BADGE_GREEN_BG = new Color(220, 252, 231);
    private static final Color BADGE_GREEN_FG = new Color(22, 101, 52);
    private static final Color BADGE_AMBER_BG = new Color(254, 243, 199);
    private static final Color BADGE_AMBER_FG = new Color(146, 64, 14);
    private static final Color BADGE_GRAY_BG = new Color(226, 232, 240);
    private static final Color BADGE_GRAY_FG = new Color(51, 65, 85);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_KPI_LABEL = new Font("Segoe UI", Font.PLAIN, 12);

    private static final NumberFormat FORMATO_MONEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
    private static final SimpleDateFormat FORMATO_FECHA = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private final GestorAlquileres gestor;

    // KPIs superiores
    private JLabel lblKpiVehiculos;
    private JLabel lblKpiVehiculosSub;
    private JLabel lblKpiActivos;
    private JLabel lblKpiFinalizados;
    private JLabel lblKpiGanancias;

    // Pestaña 1: Vehículos
    private JComboBox<String> cmbTipoVehiculo;
    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JTextField txtTarifaBase;
    private JLabel lblAtributoEspecifico;
    private JTextField txtAtributoEspecifico;
    private JTextArea txtReglaRecargo;

    private JTextField txtBuscarVehiculo;
    private JComboBox<String> cmbFiltroTipo;
    private JComboBox<String> cmbFiltroEstado;
    private DefaultTableModel modeloTablaVehiculos;
    private JTable tablaVehiculos;

    // Pestaña 2: Nuevo Alquiler
    private JComboBox<Vehiculo> cmbVehiculosDisponibles;
    private boolean actualizandoComboVehiculos = false;
    private JTextField txtDocCliente;
    private JTextField txtNombreCliente;
    private JSpinner spnDiasAlquiler;
    private JLabel lblCotTipo;
    private JLabel lblCotVehiculo;
    private JLabel lblCotTarifaBase;
    private JLabel lblCotRecargo;
    private JLabel lblCotFechaInicio;
    private JLabel lblCotFechaFin;
    private JLabel lblCotTotal;

    // Pestaña 3: Alquileres Activos
    private DefaultTableModel modeloTablaActivos;
    private JTable tablaActivos;

    // Pestaña 4: Historial y Ganancias
    private JComboBox<String> cmbFiltroHistorial;
    private JLabel lblHistGanancias;
    private JLabel lblHistProyectado;
    private JLabel lblHistTotalReg;
    private DefaultTableModel modeloTablaHistorial;
    private JTable tablaHistorial;

    public VentanaPrincipal(GestorAlquileres gestor) {
        this.gestor = gestor;
        configurarVentana();
        inicializarComponentes();
        actualizarTodo();
    }

    private void configurarVentana() {
        setTitle("Sistema de Alquiler de Vehículos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 0));
    }

    private void inicializarComponentes() {
        add(crearPanelSuperior(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(COLOR_BG);
        tabbedPane.setBorder(new EmptyBorder(10, 16, 16, 16));

        tabbedPane.addTab("  Flota de Vehículos  ", crearPanelVehiculos());
        tabbedPane.addTab("  Nuevo Alquiler  ", crearPanelNuevoAlquiler());
        tabbedPane.addTab("  Alquileres Activos  ", crearPanelAlquileresActivos());
        tabbedPane.addTab("  Historial y Ganancias  ", crearPanelHistorial());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel crearPanelSuperior() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(COLOR_BG);

        // Encabezado principal
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JPanel titulos = new JPanel(new BorderLayout(0, 2));
        titulos.setOpaque(false);

        JLabel lblTitulo = new JLabel("Sistema de Gestión de Alquiler de Vehículos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Administración de flota (Autos, Motos, Camionetas), alquileres activos, historial y ganancias");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));

        titulos.add(lblTitulo, BorderLayout.NORTH);
        titulos.add(lblSub, BorderLayout.SOUTH);
        header.add(titulos, BorderLayout.CENTER);

        // Barra de KPIs
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiPanel.setBackground(COLOR_BG);
        kpiPanel.setBorder(new EmptyBorder(10, 16, 2, 16));

        lblKpiVehiculos = new JLabel("0");
        lblKpiVehiculosSub = new JLabel("0 disponibles / 0 alquilados");
        lblKpiActivos = new JLabel("0");
        lblKpiFinalizados = new JLabel("0");
        lblKpiGanancias = new JLabel(formatearMoneda(0));

        kpiPanel.add(crearTarjetaKpi("Vehículos en Flota", lblKpiVehiculos, lblKpiVehiculosSub, COLOR_PRIMARY));
        kpiPanel.add(crearTarjetaKpi("Alquileres Activos", lblKpiActivos, new JLabel("En curso actualmente"), COLOR_WARNING));
        kpiPanel.add(crearTarjetaKpi("Alquileres Finalizados", lblKpiFinalizados, new JLabel("Completados y cobrados"), COLOR_SECONDARY));
        kpiPanel.add(crearTarjetaKpi("Ganancias Acumuladas", lblKpiGanancias, new JLabel("Total recaudado confirmado"), COLOR_SUCCESS));

        contenedor.add(header, BorderLayout.NORTH);
        contenedor.add(kpiPanel, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, JLabel lblDetalle, Color acento) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(COLOR_CARD);
        card.setBorder(new CompoundBorder(
                new CompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, acento),
                        new LineBorder(COLOR_BORDER, 1)
                ),
                new EmptyBorder(7, 12, 7, 12)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(FONT_KPI_LABEL);
        lblTit.setForeground(COLOR_MUTED);

        lblValor.setFont(FONT_KPI_VALUE);
        lblValor.setForeground(COLOR_TEXT);

        lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDetalle.setForeground(COLOR_MUTED);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        card.add(lblDetalle, BorderLayout.SOUTH);
        return card;
    }

    // =========================================================================
    // PESTAÑA 1: FLOTA DE VEHÍCULOS
    // =========================================================================
    private JPanel crearPanelVehiculos() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 6, 6, 6));

        // Izquierda: Formulario de registro
        JPanel formCard = crearCard("Registrar Nuevo Vehículo");
        formCard.setPreferredSize(new Dimension(365, 0));

        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setBackground(COLOR_CARD);

        // Desplegable visual para elegir tipo de vehículo (con ícono por opción)
        JLabel lblTipo = crearEtiquetaCampo("Tipo de Vehículo:");
        lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(lblTipo);
        formBody.add(Box.createVerticalStrut(4));

        cmbTipoVehiculo = new JComboBox<>(new String[]{"Auto", "Moto", "Camioneta"});
        cmbTipoVehiculo.setFont(FONT_REGULAR);
        cmbTipoVehiculo.setBackground(Color.WHITE);
        cmbTipoVehiculo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbTipoVehiculo.setPreferredSize(new Dimension(325, 34));
        cmbTipoVehiculo.setMinimumSize(new Dimension(200, 34));
        cmbTipoVehiculo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        formBody.add(cmbTipoVehiculo);
        formBody.add(Box.createVerticalStrut(8));

        // Fila compacta: Placa y Marca
        txtPlaca = crearCampoTexto("Ej: XYZ-789");
        txtMarca = crearCampoTexto("Ej: Yamaha / Toyota");
        JPanel filaPlacaMarca = crearParCampos("Placa:", txtPlaca, "Marca:", txtMarca);
        filaPlacaMarca.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaPlacaMarca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        formBody.add(filaPlacaMarca);
        formBody.add(Box.createVerticalStrut(6));

        // Modelo (ancho completo)
        txtModelo = crearCampoTexto("Ej: Onix Turbo 2025");
        JPanel colModelo = new JPanel(new BorderLayout(0, 2));
        colModelo.setOpaque(false);
        colModelo.setAlignmentX(Component.LEFT_ALIGNMENT);
        colModelo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        colModelo.add(crearEtiquetaCampo("Modelo:"), BorderLayout.NORTH);
        colModelo.add(txtModelo, BorderLayout.CENTER);
        formBody.add(colModelo);
        formBody.add(Box.createVerticalStrut(6));

        // Fila compacta: Tarifa Base y Atributo Específico dinámico
        txtTarifaBase = crearCampoTexto("Ej: 110000");
        lblAtributoEspecifico = crearEtiquetaCampo("Puertas (2 - 6):");
        txtAtributoEspecifico = crearCampoTexto("Ej: 4");

        JPanel filaTarifaEsp = crearParCamposConEtiqueta(
                crearEtiquetaCampo("Tarifa Base/Día ($):"), txtTarifaBase,
                lblAtributoEspecifico, txtAtributoEspecifico
        );
        filaTarifaEsp.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaTarifaEsp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        formBody.add(filaTarifaEsp);
        formBody.add(Box.createVerticalStrut(7));

        // Tarjeta informativa de regla de recargo (multilínea sin recortes)
        txtReglaRecargo = new JTextArea(2, 24);
        txtReglaRecargo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtReglaRecargo.setForeground(new Color(30, 64, 175));
        txtReglaRecargo.setBackground(new Color(239, 246, 255));
        txtReglaRecargo.setLineWrap(true);
        txtReglaRecargo.setWrapStyleWord(true);
        txtReglaRecargo.setEditable(false);
        txtReglaRecargo.setFocusable(false);
        txtReglaRecargo.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtReglaRecargo.setBorder(new CompoundBorder(
                new LineBorder(new Color(191, 219, 254), 1),
                new EmptyBorder(5, 9, 5, 9)
        ));
        txtReglaRecargo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        formBody.add(txtReglaRecargo);

        // Contenedor que siempre respeta el ancho disponible y hace scroll solo si hace falta
        JPanel formWrapper = crearPanelScrollVertical(formBody);

        JScrollPane scrollForm = new JScrollPane(formWrapper);
        scrollForm.setBorder(null);
        scrollForm.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollForm.getVerticalScrollBar().setUnitIncrement(14);
        scrollForm.getViewport().setBackground(COLOR_CARD);

        // Pie fijo con botón de guardar siempre visible
        JPanel botonesForm = new JPanel(new BorderLayout());
        botonesForm.setBackground(COLOR_CARD);
        botonesForm.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
                new EmptyBorder(10, 0, 0, 0)
        ));
        JButton btnRegistrar = crearBoton("Guardar Vehículo", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        botonesForm.add(btnRegistrar, BorderLayout.CENTER);

        formCard.add(scrollForm, BorderLayout.CENTER);
        formCard.add(botonesForm, BorderLayout.SOUTH);

        // Listeners formulario
        cmbTipoVehiculo.addActionListener(e -> actualizarEtiquetaEspecifica());
        actualizarEtiquetaEspecifica();
        btnRegistrar.addActionListener(e -> accionRegistrarVehiculo());
        txtAtributoEspecifico.addActionListener(e -> accionRegistrarVehiculo());

        // Derecha: Consulta y tabla de vehículos
        JPanel tablaCard = crearCard("Vehículos Registrados");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        filtros.setBorder(new EmptyBorder(0, 0, 10, 0));

        txtBuscarVehiculo = crearCampoTexto("Buscar placa, marca o modelo...");
        txtBuscarVehiculo.setPreferredSize(new Dimension(190, 30));
        cmbFiltroTipo = new JComboBox<>(new String[]{"Todos", "Auto", "Moto", "Camioneta"});
        estilizarCombo(cmbFiltroTipo);
        cmbFiltroTipo.setPreferredSize(new Dimension(115, 30));
        cmbFiltroEstado = new JComboBox<>(new String[]{"Todos", Vehiculo.ESTADO_DISPONIBLE, Vehiculo.ESTADO_ALQUILADO});
        estilizarCombo(cmbFiltroEstado);
        cmbFiltroEstado.setPreferredSize(new Dimension(120, 30));

        filtros.add(new JLabel("Buscar:"));
        filtros.add(txtBuscarVehiculo);
        filtros.add(new JLabel("Tipo:"));
        filtros.add(cmbFiltroTipo);
        filtros.add(new JLabel("Estado:"));
        filtros.add(cmbFiltroEstado);

        String[] columnas = {"Placa", "Tipo", "Marca", "Modelo", "Tarifa Base/Día", "Recargo/Día", "Especificación", "Estado", "Acciones"};
        modeloTablaVehiculos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8;
            }
        };
        tablaVehiculos = crearTablaEstilizada(modeloTablaVehiculos);
        tablaVehiculos.setRowHeight(34);
        tablaVehiculos.getColumnModel().getColumn(4).setCellRenderer(crearRenderizadorDerecha());
        tablaVehiculos.getColumnModel().getColumn(5).setCellRenderer(crearRenderizadorDerecha());
        tablaVehiculos.getColumnModel().getColumn(7).setCellRenderer(crearRenderizadorEstado());
        tablaVehiculos.getColumnModel().getColumn(8).setCellRenderer(new AccionesVehiculoRenderer());
        tablaVehiculos.getColumnModel().getColumn(8).setCellEditor(new AccionesVehiculoEditor());
        tablaVehiculos.getColumnModel().getColumn(8).setMinWidth(82);
        tablaVehiculos.getColumnModel().getColumn(8).setPreferredWidth(86);
        tablaVehiculos.getColumnModel().getColumn(8).setMaxWidth(96);

        JScrollPane scroll = new JScrollPane(tablaVehiculos);
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel pieTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pieTabla.setOpaque(false);
        pieTabla.setBorder(new EmptyBorder(10, 0, 0, 0));
        JButton btnVerVehiculo = crearBoton("Ver Información Detallada", COLOR_SECONDARY, COLOR_SECONDARY_HOVER);
        btnVerVehiculo.addActionListener(e -> accionVerDetalleVehiculo());
        pieTabla.add(btnVerVehiculo);

        JPanel centroDerecha = new JPanel(new BorderLayout());
        centroDerecha.setOpaque(false);
        centroDerecha.add(filtros, BorderLayout.NORTH);
        centroDerecha.add(scroll, BorderLayout.CENTER);
        centroDerecha.add(pieTabla, BorderLayout.SOUTH);

        tablaCard.add(centroDerecha, BorderLayout.CENTER);

        // Eventos de filtro en vivo
        txtBuscarVehiculo.getDocument().addDocumentListener(new SimpleDocumentListener(this::refrescarTablaVehiculos));
        cmbFiltroTipo.addActionListener(e -> refrescarTablaVehiculos());
        cmbFiltroEstado.addActionListener(e -> refrescarTablaVehiculos());

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tablaCard, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarEtiquetaEspecifica() {
        String tipo = (String) cmbTipoVehiculo.getSelectedItem();
        if ("Auto".equals(tipo)) {
            lblAtributoEspecifico.setText("Puertas (2 - 6):");
            txtAtributoEspecifico.setToolTipText("Ejemplo: 4");
            txtReglaRecargo.setText("Recargo Auto: 10% diario si tiene más de 4 puertas; 5% en caso contrario.");
        } else if ("Moto".equals(tipo)) {
            lblAtributoEspecifico.setText("Cilindraje (cc):");
            txtAtributoEspecifico.setToolTipText("Ejemplo: 250");
            txtReglaRecargo.setText("Recargo Moto: 15% diario si supera 250 cc; 5% en caso contrario.");
        } else {
            lblAtributoEspecifico.setText("Carga (kg):");
            txtAtributoEspecifico.setToolTipText("Ejemplo: 1200");
            txtReglaRecargo.setText("Recargo Camioneta: 20% diario si supera 1000 kg; 10% en caso contrario.");
        }
    }

    private void accionRegistrarVehiculo() {
        try {
            String tipo = (String) cmbTipoVehiculo.getSelectedItem();
            String placa = txtPlaca.getText().trim();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            double tarifa = Double.parseDouble(txtTarifaBase.getText().trim().replace(",", "."));
            String valorEsp = txtAtributoEspecifico.getText().trim().replace(",", ".");

            Vehiculo nuevo;
            if ("Auto".equals(tipo)) {
                int puertas = Integer.parseInt(valorEsp);
                nuevo = new Auto(placa, marca, modelo, tarifa, puertas);
            } else if ("Moto".equals(tipo)) {
                int cilindraje = Integer.parseInt(valorEsp);
                nuevo = new Moto(placa, marca, modelo, tarifa, cilindraje);
            } else {
                double capacidad = Double.parseDouble(valorEsp);
                nuevo = new Camioneta(placa, marca, modelo, tarifa, capacidad);
            }

            gestor.registrarVehiculo(nuevo);
            limpiarFormularioVehiculo();
            actualizarTodo();
            JOptionPane.showMessageDialog(
                    this,
                    "Vehículo registrado exitosamente:\n" + nuevo.obtenerInfo(),
                    "Registro Exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Verifique los valores numéricos ingresados (tarifa y característica específica).",
                    "Error de Formato",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiarFormularioVehiculo() {
        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtTarifaBase.setText("");
        txtAtributoEspecifico.setText("");
        txtPlaca.requestFocus();
    }

    private void accionEditarVehiculo(String placaOriginal) {
        Vehiculo v = gestor.buscarVehiculoPorPlaca(placaOriginal);
        if (v == null) {
            return;
        }

        JDialog dialog = new JDialog(this, "Editar " + v.getTipo() + " - " + v.getPlaca(), true);
        dialog.setSize(430, 395);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(new EmptyBorder(16, 20, 14, 20));

        JLabel lblInfoTipo = new JLabel("Tipo de Vehículo: " + v.getTipo() + "  |  Estado: " + v.getEstado());
        lblInfoTipo.setFont(FONT_LABEL);
        lblInfoTipo.setForeground(COLOR_PRIMARY);
        lblInfoTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lblInfoTipo);
        contenido.add(Box.createVerticalStrut(12));

        JTextField txtPlacaEdit = crearCampoTexto("");
        txtPlacaEdit.setText(v.getPlaca());
        JTextField txtMarcaEdit = crearCampoTexto("");
        txtMarcaEdit.setText(v.getMarca());
        JPanel fila1 = crearParCampos("Placa:", txtPlacaEdit, "Marca:", txtMarcaEdit);
        fila1.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        contenido.add(fila1);
        contenido.add(Box.createVerticalStrut(10));

        JTextField txtModeloEdit = crearCampoTexto("");
        txtModeloEdit.setText(v.getModelo());
        JPanel colMod = new JPanel(new BorderLayout(0, 3));
        colMod.setOpaque(false);
        colMod.setAlignmentX(Component.LEFT_ALIGNMENT);
        colMod.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        colMod.add(crearEtiquetaCampo("Modelo:"), BorderLayout.NORTH);
        colMod.add(txtModeloEdit, BorderLayout.CENTER);
        contenido.add(colMod);
        contenido.add(Box.createVerticalStrut(10));

        JTextField txtTarifaEdit = crearCampoTexto("");
        txtTarifaEdit.setText(String.valueOf(v.getTarifaBaseDia()));

        String etiquetaEsp;
        String valorEspInicial;
        if (v instanceof Auto) {
            etiquetaEsp = "Puertas (2 - 6):";
            valorEspInicial = String.valueOf(((Auto) v).getNumPuertas());
        } else if (v instanceof Moto) {
            etiquetaEsp = "Cilindraje (cc):";
            valorEspInicial = String.valueOf(((Moto) v).getCilindraje());
        } else {
            etiquetaEsp = "Carga (kg):";
            valorEspInicial = String.valueOf(((Camioneta) v).getCapacidadCarga());
        }

        JTextField txtEspEdit = crearCampoTexto("");
        txtEspEdit.setText(valorEspInicial);

        JPanel fila2 = crearParCampos("Tarifa Base/Día ($):", txtTarifaEdit, etiquetaEsp, txtEspEdit);
        fila2.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        contenido.add(fila2);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botones.setBackground(COLOR_BG);
        JButton btnCancelar = crearBoton("Cancelar", COLOR_SECONDARY, COLOR_SECONDARY_HOVER);
        JButton btnGuardar = crearBoton("Guardar Cambios", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        btnCancelar.addActionListener(e -> dialog.dispose());
        btnGuardar.addActionListener(e -> {
            try {
                double nuevaTarifa = Double.parseDouble(txtTarifaEdit.getText().trim().replace(",", "."));
                String espTexto = txtEspEdit.getText().trim().replace(",", ".");
                double nuevoValorEsp = (v instanceof Camioneta)
                        ? Double.parseDouble(espTexto)
                        : Integer.parseInt(espTexto);

                gestor.actualizarVehiculo(
                        placaOriginal,
                        txtPlacaEdit.getText().trim(),
                        txtMarcaEdit.getText().trim(),
                        txtModeloEdit.getText().trim(),
                        nuevaTarifa,
                        nuevoValorEsp
                );
                actualizarTodo();
                dialog.dispose();
                JOptionPane.showMessageDialog(
                        this,
                        "Vehículo actualizado correctamente.",
                        "Edición Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Verifique los valores numéricos ingresados (tarifa y característica específica).",
                        "Error de Formato",
                        JOptionPane.ERROR_MESSAGE
                );
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        dialog.add(contenido, BorderLayout.CENTER);
        dialog.add(botones, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void accionEliminarVehiculo(String placa) {
        Vehiculo v = gestor.buscarVehiculoPorPlaca(placa);
        if (v == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("¿Está seguro de eliminar el vehículo de la flota?%n%s (%s %s - %s)",
                        v.getPlaca(), v.getMarca(), v.getModelo(), v.getTipo()),
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                gestor.eliminarVehiculo(placa);
                actualizarTodo();
                JOptionPane.showMessageDialog(
                        this,
                        "Vehículo " + placa + " eliminado de la flota.",
                        "Vehículo Eliminado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo eliminar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void accionVerDetalleVehiculo() {
        int fila = tablaVehiculos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un vehículo de la tabla.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String placa = (String) modeloTablaVehiculos.getValueAt(fila, 0);
        Vehiculo v = gestor.buscarVehiculoPorPlaca(placa);
        if (v != null) {
            v.mostrarInfo();
            String mensaje = String.format(
                    "Tipo: %s%nPlaca: %s%nMarca: %s%nModelo: %s%nEspecificación: %s%nTarifa Base/Día: %s%nRecargo/Día: %s%nTotal por Día: %s%nEstado: %s",
                    v.getTipo(),
                    v.getPlaca(),
                    v.getMarca(),
                    v.getModelo(),
                    v.getDetalleEspecifico(),
                    formatearMoneda(v.getTarifaBaseDia()),
                    formatearMoneda(v.getRecargo()),
                    formatearMoneda(v.getTarifaBaseDia() + v.getRecargo()),
                    v.getEstado()
            );
            JOptionPane.showMessageDialog(this, mensaje, "Detalle del Vehículo " + v.getPlaca(), JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // =========================================================================
    // PESTAÑA 2: REGISTRAR ALQUILER
    // =========================================================================
    private JPanel crearPanelNuevoAlquiler() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 0));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 6, 6, 6));

        // Tarjeta izquierda: Datos del alquiler
        JPanel formCard = crearCard("Datos del Nuevo Alquiler");
        JPanel formBody = new JPanel(new GridBagLayout());
        formBody.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int fila = 0;
        cmbVehiculosDisponibles = new JComboBox<>();
        estilizarCombo(cmbVehiculosDisponibles);
        configurarComboVehiculosBuscable();
        fila = agregarCampoFormulario(formBody, gbc, fila, "Vehículo Disponible (despliegue o escriba placa/marca):", cmbVehiculosDisponibles);

        txtDocCliente = crearCampoTexto("Ej: 1020304050");
        fila = agregarCampoFormulario(formBody, gbc, fila, "Documento del Cliente:", txtDocCliente);

        txtNombreCliente = crearCampoTexto("Ej: Carlos Andrés Gómez");
        fila = agregarCampoFormulario(formBody, gbc, fila, "Nombre Completo del Cliente:", txtNombreCliente);

        spnDiasAlquiler = new JSpinner(new SpinnerNumberModel(3, 1, 365, 1));
        spnDiasAlquiler.setFont(FONT_REGULAR);
        spnDiasAlquiler.setPreferredSize(new Dimension(0, 34));
        fila = agregarCampoFormulario(formBody, gbc, fila, "Cantidad de Días:", spnDiasAlquiler);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acciones.setBackground(COLOR_CARD);
        acciones.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
                new EmptyBorder(12, 0, 0, 0)
        ));
        JButton btnCrearAlquiler = crearBoton("Confirmar y Registrar Alquiler", COLOR_SUCCESS, COLOR_SUCCESS_HOVER);
        JButton btnLimpiarAlq = crearBoton("Limpiar", COLOR_SECONDARY, COLOR_SECONDARY_HOVER);
        acciones.add(btnCrearAlquiler);
        acciones.add(btnLimpiarAlq);

        JPanel formAlqWrapper = crearPanelScrollVertical(formBody);

        JScrollPane scrollAlqForm = new JScrollPane(formAlqWrapper);
        scrollAlqForm.setBorder(null);
        scrollAlqForm.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollAlqForm.getViewport().setBackground(COLOR_CARD);

        formCard.add(scrollAlqForm, BorderLayout.CENTER);
        formCard.add(acciones, BorderLayout.SOUTH);

        // Tarjeta derecha: Cotización en tiempo real
        JPanel cotCard = crearCard("Cotización y Resumen en Tiempo Real");
        JPanel cotBody = new JPanel(new GridBagLayout());
        cotBody.setOpaque(false);

        lblCotTipo = crearValorResumen("-");
        lblCotVehiculo = crearValorResumen("Sin vehículos disponibles");
        lblCotTarifaBase = crearValorResumen(formatearMoneda(0));
        lblCotRecargo = crearValorResumen(formatearMoneda(0));
        lblCotFechaInicio = crearValorResumen("-");
        lblCotFechaFin = crearValorResumen("-");

        lblCotTotal = new JLabel(formatearMoneda(0));
        lblCotTotal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblCotTotal.setForeground(COLOR_SUCCESS);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 6, 8, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        r = agregarFilaResumen(cotBody, c, r, "Tipo de Vehículo:", lblCotTipo);
        r = agregarFilaResumen(cotBody, c, r, "Vehículo Seleccionado:", lblCotVehiculo);
        r = agregarFilaResumen(cotBody, c, r, "Subtotal Tarifa Base:", lblCotTarifaBase);
        r = agregarFilaResumen(cotBody, c, r, "Subtotal Recargo:", lblCotRecargo);
        r = agregarFilaResumen(cotBody, c, r, "Fecha de Inicio:", lblCotFechaInicio);
        r = agregarFilaResumen(cotBody, c, r, "Fecha Estimada de Fin:", lblCotFechaFin);

        c.gridx = 0;
        c.gridy = r++;
        c.gridwidth = 2;
        c.insets = new Insets(14, 6, 10, 6);
        cotBody.add(new JSeparator(), c);

        JPanel totalBox = new JPanel(new BorderLayout(0, 4));
        totalBox.setBackground(new Color(240, 253, 244));
        totalBox.setBorder(new CompoundBorder(
                new LineBorder(new Color(187, 247, 208), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lblTotTit = new JLabel("COSTO TOTAL ESTIMADO");
        lblTotTit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTotTit.setForeground(BADGE_GREEN_FG);
        totalBox.add(lblTotTit, BorderLayout.NORTH);
        totalBox.add(lblCotTotal, BorderLayout.CENTER);

        c.gridy = r++;
        cotBody.add(totalBox, c);

        c.gridy = r;
        c.weighty = 1.0;
        cotBody.add(Box.createVerticalGlue(), c);

        cotCard.add(cotBody, BorderLayout.CENTER);

        // Listeners
        cmbVehiculosDisponibles.addActionListener(e -> {
            if (!actualizandoComboVehiculos) {
                actualizarCotizacionEnVivo();
            }
        });
        spnDiasAlquiler.addChangeListener(e -> actualizarCotizacionEnVivo());
        btnCrearAlquiler.addActionListener(e -> accionRegistrarAlquiler());
        btnLimpiarAlq.addActionListener(e -> {
            txtDocCliente.setText("");
            txtNombreCliente.setText("");
            spnDiasAlquiler.setValue(3);
            refrescarComboDisponibles();
        });

        panel.add(formCard);
        panel.add(cotCard);
        return panel;
    }

    private void configurarComboVehiculosBuscable() {
        cmbVehiculosDisponibles.setEditable(true);
        Component compEditor = cmbVehiculosDisponibles.getEditor().getEditorComponent();
        if (!(compEditor instanceof JTextField)) {
            return;
        }
        JTextField editor = (JTextField) compEditor;
        editor.setFont(FONT_REGULAR);
        editor.setToolTipText("Despliegue la lista o escriba placa, marca o modelo para buscar");
        editor.setBorder(new EmptyBorder(3, 8, 3, 8));

        // Al enfocar el campo, seleccionar el texto para poder escribir una búsqueda de inmediato
        editor.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(editor::selectAll);
            }
        });

        // Filtrado en tiempo real mientras se escribe placa, marca o modelo
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN
                        || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
                        || code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_TAB
                        || code == KeyEvent.VK_SHIFT || code == KeyEvent.VK_CONTROL
                        || code == KeyEvent.VK_ALT) {
                    return;
                }

                if (code == KeyEvent.VK_ENTER) {
                    Vehiculo v = obtenerVehiculoSeleccionadoAlquiler();
                    if (v == null && cmbVehiculosDisponibles.getItemCount() > 0) {
                        v = cmbVehiculosDisponibles.getItemAt(0);
                    }
                    if (v != null) {
                        actualizandoComboVehiculos = true;
                        cmbVehiculosDisponibles.setSelectedItem(v);
                        editor.setText(v.toString());
                        actualizandoComboVehiculos = false;
                        cmbVehiculosDisponibles.hidePopup();
                    }
                    actualizarCotizacionEnVivo();
                    return;
                }

                String textoEscrito = editor.getText();
                int caret = editor.getCaretPosition();
                filtrarComboVehiculosDisponibles(textoEscrito, caret);
            }
        });

        // Al desplegar con la flecha, si ya hay un vehículo completo seleccionado, mostrar toda la flota disponible
        cmbVehiculosDisponibles.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                if (actualizandoComboVehiculos) {
                    return;
                }
                String texto = editor.getText().trim();
                Vehiculo actual = buscarVehiculoDisponiblePorTextoExacto(texto);
                if (actual != null || texto.isEmpty()) {
                    actualizandoComboVehiculos = true;
                    DefaultComboBoxModel<Vehiculo> modelo = new DefaultComboBoxModel<>();
                    for (Vehiculo v : gestor.getVehiculosDisponibles()) {
                        modelo.addElement(v);
                    }
                    cmbVehiculosDisponibles.setModel(modelo);
                    if (actual != null) {
                        cmbVehiculosDisponibles.setSelectedItem(actual);
                    } else if (modelo.getSize() > 0) {
                        cmbVehiculosDisponibles.setSelectedIndex(-1);
                        editor.setText("");
                    }
                    actualizandoComboVehiculos = false;
                }
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                if (!actualizandoComboVehiculos) {
                    actualizarCotizacionEnVivo();
                }
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                // Sin acción adicional
            }
        });
    }

    private void filtrarComboVehiculosDisponibles(String textoEscrito, int caretPos) {
        String filtro = textoEscrito == null ? "" : textoEscrito.trim().toLowerCase();
        List<Vehiculo> disponibles = gestor.getVehiculosDisponibles();

        DefaultComboBoxModel<Vehiculo> modeloFiltrado = new DefaultComboBoxModel<>();
        for (Vehiculo v : disponibles) {
            boolean coincide = filtro.isEmpty()
                    || v.getPlaca().toLowerCase().contains(filtro)
                    || v.getMarca().toLowerCase().contains(filtro)
                    || v.getModelo().toLowerCase().contains(filtro)
                    || v.getTipo().toLowerCase().contains(filtro)
                    || v.toString().toLowerCase().contains(filtro);
            if (coincide) {
                modeloFiltrado.addElement(v);
            }
        }

        actualizandoComboVehiculos = true;
        cmbVehiculosDisponibles.setModel(modeloFiltrado);
        cmbVehiculosDisponibles.setSelectedIndex(-1);

        JTextField editor = (JTextField) cmbVehiculosDisponibles.getEditor().getEditorComponent();
        editor.setText(textoEscrito);
        int posSegura = Math.min(Math.max(0, caretPos), textoEscrito.length());
        editor.setCaretPosition(posSegura);
        actualizandoComboVehiculos = false;

        if (modeloFiltrado.getSize() > 0) {
            if (!cmbVehiculosDisponibles.isPopupVisible()) {
                cmbVehiculosDisponibles.showPopup();
            }
        } else {
            cmbVehiculosDisponibles.hidePopup();
        }
        actualizarCotizacionEnVivo();
    }

    private Vehiculo buscarVehiculoDisponiblePorTextoExacto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        String buscado = texto.trim();
        for (Vehiculo v : gestor.getVehiculosDisponibles()) {
            if (v.toString().equalsIgnoreCase(buscado) || v.getPlaca().equalsIgnoreCase(buscado)) {
                return v;
            }
        }
        return null;
    }

    private Vehiculo obtenerVehiculoSeleccionadoAlquiler() {
        Object item = cmbVehiculosDisponibles.getSelectedItem();
        if (item instanceof Vehiculo) {
            Vehiculo v = (Vehiculo) item;
            return v.estaDisponible() ? v : null;
        }
        String texto = item != null ? item.toString() : "";
        if (texto.trim().isEmpty() && cmbVehiculosDisponibles.getEditor().getEditorComponent() instanceof JTextField) {
            texto = ((JTextField) cmbVehiculosDisponibles.getEditor().getEditorComponent()).getText();
        }
        Vehiculo exacto = buscarVehiculoDisponiblePorTextoExacto(texto);
        if (exacto != null) {
            return exacto;
        }
        // Si el filtro dejó una única coincidencia exacta, usarla automáticamente
        if (!texto.trim().isEmpty() && cmbVehiculosDisponibles.getItemCount() == 1) {
            Vehiculo unico = cmbVehiculosDisponibles.getItemAt(0);
            if (unico != null && unico.estaDisponible()) {
                return unico;
            }
        }
        return null;
    }

    private void actualizarCotizacionEnVivo() {
        Vehiculo v = obtenerVehiculoSeleccionadoAlquiler();
        int dias = (Integer) spnDiasAlquiler.getValue();

        if (v == null) {
            lblCotTipo.setText("-");
            lblCotVehiculo.setText(gestor.getVehiculosDisponibles().isEmpty()
                    ? "No hay vehículos disponibles"
                    : "Seleccione un vehículo de la lista");
            lblCotTarifaBase.setText(formatearMoneda(0));
            lblCotRecargo.setText(formatearMoneda(0));
            lblCotFechaInicio.setText("-");
            lblCotFechaFin.setText("-");
            lblCotTotal.setText(formatearMoneda(0));
            return;
        }

        Date inicio = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(inicio);
        cal.add(Calendar.DAY_OF_MONTH, dias);

        double subtotalBase = v.getTarifaBaseDia() * dias;
        double subtotalRecargo = v.getRecargo() * dias;
        double total = v.calcularCosto(dias);

        lblCotTipo.setText(v.getTipo() + " (" + v.getDetalleEspecifico() + ")");
        lblCotVehiculo.setText(v.getPlaca() + " - " + v.getMarca() + " " + v.getModelo());
        lblCotTarifaBase.setText(String.format("%s (%s x %d días)", formatearMoneda(subtotalBase), formatearMoneda(v.getTarifaBaseDia()), dias));
        lblCotRecargo.setText(String.format("%s (%s x %d días)", formatearMoneda(subtotalRecargo), formatearMoneda(v.getRecargo()), dias));
        lblCotFechaInicio.setText(FORMATO_FECHA.format(inicio));
        lblCotFechaFin.setText(FORMATO_FECHA.format(cal.getTime()));
        lblCotTotal.setText(formatearMoneda(total));
    }

    private void accionRegistrarAlquiler() {
        try {
            Vehiculo seleccionado = obtenerVehiculoSeleccionadoAlquiler();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Seleccione un vehículo disponible válido (desplegando la lista o escribiendo su placa/marca).",
                        "Vehículo no seleccionado",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            String doc = txtDocCliente.getText().trim();
            String nombre = txtNombreCliente.getText().trim();
            int dias = (Integer) spnDiasAlquiler.getValue();

            Cliente cliente = new Cliente(doc, nombre);
            Alquiler alquiler = gestor.registrarAlquiler(seleccionado, cliente, dias);

            txtDocCliente.setText("");
            txtNombreCliente.setText("");
            spnDiasAlquiler.setValue(3);
            actualizarTodo();

            JOptionPane.showMessageDialog(
                    this,
                    String.format("Alquiler #%d registrado correctamente.%nVehículo: %s (%s %s)%nCliente: %s%nDías: %d%nCosto Total: %s",
                            alquiler.getIdAlquiler(),
                            seleccionado.getPlaca(),
                            seleccionado.getMarca(),
                            seleccionado.getModelo(),
                            cliente.toString(),
                            alquiler.getDias(),
                            formatearMoneda(alquiler.getCostoTotal())),
                    "Alquiler Registrado",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Registrar Alquiler", JOptionPane.WARNING_MESSAGE);
        }
    }

    // =========================================================================
    // PESTAÑA 3: ALQUILERES ACTIVOS
    // =========================================================================
    private JPanel crearPanelAlquileresActivos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 6, 6, 6));

        JPanel card = crearCard("Gestión de Alquileres Activos");

        String[] columnas = {"ID", "Placa", "Vehículo", "Tipo", "Cliente", "Documento", "Días", "Fecha Inicio", "Fecha Fin Est.", "Costo Total", "Estado"};
        modeloTablaActivos = crearModeloNoEditable(columnas);
        tablaActivos = crearTablaEstilizada(modeloTablaActivos);
        tablaActivos.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaActivos.getColumnModel().getColumn(0).setCellRenderer(crearRenderizadorCentro());
        tablaActivos.getColumnModel().getColumn(6).setPreferredWidth(50);
        tablaActivos.getColumnModel().getColumn(6).setCellRenderer(crearRenderizadorCentro());
        tablaActivos.getColumnModel().getColumn(9).setCellRenderer(crearRenderizadorDerecha());
        tablaActivos.getColumnModel().getColumn(10).setCellRenderer(crearRenderizadorEstado());

        JScrollPane scroll = new JScrollPane(tablaActivos);
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraAcciones.setOpaque(false);
        barraAcciones.setBorder(new EmptyBorder(12, 0, 0, 0));

        JButton btnVerDetalle = crearBoton("Ver Detalle", COLOR_SECONDARY, COLOR_SECONDARY_HOVER);
        JButton btnActualizar = crearBoton("Actualizar Alquiler", COLOR_WARNING, COLOR_WARNING_HOVER);
        JButton btnFinalizar = crearBoton("Finalizar Alquiler", COLOR_SUCCESS, COLOR_SUCCESS_HOVER);
        JButton btnEliminar = crearBoton("Eliminar Alquiler", COLOR_DANGER, COLOR_DANGER_HOVER);

        btnVerDetalle.addActionListener(e -> accionVerDetalleAlquiler(tablaActivos, modeloTablaActivos));
        btnActualizar.addActionListener(e -> accionActualizarAlquiler());
        btnFinalizar.addActionListener(e -> accionFinalizarAlquiler());
        btnEliminar.addActionListener(e -> accionEliminarAlquiler(tablaActivos, modeloTablaActivos));

        barraAcciones.add(btnVerDetalle);
        barraAcciones.add(btnActualizar);
        barraAcciones.add(btnFinalizar);
        barraAcciones.add(btnEliminar);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(scroll, BorderLayout.CENTER);
        body.add(barraAcciones, BorderLayout.SOUTH);

        card.add(body, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private Integer obtenerIdSeleccionado(JTable tabla, DefaultTableModel modelo) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un alquiler de la tabla.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (Integer) modelo.getValueAt(fila, 0);
    }

    private void accionActualizarAlquiler() {
        Integer id = obtenerIdSeleccionado(tablaActivos, modeloTablaActivos);
        if (id == null) {
            return;
        }
        Alquiler alquiler = gestor.buscarAlquilerPorId(id);
        if (alquiler == null) {
            return;
        }

        JDialog dialog = new JDialog(this, "Actualizar Alquiler #" + id, true);
        dialog.setSize(430, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(new EmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int fila = 0;
        JLabel lblVeh = new JLabel("Vehículo: " + alquiler.getVehiculo().getPlaca() + " - " + alquiler.getVehiculo().getMarca() + " " + alquiler.getVehiculo().getModelo());
        lblVeh.setFont(FONT_LABEL);
        lblVeh.setForeground(COLOR_PRIMARY);
        gbc.gridy = fila++;
        contenido.add(lblVeh, gbc);

        JTextField txtDocEdit = crearCampoTexto("");
        txtDocEdit.setText(alquiler.getClienteAlquiler().getDocumento());
        fila = agregarCampoFormulario(contenido, gbc, fila, "Documento del Cliente:", txtDocEdit);

        JTextField txtNomEdit = crearCampoTexto("");
        txtNomEdit.setText(alquiler.getClienteAlquiler().getNombre());
        fila = agregarCampoFormulario(contenido, gbc, fila, "Nombre del Cliente:", txtNomEdit);

        JSpinner spnDiasEdit = new JSpinner(new SpinnerNumberModel(alquiler.getDias(), 1, 365, 1));
        spnDiasEdit.setFont(FONT_REGULAR);
        spnDiasEdit.setPreferredSize(new Dimension(0, 32));
        fila = agregarCampoFormulario(contenido, gbc, fila, "Cantidad de Días:", spnDiasEdit);

        JLabel lblNuevoCosto = new JLabel("Nuevo costo total: " + formatearMoneda(alquiler.getCostoTotal()));
        lblNuevoCosto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNuevoCosto.setForeground(COLOR_SUCCESS);
        gbc.gridy = fila++;
        gbc.insets = new Insets(10, 4, 4, 4);
        contenido.add(lblNuevoCosto, gbc);

        spnDiasEdit.addChangeListener(e -> {
            int d = (Integer) spnDiasEdit.getValue();
            double nuevoTotal = alquiler.getVehiculo().calcularCosto(d);
            lblNuevoCosto.setText("Nuevo costo total: " + formatearMoneda(nuevoTotal));
        });

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botones.setBackground(COLOR_BG);
        JButton btnGuardar = crearBoton("Guardar Cambios", COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        JButton btnCancelar = crearBoton("Cancelar", COLOR_SECONDARY, COLOR_SECONDARY_HOVER);
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        btnCancelar.addActionListener(e -> dialog.dispose());
        btnGuardar.addActionListener(e -> {
            try {
                int nuevosDias = (Integer) spnDiasEdit.getValue();
                gestor.actualizarAlquiler(id, nuevosDias, txtDocEdit.getText().trim(), txtNomEdit.getText().trim());
                actualizarTodo();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Alquiler #" + id + " actualizado correctamente.", "Actualización Exitosa", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error de Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        dialog.add(contenido, BorderLayout.CENTER);
        dialog.add(botones, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void accionFinalizarAlquiler() {
        Integer id = obtenerIdSeleccionado(tablaActivos, modeloTablaActivos);
        if (id == null) {
            return;
        }
        Alquiler alquiler = gestor.buscarAlquilerPorId(id);
        if (alquiler == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("¿Desea finalizar el alquiler #%d?%nVehículo: %s (%s %s)%nCliente: %s%nMonto a sumar a ganancias: %s",
                        id,
                        alquiler.getVehiculo().getPlaca(),
                        alquiler.getVehiculo().getMarca(),
                        alquiler.getVehiculo().getModelo(),
                        alquiler.getClienteAlquiler().getNombre(),
                        formatearMoneda(alquiler.getCostoTotal())),
                "Confirmar Finalización",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                gestor.finalizarAlquiler(id);
                actualizarTodo();
                JOptionPane.showMessageDialog(
                        this,
                        "Alquiler #" + id + " finalizado.\nEl vehículo " + alquiler.getVehiculo().getPlaca() + " ahora está DISPONIBLE.",
                        "Alquiler Finalizado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void accionEliminarAlquiler(JTable tabla, DefaultTableModel modelo) {
        Integer id = obtenerIdSeleccionado(tabla, modelo);
        if (id == null) {
            return;
        }
        Alquiler alquiler = gestor.buscarAlquilerPorId(id);
        if (alquiler == null) {
            return;
        }
        String nota = alquiler.isActivo()
                ? "El vehículo volverá a estado DISPONIBLE."
                : "El monto se descontará de las ganancias acumuladas.";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar el alquiler #" + id + "?\n" + nota,
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            gestor.eliminarAlquiler(id);
            actualizarTodo();
            JOptionPane.showMessageDialog(this, "Alquiler #" + id + " eliminado.", "Eliminado", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void accionVerDetalleAlquiler(JTable tabla, DefaultTableModel modelo) {
        Integer id = obtenerIdSeleccionado(tabla, modelo);
        if (id == null) {
            return;
        }
        Alquiler a = gestor.buscarAlquilerPorId(id);
        if (a != null) {
            a.mostrarInfo();
            Vehiculo v = a.getVehiculo();
            String detalle = String.format(
                    "Alquiler #%d (%s)%n%n" +
                    "--- Cliente ---%nNombre: %s%nDocumento: %s%n%n" +
                    "--- Vehículo ---%nTipo: %s (%s)%nPlaca: %s%nMarca/Modelo: %s %s%nTarifa Base/Día: %s%nRecargo/Día: %s%n%n" +
                    "--- Fechas y Costo ---%nDías: %d%nFecha Inicio: %s%nFecha Fin: %s%nCosto Total: %s",
                    a.getIdAlquiler(),
                    a.isActivo() ? "ACTIVO" : "FINALIZADO",
                    a.getClienteAlquiler().getNombre(),
                    a.getClienteAlquiler().getDocumento(),
                    v.getTipo(),
                    v.getDetalleEspecifico(),
                    v.getPlaca(),
                    v.getMarca(),
                    v.getModelo(),
                    formatearMoneda(v.getTarifaBaseDia()),
                    formatearMoneda(v.getRecargo()),
                    a.getDias(),
                    a.getFechaInicioFormateada(),
                    a.getFechaFinFormateada(),
                    formatearMoneda(a.getCostoTotal())
            );
            JOptionPane.showMessageDialog(this, detalle, "Detalle del Alquiler #" + id, JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // =========================================================================
    // PESTAÑA 4: HISTORIAL Y GANANCIAS
    // =========================================================================
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 6, 6, 6));

        // Resumen financiero superior
        JPanel resumenFin = new JPanel(new GridLayout(1, 3, 14, 0));
        resumenFin.setOpaque(false);

        lblHistGanancias = new JLabel(formatearMoneda(0));
        lblHistProyectado = new JLabel(formatearMoneda(0));
        lblHistTotalReg = new JLabel("0");

        resumenFin.add(crearTarjetaKpi("Ganancias Confirmadas (Finalizados)", lblHistGanancias, new JLabel("Ingresos efectivamente cerrados"), COLOR_SUCCESS));
        resumenFin.add(crearTarjetaKpi("Ingresos Proyectados (Activos)", lblHistProyectado, new JLabel("Pendientes por finalizar"), COLOR_WARNING));
        resumenFin.add(crearTarjetaKpi("Total Alquileres Registrados", lblHistTotalReg, new JLabel("Histórico completo"), COLOR_PRIMARY));

        JPanel card = crearCard("Historial Completo de Alquileres");

        JPanel barraTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraTop.setOpaque(false);
        barraTop.setBorder(new EmptyBorder(0, 0, 10, 0));
        cmbFiltroHistorial = new JComboBox<>(new String[]{"Todos", "Solo Activos", "Solo Finalizados"});
        estilizarCombo(cmbFiltroHistorial);
        cmbFiltroHistorial.addActionListener(e -> refrescarTablaHistorial());

        barraTop.add(new JLabel("Filtrar por estado:"));
        barraTop.add(cmbFiltroHistorial);

        String[] columnas = {"ID", "Placa", "Vehículo", "Tipo", "Cliente", "Documento", "Días", "Fecha Inicio", "Fecha Fin", "Costo Total", "Estado"};
        modeloTablaHistorial = crearModeloNoEditable(columnas);
        tablaHistorial = crearTablaEstilizada(modeloTablaHistorial);
        tablaHistorial.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaHistorial.getColumnModel().getColumn(0).setCellRenderer(crearRenderizadorCentro());
        tablaHistorial.getColumnModel().getColumn(6).setPreferredWidth(50);
        tablaHistorial.getColumnModel().getColumn(6).setCellRenderer(crearRenderizadorCentro());
        tablaHistorial.getColumnModel().getColumn(9).setCellRenderer(crearRenderizadorDerecha());
        tablaHistorial.getColumnModel().getColumn(10).setCellRenderer(crearRenderizadorEstado());

        JScrollPane scroll = new JScrollPane(tablaHistorial);
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel barraPie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraPie.setOpaque(false);
        barraPie.setBorder(new EmptyBorder(10, 0, 0, 0));
        JButton btnVerHist = crearBoton("Ver Detalle", COLOR_SECONDARY, COLOR_SECONDARY_HOVER);
        JButton btnEliminarHist = crearBoton("Eliminar Registro", COLOR_DANGER, COLOR_DANGER_HOVER);

        btnVerHist.addActionListener(e -> accionVerDetalleAlquiler(tablaHistorial, modeloTablaHistorial));
        btnEliminarHist.addActionListener(e -> accionEliminarAlquiler(tablaHistorial, modeloTablaHistorial));

        barraPie.add(btnVerHist);
        barraPie.add(btnEliminarHist);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(barraTop, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        body.add(barraPie, BorderLayout.SOUTH);

        card.add(body, BorderLayout.CENTER);

        panel.add(resumenFin, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // SINCRONIZACIÓN DE DATOS EN TODA LA INTERFAZ
    // =========================================================================
    private void actualizarTodo() {
        refrescarKpis();
        refrescarTablaVehiculos();
        refrescarComboDisponibles();
        refrescarTablaActivos();
        refrescarTablaHistorial();
    }

    private void refrescarKpis() {
        int totalVeh = gestor.getVehiculos().size();
        int disponibles = gestor.getVehiculosDisponibles().size();
        int alquilados = totalVeh - disponibles;
        int activos = gestor.getAlquileresActivos().size();
        int finalizados = gestor.getAlquileresFinalizados().size();

        lblKpiVehiculos.setText(String.valueOf(totalVeh));
        lblKpiVehiculosSub.setText(disponibles + " disponibles / " + alquilados + " alquilados");
        lblKpiActivos.setText(String.valueOf(activos));
        lblKpiFinalizados.setText(String.valueOf(finalizados));
        lblKpiGanancias.setText(formatearMoneda(gestor.getGananciasAcumuladas()));

        lblHistGanancias.setText(formatearMoneda(gestor.getGananciasAcumuladas()));
        lblHistProyectado.setText(formatearMoneda(gestor.getIngresosActivosProyectados()));
        lblHistTotalReg.setText(String.valueOf(gestor.getAlquileres().size()));
    }

    private void refrescarTablaVehiculos() {
        modeloTablaVehiculos.setRowCount(0);
        String textoBusqueda = txtBuscarVehiculo.getText().trim().toLowerCase();
        String tipoFiltro = (String) cmbFiltroTipo.getSelectedItem();
        String estadoFiltro = (String) cmbFiltroEstado.getSelectedItem();

        for (Vehiculo v : gestor.getVehiculos()) {
            boolean coincideTexto = textoBusqueda.isEmpty()
                    || v.getPlaca().toLowerCase().contains(textoBusqueda)
                    || v.getMarca().toLowerCase().contains(textoBusqueda)
                    || v.getModelo().toLowerCase().contains(textoBusqueda);
            boolean coincideTipo = "Todos".equals(tipoFiltro) || v.getTipo().equalsIgnoreCase(tipoFiltro);
            boolean coincideEstado = "Todos".equals(estadoFiltro) || v.getEstado().equalsIgnoreCase(estadoFiltro);

            if (coincideTexto && coincideTipo && coincideEstado) {
                modeloTablaVehiculos.addRow(new Object[]{
                        v.getPlaca(),
                        v.getTipo(),
                        v.getMarca(),
                        v.getModelo(),
                        formatearMoneda(v.getTarifaBaseDia()),
                        formatearMoneda(v.getRecargo()),
                        v.getDetalleEspecifico(),
                        v.getEstado(),
                        v.getPlaca()
                });
            }
        }
    }

    private void refrescarComboDisponibles() {
        Vehiculo previo = obtenerVehiculoSeleccionadoAlquiler();
        actualizandoComboVehiculos = true;
        DefaultComboBoxModel<Vehiculo> modelo = new DefaultComboBoxModel<>();
        List<Vehiculo> disponibles = gestor.getVehiculosDisponibles();
        for (Vehiculo v : disponibles) {
            modelo.addElement(v);
        }
        cmbVehiculosDisponibles.setModel(modelo);
        if (previo != null && disponibles.contains(previo)) {
            cmbVehiculosDisponibles.setSelectedItem(previo);
        } else if (modelo.getSize() > 0) {
            cmbVehiculosDisponibles.setSelectedIndex(0);
        } else {
            cmbVehiculosDisponibles.setSelectedIndex(-1);
            if (cmbVehiculosDisponibles.getEditor().getEditorComponent() instanceof JTextField) {
                ((JTextField) cmbVehiculosDisponibles.getEditor().getEditorComponent()).setText("");
            }
        }
        actualizandoComboVehiculos = false;
        actualizarCotizacionEnVivo();
    }

    private void refrescarTablaActivos() {
        modeloTablaActivos.setRowCount(0);
        for (Alquiler a : gestor.getAlquileresActivos()) {
            modeloTablaActivos.addRow(crearFilaAlquiler(a));
        }
    }

    private void refrescarTablaHistorial() {
        modeloTablaHistorial.setRowCount(0);
        String filtro = (String) cmbFiltroHistorial.getSelectedItem();
        for (Alquiler a : gestor.getAlquileres()) {
            boolean mostrar = "Todos".equals(filtro)
                    || ("Solo Activos".equals(filtro) && a.isActivo())
                    || ("Solo Finalizados".equals(filtro) && !a.isActivo());
            if (mostrar) {
                modeloTablaHistorial.addRow(crearFilaAlquiler(a));
            }
        }
    }

    private Object[] crearFilaAlquiler(Alquiler a) {
        Vehiculo v = a.getVehiculo();
        return new Object[]{
                a.getIdAlquiler(),
                v.getPlaca(),
                v.getMarca() + " " + v.getModelo(),
                v.getTipo(),
                a.getClienteAlquiler().getNombre(),
                a.getClienteAlquiler().getDocumento(),
                a.getDias(),
                a.getFechaInicioFormateada(),
                a.getFechaFinFormateada(),
                formatearMoneda(a.getCostoTotal()),
                a.isActivo() ? "ACTIVO" : "FINALIZADO"
        };
    }

    // =========================================================================
    // UTILIDADES DE ESTILO Y COMPONENTES SWING
    // =========================================================================
    private JPanel crearCard(String titulo) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(COLOR_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONT_SECTION);
        lblTitulo.setForeground(COLOR_TEXT);
        lblTitulo.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
                new EmptyBorder(0, 0, 6, 0)
        ));

        card.add(lblTitulo, BorderLayout.NORTH);
        return card;
    }

    private int agregarCampoFormulario(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JComponent campo) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(COLOR_TEXT);

        gbc.gridy = fila++;
        gbc.insets = new Insets(8, 2, 2, 2);
        panel.add(lbl, gbc);

        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 2, 4, 2);
        panel.add(campo, gbc);
        return fila;
    }

    private int agregarFilaResumen(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JLabel valor) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(COLOR_MUTED);

        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.4;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        panel.add(valor, gbc);

        return fila + 1;
    }

    private JLabel crearValorResumen(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_TEXT);
        return lbl;
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(COLOR_TEXT);
        return lbl;
    }

    private JPanel crearParCampos(String etiqueta1, JComponent campo1, String etiqueta2, JComponent campo2) {
        return crearParCamposConEtiqueta(crearEtiquetaCampo(etiqueta1), campo1, crearEtiquetaCampo(etiqueta2), campo2);
    }

    private JPanel crearParCamposConEtiqueta(JLabel lbl1, JComponent campo1, JLabel lbl2, JComponent campo2) {
        JPanel par = new JPanel(new GridLayout(1, 2, 10, 0));
        par.setOpaque(false);

        JPanel col1 = new JPanel(new BorderLayout(0, 3));
        col1.setOpaque(false);
        col1.add(lbl1, BorderLayout.NORTH);
        col1.add(campo1, BorderLayout.CENTER);

        JPanel col2 = new JPanel(new BorderLayout(0, 3));
        col2.setOpaque(false);
        col2.add(lbl2, BorderLayout.NORTH);
        col2.add(campo2, BorderLayout.CENTER);

        par.add(col1);
        par.add(col2);
        return par;
    }

    private JButton crearBotonIconoTabla(String tipoIcono, String tooltip, Color fg, Color bgNormal, Color bgHover) {
        JButton btn = new JButton() {
            private static final long serialVersionUID = 1L;
            private boolean hover = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(hover ? bgHover : bgNormal);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 7, 7);

                g2.setColor(fg);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = w / 2;
                int cy = h / 2;

                if ("editar".equals(tipoIcono)) {
                    // Ícono de lápiz
                    int[] xPts = {cx - 5, cx + 2, cx + 5, cx - 2};
                    int[] yPts = {cy + 2, cy - 5, cy - 2, cy + 5};
                    g2.drawPolygon(xPts, yPts, 4);
                    g2.drawLine(cx - 5, cy + 2, cx - 6, cy + 6);
                    g2.drawLine(cx - 2, cy + 5, cx - 6, cy + 6);
                    g2.drawLine(cx + 1, cy - 4, cx + 4, cy - 1);
                } else {
                    // Ícono de canasta / papelera
                    g2.drawLine(cx - 6, cy - 4, cx + 6, cy - 4); // Tapa
                    g2.drawLine(cx - 2, cy - 6, cx + 2, cy - 6); // Asa
                    g2.drawLine(cx - 2, cy - 6, cx - 2, cy - 4);
                    g2.drawLine(cx + 2, cy - 6, cx + 2, cy - 4);
                    g2.drawRoundRect(cx - 5, cy - 4, 10, 10, 2, 2); // Cuerpo
                    g2.drawLine(cx - 2, cy - 1, cx - 2, cy + 3);
                    g2.drawLine(cx + 2, cy - 1, cx + 2, cy + 3);
                }
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(28, 26));
        btn.setToolTipText(tooltip);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private class AccionesVehiculoRenderer extends JPanel implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        AccionesVehiculoRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 6, 4));
            setOpaque(true);
            add(crearBotonIconoTabla("editar", "Editar vehículo", COLOR_PRIMARY, new Color(239, 246, 255), new Color(219, 234, 254)));
            add(crearBotonIconoTabla("eliminar", "Eliminar vehículo", COLOR_DANGER, new Color(254, 242, 242), new Color(254, 226, 226)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    private class AccionesVehiculoEditor extends AbstractCellEditor implements TableCellEditor {
        private static final long serialVersionUID = 1L;
        private final JPanel panel;
        private String placaActual;

        AccionesVehiculoEditor() {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
            panel.setOpaque(true);

            JButton btnEditar = crearBotonIconoTabla("editar", "Editar vehículo", COLOR_PRIMARY, new Color(239, 246, 255), new Color(219, 234, 254));
            JButton btnEliminar = crearBotonIconoTabla("eliminar", "Eliminar vehículo", COLOR_DANGER, new Color(254, 242, 242), new Color(254, 226, 226));

            btnEditar.addActionListener(e -> {
                String placa = placaActual;
                fireEditingStopped();
                if (placa != null) {
                    SwingUtilities.invokeLater(() -> accionEditarVehiculo(placa));
                }
            });

            btnEliminar.addActionListener(e -> {
                String placa = placaActual;
                fireEditingStopped();
                if (placa != null) {
                    SwingUtilities.invokeLater(() -> accionEliminarVehiculo(placa));
                }
            });

            panel.add(btnEditar);
            panel.add(btnEliminar);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            placaActual = value != null ? value.toString() : null;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return placaActual;
        }
    }

    private JPanel crearPanelScrollVertical(JComponent contenido) {
        class VerticalScrollPanel extends JPanel implements Scrollable {
            private static final long serialVersionUID = 1L;

            VerticalScrollPanel() {
                super(new BorderLayout());
                setBackground(COLOR_CARD);
            }

            @Override
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            @Override
            public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
                return 16;
            }

            @Override
            public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
                return 48;
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                return false;
            }
        }

        VerticalScrollPanel wrapper = new VerticalScrollPanel();
        wrapper.add(contenido, BorderLayout.NORTH);
        return wrapper;
    }

    private JTextField crearCampoTexto(String tooltip) {
        JTextField campo = new JTextField();
        campo.setFont(FONT_REGULAR);
        campo.setPreferredSize(new Dimension(0, 29));
        campo.setToolTipText(tooltip);
        Border borde = new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(3, 9, 3, 9)
        );
        campo.setBorder(borde);
        return campo;
    }

    private void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 34));
    }

    private JButton crearBoton(String texto, Color fondo, Color hover) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(fondo);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(fondo);
            }
        });
        return btn;
    }

    private DefaultTableModel crearModeloNoEditable(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable crearTablaEstilizada(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(FONT_REGULAR);
        tabla.setRowHeight(30);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(new Color(241, 245, 249));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(COLOR_TEXT);
        tabla.setFillsViewportHeight(true);

        DefaultTableCellRenderer renderIzq = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        };
        tabla.setDefaultRenderer(Object.class, renderIzq);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(COLOR_TEXT);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));

        return tabla;
    }

    private DefaultTableCellRenderer crearRenderizadorDerecha() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                lbl.setBorder(new EmptyBorder(0, 8, 0, 12));
                return lbl;
            }
        };
    }

    private DefaultTableCellRenderer crearRenderizadorCentro() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(new EmptyBorder(0, 6, 0, 6));
                return lbl;
            }
        };
    }

    private DefaultTableCellRenderer crearRenderizadorEstado() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String estado = value != null ? value.toString() : "";

                if (!isSelected) {
                    if ("DISPONIBLE".equalsIgnoreCase(estado) || "ACTIVO".equalsIgnoreCase(estado)) {
                        lbl.setBackground(BADGE_GREEN_BG);
                        lbl.setForeground(BADGE_GREEN_FG);
                    } else if ("ALQUILADO".equalsIgnoreCase(estado)) {
                        lbl.setBackground(BADGE_AMBER_BG);
                        lbl.setForeground(BADGE_AMBER_FG);
                    } else {
                        lbl.setBackground(BADGE_GRAY_BG);
                        lbl.setForeground(BADGE_GRAY_FG);
                    }
                }
                return lbl;
            }
        };
    }

    private String formatearMoneda(double valor) {
        return FORMATO_MONEDA.format(valor);
    }

    private static class SimpleDocumentListener implements DocumentListener {
        private final Runnable callback;

        SimpleDocumentListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            callback.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            callback.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            callback.run();
        }
    }
}
