package jogo4emlinha;


import java.rmi.Remote;
import java.rmi.RemoteException;

// Interface remota do jogo.
// Aqui ficam os métodos que o cliente pode chamar no servidor.
public interface ServicoJogo extends Remote {

    int registrarJogador() throws RemoteException;

    boolean jogarPeca(int coluna, int jogador) throws RemoteException;

    int[][] obterTabuleiro() throws RemoteException;

    int obterJogadorAtual() throws RemoteException;

    int obterVencedor() throws RemoteException;

    boolean tabuleiroCheio() throws RemoteException;

    String obterMensagem() throws RemoteException;

    void reiniciarJogo() throws RemoteException;
}