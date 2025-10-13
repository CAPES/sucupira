package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.ArrayList;
import java.util.Map;

import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;

/**
 * Responsável por gerar o relatório sintetizado dos Programas
 * 
 * @author Jusabe Samuel
 *
 */
public class RelatorioSintetizadoProgramas {
	
	private ArrayList<Docente> docentes;

	private ArrayList<Discente> discentes;
	
	private ArrayList<ParticipanteProgramaIes> participantes;
	
	private ArrayList<TrabalhoConclusao> trabalhosConclusao;
	
	private ArrayList<Producao> producoes;
	
	private Map<String, ArrayList<ProjetoPesquisa>> mapaProjetos;
	
	/**
	 * Construtor
	 */
	public RelatorioSintetizadoProgramas(){
		docentes = new ArrayList<Docente>();
		discentes = new ArrayList<Discente>();
		participantes = new ArrayList<ParticipanteProgramaIes>();
		trabalhosConclusao = new ArrayList<TrabalhoConclusao>();
		producoes = new ArrayList<Producao>();
	}
	
	public boolean isEmpty(){
		if(docentes.isEmpty() && 
			discentes.isEmpty() && 
			participantes.isEmpty() && 
			trabalhosConclusao.isEmpty() &&
			producoes.isEmpty())
			return true;
		else
			return false;
	}

	public ArrayList<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(ArrayList<Docente> docentes) {
		this.docentes = docentes;
	}

	public ArrayList<Discente> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(ArrayList<Discente> discentes) {
		this.discentes = discentes;
	}

	public ArrayList<ParticipanteProgramaIes> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(ArrayList<ParticipanteProgramaIes> participantes) {
		this.participantes = participantes;
	}

	public Map<String, ArrayList<ProjetoPesquisa>> getMapaProjetos() {
		return mapaProjetos;
	}

	public void setMapaProjetos(Map<String, ArrayList<ProjetoPesquisa>> mapaProjetos) {
		this.mapaProjetos = mapaProjetos;
	}

	public ArrayList<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(ArrayList<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public ArrayList<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(ArrayList<Producao> producoes) {
		this.producoes = producoes;
	}

}
