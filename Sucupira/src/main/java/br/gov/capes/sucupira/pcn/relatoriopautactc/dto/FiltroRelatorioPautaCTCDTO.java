package br.gov.capes.sucupira.pcn.relatoriopautactc.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.relatoriopautactc.comparator.CamposRelatorioPautaCTCEnumComparator;
import br.gov.capes.sucupira.pcn.relatoriopautactc.comparator.TabelasRelatorioPautaCTCEnumComparator;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.AgrupadoresCamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.CamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TabelasClausulaWithRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TabelasRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TipoOperacaoReflexaoRelatorioPautaCTCEnum;

public class FiltroRelatorioPautaCTCDTO implements Serializable {

	private static final long serialVersionUID = -6979334362937216302L;

	/* Checks */
	private boolean checkNumeroAno;

	private boolean checkIes;

	private boolean checkPrograma;

	private boolean checkModalidade;
	
	private boolean checkModalidadeEnsino;

	private boolean checkCalendario;

	private boolean checkAreaAvaliacao;

	private boolean checkSituacao;
	
	private boolean checkEtapaAvaliacao;

	private boolean checkPeriodo;

	private boolean disabledSituacao;

	private boolean disabledArea;

	private boolean disabledIes;

	private boolean exibirBtnVoltar;
	
	private boolean checkStatusAdmissibilidade;
	
	/* Filtros */
	private Long numero;

	private Integer ano;

	private InstituicaoEnsino ies;

	private String programa;

	private EtapaAvaliacao etapa;

	private ProgramaModalidade modalidade;

	private ModalidadeEnsino modalidadeEnsino;

	private CalendarioCursosNovos calendario;
	
	private List<CalendarioCursosNovos> calendarioAdicionados;

	private TipoSituacaoProposta situacao;
	
	private List<TipoSituacaoProposta> situacoesAdicionadas;
	
	private AreaAvaliacao areaAvaliacao;
	
	private List<AreaAvaliacao> areaAdicionadas;

	private Date dataInicial;

	private Date dataFinal;

	private boolean encaminhadaCapes;
	
	private Long statusAdmissibilidade;
	
	private List<AgrupadoresCamposRelatorioPautaCTCEnum> agrupadoresSelecionados;

	/*
	 * GETTERS AND SETTERS
	 */
	
	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckModalidadeEnsino() {
		return checkModalidadeEnsino;
	}

