package chess;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import boardgame.Tabuleiro;
import boardgame.Peca;
import boardgame.Posicao;
import chess.pieces.Bispo;
import chess.pieces.Rei;
import chess.pieces.Cavalo;
import chess.pieces.Peao;
import chess.pieces.Dama;
import chess.pieces.Torre;

public class PartidaXadrez {

    private int turno;
    private Cor jogadorAtual;
    private Tabuleiro tabuleiro;
    private boolean xeque;
    private boolean xequeMate;
    private PecaXadrez enPassantVulneravel;
    private PecaXadrez promovida;

    private List<Peca> pecasNoTabuleiro = new ArrayList<>();
    private List<Peca> pecasCapturadas = new ArrayList<>();

    public PartidaXadrez() {
        tabuleiro = new Tabuleiro(8, 8);
        turno = 1;
        jogadorAtual = Cor.Branco;
        configuracaoInicial();
    }

    public int getTurno() {
        return turno;
    }

    public Cor getJogadorAtual() {
        return jogadorAtual;
    }

    public boolean estaEmXeque() {
        return xeque;
    }

    public boolean estaEmXequeMate() {
        return xequeMate;
    }

    public PecaXadrez getEnPassantVulneravel() {
        return enPassantVulneravel;
    }

    public PecaXadrez getPromovida() {
        return promovida;
    }

    public PecaXadrez[][] getPecas() {
        PecaXadrez[][] mat = new PecaXadrez[tabuleiro.getLinhas()][tabuleiro.getColunas()];
        for (int i = 0; i < tabuleiro.getLinhas(); i++) {
            for (int j = 0; j < tabuleiro.getColunas(); j++) {
                mat[i][j] = (PecaXadrez) tabuleiro.peca(i, j);
            }
        }
        return mat;
    }

    public boolean[][] movimentosPossiveis(PosicaoXadrez posicaoXadrez) {
        Posicao pos = posicaoXadrez.toPosicao();
        validarPosicaoOrigem(pos);
        return tabuleiro.peca(pos).movimentosPossiveis();
    }

    public PecaXadrez realizarMovimentoXadrez(PosicaoXadrez origemXadrez, PosicaoXadrez destinoXadrez) {
        Posicao origem = origemXadrez.toPosicao();
        Posicao destino = destinoXadrez.toPosicao();
        validarPosicaoOrigem(origem);
        validarPosicaoDestino(origem, destino);
        Peca pecaCapturada = fazerMovimento(origem, destino);

        if (testarXeque(jogadorAtual)) {
            desfazerMovimento(origem, destino, pecaCapturada);
            throw new XadrezExcecao("Você não pode se colocar em xeque");
        }

        PecaXadrez pecaMovida = (PecaXadrez) tabuleiro.peca(destino);

        // promoção
        promovida = null;
        if (pecaMovida instanceof Peao) {
            if ((pecaMovida.getColor() == Cor.Branco && destino.getLinha() == 0)
                    || (pecaMovida.getColor() == Cor.Preto && destino.getLinha() == 7)) {
                promovida = (PecaXadrez) tabuleiro.peca(destino);
                promovida = substituirPecaPromovida("Q");
            }
        }

        xeque = (testarXeque(oponente(jogadorAtual))) ? true : false;

        if (testarXequeMate(oponente(jogadorAtual))) {
            xequeMate = true;
        } else {
            proximoTurno();
        }

        // en passant
        if (pecaMovida instanceof Peao
                && (destino.getLinha() == origem.getLinha() - 2 || destino.getLinha() == origem.getLinha() + 2)) {
            enPassantVulneravel = pecaMovida;
        } else {
            enPassantVulneravel = null;
        }

        return (PecaXadrez) pecaCapturada;
    }

    public PecaXadrez substituirPecaPromovida(String tipo) {
        if (promovida == null) {
            throw new IllegalStateException("Não há peça para ser promovida");
        }
        if (!tipo.equals("B") && !tipo.equals("N") && !tipo.equals("R") & !tipo.equals("Q")) {
            return promovida;
        }

        Posicao pos = promovida.getPosicaoXadrez().toPosicao();
        Peca p = tabuleiro.removerPeca(pos);
        pecasNoTabuleiro.remove(p);

        PecaXadrez nova = novaPeca(tipo, promovida.getColor());
        tabuleiro.colocarPeca(nova, pos);
        pecasNoTabuleiro.add(nova);

        return nova;
    }

    private PecaXadrez novaPeca(String tipo, Cor color) {
        if (tipo.equals("B"))
            return new Bispo(tabuleiro, color);
        if (tipo.equals("N"))
            return new Cavalo(tabuleiro, color);
        if (tipo.equals("Q"))
            return new Dama(tabuleiro, color);
        return new Torre(tabuleiro, color);
    }

