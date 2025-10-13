package br.gov.capes.sucupira.curso.negocio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.NivelAcademico;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDocenteCategoria;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.curso.dominio.DocumentoCursoPPG;
import br.gov.capes.sucupira.curso.dominio.EOrigemConceito;
import br.gov.capes.sucupira.curso.dominio.TipoCurso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.EEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.FabricaEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.IEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorCoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.negocio.ProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.validador.DadosCadastraisValidador;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Cuida das regras de negócio do curso e realiza as operações de CRUD sobre o {@link Curso} 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorCurso extends ProcessadorSucupira{

	@EJB
	private ProcessadorAreaConcentracaoProgramaCurso processadorAreaCurso;
	
	@EJB
	private ProcessadorCoordenadorPrograma processadorCoordenador;
	
	@EJB
	private ProcessadorDocenteCategoria processadorDocente;
	
	@EJB
	private ProcessadorCursoConceito processadorCursoConceito;
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService arquivoService;
	
	@Inject
	private CursoDao cursoDao;
	
	@Inject
	private DadosCadastraisValidador validador;

	public void setGenericDao(GenericDao dao){
		this.genericDao = dao;
	}


	/**
	 * Valida as regras de negócio sobre um curso
	 * @param curso
	 * @throws NegocioException
	 */
	private void validate(Curso curso) throws NegocioException{
		validador.validaCadastroCurso(curso);
	}
	
	/**
	 * Salva ou altera um curso
	 * @param curso
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SQLException 
	 */
	public void cadastrar(Curso curso) throws NegocioException, DAOException {
		
		validate(curso);

		if(curso.getId() == 0){
			preencherDadosFaltantesCadastro(curso);
		}

		if(ValidatorUtil.isNotEmpty(curso.getDocumentosCurso()))
			anexarArquivo(curso);
		
		SituacaoCurso situacaoAtual = getDao(SituacaoCursoDao.class).findAtualByCurso(curso.getId());
		SituacaoCurso situacao = curso.getSituacaoCurso();
		curso.setSituacaoCurso(null);

		save(curso);
		
		saveSituacao(curso, situacao, situacaoAtual);

		saveAreasConcentracaoProgramaCurso(curso);
		
		atualizarSituacaoPrograma(curso.getPrograma());
	}

	/**
	 * Responsável por validar e realizar a atualização de situação de um curso
	 * @param curso
	 * @param situacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void atualizarSituacaoCurso(Curso curso, TipoSituacao situacao) throws NegocioException, DAOException{
		
		curso = getGenericDao().findByPrimaryKey(curso);
		
		validaSituacao(curso,situacao);
		
		SituacaoCurso novaSituacao = new SituacaoCurso();
		novaSituacao.setCurso(curso);
		novaSituacao.setTipoSituacao(situacao);
		novaSituacao.setDataAlteracaoSituacao(new Date());
		novaSituacao.setDataCadastro(new Date());
		
		save(novaSituacao);
		
		curso.setSituacaoCurso(novaSituacao);
		update(curso);
		
		atualizarSituacaoPrograma(curso.getPrograma());
	}
	
	/**
	 * Valida a possibilidade de atualização de situação de curso
	 * @param curso
	 * @param situacao
	 * @throws NegocioException
	 */
	public void validaSituacao(Curso curso, TipoSituacao situacao) throws NegocioException {
		if (ValidatorUtil.isEmpty(curso))
			throw new NegocioException("Não foi possível recuperar os dados do curso.");
		
		if (ValidatorUtil.isEmpty(curso.getPrograma()))
			throw new NegocioException("Não foi possível recuperar os dados do programa.");
		
		if (ValidatorUtil.isEmpty(situacao))
			throw new NegocioException("Não foi possível identificar a situação de destino do curso.");
		
		SituacaoCurso situacaoAtual = getDao(SituacaoCursoDao.class).findAtualByCurso(curso.getId());
		
		if (situacaoAtual.getTipoSituacao().equals(situacao))
			throw new NegocioException("O curso já encontra-se na situação indicada.");
		
	}

	/**
	 * Método que atualiza a situação do programa a depender das situações dos cursos associados.
	 * @param p
	 * @throws DAOException
	 */
	private void atualizarSituacaoPrograma(Programa p) throws DAOException{
		
		p = getGenericDao().findByPrimaryKey(p);
		
		List<Curso> c = getDao(CursoDao.class).findByPrograma(p.getId());
		TipoSituacao situacaoProgramaDeAcordoComCursos = ProgramaHelper.situacaoProgramaDeAcordoComSituacaoDosCursos(p, c, false);
		
		if(p.getSituacaoPrograma().getTipoSituacao().getId() != situacaoProgramaDeAcordoComCursos.getId()) {
			
			SituacaoPrograma situacaoPrograma = new SituacaoPrograma();
			
			situacaoPrograma.setPrograma(p);
			situacaoPrograma.setDataAlteracaoSituacao(new Date());		
			situacaoPrograma.setDataCadastro(new Date());
			situacaoPrograma.setTipoSituacao(situacaoProgramaDeAcordoComCursos);
			getDao(ProgramaDao.class).save(situacaoPrograma);
			
			p.setSituacaoPrograma(situacaoPrograma);
			getGenericDao().updateField(Programa.class, p.getId(), "situacaoPrograma.id", situacaoPrograma.getId());
		}
		
		if(p.getSituacaoPrograma().getTipoSituacao().isDesativado()){
			processadorCoordenador.finalizarVigenciaAtivos(p, p.getSituacaoPrograma().getDataAlteracaoSituacao());
			processadorDocente.finalizarVigenciaRelacionamento(p, p.getSituacaoPrograma().getDataAlteracaoSituacao());
		}
	}

	/**
	 * Atualiza a lista de areas de concentração associada ao curso
	 * @param curso
	 * @throws DAOException
	 */
	private void saveAreasConcentracaoProgramaCurso(Curso curso) throws DAOException {
		List<AreaConcentracaoProgramaCurso> areasCursoFromDB = getDao(AreaConcentracaoProgramaCursoDao.class).findByCursoArea(curso.getId(), 0);
		
		HashSet<AreaConcentracaoPrograma> areasSelecionadas = new HashSet<AreaConcentracaoPrograma>();
		
		if(isNotEmpty(curso.getPrograma()) && isNotEmpty(curso.getPrograma().getAreasConcentracaoPrograma())){
			for(AreaConcentracaoPrograma areaPrograma : curso.getPrograma().getAreasConcentracaoPrograma()){
				if(areaPrograma.getSelecionado()){
					areasSelecionadas.add(areaPrograma);
				}
			}
		}
		
		removeAreasConcentracaoProgramaCurso(areasCursoFromDB, areasSelecionadas);
		
		saveNovasAreasConcentracaoProgramaCurso(curso, areasCursoFromDB, areasSelecionadas);
	}

	/**
	 * Salva as novas áreas de concentração do programa no curso
	 * @param curso
	 * @param areasCursoFromDB
	 * @param areasSelecionadas
	 * @throws DAOException 
	 */
	private void saveNovasAreasConcentracaoProgramaCurso(Curso curso, List<AreaConcentracaoProgramaCurso> areasCursoFromDB, HashSet<AreaConcentracaoPrograma> areasSelecionadas) throws DAOException {
		boolean existe;
		
		List<AreaConcentracaoProgramaCurso> areasCursoParaAdd = new ArrayList<AreaConcentracaoProgramaCurso>();
		
		for(AreaConcentracaoPrograma areaPrograma : areasSelecionadas){
			
			existe = false;
			
			for(AreaConcentracaoProgramaCurso areaCurso : areasCursoFromDB){
				if(areaPrograma.equals(areaCurso.getAreaConcentracaoPrograma())){
					existe = true;
					break;
				}
			}
			
			if(!existe){
				AreaConcentracaoProgramaCurso areaCurso = new AreaConcentracaoProgramaCurso();
				areaCurso.setAreaConcentracaoPrograma(areaPrograma);
				areaCurso.setCurso(curso);
				areaCurso.setPrograma(curso.getPrograma());
				areaCurso.setDataInclusao(new Date());
				areaCurso.setDataExclusao(null);
				areasCursoParaAdd.add(areaCurso);
			}
		}
		
		processadorAreaCurso.saveAreas(curso, areasCursoParaAdd);
	}

	/**
	 * Removendo as áreas que foram des-selecionadas 
	 * @param areasCursoFromDB
	 * @param areasSelecionadas
	 * @throws DAOException
	 */
	private void removeAreasConcentracaoProgramaCurso(List<AreaConcentracaoProgramaCurso> areasCursoFromDB, HashSet<AreaConcentracaoPrograma> areasSelecionadas) throws DAOException {
		
		List<AreaConcentracaoProgramaCurso> removidas = new ArrayList<AreaConcentracaoProgramaCurso>();
		
		for(AreaConcentracaoProgramaCurso areaCurso : areasCursoFromDB){
			if(!areasSelecionadas.contains(areaCurso.getAreaConcentracaoPrograma())){
				removidas.add(areaCurso);
			}
		}
		
		processadorAreaCurso.removerAreas(removidas);
	}

	/**
	 * Preencher os dados
	 * @param curso
	 */
	private void preencherDadosFaltantesCadastro(Curso curso) {
		curso.setTipoCurso(TipoCurso.POS_GRADUACAO);
		curso.setNrVersao((short)1);
		curso.setTipoProg(TipoPrograma.REGULAR);
		curso.setNivelAcademico(new NivelAcademico(NivelAcademico.POS_GRADUACAO));
		
		IEstrategiaGeracaoCodigo estrategia = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
		
		Curso cursoDb = getDao(CursoDao.class).findByProgramaGrauAcademico(curso.getPrograma().getId(), curso.getGrauAcademico().getId());
		
		String codigoCurso = estrategia.gerarCodigoCurso(curso.getPrograma(), curso.getGrauAcademico());
		Integer digitoVerificador = null;
		
		if(ValidatorUtil.isNotEmpty(cursoDb) && cursoDb.getSituacaoCurso().getTipoSituacao().isDesativado()) {
			digitoVerificador = Integer.valueOf(codigoCurso.substring(codigoCurso.length() -1, codigoCurso.length())) + 1;
			codigoCurso = codigoCurso.substring(0, codigoCurso.length() -1) + digitoVerificador;
		}
		
		curso.setCodigo(codigoCurso);
		curso.setCodigoSNPG(codigoCurso);
	}
	
	/**
	 * Responsável por salvar o anexo do arquivo
	 * @param curso
	 * @throws DAOException
	 * @throws ArqException
	 */
	private void anexarArquivo(Curso curso) throws DAOException{
		
		for(DocumentoCursoPPG doc : curso.getDocumentosCurso()) {
			if (ValidatorUtil.isEmpty(doc.getIdDocumento()) && doc.getArquivo() != null && doc.getArquivo().getId() <= 0) {
				long idArquivo = arquivoService.inserirArquivo(	doc.getArquivo(), 
																getUsuarioLogado().getPessoaFisica().getId(), 
																getUsuarioLogado().getPessoaFisica().getNmPessoa(), 
																TipoDocumento.ATO_NORMATIVO);
				doc.setIdDocumento(idArquivo);
			}
			saveOrUpdate(doc);
		}
		
		if(ValidatorUtil.isNotEmpty(curso.getDocumentosRemovidos()))
			remove(curso.getDocumentosRemovidos());
		
	}

	/**
	 * Salva a situação do curso
	 * @param curso
	 * @param situacao
	 * @param situacaoAtual 
	 * @throws DAOException
	 */
	private void saveSituacao(Curso curso, SituacaoCurso situacao, SituacaoCurso situacaoAtual) throws DAOException {
		
		if(isEmpty(situacaoAtual) || situacao.getTipoSituacao().getId() != situacaoAtual.getTipoSituacao().getId()) {
			situacao.setId(0);
			situacao.setDataCadastro(new Date());
			situacao.setDataAlteracaoSituacao(new Date());
		}
		
		situacao.setCurso(curso);
		save(situacao);

		curso.setSituacaoCurso(situacao);
		save(curso);
	}
	
public Map<Curso,Curso> migraCurso(List<Curso> cursos, Programa programaOrigem, Programa programaDestino, TipoMigracaoPrograma tipoMigracao) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(cursos))
			throw new NegocioException("Não foram informados cursos para migração.");
		
		List<Curso> cursosBD = getDao(CursoDao.class).findCursosByProgramaGrauAcademico(programaOrigem.getId(), 0);
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Curso c : cursos){
			if (!cursosBD.contains(c))
				erros.addErro("O curso "+c.getDescricao()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Curso,CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(cursos));
		
		Map<Curso,Curso> cursoDePara = new HashMap<>();
		for (Curso c : cursosBD){
			
			try {
				if (cursos.contains(c)) {
					
					c.setCursoConceito(conceitos.get(c));
					Curso cursoNovo = MigracaoProgramaHelper.buildCurso(c.getNome(), programaDestino, programaDestino.getModalidade(), 
							c.getGrauAcademico(), c.getIdProposta(), c.getDataRecomendacao(), c.getInicioFuncionamento(), 
							c.getCreditosOutros(), c.getCreditosDisciplinas(), c.getCreditosTrabConclusao(), 
							c.getEquivalenciaCreditoCargaHoraria(), c.getSituacaoCurso().getTipoSituacao(), 
							c.getCursoConceito().getCsConceito(), c.getCursoConceito().getOrigemConceito());
					
					cadastrar(cursoNovo);
					processadorCursoConceito.cadastrarConceito(cursoNovo, cursoNovo.getCsConceito(), 
							EOrigemConceito.valueOf(tipoMigracao.getTitulo().trim().replace(" ", "_").replace("ã", "a").toUpperCase()),							 
							CalendarUtil.getAnoAtual());

					atualizarSituacaoCurso(c, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
					cursoDePara.put(c, cursoNovo);
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salva a migração do curso "+c.getNomeCodigo()+".",e);
				
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return cursoDePara;
		
	}
	
	public Map<Curso,Curso> fundiCurso(List<Curso> cursos, Programa programaOrigem, Programa programaDestino) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(cursos))
			throw new NegocioException("Não foram informados cursos para migração.");
		
		List<Curso> cursosBD = getDao(CursoDao.class).findCursosByProgramaGrauAcademico(programaOrigem.getId(), 0);
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Curso c : cursos){
			if (!cursosBD.contains(c))
				erros.addErro("O curso "+c.getDescricao()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Curso,Curso> cursoDePara = new HashMap<>();
		for (Curso c : cursosBD){
			
			try {
				if (cursos.contains(c)) {
					
					GrauAcademico grauEquivalente = c.getGrauAcademico();
					if (!programaOrigem.getModalidade().equals(programaDestino.getModalidade()))
						grauEquivalente = MigracaoProgramaHelper.EQUIVALENCIA_GRAU_ACADEMICO.get(c.getGrauAcademico());
					
					Curso cursoNovo = MigracaoProgramaHelper.buildCurso(c.getNome(), programaDestino, programaDestino.getModalidade(), 
							grauEquivalente, c.getIdProposta(), c.getDataRecomendacao(), c.getInicioFuncionamento(), 
							c.getCreditosOutros(), c.getCreditosDisciplinas(), c.getCreditosTrabConclusao(), 
							c.getEquivalenciaCreditoCargaHoraria(),c.getSituacaoCurso().getTipoSituacao(), 
							"0", "");
					
					cadastrar(cursoNovo);
					
					atualizarSituacaoCurso(c, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
					cursoDePara.put(c, cursoNovo);
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salva a fusão do curso "+c.getNomeCodigo()+".",e);
				
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return cursoDePara;
		
	}
	
	public void validaDadosObrigatorios(Curso obj) throws NegocioException {
		validador.validaDadosObrigatoriosCurso(obj);
	}
	
	/**
	 * Metodo responsável por recuperar a última alteração no curso. Necessário para validar a regra 12 e 13. 
	 * Mesma situação do curso Em funcionamento/Suspensão temporária.
	 * Redmine  https://redmine.capes.gov.br/issues/55742
	 * 
	 * */
	public String recuperaUltimaAlteracaoCursoByPrograma(long idPrograma) {
		
		String ultimaAlteracao = "";
		ultimaAlteracao = cursoDao.findUltimaAlteracaoCursoByPrograma(idPrograma);

		return ultimaAlteracao;
	}

	public ProcessadorAreaConcentracaoProgramaCurso getProcessadorAreaCurso() {
		return processadorAreaCurso;
	}

	public void setProcessadorAreaCurso(ProcessadorAreaConcentracaoProgramaCurso processadorAreaCurso) {
		this.processadorAreaCurso = processadorAreaCurso;
	}

	public ProcessadorCoordenadorPrograma getProcessadorCoordenador() {
		return processadorCoordenador;
	}

	public void setProcessadorCoordenador(ProcessadorCoordenadorPrograma processadorCoordenador) {
		this.processadorCoordenador = processadorCoordenador;
	}

	public ProcessadorDocenteCategoria getProcessadorDocente() {
		return processadorDocente;
	}

	public void setProcessadorDocente(ProcessadorDocenteCategoria processadorDocente) {
		this.processadorDocente = processadorDocente;
	}

	public ProcessadorCursoConceito getProcessadorCursoConceito() {
		return processadorCursoConceito;
	}

	public void setProcessadorCursoConceito(ProcessadorCursoConceito processadorCursoConceito) {
		this.processadorCursoConceito = processadorCursoConceito;
	}

	public EnvioArquivoService getArquivoService() {
		return arquivoService;
	}

	public void setArquivoService(EnvioArquivoService arquivoService) {
		this.arquivoService = arquivoService;
	}

	public CursoDao getCursoDao() {
		return cursoDao;
	}

	public void setCursoDao(CursoDao cursoDao) {
		this.cursoDao = cursoDao;
	}
}
