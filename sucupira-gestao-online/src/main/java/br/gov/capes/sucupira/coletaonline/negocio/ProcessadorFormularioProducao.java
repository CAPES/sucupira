package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducaoArea;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.validador.FormularioProducaoValidador;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve o Formulário de Produção
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorFormularioProducao extends ProcessadorSucupira{
	
	/** Responsável por realizar as consultas referentes ao Formulário de Produção */
	@Inject
	private FormularioProducaoDao dao;	
	
	@Inject
	private FormularioProducaoValidador validador;
	
	/**
	 * Responsável por cadastrar um {@link FormularioProducao}
	 * 
	 * @param formulario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(FormularioProducao formulario) throws NegocioException, DAOException{
		validador.valida(formulario);
		
		formulario.setNome(formulario.getNome().trim().toUpperCase());
		formulario.setDataInicio(new Date());
		formulario.setDataFim(null);
		
		save(formulario);

		Map<String, String> itensCondicionais = new HashMap<>();
		
		for(ItemFormularioProducao i : formulario.getItens()) {
			i.setId(0);
			i.setFormulario(formulario);
			i.setAtivo(true);
			i.setDataExclusao(null);
			
			if(i.getItemCondicional() != null) {
				itensCondicionais.put(i.getLabel(), i.getItemCondicional().getLabel());
				i.setItemCondicional(null);
			}
			
			save(i);
		}

		for(Entry<String, String> par : itensCondicionais.entrySet()) {
			ItemFormularioProducao itemPai = null;
			long idFilho= 0;
			
			for(ItemFormularioProducao i : formulario.getItens()) {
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
		
		atualizarAreas(formulario);
		
	}
	
	/**
	 * Responsável por atualizar as informações de um {@link FormularioProducao}
	 * 
	 * @param formulario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterar(FormularioProducao formulario) throws NegocioException, DAOException{
		validador.valida(formulario);
		
		if(formulario.getItensRemovidos() != null)
			for(ItemFormularioProducao item : formulario.getItensRemovidos()) {
				item.setAtivo(false);
				item.setDataExclusao(new Date());
				update(item);
			}
		
		Map<String, String> itensCondicionais = new HashMap<>();
		
		for(ItemFormularioProducao i : formulario.getItens()) {
			i.setFormulario(formulario);
			i.setAtivo(true);
			i.setDataExclusao(null);
			
			if(i.getItemCondicional() != null) {
				itensCondicionais.put(i.getLabel(), i.getItemCondicional().getLabel());
				i.setItemCondicional(null);
			}
			
			save(i);
		}

		for(Entry<String, String> par : itensCondicionais.entrySet()) {
			ItemFormularioProducao itemPai = null;
			long idFilho= 0;
			
			for(ItemFormularioProducao i : formulario.getItens()) {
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
		
		atualizarAreas(formulario);
		dao.clearSession();
				
		formulario.setNome(formulario.getNome().toUpperCase());
		update(formulario);
	}
	
	private void atualizarAreas(FormularioProducao formulario) throws DAOException {
		
		List<FormularioProducaoArea> areasBanco = formulario.getId() > 0 ? dao.findByField(FormularioProducaoArea.class, "formulario.id", formulario.getId()) : new ArrayList();
		
		List<FormularioProducaoArea> areasAdicionadas = new ArrayList<>();
		List<FormularioProducaoArea> areasRemovidas = new ArrayList<>();
		
		// Verifica quais áreas serão adicionadas
		if (ValidatorUtil.isNotEmpty(formulario.getAreas())) {
			
			for (AreaAvaliacao area : formulario.getAreas()) {
				boolean adicionar = true;
				
				if (ValidatorUtil.isNotEmpty(areasBanco)) {
					for (FormularioProducaoArea areaBanco : areasBanco) {
						
						if (areaBanco.getArea().getId() == area.getId())
							adicionar = false;
						
					}
				}
				
				if (adicionar)
					areasAdicionadas.add(new FormularioProducaoArea(formulario, area));
			}
		}
		
		// Verifica quais áreas serão removidas
		if (ValidatorUtil.isNotEmpty(areasBanco)) {
			for (FormularioProducaoArea areaBanco : areasBanco) {
				
				boolean remover = true;
				
				if (ValidatorUtil.isNotEmpty(formulario.getAreas())) {
					for (AreaAvaliacao area : formulario.getAreas()) {
						if (area.getId() == areaBanco.getArea().getId())
							remover = false;
					}
				}
				
				if (remover)
					areasRemovidas.add(areaBanco);
				
			}
		}
		
		if (ValidatorUtil.isNotEmpty(areasAdicionadas))
			save(areasAdicionadas);
		
		if (ValidatorUtil.isNotEmpty(areasRemovidas))
			remove(areasRemovidas);
		
	}
	
	/**
	 * Ativa ou desativa um {@link FormularioProducao}
	 * 
	 * @param formulario
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void ativarDesativar(FormularioProducao formulario) throws DAOException, NegocioException{
		validador.valida(formulario);
		
		if (formulario.isAtivo())
			formulario.setDataFim(new Date());
		else
			formulario.setDataFim(null);
		
		update(formulario);
	}
	
}
