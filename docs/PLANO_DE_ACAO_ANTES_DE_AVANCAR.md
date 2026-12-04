# Plano de ação antes de avançar

**Objetivo:** fechar as pendências de aceitação e reduzir os riscos que impedem tratar as funcionalidades como concluídas. Nenhuma fase deve passar pelo seu gate enquanto houver um critério de saída reprovado.

## Ordem e gates

G0 → G1 (M1) → G2 (M2) → G3 (M3) → G4 (M4) → G5 (M5/release)

As fases M2–M5 já têm protótipos ou código parcial. A ordem abaixo descreve o que falta para aceitá-las; não presume que todo o trabalho precise ser refeito.

---

## G0 — Estabelecer uma linha de base confiável

- [ ] Executar em ambiente Android configurado: testes de :core:domain, :core:data, :core:network, lint e :app:assembleDebug.
- [ ] Guardar logs, versão do APK, commit, JDK, Gradle, AGP, SDK e resultado em um registro datado.
- [ ] Confirmar que o CI executa os mesmos gates. Hoje a workflow monta o APK e executa testes, mas não declara uma etapa de lint.
- [ ] Atualizar os documentos históricos para deixar explícito o que é evidência antiga e o que foi repetido na versão atual.

**Saída:** build e suites verdes reproduzíveis; resultados atuais distinguíveis de registros históricos.

## G1 — Aceitar M1: YouTube, contexto e posicionamento seguro

### G1.1 — Restaurar e validar o overlay flutuante de YouTube

**Regra aprovada pelo usuário (04/12/2026):** manter o launcher visível enquanto o YouTube estiver em primeiro plano e permitir que ele cubra o player. O painel expandido deve usar a área segura quando identificável e se adaptar com uma altura de fallback quando não houver geometria confiável; essa alternativa também pode cobrir o vídeo.

- [x] Restaurar o serviço, controles, declarações do manifesto e inicialização do overlay opt-in; preservar a preferência habilitada entre inicializações.
- [x] Implementar posicionamento independente de resolução/densidade: usar primeiro os limites reais de `player_view`; se ausentes, tentar a superfície de vídeo com margem conservadora; calcular a base como `player.top + player.height`, depois definir a altura do painel como `usableBottom - playerBottom` e ocupar toda a largura segura. Preencher qualquer altura positiva, mesmo pequena; usar fallback responsivo (pode cobrir vídeo) somente sem geometria confiável ou quando o player alcança o fim da tela. Qualquer altura positiva abaixo do player deve ser preenchida exatamente, mesmo que pequena.
- [x] Compilar `:app:assembleDebug` e executar `:app:lintDebug` no build v0.5.4.
- [x] Instalar v0.5.4 no Galaxy A14 (SM-A145R); Package Manager confirma versionCode 10, versionName `0.5.4-floating-assistant-debug` e declarações `SYSTEM_ALERT_WINDOW` e `PACKAGE_USAGE_STATS`. O opt-in e permissões concedidas ainda precisam ser confirmados na UI.
- [ ] Com YouTube aberto, confirmar launcher automático em tela de vídeo, inclusive fullscreen; tocar e confirmar abertura do painel e disponibilidade de Chat/Transcript/Analysis sem crash.
- [ ] Verificar adaptação em retrato/paisagem, mudança de orientação e geometria ausente; registrar se o fallback cobre o player conforme permitido.
- [ ] Confirmar que o overlay some ao sair do YouTube, bloquear a tela e reabrir YouTube; validar arraste e controles de fechar/parar.
- [ ] Atualizar os critérios de aceite do README e anexar evidência atual do dispositivo.

**Resultado G1.1:** permanece aberto. No reteste de 04/12/2026, YouTube estava visível no A14, o serviço estava em primeiro plano e as permissões estavam concedidas, mas não havia janela do launcher no `WindowManager`. O telefone bloqueou antes de revalidar o opt-in/reiniciar o serviço. Corrigir e repetir o cenário automático; não iniciar a aceitação G1.2 até todos os critérios acima passarem. Evidência: [M1_DEVICE_TEST_PLAN.md](M1_DEVICE_TEST_PLAN.md).

### G1.2 — Medir identificação do vídeo

- [ ] Preencher a matriz em cada aparelho/versão YouTube suportada: vídeo normal, troca interna de vídeo, link externo, Shorts, Home/busca, miniplayer, fullscreen, pausa e app não relacionado.
- [ ] Comparar cada ID confirmado com ground truth do vídeo realmente exibido; medir precisão e cobertura separadamente.
- [ ] Garantir que vídeo desconhecido/restrito nunca herde um ID anterior ou use título, comentário ou URL incidental.
- [ ] Definir a lista de aparelhos e versões realmente suportados. Não generalizar o resultado dos links testados em Samsung para os demais cenários.

### G1.3 — Aceitar reconhecimento e sincronização de legendas

- [ ] Instrumentar somente metadados de diagnóstico para distinguir “Android não forneceu texto” de “scanner rejeitou a estrutura”, sem armazenar texto não autorizado.
- [ ] Repetir os casos de legendas visíveis que falharam e obter casos positivos reproduzíveis, em mais de um estado de reprodução e aparelho.
- [ ] Não marcar reconhecimento como aceito enquanto os casos positivos não forem demonstrados; manter a UI de indisponibilidade correta nos casos negativos.
- [ ] Especificar a fonte autorizada para aquisição automática. Se não houver fonte viável para o catálogo-alvo, deixar claro que o suporte é por importação manual autorizada.
- [ ] Validar associação ID/arquivo, idioma, cache, expiração, arquivo inválido, limpeza e ausência de mistura entre vídeos.
- [ ] Para sincronização, obter posição confiável do vídeo atual e validar seek/troca/pausa. Até então, rotular o relógio como estimado/manual e não como sincronização automática.

