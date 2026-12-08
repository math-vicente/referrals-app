# Analytics: métricas e eventos

## Objetivo
Define a métrica norte, as 3 métricas de apoio e os eventos que alimentam cada uma. Nesta entrega, os eventos só são impressos no console. Não há integração real.

## Métricas
| Métrica | Pergunta | Como medir |
|---|---|---|
| **Indicações válidas por parceiro ativo no mês** (norte) | a tela ajuda o parceiro a ter mais indicações válidas? | indicações `VALID` criadas no mês (base de indicações) ÷ parceiros distintos com `referrals_screen_viewed` no mês |
| **Conversão da missão do dia** (meta: aumentar) | a missão leva o parceiro a compartilhar o link? | `referral_link_shared` com `placement=daily_mission` ÷ `referrals_screen_viewed` com `daily_mission_visible` verdadeiro |
| **Taxa de erro e de dados não mapeados** | a tela carrega, e o contrato continua conhecido? | **erro:** `referrals_screen_viewed` com `content=error` ÷ todos os `referrals_screen_viewed`. **Dados:** soma de `unknown_count` + `discarded_count` ÷ soma de `item_count` + `discarded_count` |
| **Engajamento com o histórico** | o parceiro usa o histórico para entender as indicações? | `referral_detail_opened` ÷ `referrals_screen_viewed` com `content=loaded`, aberto por `status`. Como apoio, `referrals_filter_applied` mostra como o parceiro explora o histórico |

## Eventos
| Evento | Quando dispara | Propriedades |
|---|---|---|
| `referrals_screen_viewed` | uma vez por leitura, quando a tela sai de Carregando: na abertura e em cada "Tentar novamente". Trocar de filtro ou voltar do detalhe não dispara | `content` (`loaded`, `no_results`, `empty`, `error`), `daily_mission_visible` (sim ou não), `item_count`, `unknown_count`, `discarded_count` |
| `referrals_filter_applied` | o parceiro escolhe uma opção, ou toca em "Limpar filtros", e o filtro **muda**. Escolher a opção já selecionada, ou limpar com os filtros no padrão, não dispara | `filter` (`status`, `period`, `clear`), `value` (código da opção, como `pending` ou `last_30_days`; não existe com `filter=clear`), `result_count` |
| `referral_detail_opened` | uma vez, quando o detalhe carrega a indicação | `status` (`valid`, `pending`, `in_review`, `reversed`, `invalid`, `unknown`) |
| `referral_link_shared` | o parceiro toca num botão de compartilhar o link | `placement` (`daily_mission`, `empty_state`, `error_state`, `detail`) |

- **Contagens:**
  - `item_count` é o número de indicações depois do contrato;
  - `unknown_count` são as indicações com status, canal ou forma de pagamento `UNKNOWN`;
  - `discarded_count` são os itens descartados pelo contrato ([data-source.md](data-source.md)).

  Com `content=error`, as três contagens valem 0.
- **Códigos:**
  - `value` de status: `all` (Todos), `valid`, `pending`, `in_review`, `reversed`, `invalid`;
  - `value` de período: `all_time`, `current_month`, `previous_month`, `last_30_days`, `last_90_days`, `last_180_days`;
  - `daily_mission_visible`: `true` ou `false`.
- **Globais:** todo evento leva `platform` (`android`, `ios`).
- **Nomes:** os eventos e as propriedades usam snake_case. Os valores de enum ficam em minúsculas.

## Privacidade
- **Proibido** em evento: o nome do cliente, qualquer valor em dinheiro, o link do parceiro, o `id` da indicação e qualquer texto livre.
- **Permitido:** status, período, quantidades, local do compartilhamento e plataforma.
- Os eventos são tipos selados (`AnalyticsEvent`), sem campo de texto livre.

## Implementação
- O domínio declara a interface `AnalyticsTracker`, com `fun track(event: AnalyticsEvent)`.
- Na camada `data`, `ConsoleAnalyticsTracker` imprime uma linha por evento, assim:
  `[analytics] referral_detail_opened status=pending platform=ios`
- Só os ViewModels disparam eventos. Os Composables nunca disparam.
  - `ReferralsViewModel` dispara `referrals_screen_viewed`, `referrals_filter_applied` e `referral_link_shared`.
  - `ReferralDetailViewModel` dispara `referral_detail_opened` e `referral_link_shared`.
- Os testes usam um `FakeAnalyticsTracker`, que guarda os eventos recebidos.

## Critérios de aceite
- **CA-52:** Dado que a tela sai de Carregando (na abertura ou depois de "Tentar novamente"), então `referrals_screen_viewed` dispara uma vez, com o `content` do estado, `daily_mission_visible` certo e as três contagens.
- **CA-53:** Dado um arquivo com um item de status desconhecido e um item sem `amount`, então `referrals_screen_viewed` traz `unknown_count=1` e `discarded_count=1`.
- **CA-54:** Dado que o parceiro escolhe o status Pendente, então `referrals_filter_applied` dispara com `filter=status`, `value=pending` e o tamanho do recorte em `result_count`.
- **CA-55:** Dado que o parceiro toca em "Limpar filtros", então `referrals_filter_applied` dispara com `filter=clear`.
- **CA-56:** Dado que o parceiro abre o detalhe de uma indicação Pendente, então `referral_detail_opened` dispara uma vez, com `status=pending`.
- **CA-57:** Dado que o parceiro compartilha o link pela missão, pelo Sem indicações, pelo Erro ou pelo detalhe, então `referral_link_shared` dispara com o `placement` daquele lugar.
- **CA-58:** Dado que o parceiro usa todas as interações da tela, então nenhum evento contém nome, `id`, valor em dinheiro ou link.
