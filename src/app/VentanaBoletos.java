package app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;

public class VentanaBoletos extends JFrame {

    JComboBox<String> comboRuta;
    JTextField txtCedula;
    JTextField txtNombre;
    JTextField txtBoletos;
    JTextArea areaVentas;

    JLabel lblVendidos1;
    JLabel lblVendidos2;
    JLabel lblVendidos3;
    JLabel lblRestantes1;
    JLabel lblRestantes2;
    JLabel lblRestantes3;
    JLabel lblTotal;

    Ruta ruta1 = new Ruta("QUITO - GUAYAQUIL", 10.50);
    Ruta ruta2 = new Ruta("QUITO - CUENCA", 12.75);
    Ruta ruta3 = new Ruta("QUITO - LOJA", 15.00);

    HashMap<String, Integer> boletosPorCedula = new HashMap<>();

    double totalRecaudado = 0;

    public VentanaBoletos() {
        setTitle("Venta de Boletos");
        setSize(760, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new GridLayout(5, 2, 10, 10));

        panelSuperior.add(new JLabel("Ruta:"));
        comboRuta = new JComboBox<>();
        comboRuta.addItem(ruta1.nombre);
        comboRuta.addItem(ruta2.nombre);
        comboRuta.addItem(ruta3.nombre);
        panelSuperior.add(comboRuta);

        panelSuperior.add(new JLabel("Cédula:"));
        txtCedula = new JTextField();
        panelSuperior.add(txtCedula);

        panelSuperior.add(new JLabel("Nombre del pasajero:"));
        txtNombre = new JTextField();
        panelSuperior.add(txtNombre);

        panelSuperior.add(new JLabel("Número de boletos:"));
        txtBoletos = new JTextField();
        panelSuperior.add(txtBoletos);

        JButton btnComprar = new JButton("Comprar");
        panelSuperior.add(btnComprar);

        JButton btnLimpiar = new JButton("Limpiar");
        panelSuperior.add(btnLimpiar);

        add(panelSuperior, BorderLayout.NORTH);

        areaVentas = new JTextArea();
        areaVentas.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaVentas);
        add(scroll, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new GridLayout(7, 1));

        lblVendidos1 = new JLabel();
        lblVendidos2 = new JLabel();
        lblVendidos3 = new JLabel();
        lblRestantes1 = new JLabel();
        lblRestantes2 = new JLabel();
        lblRestantes3 = new JLabel();
        lblTotal = new JLabel();

        panelInferior.add(lblVendidos1);
        panelInferior.add(lblVendidos2);
        panelInferior.add(lblVendidos3);
        panelInferior.add(lblRestantes1);
        panelInferior.add(lblRestantes2);
        panelInferior.add(lblRestantes3);
        panelInferior.add(lblTotal);

        add(panelInferior, BorderLayout.SOUTH);

        actualizarLabels();

        btnComprar.addActionListener(this::comprarBoletos);

        btnLimpiar.addActionListener(e -> {
            txtCedula.setText("");
            txtNombre.setText("");
            txtBoletos.setText("");
        });

        setVisible(true);
    }

    public void comprarBoletos(ActionEvent e) {
        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String textoBoletos = txtBoletos.getText().trim();

        if (cedula.isEmpty() || nombre.isEmpty() || textoBoletos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios");
            return;
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(textoBoletos);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido de boletos");
            return;
        }

        if (cantidad <= 0 || cantidad > 5) {
            JOptionPane.showMessageDialog(this, "Solo se permiten entre 1 y 5 boletos por transacción");
            return;
        }

        int comprados = boletosPorCedula.getOrDefault(cedula, 0);

        if (comprados + cantidad > 5) {
            JOptionPane.showMessageDialog(this, "Esta cédula no puede comprar más de 5 boletos");
            return;
        }

        Ruta rutaSeleccionada = obtenerRutaSeleccionada();

        if (rutaSeleccionada.vendidos + cantidad > 20) {
            JOptionPane.showMessageDialog(this, "No hay suficientes asientos disponibles en esta ruta");
            return;
        }

        double totalCompra = cantidad * rutaSeleccionada.precio;

        rutaSeleccionada.vendidos += cantidad;
        boletosPorCedula.put(cedula, comprados + cantidad);
        totalRecaudado += totalCompra;

        areaVentas.append(
                "Ruta: " + rutaSeleccionada.nombre +
                        " | Cantidad de boletos: " + cantidad +
                        " | Nombre del pasajero: " + nombre +
                        " | Precio total: $" + String.format("%.2f", totalCompra) + "\n"
        );

        actualizarLabels();

        txtCedula.setText("");
        txtNombre.setText("");
        txtBoletos.setText("");
    }

    public Ruta obtenerRutaSeleccionada() {
        String ruta = comboRuta.getSelectedItem().toString();

        if (ruta.equals(ruta1.nombre)) {
            return ruta1;
        } else if (ruta.equals(ruta2.nombre)) {
            return ruta2;
        } else {
            return ruta3;
        }
    }

    public void actualizarLabels() {
        lblVendidos1.setText("Total de boletos vendidos QUITO - GUAYAQUIL: " + ruta1.vendidos);
        lblVendidos2.setText("Total de boletos vendidos QUITO - CUENCA: " + ruta2.vendidos);
        lblVendidos3.setText("Total de boletos vendidos QUITO - LOJA: " + ruta3.vendidos);

        lblRestantes1.setText("Total de boletos disponibles QUITO - GUAYAQUIL: " + ruta1.getRestantes());
        lblRestantes2.setText("Total de boletos disponibles QUITO - CUENCA: " + ruta2.getRestantes());
        lblRestantes3.setText("Total de boletos disponibles QUITO - LOJA: " + ruta3.getRestantes());

        lblTotal.setText("Monto total recaudado por todas las ventas: $" + String.format("%.2f", totalRecaudado));
    }
}