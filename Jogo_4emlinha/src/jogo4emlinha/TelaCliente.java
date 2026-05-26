package jogo4emlinha;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.rmi.RemoteException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class TelaCliente extends JFrame {

    private static final long serialVersionUID = 1L;

    private ServicoJogo servicoJogo;
    private int numeroJogador;

    private JLabel textoStatus;
    private PainelTabuleiro painelTabuleiro;
    private JButton[] botoesColuna;

    private final Color FUNDO_MADEIRA = new Color(222, 176, 105);
    private final Color MARROM_TEXTO = new Color(80, 45, 20);
    private final Color MARROM_BOTAO = new Color(95, 55, 25);
    private final Color AZUL_ESCURO = new Color(0, 65, 150);

    public TelaCliente(ServicoJogo servicoJogo, int numeroJogador) {
        this.servicoJogo = servicoJogo;
        this.numeroJogador = numeroJogador;

        setTitle("4 em Linha - Jogador " + numeroJogador);
        setSize(760, 730);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel fundo = new JPanel(new BorderLayout());
        fundo.setBackground(FUNDO_MADEIRA);
        fundo.setBorder(BorderFactory.createEmptyBorder(22, 35, 22, 35));

        fundo.add(criarPainelSuperior(), BorderLayout.NORTH);
        fundo.add(criarAreaCentral(), BorderLayout.CENTER);
        fundo.add(criarPainelInferior(), BorderLayout.SOUTH);

        setContentPane(fundo);

        iniciarAtualizacaoAutomatica();
        atualizarTela();
    }

    private JPanel criarPainelSuperior() {
        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setOpaque(false);

        JLabel titulo = new JLabel("4 EM LINHA", JLabel.CENTER);
        titulo.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 34));
        titulo.setForeground(MARROM_TEXTO);

        textoStatus = new JLabel("Você é o jogador " + numeroJogador, JLabel.CENTER);
        textoStatus.setFont(new Font("Trebuchet MS", Font.BOLD, 18));
        textoStatus.setForeground(new Color(90, 55, 25));
        textoStatus.setBorder(BorderFactory.createEmptyBorder(5, 0, 12, 0));

        painelSuperior.add(titulo, BorderLayout.NORTH);
        painelSuperior.add(textoStatus, BorderLayout.SOUTH);

        return painelSuperior;
    }

    private JPanel criarAreaCentral() {
        JPanel areaCentral = new JPanel(new BorderLayout());
        areaCentral.setOpaque(false);

        JPanel painelBotoes = new JPanel(new GridLayout(1, 7, 10, 0));
        painelBotoes.setOpaque(false);
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(0, 28, 10, 28));

        botoesColuna = new JButton[7];

        for (int i = 0; i < 7; i++) {
            final int coluna = i;

            JButton botao = new JButton("▼");
            botao.setFont(new Font("Tahoma", Font.BOLD, 20));
            botao.setForeground(Color.WHITE);
            botao.setBackground(AZUL_ESCURO);
            botao.setFocusPainted(false);
            botao.setBorderPainted(false);
            botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

            botao.addActionListener(e -> jogar(coluna));

            botoesColuna[i] = botao;
            painelBotoes.add(botao);
        }

        painelTabuleiro = new PainelTabuleiro();
        painelTabuleiro.setPreferredSize(new Dimension(670, 500));

        areaCentral.add(painelBotoes, BorderLayout.NORTH);
        areaCentral.add(painelTabuleiro, BorderLayout.CENTER);

        return areaCentral;
    }

    private JPanel criarPainelInferior() {
        JPanel painelInferior = new JPanel();
        painelInferior.setOpaque(false);
        painelInferior.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        JButton botaoReiniciar = new JButton("Reiniciar jogo");
        botaoReiniciar.setFont(new Font("Trebuchet MS", Font.BOLD, 16));
        botaoReiniciar.setForeground(Color.WHITE);
        botaoReiniciar.setBackground(MARROM_BOTAO);
        botaoReiniciar.setFocusPainted(false);
        botaoReiniciar.setBorderPainted(false);
        botaoReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoReiniciar.setPreferredSize(new Dimension(180, 42));

        botaoReiniciar.addActionListener(e -> reiniciarJogo());

        painelInferior.add(botaoReiniciar);

        return painelInferior;
    }

    private void jogar(int coluna) {
        try {
            boolean jogadaValida = servicoJogo.jogarPeca(coluna, numeroJogador);

            if (!jogadaValida) {
                JOptionPane.showMessageDialog(
                        this,
                        "Jogada inválida. Verifique se é sua vez ou se a coluna está cheia."
                );
            }

            atualizarTela();

        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Erro de comunicação com o servidor.");
            e.printStackTrace();
        }
    }

    private void reiniciarJogo() {
        try {
            servicoJogo.reiniciarJogo();
            atualizarTela();
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, "Erro ao reiniciar o jogo.");
            e.printStackTrace();
        }
    }

    private void iniciarAtualizacaoAutomatica() {
        Timer timer = new Timer(1000, e -> atualizarTela());
        timer.start();
    }

    private void atualizarTela() {
        try {
            String nomeJogador;

            if (numeroJogador == 1) {
                nomeJogador = "Vermelho";
            } else {
                nomeJogador = "Amarelo";
            }

            textoStatus.setText("Você é o jogador " + nomeJogador + " | " + servicoJogo.obterMensagem());

            int jogadorAtual = servicoJogo.obterJogadorAtual();
            int vencedor = servicoJogo.obterVencedor();

            boolean minhaVez = jogadorAtual == numeroJogador && vencedor == 0;

            for (JButton botao : botoesColuna) {
                botao.setEnabled(minhaVez);
            }

            painelTabuleiro.setTabuleiro(servicoJogo.obterTabuleiro());
            painelTabuleiro.setVencedor(vencedor);
            painelTabuleiro.repaint();

        } catch (RemoteException e) {
            textoStatus.setText("Erro de conexão com o servidor.");
            e.printStackTrace();
        }
    }

    private static class PainelTabuleiro extends JPanel {

        private static final long serialVersionUID = 1L;

        private final int LINHAS = 6;
        private final int COLUNAS = 7;

        private int[][] tabuleiro = new int[LINHAS][COLUNAS];
        private int vencedor = 0;

        private final Color AZUL_TABULEIRO = new Color(0, 102, 204);
        private final Color AZUL_CLARO = new Color(0, 125, 245);
        private final Color AZUL_BORDA = new Color(0, 55, 130);
        private final Color BURACO = new Color(0, 78, 160);
        private final Color VERMELHO = new Color(230, 20, 20);
        private final Color AMARELO = new Color(245, 230, 0);

        public PainelTabuleiro() {
            setOpaque(false);
        }

        public void setTabuleiro(int[][] tabuleiro) {
            this.tabuleiro = tabuleiro;
        }

        public void setVencedor(int vencedor) {
            this.vencedor = vencedor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int larguraTabuleiro = 630;
            int alturaTabuleiro = 430;

            int inicioX = (getWidth() - larguraTabuleiro) / 2;
            int inicioY = 10;

            desenharFundoTabuleiro(g2, inicioX, inicioY, larguraTabuleiro, alturaTabuleiro);
            desenharCelulas(g2, inicioX, inicioY, larguraTabuleiro, alturaTabuleiro);
        }

        private void desenharFundoTabuleiro(Graphics2D g2, int x, int y, int largura, int altura) {
            g2.setColor(new Color(0, 0, 0, 60));
            g2.fillRoundRect(x + 8, y + 10, largura, altura, 28, 28);

            GradientPaint gradiente = new GradientPaint(
                    x, y, AZUL_CLARO,
                    x, y + altura, AZUL_TABULEIRO
            );

            g2.setPaint(gradiente);
            g2.fillRoundRect(x, y, largura, altura, 28, 28);

            g2.setColor(AZUL_BORDA);
            g2.setStroke(new BasicStroke(4));
            g2.drawRoundRect(x, y, largura, altura, 28, 28);
        }

        private void desenharCelulas(Graphics2D g2, int inicioX, int inicioY, int largura, int altura) {
            int espacamentoX = largura / COLUNAS;
            int espacamentoY = altura / LINHAS;

            int diametro = 52;

            boolean[][] celulasVencedoras = encontrarCelulasVencedoras();

            for (int linha = 0; linha < LINHAS; linha++) {
                for (int coluna = 0; coluna < COLUNAS; coluna++) {

                    int centroX = inicioX + coluna * espacamentoX + espacamentoX / 2;
                    int centroY = inicioY + linha * espacamentoY + espacamentoY / 2;

                    int x = centroX - diametro / 2;
                    int y = centroY - diametro / 2;

                    desenharBuraco(g2, x, y, diametro);

                    if (tabuleiro[linha][coluna] != 0) {
                        boolean vencedora = celulasVencedoras[linha][coluna];
                        desenharPeca(g2, x, y, diametro, tabuleiro[linha][coluna], vencedora);
                    }
                }
            }
        }

        private void desenharBuraco(Graphics2D g2, int x, int y, int diametro) {
            g2.setColor(new Color(0, 40, 100));
            g2.fillOval(x + 2, y + 4, diametro, diametro);

            g2.setColor(BURACO);
            g2.fillOval(x, y, diametro, diametro);

            g2.setColor(new Color(0, 45, 120));
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(x, y, diametro, diametro);
        }

        private void desenharPeca(Graphics2D g2, int x, int y, int diametro, int jogador, boolean vencedora) {
            Color corPeca = jogador == 1 ? VERMELHO : AMARELO;

            if (vencedora) {
                g2.setColor(new Color(255, 255, 180, 150));
                g2.setStroke(new BasicStroke(8));
                g2.drawOval(x - 4, y - 4, diametro + 8, diametro + 8);

                g2.setColor(new Color(255, 255, 255, 220));
                g2.setStroke(new BasicStroke(4));
                g2.drawOval(x, y, diametro, diametro);
            }

            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillOval(x + 3, y + 4, diametro - 2, diametro - 2);

            g2.setColor(corPeca);
            g2.fillOval(x + 2, y + 2, diametro - 4, diametro - 4);

            g2.setColor(new Color(255, 255, 255, 120));
            g2.fillOval(x + 13, y + 9, diametro / 3, diametro / 5);

            g2.setColor(new Color(0, 0, 0, 80));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x + 2, y + 2, diametro - 4, diametro - 4);
        }

        private boolean[][] encontrarCelulasVencedoras() {
            boolean[][] destaque = new boolean[LINHAS][COLUNAS];

            if (vencedor == 0) {
                return destaque;
            }

            for (int linha = 0; linha < LINHAS; linha++) {
                for (int coluna = 0; coluna < COLUNAS; coluna++) {
                    if (tabuleiro[linha][coluna] == vencedor) {
                        if (marcarSeVencedora(destaque, linha, coluna, 0, 1)) return destaque;
                        if (marcarSeVencedora(destaque, linha, coluna, 1, 0)) return destaque;
                        if (marcarSeVencedora(destaque, linha, coluna, 1, 1)) return destaque;
                        if (marcarSeVencedora(destaque, linha, coluna, 1, -1)) return destaque;
                    }
                }
            }

            return destaque;
        }

        private boolean marcarSeVencedora(boolean[][] destaque, int linha, int coluna, int dirLinha, int dirColuna) {
            int[][] posicoes = new int[4][2];

            for (int i = 0; i < 4; i++) {
                int novaLinha = linha + i * dirLinha;
                int novaColuna = coluna + i * dirColuna;

                if (novaLinha < 0 || novaLinha >= LINHAS || novaColuna < 0 || novaColuna >= COLUNAS) {
                    return false;
                }

                if (tabuleiro[novaLinha][novaColuna] != vencedor) {
                    return false;
                }

                posicoes[i][0] = novaLinha;
                posicoes[i][1] = novaColuna;
            }

            for (int i = 0; i < 4; i++) {
                destaque[posicoes[i][0]][posicoes[i][1]] = true;
            }

            return true;
        }
    }
}