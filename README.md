# MGE Express
Aplicação Java 17 / Spring Boot 3 / Maven / PostgreSQL com frontend estático e PWA.
## Requisitos
JDK 17 ou superior, IntelliJ IDEA, Maven (ou Maven Wrapper) e PostgreSQL 14+.
## Banco
Opção Docker: `docker compose up -d` (banco mge_express, usuário postgres, senha postgres).
Opção pgAdmin: crie um database chamado `mge_express`. O usuário padrão é `postgres`; configure a senha em `src/main/resources/application.properties` ou na variável `DB_PASSWORD`.
Opção psql: `createdb -U postgres mge_express`.
## Executar no IntelliJ
Abra a pasta que contém `pom.xml` como projeto Maven. Configure Project SDK 17+. Aguarde baixar dependências e execute `MgeExpressApplication`.
Também é possível executar `mvn spring-boot:run` na raiz.
Acesse http://localhost:8080. Admin: http://localhost:8080/login.html.
## Administrador inicial
Usuário `admin`; senha inicial `mge2026` (ou variável de ambiente `MGE_ADMIN_PASSWORD` na primeira inicialização). A senha é gravada com BCrypt e carregada pelo UserDetailsService do banco. Troque imediatamente em Configurações.
## Uploads
Fotos permitidas: JPEG, PNG, WEBP, até 10 MB. Arquivos ficam em `./uploads`, servido em `/uploads/**`. Faça backup desta pasta junto com o PostgreSQL.
## Segurança e produção
Antes de publicar: defina `DB_PASSWORD`, `MGE_ADMIN_PASSWORD` (na criação inicial), configure HTTPS, restrinja CORS/rede, habilite CSRF com token para sessões, implemente rate limiting e autenticação individual de parceiros. O endpoint de cadastro de parceiros é público e os parceiros só devem ser aprovados pelo administrador. O MVP usa ID do parceiro no fluxo de aceitação; não trate isso como autenticação de produção. O preço de serviços sob orçamento fica zerado até orçamento/negociação; o repasse 20/80 é calculado sobre o valor cadastrado no pedido, portanto pedidos sob orçamento precisam ter valor atualizado antes da liquidação. O painel mostra o total de comissão estimada sobre faturamento não cancelado.
## Observação PWA
Service Worker e manifesto permitem instalação em HTTPS ou localhost. O cache é básico; operações e dados dinâmicos dependem de conexão.

## Correção do fluxo de pedidos (versão atualizada)
Ao enviar o formulário, o frontend faz POST multipart para `/api/pedidos`. O backend grava os dados do cliente e do serviço em `service_order` no PostgreSQL e devolve um resumo JSON com o número do pedido e os dados persistidos. Somente após receber essa confirmação o navegador abre o WhatsApp com a mensagem completa.

O JavaScript e as APIs não são mais servidos de cache antigo pelo Service Worker. Após atualizar o projeto, reinicie o Spring Boot e faça uma atualização forçada no navegador (Ctrl+F5). Se o PWA continuar mostrando a versão antiga, remova o aplicativo instalado e os dados do site nas configurações do navegador e abra novamente `http://localhost:8080`.

A foto é salva no servidor em `./uploads` e vinculada ao pedido. Por segurança e limitações do link wa.me, a imagem não é anexada automaticamente à conversa do WhatsApp; a mensagem informa que a foto está anexada ao pedido no sistema.
