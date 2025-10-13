package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ConsolidacaoProgramaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoDiscenteDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoDiscenteSituacaoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoDocenteDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoProducaoIntelectualDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoTrabalhoConclusaoDTO;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por montar todo o relatório de Consolidação de Programa
 * 
 * @author Jusabe Samuel
 *
 */
public class RelConsolidacaoProgramaBuilder {

	/**
	 * Monta todo o relatório
	 */
	public ConsolidacaoProgramaDTO buildRelatorio(int ano, long idPrograma, long idIes, boolean allIesPrograma) {
		long idIesConsulta = allIesPrograma ? 0 : idIes;

		ConsolidacaoProgramaDTO relatorioDTO = new ConsolidacaoProgramaDTO();
		
		buildDadosGerais(relatorioDTO, ano, idPrograma, idIes);
		
		buildDadosDiscente(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosDocente(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosParticipanteExterno(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosPosDoc(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosEgressos(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosAssuntosPrograma(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosContextoPesquisa(relatorioDTO, ano, idPrograma);
		
		buildDadosProducaoIntelectual(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		buildDadosTrabalhoConclusao(relatorioDTO, ano, idPrograma, idIesConsulta);
		
		return relatorioDTO;
	}
	
	/**
	 * Monta os dados gerais do relatório
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	public void buildDadosGerais(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setAno(ano);
		
		InstituicaoEnsino ies = BeanUtil.getBean(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(idIes);
		relatorioDTO.setDescricaoInstituicaoEnsino(ies.getNomeSigla());
		
		Programa p = BeanUtil.getBean(ProgramaDao.class).findNomePrograma(idPrograma);
		relatorioDTO.setDescricaoPrograma(p.getDescricao());
	}

	/**
	 * Monta os dados referentes a discentes
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosDiscente(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setDiscentes(new ArrayList<QuantitativoDiscenteDTO>());

		List<GrauAcademico> graus = BeanUtil.getBean(GrauAcademicoDao.class).findProjetadoByPrograma(idPrograma);
		for(GrauAcademico g : graus){
			QuantitativoDiscenteDTO q = new QuantitativoDiscenteDTO();
			q.setSituacoes(new ArrayList<QuantitativoDiscenteSituacaoDTO>());
			
			q.setNomeGrauAcademico(g.getDenominacao());
			q.setTempoMedioTitulacao(BeanUtil.getBean(DiscenteDao.class).getTempoMedioTitulacao(idPrograma, idIes, g.getId(), ano));
			
			HashMap<DiscenteSituacao, Long> mapSituacao = BeanUtil.getBean(DiscenteDao.class).getTotalDiscentes(idPrograma, idIes, g.getId(), 0, ano);
			
			List<DiscenteSituacao> situacoes = BeanUtil.getBean(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(g.getId(), false, null, null);
			for(DiscenteSituacao ds : situacoes){
				QuantitativoDiscenteSituacaoDTO situacaoDTO = new QuantitativoDiscenteSituacaoDTO();
				situacaoDTO.setIdDiscenteSituacao(ds.getId());
				situacaoDTO.setNomeDiscenteSituacao(ds.getDenominacao());
				
				if(mapSituacao.containsKey(ds))
					situacaoDTO.setQtDiscente(mapSituacao.get(ds).intValue());
				
				q.getSituacoes().add(situacaoDTO);
			}
			
			relatorioDTO.getDiscentes().add(q);
		}
	}

	/**
	 * Monta os dados referentes a docentes
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosDocente(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		HashMap<Long, Long> map = BeanUtil.getBean(DocenteDao.class).findTotalDocenteByCategoria(idPrograma, idIes, ano);
		
		relatorioDTO.setDocente(new QuantitativoDocenteDTO());
		if(map.containsKey(CategoriaDocente.COLABORADOR))
			relatorioDTO.getDocente().setQtColoborador(map.get(CategoriaDocente.COLABORADOR).intValue());
		if(map.containsKey(CategoriaDocente.PERMANENTE))
			relatorioDTO.getDocente().setQtPermanente(map.get(CategoriaDocente.PERMANENTE).intValue());
		if(map.containsKey(CategoriaDocente.VISITANTE))
			relatorioDTO.getDocente().setQtVisitante(map.get(CategoriaDocente.VISITANTE).intValue());
		
		relatorioDTO.getDocente().setQtTotalDocente(BeanUtil.getBean(DocenteDao.class).findTotalDocente(idPrograma, idIes, ano));
	}

	/**
	 * Monta os dados referentes a participantes externos
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosParticipanteExterno(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setQtParticipanteExterno(BeanUtil.getBean(ParticipanteExternoDao.class).findTotalParticipantes(idPrograma, idIes, ano));
	}
	
	/**
	 * Monta os dados referentes a pos-doc
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosPosDoc(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setQtPosDoc(BeanUtil.getBean(PosDocDao.class).findQtdByProgramaAnoIes(ano, idPrograma, idIes));
	}
	
	/**
	 * Monta os dados referentes a egresso
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosEgressos(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setGrauAcademicoEgresso(BeanUtil.getBean(EgressoDao.class).findMapGrauQuantidadeByProgramaIesAno(idPrograma, idIes, ano));
	}

	/**
	 * Monta os dados dos assuntos gerais
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosAssuntosPrograma(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setQtDisciplina(BeanUtil.getBean(DisciplinaDao.class).findTotalDisciplinas(idPrograma, 0, ano));
		relatorioDTO.setQtFinanciador(BeanUtil.getBean(FinanciadorDao.class).findTotalFinanciadores(idPrograma));
		relatorioDTO.setQtTurma(BeanUtil.getBean(TurmaDao.class).findTotalTurmas(idPrograma, 0, false, ano));
		relatorioDTO.setQtTurmaMinterDinter(BeanUtil.getBean(TurmaDao.class).findTotalTurmas(idPrograma, 0, true, ano));
	}

	/**
	 * Monta os dados do contexto de pesquisa
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	private void buildDadosContextoPesquisa(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma) {
		relatorioDTO.setQtAreaConcentracao(BeanUtil.getBean(AreaConcentracaoProgramaDao.class).findTotalAreaConcentracaoPrograma(idPrograma, ano));
		relatorioDTO.setQtLinhaPesquisa(BeanUtil.getBean(LinhaPesquisaDao.class).findTotalLinhasPesquisa(idPrograma, ano));
		relatorioDTO.setQtProjetoAndamento(BeanUtil.getBean(ProjetoPesquisaDao.class).findTotalProjetosPesquisaBySituacao(idPrograma, SituacaoProjeto.EM_ANDAMENTO, ano));
		relatorioDTO.setQtProjetoConcluido(BeanUtil.getBean(ProjetoPesquisaDao.class).findTotalProjetosPesquisaBySituacao(idPrograma, SituacaoProjeto.CONCLUIDO, ano));
	}

	/**
	 * Monta os dados de Produção Intelectual
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 * @date 20/07/21 - Redmine https://redmine.capes.gov.br/issues/31700 - Incluir número de egressos nas produções bibliográficas.
	 * 		 23/07/21 - Incluido regra para contabilizar o total de produções de egressos no valor total de produções.
	 * @author césar.awawdeh
	 */
	public void buildDadosProducaoIntelectual(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setProducoes(new ArrayList<QuantitativoProducaoIntelectualDTO>());
		
		HashMap<TipoProducao, Long> mapAutorDiscente = BeanUtil.getBean(ProducaoDao.class).findTotalProducoes(idPrograma, idIes, ano, true);
		HashMap<TipoProducao, Long> mapAutorNaoDiscente = BeanUtil.getBean(ProducaoDao.class).findTotalProducoes(idPrograma, idIes, ano, false);
		HashMap<TipoProducao, Long> mapEgresso = BeanUtil.getBean(ProducaoDao.class).findTotalProducoesTipoRelacionamentoPessoa(idPrograma, idIes, ano,TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO);
		
		LinkedHashMap<TipoProducao,Integer> map = BeanUtil.getBean(ProducaoDao.class).findTotalProducoesGroupedByTipo(idPrograma, idIes, ano);
		for(TipoProducao tipo : map.keySet()){
			QuantitativoProducaoIntelectualDTO q = new QuantitativoProducaoIntelectualDTO();
			q.setNomeTipo(tipo.getNome());
			q.setQtProducao(map.get(tipo));
			
			if(mapAutorDiscente.containsKey(tipo))
				q.setQtAutorDiscente(mapAutorDiscente.get(tipo).intValue());
			
			if(mapAutorNaoDiscente.containsKey(tipo))
				q.setQtAutorNaoDiscente(mapAutorNaoDiscente.get(tipo).intValue());
			
			if(mapEgresso.containsKey(tipo))
				q.setQtAutorEgresso(mapEgresso.get(tipo).intValue());

			
			relatorioDTO.getProducoes().add(q);
		}
	}

	/**
	 * Monta os dados de Trabalho de Conclusão
	 * @param relatorioDTO
	 * @param ano
	 * @param idPrograma
	 * @param idIes
	 */
	public void buildDadosTrabalhoConclusao(ConsolidacaoProgramaDTO relatorioDTO, int ano, long idPrograma, long idIes) {
		relatorioDTO.setTrabalhos(new ArrayList<QuantitativoTrabalhoConclusaoDTO>());
		
		HashMap<Long, Long> mapNivelQt = BeanUtil.getBean(TrabalhoConclusaoDao.class).findTotalTrabalhosConclusao(idPrograma, idIes, ano);
		
		List<GrauAcademico> graus = BeanUtil.getBean(GrauAcademicoDao.class).findProjetadoByPrograma(idPrograma);
		for(GrauAcademico grau : graus){
			QuantitativoTrabalhoConclusaoDTO q = new QuantitativoTrabalhoConclusaoDTO();
			q.setIdNivel(grau.getId());
			q.setNomeGrauAcademico(grau.getDenominacao());
			if(mapNivelQt.containsKey(grau.getId()))
				q.setQtTrabalhoConclusao(mapNivelQt.get(grau.getId()).intValue());
			
			relatorioDTO.getTrabalhos().add(q);
		}
	}
}
