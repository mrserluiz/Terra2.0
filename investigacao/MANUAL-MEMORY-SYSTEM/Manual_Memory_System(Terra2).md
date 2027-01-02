## 02/01/2027 — M004F — Terra2 7.5.0-BETA / Paper 26.4.1: aprovação de publicação

As cinco etapas da CI 53157035136 passaram na fonte 3d63ff5bb1495ce68083b3066ff7d793129158d0. O job Geyser oficial foi repetido após download externo interrompido; o mesmo artefato foi mantido. Artefato completo 18409191111, JAR 14.023.288 bytes, SHA256 7db0717959700abbd736449886ce41819e5c248c5fcae58c5100a9b336e61957. Este fechamento substitui o estado pendente registrado em M004E, preservado abaixo.

Publicação autorizada em main pelo marcador `7.5.0-BETA 26.4.1 53157035136 18409191111`; o workflow verificará CI e digest antes de criar v7.5.0-BETA. URL prevista: https://github.com/mrserluiz/Terra2.0/releases/download/v7.5.0-BETA/Terra2.jar . Consultar a Release para confirmar o upload efetivo. Não houve implantação em produção. Renderização Bedrock real e seleção WorldEdit/FAWE compatível permanecem aceitação; FAWE stock 2.16.1/2.16.3 falhou na 26.4.1. Receptor climático é fixture experimental, não AeternumSeasons oficial. 7.4.1 permanece para Paper 26.3. Histórico anterior preservado integralmente.

================================
UPDATES SITE:
Exemplo:
UPDATE > 00/00/00 - 00:00 - M003J
[conteúdo]
<END UPDATE>
=============================


UPDATE > 01/01/27 - horário não aferido - M004E

SESSÃO: K-20270101-terra2-paper2641-750
PROJETO E OBJETIVO:
Atualizar o motor independente Terra2 para Paper 26.4.1, preservando geração por mundo, cores e recuperação de biomas. MrSerLuiz solicitou a atualização e mantém a autorização de publicação; Kaelon realizou o porte e a validação. Créditos originais do Terra foram preservados.

BASE E ESTADO DESTE CHECKPOINT:
- Referência anterior: 7.4.1-BETA / Paper 26.3. Main estava em 898e677452a59c5bb84ee17842393ea334003287.
- Nova linha: 7.5.0-BETA / Paper 26.4.1 build 94 (BETA) / Java 25, Gradle 9.7.1.
- Código compilado: 3d63ff5bb1495ce68083b3066ff7d793129158d0, branch compat/paper-26.4.1.
- CI 53157035136: controlador 26.4.1, controlador legado 26.2, motor nativo e receptor experimental de clima APROVADOS. O teste Geyser falhou ANTES da inicialização do servidor: download oficial interrompido, IncompleteRead (5.222.400 bytes recebidos, 48.966.163 faltando). Foi solicitado repetir SOMENTE esse job, preservando o mesmo artefato. Publicação da release ainda pendente neste registro.
- JAR completo já baixado e inspecionado: Terra2-bukkit-7.5.0-BETA.jar, 14.023.288 bytes, SHA256 7db0717959700abbd736449886ce41819e5c248c5fcae58c5100a9b336e61957.
- Artefato 18409191111: Terra2-engine-Paper-26.4.1. ZIP SHA256 ef947ac38a427b94dc272d6719af3f331faf117b91b2ce72f775e131c00469cd conferido. É o motor completo, sem depender do Terra original; o artefato Terra2-plugin continua sendo outro controlador.

MUDANÇAS E CAUSAS CONFIRMADAS:
1. Porte real das APIs: NoiseColumn movida, estruturas assíncronas, HolderGetter.Provider/RegistryOps, RandomState com VerticalAnchor.Context, partículas por codec, LootItemFunction/Validatable e template.load estático. Tanto produção quanto teste precisam conservar o template retornado.
2. Cloud 2.0.1 não possui mapper Brigadier nativo compatível: referência a ArgumentTypeInfos removida na 26.4. Usado o backend Bukkit/LegacyPaper suportado, com novo BukkitCloudCommandSender, permissões do remetente original e autocompletar assíncrono. O teste do motor executa o comando addons, além dos comandos próprios já verificados.
3. A 26.4.1 armazena biomas por bloco, antes agrupados em células 4³. A expansão vanilla com jitter divergia da grade persistida: Aether falhava com forest/grove diferentes no mesmo ponto.
   LegacyBiomeCellResolver mantém a grade 4³ dos packs em armazenamento denso e em consultas de chunks descarregados. Amostra 64 células por seção e expande para 4096 valores sem recalcular noise para cada bloco. Isso é uma política explícita de compatibilidade dos mundos Terra autorizados; não modifica mundos vanilla.
4. /setbiome agora escreve os 64 blocos de cada célula. Snapshot registra cada valor anterior para rollback. Restauração explícita verifica a célula inteira e detecta canto alterado mesmo com âncora correta. Recuperação natural opt-in restaura apenas blocos plains, preservando outros biomas inclusive dentro da mesma célula. Formato dos overlays/cópias 4³ foi preservado.
5. A nova etapa vanilla de materiais reduz o resultado Bukkit a máscara SOLID e aplicava pedra: as ilhas tinham forma, mas os arquivos region continham apenas air/stone e as árvores não surgiam. O motor passou a escrever suas paletas diretamente com CraftChunkData no executor de geração Paper, com breakLink, heightmaps WG, beard opcional e persistência. Paper continua nas etapas normais de estruturas/features/luz/save; não foi simplesmente repetido o gerador vanilla.
6. Ponte Geyser oficial 2.13.0 build 1359: ambientOcclusionExponent(1.0f), fallback para a chamada booleana antiga, GeometryComponent minecraft:geometry.full_block em vez de unitCube removido. Nenhum fork do Geyser foi criado.

VALIDAÇÃO E LIMITES:
- Motor completo no CI: geração Community/additive native, jigsaw/processadores/loot, comandos/autorização, HYDRAXIA, salvamento/reinício, recuperação de biomas e AETHER passaram.
- Probes locais adicionais usaram JAR diagnóstico temporário com classes reconstruídas; NÃO é o JAR de distribuição. Passaram dois boots de HYDRAXIA (1368 blocos comparados, recuperação e canto da célula), AETHER (2709 pontos de densidade, 3321 células verificadas, 31 colunas de ilha/50 void, árvores reais, nenhuma estrutura vanilla), e Geyser oficial (pacotes, cores, identidade e reinício).
- Cliente Bedrock real não conectado nesses testes. Seleção real de jogador com WorldEdit/FAWE compatível e migração de um save real 26.3 continuam testes de aceitação; não afirmar que ocorreram.
- FAWE oficiais 2.16.1 e 2.16.3 falharam no startup da 26.4.1 com NoSuchFieldError Registries.CONFIGURED_FEATURE. Não foram alterados nem homologados. Baseline Geyser exclui esses binários; TERRA2_TEST_FAWE=1 habilita o teste separado estrito. Aprovar Geyser não equivale a aprovar FAWE.
- AeternumSeasons do CI é receptor experimental já fixado no workflow, não o binário oficial do autor.
- Community Packs novos que exigem config-attributes/minecraft-attributes continuam fora do suporte declarado; não remover requisitos. Fixtures OVERWORLD/TARTARUS seguem revisões imutáveis compatíveis.
- Não houve implantação no servidor de produção, regeneração de mundos reais, integração CraftEngine ou conclusão universal de conversão de datapacks. AETHER fixture é 0.2.0; não confundir com o pack do projeto AETHER 0.10.1.

INSTALAÇÃO E PRÓXIMO PASSO:
Concluir o rerun Geyser; conferir conclusão global do CI. Depois promover a main, atualizar documentação/memória e .github/terra2-release.txt para o mesmo run/artefato e verificar a release pública. NÃO trocar pelo JAR diagnóstico.
Instalar com servidor desligado, preservando packs/configs/biome-recovery e backup dos mundos. Nativos convertidos em outra DataVersion precisam de reconversão do ZIP original, sem editar DataVersion manualmente. 7.4.1 permanece referência para Paper 26.3. Geração opt-in, proteção dos mundos base e repair-plains-fallback false por padrão foram preservados.

VÍNCULOS:
- https://github.com/mrserluiz/Terra2.0/actions/runs/53157035136
- https://github.com/mrserluiz/Terra2.0/commit/3d63ff5bb1495ce68083b3066ff7d793129158d0
- https://github.com/mrserluiz/Terra2.0/blob/compat/paper-26.4.1/docs/testing/PAPER_26.4.1_PORT.md
<END UPDATE>

UPDATE > 18/12/26 - horário não aferido - M004D

SESSÃO: K-20261218-aether-pesquisa-v0101
PROJETO E OBJETIVO: preservar a pesquisa e o desenvolvimento do pack AETHER para Terra2, dos testes de terreno/dungeons à correção experimental 0.10.1. Registro autorizado pelo usuário: “Salve nossa pesquisa”. Complementa M002L e M004B; não substitui o planejamento de Aether II/Deep Aether nem os registros anteriores.

BASE, AUTORIA E ESCOPO:
- Fontes: histórico visível desta conversa, logs enviados e resultados locais produzidos durante o desenvolvimento. Nesta gravação não foram repetidos os testes nem inspecionado novamente o servidor.
- Memória canônica relida em main, blob anterior 62dd693553965008c1e11d4ea2bd442ac0ac25ed. M004C era o último UPDATE; a evolução 0.10.0/0.10.1 ainda não constava.
- MrSerLuiz definiu direção artística, requisitos, módulos WorldEdit e realizou os testes visuais no servidor. O assistente realizou adaptação, investigação e testes locais. The Aether, Aether II e Terra original são referências/projetos de terceiros; não atribuir a criação desses mods à equipe.
- Pack e plugin têm versões independentes: AETHER 0.10.1 não significa Terra2 0.10.1. JAR de referência dos testes: Terra2-bukkit-7.4.1-BETA, Paper 26.3. Nenhum plugin modificado foi entregue nesta correção.

DECISÕES — TERRENO, GEOLOGIA E CAVERNAS:
- Preservar as ilhas vastas, orgânicas e arredondadas aprovadas pelo usuário. As bordas podem ter vazios e recortes; o interior precisa de mais massa rochosa para mineração e cavernas internas.
- “Ilha geodo” significa camadas internas que acompanham a forma existente, sem transformar cada ilha em uma esfera ou empilhar esferas. Camadas em XYZ, não apenas faixas horizontais de Y.
- Casca de andesito, região interna de deepslate e núcleo com melhores minérios. Ilhas pequenas ou finas não recebem núcleo. Supergeodos raros: região dura, proteção de obsidiana e riqueza mineral maior.
- Ň representa o ponto interno que orienta camadas e cavernas. Passagens principais tendem para dentro, com desvios, ramificações, becos e cavernas rasas; entradas seletivas podem romper superfície/laterais. Não abrir automaticamente a proteção de obsidiana.
- Evitar grama/terra em superfícies internas profundas. Manter a exploração de superfície e o contorno externo como prioridades.
- Implementação 0.10: massa preenchida no envelope original, profundidade aproximada por amostras em 14 direções e células 4³; Ň escolhido por maior densidade amostrada numa região de 192 blocos. NÃO é distância exata à superfície nem centróide único por ilha conectada; ilhas grandes podem ter vários Ň regionais.
- Minérios vanilla são provisórios. Integração de blocos/minérios CraftEngine não foi implementada nesta conversa.

DECISÕES — NUVENS:
- A direção final aprovada é parecida com nuvens vanilla com volume: placas baixas, irregulares, arredondadas e variadas; não repetir oval, S ou bumerangue como molde dominante.
- Preservar pequenas e acrescentar médias/grandes. Priorizar void entre ilhas como pontos intermediários de exploração, sem formar pontes contínuas. Evitar projeção das ilhas em toda a coluna, inclusive nuvens sob o terreno.
- Abandonar núcleos especiais sólidos de materiais diferentes de neve. A implementação de teste usa superfície de neve fofa, até duas camadas de neve sólida logo abaixo e neve fofa na parte inferior.
- Adicionada nuvem Creeper ultrarrara, com olhos/boca vazados por toda a espessura. Seleção natural 1/1024 por candidata, antes do filtro de void; a build de teste também adiciona candidatas numa grade de 768 blocos. Não anunciar essa frequência de teste como raridade definitiva.
- Modelos de teste: 6 pequenos, 12 médios e 12 grandes, com quatro rotações, mais Creeper. Aparência, distribuição e frequência finais ainda precisam de inspeção no jogo.

DECISÕES — BIOMAS E FLORA:
- Bioma base: folhas verde-claras, próximas às referências Skyroot; usuário escolheu oak_log comum como tronco mais próximo. Preservar árvores atuais e variantes menores fornecidas em Aether_flora.
- Árvores douradas/prateadas concentradas em SKYROOT_GROVE, cuja grama deve ser dourada. Não aplicar a paleta dourada a toda a dimensão.
- Carvalho recebe tint de bioma; bétula e pinheiro têm cores fixas no Java. Não presumir tint em toda folha nova; verificar o ID e comportamento reais.
- Árvore azul é variante rara intencional. Subbioma SKYROOT_BLUE_TREE restrito à copa, em células alinhadas 4x4x4, mantendo o chão no bioma base.
- Copa implementada cabe numa região 12³ alinhada, com margem interna e afastamento de aproximadamente 2–3 blocos das outras copas; evitar aparência de clareira artificial. Transição visual e blending precisam de teste.
- Biomas subterrâneos não devem recolorir a superfície. Implementada sobreposição EXTRUSION 3D, com prioridade de cavernas/núcleos/árvore azul/marcador Creeper.
- IDs da build 0.10: SKYROOT_FOREST, SKYROOT_GROVE, SKYROOT_MEADOW, SKYROOT_WOODLAND, BRONZE_ISLAND, BRONZE_DUNGEON, AETHER_CAVE, AETHER_GEODE_CORE, AETHER_SUPER_GEODE, SKYROOT_BLUE_TREE e AERCLOUD_CREEPER_TEST.
- /terra2 locate biome na versão investigada busca na altura atual do jogador; não faz varredura vertical completa. Biomas de caverna/copa exigem buscar em Y adequado. Raio informado não garante cobertura total devido ao orçamento/tempo da busca.

DECISÕES — TEMPLO BRONZE:
- Dungeon rara, com três andares, disposição variável e uma única sala reservada ao futuro boss. “Sala de boss” não implica boss funcional implementado.
- Remover mini-templos antigos. Manter módulos de lobby, passagens, salas de baú, jump room e boss room. bronze_superfice_entrece.schem é a parte exposta; Bronze_Stair_Entrece.schem é uma fatia de escada de um bloco, repetida descendo um bloco por módulo.
- Marcadores de orientação: target indica conexão; bell indica entrada principal. Remover/substituir marcadores na montagem; ar intencional deve limpar o espaço das salas para evitar fusão com pedra.
- Alternância aproximadamente meio a meio entre prismarine simples e mossy_cobblestone, preservando outros estados relevantes.
- Entrada deve ser encontrável, com aproximação natural, degraus assimétricos e transição suave, evitando corte reto. Vegetação pode tomar parte do entorno, mantendo caminho transitável e porta livre.
- BRONZE_DUNGEON é o marcador de localização à frente da entrada escolhida; BRONZE_ISLAND cobre a região maior do templo. Centro do marcador fica 24 blocos à frente da porta, com raio 24.
- Novo templo de prata/Valquírias é referência futura de santuário monumental claro com terraços e ascensão. Não foi implementado aqui.
- Cofres/chaves para abrir portas e salas ocultas, baús de tesouro e proteção contra quebra são ideias futuras de integração, não mecânicas já concluídas.

ERROS CONFIRMADOS — NÃO REPETIR:
1. TerraScript: comparações precisam de agrupamento compatível com o parser. O erro “Expected BOOLEAN but found STRING” em if(px*px+pz*pz<1) foi corrigido para if((px*px+pz*pz)<1).
2. A função pública de leitura é getBlock(x,y,z), retorna STRING; “checkBlock” era nome interno e causava token inválido. O harness anterior também havia registrado incorretamente checkBlock e foi corrigido.
3. Não incluir cópias documentais .tesf em locais varridos como estruturas executáveis; usar extensão de texto para documentação.
4. Excluir e recriar o mesmo nome de mundo na mesma sessão provocou erro de seed em GenerationManager.resolve. Houve confirmação em log de seed antiga versus nova. Fazer reinício completo entre exclusão e recriação; uma tentativa falhada pode deixar pasta sem registro no Multiverse.
5. Esse incidente de seed não é a causa confirmada do problema posterior da 0.10.0.

