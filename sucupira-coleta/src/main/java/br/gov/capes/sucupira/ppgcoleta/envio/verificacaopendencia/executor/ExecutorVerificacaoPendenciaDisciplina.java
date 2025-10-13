package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.AreaConcentracaoProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DisciplinaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria Disciplina
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaDisciplina extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private DisciplinaColetaDao disciplinaColetaDao;
	
	@Inject
	private AreaConcentracaoProgramaColetaDao areaConcentracaoProgramaColetaDao;
	
	@Inject
	private ProgramaColetaDao programaColetaDao; 
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.DISCIPLINA;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() throws SQLException {
		
		List<Disciplina> disciplinas = disciplinaColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario());
		
		if(isEmpty(disciplinas)){

			addPendenciaErro("O programa deve possuir ao menos uma disciplina associada.");
			
		}else{

			for(Disciplina disciplina : disciplinas){
				
				Pendencia pendencias = criarPendencia(disciplina.getNome(), disciplina);
				
				validateDadosObrigatorios(disciplina, pendencias);
				
				validateCursos(disciplina, pendencias);
				
				validateAreaConcentracao(disciplina, pendencias);
				
				addPendencia(pendencias);
			}
			
		}
		
	}

	/**
	 * Valida as áreas de concentração associadas a disciplina
	 * @param areasPrograma
	 * @param mapCursoArea
	 * @param disciplina
	 * @param pendencias
	 */
	private void validateAreaConcentracao(Disciplina disciplina, Pendencia pendencias) {
		if(isNotEmpty(disciplina.getDisciplinaAreaConcentracao())){
			
			HashSet<AreaConcentracaoPrograma> areasPrograma = areaConcentracaoProgramaColetaDao.findAreasConcentracaoByPrograma(getIdPrograma(), getAnoBaseCalendario(), false);
			
			List<Curso> cursosPrograma = programaColetaDao.findCursosByPrograma(getIdPrograma(), getAnoBaseCalendario());
			
			Map<Long, List<AreaConcentracaoPrograma>> mapCursoArea = getAreasConcentacaoCursos(cursosPrograma);
			
			for(DisciplinaAreaConcentracao areaDisciplina : disciplina.getDisciplinaAreaConcentracao()){
				
				AreaConcentracaoPrograma area = areaDisciplina.getAreaConcentracaoPrograma();
				
				if(!areasPrograma.contains(area)){
					pendencias.addMensagemErro("A área de concentração "+area.getNome().toUpperCase()+" associada à disciplina não pertence ao programa no ano base "+getAnoBaseCalendario()+".");
				}
														
				if(disciplina.getDataInclusao().before(area.getDataInclusao())){
					pendencias.addMensagemAviso("A área de concentração "+area.getNome().toUpperCase()+" possui data inicial posterior à data inicial da disciplina vinculada." );
				} 
				
				if(isNotEmpty(area.getDataExclusao())){
					
					if((area.getDataExclusao()).before(disciplina.getDataInclusao())){
						pendencias.addMensagemErro("A área de concentração "+area.getNome().toUpperCase()+" possui data final anterior à data inicial da disciplina vinculada." );
					}
					
					if(isNotEmpty(disciplina.getDataExclusao())){
						
						if(area.getDataExclusao().before(disciplina.getDataExclusao())){
							pendencias.addMensagemAviso("A área de concentração "+area.getNome().toUpperCase()+" é finalizada antes da data final da disciplina." );
						} else if(area.getDataInclusao().after(disciplina.getDataExclusao())){
							pendencias.addMensagemErro("A área de concentração "+area.getNome().toUpperCase()+" não é vigente no período da disciplina." );									
						}
						
					}
				}
				
				for(Curso c : disciplina.getCursos()){
					if(!mapCursoArea.containsKey(c.getId()) || !mapCursoArea.get(c.getId()).contains(areaDisciplina.getAreaConcentracaoPrograma())){
						pendencias.addMensagemErro("A área de concentração "+areaDisciplina.getAreaConcentracaoPrograma().getNome().toUpperCase()+" não está associada a algum de seus respectivos cursos.");						
					}
				}
			}
			
		}
	}

	/**
	 * Valida os cursos da disciplina
	 * @param disciplina
	 * @param pendencias
	 */
	private void validateCursos(Disciplina disciplina, Pendencia pendencias) {
		for(Curso curso : disciplina.getCursos()){
			if(curso.isDesativado()){
				pendencias.addMensagemErro("A situação atual do curso de " + curso.getDescricao() + 
										" não permite sua utilização para esta disciplina.");
			}
			if(ValidatorUtil.isNotEmpty(curso.getInicioFuncionamento())){
				if(!CalendarUtil.isOrdemTemporal(curso.getInicioFuncionamento(), disciplina.getDataInclusao(), true)){
					pendencias.addMensagemErro("A data de início da disciplina deve ser igual ou posterior à data de início do Curso");
				}
			}
		}
	}

	/**
	 * Valida os dados obrigatórios da disciplina
	 * @param disciplina
	 * @param pendencias
	 */
	private void validateDadosObrigatorios(Disciplina disciplina, Pendencia pendencias) {
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(disciplina.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(disciplina.getSigla(), "Sigla", lista);
		ValidatorUtil.validateRequired(disciplina.getNumero(), "Número", lista);
		ValidatorUtil.validateRequired(disciplina.getEmenta(), "Ementa", lista);
		ValidatorUtil.validateRequired(disciplina.getBibliografia(), "Bibliografia", lista);
		ValidatorUtil.validateRequired(disciplina.getDisciplinasCurso(), "Cursos", lista);
		ValidatorUtil.validateRequired(disciplina.getDataInclusao(), "Data de Início", lista);
		
		if(!lista.isEmpty())
			pendencias.addMensagemErro("Há dados obrigatórios que não foram informados.");
	}
	
	/**
	 * Recupera as áreas de concentração dos cursos.
	 * ID é o nível do curso.
	 * 
	 * @param cursos
	 * @return
	 */
	public Map<Long, List<AreaConcentracaoPrograma>> getAreasConcentacaoCursos(List<Curso> cursos){
		Map<Long, List<AreaConcentracaoPrograma>> cursoArea = new HashMap<Long, List<AreaConcentracaoPrograma>>();
		
		for(Curso c : cursos){
			
			if(!cursoArea.containsKey(c.getId()))
				cursoArea.put(c.getId(), new ArrayList<AreaConcentracaoPrograma>());
			
			for(AreaConcentracaoProgramaCurso area : c.getAreaConcentracaoProgramaCurso()){
				if(!cursoArea.get(c.getId()).contains(area.getAreaConcentracaoPrograma()))
					cursoArea.get(c.getId()).add(area.getAreaConcentracaoPrograma());
			}
		}
		
		return cursoArea;
	}

}
