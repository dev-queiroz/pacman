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
    private static final int TAMANHO_COMIDA = 4;
    private static final int TAMANHO_COMIDA_PODER = 16;

    // Possibilidade de ter mais de um mapa
    private final List<String> mapasDisponiveis = List.of(
            "src/resources/mapas/mapa1.txt",
            "src/resources/mapas/mapa2.txt",
            "src/resources/mapas/mapa3.txt"
    );
    private final Random random = new Random();

    // mapa
    int colunas = 19;
    int linhas = 21;
    int pixelsPorElemento = 32;
    int larguraMapa = colunas * pixelsPorElemento;
    int alturaMapa = linhas * pixelsPorElemento;

    // elementos
    HashSet<Bloco> blocos = new HashSet<>();
    HashSet<Comida> comidas = new HashSet<>();
    HashSet<Fantasma> fantasmas = new HashSet<>();
    PacMan pacman;

    //imagens
    Imagens imagem = new Imagens();


    // X = parede, O = nada, P = Pacman, espaço = comida, C = comida normal maior
    //Fantasmas: b = blue, o = orange, p = pink, r = red
    private String[] tileMap;

    private String sortearMapa() {
        // Descobrir quantos mapas estão disponíveis.
        int totalMapas = mapasDisponiveis.size();

        // Sortear um índice válido.
        int sorteado = random.nextInt(totalMapas);

        // Retornar o caminho do mapa correspondente.
        return mapasDisponiveis.get(sorteado);
    }

    private void validarMapa(String[] mapa) {
        if (mapa == null) {
            throw new IllegalArgumentException("O mapa não pode ser nulo.");
        }

        // 1. Verificar se existem exatamente 21 linhas.
        if (mapa.length != linhas) {
            throw new IllegalArgumentException(
                    "O mapa deve conter exatamente " + linhas + " linhas, mas possui " + mapa.length + "."
            );
        }

        int quantidadePacman = 0;

        for (int i = 0; i < mapa.length; i++) {
            String linha = mapa[i];

            if (linha == null) {
                throw new IllegalArgumentException("A linha " + i + " do mapa é nula.");
            }

            // 2. Verificar se cada linha possui exatamente 19 caracteres.
            if (linha.length() != colunas) {
                throw new IllegalArgumentException(
                        "A linha " + i + " deve conter exatamente " + colunas + " caracteres, mas possui " + linha.length() + "."
                );
            }

            for (int j = 0; j < linha.length(); j++) {
                char c = linha.charAt(j);

                // 4. Verificar se todos os caracteres pertencem ao conjunto válido.
                boolean caractereValido = switch (c) {
                    case 'X', 'O', 'P', 'C', ' ', 'b', 'o', 'p', 'r' -> true;
                    default -> false;
                };

                if (!caractereValido) {
                    throw new IllegalArgumentException(
                            "Caractere inválido '" + c + "' na linha " + i + ", coluna " + j + "."
                    );
                }

                // 3. Contar ocorrências do Pac-Man ('P').
                if (c == 'P') {
                    quantidadePacman++;
                }
            }
        }

        // 3. Garantir que existe exatamente um Pac-Man ('P').
        if (quantidadePacman != 1) {
            throw new IllegalArgumentException(
                    "O mapa deve conter exatamente um Pac-Man ('P'), mas foram encontrados " + quantidadePacman + "."
            );
        }
    }

    // Lê o mapa que recebeu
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
        String caminho = sortearMapa();
        String[] novoMapa = lerMapa(caminho);
        validarMapa(novoMapa);
        tileMap = novoMapa;

        for(int linha = 0; linha < tileMap.length; linha++){
            for(int coluna = 0; coluna <tileMap[linha].length(); coluna++){
                int x = coluna * pixelsPorElemento;
                int y = linha * pixelsPorElemento;

                if(tileMap[linha].charAt(coluna) == 'P'){
                    pacman = new PacMan(x, y, pixelsPorElemento, pixelsPorElemento, imagem.pacmanRight, pixelsPorElemento/4);
                } else if (tileMap[linha].charAt(coluna) == 'X') {
                    blocos.add(new Bloco(x,y,pixelsPorElemento,pixelsPorElemento,imagem.bloco));
                } else if (tileMap[linha].charAt(coluna) == ' ') {
                    comidas.add(new Comida(x+14, y+14, TAMANHO_COMIDA, TAMANHO_COMIDA, imagem.comida));
                } else if (tileMap[linha].charAt(coluna) == 'C') {
                    // Usa a mesma imagem da comida comum; muda apenas o tamanho.
                    comidas.add(new Comida(x+8, y+8, TAMANHO_COMIDA_PODER, TAMANHO_COMIDA_PODER, imagem.comida, true));
                } else if (tileMap[linha].charAt(coluna) == 'b') {
                    fantasmas.add(new Fantasma(x,y,pixelsPorElemento,pixelsPorElemento,imagem.fantasmaazul, pixelsPorElemento/4));
                }else if (tileMap[linha].charAt(coluna) == 'o') {
                    fantasmas.add(new Fantasma(x,y,pixelsPorElemento,pixelsPorElemento,imagem.fantasmalaranja, pixelsPorElemento/4));
                }else if (tileMap[linha].charAt(coluna) == 'p') {
                    fantasmas.add(new Fantasma(x,y,pixelsPorElemento,pixelsPorElemento,imagem.fantasmarosa, pixelsPorElemento/4));
                }else if (tileMap[linha].charAt(coluna) == 'r') {
                    fantasmas.add(new Fantasma(x,y,pixelsPorElemento,pixelsPorElemento,imagem.fantasmavermelho, pixelsPorElemento/4));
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
