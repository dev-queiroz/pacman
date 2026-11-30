package logica;

import graficos.Imagens;
import objetos.Bloco;
import objetos.Comida;
import objetos.Fantasma;
import objetos.PacMan;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;


public class Mapa {
    // Tamanhos diferentes deixam a comida de poder maior sem precisar criar outra imagem.
    private static final int TAMANHO_COMIDA = 4;
    private static final int TAMANHO_COMIDA_PODER = 16;

    // Possibilidade de ter mais de um mapa. A lista fica aqui para adicionar fases sem mudar Jogo.
    private final List<String> mapasDisponiveis = List.of("src/resources/mapas/mapa1.txt", "src/resources/mapas/mapa2.txt", "src/resources/mapas/mapa3.txt");
    private final Random random = new Random();

    // Medidas fixas: os arquivos de mapa usam exatamente esta grade.
    int colunas = 19;
    int linhas = 21;
    int pixelsPorElemento = 32;
    int larguraMapa = colunas * pixelsPorElemento;
    int alturaMapa = linhas * pixelsPorElemento;

    // Cada colecao contem apenas um tipo de objeto, deixando leitura e colisao mais simples.
    HashSet<Bloco> blocos = new HashSet<>();
    HashSet<Comida> comidas = new HashSet<>();
    HashSet<Fantasma> fantasmas = new HashSet<>();
    PacMan pacman;

    // As imagens sao compartilhadas pelos objetos criados nesta fase.
    Imagens imagem = new Imagens();


    // X = parede, O = nada, P = Pacman, espaço = comida, C = comida normal maior
    //Fantasmas: b = blue, o = orange, p = pink, r = red
    private String[] tileMap;

    private String sortearMapa() {
        // Descobre quantos mapas estao disponiveis antes de sortear um indice valido.
        int totalMapas = mapasDisponiveis.size();

        // O Random recebe o tamanho da lista para nunca tentar abrir um caminho inexistente.
        int sorteado = random.nextInt(totalMapas);

        // Retorna so o caminho; a leitura e validacao ficam em metodos separados abaixo.
        return mapasDisponiveis.get(sorteado);
    }

    private void validarMapa(String[] mapa) {
        // Validar cedo da uma mensagem clara em vez de falhar depois durante o desenho.
        if (mapa == null) {
            throw new IllegalArgumentException("O mapa não pode ser nulo.");
        }

        // 1. Cada arquivo precisa ter a mesma altura da janela de jogo.
        if (mapa.length != linhas) {
            throw new IllegalArgumentException("O mapa deve conter exatamente " + linhas + " linhas, mas possui " + mapa.length + ".");
        }

        int quantidadePacman = 0;

        for (int i = 0; i < mapa.length; i++) {
            String linha = mapa[i];

            if (linha == null) {
                throw new IllegalArgumentException("A linha " + i + " do mapa é nula.");
            }

            // 2. Cada linha precisa ter a mesma largura para os calculos de x nao sairem da grade.
            if (linha.length() != colunas) {
                throw new IllegalArgumentException("A linha " + i + " deve conter exatamente " + colunas + " caracteres, mas possui " + linha.length() + ".");
            }

            for (int j = 0; j < linha.length(); j++) {
                char c = linha.charAt(j);

                // 3. So estes simbolos possuem um objeto correspondente no jogo. //burrinho
                boolean caractereValido;
                if (c == 'X' || c == 'O' || c == 'P' || c == 'C' ||
                        c == ' ' || c == 'b' || c == 'o' || c == 'p' || c == 'r') {
                    caractereValido = true;
                } else {
                    caractereValido = false;
                }

                if (!caractereValido) {
                    throw new IllegalArgumentException("Caractere inválido '" + c + "' na linha " + i + ", coluna " + j + ".");
                }

                // Conta o Pacman para garantir um ponto de inicio unico.
                if (c == 'P') {
                    quantidadePacman++;
                }
            }
        }

        // 4. Sem um unico Pacman o jogo nao saberia onde criar o jogador.
        if (quantidadePacman != 1) {
            throw new IllegalArgumentException("O mapa deve conter exatamente um Pac-Man ('P'), mas foram encontrados " + quantidadePacman + ".");
        }
    }

    // Le o arquivo em linhas para preservar espacos, que representam comidas normais.
    private String[] lerMapa(String caminho) throws IOException {
        File mapa = new File(caminho);

        List<String> linhas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(mapa))) {
            String linha;

            while ((linha = br.readLine()) != null) {
                linhas.add(linha);
            }
        }

        return linhas.toArray(new String[0]);
    }

    public void carregarMapa() throws IOException { // inicializa os elementos com base no mapa de strings aí de cima
        // Primeiro le e valida. So depois cria objetos, assim nao sobra fase pela metade em caso de erro.
        String caminho = sortearMapa();
        String[] novoMapa = lerMapa(caminho);
        validarMapa(novoMapa);
        tileMap = novoMapa;

        for (int linha = 0; linha < tileMap.length; linha++) {
            for (int coluna = 0; coluna < tileMap[linha].length(); coluna++) {
                int x = coluna * pixelsPorElemento;
                int y = linha * pixelsPorElemento;

                // Cada letra do mapa vira o objeto usado pelo jogo naquela celula.
                if (tileMap[linha].charAt(coluna) == 'P') {
                    pacman = new PacMan(x, y, pixelsPorElemento, pixelsPorElemento, imagem.pacmanRight, pixelsPorElemento / 4);
                } else if (tileMap[linha].charAt(coluna) == 'X') {
                    blocos.add(new Bloco(x, y, pixelsPorElemento, pixelsPorElemento, imagem.bloco));
                } else if (tileMap[linha].charAt(coluna) == ' ') {
                    comidas.add(new Comida(x + 14, y + 14, TAMANHO_COMIDA, TAMANHO_COMIDA, imagem.comida));
                } else if (tileMap[linha].charAt(coluna) == 'C') {
                    // Usa a mesma imagem da comida comum; muda apenas o tamanho.
                    comidas.add(new Comida(x + 8, y + 8, TAMANHO_COMIDA_PODER, TAMANHO_COMIDA_PODER, imagem.comida, true));
                } else if (tileMap[linha].charAt(coluna) == 'b') {
                    // Fantasmas usam metade da velocidade do Pacman para o jogador conseguir reagir.
                    fantasmas.add(new Fantasma(x, y, pixelsPorElemento, pixelsPorElemento, imagem.fantasmaAzul, pixelsPorElemento / 8));

                } else if (tileMap[linha].charAt(coluna) == 'o') {
                    fantasmas.add(new Fantasma(x, y, pixelsPorElemento, pixelsPorElemento, imagem.fantasmaLaranja, pixelsPorElemento / 8));

                } else if (tileMap[linha].charAt(coluna) == 'p') {
                    fantasmas.add(new Fantasma(x, y, pixelsPorElemento, pixelsPorElemento, imagem.fantasmaRosa, pixelsPorElemento / 8));

                } else if (tileMap[linha].charAt(coluna) == 'r') {
                    fantasmas.add(new Fantasma(x, y, pixelsPorElemento, pixelsPorElemento, imagem.fantasmaVermelho, pixelsPorElemento / 8));
                }
            }
        }
    }

    public HashSet<Bloco> getBlocos() {
        return blocos;
    }

    public HashSet<Comida> getComidas() {
        return comidas;
    }

    public HashSet<Fantasma> getFantasmas() {
        return fantasmas;
    }

    public PacMan getPacman() {
        return pacman;
    }

    public int getLarguraMapa() {
        return larguraMapa;
    }

    public int getAlturaMapa() {
        return alturaMapa;
    }
}
