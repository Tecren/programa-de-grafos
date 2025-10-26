import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;

public class Main {
    private static final String BASE_DIR = "C:/Teste";
    private static final String CONFIG_DIR = BASE_DIR + "/Configuracao";
    private static final String CONFIG_FILE = CONFIG_DIR + "/config.txt";
    private static final String PRIMEIRA_VEZ_FILE = CONFIG_DIR + "/primeira_vez.txt";
    private static TelaVisivel telaVisivel;

    public static void main(String[] args) {
        System.out.println("Iniciando o programa de rotas");

        try {
            Files.createDirectories(Paths.get(CONFIG_DIR));
        } catch (IOException e) {
            System.err.println("Erro ao criar diretórios base: " + e.getMessage());
            return;
        }

        Configuracao configuracao;
        try {
            configuracao = new Configuracao(CONFIG_FILE);
            configuracao.criarDiretorios();
        } catch (IOException e) {
            System.err.println("Erro ao carregar configurações ou criar diretórios: " + e.getMessage());
            return;
        }

        boolean primeiraVez = !Files.exists(Paths.get(PRIMEIRA_VEZ_FILE));
        if (System.console() != null ){
            Thread entradaThread = new Thread(() -> {
                Scanner scanner = new Scanner(System.in);
                while (true) {
                    String command = scanner.nextLine().trim().toLowerCase();
                    if (command.equals("sair")) {
                        System.out.println("\nFechando");
                        System.exit(0);
                    }
                }
            });
            entradaThread.setDaemon(true);
            entradaThread.start();
        }
        
        SwingUtilities.invokeLater(() -> {
            if (primeiraVez) {
                TelaConfiguracao tela = new TelaConfiguracao(configuracao);
                tela.setVisible(true);
                try {
                    Files.writeString(Paths.get(PRIMEIRA_VEZ_FILE), "ja_executado", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                } catch (IOException ignored) {
                }
            } else {
                TelaVisivel tela = new TelaVisivel(configuracao);
                telaVisivel = tela;
                tela.setVisible(true);

                MonitorDePastas monitor = MonitorDePastas.getInstance(CONFIG_FILE);
                monitor.setOnProcessado((origem, destino, distancia) -> {
                    if (telaVisivel != null) {
                        SwingUtilities.invokeLater(() -> telaVisivel.adicionarRotaProcessada(origem, destino, distancia));
                    }
                });
                if (configuracao.isRotaAutomatica()) {
                    monitor.iniciar();
                } else {
                    monitor.parar();
                }
            }
        });
    }

    public static void registrarTelaVisivel(TelaVisivel tela) {
        telaVisivel = tela;

        try {
            MonitorDePastas monitor = MonitorDePastas.getInstance(CONFIG_FILE);
            monitor.setOnProcessado((origem, destino, distancia) -> {
                SwingUtilities.invokeLater(() -> {
                    if (telaVisivel != null) {
                        try {
                            telaVisivel.adicionarRotaProcessada(origem, destino, distancia);
                        } catch (Exception ignored) {}
                    }
                });
            });
        } catch (Exception e) {
            System.err.println("Erro ao registrar callback do monitor: " + e.getMessage());
        }
    }

    public static String getCaminhoConfig() {
        return CONFIG_FILE;
    }
}
