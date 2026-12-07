package screens_components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

public class SidePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Dimensions
    private static final int PANEL_WIDTH = 228;
    private static final int PANEL_PREFERRED_HEIGHT = 480;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 46;
    private static final int BUTTON_LEFT_PADDING = 20;
    private static final double BUTTON_CORNER_RADIUS = 9.2;
    private static final int ICON_SIZE = 24;
    private static final int ICON_TEXT_GAP = 20;
    private static final int SECTION_TITLE_GAP = 15;
    private static final int SECTION_GAP = 34;
    private static final int BUTTON_GAP = 3;

    // Colors
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color SECTION_COLOR = new Color(0xAEB5BA);
    private static final Color SELECTED_TEXT_COLOR = new Color(0xBEF34C);
    private static final Color SELECTED_BACKGROUND = new Color(0x293315);
    private static final Color DIVIDER_COLOR = new Color(0x555B5D);    
    private static final Font BUTTON_FONT = new Font("Inter Medium", Font.PLAIN, 17);
    private static final Font SECTION_FONT = new Font("Inter", Font.BOLD, 14);

    public SidePanel() {
    	
        setOpaque(false);
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_PREFERRED_HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, DIVIDER_COLOR),
            BorderFactory.createEmptyBorder(35, 14, 0, 13)
        ));

        JToggleButton overviewButton = new SideButton("Overview");
        JToggleButton performanceButton = new SideButton("Performance");
        JToggleButton investmentsButton = new SideButton("Investments");
        JToggleButton costOfLivingButton = new SideButton("Cost of living");

        configurarIcones(overviewButton, "OverviewIcon");
        configurarIcones(performanceButton, "PerformanceIcon");
        configurarIcones(investmentsButton, "InvestmentsIcon");
        configurarIcones(costOfLivingButton, "CostOfLivingIcon");

        // Just one selection
        ButtonGroup navigation = new ButtonGroup();
        
        navigation.add(overviewButton);
        navigation.add(performanceButton);
        navigation.add(investmentsButton);
        navigation.add(costOfLivingButton);

        // MAIN
        add(criarTituloSecao("MAIN"));
        add(Box.createVerticalStrut(SECTION_TITLE_GAP));
        add(overviewButton);
        add(Box.createVerticalStrut(SECTION_GAP));

        // ANALYSIS
        add(criarTituloSecao("ANALYSIS"));
        add(Box.createVerticalStrut(SECTION_TITLE_GAP));
        add(performanceButton);
        add(Box.createVerticalStrut(BUTTON_GAP));
        add(investmentsButton);
        add(Box.createVerticalStrut(BUTTON_GAP));
        add(costOfLivingButton);
        
        overviewButton.setSelected(true);
    }
    private JLabel criarTituloSecao(String texto) {
        JLabel titulo = new JLabel(texto);
        
        titulo.setFont(SECTION_FONT);
        titulo.setForeground(SECTION_COLOR);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        return titulo;
    }

    // Switch to selected
    private void configurarIcones(JToggleButton botao, String nome) {
        botao.setIcon(carregarIcone("/icons/" + nome + ".png"));
        botao.setSelectedIcon(carregarIcone("/icons/" + nome + "_Selected.png"));
    }
    private ImageIcon carregarIcone(String caminho) {
        URL arquivo = getClass().getResource(caminho);

        if (arquivo == null) {
            throw new IllegalStateException("Ícone não encontrado: " + caminho);
        }
        BufferedImage original;
        try {
            original = ImageIO.read(arquivo);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível abrir o ícone: " + caminho, e);
        }
        if (original == null) {
            throw new IllegalStateException("Formato de ícone inválido: " + caminho);
        }
        double escala = Math.min(
            (double) ICON_SIZE / original.getWidth(),
            (double) ICON_SIZE / original.getHeight()
        );

        int largura = Math.max(1, (int) Math.round(original.getWidth() * escala));
        int altura = Math.max(1, (int) Math.round(original.getHeight() * escala));
        int x = (ICON_SIZE - largura) / 2;
        int y = (ICON_SIZE - altura) / 2;

        BufferedImage imagem = new BufferedImage(
            ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = imagem.createGraphics();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );
        g2.drawImage(original, x, y, largura, altura, null);
        g2.dispose();

        return new ImageIcon(imagem);
    }

    // Characteristics for the buttons
    private static class SideButton extends JToggleButton {

        private static final long serialVersionUID = 1L;
        private SideButton(String texto) {
            super(texto);

            setFont(BUTTON_FONT);
            setForeground(TEXT_COLOR);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setHorizontalTextPosition(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, BUTTON_LEFT_PADDING, 0, 0));
            setIconTextGap(ICON_TEXT_GAP);

            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setFocusPainted(false);

            Dimension tamanho = new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT);
            
            setPreferredSize(tamanho);
            setMinimumSize(tamanho);
            setMaximumSize(tamanho);

            addItemListener(event ->
                setForeground(isSelected() ? SELECTED_TEXT_COLOR : TEXT_COLOR)
            );
        }
        @Override
        protected void paintComponent(Graphics g) {
            if (isSelected()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );              
                g2.setColor(SELECTED_BACKGROUND);
                double arco = BUTTON_CORNER_RADIUS * 2;
                g2.fill(new RoundRectangle2D.Double(
                    0, 0, getWidth(), getHeight(), arco, arco
                ));
                g2.dispose();
            }
            // Overlay the background
            super.paintComponent(g);
        }
    }
}
