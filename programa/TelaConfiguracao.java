import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class TelaConfiguracao extends JFrame {

    private final Configuracao configuracao;

    public TelaConfiguracao(Configuracao configuracao) {
        this.configuracao = configuracao;
        setTitle("Configuração");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponentes();
        setResizable(false);
        setMinimumSize(new Dimension(680, 320));
        setLocationRelativeTo(null);
    }

    private void initComponentes() {
        setJMenuBar(criarMenuBar());

        JPanel container = new JPanel(new GridBagLayout());
        container.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel baseLabel = new JLabel("Pasta:");
        JTextField baseField = new JTextField(configuracao.getBaseDirPath(), 18);
        JButton baseBuscar = new JButton("Buscar");

        JLabel processadoLabel = new JLabel("Sucesso:");
        JTextField processadoField = new JTextField(configuracao.getProcessadoDirPath(), 18);
        JButton processadoBuscar = new JButton("Buscar");

        JLabel naoProcessadoLabel = new JLabel("Erro:");
        JTextField naoProcessadoField = new JTextField(configuracao.getNaoProcessadoDirPath(), 18);
        JButton naoProcessadoBuscar = new JButton("Buscar");

        JCheckBox rotaAutomaticaBox = new JCheckBox("Rota automática", configuracao.isRotaAutomatica());
        JButton salvarButton = new JButton("Salvar");

        c.gridx = 0; c.gridy = 0; container.add(baseLabel, c);
        c.gridx = 1; c.gridy = 0; container.add(baseField, c);
        c.gridx = 2; c.gridy = 0; container.add(baseBuscar, c);

        c.gridx = 0; c.gridy = 1; container.add(processadoLabel, c);
        c.gridx = 1; c.gridy = 1; container.add(processadoField, c);
        c.gridx = 2; c.gridy = 1; container.add(processadoBuscar, c);

        c.gridx = 0; c.gridy = 2; container.add(naoProcessadoLabel, c);
        c.gridx = 1; c.gridy = 2; container.add(naoProcessadoField, c);
        c.gridx = 2; c.gridy = 2; container.add(naoProcessadoBuscar, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 3; c.anchor = GridBagConstraints.CENTER;
        container.add(rotaAutomaticaBox, c);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botoes.add(salvarButton);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 3;
        container.add(botoes, c);

        getContentPane().add(container);

        baseBuscar.addActionListener(e -> escolherDiretorio(baseField));
        processadoBuscar.addActionListener(e -> escolherDiretorio(processadoField));
        naoProcessadoBuscar.addActionListener(e -> escolherDiretorio(naoProcessadoField));

        salvarButton.addActionListener(e -> {
            configuracao.setBaseDirPath(baseField.getText().trim());
            configuracao.setProcessadoDirPath(processadoField.getText().trim());
            configuracao.setNaoProcessadoDirPath(naoProcessadoField.getText().trim());
            configuracao.setRotaAutomatica(rotaAutomaticaBox.isSelected());
            try {
                configuracao.salvar();

                TelaVisivel visivel = new TelaVisivel(configuracao);
                Main.registrarTelaVisivel(visivel);
                visivel.setVisible(true);

                MonitorDePastas monitor = MonitorDePastas.getInstance(Main.getCaminhoConfig());

                if (rotaAutomaticaBox.isSelected()) {
                    monitor.iniciar();
                } else {
                    monitor.parar();
                }

                dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
                return;
            }
        });
    }

    private JMenuBar criarMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Menu");
        JMenuItem irVisivel = new JMenuItem("Visível");
        JMenuItem irConfig = new JMenuItem("Configuração");
        JMenuItem sair = new JMenuItem("Sair");
        menu.add(irVisivel);
        menu.add(irConfig);
        menu.addSeparator();
        menu.add(sair);
        bar.add(menu);

        bar.add(Box.createHorizontalGlue());
        JLabel titulo = new JLabel("Configuração");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bar.add(titulo);
        bar.add(Box.createHorizontalGlue());

        irVisivel.addActionListener(e -> {
            TelaVisivel visivel = new TelaVisivel(configuracao);
            Main.registrarTelaVisivel(visivel);
            visivel.setVisible(true);
            dispose();
        });
        irConfig.addActionListener(e -> {});
        sair.addActionListener(e -> System.exit(0));

        return bar;
    }

    private void escolherDiretorio(JTextField destino) {
        JFileChooser chooser = new JFileChooser(new File(destino.getText().trim()));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (f != null) destino.setText(f.getAbsolutePath());
        }
    }
}
