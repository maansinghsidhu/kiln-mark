# Política de Privacidade — KilnMark (`com.northfield.kilnmark`)

**Data de Vigência:** 28 de dezembro de 2026  
**Editor:** Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)  
**Contato:** support@northfieldsoftware.co.uk  

## 1. Arquitetura Offline-First
O explorador de ensaios de prata, o decodificador de diamantes de registro britânico, o localizador de marcas de porcelana, o protetor EPNS, a calculadora de revenda e o banco de dados local Room do KilnMark funcionam 100% offline no seu dispositivo, sem exigir login ou conexão com a internet.

## 2. Acesso à Câmera e Fotos
- **Câmera (`android.permission.CAMERA`) e Seletor de Fotos:** Utilizados exclusivamente quando você captura ou seleciona explicitamente uma fotografia macro de uma marca ou contraste para anexá-la a um achado local ou executar uma análise opcional de IA Macro.
- As fotos salvas no seu registro local permanecem no seu dispositivo, a menos que você decida exportá-las ou compartilhá-las explicitamente.

## 3. Serviços Pro Opcionais (Firebase AI Logic e Cloud Sync)
- **Decodificação Macro Gemini 2.5 Flash (Pro):** Quando você inicia uma varredura macro online, apenas a imagem macro selecionada e a pista de texto opcional são enviadas via Firebase AI Logic para decodificar a marca. As imagens não são vendidas nem usadas para publicidade de terceiros.
- **Google Sign-In e Cloud Firestore Vault Opcionais:** O login na conta é estritamente opcional nas configurações. Se ativado, seus achados salvos, listas de observação e lotes de avaliação são sincronizados exclusivamente sob seu ID de usuário autenticado (`/users/{uid}/...`) em nosso banco de dados Cloud Firestore isolado por locatário (`kiln-mark`).
- **Google Play Billing:** Assinaturas e compras únicas são processadas diretamente pelo Google Play. O KilnMark não coleta nem armazena dados de cartão de pagamento.

## 4. Exclusão e Exportação de Dados
Você pode exportar todo o seu registro local a qualquer momento via CSV, texto plano, PDF (Pro) ou backup em JSON, excluir registros individuais no aplicativo ou entrar em contato com `support@northfieldsoftware.co.uk` para solicitar a exclusão de registros sincronizados na nuvem.
