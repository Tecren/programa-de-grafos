import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.awt.Font;
import java.awt.Component;

public class TelaVisivel extends JFrame {

    private final Configuracao configuracao;
    private final JTextField rotaField;
    private final JTextField codigoOrigemField;
    private final JTextField cidadeOrigemField;
    private final JTextField codigoDestinoField;
    private final JTextField cidadeDestinoField;
    private final JTextField kmField;
    private final DefaultTableModel modeloRotas;
    private final DefaultTableModel modeloProcessadas;
    private final Map<String, String> mapaNoCidade;
    private final Map<String, String> mapaCidadeNo;

    public TelaVisivel(Configuracao configuracao) {
        this.configuracao = configuracao;
        this.mapaNoCidade = new HashMap<>();
        this.mapaCidadeNo = new HashMap<>();
        setTitle("Visivel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setMinimumSize(new Dimension(980, 640));

        setJMenuBar(criarMenuBar());

        rotaField = new JTextField(30);
        codigoOrigemField = new JTextField(8);
        cidadeOrigemField = new JTextField(17);
        codigoDestinoField = new JTextField(8);
        cidadeDestinoField = new JTextField(17);
        kmField = new JTextField(8);
        modeloRotas = new DefaultTableModel(new Object[]{"Codigo Origem", "Cidade Origem", "Codigo Destino", "Cidade Destino", "Distancia"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        modeloProcessadas = new DefaultTableModel(new Object[]{"Codigo Origem", "Codigo Destino", "Distancia"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };

        initComponentes();
        setLocationRelativeTo(null);
    }

    private JMenuBar criarMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu menu = new JMenu("Menu");
        JMenuItem irVisivel = new JMenuItem("Visivel");
        JMenuItem irConfig = new JMenuItem("Configuracao");
        JMenuItem sair = new JMenuItem("Sair");
        menu.add(irVisivel);
        menu.add(irConfig);
        menu.addSeparator();
        menu.add(sair);
        bar.add(menu);

        bar.add(Box.createHorizontalGlue());
        JLabel titulo = new JLabel("Visível");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bar.add(titulo);
        bar.add(Box.createHorizontalGlue());

        irVisivel.addActionListener(e -> {});
        irConfig.addActionListener(e -> {
            TelaConfiguracao conf = new TelaConfiguracao(configuracao);
            conf.setVisible(true);
            dispose();
        });
        sair.addActionListener(e -> System.exit(0));

        return bar;
    }

    private void initComponentes() {
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));

        java.util.function.Consumer<JPanel> centralizar = panel -> {
            panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        };

        JPanel linhaBuscar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        JLabel buscarLabel = new JLabel("Buscar:");
        JButton buscarButton = new JButton("Buscar");
        linhaBuscar.add(buscarLabel);
        linhaBuscar.add(rotaField);
        linhaBuscar.add(buscarButton);
        centralizar.accept(linhaBuscar);

        JPanel separador = new JPanel();
        separador.setPreferredSize(new Dimension(900, 15));
        centralizar.accept(separador);

        JPanel linhaOrigem = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        linhaOrigem.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        JLabel codOLabel = new JLabel("Código:");
        JLabel cidOLabel = new JLabel("Cidade:");
        JLabel origemTag = new JLabel("(ORIGEM)");
        codigoOrigemField.setPreferredSize(new Dimension(80, 24));
        cidadeOrigemField.setPreferredSize(new Dimension(180, 24));
        linhaOrigem.add(codOLabel);
        linhaOrigem.add(codigoOrigemField);
        linhaOrigem.add(cidOLabel);
        linhaOrigem.add(cidadeOrigemField);
        linhaOrigem.add(origemTag);
        centralizar.accept(linhaOrigem);

        JPanel linhaDestino = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        linhaDestino.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 2));
        JLabel codDLabel = new JLabel("Código:");
        JLabel cidDLabel = new JLabel("Cidade:");
        JLabel destinoTag = new JLabel("(DESTINO)");
        codigoDestinoField.setPreferredSize(new Dimension(80, 24));
        cidadeDestinoField.setPreferredSize(new Dimension(180, 24));
        linhaDestino.add(codDLabel);
        linhaDestino.add(codigoDestinoField);
        linhaDestino.add(cidDLabel);
        linhaDestino.add(cidadeDestinoField);
        linhaDestino.add(destinoTag);
        centralizar.accept(linhaDestino);

