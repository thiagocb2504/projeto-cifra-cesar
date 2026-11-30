import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Componentes Swing desenhados à mão para seguir o tema escuro. */
final class Componentes {

    private Componentes() {
    }

    // ------------------------------------------------------------------ Cartão

    /** Painel com cantos arredondados e borda sutil. */
    static class Cartao extends JPanel {
        Cartao(int espacamento) {
            super(new BorderLayout(0, 14));
            setOpaque(false);
            setBorder(new EmptyBorder(espacamento, espacamento, espacamento, espacamento));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(
                    0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, Tema.RAIO * 2, Tema.RAIO * 2);
            g2.setColor(Tema.CARTAO);
            g2.fill(forma);
            g2.setColor(Tema.BORDA);
            g2.draw(forma);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ Botão

    enum Variante { PRIMARIO, SECUNDARIO, FANTASMA }

    /** Botão arredondado com estados de hover, pressionado, foco e desabilitado. */
    static class Botao extends JButton {
        private final Variante variante;

        Botao(String texto, Variante variante) {
            super(texto);
            this.variante = variante;
            setFont(Tema.sans(Font.BOLD, 13f));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setForeground(variante == Variante.PRIMARIO ? Tema.SOBRE_DESTAQUE : Tema.TEXTO);
            addFocusListener(new RepintarNoFoco(this));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width, 40), Math.max(d.height, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            boolean hover = getModel().isRollover();
            boolean pressionado = getModel().isArmed() && getModel().isPressed();
            boolean ativo = isEnabled();

            Color fundo = null;
            Color borda = null;
            switch (variante) {
                case PRIMARIO:
                    fundo = !ativo ? Tema.ELEVADO
                            : pressionado ? Tema.DESTAQUE_PRESSIONADO
                            : hover ? Tema.DESTAQUE_HOVER : Tema.DESTAQUE;
                    break;
                case SECUNDARIO:
                    fundo = pressionado ? Tema.BORDA : hover ? Tema.ELEVADO : Tema.CAMPO;
                    borda = hover && ativo ? Tema.BORDA_FORTE : Tema.BORDA;
                    break;
                default:
                    fundo = pressionado ? Tema.BORDA : hover && ativo ? Tema.ELEVADO : null;
                    break;
            }

            int w = getWidth();
            int h = getHeight();
            int raio = Tema.RAIO_PEQUENO * 2;
            if (fundo != null) {
                g2.setColor(fundo);
                g2.fillRoundRect(0, 0, w, h, raio, raio);
            }
            if (borda != null) {
                g2.setColor(borda);
                g2.drawRoundRect(0, 0, w - 1, h - 1, raio, raio);
            }
            if (isFocusOwner()) {
                desenharFoco(g2, 0, 0, w, h, raio);
            }
            g2.dispose();

            if (!ativo) {
                setForeground(Tema.TEXTO_APAGADO);
            } else {
                setForeground(variante == Variante.PRIMARIO ? Tema.SOBRE_DESTAQUE : Tema.TEXTO);
            }
            super.paintComponent(g);
        }
    }

    static void desenharFoco(Graphics2D g2, int x, int y, int w, int h, int raio) {
        g2.setColor(Tema.FOCO);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, raio - 2, raio - 2);
    }

    private static class RepintarNoFoco extends FocusAdapter {
        private final JComponent alvo;

        RepintarNoFoco(JComponent alvo) {
            this.alvo = alvo;
        }

        @Override
        public void focusGained(FocusEvent e) {
            alvo.repaint();
        }

        @Override
        public void focusLost(FocusEvent e) {
            alvo.repaint();
        }
    }

    // ------------------------------------------------------------- Segmentado

    enum EstiloSegmentado { PILULA, ABA }

    /**
     * Grupo de opções exclusivas (como abas ou um seletor). As setas do teclado
     * trocam a opção selecionada quando o grupo tem o foco.
     */
    static class Segmentado extends JPanel {
        private final EstiloSegmentado estilo;
        private final ButtonGroup grupo = new ButtonGroup();
        private final List<JToggleButton> opcoes = new ArrayList<JToggleButton>();

