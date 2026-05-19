// "public" significa que esta classe pode ser usada a partir de outros ficheiros.
// "class" e a palavra-chave usada para declarar uma classe em Java.
// "Main" e o nome da classe. Por convencao, nomes de classes comecam por letra maiuscula.
public class Main {
    // "public" permite que o Java encontre este metodo quando o programa arranca.
    // "static" significa que este metodo pertence a classe Main, nao a um objeto Main.
    // "void" significa que o metodo nao devolve nenhum valor.
    // "main" e o nome especial que o Java procura para iniciar o programa.
    // "String[] args" e uma lista de textos recebidos pelo programa pela linha de comandos.
    public static void main(String[] args) {
        // A versao grafica da agenda e iniciada por este metodo static.
        // Ele cria a janela Swing no sitio correto para interfaces graficas.
        AgendaGUI.iniciar();
    }
}