        JPanel linhaKM = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        linhaKM.setBorder(BorderFactory.createEmptyBorder(0, 255, 0, 0));
        JLabel kmLabel = new JLabel("KM:");
        kmField.setPreferredSize(new Dimension(80, 24));
        linhaKM.add(kmLabel);
        linhaKM.add(kmField);

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton addButton = new JButton("+");
        addButton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        addButton.setPreferredSize(new Dimension(50, 32));
        addPanel.add(addButton);
        centralizar.accept(addPanel);

        topo.add(linhaBuscar);
        topo.add(separador);
        topo.add(linhaOrigem);
        topo.add(linhaDestino);
        topo.add(linhaKM);
        topo.add(addPanel);

        JTable tabelaRotas = new JTable(modeloRotas);
        configurarCentralizacao(tabelaRotas);
        JScrollPane scrollRotas = new JScrollPane(tabelaRotas);
        scrollRotas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo1 = new JLabel("Entradas Manuais");
        titulo1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton processarButton = new JButton("Processar");
        JButton salvarButton = new JButton("Salvar");
        Dimension botTam = new Dimension(120, 32);
        salvarButton.setPreferredSize(botTam);
        processarButton.setPreferredSize(botTam);
        JPanel botoesTabela1 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        botoesTabela1.add(processarButton);
        botoesTabela1.add(salvarButton);

        JTable tabelaProcessadas = new JTable(modeloProcessadas);
        configurarCentralizacao(tabelaProcessadas);
        JScrollPane scrollProcessadas = new JScrollPane(tabelaProcessadas);
        scrollProcessadas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo2 = new JLabel("Processamento Automático");
        titulo2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo2.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(Box.createVerticalStrut(5));
        centro.add(titulo1);
        centro.add(scrollRotas);
        centro.add(botoesTabela1);
        centro.add(Box.createVerticalStrut(8));
        centro.add(titulo2);
        centro.add(scrollProcessadas);

        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        getContentPane().add(raiz);

