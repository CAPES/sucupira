package br.gov.capes.sucupira.pcn.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaContextualizacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * MBean representa a consulta geral referente de Caracterização de Propostas
 * 
 * @author Rafael Amorim
 *
 */
@Named
@SessionScoped
public class PropostaContextualizacaoMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_CONTEXTUALIZACAO = "/public/proposta/propostaContextualizacao";
	
	/** Responsável pelas validações de regra de negócio referente a Cadastro */
	@EJB
	private ProcessadorSucupira processador;
	
	/** Indica a contextualização da proposta */
	private PropostaContextualizacao contextualizacao;
	
	public PropostaContextualizacaoMBean() {
	//	reset();
	}
	
	private void reset() {
		contextualizacao = new PropostaContextualizacao();
	}
	
	@Override
	public String iniciar() throws ArqException {
		if(!isAtivo()){
			setAtivo(true);
			
			//reset();
			
			carregarContextualizacao();
		}
		
		return redirect(PROPOSTA_CONTEXTUALIZACAO);
	}
	
	/**
	 * Método que carrega a caracterização com base na proposta
	 * 
	 * @throws DAOException
	 */
	private void carregarContextualizacao() throws DAOException{
		if(!ValidatorUtil.isEmpty(proposta)){
			contextualizacao = (PropostaContextualizacao)getGenericDao().
				findUniqueByField(PropostaContextualizacao.class, "proposta.id", proposta.getId());
			
			if(ValidatorUtil.isEmpty(contextualizacao))
				contextualizacao = new PropostaContextualizacao();
		}
	}
	
	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		carregarContextualizacao();
		
		ListaMensagens pendencias = new ListaMensagens();
		
		ValidatorUtil.validateRequired(contextualizacao.getMissao(), "Missão", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getVisao(), "Visão", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getValorGerado(), "Valor Gerado", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getObjetivos(), "Objetivos", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getIniciativasMetas(), "Iniciativas e Metas", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getAnaliseAmbiente(), "Análise de Ambiente (oportunidades e ameaças)", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getAnaliseRisco(), "Análise de Riscos", pendencias);
		ValidatorUtil.validateRequired(contextualizacao.getPoliticaAutoavaliacao(), "Política de Autoavaliação", pendencias);
				
		if(!pendencias.isEmpty()){
			erros.addAll(pendencias);
		}
		
		return erros;
	}
	
	@Override
	public String proximo() throws ArqException{
		contextualizacao.setProposta(proposta);
		
		processador.saveOrUpdate(contextualizacao);
		
		return super.proximo();
	}
	
	@Override
	public String cadastrar() throws ArqException {
		contextualizacao.setProposta(proposta);
		
		processador.saveOrUpdate(contextualizacao);
		
		return redirect(PROPOSTA_CONTEXTUALIZACAO);
	}
	
	@Override
	public String getTitulo() {
		return "Contextualização da Proposta";
	}

	public PropostaContextualizacao getContextualizacao() {
		return contextualizacao;
	}

	public void setContextualizacao(PropostaContextualizacao contextualizacao) {
		this.contextualizacao = contextualizacao;
	}

}