INCIDENTE 0.10.0 — EVIDÊNCIA DOS LOGS:
- Arquivos examinados: 2026-12-05-2.log.gz e 2026-12-05-3.log.gz.
- O pack AETHER 0.10.0 chegou a registrar “Loaded config pack”, levando aproximadamente 155–167 segundos; depois Terra2 7.4.1 falhou ao habilitar com java.lang.OutOfMemoryError: Compressed class space.
- Stack passou por geração/definição de classes e ExpressionBuilder/Parser Paralithic durante montagem de samplers. Terra2 foi desativado.
- Em seguida: “Could not set generator for world ... Plugin 'Terra2 v7.4.1-BETA' is not enabled”.
- Também ocorreram “Unknown registry key ... terra:aether/aether/skyroot_woodland -> using default”. Isso explica a perda de biomas/cores e o carregamento sem gerador Terra ativo.
- Multiverse continuava exibindo Generator: Terra2:AETHER. Esse campo guarda a configuração desejada, NÃO comprova vinculação efetiva.
- Não concluir genericamente “falta RAM de heap”: o erro identificado é especificamente espaço de classes comprimidas.
- Usuário voltou à 0.9.0 devido à demora para ligar. Não houve confirmação posterior neste chat de recuperação completa das cores ou do terreno após o rollback.

CORREÇÃO EXPERIMENTAL 0.10.1:
- Descoberta local: referências YAML repetidas expandiam a configuração principal da 0.10.0 para cerca de 387156 instâncias de expressões. Testar só os 341 textos distintos não reproduzia esse custo.
- Otimização: incorporar intermediários mantendo parênteses/transformações de coordenadas, converter constantes, deduplicar dependências locais equivalentes e remover exports v10 não usados pelos scripts. Manter limites de tamanho das expressões; referências compartilhadas serializadas em shared/optimized.yml.
- Atenção a @Meta: mapas de samplers de expressão aceitam referências; os campos sampler de CACHE e MINECRAFT_INTERPOLATED investigados exigem mapa inline. Não substituir indiscriminadamente todo mapa por referência.
- Configuração principal otimizada: 3889 instâncias após expansão, redução aproximada de 99%. Nos pontos de carregamento analisados: 4026 expressões.
- Fórmulas e 178 scripts de estruturas/árvores/nuvens foram preservados; não remover novidades para simplesmente retornar ao pack antigo.

VALIDAÇÃO LOCAL REGISTRADA DA 0.10.1:
- Parser TerraScript extraído do Terra2 de referência: 178 aprovados, zero falhas.
- Paralithic: 4026 expressões compiladas e retidas simultaneamente com -Xmx512m e -XX:CompressedClassSpaceSize=64m; teste terminou em aproximadamente 14,4 segundos, usando cerca de 2,6 MB de classes comprimidas e 47,9 MB de Metaspace. Esse tempo NÃO é medição de boot do servidor.
- 243 comparações numéricas entre fórmulas antigas/compactadas em coordenadas positivas/negativas, com ruído substituto determinístico. Não equivale a avaliar o ruído nativo completo.
- Reconstrução das referências do ZIP igual às fórmulas validadas; 432 referências conferidas, 11 biomas, heranças e IDs de sampler usados nos scripts; integridade ZIP aprovada.
- O harness local usa Java 21 e classes dos parsers adaptadas para teste; não é teste do JAR distribuído em Paper/Java 25.
- NÃO HOUVE inicialização completa Paper, carga integral Tectonic/registries, medição de desempenho da geração nem validação visual/persistência Java e Bedrock da 0.10.1. Não declarar a falha resolvida no servidor sem novo log/teste.

ARTEFATO ENTREGUE:
AETHER-0.10.1-EXPRESSION-LOADING-FIX-TEST.zip
Tamanho: 4097244 bytes.
SHA256: 49cd3c9f370e8b3709b0239a5e0dc266a72ad393f7c8c031d6a31730a1c0d51e
Entregue no chat e salvo nos arquivos do usuário. Não foi publicado como release nem commitado o pack neste repositório. Esta gravação salva documentação da pesquisa, não o binário.
A área temporária sofreu manutenção posterior; não depender de caminhos scratch antigos. Recuperar o ZIP salvo pelo nome/hash antes de editar, se necessário.

PRÓXIMO PASSO E CHECKLIST:
- Servidor parado: substituir pack anterior, mantendo só um ZIP com ID AETHER ativo.
- Confirmar inicialização concluída e Terra2 ainda habilitado; “Loaded config pack” isolado não basta.
- Testar num mundo separado, por exemplo /mv create aether_v0101_teste normal --generator Terra2:AETHER.
- Verificar tempo/memória, gerador efetivo, cores perto/longe, salvar/reabrir/reiniciar e comparar Java/Bedrock.
- Inspecionar volume interno, núcleos em ilhas médias/grandes, ausência em pequenas/finas, cavernas e obsidiana protegida.
- Inspecionar variedade de nuvens, distância das ilhas, Creeper e frequência artificial de teste.
- Inspecionar flora verde/dourada/azul, isolamento das copas, entrada natural do templo, três níveis e localização à frente.
- Não prometer reparar automaticamente chunks vanilla ou biomas já substituídos. Preservar backup antes de novas operações; teste novo evita misturar gerações.
- Manter checklist e lista de biomas acessíveis na conversa, conforme preferência do usuário.
- Aguardar relato/log da 0.10.1; não há resultado de teste dessa versão no servidor nesta conversa.

<END UPDATE>

UPDATE > 16/12/26 - M004C
SESSÃO: K-20261216-terra2-modrinth
OBJETIVO: preservar a apresentação em português para o Modrinth. Rascunho preparado por K a partir das diretrizes do autor do projeto. Publicação não confirmada.
TÍTULO: Terra2 — Novos mundos, novas possibilidades.
POSICIONAMENTO: sucessor não oficial do TERRA para Paper. Creditar a equipe e os colaboradores originais, sem sugerir afiliação ou endosso.
DESTAQUES: reaproveitamento de packs compatíveis do TERRA original, geração procedural de terrenos, biomas e estruturas e configuração independente por mundo. Evitar prometer compatibilidade universal.
PLANOS DESCRITOS NO RASCUNHO: ampliar gradualmente a integração de datapacks vanilla e permitir regras de drops por mundo. Personalizar itens com NBT/componentes, nome, lore e aparência via resource pack para criar recompensas exclusivas por dimensão. Preservar a origem para impedir conversão por simples descarte e coleta em outro mundo.
VALIDAÇÃO E PRÓXIMO PASSO: registro editorial, sem teste de build nesta conversa. Antes de publicar, conferir a versão distribuída e distinguir recursos disponíveis, experimentais e planejados nas notas da versão.
<END UPDATE>

UPDATE > 15/12/26 - M004B
SESSÃO: K-20261215-packs-twilight-aether
OBJETIVO: Adaptar Aether e Twilight Forest para packs Terra2 com blocos vanilla, sem mods obrigatórios no cliente. Usuário autorizou salvar as discussões e usar a memória Terra2 como referência técnica de compatibilidade.
INTEGRAÇÃO: consultar memória canônica, documentação e código da versão instalada para schemas, addons, noise, providers, paletas, features, estruturas, biomas, cores e conversores. M002L registra 7.4.1-BETA e limites; M004A documentação. Código/testes atuais prevalecem sobre registros antigos. Planos não equivalem a implementação. Preservar identidade de bioma, máscara Bukkit, calibração Java/Bedrock por ID, isolamento por mundo. Testar em mundo novo, nunca no principal.
AETHER: usuário quer Aether II e Deep Aether bem completos. Proposta AETHER_VANILLA inclui ilhas flutuantes, raízes, cavernas, nuvens, vegetação, ruínas e masmorras; regiões Highfields, Magnetic, Arctic, Deep Aether e ambientes clássicos Skyroot. Highfields: Flourishing Field, Verdant Woods, Shrouded Forest, Shimmering Basin; Magnetic: Magnetic Scar, Turquoise Forest, Glistening Swamp, Violet Highwoods; Arctic: Frigid Sierra, Enduring Woodland, Frozen Lakes, Sheer Tundra; Deep: Aerlavender Fields, Aerglow Forest, Blue Aerglow Forest, Mystic Aerglow Forest, Golden Heights, Golden Grove, Luminescent Forest, Yagroot Swamp, Cloud, Overgrown Cloud, Sacred Lands. Conferir nomes/cobertura na versão dos mods. Sugestões Holystone→calcita/diorito; grama→grama/musgo; Skyroot→bétula; Aercloud→lã/neve fofa; Icestone→gelo compactado; Ambrosium→glowstone/ouro; Zanite→ametista; Gravitite→obsidiana chorona. Dimensão única recomendada, não confirmada. Não confundir planejamento com AETHER existente em M002L.
TWILIGHT: fonte https://github.com/mrserluiz/Twilight-Forest e ZIP enviado. Assets, dados e classes compiladas de mod de terceiros; conferir licença antes de redistribuir. Inspeção original: 22 JSON de biomas, 21 estruturas, 19 structure sets, 292 entradas em structure/ incluindo diretórios. Categorias worldgen: biome, configured_carver, configured_feature, density_function, noise_settings, placed_feature, structure, structure_set.
Biomas: clearing, dark_forest, dark_forest_center, dense_forest, dense_mushroom_forest, enchanted_forest, final_plateau, fire_swamp, firefly_forest, forest, glacier, highlands, highlands_underground, lake, mushroom_forest, oak_savannah, snowy_forest, spooky_forest, stream, swamp, thornlands, underground.
Estruturas: aurora_palace, camp, dark_tower, fallen_trunk, final_castle, giant_house, hedge_maze, hollow_tree, hydra_lair, knight_stronghold, labyrinth, large_hollow_hill, lich_tower, medium_hollow_hill, mushroom_tower, naga_courtyard, quest_grove, small_hollow_hill, swamp_hollow_tree, troll_cave, yeti_cave.
dimension/twilight_forest.json: minecraft:noise, biome source twilightforest:twilight_biomes, terrain_data twilightforest:biome_grid, settings twilightforest:twilight_noise_gen. Noise min_y=-32, height=256, sea_level=0, size_horizontal=2, size_vertical=2, aquifers/ore veins false; dimension type height=288, min_y=-32, fixed_time=13000, ambient_light=0.01, coordinate_scale=0.125, renderer próprio. Density functions forested_terrain, raw_biome_noise, raw_biome_terrain, skylight_terrain. Classes próprias de biome source, density router, canopy/glacier blanket, caves e features. Não basta importar JSON vanilla. Naga courtyard usa tipo próprio e landmark_grid; reproduzir posicionamento, clearance, adaptação ao terreno e montagem procedural. Templates NBT são peças. Enchanted Forest tem grass/foliage 65535, fog 12648408, sky 2105930, water 4159204, water fog 329011; modifier, partículas e música próprias.
MAPEAMENTO: canopy log→carvalho; twilight oak/darkwood→carvalho escuro; mangrove→mangue; mazestone→stone/tuff bricks; nagastone→mossy stone bricks; towerwood→dark oak planks; underbrick→deepslate bricks; deadrock→tuff/deepslate; aurora→ametista/terracota azul vitrificada; giant leaves→carvalho/jungle; fire jet→campfire/magma (visual). Sugestões preliminares, não aprovadas.
CATÁLOGO: Twilight_Forest_Equivalentes_Vanilla.xlsx inicial: 523 blockstates, 503 arquivos de textura detectados, 406 PNGs incorporados, 117 sem correspondência automática. Colunas PNG, ID, sugestão vanilla, escolha usuário, categoria, caminho textura. Sugestões por nome/categoria, não revisão visual integral. Segunda proposta Twilight_Forest_Por_Biomas_Estruturas.xlsx com 22 abas bioma e 5 grupos NBT gerou repetição. Terceira proposta Twilight_Forest_Catalogo_Sem_Repeticoes.xlsx: separar minérios, madeiras, flora compartilhada, construção, gelo/vidro, especiais/outros; manter nos biomas flora/blocos exclusivos e nas estruturas blocos exclusivos; registrar todas as origens em coluna própria. Um ID = uma escolha editável canônica, mestre se mantido como índice/visão derivada. PNG na primeira coluna. Preservar escolhas do usuário. As duas versões reorganizadas foram apresentadas no chat, mas geração/conteúdo integral não foram verificados neste checkpoint; não afirmar cobertura completa. Nenhum XLSX publicado neste commit.
PRÓXIMOS PASSOS: reabrir ZIP e planilha, validar catálogo e referências transitivas biome→placed_feature→configured_feature, tags, paletas e NBT; resolver modelos/parents/variantes de textura; distinguir blocos efetivamente gerados de decoração/itens; aprovar mapeamento vanilla por ID e propriedades; conferir schema Terra2 vigente; protótipo TWILIGHT_FOREST V0.1 com 22 biomas, relevo, lagos, rios, cavernas, vegetação, sem grandes estruturas inicialmente; depois converter NBT, montagem, landmarks, loot; progressão/bosses via integração futura. Testar carga, escala dos biomas, geração, persistência e Java/Bedrock. Nenhum pack Twilight executável validado nesta conversa.
<END UPDATE>

UPDATE > 15/12/26 - 00:57 (BRT) - M004A
SESSÃO: K-20261215-035700Z-terra2-manual-multilingue
PROJETO E OBJETIVO: Terra2.0 — registrar a documentação pública sobre instalação, Community Packs, conversão de datapacks, Multiverse, comandos e roadmap de loot por dimensão, incluindo idiomas.
BASE: docs/user-manual, commit 7ec59c8defa80da376b0d2e1fda84131f39d3825. Complementa M002L, que já descreve a build 7.4.1-BETA; não rebaixar o estado técnico para 7.3.0.
AUTORIA E ORIGEM: usuário solicitou organização do manual e 13 idiomas; a integração GitHub realizou os commits documentais. Isso não equivale a implementação ou teste de código.
DECISÕES: manual em docs/manual/ com capítulos de instalação, Community Packs legados, mundos via Multiverse-Core, conversor vanilla/TerraPacks, comandos, diagnóstico e planejamento de itens/loot. Separar exemplos YAML conceituais de recursos implementados. Preservar pt_BR e 12 edições en_US, es_ES, id_ID, it_IT, fr_FR, de_DE, ru_RU, pl_PL, vi_VN, tr_TR, zh_CN e ja_JP.
VALIDADO: 84 arquivos de traduções iniciais foram adicionados à branch, e depois 26 arquivos criados/alterados para índices e referência 7.3.0-BETA em 13 idiomas. Commit 7ec59c8. Main não foi alterada por esses commits nesta conversa. Não houve teste em servidor dessa documentação.
PENDENTE: traduções resumidas e capítulo 09 em inglês técnico nas outras edições; revisão de todos os capítulos para a versão atual incompleta. A memória M002L já identifica 7.4.1-BETA como build posterior. Não declarar World Loot Router, Item Provenance, baús gerados ou Natural Block Tracker como recursos concluídos.
PRÓXIMO PASSO: conferir se a branch foi incorporada à main; revisar comandos, pastas, YAML e compatibilidade contra a 7.4.1-BETA e versões posteriores; traduzir integralmente os capítulos antes de anunciar o manual como atualizado.
VÍNCULOS: M002L; https://github.com/mrserluiz/Terra2.0/tree/docs/user-manual/docs/manual ; https://github.com/mrserluiz/Terra2.0/commit/7ec59c8defa80da376b0d2e1fda84131f39d3825
<END UPDATE>

UPDATE > 15/12/26 - horário não aferido - M002L
SESSÃO: K-20261215-terra2-consolidacao
PROJETO E OBJETIVO:
Terra2.0, considerado pelo usuário nosso projeto de plugin mais ousado até aqui. Registro solicitado expressamente: “Salve-o com carinho”. Esta consolidação preserva o histórico anterior e atualiza o estado operacional; não é uma nova build nem uma implementação da ponte CraftEngine.