    private Peca fazerMovimento(Posicao origem, Posicao destino) {
        PecaXadrez p = (PecaXadrez) tabuleiro.removerPeca(origem);
        p.aumentarContadorMovimentos();
        Peca pecaCapturada = tabuleiro.removerPeca(destino);
        tabuleiro.colocarPeca(p, destino);

        if (pecaCapturada != null) {
            pecasNoTabuleiro.remove(pecaCapturada);
            pecasCapturadas.add(pecaCapturada);
        }

        // roque pequeno
        if (p instanceof Rei && destino.getColuna() == origem.getColuna() + 2) {
            Posicao origemT = new Posicao(origem.getLinha(), origem.getColuna() + 3);
            Posicao destinoT = new Posicao(origem.getLinha(), origem.getColuna() + 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removerPeca(origemT);
            tabuleiro.colocarPeca(torre, destinoT);
            torre.aumentarContadorMovimentos();
        }

        // roque grande
        if (p instanceof Rei && destino.getColuna() == origem.getColuna() - 2) {
            Posicao origemT = new Posicao(origem.getLinha(), origem.getColuna() - 4);
            Posicao destinoT = new Posicao(origem.getLinha(), origem.getColuna() - 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removerPeca(origemT);
            tabuleiro.colocarPeca(torre, destinoT);
            torre.aumentarContadorMovimentos();
        }

        // en passant
        if (p instanceof Peao) {
            if (origem.getColuna() != destino.getColuna() && pecaCapturada == null) {
                Posicao peaoPosicao;
                if (p.getColor() == Cor.Branco) {
                    peaoPosicao = new Posicao(destino.getLinha() + 1, destino.getColuna());
                } else {
                    peaoPosicao = new Posicao(destino.getLinha() - 1, destino.getColuna());
                }
                pecaCapturada = tabuleiro.removerPeca(peaoPosicao);
                pecasCapturadas.add(pecaCapturada);
                pecasNoTabuleiro.remove(pecaCapturada);
            }
        }

        return pecaCapturada;
    }

    private void desfazerMovimento(Posicao origem, Posicao destino, Peca pecaCapturada) {
        PecaXadrez p = (PecaXadrez) tabuleiro.removerPeca(destino);
        p.diminuirContadorMovimentos();
        tabuleiro.colocarPeca(p, origem);

        if (pecaCapturada != null) {
            tabuleiro.colocarPeca(pecaCapturada, destino);
            pecasCapturadas.remove(pecaCapturada);
            pecasNoTabuleiro.add(pecaCapturada);
        }

        // roque pequeno
        if (p instanceof Rei && destino.getColuna() == origem.getColuna() + 2) {
            Posicao origemT = new Posicao(origem.getLinha(), origem.getColuna() + 3);
            Posicao destinoT = new Posicao(origem.getLinha(), origem.getColuna() + 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removerPeca(destinoT);
            tabuleiro.colocarPeca(torre, origemT);
            torre.diminuirContadorMovimentos();
        }

        // roque grande
        if (p instanceof Rei && destino.getColuna() == origem.getColuna() - 2) {
            Posicao origemT = new Posicao(origem.getLinha(), origem.getColuna() - 4);
            Posicao destinoT = new Posicao(origem.getLinha(), origem.getColuna() - 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removerPeca(destinoT);
            tabuleiro.colocarPeca(torre, origemT);
            torre.diminuirContadorMovimentos();
        }

        // en passant
        if (p instanceof Peao) {
            if (origem.getColuna() != destino.getColuna() && pecaCapturada == enPassantVulneravel) {
                PecaXadrez peao = (PecaXadrez) tabuleiro.removerPeca(destino);
                Posicao peaoPosicao;
                if (p.getColor() == Cor.Branco) {
                    peaoPosicao = new Posicao(3, destino.getColuna());
                } else {
                    peaoPosicao = new Posicao(4, destino.getColuna());
                }
                tabuleiro.colocarPeca(peao, peaoPosicao);
            }
        }
    }

    private void validarPosicaoOrigem(Posicao posicao) {
        if (!tabuleiro.existePeca(posicao)) {
            throw new XadrezExcecao("Não existe peça na posição de origem");
        }
        if (jogadorAtual != ((PecaXadrez) tabuleiro.peca(posicao)).getColor()) {
            throw new XadrezExcecao("A peça escolhida não é sua");
        }
        if (!tabuleiro.peca(posicao).existeAlgumMovimentoPossivel()) {
            throw new XadrezExcecao("Não existem movimentos possíveis para a peça escolhida");
        }
    }

    private void validarPosicaoDestino(Posicao origem, Posicao destino) {
        if (!tabuleiro.peca(origem).movimentoPossivel(destino)) {
            throw new XadrezExcecao("A peça escolhida não pode mover para o destino");
        }
    }

    private void proximoTurno() {
        turno++;
        jogadorAtual = (jogadorAtual == Cor.Branco) ? Cor.Preto : Cor.Branco;
    }

    private Cor oponente(Cor color) {
        return (color == Cor.Branco) ? Cor.Preto : Cor.Branco;
    }

    private PecaXadrez rei(Cor color) {
        List<Peca> list = pecasNoTabuleiro.stream().filter(x -> ((PecaXadrez) x).getColor() == color).collect(Collectors.toList());
        for (Peca p : list) {
            if (p instanceof Rei) {
                return (PecaXadrez) p;
            }
        }
        throw new IllegalStateException("Não existe rei " + color + " no tabuleiro");
    }

    private boolean testarXeque(Cor color) {
        Posicao reiPosicao = rei(color).getPosicaoXadrez().toPosicao();
        List<Peca> opponentPieces = pecasNoTabuleiro.stream().filter(x -> ((PecaXadrez) x).getColor() == oponente(color)).collect(Collectors.toList());
        for (Peca p : opponentPieces) {
            boolean[][] mat = p.movimentosPossiveis();
            if (mat[reiPosicao.getLinha()][reiPosicao.getColuna()]) {
                return true;
            }
        }
        return false;
    }

    private boolean testarXequeMate(Cor color) {
        if (!testarXeque(color)) {
            return false;
        }
        List<Peca> list = pecasNoTabuleiro.stream().filter(x -> ((PecaXadrez) x).getColor() == color).collect(Collectors.toList());
        for (Peca p : list) {
            boolean[][] mat = p.movimentosPossiveis();
            for (int i = 0; i < tabuleiro.getLinhas(); i++) {
                for (int j = 0; j < tabuleiro.getColunas(); j++) {
                    if (mat[i][j]) {
                        Posicao origem = ((PecaXadrez) p).getPosicaoXadrez().toPosicao();
                        Posicao destino = new Posicao(i, j);
                        Peca pecaCapturada = fazerMovimento(origem, destino);
                        boolean testeXeque = testarXeque(color);
                        desfazerMovimento(origem, destino, pecaCapturada);
                        if (!testeXeque) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private void colocarNovaPeca(char coluna, int linha, PecaXadrez peca) {
        tabuleiro.colocarPeca(peca, new PosicaoXadrez(coluna, linha).toPosicao());
        pecasNoTabuleiro.add(peca);
    }

    private void configuracaoInicial() {
        colocarNovaPeca('a', 1, new Torre(tabuleiro, Cor.Branco));
        colocarNovaPeca('b', 1, new Cavalo(tabuleiro, Cor.Branco));
        colocarNovaPeca('c', 1, new Bispo(tabuleiro, Cor.Branco));
        colocarNovaPeca('d', 1, new Dama(tabuleiro, Cor.Branco));
        colocarNovaPeca('e', 1, new Rei(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('f', 1, new Bispo(tabuleiro, Cor.Branco));
        colocarNovaPeca('g', 1, new Cavalo(tabuleiro, Cor.Branco));
        colocarNovaPeca('h', 1, new Torre(tabuleiro, Cor.Branco));
        colocarNovaPeca('a', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('b', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('c', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('d', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('e', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('f', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('g', 2, new Peao(tabuleiro, Cor.Branco, this));
        colocarNovaPeca('h', 2, new Peao(tabuleiro, Cor.Branco, this));

        colocarNovaPeca('a', 8, new Torre(tabuleiro, Cor.Preto));
        colocarNovaPeca('b', 8, new Cavalo(tabuleiro, Cor.Preto));
        colocarNovaPeca('c', 8, new Bispo(tabuleiro, Cor.Preto));
        colocarNovaPeca('d', 8, new Dama(tabuleiro, Cor.Preto));
        colocarNovaPeca('e', 8, new Rei(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('f', 8, new Bispo(tabuleiro, Cor.Preto));
        colocarNovaPeca('g', 8, new Cavalo(tabuleiro, Cor.Preto));
        colocarNovaPeca('h', 8, new Torre(tabuleiro, Cor.Preto));
        colocarNovaPeca('a', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('b', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('c', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('d', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('e', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('f', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('g', 7, new Peao(tabuleiro, Cor.Preto, this));
        colocarNovaPeca('h', 7, new Peao(tabuleiro, Cor.Preto, this));
    }
}