package src;

import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Calculadora profissional: operações básicas, porcentagem,
 * finanças empresariais, engenharia e conversão de medidas.
 */
public class Calculadora {

    private static final String[] OPERADORES = {"+", "-", "*", "/"};

    private static final String[] OPCOES = {
        "Soma (+)", "Subtração (-)", "Multiplicação (*)", "Divisão (/)",
        "Porcentagem: X% de um valor", "Acréscimo: valor + X%", "Desconto: valor - X%",
        "X é quantos % de Y?", "Juros simples", "Margem de lucro (%)", "Markup (%)",
        "Regra de três simples", "Potência (base^expoente)", "Raiz quadrada", "Média aritmética",
        "Área do retângulo", "Área do círculo", "Pitágoras (hipotenusa)", "Conversão °C ↔ °F",
        "Conversão de peso (massa)", "Conversão de volume (litros)", "Conversão de comprimento",
        "Conversão de densidade", "Massa ↔ Volume (densidade)",
        "Conversão de velocidade", "Ponto A → B (tempo / velocidade)"
    };

    private static final String[] SECAO_TITULOS = {
        "Operações Básicas", "Porcentagem", "Finanças / Empresa",
        "Engenharia / Matemática", "Conversão de Medidas"
    };

    /** Agrupa nomes, fatores de conversão e unidade base */
    private record GrupoUnidade(String[] nomes, double[] fatores, String base) {}

    private static final GrupoUnidade PESO = new GrupoUnidade(
        new String[]{"Miligrama (mg)", "Grama (g)", "Quilograma (kg)", "Tonelada (t)", "Libra (lb)", "Onça (oz)"},
        new double[]{0.000001, 0.001, 1.0, 1000.0, 0.45359237, 0.028349523125}, "kg"
    );
    private static final GrupoUnidade VOLUME = new GrupoUnidade(
        new String[]{"Mililitro (mL)", "Litro (L)", "Metro cúbico (m³)", "Galão EUA (gal)", "Onça fluida EUA (fl oz)"},
        new double[]{0.001, 1.0, 1000.0, 3.785411784, 0.0295735295625}, "litro"
    );
    private static final GrupoUnidade COMPRIMENTO = new GrupoUnidade(
        new String[]{"Milímetro (mm)", "Centímetro (cm)", "Metro (m)", "Quilômetro (km)",
                     "Polegada (in)", "Pé (ft)", "Jarda (yd)", "Milha (mi)"},
        new double[]{0.001, 0.01, 1.0, 1000.0, 0.0254, 0.3048, 0.9144, 1609.344}, "metro"
    );
    private static final GrupoUnidade DENSIDADE = new GrupoUnidade(
        new String[]{"kg/L", "g/mL", "g/L", "mg/mL", "lb/gal (EUA)", "lb/ft³"},
        new double[]{1.0, 1.0, 0.001, 0.001, 0.119826427, 0.016018463}, "kg/L"
    );
    private static final GrupoUnidade VELOCIDADE = new GrupoUnidade(
        new String[]{"m/s", "km/h", "Milha/h (mph)", "Nó (knot)", "Pé/s (ft/s)"},
        new double[]{1.0, 1.0 / 3.6, 0.44704, 0.514444, 0.3048}, "m/s"
    );
    private static final GrupoUnidade TEMPO = new GrupoUnidade(
        new String[]{"Segundo (s)", "Minuto (min)", "Hora (h)"},
        new double[]{1.0, 60.0, 3600.0}, "segundo"
    );

    /** Despacha opções 5–26 */
    private static final List<Consumer<Scanner>> ACOES = List.of(
        Calculadora::porcentagemDe, Calculadora::acrescimoPercentual, Calculadora::descontoPercentual,
        Calculadora::qualPorcentagem, Calculadora::jurosSimples, Calculadora::margemLucro,
        Calculadora::markup, Calculadora::regraDeTres, Calculadora::potencia, Calculadora::raizQuadrada,
        Calculadora::mediaAritmetica, Calculadora::areaRetangulo, Calculadora::areaCirculo,
        Calculadora::pitagoras, Calculadora::conversaoTemperatura,
        s -> converterUnidade(s, PESO), s -> converterUnidade(s, VOLUME),
        s -> converterUnidade(s, COMPRIMENTO), s -> converterUnidade(s, DENSIDADE),
        Calculadora::calculoDensidade, s -> converterUnidade(s, VELOCIDADE),
        Calculadora::calculoDeslocamento
    );

