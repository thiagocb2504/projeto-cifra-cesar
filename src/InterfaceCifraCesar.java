import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Janela principal, com dois modos:
 *  1. Cifrar e decifrar: o resultado aparece enquanto você digita.
 *  2. Descobrir chave: testa as 25 chaves e mostra a mais provável primeiro.
 */
public class InterfaceCifraCesar extends JFrame {

    private static final String MODO_CIFRAR = "cifrar";
    private static final String MODO_QUEBRAR = "quebrar";
    private static final String STATUS_PADRAO = "Pronto";

    // Modo 1
    private final Componentes.Segmentado operacao;
    private final JSlider sliderChave;
    private final JLabel valorChave;
    private final Componentes.FaixaAlfabeto faixa;
    private final Componentes.CaixaTexto entrada;
    private final Componentes.CaixaTexto saida;
    private final JLabel tituloEntrada;
    private final JLabel tituloSaida;
    private final JLabel contadorEntrada;
    private final JLabel contadorSaida;
    private final Componentes.Botao botaoCopiar;
    private final Componentes.Botao botaoTrocar;

    // Modo 2
    private final Componentes.CaixaTexto entradaQuebra;
    private final DefaultListModel<CifraCesar.Tentativa> tentativas =
            new DefaultListModel<CifraCesar.Tentativa>();
    private final JList<CifraCesar.Tentativa> listaTentativas;
    private final JLabel resumoTentativas;
    private final Componentes.Botao botaoUsarChave;
    private final CardLayout cartoesResultado = new CardLayout();
    private final JPanel areaResultado;

    // Geral
    private final Componentes.Segmentado abas;
    private final CardLayout cartoesModo = new CardLayout();
    private final JPanel painelModos;
    private final JLabel status;
    private Timer timerStatus;

