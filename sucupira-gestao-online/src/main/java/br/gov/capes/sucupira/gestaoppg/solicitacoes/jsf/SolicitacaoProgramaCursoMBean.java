package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCadastroAlteracao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoProgramaCurso;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a solicitação de alteração de curso/programa
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class SolicitacaoProgramaCursoMBean extends ProgramaIesMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{

    /**
     * Construtor padrão
     */
    public SolicitacaoProgramaCursoMBean(){
        reset();
    }

    private final static String SOLICITACAO = "/portais/coord_programa/solicitacoes/nome/formSolicitacao";
    
    private final static String VISUALIZACAO = "/portais/coord_programa/solicitacoes/nome/formVisualizacao";

    private final static String COMPROVANTE = "/portais/coord_programa/solicitacoes/nome/comprovanteSolicitacao";

    private final static int MAX_FILE_SIZE = 10485760; //10MB

    /** Responsável pelas consultas de solicitações feita pelo coordenador */
    @Inject
    private SolicitacaoCoordenadorDao dao;

    @Inject
    private CursoDao cursoDao;

    @Inject
    private HistoricoSolicitacaoDao historicoSolicitacaoDao;

    /** Responsável pelas validações de regra de negócio referentes a solicitação de alteração
     * de progrmam de Curso */
    @EJB
    private ProcessadorSolicitacaoProgramaCurso processador;

    /** Representa a validação de CPF/Senha */
    @Inject
    private ConfirmacaoCpfSenha confirm;

    /** Responsável pelas ações de arquivo */
    @Inject
    private ArquivoMBean arquivoMBean;

    /** Indica o consulta geral de solicitações feita pelo coordenador */
    @Inject
    private ConsultaSolicitacoesMBean consultador;

    /** Indica o arquivo anexado no momento da Solicitação de Alteração */
    private UploadedFile anexoSolicitacaoAlteracao;

    private Arquivo arquivoSolicitacaoAlteracao;
    
    private boolean visualizar;
    
    private boolean visualizarOrigemSolicitacao;
    
    private int selecionado;
    
    private int origemSolicitacao;
    
    private HashMap<Curso, Boolean> cursosSelecionados;
    
    private String origemSelecionada;

    /**
     * Inicializa os objetos
     */
    private void reset() {
        obj = new SolicitacaoCoordenador();
        anexoSolicitacaoAlteracao = null;
        arquivoSolicitacaoAlteracao = null;
        selecionado = 0;
        origemSolicitacao = 0;
        cursosSelecionados = new HashMap<Curso, Boolean>();
        visualizarOrigemSolicitacao = false;
        
    }

    /**
     * Define qual o tipo da solicitação
     */
    private void defineTipoSolicitacao(){
        if(getParameter("tipo").equalsIgnoreCase("mudancaNome"))
            obj.setTipo(TipoSolicitacao.MUDANCA_NOME);
    }

    /**
     * Responsável por inicializar uma solicitação
     *
     * @return
     * @throws DAOException
     */
    public String iniciarSolicitacao() throws DAOException{
        checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");

        defineTipoSolicitacao();

        ProgramaInstituicaoEnsino progIesAtual = null;
        if(isModuloCoordenadorPrograma()) {
            progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes();
        } else {
            progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();
        }

        if( ValidatorUtil.isEmpty( progIesAtual.getPrograma() ) ) {
            addMensagemErro("É necessário selecionar um programa.");
            return null;
        }

        if(progIesAtual.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao()){
            addMensagemErro("Não é possível solicitar a alteração, pois o programa está em processo de desativação.");
            return null;
        }

        if(obj.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME){
            if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_NOME)){
                addMensagemErro("Não existe um calendário ativo para a solicitação de mudança de nome do programa.");
                return null;
            }

        }

        Programa programa = getGenericDao().findByPrimaryKey(Programa.class, progIesAtual.getPrograma().getId());
        programa.setCursos(getDao(CursoDao.class).findAtivosByPrograma(programa.getId(), null));


        iniciarOperacao();
        reset();
        consultador.reset();

        defineTipoSolicitacao();

        obj.setIes(progIesAtual.getInstituicaoEnsino());

        obj.setPrograma(programa);

        obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
       
        this.visualizarOrigemSolicitacao = true;

        return redirect(SOLICITACAO);

    }



    /**
     * Responsável por solicitar a alteração de um curso/programa
     * 14/05/24 - https://redmine.capes.gov.br/issues/60632 - Incluir origem da solicitação 
     * @return
     * @throws DAOException
     * @throws IOException
     */
    public String cadastrar() throws DAOException,ArqException, Exception{
        try {
            checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");

            if(isModuloCoordenadorPrograma()) {
                obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
                obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
            } else if(isModuloProReitor()) {
                RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
                relPessoa.setId(getUsuarioLogado().getProReitor().getId());
                obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
                obj.setProgramaInstituicaoEnsino(getProgramaIesAtual());
            }

            obj.getPrograma().setSelecionado(selecionado == 1);
            TipoOrigemSolicitacao tipo = new TipoOrigemSolicitacao(this.origemSolicitacao); 
            obj.setTipoOrigemSolicitacao(tipo);
            
            for(Curso c: obj.getPrograma().getCursos()) {
            	c.setSelecionado(cursosSelecionados.get(c) == null ? false : cursosSelecionados.get(c));
            }
            
            if (!validate())
                return null;

            this.origemSelecionada =  this.origemSolicitacao == 3 ? "Indicação da Área/Capes": "Solicitação Eventual";
            processador.solicitar(obj);
            
            visualizarOrigemSolicitacao = false;

            addMensagemInformacao("A solicitação de mudança de nome do programa/curso foi enviada com sucesso.");
            
            finalizarOperacao();

            return redirect(COMPROVANTE);
        } catch (NegocioException e) {
            addMensagens(e.getListaMensagens());
            return null;
        }
    }

    /**
     * Verifica se os campos obrigatórios foram preenchidos
     *
     * @return
     */
    public boolean validate(){
        ListaMensagens lista = new ListaMensagens();
        
        if(selecionado == 0) {
        	lista.addErro("É necessário informar se haverá ou não mudança de nome do programa.");
        }

        if(origemSolicitacao == 0) {
        	lista.addErro("É necessário informar a origem da solicitação.");
        }
 
        for(Curso c : cursosSelecionados.keySet()) {
        	if(cursosSelecionados.get(c) == null) {
        		lista.addErro("É necessário informar se haverá ou não mudança de nome do curso: " + c.getDescricao());
        	}
        }

        if( (selecionado == 0 || selecionado == 2) && !existeCursoSelecionado()) {
            lista.addErro("É necessário selecionar no mínimo uma alteração a ser realizada.");
        }


        if(selecionado == 1){
            ValidatorUtil.validateRequired(obj.getPrograma().getNovoNome(), "Novo Nome do Programa", lista);
            ValidatorUtil.validateMaxCaracteres(obj.getPrograma().getNovoNome(), 255, "Novo Nome do Programa", lista);

            if(!ValidatorUtil.isEmpty(obj.getPrograma().getNovoNome()) &&
                    obj.getPrograma().getNome().trim().equals(obj.getPrograma().getNovoNome().trim())){
                lista.addErro("O nome informado para o programa deve ser diferente do atual.");
            }
        }

        if(existeCursoSelecionado()){
            for(Curso c : obj.getPrograma().getCursos()){
                if(c.isSelecionado()){
                    ValidatorUtil.validateRequired(c.getNovoNome(), "Novo Nome do Curso", lista);
                    ValidatorUtil.validateMaxCaracteres(c.getNovoNome(), 255, "Novo Nome do Programa", lista);

                    if(!ValidatorUtil.isEmpty(c.getNovoNome()) && c.getNome().trim().equals(c.getNovoNome().trim()))
                        lista.addErro("O nome informado para o curso deve ser diferente do atual.");
                }
            }
        }

        ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
        ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
        //ValidatorUtil.validateRequired(arquivoSolicitacaoAlteracao, "Anexo da Solicitação de Alteração", lista);

        if (ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao) && arquivoSolicitacaoAlteracao.getTamanho() > MAX_FILE_SIZE)
            lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 10MB");

        confirm.validate(lista);

        addMensagens(lista);

        return lista.isEmpty();
    }

    /**
     * Responsável por gerar o comprovante da solicitação
     *
     * @return
     */
    private String gerarComprovante(){
        return redirect(COMPROVANTE);
    }

    /**
     * Realiza a consulta
     */
    @Override
    public String iniciarConsulta() throws ArqException {
        checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");

        reset();

        defineTipoSolicitacao();

        consultador.reset();
        consultador.setConsultador(this);

        consultador.setRenderedIes(false);
        consultador.setCheckIes(true);

        if(isModuloCoordenadorPrograma()) {
            consultador.setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
        } else if(isModuloProReitor()) {
            consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
            consultador.setCheckIes(true);
        }

        consultador.setRenderedPrograma(false);
        consultador.setCheckPrograma(true);

        if(isModuloCoordenadorPrograma()) {
            consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
        } else if(isModuloProReitor()) {
            consultador.setCheckPrograma(false);
        }

        consultador.setCheckTipo(true);
        consultador.setDisabledTipo(false);

        if(obj.getTipo().isMudancaNome())
            consultador.setTipo(TipoSolicitacao.MUDANCA_NOME);

        return consultador.redirectConsulta();
    }

    @Override
    public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
        obj = solicitacao;
    }

    /**
     * Encerra a consulta
     */
    @Override
    public String finalizarConsulta() throws ArqException {
        checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");

        iniciarOperacao();

        visualizar = false;
        
        visualizarOrigemSolicitacao = true;
        
        InstituicaoEnsino ies =  obj.getIes();
        StatusSolicitacao status = obj.getStatus();

        obj = dao.findByPrimaryKey(obj);
        obj.setIes(ies);
        obj.setStatus(status);
        obj.getSolicitacaoCadastroAlteracoes();

        //Força hibernate buscar cursos
        for(Curso c : obj.getProgramaInstituicaoEnsino().getPrograma().getCursos()) {
            c.getId();
        }
        obj.setPrograma(obj.getProgramaInstituicaoEnsino().getPrograma());

        if(obj.isContemAlteracaoPrograma()) {
            SolicitacaoCadastroAlteracao sca = obj.getAlteracaoPrograma();
            obj.getPrograma().setNovoNome(sca.getConteudoDestino());
            obj.getPrograma().setSelecionado(true);
            obj.getAlteracaoPrograma().setPrograma(obj.getPrograma());
            this.selecionado = 1;
        } else
        	this.selecionado = 0;
        
        cursosSelecionados = new HashMap<>();

        if(obj.isContemAlteracaoCurso()) {

            for(Curso c : obj.getPrograma().getCursos()) {
                for(SolicitacaoCadastroAlteracao sca : obj.getAlteracoesCurso()) {
                    if(sca.getIdEntidade() == c.getId()) {
                        c.setSelecionado(true);
                        c.setNovoNome(sca.getConteudoDestino());
                        c.setNome(sca.getConteudoOrigem());
                        sca.setCurso(c); //Transient
                        sca.setPrograma(obj.getPrograma()); //Transient
                    } 
                }
                
                if(c.isSelecionado())
                	cursosSelecionados.put(c, true);
                else
                	cursosSelecionados.put(c, false);
            }
        } else {
        	for(Curso c : obj.getPrograma().getCursos())
        		cursosSelecionados.put(c, false);
        }
        	

        obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));

        this.origemSolicitacao = obj.getTipoOrigemSolicitacao() != null ? (int)obj.getTipoOrigemSolicitacao().getId() :0; 
        
        carregarDocumentos();

        return redirect(SOLICITACAO);
    }

    /**
     * Método responsável pelo carregamento de documentos associados a Solicitação
     *
     * @throws ArqException
     */
    private void carregarDocumentos() throws ArqException {
        List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getId());
        obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
        for (SolicitacaoDocumento d : documentos) {
            try {
                if (d.getTipoDocumento().getId() == TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO) {
                    arquivoSolicitacaoAlteracao = arquivoMBean.getArquivo(d.getIdDocumento());
                    d.setArquivo(arquivoSolicitacaoAlteracao);
                    obj.getDocumentos().add(d);
                }
            } catch (Exception e) {
                throw new ArqException(e);
            }
        }
    }

    /**
     * Responsável por reenviar uma solicitação
     *
     * @return
     * @throws NegocioException
     * @throws DAOException
     * @throws IOException
     */
    public String reEnviar() throws DAOException,ArqException, NegocioException, Exception {
        try {
            checkTransacao("portais.coordPrograma.solicitarMudancaNomeData","portais.proReitor.homologarDadosColeta");

            if(isModuloCoordenadorPrograma()) {
                obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
                obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
            } else if(isModuloProReitor()) {
                RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
                relPessoa.setId(getUsuarioLogado().getProReitor().getId());
                obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
                obj.setProgramaInstituicaoEnsino(getProgramaIesAtual());
            }
            
            obj.getPrograma().setSelecionado(selecionado == 1);
            
            for(Curso c: obj.getPrograma().getCursos()) {
            	c.setSelecionado(cursosSelecionados.get(c) == null ? false : cursosSelecionados.get(c));
            }

            if(!validate())
                return null;

            processador.reEnviar(obj);
            
            this.origemSelecionada =  this.origemSolicitacao == 3 ? "Indicação da Área/Capes": "Solicitação Eventual";
            
            this.visualizarOrigemSolicitacao = false;

            if(obj.getTipo().isMudancaNome())
                addMensagemInformacao("A solicitação de mudança de nome do programa foi enviada com sucesso.");

            finalizarOperacao();

            return gerarComprovante();
        } catch (NegocioException e) {
            addMensagens(e.getListaMensagens());
            return null;
        }
    }

    private Arquivo anexarArquivo(UploadedFile anexo) throws IOException {
        if(anexo == null){
            addMensagemErro("É necessário informar um arquivo para enviar.");
            return null;
        }

        if(!validaExtensao(anexo)){
            addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
            return null;
        }

        if(anexo.getSize() > MAX_FILE_SIZE){
            addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB.");
            return null;
        }

        return new Arquivo(anexo);
    }

    /**
     * Responsável por validar quais tipos de arquivos é possível anexar
     *
     * @param anexo
     * @return
     */
    public boolean validaExtensao(UploadedFile anexo){
        List<String> extensoes = new ArrayList<String>();
        extensoes.add("txt");
        extensoes.add("doc");
        extensoes.add("docx");
        extensoes.add("odt");
        extensoes.add("pdf");
        extensoes.add("jpeg");
        extensoes.add("jpg");
        extensoes.add("png");
        extensoes.add("gif");
        extensoes.add("bmp");

        for(String extensao : extensoes)
            if(anexo.getName().toLowerCase().endsWith(extensao))
                return true;

        return false;
    }

    /**
     * Método responsável pelo anexo de arquivos
     *
     * @throws Exception
     */
    public void anexarArquivoSolicitacaoAlteracao() throws Exception {
        arquivoSolicitacaoAlteracao = anexarArquivo(anexoSolicitacaoAlteracao);

        if (isExisteArquivoSolicitacao()) {
            SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
            solicitacaoDocumento.setArquivo(arquivoSolicitacaoAlteracao);
            solicitacaoDocumento.setSolicitacao(obj);
            solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
            obj.getDocumentos().add(solicitacaoDocumento);
        }
    }

    /**
     * Responsável por remover um arquivo anexado
     */
    public void removerAnexoSolicitacaoAlteracao(){
        for (int i=0; obj.getDocumentos().size() > i; i++) {
            SolicitacaoDocumento sd = obj.getDocumentos().get(i);
            if ((sd.getArquivo().getNome() == arquivoSolicitacaoAlteracao.getNome()) && sd.getArquivo().getTamanho() == arquivoSolicitacaoAlteracao.getTamanho()) {
                obj.getDocumentos().remove(i);
                arquivoSolicitacaoAlteracao = null;
                break;
            }
        }
    }


    public boolean isMostrarTabelaParecer(){
        return obj.getStatus() != null && obj.getStatus().isHomologado() ;
    }


    /**
     * Verifica se existe algum curso selecionado
     *
     * @return
     */
    public boolean existeCursoSelecionado() {
        for(Curso c: obj.getPrograma().getCursos()) {
            if(cursosSelecionados.get(c) != null && cursosSelecionados.get(c)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Indica quando é possível enviar uma solicitação de alteração de curso/programa
     *
     * @return
     */
    public boolean isPermiteEnviar(){
        if(obj.getId() == 0
                || (
                        obj.getStatus()!= null && obj.getStatus().isRetornada()
                        && (
                                (isModuloCoordenadorPrograma() && obj.isSolicitacaoCoordenador()) ||
                                (isModuloProReitor() && obj.isSolicitacaoProReitor())
                        )
                   )
        ) {
            return true;
        }
        return false;
    }

    /**
     * Retorna a Instituição de Ensino
     *
     * @return
     * @throws DAOException
     */
    public String getInstituicaoEnsino() throws DAOException{
        return getUsuarioLogado().getProgramaIes().getInstituicaoEnsino().getNomeSigla();
    }

    /**
     * Retorna a descrição do link localizado abaixo do comprovante de solicitação
     *
     * @return
     */
    public String getDescricaoLink() {	
    	if (isModuloCoordenadorPrograma())
    		return "Portal do Coordenador";
    	else if (isModuloProReitor())
    		return "Portal do Pró-Reitor";
    	else if (isModuloGestaoPPG())
    		return "Gestão de Programas";
    	else if (isModuloCoordenadorArea())
    		return "Portal do Coordenador de Área";
    	else
    		return "";
    }

    public UploadedFile getAnexoSolicitacaoAlteracao() {
        return anexoSolicitacaoAlteracao;
    }

    public void setAnexoSolicitacaoAlteracao(UploadedFile anexoSolicitacaoAlteracao) {
        this.anexoSolicitacaoAlteracao = anexoSolicitacaoAlteracao;
    }

    public Arquivo getArquivoSolicitacaoAlteracao() {
        return arquivoSolicitacaoAlteracao;
    }

    public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
        this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
    }

    public boolean isExisteArquivoSolicitacao() {
        return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
    }


    public boolean isPermiteEnviar(SolicitacaoCoordenador sol){
        if(sol.getId() == 0
                || (
                sol.getStatus()!= null && sol.getStatus().isRetornada()
                        && ( (isModuloCoordenadorPrograma() && sol.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) ||
                             (isModuloProReitor() && sol.getRelacionamento().getSubPapel().getTipoPapel().isProReitor() )
                )
        )
        ) {
            return true;
        }
        return false;
    }

	@Override
	public String visualizacao() throws ArqException {
		String retorno = finalizarConsulta();
		visualizar = true;
		
		return VISUALIZACAO;
	}

	public boolean isVisualizar() {
		return visualizar;
	}

	public void setVisualizar(boolean visualizacao) {
		this.visualizar = visualizacao;
	}

	public HashMap<Curso, Boolean> getCursosSelecionados() {
		return cursosSelecionados;
	}

	public void setCursosSelecionados(HashMap<Curso, Boolean> cursosSelecionados) {
		this.cursosSelecionados = cursosSelecionados;
	}

	public Integer getSelecionado() {
		return selecionado;
	}

	public void setSelecionado(Integer selecionado) {
		this.selecionado = selecionado;
	}

	public int getOrigemSolicitacao() {
		return origemSolicitacao;
	}

	public void setOrigemSolicitacao(int origemSolicitacao) {
		this.origemSolicitacao = origemSolicitacao;
	}

	public String getOrigemSelecionada() {
		return origemSelecionada;
	}

	public void setOrigemSelecionada(String origemSelecionada) {
		this.origemSelecionada = origemSelecionada;
	}

	public boolean isVisualizarOrigemSolicitacao() {
		return visualizarOrigemSolicitacao;
	}

	public void setVisualizarOrigemSolicitacao(boolean visualizarOrigemSolicitacao) {
		this.visualizarOrigemSolicitacao = visualizarOrigemSolicitacao;
	}

	

}