        Segmentado(EstiloSegmentado estilo) {
            super(new GridLayout(1, 0, estilo == EstiloSegmentado.ABA ? 4 : 2, 0));
            this.estilo = estilo;
            setOpaque(false);
            setBorder(estilo == EstiloSegmentado.PILULA
                    ? new EmptyBorder(3, 3, 3, 3) : new EmptyBorder(0, 0, 0, 0));
        }

        JToggleButton adicionar(String texto) {
            final JToggleButton opcao = new OpcaoSegmentada(texto, estilo);
            grupo.add(opcao);
            opcoes.add(opcao);
            add(opcao);
            if (opcoes.size() == 1) {
                opcao.setSelected(true);
            }

            opcao.getInputMap().put(KeyStroke.getKeyStroke("RIGHT"), "proxima");
            opcao.getInputMap().put(KeyStroke.getKeyStroke("LEFT"), "anterior");
            opcao.getActionMap().put("proxima", new Mover(1));
            opcao.getActionMap().put("anterior", new Mover(-1));
            return opcao;
        }

        int selecionado() {
            for (int i = 0; i < opcoes.size(); i++) {
                if (opcoes.get(i).isSelected()) {
                    return i;
                }
            }
            return -1;
        }

        void selecionar(int indice) {
            JToggleButton alvo = opcoes.get(indice);
            if (!alvo.isSelected()) {
                alvo.doClick(0);
            }
        }

        private class Mover extends AbstractAction {
            private final int passo;

            Mover(int passo) {
                this.passo = passo;
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                int atual = Math.max(0, selecionado());
                int proximo = (atual + passo + opcoes.size()) % opcoes.size();
                selecionar(proximo);
                opcoes.get(proximo).requestFocusInWindow();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (estilo == EstiloSegmentado.PILULA) {
                Graphics2D g2 = Tema.suavizar(g);
                int raio = Tema.RAIO_PEQUENO * 2;
                g2.setColor(Tema.CAMPO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
                g2.setColor(Tema.BORDA);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
                g2.dispose();
            }
        }
    }

    private static class OpcaoSegmentada extends JToggleButton {
        private final EstiloSegmentado estilo;

