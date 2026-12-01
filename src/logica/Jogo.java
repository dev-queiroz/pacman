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
    // Regras e estrutura do jogo.
    private static final int TAMANHO_CELULA = 32;
    private static final int VIDAS_INICIAIS = 3;
    private static final int DURACAO_PODER = 160;
    private static final int PONTOS_COMIDA = 10;
    private static final int PONTOS_PODER = 50;
    private static final int PONTOS_FANTASMA = 200;
    private static final int BONUS_FASE = 500;

    private final Imagens imagens = new Imagens();
    private final Random aleatorio = new Random();
    private final Timer gameLoop = new Timer(50, this);

    // Coleções da fase.
    private Mapa mapa;
    private HashSet<Bloco> blocos;
    private HashSet<Comida> comidas;
    private HashSet<Fantasma> fantasmas;
    private PacMan pacman;

    // Dados do jogo
    private boolean iniciado;
    private boolean fimDeJogo;
    private int vidas = VIDAS_INICIAIS;
    private int score;
    private int fase = 1;
    private int tempoPoder;
    private int fantasmasComidosNaSequencia;
    private char direcaoPendente = ' ';

    public Jogo() throws IOException {
        carregarFase();
        setPreferredSize(new Dimension(mapa.getLarguraMapa(), mapa.getAlturaMapa()));
        setBackground(Color.BLACK);
        setFocusable(true);
        setDoubleBuffered(true);
        addKeyListener(this);
        gameLoop.start();
    }

    // Instancia um novo mapa juntamente com seus dados
    private void carregarFase() throws IOException {
        mapa = new Mapa();
        mapa.carregarMapa();
        blocos = mapa.getBlocos();
        comidas = mapa.getComidas();
        fantasmas = mapa.getFantasmas();
        pacman = mapa.getPacman();
        resetarPersonagens();
    }

    private void resetarPersonagens() {
        pacman.resetarPosicao();
        for (Fantasma fantasma : fantasmas) {
            fantasma.resetarPosicao();
            fantasma.setAssustado(false);
            fantasma.definirDirecao(aleatorio.nextBoolean() ? 'L' : 'R');
        }
        tempoPoder = 0;
        fantasmasComidosNaSequencia = 0;
        direcaoPendente = ' ';
    }

    private void atualizarJogo() throws IOException {
        // Caso o jogo não tenha iniciado ou tenha sido finalizado, não há alterações no estado atual
        if (!iniciado || fimDeJogo) return;

        // Lógica de ações por frame
        moverPacman();
        coletarComidas();
        moverFantasmas();
        verificarColisaoComFantasmas();
        atualizarPoder();

        // Caso não haja mais comidas passa para a próxima fase;
        if (comidas.isEmpty() && !fimDeJogo) {
            score += BONUS_FASE;
            fase++;
            carregarFase();
        }
    }

    private void moverPacman() {
        if (direcaoPendente != ' ' && pacman.podeMover(direcaoPendente, blocos)) {
            pacman.definirDirecao(direcaoPendente);
            atualizarImagemPacman(direcaoPendente);
        }


        if (pacman.podeMover(pacman.getDirecao(), blocos)) {
            pacman.mover();
            atravessarTunel(pacman);
        } else {
            pacman.parar();
        }
    }

    private void moverFantasmas() {
        for (Fantasma fantasma : fantasmas) {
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
        List<Character> opcoes = new ArrayList<>();
        char direcaoContraria = oposta(fantasma.getDirecao());

        for (char direcao : new char[]{'U', 'D', 'L', 'R'}) {
            if (fantasma.podeMover(direcao, blocos)){
                opcoes.add(direcao);
            }
        }
        if (opcoes.size() > 1){
            opcoes.remove(Character.valueOf(direcaoContraria));
        }
        if (opcoes.isEmpty()) {
            if (fantasma.podeMover(direcaoContraria, blocos)){
                fantasma.definirDirecao(direcaoContraria);
            }
            else{
                fantasma.parar();
            }
            return;
        }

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

    // Teleporte de um lado a outro do mapa
    private void atravessarTunel(Movel personagem) {
        if (personagem.getX() < 0) {
            personagem.setPosicao(mapa.getLarguraMapa() - personagem.getLargura(), personagem.getY());
        } else if (personagem.getX() >= mapa.getLarguraMapa()) {
            personagem.setPosicao(0, personagem.getY());
        }
    }

    private void coletarComidas() {
        //Uso de iterador para permitir a remoção no Hashset
        Iterator<Comida> iterator = comidas.iterator();
        while (iterator.hasNext()) {
            Comida comida = iterator.next();
            if (!pacman.colisao(comida)){
                continue;
            }

            iterator.remove();
            if (comida.isPoder()) {
                score += PONTOS_PODER;
                ativarPoder();
            } else {
                score += PONTOS_COMIDA;
            }
        }
    }

    private void ativarPoder() {
        tempoPoder = DURACAO_PODER;
        fantasmasComidosNaSequencia = 0;
        for (Fantasma fantasma : fantasmas){
            fantasma.setAssustado(true);
        }
    }

    private void atualizarPoder() {
        if (tempoPoder <= 0){
            return;
        }
        tempoPoder--;
        if (tempoPoder != 0){
            return;
        }

        fantasmasComidosNaSequencia = 0;
        for (Fantasma fantasma : fantasmas){
            fantasma.setAssustado(false);
        }
    }

    private void verificarColisaoComFantasmas() {
        for (Fantasma fantasma : fantasmas) {
            if (!pacman.colisao(fantasma)){
                continue;
            }

            if (fantasma.isAssustado()) {
                score += PONTOS_FANTASMA << Math.min(fantasmasComidosNaSequencia, 3);
                fantasmasComidosNaSequencia++;
                fantasma.setAssustado(false);
                fantasma.resetarPosicao();
                fantasma.definirDirecao('U');
                continue;
            }

            //Caso não esteja no tempo do poder, perde vida e reseta posição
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
        vidas = VIDAS_INICIAIS;
        score = 0;
        fase = 1;
        fimDeJogo = false;
        iniciado = true;
        carregarFase();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Método chamado pelo Timer a cada 50 ms.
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

        char novaDirecao = switch (codigo) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> 'U';
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> 'D';
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> 'L';
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> 'R';
            default -> ' ';
        };
        if (novaDirecao == ' '){
            return;
        }

        direcaoPendente = novaDirecao;
        if (pacman.atualizarDirecao(novaDirecao, blocos)) {
            atualizarImagemPacman(novaDirecao);
        }
    }

    private void atualizarImagemPacman(char direcao) {
        pacman.atualizarImagem(direcao, imagens.pacmanUp, imagens.pacmanDown,
                imagens.pacmanLeft, imagens.pacmanRight);
    }

    @Override public void keyReleased(KeyEvent e) { }

    @Override
    protected void paintComponent(Graphics grafico) {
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
        if (fantasma.isAssustado()) {
            g.drawImage(imagens.fantasmaAssustado,
                    fantasma.getX(), fantasma.getY(),
                    fantasma.getLargura(), fantasma.getAltura(), null);
        } else {
            g.drawImage(fantasma.getImagem(),
                    fantasma.getX(), fantasma.getY(),
                    fantasma.getLargura(), fantasma.getAltura(), null);
        }
    }

    private void desenharPlacar(Graphics2D g) {
        g.setFont(new Font("Courier", Font.BOLD, 17));
        g.setColor(Color.WHITE);
        g.drawString("VIDAS: " + vidas + "   SCORE: " + score + "   FASE: " + fase, 14, 22);
        if (tempoPoder > 0) {
            g.setColor(new Color(255, 225, 90));
            g.drawString("PODER!", 470, 22);
        }
    }

    private void desenharMensagem(Graphics2D g) {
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
