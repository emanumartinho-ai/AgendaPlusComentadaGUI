// Estes imports trazem as classes do Swing, AWT e utilitarios que a interface grafica usa.
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

// A classe AgendaGUI representa a janela principal da versao grafica da agenda.
// Ela herda de JFrame, que e a classe Swing usada para criar janelas independentes.
public class AgendaGUI extends JFrame {
    // Esta constante guarda o nome do ficheiro onde os contactos sao lidos e guardados.
    private static final String FICHEIRO_CONTACTOS = "contactos.txt";

    // A interface grafica usa o mesmo objeto Agenda que o menu de consola usava.
    private Agenda agenda;

    // A tabela precisa de um modelo; o modelo e quem diz a tabela que linhas e colunas existem.
    private ContactosTableModel tableModel;

    // A JTable e o componente visual que mostra os contactos em formato de grelha.
    private JTable tabelaContactos;

    // Estes campos de texto recebem os dados escritos pelo utilizador no formulario.
    private JTextField campoNome;
    private JTextField campoTelefone;
    private JTextField campoEmail;

    // Este campo e usado para procurar contactos sem abrir uma janela extra.
    private JTextField campoPesquisa;

    // A combo box permite escolher um tipo fixo, evitando erros de escrita.
    private JComboBox<TipoContacto> comboTipo;

    // Esta combo box permite filtrar a lista por todos os contactos, favoritos ou tipo.
    private JComboBox<String> comboFiltro;

    // A check box representa um valor verdadeiro/falso: favorito ou nao favorito.
    private JCheckBox checkFavorito;

    // Estes botoes representam as acoes principais da agenda.
    private JButton botaoAdicionar;
    private JButton botaoGuardarEdicao;
    private JButton botaoLimpar;
    private JButton botaoRemover;
    private JButton botaoFavorito;

    // Este label mostra numeros uteis no rodape da janela.
    private JLabel labelEstatisticas;

    // Guarda o nome original do contacto selecionado, necessario para editar na classe Agenda.
    private String nomeSelecionadoParaEdicao;

    // O construtor prepara dados, componentes e comportamento da janela.
    public AgendaGUI() {
        // Chamamos o construtor de JFrame e definimos o texto da barra de titulo.
        super("Agenda de Contactos");

        // Criamos uma agenda vazia.
        agenda = new Agenda();

        // Carregamos os contactos guardados no ficheiro, caso ele exista.
        agenda.carregarDeFicheiro(FICHEIRO_CONTACTOS);

        // Criamos o modelo da tabela com os contactos atuais.
        tableModel = new ContactosTableModel();

        // Configuramos propriedades gerais da janela.
        configurarJanela();

        // Criamos e colocamos todos os componentes visuais dentro da janela.
        construirInterface();

        // Atualizamos a tabela e as estatisticas pela primeira vez.
        atualizarLista();
    }

    // Este metodo junta configuracoes globais da janela.
    private void configurarJanela() {
        // EXIT_ON_CLOSE termina o programa quando a janela e fechada.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // BorderLayout divide a janela em zonas: NORTH, CENTER, EAST, SOUTH e WEST.
        setLayout(new BorderLayout(12, 12));

        // O tamanho inicial e confortavel para ver tabela e formulario ao mesmo tempo.
        setSize(980, 620);

        // O tamanho minimo evita que os controlos fiquem demasiado apertados.
        setMinimumSize(new Dimension(820, 520));

        // setLocationRelativeTo(null) centra a janela no ecra.
        setLocationRelativeTo(null);

        // Este listener guarda os contactos quando o utilizador fecha a janela.
        addWindowListener(new WindowAdapter() {
            // windowClosing e chamado pelo Swing quando a janela esta a fechar.
            @Override
            public void windowClosing(WindowEvent e) {
                // Guardamos em ficheiro para nao perder alteracoes feitas na GUI.
                agenda.guardarEmFicheiro(FICHEIRO_CONTACTOS);
            }
        });
    }