    private static final int[][] SECOES = {{0, 4}, {4, 8}, {8, 12}, {12, 19}, {19, 26}};

    public static void main(String[] args) {
        try (Scanner leitor = new Scanner(System.in)) {
            System.out.println(
                "================================================\n" +
                "   CALCULADORA PROFISSIONAL (Java)\n" +
                "   Básica | Finanças | Engenharia | Medidas\n" +
                "================================================"
            );

            for (boolean continuar = true; continuar; ) {
                exibirMenu();
                int opcao = (int) lerNumero(leitor, "Escolha uma opção: ");

                if (opcao >= 1 && opcao <= OPCOES.length) {
                    executarOpcao(leitor, opcao);
                    System.out.println();
                } else if (opcao == 0) {
                    System.out.println("Encerrando a calculadora. Até logo!");
                    continuar = false;
                } else {
                    System.out.println("Opção inválida! Tente novamente.\n");
                }
            }
        }
    }

    private static void exibirMenu() {
        for (int s = 0; s < SECAO_TITULOS.length; s++) {
            imprimirSecao(SECAO_TITULOS[s], SECOES[s][0], SECOES[s][1]);
        }
        System.out.println("0 - Sair");
    }

    private static void imprimirSecao(String titulo, int inicio, int fim) {
        System.out.println("--- " + titulo + " ---");
        for (int i = inicio; i < fim; i++) {
            System.out.println((i + 1) + " - " + OPCOES[i]);
        }
    }

    private static void executarOpcao(Scanner leitor, int opcao) {
        System.out.println("--- " + OPCOES[opcao - 1] + " ---");
        if (opcao <= 4) operacaoBasica(leitor, opcao);
        else ACOES.get(opcao - 5).accept(leitor);
    }

    // ==================== OPERAÇÕES BÁSICAS ====================

    private static void operacaoBasica(Scanner leitor, int opcao) {
        String op = OPERADORES[opcao - 1];
        double a = lerNumero(leitor, "Primeiro número: ");
        double b = lerNumero(leitor, "Segundo número: ");
        double resultado = calcularBasico(a, b, op);
        if (!Double.isNaN(resultado)) {
            System.out.printf("Resultado: %.4f %s %.4f = %.4f%n", a, op, b, resultado);
        }
    }

