package br.gov.capes.sucupira.pcn.relatoriopautactc.dto;

import java.io.Serializable;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa um registro do relatório geral de propostas
 */
public class RegistroRelatorioPautaCTCDTO implements Serializable {

	private static final long serialVersionUID = -3745500511124242754L;

	private Long sequencial = 0L;
	
	/** Número da Proposta */
	private Long numeroProposta;
	
	/** Ano da Proposta */
	private Long anoProposta;
	
	/** Nome do Programa */
	private String nomePrograma;
	
	/** Nome dos Cursos separado por vírgula */
	private String nomeCursos;
	
	/** Nível dos Cursos separado por barra */
	private String nivelCursos;
	
	/** Histórico dos Cursos separado por barra */
	private String historicoCursos;
	
	/** Código do curso vinculado representado pelo campo 
	 * "Associação Curso Existente" do relatório */
	private String codigoCursoVinculado;
	
	/** Se o programa é recomendado pela CAPES ou não (SIM/NÃO) */
	private String programaRecomendado;
	
	/** Código do programa vinculado */
	private String codigoProgramaVinculado;
	
	/** Etapa da Avaliação */
	private String etapaAvaliacao;
	
	/** Instituição de Ensino */
	private String instituicaoEnsino;
	
	/** Sigla Instituição de Ensino */
	private String siglaInstituicaoEnsino;
	
	/** Município da Instituição de Ensino */
	private String municipioInstituicaoEnsino;
	
	/** UF da Instituição de Ensino */
	private String ufInstituicaoEnsino;
	
	/** Região da Instituição de Ensino */
	private String regiaoInstituicaoEnsino;
	
	/** Identificador do Pró-Reitor */
	private String identificadorProReitor;
	
	/** Nome do Pró-Reitor */
	private String nomeProReitor;
	
	/** DDD do telefone do Pró-Reitor */
	private String dddTelefoneProReitor;
	
	/** Número do telefone do Pró-Reitor */
	private String numeroTelefoneProReitor;
	
	/** E-mail do Pró-Reitor */
	private String emailProReitor;
	
	/** Identificador do Coordenador */
	private String identificadorCoordenador;
	
	/** Nome do Coordenador */
	private String nomeCoordenador;
	
	/** DDD do telefone do Coordenador */
	private String dddTelefoneCoordenador;
	
	/** Número do telefone do Coordenador */
	private String numeroTelefoneCoordenador;
	
	/** E-mail do Coordenador */
	private String emailCoordenador;
	
	/** Colegio */
	private String colegio;
	
	/** Área de Avaliação */
	private String areaAvaliacao;
	
	/** Área Básica */
	private String areaBasica;
	
	/** Grande Área */
	private String grandeArea;
	
	/** Modalidade */
	private String modalidade;
	
	/** Modalidade de Ensino */
	private String modalidadeEnsino;
	
	/** Situação da Proposta */
	private String situacaoProposta;
	
	/** Justificativa do Pró-Reitor */
	private String justificativaProReitor;
	
	/** Se a proposta esté em associação ou não (SIM|NÃO) */
	private String propostaEmAssociacao;
	
	/** Se a proposta está em associação, exibir uma linha para cada instituição */
	private String sgIesAssociada;
	
	/** Se a proposta está em associação, exibir uma linha para cada instituição */
	private String iesAssociada;
	
	/** Situação da ficha da etapa de avaliação */
	private String situacaoFichaAvaliacao;
	
	/** Nota para mestrado */
	private String notaMestrado;
	
	/** Nota para mestrado na fase de análise da etapa de avaliação */
	private Integer notaAnaliseAvaliacaoMestrado;
	
	/** Se mestrado aprovado fase de análise da etapa avaliação (SIM|NÃO) */
	private String aprovadoAnaliseAvaliacaoMestrado;
	
	/** Nota para doutorado na fase de análise da etapa de avaliação */
	private Integer notaAnaliseAvaliacaoDoutorado;
	
	/** Se doutorado aprovado fase análise da etapa de avaliação (SIM|NÃO) */
	private String aprovadoAnaliseAvaliacaoDoutorado;
	
	/** Se possui diligência na fase de análise da etapa de avaliação (SIM|NÃO) */
	private String possuiDiligenciaAnaliseAvaliacao;
	
	/** Subtipos de diligência na fase de análise da etapa de avaliação separados por vírgula */
	private String subtiposDiligenciaAnaliseAvaliacao;
	
	/** Status da diligência na fase de análise da etapa de avaliação */
	private String statusDiligenciaAnaliseAvaliacao;
	
	/** Se houve mudança de área na fase de análise da etapa de avaliação (SIM|NÃO) */
	private String houveMudancaAreaAnaliseAvaliacao;
	
	/** Nota para mestrado na fase de homologação da etapa de avaliação */
	private Integer notaHomologacaoAvaliacaoMestrado;
	
	/** Se mestrado aprovado na fase de homologação da etapa de avaliação (SIM|NÃO) */
	private String aprovadoHomologacaoAvaliacaoMestrado;
	
