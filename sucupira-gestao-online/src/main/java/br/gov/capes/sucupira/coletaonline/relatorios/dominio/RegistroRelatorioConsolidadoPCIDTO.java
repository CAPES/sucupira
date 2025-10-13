package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;
import java.util.List;

import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

public class RegistroRelatorioConsolidadoPCIDTO implements Serializable {
	
	private long numeroSolicitacao;
	
	private long anoSolicitacao;
	
	private String codigoProposta;//Campo com a informação de número e ano da proposta.
	
	private TipoSolicitacao tipoSolicitacao;
	
	private String instituicaoEnsinoPromotora;
	
	private String siglaIesPromotora;
	
	private String instituicaoEnsinoReceptora;
	
	private String siglaIesReceptora;
	
	private String nomeCoordenadorProgramaPromotor;
	
	private String nomeCoordenadorProjetoInstituicaoPromotora;
	
	private String nomeCoordenadorProjetoInstituicaoReceptora;
	
	private String dataInicio;
	
	private String dataFim;
	
	private long numeroVagas;
	
	private String localExecucao; //cidade/UF
	
	private long idMinterDinter;
	
	private List<DisciplinaDocentePCIDTO> listaDisciplinas;
	
	private List<DocenteParticipantePCIDTO> listaDocentesParticipantesPCI;
	
	private List<DiscenteParticipantePCIDTO> listaDiscentesParticipantePCI;
	
	private List<ProjetoPesquisaPCIDTO> listaProjetosPesquisaDiscentePCI;
	
	private List<TrabalhoConclusaoDiscentePCIDTO> listaTrabalhoConclusaoDiscentePCI;
	
	private List<ProducaoIntelectualDiscentePCIDTO> listaProducaoIntelectualDiscentePCI;

	public long getNumeroSolicitacao() {
		return numeroSolicitacao;
	}

	public void setNumeroSolicitacao(long numeroSolicitacao) {
		this.numeroSolicitacao = numeroSolicitacao;
	}

	public long getAnoSolicitacao() {
		return anoSolicitacao;
	}

	public void setAnoSolicitacao(long anoSolicitacao) {
		this.anoSolicitacao = anoSolicitacao;
	}

