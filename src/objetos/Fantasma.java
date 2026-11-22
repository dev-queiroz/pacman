package objetos;

import java.awt.Image;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class Fantasma extends Movel {
    private static final int TAMANHO_CELULA = 32;
    private static final char[] DIRECOES = {'U', 'D', 'L', 'R'};

    private final Random random = new Random();
    private boolean assustado;

    public Fantasma(int x, int y, int altura, int largura, Image imagem, int tamanhoDeslocamento) {
        super(x, y, altura, largura, imagem, tamanhoDeslocamento);
    }

    public void moverAutomaticamente(HashSet<Bloco> blocos, int larguraMapa, int alturaMapa) {
        // Só escolhe uma direção nova ao chegar em uma célula.
        if (x % TAMANHO_CELULA == 0 && y % TAMANHO_CELULA == 0) {
            List<Character> livres = new ArrayList<>();

            for (char opcao : DIRECOES) {
                if (podeMover(opcao, blocos, larguraMapa, alturaMapa)) {
                    livres.add(opcao);
                }
            }

            if (livres.isEmpty()) {
                parar();
                return;
            }

            // Evita voltar para trás, exceto em um caminho sem saída.
            char contraria = direcaoContraria(direcao);
            if (livres.size() > 1) {
                livres.remove(Character.valueOf(contraria));
            }

            direcao = livres.get(random.nextInt(livres.size()));
            atualizarVelocidade();
        }

        if (podeMover(direcao, blocos, larguraMapa, alturaMapa)) {
            mover();
        } else {
            parar();
        }
    }

    private boolean podeMover(char direcao, HashSet<Bloco> blocos, int larguraMapa, int alturaMapa) {
        int dx = 0;
        int dy = 0;

        switch (direcao) {
            case 'U' -> dy = -tamanhoDeslocamento;
            case 'D' -> dy = tamanhoDeslocamento;
            case 'L' -> dx = -tamanhoDeslocamento;
            case 'R' -> dx = tamanhoDeslocamento;
            default -> { return false; }
        }

        int proximoX = x + dx;
        int proximoY = y + dy;
        if (proximoX < 0 || proximoY < 0
                || proximoX + largura > larguraMapa
                || proximoY + altura > alturaMapa) {
            return false;
        }

        Rectangle proximaPosicao = new Rectangle(proximoX, proximoY, largura, altura);
        for (Bloco bloco : blocos) {
            Rectangle parede = new Rectangle(bloco.getX(), bloco.getY(), bloco.getLargura(), bloco.getAltura());
            if (proximaPosicao.intersects(parede)) {
                return false;
            }
        }
        return true;
    }

    private char direcaoContraria(char direcao) {
        return switch (direcao) {
            case 'U' -> 'D';
            case 'D' -> 'U';
            case 'L' -> 'R';
            case 'R' -> 'L';
            default -> '\0';
        };
    }

    public boolean isAssustado() {
        return assustado;
    }

    public void setAssustado(boolean assustado) {
        this.assustado = assustado;
    }
}