BASE:
Memória anterior M002K ainda descrevia investigação do motor. A conversa e os documentos de release avançaram até 7.4.1-BETA. Conferido nesta gravação: branch main em b16ef7e67b9d9d420c89fba387f4d2f61944e8f3 (checkpoint documental); código compilado da 7.4.1 em c1518ff340ca25778977293928b0218ecd5e4e19. Os relatos de testes abaixo pertencem ao histórico disponível; não representam um novo teste de produção realizado em dezembro.

AUTORIA E ORIGEM:
MrSerLuiz define objetivos, regras e testes no servidor; Kaelon/K contribui com desenvolvimento, investigação e documentação. Apresentação solicitada: “Terra 2.0 by MrSerLuiz and Kaelon”; agradecer os autores originais dfsek, duplexsystem, Astrash, solonovamax, Sancires, Aureus, RogueShade e OakLoaf. Terra2 aproveita o motor original Terra: não atribuir sua criação integral ao nosso projeto. CraftEngine, Geyser e AeternumSeasons são projetos de terceiros.

DECISÕES E MOTIVOS:
- Plugin independente: não exigir instalar o plugin Terra antigo. Preservar os algoritmos e addons úteis, modernizando especialmente o adaptador Paper/NMS.
- Gerenciar geração individualmente por mundos/dimensões, com Community Packs legados, TerraPacks próprios e adaptação de datapacks vanilla. Instalação deve começar sem geração automática; atuação somente em mundos autorizados. Mundo principal e dimensões vanilla protegidos.
- Não usar o caminho físico antigo de mundos como pressuposto universal; respeitar a estrutura moderna de dimensões e identidade efetiva de cada mundo.
- Integrações opcionais devem acompanhar APIs oficiais. Não criar um fork de Geyser ou exigir alterações no plugin de outro autor para funcionar.
- Identidade do bioma Terra e equivalente Bukkit/vanilla são informações distintas. Conservar identidade própria em paralelo para cores e regras por mundo, sem perder a compatibilidade possível com plugins.
- Java é referência das cores. Calibração Bedrock conserva ajustes globais e exclusivos por ID exato de bioma para foliage, grass e water; adicionar cor explícita não deve remover esses ajustes.
- Metadados de chunks precisam de persistência independente; Base64 aumenta tamanho, portanto a solução implementada usa binário comprimido, não Base64.
- Loot por dimensão e futura personalização de itens precisam de origem verificável para não converter itens trazidos e simplesmente descartados por jogadores. Objetivo registrado; sistema completo de itens únicos não está confirmado.

VALIDADO — BUILD E ESCOPO:
7.4.1-BETA foi compilada para Paper 26.3 / Java 25, após modernização real do adaptador nativo. A migração 7.4.0 incluiu etapas modernas de geração, resolver de biomas e sua vinculação no ServerLevel, cores nativas e mudanças de registries/NBT/loot. Não reduzir esse trabalho a trocar versões no Gradle.
CI 46138523778: cinco jobs passaram — motor nativo Paper 26.3; controlador leve 26.3; controlador leve legado 26.2; preview por posição com Geyser oficial; protocolo da ponte climática com fixture experimental. Esse último teste NÃO valida o binário oficial AeternumSeasons. O teste do controlador 26.2 NÃO comprova que o motor nativo 7.4.1 funciona em 26.2.
Artefato completo: Terra2-bukkit-7.4.1-BETA.jar, 14.018.349 bytes.
SHA256: 1e3812dded6071b61e7878be7e10d5dd4684981d3d96435b93126617238e6944.
O artefato Terra2-plugin é um controlador leve separado, não substitui o motor completo. Downloads de Actions podem exigir login e expirar; houve falha no link temporário anterior. Não prometer link permanente de release sem verificá-lo.
Correções da validação: teste de manifesto deixou de fixar a versão 7.4.0 e passou a conferir a versão atual e coerência entre módulos; packs de smoke test foram fixados em snapshots imutáveis com hashes. Atualizações upstream passaram a exigir config-attributes/minecraft-attributes ausentes no motor, então não afirmar compatibilidade com todo Community Pack “latest”, nem remover requisitos para forçar carga.
Snapshots de referência: OVERWORLD 4e407ba6f5be5eb6e3fe491db2626bd256133fb5; TARTARUS 0f4d435c8eec4287a7176c895ba14667053d1cf5. Ver terra2-engine/tools/paper-native-smoke.py.

VALIDADO — PERSISTÊNCIA DE BIOMAS:
O pack define IDs e propriedades; Terra2 registra e seleciona; Paper salva IDs nos chunks. O chunk não incorpora todo o pack: os mesmos IDs precisam ser registrados a cada inicialização.
Overlay explícito /terra2 setbiome: PDC terra2:biome_edits_v1. Identidade compatível: terra2:biome_identity_v1.
7.4.1 acrescenta cópias independentes GZIP com CRC em:
plugins/Terra2/biome-recovery/<world UUID>/<regionX.regionZ>/<chunkX.chunkZ>.natural.gz
plugins/Terra2/biome-recovery/<world UUID>/<regionX.regionZ>/<chunkX.chunkZ>.edits.gz
Gravação assíncrona com fila limitada, temporário e substituição atômica; conferir UUID, seed, posição, limites, pack e fingerprint. Atua sobre chunks carregados de mundos autorizados, sem gerar terreno nem alterar blocos. Chunks já carregados na abertura do mundo também entram na fila via WorldLoadEvent.
Edições explícitas têm prioridade. Cópia independente válida permite recuperar PDC perdido/inválido. Captura natural conserva somente células customizadas conhecidas; não inventa biomas para células desconhecidas e não refaz noise para adivinhar o passado.
Opção de reparo de fallback natural é opt-in, false por padrão:
biome-recovery:
  repair-plains-fallback: false
Essa seção é de TOPO, irmã de generation/worlds. Quando habilitada, só restaura ID customizado salvo onde agora há minecraft:plains, com fingerprint compatível. Pode conflitar com plains intencional de outro editor; usar cópia de teste. Não recupera ID cujo pack não foi registrado.
Incluir biome-recovery no backup. Não substitui backup completo do mundo; fila sobrecarregada pode adiar/descartar trabalho e exigir revisitar chunk.
Smoke tests confirmaram recuperação, restart, preservação dos blocos e de deserto não relacionado, incluindo remoção de PDC e fallback plains. Marcador: TERRA2_BIOME_COMPAT_OK recovery=true reference=minecraft:frozen_river original=terra:hydraxia/hydraxia/drafty_streams comparedBlocks=1368.
A evidência PERSISTED_EDIT em debug confirma leitura de overlay persistido; isoladamente não prova recuperação pela cópia independente.

DIAGNÓSTICOS IMPORTANTES — NÃO REPETIR CONCLUSÕES ERRADAS:
- HYDRAXIA duplicado em dois ZIPs com mesmo ID fez ambos serem rejeitados. Multiverse não conseguiu vincular o gerador do mundo gelado; carga posterior sem wrapper Terra e IDs ausentes causou fallback. Corrigir packs/configuração antes de culpar armazenamento ou apagar mundos.
- AETHER registrou e injetou corretamente naquele diagnóstico; duplicidade HYDRAXIA não explica automaticamente todo UNKNOWN de outro mundo.
- Preview Bedrock desativado por ID de calibração inexistente pode ser consequência de pack não registrado. Corrigir registro primeiro.
- Stall report mostrou também thread principal em trabalho de JourneyMap. Um relatório de stall não prova corrupção nem culpa exclusiva do gerador.
- Na instalação 7.4.1, repair-plains-fallback foi colocado dentro de worlds: erro “Mundo deve ser uma seção YAML”. Corrigir indentação/posição e fazer reinício completo. O plugin desativado permite que outros plugins carreguem mundos sem ele; evitar PlugMan/reload do motor.
- No teste subsequente do mundo gelado, lavender_fields apareceu como PERSISTED_EDIT com 26 células e Y60..75. Depois o usuário confirmou visualmente que Aether recuperou cores no Java, com folhas douradas e vegetação azul-esverdeada.
- Esse sucesso visual não substitui teste posterior de descarregar/recarregar chunks e reiniciar em produção. Validação do cliente Bedrock desse checkpoint continua pendente.
- Uma copa parcialmente colorida gerada naturalmente levantou hipótese de biomas verticais, mas isso NÃO foi confirmado. Carvalho recebe tint do bioma; bétula e pinheiro têm cores fixas no Java. Mistura de tipos de folhas pode explicar parte do efeito. Tipo de tronco não determina tipo de folha.
- /setbiome respeita limites Y do cuboide selecionado, em células 4x4x4; não assumir coluna inteira. Antes de mudar o provider, medir IDs no topo/base da árvore.
- Usuário decidiu substituir folhas fixas por novas folhas amarelas da 26.3 e aproveitar variantes fixas em árvores futuras. Não inventar ID de bloco sem consultar registro.

PENDENTE — LIMITES E PRÓXIMOS MÓDULOS:
- Repetir testes de persistência no servidor real após sair/voltar, descarregar chunk e reiniciar, separando Java e Bedrock; verificar árvores altas e cobertura vertical.
- Manter envio automático de variantes ao cliente Bedrock/reconexão, sem depender de /terra2 bedrock native manual. Há infraestrutura e teste Geyser oficial; não declarar todos os cenários de cliente resolvidos.
- Conversão integral de Dungeons and Taverns não deve ser declarada concluída apenas por fixture de jigsaw/processadores/loot. Funções, avanços e comportamento completo exigem prova no pack real.
- Aether: buscar equivalência de densidade original old_blended_noise, biomas distintos e excluir estruturas/cavernas vanilla indevidas; evolução do pack é separada da versão do plugin. Não tratar os antigos parâmetros aproximados como port fiel já concluído.
- Compatibilidade com packs recentes que exigem novos addons permanece trabalho específico.

PRÓXIMO PASSO — CRAFTENGINE (AINDA NÃO IMPLEMENTADO):
Usuário deseja usar blocos CraftEngine nas paletas, flora e estruturas da geração Terra2. Foi inspecionado o JAR oficial craft-engine-paper-plugin-26.11.jar:
net.momirealms.craftengine.bukkit.api.CraftEngineBlocks oferece loadedBlocks(), byId(Key), getBukkitBlockData(ImmutableBlockState) e place(...).
O JAR 26.11 usa net.momirealms.craftengine.libraries.nbt.CompoundTag; não assumir o NBT do upstream mais novo. loadedBlocks pode estar vazio no onEnable; respeitar prontidão/CraftEngineReloadEvent e validar IDs antes da geração.
Hoje BukkitWorldHandle.createBlockState passa por LegacyBlockSpec e Bukkit.createBlockData: ainda não resolve IDs lógicos CraftEngine. Não existe ponte CE entregue na 7.4.1 e não foi produzida 7.4.2 neste checkpoint.
Plano: ponte opcional embutida no Terra2, usando API oficial do CraftEngine instalado separadamente; resolução e validação explícita de IDs, sem fallback silencioso para ar/bloco vanilla. Só retornar BlockData não garante lifecycle, block entities, quebra/drops ou segurança de thread: testar essas partes.
Última orientação ao usuário: procurar YAML em plugins/CraftEngine/resources/<pack>/configuration/, seção blocks com ID namespaced, incluindo templates referenciados. config.yml global não é a definição do bloco.
Aguardar um YAML real de bloco funcional e seus templates, definir uso (terreno/minério/flora/estrutura), implementar integração e testar geração, salvamento, restart, quebra/loot e apresentação Java/Bedrock. O pedido atual é salvar memória, não iniciar esse desenvolvimento sem o material.

VÍNCULOS:
- Sistema: https://github.com/mrserluiz/MANUAL-MEMORY-SYSTEM
- Projeto: https://github.com/mrserluiz/Terra2.0
- Release documentada: https://github.com/mrserluiz/Terra2.0/blob/main/docs/releases/7.4.1-BETA.md
- CI: https://github.com/mrserluiz/Terra2.0/actions/runs/46138523778
- Artefato: https://github.com/mrserluiz/Terra2.0/actions/runs/46138523778/artifacts/15261296082
- Fonte compilada: https://github.com/mrserluiz/Terra2.0/commit/c1518ff340ca25778977293928b0218ecd5e4e19
<END UPDATE>

UPDATE > 26/09/26 - 15:36 - M002K

# TERRA 2.0 — M002I CONCLUÍDO / M002J INICIADO

STATUS=INVESTIGATION_ACTIVE
PHASE=REVERSE_ENGINEERING_ORIGINAL_TERRA
CURRENT_TARGET=M002J

==================================================
M002I — RESULTADO
==================================================

[FACT]

Foi localizado e confirmado o mecanismo que transforma configuração
declarativa em NoiseSampler executável.

O JAR do addon corresponde ao commit upstream:

451683aff564b98289be9aa60c3fd60b03b16ba2

NoiseAddon cria um registry cujo tipo efetivo é:

Supplier<ObjectTemplate<NoiseSampler>>

ConfigPackImpl.getOrCreateRegistry(...) reconhece automaticamente essa forma
genérica e instala GenericTemplateSupplierLoader<NoiseSampler>.

O loader:

1. recebe o mapa de configuração;
2. lê o campo "type";
3. procura o Supplier do template no registry;
4. instancia o template concreto;
5. pede ao Tectonic para preencher seus campos;
6. executa template.get();
7. retorna o NoiseSampler executável.

Campos filhos tipados como NoiseSampler passam recursivamente pelo mesmo
mecanismo. Assim, a própria árvore de objetos carregada é o Noise Graph
executável.

PIPELINE CONFIRMADO:

Pack YAML/config
    ↓
Tectonic ConfigLoader
    ↓
GenericTemplateSupplierLoader<NoiseSampler>
    ↓
campo type
    ↓
Noise template registry
    ↓
ObjectTemplate<NoiseSampler>
    ↓
template.get()
    ↓
NoiseSampler executável
    ↓
BiomeNoiseConfigTemplate.get()
    ↓
BiomeNoiseProperties

[DECISION]

M002I = COMPLETE

==================================================
M002J — ESTADO INICIAL
==================================================

[FACT]

O Noise Graph comum é montado recursivamente durante o carregamento da
configuração. Nós compostos possuem campos NoiseSampler filhos.

Exemplos confirmados:

ADD/SUB/MUL/DIV/MIN/MAX -> left + right
FBM/RIDGED/PING_PONG -> sampler
DOMAIN_WARP -> sampler + warp
CACHE -> sampler

NoiseConfigPackTemplate fornece mapas globais de samplers e functions.
EXPRESSION combina símbolos globais com símbolos locais, com os locais
sobrescrevendo nomes globais, e compila a expressão através do Paralithic.

Samplers nomeados de 2D/3D viram funções acessíveis nas expressões; também são
criadas variantes com sufixo Salted.

[OPEN]

- catálogo completo de nós e seus campos;
- semântica de dimensions em cada nó;
- regras completas de propagação/transformação de seed;
- normalizers;
- derivatives;
- comportamento diante de referências circulares;
- validação completa do grafo.

[EVIDENCE]

investigacao/results/M002I-NoiseAddon-source-trace.txt
investigacao/results/M002J-NoiseGraph-initial-spec.txt

[NEXT]

Construir uma matriz completa dos templates/nós de Noise antes de encerrar
M002J.

<END UPDATE>

UPDATE > 23/08/26 - 13:34 - M002J

# TERRA 2.0 — CONSOLIDAÇÃO DA INVESTIGAÇÃO

STATUS=INVESTIGATION_ACTIVE
PHASE=REVERSE_ENGINEERING_ORIGINAL_TERRA
CURRENT_TARGET=M002I/M002J
PROJECT=TERRA2
SOURCE_OF_TRUTH=GitHub

REPOSITORY:
https://github.com/mrserluiz/Terra2.0

==================================================
MEMORY SYSTEM MIGRATION
==================================================

[MEMORY][FACT]

Arquivo antigo:

investigacao/MANUAL-MEMORY-SYSTEM/Manual_Memory_System(Terra2).txt

Novo arquivo oficial:

investigacao/MANUAL-MEMORY-SYSTEM/Manual_Memory_System(Terra2).md

STATUS=RENAMED/MIGRATED

A partir deste UPDATE:

Manual_Memory_System(Terra2).md

passa a ser a memória operacional persistente oficial da investigação Terra 2.0.

Referências históricas a:

