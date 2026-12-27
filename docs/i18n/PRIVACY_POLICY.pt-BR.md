# Política de Privacidade — BeatWeave

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Aplicativo:** BeatWeave (`com.northfield.beatweave`)  
**Contato de Suporte:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Arquitetura Offline-First e Zero Contas Forçadas
O BeatWeave foi projetado para operar **100% offline** por padrão. Seus romances, cartões de batida de Blake Snyder, gráficos de relacionamento de personagens, temporizadores de word-sprint e sequências de escrita são armazenados localmente no seu dispositivo em um banco de dados Room SQLite e preferências do Jetpack DataStore. O BeatWeave não exige **criação obrigatória de conta** e exibe **zero publicidade de terceiros**.

## 2. Política de Permissões
O BeatWeave solicita **zero permissões sensíveis em tempo de execução** (sem localização, microfone, contatos ou permissões de armazenamento persistente). Quando você escolhe escanear um cartão físico ou importar/exportar um arquivo de manuscrito, o BeatWeave usa o Seletor de Fotos do sistema sem permissões (`PickVisualMedia`) e a Framework de Acesso ao Armazenamento (`OpenDocument` / `FileProvider`) para que apenas o arquivo ou imagem exato selecionado seja acessado.

## 3. Login Opcional com Google e Sincronização em Nuvem (Pro)
Se você optar por fazer login com o Google no **Studio Vault**, o BeatWeave usará o Google Credential Manager e o Firebase Authentication (inquilino Identity Platform `beat-weave-kc2dx`) para autenticar sua conta e sincronizar seus registros de histórias (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, preferências e resumos de auditoria de IA) para um banco de dados Cloud Firestore isolado por inquilino (`beat-weave`) sob seu caminho de usuário privado `/users/{uid}/`. Você pode sair ou continuar offline a qualquer momento.

## 4. Auditor de Continuidade Opcional Gemini 2.5 Flash (Pro)
Quando você invoca explicitamente **Run Beat-Gap Audit** ou **Scan Index Card**, o BeatWeave envia o JSON da sua folha de batidas atual ou a imagem do cartão de índice selecionada para o Firebase AI Logic do Google (`gemini-2.5-flash`) exclusivamente para retornar diagnósticos de continuidade ou transcrever seu cartão. Quando offline ou não configurado, o BeatWeave executa diagnósticos estruturais locais determinísticos no dispositivo sem transmitir dados.

## 5. Google Play Billing
Assinaturas opcionais (`beatweave_pro_monthly`, `beatweave_pro_yearly`) e desbloqueios vitalícios (`beatweave_pro_lifetime`) são processados exclusivamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 6. Retenção e Exclusão de Dados
Os dados de histórias locais permanecem no seu dispositivo até que você exclua um projeto ou desinstale o aplicativo. Para solicitar a exclusão de registros opcionais sincronizados na nuvem do Firestore, entre em contato com `maanindersinghsidhu@gmail.com`.
