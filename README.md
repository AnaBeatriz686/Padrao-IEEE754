# Conversor e Calculadora IEEE 754

Programa em Java que converte números de ponto flutuante (`double`) para o padrão **IEEE 754 de precisão simples (32 bits)** manualmente — bit a bit — e realiza operações de **soma** e **subtração** diretamente sobre a representação binária, sem usar os operadores aritméticos nativos da linguagem para o cálculo em si.

Ao final, o resultado obtido "na mão" é comparado com o resultado da operação feita normalmente pelo Java, permitindo validar a implementação.

## Funcionalidades

- Conversão de um número decimal (inteiro ou fracionário, positivo ou negativo) para o padrão IEEE 754 de 32 bits, exibindo separadamente:
  - Bit de sinal
  - 8 bits de expoente (com bias 127)
  - 23 bits de mantissa
- Soma e subtração de dois números diretamente em binário, incluindo:
  - Normalização (bit implícito `1.`)
  - Alinhamento das mantissas conforme a diferença de expoentes
  - Soma/subtração bit a bit com tratamento de "vai um"/empréstimo
  - Renormalização do resultado (ajuste de expoente e mantissa após a operação)
  - Conversão do resultado binário final de volta para decimal
- Comparação do resultado manual com o resultado calculado nativamente pelo Java (`+` / `-`)

## Como funciona o padrão IEEE 754 (resumo)

Um número em precisão simples é representado por 32 bits divididos em:

| Sinal | Expoente | Mantissa |
|:---:|:---:|:---:|
| 1 bit | 8 bits | 23 bits |

O valor decimal é reconstruído pela fórmula:

```
valor = (-1)^sinal × 1.mantissa × 2^(expoente - 127)
```

O programa implementa manualmente cada uma dessas etapas — conversão da parte inteira, da parte fracionária, cálculo do expoente e normalização da mantissa.

## Estrutura do código

O projeto está organizado nas seguintes funções:

| Função | Responsabilidade |
|---|---|
| `padrãoIEEE754(double)` | Converte um número decimal para os 32 bits do padrão IEEE 754 (sinal, expoente, mantissa) |
| `converterParteInteira(int)` | Converte a parte inteira do número para binário |
| `converterParteFracionaria(double)` | Converte a parte fracionária do número para binário |
| `operacoesIEEE754(String, String, int)` | Extrai sinal/expoente/mantissa dos dois números, alinha as mantissas e decide entre soma ou subtração |
| `somaBinario(String, String)` | Soma dois números binários bit a bit |
| `subtracaoBinario(String, String)` | Subtrai dois números binários bit a bit |
| `deslocarDireita(String, int)` | Desloca a mantissa para alinhar os expoentes |
| `renormalizacao(String, int, String, int)` | Renormaliza o resultado da operação de volta ao padrão IEEE 754 e exibe o resultado final |
| `converterParaDecimal(String, String, String)` | Converte a representação binária IEEE 754 final de volta para `double` |

## Autor

Este projeto foi desenvolvido por Ana Beatriz Esteves, como trabalho final da matéria de Cálculo Numérico: Sistema em Ponto Flutuante.
