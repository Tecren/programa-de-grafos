import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MonitorDePastas {

    private static MonitorDePastas INSTANCIA;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> tarefa;

    private final String caminhoConfig;
    private Consumer<String> onLog;
    private ProcessadoCallback onProcessado;

    @FunctionalInterface
    public interface ProcessadoCallback {
        void onProcessado(String origem, String destino, int distancia);
    }

    public MonitorDePastas(String caminhoConfig) {
        this.caminhoConfig = caminhoConfig;
        this.onLog = s -> {};
        this.onProcessado = (o, d, dist) -> {};
    }

    public static synchronized MonitorDePastas getInstance(String caminhoConfig) {
        if (INSTANCIA == null) {
            INSTANCIA = new MonitorDePastas(caminhoConfig);
        }
        return INSTANCIA;
    }

    public void setOnLog(Consumer<String> onLog) {
        this.onLog = (onLog != null ? onLog : s -> {});
    }

    public void setOnProcessado(ProcessadoCallback onProcessado) {
        this.onProcessado = (onProcessado != null ? onProcessado : (o, d, dist) -> {});
    }

    public synchronized void iniciar() {
        if (tarefa != null && !tarefa.isCancelled()) return;
        tarefa = scheduler.scheduleWithFixedDelay(this::executarVarredura, 0, 10, TimeUnit.SECONDS);
        log("Monitoramento de pastas iniciado (a cada 10s).");
    }

    public synchronized void parar() {
        if (tarefa != null) {
            tarefa.cancel(false);
            tarefa = null;
            log("Monitoramento de pastas parado.");
        }
    }

    private void executarVarredura() {
        try {
            Configuracao cfg = new Configuracao(caminhoConfig);
            String baseDir = cfg.getBaseDirPath();
            String processadoDirPath = cfg.getProcessadoDirPath();
            String naoProcessadoDirPath = cfg.getNaoProcessadoDirPath();

            Path testDirPath = Paths.get(baseDir);
            if (!Files.exists(testDirPath)) {
                Files.createDirectories(testDirPath);
            }

            List<Path> rotaFiles;
            try (Stream<Path> walk = Files.walk(testDirPath)) {
                rotaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().matches("rota\\d{2}\\.txt"))
                    .filter(p -> !isFileInDirectory(p, processadoDirPath))
                    .filter(p -> !isFileInDirectory(p, naoProcessadoDirPath))
                    .collect(Collectors.toList());
            }

            if (!rotaFiles.isEmpty()) {
                log("Novos arquivos encontrados para processamento:");
                for (Path rotaFile : rotaFiles) {
                    log("-> " + rotaFile.getFileName());
                    LeitorDeArquivos leitor = new LeitorDeArquivos(
                        rotaFile.toString(),
                        processadoDirPath,
                        naoProcessadoDirPath
                    );

                    Map<String, Map<String, Integer>> grafo = null;
                    try {
                        grafo = leitor.construirGrafo();
                    } catch (Exception e) {
                        log("Erro ao construir grafo para " + rotaFile.getFileName() + " : " + e.getMessage());
                        try {
                            leitor.processFile();
                        } catch (Exception inner) {
                            log("Erro ao executar processFile() após falha de construção do grafo: " + inner.toString());
                        }
                        continue;
                    }

                    boolean ok;
                    try {
                        ok = leitor.processFile();
                    } catch (Exception e) {
                        log("Erro ao validar/processar arquivo " + rotaFile.getFileName() + " : " + e.toString());
                        continue;
                    }

                    if (ok) {
                        log("Arquivo processado com sucesso: " + rotaFile.getFileName());
                        processarTodosCaminhos(grafo);
                    }
                }
            }
        } catch (Exception e) {
            log("Erro durante o monitoramento: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private boolean isFileInDirectory(Path filePath, String directoryPath) {
        return filePath.getParent() != null && filePath.getParent().toString().equalsIgnoreCase(directoryPath);
    }

    private void processarTodosCaminhos(Map<String, Map<String, Integer>> grafo) {
        try {
            Dijkstra dijkstra = new Dijkstra();
            List<String> nos = new ArrayList<>(grafo.keySet());
            Collections.sort(nos);
            for (int i = 0; i < nos.size(); i++) {
                for (int j = i + 1; j < nos.size(); j++) {
                    String origem = nos.get(i);
                    String destino = nos.get(j);

                    ResultadoCaminho resultado = dijkstra.calcularMenorCaminho(grafo, origem, destino);
                    if (resultado.encontrado()) {
                        try {
                            onProcessado.onProcessado(origem, destino, resultado.distanciaTotal());
                        } catch (Exception e) {
                            log("Erro ao chamar callback onProcessado: " + e.toString());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log("Erro ao processar caminhos: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private void log(String msg) {
        System.out.println(msg);
        try { onLog.accept(msg); } catch (Exception ignored) {}
    }
}
