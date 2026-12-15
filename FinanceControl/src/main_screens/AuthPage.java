package main_screens;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

// As telas de acesso usam a mesma janela. Cada uma fornece seu título e formulário.
public class AuthPage extends JFrame {
    private static final long serialVersionUID = 1L;

    protected AuthPage(String title, JPanel form) {
        setTitle(title);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 650);
        setMinimumSize(new Dimension(460, 555));

        // Com um único formulário, o GridBagLayout o mantém centralizado.
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(19, 23, 25));
        background.add(form);
        setContentPane(background);
    }
}
