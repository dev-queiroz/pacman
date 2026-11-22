package logica;

import graficos.Imagens;
import objetos.Bloco;
import objetos.Comida;
import objetos.Fantasma;
import objetos.PacMan;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;

public class Jogo extends JPanel implements ActionListener, KeyListener {
    private static final int DURACAO_PODER = 160; // 8 segundos a 20 quadros por segundo
    private static final int PONTOS_PODER = 50;
    private static final int PONTOS_FANTASMA = 200;
    private static final int MAX_COMBO_FANTASMAS = 3;
    private final Imagens imagens = new Imagens();

    private Mapa mapa;
    private HashSet<Bloco> blocos;
    private HashSet<Comida> comidas;
    private HashSet<Fantasma> fantasmas;
    private PacMan pacman;

    private boolean fimDeJogo;
    private Timer gameLoop;

    private static final int VIDAS_INICIAIS = 3;
    private int vidas = VIDAS_INICIAIS;
    private int score = 0;
    private int tempoPoder;
    private int fantasmasComidosNaSequencia;


    public Jogo() throws IOException {
        // construtor que inicia o painel do jogo, mapa, e tbm o timer de gameloop
        mapa = new Mapa();
        setSize(mapa.getLarguraMapa(), mapa.getAlturaMapa());
        setBackground(Color.BLACK);
        setVisible(true);

        try {
            mapa.carregarMapa();
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar o mapa:\n" + e.getMessage(),
                    "Erro ao carregar mapa",
                    JOptionPane.ERROR_MESSAGE
            );

            throw new IllegalStateException("Falha na inicialização do jogo.", e);
        }

        blocos = mapa.getBlocos();
        comidas = mapa.getComidas();
        fantasmas = mapa.getFantasmas();
        pacman = mapa.getPacman();

        fimDeJogo = false;

        gameLoop = new Timer(50, this);
        gameLoop.start();

