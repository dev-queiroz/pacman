package graficos;

import javax.swing.*;
import java.awt.*;

public class Imagens {
    private Image carregar(String arquivo) {
        java.net.URL recurso = getClass().getResource("/resources/imagens/" + arquivo);
        if (recurso == null) throw new IllegalStateException("Imagem não encontrada: " + arquivo);
        return new ImageIcon(recurso).getImage();
    }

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