Manual_Memory_System(Terra2).txt
TERRA2_CONTEXT.txt

devem ser interpretadas como versões anteriores da mesma memória.

NÃO apagar histórico anterior.

O novo .md deve preservar todos os UPDATEs antigos.

==================================================
OBJETIVO DO PROJETO
==================================================

[PROJECT][CONFIRMED]

O projeto Terra2.0 tem como objetivo inicialmente RESSUSCITAR e MODERNIZAR
o antigo plugin Terra de geração procedural de mundos.

O Terra original investigado possuía suporte à geração do Minecraft
1.21.8 da nomenclatura anterior.

O ambiente moderno pretendido é Minecraft/Paper 26.x, inicialmente 26.2.

OBJETIVOS:

1. entender completamente como o Terra original funcionava;
2. identificar seu verdadeiro núcleo de geração;
3. descobrir o pipeline de geração do mundo;
4. descobrir arquitetura de ConfigPacks/Addons;
5. descobrir ChunkGenerator;
6. descobrir BiomeProvider;
7. descobrir sistema de Noise;
8. descobrir Palettes;
9. descobrir estruturas;
10. descobrir Features/Flora/vegetação;
11. descobrir cavernas, oceanos, rios e relevo;
12. descobrir como Terra entra no pipeline de geração Minecraft/Paper;
13. modernizar a plataforma para Minecraft/Paper atual;
14. preservar as partes boas da arquitetura original;
15. substituir componentes antigos incompatíveis quando necessário;
16. expandir o sistema de Packs;
17. permitir Packs próprios de TerraFormação;
18. investigar integração futura com DataPacks;
19. permitir mundos extremamente personalizáveis;
20. transformar Terra2 em algo novo, modular e extensível.

DECISION:

NÃO reconstruir o Terra inteiro do zero antes de compreender sua arquitetura.

A investigação mostrou que uma grande parte da arquitetura original
provavelmente pode ser reaproveitada conceitualmente.

==================================================
ARQUITETURA GERAL DESCOBERTA
==================================================

[ARCHITECTURE][CONFIRMED]

O Terra NÃO é um gerador monolítico.

Arquitetura observada:

Terra Core/API
    ↓
ConfigPack
    ↓
Addon System
    ↓
registries/providers
    ↓
Generator Addon
    ↓
ChunkGenerator
    ↓
Biome / Noise / Palette
    ↓
Generation Stages
    ↓
World

Existe forte separação entre:

CORE/API
PLATFORM
CONFIG PACK
ADDONS
GENERATOR
BIOME PROVIDER
NOISE
PALETTE
GENERATION STAGES

Essa arquitetura modular é considerada altamente reutilizável para Terra2.

==================================================
CONFIGPACK
==================================================

[FACT]

ConfigPack expõe elementos fundamentais do sistema.

Entre eles:

getGeneratorProvider()
getBiomeProvider()
getStages()

Fluxo inicialmente confirmado:

ConfigPack
    ↓
getGeneratorProvider()
    ↓
ChunkGeneratorProvider
    ↓
newInstance(pack)
    ↓
ChunkGenerator

ConfigPackTemplate mantém configuração como:

generatorProvider
stages
e outros componentes carregados por configuração.

ConfigPackImpl encapsula ConfigPackTemplate e disponibiliza esses componentes
para o restante da plataforma.

==================================================
ADDON SYSTEM
==================================================

[FACT]

A investigação confirmou que várias implementações concretas NÃO estão no Core.

Elas são fornecidas através de Addons JAR.

Isso explicou por que buscas iniciais por:

implements ChunkGeneratorProvider

dentro do Core não encontraram a implementação esperada.

O sistema é extensível por Addons.

Addons identificados incluem, entre muitos outros:

Terra-chunk-generator-noise-3d
Terra-config-noise-function
Terra-config-biome
Terra-config-palette
Terra-config-feature
Terra-config-flora
Terra-config-ore
Terra-config-structure
Terra-generation-stage-feature
Terra-generation-stage-structure
Biome Providers
Structure Loaders
TerraScript
etc.

ARCHITECTURAL_VALUE:

Core define contratos.
Addons fornecem implementações.

Esse princípio deve ser preservado no Terra2.

==================================================
CHUNK GENERATOR CONCRETO
==================================================

[M002C/M002D][CONFIRMED]

Addon:

Terra-chunk-generator-noise-3d-1.2.1-BETA+451683aff-all.jar

Classe Addon:

com.dfsek.terra.addons.chunkgenerator.NoiseChunkGenerator3DAddon

Generator:

com.dfsek.terra.addons.chunkgenerator.generation.NoiseChunkGenerator3D

NoiseChunkGenerator3D implementa:

com.dfsek.terra.api.world.chunk.generation.ChunkGenerator

Foi localizado o caminho concreto de criação do Generator.

PIPELINE:

ConfigPack
    ↓
ConfigPackPreLoadEvent
    ↓
NoiseChunkGenerator3DAddon.initialize()
    ↓
ConfigPack ChunkGeneratorProvider registry
    ↓
registro do provider NOISE_3D
    ↓
lambda$initialize$1(...)
    ↓
new NoiseChunkGenerator3D(...)
    ↓
ChunkGenerator executável

CONCLUSION:

O verdadeiro ChunkGenerator NÃO estava oculto no Core.

Ele é fornecido pelo addon Noise 3D.

==================================================
NOISECHUNKGENERATOR3D
==================================================

[CONFIRMED]

NoiseChunkGenerator3D recebe componentes/configuração incluindo:

ConfigPack
Platform
elevationBlend
horizontal resolution
vertical resolution
Biome PropertyKey
Palette PropertyKey
SlantCalculationMethod
controle de Slant Palettes

Ele possui:

generateChunkData(...)
getBlock(...)
getPalette(...)
getSlant(...)
samplerProvider()

Isso confirma que existe também uma capacidade de avaliar individualmente
o bloco esperado em determinada coordenada sem necessariamente gerar
o Chunk inteiro através da mesma interface pública.

POTENTIAL_TERRA2_USE:

preview
debug
terrain inspector
visualization
generation testing

==================================================
GENERATECHUNKDATA PIPELINE
==================================================

[M002E][CONFIRMED]

O generateChunkData() foi rastreado.

Fluxo conceitual confirmado:

Chunk
    ↓
SamplerProvider.getChunk(...)
    ↓
Sampler3D
    ↓
LazilyEvaluatedInterpolator
    ↓
BiomeProvider.getColumn(...)
    ↓
Biome
    ↓
BiomePaletteInfo
    ↓
Noise/Sampler evaluation
    ↓
Palette
    ↓
BlockState
    ↓
ProtoChunk.setBlock(...)

O Noise NÃO escolhe diretamente o bloco final.

Existe separação entre:

TERRAIN SHAPE
MATERIAL SELECTION
BIOME
PALETTE
BLOCKSTATE

Essa separação é arquiteturalmente importante.

==================================================
OCEAN / SEA LEVEL
==================================================

[FACT]

O pipeline identificado utiliza:

BiomePaletteInfo.seaLevel()
BiomePaletteInfo.ocean()

Quando o valor de terreno indica região vazia/negativa e a coordenada Y
está dentro do Sea Level, o sistema pode utilizar a Ocean Palette.

Portanto Ocean no estágio analisado envolve:

terrain density/value
    +
seaLevel
    +
ocean palette

Não considerar ainda que todo o sistema oceânico foi completamente analisado.

STATUS=PARTIAL

==================================================
PALETTE SYSTEM
==================================================

[M002F][CONFIRMED]

NoiseChunkGenerator3D usa BiomePaletteInfo para seleção de materiais.

BiomePaletteInfo fornece:

PaletteHolder
SlantHolder

Pipeline:

Terrain Value
    ↓
Biome
    ↓
BiomePaletteInfo
    ↓
PaletteHolder / SlantHolder
    ↓
Palette
    ↓
Palette.get(index,x,y,z,seed)
    ↓
BlockState

IMPORTANTE:

Palette NÃO é simplesmente uma lista estática de blocos.

Palette.get(...) pode utilizar:

index/depth
x
y
z
seed

para produzir BlockState.

Logo o material do terreno também pode ser procedural.

==================================================
SLANT PALETTE
==================================================

[CONFIRMED]

O Terra possui seleção especial de Palette baseada na inclinação
do relevo.

Fluxo:

BiomePaletteInfo
    ↓
SlantHolder
    ↓
depth
    ↓
SlantCalculationMethod
    ↓
terrain slant
    ↓
threshold
    ↓
Slant Palette OU Palette normal

POTENTIAL_USE:

cliffs
rock faces
mountain slopes
snow transitions
erosion-looking terrain
special cliff materials

Esse conceito é considerado importante para Terra2.

==================================================
SAMPLER PROVIDER
==================================================

[M002G][CONFIRMED]

Classe:

com.dfsek.terra.addons.chunkgenerator.generation.math.samplers.SamplerProvider

SamplerProvider NÃO é o Noise engine.

Função:

factory/cache de Sampler3D.

Utiliza Caffeine Cache.

Tamanho do cache depende de:

PluginConfig.getSamplerCache()

get(x,z,...)
converte coordenadas para Chunk.

getChunk(cx,cz,WorldProperties,BiomeProvider)
usa um WorldContext contendo:

chunk X
chunk Z
seed
minHeight
maxHeight

e cria/cacheia:

Sampler3D

==================================================
SAMPLER3D
==================================================

[M002G][CONFIRMED]

Classe:

com.dfsek.terra.addons.chunkgenerator.generation.math.samplers.Sampler3D

Possui:

ChunkInterpolator
ElevationInterpolator

sample(x,y,z):

ChunkInterpolator.getNoise(x,y,z)
+
ElevationInterpolator.getElevation(x,z)

Portanto:

Sampler3D = composição da densidade/forma 3D + elevação 2D.

==================================================
CHUNK INTERPOLATOR
==================================================

[M002H][CONFIRMED]

ChunkInterpolator recebe:

PropertyKey<BiomeNoiseProperties>

Ele consulta:

BiomeProvider
    ↓
Biome
    ↓
Biome.getContext()
    ↓
Context.get(PropertyKey<BiomeNoiseProperties>)
    ↓
BiomeNoiseProperties

Depois utiliza:

BiomeNoiseProperties.base()

que retorna:

com.dfsek.terra.api.noise.NoiseSampler

Noise é avaliado através de:

ThreadLocalNoiseHolder.getNoise(...)

IMPORTANTE:

ChunkInterpolator NÃO conhece diretamente:

Simplex
Perlin
Cellular
etc.

Ele trabalha contra a abstração:

NoiseSampler

Isso confirma desacoplamento entre:

TERRAIN GENERATOR
e
NOISE IMPLEMENTATION

==================================================
BIOME NOISE BLENDING
==================================================

[M002H][CONFIRMED]

ChunkInterpolator usa propriedades:

blendDistance
blendStep
blendWeight

para combinar valores provenientes de regiões/biomas diferentes.

Logo o Terra possui blending de Noise durante transições entre biomas.

Isso reduz transições abruptas entre terrenos produzidos
por configurações de Noise diferentes.

==================================================
ELEVATION INTERPOLATOR
==================================================

[M002H][CONFIRMED]

ElevationInterpolator também utiliza:

BiomeNoiseProperties

Porém obtém:

BiomeNoiseProperties.elevation()

que retorna:

NoiseSampler

Fluxo:

Biome
    ↓
BiomeNoiseProperties
    ↓
elevation()
    ↓
NoiseSampler.noise(seed,x,z)
    ↓
ElevationInterpolator
    ↓
double elevation

Existe blending usando:

elevationWeight

Quando regiões utilizam propriedades diferentes, o Terra pode realizar
média ponderada entre valores de elevação.

==================================================
BIOMENOISEPROPERTIES
==================================================

[M002I][CONFIRMED]

Classe:

com.dfsek.terra.addons.chunkgenerator.config.noise.BiomeNoiseProperties

É:

final record
implements Properties

Campos:

NoiseSampler base
NoiseSampler elevation
NoiseSampler carving

int blendDistance
int blendStep

double blendWeight
double elevationWeight

ThreadLocalNoiseHolder noiseHolder

Construtor:

BiomeNoiseProperties(
    NoiseSampler base,
    NoiseSampler elevation,
    NoiseSampler carving,
    int blendDistance,
    int blendStep,
    double blendWeight,
    double elevationWeight,
    ThreadLocalNoiseHolder noiseHolder
)

CONCLUSION:

BiomeNoiseProperties NÃO cria Noise.

Recebe NoiseSampler já construídos/resolvidos.

Ele funciona como container de propriedades de geração associadas ao Biome.

==================================================
TRÊS CAMADAS DE NOISE IDENTIFICADAS
==================================================

[CONFIRMED]

Cada BiomeNoiseProperties possui:

BASE
ELEVATION
CARVING

BASE:
participa da forma/densidade principal do terreno 3D.

ELEVATION:
participa da elevação 2D.

CARVING:
terceiro Noise relacionado ao processo de carving.

IMPORTANTE:

O funcionamento completo de CARVING ainda NÃO foi rastreado.

Não afirmar ainda que toda a arquitetura de cavernas está compreendida.

STATUS=CARVING_PRESENT_BUT_NOT_FULLY_TRACED

==================================================
NOISE FUNCTION ADDON
==================================================

[CONFIRMED]

Addon:

Terra-config-noise-function-1.2.0-BETA+451683aff-all.jar

Possui grande sistema modular de Noise.

Foram identificados samplers/funções como:

Simplex
OpenSimplex2
OpenSimplex2S
Perlin
Value
ValueCubic
Cellular
Gabor
White Noise
Gaussian
Positive White Noise
Constant

Fractals:
Brownian Motion
Ridged Fractal
Ping Pong

Composição:
Addition
Subtraction
Multiplication
Division
Min
Max

Transformações:
Domain Warp
Translate
Cache
Kernel
Distance
PseudoErosion
Image
LinearHeightmap

Normalizers:
Scale
Clamp
Linear
Normal
LinearMap
Posterization
Probability
Expression
CubicSpline

Também existem sistemas de expression/function evaluation.

==================================================
NOISE CONFIGURATION TEMPLATES
==================================================

[M002I][CONFIRMED_EXISTENCE]

No addon Noise foram identificados templates como:

NoiseConfigPackTemplate

FunctionTemplate

SamplerTemplate

NoiseTemplate

SimpleNoiseTemplate
ConstantNoiseTemplate
CellularNoiseTemplate
GaborNoiseTemplate

FractalTemplate
RidgedFractalTemplate
PingPongTemplate
BrownianMotionTemplate

DomainWarpTemplate
DerivativeNoiseTemplate
PseudoErosionTemplate
DistanceSamplerTemplate
ExpressionFunctionTemplate

BinaryArithmeticTemplate
TranslateSamplerTemplate
CacheSamplerTemplate
DerivativeNoiseSamplerTemplate

NormalizerTemplate
e vários normalizer templates.

ARCHITECTURAL_INFERENCE:

O Terra aparentemente possui um sistema declarativo capaz de
transformar configuração em grafos/composições de Noise.

Entretanto:

CONFIG
    ↓
TEMPLATE
    ↓
NoiseSampler

AINDA precisa ser confirmado através da análise do bytecode dos templates.

==================================================
BIOME NOISE CONFIG TEMPLATE
==================================================

[M002I][CONFIRMED_EXISTENCE]

Foi localizada:

com.dfsek.terra.addons.chunkgenerator.config.noise.BiomeNoiseConfigTemplate

Ela é atualmente o candidato mais forte para a ligação:

Biome config
    ↓
base/elevation/carving config
    ↓
NoiseSampler
    ↓
BiomeNoiseProperties

MAS:

A ligação ainda NÃO deve ser tratada como FACT
até a análise direta do bytecode confirmar a construção.

==================================================
PIPELINE CONFIRMADO ATÉ AGORA
==================================================

[FACT]

ConfigPack
    ↓
ChunkGeneratorProvider Registry
    ↓
NoiseChunkGenerator3DAddon
    ↓
NoiseChunkGenerator3D
    ↓
generateChunkData()
    ↓
SamplerProvider
    ↓
Sampler3D
    ↓
ChunkInterpolator + ElevationInterpolator
    ↓
BiomeProvider
    ↓
Biome Context
    ↓
BiomeNoiseProperties
    ↓
