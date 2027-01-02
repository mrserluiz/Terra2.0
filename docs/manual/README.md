# Manual do usuário — Terra2.0

**Idioma:** Português (Brasil) · **Build atual:** 7.5.0-BETA (Paper 26.4.1 / Java 25) · capítulos iniciais: referência histórica 7.0.14-BETA

Este manual documenta o comportamento confirmado na documentação da build de referência. Se seu JAR for mais recente, confira as notas da versão correspondente. Recursos futuros estão identificados como **planejados**, e exemplos conceituais não são comandos válidos.

## Índice

1. [Instalação e configuração](01-instalacao-configuracao.md)
2. [Community Packs do Terra original](02-community-packs.md)
3. [Criação de mundos com Multiverse-Core](03-multiverse.md)
4. [Conversor de datapacks vanilla e TerraPacks](04-conversor-datapacks.md)
5. [Comandos, diagnóstico e solução de problemas](05-comandos-diagnostico.md)
6. [Futuro gerenciamento de itens e loot por mundo](06-itens-loot-mundiais.md)

**Regras fundamentais:** geração desativada por padrão; autorize cada mundo; preserve `world`, `world_nether` e `world_the_end`; teste sempre em mundos novos; não troque o JAR com o servidor ligado; não altere o plano de geração de mundos existentes.

Referências técnicas: [BUILD-STATUS](../../BUILD-STATUS.md) · [TERRAPACKS](../../terra2-engine/TERRAPACKS.md) · [Diagnósticos](../../terra2-engine/DIAGNOSTICS.md).

## Idiomas / Languages

- [English (en_US)](en_US/README.md)
- [Español (es_ES)](es_ES/README.md)
- [Bahasa Indonesia (id_ID)](id_ID/README.md)
- [Italiano (it_IT)](it_IT/README.md)
- [Français (fr_FR)](fr_FR/README.md)
- [Deutsch (de_DE)](de_DE/README.md)
- [Português (Brasil) (pt_BR)](README.md)
- [Русский (ru_RU)](ru_RU/README.md)
- [Polski (pl_PL)](pl_PL/README.md)
- [Tiếng Việt (vi_VN)](vi_VN/README.md)
- [Türkçe (tr_TR)](tr_TR/README.md)
- [简体中文 (zh_CN)](zh_CN/README.md)
- [日本語 (ja_JP)](ja_JP/README.md)

7. [Novos comandos (7.0.22-BETA)](07-world-commands.md)

8. [Identificar e localizar biomas e estruturas (7.0.23-BETA)](08-discovery.md)
9. [API de clima por mundo e integração opcional com Aeternum (7.0.24-BETA)](../CLIMATE_API.md)
10. [Biomas próprios persistentes e compatibilidade vanilla (7.0.25-BETA)](../BIOME_COMPATIBILITY.md)

11. [Atualização 7.0.30: novidades desde a 7.0.25](../releases/7.0.30-BETA.md)
12. [Cores Bedrock, persistência e edição com WorldEdit](../BEDROCK_BIOMES.md#persistência-e-edição--7030-beta)

A ponte de cores nativas exige mundo CUSTOM. A edição de biomas funciona também em VANILLA_COMPATIBLE, mas não ativa a ponte visual nesse modo.

13. [Calibração Bedrock com Java como referência (7.3.0-BETA)](../releases/7.3.0-BETA.md)

14. [Cores finais por bioma e debug Bedrock (7.3.1-BETA)](../releases/7.3.1-BETA.md)

15. [Cor-base e ajustes globais/por bioma (7.3.2-BETA)](../releases/7.3.2-BETA.md)

16. [Densidade nativa Minecraft e AETHER 0.2.0 (7.3.3-BETA)](../releases/7.3.3-BETA.md) · [Instalação do pack](../../terra2-engine/tools/fixtures/aether/README.md)

17. [Ativação automática Bedrock e reenvio de copas/colunas completas (7.3.4-BETA)](../releases/7.3.4-BETA.md)

18. [7.3.5 — recuperação de setbiome, diagnóstico por altura e FAWE](../releases/7.3.5-BETA.md)

19. [7.4.0 — porte nativo Paper 26.3 e migração do 26.2](../releases/7.4.0-BETA.md) · Paper 26.2: mantenha a 7.3.5-BETA.

21. [7.5.0 — Paper 26.4.1, materiais e biomas por bloco](../releases/7.5.0-BETA.md) · Paper 26.3: mantenha a 7.4.1-BETA.
