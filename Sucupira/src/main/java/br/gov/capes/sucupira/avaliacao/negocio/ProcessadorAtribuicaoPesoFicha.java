package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaQuesitoDao;
import br.gov.capes.sucupira.avaliacao.dao.QuesitoFichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ItemQuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 *  Responsável por realizar as validações das regras de negócio que 
 *  envolve as atribuições de pesos à ficha de avaliação
 *  
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAtribuicaoPesoFicha extends ProcessadorSucupira{
	
	/**
	 * Método responsável em realizar uma atribuição de peso á ficha de avaliação
	 * 
	 * @param fichaArea
	 * @param quesitos
	 * @param needValidade
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(FichaAreaAvaliacao fichaArea, List<FichaAreaQuesito> quesitos, boolean needValidade) throws NegocioException, DAOException{
		if(needValidade)
			validate(quesitos);
		
		if(ValidatorUtil.isEmpty(fichaArea)){
			fichaArea.setSituacao(null);
			save(fichaArea);
		}
		
		if(ValidatorUtil.isEmpty(fichaArea.getSituacao()) || fichaArea.getSituacao().isRecusada()){
			SituacaoFichaAreaAvaliacao situacao = new SituacaoFichaAreaAvaliacao();
			situacao.setDescricao("Cadastrada");
			situacao.setDataCadastro(new Date());
			situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
			situacao.setFichaArea(fichaArea);
			situacao.setTipo(TipoSituacaoFicha.CADASTRADA);
			save(situacao);
			
			fichaArea.setSituacao(situacao);
			
			getGenericDao().updateField(FichaAreaAvaliacao.class, fichaArea.getId(), "situacao.id", situacao.getId());
		}
		
		for(FichaAreaQuesito areaQuesito : quesitos){
			areaQuesito.setFichaArea(fichaArea);
			
			saveOrUpdate(areaQuesito);
			
			for(FichaAreaItemQuesito areaItem : areaQuesito.getItens()){
				if(!areaItem.getItemQuesito().isPonderavel())
					areaItem.setSelecionado(true);
				
				if(areaItem.isSelecionado()){
					areaItem.setFichaAreaQuesito(areaQuesito);
					areaItem.setQuesito(areaQuesito.getQuesito());
					
					saveOrUpdate(areaItem);
				}else{
					if(areaItem.getId() > 0)
						remove(areaItem);
				}
			}
		}
	}

	/**
	 * Responsável por validar os quesitos e os itens do quesito
	 * 
	 * @param quesitos
	 * @throws NegocioException 
	 */
	private void validate(List<FichaAreaQuesito> quesitos) throws NegocioException {
		ListaMensagemNegocio listaErro = new ListaMensagemNegocio();
		double somaTotalQuesitos = 0;

		for(FichaAreaQuesito q : quesitos){
			double somaTotalItensQuesitos = 0;
			
			somaTotalQuesitos += q.getPeso();
			
			if(q.getQuesito().isPonderavel() && !q.getQuesito().isPesoAceito(q.getPeso()))
				listaErro.addErro("O peso do quesito " + q.getQuesito().getNome() + " deve está compreendido entre "+ q.getQuesito().getDescricaoPesos());
			
			for(FichaAreaItemQuesito item : q.getItens()){
				somaTotalItensQuesitos += item.getPeso();
				
				if(item.isSelecionado() && item.getItemQuesito().isPonderavel() && !item.getItemQuesito().isPesoAceito(item.getPeso()))
					listaErro.addErro("O peso do item " + item.getItemQuesito().getNome() + " do quesito " + q.getQuesito().getNome() + " deve está compreendido entre "+ item.getItemQuesito().getDescricaoPesos());
			}
			
			if(somaTotalItensQuesitos != 100 && q.getQuesito().isPonderavel())
				listaErro.addErro("A soma dos itens do quesito "+ q.getQuesito().getNome() +" deve ser igual a 100.");
		}
		
		//Removido a pedido da DAV, pois não está conseguindo atribuir pesos a a itens não ponderaveis. É necessário depois melhorar este aspecto.
//		if(somaTotalQuesitos != 100)
//			listaErro.addErro("A soma dos quesitos deve ser igual a 100.");

		
		if(!listaErro.isEmpty())
			throw new NegocioException(listaErro);
	}

	/**
	 * Método responsável por exportar os quesitos para outras áreas
	 * 
	 * @param quesitosAreaToExport 
	 * @param areas
	 * @param fichaAreaToExport
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void aproveitarPesos(List<FichaAreaAvaliacao> fichaAreas, List<FichaAreaQuesito> quesitosAreaToExport, FichaAreaAvaliacao fichaAreaToExport) throws NegocioException, DAOException {
		
		List<QuesitoFichaAvaliacao> quesitosBanco = getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(fichaAreaToExport.getFicha().getId());
		
		//Pego os IDs das fichaArea que foram selecionadas para receber os pesos
		List<Long> idsFichaArea = new ArrayList<Long>();
		for(FichaAreaAvaliacao faa : fichaAreas)
			if(faa.isSelecionada() && faa.getId() > 0)
				idsFichaArea.add(faa.getId());
		
		//Recupero os FichaAreaQuesito para as FichaArea selecionadas
		HashMap<Long, HashMap<Long, List<FichaAreaQuesito>>> hashFichaAreaQuesitos = null;
		if(!idsFichaArea.isEmpty())
			hashFichaAreaQuesitos = getDao(FichaAreaQuesitoDao.class).findByFichaAvaliacao(idsFichaArea, fichaAreaToExport.getFicha().getId());
		
		boolean firstTime = true;
		for(FichaAreaAvaliacao faa : fichaAreas){

			if(faa.isSelecionada()){
				faa.setFicha(fichaAreaToExport.getFicha());
				
				List<FichaAreaQuesito> quesitosArea = new ArrayList<FichaAreaQuesito>();
				inicializaQuesitosArea(quesitosArea, quesitosBanco, fichaAreaToExport.getFicha());
				
				//Caso haja questitos já cadastrados para a fichaArea, recuperam-se eles.
				if(hashFichaAreaQuesitos != null)
					if(hashFichaAreaQuesitos.containsKey(faa.getId()) && hashFichaAreaQuesitos.get(faa.getId()).containsKey(fichaAreaToExport.getFicha().getId()))
						recuperaQuesitosExistentes(quesitosArea, hashFichaAreaQuesitos.get(faa.getId()).get(fichaAreaToExport.getFicha().getId()), faa);
				
				atribuirNovosPesos(quesitosArea, quesitosAreaToExport);
				
				cadastrar(faa, quesitosArea, firstTime);
				firstTime = false;
			}
		}
	}
	
	/**
	 * Responsável por atribuir os novos pesos aos quesitos e items
	 * 
	 * @param quesitosArea
	 * @param quesitosAreaToExport
	 */
	private void atribuirNovosPesos(List<FichaAreaQuesito> quesitosArea, List<FichaAreaQuesito> quesitosAreaToExport) {
		
		for(FichaAreaQuesito faq : quesitosArea){
			for(FichaAreaQuesito faqToExport : quesitosAreaToExport){
				if(faq.getQuesito().equals(faqToExport.getQuesito())){
					faq.setPeso(faqToExport.getPeso());
				
				
					for(FichaAreaItemQuesito faiq : faq.getItens()){
						for(FichaAreaItemQuesito faiqToExport : faqToExport.getItens()){
							if(faiqToExport.isSelecionado() && faiq.getItemQuesito().equals(faiqToExport.getItemQuesito())){
								faiq.setSelecionado(true);
								faiq.setPeso(faiqToExport.getPeso());
								break;
							}
						}
					}
					
					break;
				}
			}
		}
	}

	/**
	 * Inicialia os quesitos área para atribuição dos pesos
	 * 
	 * @param quesitosArea
	 * @param quesitos
	 * @param ficha
	 */
	private void inicializaQuesitosArea(List<FichaAreaQuesito> quesitosArea, List<QuesitoFichaAvaliacao> quesitos, FichaAvaliacao ficha){
		
		for(QuesitoFichaAvaliacao quesito : quesitos){
			FichaAreaQuesito areaQuesito = new FichaAreaQuesito();
			areaQuesito.setFicha(ficha);
			areaQuesito.setQuesito(quesito);
			areaQuesito.setItens(new ArrayList<FichaAreaItemQuesito>());
			
			for(ItemQuesitoFichaAvaliacao item : quesito.getItens()){
				FichaAreaItemQuesito areaItemQuesito = new FichaAreaItemQuesito();
				areaItemQuesito.setQuesito(quesito);
				areaItemQuesito.setItemQuesito(item);
				areaItemQuesito.setFichaAreaQuesito(areaQuesito);
				
				areaQuesito.getItens().add(areaItemQuesito);
			}
			
			quesitosArea.add(areaQuesito);
		}
	}
	
	/**
	 * Responsável por recuperar os quesitos existentes para a fichaArea e a ficha
	 * 
	 * @param quesitosArea
	 * @param fichaAreaQuesitos
	 * @param fichaArea
	 */
	private void recuperaQuesitosExistentes(List<FichaAreaQuesito> quesitosArea, List<FichaAreaQuesito> fichaAreaQuesitos, FichaAreaAvaliacao fichaArea){
		
		for(FichaAreaQuesito areaQuesito : quesitosArea){
			for(FichaAreaQuesito areaQuesitoBanco : fichaAreaQuesitos){
				if(areaQuesito.getQuesito().getNome().equals(areaQuesitoBanco.getQuesito().getNome())){
					
					int j = 0;
					for(FichaAreaItemQuesito areaItem : areaQuesito.getItens()){
						for(FichaAreaItemQuesito areaItemBanco : areaQuesitoBanco.getItens()){
							if(areaItem.getItemQuesito().getNome().equals(areaItemBanco.getItemQuesito().getNome())){
								areaItemBanco.setItemQuesito(areaItem.getItemQuesito());
								areaQuesito.getItens().set(j, areaItemBanco);
								break;
							}
						}
						j++;
					}
					
					areaQuesito.setId(areaQuesitoBanco.getId());
					areaQuesito.setPeso(areaQuesitoBanco.getPeso());
					areaQuesito.setFichaArea(areaQuesitoBanco.getFichaArea());
					
					break;
				}
			}
		}
	}

}