**Saída M1:** com geometria válida, painel começa no limite inferior medido do player e termina no fim da área útil; em fullscreen/sem geometria, o fallback de sobreposição aprovado é documentado. Identificação tem precisão/cobertura para o escopo suportado; legendas e sincronização têm critérios e resultados reproduzíveis; permissões e falhas são compreensíveis.

## G2 — Aceitar M2: vocabulário e assistente contextual

- [ ] Definir contrato e fonte para definições contextuais e exemplos gerados, incluindo autenticação, limites, erros e custo.
- [ ] Ligar a seleção de palavra à frase e vídeo atuais; cobrir palavra desconhecida, seleção inválida, repetição e falta de rede.
- [ ] Integrar chat e análise ao serviço real, ou manter ambos identificados como demonstração e não marcar integração como concluída.
- [ ] Validar TTS em aparelhos sem voz inglesa offline, confirmar a condição de rede da voz e comunicar indisponibilidade sem travar o painel.
- [ ] Definir consentimento, retenção e dados enviados antes de transmitir captions, perguntas ou IDs ao backend.

**Saída M2:** respostas usam contexto verificado do vídeo, estados de erro são tratados, e nenhum conteúdo demo aparece como resposta real.

## G3 — Aceitar M3: persistência e ciclo de aprendizagem

- [ ] Escolher armazenamento local e criar migrações/versionamento para vocabulário, notas, domínio, ocorrências, histórico e sessões de revisão.
- [ ] Garantir que salvar, editar, reiniciar o processo e abrir novamente preserva os dados.
- [ ] Definir e implementar espaçamento de revisão com datas de vencimento e resultados de cada tentativa; Easy/Hard sozinho não equivale a repetição espaçada.
- [ ] Registrar vídeos e eventos reais de aprendizagem; derivar histórico, progresso e heatmap desses registros, sem fixtures de demonstração.
- [ ] Adicionar testes de persistência, migração, cálculo de progresso, limites de datas/fuso e revisão.

**Saída M3:** dados sobrevivem a reinício e telas de histórico/progresso refletem atividade real.

## G4 — Aceitar M4: backend, identidade e pagamentos

- [ ] Configurar Firebase Authentication e definir o modelo de identidade/conta e recuperação.
- [ ] Projetar Firestore, regras de segurança, isolamento por usuário, sincronização e comportamento offline antes de conectar o cliente.
- [ ] Conectar o backend YouAbsorb AI por uma implementação real do contrato, com timeouts, erros, observabilidade e proteção de segredos.
- [ ] Definir limites Free/Pro no servidor, não apenas na UI.
- [ ] Definir fonte de verdade de entitlement para Google Play Billing e assinaturas Lemon Squeezy existentes; validar compra, renovação, cancelamento, reembolso e restauração.
- [ ] Testar regras com usuários distintos e tentativas de acesso cruzado antes de habilitar dados reais.

**Saída M4:** identidade, dados e entitlement são verificáveis no servidor; nenhum segredo fica no APK; sincronização não expõe dados de outro usuário.

## G5 — Aceitar M5: prontidão de lançamento

- [ ] Completar testes automatizados de unidade, integração e UI para fluxos críticos e falhas.
- [ ] Executar matriz de Android, fabricantes, versões do YouTube, estados do player, acessibilidade e tamanhos de tela.
- [ ] Fazer revisão de permissões/Play policy, privacidade, retenção, segurança de componentes, performance, bateria e crash reporting.
- [ ] Preparar política de privacidade, disclosures de assistente/overlay, Data Safety e justificativas das permissões.
- [ ] Fazer beta fechado com critérios de entrada/saída, coleta de defeitos e plano de rollback.
- [ ] Produzir build release assinado, verificar shrinker/obfuscation quando configurado e validar instalação/upgrade a partir da versão anterior.
- [ ] Fechar todos os bloqueadores e registrar aprovação do checklist de release.

**Saída M5:** release reproduzível e assinada, compatibilidade e política verificadas, beta aceito e plano de rollback pronto.

---

## Regras para atualizar o README

- [ ] Manter [x] apenas para item implementado e aceito conforme seu critério; marcar protótipo, experimento e cobertura parcial como tais.
- [ ] Para cada item validado em dispositivo, registrar modelo, Android, YouTube, versão do app, cenário, resultado e data.
- [ ] Não promover milestone com requisito de segurança ou precisão ainda pendente.
- [ ] Atualizar o status e os links dos registros na mesma alteração que fecha cada gate.

## Bloqueadores conhecidos no início deste plano

1. A geometria do player vem de uma captura pontual da AssistStructure; quando indisponível, o fallback responsivo pode cobrir o vídeo.
2. Legendas visíveis falharam nos casos registrados em dezembro; ainda falta comprovar o caminho positivo.
3. A identificação foi demonstrada em cenários específicos, não na matriz completa.
4. Persistência, IA real, Firebase, backend, entitlements e release continuam pendentes.
5. O build local não pôde ser repetido no ambiente da revisão porque Gradle/wrapper executável não estava disponível.

Os registros-base para atualizar os gates M1 são docs/M1_AUDIT_AND_DEVICE_TEST.md e docs/M1_BUILD_AND_OVERLAY_STATUS.md. Registros antigos devem permanecer identificados como históricos.
