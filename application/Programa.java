package application;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import chess.XadrezExcecao;
import chess.PartidaXadrez;
import chess.PecaXadrez;
import chess.PosicaoXadrez;

public class Programa {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        PartidaXadrez partida = new PartidaXadrez();
        List<PecaXadrez> capturadas = new ArrayList<>();

        while (!partida.estaEmXequeMate()) {
            try {
                IU.limparTela();
                IU.imprimirPartida(partida, capturadas);
                System.out.println();
                System.out.print("Casa: ");
                PosicaoXadrez origem = IU.lerPosicaoXadrez(sc);

                boolean[][] movimentosPossiveis = partida.movimentosPossiveis(origem);
                IU.limparTela();
                IU.imprimirTabuleiro(partida.getPecas(), movimentosPossiveis);
                System.out.println();
                System.out.print("Movimento: ");
                PosicaoXadrez destino = IU.lerPosicaoXadrez(sc);

                PecaXadrez pecaCapturada = partida.realizarMovimentoXadrez(origem, destino);

                if (pecaCapturada != null) {
                    capturadas.add(pecaCapturada);
                }

                if (partida.getPromovida() != null) {
                    System.out.print("Insira a peça para promoção (B/C/T/Q): ");
                    String tipo = sc.nextLine().toUpperCase();
                    while (!tipo.equals("B") && !tipo.equals("N") && !tipo.equals("R") & !tipo.equals("Q")) {
                        System.out.print("Valor invalido! Insira a peça para promoção (B/C/T/Q): ");
                        tipo = sc.nextLine().toUpperCase();
                    }
                    partida.substituirPecaPromovida(tipo);
                }
            } catch (XadrezExcecao e) {
                System.out.println(e.getMessage());
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println(e.getMessage());
                sc.nextLine();
            }
        }
        IU.limparTela();
        IU.imprimirPartida(partida, capturadas);
    }
}