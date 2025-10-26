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
import java.awt.Font;
import java.awt.Component;

public class TelaVisivel extends JFrame {

    private final Configuracao configuracao;
    private final JTextField rotaField;
    private final JTextField codigoOrigemField;
    private final JTextField cidadeOrigemField;
    private final JTextField codigoDestinoField;
    private final JTextField cidadeDestinoField;
    private final DefaultTableModel modeloRotas;
    private final DefaultTableModel modeloProcessadas;

    public TelaVisivel(Configuracao configuracao) {
        this.configuracao = configuracao;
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

        JPanel linhaOrigem = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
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

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton addButton = new JButton("+");
        addButton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        addButton.setPreferredSize(new Dimension(50, 32));
        addPanel.add(addButton);
        centralizar.accept(addPanel);

        topo.add(linhaBuscar);
        topo.add(linhaOrigem);
        topo.add(linhaDestino);
        topo.add(addPanel);

        JTable tabelaRotas = new JTable(modeloRotas);
        configurarCentralizacao(tabelaRotas);
        JScrollPane scrollRotas = new JScrollPane(tabelaRotas);
        scrollRotas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo1 = new JLabel("Entradas Manuais");
        titulo1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTable tabelaProcessadas = new JTable(modeloProcessadas);
        configurarCentralizacao(tabelaProcessadas);
        JScrollPane scrollProcessadas = new JScrollPane(tabelaProcessadas);
        scrollProcessadas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo2 = new JLabel("Entradas Automáticas");
        titulo2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo2.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(Box.createVerticalStrut(5));
        centro.add(titulo1);
        centro.add(scrollRotas);
        centro.add(Box.createVerticalStrut(8));
        centro.add(titulo2);
        centro.add(scrollProcessadas);

        JButton salvarButton = new JButton("Salvar");
        JButton processarButton = new JButton("Processar");
        Dimension botTam = new Dimension(120, 32);
        salvarButton.setPreferredSize(botTam);
        processarButton.setPreferredSize(botTam);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botoes.add(salvarButton);
        botoes.add(processarButton);

        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
        getContentPane().add(raiz);

        buscarButton.addActionListener(e -> escolherArquivoRota());
        addButton.addActionListener(e -> adicionarLinha());
        processarButton.addActionListener(e -> processarDistancias());
        salvarButton.addActionListener(e -> salvarTabelas());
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

    private void escolherArquivoRota() {
        File base = new File(configuracao.getBaseDirPath());
        JFileChooser chooser = new JFileChooser(base);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int r = chooser.showOpenDialog(this);
        if (r == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            rotaField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void adicionarLinha() {
        String co = codigoOrigemField.getText().trim();
        String ciod = cidadeOrigemField.getText().trim();
        String cd = codigoDestinoField.getText().trim();
        String cidd = cidadeDestinoField.getText().trim();
        if (co.isEmpty() || cd.isEmpty()) return;
        modeloRotas.addRow(new Object[]{co, ciod, cd, cidd, ""});
        codigoOrigemField.setText("");
        cidadeOrigemField.setText("");
        codigoDestinoField.setText("");
        cidadeDestinoField.setText("");
    }

    private void processarDistancias() {
        String caminho = rotaField.getText().trim();
        if (caminho.isEmpty()) return;
        LeitorDeArquivos leitor = new LeitorDeArquivos(caminho, configuracao.getProcessadoDirPath(), configuracao.getNaoProcessadoDirPath());
        Map<String, Map<String, Integer>> grafo;
        try {
            grafo = leitor.construirGrafo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Arquivo invalido: " + ex.getMessage());
            return;
        }
        Dijkstra d = new Dijkstra();
        for (int i = 0; i < modeloRotas.getRowCount(); i++) {
            String origem = String.valueOf(modeloRotas.getValueAt(i, 0));
            String destino = String.valueOf(modeloRotas.getValueAt(i, 2));
            ResultadoCaminho r = d.calcularMenorCaminho(grafo, origem, destino);
            if (r.encontrado()) {
                modeloRotas.setValueAt(r.distanciaTotal(), i, 4);
            } else {
                modeloRotas.setValueAt("", i, 4);
            }
        }
    }

    private void salvarTabelas() {
        Path base = Paths.get(configuracao.getBaseDirPath());
        try { Files.createDirectories(base); } catch (IOException ignored) {}

        Path arquivo1 = base.resolve("tabela_rotas_1.txt");
        Path arquivo2 = base.resolve("tabela_rotas_2.txt");

        List<String> linhas1 = new ArrayList<>();
        for (int i = 0; i < modeloRotas.getRowCount(); i++) {
            Object a = modeloRotas.getValueAt(i, 0);
            Object b = modeloRotas.getValueAt(i, 1);
            Object c = modeloRotas.getValueAt(i, 2);
            Object d = modeloRotas.getValueAt(i, 3);
            Object e = modeloRotas.getValueAt(i, 4);
            linhas1.add(String.join(";", String.valueOf(a), String.valueOf(b), String.valueOf(c), String.valueOf(d), String.valueOf(e)));
        }

        List<String> linhas2 = new ArrayList<>();
        for (int i = 0; i < modeloProcessadas.getRowCount(); i++) {
            Object a = modeloProcessadas.getValueAt(i, 0);
            Object b = modeloProcessadas.getValueAt(i, 1);
            Object c = modeloProcessadas.getValueAt(i, 2);
            linhas2.add(String.join(";", String.valueOf(a), String.valueOf(b), String.valueOf(c)));
        }

        try {
            Files.write(arquivo1, linhas1);
            Files.write(arquivo2, linhas2);
            JOptionPane.showMessageDialog(this, "Arquivos salvos:\n" + arquivo1 + "\n" + arquivo2);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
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