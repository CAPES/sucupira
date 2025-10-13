package br.gov.capes.sucupira.avaliacao.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.Parametro;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorParametrizacaoPrazosDiligencia;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Bean responsável pelas as ações referentes a parametrização do prazo
 * de Diligência
 *  
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ParametrizacaoPrazoDiligenciaMBean extends SucupiraMBean {

	private static final String ALTERAR = "/avaliacao/diligencia/formAlterarParametroDiligencia";
	
	private static final String TRANSACAO = "gestaoCursosNovos_periodoPermissaoRespDiligencia_cadastrar";
	
	public static final long LIMITE_PRAZO_MAX_VISITA = 90;
	public static final long LIMITE_PRAZO_MIN_CADASTRO_VISITA = 30;
	public static final long LIMITE_PRAZO_MAX_RESPOSTA_DOCUMENTAL = 30;
	
	/** Responsável pelas validações de regra de parametrização de diligência */
	@EJB
	private ProcessadorParametrizacaoPrazosDiligencia processadorParametrizacao;
	
	/** Responsável pelas consultas de parâmetro */
	@Inject
	private ParametroDao dao;
	
	/** Prazo máximo da diligência do tipo visita */
	private Parametro visitaPrazoMax;
	
	/** Prazo míninmo da diligência do tipo visita */
	private Parametro visitaPrazoMinCadastro;
	
	/** Prazo máximo de resposta de documento */
	private Parametro documentalPrazoMaxResposta;
	
	/**
	 * Construtor padrão
	 */
	public ParametrizacaoPrazoDiligenciaMBean() {
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		visitaPrazoMax = null;
		visitaPrazoMinCadastro = null;
		documentalPrazoMaxResposta = null;
	}
	
	/**
	 * Método reponsável por alterar os prazos de diligência de cursos novos
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String alterarPrazosDiligenciaCursosNovos() throws DAOException{
		checkTransacao(TRANSACAO);
		reset();
		visitaPrazoMax = dao.findByCodigo(ParametrosGerais.DILIGENCIA_VISITA_PRAZO_MAX_APCN);
		visitaPrazoMinCadastro = dao.findByCodigo(ParametrosGerais.DILIGENCIA_VISITA_PRAZO_MIN_CADASTRO_DATA_APCN);
		documentalPrazoMaxResposta = dao.findByCodigo(ParametrosGerais.DILIGENCIA_DOCUMENTAL_PRAZO_MAX_RESPOSTA_APCN);
		
		return alterarPrazosDiligencia();
	}
	
	/**
	 * Responsável em alterar os prazos de diligência
	 * 
	 * @return
	 */
	private String alterarPrazosDiligencia(){
		
		return redirect(ALTERAR);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validar(){
		ListaMensagens lista = new ListaMensagens();
		
		if (visitaPrazoMax == null)
			lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não encontrado");
		else {
			ValidatorUtil.validateRequired(visitaPrazoMax.getValor(), "Prazo máximo para tramitação da diligência do tipo visita", lista);
			
			if (ValidatorUtil.isEmpty(visitaPrazoMax.getCodigo()))
				lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não encontrado");
			
			if (ValidatorUtil.isNotEmpty(visitaPrazoMax.getValor())) 
				if (Long.parseLong(visitaPrazoMax.getValor()) < ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_VISITA)
					lista.addErro("O prazo máximo para tramitação da diligência não pode ser menor que "+ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_VISITA+" dias.");
		}
		
		if (visitaPrazoMinCadastro == null)
			lista.addErro("Prazo mínimo de antecedência para o cadastro da data de visita não encontrado");
		else { 
			ValidatorUtil.validateRequired(visitaPrazoMinCadastro.getValor(), "Prazo mínimo de antecedência para o cadastro da data de visita", lista);
			
			if (ValidatorUtil.isEmpty(visitaPrazoMinCadastro.getCodigo()))
				lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não encontrado");
			
			if (ValidatorUtil.isNotEmpty(visitaPrazoMinCadastro.getValor())){
				long visitaMin = Long.parseLong(visitaPrazoMinCadastro.getValor());
				
				if (visitaMin < ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MIN_CADASTRO_VISITA)
					lista.addErro("O prazo mínimo de antecedência para o cadastro da data de visita não pode ser menor que "+ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MIN_CADASTRO_VISITA+" dias.");
				
				if (ValidatorUtil.isNotEmpty(visitaPrazoMax.getValor())) 
					if (visitaMin > Long.parseLong(visitaPrazoMax.getValor()))
						lista.addErro("O prazo mínimo de antecedência para o cadastro da data de visita não pode ser maior que o prazo máximo para tramitação.");
			}
		}
		
		if (documentalPrazoMaxResposta == null)
			lista.addErro("Prazo  máximo para submissão de documento não encontrado");
		else {
			ValidatorUtil.validateRequired(documentalPrazoMaxResposta.getValor(), "Prazo  máximo para submissão de documento", lista);
			
			if (ValidatorUtil.isEmpty(documentalPrazoMaxResposta.getCodigo()))
				lista.addErro("Prazo  máximo para submissão de documento não encontrado");
			
			if (ValidatorUtil.isNotEmpty(documentalPrazoMaxResposta.getValor()))
				if (Long.parseLong(documentalPrazoMaxResposta.getValor()) < ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_RESPOSTA_DOCUMENTAL)
					lista.addErro("O prazo máximo para submissão de documentos não pode ser menor que "+ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_RESPOSTA_DOCUMENTAL+" dias.");
		}
		
		if(lista.isEmpty())
			return true;
		else{
			addMensagens(lista);
			return false;
		}
	}
	
	/**
	 * Método responsável por alterar o período de envio de diligências
	 * 
	 * @return
	 * @throws NegocioException
	 */
	public String alterar() throws NegocioException{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		processadorParametrizacao.alterar(visitaPrazoMax, visitaPrazoMinCadastro, documentalPrazoMaxResposta);
		
		addMensagemInformacao("Prazos alterados com sucesso.");
		
		return ALTERAR;
	}
	
	public Parametro getVisitaPrazoMax() {
		return visitaPrazoMax;
	}

	public void setVisitaPrazoMax(Parametro visitaPrazoMax) {
		this.visitaPrazoMax = visitaPrazoMax;
	}

	public Parametro getVisitaPrazoMinCadastro() {
		return visitaPrazoMinCadastro;
	}

	public void setVisitaPrazoMinCadastro(Parametro visitaPrazoMinCadastro) {
		this.visitaPrazoMinCadastro = visitaPrazoMinCadastro;
	}

	public Parametro getDocumentalPrazoMaxResposta() {
		return documentalPrazoMaxResposta;
	}

	public void setDocumentalPrazoMaxResposta(Parametro documentalPrazoMaxResposta) {
		this.documentalPrazoMaxResposta = documentalPrazoMaxResposta;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
}
