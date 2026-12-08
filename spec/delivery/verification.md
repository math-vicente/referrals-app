# Verificação: roteiro de teste no app

## Objetivo
É o roteiro para provar a entrega no app real, no Android e no iOS. Cada passo diz o cenário, o que fazer e o que conferir. Este arquivo é o dono dos números esperados dos dados de exemplo. Só o `StatementsOraclesTest` os repete, para provar o CA-43 nas duas plataformas, e ele cita este arquivo.

## Preparação
1. Instale o build de debug no Android (emulador ou aparelho) e no iOS (simulador ou iPhone).
2. Deixe o aparelho em pt-BR. O fuso não importa: os cenários fixam `America/Sao_Paulo`.
3. Abra o app. A lista de cenários aparece. Para trocar de cenário, use a seta voltar da Tela de Indicações dos Parceiros.

## Roteiro

### 1. Cenário Padrão (hoje = 12/03/2026)
| # | Ação | Conferir |
|---|---|---|
| 1.1 | Abrir a tela | período "Todo o período", status "Status", funil sem ponto. Resumo: **Indicações válidas 15 · R$ 7.070,00**. Lista com 40 indicações em 32 dias. Sem missão do dia |
| 1.2 | Olhar os primeiros grupos | "HOJE, 12 DE MARÇO DE 2026": Gabrielle V, Joca C, Thay S, Uira S. "11 DE MARÇO DE 2026": Igor C, Maria A, João B, Lucas D |
| 1.3 | Período → Mês atual | **4 · R$ 3.660,00**, igual ao layout. Lista com 18 indicações em 11 dias. Funil com ponto |
| 1.4 | Status → Pendente | resumo **Indicações pendentes 4 · R$ 1.240,00**; o chip mostra "Pendente"; só tags Pendente na lista |
| 1.5 | Funil → Limpar filtros | volta para Todo o período e Status: **15 · R$ 7.070,00**; o ponto some |
| 1.6 | Período → Mês anterior | **11 · R$ 3.410,00**; 22 indicações; Vanessa Q está em "28 DE FEVEREIRO DE 2026" |
| 1.7 | Período → Últimos 30 dias | **11 · R$ 5.830,00**; 32 indicações |
| 1.8 | Período → Últimos 90 dias, depois Últimos 180 dias | nos dois: **15 · R$ 7.070,00**; 40 indicações |
| 1.9 | Todo o período; cada status | Pendente **7 · R$ 2.170,00** · Em análise **6 · R$ 1.860,00** · Estornada **7 · R$ 2.700,00** · Inválida **5 · R$ 3.440,00** · Válida **15 · R$ 7.070,00** |
| 1.10 | Olho | todo valor vira "R$ ••••"; a quantidade continua; trocar o período mantém oculto |
| 1.11 | Com valores ocultos, tocar em Gabrielle V | detalhe com o valor "R$ ••••"; voltar mantém os filtros e o olho |
| 1.12 | Mostrar valores; tocar em Gabrielle V | Válida, R$ 310,00, T3 Ton Max, Link de indicação, Boleto, **12/03/2026 às 11:42**; "Sua comissão está confirmada e você não precisa fazer mais nada."; sem botão |
| 1.13 | Voltar; tocar em Thay S (boleto), depois em Joca C (cartão) | os dois: Pendente; "O cliente ainda não finalizou a compra, então reenvie o link para ele concluir."; botão "Reenviar link ao cliente" → folha de compartilhamento com o link e sem valor |
| 1.14 | Voltar; tocar em Uira S | Em análise; "Estamos conferindo esta indicação…"; sem botão |

### 2. Cenário Sem indicação hoje (hoje = 15/06/2026)
| # | Ação | Conferir |
|---|---|---|
| 2.1 | Abrir a tela | missão do dia abaixo do resumo; **15 · R$ 7.070,00** |
| 2.2 | "Compartilhar meu link" | folha de compartilhamento com o link; no console, `referral_link_shared placement=daily_mission` |
| 2.3 | Período → Mês atual | Sem resultado; filtros e missão visíveis; botão "Limpar filtros" |
| 2.4 | "Limpar filtros" | 40 indicações; **15 · R$ 7.070,00** |
| 2.5 | Período → Últimos 90 dias | Sem resultado |
| 2.6 | Período → Últimos 180 dias | 40 indicações |

### 3. Cenário Primeira vez
| # | Ação | Conferir |
|---|---|---|
| 3.1 | Abrir a tela | ilustração, "Sua primeira indicação começa aqui", texto e "Compartilhar meu link"; sem filtros, resumo ou missão |
| 3.2 | "Compartilhar meu link" | folha de compartilhamento com o link |

### 4. Cenário Erro e depois sucesso
| # | Ação | Conferir |
|---|---|---|
| 4.1 | Abrir a tela | "Não foi possível carregar suas indicações", "Tentar novamente" e o botão secundário "Compartilhar meu link" |
| 4.2 | "Compartilhar meu link" | folha de compartilhamento com o link, mesmo sem a lista; no console, `referral_link_shared placement=error_state` |
| 4.3 | "Tentar novamente" | skeleton, depois **15 · R$ 7.070,00** |

### 5. Cenário Carregamento lento
| # | Ação | Conferir |
|---|---|---|
| 5.1 | Abrir a tela | por cerca de 2 s: skeleton do resumo e de 3 itens, filtros desabilitados; o conteúdo chega sem pular a tela |

### 6. Locale, acessibilidade e fonte (cenário Padrão)
| # | Ação | Conferir |
|---|---|---|
| 6.1 | Aparelho em en-US | valor total "R$7,070.00"; cabeçalho "MARCH 12, 2026"; textos em pt-BR |
| 6.2 | TalkBack (Android) e VoiceOver (iOS) | ordem: título → filtros → resumo → lista; item lido como uma frase; chip lê "Período, Todo o período"; ao filtrar, o resumo é anunciado; com o olho ativo, "valor oculto" |
| 6.3 | Fonte do sistema em 200% | nenhum valor cortado; o resumo empilha as colunas; o detalhe rola sem cortar |

### 7. Eventos no console
| # | Ação | Conferir |
|---|---|---|
| 7.1 | Repetir 1.1, 1.3 e 1.5 | `referrals_screen_viewed content=loaded item_count=40 unknown_count=0 discarded_count=0`, `referrals_filter_applied filter=period value=current_month result_count=18`, `referrals_filter_applied filter=clear result_count=40` |
| 7.2 | Repetir 1.13 | `referral_detail_opened status=pending` duas vezes, e `referral_link_shared placement=detail`; nenhum nome, `id` nem valor em dinheiro |

## Resultado
| Bloco | Android | iOS |
|---|---|---|
| 1. Padrão | ✅ | ✅ |
| 2. Sem indicação hoje | ✅ | ✅ |
| 3. Primeira vez | ✅ | ✅ |
| 4. Erro e depois sucesso | ✅ | ✅ |
| 5. Carregamento lento | ✅ | ✅ |
| 6. Locale, acessibilidade e fonte | ✅ | ✅ |
| 7. Eventos | ✅ | ✅ |

Rodado em 08/12/2026 sobre `88964ac`: no emulador Android API 36, com o app em pt-BR pelo idioma por app, e no simulador iPhone 17, com iOS 26.5.

Marque ✅ ou ❌. Um ❌ leva uma nota curta do que foi visto. A entrega está aceita quando todas as células estão ✅.