    private static double calcularBasico(double a, double b, String operador) {
        return switch (operador) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                if (b == 0) System.out.println("Erro: divisão por zero!");
                yield b == 0 ? Double.NaN : a / b;
            }
            // Inalcançável: operador sempre vem de OPERADORES; mantido como defesa.
            default -> 0;
        };
    }

    // ==================== PORCENTAGEM ====================

    private static void porcentagemDe(Scanner leitor) {
        calcularPercentual(leitor, TipoPercentual.DE);
    }

    private static void acrescimoPercentual(Scanner leitor) {
        calcularPercentual(leitor, TipoPercentual.ACRESCIMO);
    }

    private static void descontoPercentual(Scanner leitor) {
        calcularPercentual(leitor, TipoPercentual.DESCONTO);
    }

    private enum TipoPercentual { DE, ACRESCIMO, DESCONTO }

    private static void calcularPercentual(Scanner leitor, TipoPercentual tipo) {
        double percentual, valor;
        if (tipo == TipoPercentual.DE) {
            percentual = lerNumero(leitor, "Percentual (%): ");
            valor = lerNumero(leitor, "Valor base: ");
        } else {
            valor = lerNumero(leitor, "Valor original: ");
            percentual = lerNumero(leitor, tipo == TipoPercentual.ACRESCIMO
                ? "Percentual de acréscimo (%): " : "Percentual de desconto (%): ");
        }
        double resultado = switch (tipo) {
            case DE -> valor * (percentual / 100);
            case ACRESCIMO -> valor * (1 + percentual / 100);
            case DESCONTO -> valor * (1 - percentual / 100);
        };
        switch (tipo) {
            case DE -> System.out.printf("%.2f%% de %.2f = %.4f%n", percentual, valor, resultado);
            case ACRESCIMO -> System.out.printf("%.2f + %.2f%% = %.4f%n", valor, percentual, resultado);
            case DESCONTO -> System.out.printf("%.2f - %.2f%% = %.4f%n", valor, percentual, resultado);
        }
    }

    private static void qualPorcentagem(Scanner leitor) {
        double parte = lerNumero(leitor, "Valor parcial (X): ");
        double total = lerNumero(leitor, "Valor total (Y): ");
        if (divisorInvalido(total, "Erro: valor total não pode ser zero!")) return;
        System.out.printf("%.2f é %.4f%% de %.2f%n", parte, (parte / total) * 100, total);
    }

    // ==================== FINANÇAS / EMPRESA ====================

    private static void jurosSimples(Scanner leitor) {
        double capital = lerNumero(leitor, "Capital investido (R$): ");
        double taxa = lerNumero(leitor, "Taxa de juros (% por período): ");
        double tempo = lerNumero(leitor, "Número de períodos: ");
        double montante = capital * (1 + (taxa / 100) * tempo);
        System.out.printf("Juros: R$ %.2f | Montante final: R$ %.2f%n", montante - capital, montante);
    }

    private static void margemLucro(Scanner leitor) {
        indicadorLucro(leitor, true);
    }

    private static void markup(Scanner leitor) {
        indicadorLucro(leitor, false);
    }

    /** Margem usa venda como divisor; markup usa custo */
    private static void indicadorLucro(Scanner leitor, boolean margem) {
        double custo = lerNumero(leitor, "Custo do produto (R$): ");
        double venda = lerNumero(leitor, "Preço de venda (R$): ");
        double divisor = margem ? venda : custo;
        if (divisorInvalido(divisor, "Erro: " + (margem ? "preço de venda" : "custo") + " não pode ser zero!")) return;
        double percentual = ((venda - custo) / divisor) * 100;
        System.out.printf("%s: %.2f%% | Lucro: R$ %.2f%n",
            margem ? "Margem de lucro" : "Markup", percentual, venda - custo);
    }

    private static void regraDeTres(Scanner leitor) {
        System.out.println("Proporção: A → B  então  C → X");
        double a = lerNumero(leitor, "Valor A: ");
        double b = lerNumero(leitor, "Valor B (correspondente a A): ");
        double c = lerNumero(leitor, "Valor C: ");
        if (divisorInvalido(a, "Erro: valor A não pode ser zero!")) return;
        double x = (b * c) / a;
        System.out.printf("Resultado X = %.4f  (%.2f → %.2f, então %.2f → %.4f)%n", x, a, b, c, x);
    }

    // ==================== ENGENHARIA / MATEMÁTICA ====================

    private static void potencia(Scanner leitor) {
        double base = lerNumero(leitor, "Base: ");
        double expoente = lerNumero(leitor, "Expoente: ");
        System.out.printf("%.4f ^ %.4f = %.4f%n", base, expoente, Math.pow(base, expoente));
    }

    private static void raizQuadrada(Scanner leitor) {
        double valor = lerNumero(leitor, "Valor: ");
        if (valor < 0) {
            System.out.println("Erro: não existe raiz real de número negativo!");
            return;
        }
        System.out.printf("√%.4f = %.4f%n", valor, Math.sqrt(valor));
    }

    private static void mediaAritmetica(Scanner leitor) {
        int quantidade = (int) lerNumero(leitor, "Quantos números? ");
        if (quantidade <= 0) {
            System.out.println("Erro: informe pelo menos 1 número!");
            return;
        }
        double soma = 0;
        for (int i = 1; i <= quantidade; i++) {
            soma += lerNumero(leitor, "Número " + i + ": ");
        }
        System.out.printf("Média = %.4f%n", soma / quantidade);
    }

    private static void areaRetangulo(Scanner leitor) {
        double base = lerNumero(leitor, "Base (m): ");
        double altura = lerNumero(leitor, "Altura (m): ");
        System.out.printf("Área = %.4f m²%n", base * altura);
    }

    private static void areaCirculo(Scanner leitor) {
        double raio = lerNumero(leitor, "Raio (m): ");
        if (raio < 0) {
            System.out.println("Erro: raio não pode ser negativo!");
            return;
        }
        System.out.printf("Área = %.4f m²%n", Math.PI * raio * raio);
    }

    private static void pitagoras(Scanner leitor) {
        double a = lerNumero(leitor, "Cateto A (m): ");
        double b = lerNumero(leitor, "Cateto B (m): ");
        System.out.printf("Hipotenusa = %.4f m%n", Math.hypot(a, b));
    }

    private static void conversaoTemperatura(Scanner leitor) {
        System.out.println("1 - Celsius → Fahrenheit\n2 - Fahrenheit → Celsius");
        int tipo = (int) lerNumero(leitor, "Escolha: ");
        double temp = lerNumero(leitor, "Temperatura: ");
        double resultado = switch (tipo) {
            case 1 -> (temp * 9 / 5) + 32;
            case 2 -> (temp - 32) * 5 / 9;
            default -> {
                System.out.println("Tipo inválido!");
                yield Double.NaN;
            }
        };
        if (!Double.isNaN(resultado)) {
            System.out.printf("Resultado: %.2f %s%n", resultado, tipo == 1 ? "°F" : "°C");
        }
    }

    // ==================== CONVERSÃO DE MEDIDAS ====================

    private static void calculoDensidade(Scanner leitor) {
        System.out.println("1 - Calcular MASSA (massa = densidade × volume)");
        System.out.println("2 - Calcular VOLUME (volume = massa / densidade)");
        int tipo = (int) lerNumero(leitor, "Escolha: ");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Opção inválida!");
            return;
        }

        exibirListaUnidades(DENSIDADE.nomes());
        int idxDens = lerIndice(leitor, "Unidade da densidade: ", DENSIDADE.nomes().length);
        if (idxDens < 0) { System.out.println("Erro: unidade de densidade inválida!"); return; }
        double valorDensidade = lerNumero(leitor, "Valor da densidade: ");
        double densidadeKgL = valorDensidade * DENSIDADE.fatores()[idxDens];

        if (tipo == 1) calcularMassaPorDensidade(leitor, idxDens, valorDensidade, densidadeKgL);
        else calcularVolumePorDensidade(leitor, idxDens, valorDensidade, densidadeKgL);
    }

    private static void calcularMassaPorDensidade(Scanner leitor, int idxDens, double valorDensidade, double densidadeKgL) {
        exibirListaUnidades(VOLUME.nomes());
        int idxVol = lerIndice(leitor, "Unidade do volume: ", VOLUME.nomes().length);
        exibirListaUnidades(PESO.nomes());
        int idxMassa = lerIndice(leitor, "Unidade da massa (resultado): ", PESO.nomes().length);
        if (idxVol < 0 || idxMassa < 0) { System.out.println("Erro: unidade inválida!"); return; }

        double valorVolume = lerNumero(leitor, "Volume: ");
        double massaResultado = (densidadeKgL * valorVolume * VOLUME.fatores()[idxVol]) / PESO.fatores()[idxMassa];
        System.out.printf("Massa = %.6f %s%n(densidade %.4f %s × volume %.4f %s)%n",
            massaResultado, PESO.nomes()[idxMassa], valorDensidade, DENSIDADE.nomes()[idxDens],
            valorVolume, VOLUME.nomes()[idxVol]);
    }

    private static void calcularVolumePorDensidade(Scanner leitor, int idxDens, double valorDensidade, double densidadeKgL) {
        if (divisorInvalido(densidadeKgL, "Erro: densidade não pode ser zero!")) return;

        exibirListaUnidades(PESO.nomes());
        int idxMassa = lerIndice(leitor, "Unidade da massa: ", PESO.nomes().length);
        exibirListaUnidades(VOLUME.nomes());
        int idxVol = lerIndice(leitor, "Unidade do volume (resultado): ", VOLUME.nomes().length);
        if (idxMassa < 0 || idxVol < 0) { System.out.println("Erro: unidade inválida!"); return; }

        double valorMassa = lerNumero(leitor, "Massa: ");
        double volumeResultado = (valorMassa * PESO.fatores()[idxMassa] / densidadeKgL) / VOLUME.fatores()[idxVol];
        System.out.printf("Volume = %.6f %s%n(massa %.4f %s ÷ densidade %.4f %s)%n",
            volumeResultado, VOLUME.nomes()[idxVol], valorMassa, PESO.nomes()[idxMassa],
            valorDensidade, DENSIDADE.nomes()[idxDens]);
    }

    /**
     * Cinemática Ponto A → B. Fórmulas:
     * tempo = distância ÷ velocidade | velocidade = distância ÷ tempo | distância = velocidade × tempo
     */
    private static void calculoDeslocamento(Scanner leitor) {
        System.out.println("1 - Calcular TEMPO (quanto tempo de A até B)");
        System.out.println("2 - Calcular VELOCIDADE (com que velocidade percorrer A até B)");
        System.out.println("3 - Calcular DISTÂNCIA (quanto é de A até B)");
        int tipo = (int) lerNumero(leitor, "Escolha: ");

        switch (tipo) {
            case 1 -> calcularTempoDeslocamento(leitor);
            case 2 -> calcularVelocidadeDeslocamento(leitor);
            case 3 -> calcularDistanciaDeslocamento(leitor);
            default -> System.out.println("Opção inválida!");
        }
    }

    /** tempo = distância ÷ velocidade */
    private static void calcularTempoDeslocamento(Scanner leitor) {
        double distanciaM = lerDistanciaEmMetros(leitor);
        if (Double.isNaN(distanciaM)) return;
        double velocidadeMs = lerVelocidadeEmMs(leitor);
        if (Double.isNaN(velocidadeMs)) return;
        if (divisorInvalido(velocidadeMs, "Erro: velocidade não pode ser zero!")) return;

        double tempoSegundos = distanciaM / velocidadeMs;
        exibirListaUnidades(TEMPO.nomes());
        int idxTempo = lerIndice(leitor, "Unidade do tempo (resultado): ", TEMPO.nomes().length);
        if (idxTempo < 0) { System.out.println("Erro: unidade inválida!"); return; }

        double tempoResultado = tempoSegundos / TEMPO.fatores()[idxTempo];
        System.out.printf("Tempo = %.4f %s%n", tempoResultado, TEMPO.nomes()[idxTempo]);
        System.out.printf("Equivalente: %s%n", formatarTempo(tempoSegundos));
    }

    /** velocidade = distância ÷ tempo */
    private static void calcularVelocidadeDeslocamento(Scanner leitor) {
        double distanciaM = lerDistanciaEmMetros(leitor);
        if (Double.isNaN(distanciaM)) return;
        double tempoS = lerTempoEmSegundos(leitor);
        if (Double.isNaN(tempoS)) return;
        if (divisorInvalido(tempoS, "Erro: tempo não pode ser zero!")) return;

        double velocidadeMs = distanciaM / tempoS;
        exibirListaUnidades(VELOCIDADE.nomes());
        int idxVel = lerIndice(leitor, "Unidade da velocidade (resultado): ", VELOCIDADE.nomes().length);
        if (idxVel < 0) { System.out.println("Erro: unidade inválida!"); return; }

        double velocidadeResultado = velocidadeMs / VELOCIDADE.fatores()[idxVel];
        System.out.printf("Velocidade = %.4f %s%n", velocidadeResultado, VELOCIDADE.nomes()[idxVel]);
        System.out.printf("(equivalente a %.4f m/s)%n", velocidadeMs);
    }

    /** distância = velocidade × tempo */
    private static void calcularDistanciaDeslocamento(Scanner leitor) {
        double velocidadeMs = lerVelocidadeEmMs(leitor);
        if (Double.isNaN(velocidadeMs)) return;
        double tempoS = lerTempoEmSegundos(leitor);
        if (Double.isNaN(tempoS)) return;

        double distanciaM = velocidadeMs * tempoS;
        exibirListaUnidades(COMPRIMENTO.nomes());
        int idxDist = lerIndice(leitor, "Unidade da distância (resultado): ", COMPRIMENTO.nomes().length);
        if (idxDist < 0) { System.out.println("Erro: unidade inválida!"); return; }

        double distanciaResultado = distanciaM / COMPRIMENTO.fatores()[idxDist];
        System.out.printf("Distância = %.4f %s%n", distanciaResultado, COMPRIMENTO.nomes()[idxDist]);
        System.out.printf("(equivalente a %.4f m | %.4f km)%n", distanciaM, distanciaM / 1000);
    }

    private static double lerDistanciaEmMetros(Scanner leitor) {
        exibirListaUnidades(COMPRIMENTO.nomes());
        int idx = lerIndice(leitor, "Unidade da distância (A → B): ", COMPRIMENTO.nomes().length);
        if (idx < 0) { System.out.println("Erro: unidade inválida!"); return Double.NaN; }
        double valor = lerNumero(leitor, "Distância de A até B: ");
        if (negativoInvalido(valor, "Erro: a distância não pode ser negativa!")) return Double.NaN;
        return valor * COMPRIMENTO.fatores()[idx];
    }

    private static double lerVelocidadeEmMs(Scanner leitor) {
        exibirListaUnidades(VELOCIDADE.nomes());
        int idx = lerIndice(leitor, "Unidade da velocidade: ", VELOCIDADE.nomes().length);
        if (idx < 0) { System.out.println("Erro: unidade inválida!"); return Double.NaN; }
        double valor = lerNumero(leitor, "Velocidade: ");
        if (negativoInvalido(valor, "Erro: a velocidade não pode ser negativa!")) return Double.NaN;
        return valor * VELOCIDADE.fatores()[idx];
    }

    private static double lerTempoEmSegundos(Scanner leitor) {
        exibirListaUnidades(TEMPO.nomes());
        int idx = lerIndice(leitor, "Unidade do tempo: ", TEMPO.nomes().length);
        if (idx < 0) { System.out.println("Erro: unidade inválida!"); return Double.NaN; }
        double valor = lerNumero(leitor, "Tempo: ");
        if (negativoInvalido(valor, "Erro: o tempo não pode ser negativo!")) return Double.NaN;
        return valor * TEMPO.fatores()[idx];
    }

    /** Exibe tempo em formato legível: ex. "1 h 30 min 0 s" */
    private static String formatarTempo(double segundos) {
        int total = (int) segundos;
        int horas = total / 3600;
        int minutos = (total % 3600) / 60;
        int segs = total % 60;
        return horas > 0 ? String.format("%d h %d min %d s", horas, minutos, segs)
             : minutos > 0 ? String.format("%d min %d s", minutos, segs)
             : String.format("%.2f s", segundos);
    }

    private static void converterUnidade(Scanner leitor, GrupoUnidade grupo) {
        exibirListaUnidades(grupo.nomes());
        int origem = lerIndice(leitor, "Unidade de ORIGEM (número): ", grupo.nomes().length);
        int destino = lerIndice(leitor, "Unidade de DESTINO (número): ", grupo.nomes().length);
        if (origem < 0 || destino < 0) { System.out.println("Erro: unidade inválida!"); return; }

        double valor = lerNumero(leitor, "Valor a converter: ");
        double naBase = valor * grupo.fatores()[origem];
        double resultado = naBase / grupo.fatores()[destino];
        System.out.printf("%.6f %s = %.6f %s%n", valor, grupo.nomes()[origem], resultado, grupo.nomes()[destino]);
        System.out.printf("(equivalente a %.6f %s)%n", naBase, grupo.base());
    }

    private static void exibirListaUnidades(String[] unidades) {
        System.out.println("Unidades disponíveis:");
        for (int i = 0; i < unidades.length; i++) {
            System.out.println((i + 1) + " - " + unidades[i]);
        }
    }

    // ==================== UTILITÁRIOS ====================

    private static int lerIndice(Scanner leitor, String mensagem, int tamanho) {
        int indice = (int) lerNumero(leitor, mensagem) - 1;
        return indiceValido(indice, tamanho) ? indice : -1;
    }

    private static boolean indiceValido(int indice, int tamanho) {
        return indice >= 0 && indice < tamanho;
    }

    private static boolean divisorInvalido(double divisor, String mensagem) {
        if (divisor == 0) {
            System.out.println(mensagem);
            return true;
        }
        return false;
    }

    private static boolean negativoInvalido(double valor, String mensagem) {
        if (valor < 0) {
            System.out.println(mensagem);
            return true;
        }
        return false;
    }

    private static double lerNumero(Scanner leitor, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!leitor.hasNextLine()) {
                System.out.println("\nEntrada encerrada. Saindo...");
                System.exit(0);
            }
            String linha = leitor.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite um número (ex.: 10 ou 10.5).");
            }
        }
    }
}