NoiseSampler
    ↓
terrain values
    ↓
BiomePaletteInfo
    ↓
Palette / Slant Palette
    ↓
BlockState
    ↓
ProtoChunk

==================================================
PIPELINE AINDA NÃO TOTALMENTE CONFIRMADO
==================================================

[HYPOTHESIS/ACTIVE_INVESTIGATION]

Pack YAML/config
    ↓
NoiseConfigPackTemplate
    ↓
FunctionTemplate / SamplerTemplate / NoiseTemplate
    ↓
Noise Graph
    ↓
NoiseSampler
    ↓
BiomeNoiseConfigTemplate
    ↓
BiomeNoiseProperties
    ↓
Generator

Essa é atualmente a hipótese arquitetural central.

NÃO promover para FACT antes de completar M002I.

==================================================
SISTEMAS AINDA NÃO INVESTIGADOS COMPLETAMENTE
==================================================

[PENDING]

BiomeProvider concreto e arquitetura completa dos providers.

Carving/cavernas completo.

Rios.

Oceanos além da lógica seaLevel/ocean palette já observada.

Structures.

GenerationStage.

Features.

Flora.

Árvores/vegetação.

Ores.

Locators.

Distributors.

TerraScript.

Pack completo/default pack.

Registro e resolução completa de Noise Graph.

Entrada do Terra no pipeline moderno Minecraft/Paper.

NMS específico 1.21.8 e substituição necessária para 26.x.

Integração Multiverse moderna.

DataPacks.

WorldPreset / registro moderno de mundos.

Compatibilidade com Paper 26.x.

==================================================
PRINCÍPIOS PARA TERRA2
==================================================

[DECISION]

Preservar, sempre que tecnicamente viável:

1. Core/API separado das implementações.
2. Addon System.
3. ConfigPack.
4. Registries/providers.
5. ChunkGenerator desacoplado de Noise concreto.
6. NoiseSampler como abstração.
7. Biome Properties.
8. Palette procedural.
9. Slant Palette.
10. Generation Stages.
11. Configuração declarativa.
12. Noise Graph modular.

EXPANDIR PARA:

Terra2 Core
    ↓
modern Platform Adapter
    ↓
Pack/DataPack Layer
    ↓
Biome System
    ↓
Noise Graph
    ↓
Generator
    ↓
Features/Structures
    ↓
World

==================================================
OBJETIVO DE DATAPACKS
==================================================

[PROJECT_DIRECTION]

DataPacks NÃO devem simplesmente substituir automaticamente
o sistema interno antes que sua arquitetura seja compreendida.

Direção pretendida:

usar DataPacks e/ou formato próprio moderno como camada adicional
para permitir:

custom worlds
custom biomes
custom terrain
custom noises
custom palettes
custom structures
custom vegetation
custom caves
custom oceans/rivers

A implementação exata será decidida somente depois de mapear
todo o pipeline original.

==================================================
ESTADO DOS MARCOS
==================================================

M002C = COMPLETE
Addon responsável pelo Generator identificado.

M002D = COMPLETE
ChunkGeneratorProvider e instanciação concreta identificados.

M002E = COMPLETE
generateChunkData() rastreado.

M002F = COMPLETE
Palette / Slant / BlockState identificados.

M002G = COMPLETE
SamplerProvider / Sampler3D identificados.

M002H = COMPLETE
ChunkInterpolator / ElevationInterpolator /
BiomeNoiseProperties connection identificada.

M002I = IN_PROGRESS
Noise configuration / NoiseSampler origin.

==================================================
EVIDÊNCIAS PRINCIPAIS
==================================================

EVIDENCE_ROOT:
investigacao/results/

Consultar especialmente:

M002D-generator-provider-registration.txt
M002D-provider-registration-search.txt

M002E-generateChunkData.txt
M002E-generator-fields.txt

M002F-paletteAt.txt
M002F-generator-accessors.txt

M002G-SamplerProvider-javap.txt
M002G-Sampler3D-javap.txt
M002G-sampler-implementations.txt
M002G-sampler-noise-map.txt

M002H-ChunkInterpolator-javap.txt
M002H-ElevationInterpolator-javap.txt
M002H-noise-properties-map.txt

M002I-BiomeNoiseProperties-javap.txt
M002I-BiomeNoiseProperties-signature.txt
M002I-NoiseSampler-map.txt
M002I-chunk-generator-config-map.txt
M002I-noise-function-config-map.txt

Também foram gerados para análise:

M002I-BiomeNoiseConfigTemplate-javap.txt
M002I-BiomeNoiseConfigTemplate-signature.txt

M002I-NoiseConfigPackTemplate-javap.txt
M002I-NoiseConfigPackTemplate-signature.txt

M002I-FunctionTemplate-javap.txt
M002I-FunctionTemplate-signature.txt

==================================================
PONTO EXATO PARA RETOMAR A INVESTIGAÇÃO
==================================================

[CURRENT_TARGET]

NÃO repetir M002C-M002H.

NÃO voltar a procurar genericamente por Noise.

NÃO começar ainda a estudar cada algoritmo Simplex/Perlin/etc.

RETOMAR EM:

M002I

PRIMEIRO:

analisar diretamente os seis arquivos já gerados:

1.
investigacao/results/M002I-BiomeNoiseConfigTemplate-javap.txt

2.
investigacao/results/M002I-BiomeNoiseConfigTemplate-signature.txt

3.
investigacao/results/M002I-NoiseConfigPackTemplate-javap.txt

4.
investigacao/results/M002I-NoiseConfigPackTemplate-signature.txt

5.
investigacao/results/M002I-FunctionTemplate-javap.txt

6.
investigacao/results/M002I-FunctionTemplate-signature.txt

OBJETIVO:

confirmar ou refutar:

BiomeNoiseConfigTemplate
    ↓
NoiseSampler
    ↓
new BiomeNoiseProperties(...)

e:

NoiseConfigPackTemplate
    ↓
FunctionTemplate
    ↓
Noise configuration
    ↓
NoiseSampler

==================================================
PERGUNTA CENTRAL ATUAL
==================================================

Como uma configuração escrita no Pack deixa de ser dados declarativos
e se transforma em um NoiseSampler executável?

Precisamos localizar:

CONFIG
    ↓
LOADER/TEMPLATE
    ↓
FACTORY/REGISTRY
    ↓
NoiseSampler
    ↓
BiomeNoiseProperties

Quando essa ponte estiver confirmada:

M002I = COMPLETE

==================================================
PRÓXIMO MARCO RECOMENDADO
==================================================

M002J

Somente depois de concluir M002I.

M002J deverá reconstruir:

PACK CONFIG
    ↓
NOISE GRAPH
    ↓
NoiseSampler

e identificar como diferentes templates podem ser combinados para formar
um grafo de Noise configurável.

Depois:

M002K = reconstrução do Pack real/default pack.

M002L = BiomeProvider completo.

M002M = GenerationStages / Features / Flora / Structures.

M002N = Carving / caves / rivers / ocean systems.

M003 = análise de compatibilidade Minecraft/Paper 26.x
e desenho da arquitetura moderna Terra2.

==================================================
REGRA DE CONTINUIDADE
==================================================

Ao iniciar uma nova conversa/instância:

1. Ler:
investigacao/MANUAL-MEMORY-SYSTEM/SYSTEM.md

2. Ler:
investigacao/MANUAL-MEMORY-SYSTEM/Manual_Memory_System(Terra2).md

3. Considerar GitHub como SOURCE_OF_TRUTH.

4. Consultar investigacao/results/ quando um FACT técnico precisar ser validado.

5. Não repetir investigação concluída.

6. Separar:
FACT
INFERENCE
HYPOTHESIS
DECISION

7. Não transformar hipótese em fato.

8. Sempre indicar próximo passo recomendado.

9. Quando precisar de inspeção local de JAR/class:
fornecer ao usuário o comando PowerShell exato.

10. Usuário gera results localmente e envia ao GitHub.

11. ChatGPT lê os results diretamente do GitHub e continua.

12. Quando ocorrer marco importante:
gerar UPDATE COPY AND PASTE para esta memória.

==================================================
CURRENT STATE
==================================================

PROJECT=TERRA2
ORIGINAL_PLUGIN=TERRA
REVERSE_ENGINEERING=ACTIVE

GENERATOR=KNOWN
GENERATOR_PROVIDER=KNOWN
ADDON_REGISTRATION=KNOWN
GENERATE_CHUNK_PIPELINE=KNOWN
PALETTE_SYSTEM=KNOWN
SLANT_SYSTEM=KNOWN
SAMPLER_PROVIDER=KNOWN
SAMPLER3D=KNOWN
CHUNK_INTERPOLATOR=KNOWN
ELEVATION_INTERPOLATOR=KNOWN
BIOME_NOISE_PROPERTIES=KNOWN
BASE_NOISE_SLOT=KNOWN
ELEVATION_NOISE_SLOT=KNOWN
CARVING_NOISE_SLOT=KNOWN

NOISE_CONFIGURATION=PARTIAL
NOISE_SAMPLER_FACTORY=UNKNOWN
PACK_TO_NOISE_BRIDGE=UNKNOWN
CARVING_PIPELINE=PARTIAL
BIOME_PROVIDER_FULL_PIPELINE=PENDING
GENERATION_STAGES=PENDING
FEATURES=PENDING
STRUCTURES=PENDING
FLORA=PENDING
RIVERS=PENDING
CAVES=PENDING
MODERN_26X_ADAPTER=PENDING
DATAPACK_INTEGRATION=DESIGN_TARGET

CURRENT_INVESTIGATION=M002I

NEXT_ACTION=
ANALYZE_ALREADY_GENERATED_M002I_TEMPLATE_JAVAP_FILES

DO_NOT_GENERATE_NEW_EVIDENCE_UNTIL_CURRENT_M002I_TEMPLATE_RESULTS_ARE_ANALYZED

==================================================
END CONSOLIDATED UPDATE
==================================================

<END UPDATE>

UPDATE > 15/08/26 - M002I

M002I
├── arquitetura do BiomeNoiseProperties ✓
├── base/elevation/carving ✓
├── NoiseSampler ✓
├── blending ✓
└── origem dos NoiseSampler 🔎

[M002I][FACT]
BiomeNoiseProperties foi analisado diretamente através do bytecode do addon:

Terra-chunk-generator-noise-3d-1.2.1-BETA+451683aff-all.jar

Classe:
com.dfsek.terra.addons.chunkgenerator.config.noise.BiomeNoiseProperties

A classe é:
public final class ... extends java.lang.Record
implements com.dfsek.terra.api.properties.Properties

Campos confirmados:
- NoiseSampler base
- NoiseSampler elevation
- NoiseSampler carving
- int blendDistance
- int blendStep
- double blendWeight
- double elevationWeight
- ThreadLocalNoiseHolder noiseHolder

Construtor confirmado:
BiomeNoiseProperties(
    NoiseSampler base,
    NoiseSampler elevation,
    NoiseSampler carving,
    int blendDistance,
    int blendStep,
    double blendWeight,
    double elevationWeight,
    ThreadLocalNoiseHolder noiseHolder
)

[M002I][FACT]
BiomeNoiseProperties NÃO cria os NoiseSampler.

Os três NoiseSampler são recebidos prontos pelo construtor.

Portanto:
BiomeNoiseProperties = container/record de propriedades de geração
já resolvidas, e não a fábrica dos Noise.

[M002I][FACT]
Métodos confirmados:
- base() -> NoiseSampler
- elevation() -> NoiseSampler
- carving() -> NoiseSampler
- blendDistance() -> int
- blendStep() -> int
- blendWeight() -> double
- elevationWeight() -> double
- noiseHolder() -> ThreadLocalNoiseHolder

[M002I][FACT]
A descoberta de carving adiciona uma terceira camada de Noise específica
ao sistema de terreno:

BiomeNoiseProperties
├── base
├── elevation
└── carving

[M002I][FACT]
BiomeNoiseProperties está localizado no addon:
Terra-chunk-generator-noise-3d

Não foi encontrado BiomeNoiseProperties nos outros JARs durante a busca
por nome de classe.

[M002I][FACT]
As implementações de NoiseSampler estão distribuídas principalmente no:
Terra-config-noise-function-1.2.0

Exemplos identificados anteriormente incluem:
- DimensionApplicableNoiseSampler
- CubicSplineNoiseSampler
- GaussianNoiseSampler
- PositiveWhiteNoiseSampler
- WhiteNoiseSampler
- GaborNoiseSampler

[M002I][ARCHITECTURE]
O fluxo já comprovado é:

Biome
  -> Context
  -> PropertyKey<BiomeNoiseProperties>
  -> BiomeNoiseProperties
  -> base/elevation/carving
  -> NoiseSampler
  -> ChunkInterpolator / ElevationInterpolator / carving pipeline

[M002I][IMPORTANT]
Ainda NÃO foi localizado quem executa:
new BiomeNoiseProperties(...)

Também ainda não está comprovado o caminho completo:

Pack
 -> configuração de Noise
 -> NoiseFunction
 -> NoiseSampler
 -> BiomeNoiseProperties

Essa ligação continua sendo hipótese até encontrarmos o código
responsável pela criação/injeção.

[M002I][INFERENCE]
A arquitetura indica forte desacoplamento:

configuração
  -> NoiseSampler
  -> BiomeNoiseProperties
  -> generator

O gerador trabalha com a interface NoiseSampler e não precisa conhecer
a implementação matemática específica do Noise.

Isso é considerado um princípio arquitetural desejável para o Terra 2.0.

[M002I][NEXT]
Próximo alvo:
1. Mapear classes de configuração do addon
   Terra-chunk-generator-noise-3d.
2. Mapear classes de configuração do
   Terra-config-noise-function-1.2.0.
3. Localizar a classe/factory/provider que constrói
   BiomeNoiseProperties.
4. Localizar quem transforma configuração em NoiseSampler.
5. Somente depois investigar Noise individuais.

[M002I][DECISION]
Não investigar Simplex, Perlin, Cellular ou outros Noise matemáticos
individualmente neste momento.

Primeiro descobrir:
CONFIG -> NoiseFunction -> NoiseSampler -> BiomeNoiseProperties

[M002I][EVIDENCE]
Arquivos:
investigacao/results/M002I-BiomeNoiseProperties-javap.txt
investigacao/results/M002I-BiomeNoiseProperties-signature.txt
investigacao/results/M002I-BiomeNoiseProperties-allrefs.txt
investigacao/results/M002I-BiomeNoiseProperties-map.txt
investigacao/results/M002I-BiomeNoiseProperties-refs.txt
investigacao/results/M002I-biome-noise-map.txt
investigacao/results/M002I-NoiseSampler-map.txt

[M002I][NEW COLLECTION]
Foram solicitados/gerados mapas:
investigacao/results/M002I-chunk-generator-config-map.txt
investigacao/results/M002I-noise-function-config-map.txt

Esses resultados devem ser analisados antes de qualquer nova coleta.

[CONTINUITY]
Ao continuar a investigação, consultar esta atualização antes de
interpretar M002I ou iniciar M002J.
Separar sempre FACT, INFERENCE e HYPOTHESIS.
UPDATE > 15/08/26 - M002H

[M002H][FACT]
ChunkInterpolator e ElevationInterpolator foram analisados através dos resultados
javap armazenados no GitHub.

1. ChunkInterpolator:
- Trabalha com PropertyKey<BiomeNoiseProperties>.
- Obtém BiomeNoiseProperties através do Context do Biome.
- Não recebe diretamente um Noise concreto.
- Obtém BiomeNoiseProperties.base().
- base() fornece um com.dfsek.terra.api.noise.NoiseSampler.
- O NoiseSampler é avaliado através de ThreadLocalNoiseHolder.
- O ChunkInterpolator portanto trabalha contra a abstração NoiseSampler.

Fluxo confirmado:
BiomeProvider
  -> Biome
  -> Context
  -> PropertyKey<BiomeNoiseProperties>
  -> BiomeNoiseProperties.base()
  -> NoiseSampler
  -> ThreadLocalNoiseHolder
  -> valor de Noise

2. ElevationInterpolator:
- Também utiliza PropertyKey<BiomeNoiseProperties>.
- Obtém BiomeNoiseProperties.elevation().
- elevation() fornece NoiseSampler.
- Avalia o sampler usando seed + coordenadas X/Z.
- Possui tratamento de blending entre biomas.

