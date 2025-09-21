package com.cine.gui;

import com.cine.util.DatabaseConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Ventana principal de la aplicación de gestión de cartelera de cine
 */
public class MainFrame extends JFrame {

    private JToolBar toolBar;
    private JMenuBar menuBar;
    private JLabel statusLabel;
    private JPanel contentPanel;

    // Referencias a las ventanas de formularios
    private AgregarPeliculaFrame agregarFrame;
    private ListarPeliculasFrame listarFrame;

    public MainFrame() {
        initializeComponents();
        setupLayout();
        setupMenus();
        setupToolbar();
        setupStatusBar();
        setupEventHandlers();
        testDatabaseConnection();
    }

    private void initializeComponents() {
        setTitle("Sistema de Gestión de Cartelera de Cine - v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Crear panel principal con diseño BorderLayout
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de bienvenida
        JPanel welcomePanel = createWelcomePanel();
        contentPanel.add(welcomePanel, BorderLayout.CENTER);

        add(contentPanel);
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        // Título principal
        JLabel titleLabel = new JLabel("Sistema de Gestión de Cartelera de Cine");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        // Subtítulo
        JLabel subtitleLabel = new JLabel("Gestiona tu cartelera de películas de forma fácil y eficiente");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        gbc.gridy = 1;
        panel.add(subtitleLabel, gbc);

        // Icono o imagen (simulado con texto grande)
        JLabel iconLabel = new JLabel("🎬");
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 80));
        gbc.gridy = 2;
        gbc.insets = new Insets(40, 20, 40, 20);
        panel.add(iconLabel, gbc);

        // Instrucciones
        JLabel instructionLabel = new JLabel("<html><center>" +
                "Utiliza la barra de herramientas o el menú superior para:<br><br>" +
                "• Agregar nuevas películas<br>" +
                "• Ver películas existentes" +
                "</center></html>");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        instructionLabel.setForeground(new Color(52, 73, 94));
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 20, 20, 20);
        panel.add(instructionLabel, gbc);

        return panel;
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
    }

    private void setupMenus() {
        menuBar = new JMenuBar();

        // Menú Archivo
        JMenu archivoMenu = new JMenu("Archivo");
        archivoMenu.setMnemonic('A');

        JMenuItem conectarItem = new JMenuItem("Probar Conexión");
        conectarItem.setMnemonic('C');
        conectarItem.addActionListener(e -> testDatabaseConnection());

        JMenuItem salirItem = new JMenuItem("Salir");
        salirItem.setMnemonic('S');
        salirItem.addActionListener(e -> System.exit(0));

        archivoMenu.add(conectarItem);
        archivoMenu.addSeparator();
        archivoMenu.add(salirItem);

        // Menú Películas
        JMenu peliculasMenu = new JMenu("Películas");
        peliculasMenu.setMnemonic('P');

        JMenuItem agregarItem = new JMenuItem("Agregar Película");
        agregarItem.setMnemonic('A');
        agregarItem.addActionListener(e -> mostrarAgregarPelicula());

        JMenuItem listarItem = new JMenuItem("Ver Todas las Películas");
        listarItem.setMnemonic('V');
        listarItem.addActionListener(e -> mostrarListarPeliculas());

        peliculasMenu.add(agregarItem);
        peliculasMenu.add(listarItem);

        menuBar.add(archivoMenu);
        menuBar.add(peliculasMenu);

        setJMenuBar(menuBar);
    }

    private void setupToolbar() {
        toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBorder(BorderFactory.createEtchedBorder());

        // Botón Agregar
        JButton btnAgregar = new JButton("Agregar Película");
        btnAgregar.setIcon(createColoredIcon(Color.GREEN, 16));
        btnAgregar.setToolTipText("Agregar una nueva película");
        btnAgregar.addActionListener(e -> mostrarAgregarPelicula());

        // Botón Listar
        JButton btnListar = new JButton("Ver Películas");
        btnListar.setIcon(createColoredIcon(Color.BLUE, 16));
        btnListar.setToolTipText("Ver todas las películas");
        btnListar.addActionListener(e -> mostrarListarPeliculas());

        // Separador
        toolBar.add(btnAgregar);
        toolBar.addSeparator();
        toolBar.add(btnListar);
        toolBar.addSeparator();

        // Botón de conexión
        JButton btnConexion = new JButton("Probar DB");
        btnConexion.setIcon(createColoredIcon(Color.GRAY, 16));
        btnConexion.setToolTipText("Probar conexión a la base de datos");
        btnConexion.addActionListener(e -> testDatabaseConnection());
        toolBar.add(btnConexion);

        add(toolBar, BorderLayout.NORTH);
    }

    private void setupStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());

        statusLabel = new JLabel("Listo - Sistema inicializado");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel versionLabel = new JLabel("v1.0 ");
        versionLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(versionLabel, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "¿Está seguro de que desea salir del sistema?",
                        "Confirmar Salida",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (option == JOptionPane.YES_OPTION) {
                    System.exit(0);
                } else {
                    setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                }
            }
        });
    }

    private void testDatabaseConnection() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Probando conexión a la base de datos...");

            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return DatabaseConnection.testConnection();
                }

                @Override
                protected void done() {
                    try {
                        boolean connected = get();
                        if (connected) {
                            statusLabel.setText("Conexión exitosa - Base de datos disponible");
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    "Conexión establecida correctamente con la base de datos.",
                                    "Conexión Exitosa",
                                    JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            statusLabel.setText("Error de conexión - Verifique la configuración");
                        }
                    } catch (Exception e) {
                        statusLabel.setText("Error de conexión - " + e.getMessage());
                    }
                }
            }.execute();
        });
    }

    private void mostrarAgregarPelicula() {
        if (agregarFrame == null) {
            agregarFrame = new AgregarPeliculaFrame(this);
        }
        agregarFrame.setVisible(true);
        agregarFrame.toFront();
        statusLabel.setText("Formulario de agregar película abierto");
    }

    private void mostrarListarPeliculas() {
        if (listarFrame == null) {
            listarFrame = new ListarPeliculasFrame(this);
        }
        listarFrame.actualizarLista();
        listarFrame.setVisible(true);
        listarFrame.toFront();
        statusLabel.setText("Lista de películas abierta");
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

    /**
     * Actualiza el texto de la barra de estado
     */
    public void actualizarEstado(String mensaje) {
        statusLabel.setText(mensaje);
    }

    /**
     * Método principal para ejecutar la aplicación
     */
    public static void main(String[] args) {
        // Establecer el Look and Feel
        try {
            FlatLightLaf.setup();
        } catch (Exception e) {
            // Si falla FlatLaf, usar el LAF por defecto
            System.err.println("Error setting FlatLaf: " + e.getMessage());
        }

        // Ejecutar en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                new MainFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Error al inicializar la aplicación: " + e.getMessage(),
                        "Error de Inicialización",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}