        OpcaoSegmentada(String texto, EstiloSegmentado estilo) {
            super(texto);
            this.estilo = estilo;
            setFont(Tema.sans(Font.BOLD, estilo == EstiloSegmentado.ABA ? 14f : 13f));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(estilo == EstiloSegmentado.ABA
                    ? new EmptyBorder(10, 16, 12, 16) : new EmptyBorder(7, 16, 7, 16));
            addFocusListener(new RepintarNoFoco(this));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            boolean selecionado = isSelected();
            boolean hover = getModel().isRollover();

            if (estilo == EstiloSegmentado.PILULA) {
                int raio = (Tema.RAIO_PEQUENO - 2) * 2;
                if (selecionado) {
                    g2.setColor(Tema.DESTAQUE);
                    g2.fillRoundRect(0, 0, w, h, raio, raio);
                } else if (hover) {
                    g2.setColor(Tema.ELEVADO);
                    g2.fillRoundRect(0, 0, w, h, raio, raio);
                }
                setForeground(selecionado ? Tema.SOBRE_DESTAQUE
                        : hover ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                if (isFocusOwner()) {
                    desenharFoco(g2, 0, 0, w, h, raio);
                }
            } else {
                int raio = Tema.RAIO_PEQUENO * 2;
                if (hover && !selecionado) {
                    g2.setColor(Tema.CARTAO);
                    g2.fillRoundRect(0, 0, w, h - 4, raio, raio);
                }
                if (selecionado) {
                    g2.setColor(Tema.DESTAQUE);
                    g2.fillRoundRect(12, h - 3, w - 24, 3, 3, 3);
                }
                setForeground(selecionado || hover ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                if (isFocusOwner()) {
                    desenharFoco(g2, 0, 0, w, h - 4, raio);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------ Caixa de texto

    /** Área de texto com placeholder, cores do tema e borda que acende no foco. */
    static class CaixaTexto extends JPanel {
        private final AreaComDica area;
        private final JScrollPane rolagem;

        CaixaTexto(String dica, boolean editavel) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(new EmptyBorder(2, 2, 2, 2));

            area = new AreaComDica(dica);
            area.setEditable(editavel);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(Tema.mono(Font.PLAIN, 15f));
            area.setForeground(Tema.TEXTO);
            area.setBackground(Tema.CAMPO);
            area.setCaretColor(Tema.DESTAQUE);
            area.setSelectionColor(Tema.DESTAQUE_SUAVE);
            area.setSelectedTextColor(Tema.TEXTO);
            area.setBorder(new EmptyBorder(12, 14, 12, 14));
            area.addFocusListener(new RepintarNoFoco(this));
            area.getAccessibleContext().setAccessibleDescription(dica);

            rolagem = new JScrollPane(area);
            estilizarRolagem(rolagem, Tema.CAMPO);
            add(rolagem, BorderLayout.CENTER);
        }

        JTextArea area() {
            return area;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            int raio = Tema.RAIO_PEQUENO * 2;
            g2.setColor(Tema.CAMPO);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
            if (area.isFocusOwner()) {
                g2.setColor(area.isEditable() ? Tema.DESTAQUE : Tema.BORDA_FORTE);
                g2.setStroke(new BasicStroke(1.5f));
            } else {
                g2.setColor(Tema.BORDA);
            }
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
            g2.dispose();
        }
    }

    private static class AreaComDica extends JTextArea {
        private final String dica;

        AreaComDica(String dica) {
            this.dica = dica;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getDocument().getLength() == 0 && dica != null) {
                Graphics2D g2 = Tema.suavizar(g);
                g2.setColor(Tema.TEXTO_APAGADO);
                g2.setFont(Tema.sans(Font.PLAIN, 14f));
                Insets in = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dica, in.left, in.top + fm.getAscent());
                g2.dispose();
            }
        }
    }

    // ---------------------------------------------------------------- Rolagem

    static void estilizarRolagem(JScrollPane rolagem, Color fundo) {
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setViewportBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(true);
        rolagem.getViewport().setBackground(fundo);
        rolagem.setBackground(fundo);
        rolagem.getVerticalScrollBar().setUI(new BarraRolagemUI(fundo));
        rolagem.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        rolagem.getVerticalScrollBar().setOpaque(false);
        rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    }

    private static class BarraRolagemUI extends BasicScrollBarUI {
        private final Color fundo;

        BarraRolagemUI(Color fundo) {
            this.fundo = fundo;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return botaoVazio();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return botaoVazio();
        }

        private JButton botaoVazio() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(fundo);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = Tema.suavizar(g);
            g2.setColor(isThumbRollover() ? Tema.TEXTO_APAGADO : Tema.BORDA_FORTE);
            g2.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 6, 6);
            g2.dispose();
        }

        @Override
        protected void configureScrollBarColors() {
            super.configureScrollBarColors();
            trackColor = fundo;
        }
    }

    // ----------------------------------------------------------------- Slider

    static class SliderUI extends BasicSliderUI {
        private static final int TAMANHO_PEGADOR = 18;

        SliderUI(JSlider slider) {
            super(slider);
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(TAMANHO_PEGADOR, TAMANHO_PEGADOR);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            int y = trackRect.y + trackRect.height / 2 - 3;
            g2.setColor(Tema.ELEVADO);
            g2.fillRoundRect(trackRect.x, y, trackRect.width, 6, 6, 6);
            int preenchido = thumbRect.x + thumbRect.width / 2 - trackRect.x;
            g2.setColor(Tema.DESTAQUE);
            g2.fillRoundRect(trackRect.x, y, Math.max(preenchido, 6), 6, 6, 6);
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            int x = thumbRect.x + (thumbRect.width - TAMANHO_PEGADOR) / 2;
            int y = thumbRect.y + (thumbRect.height - TAMANHO_PEGADOR) / 2;
            if (slider.hasFocus()) {
                g2.setColor(Tema.DESTAQUE_SUAVE);
                g2.fillOval(x - 5, y - 5, TAMANHO_PEGADOR + 10, TAMANHO_PEGADOR + 10);
            }
            g2.setColor(Tema.TEXTO);
            g2.fillOval(x, y, TAMANHO_PEGADOR, TAMANHO_PEGADOR);
            g2.setColor(Tema.DESTAQUE);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x + 1, y + 1, TAMANHO_PEGADOR - 3, TAMANHO_PEGADOR - 3);
            g2.dispose();
        }

