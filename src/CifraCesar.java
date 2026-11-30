import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lógica da Cifra de César, separada da interface.
 *
 * O texto é convertido para maiúsculas e os acentos são removidos (Á → A, Ç → C),
 * para que nenhuma letra escape da cifra. Espaços, números e pontuação ficam como estão.
 */
public final class CifraCesar {

    public static final int TAMANHO_ALFABETO = 26;

    /** Frequência aproximada das letras em textos em português (A–Z, em %). */
    private static final double[] FREQUENCIA_PT = {
            14.63, 1.04, 3.88, 4.99, 12.57, 1.02, 1.30, 1.28, 6.18, 0.40, 0.02, 2.78, 4.74,
            5.05, 10.73, 2.52, 1.20, 6.53, 7.81, 4.34, 4.63, 1.67, 0.01, 0.21, 0.01, 0.47
    };

    /** Palavras muito comuns em português, usadas para reforçar a pontuação. */
    private static final Set<String> PALAVRAS_COMUNS = new HashSet<String>();

    static {
        String[] palavras = {
                "DE", "A", "O", "QUE", "E", "DO", "DA", "EM", "UM", "PARA", "COM", "NAO", "UMA",
                "OS", "NO", "SE", "NA", "POR", "MAIS", "AS", "DOS", "COMO", "MAS", "AO", "ELE",
                "DAS", "SEU", "SUA", "OU", "QUANDO", "MUITO", "NOS", "JA", "EU", "TAMBEM", "SO",
                "PELO", "PELA", "ATE", "ISSO", "ELA", "ENTRE", "SEM", "MESMO", "AOS", "SEUS",
                "QUEM", "NAS", "ME", "ESSE", "ESTA", "VOCE", "ESTE", "TEM", "SER", "FOI", "SAO"
        };
        Collections.addAll(PALAVRAS_COMUNS, palavras);
    }

    private CifraCesar() {
    }

    /** Leva qualquer chave (negativa ou maior que 25) para o intervalo 0–25. */
    public static int normalizarChave(int chave) {
        return ((chave % TAMANHO_ALFABETO) + TAMANHO_ALFABETO) % TAMANHO_ALFABETO;
    }

    /** Maiúsculas e sem acentos: "Ação" → "ACAO". */
    public static String prepararTexto(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcentos.toUpperCase();
    }

    public static String criptografar(String texto, int chave) {
        return deslocar(texto, normalizarChave(chave));
    }

    public static String descriptografar(String texto, int chave) {
        return deslocar(texto, normalizarChave(-chave));
    }

    private static String deslocar(String texto, int deslocamento) {
        String preparado = prepararTexto(texto);
        StringBuilder resultado = new StringBuilder(preparado.length());

        for (int i = 0; i < preparado.length(); i++) {
            char caractere = preparado.charAt(i);
            if (caractere >= 'A' && caractere <= 'Z') {
                int novaPosicao = (caractere - 'A' + deslocamento) % TAMANHO_ALFABETO;
                resultado.append((char) ('A' + novaPosicao));
            } else {
                resultado.append(caractere);
            }
        }
        return resultado.toString();
    }

    /** Conta quantas letras A–Z o texto tem depois de preparado. */
    public static int contarLetras(String texto) {
        String preparado = prepararTexto(texto);
        int total = 0;
        for (int i = 0; i < preparado.length(); i++) {
            char c = preparado.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                total++;
            }
        }
        return total;
    }

    /** Resultado de uma tentativa de quebra com uma chave específica. */
    public static final class Tentativa {
        public final int chave;
        public final String texto;
        public final double pontuacao;

        Tentativa(int chave, String texto, double pontuacao) {
            this.chave = chave;
            this.texto = texto;
            this.pontuacao = pontuacao;
        }
    }

    /**
     * Testa as 25 chaves possíveis e ordena da mais provável para a menos provável.
     * A pontuação combina o qui-quadrado das frequências de letras com a proporção
     * de palavras comuns do português encontradas no texto (quanto menor, melhor).
     */
    public static List<Tentativa> testarTodasAsChaves(String textoCifrado) {
        List<Tentativa> tentativas = new ArrayList<Tentativa>();
        for (int chave = 1; chave < TAMANHO_ALFABETO; chave++) {
            String texto = descriptografar(textoCifrado, chave);
            tentativas.add(new Tentativa(chave, texto, pontuar(texto)));
        }
        Collections.sort(tentativas, new Comparator<Tentativa>() {
            @Override
            public int compare(Tentativa a, Tentativa b) {
                return Double.compare(a.pontuacao, b.pontuacao);
            }
        });
        return tentativas;
    }

    static double pontuar(String texto) {
        int[] contagem = new int[TAMANHO_ALFABETO];
        int total = 0;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                contagem[c - 'A']++;
                total++;
            }
        }
        if (total == 0) {
            return Double.MAX_VALUE;
        }

        double quiQuadrado = 0;
        for (int i = 0; i < TAMANHO_ALFABETO; i++) {
            double esperado = total * FREQUENCIA_PT[i] / 100.0;
            double diferenca = contagem[i] - esperado;
            quiQuadrado += (diferenca * diferenca) / esperado;
        }

        int palavrasReconhecidas = 0;
        int palavras = 0;
        for (String palavra : texto.split("[^A-Z]+")) {
            if (palavra.isEmpty()) {
                continue;
            }
            palavras++;
            if (PALAVRAS_COMUNS.contains(palavra)) {
                palavrasReconhecidas++;
            }
        }
        double proporcao = palavras == 0 ? 0 : (double) palavrasReconhecidas / palavras;

        // Normaliza o qui-quadrado pelo tamanho e dá peso forte às palavras reconhecidas.
        return (quiQuadrado / total) * (1.0 - 0.8 * proporcao);
    }
}
