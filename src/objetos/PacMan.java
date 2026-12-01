package objetos;

import java.awt.*;

public class PacMan extends Movel {
    public PacMan(int x, int y, int altura, int largura, Image imagem, int tamanhoDeslocamento) {
        super(x, y, altura, largura, imagem, tamanhoDeslocamento);
    }

    public void atualizarImagem(char direcao, Image cima, Image baixo, Image esquerda, Image direita) {
        if (direcao == 'U'){
            imagem = cima;
        }
        if (direcao == 'D'){
            imagem = baixo;
        }
        if (direcao == 'L'){
            imagem = esquerda;
        }
        if (direcao == 'R'){
            imagem = direita;
        }
    }
}
