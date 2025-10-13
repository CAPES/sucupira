package br.gov.capes.sucupira.gestaoppg.helper;

import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaModalidadeDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoProgramaCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoEntidadeSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dto.SolicitacaoCoordenadorDto;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;

public class SolicitacaoCoordenadorHelper extends AbstractSucupiraHelper {
	
	private Map<TipoSolicitacao, List<SolicitacaoCoordenadorDto>>  mapaSolicitacao;
	
	@Inject
	private SolicitacaoCoordenadorDao solicitacaoDao;
	
	@Inject
	private ProgramaModalidadeDao modalidadeDao;
	
	@Inject
	private AreaConhecimentoDao areaDao;
	
	@Inject
	private SituacaoProgramaCursoDao situacaoPpgCursoDao;
	
	public Programa setSituacoesProgramaAnoBase(Programa programa, int anoBase) {
		
		mapaSolicitacao = solicitacaoDao.findByPrograma(programa.getId(), anoBase);
		Programa ppg = new Programa();
		ppg.setSituacaoPrograma(situacaoPpgCursoDao.findSituacaoProgramaByAno(programa.getId(), anoBase));
		
		for(TipoSolicitacao tipoSol : mapaSolicitacao.keySet()) {
			List<SolicitacaoCoordenadorDto> solicitacoes = mapaSolicitacao.get(tipoSol);
			
			if (tipoSol.getId() == TipoSolicitacao.MUDANCA_AREA_BASICA) {
				for (SolicitacaoCoordenadorDto s : solicitacoes) {
					if (s.getSituacao() == StatusSolicitacao.PUBLICADA || s.getSituacao() == StatusSolicitacao.A_PUBLICAR) {
						ppg.setAreaConhecimento(areaDao.findByPrimaryKey(AreaConhecimento.class, s.getIdAreaAntiga()));
					}
				}
			} else if (tipoSol.getId() == TipoSolicitacao.MUDANCA_MODALIDADE) {
				for (SolicitacaoCoordenadorDto s : solicitacoes) {
					ppg.setModalidade(modalidadeDao.findById(s.getIdModalidadeAntiga()));
				}
			} else if (tipoSol.getId() == TipoSolicitacao.MUDANCA_NOME) {
				for (SolicitacaoCoordenadorDto s : solicitacoes) {
					if (s.getTipoEntidade() == TipoEntidadeSolicitacao.PROGRAMA)
						ppg.setNome(s.getNomeProgramaCursoAntigo());
				}
			}
		}
		
		
		return ppg;
	}
	
	public Curso setSituacoesCursoAnoBase(Curso curso, long idPrograma, int anoBase) {
		
		mapaSolicitacao = solicitacaoDao.findByPrograma(idPrograma, anoBase);
		Curso c = new Curso();
		
		for(TipoSolicitacao tipoSol : mapaSolicitacao.keySet()) {
			List<SolicitacaoCoordenadorDto> solicitacoes = mapaSolicitacao.get(tipoSol);
			
			if(tipoSol.getId() == TipoSolicitacao.MUDANCA_NOME) { 
				for(SolicitacaoCoordenadorDto s : solicitacoes) {
					if(s.getTipoEntidade() == TipoEntidadeSolicitacao.CURSO && curso.getId() == s.getIdEntidade()) 
						c.setNome(s.getNomeProgramaCursoAntigo());
				}
			} else if(tipoSol.getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) {
				for(SolicitacaoCoordenadorDto s : solicitacoes) {
					if(s.getIdCursoAlteracao() == curso.getId())
						c.setInicioFuncionamento(s.getDataInicioCursoOrigem());
				}
			} else if(tipoSol.getId() == TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO) {
				for(SolicitacaoCoordenadorDto s : solicitacoes) {
					if(s.getIdCursoAlteracao() == curso.getId())
						c.setInicioFuncionamento(s.getDataInicioCursoAntiga());
				}
			} else if(tipoSol.getId() == TipoSolicitacao.MUDANCA_MODALIDADE) {
				for(SolicitacaoCoordenadorDto s : solicitacoes) {
					c.setModalidade(areaDao.findByPrimaryKey(ProgramaModalidade.class, s.getIdModalidadeAntiga()));
					c.setGrauAcademico(GrauAcademico.getGrauAcademico(curso.getGrauAcademico().getId()));
				}
			}
			
		}
		
		return c;
	}

}
