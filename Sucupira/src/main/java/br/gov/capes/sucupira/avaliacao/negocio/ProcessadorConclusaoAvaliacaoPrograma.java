package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por centralizar as regras de conclusão da avaliação de programas.
 * 
 * @author taeko
 *
 */

@Stateless
public class ProcessadorConclusaoAvaliacaoPrograma extends ProcessadorSucupira {

	private static final int CONCEITO_BASE_RECOMENDACAO = 3;
	
	private static final String CONCEITO_MESTRADO_DESMEMBRAMENTO = "3";
	
	private static final String CONCEITO_DOUTORADO_DESMEMBRAMENTO = "2";
	
	private static final Long CONCEITO_MINIMO_DOUTORADO = 3L;
	
	@Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Inject
	private ProcessadorAvaliacaoHelper helper;
	
	@Inject
	private ProcessadorCursoConceito processadorConceito;
	
	@Inject
	private ProcessadorSituacaoAvaliacaoPrograma processadorAvaliacao;
	
	@Inject
	private ProcessadorCurso processadorCurso;
	
	@Inject
	private RecursoAvaliacaoProgramaDao recursoProgramaDao;
	
	private ListaMensagemNegocio erros;
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessadorConclusaoAvaliacaoPrograma.class);
	
	/**
	 * Método responsável por realizar o processo de conclusão da avaliação de programas
	 * 
	 * @param fichas
	 * @param usuario
	 * @throws DAOException
	 */
	@Asynchronous
	public void concluirAvaliacaoPrograma(List<FichaAvaliacaoPrograma> fichas, UsuarioSucupira usuario) throws DAOException {

		String emailPrincipalUsuarioLogado = null;
		try {
			activateSessionContext(usuario);
			
			//Está sendo recuperado logo o email do usuário, pois quando ocorre alguma exceção
			//a transação é invalidada e não consegue mais realizar consultas
			emailPrincipalUsuarioLogado = getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getId());
			Programa programaAtual = null;
			
			Map<Long, RecursoAvaliacaoPrograma> mapaRecursosAvaliacaoPrograma = recursoProgramaDao.findByFichas(SucupiraUtil.getIdsObjetos(fichas));
			
			try {
				
				erros = new ListaMensagemNegocio();
				
				Map<Long, FichaAvaliacaoPrograma> fichasPrograma = getDao(FichaAvaliacaoProgramaDao.class).findFichaAvaliacaoProgramaById(SucupiraUtil.getIdsObjetos(fichas));
				Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> etapas = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(SucupiraUtil.getIdsObjetos(fichas, "preenchimentoFicha.id"));
				
				List<Long> idProgramas = SucupiraUtil.getIdsObjetos(fichas,"programa.id");
				Map<Programa, List<Curso>> mapaProgramaCursos = getDao(CursoDao.class).findAtivosByProgramas(idProgramas, false);
				Map<PeriodoAvaliacao, Map<Programa,AvaliacaoPrograma>> avaliacaoProgramas = new HashMap<PeriodoAvaliacao, Map<Programa,AvaliacaoPrograma>>();
				List<PeriodoAvaliacao> periodos = new ArrayList<PeriodoAvaliacao>();
				for(EtapaAvaliacao etapa : etapas.values()){
					if(!periodos.contains(etapa.getPeriodoAvaliacao())){
						periodos.add(etapa.getPeriodoAvaliacao());
						avaliacaoProgramas.put(etapa.getPeriodoAvaliacao(), getDao(AvaliacaoProgramaDao.class).findByProgramasPeriodo(idProgramas, etapa.getPeriodoAvaliacao().getId()));
					}
				}
				
				List<Programa> listaProgramasConcluidos = new ArrayList<Programa>();
				for (FichaAvaliacaoPrograma fichaPrograma : fichas){
					fichaPrograma = fichasPrograma.get(fichaPrograma.getId());
					fichaPrograma.getPreenchimentoFicha().setFichaAvaliacao(new FichaAvaliacao());
					fichaPrograma.getPreenchimentoFicha().getFichaAvaliacao().setEtapa(etapas.get(fichaPrograma.getPreenchimentoFicha()));
					fichaPrograma.setAvaliacaoPrograma(avaliacaoProgramas.get(fichaPrograma.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao()).get(fichaPrograma.getPrograma()));
					fichaPrograma.getPrograma().setCursos(mapaProgramaCursos.get(fichaPrograma.getPrograma()));
					
					if (!validate(fichaPrograma))
						continue;
					
					RecursoAvaliacaoPrograma recurso =  mapaRecursosAvaliacaoPrograma.get(fichaPrograma.getId());
					int anoBase = CalendarUtil.getAno(fichaPrograma.getPreenchimentoFicha().getDataDisponivel());
					programaAtual = fichaPrograma.getPrograma();
					
					if(ValidatorUtil.isNotEmpty(recurso)&& recurso.isAlteraNota()) {
						if (recurso.isDescredenciaDoutorado()){
							conclusaoComDesmembramento(anoBase,fichaPrograma);
						} else {
							conclusaoConvencional(anoBase, fichaPrograma, String.valueOf(recurso.getNotaRecurso()));
						}
						
						atualizarSituacaoAvaliacaoFicha(fichaPrograma,isRecomendado(String.valueOf(recurso.getNotaRecurso())));
					} else {
						if (fichaPrograma.isDesmembramentoCursoCtc()){
							conclusaoComDesmembramento(anoBase,fichaPrograma);
						} else {
							conclusaoConvencional(anoBase, fichaPrograma, String.valueOf(fichaPrograma.getPreenchimentoFicha().getNotaCtc()));
						}
						
						atualizarSituacaoAvaliacaoFicha(fichaPrograma,isRecomendado(String.valueOf(fichaPrograma.getPreenchimentoFicha().getNotaCtc())));
					}
					
					
					listaProgramasConcluidos.add(fichaPrograma.getPrograma());
				}
				
				enviarEmailSucessoDav(listaProgramasConcluidos, emailPrincipalUsuarioLogado);
				enviarEmailSucessoCoordenador(listaProgramasConcluidos);
			} catch (Exception e){
				LOGGER.error("Erro na conclusão da avaliação de programas", e);
				if (e instanceof NegocioException)
					enviarEmailErroConcluirPrograma((NegocioException) e,programaAtual, emailPrincipalUsuarioLogado);
				else
					enviarEmailErroConcluirPrograma(null,programaAtual, emailPrincipalUsuarioLogado);
			}
		} finally {
			if (!erros.isEmpty())
				enviarEmailErroConcluirPrograma(null, null, emailPrincipalUsuarioLogado);
			deactivateSessionContext();
		}
		
	}

	/**
	 * Método responsável por realizar o processo de conclusão da reconsideração avaliação de programas
	 * 
	 * @param fichas
	 * @param usuario
	 * @throws DAOException
	 */
	@Asynchronous
	public void concluirReconsideracaoAvaliacaoPrograma(List<FichaAvaliacaoPrograma> fichas, UsuarioSucupira usuario) throws DAOException {
		
		String emailPrincipalUsuarioLogado = null;
		try {
			
			activateSessionContext(usuario);
			
			//Está sendo recuperado logo o email do usuário, pois quando ocorre alguma exceção
			//a transação é invalidada e não consegue mais realizar consultas
			emailPrincipalUsuarioLogado = getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getId());
			Programa programaAtual = null;
			
			Map<Long, RecursoAvaliacaoPrograma> mapaRecursosAvaliacaoPrograma = recursoProgramaDao.findByFichas(SucupiraUtil.getIdsObjetos(fichas));
			
			try {
				
				erros = new ListaMensagemNegocio();
				
				Map<Long, FichaAvaliacaoPrograma> fichasPrograma = getDao(FichaAvaliacaoProgramaDao.class).findFichaAvaliacaoProgramaById(SucupiraUtil.getIdsObjetos(fichas));
				Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> etapas = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(SucupiraUtil.getIdsObjetos(fichas, "preenchimentoFicha.id"));
				
				List<Long> idProgramas = SucupiraUtil.getIdsObjetos(fichas,"programa.id");
				Map<Programa, List<Curso>> mapaProgramaCursos = getDao(CursoDao.class).findAtivosByProgramas(idProgramas, false);
				Map<PeriodoAvaliacao, Map<Programa,AvaliacaoPrograma>> avaliacaoProgramas = new HashMap<PeriodoAvaliacao, Map<Programa,AvaliacaoPrograma>>();
				List<PeriodoAvaliacao> periodos = new ArrayList<PeriodoAvaliacao>();
				for(EtapaAvaliacao etapa : etapas.values()){
					if(!periodos.contains(etapa.getPeriodoAvaliacao())){
						periodos.add(etapa.getPeriodoAvaliacao());
						avaliacaoProgramas.put(etapa.getPeriodoAvaliacao(), getDao(AvaliacaoProgramaDao.class).findByProgramasPeriodo(idProgramas, etapa.getPeriodoAvaliacao().getId()));
					}
				}
				
				List<Programa> listaProgramasConcluidos = new ArrayList<Programa>();
				for (FichaAvaliacaoPrograma fichaPrograma : fichas){
					fichaPrograma = fichasPrograma.get(fichaPrograma.getId());
					fichaPrograma.getPreenchimentoFicha().setFichaAvaliacao(new FichaAvaliacao());
					fichaPrograma.getPreenchimentoFicha().getFichaAvaliacao().setEtapa(etapas.get(fichaPrograma.getPreenchimentoFicha()));
					fichaPrograma.setAvaliacaoPrograma(avaliacaoProgramas.get(fichaPrograma.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao()).get(fichaPrograma.getPrograma()));
					fichaPrograma.getPrograma().setCursos(mapaProgramaCursos.get(fichaPrograma.getPrograma()));
					
					if (!validateReconsideracao(fichaPrograma))
						continue;
					
					RecursoAvaliacaoPrograma recurso =  mapaRecursosAvaliacaoPrograma.get(fichaPrograma.getId());
					
					int anoBase = CalendarUtil.getAno(fichaPrograma.getPreenchimentoFicha().getReconsideracao().getDataDisponivel());

					if(ValidatorUtil.isNotEmpty(recurso)&& recurso.isAlteraNota()) {
						if (recurso.isDescredenciaDoutorado()){
							conclusaoComDesmembramento(anoBase,fichaPrograma);
						} else {
							for (Curso curso : fichaPrograma.getPrograma().getCursos()){
								conclusaoConvencionalReconsideracao(anoBase, curso, String.valueOf(recurso.getNotaRecurso()));
							}
						}
						atualizarSituacaoAvaliacaoFicha(fichaPrograma,isRecomendadoReconsideracao(String.valueOf(recurso.getNotaRecurso())));
						
					}else {
					
						programaAtual = fichaPrograma.getPrograma();
						if (fichaPrograma.isDesmembramentoCursoReconsideracaoCtc()){
							conclusaoComDesmembramento(anoBase,fichaPrograma);
						} else {
							for (Curso curso : fichaPrograma.getPrograma().getCursos())
								conclusaoConvencionalReconsideracao(anoBase, curso, String.valueOf(fichaPrograma.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc()));
						}
						atualizarSituacaoAvaliacaoFicha(fichaPrograma,isRecomendadoReconsideracao(String.valueOf(fichaPrograma.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc())));
					}
					listaProgramasConcluidos.add(fichaPrograma.getPrograma());
				}
				
				enviarEmailSucessoDav(listaProgramasConcluidos, emailPrincipalUsuarioLogado);
				enviarEmailSucessoCoordenador(listaProgramasConcluidos);
			} catch (Exception e){
				LOGGER.error("Erro na conclusão da avaliação de programas", e);
				if (e instanceof NegocioException)
					enviarEmailErroConcluirPrograma((NegocioException) e,programaAtual, emailPrincipalUsuarioLogado);
				else
					enviarEmailErroConcluirPrograma(null,programaAtual, emailPrincipalUsuarioLogado);
			}
		} finally {
			if (!erros.isEmpty())
				enviarEmailErroConcluirPrograma(null, null, emailPrincipalUsuarioLogado);
			deactivateSessionContext();
		}
		
	}
	
	/**
	 * responsável por atualizas as situação da avaliação e da ficha.
	 * 
	 * @param ficha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void atualizarSituacaoAvaliacaoFicha(FichaAvaliacaoPrograma ficha, boolean isRecomendado) throws NegocioException, DAOException {
		if (isRecomendado) {
			processadorAvaliacao.atualizarSituacao(ficha.getAvaliacaoPrograma(), new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.RECOMENDADO), 
					"Avaliação de programa concluída com sucesso.");
		} else {
			processadorAvaliacao.atualizarSituacao(ficha.getAvaliacaoPrograma(), new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.NAO_RECOMENDADO), 
					"Avaliação de programa concluída com sucesso.");
		}
	}

	/**
	 * Método que realiza o processo de conclusão convencional da avaliação. Atribui o conceito ao(s) curso(s) e em caso de nota inferior a 3, 
	 * realiza a mudança de situação para 'EM DESATIVACAO'.
	 * 
	 * @param anoBase
	 * @param ficha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void conclusaoConvencional(int anoBase,FichaAvaliacaoPrograma ficha, String nota) throws DAOException, NegocioException {
		if (ficha.getPrograma().getCursos()!=null) {
			for (Curso curso : ficha.getPrograma().getCursos()){
				processadorConceito.cadastrarConceitoAvaliacao(curso, nota, anoBase);
				
				if (!isRecomendado(nota) && curso.isEmFuncionamento()){
					processadorCurso.atualizarSituacaoCurso(curso, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
				}
			}
		}
	}

	private boolean isRecomendado(String nota) {
		return Integer.parseInt(nota) >= CONCEITO_BASE_RECOMENDACAO;
	}

	/**
	 * Método que realiza o processo de conclusão convencional da reconsideração da avaliação. Atribui o conceito ao(s) curso(s) e em caso de nota inferior a 3, 
	 * realiza a mudança de situação para 'EM DESATIVACAO'.
	 * 
	 * @param anoBase
	 * @param ficha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void conclusaoConvencionalReconsideracao(int anoBase,Curso curso, String nota) throws DAOException, NegocioException {
		
		processadorConceito.cadastrarConceitoAvaliacao(curso, nota, anoBase);
		
		if (!isRecomendadoReconsideracao(nota) && curso.isEmFuncionamento()){
			processadorCurso.atualizarSituacaoCurso(curso, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
		}
	}
	
	private boolean isRecomendadoReconsideracao(String nota) {
		return Integer.parseInt(nota) >= CONCEITO_BASE_RECOMENDACAO;
	}
	
	/**
	 * Método que realiza o processo de conclusão da avaliação em casos de desmembramento. Atribui o conceito 3 ao curso de mestrado, nota 2 ao doutorado e 
	 * realiza a mudança de situação do curso de doutorado para 'EM DESATIVACAO'.
	 * 
	 * @param anoBase
	 * @param ficha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void conclusaoComDesmembramento(int anoBase, FichaAvaliacaoPrograma ficha) throws DAOException, NegocioException {
		Map<Long,Long> mapCursos = ficha.getPrograma().mapCursosGrauId();
		
		//Validação curso de Mestrado
		Curso cursoMestrado;
		if (mapCursos.containsKey(GrauAcademico.MESTRADO_ACADEMICO)) {
			cursoMestrado = new Curso(mapCursos.get(GrauAcademico.MESTRADO_ACADEMICO));
			cursoMestrado.setPrograma(ficha.getPrograma());
			processadorConceito.cadastrarConceitoAvaliacao(cursoMestrado, CONCEITO_MESTRADO_DESMEMBRAMENTO, anoBase);
		}else if (mapCursos.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL)) {
			cursoMestrado = new Curso(mapCursos.get(GrauAcademico.MESTRADO_PROFISSIONAL));			
			cursoMestrado.setPrograma(ficha.getPrograma());
			processadorConceito.cadastrarConceitoAvaliacao(cursoMestrado, CONCEITO_MESTRADO_DESMEMBRAMENTO, anoBase);
		}
		
		//Validação curso de Doutorado
		Curso cursoDoutorado;
		if (mapCursos.containsKey(GrauAcademico.DOUTORADO)) {
			cursoDoutorado = new Curso(mapCursos.get(GrauAcademico.DOUTORADO));
			cursoDoutorado.setPrograma(ficha.getPrograma());
			Long notaDoutorado = ficha.getPreenchimentoFicha().getNotaDoutoradoCtc()<CONCEITO_MINIMO_DOUTORADO?CONCEITO_MINIMO_DOUTORADO:ficha.getPreenchimentoFicha().getNotaDoutoradoCtc();
			processadorConceito.cadastrarConceitoAvaliacao(cursoDoutorado, notaDoutorado.toString(), anoBase);
			processadorCurso.atualizarSituacaoCurso(cursoDoutorado, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
		}else if (mapCursos.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)) {
			cursoDoutorado = new Curso(mapCursos.get(GrauAcademico.DOUTORADO_PROFISSIONAL));
			cursoDoutorado.setPrograma(ficha.getPrograma());
			Long notaDoutorado = ficha.getPreenchimentoFicha().getNotaDoutoradoCtc()<CONCEITO_MINIMO_DOUTORADO?CONCEITO_MINIMO_DOUTORADO:ficha.getPreenchimentoFicha().getNotaDoutoradoCtc();
			processadorConceito.cadastrarConceitoAvaliacao(cursoDoutorado, notaDoutorado.toString(), anoBase);
			processadorCurso.atualizarSituacaoCurso(cursoDoutorado, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
		}
	}
	
	/**
	 * Responsável por validar as regras de negócio associadas ao processo de conclusão da avaliação de programas
	 * 
	 * @param fichaPrograma
	 * @return
	 * @throws DAOException
	 */
	private boolean validate(FichaAvaliacaoPrograma fichaPrograma) throws DAOException{

		AvaliacaoPrograma avaliacao = fichaPrograma.getAvaliacaoPrograma();
		
		if (avaliacao.getSituacao().getTipo().isResultadoPublicadoAnalise() || avaliacao.getSituacao().getTipo().isRetornadaProReitoria() || avaliacao.getSituacao().getTipo().isReconsideracaoEnviadaProReitoria()){
			Date dataPublicacao = getDao(FichaAvaliacaoPreenchidaDao.class).findDataPublicacao(fichaPrograma.getPreenchimentoFicha().getId());
			
			if (dataPublicacao.after(helper.getDataPublicacaoMaximaConclusaoProgramas()))
				erros.addErro("A avaliação do programa "+fichaPrograma.getPrograma().getDescricao()+" não pode ser concluida, pois ainda está dentro do prazo de reconsideração.");
		} else if (!avaliacao.getSituacao().getTipo().isRecusadaProReitoria()){
			erros.addErro("A avaliação do programa "+fichaPrograma.getPrograma().getDescricao()+" não encontra-se na fase adequada para conclusão.");
		}
		
		if (fichaPrograma.isDesmembramentoCursoCtc()){
			
			Map<Long,Long> mapaGrauCurso = fichaPrograma.getPrograma().mapCursosGrauId();
			if ((!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)) && 
				(!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)))
				erros.addErro("O programa "+fichaPrograma.getPrograma().getDescricao()+" está marcado para sofrer desmembramento mas não apresenta as condições necessárias (cursos de mestrado e doutorado ativos).");
			
			if (fichaPrograma.getPreenchimentoFicha().getNotaCtc() != 3)
				erros.addErro("O programa "+fichaPrograma.getPrograma().getDescricao()+" está marcado para sofrer desmembramento mas não apresenta as condições necessárias (nota final 3).");
		}
		
		RecursoAvaliacaoPrograma recurso = recursoProgramaDao.findByPeriodoPrograma(avaliacao.getPeriodoAvaliacao().getId(), avaliacao.getPrograma().getId());
		if (ValidatorUtil.isNotEmpty(recurso) && !recurso.isPublicado())
			erros.addErro("Existe um recurso ("+recurso.getNumeroAno()+") na situação '"+recurso.getStatusRecurso().getTitulo()+"' criado para esse programa.");
		
		if (!erros.isEmpty())
			return false;
		
		return true;
	}
	
	/**
	 * Responsável por validar as regras de negócio associadas ao processo de conclusão da reconsideracao da avaliação de programas
	 * 
	 * @param fichaPrograma
	 * @return
	 * @throws DAOException
	 */
	private boolean validateReconsideracao(FichaAvaliacaoPrograma fichaPrograma) throws DAOException{

		AvaliacaoPrograma avaliacao = fichaPrograma.getAvaliacaoPrograma();
		
		if (!avaliacao.getSituacao().getTipo().isResultadoPublicadoReconsideracao()){
			erros.addErro("A avaliação do programa "+fichaPrograma.getPrograma().getDescricao()+" não encontra-se na fase adequada para conclusão.");
		}
		
		if (fichaPrograma.isDesmembramentoCursoReconsideracaoCtc()){
			
			Map<Long,Long> mapaGrauCurso = fichaPrograma.getPrograma().mapCursosGrauId();
			if (!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO))
				erros.addErro("O programa "+fichaPrograma.getPrograma().getDescricao()+" está marcado para sofrer desmembramento mas não apresenta as condições necessárias (cursos de mestrado e doutorado ativos).");
			
			if (fichaPrograma.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() != 3)
				erros.addErro("O programa "+fichaPrograma.getPrograma().getDescricao()+" está marcado para sofrer desmembramento mas não apresenta as condições necessárias (nota final 3).");
		}
		
		RecursoAvaliacaoPrograma recurso = recursoProgramaDao.findByPeriodoPrograma(avaliacao.getPeriodoAvaliacao().getId(), avaliacao.getPrograma().getId());
		if (ValidatorUtil.isNotEmpty(recurso) && !recurso.isPublicado())
			erros.addErro("Existe um recurso ("+recurso.getNumeroAno()+") na situação '"+recurso.getStatusRecurso().getTitulo()+"' criado para esse programa.");
		
		if (!erros.isEmpty())
			return false;
		
		return true;
	}
	
	/**
	 * Envia um email informando os programas que concluiram com sucesso.
	 * @param propostasConcluidas
	 * @param msg
	 */
	private void enviarEmailSucessoDav(List<Programa> programasConcluidos,String emailPrincipalUsuarioLogado) {
		
		StringBuilder builder = new StringBuilder();
		
		if (!programasConcluidos.isEmpty()){
			
			builder.append("Prezado(a) Gestor(a) DAV,<br><br>");
			builder.append("O processo de conclusão de avaliação de programa foi executada com sucesso! Segue abaixo a relação de programas: <br><br>");
			
			for (Programa p : programasConcluidos){
				builder.append("<p>"+p.getDescricao()+"</p>");
			}
			builder.append("<br><br>");
			builder.append("Para visualizar o resultado do processamento, basta acessar: <br>");
			builder.append("<b>Painel de Módulos</b> > <b>Gestão de Programas</b> > <b>Manutenção de Programas</b> > <b>Listar/Alterar</b>. <br>");
			builder.append("E realizar a consulta com os dados do(s) programa(s) desejado(s).<br>");
			
		}
		
		if (!erros.isEmpty()){
			builder.append(textoEmailErroRegraNegocio());
		}
		
		if (!builder.toString().isEmpty())
			enviarEmailUsuario(emailPrincipalUsuarioLogado, builder.toString());
		
	}
	
	/**
	 * Envia um email informando ao coordenador do programa sobre a conclusão da avaliação de seu programa.
	 * @param propostasConcluidas
	 */
	private void enviarEmailSucessoCoordenador(List<Programa> programasConcluidos) {
		
		
		if (!programasConcluidos.isEmpty()){
			
			Map<Programa, String> mapaEmail = getDao(CoordenadorProgramaDao.class).findEmailPrincipalByPrograma(SucupiraUtil.getIdsObjetos(programasConcluidos));
			
			for (Programa p : programasConcluidos){
				StringBuilder builder = new StringBuilder();
				builder.append("Prezado(a) Coordenador(a) de Programa,<br><br>");
				builder.append("O processo de avaliação do programa ");
				builder.append(p.getDescricao());
				builder.append(" foi concluído. Por favor, confira se a(s) nota(s) atribuída(s) ao(s) curso(s) reflete(m) aquela(s) apresentada(s) na ficha de avaliação disponível em seu perfil.");
				builder.append("<br>");
				builder.append("Em caso de dúvidas, entre em contato com a CAPES.");
				
				if (mapaEmail.containsKey(p))
					enviarEmailUsuario(mapaEmail.get(p), builder.toString());
			}
			
		}
		
	}
	
	/**
	 * Envia o email de erro caso algum erro tenha acontecido
	 * @param exception 
	 * @param usuario
	 * @param exception
	 */
	private void enviarEmailErroConcluirPrograma(NegocioException e, Programa programa, String emailPrincipalUsuarioLogado) {
		
		StringBuilder mensagem = new StringBuilder();
		mensagem.append(textoEmailErroConclusao(programa));
		
		String motivos = "";
		if (!erros.isEmpty()){
			motivos = textoEmailErroRegraNegocio();
		}
		
		if (e != null){
			motivos = textoEmailErroRegraNegocioExternos(e);
		}
		
		if (!motivos.isEmpty()){
			mensagem.append("<br><br>Logo abaixo, encontram-se os motivos.");
			mensagem.append(motivos);
		}
			
		if (!mensagem.toString().isEmpty())
			enviarEmailUsuario(emailPrincipalUsuarioLogado, mensagem.toString());
	}
	
	/**
	 * Mensagem em caso de erro na conclusão
	 * 
	 * @param programa
	 * @return
	 */
	private String textoEmailErroConclusao(Programa programa) {
		
		Calendar cal = Calendar.getInstance();
		StringBuilder builder = new StringBuilder();
		
		builder.append("Prezado(a) Gestor(a) DAV,<br><br> ");
		builder.append("ocorreu um problema durante a conclusão da avaliação ");
		if(programa != null){
			builder.append("do programa "+programa.getDescricao());
		}else{
			builder.append("de programa");
		}
		builder.append(" e o processamento foi cancelado às "+StringUtil.formataHora(cal.getTime()));
		builder.append(" do dia "+StringUtil.formataData(cal.getTime())+". O setor responsável já foi notificado");
		builder.append(" e tomará medidas para solucionar o problema.");
		
		return builder.toString();
	}

	/**
	 * Envia mensagem email passado como parametro.
	 * 
	 * @param emailPrincipalUsuarioLogado
	 * @param texto
	 */
	private void enviarEmailUsuario(String emailPrincipalUsuarioLogado,String texto) {
		if(isNotEmpty(emailPrincipalUsuarioLogado)){
			enviarEmail(emailPrincipalUsuarioLogado, "Conclusão da Avaliação de Programas", texto);
		}
	}
	
	/**
	 * Monta texto do email contendo os problemas de regras de negócio de outros processadores
	 * @param erros
	 */
	private String textoEmailErroRegraNegocioExternos(NegocioException e) {
		StringBuilder builder = new StringBuilder();
		
		builder.append("<br><br>");
		if (ValidatorUtil.isNotEmpty(e.getListaMensagens())){
			for (String msg : e.getListaMensagens().getMensagens()){
				builder.append("<p>"+msg+"</p>");
			}
		} else {
			builder.append("<p>"+e.getMessage()+"</p>");
		}
		
		return builder.toString();
	}
	
	/**
	 * Monta o texto do email contendo os problemas de regras de negócio
	 * @param erros
	 */
	private String textoEmailErroRegraNegocio() {
		StringBuilder builder = new StringBuilder();
		
		builder.append("<br><br>" +
						"Programa(s) que apresenta(m) inconsistência(s) durante o processo e não foram concluidos. " +
						"<br><br>");
		
		for (String e : erros.getMensagens()){
			builder.append("<p>"+e+"</p>");
		}
		
		erros = new ListaMensagemNegocio();
		return builder.toString();
	}
	
	/**
	 * Ativa o contexto de sessão e seta o usuário logado na sessão
	 * @param usuario
	 */
	private void activateSessionContext(UsuarioSucupira usuario) {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		getInfoUsuario().newUsuario(usuario);
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	private void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}
}
