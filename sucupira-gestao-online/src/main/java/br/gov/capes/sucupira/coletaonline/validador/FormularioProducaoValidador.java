package br.gov.capes.sucupira.coletaonline.validador;

import java.io.Serializable;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * Classe responsável por centralizar as validações sobre formulário de produção intelectual.
 * @author taeko
 *
 */
@Named
public class FormularioProducaoValidador implements Serializable{

	private static final long serialVersionUID = 7048667767807019524L;

	/**
	 * Mensagens de négocio associadas ao caso de uso Manutenção de Formulário de Produção Intelectual
	 * @author taeko
	 *
	 */
	public enum MensagemNegocioFormulario{
		/**Formulário de produção intelectual não informado.*/
		MSG001("Formulário de produção intelectual não informado."),
		/**Dados obrigátorios do formulário não preenchidos.*/
		MSG002("Dados obrigátorios do formulário não preenchidos."),
		/**{@code String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Formulário de Produção", 255)} */
		MSG003(String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Formulário de Produção", 255)),
		/**É necessário informar pelo menos um item para o formulário de produção intelectual.*/
		MSG004("É necessário informar pelo menos um item para o formulário de produção intelectual."),
		/**Já existe um formulário de produção ativo para o mesmo tipo e subtipo sem área.*/
		MSG005("Já existe um formulário de produção ativo para o mesmo tipo e subtipo sem área de avaliação."),
		/**Já existe um formulário de produção ativo para o mesmo tipo, subtipo e área.*/
		MSG006("Já existe um formulário de produção ativo para o mesmo tipo, subtipo e uma ou mais área(s) selecionada(s).");
		
		private String texto;
		
		private MensagemNegocioFormulario(String texto) {
			this.texto = texto;
		}
		
		@Override
		public String toString() {
			return texto;
		}
	}
	
	/**
	 * Mensagens de négocio associadas aos itens de formulário do caso de uso Manutenção de Formulário de Produção Intelectual
	 * @author taeko
	 *
	 */
	public enum MensagemNegocioItemFormulario{
		
