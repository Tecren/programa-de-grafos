import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Configuracao {

    private Map<String, String> configMap;
    private final String configFilePath;

    public Configuracao(String configFilePath) throws IOException {
        this.configFilePath = configFilePath;
        this.configMap = new HashMap<>();
        verificarOuCriarConfig();
    }

    private void verificarOuCriarConfig() throws IOException {
        Path path = Paths.get(configFilePath);

        if (!Files.exists(path)) {
            criarArquivoPadrao(path);
            System.out.println("Arquivo config.txt criado em: " + path);
        }

        if (Files.size(path) == 0) {
            System.out.println("Arquivo config.txt está vazio - Necessário preencher");
            criarArquivoPadrao(path);
        }

        boolean precisaRecriar = false;
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;

                if (!line.contains("=")) {
                    System.out.println("Linha errada - sem '=' : " + line);
                    precisaRecriar = true;
                    continue;
                }

                String[] parts = line.split("=", 2);
                String key = parts[0].trim();
                String value = parts[1].trim();

                if (value.isEmpty()) {
                    precisaRecriar = true;
                } else {
                    configMap.put(key, value);
                }
            }
        }

        if (!configMap.containsKey("Processado") || !configMap.containsKey("NaoProcessado")) {
            System.out.println("Arquivo config.txt incompleto ou errado - Necessario a recriacao");
            precisaRecriar = true;
        }

        configMap.putIfAbsent("Base", "C:\\Teste");
        configMap.putIfAbsent("RotaAutomatica", "false");

        if (precisaRecriar) {
            criarArquivoPadrao(path);
            configMap.clear();
            carregarConfig(path);
        }
    }

    private void carregarConfig(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    String key = parts[0].trim();
                    String value = parts[1].trim();
                    configMap.put(key, value);
                }
            }
        }
    }

    private void criarArquivoPadrao(Path path) throws IOException {
        Path parentDir = path.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }

        String conteudo = """
            Base=C:\\Teste
            Processado=C:\\Teste\\Processado
            NaoProcessado=C:\\Teste\\NaoProcessado
            RotaAutomatica=false
            """;

        Files.writeString(path, conteudo, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public String getProcessadoDirPath() {
        return configMap.get("Processado");
    }

    public String getNaoProcessadoDirPath() {
        return configMap.get("NaoProcessado");
    }

    public String getBaseDirPath() {
        return configMap.getOrDefault("Base", "C:\\Teste");
    }

    public boolean isRotaAutomatica() {
        return Boolean.parseBoolean(configMap.getOrDefault("RotaAutomatica", "false"));
    }

    public void setBaseDirPath(String base) {
        if (base != null && !base.isBlank()) {
            configMap.put("Base", base);
        }
    }

    public void setProcessadoDirPath(String processado) {
        if (processado != null && !processado.isBlank()) {
            configMap.put("Processado", processado);
        }
    }

    public void setNaoProcessadoDirPath(String naoProcessado) {
        if (naoProcessado != null && !naoProcessado.isBlank()) {
            configMap.put("NaoProcessado", naoProcessado);
        }
    }

    public void setRotaAutomatica(boolean valor) {
        configMap.put("RotaAutomatica", Boolean.toString(valor));
    }

    public void salvar() throws IOException {
        Path path = Paths.get(configFilePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("Base=" + getBaseDirPath() + "\n");
            writer.write("Processado=" + getProcessadoDirPath() + "\n");
            writer.write("NaoProcessado=" + getNaoProcessadoDirPath() + "\n");
            writer.write("RotaAutomatica=" + isRotaAutomatica() + "\n");
        }
    }

    public void criarDiretorios() throws IOException {
        Path basePath = Paths.get(getBaseDirPath());
        if (!Files.exists(basePath)) {
            Files.createDirectories(basePath);
            System.out.println("Diretorio criado: " + basePath);
        }

        Path processadoPath = Paths.get(getProcessadoDirPath());
        Path naoProcessadodPath = Paths.get(getNaoProcessadoDirPath());

        if (!Files.exists(processadoPath)) {
            Files.createDirectories(processadoPath);
            System.out.println("Diretorio criado: " + processadoPath);
        }
        if (!Files.exists(naoProcessadodPath)) {
            Files.createDirectories(naoProcessadodPath);
            System.out.println("Diretorio criado: " + naoProcessadodPath);
        }
    }
}
