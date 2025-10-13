package br.gov.capes.sucupira.pcn.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCaracterizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * MBean representa a consulta geral referente de proposta de caracterização
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaCaracterizacaoMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_CARACTERIZACAO = "/public/proposta/propostaCaracterizacao";
	
	/** Responsável pelas validações de regra de negócio referente a Cadastro */
	@EJB
	private ProcessadorSucupira processador;
	
	/** Indica a caracterização do curso a ser associado à proposta */
	private PropostaCaracterizacao caracterizacao;
	
	private long idUF;
	
	/**
	 * Construtor padrão
	 */
	public PropostaCaracterizacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		caracterizacao = new PropostaCaracterizacao();
		idUF = 0;
	}
	
	@Override
	public String iniciar() throws ArqException {
		if(!isAtivo()){
			setAtivo(true);
			
			reset();
			
			carregarCaracterizacao();
			carregarMunicipio();
		}
		
		return redirect(PROPOSTA_CARACTERIZACAO);
	}
	
	private void carregarMunicipio(){
		proposta.setMunicipioOfertado(getDao(PropostaProgramaDao.class).findMunicipioOfertadoByProposta(proposta.getId()));
		if (proposta.getMunicipioOfertado() == null)
			proposta.setMunicipioOfertado(new Municipio());
		else
			idUF = proposta.getMunicipioOfertado().getUf().getId();
	}

	/**
	 * Método que carrega a caracterização com base na proposta
	 * 
	 * @throws DAOException
	 */
	private void carregarCaracterizacao() throws DAOException{
		if(!ValidatorUtil.isEmpty(proposta)){
			caracterizacao = (PropostaCaracterizacao)getGenericDao().
				findUniqueByField(PropostaCaracterizacao.class, "proposta.id", proposta.getId());
			
			if(ValidatorUtil.isEmpty(caracterizacao))
				caracterizacao = new PropostaCaracterizacao();
		}
	}
	
	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		carregarCaracterizacao();
		carregarMunicipio();
		
		ListaMensagens pendencias = new ListaMensagens();
		
		ValidatorUtil.validateRequired(caracterizacao.getContextualizacao(), "Contextualização Institucional e Regional da Proposta", pendencias);
		ValidatorUtil.validateRequired(caracterizacao.getHistoricoCurso(), "Histórico do Curso", pendencias);
		ValidatorUtil.validateRequired(caracterizacao.getCooperacaoIntercambio(), "Cooperação e Intercâmbio", pendencias);
		
		ValidatorUtil.validateRequired(proposta.getMunicipioOfertado(), "Município da Oferta da Proposta", pendencias);
		
		if(!pendencias.isEmpty()){
			erros.addAll(pendencias);
		}
		
		return erros;
	}

	@Override
	public String proximo() throws ArqException{
		caracterizacao.setProposta(proposta);
		processador.saveOrUpdate(caracterizacao);
		
		return super.proximo();
	}
	
	@Override
	public String cadastrar() throws ArqException {
		caracterizacao.setProposta(proposta);
		
		processador.saveOrUpdate(caracterizacao);
		getGenericDao().updateField(PropostaPrograma.class, proposta.getId(), "municipioOfertado.id", ValidatorUtil.isNotEmpty(proposta.getMunicipioOfertado()) ? proposta.getMunicipioOfertado().getId() : null);
		
		return redirect(PROPOSTA_CARACTERIZACAO);
	}
	
	@Override
	public String getTitulo() {
		return "Caracterização da Proposta";
	}

	public PropostaCaracterizacao getCaracterizacao() {
		return caracterizacao;
	}

	public void setCaracterizacao(PropostaCaracterizacao caracterizacao) {
		this.caracterizacao = caracterizacao;
	}

	public long getIdUF() {
		return idUF;
	}

	public void setIdUF(long idUF) {
		this.idUF = idUF;
	}
	
	

}