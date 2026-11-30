package objetos;

import java.awt.*;

public class PacMan extends Movel {
    // Pacman usa a movimentacao generica e so acrescenta a troca da imagem pela direcao.
    public PacMan(int x, int y, int altura, int largura, Image imagem, int tamanhoDeslocamento) {
        super(x, y, altura, largura, imagem, tamanhoDeslocamento);
    }

    public void atualizarImagem(char direcao, Image cima, Image baixo, Image esquerda, Image direita) {
        // As quatro imagens evitam rotacionar o arquivo em tempo real a cada quadro.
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
