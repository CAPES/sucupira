package br.gov.capes.sucupira.pcn.relatoriogeral.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.relatoriogeral.comparator.CamposRelatorioGeralPropostaEnumComparator;
import br.gov.capes.sucupira.pcn.relatoriogeral.comparator.TabelasRelatorioGeralPropostaEnumComparator;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.AgrupadoresCamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.CamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TabelasClausulaWithRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TabelasRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TipoOperacaoReflexaoRelatorioGeralPropostaEnum;

/**
 * Representa o filtro do relatório geral de propostas
 * 
 * @author Cayo Prado
 *
 */
public class FiltroRelatorioGeralPropostaDTO implements Serializable {

	private static final long serialVersionUID = 6089232256082744325L;

	private Long numeroProposta;
	
	private Long anoProposta;

	private List<Long> idsInstituicoes;
	
	private String nomePrograma;
	
	private Long idEtapaAvaliacao;
	
	private Long idModalidade;
	
	private Long idModalidadeEnsino;
	
	private List<Long> idsCalendarios;
	
	private List<Long> idsSituacoes;
	
	private List<Long> idsAreasAvaliacao;
	
	private Date dataInicial;
	
	private Date dataFinal;
	
	private Boolean encaminhadaCapes;

	private int isSuspensa;

	private Boolean encaminhadaProReitoria;
	
	private List<AgrupadoresCamposRelatorioGeralPropostaEnum> agrupadoresSelecionados;

	private Long statusAdmissibilidade;
	
	private String statusJuridico;

	public Long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public Long getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(Long anoProposta) {
		this.anoProposta = anoProposta;
	}

	public List<Long> getIdsInstituicoes() {
		return idsInstituicoes;
	}

