# Calculadora Profissional em Java

Calculadora com operações básicas, porcentagem, finanças empresariais e engenharia.

## Estrutura

```
calculadora-java/
└── src/
    └── Calculadora.java   ← arquivo principal do programa
```

## Pré-requisitos

- [Java JDK](https://adoptium.net/) 17 ou superior instalado
- Verifique com: `java -version` e `javac -version`

## Como compilar

Abra o terminal na pasta `calculadora-java` e execute:

```bash
javac src/Calculadora.java
```

Isso gera o arquivo `Calculadora.class` dentro de `src/`.

## Como executar

```bash
java src.Calculadora
```

> **Nota:** O comando usa `src.Calculadora` porque a classe está no pacote `src`.

## Operações disponíveis

| Categoria | Opções |
|-----------|--------|
| **Básicas** | Soma, subtração, multiplicação, divisão |
| **Porcentagem** | X% de um valor, acréscimo, desconto, "X é % de Y" |
| **Finanças** | Juros simples, margem de lucro, markup, regra de três |
| **Engenharia** | Potência, raiz, média, áreas, Pitágoras, °C ↔ °F |
| **Medidas** | Peso, volume, comprimento, densidade, massa ↔ volume, velocidade, deslocamento A→B |

## Conceitos Java usados neste projeto

| Conceito | Onde aparece |
|----------|--------------|
| `class` e `public` | Definição da classe `Calculadora` |
| `main` | Ponto de entrada do programa |
| `Scanner` | Leitura de dados do teclado |
| `while` | Loop do menu |
| `switch` | Escolha da operação |
| `if` | Validação de divisão por zero |
| Métodos `static` | Funções auxiliares (somar, subtrair, etc.) |
| `double` | Números decimais |
| `return` | Devolver valor de um método |

## Exemplo de uso

```
========================================
       CALCULADORA SIMPLES EM JAVA
========================================
--- Menu ---
1 - Soma (+)
2 - Subtração (-)
3 - Multiplicação (*)
4 - Divisão (/)
0 - Sair
Escolha uma opção: 1
--- Soma ---
Digite o primeiro número: 10
Digite o segundo número: 5
10.0 + 5.0 = 15.0
```
