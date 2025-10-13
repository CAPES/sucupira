package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;
import java.util.List;

public class RelatorioGeralAvaliacaoProgramaDTO {

		private Long idPrograma;
		private String codigoPrograma;
		private String nomePrograma;
		private String nomeIes;
		private String siglaIes;
		private String nomeAreaAvaliacao;
		private String nomeAreaBasica;
		private List<Long> listaIdCursos;
		private String codigoCurso;
		private String nomeCurso;
		private String nomeModalidade;
		private Long idGrauAcademico;
		private String nomeGrauAcademico;
		private Integer anoInicioMestrado;
		private Integer anoInicioDoutorado;
		private boolean formaAssociativa;
		private String uf;
		private String regiao;
		private Character statusJuridico;
		private String periodoAvaliacao;
		private String etapaAvaliacao;
		private String tipoEtapa;
		private String fase;
		private String situacaoAvaliacao;
		private String situacaoFicha;
		private String notaMestrado;
		private String notaDoutorado;
		private Long notaCA;
		private boolean descredenciarCA;
		private Long notaCTC;
		private boolean descredenciarCTC;
		private boolean recomendaVisita;
		private String justificativaMudancaVisita;
		private boolean recomendaMudancaArea;
		private String areaDestino;
		private boolean recomendaMudancaModalidade;
		private String justificativaMudancaModalidade;
		private boolean possuiReconsideracao;
		private Long notaCAReconsideracao;
		private boolean descredenciarCAReconsideracao;
		private Long notaCTCReconsideracao;
		private boolean descredenciarCTCReconsideracao;
		private boolean possuiResultadoPublicado;
		private Date dataPublicacaoResultado;
		private Long notaFinal;
		private Long idRecursoAvalPrograma;
		private Integer notaRecurso;
		private Date dataRecurso;
		private Date dataConclusao;
		private boolean recomendaFusaoComOutroPrograma;
		private String justificativaFusao;
		private String nomeColegio;
		private boolean isPossuiMestrado;
		private boolean isPossuiDoutorado;
		private boolean isAlteraNota;
		
		public boolean isExibeDesmembramentoCursoCA(RelatorioGeralAvaliacaoProgramaDTO r) {
			if (r.isPossuiMestrado && r.isPossuiDoutorado && r.getNotaCA() == 3)
				return true;
			return false;
		}
		
		public boolean isExibeDesmembramentoCursoCTC(RelatorioGeralAvaliacaoProgramaDTO r) {
			if (r.isPossuiMestrado && r.isPossuiDoutorado && r.getNotaCTC() == 3)
				return true;
			return false;
		}
		
		public boolean isExibeDesmembramentoCursoCAReconsideracao(RelatorioGeralAvaliacaoProgramaDTO r) {
			if (r.isPossuiMestrado && r.isPossuiDoutorado && r.getNotaCAReconsideracao() == 3)
				return true;
			return false;
		}
		
		public boolean isExibeDesmembramentoCursoCTCReconsideracao(RelatorioGeralAvaliacaoProgramaDTO r) {
			if (r.isPossuiMestrado && r.isPossuiDoutorado && r.getNotaCTCReconsideracao() == 3)
				return true;
			return false;
		}
		
