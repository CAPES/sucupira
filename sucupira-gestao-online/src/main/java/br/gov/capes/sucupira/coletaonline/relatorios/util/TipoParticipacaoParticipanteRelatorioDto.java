package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.util.Date;

import br.gov.capes.arq.util.StringUtil;

public class TipoParticipacaoParticipanteRelatorioDto {

	public long id;
	
	public long idTipoParticipacao;
	
	public String nome;
	
	public Date dataInicio;
	
	public Date dataFim;
	
	/**
	 * Retorna a data de período do tipo de participação
	 * 
	 * @return
	 */
	public String getPeriodo(){
		String retorno = "";
		
		if(dataInicio != null)
			retorno += StringUtil.formataData(dataInicio) + " a ";
		if(dataFim != null)
			retorno += StringUtil.formataData(dataFim);
		
		return retorno;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdTipoParticipacao() {
		return idTipoParticipacao;
	}

	public void setIdTipoParticipacao(long idTipoParticipacao) {
		this.idTipoParticipacao = idTipoParticipacao;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoParticipacaoParticipanteRelatorioDto){
			if(this.id != 0)
				return ((TipoParticipacaoParticipanteRelatorioDto)obj).id == this.id;
		}
		return false;
	}
}
