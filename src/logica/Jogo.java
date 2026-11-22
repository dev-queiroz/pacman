package logica;

import graficos.Imagens;
import objetos.Bloco;
import objetos.Comida;
import objetos.Fantasma;
import objetos.Movel;
import objetos.PacMan;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Jogo extends JPanel implements ActionListener, KeyListener {
    // Estes valores seguem o tamanho usado no mapa e deixam as regras do jogo em um lugar so.
    private static final int TAMANHO_CELULA = 32;
    private static final int VIDAS_INICIAIS = 3;
    private static final int DURACAO_PODER = 160;
    private static final int PONTOS_COMIDA = 10;
    private static final int PONTOS_PODER = 50;
    private static final int PONTOS_FANTASMA = 200;
    private static final int BONUS_FASE = 500;

    // Recursos e tempo do jogo ficam no painel, pois ele controla tanto atualizacao quanto desenho.
    private final Imagens imagens = new Imagens();
    private final Random aleatorio = new Random();
    private final Timer gameLoop = new Timer(50, this);

    // Colecoes atuais da fase. Sao separadas para cada tipo facilitar colisao e desenho.
    private Mapa mapa;
    private HashSet<Bloco> blocos;
    private HashSet<Comida> comidas;
    private HashSet<Fantasma> fantasmas;
    private PacMan pacman;

    // Estado basico da partida: tela inicial, fim e informacoes que mudam a cada quadro.
    private boolean iniciado;
    private boolean fimDeJogo;
    private int vidas = VIDAS_INICIAIS;
    private int score;
    private int fase = 1;
    private int tempoPoder;
    private int fantasmasComidosNaSequencia;
    private char direcaoPendente = ' ';

    public Jogo() throws IOException {
        // Carrega uma fase antes de definir o tamanho, assim a janela acompanha o mapa usado.
        carregarFase();
        setPreferredSize(new Dimension(mapa.getLarguraMapa(), mapa.getAlturaMapa()));
        setBackground(Color.BLACK);
        setFocusable(true);
        setDoubleBuffered(true);
        addKeyListener(this);
        gameLoop.start();
    }

    private void carregarFase() throws IOException {
        // Uma instancia nova repoe comidas, paredes e fantasmas sem precisar limpar conjuntos manualmente.
        mapa = new Mapa();
        mapa.carregarMapa();
        blocos = mapa.getBlocos();
        comidas = mapa.getComidas();
        fantasmas = mapa.getFantasmas();
        pacman = mapa.getPacman();
        resetarPersonagens();
    }

    private void resetarPersonagens() {
        // Ao perder vida ou iniciar fase, so os personagens voltam. As comidas continuam onde estavam.
        pacman.resetarPosicao();
        for (Fantasma fantasma : fantasmas) {
            fantasma.resetarPosicao();
            fantasma.setAssustado(false);
            // Comecar para lados alternados evita que todos os fantasmas saiam exatamente iguais.
            fantasma.definirDirecao(aleatorio.nextBoolean() ? 'L' : 'R');
        }
        tempoPoder = 0;
        fantasmasComidosNaSequencia = 0;
        direcaoPendente = ' ';
    }

    private void atualizarJogo() throws IOException {
        // Enquanto a tela inicial aparece ou apos game over, o timer continua desenhando mas nao movimenta nada.
        if (!iniciado || fimDeJogo) return;

        // A ordem importa: primeiro anda, depois coleta, depois os fantasmas reagem a nova posicao.
        moverPacman();
        coletarComidas();
        moverFantasmas();
        verificarColisaoComFantasmas();
        atualizarPoder();

        // A fase termina apenas depois de todas as comidas, inclusive as maiores de poder, serem coletadas.
        if (comidas.isEmpty() && !fimDeJogo) {
            score += BONUS_FASE;
            fase++;
            carregarFase();
        }
    }

    private void moverPacman() {
        // A direcao fica guardada para permitir virar assim que chegar em um cruzamento livre.
        if (direcaoPendente != ' ' && pacman.podeMover(direcaoPendente, blocos)) {
            pacman.definirDirecao(direcaoPendente);
            atualizarImagemPacman(direcaoPendente);
        }

        // Validar antes de mover evita o efeito de entrar na parede e precisar desfazer o passo.
        if (pacman.podeMover(pacman.getDirecao(), blocos)) {
            pacman.mover();
            atravessarTunel(pacman);
        } else {
            pacman.parar();
        }
    }

    private void moverFantasmas() {
        for (Fantasma fantasma : fantasmas) {
            // Decisoes so acontecem no centro da celula para o fantasma nao cortar paredes nas curvas.
            if (fantasma.estaAlinhado(TAMANHO_CELULA)) escolherDirecaoFantasma(fantasma);

            if (fantasma.podeMover(fantasma.getDirecao(), blocos)) {
                fantasma.mover();
                atravessarTunel(fantasma);
            } else {
                escolherDirecaoFantasma(fantasma);
            }
        }
    }

    private void escolherDirecaoFantasma(Fantasma fantasma) {
        // A IA e propositalmente simples: escolhe um caminho livre, o que deixa o jogo imprevisivel mas justo.
        List<Character> opcoes = new ArrayList<>();
        char direcaoContraria = oposta(fantasma.getDirecao());

        for (char direcao : new char[]{'U', 'D', 'L', 'R'}) {
            if (fantasma.podeMover(direcao, blocos)) opcoes.add(direcao);
        }
        // Evita ficar indo e voltando no mesmo corredor, exceto quando nao existe outra saida.
        if (opcoes.size() > 1) opcoes.remove(Character.valueOf(direcaoContraria));
        if (opcoes.isEmpty()) {
            if (fantasma.podeMover(direcaoContraria, blocos)) fantasma.definirDirecao(direcaoContraria);
            else fantasma.parar();
            return;
        }

        // Sorteio entre as opcoes livres da variacao sem precisar de uma IA pesada de perseguicao.
        fantasma.definirDirecao(opcoes.get(aleatorio.nextInt(opcoes.size())));
    }

    private char oposta(char direcao) {
        return switch (direcao) {
            case 'U' -> 'D';
            case 'D' -> 'U';
            case 'L' -> 'R';
            default -> 'L';
        };
    }

    /** Faz o personagem aparecer no lado oposto ao sair pelos tuneis laterais. */
    private void atravessarTunel(Movel personagem) {
        // O teste usa a borda inteira do mapa. As paredes impedem a saida em qualquer outra linha.
        if (personagem.getX() < 0) {
            personagem.setPosicao(mapa.getLarguraMapa() - personagem.getLargura(), personagem.getY());
        } else if (personagem.getX() >= mapa.getLarguraMapa()) {
            personagem.setPosicao(0, personagem.getY());
        }
    }

    private void coletarComidas() {
        // Iterator permite remover a comida coletada durante o percorrimento sem dar erro no HashSet.
        Iterator<Comida> iterator = comidas.iterator();
        while (iterator.hasNext()) {
            Comida comida = iterator.next();
            if (!pacman.colisao(comida)) continue;

            iterator.remove();
            // A comida maior usa a mesma imagem da normal, mas ativa a janela de poder.
            if (comida.isPoder()) {
                score += PONTOS_PODER;
                ativarPoder();
            } else {
                score += PONTOS_COMIDA;
            }
        }
    }

    private void ativarPoder() {
        // Pegar outro poder renova o tempo e reinicia o combo, igual ao comportamento classico do Pacman.
        tempoPoder = DURACAO_PODER;
        fantasmasComidosNaSequencia = 0;
        for (Fantasma fantasma : fantasmas) fantasma.setAssustado(true);
    }

    private void atualizarPoder() {
        // O timer usa quadros do jogo. Isso evita criar um segundo Timer so para controlar o poder.
        if (tempoPoder <= 0) return;
        tempoPoder--;
        if (tempoPoder != 0) return;

        fantasmasComidosNaSequencia = 0;
        for (Fantasma fantasma : fantasmas) fantasma.setAssustado(false);
    }

    private void verificarColisaoComFantasmas() {
        for (Fantasma fantasma : fantasmas) {
            if (!pacman.colisao(fantasma)) continue;

            if (fantasma.isAssustado()) {
                // O deslocamento multiplica 200 por 2 a cada fantasma, com limite no quarto combo.
                score += PONTOS_FANTASMA << Math.min(fantasmasComidosNaSequencia, 3);
                fantasmasComidosNaSequencia++;
                fantasma.setAssustado(false);
                fantasma.resetarPosicao();
                fantasma.definirDirecao('U');
                continue;
            }

            // Sem poder, a colisao tira uma vida e reposiciona todos para evitar varias perdas seguidas.
            vidas--;
            if (vidas <= 0) {
                vidas = 0;
                fimDeJogo = true;
            } else {
                resetarPersonagens();
            }
            return;
        }
    }

    private void iniciarNovoJogo() throws IOException {
        // Reinicio total volta pontos, vidas e fase para o estado inicial e recria o mapa.
        vidas = VIDAS_INICIAIS;
        score = 0;
        fase = 1;
        fimDeJogo = false;
        iniciado = true;
        carregarFase();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Este metodo e chamado pelo Timer a cada 50 ms e e o "loop" principal do jogo.
        try {
            atualizarJogo();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        repaint();
    }

    @Override public void keyTyped(KeyEvent e) { }

    @Override
    public void keyPressed(KeyEvent e) {
        int codigo = e.getKeyCode();
        // Depois do game over, somente ENTER ou espaco reinicia para nao recomecar por acidente.
        if (fimDeJogo && (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE)) {
            try {
                iniciarNovoJogo();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            return;
        }
        if (!iniciado && (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_SPACE
                || codigo == KeyEvent.VK_UP || codigo == KeyEvent.VK_DOWN
                || codigo == KeyEvent.VK_LEFT || codigo == KeyEvent.VK_RIGHT)) {
            iniciado = true;
        }

        // WASD foi incluido junto das setas para facilitar testar e jogar no teclado.
        char novaDirecao = switch (codigo) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> 'U';
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> 'D';
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> 'L';
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> 'R';
            default -> ' ';
        };
        if (novaDirecao == ' ') return;

        direcaoPendente = novaDirecao;
        if (pacman.atualizarDirecao(novaDirecao, blocos)) {
            atualizarImagemPacman(novaDirecao);
        }
    }

    private void atualizarImagemPacman(char direcao) {
        // A imagem acompanha a direcao escolhida; a regra de movimento continua centralizada em Movel.
        pacman.atualizarImagem(direcao, imagens.pacmanUp, imagens.pacmanDown,
                imagens.pacmanLeft, imagens.pacmanRight);
    }

    @Override public void keyReleased(KeyEvent e) { }

    @Override
    protected void paintComponent(Graphics grafico) {
        // A ordem de desenho mantem paredes no fundo e personagens sempre visiveis por cima das comidas.
        super.paintComponent(grafico);
        Graphics2D g = (Graphics2D) grafico.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Bloco bloco : blocos) {
            g.drawImage(bloco.getImagem(), bloco.getX(), bloco.getY(), bloco.getLargura(), bloco.getAltura(), null);
        }
        for (Comida comida : comidas) {
            g.drawImage(comida.getImagem(), comida.getX(), comida.getY(), comida.getLargura(), comida.getAltura(), null);
        }
        g.drawImage(pacman.getImagem(), pacman.getX(), pacman.getY(), pacman.getLargura(), pacman.getAltura(), null);
        for (Fantasma fantasma : fantasmas) desenharFantasma(g, fantasma);

        desenharPlacar(g);
        if (!iniciado || fimDeJogo) desenharMensagem(g);
        g.dispose();
    }

    private void desenharFantasma(Graphics2D g, Fantasma fantasma) {
        g.drawImage(fantasma.getImagem(), fantasma.getX(), fantasma.getY(), fantasma.getLargura(), fantasma.getAltura(), null);
        if (fantasma.isAssustado()) {
            // Uma camada azul simples mostra o estado de vulneravel sem precisar de outra imagem.
            g.setColor(new Color(35, 85, 255, 150));
            g.fillRoundRect(fantasma.getX() + 3, fantasma.getY() + 3,
                    fantasma.getLargura() - 6, fantasma.getAltura() - 6, 10, 10);
        }
    }

    private void desenharPlacar(Graphics2D g) {
        // O placar fica dentro do proprio painel para nao depender de componentes Swing extras.
        g.setFont(new Font("Courier", Font.BOLD, 17));
        g.setColor(Color.WHITE);
        g.drawString("VIDAS: " + vidas + "   SCORE: " + score + "   FASE: " + fase, 14, 22);
        if (tempoPoder > 0) {
            g.setColor(new Color(255, 225, 90));
            g.drawString("PODER!", 470, 22);
        }
    }

    private void desenharMensagem(Graphics2D g) {
        // A mesma faixa serve para orientar no inicio e informar como reiniciar no fim.
        g.setColor(new Color(0, 0, 0, 185));
        g.fillRect(0, 250, getWidth(), 116);
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        g.setColor(new Color(255, 230, 70));
        String titulo = fimDeJogo ? "GAME OVER" : "PACMAN";
        int x = (getWidth() - g.getFontMetrics().stringWidth(titulo)) / 2;
        g.drawString(titulo, x, 292);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        String texto = fimDeJogo ? "ENTER ou ESPAÇO para reiniciar" : "Setas/WASD para mover • ENTER para começar";
        x = (getWidth() - g.getFontMetrics().stringWidth(texto)) / 2;
        g.setColor(Color.WHITE);
        g.drawString(texto, x, 326);
    }
}
