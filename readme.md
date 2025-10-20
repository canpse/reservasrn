# Sistema de Gerenciamento de Reservas de Hotel com Árvore Rubro-Negra

![Java](https://img.shields.io/badge/Java-21-blue?logo=java)
![Maven](https://img.shields.io/badge/Maven-4.0.0-red?logo=apache-maven)
![JUnit 5](https://img.shields.io/badge/JUnit-5-green?logo=junit5)

Este projeto é uma implementação em Java de um sistema de gerenciamento de reservas de hotel, desenvolvido como parte da disciplina de Estruturas de Dados. O sistema permite o cadastro, cancelamento e consulta de reservas, além da geração de relatórios gerenciais.

O principal requisito técnico do projeto é a utilização de uma **Árvore Rubro-Negra (Red-Black Tree)** implementada do zero para garantir a performance das operações, mantendo a complexidade em tempo logarítmico (O(log n)).

---

## 🏛️ Arquitetura

O sistema foi projetado com base em princípios de engenharia de software para garantir manutenibilidade, testabilidade e clareza. As principais decisões arquiteturais foram:

-   **Model-View-Controller (MVC):** Para uma clara separação entre a lógica de negócio (`Model`), a interface com o usuário (`View`) e a orquestração do fluxo (`Controller`).
-   **Injeção de Dependência:** O `Controller` recebe suas dependências (`Service`, `View`) através do construtor, evitando o uso de Singletons e facilitando os testes.
-   **Camada de Serviço:** Toda a lógica de negócio está centralizada na classe `SistemaGerenciaHotel`, desacoplando o `Controller` das estruturas de dados.
-   **Objetos de Domínio Ricos e DTOs:** Classes como `Relatorio` e `OcupacaoDiaria` foram criadas para encapsular dados e lógica, tornando a comunicação entre as camadas mais segura e expressiva.

---

## ✨ Funcionalidades

-   **Gestão de Reservas:**
    -   Cadastro de novas reservas com verificação de conflitos de data em tempo real.
    -   Cancelamento de reservas com atualização consistente em todas as estruturas de dados.
    -   Consulta de reservas ativas por CPF do cliente.
-   **Consultas e Listagens:**
    -   Listagem de todos os quartos disponíveis para um determinado período e categoria.
    -   Listagem de todas as reservas ativas, ordenadas por data de check-in.
-   **Relatórios e Alertas:**
    -   Geração de relatórios gerenciais com taxa de ocupação, total de cancelamentos e quartos mais/menos reservados.
    -   Exibição de dados de ocupação diária após o cadastro de uma nova reserva, com alertas visuais para ocupação alta.

---

## 🛠️ Tecnologias Utilizadas

-   **Linguagem:** Java 21
-   **Build e Gerenciamento de Dependências:** Apache Maven
-   **Testes Unitários:** JUnit 5 (Jupiter)
-   **Mocking Framework:** Mockito

---

## 🚀 Como Executar o Projeto

### Pré-requisitos

-   Java Development Kit (JDK) 21 ou superior.
-   Apache Maven 3.6 ou superior.
-   Git.

### Passos para Execução

1.  **Clonar o repositório:**
    ```bash
    git clone https://github.com/canpse/reservasrn.git
    cd reservasrn
    ```

2.  **Compilar e testar o projeto com Maven:**
    Este comando irá baixar todas as dependências, compilar o código-fonte, executar a suíte de testes unitários e empacotar a aplicação em um arquivo `.jar`.
    ```bash
    mvn clean install
    ```
    Se todos os testes passarem, você verá uma mensagem de `BUILD SUCCESS`.

3.  **Executar a aplicação:**
    Após o build, um arquivo JAR executável será criado na pasta `target/`. Use o seguinte comando para iniciar o sistema:
    ```bash
    java -jar target/ReservasRN-1.0-SNAPSHOT.jar
    ```
    *(Nota: o nome do arquivo `.jar` pode variar ligeiramente. Verifique o nome exato na sua pasta `target/`)*

---

## 📜 Licença

Este projeto está licenciado sob a Licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.