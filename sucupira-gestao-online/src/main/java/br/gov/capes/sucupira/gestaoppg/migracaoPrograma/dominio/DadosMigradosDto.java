package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

public class DadosMigradosDto implements Serializable{

	private Map<Long,Long> areasConcentracao;
	
	private Map<Long,Long> linhasPesquisa;
	
	private Map<Long,Long> financiadores;
	
	private Map<Long,Long> formularios;
	
	private Map<Long,Long> projetosPesquisa;
	
	private Map<Long,Long> disciplinas;
	
	private Map<Long,Long> turmas;
	
	private Map<Long,Long> docentes;
	
	private Map<Long,Long> discentes;
	
	private Map<Long,Long> producoes;
	
	private Map<Long,Long> producoesRelevantes;
	
	private Map<Long,Long> trabalhosConclusao;
	
	private Map<Long,Long> participantes;
	
	private Map<Long,Long> conceitos;
	
	private Map<Long,Long> relacionamentos;
	
	private Map<Long,Long> programaIes;

	private Map<Long,Long> cursos;
	
	public DadosMigradosDto() {
		areasConcentracao = new HashMap<>();
		linhasPesquisa = new HashMap<>();
		financiadores = new HashMap<>();
		formularios = new HashMap<>();
		projetosPesquisa = new HashMap<>();
		disciplinas = new HashMap<>();
		turmas = new HashMap<>();
		docentes = new HashMap<>();
		discentes = new HashMap<>();
		producoes = new HashMap<>();
		producoesRelevantes = new HashMap<>();
		trabalhosConclusao = new HashMap<>();
		participantes = new HashMap<>();
		conceitos = new HashMap<>();
		relacionamentos = new HashMap<>();
		programaIes = new HashMap<>();
		cursos = new HashMap<>();
	}
	
	public void parseAll(Map<? extends PersistDB,? extends PersistDB>... itens){
		
		if (ValidatorUtil.isNotEmpty(itens)){
			for (int i = 0; i < itens.length; i++)
				parse(itens[i]);
		}
		
	}
	
	public void parse(Map<? extends PersistDB,? extends PersistDB> itens){
		if (ValidatorUtil.isNotEmpty(itens)){
			
			PersistDB item = itens.keySet().iterator().next();
			
			if (item instanceof AreaConcentracaoPrograma){
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					areasConcentracao.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof LinhaPesquisa) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					linhasPesquisa.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof ProgramaFinanciador) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					financiadores.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof FormularioMetadadoPrograma) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					formularios.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof ProjetoPesquisa) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					projetosPesquisa.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof Disciplina) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					disciplinas.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof Turma) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					turmas.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof Docente) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					docentes.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof Discente) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					discentes.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof Producao) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					producoes.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof ProducaoRelevante) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					producoesRelevantes.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof TrabalhoConclusao) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					trabalhosConclusao.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof ParticipanteProgramaIes) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					participantes.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof GrauAcademico) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					conceitos.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof RelacionamentoPessoa) {
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					relacionamentos.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof ProgramaInstituicaoEnsino){
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					programaIes.put(pares.getKey().getId(), pares.getValue().getId());
			} else if (item instanceof Curso){
				for (Entry<? extends PersistDB,? extends PersistDB> pares : itens.entrySet())
					cursos.put(pares.getKey().getId(), pares.getValue().getId());
			}
		}
	}
	
	public Map<Long,Long> getDadosByClasse(Class<? extends PersistDB> clazz){
			
		if (clazz.isAssignableFrom(AreaConcentracaoPrograma.class)){
			return areasConcentracao;
		} else if (clazz.isAssignableFrom(LinhaPesquisa.class)) {
			return linhasPesquisa;
		} else if (clazz.isAssignableFrom(ProgramaFinanciador.class)) {
			return financiadores;
		} else if (clazz.isAssignableFrom(FormularioMetadadoPrograma.class)) {
			return formularios;
		} else if (clazz.isAssignableFrom(ProjetoPesquisa.class)) {
			return projetosPesquisa;
		} else if (clazz.isAssignableFrom(Disciplina.class)) {
			return disciplinas;
		} else if (clazz.isAssignableFrom(Turma.class)) {
			return turmas;
		} else if (clazz.isAssignableFrom(Docente.class)) {
			return docentes;
		} else if (clazz.isAssignableFrom(Discente.class)) {
			return discentes;
		} else if (clazz.isAssignableFrom(Producao.class)) {
			return producoes;
		} else if (clazz.isAssignableFrom(ProducaoRelevante.class)) {
			return producoesRelevantes;
		} else if (clazz.isAssignableFrom(TrabalhoConclusao.class)) {
			return trabalhosConclusao;
		} else if (clazz.isAssignableFrom(ParticipanteProgramaIes.class)) {
			return participantes;
		} else if (clazz.isAssignableFrom(GrauAcademico.class)) {
			return conceitos;
		} else if (clazz.isAssignableFrom(RelacionamentoPessoa.class)) {
			return relacionamentos;
		} else if (clazz.isAssignableFrom(ProgramaInstituicaoEnsino.class)){
			return programaIes;
		} else if (clazz.isAssignableFrom(Curso.class)){
			return cursos;
		}
		
		return null;
	}
	
	public Map<Long, Long> getAreasConcentracao() {
		return areasConcentracao;
	}

	public void setAreasConcentracao(Map<Long, Long> areasConcentracao) {
		this.areasConcentracao = areasConcentracao;
	}

	public Map<Long, Long> getLinhasPesquisa() {
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(Map<Long, Long> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public Map<Long, Long> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(Map<Long, Long> financiadores) {
		this.financiadores = financiadores;
	}

	public Map<Long, Long> getFormularios() {
		return formularios;
	}

	public void setFormularios(Map<Long, Long> formularios) {
		this.formularios = formularios;
	}

	public Map<Long, Long> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(Map<Long, Long> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public Map<Long, Long> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(Map<Long, Long> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public Map<Long, Long> getTurmas() {
		return turmas;
	}

	public void setTurmas(Map<Long, Long> turmas) {
		this.turmas = turmas;
	}

	public Map<Long, Long> getDocentes() {
		return docentes;
	}

	public void setDocentes(Map<Long, Long> docentes) {
		this.docentes = docentes;
	}

	public Map<Long, Long> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(Map<Long, Long> discentes) {
		this.discentes = discentes;
	}

	public Map<Long, Long> getProducoes() {
		return producoes;
	}

	public void setProducoes(Map<Long, Long> producoes) {
		this.producoes = producoes;
	}

	public Map<Long, Long> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(Map<Long, Long> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public Map<Long, Long> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(Map<Long, Long> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public Map<Long, Long> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(Map<Long, Long> participantes) {
		this.participantes = participantes;
	}

	public Map<Long, Long> getConceitos() {
		return conceitos;
	}

	public void setConceitos(Map<Long, Long> conceitos) {
		this.conceitos = conceitos;
	}

	public Map<Long, Long> getRelacionamentos() {
		return relacionamentos;
	}

	public void setRelacionamentos(Map<Long, Long> relacionamentos) {
		this.relacionamentos = relacionamentos;
	}

	public Map<Long, Long> getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(Map<Long, Long> programaIes) {
		this.programaIes = programaIes;
	}

	public Map<Long, Long> getCursos() {
		return cursos;
	}

	public void setCursos(Map<Long, Long> cursos) {
		this.cursos = cursos;
	}
	
}