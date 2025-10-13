package br.gov.capes.sucupira.avaliacao.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.Parametro;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.jsf.ParametrizacaoPrazoDiligenciaMBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Reponsável por realizar as validações de parametrização dos Prazos de Diligência
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorParametrizacaoPrazosDiligencia extends
		ProcessadorSucupira {

	/** Responsável pelas consultas de parâmetro */
	@Inject
	private ParametroDao dao;
	
	/**
	 * Método responsável pela alteração do prazo de visita
	 * 
	 * @param visitaPrazoMax
	 * @param visitaPrazoMinCadastro
	 * @param documentalPrazoMaxResposta
	 * @throws NegocioException
	 */
	public void alterar(Parametro visitaPrazoMax,Parametro visitaPrazoMinCadastro,Parametro documentalPrazoMaxResposta) throws NegocioException{
		
		validar(visitaPrazoMax, visitaPrazoMinCadastro, documentalPrazoMaxResposta);
		
		dao.atualizarParametro(visitaPrazoMax);
		dao.atualizarParametro(visitaPrazoMinCadastro);
		dao.atualizarParametro(documentalPrazoMaxResposta);
		
	}
	
	/**
	 * Método responsável pela validação dos prazos de tramitação, cadastro e submissão de 
	 * documento 
	 * 
	 * @param visitaPrazoMax
	 * @param visitaPrazoMinCadastro
	 * @param documentalPrazoMaxResposta
	 * @throws NegocioException
	 */
	public void validar(Parametro visitaPrazoMax,Parametro visitaPrazoMinCadastro,Parametro documentalPrazoMaxResposta) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (visitaPrazoMax == null)
			lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não encontrado");
		else {
			
			if (ValidatorUtil.isEmpty(visitaPrazoMax.getCodigo()))
				lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não encontrado");
			
			if (ValidatorUtil.isNotEmpty(visitaPrazoMax.getValor())) {
				if (Long.parseLong(visitaPrazoMax.getValor()) < ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_VISITA)
					lista.addErro("O prazo máximo para tramitação da diligência não pode ser menor que "+ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_VISITA+" dias.");
			} else
				lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não foi preenchido.");
		}
		
		if (visitaPrazoMinCadastro == null)
			lista.addErro("Prazo mínimo de antecedência para o cadastro da data de visita não encontrado");
		else { 
			
			if (ValidatorUtil.isEmpty(visitaPrazoMinCadastro.getCodigo()))
				lista.addErro("Prazo máximo para tramitação da diligência do tipo visita não encontrado");
			
			if (ValidatorUtil.isNotEmpty(visitaPrazoMinCadastro.getValor())){
				long visitaMin = Long.parseLong(visitaPrazoMinCadastro.getValor());
				
				if (visitaMin < ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MIN_CADASTRO_VISITA)
					lista.addErro("O prazo mínimo de antecedência para o cadastro da data de visita não pode ser menor que "+ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MIN_CADASTRO_VISITA+" dias.");
				
				if (ValidatorUtil.isNotEmpty(visitaPrazoMax.getValor())) 
					if (visitaMin > Long.parseLong(visitaPrazoMax.getValor()))
						lista.addErro("O prazo mínimo de antecedência para o cadastro da data de visita não pode ser maior que o prazo máximo para tramitação.");
			}else
				lista.addErro("Prazo mínimo de antecedência para o cadastro da data de visita não foi preenchido.");
		}
		
		if (documentalPrazoMaxResposta == null)
			lista.addErro("Prazo  máximo para submissão de documento não encontrado");
		else {
			
			if (ValidatorUtil.isEmpty(documentalPrazoMaxResposta.getCodigo()))
				lista.addErro("Prazo máximo para submissão de documento não encontrado");
			
			if (ValidatorUtil.isNotEmpty(documentalPrazoMaxResposta.getValor())){
				if (Long.parseLong(documentalPrazoMaxResposta.getValor()) < ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_RESPOSTA_DOCUMENTAL)
					lista.addErro("O prazo máximo para submissão de documentos não pode ser menor que "+ParametrizacaoPrazoDiligenciaMBean.LIMITE_PRAZO_MAX_RESPOSTA_DOCUMENTAL+" dias.");
			} else 
				lista.addErro("Prazo máximo para submissão de documento não foi preenchido.");
			
		}
		
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);

	}
	
}
