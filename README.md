# TransCarga - Sistema de Gestão de Fretes

O **TransCarga** é um protótipo de sistema web focado no gerenciamento, solicitação e monitoramento logístico de fretes. Desenvolvido sob uma arquitetura em Java com persistência relacional, o sistema divide-se em níveis de acesso específicos para atender tanto aos clientes que demandam o serviço quanto às equipes operacionais e administrativas responsáveis pelo faturamento e transporte.

## 🚀 Funcionalidades Principais e Perfis de Usuário

### 👤 Perfil: Cliente (Público / Autocadastro)

* **Autocadastro Seguro:** Criação de contas de clientes diretamente pela interface web com criptografia de senha.
* **Solicitação de Fretes:** Formulário detalhado contendo Endereço de Origem, Destino, Peso Estimado (kg), Dimensões (LxAxP) e Descrição da Carga.
* **Painel de Acompanhamento:** Histórico completo de pedidos em tempo real.
* **Cancelamento Autônomo:** Permissão para cancelar fretes solicitados contanto que não tenham saído para entrega ou sido entregues.

### 👷 Perfil: Operador (Acesso Parcial)

* **Análise de Solicitações:** Tela integrada para aprovação ou recusa de novos fretes solicitados pelos clientes.
* **Precificação e Prazos:** Atribuição de valor monetário (R$) e data prevista de entrega no ato da aceitação do frete.
* **Gestão do Ciclo de Vida:** Controle e evolução do status da carga por meio dos estados lógicos: `PENDENTE`, `ACEITO`, `EM_TRANSITO`, `SAINDO_ENTREGA` e `ENTREGUE`.

### ⚡ Perfil: Administrador (Acesso Total)

* **Dashboard Operacional:** Visão analítica em tempo real contendo métricas essenciais do mês corrente (cargas pendentes, aceitas, entregues e faturamento previsto).
* **Gestão de Usuários:** Listagem de todas as contas integradas com identificadores visuais de nível de acesso.
* **Controle de Staff:** Cadastro exclusivo de novos colaboradores internos (`OPERADOR` ou `ADMIN`).

---

## 🛠️ Tecnologias Utilizadas

* **Linguagem Principal:** Java 21 (versões mais novas também servem)
* **Ambiente Web:** Jakarta EE 10 Web API (Servlets e Filtros de Segurança)
* **Mapeamento Objeto-Relacional (ORM):** JPA 3.0 / Hibernate Core 6.4.4.Final
* **Banco de Dados:** PostgreSQL (Driver Nativo 42.7.2)
* **Segurança:** BCrypt Hashing (`jbcrypt 0.4`) para criptografia de senhas
* **Interface Visual:** HTML5 renderizado via Servlets e estilizado com Tailwind CSS (via CDN)
* **Gerenciador de Dependências:** Maven (Empacotamento `.war`)

---

## 📂 Estrutura do Projeto

```text
transCargaHTMLJava/
├── sql_scripts/
│   └── create_users_table.sql      # Scripts de inicialização do banco
├── src/main/
│   ├── java/br/com/transcarga/
│   │   ├── negocios/               # Controladores, Servlets de visão e Filtros de Autenticação
│   │   └── persistencia/           # Entidades JPA (User, Frete), DAOs e configuração de conexão
│   ├── resources/META-INF/
│   │   └── persistence.xml         # Configuração da Unidade de Persistência (Hibernate)
│   └── webapp/
│       ├── solicitarFrete.html     # Front-end estático
│       └── WEB-INF/web.xml         # Descritor do app web
└── pom.xml                         # Dependências do Maven

```

---

## ⚙️ Como Executar a Aplicação Localmente

### 1. Pré-requisitos

* **Java JDK 21**
* **Apache Maven**
* **PostgreSQL** (Rodando localmente na porta `5432` com usuário `postgres`)
* Um servidor compatível com Jakarta EE 10 (ex: **Apache Tomcat 10.x**)

### 2. Configuração do Banco de Dados

Crie o banco de dados e a tabela primária:

```sql
CREATE DATABASE transcarga;

```

Execute o arquivo `create_users_table.sql` para criar a tabela `users` e injetar o usuário `admin` padrão.

### 3. Variáveis de Ambiente

O acesso ao banco depende de uma variável de ambiente contendo a sua senha do PostgreSQL. Defina a variável `DB_PASSWORD` antes de rodar a aplicação:

* **Linux/macOS:** `export DB_PASSWORD='sua_senha'`
* **Windows (cmd):** `set DB_PASSWORD=sua_senha`
* **Windows (PowerShell):** `$env:DB_PASSWORD="sua_senha"`

### 4. Compilação e Implantação (Deploy)

Na raiz do projeto (`pom.xml`), rode:

```bash
mvn clean package

```

Coloque o arquivo `transCargaHTMLJava.war` gerado na pasta `target/` dentro do diretório `webapps/` do seu Apache Tomcat.

### 5. Acesso

Abra o navegador no endereço: `http://localhost:8080/transCargaHTMLJava/login.html`

* **Credenciais do Admin:** Usuário: `admin` / Senha: `admin123`

---

## 📈 Possíveis Futuras Melhorias

* **Integração com API de Mapas (Geolocalização):** Integração com o Google Maps API para calcular distâncias entre Origem e Destino, permitindo a automação do cálculo do frete.
* **Separação Frontend/Backend:** Migração da renderização de Servlets para endpoints RESTful (JSON), utilizando um framework moderno (React, Vue ou Angular) no front-end.
* **Upload de Documentos:** Suporte para upload de arquivos XML/PDF de notas fiscais vinculadas aos fretes.
* **Notificações em Tempo Real:** Disparos de e-mail ou WebSockets para alertar o cliente quando o status de sua entrega for atualizado.