	/** Nota para doutorado na fase de homologação da etapa de avaliação */
	private Integer notaHomologacaoAvaliacaoDoutorado;
	
	/** Se doutorado aprovado na fase de homologação da etapa de avaliação (SIM|NÃO) */
	private String aprovadoHomologacaoAvaliacaoDoutorado;
	
	/** Se possui diligência na fase de homologação da etapa de avaliação (SIM|NÃO) */
	private String possuiDiligenciaHomologacaoAvaliacao;
	
	/** Subtipos de diligência na fase de homologação da etapa de avaliação separados por vírgula */
	private String subtiposDiligenciaHomologacaoAvaliacao;
	
	/** Status da diligência na fase de homologação da etapa de avaliação */
	private String statusDiligenciaHomologacaoAvaliacao;
	
	/** Se houve mudança de área na fase de homologação da etapa de avaliação (SIM|NÃO) */
	private String houveMudancaAreaHomologacaoAvaliacao;
	
	/** Data de recomendação da fase de homologação da etapa de avaliação */
	private String dataRecomendacaoHomologacaoAvaliacao;
	
	/** Data de publicacao da fase de homologação da etapa de avaliação */
	private String dataPublicacaoHomologacaoAvaliacao;
	
	/** Aprovada pela fase de homologação da etapa de avaliação (SIM|NÃO) */
	private String aprovadaHomologacaoAvaliacao;
	
	/** Se a proposta teve reconsideração (SIM|NÃO) */
	private String teveReconsideracao;
		
	/** Situação da ficha da etapa de reconsideração */
	private String situacaoFichaReconsideracao;
	
	/** Nota para mestrado na fase de análise da etapa de reconsideração */
	private Integer notaAnaliseReconsideracaoMestrado;
	
	/** Se mestrado aprovado fase de análise da etapa reconsideração (SIM|NÃO) */
	private String aprovadoAnaliseReconsideracaoMestrado;
	
	/** Nota para doutorado na fase de análise da etapa de reconsideração */
	private Integer notaAnaliseReconsideracaoDoutorado;
	
	/** Se doutorado aprovado fase análise da etapa de reconsideração (SIM|NÃO) */
	private String aprovadoAnaliseReconsideracaoDoutorado;
	
	/** Se possui diligência na fase de análise da etapa de reconsideração (SIM|NÃO) */
	private String possuiDiligenciaAnaliseReconsideracao;
	
	/** Subtipos de diligência na fase de análise da etapa de reconsideração separados por vírgula */
	private String subtiposDiligenciaAnaliseReconsideracao;
	
	/** Status da diligência na fase de análise da etapa de reconsideração */
	private String statusDiligenciaAnaliseReconsideracao;
	
	/** Se houve mudança de área na fase de análise da etapa de reconsideração (SIM|NÃO) */
	private String houveMudancaAreaAnaliseReconsideracao;
	
	/** Nota para mestrado na fase de homologação da etapa de reconsideração */
	private Integer notaHomologacaoReconsideracaoMestrado;
	
	/** Se mestrado aprovado na fase de homologação da etapa de reconsideração (SIM|NÃO) */
	private String aprovadoHomologacaoReconsideracaoMestrado;
	
	/** Nota para doutorado na fase de homologação da etapa de reconsideração */
	private Integer notaHomologacaoReconsideracaoDoutorado;
	
	/** Se doutorado aprovado na fase de homologação da etapa de reconsideração (SIM|NÃO) */
	private String aprovadoHomologacaoReconsideracaoDoutorado;
	
	/** Se possui diligência na fase de homologação da etapa de reconsideração (SIM|NÃO) */
	private String possuiDiligenciaHomologacaoReconsideracao;
	
	/** Subtipos de diligência na fase de homologação da etapa de reconsideração separados por vírgula */
	private String subtiposDiligenciaHomologacaoReconsideracao;
	
	/** Status da diligência na fase de homologação da etapa de reconsideração */
	private String statusDiligenciaHomologacaoReconsideracao;
	
	/** Se houve mudança de área na fase de homologação da etapa de reconsideração (SIM|NÃO) */
	private String houveMudancaAreaHomologacaoReconsideracao;
	
	/** Data de recomendação da fase de homologação da etapa de reconsideração */
	private String dataRecomendacaoHomologacaoReconsideracao;
	
	/** Data de publicacao da fase de homologação da etapa de reconsideração */
	private String dataPublicacaoHomologacaoReconsideracao;
	
	/** Aprovada pela fase de homologação da etapa de reconsideração (SIM|NÃO) */
	private String aprovadaHomologacaoReconsideracao;
	
	/** Se a proposta teve recurso (SIM|NÃO) */
	private String teveRecurso;
	
	/** Nota do recurso para mestrado */
	private Integer notaRecursoMestrado;
	
	/** Nota do recurso para doutorado */
	private Integer notaRecursoDoutorado;
	
	/** Data de conclusão do processo */
	private String dataConclusaoProcesso;
	
	/** Resultado final do processo de proposição de curno novo */
	private String resultadoFinalAPCN;
	
