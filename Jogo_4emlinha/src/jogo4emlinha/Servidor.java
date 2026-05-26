package jogo4emlinha;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

// Classe responsável por iniciar o servidor RMI.
public class Servidor {

    public static void main(String[] args) {
        try {
            // Cria o registro RMI na porta padrão 1099.
            LocateRegistry.createRegistry(1099);

            ServicoJogo servicoJogo = new ServicoJogoImpl();

            // Publica o objeto remoto com o nome QuatroEmLinha.
            Naming.rebind("rmi://localhost:1099/QuatroEmLinha", servicoJogo);

            System.out.println("Servidor RMI iniciado com sucesso.");
            System.out.println("Aguardando jogadores...");

        } catch (Exception e) {
            System.out.println("Erro ao iniciar o servidor:");
            e.printStackTrace();
        }
    }
}