		/**Algum(ns) dado(s) obrigatório(s) do(s) item(ns) do formulário de produção não foi(ram) preenchido(s).*/
		MSG001("Algum(ns) dado(s) obrigatório(s) do(s) item(ns) do formulário de produção não foi(ram) preenchido(s)."),
		/**{@code String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Descrição do Item (%s)", 80)}*/
		MSG002(String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Descrição do Item (%s)", 80)),
		/**{@code String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Texto de Ajuda (%s)", 1000)}*/
		MSG003(String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Texto de Ajuda (%s)", 1000)),
		/**{@code String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Máscara (%s)", 100)}*/
		MSG004(String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Máscara (%s)", 100)),
		/**Os itens '%s' e '%s' apresentam o mesmo número de ordem no formulário de produção.*/
		MSG005("Os itens '%s' e '%s' apresentam o mesmo número de ordem no formulário de produção."),
		/**Os itens da posição '%d' e '%d' apresentam o mesmo nome no formulário de produção.*/
		MSG006("Os itens da posição '%d' e '%d' apresentam o mesmo nome no formulário de produção."),
		/**O tamanha do campo '%s' não pode ser alterado para um valor inferior ao atual (%d caracteres).*/
		MSG007("O tamanha do campo '%s' não pode ser alterado para um valor inferior ao atual (%d caracteres)."),
		/**O item '%s' apresenta número de ordem zero.*/
		MSG008("O item '%s' apresenta número de ordem zero."),
		/**Ocorreu um erro ao resgatar os dados do item '%s'.*/
		MSG009("Ocorreu um erro ao resgatar os dados do item '%s'."),
		/**Somente é permitido um item do tipo "Upload" marcado com a opção "Representa a própria produção"*/
		MSG010("Somente é permitido um item do tipo \"Upload\" marcado com a opção \"Representa a própria produção\".");
		
		private String texto;
		
		private MensagemNegocioItemFormulario(String texto) {
			this.texto = texto;
		}
		
		@Override
		public String toString() {
			return texto;
		}
	}
	
	@Inject
	@Named
	private GenericDao genericDao;
	
	@Inject
	private FormularioProducaoDao dao;
	
	/**
	 * Responsável pela validação das regras de négocio associadas ao cadastro/alteração no caso de uso Manutenção de Formulário de Produção Intelectual.
	 * 
	 * @param obj : {@link FormularioProducao} alvo do cadastro/alteração.
	 * @throws NegocioException
	 */
	public void valida(FormularioProducao obj) throws NegocioException {
		ListaMensagemNegocio dados = validaDadosObrigatorios(obj);
		
		if (!dados.isEmpty())
			throw new NegocioException(dados);
		
		ListaMensagemNegocio erros = validaTipoSubtipoFormulario(obj);
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		validaItensFormulario(obj);
	}
	
	/**
	 * Verifica se os campos obrigatórios do {@link FormularioProducao} foram preenchidos
	 * 
	 * @param obj : {@link FormularioProducao} alvo do cadastro/alteração.
	 * @return {@link ListaMensagemNegocio} contendo as mensagens de négocios que o formulário violou.
	 */
	private ListaMensagemNegocio validaDadosObrigatorios(FormularioProducao obj){
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (obj == null){
			lista.addErro(MensagemNegocioFormulario.MSG001.toString());
			return lista;
		}
		
		if (ValidatorUtil.isEmpty(obj.getNome())
				|| ValidatorUtil.isEmpty(obj.getAnoReferencia())
				|| ValidatorUtil.isEmpty(obj.getTipo())
				|| ValidatorUtil.isEmpty(obj.getSubtipo())) {
			lista.addErro(MensagemNegocioFormulario.MSG002.toString());
			return lista;
		}
		
		if (StringUtil.isUltrapassaLimiteCaracteres(obj.getNome(), 255))
			lista.addErro(MensagemNegocioFormulario.MSG003.toString());
		
		if(ValidatorUtil.isEmpty(obj.getItens()))
			lista.addErro(MensagemNegocioFormulario.MSG004.toString());
		
		return lista;
	}
	
	/**
	 * Verifica a existência de {@link FormularioProducao} ativos com o mesmo {@link TipoProducao} e {@link SubtipoProducao}
	 * 
	 * @param obj : {@link FormularioProducao} alvo do cadastro/alteração.
	 * @return {@link ListaMensagemNegocio} contendo as mensagens de négocios que o formulário violou.
	 */
	private ListaMensagemNegocio validaTipoSubtipoFormulario(FormularioProducao obj) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(dao.existeFormularioProducaoAreas(obj.getSubtipo().getId(), obj.getTipo().getId(), obj.getId(), obj.getAnoReferencia(), obj.getAreas()))
			if (ValidatorUtil.isNotEmpty(obj.getAreas()))
				lista.addErro(MensagemNegocioFormulario.MSG006.toString());
			else
				lista.addErro(MensagemNegocioFormulario.MSG005.toString());
		
		
		return lista;
	}
	
	/**
	 * Responsável pela validação das regras de négocio associadas a cadastro/alteração de todos os {@link ItemFormularioProducao} em {@link FormularioProducao} 
	 * no caso de uso Manutenção de Formulário de Produção Intelectual.
	 * 
	 * @param obj : {@link FormularioProducao} alvo do cadastro/alteração contendo os itens.
	 * @return {@link ListaMensagemNegocio} contendo as mensagens de négocios que os {@link ItemFormularioProducao} violou.
	 */
	private ListaMensagemNegocio validaItens(FormularioProducao obj) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		List<ItemFormularioProducao> itensDB = genericDao.findByFields(ItemFormularioProducao.class, new String[] {"formulario.id","ativo"}, new Object[] {obj.getId(),Boolean.TRUE});
		
		for (ItemFormularioProducao item : obj.getItens()) {
		
			if (!validaDadosObrigatoriosItem(item).isEmpty()) {
				lista.addAll(validaDadosObrigatoriosItem(item));
				continue;
			}
			
			lista.addAll(validaLimiteCaracteresCamposItem(item));
			
			lista.addAll(validaDuplicidadesItem(item, obj.getItens()));
			
			if (obj.getId() > 0)
				lista.addAll(validaMultiplosCampoQuantidadeCaracterItem(item,itensDB));
			
		}
		
		if (ValidatorUtil.isNotEmpty(itensDB))
			for (ItemFormularioProducao i : itensDB) {
				genericDao.detach(i);
				genericDao.detach(i.getFormulario());
			}
		
		return lista;
	}
	