        addKeyListener(this); // Adiciona o leitor de chave
        setFocusable(true); // deixa como foco
    }

    private void mover() {// função que vai cuidar de cada frame do jogo(considerar colisão, se comeu a comida etc etc)
        if (fimDeJogo) return;

        moverPacman();
        coletarComida();
        atualizarPoder();

        moverFantasmas();

        if (fimDeJogo) return;

        comerFantasmasAssustados();
    }

    private void moverPacman(){
        pacman.mover();

        for(Bloco bloco : blocos){
            if(pacman.colisao(bloco)) {
                pacman.moverParaTras();
            }
        }
    }

    private void moverFantasmas(){
        for(Fantasma fantasma : fantasmas){
            fantasma.moverAutomaticamente(
                    blocos,
                    mapa.getLarguraMapa(),
                    mapa.getAlturaMapa()
            );

            if(fantasma.colisao(pacman)){
                if (fantasma.isAssustado()) {
                    continue;
                }

                vidas--;

                if(vidas <= 0){
                    vidas = 0;
                    fimDeJogo = true;
                    return;
                }
                resetar();
                resetarPosicao();
                return;
            }

            for(Bloco bloco : blocos){
                if(fantasma.colisao(bloco)){
                    fantasma.moverParaTras();
                    //fantasma.atualizarDirecao();
                }
            }
        }
    }

    private void coletarComida(){
        Iterator<Comida> it = comidas.iterator();

        while (it.hasNext()) {
            Comida comida = it.next();

            if (!pacman.colisao(comida)) {
                continue;
            }

            it.remove();

            if (comida.isPoder()) {
                score += PONTOS_PODER;
                ativarPoder();
            } else {
                score += 10;
            }
        }
    }

    private void resetarPosicao(){
        for(Fantasma fantasma : fantasmas){
            fantasma.resetarPosicao();
        }
        pacman.resetarPosicao();
    }

    /** Ativa a comida normal ampliada e deixa os fantasmas vulneráveis. */
    private void ativarPoder() {
        tempoPoder = DURACAO_PODER;
        fantasmasComidosNaSequencia = 0;
        definirFantasmasAssustados(true);
    }

    private void atualizarPoder() {
        if (tempoPoder <= 0) return;
        tempoPoder--;
        if (tempoPoder != 0) return;

        definirFantasmasAssustados(false);
        fantasmasComidosNaSequencia = 0;
    }

    private void comerFantasmasAssustados() {
        for (Fantasma fantasma : fantasmas) {
            if (!fantasma.isAssustado() || !pacman.colisao(fantasma)) continue;
            score += PONTOS_FANTASMA << Math.min(fantasmasComidosNaSequencia, MAX_COMBO_FANTASMAS);
            fantasmasComidosNaSequencia++;
            fantasma.setAssustado(false);
            fantasma.resetarPosicao();
        }
    }

    private void definirFantasmasAssustados(boolean assustados) {
        for (Fantasma fantasma : fantasmas) {
            fantasma.setAssustado(assustados);
        }
    }

    private void resetar(){
        tempoPoder = 0;
        fantasmasComidosNaSequencia = 0;
        definirFantasmasAssustados(false);
    }

    private void resetarTotal() {
        try {
            Mapa novoMapa = new Mapa();
            novoMapa.carregarMapa();

            mapa = novoMapa;
            blocos = mapa.getBlocos();
            comidas = mapa.getComidas();
            fantasmas = mapa.getFantasmas();
            pacman = mapa.getPacman();

            vidas = VIDAS_INICIAIS;
            score = 0;
            tempoPoder = 0;
            fantasmasComidosNaSequencia = 0;
            fimDeJogo = false;

            gameLoop.start();
            requestFocusInWindow();
            repaint();

        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao reiniciar: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (fimDeJogo) {
            gameLoop.stop();
            repaint();
            return;
        }

        mover();
        repaint();

        if (fimDeJogo) {
            gameLoop.stop();
        }
    }


    @Override
    public void keyTyped(KeyEvent e) {} // não vai ser usado só ta ái pq tem que tá

    @Override
    public void keyReleased(KeyEvent e) {} // não vai ser usado só ta ái pq tem que tá

    @Override
    public void keyPressed(KeyEvent e) {
        int codigo = e.getKeyCode();

        if (fimDeJogo) {
            if (codigo == KeyEvent.VK_ENTER) {
                resetarTotal();
            }
            return;
        }

        char direcao;

        switch (codigo) {
            case KeyEvent.VK_UP:
                direcao = 'U';
                break;
            case KeyEvent.VK_DOWN:
                direcao = 'D';
                break;
            case KeyEvent.VK_LEFT:
                direcao = 'L';
                break;
            case KeyEvent.VK_RIGHT:
                direcao = 'R';
                break;
            default:
                return;
        }

        pacman.atualizarDirecao(direcao, blocos);
        pacman.atualizarImagem(pacman.getDirecao(), imagens);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) { // Desenho de componentes
        super.paintComponent(g);

        g.drawImage(pacman.getImagem(), pacman.getX(), pacman.getY(), pacman.getLargura(), pacman.getAltura(),null);

        for(Fantasma fantasma : fantasmas){
            g.drawImage(fantasma.getImagem(), fantasma.getX(), fantasma.getY(), fantasma.getLargura(), fantasma.getAltura(),null);
        }

        for(Bloco bloco : blocos){
            g.drawImage(bloco.getImagem(), bloco.getX(), bloco.getY(), bloco.getLargura(), bloco.getAltura(),null);
        }

        for(Comida comida : comidas){
            g.drawImage(comida.getImagem(), comida.getX(), comida.getY(), comida.getLargura(), comida.getAltura(),null);

        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Courier", Font.BOLD, 18));

        if (fimDeJogo) {
            g.drawString("GAME OVER", 16, 24);
            g.drawString("Score: " + score, 16, 46);
            g.drawString("ENTER para reiniciar", 16, 68);
        } else {
            g.drawString("x" + vidas + " Score: " + score, 16, 24);
        }
    }
}
