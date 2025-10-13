package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaAreaConcentracaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.validador.DisciplinaValidador;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;


/**
 * Responsável por realizar as validações das regras de negócio que envolve Disciplinas
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorDisciplina extends ProcessadorSucupira{
	
	/** Dao de disciplina, usado durante o processamento */
	@Inject
	private DisciplinaDao dao;
	
	
	@Inject
	private DisciplinaValidador validador;
	
	@Inject
	AreaConcentracaoProgramaDao areaConcentracaoDao;
	
	/**
	 * Método que realiza a validação de uma {@link Disciplina}
	 * 
	 * @param disciplina
	 * @throws NegocioException
	 */
	private void validate(Disciplina disciplina) throws NegocioException{
		
		List<String> erros = validador.validaRegrasDadosObrigatorios(disciplina);
		
		if(!erros.isEmpty()) {
			throw new NegocioException(erros);
		}
		
		erros.addAll(validador.validateAssociacaoDisciplinaAreaConcentracao(disciplina));
		erros.addAll(validador.validaAssociacaoCurso_Processador(disciplina));
		
		if(!erros.isEmpty()) {
			throw new NegocioException(erros);
		}		
			
	}
	
	/**
	 * Método que realiza o cadastro da {@link Disciplina}
	 * 
	 * @param disciplina
	 * @param usuario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrarAlterar(Disciplina disciplina) throws NegocioException, DAOException{
		
		disciplina.setNome(disciplina.getNome().toUpperCase());
		disciplina.setSigla(disciplina.getSigla().toUpperCase());
		disciplina.setNumero(disciplina.getNumero().toUpperCase());
		
		validate(disciplina);
					
		Collection<DisciplinaAreaConcentracao> areasRemovidas = null; 
		List<DisciplinaAreaConcentracao> areas = null;
		Collection<DisciplinaCurso> cursosRemovidos = null;
		List<DisciplinaCurso> cursos = null;
		
		if(disciplina.getDisciplinaAreaConcentracaoRemovidas() != null)
			areasRemovidas = disciplina.getDisciplinaAreaConcentracaoRemovidas();
		
		if(disciplina.getDisciplinasCursoRemovidas() != null)
			cursosRemovidos = disciplina.getDisciplinasCursoRemovidas();
		
		if(disciplina.getDisciplinaAreaConcentracao() != null)
			areas = disciplina.getDisciplinaAreaConcentracao();
		
		if(disciplina.getDisciplinasCurso() != null)
			cursos = disciplina.getDisciplinasCurso();
		
		/* Enviando coleções nulas para persistir apenas disciplina. */
		disciplina.setDisciplinaAreaConcentracaoRemovidas(null);
		disciplina.setDisciplinasCursoRemovidas(null);
		disciplina.setDisciplinaAreaConcentracao(null);
		disciplina.setDisciplinasCurso(null);
		
		save(disciplina);
		
		/* Setando coleções a serem manipuladas. */
		disciplina.setDisciplinaAreaConcentracaoRemovidas(areasRemovidas);
		disciplina.setDisciplinasCursoRemovidas(cursosRemovidos);
		disciplina.setDisciplinaAreaConcentracao(areas);
		disciplina.setDisciplinasCurso(cursos);
		
		
		cadastrarAlterarColecoes(disciplina);
	}
	
	/**
	 * Método que salva as áreas de concentração e os cursos da {@link Disciplina}
	 * 
	 * @param disciplina
	 * @throws DAOException
	 */
	private void cadastrarAlterarColecoes(Disciplina disciplina) throws DAOException {
		
		/** Removendo as áreas de concentração removidas */
		if(disciplina.getDisciplinaAreaConcentracaoRemovidas() != null){
			for(DisciplinaAreaConcentracao d : disciplina.getDisciplinaAreaConcentracaoRemovidas()){
				d.setDisciplina(disciplina);
				if(d.getId() > 0)
					remove(d);
			}
		}
		
		/** Removendo os cursos */
		if(disciplina.getDisciplinasCursoRemovidas() != null){
			for(DisciplinaCurso c : disciplina.getDisciplinasCursoRemovidas()){
				c.setDisciplina(disciplina);
				if(c.getId() > 0)
					remove(c);
			}
		}
		
		/** Salvando ou atualizando as áreas de concentração */
		if(disciplina.getDisciplinaAreaConcentracao() != null){
			for(DisciplinaAreaConcentracao dac : disciplina.getDisciplinaAreaConcentracao()){
				dac.setDisciplina(disciplina);
				save(dac);
			}
		}
		
		
		/** Salvando ou atualizando os cursos */
		if(disciplina.getDisciplinasCurso() != null){
			for(DisciplinaCurso dc : disciplina.getDisciplinasCurso()) {
				
				dc.setDisciplina(disciplina);
				
				if(isEmpty(dc.getDataInclusao()))
					dc.setDataInclusao(new Date());
				
				dc.setDataExclusao(null);
				
				save(dc);
			}
		}
	}

	/**
	 * Método que remove a {@link Disciplina}
	 * 
	 * @param disciplina
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(Disciplina disciplina) throws NegocioException, DAOException{
		
		validador.validaRemocao(disciplina);
		
		List<DisciplinaCurso> disciplinaCursos = getDao(DisciplinaCursoDao.class).findProjetadoByDisciplina(disciplina.getId());
		for(DisciplinaCurso dc: disciplinaCursos)
			remove(dc);
		
		List<DisciplinaAreaConcentracao> disciplinaAreasConcentracao = getDao(DisciplinaAreaConcentracaoDao.class).findProjetadoByDisciplinaArea(disciplina.getId(), 0);
		for(DisciplinaAreaConcentracao dac: disciplinaAreasConcentracao)
			dao.remove(dac);
		
		remove(disciplina);
	}
	
	public Map<Disciplina,Disciplina> migraDisciplina(List<Disciplina> disciplinas, Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<Curso,Curso> cursoDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara, Programa programaOrigem, Programa programaDestino,
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(disciplinas))
			throw new NegocioException("Não foram informadas disciplinas para migração.");
		
		List<Disciplina> disciplinasBD = getGenericDao().findByField(Disciplina.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Disciplina disciplina : disciplinas){
			if (!disciplinasBD.contains(disciplina)){
				erros.addErro("A disciplina "+disciplina.getDescricao()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Disciplina,Disciplina> disciplinaDePara = new HashMap<>();
		
		for (Disciplina disciplina : disciplinasBD){
			
			try {
				if (disciplinas.contains(disciplina)){
					Disciplina novaDisciplina = CloneUtil.clone(disciplina);
					novaDisciplina.setId(0);
					novaDisciplina.setProgramaInstituicao(programaIesDePara.get(disciplina.getProgramaInstituicao()));
					novaDisciplina.setPrograma(programaDestino);
					novaDisciplina.setTurmas(null);
					
					if (ValidatorUtil.isNotEmpty(disciplina.getDisciplinaAreaConcentracao())){
						novaDisciplina.setDisciplinaAreaConcentracao(new ArrayList<DisciplinaAreaConcentracao>());
						for (DisciplinaAreaConcentracao disciplinaArea : disciplina.getDisciplinaAreaConcentracao()){
							if (areaDePara.containsKey(disciplinaArea.getAreaConcentracaoPrograma())){
								DisciplinaAreaConcentracao novaDisciplinaArea = CloneUtil.clone(disciplinaArea);
								novaDisciplinaArea.setId(0);
								novaDisciplinaArea.setPrograma(programaDestino);
								novaDisciplinaArea.setAreaConcentracaoPrograma(areaDePara.get(disciplinaArea.getAreaConcentracaoPrograma()));
								
								novaDisciplina.getDisciplinaAreaConcentracao().add(novaDisciplinaArea);
							}
						}
					} else {
						novaDisciplina.setDisciplinaAreaConcentracao(null);
					}
					
					if (ValidatorUtil.isNotEmpty(disciplina.getDisciplinasCurso())){
						novaDisciplina.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
						for (DisciplinaCurso disciplinaCurso : disciplina.getDisciplinasCurso()){
							DisciplinaCurso novaDisciplinaCurso = CloneUtil.clone(disciplinaCurso);
							novaDisciplinaCurso.setId(0);
							novaDisciplinaCurso.setCurso(cursoDePara.get(disciplinaCurso.getCurso()));
							novaDisciplinaCurso.setPrograma(programaDestino);
							novaDisciplinaCurso.setProgramaInstituicao(programaIesDePara.get(disciplinaCurso.getProgramaInstituicao()));
							
							novaDisciplina.getDisciplinasCurso().add(novaDisciplinaCurso);
						}
					} else {
						novaDisciplina.setDisciplinasCurso(null);
					}
					
					cadastrarAlterar(novaDisciplina);
					disciplinaDePara.put(disciplina, novaDisciplina);
					
					if (status != null)
						status.notificaValorStatusMigracao(Disciplina.class,disciplina.getId(), novaDisciplina.getId());
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a disciplina "+disciplina.getDescricao().toUpperCase()+" migradas.",e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		return disciplinaDePara;
	}
	
	public Map<Disciplina,Disciplina> fundiDisciplina(List<Disciplina> disciplinas, Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<Curso,Curso> cursoDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara, Programa programaOrigem, Programa programaDestino,
			Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(disciplinas))
			throw new NegocioException("Não foram informadas disciplinas para migração.");
		
		List<Disciplina> disciplinasBD = getGenericDao().findByField(Disciplina.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Disciplina disciplina : disciplinas){
			if (!disciplinasBD.contains(disciplina)){
				erros.addErro("A disciplina "+disciplina.getDescricao().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			}
			
			if (!MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, disciplina.getDataInclusao(), disciplina.getDataExclusao()))
				erros.addErro("O período da disciplina "+disciplina.getDescricao().toUpperCase()+" no programa está fora da data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<Disciplina> disciplinasDestino = getGenericDao().findByField(Disciplina.class, "programa.id", programaDestino.getId());
		
		Map<Disciplina,Disciplina> disciplinaDePara = new HashMap<>();
		disciplina:for (Disciplina disciplina : disciplinasBD){
			
			try {
				if (disciplinas.contains(disciplina)){
					for (Disciplina disciplinaDestino : disciplinasDestino){
						
						if (disciplina.getSigla().equalsIgnoreCase(disciplinaDestino.getSigla()) && disciplina.getNumero().equalsIgnoreCase(disciplinaDestino.getNumero())){
							
							List<Curso> cursosDestino = new ArrayList<>();
							for (DisciplinaCurso dcd : disciplinaDestino.getDisciplinasCurso()){
								cursosDestino.add(dcd.getCurso());
							}
							
							for (DisciplinaCurso dco : disciplina.getDisciplinasCurso()){
								Curso cursoDestino = cursoDePara.get(dco.getCurso());
								
								if (!cursosDestino.contains(cursoDestino)){
									
									DisciplinaCurso novaDisciplinaCurso = new DisciplinaCurso();
									novaDisciplinaCurso.setId(0);
									novaDisciplinaCurso.setDisciplina(disciplinaDestino);
									novaDisciplinaCurso.setCurso(cursoDestino);
									novaDisciplinaCurso.setPrograma(programaDestino);
									novaDisciplinaCurso.setProgramaInstituicao(programaIesDePara.get(dco.getProgramaInstituicao()));
									novaDisciplinaCurso.setDataInclusao(dataReferencia);
									
									save(novaDisciplinaCurso);
								}
								
							}
							
							disciplinaDePara.put(disciplina, disciplinaDestino);
							
							if (status != null)
								status.notificaValorStatusMigracao(Disciplina.class,disciplina.getId(), disciplinaDestino.getId());
							
							continue disciplina;
						}
						
					}
					
					Disciplina novaDisciplina = CloneUtil.clone(disciplina);
					novaDisciplina.setId(0);
					novaDisciplina.setProgramaInstituicao(programaIesDePara.get(disciplina.getProgramaInstituicao()));
					novaDisciplina.setPrograma(programaDestino);
					novaDisciplina.setTurmas(null);
					novaDisciplina.setDataInclusao(dataReferencia);
					
					if (ValidatorUtil.isNotEmpty(disciplina.getDisciplinaAreaConcentracao())){
						novaDisciplina.setDisciplinaAreaConcentracao(new ArrayList<DisciplinaAreaConcentracao>());
						for (DisciplinaAreaConcentracao disciplinaArea : disciplina.getDisciplinaAreaConcentracao()){
							
							if (areaDePara.containsKey(disciplinaArea.getAreaConcentracaoPrograma())){
								DisciplinaAreaConcentracao novaDisciplinaArea = CloneUtil.clone(disciplinaArea);
								novaDisciplinaArea.setId(0);
								novaDisciplinaArea.setPrograma(programaDestino);
								novaDisciplinaArea.setAreaConcentracaoPrograma(areaDePara.get(disciplinaArea.getAreaConcentracaoPrograma()));
								
								novaDisciplina.getDisciplinaAreaConcentracao().add(novaDisciplinaArea);
							}
						}
					} else {
						novaDisciplina.setDisciplinaAreaConcentracao(null);
					}
					
					if (ValidatorUtil.isNotEmpty(disciplina.getDisciplinasCurso())){
						novaDisciplina.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
						for (DisciplinaCurso disciplinaCurso : disciplina.getDisciplinasCurso()){
							if (MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, disciplinaCurso.getDataInclusao(), disciplinaCurso.getDataExclusao())){
								DisciplinaCurso novaDisciplinaCurso = CloneUtil.clone(disciplinaCurso);
								novaDisciplinaCurso.setId(0);
								novaDisciplinaCurso.setCurso(cursoDePara.get(disciplinaCurso.getCurso()));
								novaDisciplinaCurso.setPrograma(programaDestino);
								novaDisciplinaCurso.setProgramaInstituicao(programaIesDePara.get(disciplinaCurso.getProgramaInstituicao()));
								novaDisciplinaCurso.setDataInclusao(dataReferencia);
								
								novaDisciplina.getDisciplinasCurso().add(novaDisciplinaCurso);
							}
						}
					} else {
						novaDisciplina.setDisciplinasCurso(null);
					}
					
					cadastrarAlterar(novaDisciplina);
					disciplinaDePara.put(disciplina, novaDisciplina);
					
					if (status != null)
						status.notificaValorStatusMigracao(Disciplina.class,disciplina.getId(), novaDisciplina.getId());
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão da disciplina "+disciplina.getDescricao().toUpperCase()+".",e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		return disciplinaDePara;
	}
}
