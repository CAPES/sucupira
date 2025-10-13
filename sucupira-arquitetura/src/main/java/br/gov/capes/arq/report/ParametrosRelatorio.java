package br.gov.capes.arq.report;

public class ParametrosRelatorio {

	public long idAddPrograma;
    public long idCalendario;
	public long idTipoSituacao;
	public long[] idsIes, idsPrograma, idsAreaAvaliacao, idsAreaConhecimento;
	
	public ParametrosRelatorio(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento,long idTipoSituacao){
		this.idCalendario = idCalendario;
		this.idsIes = idsIes;
		this.idsPrograma = idsPrograma;
		this.idsAreaAvaliacao = idsAreaAvaliacao;
		this.idsAreaConhecimento = idsAreaConhecimento;
		this.idTipoSituacao = idTipoSituacao;
	}
	
}