Fluxo confirmado:
Biome
  -> Context
  -> BiomeNoiseProperties
  -> elevation()
  -> NoiseSampler
  -> ElevationInterpolator
  -> valor de elevação

3. Blending:
- ChunkInterpolator utiliza propriedades associadas ao blending entre biomas,
  incluindo blendWeight, blendDistance e blendStep.
- ElevationInterpolator utiliza elevationWeight para ponderação.
- O Terra consegue portanto combinar Noise de diferentes biomas nas regiões
  de transição.

4. [ARCHITECTURE][FACT]
O ChunkInterpolator NÃO instancia nem conhece Noise concretos como Simplex,
Perlin ou Cellular.
Ele depende da interface:
com.dfsek.terra.api.noise.NoiseSampler

Isso demonstra desacoplamento entre:
Generator
e
Noise implementation.

5. [ARCHITECTURE][INFERENCE]
A arquitetura observada atualmente pode ser representada como:

Pack
  -> Biome configuration
  -> Biome Context
  -> BiomeNoiseProperties
  -> NoiseSampler
  -> ChunkInterpolator
  -> Sampler3D
  -> generateChunkData()

E paralelamente:

BiomeNoiseProperties
  -> elevation()
  -> NoiseSampler
  -> ElevationInterpolator
  -> Sampler3D

A parte "Pack -> BiomeNoiseProperties -> NoiseSampler" ainda não está
completamente comprovada. Precisamos localizar quem instancia/constrói
BiomeNoiseProperties e quem injeta os NoiseSampler.

6. [DECISION]
Não investigar individualmente Simplex, Perlin, Cellular etc. neste momento.
Primeiro descobrir o mecanismo que transforma configuração em NoiseSampler.

7. [NEXT]
M002I:
Investigar:
- BiomeNoiseProperties.class
- referências a BiomeNoiseProperties
- construtores/fábricas de BiomeNoiseProperties
- registro de PropertyKey relacionado a Noise
- criação/injeção de NoiseSampler
- relação entre configuração de Pack/Biome e NoiseSampler.

8. [EVIDENCE]
Resultados M002H:
investigacao/results/M002H-ChunkInterpolator-javap.txt
investigacao/results/M002H-ElevationInterpolator-javap.txt
investigacao/results/M002H-noise-properties-map.txt

9. [CONTINUITY]
Antes de iniciar M002I, consultar:
Manual_Memory_System(Terra2).txt
e os resultados M002H no GitHub.

Não considerar como FACT qualquer ligação entre Pack e NoiseSampler
até localizar o código responsável pela criação/injeção de BiomeNoiseProperties.

UPDATE > 15/08/26 - M002G

[M002G][FACT]
Investigação do addon Terra-chunk-generator-noise-3d-1.2.1-BETA+451683aff-all.jar confirmou:

1. SamplerProvider:
- Classe:
  com.dfsek.terra.addons.chunkgenerator.generation.math.samplers.SamplerProvider
- NÃO é o motor matemático de Noise.
- Atua como factory/cache de Sampler3D.
- getChunk(cx, cz, WorldProperties, BiomeProvider) cria/obtém Sampler3D associado ao contexto do mundo/chunk.
- Utiliza cache Caffeine configurado por PluginConfig.getSamplerCache().
- O contexto de geração inclui seed, altura mínima/máxima e coordenadas do chunk.

2. Sampler3D:
- Classe:
  com.dfsek.terra.addons.chunkgenerator.generation.math.samplers.Sampler3D
- Contém:
  ChunkInterpolator
  ElevationInterpolator
- sample(x,y,z) combina:
  ChunkInterpolator.getNoise(x,y,z)
  +
  ElevationInterpolator.getElevation(x,z)
- Portanto Sampler3D funciona como composição final dos valores usados pelo gerador.

3. Descoberta de arquitetura modular:
O addon Terra-chunk-generator-noise-3d não contém sozinho todos os Noise utilizados pelo Terra.
Foi identificado o addon:
  Terra-config-noise-function-1.2.0

Esse addon contém diversas funções/samplers de Noise, incluindo:
- Simplex
- OpenSimplex2
- Perlin
- Value
- Cellular
- Gabor
- Brownian Motion
- Ridged Fractal
- PingPong
- Domain Warp
- Arithmetic samplers:
  Addition
  Subtraction
  Multiplication
  Division
  Min
  Max
- Cache
- Translate
- PseudoErosion
- Distance
- Image
- Kernel
- LinearHeightmap
- entre outros.

4. [ARCHITECTURE][INFERENCE]
A arquitetura atualmente indica separação entre:
Terra Core/API
  ↓
Generator
  ↓
SamplerProvider
  ↓
Sampler3D
  ↓
ChunkInterpolator / ElevationInterpolator
  ↓
Noise Function / Sampler Graph

O mecanismo exato que conecta ChunkInterpolator às Noise Functions ainda NÃO está confirmado.

5. [DECISION]
Não investigar individualmente todas as Noise Functions neste momento.
Primeiro descobrir como ChunkInterpolator recebe/constrói o Noise configurado.
Depois investigar o sistema de Noise Graph/configuração.

6. [NEXT]
M002H:
Investigar:
ChunkInterpolator
ElevationInterpolator
BiomeNoiseProperties
NoiseProperties
NoiseFunction
e descobrir como a configuração do Pack é transformada em Samplers/Noise executáveis.

[MEMORY RULE]
Resultados M002G estão registrados nos arquivos:
investigacao/results/M002G-sampler-classes.txt
investigacao/results/M002G-SamplerProvider-javap.txt
investigacao/results/M002G-Sampler3D-javap.txt
investigacao/results/M002G-sampler-implementations.txt
investigacao/results/M002G-sampler-provider-refs.txt
investigacao/results/M002G-sampler-noise-map.txt

Sempre consultar os arquivos de results no GitHub quando uma conclusão anterior precisar ser confirmada.

UPDATE > 15/08/26 - M002F

MILESTONE=M002F
NAME=Palette selection and Slant material system identified
STATUS=CONFIRMED

FACT:F046
SOURCE=investigacao/results/M002F-paletteAt.txt
CLAIM=NoiseChunkGenerator3D selects terrain palettes through BiomePaletteInfo.
STATUS=CONFIRMED

FACT:F047
SOURCE=investigacao/results/M002F-paletteAt.txt
CLAIM=BiomePaletteInfo exposes PaletteHolder and SlantHolder for material selection.
STATUS=CONFIRMED

FACT:F048
SOURCE=investigacao/results/M002F-paletteAt.txt
CLAIM=When slant palettes are enabled, paletteAt() can select a slant palette according to terrain depth and calculated surface slant.
STATUS=CONFIRMED

FACT:F049
SOURCE=investigacao/results/M002F-paletteAt.txt
CLAIM=Palette.get(index,x,y,z,seed) returns a BlockState rather than merely selecting a static block.
STATUS=CONFIRMED

FACT:F050
SOURCE=investigacao/results/M002F-paletteAt.txt
CLAIM=The generator exposes getBlock(WorldProperties,x,y,z,BiomeProvider), allowing individual block-state evaluation without generating an entire chunk.
STATUS=CONFIRMED

ARCHITECTURE_UPDATE:
Terrain sampler value
 -> biome
 -> BiomePaletteInfo
 -> PaletteHolder / SlantHolder
 -> Palette
 -> Palette.get(...)
 -> BlockState

SLANT_SYSTEM:
BiomePaletteInfo
 -> SlantHolder
 -> depth check
 -> SlantCalculationMethod
 -> surface slant
 -> threshold
 -> slant palette OR normal palette

IMPORTANT:
Palette is a procedural BlockState selector and may receive coordinates and seed.
Therefore Terra material generation is not necessarily a static block lookup.

API_CAPABILITY:
getBlock(...) provides a direct coordinate-level terrain/block evaluation path.

CURRENT_STATE:
TerrainValue=CONFIRMED
BiomeResolution=CONFIRMED
PaletteResolution=CONFIRMED
SlantPaletteSystem=CONFIRMED
BlockStateSelection=CONFIRMED
SamplerConstruction=UNKNOWN

CURRENT_TARGET=M002G
Investigate SamplerProvider and the construction of Sampler3D.

NEXT_TARGET:
1=Identify exact SamplerProvider class.
2=Trace SamplerProvider.get().
3=Trace SamplerProvider.getChunk().
4=Identify Sampler3D implementation.
5=Determine how sampler graphs are constructed.
6=Identify configuration inputs.
7=Only after this investigate underlying Noise implementations.

DESIGN_VALUE_FOR_TERRA2:
The original architecture suggests separating:
Terrain sampling
Biome resolution
Material/palette resolution
BlockState generation

This separation should be preserved in Terra 2.0 and exposed through modern Pack/DataPack configuration.

MEMORY_RULE:
Do not move to Noise implementation before tracing SamplerProvider unless evidence shows Noise is directly constructed there.

UPDATE > 15/08/26 - M002D

MILESTONE=M002D
NAME=Concrete ChunkGeneratorProvider and instantiation path identified
STATUS=CONFIRMED

FACT:F041
SOURCE=investigacao/results/M002D-generator-provider-registration.txt
CLAIM=NoiseChunkGenerator3DAddon registers a ChunkGeneratorProvider in the ConfigPack ChunkGeneratorProvider registry during ConfigPackPreLoadEvent.
STATUS=CONFIRMED

FACT:F042
SOURCE=investigacao/results/M002D-generator-provider-registration.txt
CLAIM=The registered provider is created through an invokedynamic lambda corresponding to lambda$initialize$1.
STATUS=CONFIRMED

FACT:F043
SOURCE=investigacao/results/M002D-generator-provider-registration.txt
CLAIM=lambda$initialize$1 constructs the concrete NoiseChunkGenerator3D instance.
STATUS=CONFIRMED

FACT:F044
SOURCE=investigacao/results/M002D-generator-provider-registration.txt
CLAIM=NoiseChunkGenerator3D is instantiated with ConfigPack, Platform, elevationBlend, horizontalRes, verticalRes, biome PropertyKey, palette PropertyKey, SlantCalculationMethod and slant palette enablement.
STATUS=CONFIRMED

FACT:F045
SOURCE=investigacao/results/M002D-provider-registration-search.txt
CLAIM=The concrete NoiseChunkGenerator3D implementation exists exclusively in the Terra-chunk-generator-noise-3d addon among the scanned addon JARs.
STATUS=CONFIRMED

ARCHITECTURE_UPDATE:
ConfigPack
 -> ConfigPackPreLoadEvent
 -> NoiseChunkGenerator3DAddon.initialize()
 -> ChunkGeneratorProvider registry
 -> registered Noise 3D provider
 -> lambda$initialize$1(...)
 -> new NoiseChunkGenerator3D(...)
 -> generateChunkData()

GENERATOR_PROVIDER:
TYPE=ChunkGeneratorProvider
REGISTRATION=ChunkGeneratorProvider registry
IMPLEMENTATION=NoiseChunkGenerator3DAddon.lambda$initialize$1
OUTPUT=NoiseChunkGenerator3D

CONCRETE_GENERATOR:
CLASS=com.dfsek.terra.addons.chunkgenerator.generation.NoiseChunkGenerator3D
INTERFACE=com.dfsek.terra.api.world.chunk.generation.ChunkGenerator

M002D_RESULT:
The true executable terrain generator creation path has been identified.

PREVIOUS_UNKNOWN:
ChunkGeneratorProvider=UNKNOWN
ChunkGenerator=UNKNOWN

CURRENT_STATE:
ChunkGeneratorProvider=CONFIRMED
ChunkGenerator=CONFIRMED
ProviderInstantiationPath=CONFIRMED
generateChunkData=PARTIALLY_TRACED

HYPOTHESIS:H010
OLD=NoiseChunkGenerator3DAddon likely registers the concrete generator/configuration types into Terra's ConfigPack/registry during addon initialization.
NEW=Confirmed. NoiseChunkGenerator3DAddon registers a concrete ChunkGeneratorProvider during ConfigPackPreLoadEvent and the provider constructs NoiseChunkGenerator3D.
STATUS=CONFIRMED

CURRENT_TARGET=M002E
Trace NoiseChunkGenerator3D.generateChunkData() completely.

NEXT_TARGET:
1=Map generateChunkData() execution order.
2=Identify SamplerProvider inputs and outputs.
3=Identify biome lookup.
4=Identify BiomeNoiseProperties.
5=Identify BiomePaletteInfo.
6=Identify Palette selection.
7=Identify block placement loop.
8=Identify density/noise sampling.
9=Identify vertical/horizontal interpolation.
10=Identify slant palette logic.
11=Identify where caves/oceans/terrain shape are introduced.

DO_NOT_INVESTIGATE_YET:
Noise mathematical implementation should not be analyzed in isolation until its caller/input chain is mapped.

REUSE_VALUE_FOR_TERRA2:
The original Terra architecture provides a clean separation:
Core API
 -> addon registration
 -> provider registry
 -> generator implementation
 -> pack configuration
 -> generation pipeline.

This architecture is a strong candidate for Terra 2.0 modernization rather than rewriting the entire generator system from scratch.

UPDATE > 15/08/26 - M002C

MILESTONE=M002C
NAME=Concrete Noise 3D Chunk Generator identified
STATUS=CONFIRMED

FACT:F038
SOURCE=investigacao/results/M002-addon-jar-tree.txt
CLAIM=Terra contains a dedicated addon JAR named Terra-chunk-generator-noise-3d-1.2.1-BETA+451683aff-all.jar.
STATUS=CONFIRMED

FACT:F039
SOURCE=investigacao/results/M002-addon-generation-classes.txt
CLAIM=The Noise 3D addon contains NoiseChunkGenerator3D.class under com.dfsek.terra.addons.chunkgenerator.generation.
STATUS=CONFIRMED

FACT:F040
SOURCE=investigacao/results/M002-addon-generation-classes.txt
CLAIM=The Noise 3D addon contains NoiseChunkGenerator3DAddon.class, NoiseChunkGeneratorPackConfigTemplate, BiomeNoiseConfigTemplate, SamplerProvider, ThreadLocalNoiseHolder and multiple generation/math/interpolation components.
STATUS=CONFIRMED

ARCHITECTURE_UPDATE:
The concrete terrain generator is not located in Terra Core.
It is supplied by the Terra-chunk-generator-noise-3d addon.

CURRENT_PIPELINE:
Terra Core
 -> Addon System
 -> Terra-chunk-generator-noise-3d
 -> NoiseChunkGenerator3DAddon
 -> NoiseChunkGenerator3D
 -> generation/math/samplers
 -> noise/biome configuration
 -> palette
 -> chunk generation

HYPOTHESIS:H009
OLD=Concrete ConfigType/Factory/GeneratorProvider may be supplied by addons.
NEW=Concrete terrain-generation implementation is confirmed to exist inside the Noise 3D addon.
STATUS=PARTIALLY_CONFIRMED

HYPOTHESIS:H010
CLAIM=NoiseChunkGenerator3DAddon likely registers the concrete generator/configuration types into Terra's ConfigPack/registry during addon initialization.
STATUS=STRONG
REQUIRES=M002D-javap-analysis

CURRENT_TARGET=M002D
Analyze NoiseChunkGenerator3DAddon registration and NoiseChunkGenerator3D execution.

NEXT_TARGET:
1=Identify registration mechanism.
2=Identify concrete ConfigType/ConfigFactory.
3=Identify GeneratorProvider.
4=Trace newInstance(pack).
5=Trace generateChunkData().
6=Trace SamplerProvider.
7=Trace Noise configuration.
8=Trace Palette/Biome integration.

RULE:
Do not modify the addon JAR.
Use javap/decompilation only for structural investigation.

UPDATE > 15/08/26 - 16:59

MEMORY_FILE_RENAME:
OLD=TERRA2_CONTEXT.txt
NEW=Manual_Memory_System(Terra2).txt

STATUS=CONFIRMED

RULE:
Manual_Memory_System(Terra2).txt is now the official persistent manual memory file for the Terra2 project and technical interaction.

MEMORY_REFERENCE_UPDATE:
All future references to TERRA2_CONTEXT.txt as the active memory file should be interpreted as Manual_Memory_System(Terra2).txt.

GITHUB_PATH:
investigacao/Manual_Memory_System(Terra2).txt

