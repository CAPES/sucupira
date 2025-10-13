package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade responsável por representar um consultor de área de avaliação
 * 
 * @author Taeko Elias
 *
 */
public class Consultor extends RelacionamentoPessoa {

	/** Indica uma lista de eventos SAE */
	private List<Long> EventosSAE;
	
	/** Área de avalaiação */
	private List<AreaAvaliacao> areas;
	
	/** Áreas de avalaiação onde o consultor qualis tem permissão. */
	private List<AreaAvaliacao> areasQualis;
	
	/**
	 * Construtor
	 */
	public Consultor(){
		inicializaDados();
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param rp
	 */
	public Consultor(RelacionamentoPessoa rp){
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
		areasQualis = new ArrayList<AreaAvaliacao>();
		EventosSAE = new ArrayList<Long>();
	}
	
	/**
	 * Método responsável por recuperar o nome do consultor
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

	public List<Long> getEventosSAE() {
		return EventosSAE;
	}

	public void setEventosSAE(List<Long> eventosSAE) {
		EventosSAE = eventosSAE;
	}

	public List<AreaAvaliacao> getAreasQualis() {
		return areasQualis;
	}

	public void setAreasQualis(List<AreaAvaliacao> areasQualis) {
		this.areasQualis = areasQualis;
	}
	
}
