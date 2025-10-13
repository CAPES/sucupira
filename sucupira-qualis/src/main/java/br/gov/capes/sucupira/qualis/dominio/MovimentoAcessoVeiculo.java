package br.gov.capes.sucupira.qualis.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class MovimentoAcessoVeiculo extends MovimentoAcesso{
	
	private List<Long> idsVeiculosColeta;
	
	private List<AcessoVeiculoPublicacao> acessosExistentes;
	
	private Map<VeiculoPublicacao, Boolean> checkedPeriodicos;
	
	public MovimentoAcessoVeiculo(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		idsVeiculosColeta = new ArrayList<Long>();
		acessosExistentes = new ArrayList<AcessoVeiculoPublicacao>();
		checkedPeriodicos = new HashMap<VeiculoPublicacao, Boolean>();
		usuario = new UsuarioSucupira();
	}
	
	public boolean isContemAcesso(VeiculoPublicacao v){
		if(ValidatorUtil.isNotEmpty(acessosExistentes)){
			for(AcessoVeiculoPublicacao a : acessosExistentes){
				if(a.getVeiculo().equals(v))
					return true;
			}
		}
		return false;
	}
	
	public Collection<Integer> getAnosEventos(){
		Collection<Integer> anos = new ArrayList<Integer>();
		if(ValidatorUtil.isNotEmpty(evento) && ValidatorUtil.isNotEmpty(evento.getAnosEvento()))
			for(AnoEventoClassificacao a : evento.getAnosEvento())
				anos.add(a.getAno());
		return anos;
	}
	
	public List<VeiculoPublicacao> getVeiculosByCheckedPeriodicos(){
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		if(ValidatorUtil.isNotEmpty(checkedPeriodicos))
			for(VeiculoPublicacao v : checkedPeriodicos.keySet())
				veiculos.add(v);
		return veiculos;
	}
	
	public List<VeiculoPublicacao> getVeiculosByAcessosExistentes(){
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		if(ValidatorUtil.isNotEmpty(acessosExistentes))
			for(AcessoVeiculoPublicacao a : acessosExistentes)
				veiculos.add(a.getVeiculo());
		return veiculos;
	}

	public List<Long> getIdsVeiculosColeta() {
		return idsVeiculosColeta;
	}

	public void setIdsVeiculosColeta(List<Long> idsVeiculosColeta) {
		this.idsVeiculosColeta = idsVeiculosColeta;
	}

	public List<AcessoVeiculoPublicacao> getAcessosExistentes() {
		return acessosExistentes;
	}

	public void setAcessosExistentes(List<AcessoVeiculoPublicacao> acessosExistentes) {
		this.acessosExistentes = acessosExistentes;
	}

	public Map<VeiculoPublicacao, Boolean> getCheckedPeriodicos() {
		return checkedPeriodicos;
	}

	public void setCheckedPeriodicos(Map<VeiculoPublicacao, Boolean> checkedPeriodicos) {
		this.checkedPeriodicos = checkedPeriodicos;
	}
	
}