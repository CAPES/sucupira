package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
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
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

public class StatusMigracaoDadosPrograma{

	private long idProgramaOrigem;
	
	private long idProgramaDestino;
	
	private long idIesOrigem;
	
	private long idIesDestino;
	
	private long idCursoOrigem;
	
	private TipoMigracaoPrograma tipo;
	
	private ConcurrentMap<Class<? extends PersistDB>, ConcurrentMap<Long,Long>> dados;
	
	private ConcurrentMap<Long,Long> programa;
	
	private ConcurrentMap<Long,Long> programaIes;
	
	private ConcurrentMap<Long,Long> cursos;
	
	private ConcurrentMap<Long,Long> areasConcentracao;
	
	private ConcurrentMap<Long,Long> linhasPesquisa;
	
	private ConcurrentMap<Long,Long> financiadores;
	
	private ConcurrentMap<Long,Long> formularios;
	
	private ConcurrentMap<Long,Long> projetosPesquisa;
	
	private ConcurrentMap<Long,Long> disciplinas;
	
	private ConcurrentMap<Long,Long> turmas;
	
	private ConcurrentMap<Long,Long> docentes;
	
	private ConcurrentMap<Long,Long> discentes;
	
	private ConcurrentMap<Long,Long> producoes;
	
	private ConcurrentMap<Long,Long> producoesRelevantes;
	
	private ConcurrentMap<Long,Long> trabalhosConclusao;
	
	private ConcurrentMap<Long,Long> participantes;
	
	private MigracaoPrograma migracao;
	
	private ConcurrentMap<Class<? extends PersistDB>, Boolean> erro;
	
	private ConcurrentMap<Class<? extends PersistDB>, ListaMensagemNegocio> msgErro;
	
	private boolean concluido;
	
	public StatusMigracaoDadosPrograma() {}
	
	public StatusMigracaoDadosPrograma(MigracaoPrograma migracao) {
		this.migracao = migracao;
		this.idProgramaOrigem = ValidatorUtil.isNotEmpty(migracao.getProgramaOrigem()) ? migracao.getProgramaOrigem().getId() : 0; 
		this.idProgramaDestino = ValidatorUtil.isNotEmpty(migracao.getProgramaDestino()) ? migracao.getProgramaDestino().getId() : 0;
		this.idIesOrigem = ValidatorUtil.isNotEmpty(migracao.getIesOrigem()) ? migracao.getIesOrigem().getId() : 0; 
		this.idIesDestino = ValidatorUtil.isNotEmpty(migracao.getIesDestino()) ? migracao.getIesDestino().getId() : 0; 
		this.idCursoOrigem = ValidatorUtil.isNotEmpty(migracao.getCursoOrigem()) ? migracao.getCursoOrigem().getId() : 0; 
		this.tipo = migracao.getTipo();
		
		this.erro = new ConcurrentHashMap<>();
		this.msgErro = new ConcurrentHashMap<>();
		
		populaDados(migracao);
	}

