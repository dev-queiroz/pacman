package objetos;

import java.awt.*;
import java.util.Collection;

public class Movel extends Elemento {
    // Inicio e usado para devolver Pacman e fantasmas ao lugar certo depois de uma colisao.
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

    //Função de atualizar direção, chama mover e atualzar direcao ,caso tenha uma colisão naquela direção volta pra que tava antes e atualiza a velocidade;
    public boolean atualizarDirecao(char novaDirecao, Collection<Bloco> blocos) {
        // So muda se a proxima posicao for livre. Isso evita virar dentro de uma parede.
        if (!podeMover(novaDirecao, blocos)) return false;
        definirDirecao(novaDirecao);
        return true;
    }

    //autoexplicativo né
    public void mover(){
        // Velocidade ja guarda o sinal da direcao, por isso o passo serve para os quatro lados.
        x += velocidadeX;
        y += velocidadeY;
    }

    // usa quando colidir com uma parede pra diminuir o x e o y
    public void moverParaTras(){
        // Mantido para casos em que o personagem ja se moveu antes da checagem de colisao.
        x -= velocidadeX;
        y -= velocidadeY;
    }

    // atualiz a velocidade de acordo com a direção
    public void atualizarVelocidade(){
        // Direcao e convertida em velocidade uma vez, evitando switches repetidos no loop principal.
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

    //voltar pro x e y de começo
    public void resetarPosicao(){
        // Tambem para o personagem para ele nao voltar andando sozinho apos o reset.
        x = inicioX;
        y = inicioY;
    }

    // autoexplicativo né part II
    public void parar(){
        velocidadeX = 0;
        velocidadeY = 0;
    }

    public void definirDirecao(char novaDirecao) {
        // Metodo unico para nao deixar direcao e velocidade fora de sincronia.
        direcao = novaDirecao;
        atualizarVelocidade();
    }

    public boolean podeMover(char novaDirecao, Collection<Bloco> blocos) {
        // A colisao e testada na proxima posicao, antes de alterar x e y de verdade.
        int[] deslocamento = deslocamentoPara(novaDirecao);
        if (deslocamento == null) return false;

        Rectangle proximaPosicao = new Rectangle(
                x + deslocamento[0], y + deslocamento[1], largura, altura
        );
        for (Bloco bloco : blocos) {
            if (proximaPosicao.intersects(bloco.getLimites())) return false;
        }
        return true;
    }

    private int[] deslocamentoPara(char novaDirecao) {
        // O vetor usa o tamanho de deslocamento definido para aquele personagem.
        return switch (novaDirecao) {
            case 'U' -> new int[]{0, -tamanhoDeslocamento};
            case 'D' -> new int[]{0, tamanhoDeslocamento};
            case 'L' -> new int[]{-tamanhoDeslocamento, 0};
            case 'R' -> new int[]{tamanhoDeslocamento, 0};
            default -> null;
        };
    }

    public boolean estaAlinhado(int tamanhoCelula) {
        // Fantasmas tomam decisoes apenas alinhados para respeitar a grade do mapa.
        return x % tamanhoCelula == 0 && y % tamanhoCelula == 0;
    }

    public void setPosicao(int novoX, int novoY) {
        // Usado pelo teleporte, que precisa trocar a coordenada sem mudar a direcao atual.
        x = novoX;
        y = novoY;
    }

    public char getDirecao() {
        return direcao;
    }
}
