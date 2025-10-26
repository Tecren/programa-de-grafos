import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class LeitorDeArquivos {

    private final String filePath;
    private final String processadoDirPath;
    private final String naoProcessadoDirPath;

    private int headerNN;
    private long headerSP;
    private final List<String> resumoConexoes;
    private final List<String> resumoPesos;
    private int trailerRC;
    private int trailerRP;
    private long trailerP;

    public LeitorDeArquivos(String filePath, String processadoDirPath, String naoProcessadoDirPath) {
        this.filePath = filePath;
        this.processadoDirPath = processadoDirPath;
        this.naoProcessadoDirPath = naoProcessadoDirPath;
        this.resumoConexoes = new ArrayList<>();
        this.resumoPesos = new ArrayList<>();
    }

    public boolean processFile() {
        try {
            readFile();
            validateFileContent();
            moveFile(processadoDirPath);
            System.out.println("Arquivo " + Paths.get(filePath).getFileName() + " processado com sucesso e movido para " + processadoDirPath);
            return true;
        } catch (Exception e) {
            System.err.println("Erro ao processar arquivo " + Paths.get(filePath).getFileName() + ": " + e.getMessage());
            try {
                moveFile(naoProcessadoDirPath);
                System.out.println("Arquivo " + Paths.get(filePath).getFileName() + " movido para " + naoProcessadoDirPath);
            } catch (IOException moveEx) {
                System.err.println("Erro ao mover arquivo para nao processados: " + moveEx.getMessage());
            }
            return false;
        }
    }

    private void readFile() throws IOException {

        resumoConexoes.clear();
        resumoPesos.clear();

        List<String> lines = Files.readAllLines(Paths.get(filePath));
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Arquivo esta vazio");
        }

        String headerLine = lines.get(0).trim();
        Pattern headerPattern = Pattern.compile("^00(\\d{2})(\\d{5})$");
        Matcher headerMatcher = headerPattern.matcher(headerLine);

        if (!headerMatcher.matches()) {
            throw new IllegalArgumentException("Header invalido");
        }

        headerNN = Integer.parseInt(headerMatcher.group(1));
        headerSP = Long.parseLong(headerMatcher.group(2));

        int currentLineIndex = 1;

        while (currentLineIndex < lines.size() && lines.get(currentLineIndex).startsWith("01")) {
            String line = lines.get(currentLineIndex).trim();
            Pattern conexaoPattern = Pattern.compile("^01([A-Z0-9]{1,2})=([A-Z0-9]{1,2})$");
            Matcher conexaoMatcher = conexaoPattern.matcher(line);
            if (!conexaoMatcher.matches()) {
                throw new IllegalArgumentException("Formato do RESUMO DE CONEXOES invalido: " + line);
            }
            resumoConexoes.add(line);
            currentLineIndex++;
        }

        while (currentLineIndex < lines.size() && lines.get(currentLineIndex).startsWith("02")) {
            String line = lines.get(currentLineIndex).trim();
            Pattern pesoPattern = Pattern.compile("^02([A-Z0-9]{1,2});([A-Z0-9]{1,2})=(\\d{1,4})$");
            Matcher pesoMatcher = pesoPattern.matcher(line);
            if (!pesoMatcher.matches()) {
                throw new IllegalArgumentException("Formato do RESUMO DOS PESOS invalido: " + line);
            }
            resumoPesos.add(line);
            currentLineIndex++;
        }

        if (currentLineIndex >= lines.size()) {
            throw new IllegalArgumentException("TRAILER ausente");
        }

        String trailerLine = lines.get(currentLineIndex).trim();
        Pattern trailerPattern = Pattern.compile("^09RC=(\\d{1,2});RP=(\\d{1,2});(\\d{4})$");
        Matcher trailerMatcher = trailerPattern.matcher(trailerLine);
        if (!trailerMatcher.matches()) {
            throw new IllegalArgumentException("TRAILER invalido: " + trailerLine);
        }

        trailerRC = Integer.parseInt(trailerMatcher.group(1));
        trailerRP = Integer.parseInt(trailerMatcher.group(2));
        trailerP = Long.parseLong(trailerMatcher.group(3));
    }

    private void validateFileContent() {
        Set<String> uniqueNodes = new HashSet<>();
        for (String conexaoLine : resumoConexoes) {
            Matcher conexaoMatcher = Pattern.compile("^01([A-Z0-9]{1,2})=([A-Z0-9]{1,2})$").matcher(conexaoLine);
            if (conexaoMatcher.matches()) {
                uniqueNodes.add(conexaoMatcher.group(1));
                uniqueNodes.add(conexaoMatcher.group(2));
            }
        }

        if (uniqueNodes.size() != headerNN) {
            throw new IllegalArgumentException(
                "Numero total de nós invalido | HEADER = " + headerNN + " - Encontrados = " + uniqueNodes.size() + " |"
            );
        }

        long somaDosPesos = 0;
        for (String pesoLine : resumoPesos) {
            Matcher pesoMatcher = Pattern.compile("^02([A-Z0-9]{1,2});([A-Z0-9]{1,2})=(\\d{1,4})$").matcher(pesoLine);
            if (pesoMatcher.matches()) {
                somaDosPesos += Long.parseLong(pesoMatcher.group(3));
            }
        }

        if (headerSP != somaDosPesos) {
            throw new IllegalArgumentException(
                "Soma dos pesos errada | HEADER = " + headerSP + " - Soma = " + somaDosPesos + " |"
            );
        }

        if (trailerRC != resumoConexoes.size()) {
            throw new IllegalArgumentException(
                "Numero de linhas do RESUMO DE CONEXOES no TRAILER nao fecha | TRAILER = " + trailerRC + " - Encontrados = " + resumoConexoes.size() + " |"
            );
        }

        if (trailerRP != resumoPesos.size()) {
            throw new IllegalArgumentException(
                "Numero de linhas do RESUMO DOS PESOS no TRAILER nao fecha | TRAILER = " + trailerRP + " - Encontrados = " + resumoPesos.size() + " |"
            );
        }

        if (trailerP != somaDosPesos) {
            throw new IllegalArgumentException(
                "Soma dos pesos no TRAILER nao fecha | TRAILER = " + trailerP + " - HEADER = " + somaDosPesos + " |"
            );
        }
    }

    private void moveFile(String destinationDirPath) throws IOException {
        Path sourcePath = Paths.get(filePath);
        Path destinationDir = Paths.get(destinationDirPath);
        Files.createDirectories(destinationDir);
        Path destinationPath = destinationDir.resolve(sourcePath.getFileName());
        Files.move(sourcePath, destinationPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    public Map<String, Map<String, Integer>> construirGrafo() throws IOException {
        readFile();
        validateFileContent();

        Map<String, Map<String, Integer>> grafo = new HashMap<>();
        for (String conexaoLine : resumoConexoes) {
            Matcher m = Pattern.compile("^01([A-Z0-9]{1,2})=([A-Z0-9]{1,2})$").matcher(conexaoLine);
            if (m.matches()) {
                String a = m.group(1);
                String b = m.group(2);
                grafo.computeIfAbsent(a, k -> new HashMap<>());
                grafo.computeIfAbsent(b, k -> new HashMap<>());
            }
        }

        for (String pesoLine : resumoPesos) {
            Matcher m = Pattern.compile("^02([A-Z0-9]{1,2});([A-Z0-9]{1,2})=(\\d{1,4})$").matcher(pesoLine);
            if (m.matches()) {
                String a = m.group(1);
                String b = m.group(2);
                int peso = Integer.parseInt(m.group(3));
                grafo.computeIfAbsent(a, k -> new HashMap<>()).put(b, peso);
                grafo.computeIfAbsent(b, k -> new HashMap<>()).put(a, peso);
            }
        }
        return grafo;
    }
}
