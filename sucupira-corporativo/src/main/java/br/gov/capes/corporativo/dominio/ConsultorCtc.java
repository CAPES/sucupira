package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade responsável por representar um Consultor do CTC
 *
 * @author Thalisson Muriel
 *
 */
public class ConsultorCtc extends RelacionamentoPessoa{
	
	/** Área de avalaiação */
	private List<AreaAvaliacao> areas;
	
	/** Área de avalaiação em que o consultor é relator. */
	private List<AreaAvaliacao> areasRelator;
	
	/**
	 * Construtor
	 */
	public ConsultorCtc(){
		inicializaDados();
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param rp
	 */
	public ConsultorCtc(RelacionamentoPessoa rp){
		super.setId(rp.getId());
		super.setSubPapel(rp.getSubPapel());
		super.setTipoRelacionamento(rp.getTipoRelacionamento());
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	private void inicializaDados(){
		super.setSubPapel(new PapelPessoa());
		super.getSubPapel().setTipoPapel(new TipoPapelPessoa());
		super.getSubPapel().getTipoPapel().setId(TipoPapelPessoa.CONSULTOR);
		super.getSubPapel().setPessoa(new PessoaFisica());

		areas = new ArrayList<AreaAvaliacao>();
		areasRelator = new ArrayList<AreaAvaliacao>();
	}
	
	/**
	 * Recupera o nome do consultor CTC
	 * 
	 * @return
	 */
	public String getNome(){
		if(!ValidatorUtil.isEmpty(getPessoa()))
			return getPessoa().getNmPessoa();
		else
			return "";
	}
	
	public Pessoa getPessoa(){
		return super.getSubPapel().getPessoa();
	}

	public List<AreaAvaliacao> getAreasAvaliacao() {
		return areas;
	}

	public void setAreasAvaliacao(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public List<AreaAvaliacao> getAreasRelator() {
		return areasRelator;
	}

	public void setAreasRelator(List<AreaAvaliacao> areasRelator) {
		this.areasRelator = areasRelator;
	}
	
}