    public InterfaceCifraCesar() {
        super("Cifra de César");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImages(criarIcones());

        JPanel raiz = new JPanel(new BorderLayout(0, 20));
        raiz.setBackground(Tema.FUNDO);
        raiz.setBorder(new EmptyBorder(24, 28, 0, 28));
        setContentPane(raiz);

        // ---------- Cabeçalho
        abas = new Componentes.Segmentado(Componentes.EstiloSegmentado.ABA);
        JToggleButton abaCifrar = abas.adicionar("Cifrar e decifrar");
        JToggleButton abaQuebrar = abas.adicionar("Descobrir chave");
        abaCifrar.setToolTipText("Ctrl+1");
        abaQuebrar.setToolTipText("Ctrl+2");
        abaCifrar.addActionListener(e -> mostrarModo(MODO_CIFRAR));
        abaQuebrar.addActionListener(e -> mostrarModo(MODO_QUEBRAR));
        raiz.add(criarCabecalho(abas), BorderLayout.NORTH);

        // ---------- Modo 1: cifrar e decifrar
        operacao = new Componentes.Segmentado(Componentes.EstiloSegmentado.PILULA);
        JToggleButton opCifrar = operacao.adicionar("Criptografar");
        JToggleButton opDecifrar = operacao.adicionar("Descriptografar");
        opCifrar.getAccessibleContext().setAccessibleName("Operação: criptografar");
        opDecifrar.getAccessibleContext().setAccessibleName("Operação: descriptografar");
        opCifrar.addActionListener(e -> atualizarCifra());
        opDecifrar.addActionListener(e -> atualizarCifra());

        sliderChave = new JSlider(1, CifraCesar.TAMANHO_ALFABETO - 1, 3);
        sliderChave.setUI(new Componentes.SliderUI(sliderChave));
        sliderChave.setOpaque(false);
        sliderChave.setPreferredSize(new Dimension(220, 28));
        sliderChave.getAccessibleContext().setAccessibleName("Chave de deslocamento");
        sliderChave.setToolTipText("Use as setas do teclado para ajustar a chave");
        sliderChave.addChangeListener(e -> atualizarCifra());

        valorChave = new JLabel("3", SwingConstants.CENTER);
        valorChave.setFont(Tema.mono(Font.BOLD, 26f));
        valorChave.setForeground(Tema.TEXTO);
        valorChave.setPreferredSize(new Dimension(48, 36));

        faixa = new Componentes.FaixaAlfabeto();

        tituloEntrada = titulo("Texto original");
        tituloSaida = titulo("Texto cifrado");
        contadorEntrada = legenda("0 caracteres");
        contadorSaida = legenda("");

        entrada = new Componentes.CaixaTexto("Digite ou cole o texto aqui…", true);
        entrada.area().getAccessibleContext().setAccessibleName("Texto de entrada");
        saida = new Componentes.CaixaTexto("O resultado aparece aqui enquanto você digita.", false);
        saida.area().getAccessibleContext().setAccessibleName("Resultado");

        botaoCopiar = new Componentes.Botao("Copiar", Componentes.Variante.PRIMARIO);
        botaoCopiar.setMnemonic(KeyEvent.VK_C);
        botaoCopiar.setToolTipText("Copia o resultado (Ctrl+Shift+C)");
        botaoCopiar.addActionListener(e -> copiarResultado());

        botaoTrocar = new Componentes.Botao("Usar como entrada", Componentes.Variante.SECUNDARIO);
        botaoTrocar.setMnemonic(KeyEvent.VK_U);
        botaoTrocar.setToolTipText(
                "Move o resultado para a entrada e inverte a operação (Ctrl+Shift+X)");
        botaoTrocar.addActionListener(e -> trocarEntradaESaida());

        entrada.area().getDocument().addDocumentListener(new AoMudar(this::atualizarCifra));

        // ---------- Modo 2: descobrir chave
        entradaQuebra = new Componentes.CaixaTexto(
                "Cole aqui uma mensagem cifrada com chave desconhecida…", true);
        entradaQuebra.area().getAccessibleContext().setAccessibleName("Mensagem cifrada");
        entradaQuebra.setPreferredSize(new Dimension(400, 92));
        entradaQuebra.area().getDocument()
                .addDocumentListener(new AoMudar(this::atualizarTentativas));

        listaTentativas = new JList<CifraCesar.Tentativa>(tentativas);
        listaTentativas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTentativas.setCellRenderer(new RenderizadorTentativa());
        listaTentativas.setBackground(Tema.CAMPO);
        listaTentativas.setFixedCellHeight(46);
        listaTentativas.getAccessibleContext().setAccessibleName("Tentativas de chave");
        listaTentativas.addListSelectionListener(e -> atualizarBotaoUsarChave());
        listaTentativas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    usarChaveSelecionada();
                }
            }
        });
        listaTentativas.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "usar");
        listaTentativas.getActionMap().put("usar", acao(this::usarChaveSelecionada));

        resumoTentativas = legenda("Nenhuma mensagem ainda");
        botaoUsarChave = new Componentes.Botao("Abrir com esta chave", Componentes.Variante.PRIMARIO);
        botaoUsarChave.setMnemonic(KeyEvent.VK_A);
        botaoUsarChave.setToolTipText("Leva a mensagem e a chave para o modo de decifrar (Enter)");
        botaoUsarChave.addActionListener(e -> usarChaveSelecionada());
        botaoUsarChave.setEnabled(false);

        areaResultado = new JPanel(cartoesResultado);
        areaResultado.setOpaque(false);

        painelModos = new JPanel(cartoesModo);
        painelModos.setOpaque(false);
        painelModos.add(criarModoCifrar(), MODO_CIFRAR);
        painelModos.add(criarModoQuebrar(), MODO_QUEBRAR);
        raiz.add(painelModos, BorderLayout.CENTER);

        // ---------- Barra de status
        status = legenda(STATUS_PADRAO);
        raiz.add(criarBarraStatus(), BorderLayout.SOUTH);

        registrarAtalhos();
        atualizarCifra();
        atualizarTentativas();

        setMinimumSize(new Dimension(880, 640));
        setSize(1080, 740);
        setLocationRelativeTo(null);

        // Ao abrir, o cursor já fica pronto na caixa de texto.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                entrada.area().requestFocusInWindow();
            }
        });
    }

    // ================================================================ Layout

    private JComponent criarCabecalho(JComponent abas) {
        JPanel cabecalho = new JPanel(new BorderLayout(24, 0));
        cabecalho.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel nome = new JLabel("Cifra de César");
        nome.setFont(Tema.sans(Font.BOLD, 24f));
        nome.setForeground(Tema.TEXTO);

        JLabel descricao = new JLabel(
                "Cada letra anda um número fixo de casas no alfabeto. Esse número é a chave.");
        descricao.setFont(Tema.sans(Font.PLAIN, 14f));
        descricao.setForeground(Tema.TEXTO_SUAVE);
        descricao.setBorder(new EmptyBorder(4, 0, 0, 0));

        textos.add(nome);
        textos.add(descricao);

        JPanel blocoAbas = new JPanel(new BorderLayout());
        blocoAbas.setOpaque(false);
        blocoAbas.add(abas, BorderLayout.SOUTH);

        cabecalho.add(textos, BorderLayout.WEST);
        cabecalho.add(blocoAbas, BorderLayout.EAST);
        return cabecalho;
    }

    private JComponent criarModoCifrar() {
        JPanel modo = new JPanel(new BorderLayout(0, 16));
        modo.setOpaque(false);

        // Controles: operação + chave, e o mapa das letras logo abaixo
        Componentes.Cartao controles = new Componentes.Cartao(18);

        JPanel linha = new JPanel(new BorderLayout(24, 0));
        linha.setOpaque(false);

        JPanel blocoOperacao = new JPanel(new BorderLayout(0, 8));
        blocoOperacao.setOpaque(false);
        blocoOperacao.add(rotulo("OPERAÇÃO"), BorderLayout.NORTH);
        JPanel envoltoOperacao = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        envoltoOperacao.setOpaque(false);
        envoltoOperacao.add(operacao);
        blocoOperacao.add(envoltoOperacao, BorderLayout.CENTER);

        Componentes.Botao menos = new Componentes.Botao("−", Componentes.Variante.SECUNDARIO);
        Componentes.Botao mais = new Componentes.Botao("+", Componentes.Variante.SECUNDARIO);
        for (Componentes.Botao b : new Componentes.Botao[]{menos, mais}) {
            b.setFont(Tema.sans(Font.BOLD, 16f));
            b.setBorder(new EmptyBorder(2, 0, 6, 0));
            b.setPreferredSize(new Dimension(38, 36));
        }
        menos.getAccessibleContext().setAccessibleName("Diminuir chave");
        mais.getAccessibleContext().setAccessibleName("Aumentar chave");
        menos.setToolTipText("Diminuir chave");
        mais.setToolTipText("Aumentar chave");
        menos.addActionListener(e -> ajustarChave(-1));
        mais.addActionListener(e -> ajustarChave(1));

        JPanel controleChave = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controleChave.setOpaque(false);
        controleChave.add(menos);
        controleChave.add(valorChave);
        controleChave.add(mais);
        controleChave.add(Box.createHorizontalStrut(8));
        controleChave.add(sliderChave);

        JPanel blocoChave = new JPanel(new BorderLayout(0, 8));
        blocoChave.setOpaque(false);
        JLabel rotuloChave = rotulo("CHAVE (1 A 25)");
        rotuloChave.setHorizontalAlignment(SwingConstants.RIGHT);
        rotuloChave.setLabelFor(sliderChave);
        blocoChave.add(rotuloChave, BorderLayout.NORTH);
        blocoChave.add(controleChave, BorderLayout.CENTER);

        linha.add(blocoOperacao, BorderLayout.WEST);
        linha.add(blocoChave, BorderLayout.EAST);

        JPanel blocoFaixa = new JPanel(new BorderLayout(0, 8));
        blocoFaixa.setOpaque(false);
        JPanel cabecalhoFaixa = new JPanel(new BorderLayout());
        cabecalhoFaixa.setOpaque(false);
        cabecalhoFaixa.add(rotulo("MAPA DAS LETRAS"), BorderLayout.WEST);
        cabecalhoFaixa.add(legenda("Letras do seu texto aparecem em destaque"), BorderLayout.EAST);
        blocoFaixa.add(cabecalhoFaixa, BorderLayout.NORTH);
        blocoFaixa.add(faixa, BorderLayout.CENTER);

        controles.add(linha, BorderLayout.NORTH);
        controles.add(blocoFaixa, BorderLayout.CENTER);

        // Entrada e saída lado a lado
        Componentes.Botao colar = new Componentes.Botao("Colar", Componentes.Variante.FANTASMA);
        colar.setMnemonic(KeyEvent.VK_O);
        colar.addActionListener(e -> colarEm(entrada.area()));
        Componentes.Botao limpar = new Componentes.Botao("Limpar", Componentes.Variante.FANTASMA);
        limpar.setMnemonic(KeyEvent.VK_L);
        limpar.addActionListener(e -> limpar(entrada.area()));

        JPanel textos = new JPanel(new GridLayout(1, 2, 16, 0));
        textos.setOpaque(false);
        textos.add(painelTexto(tituloEntrada, contadorEntrada, entrada, colar, limpar));
        textos.add(painelTexto(tituloSaida, contadorSaida, saida, botaoTrocar, botaoCopiar));

        modo.add(controles, BorderLayout.NORTH);
        modo.add(textos, BorderLayout.CENTER);
        return modo;
    }

    private JComponent criarModoQuebrar() {
        JPanel modo = new JPanel(new BorderLayout(0, 16));
        modo.setOpaque(false);

        Componentes.Botao colar = new Componentes.Botao("Colar", Componentes.Variante.FANTASMA);
        colar.setMnemonic(KeyEvent.VK_O);
        colar.addActionListener(e -> colarEm(entradaQuebra.area()));
        Componentes.Botao limpar = new Componentes.Botao("Limpar", Componentes.Variante.FANTASMA);
        limpar.setMnemonic(KeyEvent.VK_L);
        limpar.addActionListener(e -> limpar(entradaQuebra.area()));

        JComponent cartaoEntrada = painelTexto(titulo("Mensagem cifrada"),
                legenda("Testamos as 25 chaves e ordenamos pela que mais parece português"),
                entradaQuebra, colar, limpar);

        // Resultado: lista de tentativas ou estado vazio
        JScrollPane rolagem = new JScrollPane(listaTentativas);
        Componentes.estilizarRolagem(rolagem, Tema.CAMPO);
        JPanel moldura = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suavizar(g);
                int raio = Tema.RAIO_PEQUENO * 2;
                g2.setColor(Tema.CAMPO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
                g2.setColor(Tema.BORDA);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
                g2.dispose();
            }
        };
        moldura.setOpaque(false);
        moldura.setBorder(new EmptyBorder(6, 2, 6, 2));
        moldura.add(rolagem, BorderLayout.CENTER);

        JPanel vazio = new JPanel(new BorderLayout());
        vazio.setOpaque(false);
        JLabel textoVazio = new JLabel("<html><div style='text-align:center'>"
                + "As tentativas aparecem aqui.<br><br>"
                + "<span style='color:#64748B'>Dica: em “Cifrar e decifrar”, "
                + "cifre uma frase e cole o resultado acima.</span></div></html>",
                SwingConstants.CENTER);
        textoVazio.setFont(Tema.sans(Font.PLAIN, 14f));
        textoVazio.setForeground(Tema.TEXTO_SUAVE);
        vazio.add(textoVazio, BorderLayout.CENTER);

        areaResultado.add(moldura, "lista");
        areaResultado.add(vazio, "vazio");

        Componentes.Cartao cartaoResultado = new Componentes.Cartao(18);
        JPanel cabecalho = new JPanel(new BorderLayout(12, 0));
        cabecalho.setOpaque(false);
        JPanel titulos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titulos.setOpaque(false);
        titulos.add(titulo("Tentativas"));
        titulos.add(Box.createHorizontalStrut(12));
        titulos.add(resumoTentativas);
        cabecalho.add(titulos, BorderLayout.WEST);
        cabecalho.add(botaoUsarChave, BorderLayout.EAST);

        cartaoResultado.add(cabecalho, BorderLayout.NORTH);
        cartaoResultado.add(areaResultado, BorderLayout.CENTER);

        modo.add(cartaoEntrada, BorderLayout.NORTH);
        modo.add(cartaoResultado, BorderLayout.CENTER);
        return modo;
    }

    /** Cartão com título, legenda, ações à direita e a caixa de texto. */
    private JComponent painelTexto(JLabel titulo, JLabel legenda, JComponent caixa,
                                   JComponent... acoes) {
        Componentes.Cartao cartao = new Componentes.Cartao(18);

        JPanel cabecalho = new JPanel(new BorderLayout(12, 0));
        cabecalho.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(legenda);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        for (JComponent acao : acoes) {
            botoes.add(acao);
        }

        cabecalho.add(textos, BorderLayout.CENTER);
        cabecalho.add(botoes, BorderLayout.EAST);

        cartao.add(cabecalho, BorderLayout.NORTH);
        cartao.add(caixa, BorderLayout.CENTER);
        return cartao;
    }

    private JComponent criarBarraStatus() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Tema.BORDA),
                new EmptyBorder(10, 2, 12, 2)));

        JLabel atalhos = legenda("Ctrl+1 / Ctrl+2 troca o modo   ·   "
                + "Ctrl+Shift+C copia   ·   Ctrl+Shift+X usa o resultado como entrada");
        atalhos.setForeground(Tema.TEXTO_APAGADO);

        barra.add(status, BorderLayout.WEST);
        barra.add(atalhos, BorderLayout.EAST);
        return barra;
    }

    // ============================================================ Comportamento

    private boolean criptografando() {
        return operacao.selecionado() == 0;
    }

    private void atualizarCifra() {
        int chave = sliderChave.getValue();
        boolean cifrar = criptografando();
        String texto = entrada.area().getText();

        valorChave.setText(String.valueOf(chave));
        faixa.setDeslocamento(cifrar ? chave : -chave);
        faixa.setTexto(texto);

        tituloEntrada.setText(cifrar ? "Texto original" : "Texto cifrado");
        tituloSaida.setText(cifrar ? "Texto cifrado" : "Texto original");

        String resultado = cifrar
                ? CifraCesar.criptografar(texto, chave)
                : CifraCesar.descriptografar(texto, chave);
        saida.area().setText(resultado);
        saida.area().setCaretPosition(0);

        int letras = CifraCesar.contarLetras(texto);
        contadorEntrada.setText(contagem(texto.length(), letras));
        contadorSaida.setText("Chave " + chave);

        boolean temResultado = !resultado.isEmpty();
        botaoCopiar.setEnabled(temResultado);
        botaoTrocar.setEnabled(temResultado);
    }

    private void atualizarTentativas() {
        String texto = entradaQuebra.area().getText();
        tentativas.clear();

        if (CifraCesar.contarLetras(texto) == 0) {
            resumoTentativas.setText("Nenhuma mensagem ainda");
            cartoesResultado.show(areaResultado, "vazio");
            atualizarBotaoUsarChave();
            return;
        }

        List<CifraCesar.Tentativa> lista = CifraCesar.testarTodasAsChaves(texto);
        for (CifraCesar.Tentativa t : lista) {
            tentativas.addElement(t);
        }
        listaTentativas.setSelectedIndex(0);
        listaTentativas.ensureIndexIsVisible(0);
        resumoTentativas.setText("25 chaves testadas  ·  mais provável: chave "
                + lista.get(0).chave);
        cartoesResultado.show(areaResultado, "lista");
        atualizarBotaoUsarChave();
    }

    private void atualizarBotaoUsarChave() {
        botaoUsarChave.setEnabled(listaTentativas.getSelectedValue() != null);
    }

    private void usarChaveSelecionada() {
        CifraCesar.Tentativa t = listaTentativas.getSelectedValue();
        if (t == null) {
            return;
        }
        operacao.selecionar(1);
        sliderChave.setValue(t.chave);
        entrada.area().setText(entradaQuebra.area().getText());
        abas.selecionar(0);
        entrada.area().requestFocusInWindow();
        avisar("Chave " + t.chave + " aplicada no modo de decifrar");
    }

    private void ajustarChave(int passo) {
        int min = sliderChave.getMinimum();
        int max = sliderChave.getMaximum();
        int valor = sliderChave.getValue() + passo;
        // Dá a volta: depois de 25 vem 1, antes de 1 vem 25.
        if (valor > max) {
            valor = min;
        } else if (valor < min) {
            valor = max;
        }
        sliderChave.setValue(valor);
    }

    private void copiarResultado() {
        String texto = saida.area().getText();
        if (texto.isEmpty()) {
            return;
        }
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(texto), null);
            avisar("Resultado copiado para a área de transferência");
            botaoCopiar.setText("Copiado");
            Timer volta = new Timer(1400, e -> botaoCopiar.setText("Copiar"));
            volta.setRepeats(false);
            volta.start();
        } catch (IllegalStateException ex) {
            avisar("Não foi possível acessar a área de transferência agora");
        }
    }

    private void trocarEntradaESaida() {
        String resultado = saida.area().getText();
        if (resultado.isEmpty()) {
            return;
        }
        operacao.selecionar(criptografando() ? 1 : 0);
        entrada.area().setText(resultado);
        entrada.area().requestFocusInWindow();
        avisar("Resultado movido para a entrada, operação invertida");
    }

    private void colarEm(JTextArea area) {
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                String texto = (String) clipboard.getData(DataFlavor.stringFlavor);
                area.setText(texto);
                area.requestFocusInWindow();
                avisar("Texto colado");
            } else {
                avisar("A área de transferência não tem texto");
            }
        } catch (Exception ex) {
            avisar("Não foi possível colar agora");
        }
    }

    private void limpar(JTextArea area) {
        area.setText("");
        area.requestFocusInWindow();
    }

    private void mostrarModo(String modo) {
        cartoesModo.show(painelModos, modo);
        if (MODO_QUEBRAR.equals(modo)) {
            entradaQuebra.area().requestFocusInWindow();
        } else {
            entrada.area().requestFocusInWindow();
        }
    }

    private void avisar(String mensagem) {
        status.setText(mensagem);
        status.setForeground(Tema.DESTAQUE_HOVER);
        if (timerStatus != null) {
            timerStatus.stop();
        }
        timerStatus = new Timer(3000, e -> {
            status.setText(STATUS_PADRAO);
            status.setForeground(Tema.TEXTO_SUAVE);
        });
        timerStatus.setRepeats(false);
        timerStatus.start();
    }

    private void registrarAtalhos() {
        JRootPane rp = getRootPane();
        atalho(rp, "control 1", "modoCifrar", () -> abas.selecionar(0));
        atalho(rp, "control 2", "modoQuebrar", () -> abas.selecionar(1));
        atalho(rp, "control shift C", "copiar", this::copiarResultado);
        atalho(rp, "control shift X", "trocar", this::trocarEntradaESaida);
    }

    private static void atalho(JRootPane rp, String tecla, String nome, Runnable acao) {
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), nome);
        rp.getActionMap().put(nome, acao(acao));
    }

    private static Action acao(final Runnable r) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }

    // =============================================================== Ajudantes

    private static String contagem(int caracteres, int letras) {
        return caracteres + (caracteres == 1 ? " caractere" : " caracteres")
                + "  ·  " + letras + (letras == 1 ? " letra" : " letras");
    }

    private static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.sans(Font.BOLD, 16f));
        l.setForeground(Tema.TEXTO);
        return l;
    }

    private static JLabel legenda(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.sans(Font.PLAIN, 13f));
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    private static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.sans(Font.BOLD, 11f));
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    private static List<Image> criarIcones() {
        List<Image> icones = new ArrayList<Image>();
        for (int tamanho : new int[]{16, 32, 64, 128}) {
            BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = Tema.suavizar(img.getGraphics());
            g2.setColor(Tema.DESTAQUE);
            int raio = tamanho / 3;
            g2.fillRoundRect(0, 0, tamanho, tamanho, raio, raio);
            g2.setColor(Tema.SOBRE_DESTAQUE);
            g2.setFont(Tema.mono(Font.BOLD, tamanho * 0.62f));
            FontMetrics fm = g2.getFontMetrics();
            String s = "C";
            g2.drawString(s, (tamanho - fm.stringWidth(s)) / 2,
                    (tamanho - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
            icones.add(img);
        }
        return icones;
    }

    /** Uma linha da lista de tentativas: chave, texto decifrado e selo de "mais provável". */
    private static class RenderizadorTentativa extends JComponent
            implements ListCellRenderer<CifraCesar.Tentativa> {

        private CifraCesar.Tentativa tentativa;
        private boolean selecionada;
        private boolean primeira;
        private boolean listaComFoco;

        RenderizadorTentativa() {
            setOpaque(false);
        }

        /** JComponent puro não tem contexto de acessibilidade; criamos um para leitores de tela. */
        @Override
        public AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    @Override
                    public AccessibleRole getAccessibleRole() {
                        return AccessibleRole.LABEL;
                    }
                };
            }
            return accessibleContext;
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends CifraCesar.Tentativa> lista,
                                                      CifraCesar.Tentativa valor, int indice,
                                                      boolean selecionada, boolean comFoco) {
            this.tentativa = valor;
            this.selecionada = selecionada;
            this.primeira = indice == 0;
            this.listaComFoco = lista.isFocusOwner();
            setToolTipText(valor == null ? null : valor.texto);
            getAccessibleContext().setAccessibleName(valor == null ? ""
                    : "Chave " + valor.chave + (primeira ? ", mais provável" : "")
                    + ": " + valor.texto);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (tentativa == null) {
                return;
            }
            Graphics2D g2 = Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            int margem = 6;

            if (selecionada) {
                g2.setColor(Tema.ELEVADO);
                g2.fillRoundRect(margem, 2, w - margem * 2, h - 4, 14, 14);
                if (listaComFoco) {
                    g2.setColor(Tema.BORDA_FORTE);
                    g2.drawRoundRect(margem, 2, w - margem * 2 - 1, h - 5, 14, 14);
                }
            }

            // Selo da chave
            g2.setFont(Tema.mono(Font.BOLD, 13f));
            FontMetrics fmChave = g2.getFontMetrics();
            String rotuloChave = String.valueOf(tentativa.chave);
            int seloW = 40;
            int seloH = 26;
            int seloX = margem + 10;
            int seloY = (h - seloH) / 2;
            g2.setColor(primeira ? Tema.DESTAQUE : Tema.CARTAO);
            g2.fillRoundRect(seloX, seloY, seloW, seloH, 10, 10);
            g2.setColor(primeira ? Tema.SOBRE_DESTAQUE : Tema.TEXTO_SUAVE);
            g2.drawString(rotuloChave, seloX + (seloW - fmChave.stringWidth(rotuloChave)) / 2,
                    seloY + (seloH - fmChave.getHeight()) / 2 + fmChave.getAscent());

            // Selo "mais provável"
            int direita = w - margem - 12;
            if (primeira) {
                g2.setFont(Tema.sans(Font.BOLD, 12f));
                FontMetrics fmSelo = g2.getFontMetrics();
                String texto = "mais provável";
                int sw = fmSelo.stringWidth(texto) + 20;
                int sx = direita - sw;
                g2.setColor(Tema.DESTAQUE_TINTA);
                g2.fillRoundRect(sx, seloY, sw, seloH, seloH, seloH);
                g2.setColor(Tema.DESTAQUE_HOVER);
                g2.drawString(texto, sx + 10,
                        seloY + (seloH - fmSelo.getHeight()) / 2 + fmSelo.getAscent());
                direita = sx - 12;
            }

            // Texto decifrado, em uma linha, com reticências se não couber
            g2.setFont(Tema.mono(Font.PLAIN, 14f));
            FontMetrics fm = g2.getFontMetrics();
            int textoX = seloX + seloW + 14;
            String linha = tentativa.texto.replaceAll("\\s+", " ").trim();
            String cabe = encurtar(linha, fm, direita - textoX);
            g2.setColor(primeira || selecionada ? Tema.TEXTO : Tema.TEXTO_SUAVE);
            g2.drawString(cabe, textoX, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        private static String encurtar(String texto, FontMetrics fm, int largura) {
            if (largura <= 0) {
                return "";
            }
            if (fm.stringWidth(texto) <= largura) {
                return texto;
            }
            String reticencias = "…";
            int fim = texto.length();
            while (fim > 0 && fm.stringWidth(texto.substring(0, fim) + reticencias) > largura) {
                fim--;
            }
            return texto.substring(0, fim) + reticencias;
        }
    }

    /** Chama uma ação sempre que o texto de um documento muda. */
    private static class AoMudar implements DocumentListener {
        private final Runnable acao;

        AoMudar(Runnable acao) {
            this.acao = acao;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            acao.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            acao.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            acao.run();
        }
    }

    static void configurarAparencia() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // Se não der, segue com a aparência padrão.
        }
        UIManager.put("ToolTip.background", Tema.ELEVADO);
        UIManager.put("ToolTip.foreground", Tema.TEXTO);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA_FORTE),
                new EmptyBorder(6, 8, 6, 8)));
        UIManager.put("ToolTip.font", Tema.sans(Font.PLAIN, 13f));
        UIManager.put("Panel.background", Tema.FUNDO);
        UIManager.put("Button.select", new Color(0, 0, 0, 0));
        UIManager.put("ToggleButton.select", new Color(0, 0, 0, 0));
    }

    public static void main(String[] args) {
        // Precisa vir antes de qualquer janela ser criada.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // A versão web (CheerpJ) passa -Dcifra.web=true: a janela ocupa a página toda.
        final boolean naWeb = Boolean.getBoolean("cifra.web");

        SwingUtilities.invokeLater(() -> {
            configurarAparencia();
            InterfaceCifraCesar janela = new InterfaceCifraCesar();
            if (naWeb) {
                janela.setUndecorated(true);
                janela.setMinimumSize(new Dimension(320, 240));
                janela.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
            janela.setVisible(true);
        });
    }
}
