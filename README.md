# Agenda de Contactos em Java

Projeto pedagogico simples para praticar Programacao Orientada a Objetos em Java
e introduzir interfaces graficas com Swing.

A aplicacao abre uma janela grafica feita com Swing e permite gerir contactos
guardados num ficheiro `contactos.txt`.

## Objetivo do projeto

Este projeto foi pensado para aprender POO com exemplos pequenos e diretos.
O codigo esta comentado para ajudar a perceber conceitos como:

- classes e objetos;
- atributos privados;
- encapsulamento;
- construtores;
- getters;
- metodos de instancia;
- metodos `static`;
- composicao entre objetos;
- `enum`;
- listas com `ArrayList`;
- leitura e escrita em ficheiros;
- criacao de interfaces com Swing;
- tabelas com `JTable`;
- formularios com `JTextField`, `JComboBox` e `JCheckBox`;
- eventos com `ActionListener` e `DocumentListener`.

## Classes principais

- `Main`: ponto de entrada do programa. Inicia a interface grafica.
- `AgendaGUI`: cria a janela Swing, mostra a tabela, gere o formulario e liga botoes as regras da agenda.
- `Menu`: versao de consola mantida no projeto como referencia de aprendizagem.
- `Agenda`: gere a colecao de contactos e contem regras como adicionar, remover, editar, procurar e evitar duplicados.
- `Contacto`: representa um contacto individual, com nome, telefone, email, tipo e favorito.
- `TipoContacto`: `enum` com os tipos permitidos: `FAMILIA`, `AMIGO`, `TRABALHO` e `OUTRO`.

## Funcionalidades

- Adicionar contactos atraves de formulario.
- Listar contactos numa tabela.
- Pesquisar por nome, telefone ou email.
- Filtrar por todos, favoritos ou tipo de contacto.
- Editar o contacto selecionado.
- Remover o contacto selecionado com confirmacao.
- Alternar favorito.
- Ver estatisticas no rodape da janela.
- Guardar os contactos em `contactos.txt`.

## Regras implementadas

- O nome, telefone e email nao podem ficar vazios.
- O telefone deve ter 9 digitos.
- O email deve conter `@` e `.`.
- Nao e permitido adicionar ou editar um contacto com telefone ou email ja usado por outro contacto.
- Os contactos sao ordenados alfabeticamente.
- Os contactos sao guardados automaticamente em `contactos.txt` depois de alteracoes importantes e ao fechar a janela.

## Como compilar e executar

No terminal, dentro da pasta do projeto:

```bash
javac *.java
java Main
```

O comando `java Main` abre a janela grafica. A classe `Menu` continua disponivel
no codigo, mas ja nao e usada pelo `Main`.

## Exemplo de organizacao POO

O projeto separa responsabilidades:

- `Contacto` sabe representar os dados de uma pessoa.
- `Agenda` sabe gerir muitos contactos.
- `AgendaGUI` sabe falar com o utilizador atraves de uma janela grafica.
- `Menu` mostra uma alternativa de consola para comparar abordagens.
- `Main` apenas inicia o programa.

Esta separacao e importante porque torna o codigo mais facil de ler, testar,
alterar e expandir.

## Sugestao de estudo

Uma boa ordem para estudar o codigo e:

1. Comecar por `Main.java`, porque e o inicio do programa.
2. Ler `Contacto.java`, para perceber como um objeto guarda dados.
3. Ler `TipoContacto.java`, para perceber o uso de `enum`.
4. Ler `Agenda.java`, para perceber como uma classe gere uma lista de objetos.
5. Ler `AgendaGUI.java`, para perceber como a aplicacao conversa com o utilizador usando Swing.
6. Ler `Menu.java`, se quiseres comparar a versao grafica com a versao de consola.