EVIDENCE:
The file was successfully verified in the main branch of the GitHub repository.

NEXT:
Update internal protocol references from TERRA2_CONTEXT.txt to Manual_Memory_System(Terra2).txt where appropriate.
UPDATE > 15/08/26 - 16:40

MEMORY_PROTOCOL_UPDATE:
TERRA2_CONTEXT.txt permanece como a MEMÓRIA OPERACIONAL EXTERNA PRINCIPAL do projeto e da interação técnica.

MEMORY_STRUCTURE:
- FACTS = fatos confirmados por código/evidência.
- HYPOTHESES = interpretações ainda não totalmente comprovadas.
- DECISIONS = decisões arquiteturais do projeto Terra 2.0.
- CURRENT_STATUS = estado consolidado da investigação.
- CURRENT_TARGET = objetivo técnico imediato.
- NEXT_STEP = próximo passo recomendado.
- UPDATE = histórico cronológico das mudanças relevantes.

UPDATE_RULE:
Quando uma descoberta alterar significativamente o entendimento da arquitetura, investigação ou objetivo do projeto, registrar um novo bloco:
UPDATE > DD/MM/AA - HH:MM

O UPDATE deve registrar de forma compacta:
- milestone;
- novas descobertas;
- fatos confirmados;
- hipóteses criadas/confirmadas/refutadas;
- mudanças arquiteturais;
- decisões;
- estado atual;
- próximo objetivo.

HISTORY_RULE:
Não apagar updates históricos.
Não reescrever fatos antigos sem registrar a alteração.
Updates representam evolução cronológica da investigação.
A memória consolidada deve refletir o estado atual, enquanto UPDATE preserva como esse estado foi alcançado.

ASSISTANT_MEMORY_BEHAVIOR:
Antes de continuar uma investigação complexa:
1=Consultar TERRA2_CONTEXT.txt no GitHub.
2=Consultar os evidence files relevantes em investigacao/results/.
3=Usar os FACTS já confirmados para evitar repetir investigação.
4=Usar HYPOTHESES somente como hipóteses.
5=Verificar se novas evidências confirmam/refutam hipóteses anteriores.
6=Continuar a partir de CURRENT_TARGET.
7=Quando houver marco relevante, informar USER que uma atualização de memória é necessária.
8=Fornecer o bloco UPDATE pronto para ser adicionado ao TERRA2_CONTEXT.txt.
9=Não exigir que USER copie grandes resultados para o chat quando eles puderem ser persistidos no GitHub.
10=Quando faltar evidência local, fornecer o comando PowerShell para gerar um arquivo em investigacao/results/.
11=Após o USER atualizar o GitHub, consultar diretamente o arquivo/repositório e continuar a investigação.

