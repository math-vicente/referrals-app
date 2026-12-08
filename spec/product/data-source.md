# Data source: do JSON ao domínio

## Objetivo
Define o contrato do arquivo `statements.json`, a tolerância a dados ruins e o mapeamento para o modelo de domínio. A camada `data` segue este arquivo.

## Fonte
- O arquivo fica em `shared/src/commonMain/composeResources/files/statements.json`.
- É lido por `Res.readBytes("files/statements.json")`, fora da thread principal.
- O arquivo é uma lista JSON de indicações, tratada como a resposta de uma API.
- O app lê o arquivo ao abrir a tela e de novo em "Tentar novamente". A troca de filtro nunca relê o arquivo.

## Contrato
| Campo | Tipo | Exemplo | Se vier ruim |
|---|---|---|---|
| `id` | texto | `"ind_001"` | ausente ou vazio: descarta o item. Repetido: mantém o primeiro |
| `name` | texto | `"Gabrielle V"` | ausente ou vazio (só espaços conta como vazio): o mapper põe `null`, e a UI mostra "Nome não informado". Os espaços das pontas são removidos |
| `product` | texto | `"T3 Ton Max"` | ausente ou vazio: a linha do produto some |
| `channel` | texto | `REFERRAL_LINK`, `READY_DELIVERY`, `TON_IN_HAND` | outro valor ou ausente: `UNKNOWN` |
| `paymentMethod` | texto | `BOLETO`, `CARD` | outro valor ou ausente: `UNKNOWN` |
| `amount` | número decimal, em reais | `310.0` | ausente, nulo, negativo ou não numérico: descarta o item |
| `status` | texto | `VALID`, `PENDING`, `IN_REVIEW`, `REVERSED`, `INVALID` | outro valor ou ausente: `UNKNOWN` (RN-02) |
| `createdAt` | texto ISO-8601 em UTC | `"2026-03-12T14:42:10Z"` | ausente ou inválido: descarta o item |
| outro campo | — | — | ignorado |

- Os valores de enum são comparados sem diferenciar maiúsculas, depois de remover os espaços das pontas.
- Se o arquivo não pode ser lido, ou se o JSON não é uma lista válida, o estado é Erro. Uma lista vazia (`[]`) leva a Sem indicações.

## Mapeamento
| Origem (DTO) | Destino (domínio) | Regra |
|---|---|---|
| `ReferralDto` | `Referral` | todos os campos do DTO são opcionais; o mapper decide entre descartar e aplicar o padrão |
| `amount` (texto do número JSON) | `Money(cents: Long)` | conversão decimal exata a partir do texto, sem `Double` (RN-14) |
| `status` | `ReferralStatus` | enum com `UNKNOWN` |
| `channel` | `ReferralChannel` | enum com `UNKNOWN`; o rótulo é "Outro canal" |
| `paymentMethod` | `PaymentMethod` | enum com `UNKNOWN`; ícone neutro, lido como "Forma de pagamento não informada" |
| `createdAt` | `kotlin.time.Instant` | o fuso só entra no domínio, pela RN-03 |

- O `amount` é lido como `JsonPrimitive`, e o mapper usa o texto original (`content`). Assim, `310.0` vira 31000 centavos sem passar por ponto flutuante.
- O JSON é configurado com `ignoreUnknownKeys = true`. Existe uma única instância do parser.

## Modelo de domínio
| Tipo | Campos |
|---|---|
| `Referral` | `id`, `name?`, `product?`, `channel`, `paymentMethod`, `amount: Money`, `status`, `createdAt: Instant` |
| `Money` | `cents: Long`, com `plus` e `ZERO` |
| `ReferralStatus` · `ReferralChannel` · `PaymentMethod` | enums com `UNKNOWN` |
| `StatusFilter` | `All` ou `Only(status)`; `UNKNOWN` nunca é opção |
| `PeriodFilter` | `ALL_TIME`, `CURRENT_MONTH`, `PREVIOUS_MONTH`, `LAST_30_DAYS`, `LAST_90_DAYS`, `LAST_180_DAYS` |
| `ReferralFilters` | `status`, `period`; `Default` = `All` + `ALL_TIME` |
| `DayGroup` | `date: LocalDate`, `isToday`, `referrals` |
| `ReferralsSummary` | `status` (o status do resumo), `count`, `total: Money` |
| `ReferralGuidance` | a fase de cada status (RN-18) e `hasResendAction` |
| `ReferralsLoad` | `referrals`, `discardedCount`; `unknownCount` é calculado (indicações com algum valor `UNKNOWN`) |
| `PartnerLink` | `url` |

## Repositório
- O domínio declara a interface `ReferralsRepository`, com estas funções:
  - `suspend fun getReferrals(): ReferralsLoad`, com as indicações e a quantidade de itens descartados;
  - `suspend fun getReferral(id: String): Referral?`.
- `ReferralsRepositoryImpl` lê a fonte, decodifica, mapeia e guarda a última lista em memória. O detalhe usa essa lista e só relê o arquivo se ela estiver vazia.
- Uma falha de leitura ou de JSON vira `ReferralsUnavailableException`. Um item ruim nunca lança exceção.
