package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.EOrigemConceito;
import br.gov.capes.sucupira.curso.negocio.ProcessadorAreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.EEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.FabricaEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.IEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorAreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorPrograma;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaAreaConcentracaoException;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaCursoException;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaProgramaException;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Cuida do cadastramento do programa contido da proposta do programa. 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorConcluirPropostaPrograma extends ProcessadorSucupira{

	@EJB
	private ProcessadorPrograma processadorPrograma;
	
	@EJB
	private ProcessadorCurso processadorCurso; 
	
	@EJB
	private ProcessadorCursoConceito processadorCursoConceito;
	
	@EJB
	private ProcessadorAreaConcentracaoPrograma processadorAreaConcentracaoPrograma;
	
	@EJB
	private ProcessadorAreaConcentracaoProgramaCurso processadorAreaCurso;
	
	@Inject
	private ProgramaTipoRegimeLetivoDao programaTipoRegimeLetivoDao;
	
	@Inject
	private RecursoAvaliacaoPropostaDao recursoAvaliacaoPropostaDao;
	
	@Inject
	private CursoConceitoDao cursoConceitoDao;
	
	@Inject
	private CursoDao cursoDao;
	
	/**
	 * Ponto de entrada para se possa ser feito o save do programa e cursos
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @param mapaPropostaAreaConcentracao
	 * @return
	 * @throws ConcluirPropostaAreaConcentracaoException 
	 * @throws ConcluirPropostaProgramaException 
	 * @throws ConcluirPropostaCursoException 
	 */
	public Programa cadastrarProgramaCurso(FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao,
			Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao, boolean salvarAreas) throws ConcluirPropostaProgramaException, ConcluirPropostaAreaConcentracaoException, ConcluirPropostaCursoException {
		
		Programa programa = savePrograma(fichaAvaliacao, reconsideracao, mapaPropostaAreaConcentracao);
		
		if(salvarAreas)
			saveAreaConcentracaoPrograma(fichaAvaliacao, programa, mapaPropostaAreaConcentracao);
		
		saveCursos(fichaAvaliacao, programa, reconsideracao, mapaPropostaAreaConcentracao, salvarAreas);
		
		return programa;
	}

	/**
	 * Salva ou atualiza os dados do programa
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @param mapaPropostaAreaConcentracao
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private Programa savePrograma(FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws ConcluirPropostaProgramaException, ConcluirPropostaAreaConcentracaoException {
		Programa programa = null;

		try{
			
			if(fichaAvaliacao.getProposta().getPrograma() == null){
				programa = buildProgramaFromProposta(fichaAvaliacao, reconsideracao);
				programa.setHistoricoTipoRegimeLetivo(buildHistoricoTipoRegimeLetivo(programa, fichaAvaliacao, reconsideracao));
			}else{
				programa = fichaAvaliacao.getProposta().getPrograma();
				programa.setHistoricoTipoRegimeLetivo(programaTipoRegimeLetivoDao.findByPrograma(programa.getId()));
			}
			
			//Isso é para evitar erro de lazy e para o save do curso não duplicar áreas
			programa.setAreasConcentracaoPrograma(null);
			
			if(programa.getId() == 0){
				processadorPrograma.cadastrar(programa);
			}
			
		}catch(Exception e){
			throw new ConcluirPropostaProgramaException(fichaAvaliacao.getProposta(), e);
		}
		return programa;
	}
	
	/**
	 * Salva as áreas de concentração do programa não salva
	 * @param fichaAvaliacao
	 * @param programa
	 * @param mapaPropostaAreaConcentracao
	 * @throws ConcluirPropostaAreaConcentracaoException
	 */
	public void saveAreaConcentracaoPrograma(FichaAvaliacaoProposta fichaAvaliacao, Programa programa, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws ConcluirPropostaAreaConcentracaoException{
		try{
			
			List<AreaConcentracaoPrograma> areasNaoSalvas = buildAreaConcentracaoFromProposta(fichaAvaliacao.getProposta(), programa, mapaPropostaAreaConcentracao);
			processadorAreaConcentracaoPrograma.saveAreas(programa, areasNaoSalvas);
			
		}catch(Exception e){
			throw new ConcluirPropostaAreaConcentracaoException(fichaAvaliacao.getProposta(), e);
		}
	}
	
	/**
	 * Salva todos os cursos aprovados da proposta, bem como as áreas associadas a eles
	 * @param fichaAvaliacao
	 * @param programa
	 * @param reconsideracao
	 * @param mapaPropostaAreaConcentracao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void saveCursos(FichaAvaliacaoProposta fichaAvaliacao, Programa programa,  
			boolean reconsideracao, Map<PropostaAreaConcentracao,
			AreaConcentracaoPrograma> mapaPropostaAreaConcentracao, boolean salvarAreas) throws ConcluirPropostaCursoException{
		
		PropostaCurso propostaCursoAtual = null;
		
		try{
		
			//Se nenhuma foi aprovada, então não faz nada 
			List<PropostaCurso> listaPropostaCursoAprovada = getListaPropostaCursoAprovada(fichaAvaliacao, reconsideracao);
			if(isEmpty(listaPropostaCursoAprovada)){
				return;
			}
			List<Curso> cursosConceitos = new ArrayList<Curso>();
			
			List<Curso> cursosExistentes = cursoDao.findCursoAtivoByPrograma(programa.getId());
			
			for(PropostaCurso propostaCurso : listaPropostaCursoAprovada){
				
				propostaCursoAtual = propostaCurso;
				
				//Se já existe o curso, então não faz nada e passa para o próximo
				Curso cursoFromDB = getDao(CursoDao.class).findAtivoByGrauAcademicoPrograma(propostaCurso.getGrauAcademico().getId(), programa.getId());
				if(cursoFromDB != null){
					continue;
				}
				
				Curso curso = buildCursoFromProposta(fichaAvaliacao, propostaCurso, programa, reconsideracao);
				List<AreaConcentracaoProgramaCurso> listaAreaCurso = null;
				if(salvarAreas)
					listaAreaCurso = buildAreaConcentracaoCursoFromProposta(curso, propostaCurso, mapaPropostaAreaConcentracao);
				
				boolean isCadastrar = curso.getId() == 0;
				
				processadorCurso.cadastrar(curso);
				
				if(isCadastrar)
					cursosConceitos.add(curso);
				
				if(salvarAreas)
					processadorAreaCurso.saveAreas(curso, listaAreaCurso);
			}
			
			cadastrarConceitos(cursosConceitos, cursosExistentes, fichaAvaliacao, reconsideracao);
			
		}catch(Exception e){
			if(propostaCursoAtual == null){
				throw new ConcluirPropostaCursoException(fichaAvaliacao.getProposta(), e);
			}else{
				throw new ConcluirPropostaCursoException(propostaCursoAtual, e);
			}
		}
		
	}
	
	/**
	 * Método que realiza cadastro de conceitos
	 * @param cursos
	 * @param cursosExistentes
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void cadastrarConceitos(List<Curso> cursos, List<Curso> cursosExistentes, FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao) throws DAOException, NegocioException {
		
		boolean parametroNovoModeloConceito = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.NOVO_MODELO_CONCEITO_PPG_APCN);
		RecursoAvaliacaoProposta recurso = recursoAvaliacaoPropostaDao.findByFichaAvaliacaoProposta(fichaAvaliacao.getId());
		boolean isPossuiRecursoDoutorado = ValidatorUtil.isNotEmpty(recurso) && recurso.isPublicado() && recurso.isAlteraNotaDoutorado();
		boolean isPossuiRecursoMestrado = ValidatorUtil.isNotEmpty(recurso) && recurso.isPublicado() && recurso.isAlteraNotaMestrado();
		
		if(!parametroNovoModeloConceito) {
			for(Curso curso: cursos) {
				if(isPossuiRecursoDoutorado && curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					curso.setCsConceito(String.valueOf(recurso.getNotaDoutoradoRecurso()));
				
				if(isPossuiRecursoMestrado && curso.getGrauAcademico().isMestradoAcademicoOrProfissional())
					curso.setCsConceito(String.valueOf(recurso.getNotaMestradoRecurso()));
				
				processadorCursoConceito.cadastrarConceito(curso, curso.getCsConceito(), EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
			}
		}
		
		if(parametroNovoModeloConceito) {
			if(ValidatorUtil.isEmpty(cursos)) 
				return;
			
			if(ValidatorUtil.isEmpty(cursosExistentes)) {
				for(Curso curso: cursos)
					processadorCursoConceito.cadastrarConceito(curso, "A", EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
				
				return;
			}else {
				
				if(cursos.size() == 1) {
				
					Curso cursoConc = cursosExistentes.get(0);
					
					for(Curso curso: cursos) {
						if(cursoConc.getGrauAcademico().isDoutoradoAcademicoOrProfissional()) {
							processadorCursoConceito.cadastrarConceito(curso, 
									curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && isPossuiRecursoDoutorado ? getNotaRecurso(recurso, curso) : 
										curso.getGrauAcademico().isMestradoAcademico() && isPossuiRecursoMestrado ? getNotaRecurso(recurso, curso) : 
											cursoConc.getCursoConceito().getCsConceito(), EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
						}
						
						if(cursoConc.getGrauAcademico().isMestradoAcademicoOrProfissional()) {
							
							if(cursoConc.getCursoConceito().getCsConceito().equals("3")){
								
								processadorCursoConceito.cadastrarConceito(curso, 
										curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && isPossuiRecursoDoutorado ? getNotaRecurso(recurso, curso) :
											curso.getGrauAcademico().isMestradoAcademico() && isPossuiRecursoMestrado ? getNotaRecurso(recurso, curso) : 
												"4", EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
								
								Curso c = new Curso(cursoConc.getId());
								c.setPrograma(curso.getPrograma());
								
								processadorCursoConceito.cadastrarConceito(c, "4", EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
								
							}else if(cursoConc.getCursoConceito().getCsConceito().equals("4")) {

								processadorCursoConceito.cadastrarConceito(curso, 
										curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && isPossuiRecursoDoutorado ? getNotaRecurso(recurso, curso) : 
											curso.getGrauAcademico().isMestradoAcademico() && isPossuiRecursoMestrado ? getNotaRecurso(recurso, curso) : 
												"4", EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
								
							}else if(cursoConc.getCursoConceito().getCsConceito().equals("5")) {
								
								processadorCursoConceito.cadastrarConceito(curso, 
										curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && isPossuiRecursoDoutorado ? getNotaRecurso(recurso, curso) :
											curso.getGrauAcademico().isMestradoAcademico() && isPossuiRecursoMestrado ? getNotaRecurso(recurso, curso) : 
												"5", EOrigemConceito.COM_PROPOSTA, CalendarUtil.getAnoAtual());
								
							}
						}
					}
				}
			}
		}
	}

	private String getNotaRecurso(RecursoAvaliacaoProposta recurso, Curso curso) {
		if(recurso.isAlteraNotaDoutorado() && curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
			return String.valueOf(recurso.getNotaDoutoradoRecurso());
					
		if(recurso.isAlteraNotaMestrado() && curso.getGrauAcademico().isMestradoAcademicoOrProfissional())
			return String.valueOf(recurso.getNotaMestradoRecurso());
		
		return curso.getCsConceito();
	}
	
	
	/**
	 * Monta as áreas de concentração associadas ao curso que setá cadastrado
	 * @param curso
	 * @param propostaCurso
	 * @param mapaPropostaAreaConcentracao
	 * @return
	 * @throws DAOException
	 */
	private List<AreaConcentracaoProgramaCurso> buildAreaConcentracaoCursoFromProposta(Curso curso, PropostaCurso propostaCurso, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws DAOException {
		List<PropostaAreaConcCurso> listaPropostaAreaCurso = genericDao.findByField(PropostaAreaConcCurso.class, "propostaCurso.id", propostaCurso.getId());
		
		//Se évazio, então faz nada
		if(isEmpty(listaPropostaAreaCurso)){
			return null;
		}
		
		List<AreaConcentracaoProgramaCurso> listaAreaCurso = new ArrayList<AreaConcentracaoProgramaCurso>();
		
		for(PropostaAreaConcCurso pacc : listaPropostaAreaCurso){
			AreaConcentracaoProgramaCurso areaCurso = new AreaConcentracaoProgramaCurso();
			areaCurso.setAreaConcentracaoPrograma(mapaPropostaAreaConcentracao.get(pacc.getPropostaArea()));
			areaCurso.setCurso(curso);
			areaCurso.setPrograma(curso.getPrograma());
			areaCurso.setDataInclusao(new Date());
			listaAreaCurso.add(areaCurso);
		}
		
		return listaAreaCurso;
	}

	/**
	 * Monta os cursos a serem salvos a partir da proposta do curso
	 * @param fichaAvaliacao
	 * @param propostaCurso
	 * @param programa
	 * @param reconsideracao
	 * @return
	 */
	private Curso buildCursoFromProposta(FichaAvaliacaoProposta fichaAvaliacao, PropostaCurso propostaCurso, Programa programa, boolean reconsideracao) {
		
		PropostaPrograma propostaPrograma = fichaAvaliacao.getProposta();
		
		Curso curso = new Curso();

		curso.setNome(propostaCurso.getNomeCurso().toUpperCase());
		curso.setIdProposta(propostaPrograma.getId());
		curso.setPrograma(programa);
		curso.setModalidade(programa.getModalidade());
		curso.setGrauAcademico(propostaCurso.getGrauAcademico());
		curso.setCreditosOutros(propostaCurso.getCreditoOutraAtividade());
		curso.setCreditosDisciplinas(propostaCurso.getCreditoDisciplina());
		curso.setCreditosTrabConclusao(propostaCurso.getCreditoConclusao());
		curso.setEquivalenciaCreditoCargaHoraria(propostaCurso.getQtdEquivalencia());
		
		IEstrategiaGeracaoCodigo estrategia = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
		String codigoCursoGerado = estrategia.gerarCodigoCurso(programa, propostaCurso.getGrauAcademico());
		curso.setCodigo(codigoCursoGerado);
		curso.setCodigoSNPG(codigoCursoGerado);
		
		curso.setDataRecomendacao(getDataRecomendacaoFromFichaAvaliacao(fichaAvaliacao, reconsideracao));
		
		SituacaoCurso sitAtualCurso = new SituacaoCurso();
		sitAtualCurso.setCurso(curso);
		sitAtualCurso.setDataCadastro(new Date());		
		sitAtualCurso.setDataAlteracaoSituacao(new Date());		
		sitAtualCurso.setTipoSituacao(new TipoSituacao(TipoSituacao.PROJETO));
		curso.setSituacaoCurso(sitAtualCurso);

		curso.setOrigemConceito(EOrigemConceito.COM_PROPOSTA.getDescricao());
		curso.setCsConceito(getCsConceitoCurso(propostaCurso, fichaAvaliacao, reconsideracao));
		
		return curso;
	}

	/**
	 * Monta o programa a partir da proposta, para ser cadastrado
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @return
	 */
	private Programa buildProgramaFromProposta(FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao) {

		Programa programa = new Programa();
		
		programa.setNome(fichaAvaliacao.getProposta().getNomePrograma().toUpperCase());
		programa.setModalidade(fichaAvaliacao.getProposta().getModalidade());
		programa.setAreaConhecimento(fichaAvaliacao.getProposta().getAreaConhecimento());
		programa.setDataCadastro(new Date());
		
		programa.setDataRecomendacao(getDataRecomendacaoFromFichaAvaliacao(fichaAvaliacao, reconsideracao));

		PropostaInstituicaoEnsino propIesP = getDao(PropostaInstituicaoEnsinoDao.class).findPropostaIesPrincipalByPropostaPrograma(fichaAvaliacao.getProposta().getId());
		
		IEstrategiaGeracaoCodigo estrategia = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
		String codigoPrograma = estrategia.gerarCodigoPrograma(propIesP.getInstituicao());
		programa.setCodigo(codigoPrograma);
		programa.setCodigoSNPG(codigoPrograma);
		
		SituacaoPrograma sitAtualPrograma = new SituacaoPrograma();
		sitAtualPrograma.setPrograma(programa);
		sitAtualPrograma.setTipoSituacao(new TipoSituacao(TipoSituacao.PROJETO));
		sitAtualPrograma.setDataAlteracaoSituacao(new Date());		
		sitAtualPrograma.setDataCadastro(new Date());		
		
		programa.setSituacaoPrograma(sitAtualPrograma);
		
		return programa;
	}
	
	/**
	 * Cria o novo histórico de {@link TipoRegimeLetivo} para o programa
	 * @param programa
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @return
	 */
	private Collection<ProgramaTipoRegimeLetivo> buildHistoricoTipoRegimeLetivo(Programa programa, FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao) {
		ProgramaTipoRegimeLetivo pt = new ProgramaTipoRegimeLetivo();
		pt.setPrograma(programa);
		pt.setAnoInicio(CalendarUtil.getAnoAtual());
		pt.setTipoRegimeLetivo(getTipoRegimeLetivo(fichaAvaliacao, reconsideracao));
		Collection<ProgramaTipoRegimeLetivo> collection = new ArrayList<>();
		collection.add(pt);
		return collection;
	}
	
	/**
	 * Monta as áreas de concentração do programa a serem cadastradas
	 * @param propostaPrograma
	 * @param programa
	 * @param mapaPropostaAreaConcentracao
	 * @return
	 * @throws DAOException
	 */
	private List<AreaConcentracaoPrograma> buildAreaConcentracaoFromProposta(PropostaPrograma propostaPrograma, Programa programa, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws DAOException {
		
		List<PropostaAreaConcentracao> listaPropostaArea = getGenericDao().findByField(PropostaAreaConcentracao.class, "propostaPrograma.id", propostaPrograma.getId());
		
		//Se não tem área, então faz nada
		if(isEmpty(listaPropostaArea)){
			return null;
		}
		
		List<AreaConcentracaoPrograma> listaArea = new ArrayList<AreaConcentracaoPrograma>();
		
		for(PropostaAreaConcentracao propostaArea : listaPropostaArea){
			
			AreaConcentracaoPrograma area = null;

			if(programa.getId() > 0){
				AreaConcentracaoPrograma areaFromDB = getDao(AreaConcentracaoProgramaDao.class).findByNomeExato(propostaArea.getNome(), programa.getId());
				if(areaFromDB != null){
					area = areaFromDB;
				}
			}
			
			if(area == null){
				area = new AreaConcentracaoPrograma();
				area.setNome(propostaArea.getNome());
				area.setPrograma(programa);
				area.setDataInclusao(new Date());
				listaArea.add(area);
			}
			
			mapaPropostaAreaConcentracao.put(propostaArea, area);
		}
		
		return listaArea;
	}

	/**
	 * Retorna o regime letivo do programa a ser salvo
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @return
	 */
	private TipoRegimeLetivo getTipoRegimeLetivo(FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao) {
		List<PropostaCurso> listaPropostaCursoAprovada = getListaPropostaCursoAprovada(fichaAvaliacao, reconsideracao);
		return listaPropostaCursoAprovada.get(0).getTipoRegime();
	}

	/**
	 * Retorna o conceito atribuido ao curso da proposta
	 * @param propostaCurso
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @return
	 */
	private String getCsConceitoCurso(PropostaCurso propostaCurso, FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao){
		String nota = "0";

		if(propostaCurso.getGrauAcademico().isDoutoradoAcademicoOrProfissional()){
			if (reconsideracao) {
				nota = String.valueOf(fichaAvaliacao.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
			} else {
				nota = String.valueOf(fichaAvaliacao.getPreenchimentoFicha().getNotaDoutoradoCtc());
			}
		}else{
			if (reconsideracao) {
				nota = String.valueOf(fichaAvaliacao.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
			} else {
				nota = String.valueOf(fichaAvaliacao.getPreenchimentoFicha().getNotaCtc());
			}
		}
		
		return nota;
	}
	
	/**
	 * Retorna a lista de propostaCurso que foi aprovada
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @return
	 */
	private List<PropostaCurso> getListaPropostaCursoAprovada(FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao){
		RecursoAvaliacaoProposta recurso = recursoAvaliacaoPropostaDao.findByFichaAvaliacaoProposta(fichaAvaliacao.getId());



		List<PropostaCurso> listaPropostaCursoAprovada = new ArrayList<PropostaCurso>();
		
		for(PropostaCurso pc : fichaAvaliacao.getProposta().getPropostasCurso()){
			
			boolean addPropCurso = false;
			
			if(pc.getGrauAcademico().isDoutoradoAcademicoOrProfissional()){
				if(reconsideracao){
					addPropCurso = ((fichaAvaliacao.getPreenchimentoFicha().getReconsideracao().isAprovadaDoutoradoCtc()
							&& fichaAvaliacao.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc() > 2)
							||
							(
							(recurso !=null && recurso.isPublicado() && recurso.isAlteraNotaDoutorado() && recurso.getNotaDoutoradoRecurso() >= 3)
							)
					);
				}else{
					addPropCurso = (fichaAvaliacao.getPreenchimentoFicha().isAprovadaDoutoradoCtc() 
							&& fichaAvaliacao.getPreenchimentoFicha().getNotaDoutoradoCtc() > 2);
				}
			}else{
				if(reconsideracao){
					addPropCurso = (fichaAvaliacao.getPreenchimentoFicha().getReconsideracao().isAprovadaMestradoCtc()
							&& fichaAvaliacao.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() > 2)
							||
							(
									(recurso !=null && recurso.isPublicado() && recurso.isAlteraNotaMestrado() && recurso.getNotaMestradoRecurso() >= 3)
							)


					;
				}else{
					addPropCurso = (fichaAvaliacao.getPreenchimentoFicha().isAprovadaCtc()
							&& fichaAvaliacao.getPreenchimentoFicha().getNotaCtc() > 2);
				}
			}



			
			if(addPropCurso){
				listaPropostaCursoAprovada.add(pc);
			}
			
		}
		
		return listaPropostaCursoAprovada;
	}

	/**
	 * Retorna a data de recomendação do programa
	 * @param fichaAvaliacao
	 * @param reconsideracao
	 * @return
	 */
	private Date getDataRecomendacaoFromFichaAvaliacao(FichaAvaliacaoProposta fichaAvaliacao, boolean reconsideracao) {
		Date dataRecomendacao = null;
		
		if (reconsideracao){
			dataRecomendacao = fichaAvaliacao.getDataHomologacaoReconsideracao();
		}else if(fichaAvaliacao.getDataHomologacao() != null){
			dataRecomendacao = fichaAvaliacao.getDataHomologacao();
		}else{
			dataRecomendacao = fichaAvaliacao.getProposta().getSituacao().getDataCadastro();
		}
		
		return dataRecomendacao;
	}
	
}
