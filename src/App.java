import logica.Jogo;

import javax.swing.*;
import java.io.IOException;

public class App {
    public static void main(String[] args) throws IOException {
        // O painel do jogo precisa existir antes da janela, porque ele informa o tamanho certo do mapa.
        Jogo jogo = new Jogo();

        // JFrame e a janela principal. O painel entra como conteudo para nao sobrar borda interna desnecessaria.
        JFrame pagina = new JFrame("Pacman");
        pagina.setContentPane(jogo);
        pagina.pack();

        pagina.setResizable(false);
        pagina.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pagina.setLocationRelativeTo(null);
        pagina.setVisible(true);

        // O foco vai para o jogo depois que a janela aparece; antes disso o teclado pode ser ignorado pelo Swing.
        SwingUtilities.invokeLater(jogo::requestFocusInWindow);
    }
}
