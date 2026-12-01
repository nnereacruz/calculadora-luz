package com.mycompany.calculadoraluz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/**
 * Calculadora del recibo mensual de la luz con los periodos del PVPC.
 *
 * <p>El programa recorre todos los días del mes elegido. Los sábados, domingos
 * y festivos nacionales de fecha fija son valle las 24 horas. Los días
 * laborables se reparten a partes iguales: 8 horas de punta, 8 de llano y
 * 8 de valle.</p>
 *
 * @author Alumno Mañana
 */
public class CalculadoraLuz extends JFrame {

    private static final double IMPUESTO_ELECTRICO = 0.0511269632;
    private static final double IVA = 0.21;
    private static final Locale ESPANOL = Locale.of("es", "ES");

    private static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    /** Festivos nacionales de fecha fija que son valle todo el día. */
    private static final Set<MonthDay> FESTIVOS_VALLE = Set.of(
            MonthDay.of(1, 1),
            MonthDay.of(1, 6),
            MonthDay.of(5, 1),
            MonthDay.of(8, 15),
            MonthDay.of(10, 12),
            MonthDay.of(11, 1),
            MonthDay.of(12, 6),
            MonthDay.of(12, 8),
            MonthDay.of(12, 25)
    );

    private final JComboBox<String> comboMes = new JComboBox<>(MESES);
    private final JSpinner spinnerAnio = new JSpinner(
            new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));

    private final JTextField campoConsumoLaborable = new JTextField();
    private final JTextField campoConsumoFestivo = new JTextField();
    private final JTextField campoPrecioPunta = new JTextField();
    private final JTextField campoPrecioLlano = new JTextField();
    private final JTextField campoPrecioValle = new JTextField();
    private final JTextArea resultado = new JTextArea(14, 34);

    public CalculadoraLuz() {
        super("Calculadora PVPC - Luz España");
        comboMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        JLabel ayuda1 = new JLabel("Laborables: 8 h punta + 8 h llano + 8 h valle (consumo uniforme).");
        JLabel ayuda2 = new JLabel("Sábados, domingos y festivos nacionales fijos: valle 24 h.");
        ayuda1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel ayuda = new JPanel(new GridLayout(2, 1, 0, 4));
        ayuda.add(ayuda1);
        ayuda.add(ayuda2);

        JPanel datos = new JPanel(new GridLayout(0, 2, 8, 8));
        datos.add(new JLabel("Mes:"));
        datos.add(comboMes);
        datos.add(new JLabel("Año:"));
        datos.add(spinnerAnio);
        datos.add(new JLabel("Consumo diario laborable (kWh):"));
        datos.add(campoConsumoLaborable);
        datos.add(new JLabel("Consumo diario finde/festivo (kWh):"));
        datos.add(campoConsumoFestivo);
        datos.add(new JLabel("Precio punta (€/kWh):"));
        datos.add(campoPrecioPunta);
        datos.add(new JLabel("Precio llano (€/kWh):"));
        datos.add(campoPrecioLlano);
        datos.add(new JLabel("Precio valle (€/kWh):"));
        datos.add(campoPrecioValle);

        JButton botonCalcular = new JButton("Calcular mes");
        botonCalcular.addActionListener(e -> calcular());
        JButton botonLimpiar = new JButton("Limpiar");
        botonLimpiar.addActionListener(e -> limpiar());

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.add(botonCalcular);
        botones.add(botonLimpiar);

        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.add(ayuda, BorderLayout.NORTH);
        superior.add(datos, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        resultado.setEditable(false);
        resultado.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(new JScrollPane(resultado), BorderLayout.CENTER);

        setContentPane(contenido);
        getRootPane().setDefaultButton(botonCalcular);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void calcular() {
        try {
            int anio = (Integer) spinnerAnio.getValue();
            YearMonth mes = YearMonth.of(anio, comboMes.getSelectedIndex() + 1);

            double consumoLaborable = leer(campoConsumoLaborable);
            double consumoFestivo = leer(campoConsumoFestivo);
            double precioPunta = leer(campoPrecioPunta);
            double precioLlano = leer(campoPrecioLlano);
            double precioValle = leer(campoPrecioValle);

            if (consumoLaborable < 0 || consumoFestivo < 0
                    || precioPunta < 0 || precioLlano < 0 || precioValle < 0) {
                mostrarError("Los consumos y los precios no pueden ser negativos.");
                return;
            }

            double kwhPunta = 0;
            double kwhLlano = 0;
            double kwhValle = 0;
            int diasLaborables = 0;
            int diasValle = 0;

            for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
                LocalDate fecha = mes.atDay(dia);
                if (esDiaValle(fecha)) {
                    kwhValle += consumoFestivo;
                    diasValle++;
                } else {
                    kwhPunta += consumoLaborable / 3;
                    kwhLlano += consumoLaborable / 3;
                    kwhValle += consumoLaborable / 3;
                    diasLaborables++;
                }
            }

            double consumoTotal = kwhPunta + kwhLlano + kwhValle;
            if (consumoTotal <= 0) {
                mostrarError("El consumo total del mes debe ser mayor que 0.");
                return;
            }

            double costePunta = redondear(kwhPunta * precioPunta);
            double costeLlano = redondear(kwhLlano * precioLlano);
            double costeValle = redondear(kwhValle * precioValle);
            double costeEnergia = costePunta + costeLlano + costeValle;
            double impuesto = redondear(costeEnergia * IMPUESTO_ELECTRICO);
            double subtotal = costeEnergia + impuesto;
            double iva = redondear(subtotal * IVA);
            double total = subtotal + iva;

            resultado.setText(String.format(ESPANOL,
                    "Mes: %s de %d%n"
                    + "Días laborables: %d%n"
                    + "Días valle completos: %d%n%n"
                    + "Consumo punta:      %.2f kWh%n"
                    + "Consumo llano:      %.2f kWh%n"
                    + "Consumo valle:      %.2f kWh%n"
                    + "Coste punta:        %.2f €%n"
                    + "Coste llano:        %.2f €%n"
                    + "Coste valle:        %.2f €%n"
                    + "Coste de energía:   %.2f €%n"
                    + "Impuesto eléctrico: %.2f €%n"
                    + "Subtotal:           %.2f €%n"
                    + "IVA (21 %%):         %.2f €%n"
                    + "TOTAL DEL MES:      %.2f €%n"
                    + "Precio medio final: %.4f €/kWh",
                    MESES[mes.getMonthValue() - 1], anio, diasLaborables, diasValle,
                    kwhPunta, kwhLlano, kwhValle,
                    costePunta, costeLlano, costeValle, costeEnergia, impuesto,
                    subtotal, iva, total, total / consumoTotal));
        } catch (NumberFormatException ex) {
            mostrarError("Introduce números válidos en todos los campos (ej.: 10 y 0,18).");
        }
    }

    private static boolean esDiaValle(LocalDate fecha) {
        DayOfWeek diaSemana = fecha.getDayOfWeek();
        return diaSemana == DayOfWeek.SATURDAY
                || diaSemana == DayOfWeek.SUNDAY
                || FESTIVOS_VALLE.contains(MonthDay.from(fecha));
    }

    private void limpiar() {
        campoConsumoLaborable.setText("");
        campoConsumoFestivo.setText("");
        campoPrecioPunta.setText("");
        campoPrecioLlano.setText("");
        campoPrecioValle.setText("");
        resultado.setText("");
        campoConsumoLaborable.requestFocus();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Datos no válidos",
                JOptionPane.WARNING_MESSAGE);
    }

    private static double leer(JTextField campo) {
        return Double.parseDouble(campo.getText().trim().replace(',', '.'));
    }

    private static double redondear(double cantidad) {
        return Math.round(cantidad * 100) / 100.0;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculadoraLuz().setVisible(true));
    }
}