    // Este metodo cria a estrutura visual completa da aplicacao.
    private void construirInterface() {
        // O painel superior contem titulo, pesquisa e filtros.
        add(criarPainelSuperior(), BorderLayout.NORTH);

        // O centro contem a tabela, que e a area mais importante da aplicacao.
        add(criarPainelTabela(), BorderLayout.CENTER);

        // O lado direito contem o formulario e os botoes de acao.
        add(criarPainelFormulario(), BorderLayout.EAST);

        // O rodape contem estatisticas simples da agenda.
        add(criarPainelRodape(), BorderLayout.SOUTH);
    }

    // Cria o painel superior com pesquisa e filtro.
    private JPanel criarPainelSuperior() {
        // Usamos BorderLayout para separar titulo a esquerda e controlos a direita.
        JPanel painel = new JPanel(new BorderLayout(12, 8));

        // A margem cria espaco visual sem recorrer a componentes invisiveis complicados.
        painel.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));

        // O titulo identifica rapidamente a janela.
        JLabel titulo = new JLabel("Agenda de Contactos");

        // Uma fonte maior cria hierarquia visual sem exagero.
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));

        // Este painel agrupa pesquisa e filtro na mesma linha.
        JPanel controlos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        // O campo de pesquisa filtra enquanto o utilizador escreve.
        campoPesquisa = new JTextField(18);

        // O tooltip aparece ao passar o rato e ajuda sem ocupar espaco no ecra.
        campoPesquisa.setToolTipText("Pesquisar por nome, telefone ou email");

        // O listener observa mudancas no texto da pesquisa.
        campoPesquisa.getDocument().addDocumentListener(new DocumentListener() {
            // insertUpdate acontece quando texto e acrescentado.
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarLista();
            }

            // removeUpdate acontece quando texto e apagado.
            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarLista();
            }

            // changedUpdate raramente e usado em JTextField, mas faz parte da interface.
            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarLista();
            }
        });

        // A combo de filtro oferece opcoes previsiveis e faceis de descobrir.
        comboFiltro = new JComboBox<>(new String[] {
            "Todos",
            "Favoritos",
            "Familia",
            "Amigo",
            "Trabalho",
            "Outro"
        });

        // Quando o filtro muda, a tabela deve ser recalculada.
        comboFiltro.addActionListener(e -> atualizarLista());

        // Adicionamos labels curtos para tornar os controlos claros.
        controlos.add(new JLabel("Pesquisar:"));
        controlos.add(campoPesquisa);
        controlos.add(new JLabel("Filtro:"));
        controlos.add(comboFiltro);

        // Colocamos titulo e controlos nas zonas do BorderLayout.
        painel.add(titulo, BorderLayout.WEST);
        painel.add(controlos, BorderLayout.EAST);

        // Devolvemos o painel pronto a ser colocado na janela.
        return painel;
    }

    // Cria o painel central que contem a tabela de contactos.
    private JPanel criarPainelTabela() {
        // BorderLayout deixa a tabela ocupar todo o espaco disponivel.
        JPanel painel = new JPanel(new BorderLayout());

        // Esta margem separa a tabela das extremidades da janela.
        painel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 8));

        // Criamos a tabela usando o modelo definido mais abaixo.
        tabelaContactos = new JTable(tableModel);

        // A tabela fica limitada a uma linha selecionada de cada vez.
        tabelaContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Esta opcao impede que as colunas sejam reordenadas por acidente.
        tabelaContactos.getTableHeader().setReorderingAllowed(false);

        // Uma altura um pouco maior torna a tabela mais facil de ler.
        tabelaContactos.setRowHeight(28);

        // A tabela preenche a largura do scroll pane.
        tabelaContactos.setFillsViewportHeight(true);

        // Selecionar uma linha preenche o formulario para editar ou remover.
        tabelaContactos.getSelectionModel().addListSelectionListener(e -> {
            // O evento pode disparar duas vezes; valueIsAdjusting evita trabalho repetido.
            if (!e.getValueIsAdjusting()) {
                preencherFormularioComSelecao();
            }
        });

        // JScrollPane adiciona barras de scroll quando existem muitos contactos.
        JScrollPane scrollPane = new JScrollPane(tabelaContactos);

        // Adicionamos uma borda simples com titulo para dar contexto a tabela.
        scrollPane.setBorder(BorderFactory.createTitledBorder("Contactos"));

        // Colocamos a tabela com scroll no painel central.
        painel.add(scrollPane, BorderLayout.CENTER);

        // Devolvemos o painel pronto.
        return painel;
    }

    // Cria o painel lateral com formulario e acoes.
    private JPanel criarPainelFormulario() {
        // JPanel e um contentor: guarda outros componentes.
        JPanel painel = new JPanel();

        // BoxLayout em Y_AXIS empilha os componentes de cima para baixo.
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        // O tamanho preferido reserva uma largura consistente para o formulario.
        painel.setPreferredSize(new Dimension(300, 0));

        // A margem interna deixa o formulario respirar.
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 16));

        // O subpainel de campos usa GridBagLayout porque alinha labels e inputs com flexibilidade.
        JPanel campos = new JPanel(new GridBagLayout());

        // A borda com titulo separa visualmente a area de edicao.
        campos.setBorder(BorderFactory.createTitledBorder("Dados do contacto"));

        // Criamos os componentes de entrada.
        campoNome = new JTextField();
        campoTelefone = new JTextField();
        campoEmail = new JTextField();
        comboTipo = new JComboBox<>(TipoContacto.values());
        checkFavorito = new JCheckBox("Favorito");

        // Este renderer muda a forma como o enum aparece na combo box.
        // Sem isto, o Java mostraria FAMILIA, AMIGO, etc.; com isto, mostra Familia, Amigo...
        comboTipo.setRenderer((lista, valor, indice, selecionado, foco) -> {
            // Criamos um label simples para representar cada opcao da lista.
            JLabel label = new JLabel();

            // Uma pequena margem evita que o texto fique colado a extremidade.
            label.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

            // Se existe um tipo, mostramos a descricao amigavel.
            if (valor != null) {
                label.setText(valor.getDescricao());
            }

            // Quando a opcao esta selecionada, usamos as cores padrao de selecao do Swing.
            if (selecionado) {
                label.setOpaque(true);
                label.setBackground(lista.getSelectionBackground());
                label.setForeground(lista.getSelectionForeground());
            }

            // Devolvemos o componente que a combo box deve desenhar.
            return label;
        });

        // Tooltips explicam pequenas regras sem poluir a interface.
        campoTelefone.setToolTipText("O telefone deve ter exatamente 9 digitos");
        campoEmail.setToolTipText("O email deve conter @ e ponto");

        // Adicionamos cada campo com uma funcao auxiliar para manter o layout consistente.
        adicionarLinhaFormulario(campos, 0, "Nome:", campoNome);
        adicionarLinhaFormulario(campos, 1, "Telefone:", campoTelefone);
        adicionarLinhaFormulario(campos, 2, "Email:", campoEmail);
        adicionarLinhaFormulario(campos, 3, "Tipo:", comboTipo);
        adicionarLinhaFormulario(campos, 4, "", checkFavorito);

        // Criamos botoes com verbos claros e curtos.
        botaoAdicionar = new JButton("Adicionar");
        botaoGuardarEdicao = new JButton("Guardar edicao");
        botaoLimpar = new JButton("Limpar");
        botaoRemover = new JButton("Remover");
        botaoFavorito = new JButton("Alternar favorito");

        // O botao de guardar edicao so faz sentido quando ha uma linha selecionada.
        botaoGuardarEdicao.setEnabled(false);

        // O botao de remover tambem depende de uma selecao.
        botaoRemover.setEnabled(false);

        // O botao de favorito tambem precisa de um contacto selecionado.
        botaoFavorito.setEnabled(false);

        // Ligamos cada botao ao metodo que realiza a sua acao.
        botaoAdicionar.addActionListener(e -> adicionarContacto());
        botaoGuardarEdicao.addActionListener(e -> guardarEdicao());
        botaoLimpar.addActionListener(e -> limparFormulario());
        botaoRemover.addActionListener(e -> removerContactoSelecionado());
        botaoFavorito.addActionListener(e -> alternarFavoritoSelecionado());

        // Este painel empilha os botoes com espacamento simples.
        JPanel acoes = new JPanel();
        acoes.setLayout(new BoxLayout(acoes, BoxLayout.Y_AXIS));
        acoes.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        // A funcao auxiliar faz os botoes terem a mesma largura visual.
        adicionarBotaoLargo(acoes, botaoAdicionar);
        adicionarBotaoLargo(acoes, botaoGuardarEdicao);
        adicionarBotaoLargo(acoes, botaoLimpar);
        adicionarBotaoLargo(acoes, botaoFavorito);
        adicionarBotaoLargo(acoes, botaoRemover);

        // Adicionamos campos e acoes ao painel lateral.
        painel.add(campos);
        painel.add(acoes);

        // A cola vertical empurra tudo para cima, deixando espaco vazio no fundo.
        painel.add(Box.createVerticalGlue());

        // Devolvemos o painel lateral.
        return painel;
    }

    // Adiciona uma linha ao formulario com label a esquerda e componente a direita.
    private void adicionarLinhaFormulario(JPanel painel, int linha, String textoLabel, java.awt.Component componente) {
        // GridBagConstraints controla a posicao e o comportamento de cada componente no GridBagLayout.
        GridBagConstraints gbc = new GridBagConstraints();

        // Insets cria espacamento entre linhas e colunas.
        gbc.insets = new Insets(6, 6, 6, 6);

        // WEST alinha o conteudo a esquerda dentro da celula.
        gbc.anchor = GridBagConstraints.WEST;

        // A primeira coluna guarda a label.
        gbc.gridx = 0;

        // A linha e recebida por parametro.
        gbc.gridy = linha;

        // A label fica alinhada a direita para aproximar o texto do campo.
        JLabel label = new JLabel(textoLabel, SwingConstants.RIGHT);

        // Definimos uma largura preferida para manter as labels alinhadas.
        label.setPreferredSize(new Dimension(70, 24));

        // Adicionamos a label ao painel.
        painel.add(label, gbc);

        // A segunda coluna guarda o campo ou controlo.
        gbc.gridx = 1;

        // HORIZONTAL permite que campos de texto crescam na largura.
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // weightx diz ao layout para dar espaco extra a esta coluna.
        gbc.weightx = 1.0;

        // Os campos ficam com uma largura inicial previsivel.
        componente.setPreferredSize(new Dimension(170, 28));

        // Adicionamos o componente ao painel.
        painel.add(componente, gbc);
    }

    // Adiciona um botao com largura maxima ao painel de acoes.
    private void adicionarBotaoLargo(JPanel painel, JButton botao) {
        // O alinhamento a esquerda evita que os botoes fiquem centrados de forma irregular.
        botao.setAlignmentX(JButton.LEFT_ALIGNMENT);

        // O tamanho maximo faz os botoes ocuparem a largura disponivel do painel.
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        // Adicionamos o botao.
        painel.add(botao);

        // Adicionamos pequeno espaco depois de cada botao.
        painel.add(Box.createVerticalStrut(8));
    }

    // Cria o rodape com estatisticas.
    private JPanel criarPainelRodape() {
        // FlowLayout a esquerda e simples para uma linha de estado.
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Margem horizontal para alinhar com o resto da interface.
        painel.setBorder(BorderFactory.createEmptyBorder(0, 16, 10, 16));

        // O label sera atualizado sempre que a agenda mudar.
        labelEstatisticas = new JLabel();

        // Uma cor discreta mostra que e informacao secundaria.
        labelEstatisticas.setForeground(new Color(80, 80, 80));

        // Adicionamos o label ao rodape.
        painel.add(labelEstatisticas);

        // Devolvemos o rodape.
        return painel;
    }

    // Adiciona um novo contacto com os dados do formulario.
    private void adicionarContacto() {
        // Validamos e criamos o contacto; se houver erro, o metodo devolve null.
        Contacto contacto = criarContactoDoFormulario();

        // Se contacto for null, ja mostramos a mensagem de erro e paramos aqui.
        if (contacto == null) {
            return;
        }

        // Pedimos a Agenda para adicionar, mantendo a regra de nao duplicar telefone/email.
        boolean adicionado = agenda.adicionarContacto(contacto);

        // Se nao adicionou, avisamos o utilizador.
        if (!adicionado) {
            mostrarErro("Ja existe um contacto com esse telefone ou email.");
            return;
        }

        // Guardamos logo para a experiencia ser segura.
        agenda.guardarEmFicheiro(FICHEIRO_CONTACTOS);

        // Limpamos o formulario para preparar a proxima entrada.
        limparFormulario();

        // Atualizamos a tabela e as estatisticas.
        atualizarLista();

        // Feedback curto confirma que a acao aconteceu.
        mostrarInformacao("Contacto adicionado com sucesso.");
    }

    // Guarda alteracoes feitas ao contacto selecionado.
    private void guardarEdicao() {
        // Sem contacto selecionado nao existe edicao a guardar.
        if (nomeSelecionadoParaEdicao == null) {
            mostrarErro("Selecione um contacto para editar.");
            return;
        }

        // Validamos e criamos um contacto temporario com os novos dados.
        Contacto contacto = criarContactoDoFormulario();

        // Se os dados forem invalidos, paramos.
        if (contacto == null) {
            return;
        }

        // Chamamos a Agenda para editar usando o nome antigo guardado.
        boolean editado = agenda.editarContacto(
            nomeSelecionadoParaEdicao,
            contacto.getNome(),
            contacto.getTelefone(),
            contacto.getEmail(),
            contacto.getTipo()
        );

        // Se a Agenda recusou, pode ser por duplicado ou contacto nao encontrado.
        if (!editado) {
            mostrarErro("Contacto nao encontrado ou dados duplicados.");
            return;
        }

        // Se a checkbox estava marcada mas o metodo editar nao altera favorito, ajustamos a seguir.
        ajustarFavoritoDepoisDeEditar(contacto.getNome(), contacto.isFavorito());

        // Guardamos as alteracoes no ficheiro.
        agenda.guardarEmFicheiro(FICHEIRO_CONTACTOS);

        // Limpamos a selecao e o formulario.
        limparFormulario();

        // Atualizamos a tabela e estatisticas.
        atualizarLista();

        // Confirmamos a acao ao utilizador.
        mostrarInformacao("Contacto editado com sucesso.");
    }

    // Ajusta o estado de favorito depois de uma edicao.
    private void ajustarFavoritoDepoisDeEditar(String nome, boolean favoritoPretendido) {
        // Procuramos o contacto pelo nome novo para confirmar o valor atual.
        for (Contacto contacto : agenda.getContactos()) {
            // equalsIgnoreCase permite encontrar mesmo que o utilizador tenha mudado maiusculas/minusculas.
            if (contacto.getNome().equalsIgnoreCase(nome)) {
                // Se o valor atual for diferente do pretendido, alternamos uma vez.
                if (contacto.isFavorito() != favoritoPretendido) {
                    agenda.alternarFavorito(nome);
                }

                // Depois de encontrar o contacto certo, nao precisamos continuar.
                return;
            }
        }
    }

    // Remove o contacto selecionado na tabela.
    private void removerContactoSelecionado() {
        // Obtemos o contacto associado a linha selecionada.
        Contacto contacto = obterContactoSelecionado();

        // Sem selecao nao ha nada para remover.
        if (contacto == null) {
            mostrarErro("Selecione um contacto para remover.");
            return;
        }

        // Pedimos confirmacao antes de apagar dados.
        int resposta = JOptionPane.showConfirmDialog(
            this,
            "Remover " + contacto.getNome() + "?",
            "Confirmar remocao",
            JOptionPane.YES_NO_OPTION
        );

        // Se a resposta nao for SIM, cancelamos a operacao.
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        // A Agenda remove pelo nome, seguindo a regra ja existente no projeto.
        boolean removido = agenda.removerPorNome(contacto.getNome());

        // Se removeu, guardamos e atualizamos a interface.
        if (removido) {
            agenda.guardarEmFicheiro(FICHEIRO_CONTACTOS);
            limparFormulario();
            atualizarLista();
            mostrarInformacao("Contacto removido.");
        } else {
            mostrarErro("Contacto nao encontrado.");
        }
    }

    // Alterna favorito para o contacto selecionado.
    private void alternarFavoritoSelecionado() {
        // Obtemos o contacto selecionado.
        Contacto contacto = obterContactoSelecionado();

        // Sem selecao, mostramos uma mensagem clara.
        if (contacto == null) {
            mostrarErro("Selecione um contacto.");
            return;
        }

        // Chamamos a regra da Agenda para alternar favorito.
        boolean alterado = agenda.alternarFavorito(contacto.getNome());

        // Se alterou, guardamos e atualizamos.
        if (alterado) {
            agenda.guardarEmFicheiro(FICHEIRO_CONTACTOS);
            atualizarLista();
        } else {
            mostrarErro("Contacto nao encontrado.");
        }
    }

    // Cria um Contacto a partir dos valores do formulario, validando antes.
    private Contacto criarContactoDoFormulario() {
        // trim remove espacos antes e depois do texto.
        String nome = campoNome.getText().trim();
        String telefone = campoTelefone.getText().trim();
        String email = campoEmail.getText().trim();

        // Validamos nome obrigatorio.
        if (nome.isEmpty()) {
            mostrarErro("O nome nao pode ficar vazio.");
            campoNome.requestFocus();
            return null;
        }

        // Validamos telefone com a mesma regra usada no menu de consola.
        if (!telefone.matches("\\d{9}")) {
            mostrarErro("O telefone deve ter exatamente 9 digitos.");
            campoTelefone.requestFocus();
            return null;
        }

        // Validamos email de forma simples, tal como no menu.
        if (!email.contains("@") || !email.contains(".")) {
            mostrarErro("Email invalido.");
            campoEmail.requestFocus();
            return null;
        }

        // Obtemos o tipo escolhido na combo box.
        TipoContacto tipo = (TipoContacto) comboTipo.getSelectedItem();

        // Obtemos o estado da checkbox.
        boolean favorito = checkFavorito.isSelected();

        // Criamos o objeto Contacto com dados validados.
        return new Contacto(nome, telefone, email, tipo, favorito);
    }

    // Preenche o formulario com os dados da linha selecionada na tabela.
    private void preencherFormularioComSelecao() {
        // Obtemos o contacto associado a linha selecionada.
        Contacto contacto = obterContactoSelecionado();

        // Se nao houver contacto selecionado, limpamos estado de edicao.
        if (contacto == null) {
            nomeSelecionadoParaEdicao = null;
            botaoGuardarEdicao.setEnabled(false);
            botaoRemover.setEnabled(false);
            botaoFavorito.setEnabled(false);
            return;
        }

        // Guardamos o nome atual para a Agenda saber que contacto editar.
        nomeSelecionadoParaEdicao = contacto.getNome();

        // Copiamos os dados do contacto para os campos.
        campoNome.setText(contacto.getNome());
        campoTelefone.setText(contacto.getTelefone());
        campoEmail.setText(contacto.getEmail());
        comboTipo.setSelectedItem(contacto.getTipo());
        checkFavorito.setSelected(contacto.isFavorito());

        // Agora que ha selecao, as acoes de edicao ficam disponiveis.
        botaoGuardarEdicao.setEnabled(true);
        botaoRemover.setEnabled(true);
        botaoFavorito.setEnabled(true);
    }

    // Limpa formulario, selecao e estado de edicao.
    private void limparFormulario() {
        // Limpamos os campos de texto.
        campoNome.setText("");
        campoTelefone.setText("");
        campoEmail.setText("");

        // Voltamos ao primeiro tipo da lista.
        comboTipo.setSelectedIndex(0);

        // Desmarcamos favorito.
        checkFavorito.setSelected(false);

        // Removemos selecao da tabela.
        tabelaContactos.clearSelection();

        // Apagamos o nome antigo usado em edicao.
        nomeSelecionadoParaEdicao = null;

        // Desativamos botoes que dependem de selecao.
        botaoGuardarEdicao.setEnabled(false);
        botaoRemover.setEnabled(false);
        botaoFavorito.setEnabled(false);

        // Devolvemos o foco ao primeiro campo para acelerar nova insercao.
        campoNome.requestFocus();
    }

    // Atualiza a lista mostrada de acordo com pesquisa e filtro.
    private void atualizarLista() {
        // Comecamos com todos os contactos.
        ArrayList<Contacto> contactos = agenda.getContactos();

        // Aplicamos o filtro escolhido.
        contactos = aplicarFiltro(contactos);

        // Aplicamos a pesquisa escrita no campo superior.
        contactos = aplicarPesquisa(contactos);

        // Entregamos a lista final ao modelo da tabela.
        tableModel.setContactos(contactos);

        // Atualizamos os numeros do rodape.
        atualizarEstatisticas();
    }

    // Aplica o filtro selecionado na combo box.
    private ArrayList<Contacto> aplicarFiltro(ArrayList<Contacto> origem) {
        // Criamos uma nova lista para nao alterar a lista original.
        ArrayList<Contacto> resultado = new ArrayList<>();

        // Obtemos o texto do filtro atual.
        String filtro = (String) comboFiltro.getSelectedItem();

        // Se for Todos, devolvemos a lista como copia.
        if ("Todos".equals(filtro)) {
            return new ArrayList<>(origem);
        }

        // Percorremos os contactos e adicionamos apenas os que combinam.
        for (Contacto contacto : origem) {
            // Favoritos e um filtro especial baseado em boolean.
            if ("Favoritos".equals(filtro) && contacto.isFavorito()) {
                resultado.add(contacto);
            }

            // Os outros filtros correspondem a descricoes de TipoContacto.
            if (contacto.getTipo().getDescricao().equals(filtro)) {
                resultado.add(contacto);
            }
        }

        // Devolvemos os contactos filtrados.
        return resultado;
    }

    // Aplica a pesquisa por nome, telefone ou email.
    private ArrayList<Contacto> aplicarPesquisa(ArrayList<Contacto> origem) {
        // Guardamos a pesquisa em minusculas para comparar sem diferenciar maiusculas.
        String pesquisa = campoPesquisa.getText().trim().toLowerCase();

        // Se a pesquisa estiver vazia, nao filtramos nada.
        if (pesquisa.isEmpty()) {
            return origem;
        }

        // Criamos a lista dos resultados.
        ArrayList<Contacto> resultado = new ArrayList<>();

        // Percorremos todos os contactos recebidos.
        for (Contacto contacto : origem) {
            // Verificamos nome, telefone e email na mesma pesquisa.
            boolean combinaNome = contacto.getNome().toLowerCase().contains(pesquisa);
            boolean combinaTelefone = contacto.getTelefone().contains(pesquisa);
            boolean combinaEmail = contacto.getEmail().toLowerCase().contains(pesquisa);

            // Se qualquer campo combinar, o contacto entra na lista.
            if (combinaNome || combinaTelefone || combinaEmail) {
                resultado.add(contacto);
            }
        }

        // Devolvemos a lista pesquisada.
        return resultado;
    }

    // Atualiza o texto de estatisticas no rodape.
    private void atualizarEstatisticas() {
        // Criamos uma string curta com totais uteis.
        String texto = "Total: " + agenda.contarContactos()
            + "   Favoritos: " + agenda.contarFavoritos()
            + "   Familia: " + agenda.contarPorTipo(TipoContacto.FAMILIA)
            + "   Amigos: " + agenda.contarPorTipo(TipoContacto.AMIGO)
            + "   Trabalho: " + agenda.contarPorTipo(TipoContacto.TRABALHO)
            + "   Outros: " + agenda.contarPorTipo(TipoContacto.OUTRO);

        // Colocamos o texto no label.
        labelEstatisticas.setText(texto);
    }

    // Devolve o contacto atualmente selecionado na tabela.
    private Contacto obterContactoSelecionado() {
        // getSelectedRow devolve -1 se nenhuma linha estiver selecionada.
        int linha = tabelaContactos.getSelectedRow();

        // Se nao ha linha selecionada, devolvemos null.
        if (linha < 0) {
            return null;
        }

        // Como a tabela nao usa ordenacao propria, a linha visual e a linha do modelo coincidem.
        return tableModel.getContactoAt(linha);
    }

    // Mostra uma mensagem de erro em janela modal.
    private void mostrarErro(String mensagem) {
        // JOptionPane e uma forma simples de mostrar dialogs prontos do Swing.
        JOptionPane.showMessageDialog(this, mensagem, "Atencao", JOptionPane.WARNING_MESSAGE);
    }

    // Mostra uma mensagem informativa em janela modal.
    private void mostrarInformacao(String mensagem) {
        // INFORMATION_MESSAGE mostra um icone adequado para sucesso/informacao.
        JOptionPane.showMessageDialog(this, mensagem, "Informacao", JOptionPane.INFORMATION_MESSAGE);
    }

    // Este metodo static abre a GUI de forma correta para Swing.
    public static void iniciar() {
        // invokeLater garante que a interface e criada na Event Dispatch Thread do Swing.
        SwingUtilities.invokeLater(() -> {
            // Tentamos usar o aspeto visual nativo do sistema operativo.
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Se falhar, o Swing usa o aspeto padrao sem impedir o programa de abrir.
            }

            // Criamos a janela.
            AgendaGUI janela = new AgendaGUI();

            // Tornamos a janela visivel.
            janela.setVisible(true);
        });
    }

    // Esta classe interna adapta ArrayList<Contacto> para o formato esperado por JTable.
    private static class ContactosTableModel extends AbstractTableModel {
        // Os nomes das colunas aparecem no cabecalho da tabela.
        private final String[] colunas = {"Nome", "Telefone", "Email", "Tipo", "Favorito"};

        // Esta lista guarda apenas os contactos atualmente visiveis na tabela.
        private ArrayList<Contacto> contactos = new ArrayList<>();

        // Substitui a lista mostrada e avisa a tabela que os dados mudaram.
        public void setContactos(ArrayList<Contacto> contactos) {
            // Guardamos a nova lista.
            this.contactos = contactos;

            // Este metodo faz a JTable redesenhar todas as linhas.
            fireTableDataChanged();
        }

        // Devolve o contacto numa certa linha.
        public Contacto getContactoAt(int linha) {
            // get(linha) acede ao elemento da lista nessa posicao.
            return contactos.get(linha);
        }

        // Diz a JTable quantas linhas existem.
        @Override
        public int getRowCount() {
            // Cada contacto corresponde a uma linha.
            return contactos.size();
        }

        // Diz a JTable quantas colunas existem.
        @Override
        public int getColumnCount() {
            // O tamanho do array de colunas define o numero de colunas.
            return colunas.length;
        }

        // Devolve o nome visivel de cada coluna.
        @Override
        public String getColumnName(int coluna) {
            // A JTable chama este metodo para desenhar o cabecalho.
            return colunas[coluna];
        }

        // Devolve o valor que aparece numa celula concreta.
        @Override
        public Object getValueAt(int linha, int coluna) {
            // Primeiro obtemos o contacto da linha pedida.
            Contacto contacto = contactos.get(linha);

            // switch escolhe que propriedade mostrar conforme a coluna.
            switch (coluna) {
                case 0:
                    // Coluna 0 mostra o nome.
                    return contacto.getNome();
                case 1:
                    // Coluna 1 mostra o telefone.
                    return contacto.getTelefone();
                case 2:
                    // Coluna 2 mostra o email.
                    return contacto.getEmail();
                case 3:
                    // Coluna 3 mostra a descricao amigavel do tipo.
                    return contacto.getTipo().getDescricao();
                case 4:
                    // Coluna 4 mostra Sim ou Nao em vez de true/false.
                    return contacto.isFavorito() ? "Sim" : "Nao";
                default:
                    // Este retorno so existe para satisfazer o compilador.
                    return "";
            }
        }
    }
}