	public void setCheckModalidadeEnsino(boolean checkModalidadeEnsino) {
		this.checkModalidadeEnsino = checkModalidadeEnsino;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckEtapaAvaliacao() {
		return checkEtapaAvaliacao;
	}

	public void setCheckEtapaAvaliacao(boolean checkEtapaAvaliacao) {
		this.checkEtapaAvaliacao = checkEtapaAvaliacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public boolean isDisabledIes() {
		return disabledIes;
	}

	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}

	public boolean isExibirBtnVoltar() {
		return exibirBtnVoltar;
	}

	public void setExibirBtnVoltar(boolean exibirBtnVoltar) {
		this.exibirBtnVoltar = exibirBtnVoltar;
	}

	public boolean isCheckStatusAdmissibilidade() {
		return checkStatusAdmissibilidade;
	}

	public void setCheckStatusAdmissibilidade(boolean checkStatusAdmissibilidade) {
		this.checkStatusAdmissibilidade = checkStatusAdmissibilidade;
	}

	public Long getNumero() {
		return numero;
	}

	public void setNumero(Long numero) {
		this.numero = numero;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public InstituicaoEnsino getIes() {
		if (ies == null) {
			ies = new InstituicaoEnsino();
		}
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public EtapaAvaliacao getEtapa() {
		if (etapa == null) {
			etapa = new EtapaAvaliacao();
		}
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public ProgramaModalidade getModalidade() {
		if (modalidade == null) {
			modalidade = new ProgramaModalidade();
		}
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public ModalidadeEnsino getModalidadeEnsino() {
		if (modalidadeEnsino == null) {
			modalidadeEnsino = new ModalidadeEnsino();
		}
		return modalidadeEnsino;
	}

	public void setModalidadeEnsino(ModalidadeEnsino modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}

	public CalendarioCursosNovos getCalendario() {
		if (calendario == null) {
			calendario = new CalendarioCursosNovos();
		}
		return calendario;
	}

	public void setCalendario(CalendarioCursosNovos calendario) {
		this.calendario = calendario;
	}

	public TipoSituacaoProposta getSituacao() {
		if (situacao == null) {
			situacao = new TipoSituacaoProposta();
		}
		return situacao;
	}

	public void setSituacao(TipoSituacaoProposta situacao) {
		this.situacao = situacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		if (areaAvaliacao == null) {
			areaAvaliacao = new AreaAvaliacao();
		}
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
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

	public boolean isEncaminhadaCapes() {
		return encaminhadaCapes;
	}

	public void setEncaminhadaCapes(boolean encaminhadaCapes) {
		this.encaminhadaCapes = encaminhadaCapes;
	}

	public Long getStatusAdmissibilidade() {
		return statusAdmissibilidade;
	}

	public void setStatusAdmissibilidade(Long statusAdmissibilidade) {
		this.statusAdmissibilidade = statusAdmissibilidade;
	}

	public List<CalendarioCursosNovos> getCalendarioAdicionados() {
		if (calendarioAdicionados == null) {
			calendarioAdicionados = new ArrayList<>();
		}
		return calendarioAdicionados;
	}
	
	public List<Long> getIdsCalendarioAdicionados() {
		List<Long> ids = new ArrayList<>();
		for (CalendarioCursosNovos calendario : getCalendarioAdicionados()) {
			if (ValidatorUtil.isNotEmpty(calendario.getId())) {
				ids.add(calendario.getId());
			}
		}
		return ids;
	}

	public void setCalendarioAdicionados(List<CalendarioCursosNovos> calendarioAdicionados) {
		this.calendarioAdicionados = calendarioAdicionados;
	}

	public List<TipoSituacaoProposta> getSituacoesAdicionadas() {
		if (situacoesAdicionadas == null) {
			situacoesAdicionadas = new ArrayList<TipoSituacaoProposta>();
		}
		return situacoesAdicionadas;
	}
	
	public List<Long> getIdsSituacoesAdicionadas() {
		List<Long> ids = new ArrayList<>();
		for (TipoSituacaoProposta situacao : getSituacoesAdicionadas()) {
			if (ValidatorUtil.isNotEmpty(situacao.getId())) {
				ids.add(situacao.getId());
			}
		}
		return ids;
	}

	public void setSituacoesAdicionadas(List<TipoSituacaoProposta> situacoesAdicionadas) {
		this.situacoesAdicionadas = situacoesAdicionadas;
	}

	public List<AreaAvaliacao> getAreaAdicionadas() {
		if (areaAdicionadas == null) {
			areaAdicionadas = new ArrayList<AreaAvaliacao>();
		}
		return areaAdicionadas;
	}
	
	public List<Long> getIdsAreasAdicionadas() {
		List<Long> ids = new ArrayList<>();
		for (AreaAvaliacao area : getAreaAdicionadas()) {
			if (ValidatorUtil.isNotEmpty(area.getId())) {
				ids.add(area.getId());
			}
		}
		return ids;
	}

	public void setAreaAdicionadas(List<AreaAvaliacao> areaAdicionadas) {
		this.areaAdicionadas = areaAdicionadas;
	}
	
	public Set<TabelasClausulaWithRelatorioPautaCTCEnum> getClausulasWithUtilizadas() {
		Set<TabelasClausulaWithRelatorioPautaCTCEnum> clausulasWith = new HashSet<>();
		for (TabelasRelatorioPautaCTCEnum tabela : getTabelasUtilizadas()) {
			clausulasWith.addAll(TabelasRelatorioPautaCTCEnum.getTabelasClausulaWithPorHierarquia(tabela));
		}
		return clausulasWith;
	}
	
	public List<AgrupadoresCamposRelatorioPautaCTCEnum> getAgrupadoresSelecionados() {
		if (agrupadoresSelecionados == null) {
			agrupadoresSelecionados = new ArrayList<>();
		}
		return agrupadoresSelecionados;
	}
	
	public List<CamposRelatorioPautaCTCEnum> getColunasUtilizadasParaConsulta() {
		Set<CamposRelatorioPautaCTCEnum> campos = new HashSet<>();
		for (AgrupadoresCamposRelatorioPautaCTCEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioPautaCTCEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET.equals(campo.getTipoOperacao())
						&& campo.getTabelaReferente() != null) {
					campos.add(campo);
				}
			}
		}
		List<CamposRelatorioPautaCTCEnum> retorno = new ArrayList<>(campos);
		Collections.sort(retorno, CamposRelatorioPautaCTCEnumComparator.getInstancia());
		return retorno;
	}
	
	public List<CamposRelatorioPautaCTCEnum> getColunasUtilizadasParaRelatorio() {
		Set<CamposRelatorioPautaCTCEnum> campos = new HashSet<>();
		for (AgrupadoresCamposRelatorioPautaCTCEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioPautaCTCEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET.equals(campo.getTipoOperacao())) {
					campos.add(campo);
				}
			}
		}
		List<CamposRelatorioPautaCTCEnum> retorno = new ArrayList<>(campos);
		Collections.sort(retorno, CamposRelatorioPautaCTCEnumComparator.getInstancia());
		return retorno;
	}
	
	public List<TabelasRelatorioPautaCTCEnum> getTabelasUtilizadas() {
		Set<TabelasRelatorioPautaCTCEnum> tabelas = new HashSet<>();
		for (AgrupadoresCamposRelatorioPautaCTCEnum agrupador : getAgrupadoresSelecionados()) {
			for (CamposRelatorioPautaCTCEnum campo : agrupador.getCampos()) {
				if (!TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET.equals(campo.getTipoOperacao())
						&& campo.getTabelaReferente() != null) {
					tabelas.addAll(TabelasRelatorioPautaCTCEnum.getTabelasPorHierarquia(campo.getTabelaReferente()));
				}
			}
		}
		tabelas.addAll(getTabelasFiltro());
		
		List<TabelasRelatorioPautaCTCEnum> retorno = new ArrayList<>(tabelas);
		Collections.sort(retorno, TabelasRelatorioPautaCTCEnumComparator.getInstancia());
		return retorno;
	}
	
	public Set<TabelasRelatorioPautaCTCEnum> getTabelasFiltro() {
		Set<TabelasRelatorioPautaCTCEnum> tabelas = new HashSet<>();
		if (ValidatorUtil.isNotEmpty(getNumero()) && isCheckNumeroAno()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getAno()) && isCheckNumeroAno()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getIes().getId()) && isCheckIes()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_IES);
		}
		if (ValidatorUtil.isNotEmpty(getPrograma()) && isCheckPrograma()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA);
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROGRAMA_VINCULADO);
		}
		if (ValidatorUtil.isNotEmpty(getEtapa().getId()) && isCheckEtapaAvaliacao()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_ETAPA);
		}
		if (ValidatorUtil.isNotEmpty(getModalidade().getId()) && isCheckModalidade()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_MODALIDADE);
		}
		if (ValidatorUtil.isNotEmpty(getModalidadeEnsino().getId()) && isCheckModalidadeEnsino()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_MODALIDADE_ENSINO);
		}
		if (ValidatorUtil.isNotEmpty(getIdsCalendarioAdicionados()) && isCheckCalendario()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_CALENDARIO);
		}
		if (ValidatorUtil.isNotEmpty(getIdsSituacoesAdicionadas()) && isCheckSituacao()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_SITUACAO_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getIdsAreasAdicionadas()) && isCheckAreaAvaliacao()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_AREA_AVALIACAO);
		}
		if (ValidatorUtil.isNotEmpty(getDataInicial()) && isCheckPeriodo()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getDataFinal()) && isCheckPeriodo()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA);
		}
		if (ValidatorUtil.isNotEmpty(getStatusAdmissibilidade()) && isCheckStatusAdmissibilidade()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_STATUS_ADMISSIBILIDADE);
		}
		if (isEncaminhadaCapes()) {
			tabelas.add(TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA);
		}
		return tabelas;
	}
	
}