	public void setIdsInstituicoes(List<Long> idsInstituicoes) {
		this.idsInstituicoes = idsInstituicoes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public Long getIdEtapaAvaliacao() {
		return idEtapaAvaliacao;
	}

	public void setIdEtapaAvaliacao(Long idEtapaAvaliacao) {
		this.idEtapaAvaliacao = idEtapaAvaliacao;
	}

	public Long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(Long idModalidade) {
		this.idModalidade = idModalidade;
	}
	
	public Long getIdModalidadeEnsino() {
		return idModalidadeEnsino;
	}

	public void setIdModalidadeEnsino(Long idModalidadeEnsino) {
		this.idModalidadeEnsino = idModalidadeEnsino;
	}

	public List<Long> getIdsCalendarios() {
		return idsCalendarios;
	}

	public void setIdsCalendarios(List<Long> idsCalendarios) {
		this.idsCalendarios = idsCalendarios;
	}

	public List<Long> getIdsSituacoes() {
		return idsSituacoes;
	}

	public void setIdsSituacoes(List<Long> idsSituacoes) {
		this.idsSituacoes = idsSituacoes;
	}

	public List<Long> getIdsAreasAvaliacao() {
		return idsAreasAvaliacao;
	}

	public void setIdsAreasAvaliacao(List<Long> idsAreasAvaliacao) {
		this.idsAreasAvaliacao = idsAreasAvaliacao;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Boolean getEncaminhadaCapes() {
		return encaminhadaCapes;
	}

	public void setEncaminhadaCapes(Boolean encaminhadaCapes) {
		this.encaminhadaCapes = encaminhadaCapes;
	}

	public Boolean getEncaminhadaProReitoria() {
		return encaminhadaProReitoria;
	}

	public void setEncaminhadaProReitoria(Boolean encaminhadaProReitoria) {
		this.encaminhadaProReitoria = encaminhadaProReitoria;
	}

	public List<AgrupadoresCamposRelatorioGeralPropostaEnum> getAgrupadoresSelecionados() {
		if (agrupadoresSelecionados == null) {
			agrupadoresSelecionados = new ArrayList<>();
		}
		return agrupadoresSelecionados;
	}

	public void setAgrupadoresSelecionados(List<AgrupadoresCamposRelatorioGeralPropostaEnum> agrupadoresSelecionados) {
		this.agrupadoresSelecionados = agrupadoresSelecionados;
	}
	
	
	


	

	public String getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(String statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public Set<TabelasRelatorioGeralPropostaEnum> getTabelasFiltro() {
		Set<TabelasRelatorioGeralPropostaEnum> tabelas = new HashSet<>();
		if (ValidatorUtil.isNotEmpty(getNumeroProposta())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getAnoProposta())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getIdsInstituicoes())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_IES);
		}
		if (ValidatorUtil.isNotEmpty(getNomePrograma())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROGRAMA_VINCULADO);
		}
		if (ValidatorUtil.isNotEmpty(getIdEtapaAvaliacao())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_ETAPA);
		}
		if (ValidatorUtil.isNotEmpty(getIdModalidade())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_MODALIDADE);
		}
		if (ValidatorUtil.isNotEmpty(getIdModalidadeEnsino())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_MODALIDADE_ENSINO);
		}
		if (ValidatorUtil.isNotEmpty(getIdsCalendarios())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_CALENDARIO);
		}
		if (ValidatorUtil.isNotEmpty(getIdsSituacoes())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_TIPO_SITUACAO_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getIdsAreasAvaliacao())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_AREA_AVALIACAO);
		}
		if (ValidatorUtil.isNotEmpty(getDataInicial())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getDataFinal())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getStatusAdmissibilidade())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_STATUS_ADMISSIBILIDADE);
		}
		if (ValidatorUtil.isNotEmpty(getEncaminhadaCapes())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getEncaminhadaProReitoria())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_PROPOSTA);
		}
		//27/10/21 novo parametro de consulta
		if (ValidatorUtil.isNotEmpty(getStatusJuridico())) {
			tabelas.add(TabelasRelatorioGeralPropostaEnum.JOIN_IES);
		}
		return tabelas;
	}
	
	public Set<TabelasClausulaWithRelatorioGeralPropostaEnum> getClausulasWithUtilizadas() {
		Set<TabelasClausulaWithRelatorioGeralPropostaEnum> clausulasWith = new HashSet<>();
		for (AgrupadoresCamposRelatorioGeralPropostaEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioGeralPropostaEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioGeralPropostaEnum.GET.equals(campo.getTipoOperacao())
						&& campo.getTabelaReferente() != null ) {
					clausulasWith.addAll(TabelasRelatorioGeralPropostaEnum.getTabelasClausulaWithPorHierarquia(campo.getTabelaReferente()));
				}
			}
		}
		return clausulasWith;
	}
	
	public List<TabelasRelatorioGeralPropostaEnum> getTabelasUtilizadas() {
		Set<TabelasRelatorioGeralPropostaEnum> tabelas = new HashSet<>();
		for (AgrupadoresCamposRelatorioGeralPropostaEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioGeralPropostaEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioGeralPropostaEnum.GET.equals(campo.getTipoOperacao())
						&& campo.getTabelaReferente() != null) {
					tabelas.addAll(TabelasRelatorioGeralPropostaEnum.getTabelasPorHierarquia(campo.getTabelaReferente()));
				}
			}
		}
		tabelas.addAll(getTabelasFiltro());
		
		List<TabelasRelatorioGeralPropostaEnum> retorno = new ArrayList<>(tabelas);
		Collections.sort(retorno, TabelasRelatorioGeralPropostaEnumComparator.getInstancia());
		return retorno;
	}

	public List<CamposRelatorioGeralPropostaEnum> getColunasUtilizadasParaConsulta() {
		Set<CamposRelatorioGeralPropostaEnum> campos = new HashSet<>();
		for (AgrupadoresCamposRelatorioGeralPropostaEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioGeralPropostaEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioGeralPropostaEnum.GET.equals(campo.getTipoOperacao())
						&& campo.getTabelaReferente() != null) {
					campos.add(campo);
				}
			}
		}
		List<CamposRelatorioGeralPropostaEnum> retorno = new ArrayList<>(campos);
		Collections.sort(retorno, CamposRelatorioGeralPropostaEnumComparator.getInstancia());
		return retorno;
	}
	
	public List<CamposRelatorioGeralPropostaEnum> getColunasUtilizadasParaRelatorio() {
		Set<CamposRelatorioGeralPropostaEnum> campos = new HashSet<>();
		for (AgrupadoresCamposRelatorioGeralPropostaEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioGeralPropostaEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioGeralPropostaEnum.SET.equals(campo.getTipoOperacao())) {
					campos.add(campo);
				}
			}
		}
		List<CamposRelatorioGeralPropostaEnum> retorno = new ArrayList<>(campos);
		Collections.sort(retorno, CamposRelatorioGeralPropostaEnumComparator.getInstancia());
		return retorno;
	}

	public void setStatusAdmissibilidade(Long statusAdmissibilidade) {
		this.statusAdmissibilidade = statusAdmissibilidade;
	}

	public Long getStatusAdmissibilidade() {
		return statusAdmissibilidade;
	}

	public int getSuspensa() {
		return isSuspensa;
	}

	public void setSuspensa(int suspensa) {
		isSuspensa = suspensa;
	}
}
