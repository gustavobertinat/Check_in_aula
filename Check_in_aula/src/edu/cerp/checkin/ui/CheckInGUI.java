package edu.cerp.checkin.ui;

import edu.cerp.checkin.logic.SesionService;

import edu.cerp.checkin.logic.SesionService;
import edu.cerp.checkin.model.Inscripcion; // Necesario para Listar/Buscar
import java.util.List; // Necesario para Listar/Buscar

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class CheckInGUI {


        public static void show(SesionService service) {
            // 1. DEFINICIÓN DE CURSOS
            String[] opcionesCurso = {"Prog 1", "Prog 2", "Base de Datos", "Redes"};

            // Ventana
            JFrame ventana = new JFrame("Check-in en Aula");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setSize(600, 420);
            ventana.setLayout(new BorderLayout());
            ventana.setLocationRelativeTo(null);

            // Panel formulario (labels + inputs + fecha)
            JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

            // Etiquetas e inputs
            JLabel nombreL = new JLabel("Ingresa el nombre:");
            JLabel documentoL = new JLabel("Ingresa el documento:");
            JLabel cursoL = new JLabel("Selecciona el curso:"); // Texto cambiado
            JLabel fechaL = new JLabel("Fecha:");

            JTextField nombre = new JTextField();
            JTextField documento = new JTextField();
            // 2. REEMPLAZO: De JTextField a JComboBox
            JComboBox<String> curso = new JComboBox<>(opcionesCurso);

            // Fecha automática
            String fechaActual = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            JLabel fechaValor = new JLabel(fechaActual);

            formPanel.add(nombreL);
            formPanel.add(nombre);
            formPanel.add(documentoL);
            formPanel.add(documento);
            formPanel.add(cursoL);
            formPanel.add(curso); // Añadimos el JComboBox
            formPanel.add(fechaL);
            formPanel.add(fechaValor);

            // ... (Panel de botones ) ...

            JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            botonesPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

            JButton botonRegistrar = new JButton("Registrar");
            JButton botonBuscar = new JButton("Buscar");
            JButton botonListar = new JButton("Listar");
            JButton botonResumen = new JButton("Resumen");

            JButton botonSalir = new JButton("Salir");
            botonSalir.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(null, "Saliendo...");
                    System.exit(0);
                }
            });

            botonesPanel.add(botonRegistrar);
            botonesPanel.add(botonBuscar);
            botonesPanel.add(botonListar);
            botonesPanel.add(botonResumen);
            botonesPanel.add(botonSalir);

            // 3.  ACCIÓN DE REGISTRAR
            botonRegistrar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String nom = nombre.getText().trim();
                    String doc = documento.getText().trim();
                    // ⭐ CAMBIO AQUÍ: Obtenemos el ítem seleccionado del JComboBox
                    String cur = (String) curso.getSelectedItem();

                    // Ya no es necesario validar si cur está vacío si las opciones están predefinidas,
                    // pero sí validamos los campos de texto:
                    if (nom.isEmpty() || doc.isEmpty()) {
                        JOptionPane.showMessageDialog(ventana, "Completa todos los campos antes de registrar.");
                        return;
                    }

                    service.registrar(nom, doc, cur);
                    JOptionPane.showMessageDialog(ventana, "✔ Se registró correctamente en el curso: " + cur);
                    // limpiar campos
                    nombre.setText("");
                    documento.setText("");
                    // Se restablece la selección del JComboBox al primer elemento
                    curso.setSelectedIndex(0);
                }
            });

            // Botón Buscar (Utiliza la función de formateo)
            botonBuscar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String doc = JOptionPane.showInputDialog(ventana, "Ingrese el término a buscar (Nombre o Documento):");
                    if (doc == null || doc.trim().isEmpty()) return;

                    List<Inscripcion> resultados = service.buscar(doc.trim());
                    String resultado = formatearInscripciones(resultados);

                    JOptionPane.showMessageDialog(ventana,
                            resultados.isEmpty() ? "No se encontró el documento o nombre." : resultado
                    );
                }
            });

            // Botón Listar (Utiliza la función de formateo)
            botonListar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    List<Inscripcion> listaInscripciones = service.listar();

                    if (listaInscripciones.isEmpty()) {
                        JOptionPane.showMessageDialog(ventana, "No hay registros.");
                    } else {
                        String lista = formatearInscripciones(listaInscripciones);
                        JTextArea area = new JTextArea(lista);
                        area.setEditable(false);
                        JScrollPane scroll = new JScrollPane(area);
                        scroll.setPreferredSize(new Dimension(500, 300));
                        JOptionPane.showMessageDialog(ventana, scroll, "Lista de registros", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            });

            // Botón Resumen (Sin cambios, usa service.resumen())
            botonResumen.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String resumen = service.resumen();
                    JOptionPane.showMessageDialog(ventana, (resumen == null || resumen.isEmpty() || resumen.contains("Total: 0")) ? "No hay datos para resumir." : resumen);
                }
            });

            // Agregar panels a la ventana
            ventana.add(formPanel, BorderLayout.CENTER);
            ventana.add(botonesPanel, BorderLayout.SOUTH);

            ventana.setVisible(true);
        }

        // MÉTODO AUXILIAR: Formatea la lista de objetos Inscripcion a un String
        private static String formatearInscripciones(List<Inscripcion> ls) {
            if (ls == null || ls.isEmpty()) {
                return "No hay registros disponibles.";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("NOMBRE | DOCUMENTO | CURSO | FECHA Y HORA\n");
            sb.append("------------------------------------------\n");
            for (Inscripcion i : ls) {
                sb.append(i.getNombre()).append(" | ")
                        .append(i.getDocumento()).append(" | ")
                        .append(i.getCurso()).append(" | ")
                        .append(i.getFechaHora()).append("\n");
            }
            return sb.toString();
        }
    }