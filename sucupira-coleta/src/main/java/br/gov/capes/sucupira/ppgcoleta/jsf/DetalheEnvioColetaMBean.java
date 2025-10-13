package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.Collection;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosIndicacaoDestaqueDao;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDetalheProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddMembroProjetoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacaoTcc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.DadosIndicacaoDestaqueDto;

/**
 * Responsável por visualizar os detalhes dos dados já enviados pelo coleta.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@RequestScoped
public class DetalheEnvioColetaMBean extends ProgramaIesMBean<AddPrograma>{
	
	/** Responsável pelas consultas referente ao envio do coleta */
	@Inject
	private EnvioColetaDao envioColetaDao;
	
	/** Representa o calendário */
	private CalendarioEvento calendario;
	
	/** Representa os principais dados de programa */
	private AddProgramaIes programaIes;
	
	/** Representa os principais dados de curso */
	private AddCurso curso;
	
	/** Representa uma foto dos principais dados de linha de pesquisa, projeto e natureza de 
	 * pesquisa */
	private AddContexto contexto;

    private AddMinterDinter md;
	
	/** Representa uma foto dos principais dados de Disciplina */
	private AddDisciplina disciplina;
	
	/** Representa uma coleção com os principais dados de Curso associado a Disciplina */
	private Collection<AddCurso> cursosDisciplina;
	
	/** Representa uma coleção com os principais dados de Turma */
	private Collection<AddCurso> cursosTurma;
	
	/** Representa os principais dados de Turma */
	private AddDisciplinaTurmaDocente turma;
	
	/** Representa um conjunto com os principais dados de Docentes associados a Turma */
	private Collection<AddDisciplinaTurmaDocente> docentesTurma;
	
	/** Representa os principais dados de Discente */
	private AddDiscente discente;
	
	/** Representa os principais dados de Docente */
	private AddDocente docente;
	
	/** Representa os principais dados de Participante Externo */
	private AddParticipanteExterno participante;

	private AddPosDoc posDoc;

    private AddEgresso egresso;
	
	/** Representa os principais dados de Financiador */
	private AddFinanciador financiador;
	
	/** Representa os principais dados de produção intelectual e trabalho de conclusão */
	private AddProducao producao;
	
	/** Indica as áreas de concentração de curso */
	private Collection<String> areasConcentracaoCurso;
	
	/** Representa um conjunto com os principais dados de projeto de pesquisa */
	private Collection<AddContexto> projetosPesquisa;
	
	/** Representa uma coleção dos principais dados de membros de projeto */
	private Collection<AddMembroProjeto> membrosProjeto;
	
	/** Representa um conjunto com os principais dados de financiador de projeto */
	private Collection<AddFinanciadorProjeto> financiadoresProjeto;
	
	/** Representa um conjunto com os principais dados de orientadores */
	private Collection<AddOrientacao> orientadores;
	
	/** Representa um conjunto com os principais dados do tipo de participação */
	private Collection<AddTipoParticipacao> tiposParticipacao;
	
	/** Representa um conjunto com os principais dados do formulário de produção intelectual */
	private Collection<AddDetalheProducao> detalhes;
	
	/** Representa os principais dados do autor do trabalho de conclusão */
	private AddAutorProducao autorTcc;
	
	/** Representa os principais dados do orientador do trabalho de conclusão */
	private AddOrientacaoTcc orientadorTcc;
	
	/** Representa um conjunto com os principais dados do financiador de produção intelectual */
	private Collection<AddFinanciadorProducao> financiadoresProducao;
	
	/** Representa um conjunto com os principais dados dos membros da banca avaliadora de 
	 * uma produção intelectual */
	private Collection<AddBancaProducao> bancaProducao;

	/** Representa as produções associadas ao trabalho de conclusão */
	private List<AddTrabalhoProducao> producoresAssociadasTrabalho;
	
	private DadosIndicacaoDestaqueDto dadosIndicacaoDestaque;
	
	@Inject
	private DetalheProducaoHelper helper;
	
	/**
	 * Método responsável pela visualização das informações de uma Instituição de Ensino
	 * 
	 */
	public void viewIes() {
		long idProgramaIes = getParameterLong("idProgramaIes");
		getGenericDao().checkExitencia(AddProgramaIes.class, idProgramaIes);
		programaIes = envioColetaDao.findByPrimaryKey(AddProgramaIes.class, idProgramaIes);
	}
	
	/**
	 * Método responsável pelas visualização das informações de um Curso
	 *
	 */
	public void viewCurso()  {
		long idCurso = getParameterLong("idCurso");
		getGenericDao().checkExitencia(AddCurso.class, idCurso);
		
		curso = envioColetaDao.findByPrimaryKey(AddCurso.class, idCurso);
		areasConcentracaoCurso = envioColetaDao.findAreasConcentracaoByCurso(curso.getId());
	}
	
	/**
	 * Método responsável pelas visualização das informações da Linha de Pesquisa de um Programa
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewLinhaPesquisa() throws ContentNotFoundException{
		long idLinhaPesquisa = getParameterLong("idLinhaPesquisa");
		getGenericDao().checkExitencia(AddContexto.class, idLinhaPesquisa);
		
		contexto = envioColetaDao.findByPrimaryKey(AddContexto.class, idLinhaPesquisa);
		projetosPesquisa = envioColetaDao.findProjetosByLinhaPrograma(contexto.getAddPrograma().getId(), contexto.getIdLinhaPesquisa());
	}



    public void viewMinterDinter() throws ContentNotFoundException{
        long idAddMinterDinter = getParameterLong("idAddMinterDinter");
        getGenericDao().checkExitencia(AddMinterDinter.class, idAddMinterDinter);
        md = envioColetaDao.findByPrimaryKey(AddMinterDinter.class, idAddMinterDinter);
    }
	
	/**
	 * Método responsável pelas visualização das informações de um Projeto de Pesquisa
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewProjetoPesquisa() throws ContentNotFoundException{
		long idProjeto = getParameterLong("idProjeto");
		getGenericDao().checkExitencia(AddContexto.class, idProjeto);

		contexto = envioColetaDao.findByPrimaryKey(AddContexto.class, idProjeto);
		membrosProjeto = getDao(AddMembroProjetoDao.class).findByContexto(contexto.getId());
		financiadoresProjeto = envioColetaDao.findByField(AddFinanciadorProjeto.class, "addContexto.id", contexto.getId());
	}
	
	/**
	 * Método responsável pelas visualização das informações de um Disciplina
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewDisciplina() throws ContentNotFoundException{
		long idDisciplina = getParameterLong("idDisciplina");
		getGenericDao().checkExitencia(AddDisciplina.class, idDisciplina);
		
		disciplina = envioColetaDao.findByPrimaryKey(AddDisciplina.class, idDisciplina);
		cursosDisciplina = envioColetaDao.findCursosByProgramaDisciplina(disciplina.getAddPrograma().getId(), disciplina.getIdDisciplina());
	}
	
	/**
	 * Método responsável pelas visualização das informações de uma Turma
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewTurma() throws ContentNotFoundException{
		long idTurma = getParameterLong("idTurma");
		getGenericDao().checkExitencia(AddDisciplinaTurmaDocente.class, idTurma);
		
		turma = envioColetaDao.findByPrimaryKey(AddDisciplinaTurmaDocente.class, idTurma);
		cursosTurma = envioColetaDao.findCursosByProgramaTurma(turma.getAddPrograma().getId(), turma.getIdTurma());
		docentesTurma = envioColetaDao.findDocentesByProgramaTurma(turma.getAddPrograma().getId(), turma.getIdTurma());
	}
	
	/**
	 * Método responsável pelas visualização das informações de um Discente
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewDiscente() throws ContentNotFoundException{
		long idDiscente = getParameterLong("idDiscente");
		getGenericDao().checkExitencia(AddDiscente.class, idDiscente);
		
		discente = envioColetaDao.findByPrimaryKey(AddDiscente.class, idDiscente);
		orientadores = envioColetaDao.findOrientadoresByDiscente(discente.getId());
		discente.getBolsas().iterator();
	}
	
	/**
	 * Método responsável pelas visualização das informações de um Docente
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewDocente() throws ContentNotFoundException{
		long id_docente = getParameterLong("id_docente");
		getGenericDao().checkExitencia(AddDocente.class, id_docente);
		
		docente = envioColetaDao.findByPrimaryKey(AddDocente.class, id_docente);
		//Refresh Minter Dinter do docente
		docente.getAddDocenteMinterDinters();
		docente.getAddDocenteAfastamentos();
		docente.setCategorias(getGenericDao().findByField(AddCategoriaDocente.class, "addDocente.id", docente.getId(), "dataInicio", "desc"));		
		
		calendario = envioColetaDao.findByPrimaryKey(CalendarioEvento.class, docente.getAddPrograma().getCalendario().getId());
	}
	
	/**
	 * Método responsável pelas visualização das informações de um Participante Externo
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewParticipanteExterno() throws ContentNotFoundException{
		long idParticipante = getParameterLong("idParticipante");
		getGenericDao().checkExitencia(AddParticipanteExterno.class, idParticipante);
		
		participante = envioColetaDao.findByPrimaryKey(AddParticipanteExterno.class, idParticipante);
		tiposParticipacao = envioColetaDao.findByField(AddTipoParticipacao.class, "addParticipante.id", participante.getId());
	}

	public void viewPosDoc() throws ContentNotFoundException {
		long idPosDoc = getParameterLong("idPosDoc");
		getGenericDao().checkExitencia(AddPosDoc.class, idPosDoc);

		posDoc = envioColetaDao.findByPrimaryKey(AddPosDoc.class, idPosDoc);
	}


    public void viewEgresso() throws ContentNotFoundException {
        long idEgresso = getParameterLong("idEgresso");
        getGenericDao().checkExitencia(AddEgresso.class, idEgresso);
        egresso = envioColetaDao.findByPrimaryKey(AddEgresso.class, idEgresso);
    }

	/**
	 * Método responsável pelas visualização das informações do Financiador
	 *
	 * @throws ContentNotFoundException
	 */
	public void viewFinanciador() throws ContentNotFoundException{
		long idFinanciador = getParameterLong("idFinanciador");
		getGenericDao().checkExitencia(AddFinanciador.class, idFinanciador);
		financiador = envioColetaDao.findByPrimaryKey(AddFinanciador.class, idFinanciador);
	}
	
	/**
	 * Método responsável pelas visualização das informações de um Produção Intelectual
	 * 
	 * @throws ContentNotFoundException
	 */
	public void viewProducao() throws ContentNotFoundException{
		long idProducao = getParameterLong("idProducao");
		
		if (isExisteParametro("idProducao"))
			getGenericDao().checkExitencia(AddProducao.class, idProducao);
		
		if (isExisteParametro("idIndicacao")) {
			long idIndicacao = getParameterLong("idIndicacao");
			dadosIndicacaoDestaque = getDao(DadosIndicacaoDestaqueDao.class).findIndicacaoProducaoById(idIndicacao);
			idProducao = dadosIndicacaoDestaque.getIdAddProducao();
			if (isExisteParametro("idDocumento")) {
				try {
					helper.recuperaArquivo(getParameterLong("idDocumento"));
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		
		producao = envioColetaDao.findByPrimaryKey(AddProducao.class, idProducao);
		producao.getAutores().iterator();
		detalhes = (Collection<AddDetalheProducao>) getDao(AddDetalheProducaoDao.class).findDetalhesProducao(producao.getId());
	}
	
	/**
	 * Método responsável pelas visualização das informações de um TCC
	 * 
	 * @throws DAOException
	 * @throws ContentNotFoundException 
	 */
	public void viewTrabalhoConclusao() throws DAOException, ContentNotFoundException{
		Long idTrabalho = getParameterLong("idTrabalho");
		getGenericDao().checkExitencia(AddProducao.class, idTrabalho);
		
		producao = envioColetaDao.findByPrimaryKey(AddProducao.class, idTrabalho);
		
		autorTcc = envioColetaDao.findByExactField(AddAutorProducao.class, "addProducao.id", producao.getId());
		orientadorTcc = envioColetaDao.findByExactField(AddOrientacaoTcc.class, "addProducao.id", producao.getId());
		
		financiadoresProducao = envioColetaDao.findByField(AddFinanciadorProducao.class, "addProducao.id", producao.getId());
		bancaProducao = envioColetaDao.findByField(AddBancaProducao.class, "addProducao.id", producao.getId());
		producoresAssociadasTrabalho = envioColetaDao.findByField(AddTrabalhoProducao.class, "addTrabalhoConclusao.id", producao.getId());
	}

	public AddProgramaIes getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(AddProgramaIes programaIes) {
		this.programaIes = programaIes;
	}

	public AddCurso getCurso() {
		return curso;
	}

	public void setCurso(AddCurso curso) {
		this.curso = curso;
	}

	public Collection<String> getAreasConcentracaoCurso() {
		return areasConcentracaoCurso;
	}

	public void setAreasConcentracaoCurso(Collection<String> areasConcentracaoCurso) {
		this.areasConcentracaoCurso = areasConcentracaoCurso;
	}

	public AddContexto getContexto() {
		return contexto;
	}

	public void setContexto(AddContexto contexto) {
		this.contexto = contexto;
	}

	public Collection<AddContexto> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(Collection<AddContexto> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public Collection<AddMembroProjeto> getMembrosProjeto() {
		return membrosProjeto;
	}

	public void setMembrosProjeto(Collection<AddMembroProjeto> membrosProjeto) {
		this.membrosProjeto = membrosProjeto;
	}

	public Collection<AddFinanciadorProjeto> getFinanciadoresProjeto() {
		return financiadoresProjeto;
	}

	public void setFinanciadoresProjeto(
			Collection<AddFinanciadorProjeto> financiadoresProjeto) {
		this.financiadoresProjeto = financiadoresProjeto;
	}

	public AddDisciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(AddDisciplina disciplina) {
		this.disciplina = disciplina;
	}

	public AddDisciplinaTurmaDocente getTurma() {
		return turma;
	}

	public void setTurma(AddDisciplinaTurmaDocente turma) {
		this.turma = turma;
	}

	public AddDiscente getDiscente() {
		return discente;
	}

	public void setDiscente(AddDiscente discente) {
		this.discente = discente;
	}

	public AddDocente getDocente() {
		return docente;
	}

	public void setDocente(AddDocente docente) {
		this.docente = docente;
	}

	public AddParticipanteExterno getParticipante() {
		return participante;
	}

	public void setParticipante(AddParticipanteExterno participante) {
		this.participante = participante;
	}

	public AddPosDoc getPosDoc() {
		return posDoc;
	}

	public void setPosDoc(AddPosDoc posDoc) {
		this.posDoc = posDoc;
	}

	public AddFinanciador getFinanciador() {
		return financiador;
	}

	public void setFinanciador(AddFinanciador financiador) {
		this.financiador = financiador;
	}

	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}

	public Collection<AddCurso> getCursosDisciplina() {
		return cursosDisciplina;
	}

	public void setCursosDisciplina(Collection<AddCurso> cursosDisciplina) {
		this.cursosDisciplina = cursosDisciplina;
	}

	public Collection<AddDisciplinaTurmaDocente> getDocentesTurma() {
		return docentesTurma;
	}

	public void setDocentesTurma(Collection<AddDisciplinaTurmaDocente> docentesTurma) {
		this.docentesTurma = docentesTurma;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public Collection<AddOrientacao> getOrientadores() {
		return orientadores;
	}

	public void setOrientadores(Collection<AddOrientacao> orientadores) {
		this.orientadores = orientadores;
	}

	public Collection<AddTipoParticipacao> getTiposParticipacao() {
		return tiposParticipacao;
	}

	public void setTiposParticipacao(
			Collection<AddTipoParticipacao> tiposParticipacao) {
		this.tiposParticipacao = tiposParticipacao;
	}

	public Collection<AddDetalheProducao> getDetalhes() {
		return detalhes;
	}

	public void setDetalhes(Collection<AddDetalheProducao> detalhes) {
		this.detalhes = detalhes;
	}

	public AddAutorProducao getAutorTcc() {
		return autorTcc;
	}

	public void setAutorTcc(AddAutorProducao autorTcc) {
		this.autorTcc = autorTcc;
	}

	public Collection<AddFinanciadorProducao> getFinanciadoresProducao() {
		return financiadoresProducao;
	}

	public void setFinanciadoresProducao(
			Collection<AddFinanciadorProducao> financiadoresProducao) {
		this.financiadoresProducao = financiadoresProducao;
	}

	public Collection<AddBancaProducao> getBancaProducao() {
		return bancaProducao;
	}

	public void setBancaProducao(Collection<AddBancaProducao> bancaProducao) {
		this.bancaProducao = bancaProducao;
	}

	public AddOrientacaoTcc getOrientadorTcc() {
		return orientadorTcc;
	}

	public void setOrientadorTcc(AddOrientacaoTcc orientadorTcc) {
		this.orientadorTcc = orientadorTcc;
	}

	public Collection<AddCurso> getCursosTurma() {
		return cursosTurma;
	}

	public void setCursosTurma(Collection<AddCurso> cursosTurma) {
		this.cursosTurma = cursosTurma;
	}

	public List<AddTrabalhoProducao> getProducoresAssociadasTrabalho() {
		return producoresAssociadasTrabalho;
	}

	public void setProducoresAssociadasTrabalho(
			List<AddTrabalhoProducao> producoresAssociadasTrabalho) {
		this.producoresAssociadasTrabalho = producoresAssociadasTrabalho;
	}

    public AddMinterDinter getMd() {
        return md;
    }

    public void setMd(AddMinterDinter md) {
        this.md = md;
    }

    public AddEgresso getEgresso() {      return egresso;   }

    public void setEgresso(AddEgresso egresso) {       this.egresso = egresso;   }

	public DadosIndicacaoDestaqueDto getDadosIndicacaoDestaque() {
		return dadosIndicacaoDestaque;
	}

	public void setDadosIndicacaoDestaque(DadosIndicacaoDestaqueDto dadosIndicacaoDestaque) {
		this.dadosIndicacaoDestaque = dadosIndicacaoDestaque;
	}

}