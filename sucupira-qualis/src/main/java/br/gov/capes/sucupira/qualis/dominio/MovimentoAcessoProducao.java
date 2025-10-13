package br.gov.capes.sucupira.qualis.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class MovimentoAcessoProducao extends MovimentoAcesso{
	
	private List<AcessoProducao> acessosExistentes;
	
	private List<AddProducao> producoesColeta;
	
	private Map<AddProducao, Boolean> checkedProducoes;
	
	public MovimentoAcessoProducao(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		acessosExistentes = new ArrayList<AcessoProducao>();
		producoesColeta = new ArrayList<AddProducao>();
		checkedProducoes = new HashMap<AddProducao, Boolean>();
		usuario = new UsuarioSucupira();
	}

	public List<AcessoProducao> getAcessosExistentes() {
		return acessosExistentes;
	}

	public void setAcessosExistentes(List<AcessoProducao> acessosExistentes) {
		this.acessosExistentes = acessosExistentes;
	}

	public List<AddProducao> getProducoesColeta() {
		return producoesColeta;
	}

	public void setProducoesColeta(List<AddProducao> producoesColeta) {
		this.producoesColeta = producoesColeta;
	}

	public Map<AddProducao, Boolean> getCheckedProducoes() {
		return checkedProducoes;
	}

	public void setCheckedProducoes(Map<AddProducao, Boolean> checkedProducoes) {
		this.checkedProducoes = checkedProducoes;
	}
	
}