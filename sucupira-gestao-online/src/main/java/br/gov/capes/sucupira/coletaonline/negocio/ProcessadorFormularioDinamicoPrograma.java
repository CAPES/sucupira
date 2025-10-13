package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioDinamicoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorFormularioDinamicoPrograma extends ProcessadorSucupira {
	
	@Inject
	protected FormularioMetadadoProgramaDao formDao;
	
	@Inject
	private FormularioDinamicoProgramaDao dao;	
	/**
	 * Cadastra o {@link FormularioMetadadoPrograma}
	 * 
	 * @param formulario
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void cadastrar(FormularioMetadadoPrograma formulario) throws DAOException, NegocioException{
		validateFormulario(formulario);
		
		if(formulario.getId() == 0) {
			formulario.setDhCadastro(new Date());
			save(formulario);			
		}else
			update(formulario);
		
		
		List<MetadadosPrograma>  metadados = formulario.getMetadados();
		for (MetadadosPrograma metadado : metadados) {
			Map<String, String> itensCondicionais = new HashMap<>();
			
			for(ItemFormularioDinamico i : metadado.getItens()) {
				i.setId(0);
				i.setMetadado(metadado);
				i.setAtivo(true);
				i.setDataExclusao(null);
				
				if(i.getItemCondicional() != null) {
					itensCondicionais.put(i.getLabel(), i.getItemCondicional().getLabel());
					i.setItemCondicional(null);
				}
				
				save(i);
			}
			
			for(Entry<String, String> par : itensCondicionais.entrySet()) {
				ItemFormularioDinamico itemPai = null;
				long idFilho= 0;
				
				for(ItemFormularioDinamico i : metadado.getItens()) {
					if(i.getLabel().equals(par.getKey())) {
						itemPai = i;					
					} else if(i.getLabel().equals(par.getValue())) {
						idFilho = i.getId();
					}
				}
				
				if(itemPai != null) {
					itemPai.setIdItemCondicional(idFilho);
					save(itemPai);
				}
			}
			
		}
		
		
	}
	
	/**
	 * Responsável por atualizar as informações de um {@link FormularioMetadadoDinamico}
	 * 
	 * @param formulario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterar(FormularioMetadadoPrograma formulario) throws NegocioException, DAOException{
		for (MetadadosPrograma metadado : formulario.getMetadados()) {
			if(metadado.getItensRemovidos() != null)
				for(ItemFormularioDinamico item : metadado.getItensRemovidos()) {
					item.setAtivo(false);
					item.setDataExclusao(new Date());
					update(item);
				}			
		}
		
		if(formulario.isAvancado()) {
			preparaFormAvancado(formulario);
		}
		
		//atualizarAreas(formulario);
		dao.clearSession();
				
		formulario.setNome(formulario.getNome().toUpperCase());
		update(formulario);
	}
	private void preparaFormAvancado(FormularioMetadadoPrograma formulario) throws DAOException {
		Map<String, String> itensCondicionais = new HashMap<>();
		for(MetadadosPrograma metadado : formulario.getMetadados()) {
			for (ItemFormularioDinamico item : metadado.getItens()) {
				item.setId(0);
				item.setMetadado(metadado);
				item.setAtivo(true);
				item.setDataExclusao(null);
				
				if(item.getItemCondicional() != null) {
					itensCondicionais.put(item.getLabel(), item.getItemCondicional().getLabel());
					item.setItemCondicional(null);
				}
				
			}
			save(metadado);
		}
		for(MetadadosPrograma metadado : formulario.getMetadados()) {
			for(Entry<String, String> par : itensCondicionais.entrySet()) {
				ItemFormularioDinamico itemPai = null;
				long idFilho= 0;
				
				for(ItemFormularioDinamico i : metadado.getItens()) {
					if(i.getLabel().equals(par.getKey())) {
						itemPai = i;					
					} else if(i.getLabel().equals(par.getValue())) {
						idFilho = i.getId();
					}
				}
				
				if(itemPai != null) {
					itemPai.setIdItemCondicional(idFilho);
					save(itemPai);
				}
			}
		}
		
	}

	/**
	 * Responsável por cadastrar/atualizar a lista de {@link MetadadosPrograma} e {@link DetalheMetadadoPrograma}
	 * @param formulario
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void saveMetadados(FormularioMetadadoPrograma formulario) throws DAOException, NegocioException {
		
		cadastrar(formulario);
		
		validateMetadado(formulario);
		
		Date dataAtual = new Date();
		
	}
	
	/**
	 * Valida os dados do {@link FormularioMetadadoPrograma} a ser cadastrado
	 * 
	 * @param metadado
	 * @throws NegocioException 
	 * @throws Exception
	 */
	public void validateFormulario(FormularioMetadadoPrograma formulario) throws NegocioException {
		if (formulario == null)
			throw new NegocioException("O formulário não foi preenchido.");
			
		if (ValidatorUtil.isEmpty(formulario.getAnoBase()) 
				|| ValidatorUtil.isEmpty(formulario.getNome()) 
				|| ValidatorUtil.isEmpty(formulario.getEvento()))
			throw new NegocioException("Alguns dados do formulário não foram preenchidos.");
		
		if (formulario.getEvento().isColetaInformacao()){
			if (ValidatorUtil.isEmpty(formulario.getModalidade()))
				throw new NegocioException("Alguns dados do formulário não foram preenchidos.");
			
		} else {
			NegocioException e = new NegocioException();
			e.setListaMensagens(new ListaMensagemNegocio());
			
			if (formulario.getAnoBase() != FormularioMetadadoPrograma.TODOS_ANOS)
				e.getListaMensagens().addErro("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados com ano base especificado.");
			
			if (formulario.getModalidade() != null)
				e.getListaMensagens().addErro("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados associados a uma modalidade.");
			
			if (formulario.isEmRede())
				e.getListaMensagens().addErro("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados para associação com programas EM REDE.");
		
			if (formulario.isProgramaFormacao())
				e.getListaMensagens().addErro("Formulário para eventos de PROPOSTA DE CURSOS NOVOS e ANÁLISE DE MÉRITO não podem ser cadastrados/alterados para associação com programas de formação para professores (PROFS).");
			
			if (!e.getListaMensagens().isEmpty())
				throw e;
		}	
		
		if (formulario.isProgramaFormacao() && (!formulario.getModalidade().isProfissional() || !formulario.isEmRede() || !formulario.getEvento().isColetaInformacao())){
			throw new NegocioException("Formulários para programas de formação para professores (PROFs) só podem ser cadastrados/alterados se forem do evento COLETA DE DADOS, para programas em rede e modalidade PROFISSIONAL.");
		}
		
		List<FormularioMetadadoPrograma> forms = formDao.findGeral(formulario.getAnoBase(), formulario.getEvento().getId(), 
				true, (formulario.getModalidade() != null) ? formulario.getModalidade().getId() : null, true, 
						formulario.isEmRede(), true, formulario.isProgramaFormacao(), null);
		
		for(FormularioMetadadoPrograma f : forms){
			if(f.getId() != formulario.getId()) {
				if(f.getEvento().getId() == f.getEvento().getId())  
					throw new NegocioException("Já existe um formulário cadastrado com os mesmo dados.");
			}
		}
	}
	
	/**
	 * Valida os dados do {@link FormularioMetadadoPrograma} a ser cadastrado
	 * 
	 * @param metadado
	 * @throws NegocioException 
	 * @throws Exception
	 */
	public void validateMetadado(FormularioMetadadoPrograma formulario) throws NegocioException {
		validateFormulario(formulario);
		
		if (ValidatorUtil.isEmpty(formulario.getMetadados()))
			throw new NegocioException("É necessário que haja pelo menos um quesito adicionado ao formulário.");
		
		if (formulario.getEvento().isAnaliseMerito() && formulario.getMetadados().size() > 1)
			throw new NegocioException("Formulário para evento de ANÁLISE DE MÉRITO não podem ser cadastrados com mais de um quesito.");
		
		/** Valida quesitos ({@link MetadadosPrograma}) e itens ({@link DetalheMetadadoPrograma}) do formulário **/
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		HashSet<Long> nrOrdemMetadado = new HashSet<Long>();
		for(MetadadosPrograma m : formulario.getMetadados()){
			
			if (ValidatorUtil.isEmpty(m.getNmItemPropostaPrograma()) || ValidatorUtil.isEmpty(m.getNrOrdemApresentacao()))
				throw new NegocioException("Os dados obrigatórios de quesitos não foram preenchidos.");
			
			if(!nrOrdemMetadado.add(m.getNrOrdemApresentacao()))
				throw new NegocioException("O formulário possui mais de um quesito com mesmo número de ordem.");
			
			if (ValidatorUtil.isEmpty(m.getDetalhesMetadadoPrograma()))
				lista.addErro("É necessário que o quesito "+m.getNmItemPropostaPrograma()+" tenha pelo menos um item associado.");
			else{
				HashSet<Long> nrOrdemDetalhe = new HashSet<Long>();
				HashSet<String> nmDetalhe = new HashSet<String>();
				for(DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()){
					
					if (ValidatorUtil.isEmpty(d.getNmDetalheMetadadoPrograma()) 
							|| !ValidatorUtil.validateMaxCaracteres(d.getNmDetalheMetadadoPrograma(), 1000, "", new ListaMensagens())
							|| ValidatorUtil.isEmpty(d.getQtCaracteres()) 
							|| ValidatorUtil.isEmpty(d.getTipoDado())
							|| ValidatorUtil.isEmpty(d.getNrOrdemApresentacao())){
						lista.addErro("Dados obrigatórios de algum(ns) item(ns) do quesito "+m.getNmItemPropostaPrograma()+" não foram preenchidos.");
						break;
					} else {
						if (d.isPossuiInforAdicional() && ValidatorUtil.isEmpty(d.getDescricao())){
							lista.addErro("Dados obrigatórios de algum(ns) item(ns) do quesito "+m.getNmItemPropostaPrograma()+" não foram preenchidos.");
							break;
						}
					}
					
					if(!nrOrdemDetalhe.add(d.getNrOrdemApresentacao())){
						lista.addErro("O quesito "+m.getNmItemPropostaPrograma()+" possui mais de um item com mesmo número de ordem.");
						break;
					}
					
					if(!nmDetalhe.add(d.getNmDetalheMetadadoPrograma())){
						lista.addErro("Existem itens no quesito "+m.getNmItemPropostaPrograma()+" cadastrado com o mesmo nome.");
						break;
					}
				}
			}
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void remover(FormularioMetadadoPrograma formulario) throws DAOException{
		formulario.setDhExclusao(new Date());
		update(formulario);
	}

	public FormularioMetadadoProgramaDao getFormDao() {
		return formDao;
	}

	public void setFormDao(FormularioMetadadoProgramaDao formDao) {
		this.formDao = formDao;
	}
	
}