	/** JSON com os dados da justificativa da 1ª Análise */
	private String jsonJustificativa1AAnalise;
	
	/** JSON com os dados da justificativa da 1ª Análise */
	private String jsonJustificativaReconsideracao;
	
	/** Nome do relator do parecer final do CTC na primeira análise */
	private String nomeRelatorCTC1AAnalise;
	
	/** Nome do relator do parecer final do CTC na reconsideração */
	private String nomeRelatorCTCReconsideracao;

	public Long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public Long getAnoProposta() {
		return anoProposta;
	}
	
	public String getNumeroPropostaAno() {
		return getNumeroProposta() + "/" + getAnoProposta();
	}

	public void setAnoProposta(Long anoProposta) {
		this.anoProposta = anoProposta;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getNomeCursos() {
		return nomeCursos;
	}

	public void setNomeCursos(String nomeCursos) {
		this.nomeCursos = nomeCursos;
	}

	public String getNivelCursos() {
		return nivelCursos;
	}

	public void setNivelCursos(String nivelCursos) {
		this.nivelCursos = nivelCursos;
	}

	public String getHistoricoCursos() {
		return historicoCursos;
	}

	public void setHistoricoCursos(String historicoCursos) {
		this.historicoCursos = historicoCursos;
	}

	public String getCodigoCursoVinculado() {
		return codigoCursoVinculado;
	}

	public void setCodigoCursoVinculado(String codigoCursoVinculado) {
		this.codigoCursoVinculado = codigoCursoVinculado;
	}

	public String getProgramaRecomendado() {
		return programaRecomendado;
	}

	public void setProgramaRecomendado(String programaRecomendado) {
		this.programaRecomendado = programaRecomendado;
	}

	public String getCodigoProgramaVinculado() {
		return codigoProgramaVinculado;
	}

	public void setCodigoProgramaVinculado(String codigoProgramaVinculado) {
		this.codigoProgramaVinculado = codigoProgramaVinculado;
	}

	public String getEtapaAvaliacao() {
		return etapaAvaliacao;
	}

	public void setEtapaAvaliacao(String etapaAvaliacao) {
		this.etapaAvaliacao = etapaAvaliacao;
	}

	public String getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(String instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getSiglaInstituicaoEnsino() {
		return siglaInstituicaoEnsino;
	}

	public void setSiglaInstituicaoEnsino(String siglaInstituicaoEnsino) {
		this.siglaInstituicaoEnsino = siglaInstituicaoEnsino;
	}

	public String getUfInstituicaoEnsino() {
		return ufInstituicaoEnsino;
	}

	public void setUfInstituicaoEnsino(String ufInstituicaoEnsino) {
		this.ufInstituicaoEnsino = ufInstituicaoEnsino;
	}

	public String getRegiaoInstituicaoEnsino() {
		return regiaoInstituicaoEnsino;
	}

	public void setRegiaoInstituicaoEnsino(String regiaoInstituicaoEnsino) {
		this.regiaoInstituicaoEnsino = regiaoInstituicaoEnsino;
	}

	public String getIdentificadorProReitor() {
		return identificadorProReitor;
	}

	public void setIdentificadorProReitor(String identificadorProReitor) {
		this.identificadorProReitor = identificadorProReitor;
	}

	public String getNomeProReitor() {
		return nomeProReitor;
	}

	public void setNomeProReitor(String nomeProReitor) {
		this.nomeProReitor = nomeProReitor;
	}

	public String getDddTelefoneProReitor() {
		return dddTelefoneProReitor;
	}

	public void setDddTelefoneProReitor(String dddTelefoneProReitor) {
		this.dddTelefoneProReitor = dddTelefoneProReitor;
	}

	public String getNumeroTelefoneProReitor() {
		return numeroTelefoneProReitor;
	}

	public void setNumeroTelefoneProReitor(String numeroTelefoneProReitor) {
		this.numeroTelefoneProReitor = numeroTelefoneProReitor;
	}

	public String getEmailProReitor() {
		return emailProReitor;
	}

	public void setEmailProReitor(String emailProReitor) {
		this.emailProReitor = emailProReitor;
	}

	public String getIdentificadorCoordenador() {
		return identificadorCoordenador;
	}

	public void setIdentificadorCoordenador(String identificadorCoordenador) {
		this.identificadorCoordenador = identificadorCoordenador;
	}

	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}

	public String getDddTelefoneCoordenador() {
		return dddTelefoneCoordenador;
	}

	public void setDddTelefoneCoordenador(String dddTelefoneCoordenador) {
		this.dddTelefoneCoordenador = dddTelefoneCoordenador;
	}

	public String getNumeroTelefoneCoordenador() {
		return numeroTelefoneCoordenador;
	}

	public void setNumeroTelefoneCoordenador(String numeroTelefoneCoordenador) {
		this.numeroTelefoneCoordenador = numeroTelefoneCoordenador;
	}

	public String getEmailCoordenador() {
		return emailCoordenador;
	}

	public void setEmailCoordenador(String emailCoordenador) {
		this.emailCoordenador = emailCoordenador;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
	
	public String getColegio() {
		return colegio;
	}

	public void setColegio(String colegio) {
		this.colegio = colegio;
	}

	public String getAreaBasica() {
		return areaBasica;
	}

	public void setAreaBasica(String areaBasica) {
		this.areaBasica = areaBasica;
	}

	public String getGrandeArea() {
		return grandeArea;
	}

	public void setGrandeArea(String grandeArea) {
		this.grandeArea = grandeArea;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}
	
	public String getModalidadeEnsino() {
		return modalidadeEnsino;
	}

	public void setModalidadeEnsino(String modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}

	public String getSituacaoProposta() {
		return situacaoProposta;
	}

	public void setSituacaoProposta(String situacaoProposta) {
		this.situacaoProposta = situacaoProposta;
	}

	public String getPropostaEmAssociacao() {
		return propostaEmAssociacao;
	}

	public void setPropostaEmAssociacao(String propostaEmAssociacao) {
		this.propostaEmAssociacao = propostaEmAssociacao;
	}

	public String getSituacaoFichaAvaliacao() {
		return situacaoFichaAvaliacao;
	}

	public void setSituacaoFichaAvaliacao(String situacaoFichaAvaliacao) {
		this.situacaoFichaAvaliacao = situacaoFichaAvaliacao;
	}
	
	public String getNotaMestrado() {
		return notaMestrado;
	}

	public void setNotaMestrado(String notaMestrado) {
		this.notaMestrado = notaMestrado;
	}

	public Integer getNotaAnaliseAvaliacaoMestrado() {
		return notaAnaliseAvaliacaoMestrado;
	}

	public void setNotaAnaliseAvaliacaoMestrado(Integer notaAnaliseAvaliacaoMestrado) {
		this.notaAnaliseAvaliacaoMestrado = notaAnaliseAvaliacaoMestrado;
	}

	public String getAprovadoAnaliseAvaliacaoMestrado() {
		return aprovadoAnaliseAvaliacaoMestrado;
	}

	public void setAprovadoAnaliseAvaliacaoMestrado(String aprovadoAnaliseAvaliacaoMestrado) {
		this.aprovadoAnaliseAvaliacaoMestrado = aprovadoAnaliseAvaliacaoMestrado;
	}

	public Integer getNotaAnaliseAvaliacaoDoutorado() {
		return notaAnaliseAvaliacaoDoutorado;
	}

	public void setNotaAnaliseAvaliacaoDoutorado(Integer notaAnaliseAvaliacaoDoutorado) {
		this.notaAnaliseAvaliacaoDoutorado = notaAnaliseAvaliacaoDoutorado;
	}

	public String getAprovadoAnaliseAvaliacaoDoutorado() {
		return aprovadoAnaliseAvaliacaoDoutorado;
	}

	public void setAprovadoAnaliseAvaliacaoDoutorado(String aprovadoAnaliseAvaliacaoDoutorado) {
		this.aprovadoAnaliseAvaliacaoDoutorado = aprovadoAnaliseAvaliacaoDoutorado;
	}

	public String getPossuiDiligenciaAnaliseAvaliacao() {
		return possuiDiligenciaAnaliseAvaliacao;
	}

	public void setPossuiDiligenciaAnaliseAvaliacao(String possuiDiligenciaAnaliseAvaliacao) {
		this.possuiDiligenciaAnaliseAvaliacao = possuiDiligenciaAnaliseAvaliacao;
	}

	public String getSubtiposDiligenciaAnaliseAvaliacao() {
		return subtiposDiligenciaAnaliseAvaliacao;
	}

	public void setSubtiposDiligenciaAnaliseAvaliacao(String subtiposDiligenciaAnaliseAvaliacao) {
		this.subtiposDiligenciaAnaliseAvaliacao = subtiposDiligenciaAnaliseAvaliacao;
	}

	public String getStatusDiligenciaAnaliseAvaliacao() {
		return statusDiligenciaAnaliseAvaliacao;
	}

	public void setStatusDiligenciaAnaliseAvaliacao(String statusDiligenciaAnaliseAvaliacao) {
		this.statusDiligenciaAnaliseAvaliacao = statusDiligenciaAnaliseAvaliacao;
	}

	public String getHouveMudancaAreaAnaliseAvaliacao() {
		return houveMudancaAreaAnaliseAvaliacao;
	}

	public void setHouveMudancaAreaAnaliseAvaliacao(String houveMudancaAreaAnaliseAvaliacao) {
		this.houveMudancaAreaAnaliseAvaliacao = houveMudancaAreaAnaliseAvaliacao;
	}

	public Integer getNotaHomologacaoAvaliacaoMestrado() {
		return notaHomologacaoAvaliacaoMestrado;
	}

	public void setNotaHomologacaoAvaliacaoMestrado(Integer notaHomologacaoAvaliacaoMestrado) {
		this.notaHomologacaoAvaliacaoMestrado = notaHomologacaoAvaliacaoMestrado;
	}

	public String getAprovadoHomologacaoAvaliacaoMestrado() {
		return aprovadoHomologacaoAvaliacaoMestrado;
	}

	public void setAprovadoHomologacaoAvaliacaoMestrado(String aprovadoHomologacaoAvaliacaoMestrado) {
		this.aprovadoHomologacaoAvaliacaoMestrado = aprovadoHomologacaoAvaliacaoMestrado;
	}

	public Integer getNotaHomologacaoAvaliacaoDoutorado() {
		return notaHomologacaoAvaliacaoDoutorado;
	}

	public void setNotaHomologacaoAvaliacaoDoutorado(Integer notaHomologacaoAvaliacaoDoutorado) {
		this.notaHomologacaoAvaliacaoDoutorado = notaHomologacaoAvaliacaoDoutorado;
	}

	public String getAprovadoHomologacaoAvaliacaoDoutorado() {
		return aprovadoHomologacaoAvaliacaoDoutorado;
	}

	public void setAprovadoHomologacaoAvaliacaoDoutorado(String aprovadoHomologacaoAvaliacaoDoutorado) {
		this.aprovadoHomologacaoAvaliacaoDoutorado = aprovadoHomologacaoAvaliacaoDoutorado;
	}

	public String getPossuiDiligenciaHomologacaoAvaliacao() {
		return possuiDiligenciaHomologacaoAvaliacao;
	}

	public void setPossuiDiligenciaHomologacaoAvaliacao(String possuiDiligenciaHomologacaoAvaliacao) {
		this.possuiDiligenciaHomologacaoAvaliacao = possuiDiligenciaHomologacaoAvaliacao;
	}

	public String getSubtiposDiligenciaHomologacaoAvaliacao() {
		return subtiposDiligenciaHomologacaoAvaliacao;
	}

	public void setSubtiposDiligenciaHomologacaoAvaliacao(String subtiposDiligenciaHomologacaoAvaliacao) {
		this.subtiposDiligenciaHomologacaoAvaliacao = subtiposDiligenciaHomologacaoAvaliacao;
	}

	public String getStatusDiligenciaHomologacaoAvaliacao() {
		return statusDiligenciaHomologacaoAvaliacao;
	}

	public void setStatusDiligenciaHomologacaoAvaliacao(String statusDiligenciaHomologacaoAvaliacao) {
		this.statusDiligenciaHomologacaoAvaliacao = statusDiligenciaHomologacaoAvaliacao;
	}

	public String getHouveMudancaAreaHomologacaoAvaliacao() {
		return houveMudancaAreaHomologacaoAvaliacao;
	}

	public void setHouveMudancaAreaHomologacaoAvaliacao(String houveMudancaAreaHomologacaoAvaliacao) {
		this.houveMudancaAreaHomologacaoAvaliacao = houveMudancaAreaHomologacaoAvaliacao;
	}

	public String getDataRecomendacaoHomologacaoAvaliacao() {
		return dataRecomendacaoHomologacaoAvaliacao;
	}

	public void setDataRecomendacaoHomologacaoAvaliacao(String dataRecomendacaoHomologacaoAvaliacao) {
		this.dataRecomendacaoHomologacaoAvaliacao = dataRecomendacaoHomologacaoAvaliacao;
	}

	public String getDataPublicacaoHomologacaoAvaliacao() {
		return dataPublicacaoHomologacaoAvaliacao;
	}

	public void setDataPublicacaoHomologacaoAvaliacao(String dataPublicacaoHomologacaoAvaliacao) {
		this.dataPublicacaoHomologacaoAvaliacao = dataPublicacaoHomologacaoAvaliacao;
	}

	public String getAprovadaHomologacaoAvaliacao() {
		return aprovadaHomologacaoAvaliacao;
	}

	public void setAprovadaHomologacaoAvaliacao(String aprovadaHomologacaoAvaliacao) {
		this.aprovadaHomologacaoAvaliacao = aprovadaHomologacaoAvaliacao;
	}

	public String getTeveReconsideracao() {
		return teveReconsideracao;
	}

	public void setTeveReconsideracao(String teveReconsideracao) {
		this.teveReconsideracao = teveReconsideracao;
	}

	public String getSituacaoFichaReconsideracao() {
		return situacaoFichaReconsideracao;
	}

	public void setSituacaoFichaReconsideracao(String situacaoFichaReconsideracao) {
		this.situacaoFichaReconsideracao = situacaoFichaReconsideracao;
	}

	public Integer getNotaAnaliseReconsideracaoMestrado() {
		return notaAnaliseReconsideracaoMestrado;
	}

	public void setNotaAnaliseReconsideracaoMestrado(Integer notaAnaliseReconsideracaoMestrado) {
		this.notaAnaliseReconsideracaoMestrado = notaAnaliseReconsideracaoMestrado;
	}

	public String getAprovadoAnaliseReconsideracaoMestrado() {
		return aprovadoAnaliseReconsideracaoMestrado;
	}

	public void setAprovadoAnaliseReconsideracaoMestrado(String aprovadoAnaliseReconsideracaoMestrado) {
		this.aprovadoAnaliseReconsideracaoMestrado = aprovadoAnaliseReconsideracaoMestrado;
	}

	public Integer getNotaAnaliseReconsideracaoDoutorado() {
		return notaAnaliseReconsideracaoDoutorado;
	}

	public void setNotaAnaliseReconsideracaoDoutorado(Integer notaAnaliseReconsideracaoDoutorado) {
		this.notaAnaliseReconsideracaoDoutorado = notaAnaliseReconsideracaoDoutorado;
	}

	public String getAprovadoAnaliseReconsideracaoDoutorado() {
		return aprovadoAnaliseReconsideracaoDoutorado;
	}

	public void setAprovadoAnaliseReconsideracaoDoutorado(String aprovadoAnaliseReconsideracaoDoutorado) {
		this.aprovadoAnaliseReconsideracaoDoutorado = aprovadoAnaliseReconsideracaoDoutorado;
	}

	public String getPossuiDiligenciaAnaliseReconsideracao() {
		return possuiDiligenciaAnaliseReconsideracao;
	}

	public void setPossuiDiligenciaAnaliseReconsideracao(String possuiDiligenciaAnaliseReconsideracao) {
		this.possuiDiligenciaAnaliseReconsideracao = possuiDiligenciaAnaliseReconsideracao;
	}

	public String getSubtiposDiligenciaAnaliseReconsideracao() {
		return subtiposDiligenciaAnaliseReconsideracao;
	}

	public void setSubtiposDiligenciaAnaliseReconsideracao(String subtiposDiligenciaAnaliseReconsideracao) {
		this.subtiposDiligenciaAnaliseReconsideracao = subtiposDiligenciaAnaliseReconsideracao;
	}

	public String getStatusDiligenciaAnaliseReconsideracao() {
		return statusDiligenciaAnaliseReconsideracao;
	}

	public void setStatusDiligenciaAnaliseReconsideracao(String statusDiligenciaAnaliseReconsideracao) {
		this.statusDiligenciaAnaliseReconsideracao = statusDiligenciaAnaliseReconsideracao;
	}

	public String getHouveMudancaAreaAnaliseReconsideracao() {
		return houveMudancaAreaAnaliseReconsideracao;
	}

	public void setHouveMudancaAreaAnaliseReconsideracao(String houveMudancaAreaAnaliseReconsideracao) {
		this.houveMudancaAreaAnaliseReconsideracao = houveMudancaAreaAnaliseReconsideracao;
	}

	public Integer getNotaHomologacaoReconsideracaoMestrado() {
		return notaHomologacaoReconsideracaoMestrado;
	}

	public void setNotaHomologacaoReconsideracaoMestrado(Integer notaHomologacaoReconsideracaoMestrado) {
		this.notaHomologacaoReconsideracaoMestrado = notaHomologacaoReconsideracaoMestrado;
	}

	public String getAprovadoHomologacaoReconsideracaoMestrado() {
		return aprovadoHomologacaoReconsideracaoMestrado;
	}

	public void setAprovadoHomologacaoReconsideracaoMestrado(String aprovadoHomologacaoReconsideracaoMestrado) {
		this.aprovadoHomologacaoReconsideracaoMestrado = aprovadoHomologacaoReconsideracaoMestrado;
	}

	public Integer getNotaHomologacaoReconsideracaoDoutorado() {
		return notaHomologacaoReconsideracaoDoutorado;
	}

	public void setNotaHomologacaoReconsideracaoDoutorado(Integer notaHomologacaoReconsideracaoDoutorado) {
		this.notaHomologacaoReconsideracaoDoutorado = notaHomologacaoReconsideracaoDoutorado;
	}

	public String getAprovadoHomologacaoReconsideracaoDoutorado() {
		return aprovadoHomologacaoReconsideracaoDoutorado;
	}

	public void setAprovadoHomologacaoReconsideracaoDoutorado(String aprovadoHomologacaoReconsideracaoDoutorado) {
		this.aprovadoHomologacaoReconsideracaoDoutorado = aprovadoHomologacaoReconsideracaoDoutorado;
	}

	public String getPossuiDiligenciaHomologacaoReconsideracao() {
		return possuiDiligenciaHomologacaoReconsideracao;
	}

	public void setPossuiDiligenciaHomologacaoReconsideracao(String possuiDiligenciaHomologacaoReconsideracao) {
		this.possuiDiligenciaHomologacaoReconsideracao = possuiDiligenciaHomologacaoReconsideracao;
	}

	public String getSubtiposDiligenciaHomologacaoReconsideracao() {
		return subtiposDiligenciaHomologacaoReconsideracao;
	}

	public void setSubtiposDiligenciaHomologacaoReconsideracao(String subtiposDiligenciaHomologacaoReconsideracao) {
		this.subtiposDiligenciaHomologacaoReconsideracao = subtiposDiligenciaHomologacaoReconsideracao;
	}

	public String getStatusDiligenciaHomologacaoReconsideracao() {
		return statusDiligenciaHomologacaoReconsideracao;
	}

	public void setStatusDiligenciaHomologacaoReconsideracao(String statusDiligenciaHomologacaoReconsideracao) {
		this.statusDiligenciaHomologacaoReconsideracao = statusDiligenciaHomologacaoReconsideracao;
	}

	public String getHouveMudancaAreaHomologacaoReconsideracao() {
		return houveMudancaAreaHomologacaoReconsideracao;
	}

	public void setHouveMudancaAreaHomologacaoReconsideracao(String houveMudancaAreaHomologacaoReconsideracao) {
		this.houveMudancaAreaHomologacaoReconsideracao = houveMudancaAreaHomologacaoReconsideracao;
	}

	public String getDataRecomendacaoHomologacaoReconsideracao() {
		return dataRecomendacaoHomologacaoReconsideracao;
	}

	public void setDataRecomendacaoHomologacaoReconsideracao(String dataRecomendacaoHomologacaoReconsideracao) {
		this.dataRecomendacaoHomologacaoReconsideracao = dataRecomendacaoHomologacaoReconsideracao;
	}

	public String getDataPublicacaoHomologacaoReconsideracao() {
		return dataPublicacaoHomologacaoReconsideracao;
	}

	public void setDataPublicacaoHomologacaoReconsideracao(String dataPublicacaoHomologacaoReconsideracao) {
		this.dataPublicacaoHomologacaoReconsideracao = dataPublicacaoHomologacaoReconsideracao;
	}

	public String getAprovadaHomologacaoReconsideracao() {
		return aprovadaHomologacaoReconsideracao;
	}

	public void setAprovadaHomologacaoReconsideracao(String aprovadaHomologacaoReconsideracao) {
		this.aprovadaHomologacaoReconsideracao = aprovadaHomologacaoReconsideracao;
	}

	public String getTeveRecurso() {
		return teveRecurso;
	}

	public void setTeveRecurso(String teveRecurso) {
		this.teveRecurso = teveRecurso;
	}

	public Integer getNotaRecursoMestrado() {
		return notaRecursoMestrado;
	}

	public void setNotaRecursoMestrado(Integer notaRecursoMestrado) {
		this.notaRecursoMestrado = notaRecursoMestrado;
	}

	public Integer getNotaRecursoDoutorado() {
		return notaRecursoDoutorado;
	}

	public void setNotaRecursoDoutorado(Integer notaRecursoDoutorado) {
		this.notaRecursoDoutorado = notaRecursoDoutorado;
	}

	public String getDataConclusaoProcesso() {
		return dataConclusaoProcesso;
	}

	public void setDataConclusaoProcesso(String dataConclusaoProcesso) {
		this.dataConclusaoProcesso = dataConclusaoProcesso;
	}

	public String getResultadoFinalAPCN() {
		return resultadoFinalAPCN;
	}

	public void setResultadoFinalAPCN(String resultadoFinalAPCN) {
		this.resultadoFinalAPCN = resultadoFinalAPCN;
	}

	public String getMunicipioInstituicaoEnsino() {
		return municipioInstituicaoEnsino;
	}

	public void setMunicipioInstituicaoEnsino(String municipioInstituicaoEnsino) {
		this.municipioInstituicaoEnsino = municipioInstituicaoEnsino;
	}
	
	public String getTelefoneProReitorFormatado() {
		if (ValidatorUtil.isNotEmpty(getDddTelefoneProReitor()) && ValidatorUtil.isNotEmpty(getNumeroTelefoneProReitor())) {
			return "(" + getDddTelefoneProReitor() + ")" + getNumeroTelefoneProReitor();
		}
		return null;
	}
	
	public String getTelefoneCoordenadorFormatado() {
		if (ValidatorUtil.isNotEmpty(getDddTelefoneCoordenador()) && ValidatorUtil.isNotEmpty(getNumeroTelefoneCoordenador())) {
			return "(" + getDddTelefoneCoordenador() + ")" + getNumeroTelefoneCoordenador();
		}
		return null;
	}

	public String getJustificativaProReitor() {
		return justificativaProReitor;
	}

	public void setJustificativaProReitor(String justificativaProReitor) {
		this.justificativaProReitor = justificativaProReitor;
	}

	public Long getSequencial() {
		return sequencial;
	}
	
	public String getNotaAnaliseAvaliacaoMestradoDoutorado() {
		if (getNivelCursos() != null) {
			if (getNivelCursos().equals("ME/DO")) {
				return (ValidatorUtil.isEmpty(getNotaAnaliseAvaliacaoMestrado()) ? "?" : getNotaAnaliseAvaliacaoMestrado().toString())
						+ "/"
						+ (ValidatorUtil.isEmpty(getNotaAnaliseAvaliacaoDoutorado()) ? "?" : getNotaAnaliseAvaliacaoDoutorado().toString());
			} else if (getNivelCursos().equals("ME")) {
				return (ValidatorUtil.isEmpty(getNotaAnaliseAvaliacaoMestrado()) ? "" : getNotaAnaliseAvaliacaoMestrado().toString());
			} else if (getNivelCursos().equals("DO")) {
				return (ValidatorUtil.isEmpty(getNotaAnaliseAvaliacaoDoutorado()) ? "" : getNotaAnaliseAvaliacaoDoutorado().toString());
			}
		}
		return null;
	}
	
	public String getNotaHomologacaoAvaliacaoMestradoDoutorado() {
		if (getNivelCursos() != null) {
			if (getNivelCursos().equals("ME/DO")) {
				return (ValidatorUtil.isEmpty(getNotaHomologacaoAvaliacaoMestrado()) ? "?" : getNotaHomologacaoAvaliacaoMestrado().toString())
						+ "/"
						+ (ValidatorUtil.isEmpty(getNotaHomologacaoAvaliacaoDoutorado()) ? "?" : getNotaHomologacaoAvaliacaoDoutorado().toString());
			} else if (getNivelCursos().equals("ME")) {
				return (ValidatorUtil.isEmpty(getNotaHomologacaoAvaliacaoMestrado()) ? "" : getNotaHomologacaoAvaliacaoMestrado().toString());
			} else if (getNivelCursos().equals("DO")) {
				return (ValidatorUtil.isEmpty(getNotaHomologacaoAvaliacaoDoutorado()) ? "" : getNotaHomologacaoAvaliacaoDoutorado().toString());
			}			
		}
		return null;
	}
	
	public String getNotaAnaliseReconsideracaoMestradoDoutorado() {
		if (getNivelCursos() != null) {
			if (getNivelCursos().equals("ME/DO")) {
				return (ValidatorUtil.isEmpty(getNotaAnaliseReconsideracaoMestrado()) ? "?" : getNotaAnaliseReconsideracaoMestrado().toString())
						+ "/"
						+ (ValidatorUtil.isEmpty(getNotaAnaliseReconsideracaoDoutorado()) ? "?" : getNotaAnaliseReconsideracaoDoutorado().toString());
			} else if (getNivelCursos().equals("ME")) {
				return (ValidatorUtil.isEmpty(getNotaAnaliseReconsideracaoMestrado()) ? "" : getNotaAnaliseReconsideracaoMestrado().toString());
			} else if (getNivelCursos().equals("DO")) {
				return (ValidatorUtil.isEmpty(getNotaAnaliseReconsideracaoDoutorado()) ? "" : getNotaAnaliseReconsideracaoDoutorado().toString());
			}
		}
		return null;
	}
	
	public String getNotaHomologacaoReconsideracaoMestradoDoutorado() {
		if (getNivelCursos() != null) {
			if (getNivelCursos().equals("ME/DO")) {
				return (ValidatorUtil.isEmpty(getNotaHomologacaoReconsideracaoMestrado()) ? "?" : getNotaHomologacaoReconsideracaoMestrado().toString())
						+ "/"
						+ (ValidatorUtil.isEmpty(getNotaHomologacaoReconsideracaoDoutorado()) ? "?" : getNotaHomologacaoReconsideracaoDoutorado().toString());
			} else if (getNivelCursos().equals("ME")) {
				return (ValidatorUtil.isEmpty(getNotaHomologacaoReconsideracaoMestrado()) ? "" : getNotaHomologacaoReconsideracaoMestrado().toString());
			} else if (getNivelCursos().equals("DO")) {
				return (ValidatorUtil.isEmpty(getNotaHomologacaoReconsideracaoDoutorado()) ? "" : getNotaHomologacaoReconsideracaoDoutorado().toString());
			}
		}
		return null;
	}

	public void setSequencial(Long sequencial) {
		this.sequencial = sequencial;
	}

	public String getJsonJustificativa1AAnalise() {
		return jsonJustificativa1AAnalise;
	}

	public void setJsonJustificativa1AAnalise(String jsonJustificativa1AAnalise) {
		this.jsonJustificativa1AAnalise = jsonJustificativa1AAnalise;
	}

	public String getJsonJustificativaReconsideracao() {
		return jsonJustificativaReconsideracao;
	}

	public void setJsonJustificativaReconsideracao(String jsonJustificativaReconsideracao) {
		this.jsonJustificativaReconsideracao = jsonJustificativaReconsideracao;
	}

	public String getNomeRelatorCTC1AAnalise() {
		return nomeRelatorCTC1AAnalise;
	}

	public void setNomeRelatorCTC1AAnalise(String nomeRelatorCTC1AAnalise) {
		this.nomeRelatorCTC1AAnalise = nomeRelatorCTC1AAnalise;
	}

	public String getNomeRelatorCTCReconsideracao() {
		return nomeRelatorCTCReconsideracao;
	}

	public void setNomeRelatorCTCReconsideracao(String nomeRelatorCTCReconsideracao) {
		this.nomeRelatorCTCReconsideracao = nomeRelatorCTCReconsideracao;
	}

	public String getIesAssociada() {
		return iesAssociada;
	}

	public void setIesAssociada(String iesAssociada) {
		this.iesAssociada = iesAssociada;
	}

	public String getSgIesAssociada() {
		return sgIesAssociada;
	}

	public void setSgIesAssociada(String sgIesAssociada) {
		this.sgIesAssociada = sgIesAssociada;
	}

}
