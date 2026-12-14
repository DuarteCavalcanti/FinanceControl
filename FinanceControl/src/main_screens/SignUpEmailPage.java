package main_screens;

import java.awt.EventQueue;

import screens_components.SignUpEmailPanel;

public class SignUpEmailPage extends AuthPage {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        // O Swing cria a janela na mesma fila que processa os cliques.
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                SignUpEmailPage window = new SignUpEmailPage();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            }
        });
    }

    public SignUpEmailPage() {
        this("");
    }

    public SignUpEmailPage(String email) {
        super("FinanceControl - Sign Up", new SignUpEmailPanel(email));
    }
}
