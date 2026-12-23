[gentia]

A Gent é a inteligência artificial pessoal dos usuários patrocinadores do projeto. Treinada para interpretar as informações públicas disponíveis no aplicativo, ela auxilia na descoberta, compreensão e recomendação de notas, esclarece dúvidas gerais e apresenta rotas e funcionalidades disponíveis.

Sua janela de contexto comporta até 10 conversas, com um limite de 5 respostas e 5 perguntas. Esse contexto é temporário e reiniciado sempre que a página é atualizada. A IA foi instruída a não fornecer informações pessoais sobre usuários, com exceção das notas públicas do mesmo.

A Agente não possui acesso prévio a notas ocultas ou criptografadas. Quando uma nota recebe algum desses atributos, seu conteúdo é removido dos vetores de incorporação utilizados pela inteligência artificial, impedindo sua recuperação por meio da busca semântica. Ao anexar uma nota ao chat, porém, a Gent lê o conteúdo dela, inclusive o de notas ocultas que sejam suas, e o envia ao Google. No caso de notas criptografadas, ela recebe apenas o conteúdo cifrado, sem conseguir interpretá-lo.

A Corvinha também respeita a lei de mutualidade aplicada aos relacionamentos privados. O acesso a notas compartilhadas em perfis privados considera o identificador único do usuário que realiza a consulta, preservando a reciprocidade das relações e impedindo que usuários não mútuos acessem conteúdos que não lhes foram disponibilizados.

A Gent permite anexar notas de duas naturezas: notas públicas de outros usuários e notas pessoais. Em ambos os casos, a anexação depende de uma ação explícita, não ocorrendo automaticamente pela simples navegação no aplicativo.

Para notas públicas de outros usuários, é necessário estar na rota da respectiva nota para que a opção de anexação seja disponibilizada. Ainda assim, sua execução depende da seleção expressa dessa opção pelo usuário. Apenas visitar a nota não concede à Gent acesso ao seu conteúdo.

Para notas pessoais, existem duas possibilidades: a anexação pode ser solicitada a partir da própria rota da nota ou por meio do botão específico de anexação, disponível independentemente da navegação até ela.

Para gerar as respostas, suas mensagens e os trechos de notas usados como contexto são enviados ao Google (Gemini API). Atualmente utilizamos o plano gratuito, em que o Google pode usar esse conteúdo para melhorar seus produtos e revisores humanos podem lê-lo. Evite compartilhar dados sensíveis ou de terceiros.

Durante o processamento, a Gent tem acesso ao conteúdo da nota para realizar sua interpretação e indexação. Concluída a operação, esse acesso temporário é encerrado. Notas ocultas ou criptografadas não têm seu conteúdo incorporado aos vetores de busca, preservando sua restrição de acesso.

[shortcuts]

Os atalhos do teclado permitem navegar e interagir com a aplicação de forma mais eficiente. Diálogos para confirmação de ação não aparecem quando um atalho é utilizado, portanto, tenha cuidado ao utilizá-los.

Atalhos disponíveis: mod = Ctrl/Cmd

- (Global) (Patrocinador) Shift + G -> controlar chat
- (Global) Mod + B -> controlar barra lateral
- (Nota) Shift + C -> centralizar
- (Nota) Shift + F -> tela Cheia
- (Nota) Shift + X -> picture-in-Picture
- (Nota) Shift + X -> descriptografar
- (Nota) Mod + E -> editar
- (Nota) (Editando) Mod + Q -> cancelar edição
- (Nota) (Editando) Mod + S -> salvar edição
- (Nota) Mod + Shift + D -> deletar

[language]

Atualmente, a aplicação está disponível apenas em Português (PT-BR) e opera no fuso horário GMT-3.

[security]

Nós não temos acesso à sua senha, pois ela é armazenada de forma criptografada em nosso banco de dados. Nunca solicitaremos sua senha em nenhuma situação.

O seu e-mail é visível apenas para você dentro da aplicação e não é compartilhado com terceiros.

[sessions]

Sessões representam os dispositivos conectados à sua conta. Você pode visualizar todas as sessões ativas em Configurações → Seus dispositivos, onde é possível desconectar sessões individualmente.

Ao atualizar sua senha ou email, você pode escolher desconectar todos os dispositivos, incluindo o atual. Caso queira permanecer conectado no dispositivo atual, marque a opção "manter sessão atual" — ela só tem efeito quando "desconectar todas" estiver habilitada.

[delete]

A exclusão de conta é definitiva: seus dados pessoais serão removidos permanentemente, mas notas criadas (exceto ocultas; em perfis privados, todas são apagadas), comentários e respostas permanecerão visíveis.

Caso deseje apagar completamente seu histórico, recomendamos excluir manualmente suas publicações antes de encerrar a conta.

[history]

Registramos todas as alterações realizadas em sua conta. As senhas antigas também ficam criptografadas, garantindo total segurança.

Em caso de recuperação de conta, validaremos cuidadosamente todas as informações antes de conceder acesso.

[searches]