	/**
	 * Responsável pela validação das regras de négocio associadas a cadastro/alteração de todos os {@link ItemFormularioProducao} em {@link FormularioProducao} 
	 * no caso de uso Manutenção de Formulário de Produção Intelectual.
	 * 
	 * @param obj : {@link FormularioProducao} alvo do cadastro/alteração contendo os itens.
	 * @throws NegocioException
	 */
	public void validaItensFormulario(FormularioProducao obj) throws NegocioException{
		ListaMensagemNegocio lista = validaItens(obj);
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	/**
	 * Responsável pela validação das regras de négocio associadas a cadastro/alteração de um {@link ItemFormularioProducao} em {@link FormularioProducao} 
	 * no caso de uso Manutenção de Formulário de Produção Intelectual.
	 * 
	 * @param item : {@link ItemFormularioProducao} alvo do cadastro/alteração.
	 * @param itens : Demais {@link ItemFormularioProducao} do {@link FormularioProducao}
	 * @return
	 * @throws NegocioException
	 */
	public void validaItem(ItemFormularioProducao item, List<ItemFormularioProducao> itens) throws NegocioException{
		
		ListaMensagemNegocio lista = validaDadosObrigatoriosItem(item);
		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
		lista.addAll(validaLimiteCaracteresCamposItem(item));
		
		lista.addAll(validaDuplicidadesItem(item, itens));
		
		lista.addAll(validaUnicidadeDeItemUploadProducao(item, itens));
		
		lista.addAll(validaIndividualCampoQuantidadeCaracterItem(item));
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}

	private ListaMensagemNegocio validaMultiplosCampoQuantidadeCaracterItem(ItemFormularioProducao item, List<ItemFormularioProducao> itensDB) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		ItemFormularioProducao itemForm = null;
		if(item.getId() > 0){
			
			if (itensDB != null) {
				for (ItemFormularioProducao itemDB : itensDB) {
					if (itemDB.equals(item)) {
						itemForm = itemDB;
						break;
					}
				}
			}
			
			if (itemForm == null) {
				lista.addErro(String.format(MensagemNegocioItemFormulario.MSG009.toString(), item.getLabel()));
				return lista;
			}
			if(itemForm.getQtCaracter() > item.getQtCaracter() && dao.isItemDeFormularioDeProducaoUtilizado(item.getId()))
				lista.addErro(MensagemNegocioItemFormulario.MSG007.toString(),item.getLabel(),itemForm.getQtCaracter());
		}
		
		return lista;
	}
	
	private ListaMensagemNegocio validaIndividualCampoQuantidadeCaracterItem(ItemFormularioProducao item) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		if(item.getId() > 0){
			
			ItemFormularioProducao itemForm = genericDao.findByPrimaryKey(item);
			if (itemForm == null) {
				lista.addErro(MensagemNegocioItemFormulario.MSG009.toString(), item.getLabel());
				return lista;
			}
			
			if(itemForm.getQtCaracter() > item.getQtCaracter() && dao.isItemDeFormularioDeProducaoUtilizado(item.getId()))
				lista.addErro(MensagemNegocioItemFormulario.MSG007.toString(),item.getLabel(),itemForm.getQtCaracter());
		}
		
		return lista;
	}

	private ListaMensagemNegocio validaDuplicidadesItem(ItemFormularioProducao item, List<ItemFormularioProducao> itens) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isNotEmpty(itens)) {
			for (ItemFormularioProducao i : itens) {
				if (i.getNumeroOrdem() == item.getNumeroOrdem() && i.getId() != item.getId())
					lista.addErro(MensagemNegocioItemFormulario.MSG005.toString(), i.getLabel(), item.getLabel());
				
				if(i.getLabel().equals(item.getLabel()) && i.getNumeroOrdem() != item.getNumeroOrdem())
					lista.addErro(MensagemNegocioItemFormulario.MSG006.toString(), i.getNumeroOrdem(), item.getNumeroOrdem());
			}
		}
		
