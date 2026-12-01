package objetos;

import java.awt.*;

public class Elemento {
    int x;
    int y;
    int altura;
    int largura;
    public Image imagem;

    public Elemento(int x, int y, int altura, int largura, Image imagem) {
        this.x = x;
        this.y = y;
        this.altura = altura;
        this.largura = largura;
        this.imagem = imagem;
    }

    public boolean colisao(Elemento elemento){
        return getLimites().intersects(elemento.getLimites());
    }

    public Rectangle getLimites() {
        // Uso do tipo retâangulo para verificar os limites dos elementos.
        return new Rectangle(x, y, largura, altura);
    }

    public int getY() {
        return y;
    }

    public int getX() {
        return x;
    }

    public int getLargura() {
        return largura;
    }

    public Image getImagem() {
        return imagem;
    }

    public int getAltura() {
        return altura;
    }

    public void setImagem(Image imagem) {
        this.imagem = imagem;
    }
}
