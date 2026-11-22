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

    private Mapa mapa;
    private HashSet<Bloco> blocos;
    private HashSet<Comida> comidas;
    private HashSet<Fantasma> fantasmas;
    private PacMan pacman;

    private boolean fimDeJogo;
    private Timer gameLoop;

    private int vidas;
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
        moverPacman();
        moverFantasmas();
        coletarComida();
        coletarPoderes();
        atualizarPoder();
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
            fantasma.mover();

            if(fantasma.colisao(pacman)){
                vidas--;
                if(vidas == 0){
                    fimDeJogo = true;
                    return;
                }
                resetarPosicao();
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
        comidas.removeIf(comida -> {
            if(pacman.colisao(comida)){
                score += 10;
                return true;
            }
            return false;
        });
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

    private void coletarPoderes() {
        Iterator<Comida> iterator = comidas.iterator();
        while (iterator.hasNext()) {
            Comida comida = iterator.next();
            if (!comida.isPoder() || !pacman.colisao(comida)) continue;
            iterator.remove();
            score += PONTOS_PODER;
            ativarPoder();
        }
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

    private void resetarTotal(){ // reinicia tudo

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Função da ActionListener que vai ficar executando os frames do jogo
        mover();
        repaint(); // função da classe que redesenha os componentes
        if(fimDeJogo){
            gameLoop.stop();
        }

        //fazer uma logica pra ir alterando a imagem do pacman de acordo como a direção dele
    }


    @Override
    public void keyTyped(KeyEvent e) {} // não vai ser usado só ta ái pq tem que tá

    @Override
    public void keyPressed(KeyEvent e) {} // não vai ser usado só ta ái pq tem que tá

    @Override
    public void keyReleased(KeyEvent e) {
        // apertar botão pra qndo o jogo tiver acabado ele voltar
        if(fimDeJogo){
            resetarTotal();
            repaint();
        }

        // alterar direção de acordo com as teclas do teclado
        int codigo = e.getKeyCode();

        if(codigo == KeyEvent.VK_UP){
            pacman.atualizarDirecao('U', blocos);
            pacman.atualizarImagem(pacman.getDirecao(), new Imagens());
        } else if (codigo == KeyEvent.VK_DOWN) {
            pacman.atualizarDirecao('D', blocos);
            pacman.atualizarImagem(pacman.getDirecao(), new Imagens());
        }else if (codigo == KeyEvent.VK_LEFT) {
            pacman.atualizarDirecao('L', blocos);
            pacman.atualizarImagem(pacman.getDirecao(), new Imagens());
        }else if (codigo == KeyEvent.VK_RIGHT) {
            pacman.atualizarDirecao('R', blocos);
            pacman.atualizarImagem(pacman.getDirecao(), new Imagens());
        }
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

        g.setFont(new Font("Courier", Font.PLAIN, 18));
        if (fimDeJogo) {
            g.drawString("Game Over: " + String.valueOf(score), 16, 16);
        }
        else {
            g.drawString("x" + String.valueOf(vidas) + " Score: " + String.valueOf(score), 16, 16);
        }

    }
}