        buscarButton.addActionListener(e -> processarArquivoRota());
        addButton.addActionListener(e -> adicionarLinha());
        processarButton.addActionListener(e -> processarGrafoManual());
        salvarButton.addActionListener(e -> salvarGrafoManual());
    }


    private void configurarCentralizacao(JTable tabela) {
        tabela.setRowHeight(26);
        tabela.setFillsViewportHeight(true);
        DefaultTableCellRenderer central = new DefaultTableCellRenderer();
        central.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.setDefaultRenderer(Object.class, central);
        JTableHeader header = tabela.getTableHeader();
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void processarArquivoRota() {
        String caminho = rotaField.getText().trim();
        if (caminho.isEmpty()) {
            File base = new File(configuracao.getBaseDirPath());
            JFileChooser chooser = new JFileChooser(base);
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int r = chooser.showOpenDialog(this);
            if (r == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
                caminho = chooser.getSelectedFile().getAbsolutePath();
                rotaField.setText(caminho);
            } else {
                return;
            }
        }

        LeitorDeArquivos leitor = new LeitorDeArquivos(caminho, configuracao.getProcessadoDirPath(), configuracao.getNaoProcessadoDirPath());
        Map<String, Map<String, Integer>> grafo;
        try {
            grafo = leitor.construirGrafo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Arquivo inválido: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        modeloProcessadas.setRowCount(0);

        List<String> nos = new ArrayList<>(grafo.keySet());
        Collections.sort(nos);
        Dijkstra d = new Dijkstra();
        for (int i = 0; i < nos.size(); i++) {
            for (int j = i + 1; j < nos.size(); j++) {
                String a = nos.get(i);
                String b = nos.get(j);
                ResultadoCaminho rc = d.calcularMenorCaminho(grafo, a, b);
                if (rc.encontrado()) {
                    modeloProcessadas.addRow(new Object[]{a, b, rc.distanciaTotal()});
                }
            }
        }

        JOptionPane.showMessageDialog(this, "Arquivo processado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    private void adicionarLinha() {
        String codOrigem = codigoOrigemField.getText().trim().toUpperCase();
        String cidOrigem = cidadeOrigemField.getText().trim();
        String codDestino = codigoDestinoField.getText().trim().toUpperCase();
        String cidDestino = cidadeDestinoField.getText().trim();
        String kmTexto = kmField.getText().trim();

        if (codOrigem.isEmpty() || cidOrigem.isEmpty() || codDestino.isEmpty() || cidDestino.isEmpty() || kmTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos os campos devem ser preenchidos!", "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int km;
        try {
            km = Integer.parseInt(kmTexto);
            if (km <= 0) {
                JOptionPane.showMessageDialog(this, "O valor de KM deve ser um número positivo!", "Erro de Validação", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "O valor de KM deve ser um número válido!", "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (mapaNoCidade.containsKey(codOrigem) && !mapaNoCidade.get(codOrigem).equals(cidOrigem)) {
            JOptionPane.showMessageDialog(this, 
                "O código '" + codOrigem + "' já está associado à cidade '" + mapaNoCidade.get(codOrigem) + "'!", 
                "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (mapaNoCidade.containsKey(codDestino) && !mapaNoCidade.get(codDestino).equals(cidDestino)) {
            JOptionPane.showMessageDialog(this, 
                "O código '" + codDestino + "' já está associado à cidade '" + mapaNoCidade.get(codDestino) + "'!", 
                "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (mapaCidadeNo.containsKey(cidOrigem) && !mapaCidadeNo.get(cidOrigem).equals(codOrigem)) {
            JOptionPane.showMessageDialog(this, 
                "A cidade '" + cidOrigem + "' já está associada ao código '" + mapaCidadeNo.get(cidOrigem) + "'!", 
                "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (mapaCidadeNo.containsKey(cidDestino) && !mapaCidadeNo.get(cidDestino).equals(codDestino)) {
            JOptionPane.showMessageDialog(this, 
                "A cidade '" + cidDestino + "' já está associada ao código '" + mapaCidadeNo.get(cidDestino) + "'!", 
                "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        modeloRotas.addRow(new Object[]{codOrigem, cidOrigem, codDestino, cidDestino, km});

        mapaNoCidade.put(codOrigem, cidOrigem);
        mapaNoCidade.put(codDestino, cidDestino);
        mapaCidadeNo.put(cidOrigem, codOrigem);
        mapaCidadeNo.put(cidDestino, codDestino);

        codigoOrigemField.setText("");
        cidadeOrigemField.setText("");
        codigoDestinoField.setText("");
        cidadeDestinoField.setText("");
        kmField.setText("");
    }

    private void processarGrafoManual() {
        if (modeloRotas.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Não há dados na tabela para processar!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Map<String, Map<String, Integer>> grafo = new HashMap<>();
        for (int i = 0; i < modeloRotas.getRowCount(); i++) {
            String codOrigem = String.valueOf(modeloRotas.getValueAt(i, 0));
            String codDestino = String.valueOf(modeloRotas.getValueAt(i, 2));
            int distancia = Integer.parseInt(String.valueOf(modeloRotas.getValueAt(i, 4)));

            grafo.computeIfAbsent(codOrigem, k -> new HashMap<>()).put(codDestino, distancia);
            grafo.computeIfAbsent(codDestino, k -> new HashMap<>()).put(codOrigem, distancia);
        }

        List<String> cidades = new ArrayList<>(mapaCidadeNo.keySet());
        Collections.sort(cidades);

        if (cidades.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há cidades disponíveis!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<String> comboOrigem = new JComboBox<>(cidades.toArray(new String[0]));
        JComboBox<String> comboDestino = new JComboBox<>(cidades.toArray(new String[0]));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Cidade de Origem:"));
        panel.add(comboOrigem);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Cidade de Destino:"));
        panel.add(comboDestino);

        int result = JOptionPane.showConfirmDialog(this, panel, "Selecione Origem e Destino", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String cidadeOrigem = (String) comboOrigem.getSelectedItem();
            String cidadeDestino = (String) comboDestino.getSelectedItem();

            String codOrigem = mapaCidadeNo.get(cidadeOrigem);
            String codDestino = mapaCidadeNo.get(cidadeDestino);

            Dijkstra d = new Dijkstra();
            ResultadoCaminho rc = d.calcularMenorCaminho(grafo, codOrigem, codDestino);

            if (rc.encontrado()) {
                StringBuilder mensagem = new StringBuilder();
                mensagem.append("Menor caminho encontrado!\n\n");
                mensagem.append("De: ").append(cidadeOrigem).append(" (").append(codOrigem).append(")\n");
                mensagem.append("Para: ").append(cidadeDestino).append(" (").append(codDestino).append(")\n\n");
                mensagem.append("Caminho: ");
                for (int i = 0; i < rc.caminho().size(); i++) {
                    String codigo = rc.caminho().get(i);
                    String nomeCidade = mapaNoCidade.getOrDefault(codigo, codigo);
                    mensagem.append(nomeCidade).append(" (").append(codigo).append(")");
                    if (i < rc.caminho().size() - 1) {
                        mensagem.append(" → ");
                    }
                }
                mensagem.append("\n\nDistância Total: ").append(rc.distanciaTotal()).append(" km");

                JOptionPane.showMessageDialog(this, mensagem.toString(), "Resultado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Não há caminho entre as cidades selecionadas!", 
                    "Resultado", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void salvarGrafoManual() {
        if (modeloRotas.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Não há dados na tabela para salvar!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> linhas = new ArrayList<>();

        Map<String, String> nosUnicos = new HashMap<>();
        long somaPesos = 0;
        List<String> conexoes = new ArrayList<>();
        List<String> pesos = new ArrayList<>();

        for (int i = 0; i < modeloRotas.getRowCount(); i++) {
            String codOrigem = String.valueOf(modeloRotas.getValueAt(i, 0));
            String cidOrigem = String.valueOf(modeloRotas.getValueAt(i, 1));
            String codDestino = String.valueOf(modeloRotas.getValueAt(i, 2));
            String cidDestino = String.valueOf(modeloRotas.getValueAt(i, 3));
            int distancia = Integer.parseInt(String.valueOf(modeloRotas.getValueAt(i, 4)));

            nosUnicos.put(codOrigem, cidOrigem);
            nosUnicos.put(codDestino, cidDestino);

            conexoes.add("01" + codOrigem + "=" + codDestino);
            pesos.add("02" + codOrigem + ";" + codDestino + "=" + distancia);
            somaPesos += distancia;
        }

        String header = String.format("00%02d%05d", nosUnicos.size(), somaPesos);
        linhas.add(header);

        linhas.addAll(conexoes);
        linhas.addAll(pesos);

        String trailer = String.format("09RC=%02d;RP=%02d;%04d", conexoes.size(), pesos.size(), somaPesos);
        linhas.add(trailer);

        Path base = Paths.get(configuracao.getBaseDirPath());
        try {
            Files.createDirectories(base);
        } catch (IOException ignored) {}

        int num = 1;
        Path arquivo;
        while (true) {
            arquivo = base.resolve(String.format("rota%02d.txt", num));
            if (!Files.exists(arquivo)) {
                break;
            }
            num++;
        }

        try {
            Files.write(arquivo, linhas);
            JOptionPane.showMessageDialog(this, "Arquivo salvo com sucesso:\n" + arquivo, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar arquivo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void atualizarRotasProcessadas(Map<String, Map<String, Integer>> grafo) {
        List<String> nos = new ArrayList<>(grafo.keySet());
        Collections.sort(nos);
        Dijkstra d = new Dijkstra();
        for (int i = 0; i < nos.size(); i++) {
            for (int j = i + 1; j < nos.size(); j++) {
                String a = nos.get(i);
                String b = nos.get(j);
                ResultadoCaminho r = d.calcularMenorCaminho(grafo, a, b);
                if (r.encontrado()) {
                    modeloProcessadas.addRow(new Object[]{a, b, r.distanciaTotal()});
                }
            }
        }
    }

    public void adicionarRotaProcessada(String origem, String destino, int distancia) {
        modeloProcessadas.addRow(new Object[]{origem, destino, distancia});
    }
}