	private void populaDados(MigracaoPrograma migracao) {
		dados = new ConcurrentHashMap<>();
		
		dados.putIfAbsent(Programa.class, new ConcurrentHashMap<Long,Long>());
		dados.get(Programa.class).put(idProgramaOrigem, 0L);
		
		dados.putIfAbsent(ProgramaInstituicaoEnsino.class, new ConcurrentHashMap<Long,Long>());
		
		dados.putIfAbsent(Curso.class, new ConcurrentHashMap<Long,Long>());
		
		if (ValidatorUtil.isNotEmpty(migracao.getAreasConcentracao())){
			dados.putIfAbsent(AreaConcentracaoPrograma.class, new ConcurrentHashMap<Long,Long>());
			for (AreaConcentracaoPrograma area : migracao.getAreasConcentracao())
				dados.get(AreaConcentracaoPrograma.class).put(area.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getLinhasPesquisa())){
			dados.putIfAbsent(LinhaPesquisa.class, new ConcurrentHashMap<Long,Long>());
			for (LinhaPesquisa linha : migracao.getLinhasPesquisa())
				dados.get(LinhaPesquisa.class).put(linha.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getFinanciadores())){
			dados.putIfAbsent(ProgramaFinanciador.class, new ConcurrentHashMap<Long,Long>());
			for (ProgramaFinanciador financiador : migracao.getFinanciadores())
				dados.get(ProgramaFinanciador.class).put(financiador.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getFormularios())){
			dados.putIfAbsent(FormularioMetadadoPrograma.class, new ConcurrentHashMap<Long,Long>());
			for (FormularioMetadadoPrograma formulario : migracao.getFormularios())
				dados.get(FormularioMetadadoPrograma.class).put(formulario.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getProjetosPesquisa())){
			dados.putIfAbsent(ProjetoPesquisa.class, new ConcurrentHashMap<Long,Long>());
			for (ProjetoPesquisa projeto : migracao.getProjetosPesquisa())
				dados.get(ProjetoPesquisa.class).put(projeto.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getDisciplinas())){
			dados.putIfAbsent(Disciplina.class, new ConcurrentHashMap<Long,Long>());
			for (Disciplina disciplina : migracao.getDisciplinas())
				dados.get(Disciplina.class).put(disciplina.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getTurmas())){
			dados.putIfAbsent(Turma.class, new ConcurrentHashMap<Long,Long>());
			for (Turma turma : migracao.getTurmas())
				dados.get(Turma.class).put(turma.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getDocentes())){
			dados.putIfAbsent(Docente.class, new ConcurrentHashMap<Long,Long>());
			for (Docente docente : migracao.getDocentes())
				dados.get(Docente.class).put(docente.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getDiscentes())){
			dados.putIfAbsent(Discente.class, new ConcurrentHashMap<Long,Long>());
			for (Discente discente : migracao.getDiscentes())
				dados.get(Discente.class).put(discente.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getParticipantes())){
			dados.putIfAbsent(ParticipanteProgramaIes.class, new ConcurrentHashMap<Long,Long>());
			for (ParticipanteProgramaIes participante : migracao.getParticipantes())
				dados.get(ParticipanteProgramaIes.class).put(participante.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getProducoes())){
			dados.putIfAbsent(Producao.class, new ConcurrentHashMap<Long,Long>());
			for (Producao producao : migracao.getProducoes())
				dados.get(Producao.class).put(producao.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getProducoesRelevantes())){
			dados.putIfAbsent(ProducaoRelevante.class, new ConcurrentHashMap<Long,Long>());
			for (ProducaoRelevante producaoR : migracao.getProducoesRelevantes())
				dados.get(ProducaoRelevante.class).put(producaoR.getId(), 0L);
		}
		
		if (ValidatorUtil.isNotEmpty(migracao.getTrabalhosConclusao())){
			dados.putIfAbsent(TrabalhoConclusao.class, new ConcurrentHashMap<Long,Long>());
			for (TrabalhoConclusao trabalho : migracao.getTrabalhosConclusao())
				dados.get(TrabalhoConclusao.class).put(trabalho.getId(), 0L);
		}
	}
	
	public void populaMigracao(MigracaoPrograma migracao){
		this.migracao = migracao;
		this.idProgramaOrigem = ValidatorUtil.isNotEmpty(migracao.getProgramaOrigem()) ? migracao.getProgramaOrigem().getId() : 0; 
		this.idProgramaDestino = ValidatorUtil.isNotEmpty(migracao.getProgramaDestino()) ? migracao.getProgramaDestino().getId() : 0;
		this.idIesOrigem = ValidatorUtil.isNotEmpty(migracao.getIesOrigem()) ? migracao.getIesOrigem().getId() : 0; 
		this.idIesDestino = ValidatorUtil.isNotEmpty(migracao.getIesDestino()) ? migracao.getIesDestino().getId() : 0; 
		this.idCursoOrigem = ValidatorUtil.isNotEmpty(migracao.getCursoOrigem()) ? migracao.getCursoOrigem().getId() : 0; 
		this.tipo = migracao.getTipo();
	}
	
	public ConcurrentMap<Long, Long> getPrograma() {
		return programa;
	}