		return lista;
	}
	
	private ListaMensagemNegocio validaUnicidadeDeItemUploadProducao(ItemFormularioProducao item, List<ItemFormularioProducao> itens) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		if (item.getTipoDado().isUpload() && item.isUploadProducao() && ValidatorUtil.isNotEmpty(itens)) {
			for (ItemFormularioProducao i : itens) {
				if (i.getTipoDado().isUpload() && i.isUploadProducao() && item.getId() != i.getId()) {
					lista.addErro(MensagemNegocioItemFormulario.MSG010.toString(), i.getLabel(), item.getLabel());
					break;
				}
			}
		}
		return lista;
	}

	private ListaMensagemNegocio validaLimiteCaracteresCamposItem(ItemFormularioProducao item) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (StringUtil.isUltrapassaLimiteCaracteres(item.getLabel(), 80))
			lista.addErro(String.format(MensagemNegocioItemFormulario.MSG002.toString(), item.getLabel()));
		
		if (StringUtil.isUltrapassaLimiteCaracteres(item.getTextoAjuda(), 1000))
			lista.addErro(String.format(MensagemNegocioItemFormulario.MSG003.toString(), item.getLabel()));
		
		if (StringUtil.isUltrapassaLimiteCaracteres(item.getMascara(), 100))
			lista.addErro(String.format(MensagemNegocioItemFormulario.MSG004.toString(), item.getLabel()));
		
		return lista;
	}

	private ListaMensagemNegocio validaDadosObrigatoriosItem(ItemFormularioProducao item) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (item == null
				|| ValidatorUtil.isEmpty(item.getTipoDado())
				|| ValidatorUtil.isEmpty(item.getLabel())
				|| (!item.getTipoDado().isUpload() && ValidatorUtil.isEmpty(item.getQtCaracter()))) {
			
			lista.addErro(MensagemNegocioItemFormulario.MSG001.toString());
			return lista;
		}
		
		if((item.getTipoDado().isCombo() || item.getTipoDado().isAutocomplete()) && ValidatorUtil.isEmpty(item.getListaValor()))
			lista.addErro(MensagemNegocioItemFormulario.MSG001.toString());
		
		if (ValidatorUtil.isEmpty(item.getNumeroOrdem()))
			lista.addErro(MensagemNegocioItemFormulario.MSG008.toString(), item.getLabel());
		
		return lista;
	}
	
	/**
	 * Validações de itens a nível de managed bean.
	 * @param item
	 * @param itens
	 * @return
	 * @throws DAOException
	 */
	public ListaMensagens validateItemBean(ItemFormularioProducao item, List<ItemFormularioProducao> itens) throws DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(item.getTipoDado(), "Tipo de Dado", lista);
		
		if(item.getTipoDado().isCombo() || item.getTipoDado().isAutocomplete())
			ValidatorUtil.validateRequired(item.getListaValor(), "Lista de Valores", lista);
		
		ValidatorUtil.validateRequired(item.getLabel(), "Descrição do Item", lista);
		ValidatorUtil.validateMaxCaracteres(item.getLabel(), 80, "Descrição do Item", lista);
		
		ValidatorUtil.validateMaxCaracteres(item.getTextoAjuda(), 1000, "Texto de Ajuda", lista);
		
		ValidatorUtil.validateRequired(item.getQtCaracter(), "Tamanho do Campo", lista);
		
		if(item.getId() > 0){
			if(item.getQtCaracter() != 0){
				ItemFormularioProducao itemForm = genericDao.findByPrimaryKey(ItemFormularioProducao.class, item.getId());
				if(itemForm.getQtCaracter() > item.getQtCaracter())
					lista.addErro("Tamanho do Campo: Não é possível inserir um tamanho de campo menor do que o tamanho de campo atual.");
			}
		}
		
		ValidatorUtil.validateMaxCaracteres(item.getMascara(), 100, "Máscara", lista);
		
		for(ItemFormularioProducao i : itens){
			if(i.getLabel().equals(item.getLabel()) && i.getNumeroOrdem() != item.getNumeroOrdem()){
				lista.addErro("O item informado já foi adicionado ao formulário.");
				break;
			}
		}
		
		return lista;
	}
	
	/**
	 * Validações do formulário a nível de managed bean.
	 * @param item
	 * @param itens
	 * @return
	 * @throws DAOException
	 */
	public ListaMensagens validate(FormularioProducao obj){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Formulário de Produção", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getNome(), 255, "Formulário de Produção", lista);
		
		ValidatorUtil.validateRequired(obj.getTipo(), "Tipo de Produção", lista);
		ValidatorUtil.validateRequired(obj.getSubtipo(), "Subtipo de Produção", lista);
		
		if(ValidatorUtil.isEmpty(obj.getItens()))
			lista.addErro("É necessário informar pelo menos um item para o formulário.");
		
		return lista;
	}
	
}
