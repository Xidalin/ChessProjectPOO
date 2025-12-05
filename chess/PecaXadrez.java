package chess;

import boardgame.Tabuleiro;
import boardgame.Peca;
import boardgame.Posicao;

public abstract class PecaXadrez extends Peca {

    private Cor color;
    private int contadorMovimentos;

    public PecaXadrez(Tabuleiro tabuleiro, Cor color) {
        super(tabuleiro);
        this.color = color;
    }

    public Cor getColor() {
        return color;
    }

    public int getContadorMovimentos() {
        return contadorMovimentos;
    }

    protected void aumentarContadorMovimentos() {
        contadorMovimentos++;
    }

    protected void diminuirContadorMovimentos() {
        contadorMovimentos--;
    }

    public PosicaoXadrez getPosicaoXadrez() {
        return PosicaoXadrez.fromPosicao(posicao);
    }

    protected boolean existePecaOponente(Posicao posicao) {
        PecaXadrez p = (PecaXadrez) getTabuleiro().peca(posicao);
        return p != null && p.getColor() != color;
    }
}