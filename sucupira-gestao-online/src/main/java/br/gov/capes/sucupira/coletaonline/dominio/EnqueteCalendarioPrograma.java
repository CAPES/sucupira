package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;

public class EnqueteCalendarioPrograma {

	private ClientelaDetalhePeriodo clientela;

	private List<EnqueteColeta> enquetes;
	
	private boolean enviouColeta;

	public EnqueteCalendarioPrograma() {
		this.clientela = new ClientelaDetalhePeriodo();
		this.enquetes = new ArrayList<EnqueteColeta>();
	}

	public ClientelaDetalhePeriodo getClientela() {
		return clientela;
	}

	public void setClientela(ClientelaDetalhePeriodo clientela) {
		this.clientela = clientela;
	}

	public List<EnqueteColeta> getEnquetes() {
		return enquetes;
	}

	public void setEnquetes(List<EnqueteColeta> enquetes) {
		this.enquetes = enquetes;
	}

	public boolean isEnviouColeta() {
		return enviouColeta;
	}

	public void setEnviouColeta(boolean enviouColeta) {
		this.enviouColeta = enviouColeta;
	}
	
}
