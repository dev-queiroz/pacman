package graficos;

import javax.swing.*;
import java.awt.*;

public class Imagens {
    private Image carregar(String arquivo) {
        // Carregar por classpath faz as imagens funcionarem tanto na IDE quanto no .jar executavel.
        java.net.URL recurso = getClass().getResource("/resources/imagens/" + arquivo);
        // Falhar cedo deixa claro qual arquivo falta, em vez de aparecer erro nulo no meio da partida.
        if (recurso == null) throw new IllegalStateException("Imagem não encontrada: " + arquivo);
        return new ImageIcon(recurso).getImage();
    }

    // Uma imagem por tipo e suficiente, pois o desenho ajusta posicao e tamanho para cada objeto.
    public Image bloco = carregar("wall.png");
    public Image fantasmaazul = carregar("blueGhost.png");
    public Image fantasmalaranja = carregar("orangeGhost.png");
    public Image fantasmarosa = carregar("pinkGhost.png");
    public Image fantasmavermelho = carregar("redGhost.png");
    public Image comida = carregar("food.png");

    public Image pacmanUp = carregar("pacmanUp.png");
    public Image pacmanDown = carregar("pacmanDown.png");
    public Image pacmanLeft = carregar("pacmanLeft.png");
    public Image pacmanRight = carregar("pacmanRight.png");
}
