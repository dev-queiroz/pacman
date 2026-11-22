package objetos;

import java.awt.*;

public class Comida extends Elemento {
    // A comida de poder usa a mesma classe e imagem; a flag muda apenas a regra aplicada ao coletar.
    private final boolean poder;

    public Comida(int x, int y, int altura, int largura, Image imagem) {
        // Comida comum e o caso mais frequente, por isso nao precisa informar a flag toda vez.
        this(x, y, altura, largura, imagem, false);
    }

    public Comida(int x, int y, int altura, int largura, Image imagem, boolean poder) {
        super(x, y, altura, largura, imagem);
        this.poder = poder;
    }

    public boolean isPoder() {
        return poder;
    }
}