EVIDENCE_MEMORY_RELATION:
investigacao/results/*.txt = evidência bruta produzida pelos comandos locais.
investigacao/*.java = arquivos de investigação selecionados.
investigacao/default-pack-tree.txt = evidência estrutural do default pack.
TERRA2_CONTEXT.txt = conhecimento consolidado + estado + histórico.
GitHub = fonte persistente de continuidade técnica.

GITHUB_WORKFLOW:
USER executa comando local
 -> saída é salva em investigacao/results/
 -> USER atualiza GitHub
 -> ASSISTANT verifica GitHub
 -> ASSISTANT analisa evidência
 -> ASSISTANT atualiza entendimento
 -> se necessário, ASSISTANT fornece UPDATE para TERRA2_CONTEXT.txt
 -> investigação continua.

MEMORY_UPDATE_TRIGGER:
Atualizar memória quando:
- novo núcleo arquitetural for identificado;
- uma hipótese importante for confirmada/refutada;
- novo componente crítico for localizado;
- pipeline de geração for confirmado;
- decisão arquitetural do Terra 2.0 for tomada;
- objetivo/ordem da investigação mudar;
- nova dependência importante for descoberta.

DO_NOT_UPDATE_FOR:
- resultados triviais;
- buscas sem resultado que não alterem o entendimento;
- pequenos comandos auxiliares;
- informações já registradas sem mudança de estado.

CURRENT_MEMORY_FORMAT:
FACTS/HYPOTHESES/DECISIONS = estado consolidado.
UPDATE = histórico cronológico.
RESULTS = evidências brutas.

PROJECT_INTERACTION_PRINCIPLE:
A memória não deve servir somente para lembrar a investigação.
Ela deve preservar a continuidade técnica do projeto Terra 2.0 e das decisões tomadas durante sua construção.

M002_MEMORY_STATE:
A investigação confirmou a existência de uma camada de configuração baseada em ConfigType/ConfigFactory/registry e identificou uma arquitetura de Addons contendo JARs externos e loaders.
Nenhum ConfigType ou ConfigFactory concreto foi encontrado no núcleo Java investigado até o momento.
Hipótese atual: componentes concretos podem ser fornecidos/registrados por Addons.
Esta hipótese ainda requer análise direta dos JARs.

CURRENT_TARGET:
M002C=Analisar arquitetura dos Addon JARs.

NEXT_INVESTIGATION:
1=Listar conteúdo dos Addon JARs.
2=Identificar manifests.
3=Identificar entrypoints/classes principais.
4=Localizar ConfigType/ConfigFactory dentro dos Addons.
5=Localizar GeneratorProvider.
6=Seguir GeneratorProvider.newInstance(pack).
7=Localizar ChunkGenerator concreto.
8=Somente depois investigar Noise e demais sistemas de TerraFormação.

END_UPDATE

UPDATE > 15/08/26 - 16:38
MILESTONE:M002B
NAME=Addon architecture identified
STATUS=CONFIRMED/PENDING_JAR_ANALYSIS

FACT:F031
SOURCE=repository/investigacao/results/M002-addon-directories.txt
CLAIM=The Terra project contains a dedicated addons/ directory.
STATUS=CONFIRMED

FACT:F032
SOURCE=repository/investigacao/results/M002-addon-files.txt
CLAIM=The addons directory contains Terra-command-addons and bootstrap addon loader JARs, while the core contains BootstrapAddonLoader, EphemeralAddon, InternalAddon, BaseAddon, BukkitAddon, NMSAddon and ConfigPackAddonsTemplate.
STATUS=CONFIRMED

FACT:F033
SOURCE=repository/investigacao/results/M002-concrete-config-types.txt
CLAIM=No concrete ConfigType implementation was found in the currently investigated Java source tree.
STATUS=CONFIRMED

FACT:F034
SOURCE=repository/investigacao/results/M002-config-factories.txt
CLAIM=No concrete ConfigFactory implementation was found in the currently investigated Java source tree.
STATUS=CONFIRMED

FACT:F035
SOURCE=repository/investigacao/results/M002-register-config-types.txt
CLAIM=ConfigPack exposes registerConfigType(), but no concrete registration call was found in the investigated core Java source.
STATUS=CONFIRMED

FACT:F036
SOURCE=repository/investigacao/results/M002-config-type-registry.txt
CLAIM=ConfigPackImpl maintains a ConfigType registry and resolves configuration objects through ConfigType.getFactory().build(...).
STATUS=CONFIRMED

FACT:F037
SOURCE=repository/investigacao/results/M002-config-load-events.txt
CLAIM=Configuration loading uses ProtoConfig and ConfigType before materializing configuration objects.
STATUS=CONFIRMED

HYPOTHESIS:H008
CLAIM=Concrete ConfigType/ConfigFactory implementations are supplied by Terra addons or external addon modules rather than the investigated core.
STATUS=STRONG
REQUIRES=M002-addon-jar-analysis

HYPOTHESIS:H009
CLAIM=The concrete ChunkGeneratorProvider may be implemented inside an addon JAR and registered into the Terra ConfigType system during addon initialization.
STATUS=STRONG
REQUIRES=M002-addon-jar-analysis

ARCH_UPDATE:
Terra Core
 -> Addon System
 -> external/internal addon JAR
 -> ConfigType registration
 -> ConfigFactory
 -> runtime configuration object
 -> possible GeneratorProvider
 -> ChunkGenerator

NEXT_TARGET:M002C
Inspect addon JAR contents, manifests, entrypoints and generation-related classes.

EVIDENCE_REQUIRED:
investigacao/results/M002-addon-jar-tree.txt
investigacao/results/M002-addon-generation-classes.txt
investigacao/results/M002-addon-manifests.txt

RULE:
Do not modify addon JARs yet.
First identify ownership, entrypoints, dependencies, registration mechanism and generation classes.

END_UPDATE

UPDATE > 15/08/26 - 15:40
MILESTONE:M002
NAME=Configuration pipeline identified
STATUS=PARTIALLY_COMPLETED

FACT:F024
SOURCE=com/dfsek/terra/config/pack/ConfigPackImpl.java
CLAIM=ConfigPackImpl creates ConfigPackTemplate and loads it through selfLoader.load(template, packManifest).
STATUS=CONFIRMED

FACT:F025
SOURCE=com/dfsek/terra/config/pack/ConfigPackImpl.java
CLAIM=Before loading ConfigPackTemplate, Terra discovers configurations and registers Meta preprocessors through registerMeta().
STATUS=CONFIRMED

FACT:F026
SOURCE=com/dfsek/terra/config/pack/ConfigPackTemplate.java
CLAIM=generator is mapped by @Value("generator") to a @Meta ChunkGeneratorProvider field.
STATUS=CONFIRMED

FACT:F027
SOURCE=com/dfsek/terra/config/preprocessor/MetaValuePreprocessor.java
CLAIM=@Meta string values beginning with $ can resolve another discovered configuration using file:key syntax.
STATUS=CONFIRMED

FACT:F028
SOURCE=com/dfsek/terra/api/config/ConfigType.java
CLAIM=ConfigType provides getTemplate(), getFactory(), and getTypeKey().
STATUS=CONFIRMED

FACT:F029
SOURCE=com/dfsek/terra/api/config/ConfigFactory.java
CLAIM=ConfigFactory.build(template, platform) constructs the runtime object represented by a configuration type.
STATUS=CONFIRMED

FACT:F030
SOURCE=com/dfsek/terra/config/pack/ConfigPackImpl.java
CLAIM=Discovered configurations containing "type" are grouped by ConfigType and materialized through ConfigType.getFactory().build(...).
STATUS=CONFIRMED

ARCH_UPDATE:
ConfigPackImpl
 -> discoverConfigurations()
 -> registerMeta()
 -> selfLoader.load(ConfigPackTemplate, packManifest)
 -> @Meta generator
 -> configuration resolution
 -> ConfigType/ConfigFactory system
 -> runtime object

M002_RESULT:
The concrete ChunkGeneratorProvider is likely supplied through Terra's configuration/type system rather than directly instantiated by ConfigPackTemplate Java code.

M002_STATUS:
CONFIGURATION_PIPELINE=CONFIRMED
CONCRETE_GENERATOR_PROVIDER=UNKNOWN
CHUNK_GENERATOR=UNKNOWN

NEXT_TARGET:
Identify ConfigType/ConfigFactory registration responsible for ChunkGeneratorProvider.

NEXT_SEARCH:
Search for:
- ConfigType implementations related to ChunkGeneratorProvider
- ConfigFactory implementations returning ChunkGeneratorProvider
- registerConfigType(...)
- TypeKey<ChunkGeneratorProvider>
- generator configuration files containing "type"
- addon registration of generator-related ConfigTypes

M002 — Configuration / Addon Architecture

ConfigPackTemplate              ✓
@Meta                           ✓
Tectonic                        ✓
ConfigType registry             ✓
ConfigFactory                   ✓
Concrete ConfigType no Core     ✗
Concrete Factory no Core        ✗
Addon directory                 ✓
Addon JARs                      ✓ ← NOVA DESCOBERTA
Addon loader                    ✓
Generation addon                ? ← PRÓXIMO
GeneratorProvider               ?
ChunkGenerator                  ?

END_UPDATE

START_MEMORY_SYSTEM

T2CTX|v1.0
PROJECT=Terra2.0
PROJECT_TYPE=REVIVE_MODERNIZE_EXPAND
SOURCE_REPO=https://github.com/mrserluiz/Terra2.0
ORIGINAL_PLUGIN=Terra
ORIGINAL_MC=1.21.8
TARGET_MC=26.2
LANG=Java
PRIMARY_SOURCE=GitHub_repository_plus_local_decompiled_source

EVIDENCE_WORKFLOW:

PURPOSE:
Permitir que resultados de comandos executados localmente sejam persistidos no GitHub
e analisados posteriormente sem depender do histórico da conversa.

RULE:
Quando uma investigação exigir execução local:
1=Assistant fornece comando PowerShell.
2=Comando deve salvar saída em investigacao/...
3=User executa localmente.
4=User faz git add/commit/push pelo GitHub/PowerShell.
5=Assistant lê o arquivo diretamente do repositório.
6=Assistant analisa resultado.
7=Se necessário, Assistant fornece próximo comando.
8=Não solicitar que User copie grandes outputs para o chat quando um arquivo pode ser usado.

RESULT_NAMING:
Preferir nomes descritivos:
investigacao/results/<tema>.txt
investigacao/dumps/<tema>.txt

EXAMPLE:
Get-ChildItem -Recurse -Filter *.java |
    Select-String "Tectonic" |
    Out-File ".\investigacao\results\tectonic-search.txt" -Encoding UTF8

GITHUB_SYNC:
git add investigacao/
git commit -m "Investigation: <description>"
git push

CONTEXT_UPDATE:
TERRA2_CONTEXT.txt deve registrar quais evidence files existem e para que servem.

MEMORY_ROLE:
TERRA2_CONTEXT.txt não é apenas investigação.
É a memória operacional persistente do projeto e da interação técnica:
- objetivo;
- decisões;
- preferências de workflow;
- protocolo de investigação;
- estado atual;
- fatos;
- hipóteses;
- resultados;
- próximos passos;
- regras para continuidade.

ASSISTANT_BEHAVIOR:
Sempre lembrar:
- usar GitHub como fonte persistente;
- consultar TERRA2_CONTEXT antes de retomar trabalho complexo;
- consultar evidence files quando referenciados;
- fornecer comando de coleta quando faltar evidência local;
- avisar quando TERRA2_CONTEXT precisar ser atualizado;
- fornecer exatamente o bloco que deve ser adicionado/alterado;
- não exigir upload manual de grandes outputs no chat.

EVIDENCE_INDEX:

E001
FILE=investigacao/results/generator-provider-search.txt
PURPOSE=Busca por implementações de ChunkGeneratorProvider
STATUS=ANALYZED

E002
FILE=investigacao/results/tectonic-search.txt
PURPOSE=Localizar sistema Tectonic
STATUS=PENDING

E003
FILE=investigacao/default-pack-tree.txt
PURPOSE=Árvore do default.zip
STATUS=PENDING

MISSION:
1=Ressuscitar o plugin Terra de TerraFormação abandonado pelo desenvolvedor.
2=Entender completamente seu funcionamento antes de reescrever.
3=Atualizar inicialmente para Minecraft 26.2.
4=Preservar/reaproveitar o máximo possível do Core original.
5=Substituir/modernizar as partes dependentes da versão antiga do Minecraft.
6=Expandir o sistema de Packs.
7=Permitir criação de novos TerraPacks altamente personalizados.
8=Adicionar integração com DataPacks.
9=Permitir que DataPacks e TerraPacks coexistam de forma controlada.
10=Transformar o projeto em uma engine moderna de geração de terreno, não apenas em um patch temporário.

PROJECT_PRINCIPLE:
"Entender primeiro; modificar depois."
Não reconstruir o Terra do zero sem antes localizar e compreender o pipeline real.
Não assumir função de uma classe apenas pelo nome.
Toda afirmação estrutural importante deve ser classificada como FACT, HYPOTHESIS ou DECISION.

PERSISTENCE:
Este arquivo é a MEMÓRIA OPERACIONAL EXTERNA do projeto.
Ele existe para preservar continuidade entre conversas.
O GitHub é a fonte persistente do código, evidências, dumps e estado da investigação.
Ao iniciar/retomar investigação, ler este arquivo antes de tomar decisões arquiteturais.
Atualizar este arquivo quando um marco importante for concluído, uma hipótese for confirmada/refutada ou uma decisão arquitetural for tomada.
Não apagar fatos históricos; alterar status e adicionar novas evidências.

RULES:
R1=FACT != HYPOTHESIS.
R2=Não tratar hipótese como fato.
R3=Não repetir investigação já concluída sem motivo.
R4=Registrar arquivo/origem das evidências quando possível.
R5=Seguir o fluxo de execução real, não busca genérica por nomes.
R6=Não investigar Noise antes de entender quem chama o Noise.
R7=Não modernizar NMS antes de compreender o Core.
R8=Preservar arquitetura útil; substituir somente o necessário.
R9=Manter separação entre Core Terra e Adapter Minecraft.
R10=Usar GitHub como fonte persistente do projeto.

ARCHITECTURE_CURRENT_MODEL:
ConfigPack
 -> ConfigPackTemplate
 -> ConfigPackImpl
 -> GeneratorProvider
 -> ChunkGenerator
 -> generateChunkData()

ConfigPack
 -> BiomeProvider

ConfigPack
 -> GenerationStage[]
 -> GenerationStage.populate()

Minecraft_boundary:
TerraBukkitPlugin
 -> BukkitChunkGeneratorWrapper
 -> NMSChunkGeneratorDelegate[v1_21_8]
 -> Terra ChunkGenerator

ARCHITECTURE_TARGET:
TerraCore
  |-- ConfigPack
  |-- GeneratorProvider
  |-- ChunkGenerator
  |-- BiomeProvider
  |-- GenerationStage
  |-- Noise/Terrain systems
  |-- Pack system
  |
  +--> MinecraftAdapter
         +--> Paper/Bukkit 26.2
         +--> NMS/version-specific bridge

TARGET_PACK_ARCHITECTURE:
TerraPack
 + pack metadata
 + generator configuration
 + biome configuration
 + stages
 + addons
 + terrain/noise configuration
 + structures/features/vegetation
 + optional DataPack integration

FACTS_CONFIRMED:

F001:
SOURCE=investigacao/ConfigPack.java
CLAIM=ConfigPack exposes getStages() and getGeneratorProvider().
STATUS=CONFIRMED

F002:
SOURCE=investigacao/ConfigPackImpl.java
LINE≈306
CLAIM=ConfigPackImpl.getStages() exists.
STATUS=CONFIRMED

F003:
SOURCE=investigacao/ConfigPackImpl.java
LINE≈341-342
CLAIM=ConfigPackImpl.getGeneratorProvider() returns template.getGeneratorProvider().
STATUS=CONFIRMED

F004:
SOURCE=investigacao/ConfigPackTemplate.java
LINE≈69
CLAIM=ConfigPackTemplate contains private @Meta ChunkGeneratorProvider generatorProvider.
STATUS=CONFIRMED

F005:
SOURCE=investigacao/ConfigPackTemplate.java
LINE≈114
CLAIM=ConfigPackTemplate exposes getGeneratorProvider().
STATUS=CONFIRMED

F006:
SOURCE=investigacao/ChunkGeneratorProvider.java
CLAIM=ChunkGeneratorProvider defines ChunkGenerator newInstance(ConfigPack).
STATUS=CONFIRMED

F007:
SOURCE=com/dfsek/terra/bukkit/TerraBukkitPlugin.java
LINE≈118
CLAIM=TerraBukkitPlugin executes pack.getGeneratorProvider().newInstance(pack).
STATUS=CONFIRMED

F008:
SOURCE=com/dfsek/terra/bukkit/generator/BukkitChunkGeneratorWrapper.java
LINE≈46
CLAIM=Wrapper delegates generation through ChunkGenerator.generateChunkData(...).
STATUS=CONFIRMED

F009:
SOURCE=com/dfsek/terra/bukkit/generator/BukkitChunkGeneratorWrapper.java
LINE≈76
CLAIM=Wrapper sets delegate using pack.getGeneratorProvider().newInstance(pack).
STATUS=CONFIRMED

F010:
SOURCE=com/dfsek/terra/bukkit/nms/v1_21_8/NMSChunkGeneratorDelegate.java
LINE≈43
CLAIM=1.21.8 NMS delegate obtains its Terra generator through pack.getGeneratorProvider().newInstance(pack).
STATUS=CONFIRMED

F011:
SOURCE=investigacao/ChunkGenerator.java
CLAIM=ChunkGenerator API defines generateChunkData(ProtoChunk, WorldProperties, BiomeProvider, int, int).
STATUS=CONFIRMED

F012:
SOURCE=investigacao/GenerationStage.java
CLAIM=GenerationStage is an independent generation-stage abstraction.
STATUS=CONFIRMED

F013:
SOURCE=investigacao/GenerationStageProvider.java
CLAIM=GenerationStageProvider defines GenerationStage newInstance(ConfigPack).
STATUS=CONFIRMED

F014:
SOURCE=com/dfsek/terra/bukkit/generator/BukkitBlockPopulator.java
CLAIM=pack.getStages().forEach(stage -> stage.populate(...)).
STATUS=CONFIRMED

F015:
SOURCE=com/dfsek/terra/config/pack/ConfigPackImpl.java
LINE≈81
CLAIM=ConfigPackImpl creates a ConfigPackTemplate instance.
STATUS=CONFIRMED

F016:
SEARCH=implements ChunkGeneratorProvider
RESULT=No Java match in current decompiled source.
STATUS=CONFIRMED_NEGATIVE

F017:
SEARCH=generatorProvider\s*=
RESULT=No Java match in current decompiled source.
STATUS=CONFIRMED_NEGATIVE

F018:
SEARCH=GeneratorProvider.*new
RESULT=No direct concrete GeneratorProvider construction found in current Java search.
STATUS=CONFIRMED_NEGATIVE

F019:
SOURCE=investigacao/ConfigPackTemplate.java
CLAIM=generatorProvider is stored as @Meta rather than visibly instantiated by ordinary Java assignment.
STATUS=CONFIRMED

F020:
SOURCE=search results
CLAIM=The concrete ChunkGeneratorProvider is not yet identified.
STATUS=CONFIRMED

F021:
SOURCE=search results
CLAIM=The actual mechanism that populates ConfigPackTemplate.generatorProvider is not yet identified.
STATUS=CONFIRMED

F022:
SOURCE=project history/investigation
CLAIM=Original plugin target/version is Minecraft 1.21.8.
STATUS=CONFIRMED

F023:
SOURCE=current project goal
CLAIM=Modern target is Minecraft 26.2.
STATUS=CONFIRMED

INVESTIGATION_NEGATIVES:
N001=No class found with "implements ChunkGeneratorProvider".
N002=No ordinary Java assignment found matching "generatorProvider =".
N003=No direct "new <ConcreteGeneratorProvider>" found by current searches.
N004=Do not conclude that the provider does not exist; current evidence indicates it is likely supplied through configuration/deserialization/registration.

HYPOTHESES:

H001:
CLAIM=generatorProvider is populated by the Terra configuration system rather than direct Java instantiation.
EVIDENCE=@Meta field + absence of concrete assignment.
CONFIDENCE=HIGH
STATUS=OPEN

H002:
CLAIM=Tectonic is involved in transforming configuration into typed objects such as GeneratorProvider.
EVIDENCE=Terra architecture uses @Meta and prior package references/known Terra configuration architecture.
CONFIDENCE=HIGH_BUT_UNPROVEN
STATUS=OPEN

H003:
CLAIM=The concrete GeneratorProvider can be located by tracing ConfigPackTemplate population and the Tectonic ConfigType/loader system.
CONFIDENCE=HIGH
STATUS=OPEN

H004:
CLAIM=GenerationStage is a post/base-population layer separate from ChunkGenerator.generateChunkData().
EVIDENCE=BukkitBlockPopulator explicitly iterates stages and calls populate().
CONFIDENCE=HIGH
STATUS=CONFIRMED_AS_ARCHITECTURAL_HYPOTHESIS; continue tracing exact timing.

H005:
CLAIM=The original Terra architecture is sufficiently modular to preserve a large part of the Core while replacing Minecraft-version-specific adapters.
CONFIDENCE=HIGH
STATUS=DESIGN_DIRECTION

CURRENT_PIPELINE:
A=ConfigPack
B=ConfigPackTemplate
C=configuration/deserialization/registration [UNKNOWN]
D=GeneratorProvider [UNKNOWN_CONCRETE]
E=ChunkGenerator [UNKNOWN_CONCRETE]
F=generateChunkData()
G=GenerationStage[]
H=BiomeProvider
I=Noise
J=features/structures/vegetation/etc.

CURRENT_EXECUTION_PATH_CONFIRMED:
TerraBukkitPlugin
 -> pack
 -> pack.getGeneratorProvider()
 -> provider.newInstance(pack)
 -> ChunkGenerator

BukkitChunkGeneratorWrapper
 -> pack.getGeneratorProvider()
 -> provider.newInstance(pack)
 -> delegate.generateChunkData(...)

BukkitBlockPopulator
 -> pack.getStages()
 -> GenerationStage.populate(...)

1.21.8_NMS:
NMSChunkGeneratorDelegate[v1_21_8]
 -> pack.getGeneratorProvider().newInstance(pack)

INVESTIGATION_ORDER:
1=ConfigPack
2=ConfigPackTemplate
3=ConfigPackTemplate population
4=Tectonic/@Meta/ConfigType/loader
5=GeneratorProvider concrete
6=ChunkGenerator concrete
7=generateChunkData()
8=GenerationStage pipeline
9=BiomeProvider concrete
10=Noise
11=default.zip structure/configuration
12=structures
13=features
14=vegetation
15=rivers
16=oceans
17=caves
18=world registration/preset integration
19=1.21.8 NMS adapter
20=26.2 adapter design
21=DataPack integration
22=TerraPack v2 design
23=new custom TerraFormation packs

DO_NOT_JUMP:
Não ir para Noise antes de identificar o ChunkGenerator concreto.
Não assumir que o nome de uma classe revela sua função.
Não substituir o Core antes de entender o pipeline.
Não remover o sistema de configuração original antes de entender Tectonic.
Não confundir Bukkit wrapper/NMS adapter com o algoritmo real de TerraFormação.

CURRENT_TARGET:
T003=Localizar mecanismo que preenche ConfigPackTemplate.generatorProvider.
T004=Localizar Tectonic/@Meta/ConfigType/loader relacionado.
T005=Localizar GeneratorProvider concreto.
T006=Seguir newInstance(pack).
T007=Localizar ChunkGenerator concreto.
T008=Seguir generateChunkData().

NEXT_COMMANDS:
Get-ChildItem -Recurse -Filter *.java | Select-String "com.dfsek.tectonic"
Get-ChildItem -Recurse -Filter *.java | Select-String "@Meta"
Get-ChildItem -Recurse -Filter *.java | Select-String "TypeRegistry"
Get-ChildItem -Recurse -Filter *.java | Select-String "Tectonic"
Get-Content ".\com\dfsek\terra\config\pack\ConfigPackImpl.java" | Select-Object -Skip 60 -First 220
Get-Content ".\com\dfsek\terra\config\pack\ConfigPackTemplate.java"

DEFAULT_PACK:
STATUS=NOT_YET_MAPPED
TARGET=packs/default.zip
ACTION=list_zip_tree_then_correlate_files_to_ConfigPackTemplate/@Meta

GITHUB_WORKFLOW:
LOCAL_CHANGE
 -> git add .
 -> git commit -m "..."
 -> git push
 -> assistant reads GitHub
 -> investigation continues

FILES_CURRENTLY_EXPECTED:
investigacao/ConfigPack.java
investigacao/ConfigPackImpl.java
investigacao/ConfigPackTemplate.java
investigacao/ChunkGenerator.java
investigacao/ChunkGeneratorProvider.java
investigacao/GenerationStage.java
investigacao/GenerationStageProvider.java
investigacao/TERRA2_CONTEXT.txt [THIS FILE]

FUTURE_CONTEXT_UPDATE_RULE:
Quando houver novo marco:
1=Adicionar FACTS novos.
2=Atualizar HYPOTHESES confirmadas/refutadas.
3=Atualizar CHECKLIST/STATUS.
4=Atualizar CURRENT_TARGET.
5=Registrar DECISIONS.
6=Registrar arquivos-fonte relevantes.
7=Preservar histórico importante.
8=Não reescrever fatos antigos sem registrar a mudança.

DECISIONS:

D001:
DECISION=Investigar antes de modernizar.
STATUS=ACTIVE

D002:
DECISION=Preservar Core modular do Terra quando tecnicamente viável.
STATUS=ACTIVE

D003:
DECISION=Separar Terra Core de Minecraft Adapter.
STATUS=ACTIVE

D004:
DECISION=Terra 2.0 deve suportar DataPacks e novos TerraPacks.
STATUS=ACTIVE

D005:
DECISION=GitHub é o repositório persistente da investigação e código.
STATUS=ACTIVE

D006:
DECISION=TERRA2_CONTEXT.txt é a memória operacional externa da investigação.
STATUS=ACTIVE

LONG_TERM_ARCHITECTURE_GOAL:
TerraCore
 -> Pack Engine
 -> Config Engine
 -> Generator Engine
 -> Biome Engine
 -> Noise/Terrain Engine
 -> Stage/Feature Engine
 -> DataPack bridge
 -> Minecraft 26.2 Adapter

DESIRED_RESULT:
Um Terra moderno que:
- gere terrenos personalizados;
- permita novos TerraPacks;
- permita configuração profunda;
- possa reutilizar DataPacks;
- possa combinar sistemas de geração;
- minimize dependência de NMS;
- seja atualizável para futuras versões do Minecraft;
- mantenha arquitetura modular;
- preserve o máximo possível do conhecimento/algoritmos do Terra original.

END_STATE:
INVESTIGATION_ACTIVE
CURRENT_MILESTONE=FIND_CONCRETE_GENERATOR_PROVIDER
NEXT_MILESTONE=TRACE_CHUNK_GENERATOR_AND_REAL_TERRAFORMATION_PIPELINE

CHECKLIST:

[✓] GitHub repository
[✓] Decompiled Terra source
[✓] ConfigPack
[✓] ConfigPackImpl
[✓] ConfigPackTemplate
[✓] ChunkGenerator API
[✓] ChunkGeneratorProvider API
[✓] GenerationStage API
[✓] GenerationStageProvider API
[✓] Bukkit generation bridge
[✓] NMS 1.21.8 bridge
[✓] GeneratorProvider call path
[ ] ConfigPackTemplate population
[ ] Tectonic loader
[ ] @Meta resolution
[ ] ConfigType/registry
[ ] GeneratorProvider concrete
[ ] ChunkGenerator concrete
[ ] generateChunkData pipeline
[ ] GenerationStage concrete implementations
[ ] BiomeProvider concrete
[ ] Noise system
[ ] default.zip mapping
[ ] Terrain configuration
[ ] Rivers
[ ] Oceans
[ ] Caves
[ ] Structures
[ ] Vegetation
[ ] Features
[ ] World registration
[ ] NMS 26.2 adapter
[ ] DataPack bridge
[ ] TerraPack v2
[ ] Custom TerraFormation packs

MILESTONE:M001
NAME=Core API execution path identified
STATUS=COMPLETED

RESULT:
ConfigPack -> GeneratorProvider -> ChunkGenerator
and
ConfigPack -> GenerationStage[]
are confirmed execution paths.

[ACTIVE INVESTIGATION]
CURRENT = M002H
STATUS = IN_PROGRESS

[INVESTIGATION RULE]
Não avançar para componentes matemáticos individuais antes de descobrir
como o pipeline de configuração os instancia e conecta.

[EVIDENCE RULE]
FACT = confirmado por código/bytecode/evidência do repositório.
INFERENCE = conclusão arquitetural ainda sujeita a confirmação.
HYPOTHESIS = possibilidade ainda não comprovada.
DECISION = decisão tomada para o projeto Terra 2.0.

[CONTINUITY RULE]
Antes de continuar uma investigação:
1. Ler Manual_Memory_System(Terra2).txt no GitHub.
2. Consultar os results relevantes do GitHub.
3. Manter a nomenclatura M002/M002H/etc.
4. Registrar descobertas arquiteturais importantes antes de mudar de marco.
5. Sempre fornecer os comandos PowerShell necessários para gerar novos arquivos de evidência.
6. Usuário atualiza a memória manual pelo GitHub quando solicitado.
NAME=Identify configuration mechanism that populates generatorProvider
STATUS=ACTIVE
