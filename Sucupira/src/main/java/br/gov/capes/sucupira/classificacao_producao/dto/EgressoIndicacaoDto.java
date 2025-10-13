package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.List;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class EgressoIndicacaoDto {
	
	private long idAddDiscente;
	
	private String nome;
	
	private String nivel;
	
	private int anoTitulacao;
	
	private int periodo;
	
	private long idIndicacao;
	
	private AddDiscente addDiscente;
	
	private List<AddDisciplinaTurmaDocente> turmas;
	
	private List<AddMembroProjeto> membroProjetos;
	
	private List<AddProducao> producoes;
	
	private List<AddBancaProducao> bancas;
	
	private TituloPessoaFisica titulo;
	
	private long idPrograma;
	
	private long idProgramaOrigem;

	private long idPessoa;
	
	private long idDiscente;
	
	public void dominioToDto(AddDiscente discente) {
		idAddDiscente = discente.getId();
		nome = discente.getNome();
		nivel = discente.getNmGrauAcademico();
		idPessoa = discente.getIdPessoa();
		if (discente.getIdSituacao() == DiscenteSituacao.TITULADO || discente.getIdSituacao() == DiscenteSituacao.MUDANCA_COM_DEFESA)
			anoTitulacao = CalendarUtil.getAno(discente.getDataSituacao());
	}
	
	public long getIdAddDiscente() {
		return idAddDiscente;
	}

	public void setIdAddDiscente(long idAddDiscente) {
		this.idAddDiscente = idAddDiscente;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public int getAnoTitulacao() {
		return anoTitulacao;
	}

	public void setAnoTitulacao(int anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}

	public int getPeriodo() {
		return periodo;
	}

	public void setPeriodo(int periodo) {
		this.periodo = periodo;
	}
	
	public String getDescricaoPeriodo() {
		if (periodo == 0)
			return "";
		
		return periodo + "º";
	}

	public long getIdIndicacao() {
		return idIndicacao;
	}

	public void setIdIndicacao(long idIndicacao) {
		this.idIndicacao = idIndicacao;
	}

	public List<AddDisciplinaTurmaDocente> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<AddDisciplinaTurmaDocente> turmas) {
		this.turmas = turmas;
	}

	public List<AddMembroProjeto> getMembroProjetos() {
		return membroProjetos;
	}

	public void setMembroProjetos(List<AddMembroProjeto> membroProjetos) {
		this.membroProjetos = membroProjetos;
	}

	public List<AddProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AddProducao> producoes) {
		this.producoes = producoes;
	}

	public List<AddBancaProducao> getBancas() {
		return bancas;
	}

	public void setBancas(List<AddBancaProducao> bancas) {
		this.bancas = bancas;
	}

	public TituloPessoaFisica getTitulo() {
		return titulo;
	}

	public void setTitulo(TituloPessoaFisica titulo) {
		this.titulo = titulo;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public long getIdProgramaOrigem() {
		return idProgramaOrigem;
	}

	public void setIdProgramaOrigem(long idProgramaOrigem) {
		this.idProgramaOrigem = idProgramaOrigem;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}
}
