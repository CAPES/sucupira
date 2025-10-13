package br.gov.capes.sucupira.pcn.jsf;

import java.util.Arrays;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.CalendarioPropostaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável pore realizar a homologação de uma proposta de novo programa/curso 
 * pelo coordenador
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarPropostaCoordenadorMBean extends ProgramaIesMBean<PropostaPrograma> implements ConsultadorProposta{
	
	private final static String HOMOLOGACAO = "/cursos_novos/proposta/formHomologar";
	
	private final static String TRANSACAO = "portais.proReitor.homologarSolicitacaoCursosNovos";
	
	/** Responsável pelas validações de regra proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processador;
	
	/** Responsável pelas validações de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável por realizar uma consulta geral de propostas de curso novo */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	private boolean concordaComProposta;

    private boolean justificativa = false;
	
	/**
	 * Construtor padrão
	 */
	public HomologarPropostaCoordenadorMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaPrograma();
		concordaComProposta = false;
        justificativa = false;
	}
	
	/**
	 * Responsável por iniciar a homologação
	 * 
	 * @param proposta
	 * @return
	 * @throws Exception
	 */
	public String preHomologar(PropostaPrograma proposta) throws Exception{
		checkTransacao(TRANSACAO);
		
		reset();
		iniciarOperacao();
		
		obj = proposta;
		consultador.visualizar(obj);
		obj = consultador.getObj();


		Usuario usuario = getUsuarioLogado();
		if(ValidatorUtil.isNotEmpty(usuario) && ValidatorUtil.isNotEmpty(((UsuarioSucupira) usuario).getPessoaFisica())) {

            List<PropostaSituacao> situacoes = getDao(PropostaSituacaoDao.class).
                    getSituacoesPropostaByResponsavelTipos(obj.getId(),
                            ((UsuarioSucupira) usuario).getPessoaFisica().getId(),
                            Arrays.asList(TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR,TipoSituacaoProposta.RETORNADA_PRO_REITORIA,TipoSituacaoProposta.RECUSADA_PRO_REITORIA) );

            if(ValidatorUtil.isNotEmpty(situacoes) && ValidatorUtil.isNotEmpty(situacoes.get(0).getDescricao())) {
                obj.setJustificativa(situacoes.get(0).getDescricao());
            }

        }



		
		return redirect(HOMOLOGACAO);
	}
	
	/**
	 * Responsável por listar as propostas que poderão ser homologadas
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarHomologar() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.setConsultador(this);
		consultador.setHomologar(true);
		
		consultador.setExibirIes(true);
		consultador.setExibirComboIes(true);
		consultador.setDisabledIes(!variasIes);
		consultador.setCheckIes(!variasIes);
		consultador.setIes(variasIes ? new InstituicaoEnsino() : getIesAtual());
		consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
		

		consultador.setExibirAvaliacao(false);
		consultador.setExibirColunaEmDiligencia(true);
		consultador.setCheckSituacao(true);
		consultador.setDisabledSituacao(true);
		consultador.setSituacao(new TipoSituacaoProposta(TipoSituacaoProposta.ENVIADA));
		
		consultador.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultador.setExibeResultadoAreaAvaliacaoSubmissao(true);
		consultador.setExibeFiltroAreaAvaliacao(false);
		consultador.setExibeResultadoAreaAvaliacao(false);
		
		return consultador.consultar();
	}

	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.setExibirColunaEmDiligencia(true);
		consultador.setExibirAvaliacao(false);
		consultador.setExibirIes(true);
		consultador.setExibirComboIes(true);
		consultador.setDisabledIes(!variasIes);
		consultador.setCheckIes(!variasIes);
		consultador.setIes(variasIes ? new InstituicaoEnsino() : getIesAtual());
		consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
		consultador.setRelatorio(true);
		consultador.setVisualizar(true);
		consultador.setConsultador(this);
		
		consultador.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultador.setExibeResultadoAreaAvaliacaoSubmissao(true);
		consultador.setExibeFiltroAreaAvaliacao(false);
		consultador.setExibeResultadoAreaAvaliacao(false);
		
		return consultador.redirectConsulta();
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		return redirect(HOMOLOGACAO);
	}
	

	@Override
	public void recuperarDadosProposta() throws DAOException {
		consultador.recuperarDadosProposta(obj);
	}

	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getJustificativa()))
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 1000, "Justificativa", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Método que realiza validação relativa ao calendário na proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException 
	 */
	private boolean validaCalendario(PropostaPrograma proposta) throws DAOException{
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para a " +
					"proposta de cursos novos foi encerrada.";
		
		proposta.setSituacaoAnterior(getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(proposta.getId()));
		if(proposta.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica())
			return true;
		
		ListaMensagemNegocio erros = CalendarioPropostaHelper.
				validaPeriodoCalendarioSubmissaoProposta(proposta, msg);
		
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por realizar a homologação da proposta de programa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String homologar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		if(!validaCalendario(obj))
			return null;
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
		
		addMensagemInformacao("A proposta foi homologada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por retornar uma proposta de programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String retornar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		if(!validaCalendario(obj))
			return null;
		
		obj.setSituacaoAnterior(getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(obj.getId()));
		if(obj.getSituacao().getTipo().isEnviada() && obj.getSituacaoAnterior() != null 
				&& obj.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica())
			processador.atualizarSituacao(obj, TipoSituacaoProposta.EM_DILIGENCIA_TECNICA);

		else
			processador.atualizarSituacao(obj, TipoSituacaoProposta.RETORNADA_PRO_REITORIA);
		
		addMensagemInformacao("A proposta foi retornada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por recusar uma proposta de programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String recusar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;
		
		if(!validaCalendario(obj))
			return null;
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.RECUSADA_PRO_REITORIA);
		
		addMensagemInformacao("A proposta foi recusada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Retorna a quantidade de solicitações de proposta de cursos novos pendentes de 
	 * homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitor() {
		return getDao(PropostaProgramaDao.class).qtdSolicitacoesPropostaCursosNovos(true, getUsuarioLogado().getProReitor().getInstituicoes(), TipoSituacaoProposta.ENVIADA);
	}

	public boolean isConcordaComProposta() {
		return concordaComProposta;
	}

	public void setConcordaComProposta(boolean concordaComProposta) {
		this.concordaComProposta = concordaComProposta;
	}

    public boolean isJustificativa() {    return justificativa;  }

    public void setJustificativa(boolean justificativa) {     this.justificativa = justificativa;  }


}