package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemFormularioDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.producao.seletores.SeletorDinamico;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;
import br.gov.capes.sucupira.coletaonline.producao.seletores.validador.DescritorSeletorValidador;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;
/**
 * Responsável por realizar as validações das regras de negócio que envolve o conteúdo 
 * de uma Lista de itens
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorListaValorItem extends ProcessadorSucupira{
	
	/** Responsável pelas consultas referentes a lista de itens */
	@Inject
	private ListaValorItemDao dao; 
	
	@Inject
	private ListaValorItemFormularioDao daoForm; 
	
	@Inject
	private DescritorSeletorValidador validadorSeletor;
	
	/**
	 * Método responsável por salvar os {@link ListaValorItem} em Formulário
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvar(ListaValorItem obj) throws DAOException, NegocioException {
		ListaValorItem fromBanco = dao.findByNome(obj.getNome());
		if(fromBanco != null && fromBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Item de Formulário");
		
		TipoDadoItemFormulario tdif = new TipoDadoItemFormulario();
		tdif.setId(TipoDadoItemFormulario.COMBO);
		
		obj.setTipoDado(tdif);
		obj.setDataInicio(new Date());	
		
		save(obj);
		
		for(ListaValorItemFormulario lvif : obj.getListaValoresItemFormulario()){
			lvif.setListaValorItem(obj);

			lvif.setClasse(null);
			lvif.setDataInicio(new Date());
			
			save(lvif);
		}
	}
	
	public void salvaAutocomplete(ListaValorItem obj, DescritorSeletor seletor) throws DAOException, NegocioException {
		
		validadorSeletor.validaRegrasNegocio(seletor);
		
		try {
			Class classe = Class.forName(seletor.getClasse());
			obj.setNome(classe.getSimpleName());
		} catch (ClassNotFoundException e) {
			throw new NegocioException("Ocorreu um erro ao recuperar os dados da entidade principal.", e);
		}
		
		ListaValorItem fromBanco = dao.findByNome(obj.getNome());
		if(fromBanco != null && fromBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Item de Formulário");
		
		TipoDadoItemFormulario tdif = new TipoDadoItemFormulario();
		tdif.setId(TipoDadoItemFormulario.AUTOCOMPLETE);
		
		obj.setTipoDado(tdif);
		obj.setDataInicio(new Date());	
		
		save(obj);
		
		String descritor = DescritorSeletorHelper.parseDescritorToString(seletor);
		
		List<ListaValorItemFormulario> itens = daoForm.findAtivosByListaValorItem(obj.getId());
		
		ListaValorItemFormulario lvif = new ListaValorItemFormulario();
		if (ValidatorUtil.isNotEmpty(itens))
			lvif = itens.iterator().next();
		
		lvif.setListaValorItem(obj);
		lvif.setValor(descritor);
		lvif.setClasse(SeletorDinamico.class.getName());
		lvif.setDataInicio(new Date());
		
		save(lvif);
	}
	
	/**
	 * Método responsávelo por realizar a alteração de {@link ListaValorItem} em Formulário
	 * 
	 * @param obj
	 * @param itensRemovidos
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterar(ListaValorItem obj, List<ListaValorItemFormulario> itensRemovidos) throws DAOException, NegocioException {
		ListaValorItem fromBanco = dao.findByNome(obj.getNome());
		if(fromBanco != null && fromBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Item de Formulário");
		
		update(obj);
		int i = 0;
		for(ListaValorItemFormulario lvif : obj.getListaValoresItemFormulario()){
			if(lvif.getId() == 0){
				lvif.setListaValorItem(obj);
				lvif.setDataInicio(new Date());
				save(lvif);
			}else 
				update(lvif);
			i++;
		}
		
		for(ListaValorItemFormulario lvif : itensRemovidos){
			lvif.setDataFim(new Date());
			update(lvif);
		}
	}
	
	/**
	 * Método que ativa ou desativa {@link ListaValorItem}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void ativarDesativar(ListaValorItem obj) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isEmpty(obj))
			throw new NegocioException("Não foi possível identificar o item para ativação/desativação.");
		
		ListaValorItem objBD = getGenericDao().findByPrimaryKey(obj);
		
		if (ValidatorUtil.isNotEmpty(objBD.getDataFim()))
			objBD.setDataFim(null);
		else
			objBD.setDataFim(new Date());
		
		update(objBD);
	}
}
