package br.gov.capes.sucupira.mobile.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoCodigoDiscenteSituacao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade responsável pela manipulação de dados referente ao Detalhamento de Programa
 * 
 * @author Thiago Adelino
 *
 */
public class DetalhamentoProgramaDTO {

	private String nomeCoordenador;
	
	/** Indica o nome referente ao detalhamento de programa */
	private String nome;
	
	/** Indica o código referente ao detalhamento de programa */
	private String codigo;
	
	/** Indica a situação de detalhamento de programa */
	private String situacao;
	
	/** Indica o regime letivo */
	private String regimeLetivo;
	
	/** Indica o nome de área básica referente ao programa */
	private String nomeAreaBasica;
	
	/** Indica o nome da área de avaliação */
	private String nomeAreaAvaliacao;

	
	private List<CursoQuantitativoDTO> cursos;

	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getRegimeLetivo() {
		return regimeLetivo;
	}

	public void setRegimeLetivo(String regimeLetivo) {
		this.regimeLetivo = regimeLetivo;
	}

	public String getNomeAreaBasica() {
		return nomeAreaBasica;
	}

	public void setNomeAreaBasica(String nomeAreaBasica) {
		this.nomeAreaBasica = nomeAreaBasica;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}
	

	/**
	 * Método responsável pela conversão de dados referente ao programa de detalhamento
	 * 
	 * @param programa
	 * @param nmTipoRegimeLetivo 
	 */
	public void parseProgramaToDetalhamentoDTO(Programa programa, String nmTipoRegimeLetivo, Map<Long, String> conceitosCursos){
		setNome(programa.getNome().trim());
		setCodigo(programa.getCodigo().trim());
		setSituacao(programa.getSituacaoPrograma().getTipoSituacao().getDenominacao().trim());
		setRegimeLetivo(nmTipoRegimeLetivo);
		setNomeAreaBasica(programa.getAreaConhecimento().getNome().trim());
		setNomeAreaAvaliacao(programa.getAreaConhecimento().getAreaAvaliacao().getNome().trim());
		
		setCursos(new ArrayList<CursoQuantitativoDTO>());
		
		for(Curso c: programa.getCursos()){
			
			CursoQuantitativoDTO curso = new CursoQuantitativoDTO();	
			curso.setNomeNivel(c.getGrauAcademico().getDenominacao());
			curso.setEntradaAlunosFinalAnoAnterior(c.getAlunosAnoAnterior());
			curso.setEntradaAlunosNovos(c.getQtMatriculas());
			curso.setSaidaAlunosEntraramNestaOrdemAno(c.getAlunosSairamEntraram());
			curso.setConceitoCurso(conceitosCursos.get(c.getId()));
			
			Integer saidaAbandonou = c.getHashQuantSituacoes().get(TipoCodigoDiscenteSituacao.SAIDA.getId()).get(DiscenteSituacao.ABANDONADO);
			Integer saidaDesligado = c.getHashQuantSituacoes().get(TipoCodigoDiscenteSituacao.SAIDA.getId()).get(DiscenteSituacao.DESLIGADO);
			Integer saidaTitulado = c.getHashQuantSituacoes().get(TipoCodigoDiscenteSituacao.SAIDA.getId()).get(DiscenteSituacao.TITULADO);
			
			Integer saidaMudancaNivelComDefesa = c.getHashQuantSituacoes().get(TipoCodigoDiscenteSituacao.SAIDA.getId()).get(DiscenteSituacao.MUDANCA_COM_DEFESA);
			Integer saidaMudancaNivelSemDefesa = c.getHashQuantSituacoes().get(TipoCodigoDiscenteSituacao.SAIDA.getId()).get(DiscenteSituacao.MUDANCA_SEM_DEFESA);
			
			if(saidaAbandonou!=null)
				curso.setSaidaAbandonou(saidaAbandonou);
			
			if(saidaDesligado!=null)
				curso.setSaidaDesligado(saidaDesligado);
			
			if(saidaTitulado!=null)
				curso.setSaidaTitulado(saidaTitulado);
			
			if(saidaMudancaNivelComDefesa!=null)
				curso.setSaidaMudancaNivelComDefesa(saidaMudancaNivelComDefesa);
			
			if(saidaMudancaNivelSemDefesa!=null)
				curso.setSaidaMudancaNivelSemDefesa(saidaMudancaNivelSemDefesa);
			
			getCursos().add(curso);
		}
		
	}


	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}

	public List<CursoQuantitativoDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoQuantitativoDTO> cursos) {
		this.cursos = cursos;
	}
	
	
	
}
