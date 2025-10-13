package br.gov.capes.sucupira.indicadores.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class ProducaoAmbigua implements Comparable<ProducaoAmbigua>{

	private long ordem;
	
	private AddProducao producao;
	
	private ArrayList<AddProducao> prodAmbiguas;
	
	private boolean selecionado;
	
	private long ambiguas;
	
	private boolean verificado;
	
	private HistoricoGlosaProducao historico;
	
	public ProducaoAmbigua(){
		init();
	}
	
	public ProducaoAmbigua(AddProducao p){
		init();
		setProducao(p);
		setSelecionado(false);		
	}
	
	public void init(){
		ordem = 0L;
		producao = new AddProducao();
		prodAmbiguas = new ArrayList<AddProducao>();
		selecionado = false;
		ambiguas = 0L;
		verificado = false;
		historico = new HistoricoGlosaProducao();
		
	}
	
	public List<Long> getIdsProducoes(){
		if(ValidatorUtil.isNotEmpty(prodAmbiguas))
			return SucupiraUtil.getIdsObjetos(prodAmbiguas);
		else{
			List<Long> id = new ArrayList<Long>();
			id.add(producao.getId());
			return id;			
		}
	}
	
	public int compareTo(ProducaoAmbigua outro){
		if(this.ambiguas > outro.getAmbiguas())
			return -1;
		
		if(this.ambiguas < outro.getAmbiguas())
			return 1;
		
		return 0;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public long getAmbiguas() {
		return ambiguas;
	}

	public void setAmbiguas(long ambiguas) {
		this.ambiguas = ambiguas;
	}

	public ArrayList<AddProducao> getProdAmbiguas() {
		return prodAmbiguas;
	}

	public void setProdAmbiguas(ArrayList<AddProducao> prodAmbiguas) {
		this.prodAmbiguas = prodAmbiguas;
	}

	public boolean isVerificado() {
		return verificado;
	}

	public void setVerificado(boolean verificado) {
		this.verificado = verificado;
	}

	public HistoricoGlosaProducao getHistorico() {
		return historico;
	}

	public void setHistorico(HistoricoGlosaProducao historico) {
		this.historico = historico;
	}
		
}
