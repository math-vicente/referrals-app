# ADR-0001: um módulo compartilhado, com Clean Architecture e MVVM

## Objetivo
Decide como o projeto se divide em módulos e camadas, e onde ficam as fronteiras entre elas.

## Contexto
- A feature é uma tela, mais um detalhe, em Android e iOS, com as mesmas regras.
- As regras de dinheiro, de período e de agrupamento precisam de testes rápidos e sem UI.
- O desafio pede uma solução simples e bem decidida, sem over-engineering.

## Decisão
- O projeto tem um módulo KMP, `shared`, e os hosts finos `androidApp` e `iosApp`. Todo o código de feature fica no `commonMain`.
- As camadas são pacotes: `data`, `domain`, `presentation` e `ui`. A dependência aponta sempre para o domínio.
- O domínio é puro: modelos, interfaces e use cases, sem Compose, sem plataforma e sem serialização.
- `presentation` tem os ViewModels (MVVM). `ui` tem os Composables, que só leem estado e chamam funções.
- As capacidades nativas (formatação, compartilhamento) entram por interface, com implementações em `androidMain` e `iosMain`.

## Alternativas
- **Módulos Gradle separados para núcleo e UI:** garantem a fronteira pelo build, mas somam configuração para uma tela só.
- **Lógica no ViewModel, sem use cases:** tem menos arquivos, mas as regras ficariam presas a corrotinas e ao estado.
- **UI nativa por plataforma (SwiftUI no iOS):** é mais nativa, mas duplica a tela e foge da stack pedida.

## Consequências
- As regras rodam e são testadas na JVM e no simulador iOS, sem UI.
- A fronteira entre camadas depende de disciplina. A regra fica escrita no `AGENTS.md` e é conferida na revisão: um import de `data` ou de Compose no `domain` é proibido.
- Se a feature crescer, os pacotes viram módulos sem mudar o código das camadas.
