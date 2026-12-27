# Política de Privacidade — CantorPitch

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, UK  
**Contato:** maanindersinghsidhu@gmail.com  

## 1. Processamento de Áudio Local-First
O CantorPitch utiliza a permissão `RECORD_AUDIO` do Android estritamente quando você ativa o modo **Microfone ao Vivo** no Laboratório. Os buffers de áudio são processados na memória volátil do dispositivo para cálculo de pitch YIN e vibrato. **O áudio cru do microfone nunca é gravado na nuvem, vendido ou transmitido a terceiros.**

## 2. Armazenamento de Dados Local
Gravações salvas, perfis de tessitura e preferências de afinação são armazenados localmente no seu dispositivo via Room e Jetpack DataStore. Você pode exportar ou excluir dados a qualquer momento.

## 3. Sincronização em Nuvem Opcional e Coach Vocal IA (Pro)
- **Google Sign-In & Cloud Firestore:** Estritamente opcional. Ao entrar com Google Credential Manager, seu perfil, gravações e preferências são sincronizados na sua conta dentro do nosso cofre multi-tenant no Firebase Authentication e Cloud Firestore (`cantor-pitch`).
- **Firebase AI Logic (`gemini-2.5-flash`):** Ao solicitar um diagnóstico de aquecimento com IA, apenas resumos numéricos estruturados (nomes de notas, estabilidade percentual, taxa/extensão de vibrato e Fach) são enviados para gerar o exercício de 5 minutos. Nenhum áudio bruto é transmitido.
- **Faturamento do Google Play:** Assinaturas e compras vitalícias são processadas diretamente pelo Google Play. A Northfield Software LTD não coleta nem armazena números de cartões de pagamento.

## 4. Exclusão de Dados e Contato
Você pode sair da conta, excluir gravações locais no aplicativo ou solicitar a exclusão de registros na nuvem entrando em contato com `maanindersinghsidhu@gmail.com`.