        @Override
        public void paintFocus(Graphics g) {
            // O foco é desenhado como um halo em volta do pegador.
        }

        @Override
        protected void scrollDueToClickInTrack(int direction) {
            // Clicar na trilha pula direto para a posição clicada, em vez de andar 1 em 1.
            int valor = valueForXPosition(slider.getMousePosition() != null
                    ? slider.getMousePosition().x : thumbRect.x);
            slider.setValue(valor);
        }
    }

    // ------------------------------------------------------- Faixa do alfabeto

    /**
     * Mostra como cada letra vira outra com a chave atual. As letras presentes no
     * texto de entrada ficam em destaque.
     */
    static class FaixaAlfabeto extends JComponent {
        private int deslocamento = 3;
        private Set<Character> usadas = new HashSet<Character>();

        FaixaAlfabeto() {
            setFont(Tema.mono(Font.BOLD, 14f));
            setPreferredSize(new Dimension(600, 62));
            setMinimumSize(new Dimension(300, 62));
            setToolTipText("Mapa de substituição: letra de cima vira a letra de baixo");
        }

        /** Deslocamento efetivo: +chave para cifrar, -chave para decifrar. */
        void setDeslocamento(int deslocamento) {
            this.deslocamento = CifraCesar.normalizarChave(deslocamento);
            repaint();
        }

        void setTexto(String texto) {
            Set<Character> novas = new HashSet<Character>();
            String preparado = CifraCesar.prepararTexto(texto);
            for (int i = 0; i < preparado.length(); i++) {
                char c = preparado.charAt(i);
                if (c >= 'A' && c <= 'Z') {
                    novas.add(c);
                }
            }
            usadas = novas;
            repaint();
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int largura = getWidth() / CifraCesar.TAMANHO_ALFABETO;
            if (largura <= 0) {
                return null;
            }
            int i = Math.min(e.getX() / largura, CifraCesar.TAMANHO_ALFABETO - 1);
            char de = (char) ('A' + i);
            char para = (char) ('A' + (i + deslocamento) % CifraCesar.TAMANHO_ALFABETO);
            return de + " vira " + para;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            int n = CifraCesar.TAMANHO_ALFABETO;
            float largura = getWidth() / (float) n;
            int h = getHeight();
            int meio = h / 2;
            FontMetrics fm = g2.getFontMetrics(getFont());
            g2.setFont(getFont());

            for (int i = 0; i < n; i++) {
                char de = (char) ('A' + i);
                char para = (char) ('A' + (i + deslocamento) % n);
                boolean emUso = usadas.contains(de);
                int x = Math.round(i * largura);
                int w = Math.round((i + 1) * largura) - x;

                if (emUso) {
                    g2.setColor(Tema.DESTAQUE_TINTA);
                    g2.fillRoundRect(x + 1, 0, w - 2, h, 10, 10);
                }

                g2.setColor(emUso ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                desenharCentralizado(g2, fm, String.valueOf(de), x, w, meio - 6);

                // pequena seta para baixo
                int cx = x + w / 2;
                g2.setColor(emUso ? Tema.DESTAQUE : Tema.BORDA_FORTE);
                g2.fillPolygon(new int[]{cx - 3, cx + 3, cx}, new int[]{meio - 1, meio - 1, meio + 3}, 3);

                g2.setColor(emUso ? Tema.DESTAQUE_HOVER : Tema.TEXTO_APAGADO);
                desenharCentralizado(g2, fm, String.valueOf(para), x, w, h - 8);
            }
            g2.dispose();
        }

        private static void desenharCentralizado(Graphics2D g2, FontMetrics fm, String s,
                                                 int x, int w, int linhaBase) {
            int largura = fm.stringWidth(s);
            g2.drawString(s, x + (w - largura) / 2, linhaBase);
        }
    }
}
