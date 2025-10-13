package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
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

/**
 * Processador para rotinas com Metadados do Programa
 * 
 * @author Bernardo Souza
 *
 */
@Stateless
public class ProcessadorFormularioMetadadoPrograma extends ProcessadorSucupira {
	
	@Inject
	protected FormularioMetadadoProgramaDao formDao;
	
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
		}else {	
			FormularioMetadadoPrograma target = formDao.findByPrimaryKey(formulario);
			atualizaForm(target, formulario);
			saveOrUpdate(target);
		}		
	}
	private void atualizaForm(FormularioMetadadoPrograma form1, FormularioMetadadoPrograma form2) {
		form1.setId(form2.getId());
		form1.setNome(form2.getNome());
		form1.setAnoBase(form2.getAnoBase());
		form1.setDhCadastro(form2.getDhCadastro());
		form1.setDhExclusao(form2.getDhExclusao());
		form1.setDhUltimaAlteracao(form2.getDhUltimaAlteracao());
		form1.setDsUsuarioUltimaAlteracao(form2.getDsUsuarioUltimaAlteracao());
		form1.setEvento(form2.getEvento());
		form1.setModalidade(form2.getModalidade());
		form1.setMetadados(form2.getMetadados());
		form1.setEmRede(form2.isEmRede());
		form1.setQuadrienal(form2.isQuadrienal());
		form1.setProgramaFormacao(form2.isProgramaFormacao());
		form1.setAvancado(form2.isAvancado());
		form1.setIdPeriodoAvaliacao(form2.isQuadrienal() ? form2.getIdPeriodoAvaliacao() : null);
		form1.setMetadadosRemovidos(form2.getMetadadosRemovidos());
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
		
		// Primeiro remove os metadados excluidos
		if(isNotEmpty(formulario.getMetadadosRemovidos())){
			for(MetadadosPrograma m : formulario.getMetadadosRemovidos()){
				m.setDhFim(dataAtual);
				update(m);
			}
		}
		
		List<MetadadosPrograma> metadadosBD = getGenericDao().findByField(MetadadosPrograma.class, "formulario.id", formulario.getId());
		for (MetadadosPrograma m : formulario.getMetadados()){
			if (metadadosBD.contains(m)){
				MetadadosPrograma mBD = metadadosBD.get(metadadosBD.indexOf(m));
				getGenericDao().detach(mBD);
				if (m.getNrOrdemApresentacao() != mBD.getNrOrdemApresentacao())
					getGenericDao().updateField(MetadadosPrograma.class, m.getId(), "nrOrdemApresentacao", m.getNrOrdemApresentacao());
			}
		}
		
		if(formulario.isAvancado()) {
			
			for(MetadadosPrograma m : formulario.getMetadados()){
				if(m.getItens()!=null) {
					if(isNotEmpty(m.getItensRemovidos())){
						for(ItemFormularioDinamico d : m.getItensRemovidos()){
							d.setDataExclusao(dataAtual);
							update(d);
						}
					}
					
					if(m.getId() == 0){
						m.setFormulario(formulario);
						m.setDhInicio(dataAtual);
					}
					
					save(m);
					
					for(ItemFormularioDinamico d : m.getItens()){
						if(d.getId() == 0){
							d.setMetadado(m);
						}
						//d.setListaValor(null);
						save(d);
					}
				}else {
					m.setDhFim(dataAtual);
					update(m);
				}
			}
		}else {
			//Atualiza os que ficaram
			for(MetadadosPrograma m : formulario.getMetadados()){
				
				if(isNotEmpty(m.getDetalhesRemovidos())){
					for(DetalheMetadadoPrograma d : m.getDetalhesRemovidos()){
						d.setDhFim(dataAtual);
						update(d);
					}
				}
				
				if(m.getId() == 0){
					m.setFormulario(formulario);
					m.setDhInicio(dataAtual);
				}
				
				save(m);
				
				for(DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()){
					if(d.getId() == 0){
						d.setMetadadoPrograma(m);
						d.setDhInicio(dataAtual);
					}
					
					save(d);
				}
			}
		}
		
		List<MetadadosPrograma>  metadados = formulario.getMetadados();
		for (MetadadosPrograma metadado : metadados) {
			Map<String, String> itensCondicionais = new HashMap<>();
			if(isNotEmpty(metadado.getItens())){
				for(ItemFormularioDinamico i : metadado.getItens()) {
					if(i.getItemCondicional() != null) {
						itensCondicionais.put(i.getLabel(), i.getItemCondicional().getLabel());
					}
					if(i.getId()==0)
						save(i);
					else
						update(i);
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
			
		if ( (ValidatorUtil.isEmpty(formulario.getAnoBase()) && ValidatorUtil.isEmpty(formulario.getIdPeriodoAvaliacao())) 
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
				
		List<FormularioMetadadoPrograma> forms = new ArrayList<FormularioMetadadoPrograma>();
		
		if(formulario.getEvento().isColetaInformacao()) {
			if(formulario.isQuadrienal() && formulario.getIdPeriodoAvaliacao()==0) {
				throw new NegocioException("Selecione um período de avaliação.");
			}
			
			if(formulario.getId() == 0) {
				if(!formulario.isQuadrienal()) {
					forms = formDao.findGeral(formulario.getAnoBase(), formulario.getEvento().getId(), 
							true, (formulario.getModalidade() != null) ? formulario.getModalidade().getId() : null, true, 
									formulario.isEmRede(), true, formulario.isProgramaFormacao(), null);
				}else {
					forms = formDao.findByPeriodo(formulario);
				}
				
				if(ValidatorUtil.isNotEmpty(forms))
					throw new NegocioException("Já existe um formulário cadastrado com os mesmo dados.");			
			}	
		}else {
			forms = formDao.findGeral(formulario.getAnoBase(), formulario.getEvento().getId(), 
					true, (formulario.getModalidade() != null) ? formulario.getModalidade().getId() : null, true, 
							formulario.isEmRede(), true, formulario.isProgramaFormacao(), null);
			
			for(FormularioMetadadoPrograma f : forms){
				if(f.getId() != formulario.getId())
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
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(formulario.getMetadados()))
			throw new NegocioException("É necessário que haja pelo menos um quesito adicionado ao formulário.");
		
		if (formulario.getEvento().isAnaliseMerito() && formulario.getMetadados().size() > 1)
			throw new NegocioException("Formulário para evento de ANÁLISE DE MÉRITO não podem ser cadastrados com mais de um quesito.");
		
		/** Valida quesitos ({@link MetadadosPrograma}) e itens ({@link DetalheMetadadoPrograma}) do formulário **/
		HashSet<Long> nrOrdemMetadado = new HashSet<Long>();
		HashSet<Long> nrOrdemMetadadoDinamico = new HashSet<Long>();
		
		for(MetadadosPrograma m : formulario.getMetadados()){
			
			if (ValidatorUtil.isEmpty(m.getNmItemPropostaPrograma()) || ValidatorUtil.isEmpty(m.getNrOrdemApresentacao()))
				throw new NegocioException("Os dados obrigatórios de quesitos não foram preenchidos.");
			
			if(!formulario.isAvancado() && !nrOrdemMetadado.add(m.getNrOrdemApresentacao()) )
				throw new NegocioException("O formulário possui mais de um quesito com mesmo número de ordem.");
			
			if(formulario.isAvancado() && !nrOrdemMetadadoDinamico.add(m.getNrOrdemApresentacao()))
				throw new NegocioException("O formulário possui mais de um quesito com mesmo número de ordem.");
		
			if(!formulario.isAvancado()) 
				lista = validateMetadados(m);
			else {
				if (ValidatorUtil.isEmpty(m.getItens())) m.setItens(getDao(FormularioDinamicoProgramaDao.class).findItens(m.getId()));
				
				lista = validateItensDinamicos(m);
			}
		}
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	public ListaMensagemNegocio validateItensDinamicos(MetadadosPrograma m) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
				
		if (!ValidatorUtil.isEmpty(m.getItens())) {
			HashSet<Long> nrOrdemItem = new HashSet<Long>();
			HashSet<String> nmItem = new HashSet<String>();
			for(ItemFormularioDinamico item : m.getItens()){
				if (ValidatorUtil.isEmpty(item.getLabel()) 
						//|| !ValidatorUtil.validateMaxCaracteres(d.getNmDetalheMetadadoPrograma(), 1000, "", new ListaMensagens())
						|| ValidatorUtil.isEmpty(item.getQtCaracter()) 
						|| ValidatorUtil.isEmpty(item.getTipoDado())
						|| ValidatorUtil.isEmpty(item.getNumeroOrdem())){
					lista.addErro("Dados obrigatórios de algum(ns) item(ns) do quesito "+m.getNmItemPropostaPrograma()+" não foram preenchidos.");
					break;
				} else {
					if (!ValidatorUtil.isEmpty(item.getItemCondicional()) && ValidatorUtil.isEmpty(item.getLabel())){
						lista.addErro("Dados obrigatórios de algum(ns) item(ns) do quesito "+m.getNmItemPropostaPrograma()+" não foram preenchidos.");
						break;
					}
				}
				
				if(!nrOrdemItem.add(item.getNumeroOrdem())){
					lista.addErro("O quesito "+m.getNmItemPropostaPrograma()+" possui mais de um item com mesmo número de ordem.");
					break;
				}
				
				if(!nmItem.add(item.getLabel())){
					lista.addErro("Existem itens no quesito "+m.getNmItemPropostaPrograma()+" cadastrado com o mesmo nome.");
					break;
				}
			}
		}else
			lista.addErro("É necessário que o quesito "+m.getNmItemPropostaPrograma()+" tenha pelo menos um item associado.");
		
		return lista;
	}
	/**
	 * @param formulario
	 * @return
	 * @throws NegocioException
	 */
	public ListaMensagemNegocio validateMetadados(MetadadosPrograma m) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (!ValidatorUtil.isEmpty(m.getDetalhesMetadadoPrograma())) {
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
		}else
			lista.addErro("É necessário que o quesito "+m.getNmItemPropostaPrograma()+" tenha pelo menos um item associado.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
		return lista;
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