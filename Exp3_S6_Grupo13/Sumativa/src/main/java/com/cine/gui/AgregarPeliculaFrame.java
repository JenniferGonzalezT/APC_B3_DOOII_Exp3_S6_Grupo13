package com.cine.gui;

import com.cine.dao.CarteleraDAO;
import com.cine.model.Cartelera;
import com.cine.model.Genero;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Formulario para agregar nuevas películas a la cartelera
 */
public class AgregarPeliculaFrame extends JFrame {

    private MainFrame parent;
    private CarteleraDAO carteleraDAO;

    // Componentes del formulario
    private JTextField txtTitulo;
    private JTextField txtDirector;
    private JSpinner spnAnio;
    private JSpinner spnDuracion;
    private JComboBox<Genero> cmbGenero;
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnCancelar;

    public AgregarPeliculaFrame(MainFrame parent) {
        this.parent = parent;
        this.carteleraDAO = new CarteleraDAO();

        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setTitle("Agregar Nueva Película");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Campos de entrada
        txtTitulo = new JTextField(25);
        txtDirector = new JTextField(25);

        // Spinner para año (desde 1888 hasta año actual + 5)
        int currentYear = LocalDateTime.now().getYear();
        SpinnerNumberModel yearModel = new SpinnerNumberModel(currentYear, 1888, currentYear + 5, 1);
        spnAnio = new JSpinner(yearModel);

        // Spinner para duración (1-600 minutos)
        SpinnerNumberModel durationModel = new SpinnerNumberModel(120, 1, 600, 1);
        spnDuracion = new JSpinner(durationModel);

        // ComboBox para género
        cmbGenero = new JComboBox<>(Genero.values());
        cmbGenero.setSelectedIndex(-1); // No seleccionar ninguno por defecto

        // Botones
        btnGuardar = new JButton("Guardar");
        btnGuardar.setIcon(createColoredIcon(Color.GREEN, 16));

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setIcon(createColoredIcon(Color.ORANGE, 16));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setIcon(createColoredIcon(Color.RED, 16));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Panel principal con formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Información de la Película"));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Título
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Título:*"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtTitulo, gbc);

        // Director
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Director:*"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtDirector, gbc);

        // Año
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Año:*"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(spnAnio, gbc);

        // Duración
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Duración (minutos):*"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(spnDuracion, gbc);

        // Género
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Género:*"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(cmbGenero, gbc);

        // Nota sobre campos obligatorios
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel noteLabel = new JLabel("* Campos obligatorios");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        noteLabel.setForeground(Color.GRAY);
        formPanel.add(noteLabel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnLimpiar);
        buttonPanel.add(btnCancelar);

        add(buttonPanel, BorderLayout.SOUTH);

        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(44, 62, 80));
        JLabel titleLabel = new JLabel("Agregar Nueva Película");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titlePanel.add(titleLabel);

        add(titlePanel, BorderLayout.NORTH);
    }

    private void setupEventHandlers() {
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarPelicula();
            }
        });

        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });

        // Validación en tiempo real
        txtTitulo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                validarCampos();
            }
        });

        txtDirector.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                validarCampos();
            }
        });
    }

    private void guardarPelicula() {
        try {
            // Crear objeto Cartelera con los datos del formulario
            Cartelera pelicula = new Cartelera();
            pelicula.setTitulo(txtTitulo.getText().trim());
            pelicula.setDirector(txtDirector.getText().trim());
            pelicula.setAnio((Integer) spnAnio.getValue());
            pelicula.setDuracion((Integer) spnDuracion.getValue());
            pelicula.setGenero((Genero) cmbGenero.getSelectedItem());

            // Validar los datos
            String erroresValidacion = pelicula.validar();
            if (erroresValidacion != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Por favor, corrija los siguientes errores:\n\n" + erroresValidacion,
                        "Errores de Validación",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Intentar guardar en la base de datos
            btnGuardar.setEnabled(false);
            btnGuardar.setText("Guardando...");

            SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    return carteleraDAO.insertar(pelicula);
                }

                @Override
                protected void done() {
                    try {
                        Integer id = get();

                        JOptionPane.showMessageDialog(
                                AgregarPeliculaFrame.this,
                                "Película guardada exitosamente con ID: " + id,
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE);

                        limpiarFormulario();
                        parent.actualizarEstado("Película '" + pelicula.getTitulo() + "' agregada exitosamente");

                    } catch (Exception e) {
                        String mensaje = "Error al guardar la película";
                        if (e.getCause() instanceof SQLException) {
                            SQLException sqlEx = (SQLException) e.getCause();
                            if (sqlEx.getErrorCode() == 1062) { // Duplicate entry
                                mensaje = "Ya existe una película con ese título y año";
                            } else {
                                mensaje = "Error de base de datos: " + sqlEx.getMessage();
                            }
                        } else {
                            mensaje += ": " + e.getMessage();
                        }

                        JOptionPane.showMessageDialog(
                                AgregarPeliculaFrame.this,
                                mensaje,
                                "Error",
                                JOptionPane.ERROR_MESSAGE);

                        parent.actualizarEstado("Error al agregar película");
                    } finally {
                        btnGuardar.setEnabled(true);
                        btnGuardar.setText("Guardar");
                    }
                }
            };

            worker.execute();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error inesperado: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

            btnGuardar.setEnabled(true);
            btnGuardar.setText("Guardar");
        }
    }

    private void limpiarFormulario() {
        txtTitulo.setText("");
        txtDirector.setText("");
        spnAnio.setValue(LocalDateTime.now().getYear());
        spnDuracion.setValue(120);
        cmbGenero.setSelectedIndex(-1);

        // Establecer foco en el primer campo
        txtTitulo.requestFocus();

        validarCampos();
    }

    private void validarCampos() {
        boolean camposValidos = !txtTitulo.getText().trim().isEmpty() &&
                !txtDirector.getText().trim().isEmpty() &&
                cmbGenero.getSelectedItem() != null;

        btnGuardar.setEnabled(camposValidos);

        // Cambiar color de borde según validación
        txtTitulo.setBorder(txtTitulo.getText().trim().isEmpty() ? BorderFactory.createLineBorder(Color.RED, 1)
                : UIManager.getBorder("TextField.border"));

        txtDirector.setBorder(txtDirector.getText().trim().isEmpty() ? BorderFactory.createLineBorder(Color.RED, 1)
                : UIManager.getBorder("TextField.border"));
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

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            limpiarFormulario();
        }
        super.setVisible(visible);
    }
}