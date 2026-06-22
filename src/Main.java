import java.util.Scanner;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        System.out.println("Digite o primeiro número:");
        double num1 = scanner.nextDouble();

        System.out.println("Digite o segundo número:");
        double num2 = scanner.nextDouble();

        String binario1 = padrãoIEEE754(num1);
        String binario2 = padrãoIEEE754(num2);

        System.out.println("\nQual operação deseja realizar?");
        System.out.println("[1] - Soma");
        System.out.println("[2] - Subtração");

        int operacao = scanner.nextInt();
        operacoesIEEE754(binario1, binario2, operacao);

        System.out.println("\nResultado obtido com a operação normal da linguagem: ");
        switch (operacao) {
            case 1:
                double resultado = num1 + num2;
                System.out.println(num1 + " + " + num2 + " = " + resultado);
                break;
            case 2:
                resultado = num1 - num2;
                System.out.println(num1 + " - " + num2 + " = " + resultado);
                break;
        }
        scanner.close();
    }

    // Função de conversão da parte inteira do número para binário
    public static String converterParteInteira(int inteiro) {
        StringBuilder binario = new StringBuilder();

        if (inteiro == 0) {
            return "0";
        }

        while (inteiro > 0) {
            int resto = inteiro % 2;
            binario.insert(0, resto);
            inteiro /= 2;
        }

        return binario.toString();
    }

    // Função de conversão da parte fracionária do número para binário
    public static String converterParteFracionaria(double fracionario) {
        StringBuilder binario = new StringBuilder();
        int limiteBits = 32;

        while (fracionario > 0 && binario.length() < limiteBits) {
            fracionario = fracionario * 2;
            int bit = (int) fracionario;
            binario.append(bit);
            fracionario = fracionario - bit;
        }

        return binario.toString();
    }

    // Função que converte os números para o padrão IEEE 754, separando o bit de sinal, os bits de expoente e os bits da mantissa.
    public static String padrãoIEEE754(double numero) {

        if (numero == 0.0) {
            System.out.println("\n---------- Padrão IEEE 754 ----------");
            System.out.println("0.0 em binário equivale a 0.0");
            System.out.println("Sinal: 0");
            System.out.println("Expoente: 00000000");
            System.out.println("Mantissa: 00000000000000000000000");
            return "00000000000000000000000000000000";
        }

        String sinal;

        if (numero < 0) {
            sinal = "1";
        } else {
            sinal = "0";
        }

        double numPositivo = Math.abs(numero);

        int parteInteira = (int) numPositivo;
        double parteFracionaria = numPositivo - parteInteira;

        String binarioInteiro = converterParteInteira(parteInteira);
        String binarioFracionario = converterParteFracionaria(parteFracionaria);

        String binario = binarioInteiro + "." + binarioFracionario;

        int expoente;
        String mantissa;

        if (parteInteira > 0) {
            expoente = binarioInteiro.length() - 1;
            mantissa = binarioInteiro.substring(1) + binarioFracionario;
        } else {
            int primeiroUm = binarioFracionario.indexOf('1');
            expoente = -(primeiroUm + 1);
            mantissa = binarioFracionario.substring(primeiroUm + 1);
        }

        int expoenteComBias = expoente + 127;
        String expoenteBinario = converterParteInteira(expoenteComBias);

        while (expoenteBinario.length() < 8) {
            expoenteBinario = "0" + expoenteBinario;
        }

        while (mantissa.length() < 23) {
            mantissa = mantissa + "0";
        }

        if (mantissa.length() > 23){
            mantissa = mantissa.substring(0, 23);
        }

        System.out.println("\n---------- Padrão IEEE 754 ----------");
        System.out.println(numero + " em binário equivale a: " + binario);
        System.out.println("Sinal: " + sinal);
        System.out.println("Expoente: " + expoenteBinario);
        System.out.println("Mantissa: " + mantissa);

        return sinal + expoenteBinario + mantissa;

    }

    // Função que alinha as mantissas e chama as funções das operações.
    public static void operacoesIEEE754(String binario1, String binario2, int operacao) {
        String sinal1 = binario1.substring(0, 1);
        String expoente1 = binario1.substring(1, 9);
        String mantissa1 = binario1.substring(9, 32);
        String normalizado1 = "1" + mantissa1;

        String sinal2 = binario2.substring(0, 1);
        String expoente2 = binario2.substring(1, 9);
        String mantissa2 = binario2.substring(9, 32);
        String normalizado2 = "1" + mantissa2;

        int expoenteDecimal1 = Integer.parseInt(expoente1, 2) - 127;
        int expoenteDecimal2 = Integer.parseInt(expoente2, 2) - 127;
        int diferencaExpoente = Math.abs(expoenteDecimal1 - expoenteDecimal2);

        String mantissaAlinhada1 = normalizado1;
        String mantissaAlinhada2 = normalizado2;

        int expoente = Math.max(expoenteDecimal1, expoenteDecimal2);

        if (expoenteDecimal1 > expoenteDecimal2) {
            mantissaAlinhada2 = deslocarDireita(mantissaAlinhada2, diferencaExpoente);
        } else if (expoenteDecimal2 > expoenteDecimal1) {
            mantissaAlinhada1 = deslocarDireita(mantissaAlinhada1, diferencaExpoente);
        }

        while (mantissaAlinhada1.length() < mantissaAlinhada2.length()) {
            mantissaAlinhada1 = mantissaAlinhada1 + "0";
        }
        while (mantissaAlinhada2.length() < mantissaAlinhada1.length()) {
            mantissaAlinhada2 = mantissaAlinhada2 + "0";
        }

        boolean maior = (expoenteDecimal1 > expoenteDecimal2)
                || (expoenteDecimal1 == expoenteDecimal2 && mantissaAlinhada1.compareTo(mantissaAlinhada2) >= 0);

        if (operacao == 1) {

            String resultado;

            if (sinal1.equals(sinal2)) {
                resultado = somaBinario(mantissaAlinhada1, mantissaAlinhada2);
                renormalizacao(resultado, expoente, sinal1, mantissaAlinhada1.length());
            } else {
                if (maior) {
                    resultado = subtracaoBinario(mantissaAlinhada1, mantissaAlinhada2);
                    renormalizacao(resultado, expoente, sinal1, mantissaAlinhada1.length());
                } else {
                    resultado = subtracaoBinario(mantissaAlinhada2, mantissaAlinhada1);
                    renormalizacao(resultado, expoente, sinal2, mantissaAlinhada1.length());
                }
            }

        } else if (operacao == 2) {

            String sinal2Invertido;

            if (sinal2.equals("0")) {
                sinal2Invertido = "1";
            } else {
                sinal2Invertido = "0";
            }

            String resultado;

            if (sinal1.equals(sinal2Invertido)) {
                resultado = somaBinario(mantissaAlinhada1, mantissaAlinhada2);
                renormalizacao(resultado, expoente, sinal1, mantissaAlinhada1.length());
            } else {
                if (maior) {
                    resultado = subtracaoBinario(mantissaAlinhada1, mantissaAlinhada2);
                    renormalizacao(resultado, expoente, sinal1, mantissaAlinhada1.length());
                } else {
                    resultado = subtracaoBinario(mantissaAlinhada2, mantissaAlinhada1);
                    renormalizacao(resultado, expoente, sinal2, mantissaAlinhada1.length());
                }
            }
        }
    }

    // Função para soma de números binários
    public static String somaBinario(String binario1, String binario2) {
        int tamanhoMaximo = Math.max(binario1.length(), binario2.length());

        StringBuilder b1 = new StringBuilder(binario1);
        StringBuilder b2 = new StringBuilder(binario2);

        while (b1.length() < tamanhoMaximo) {
            b1.insert(0, "0");
        }

        while (b2.length() < tamanhoMaximo) {
            b2.insert(0, "0");
        }

        StringBuilder resultado = new StringBuilder();
        int carry = 0;

        for (int i = tamanhoMaximo - 1; i >= 0; i--) {
            int bit1 = b1.charAt(i) - '0';
            int bit2 = b2.charAt(i) - '0';

            int soma = bit1 + bit2 + carry;
            resultado.insert(0, soma % 2);
            carry = soma / 2;
        }

        if (carry > 0) {
            resultado.insert(0, carry);
        }

        return resultado.toString();
    }

    // Função que renormaliza o número de volta ao padrão IEEE 754 após as operações.
    public static void renormalizacao(String resultado, int expoente, String sinal, int tamanhoOriginal) {

        if (resultado.matches("0+")) {
            System.out.println("\n---------- Padrão IEEE 754 ----------");
            System.out.println("Sinal: 0");
            System.out.println("Expoente: 00000000");
            System.out.println("Mantissa: 00000000000000000000000");
            System.out.println("Resultado final em binário: 0 | 00000000 | 00000000000000000000000");
            System.out.println("Resultado final em decimal: 0.0");
            return;
        }

        String mantissa;
        int novoExpoente = expoente;

        if (resultado.length() > tamanhoOriginal){
            novoExpoente = expoente + 1;
            mantissa = resultado.substring(1);
        } else {
            int primeiroUm = resultado.indexOf('1');
            if (primeiroUm == -1){
                novoExpoente = 0;
                mantissa = "00000000000000000000000";
            } else {
                novoExpoente = expoente - primeiroUm;
                if (primeiroUm + 1 < resultado.length()){
                    mantissa = resultado.substring(primeiroUm + 1);
                } else {
                    mantissa = "";
                }
            }
        }

        StringBuilder string = new StringBuilder(mantissa);
        while (string.length() < 23){
            string.append("0");
        }
        mantissa = string.substring(0, 23);

        int expoenteComBias = novoExpoente + 127;

        String expoenteBinario = converterParteInteira(expoenteComBias);
        while (expoenteBinario.length() < 8) {
            expoenteBinario = "0" + expoenteBinario;
        }

        if (expoenteBinario.length() > 8) {
            expoenteBinario = expoenteBinario.substring(expoenteBinario.length() - 8);
        }

        double decimalResultado = converterParaDecimal(sinal, expoenteBinario, mantissa);

        System.out.println("\n---------- Padrão IEEE 754 ----------");
        System.out.println("Sinal: " + sinal);
        System.out.println("Expoente: " + expoenteBinario);
        System.out.println("Mantissa: " + mantissa);
        System.out.println("Resultado final em binário: " + sinal + " | " + expoenteBinario + " | " + mantissa);
        System.out.println("Resultado final em decimal: " + decimalResultado);
    }

    // Função para subtração de números binários
    public static String subtracaoBinario(String binario1, String binario2) {
        int tamanho = Math.max(binario1.length(), binario2.length());

        StringBuilder b1 = new StringBuilder(binario1);
        StringBuilder b2 = new StringBuilder(binario2);

        while (b1.length() < tamanho) {
            b1.insert(0, "0");
        }
        while (b2.length() < tamanho) {
            b2.insert(0, "0");
        }

        StringBuilder resultado = new StringBuilder();
        int emprestimo = 0;

        for (int i = tamanho - 1; i >= 0; i--) {
            int bit1 = b1.charAt(i) - '0';
            int bit2 = b2.charAt(i) - '0';

            int diferenca = bit1 - bit2 - emprestimo;

            if (diferenca < 0) {
                diferenca += 2;
                emprestimo = 1;
            } else {
                emprestimo = 0;
            }

            resultado.insert(0, diferenca);
        }

        return resultado.toString();
    }

    // Função que desloca a vírgula para a direita para o alinhamento das mantissas.
    public static String deslocarDireita(String mantissa, int casas) {
        for (int i = 0; i < casas; i++) {
            mantissa = "0" + mantissa;
        }
        return mantissa;
    }

    // Função de conversão do número binário para decimal.
    public static double converterParaDecimal(String sinal, String expoente, String mantissaString) {
        int expoenteFinal = Integer.parseInt(expoente, 2) - 127;

        double mantissa = 1.0;
        for (int i = 0; i < mantissaString.length(); i++) {
            if (mantissaString.charAt(i) == '1') {
                mantissa += Math.pow(2, -(i + 1));
            }
        }

        double resultado = mantissa * Math.pow(2, expoenteFinal);
        if (sinal.equals("1")) {
            return -resultado;
        } else {
            return resultado;
        }
    }
}