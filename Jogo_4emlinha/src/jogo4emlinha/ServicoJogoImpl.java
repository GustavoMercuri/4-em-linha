package jogo4emlinha;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

// Classe que implementa as regras do jogo no servidor.
public class ServicoJogoImpl extends UnicastRemoteObject implements ServicoJogo {

    private static final long serialVersionUID = 1L;

    private final int LINHAS = 6;
    private final int COLUNAS = 7;

    private int[][] tabuleiro;
    private int jogadorAtual;
    private int vencedor;
    private int jogadoresRegistrados;

    public ServicoJogoImpl() throws RemoteException {
        super();

        tabuleiro = new int[LINHAS][COLUNAS];
        jogadorAtual = 1;
        vencedor = 0;
        jogadoresRegistrados = 0;
    }

    // Registra ate dois jogadores na partida.
    @Override
    public synchronized int registrarJogador() throws RemoteException {
        if (jogadoresRegistrados < 2) {
            jogadoresRegistrados++;
            return jogadoresRegistrados;
        }

        return -1;
    }

    // Recebe uma coluna e tenta colocar a peça do jogador nela.
    @Override
    public synchronized boolean jogarPeca(int coluna, int jogador) throws RemoteException {
        if (vencedor != 0) {
            return false;
        }

        if (jogador != jogadorAtual) {
            return false;
        }

        if (coluna < 0 || coluna >= COLUNAS) {
            return false;
        }

        // Procura a primeira posição livre de baixo para cima.
        for (int linha = LINHAS - 1; linha >= 0; linha--) {
            if (tabuleiro[linha][coluna] == 0) {
                tabuleiro[linha][coluna] = jogador;

                if (verificarVitoria(linha, coluna, jogador)) {
                    vencedor = jogador;
                } else {
                    trocarJogador();
                }

                return true;
            }
        }

        return false;
    }

    // Retorna uma cópia do tabuleiro para o cliente.
    @Override
    public synchronized int[][] obterTabuleiro() throws RemoteException {
        int[][] copia = new int[LINHAS][COLUNAS];

        for (int i = 0; i < LINHAS; i++) {
            System.arraycopy(tabuleiro[i], 0, copia[i], 0, COLUNAS);
        }

        return copia;
    }

    @Override
    public synchronized int obterJogadorAtual() throws RemoteException {
        return jogadorAtual;
    }

    @Override
    public synchronized int obterVencedor() throws RemoteException {
        return vencedor;
    }

    // Verifica se o tabuleiro está cheio.
    @Override
    public synchronized boolean tabuleiroCheio() throws RemoteException {
        for (int coluna = 0; coluna < COLUNAS; coluna++) {
            if (tabuleiro[0][coluna] == 0) {
                return false;
            }
        }

        return true;
    }

    // Mensagem que aparece na tela dos jogadores.
    @Override
    public synchronized String obterMensagem() throws RemoteException {
        if (jogadoresRegistrados < 2) {
            return "Aguardando o segundo jogador...";
        }

        if (vencedor != 0) {
            return "Jogador " + vencedor + " venceu!";
        }

        if (tabuleiroCheio()) {
            return "Empate! O tabuleiro está cheio.";
        }

        return "Vez do jogador " + jogadorAtual;
    }

    // Reinicia apenas o tabuleiro e o andamento da partida.
    @Override
    public synchronized void reiniciarJogo() throws RemoteException {
        tabuleiro = new int[LINHAS][COLUNAS];
        jogadorAtual = 1;
        vencedor = 0;
    }

    private void trocarJogador() {
        jogadorAtual = jogadorAtual == 1 ? 2 : 1;
    }

    // Verifica vitória nas quatro direções principais.
    private boolean verificarVitoria(int linha, int coluna, int jogador) {
        return verificarDirecao(linha, coluna, jogador, 0, 1)   // Horizontal
            || verificarDirecao(linha, coluna, jogador, 1, 0)   // Vertical
            || verificarDirecao(linha, coluna, jogador, 1, 1)   // Diagonal principal
            || verificarDirecao(linha, coluna, jogador, 1, -1); // Diagonal secundária
    }

    // Soma as peças iguais nos dois sentidos de uma direção.
    private boolean verificarDirecao(int linha, int coluna, int jogador, int direcaoLinha, int direcaoColuna) {
        int quantidade = 1;

        quantidade += contarPecas(linha, coluna, jogador, direcaoLinha, direcaoColuna);
        quantidade += contarPecas(linha, coluna, jogador, -direcaoLinha, -direcaoColuna);

        return quantidade >= 4;
    }

    // Conta peças iguais seguidas em uma direção.
    private int contarPecas(int linha, int coluna, int jogador, int direcaoLinha, int direcaoColuna) {
        int quantidade = 0;

        int l = linha + direcaoLinha;
        int c = coluna + direcaoColuna;

        while (l >= 0 && l < LINHAS && c >= 0 && c < COLUNAS && tabuleiro[l][c] == jogador) {
            quantidade++;
            l += direcaoLinha;
            c += direcaoColuna;
        }

        return quantidade;
    }
}
