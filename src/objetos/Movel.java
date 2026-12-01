package objetos;

import java.awt.*;
import java.util.Collection;

public abstract class Movel extends Elemento {
    protected int inicioX;
    protected int inicioY;
    protected char direcao = 'L';
    protected int velocidadeX;
    protected int velocidadeY;
    protected int tamanhoDeslocamento;

    public Movel(int x, int y, int altura, int largura, Image imagem, int tamanhoDeslocamento) {
        super(x, y, altura, largura, imagem);
        this.inicioX = x;
        this.inicioY = y;
        this.tamanhoDeslocamento = tamanhoDeslocamento;
    }

    public boolean atualizarDirecao(char novaDirecao, Collection<Bloco> blocos) {
        // So muda se a proxima posicao for livre. Isso evita virar dentro de uma parede.
        if (!podeMover(novaDirecao, blocos)) return false;
        definirDirecao(novaDirecao);
        return true;
    }

    public void mover(){
        // Velocidade ja guarda o sinal da direcao, por isso o passo serve para os quatro lados.
        x += velocidadeX;
        y += velocidadeY;
    }

    public void atualizarVelocidade(){
        switch (direcao){
            case 'R':
                velocidadeX = tamanhoDeslocamento;
                velocidadeY = 0;
                break;
            case 'L':
                velocidadeX = -tamanhoDeslocamento;
                velocidadeY = 0;
                break;
            case 'U':
                velocidadeX = 0;
                velocidadeY = -tamanhoDeslocamento;
                break;
            case 'D':
                velocidadeX = 0;
                velocidadeY = tamanhoDeslocamento;
                break;
        }
    }


    public void resetarPosicao(){
        x = inicioX;
        y = inicioY;
    }


    public void parar(){
        velocidadeX = 0;
        velocidadeY = 0;
    }

    public void definirDirecao(char novaDirecao) {
        direcao = novaDirecao;
        atualizarVelocidade();
    }

    public boolean podeMover(char novaDirecao, Collection<Bloco> blocos) {
        int[] deslocamento = deslocamentoPara(novaDirecao);
        if (deslocamento == null){
            return false;
        }

        Rectangle proximaPosicao = new Rectangle(x + deslocamento[0], y + deslocamento[1], largura, altura);
        for (Bloco bloco : blocos) {
            if (proximaPosicao.intersects(bloco.getLimites())) {
                return false;
            }
        }
        return true;
    }

    private int[] deslocamentoPara(char novaDirecao) {
        switch (novaDirecao) {
            case 'U':
                return new int[]{0, -tamanhoDeslocamento};

            case 'D':
                return new int[]{0, tamanhoDeslocamento};

            case 'L':
                return new int[]{-tamanhoDeslocamento, 0};

            case 'R':
                return new int[]{tamanhoDeslocamento, 0};

            default:
                return null;
        }
    }

    public boolean estaAlinhado(int tamanhoCelula) {
        return x % tamanhoCelula == 0 && y % tamanhoCelula == 0;
    }

    public void setPosicao(int novoX, int novoY) {
        x = novoX;
        y = novoY;
    }

    public char getDirecao() {
        return direcao;
    }
}
