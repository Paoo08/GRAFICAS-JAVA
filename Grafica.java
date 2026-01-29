import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class Grafica extends JFrame{
    // MENU
    private JMenuBar menuBar;
    private JMenu menuGrafica, menuIngresar, menuBorrar;
    private JMenuItem itmBarra, itmPastel, itmLimpiar, itmRegistro;

    private JPanel panelPpal;
    private Image fondo;
    private int[] numeros = new int[5];
    private boolean mostrarBarras = false; //VISUALIZACION 
    private boolean mostrarPastel = false;

    public Grafica() {
        setTitle("PROYECTO PRIMER PARCIAL");
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(850, 650);
        setLocationRelativeTo(null);

        //FONDO
        ImageIcon imgFondo = new ImageIcon("img/fondo4.jpg");
        fondo = imgFondo.getImage();

        panelPpal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
                if (mostrarBarras) {
                    graficaBarras((Graphics2D) g);
                }
                if (mostrarPastel) {
                    graficaPastel((Graphics2D) g);
                }
            }
        };

        panelPpal.setBorder(new EmptyBorder(5, 5, 5, 5));
        panelPpal.setLayout(null);

        menuBar = new JMenuBar();

        menuGrafica = new JMenu("Graficas");
        itmBarra = new JMenuItem("Gráfica de barra");
        itmPastel = new JMenuItem("Gráfica de pastel");

        menuIngresar = new JMenu("Ingresar");
        itmRegistro = new JMenuItem("Registrar");

        menuBorrar = new JMenu("Borrar");
        itmLimpiar = new JMenuItem("Limpiar");

        menuBar.add(menuIngresar);
        menuBar.add(menuGrafica);
        menuBar.add(menuBorrar);
        menuGrafica.add(itmBarra);
        menuGrafica.add(itmPastel);
        menuIngresar.add(itmRegistro);

        menuBorrar.add(itmLimpiar);

        itmRegistro.addActionListener(e -> Registrar());
        itmBarra.addActionListener(e -> {
            mostrarBarras = true;
            mostrarPastel = false;
            panelPpal.repaint(); 
        });
        itmPastel.addActionListener(e -> {
            mostrarBarras = false;
            mostrarPastel = true;
            panelPpal.repaint(); 
        });
        itmLimpiar.addActionListener(e -> Limpiar());

        setJMenuBar(menuBar);
        setContentPane(panelPpal);
    }

    public void Registrar() {
        for (int i = 0; i < numeros.length; i++) {
            String input = JOptionPane.showInputDialog(this, "Ingresa el número " + (i + 1) + ":");
            try {
                numeros[i] = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Ingrese números que sean validos...");
                i--;
            }
        }
    }

    public void Limpiar() {
        mostrarBarras = false; 
        mostrarPastel = false;
        numeros = new int[5];          
        panelPpal.repaint();           
    }

    //OBTENER VALOR MÁXIMO
    private int getMaxValor() {
        int max = 0;
        for (int num : numeros) {
            if (num > max) {
                max = num;
            }
        }
        return max;
    }

    //TEXTURA DE LAS BARRAS
    private TexturePaint texturaBarras() {
        int size = 20;
        BufferedImage imgTextura = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = imgTextura.createGraphics();

        //TEXTURIZADO
        Color azul1 = new Color (46, 122, 128);
        Color azul2 = new Color (22, 147, 216);
        Color azul3 = new Color (127, 161, 217);
        g2.setColor(azul1); 
        g2.fillRect(0, 0, size, size);
        g2.setColor(azul2);
        g2.fillRect(5, 5, 10, 10);
        g2.fillRect(10, 10, 10, 10);
        g2.setColor(azul3);
        g2.fillRect(10, 5, 10, 10);
        g2.fillRect(5, 10, 10, 10);

        g2.dispose();

        return new TexturePaint(imgTextura, new Rectangle(0, 0, size, size));
    }


   public void graficaBarras(Graphics2D g) {
        if (numeros == null || numeros.length == 0) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g;

        int anchoBarra = 60;
        int espacioEntreBarras = 30;
        int margenInferior = 50;
        int alturaPanel = panelPpal.getHeight() - margenInferior;
        int maxValor = getMaxValor();
        Font font = new Font("Monospaced", Font.BOLD, 15);
        int anchoTotalBarras = numeros.length * (anchoBarra + espacioEntreBarras) - espacioEntreBarras;
        int margenIzquierdo = (panelPpal.getWidth() - anchoTotalBarras) / 2;
        int ajustePrimeraBarra = 10;  
        margenIzquierdo += ajustePrimeraBarra;
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(margenIzquierdo - ajustePrimeraBarra, alturaPanel, margenIzquierdo - ajustePrimeraBarra, 20);

        //TEXTO DE EJE Y
        g2d.setStroke(new BasicStroke(2)); 
        int incremento = 10;
        int escalaY = maxValor;
        for (int i = 0; i <= escalaY; i += incremento) {
            int y = alturaPanel - (int) ((i / (double) escalaY) * (alturaPanel - 20));
            g2d.drawLine(margenIzquierdo - ajustePrimeraBarra, y, margenIzquierdo + anchoTotalBarras, y);

            g.setFont(font);
            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(i), margenIzquierdo - 40 - ajustePrimeraBarra, y + 5);
        }

        //DIBUJO DE LAS BARRAS
        TexturePaint textura = texturaBarras();
        int x = margenIzquierdo;
        for (int i = 0; i < numeros.length; i++) {
            int valor = numeros[i];
            int alturaBarra = (int) ((valor / (double) maxValor) * (alturaPanel - 20));

            g.setPaint(textura);
            g.fillRect(x, alturaPanel - alturaBarra, anchoBarra, alturaBarra);

            g.setColor(Color.BLACK);
            g.setFont(font);
            g.drawString("Número " + (i + 1), x + (anchoBarra / 4), alturaPanel + 17);

            x += anchoBarra + espacioEntreBarras;
        }
    }

    public void graficaPastel(Graphics2D g) {
        if (numeros == null || numeros.length == 0) {
            return;
        }

        //NÚMEROS IGUALES
        Map<Integer, Integer> groupedValues = new HashMap<>();
        for (int num : numeros) {
            groupedValues.put(num, groupedValues.getOrDefault(num, 0) + num);
        }

        int total = groupedValues.values().stream().mapToInt(Integer::intValue).sum();

        double startAngle = 0;
        int centerX = panelPpal.getWidth() / 2;
        int centerY = panelPpal.getHeight() / 2 - 15;
        int radius = 200;
        float guines[] = {3};
        Graphics2D figDegradado = (Graphics2D) g;

        //COLORES
        Color[] colores = {
            new Color(216, 149, 96),
            new Color(96, 149, 216),
            new Color(149, 96, 216),
            new Color(149, 216, 96),
            new Color(78, 177, 177)
        };

        Map<Integer, Color> colorMap = new HashMap<>();
        int colorIndex = 0;

        for (Integer value : groupedValues.keySet()) {
            if (!colorMap.containsKey(value)) {
                colorMap.put(value, colores[colorIndex % colores.length]);
                colorIndex++;
            }
        }

        //DIBUJAR GRAFICA
        startAngle = 0;
        for (Map.Entry<Integer, Integer> entry : groupedValues.entrySet()) {
            int value = entry.getValue();
            double angle = 360 * (value / (double) total);

            Color color = colorMap.get(entry.getKey());
            Color color2 = color.brighter();

            //DEGRADADO DE CADA REBANADA 
            GradientPaint degradado = new GradientPaint(0, 0, color, 20, 20, color2, true);
            figDegradado.setPaint(degradado);

            //DEGRADADO
            Arc2D.Double arc = new Arc2D.Double(centerX - radius, centerY - radius, 2 * radius, 2 * radius, 
                                                startAngle, angle, Arc2D.PIE);
            figDegradado.fill(arc);
            figDegradado.setColor(Color.BLACK);
            figDegradado.setStroke(new BasicStroke(3, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_ROUND, 0, guines, 0));
            figDegradado.draw(arc);

            startAngle += angle;
        }

        //LEYENDA DE CADA NUMERO
        int xLegend = 75;
        int yLegend = panelPpal.getHeight() - 195;
        colorIndex = 0;
        for (Map.Entry<Integer, Color> entry : colorMap.entrySet()) {
            Color color = entry.getValue();
            Color color2 = color.brighter();
            GradientPaint leyendaDegradado = new GradientPaint(0, 0, color, 20, 20, color2, true);
            figDegradado.setPaint(leyendaDegradado);
            figDegradado.fillRect(xLegend, yLegend, 20, 20);
            
            g.setColor(Color.black);
            g.drawString("Número " + entry.getKey(), xLegend + 25, yLegend + 15);
            yLegend += 30;
            colorIndex++;
        }
    }

    public static void main(String[] args) {
        Grafica g = new Grafica();
        g.setVisible(true);
    }
}