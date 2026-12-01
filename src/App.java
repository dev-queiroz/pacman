import logica.Jogo;

import javax.swing.*;
import java.io.IOException;

public class App {
    public static void main(String[] args) throws IOException {
        Jogo jogo = new Jogo();

        JFrame pagina = new JFrame("Pacman");
        pagina.setContentPane(jogo);
        pagina.pack();

        pagina.setResizable(false);
        pagina.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pagina.setLocationRelativeTo(null);
        pagina.setVisible(true);

        // Definir o foco do teclado em jogo.
        SwingUtilities.invokeLater(jogo::requestFocusInWindow);
    }
}