	public TipoSolicitacao getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(TipoSolicitacao tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public String getInstituicaoEnsinoPromotora() {
		return instituicaoEnsinoPromotora;
	}

	public void setInstituicaoEnsinoPromotora(String instituicaoEnsinoPromotora) {
		this.instituicaoEnsinoPromotora = instituicaoEnsinoPromotora;
	}

	public String getInstituicaoEnsinoReceptora() {
		return instituicaoEnsinoReceptora;
	}

	public void setInstituicaoEnsinoReceptora(String instituicaoEnsinoReceptora) {
		this.instituicaoEnsinoReceptora = instituicaoEnsinoReceptora;
	}

	public String getNomeCoordenadorProgramaPromotor() {
		return nomeCoordenadorProgramaPromotor;
	}

	public void setNomeCoordenadorProgramaPromotor(String nomeCoordenadorProgramaPromotor) {
		this.nomeCoordenadorProgramaPromotor = nomeCoordenadorProgramaPromotor;
	}

	public String getNomeCoordenadorProjetoInstituicaoPromotora() {
		return nomeCoordenadorProjetoInstituicaoPromotora;
	}

	public void setNomeCoordenadorProjetoInstituicaoPromotora(String nomeCoordenadorProjetoInstituicaoPromotora) {
		this.nomeCoordenadorProjetoInstituicaoPromotora = nomeCoordenadorProjetoInstituicaoPromotora;
	}

	public String getNomeCoordenadorProjetoInstituicaoReceptora() {
		return nomeCoordenadorProjetoInstituicaoReceptora;
	}

	public void setNomeCoordenadorProjetoInstituicaoReceptora(String nomeCoordenadorProjetoInstituicaoReceptora) {
		this.nomeCoordenadorProjetoInstituicaoReceptora = nomeCoordenadorProjetoInstituicaoReceptora;
	}

	public String getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(String dataInicio) {
		this.dataInicio = dataInicio;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}

	public long getNumeroVagas() {
		return numeroVagas;
	}

	public void setNumeroVagas(long numeroVagas) {
		this.numeroVagas = numeroVagas;
	}

	public String getLocalExecucao() {
		return localExecucao;
	}

	public void setLocalExecucao(String localExecucao) {
		this.localExecucao = localExecucao;
	}

	public List<DisciplinaDocentePCIDTO> getListaDisciplinas() {
		return listaDisciplinas;
	}

	public void setListaDisciplinas(List<DisciplinaDocentePCIDTO> listaDisciplinas) {
		this.listaDisciplinas = listaDisciplinas;
	}

	public List<DocenteParticipantePCIDTO> getListaDocentesParticipantesPCI() {
		return listaDocentesParticipantesPCI;
	}

	public void setListaDocentesParticipantesPCI(List<DocenteParticipantePCIDTO> listaDocentesParticipantesPCI) {
		this.listaDocentesParticipantesPCI = listaDocentesParticipantesPCI;
	}

	public List<DiscenteParticipantePCIDTO> getListaDiscentesParticipantePCI() {
		return listaDiscentesParticipantePCI;
	}

	public void setListaDiscentesParticipantePCI(List<DiscenteParticipantePCIDTO> listaDiscentesParticipantePCI) {
		this.listaDiscentesParticipantePCI = listaDiscentesParticipantePCI;
	}

	public List<ProjetoPesquisaPCIDTO> getListaProjetosPesquisaDiscentePCI() {
		return listaProjetosPesquisaDiscentePCI;
	}

	public void setListaProjetosPesquisaDiscentePCI(List<ProjetoPesquisaPCIDTO> listaProjetosPesquisaDiscentePCI) {
		this.listaProjetosPesquisaDiscentePCI = listaProjetosPesquisaDiscentePCI;
	}

	public List<TrabalhoConclusaoDiscentePCIDTO> getListaTrabalhoConclusaoDiscentePCI() {
		return listaTrabalhoConclusaoDiscentePCI;
	}

	public void setListaTrabalhoConclusaoDiscentePCI(
			List<TrabalhoConclusaoDiscentePCIDTO> listaTrabalhoConclusaoDiscentePCI) {
		this.listaTrabalhoConclusaoDiscentePCI = listaTrabalhoConclusaoDiscentePCI;
	}

	public List<ProducaoIntelectualDiscentePCIDTO> getListaProducaoIntelectualDiscentePCI() {
		return listaProducaoIntelectualDiscentePCI;
	}

	public void setListaProducaoIntelectualDiscentePCI(
			List<ProducaoIntelectualDiscentePCIDTO> listaProducaoIntelectualDiscentePCI) {
		this.listaProducaoIntelectualDiscentePCI = listaProducaoIntelectualDiscentePCI;
	}

	public String getSiglaIesPromotora() {
		return siglaIesPromotora;
	}

	public void setSiglaIesPromotora(String siglaIesPromotora) {
		this.siglaIesPromotora = siglaIesPromotora;
	}

	public String getSiglaIesReceptora() {
		return siglaIesReceptora;
	}

	public void setSiglaIesReceptora(String siglaIesReceptora) {
		this.siglaIesReceptora = siglaIesReceptora;
	}

	public String getCodigoProposta() {
		return codigoProposta;
	}

	public void setCodigoProposta(String codigoProposta) {
		this.codigoProposta = codigoProposta;
	}

	public long getIdMinterDinter() {
		return idMinterDinter;
	}

	public void setIdMinterDinter(long idMinterDinter) {
		this.idMinterDinter = idMinterDinter;
	}

	
	
}