	public ConcurrentMap<Long, Long> getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ConcurrentMap<Long, Long> programaIes) {
		this.programaIes = programaIes;
	}

	public ConcurrentMap<Long, Long> getCursos() {
		return cursos;
	}

	public void setCursos(ConcurrentMap<Long, Long> cursos) {
		this.cursos = cursos;
	}

	public ConcurrentMap<Long, Long> getAreasConcentracao() {
		return areasConcentracao;
	}

	public void setAreasConcentracao(ConcurrentMap<Long, Long> areasConcentracao) {
		this.areasConcentracao = areasConcentracao;
	}

	public ConcurrentMap<Long, Long> getLinhasPesquisa() {
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(ConcurrentMap<Long, Long> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public ConcurrentMap<Long, Long> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(ConcurrentMap<Long, Long> financiadores) {
		this.financiadores = financiadores;
	}

	public ConcurrentMap<Long, Long> getFormularios() {
		return formularios;
	}

	public void setFormularios(ConcurrentMap<Long, Long> formularios) {
		this.formularios = formularios;
	}

	public ConcurrentMap<Long, Long> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(ConcurrentMap<Long, Long> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public ConcurrentMap<Long, Long> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(ConcurrentMap<Long, Long> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public ConcurrentMap<Long, Long> getTurmas() {
		return turmas;
	}

	public void setTurmas(ConcurrentMap<Long, Long> turmas) {
		this.turmas = turmas;
	}

	public ConcurrentMap<Long, Long> getDocentes() {
		return docentes;
	}

	public void setDocentes(ConcurrentMap<Long, Long> docentes) {
		this.docentes = docentes;
	}

	public ConcurrentMap<Long, Long> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(ConcurrentMap<Long, Long> discentes) {
		this.discentes = discentes;
	}

	public ConcurrentMap<Long, Long> getProducoes() {
		return producoes;
	}

	public void setProducoes(ConcurrentMap<Long, Long> producoes) {
		this.producoes = producoes;
	}

	public ConcurrentMap<Long, Long> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(ConcurrentMap<Long, Long> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public ConcurrentMap<Long, Long> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(ConcurrentMap<Long, Long> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public ConcurrentMap<Long, Long> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(ConcurrentMap<Long, Long> participantes) {
		this.participantes = participantes;
	}

	public void setPrograma(ConcurrentMap<Long, Long> programa) {
		this.programa = programa;
	}

	public long getIdProgramaOrigem() {
		return idProgramaOrigem;
	}

	public void setIdProgramaOrigem(long idProgramaOrigem) {
		this.idProgramaOrigem = idProgramaOrigem;
	}

	public long getIdProgramaDestino() {
		return idProgramaDestino;
	}

	public void setIdProgramaDestino(long idProgramaDestino) {
		this.idProgramaDestino = idProgramaDestino;
	}

	public long getIdIesOrigem() {
		return idIesOrigem;
	}

	public void setIdIesOrigem(long idIesOrigem) {
		this.idIesOrigem = idIesOrigem;
	}

	public long getIdIesDestino() {
		return idIesDestino;
	}

	public void setIdIesDestino(long idIesDestino) {
		this.idIesDestino = idIesDestino;
	}

	public long getIdCursoOrigem() {
		return idCursoOrigem;
	}

	public void setIdCursoOrigem(long idCursoOrigem) {
		this.idCursoOrigem = idCursoOrigem;
	}

	public TipoMigracaoPrograma getTipo() {
		return tipo;
	}

	public void setTipo(TipoMigracaoPrograma tipo) {
		this.tipo = tipo;
	}

	public MigracaoPrograma getMigracao() {
		return migracao;
	}

	public void setMigracao(MigracaoPrograma migracao) {
		this.migracao = migracao;
	}

	public ConcurrentMap<Class<? extends PersistDB>, Boolean> getErro() {
		return erro;
	}

	public void setErro(ConcurrentMap<Class<? extends PersistDB>, Boolean> erro) {
		this.erro = erro;
	}

	public ConcurrentMap<Class<? extends PersistDB>, ListaMensagemNegocio> getMsgErro() {
		return msgErro;
	}

	public void setMsgErro(ConcurrentMap<Class<? extends PersistDB>, ListaMensagemNegocio> msgErro) {
		this.msgErro = msgErro;
	}

	public boolean isConcluido() {
		return concluido;
	}
	
	public void setConcluido(boolean concluido) {
		this.concluido = concluido;
	}
	
	public ConcurrentMap<Class<? extends PersistDB>, ConcurrentMap<Long, Long>> getDados() {
		return dados;
	}

	public void setDados(ConcurrentMap<Class<? extends PersistDB>, ConcurrentMap<Long, Long>> dados) {
		this.dados = dados;
	}

	public boolean isErroProcessamento(){
		return (erro != null && erro.containsValue(true));
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (idCursoOrigem ^ (idCursoOrigem >>> 32));
		result = prime * result + (int) (idIesDestino ^ (idIesDestino >>> 32));
		result = prime * result + (int) (idIesOrigem ^ (idIesOrigem >>> 32));
		result = prime * result + (int) (idProgramaDestino ^ (idProgramaDestino >>> 32));
		result = prime * result + (int) (idProgramaOrigem ^ (idProgramaOrigem >>> 32));
		result = prime * result + ((tipo == null) ? 0 : tipo.hashCode());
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
		StatusMigracaoDadosPrograma other = (StatusMigracaoDadosPrograma) obj;
		if (idCursoOrigem != other.idCursoOrigem)
			return false;
		if (idIesDestino != other.idIesDestino)
			return false;
		if (idIesOrigem != other.idIesOrigem)
			return false;
		if (idProgramaDestino != other.idProgramaDestino)
			return false;
		if (idProgramaOrigem != other.idProgramaOrigem)
			return false;
		if (tipo != other.tipo)
			return false;
		return true;
	}
	
}
