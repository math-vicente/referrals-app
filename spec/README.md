# Spec: Tela de Indicações dos Parceiros

## Objetivo
Esta é a porta de entrada da spec. Ela diz o que é a feature, onde está cada assunto e em que ordem ler.

## A feature em 4 linhas
- A Tela de Indicações dos Parceiros é uma tela mobile, em Android e iOS, feita com Kotlin Multiplatform e Compose Multiplatform.
- Nela, o parceiro vê as suas indicações e quanto vai receber por elas.
- A tela tem um resumo, um filtro por status e por período, e uma lista agrupada por dia. Um detalhe explica cada indicação.
- A fonte é o arquivo local `statements.json`, tratado como a resposta de uma API.

**Regra central:** o resumo e a lista mostram sempre o mesmo recorte. Um número errado na tela tem impacto real para o parceiro.

## Mapa dos arquivos
| Arquivo | Define |
|---|---|
| [product/foundation.md](product/foundation.md) | problema, histórias, escopo e glossário |
| [product/business-rules.md](product/business-rules.md) | as regras de negócio (`RN-xx`) |
| [product/data-source.md](product/data-source.md) | o contrato do JSON e o mapeamento para o domínio |
| [product/analytics.md](product/analytics.md) | as métricas e os eventos |
| [product/requirements/](product/requirements/) | os requisitos (`RF-xx`) e os critérios de aceite (`CA-xx`) |
| [design/UI-001-referrals.md](design/UI-001-referrals.md) | a lista: anatomia, estados, textos, tokens e componentes comuns |
| [design/UI-002-referral-detail.md](design/UI-002-referral-detail.md) | o detalhe: anatomia, estados, textos e acessibilidade |
| [engineering/system-design.md](engineering/system-design.md) | arquitetura, pastas, bibliotecas, testes e comandos |
| [engineering/adrs/](engineering/adrs/) | as 4 decisões de arquitetura |
| [delivery/plan.md](delivery/plan.md) | a ordem de construção, a definição de pronto e o uso de IA |
| [delivery/verification.md](delivery/verification.md) | o roteiro de teste no app, com os números esperados |

## Ordem de leitura
1. `foundation.md` e `business-rules.md`: o quê e por quê.
2. Os requisitos, a `UI-001` e a `UI-002`: o que as telas fazem e como elas aparecem.
3. O `system-design.md` e as ADRs: como o código se organiza.
4. O `plan.md` e o `verification.md`: como construir e como provar.

## Como manter
- Cada assunto tem um único dono. Os outros arquivos apontam para ele e não copiam o conteúdo.
- Os IDs `RN`, `RF` e `CA` são globais e nunca se repetem.
- Se o comportamento mudar no código, atualize primeiro o arquivo dono do assunto.
