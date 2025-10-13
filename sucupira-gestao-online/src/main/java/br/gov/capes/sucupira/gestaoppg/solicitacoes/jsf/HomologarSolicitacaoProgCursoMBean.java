package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCadastroAlteracao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoProgramaCurso;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a homologação da solicitação de alteração de curso/programa.
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class HomologarSolicitacaoProgCursoMBean extends ProgramaIesMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{

    private final static String HOMOLOGACAO = "/portais/ies/solicitacoes/mudanca_nome/formHomologar";
    
    private final static String VISUALIZACAO = "/portais/ies/solicitacoes/mudanca_nome/viewHomologar";

    private final static String COMPROVANTE = "/portais/ies/solicitacoes/mudanca_nome/comprovanteHomologacao";

    private final static int OPERACAO_HOMOLOGAR = 1;

    private final static int OPERACAO_RECUSAR = 2;

    private final static int OPERACAO_RETORNAR = 3;

    private final static int MAX_FILE_SIZE = 10485760; //10 MB

    /** Responsável  pelas consultas referente a solicitação feita pelo coordenador */
    @Inject
    private SolicitacaoCoordenadorDao dao;

    @Inject
    private HistoricoSolicitacaoDao historicoSolicitacaoDao;

    @Inject
    private ProcessadorSolicitacaoProgramaCurso processador;

    /** Realiza as validações de informações de CPF/Senha */
    @Inject
    private ConfirmacaoCpfSenha confirm;

    /** Responsável pelas operações de arquivo */
    @Inject
    private ArquivoMBean arquivoMBean;

    /** Responsável pelas consultas gerais das solicitações de coordenador */
    @Inject
    private ConsultaSolicitacoesMBean consultador;

    private Arquivo arquivoSolicitacaoAlteracao;
    
    private boolean visualizar;

    private String nomeProgramaOrigem;

    /**
     * Construtor padrão
     */
    public HomologarSolicitacaoProgCursoMBean(){
        reset();
    }

    /**
     * Inicializa os objetos
     */
    private void reset(){
        obj = new SolicitacaoCoordenador();
        arquivoSolicitacaoAlteracao = null;
    }

    /**
     * Retorna a quantidade de solicitações de alteração de nome do programa pendentes de
     * homomologação pela CAPES
     *
     * @return
     */
    public long getHomologacoesCapesMudancaNomePrograma() {

        Collection<Integer> situacoes = new ArrayList<Integer>();
        ((ArrayList<Integer>) situacoes).add(StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);
        ((ArrayList<Integer>) situacoes).add(StatusSolicitacao.AUTORIZADA);

        return dao.qtdSolicitacoesByParameters(null,
                TipoSolicitacao.MUDANCA_NOME, situacoes,null);
    }

    /**
     * Retorna a quantidade de solicitações de alteração de nome do programa
     * pendentes de homomologação pelo pró-reitor
     *
     * @return
     */
    public long getHomologacoesProReitorMudancaNomePrograma() {
        Long idIes = ValidatorUtil.isNotEmpty(getProgramaIesAtual()) ? getProgramaIesAtual().getInstituicaoEnsino().getId() : null;
        if(ValidatorUtil.isEmpty(idIes)) {
            idIes = ValidatorUtil.isNotEmpty(getUsuarioLogado().getIes()) ? getUsuarioLogado().getIes().getId() : null;
        }

        Collection<Integer> situacoes = new ArrayList<Integer>();
        ((ArrayList<Integer>) situacoes).add(StatusSolicitacao.ENVIADA);

        return dao.qtdSolicitacoesByParameters(null,
                TipoSolicitacao.MUDANCA_NOME, situacoes, idIes);
    }


    public long getHomologacoesCoordenadorAreaMudancaNome(){
        Collection<Integer> situacoes = new ArrayList<Integer>();
        ((ArrayList<Integer>) situacoes).add(StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
        return dao.qtdSolicitacoesByParameters(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(),
                TipoSolicitacao.MUDANCA_NOME, situacoes,null);
    }

    /**
     * Define qual o tipo da solicitação
     */
    private void defineTipoSolicitacao(){
        if(getParameter("tipo").equalsIgnoreCase("mudancaNome"))
            obj.setTipo(TipoSolicitacao.MUDANCA_NOME);
    }

    @Override
    public String iniciarConsulta() throws Exception {
        checkTransacao("portais.proReitor.homologarMudancaNomeData",
                "gestaoppg.homologacoes.homologarMudancaNomeData",
                "portais.coordAreaAvaliacao.homologarMudancaNomeData",
                "gestaoppg_homologacoes_homologarMudancaNomeData_listar","portais.proReitor.homologarDadosColeta");

        reset();
        defineTipoSolicitacao();

        consultador.reset();
        consultador.setConsultador(this);

        consultador.verificaHomologacao();

        if(consultador.isHomologacao()){
            consultador.setRenderedSituacao(false);
            consultador.setCheckSituacao(true);
        }

        if(isModuloProReitor()){
            consultador.setRenderedIes(true);

            if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
                consultador.setIes(getUsuarioLogado().getIes());
                consultador.setCheckIes(true);
                consultador.setDisabledIes(true);
            } else {
                consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
                consultador.setCheckIes(false);
                consultador.setDisabledIes(false);
            }

            if(consultador.isHomologacao())
                consultador.setSituacao(StatusSolicitacao.ENVIADA);
        }else if(isModuloGestaoPPG()){
            if(consultador.isHomologacao()) {
                consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
                consultador.setSituacaoAux(StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);
            }

        } else if(isModuloCoordenadorArea()) {
            if(consultador.isHomologacao())
                consultador.setSituacao(StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
            consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
            consultador.setCheckAreaAvaliacao(true);
            consultador.setDisabledArea(true);
        }

        consultador.setCheckTipo(true);
        consultador.setTipo(obj.getTipo().getId());
        consultador.setDisabledTipo(true);

        if(consultador.isHomologacao())
            return consultador.consultar();
        else
            return consultador.redirectConsulta();
    }

    @Override
    public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
        obj = solicitacao;
    }


    public List<SelectItem> getOpcoesAprovacao() {
        List<SelectItem> itens = new ArrayList<SelectItem>();

        SelectItem sim = new SelectItem();
        sim.setLabel("SIM");
        sim.setValue(true);

        SelectItem nao = new SelectItem();
        nao.setLabel("NÃO");
        nao.setValue(false);

        SelectItem selecione = new SelectItem();
        selecione.setLabel("--SELECIONE--");
        selecione.setValue(null);

        itens.add(selecione);
        itens.add(nao);
        itens.add(sim);
        return itens;
    }

    @Override
    public String finalizarConsulta() throws ArqException {
        checkTransacao("portais.proReitor.homologarMudancaNomeData",
                "gestaoppg.homologacoes.homologarMudancaNomeData",
                "gestaoppg_homologacoes_homologarMudancaNomeData_listar", "portais.proReitor.homologarDadosColeta");

        iniciarOperacao();
        
        visualizar = false;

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
            obj.getAlteracaoPrograma().setPrograma(obj.getPrograma());
        }

        if(obj.isContemAlteracaoCurso()) {
            for(Curso c : obj.getPrograma().getCursos()) {
                for(SolicitacaoCadastroAlteracao sca : obj.getAlteracoesCurso()) {
                    if(sca.getIdEntidade() == c.getId()) {
                        c.setSelecionado(true);
                        c.setNovoNome(sca.getConteudoDestino());
                        c.setNome(sca.getConteudoOrigem());
                        sca.setCurso(c); //Transient
                        obj.getPrograma().setNome( sca.getConteudoDestino() );
                        sca.setPrograma(obj.getPrograma()); //Transient
                        nomeProgramaOrigem = sca.getConteudoOrigem();
                    }
                }
            }
        }

        obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));

        carregarDocumentos();

        return redirect(HOMOLOGACAO);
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
     * Responsável realizar a homologação da solicitação de alteração do curso/programa
     *
     * @return
     * @throws Exception
     */
    public String homologar() throws Exception{
        try {
            checkTransacao("portais.proReitor.homologarMudancaNomeData",
                    "gestaoppg.homologacoes.homologarMudancaNomeData","portais.proReitor.homologarDadosColeta");

            if(!validate())
                return null;




            if(obj.getStatus().isEnviado()) {
                processador.autorizar(obj);
                addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
                        " foi homologada.");
            } else if(obj.getStatus().isAutorizado()) {
                processador.enviarParaAnaliseCoordenadorAreaAvaliacaoPrograma(obj);
                addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() + " foi enviada para análise do coordenador de área de avaliação do programa.");
            } else if(obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
                processador.enviarParaCapesHomologarMudancaNome(obj);
                addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
                        " foi enviada para a CAPES homologar.");
            } else if(obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()) {
                processador.homologar(obj);
                addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
                        " foi homologada com sucesso.");
            }

            finalizarOperacao();

            return gerarComprovante();
        } catch (NegocioException e) {
            addMensagens(e.getListaMensagens());
            return null;
        }
    }



    /**
     * Responsável por retornar uma solicitação de alteração do curso/programa
     *
     * @returnglo
     */
    public String retornar() throws NegocioException, DAOException{
        try {
            checkTransacao("portais.proReitor.homologarMudancaNomeData",
                    "gestaoppg.homologacoes.homologarMudancaNomeData");

            if(!validate())
                return null;

            if(obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()) {
                processador.retornarParaCoordenadorAreaAvaliacao(obj);
            } else {
                processador.retornar(obj);
            }

            addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
                    " foi retornada com sucesso.");

            finalizarOperacao();

            return gerarComprovante();
        } catch (NegocioException e) {
            addMensagens(e.getListaMensagens());
            return null;
        }
    }

    /**
     *
     * Indica se deve ser mostrado o botão RETORNAR que leva a solicitação para ser homologada
     * novamente pelo coordenador de área de avaliação
     *
     * @return
     */
    public boolean isMostrarBotaoRetornarCAPES() {
        if((obj.getTipo().isMudancaNome()) &&
                getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_CAPES, Grupo.GESTOR_DAV_CGAA, Grupo.GESTOR_DAV_CGI, Grupo.GESTOR_DAV_CGPA ) &&
                obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()) {
            return true;
        }
        return false;
    }

    /**
     * Responsável por recusar uma solicitação de alteração do curso/programa
     *
     * @return
     */
    public String recusar() throws NegocioException, DAOException{
        try {
            checkTransacao("portais.proReitor.homologarMudancaNomeData",
                    "gestaoppg.homologacoes.homologarMudancaNomeData");

            if(!validate())
                return null;

            processador.recusar(obj);

            addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
                    " foi recusada com sucesso.");

            finalizarOperacao();

            return gerarComprovante();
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
    private boolean validate(){
        ListaMensagens lista = new ListaMensagens();

        if(!isModuloGestaoPPG())
            ValidatorUtil.validateRequired(obj.getObservacao(), "Justificativa", lista);

        if(!ValidatorUtil.isEmpty(obj.getObservacao()))
            ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Justificativa", lista);

        if(getParameterInt("operacao") == OPERACAO_HOMOLOGAR && isModuloCoordenadorArea()) {
            boolean aprovouNoMinimoUmaMudanca = false;
            for(SolicitacaoCadastroAlteracao sca : obj.getSolicitacaoCadastroAlteracoes()) {
                if( sca.getAprovado() ) {
                    aprovouNoMinimoUmaMudanca = true;
                    break;
                }
            }
            if(!aprovouNoMinimoUmaMudanca) {
                lista.addErro("Para homologar a solicitação é necessário aprovar no mínimo uma mudança solicitada.");
            }
        }


        confirm.validate(lista);

        addMensagens(lista);

        if(lista.isEmpty())
            return true;
        return false;
    }

    /**
     * Responsável por gerar o comprovante da homologação
     *
     * @return
     */
    private String gerarComprovante(){
        return redirect(COMPROVANTE);
    }

    /**
     * Responsável por gerar o comprovante de homologação
     *
     * @return
     */
    public boolean isApenasVisualizar(){
        if(!consultador.isHomologacao())
            return true;
        if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && obj.getStatus().isRetornada())
            return false;
        if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getStatus().isEnviado())
            return false;
        if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && (obj.getStatus().isAutorizado()||obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg()))
            return false;
        else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) && obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
            return false;
        }else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_ADJUNTO) && obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
            return false;
        } else
            return true;
    }

    public boolean isMostrarTabelaParecer(){
        return isModuloCoordenadorArea() ||
                (isModuloGestaoPPG() && obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg())
                || obj.getStatus().isHomologado() ;
    }

    /**
     * Responsável por exibir o botão retornar
     *
     * @return
     */
    public boolean isMostrarBotaoRetornar() {


        //homologarAlteracaoProgCursoMBean.obj.status.autorizado or  homologarAlteracaoProgCursoMBean.obj.status.pendenteAvaliacaoCoordAreaAvaliacaoProg

        if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getStatus().isEnviado()) {
            return true;
        } else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getStatus().isAutorizado()) {
            return true;
        } else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) && obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
            return true;
        }else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_ADJUNTO) && obj.getStatus().isPendenteAvaliacaoCoordAreaAvaliacaoProg()) {
            return true;
        }


        return false;
    }

    /**
     * Responsável por exibir o botaão recusar
     *
     * @return
     */
    public boolean isMostrarBotaoRecusar(){
        if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getStatus().isHomologadoAvaliacaoCoordAreaAvaliacaoProg())
            return true;
        else
        	return false;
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
     * Retorna o título da solicitação de acordo com o seu tipo
     *
     * @return
     */
    public String getTituloSolicitacao() {
        if(obj.getTipo().isMudancaNome())
            return "Mudança de Nome do Programa/Curso";
        else
            return "";
    }

    /**
     * Retorna a descrição do link localizado abaixo do comprovante de homologação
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

    /**
     * Retorna a operação de homologar
     *
     * @return
     */
    public int getOperacaoHomologar(){
        return OPERACAO_HOMOLOGAR;
    }

    /**
     * Retorna a operação de recusar
     *
     * @return
     */
    public int getOperacaoRecusar(){
        return OPERACAO_RECUSAR;
    }

    /**
     * Retorna a operação de retornar
     *
     * @return
     */
    public int getOperacaoRetornar(){
        return OPERACAO_RETORNAR;
    }

    public boolean isExisteArquivoSolicitacao() {
        return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
    }

    public Arquivo getArquivoSolicitacaoAlteracao() {

        return arquivoSolicitacaoAlteracao;
    }

    public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
        this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
    }

    @Override
	public String visualizacao() throws ArqException {
		finalizarConsulta();
		visualizar = true;
		
		return VISUALIZACAO;
	}

	public boolean isVisualizar() {
		return visualizar;
	}

	public void setVisualizar(boolean visualizacao) {
		this.visualizar = visualizacao;
	}

	public String getNomeProgramaOrigem() {
		return nomeProgramaOrigem;
	}

	public void setNomeProgramaOrigem(String nomeProgramaOrigem) {
		this.nomeProgramaOrigem = nomeProgramaOrigem;
	}

}
