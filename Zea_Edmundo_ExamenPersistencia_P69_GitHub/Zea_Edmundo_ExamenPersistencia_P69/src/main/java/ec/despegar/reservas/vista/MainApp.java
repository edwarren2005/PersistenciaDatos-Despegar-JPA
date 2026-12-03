package ec.despegar.reservas.vista;

import ec.despegar.reservas.modelo.*;
import ec.despegar.reservas.servicio.ReservaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.util.List;

public class MainApp extends JFrame {
    private static final Color MORADO_DESPEGAR = new Color(67, 25, 132);
    private static final Color AZUL_ACCION = new Color(30, 110, 217);
    private static final Color FONDO = new Color(244, 245, 249);

    private final ReservaService service = new ReservaService();

    private final JTextField txtCodigo = new JTextField(12);
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JComboBox<Vuelo> cbVuelo = new JComboBox<>();
    private final JSpinner spBoletos = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JComboBox<String> cbEstado = new JComboBox<>(new String[]{"EMITIDA", "REPROGRAMADA", "CANCELADA"});
    private final JComboBox<String> cbEquipaje = new JComboBox<>(new String[]{"Equipaje de Mano", "Bodega 23kg", "Full + Maleta"});
    private final JTextField txtAsiento = new JTextField("14A", 8);
    private final JCheckBox chkSeguro = new JCheckBox("Seguro de viaje", true);
    private final DefaultTableModel modCrud = new DefaultTableModel(
            new Object[]{"ID", "Código", "Cliente", "Vuelo / Ruta", "Boletos", "Total ($)", "Estado", "Equipaje"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblCrud = new JTable(modCrud);
    private Long idSeleccionado = null;

    private final JComboBox<String> cbJpqlEstado = new JComboBox<>(new String[]{"EMITIDA", "REPROGRAMADA", "CANCELADA"});
    private final JTextField txtJpqlMonto = new JTextField("300.00", 10);
    private final JTextField txtJpqlIata = new JTextField("LA", 6);
    private final JLabel lblJpqlInfo = new JLabel("Seleccione una de las 3 consultas JPQL para ejecutar:");
    private final DefaultTableModel modJpql = new DefaultTableModel(
            new Object[]{"Código", "Cliente", "Aerolínea", "Ruta", "Fecha Reserva", "Total ($)", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblJpql = new JTable(modJpql);

    private final JTextField txtFiltro = new JTextField(18);
    private final JComboBox<String> cbOrdenCampo = new JComboBox<>(new String[]{"Monto", "Fecha", "Codigo", "Cliente"});
    private final JComboBox<String> cbOrdenDir = new JComboBox<>(new String[]{"DESC", "ASC"});
    private final JComboBox<Integer> cbTamPagina = new JComboBox<>(new Integer[]{2, 3, 5, 10});
    private final JLabel lblPaginaInfo = new JLabel("Página 1 de 1");
    private int paginaActual = 0;
    private final DefaultTableModel modPag = new DefaultTableModel(
            new Object[]{"ID", "Código", "Cliente", "Destino", "Fecha", "Monto ($)", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblPag = new JTable(modPag);

    public MainApp() {
        super("Despegar Ecuador — Sistema de Gestión de Reservas (JPA / Hibernate)");
        service.inicializarDatosBase();

        setSize(1120, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                ReservaService.cerrarFactory();
                dispose();
                System.exit(0);
            }
        });

        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MORADO_DESPEGAR);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("Despegar Ecuador | Persistencia de Datos con JPA e Hibernate");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Gestión CRUD (Reservas)", construirPanelCrud());
        tabs.addTab("2. Consultas JPQL (3 Consultas)", construirPanelJpql());
        tabs.addTab("3. Filtrado, Ordenamiento y Paginación", construirPanelPaginacion());
        add(tabs, BorderLayout.CENTER);

        cargarCombos();
        refrescarCrud();
        ejecutarConsultaPaginada();
    }

    private JPanel construirPanelCrud() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(FONDO);
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Datos de la Reserva (Entidad Principal)"));

        form.add(new JLabel("Código Reserva:")); form.add(txtCodigo);
        form.add(new JLabel("Cliente:")); form.add(cbCliente);
        form.add(new JLabel("Vuelo:")); form.add(cbVuelo);
        form.add(new JLabel("Cantidad Boletos:")); form.add(spBoletos);
        form.add(new JLabel("Estado:")); form.add(cbEstado);
        form.add(new JLabel("Tipo Equipaje (1:1):")); form.add(cbEquipaje);
        form.add(new JLabel("Asiento:")); form.add(txtAsiento);
        form.add(new JLabel("Cobertura:")); form.add(chkSeguro);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        botones.setOpaque(false);
        JButton btnGuardar = new JButton("Crear Reserva (persist)");
        JButton btnActualizar = new JButton("Actualizar Seleccionada (dirty checking)");
        JButton btnEliminar = new JButton("Eliminar Reserva (remove)");
        JButton btnLimpiar = new JButton("Limpiar Campos");

        btnGuardar.setBackground(AZUL_ACCION); btnGuardar.setForeground(Color.WHITE);
        btnActualizar.setBackground(new Color(17, 122, 101)); btnActualizar.setForeground(Color.WHITE);
        btnEliminar.setBackground(new Color(172, 44, 57)); btnEliminar.setForeground(Color.WHITE);

        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(form, BorderLayout.CENTER);
        top.add(botones, BorderLayout.SOUTH);

        tblCrud.setRowHeight(26);
        tblCrud.getSelectionModel().addListSelectionListener(e -> {
            int row = tblCrud.getSelectedRow();
            if (row >= 0) {
                idSeleccionado = Long.valueOf(modCrud.getValueAt(row, 0).toString());
                txtCodigo.setText(modCrud.getValueAt(row, 1).toString());
                spBoletos.setValue(Integer.parseInt(modCrud.getValueAt(row, 4).toString()));
                cbEstado.setSelectedItem(modCrud.getValueAt(row, 6).toString());
                cbEquipaje.setSelectedItem(modCrud.getValueAt(row, 7).toString());
            }
        });

        btnGuardar.addActionListener(e -> {
            try {
                if (txtCodigo.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese un código de reserva (ej. DSP-2001).");
                    return;
                }
                Cliente c = (Cliente) cbCliente.getSelectedItem();
                Vuelo v = (Vuelo) cbVuelo.getSelectedItem();
                service.crearReserva(txtCodigo.getText(), c.getId(), v.getId(),
                        (Integer) spBoletos.getValue(), cbEstado.getSelectedItem().toString(),
                        cbEquipaje.getSelectedItem().toString(), txtAsiento.getText(), chkSeguro.isSelected());
                limpiarCrud();
                refrescarCrud();
                ejecutarConsultaPaginada();
                JOptionPane.showMessageDialog(this, "Reserva persistida correctamente en la base de datos.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
            }
        });

        btnActualizar.addActionListener(e -> {
            if (idSeleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una fila de la tabla para actualizar.");
                return;
            }
            service.actualizarReserva(idSeleccionado, (Integer) spBoletos.getValue(),
                    cbEstado.getSelectedItem().toString(), cbEquipaje.getSelectedItem().toString());
            refrescarCrud();
            ejecutarConsultaPaginada();
            JOptionPane.showMessageDialog(this, "Reserva actualizada mediante EntityManager.");
        });

        btnEliminar.addActionListener(e -> {
            if (idSeleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una reserva para eliminar.");
                return;
            }
            service.eliminarReserva(idSeleccionado);
            limpiarCrud();
            refrescarCrud();
            ejecutarConsultaPaginada();
            JOptionPane.showMessageDialog(this, "Reserva eliminada.");
        });

        btnLimpiar.addActionListener(e -> limpiarCrud());

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(tblCrud), BorderLayout.CENTER);
        return root;
    }

    private JPanel construirPanelJpql() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(FONDO);
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel gridConsultas = new JPanel(new GridLayout(3, 1, 8, 8));
        gridConsultas.setOpaque(false);

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        p1.setBackground(Color.WHITE);
        p1.setBorder(BorderFactory.createTitledBorder("Consulta JPQL 1: Filtrar por Estado de Reserva"));
        JButton btnQ1 = new JButton("Ejecutar JPQL 1");
        p1.add(new JLabel("Estado:")); p1.add(cbJpqlEstado); p1.add(btnQ1);
        p1.add(new JLabel("  [SELECT r FROM Reserva r WHERE r.estado = :estadoParam]"));

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        p2.setBackground(Color.WHITE);
        p2.setBorder(BorderFactory.createTitledBorder("Consulta JPQL 2: Reservas por Monto Mínimo"));
        JButton btnQ2 = new JButton("Ejecutar JPQL 2");
        p2.add(new JLabel("Monto mínimo ($):")); p2.add(txtJpqlMonto); p2.add(btnQ2);
        p2.add(new JLabel("  [SELECT r FROM Reserva r WHERE r.montoTotal >= :montoMin]"));

        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        p3.setBackground(Color.WHITE);
        p3.setBorder(BorderFactory.createTitledBorder("Consulta JPQL 3: Navegación de Relaciones por Código IATA de Aerolínea"));
        JButton btnQ3 = new JButton("Ejecutar JPQL 3");
        p3.add(new JLabel("Código IATA (LA, AV, CM):")); p3.add(txtJpqlIata); p3.add(btnQ3);
        p3.add(new JLabel("  [SELECT r FROM Reserva r WHERE r.vuelo.aerolinea.codigoIata = :iata]"));

        gridConsultas.add(p1);
        gridConsultas.add(p2);
        gridConsultas.add(p3);

        btnQ1.addActionListener(e -> {
            String est = cbJpqlEstado.getSelectedItem().toString();
            List<Reserva> res = service.jpqlReservasPorEstado(est);
            llenarTablaJpql(res, "Resultado Consulta 1 (Estado = " + est + "): " + res.size() + " registros.");
        });

        btnQ2.addActionListener(e -> {
            try {
                BigDecimal min = new BigDecimal(txtJpqlMonto.getText().trim());
                List<Reserva> res = service.jpqlReservasMontoMayorA(min);
                llenarTablaJpql(res, "Resultado Consulta 2 (Monto >= $" + min + "): " + res.size() + " registros.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un número válido para el monto.");
            }
        });

        btnQ3.addActionListener(e -> {
            String iata = txtJpqlIata.getText().trim();
            List<Reserva> res = service.jpqlReservasPorAerolinea(iata);
            llenarTablaJpql(res, "Resultado Consulta 3 (Aerolínea IATA = " + iata.toUpperCase() + "): " + res.size() + " registros.");
        });

        tblJpql.setRowHeight(26);
        lblJpqlInfo.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(lblJpqlInfo, BorderLayout.NORTH);
        center.add(new JScrollPane(tblJpql), BorderLayout.CENTER);

        root.add(gridConsultas, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel construirPanelPaginacion() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(FONDO);
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controles.setBackground(Color.WHITE);
        controles.setBorder(BorderFactory.createTitledBorder("Parámetros de Filtrado (LIKE), Ordenamiento (ORDER BY) y Paginación (setFirstResult / setMaxResults)"));

        JButton btnBuscar = new JButton("Aplicar Filtro y Orden");
        btnBuscar.setBackground(AZUL_ACCION);
        btnBuscar.setForeground(Color.WHITE);

        controles.add(new JLabel("Filtro (Código/Cliente/Destino):"));
        controles.add(txtFiltro);
        controles.add(new JLabel("Ordenar por:"));
        controles.add(cbOrdenCampo);
        controles.add(cbOrdenDir);
        controles.add(new JLabel("Registros/Pág:"));
        controles.add(cbTamPagina);
        controles.add(btnBuscar);

        JPanel paginador = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        paginador.setOpaque(false);
        JButton btnPrev = new JButton("<< Anterior");
        JButton btnNext = new JButton("Siguiente >>");
        lblPaginaInfo.setFont(new Font("SansSerif", Font.BOLD, 13));
        paginador.add(btnPrev);
        paginador.add(lblPaginaInfo);
        paginador.add(btnNext);

        btnBuscar.addActionListener(e -> { paginaActual = 0; ejecutarConsultaPaginada(); });
        cbTamPagina.addActionListener(e -> { paginaActual = 0; ejecutarConsultaPaginada(); });
        btnPrev.addActionListener(e -> {
            if (paginaActual > 0) {
                paginaActual--;
                ejecutarConsultaPaginada();
            }
        });
        btnNext.addActionListener(e -> {
            int tam = (Integer) cbTamPagina.getSelectedItem();
            long total = service.contarConsultaAvanzada(txtFiltro.getText());
            if ((long) (paginaActual + 1) * tam < total) {
                paginaActual++;
                ejecutarConsultaPaginada();
            }
        });

        tblPag.setRowHeight(26);
        root.add(controles, BorderLayout.NORTH);
        root.add(new JScrollPane(tblPag), BorderLayout.CENTER);
        root.add(paginador, BorderLayout.SOUTH);
        return root;
    }

    private void cargarCombos() {
        cbCliente.removeAllItems();
        for (Cliente c : service.listarClientes()) cbCliente.addItem(c);
        cbVuelo.removeAllItems();
        for (Vuelo v : service.listarVuelos()) cbVuelo.addItem(v);
    }

    private void refrescarCrud() {
        modCrud.setRowCount(0);
        for (Reserva r : service.listarReservas()) {
            String eq = r.getDetalleEquipaje() != null ? r.getDetalleEquipaje().getTipoEquipaje() : "N/A";
            modCrud.addRow(new Object[]{
                    r.getId(), r.getCodigoReserva(), r.getCliente().getNombreCompleto(),
                    r.getVuelo().getNumeroVuelo() + " (" + r.getVuelo().getDestino() + ")",
                    r.getCantidadBoletos(), r.getMontoTotal(), r.getEstado(), eq
            });
        }
    }

    private void llenarTablaJpql(List<Reserva> lista, String info) {
        lblJpqlInfo.setText(info);
        modJpql.setRowCount(0);
        for (Reserva r : lista) {
            modJpql.addRow(new Object[]{
                    r.getCodigoReserva(), r.getCliente().getNombreCompleto(),
                    r.getVuelo().getAerolinea().getNombre(),
                    r.getVuelo().getOrigen() + " -> " + r.getVuelo().getDestino(),
                    r.getFechaReserva(), r.getMontoTotal(), r.getEstado()
            });
        }
    }

    private void ejecutarConsultaPaginada() {
        int tam = (Integer) cbTamPagina.getSelectedItem();
        long total = service.contarConsultaAvanzada(txtFiltro.getText());
        int totalPaginas = Math.max(1, (int) Math.ceil((double) total / tam));
        if (paginaActual >= totalPaginas) paginaActual = totalPaginas - 1;

        List<Reserva> pagina = service.jpqlConsultaAvanzada(
                txtFiltro.getText(),
                cbOrdenCampo.getSelectedItem().toString(),
                cbOrdenDir.getSelectedItem().toString(),
                paginaActual, tam);

        modPag.setRowCount(0);
        for (Reserva r : pagina) {
            modPag.addRow(new Object[]{
                    r.getId(), r.getCodigoReserva(), r.getCliente().getNombreCompleto(),
                    r.getVuelo().getDestino(), r.getFechaReserva(), r.getMontoTotal(), r.getEstado()
            });
        }
        lblPaginaInfo.setText("Página " + (paginaActual + 1) + " de " + totalPaginas + " (Total registros filtrados: " + total + ")");
    }

    private void limpiarCrud() {
        idSeleccionado = null;
        txtCodigo.setText("");
        spBoletos.setValue(1);
        cbEstado.setSelectedIndex(0);
        tblCrud.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
