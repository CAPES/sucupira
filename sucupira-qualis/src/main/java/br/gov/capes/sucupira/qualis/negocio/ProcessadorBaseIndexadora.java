package br.gov.capes.sucupira.qualis.negocio;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.qualis.dao.BaseIndexadoraDao;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadoraVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por cadastrar/atualizar as bases indexadoras.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorBaseIndexadora extends ProcessadorSucupira{
	
	public void cadastrarBases(List<BaseIndexadora> bases) throws DAOException{
		for(BaseIndexadora base : bases)
			save(base);
	}
	
	public void atualizarBases(List<BaseIndexadora> bases) throws DAOException{
		for(BaseIndexadora base : bases)
			getGenericDao().updateField(BaseIndexadora.class, base.getId(), "valor", base.getValor());
	}
	
	public void atualizaBasesVeiculos(Map<BaseIndexadora, List<VeiculoPublicacao>> mapaBasesVeiculos) throws DAOException{
		if(ValidatorUtil.isNotEmpty(mapaBasesVeiculos)){
			List<Integer> anos = getDao(CalendarioEventoDao.class).getAnosCalendariosQualis();
			
			for(Entry<BaseIndexadora, List<VeiculoPublicacao>> entryBaseVeiculo : mapaBasesVeiculos.entrySet()){
				
				for(Integer ano : anos){
					
					Map<VeiculoPublicacao, BaseIndexadoraVeiculo> mapaBasesVeiculosBanco = getDao(BaseIndexadoraDao.class).findByBaseAno(entryBaseVeiculo.getKey().getId(), ano);
					
					for(VeiculoPublicacao v : entryBaseVeiculo.getValue()){
						if(mapaBasesVeiculosBanco.containsKey(v)){
							if(!mapaBasesVeiculosBanco.get(v).getValorBaseAno().equals(entryBaseVeiculo.getKey().getValor()))
								getGenericDao().updateField(BaseIndexadoraVeiculo.class, mapaBasesVeiculosBanco.get(v).getId(), "valorBaseAno", v.getMapaBasesValor().get(entryBaseVeiculo.getKey().getNome()));
						}
						else{
							BaseIndexadoraVeiculo biv = new BaseIndexadoraVeiculo();
							biv.setBase(entryBaseVeiculo.getKey());
							biv.setVeiculo(v);
							biv.setValorBaseAno(v.getMapaBasesValor().get(entryBaseVeiculo.getKey().getNome()));
							biv.setAno(ano);
							save(biv);
						}
					}
					
				}
				
			}
		}
	}
	
}