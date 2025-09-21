package com.cine.gui;

import com.cine.dao.CarteleraDAO;
import com.cine.model.Cartelera;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/**
 * Formulario para listar y gestionar películas
 */
public class ListarPeliculasFrame extends JFrame {

    private MainFrame parent;
    private CarteleraDAO carteleraDAO;
    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;

    private JButton btnActualizar;

    public ListarPeliculasFrame(MainFrame parent) {
        this.parent = parent;
        this.carteleraDAO = new CarteleraDAO();

        initializeComponents();
        setupLayout();
        setupTable();
        setupEventHandlers();
        actualizarLista();
    }

    private void initializeComponents() {
        setTitle("Lista de Películas");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(parent);


        String[] columnNames = { "ID", "Título", "Director", "Año", "Duración", "Género", "Duración Formateada" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(44, 62, 80));
        JLabel titleLabel = new JLabel("Gestión de Películas");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        topPanel.add(titlePanel, BorderLayout.NORTH);

        add(topPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Lista de Películas"));
        add(scrollPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnActualizar);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(25);

        table.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // Título
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // Director
        table.getColumnModel().getColumn(3).setPreferredWidth(60); // Año
        table.getColumnModel().getColumn(4).setPreferredWidth(80); // Duración
        table.getColumnModel().getColumn(5).setPreferredWidth(120); // Género
        table.getColumnModel().getColumn(6).setPreferredWidth(120); // Duración Formateada

        table.getColumnModel().getColumn(4).setMinWidth(0);
        table.getColumnModel().getColumn(4).setMaxWidth(0);

        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
    }

    private void setupEventHandlers() {

        btnActualizar.addActionListener(e -> actualizarLista());
    }

    public void actualizarLista() {
        SwingWorker<List<Cartelera>, Void> worker = new SwingWorker<List<Cartelera>, Void>() {
            @Override
            protected List<Cartelera> doInBackground() throws Exception {
                return carteleraDAO.obtenerTodas();
            }

            @Override
            protected void done() {
                try {
                    List<Cartelera> peliculas = get();
                    actualizarTabla(peliculas);
                    parent.actualizarEstado("Lista actualizada - " + peliculas.size() + " películas encontradas");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            ListarPeliculasFrame.this,
                            "Error al cargar las películas: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    parent.actualizarEstado("Error al cargar películas");
                }
            }
        };

        worker.execute();
    }

    private void actualizarTabla(List<Cartelera> peliculas) {
        tableModel.setRowCount(0);

        for (Cartelera pelicula : peliculas) {
            Object[] row = {
                    pelicula.getId(),
                    pelicula.getTitulo(),
                    pelicula.getDirector(),
                    pelicula.getAnio(),
                    pelicula.getDuracion(),
                    pelicula.getGenero().getNombre(),
                    pelicula.getDuracionFormateada()
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Crea un icono de color simple para los botones
     */
    private Icon createColoredIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillOval(x, y, size, size);
                g.setColor(Color.BLACK);
                g.drawOval(x, y, size, size);
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}