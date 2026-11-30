import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Cores, fontes e medidas da interface, em um lugar só. */
final class Tema {

    // Superfícies
    static final Color FUNDO = new Color(0x0F172A);
    static final Color CARTAO = new Color(0x1B2336);
    static final Color CAMPO = new Color(0x111A2B);
    static final Color ELEVADO = new Color(0x272F42);

    // Bordas
    static final Color BORDA = new Color(0x2C3850);
    static final Color BORDA_FORTE = new Color(0x475569);

    // Texto
    static final Color TEXTO = new Color(0xF8FAFC);
    static final Color TEXTO_SUAVE = new Color(0x94A3B8);
    static final Color TEXTO_APAGADO = new Color(0x64748B);

    // Destaque (verde)
    static final Color DESTAQUE = new Color(0x22C55E);
    static final Color DESTAQUE_HOVER = new Color(0x4ADE80);
    static final Color DESTAQUE_PRESSIONADO = new Color(0x16A34A);
    static final Color SOBRE_DESTAQUE = new Color(0x0F172A);
    static final Color DESTAQUE_SUAVE = new Color(0x14532D);
    static final Color DESTAQUE_TINTA = new Color(0x163126);
    static final Color FOCO = new Color(0x86EFAC);

    static final int RAIO = 14;
    static final int RAIO_PEQUENO = 10;

    static final String FAMILIA_SANS = escolherFonte(
            "IBM Plex Sans", "Inter", "Segoe UI", "SF Pro Text", "Helvetica Neue",
            "Noto Sans", "DejaVu Sans", Font.SANS_SERIF);

    static final String FAMILIA_MONO = escolherFonte(
            "JetBrains Mono", "Cascadia Mono", "Cascadia Code", "Consolas", "Menlo",
            "DejaVu Sans Mono", Font.MONOSPACED);

    private Tema() {
    }

    static Font sans(int estilo, float tamanho) {
        return new Font(FAMILIA_SANS, estilo, Math.round(tamanho)).deriveFont(tamanho);
    }

    static Font mono(int estilo, float tamanho) {
        return new Font(FAMILIA_MONO, estilo, Math.round(tamanho)).deriveFont(tamanho);
    }

    /** Liga a suavização de bordas e de texto para desenhos personalizados. */
    static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g2;
    }

    private static String escolherFonte(String... candidatas) {
        // No navegador (CheerpJ) só existem as fontes lógicas do Java, e listar as
        // fontes instaladas é lento; usa direto a fonte lógica (a última da lista).
        if (Boolean.getBoolean("cifra.web")) {
            return candidatas[candidatas.length - 1];
        }
        Set<String> instaladas;
        try {
            instaladas = new HashSet<String>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getAvailableFontFamilyNames()));
        } catch (RuntimeException e) {
            return candidatas[candidatas.length - 1];
        }
        for (String nome : candidatas) {
            if (instaladas.contains(nome)) {
                return nome;
            }
        }
        return candidatas[candidatas.length - 1];
    }
}
