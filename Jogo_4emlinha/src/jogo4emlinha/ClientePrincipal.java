package jogo4emlinha;

import java.rmi.Naming;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Classe principal do cliente.
// Ela conecta no servidor e abre a tela do jogo.
public class ClientePrincipal {

    public static void main(String[] args) {
        try {
            ServicoJogo servicoJogo = (ServicoJogo) Naming.lookup("rmi://localhost:1099/QuatroEmLinha");

            int numeroJogador = servicoJogo.registrarJogador();

            if (numeroJogador == -1) {
                JOptionPane.showMessageDialog(null, "O jogo já possui dois jogadores conectados.");
                return;
            }

            SwingUtilities.invokeLater(() -> {
                TelaCliente tela = new TelaCliente(servicoJogo, numeroJogador);
                tela.setVisible(true);
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao conectar ao servidor RMI.");
            e.printStackTrace();
        }
    }
}