# Escala Plantão (Android)

App Android em Kotlin + Jetpack Compose para gerar a escala anual de plantões.

## O que o app faz

- Aceita escalas como **12x24, 12x72, 24x72, 24x96** (ou qualquer combinação personalizada).
- Você informa:
  - Ano desejado.
  - Data/hora do primeiro plantão.
  - Horas de trabalho.
  - Horas de descanso.
- O app gera todos os plantões do ano e lista cada início/fim.

## Exemplo

Para uma escala **24x72**, início em **01/01/2026 07:00**:
- Plantão 1: 01/01 07:00 → 02/01 07:00
- Descanso: 72h
- Plantão 2: 05/01 07:00 → 06/01 07:00
- ... e assim por diante no ano.

## Estrutura

- `MainActivity.kt`: interface do app.
- `ShiftEngine.kt`: motor de cálculo da escala.
- `ShiftEngineTest.kt`: teste unitário do cálculo.