		public boolean isNotaDoutoradoDiferenteMestrado(RelatorioGeralAvaliacaoProgramaDTO r) {
			if (r.isPossuiMestrado && r.isPossuiDoutorado) {
				if (r.possuiReconsideracao)
					if (r.isExibeDesmembramentoCursoCTCReconsideracao(r) && r.isDescredenciarCTCReconsideracao())
						return true;
				else
					if (r.isExibeDesmembramentoCursoCTC(r) && r.isDescredenciarCTC())
						return true;
			}
			return false;
		}
		
//		public boolean isPossuiMestrado(RelatorioGeralAvaliacaoProgramaDTO r) {
//			if (ValidatorUtil.isNotEmpty(r.getNotaMestrado()) && ValidatorUtil.isNotEmpty(r.getAnoInicioMestrado()))
//				return true;
//			return false;
//		}
//		
//		public boolean isPossuiDoutorado(RelatorioGeralAvaliacaoProgramaDTO r) {
//			if (ValidatorUtil.isNotEmpty(r.getNotaDoutorado()) && ValidatorUtil.isNotEmpty(r.getAnoInicioDoutorado()))
//				return true;
//			return false;
//		}
		
		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((idPrograma == null) ? 0 : idPrograma.hashCode());
			return result;
		}
		
		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			RelatorioGeralAvaliacaoProgramaDTO other = (RelatorioGeralAvaliacaoProgramaDTO) obj;
			if (idPrograma == null) {
				if (other.idPrograma != null)
					return false;
			} else if (!idPrograma.equals(other.idPrograma))
				return false;
			return true;
		}
		
		public Long getIdPrograma() {
			return idPrograma;
		}
		public void setIdPrograma(Long idPrograma) {
			this.idPrograma = idPrograma;
		}
		public String getCodigoPrograma() {
			return codigoPrograma;
		}
		public void setCodigoPrograma(String codigoPrograma) {
			this.codigoPrograma = codigoPrograma;
		}
		public String getNomePrograma() {
			return nomePrograma;
		}
		public void setNomePrograma(String nomePrograma) {
			this.nomePrograma = nomePrograma;
		}
		public String getNomeIes() {
			return nomeIes;
		}
		public void setNomeIes(String nomeIes) {
			this.nomeIes = nomeIes;
		}
		public String getSiglaIes() {
			return siglaIes;
		}
		public void setSiglaIes(String siglaIes) {
			this.siglaIes = siglaIes;
		}
		public String getNomeAreaAvaliacao() {
			return nomeAreaAvaliacao;
		}
		public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
			this.nomeAreaAvaliacao = nomeAreaAvaliacao;
		}
		public String getNomeAreaBasica() {
			return nomeAreaBasica;
		}
		public void setNomeAreaBasica(String nomeAreaBasica) {
			this.nomeAreaBasica = nomeAreaBasica;
		}
		public String getCodigoCurso() {
			return codigoCurso;
		}
		public void setCodigoCurso(String codigoCurso) {
			this.codigoCurso = codigoCurso;
		}
		public String getNomeCurso() {
			return nomeCurso;
		}
		public void setNomeCurso(String nomeCurso) {
			this.nomeCurso = nomeCurso;
		}
		public String getNomeModalidade() {
			return nomeModalidade;
		}
		public void setNomeModalidade(String nomeModalidade) {
			this.nomeModalidade = nomeModalidade;
		}
		public boolean isFormaAssociativa() {
			return formaAssociativa;
		}
		public void setFormaAssociativa(boolean formaAssociativa) {
			this.formaAssociativa = formaAssociativa;
		}
		public String getUf() {
			return uf;
		}
		public void setUf(String uf) {
			this.uf = uf;
		}
		public String getRegiao() {
			return regiao;
		}
		public void setRegiao(String regiao) {
			this.regiao = regiao;
		}
		public String getPeriodoAvaliacao() {
			return periodoAvaliacao;
		}
		public void setPeriodoAvaliacao(String periodoAvaliacao) {
			this.periodoAvaliacao = periodoAvaliacao;
		}
		public String getEtapaAvaliacao() {
			return etapaAvaliacao;
		}
		public void setEtapaAvaliacao(String etapaAvaliacao) {
			this.etapaAvaliacao = etapaAvaliacao;
		}
		public String getFase() {
			return fase;
		}
		public void setFase(String fase) {
			this.fase = fase;
		}
		public String getSituacaoAvaliacao() {
			return situacaoAvaliacao;
		}
		public void setSituacaoAvaliacao(String situacaoAvaliacao) {
			this.situacaoAvaliacao = situacaoAvaliacao;
		}
		public String getSituacaoFicha() {
			return situacaoFicha;
		}
		public void setSituacaoFicha(String situacaoFicha) {
			this.situacaoFicha = situacaoFicha;
		}
		public Long getNotaCA() {
			return notaCA;
		}
		public void setNotaCA(Long notaCA) {
			this.notaCA = notaCA;
		}
		public boolean isDescredenciarCA() {
			return descredenciarCA;
		}
		public void setDescredenciarCA(boolean descredenciarCA) {
			this.descredenciarCA = descredenciarCA;
		}
		public Long getNotaCTC() {
			return notaCTC;
		}
		public void setNotaCTC(Long notaCTC) {
			this.notaCTC = notaCTC;
		}
		public boolean isDescredenciarCTC() {
			return descredenciarCTC;
		}
		public void setDescredenciarCTC(boolean descredenciarCTC) {
			this.descredenciarCTC = descredenciarCTC;
		}
		public boolean isRecomendaVisita() {
			return recomendaVisita;
		}
		public void setRecomendaVisita(boolean recomendaVisita) {
			this.recomendaVisita = recomendaVisita;
		}
		public boolean isRecomendaMudancaArea() {
			return recomendaMudancaArea;
		}
		public void setRecomendaMudancaArea(boolean recomendaMudancaArea) {
			this.recomendaMudancaArea = recomendaMudancaArea;
		}
		public String getAreaDestino() {
			return areaDestino;
		}
		public void setAreaDestino(String areaDestino) {
			this.areaDestino = areaDestino;
		}
		public boolean isRecomendaMudancaModalidade() {
			return recomendaMudancaModalidade;
		}
		public void setRecomendaMudancaModalidade(boolean recomendaMudancaModalidade) {
			this.recomendaMudancaModalidade = recomendaMudancaModalidade;
		}
		public Long getNotaCAReconsideracao() {
			return notaCAReconsideracao;
		}
		public void setNotaCAReconsideracao(Long notaCAReconsideracao) {
			this.notaCAReconsideracao = notaCAReconsideracao;
		}
		public boolean isDescredenciarCAReconsideracao() {
			return descredenciarCAReconsideracao;
		}
		public void setDescredenciarCAReconsideracao(boolean descredenciarCAReconsideracao) {
			this.descredenciarCAReconsideracao = descredenciarCAReconsideracao;
		}
		public Long getNotaCTCReconsideracao() {
			return notaCTCReconsideracao;
		}
		public void setNotaCTCReconsideracao(Long notaCTCReconsideracao) {
			this.notaCTCReconsideracao = notaCTCReconsideracao;
		}
		public boolean isDescredenciarCTCReconsideracao() {
			return descredenciarCTCReconsideracao;
		}
		public void setDescredenciarCTCReconsideracao(boolean descredenciarCTCReconsideracao) {
			this.descredenciarCTCReconsideracao = descredenciarCTCReconsideracao;
		}
		public Date getDataPublicacaoResultado() {
			return dataPublicacaoResultado;
		}
		public void setDataPublicacaoResultado(Date dataPublicacaoResultado) {
			this.dataPublicacaoResultado = dataPublicacaoResultado;
		}
		public Long getNotaFinal() {
			return notaFinal;
		}
		public void setNotaFinal(Long notaFinal) {
			this.notaFinal = notaFinal;
		}
		public List<Long> getListaIdCursos() {
			return listaIdCursos;
		}
		public void setListaIdCursos(List<Long> listaIdCursos) {
			this.listaIdCursos = listaIdCursos;
		}
		public Long getIdGrauAcademico() {
			return idGrauAcademico;
		}
		public void setIdGrauAcademico(Long idGrauAcademico) {
			this.idGrauAcademico = idGrauAcademico;
		}
		public String getNomeGrauAcademico() {
			return nomeGrauAcademico;
		}
		public void setNomeGrauAcademico(String nomeGrauAcademico) {
			this.nomeGrauAcademico = nomeGrauAcademico;
		}
		public Character getStatusJuridico() {
			return statusJuridico;
		}
		public void setStatusJuridico(Character statusJuridico) {
			this.statusJuridico = statusJuridico;
		}
		public boolean isPossuiResultadoPublicado() {
			return possuiResultadoPublicado;
		}
		public void setPossuiResultadoPublicado(boolean possuiResultadoPublicado) {
			this.possuiResultadoPublicado = possuiResultadoPublicado;
		}
		public Integer getAnoInicioMestrado() {
			return anoInicioMestrado;
		}
		public void setAnoInicioMestrado(Integer anoInicioMestrado) {
			this.anoInicioMestrado = anoInicioMestrado;
		}
		public Integer getAnoInicioDoutorado() {
			return anoInicioDoutorado;
		}
		public void setAnoInicioDoutorado(Integer anoInicioDoutorado) {
			this.anoInicioDoutorado = anoInicioDoutorado;
		}
		public boolean isPossuiReconsideracao() {
			return possuiReconsideracao;
		}
		public void setPossuiReconsideracao(boolean possuiReconsideracao) {
			this.possuiReconsideracao = possuiReconsideracao;
		}
		public String getNotaMestrado() {
			return notaMestrado;
		}
		public void setNotaMestrado(String notaMestrado) {
			this.notaMestrado = notaMestrado;
		}
		public String getNotaDoutorado() {
			return notaDoutorado;
		}
		public void setNotaDoutorado(String notaDoutorado) {
			this.notaDoutorado = notaDoutorado;
		}
		public String getTipoEtapa() {
			return tipoEtapa;
		}
		public void setTipoEtapa(String tipoEtapa) {
			this.tipoEtapa = tipoEtapa;
		}

		public Long getIdRecursoAvalPrograma() {
			return idRecursoAvalPrograma;
		}

		public void setIdRecursoAvalPrograma(Long idRecursoAvalPrograma) {
			this.idRecursoAvalPrograma = idRecursoAvalPrograma;
		}

		public Integer getNotaRecurso() {
			return notaRecurso;
		}

		public void setNotaRecurso(Integer notaRecurso) {
			this.notaRecurso = notaRecurso;
		}

		public Date getDataRecurso() {
			return dataRecurso;
		}

		public void setDataRecurso(Date dataRecurso) {
			this.dataRecurso = dataRecurso;
		}

		public Date getDataConclusao() {
			return dataConclusao;
		}

		public void setDataConclusao(Date dataConclusao) {
			this.dataConclusao = dataConclusao;
		}

		public String getJustificativaMudancaVisita() {
			return justificativaMudancaVisita;
		}

		public void setJustificativaMudancaVisita(String justificativaMudancaVisita) {
			this.justificativaMudancaVisita = justificativaMudancaVisita;
		}

		public String getJustificativaMudancaModalidade() {
			return justificativaMudancaModalidade;
		}

		public void setJustificativaMudancaModalidade(String justificativaMudancaModalidade) {
			this.justificativaMudancaModalidade = justificativaMudancaModalidade;
		}

		public boolean isRecomendaFusaoComOutroPrograma() {
			return recomendaFusaoComOutroPrograma;
		}

		public void setRecomendaFusaoComOutroPrograma(boolean recomendaFusaoComOutroPrograma) {
			this.recomendaFusaoComOutroPrograma = recomendaFusaoComOutroPrograma;
		}

		public String getJustificativaFusao() {
			return justificativaFusao;
		}

		public void setJustificativaFusao(String justificativaFusao) {
			this.justificativaFusao = justificativaFusao;
		}

		public String getNomeColegio() {
			return nomeColegio;
		}

		public void setNomeColegio(String nomeColegio) {
			this.nomeColegio = nomeColegio;
		}

		public boolean isPossuiMestrado() {
			return isPossuiMestrado;
		}

		public void setPossuiMestrado(boolean isPossuiMestrado) {
			this.isPossuiMestrado = isPossuiMestrado;
		}

		public boolean isPossuiDoutorado() {
			return isPossuiDoutorado;
		}

		public void setPossuiDoutorado(boolean isPossuiDoutorado) {
			this.isPossuiDoutorado = isPossuiDoutorado;
		}

		public boolean isAlteraNota() {
			return isAlteraNota;
		}

		public void setAlteraNota(boolean isAlteraNota) {
			this.isAlteraNota = isAlteraNota;
		}
}