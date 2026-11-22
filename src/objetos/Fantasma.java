package objetos;

import java.awt.*;

public class Fantasma extends Movel {
    // Este estado e separado da imagem porque a regra de colisao precisa saber se ele pode ser comido.
    private boolean assustado;

    public Fantasma(int x, int y, int altura, int largura, Image imagem, int tamanhoDeslocamento) {
        super(x, y, altura, largura, imagem, tamanhoDeslocamento);
    }

    public boolean isAssustado() {
        return assustado;
    }

    public void setAssustado(boolean assustado) {
        // Jogo ativa e remove este estado para todos os fantasmas quando o poder inicia ou acaba.
        this.assustado = assustado;
    }
}
