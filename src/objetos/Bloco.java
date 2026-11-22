package objetos;

import java.awt.*;

public class Bloco extends Elemento {
    // Bloco nao tem regra extra: ele existe so para marcar paredes na colisao e no desenho.
    public Bloco(int x, int y, int altura, int largura, Image imagem) {
        super(x, y, altura, largura, imagem);
    }
}