Todas as suas pesquisas são armazenadas localmente no seu navegador. Não armazenamos o histórico de pesquisa em nossos servidores.

[sponsors]

Usuários que colaborarem com o aplicativo ou doarem a partir de R$ 0,50 ao projeto se tornam patrocinadores vitalícios, com acesso a benefícios exclusivos.

Benefícios de patrocinador:

- Acesso à Gent IA
- Prioridade no atendimento de sugestões e novas funcionalidades
- Distintivo exclusivo ao lado do nome e no cartão de perfil
- Upload de imagens GIF até 12MB

Em breve:

- Sistema de presentes de patrocínio entre usuários
- Opção para ocultar o distintivo de patrocinador publicamente

[privacy]

Quando sua conta está pública, todos podem visualizar suas notas, suas chamas, seus seguidores e quem você segue — salvo notas ocultas — mesmo aqueles que não possuem uma conta.

Quando sua conta está privada, apenas mútuos podem visualizar suas notas, suas chamas, seus seguidores e quem você segue — salvo notas ocultas.

A Gent respeita essas configurações: só acessa notas públicas ou de perfis privados com os quais haja mutualidade. Notas ocultas só são acessadas se você mesmo as anexar a uma conversa.

[mutuals]

Um usuário é considerado mútuo quando existe uma relação bidirecional: ambos seguem-se mutuamente.

Valorizamos a reciprocidade como critério de igualdade. Por isso, a mutualidade é fundamental para que um perfil privado possa ser acessado.

[notes]

As notas oferecem suporte a formatação avançada, permitindo criar conteúdos mais organizados e fáceis de visualizar.

Para conhecer todas as opções de formatação disponíveis, visite: https://markdown-it.github.io/ (markdown-it).

[encryptedNotes]

Notas criptografadas são públicas por padrão. Quando também são ocultas, tornam-se notas fantasmas. Seu conteúdo é protegido por um segredo e só pode ser acessado por quem o possui. A criptografia é realizada localmente no navegador.

O segredo não é armazenado nem transmitido aos nossos servidores ou logs. Caso seja perdido, o conteúdo não poderá ser recuperado. Recomendamos armazená-lo em local seguro.

[hiddenNotes]

Notas ocultas são visíveis apenas para quem as criou e não são contabilizadas na contagem total de notas do perfil.

Nas listagens, o conteúdo de uma nota oculta aparece desfocado para evitar exposição acidental. Para revelá-lo, mantenha o clique (ou o toque) pressionado sobre a nota. Repetir este processo aplicará o desfoque outra vez. Ao soltar, a nota não é aberta.

Notas ocultas não são indexadas pela Gent. Porém, se você anexar uma nota oculta a uma conversa, o conteúdo dela será lido pela Gent e enviado ao Google para gerar a resposta.

[ghostNotes]

Notas fantasmas são notas que são, ao mesmo tempo, ocultas e criptografadas. Elas seguem as regras de ambos os tipos: consulte Notas ocultas e Notas criptografadas para mais detalhes.

No seu perfil, elas aparecem em um filtro próprio ("fantasmas") e não são listadas junto com as notas ocultas ou criptografadas.

[closedNotes]

Não é possível adicionar novos comentários ou respostas a notas fechadas. Comentários e respostas feitos enquanto a nota estava aberta permanecem mesmo após o fechamento.

Apenas o autor do comentário ou da resposta pode removê-los, independentemente do estado da nota.

[notifications]

Você recebe notificações quando alguém te segue, comenta ou inflama sua nota, ou responde a um comentário seu.

Atualmente, não é possível desativar notificações individualmente, mas estamos trabalhando para oferecer controles personalizados em breve.

[feed]

Seu feed reúne atualizações de usuários que você segue, incluindo novas notas criadas, notas curtidas, comentários realizados e novos seguidores.

Você também pode personalizar o conteúdo exibido ativando ou desativando cada tipo de evento nas opções de filtro do feed. Atualmente, é necessário manter ao menos um filtro ativado, portanto não é possível desabilitar completamente o feed.

[subscriptions]

Ao se inscrever em um tópico, você passará a receber atualizações por e-mail sobre o que for mais relevante para você.

Essas atualizações são importantes para que você acompanhe novidades e melhorias do serviço. Recomendamos que mantenha suas inscrições ativas, mas você pode cancelá-las a qualquer momento.

Não enviamos spam nem e-mails promocionais — apenas informações úteis e relacionadas aos tópicos escolhidos.

[report]

Em breve, disponibilizaremos uma ferramenta interna para denúncias de usuários.

Enquanto isso, envie seu relato pelo suporte ao usuário.

[blocked]

Um usuário bloqueado não pode atualizar fotos do perfil, o bloqueio é devido à conteúdo impróprio.

Caso discorde de um bloqueio, entre em contato com o suporte ao usuário para contestação.

[ban]

Caso discorde de um banimento, entre em contato com o suporte ao usuário para contestação.

[other]

Não encontrou o que procura? Fale conosco pelo suporte ao usuário.