package br.gov.capes.sucupira.ppgcoleta.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

/**
 * Dao responsável pelas consultas referentes ao Envio Coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class EnvioColetaDao extends GenericDao{
	
	/**
	 * Recupera as {@link AreaConcentracaoPrograma} de um {@link Programa} já enviado pelo 
	 * coleta
	 * 
	 * @param idAddPrograma
	 * @param idSituacao
	 * @return
	 */
	public List<AreaConcentracaoPrograma> findAreasConcentracao(long idAddPrograma){
		String hql = "SELECT addContexto.nomeAreaConcentracao, addContexto.dataInicioArea, addContexto.dataFimArea " +
					"FROM AddContexto addContexto " +
					"WHERE (addContexto.idLinhaPesquisa = 0 or addContexto.idLinhaPesquisa IS NULL) " +
					" AND (addContexto.idProjeto = 0 or addContexto.idProjeto IS NULL) " +
					" AND addContexto.addCurso IS NULL " +
					" AND addContexto.addPrograma.id = :idAddPrograma " +
					"ORDER BY addContexto.nomeAreaConcentracao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<AreaConcentracaoPrograma> areas = new ArrayList<AreaConcentracaoPrograma>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			area.setNome((String)obj[i++]);
			area.setDataInclusao((Date)obj[i++]);
			area.setDataExclusao((Date)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera os {@link ProgramaInstituicaoEnsino} vinculadas a um {@link Programa} já 
	 * enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findInstituicoes(long idAddPrograma){
		String hql = "SELECT addProgramaIes.id, addProgramaIes.programaIesPrincipal, " +
				"addProgramaIes.idIes, addProgramaIes.idPrograma, addProgramaIes.siglaIes, " +
				"addProgramaIes.nomeIes, addProgramaIes.municipioProgramaIes, " +
				"addProgramaIes.ufProgramaIes, " +
				"addProgramaIes.dataInicioVigencia , addProgramaIes.dataFimVigencia " +
				"FROM AddProgramaIes addProgramaIes " +
				"WHERE addProgramaIes.addPrograma.id = :idAddPrograma "+
				"ORDER BY addProgramaIes.nomeIes";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		for(int i = 0; i < lista.size(); i++){
			ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino();
			pIes.setPrograma(new Programa());
			pIes.setInstituicaoEnsino(new InstituicaoEnsino());
			pIes.setPeriodoAtual(new ProgramaIesPeriodo());
			pIes.setMunicipio(new Municipio());
			pIes.getMunicipio().setUf(new Uf());
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			pIes.setId((Long)obj[j++]);
			pIes.setPrincipal((Boolean)obj[j++]);
			pIes.getInstituicaoEnsino().setId((Long)obj[j++]);
			pIes.getPrograma().setId((Long)obj[j++]);
			pIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			pIes.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			pIes.getEnderecoFisico().getMunicipio().setNmMunicipio((String)obj[j++]);
			pIes.getEnderecoFisico().getMunicipio().getUf().setNmUf((String)obj[j++]);
			pIes.getPeriodoAtual().setDataInclusao(parseDate(obj[j++]));
			pIes.getPeriodoAtual().setDataExclusao(parseDate(obj[j++]));
			
			programasIes.add(pIes);
		}
		
		return programasIes;
	}
	
	/**
	 * Recupera os {@link Curso} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<Curso> findCursos(long idAddPrograma){
		String hql = 	" SELECT addCurso.id, addCurso.nome, " +
						" addCurso.idGrauAcademico, addCurso.nmGrauAcademico, " +
						" addCurso.situacaoCurso, addCurso.dataSituacaoCurso, " +
						" addCurso.dataPrevistaFuncionamento, addCurso.dataRecomendacao " +
						" FROM AddCurso addCurso " +
						" WHERE addCurso.addPrograma.id = :idAddPrograma " +
						" ORDER BY addCurso.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		for(int i = 0; i < lista.size(); i++){
			Curso curso = new Curso();
			curso.setSituacaoCurso(new SituacaoCurso());
			curso.getSituacaoCurso().setTipoSituacao(new TipoSituacao());
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			curso.setId((Long)obj[j++]);
			curso.setNome((String)obj[j++]);
			curso.getGrauAcademico().setId(parseLong(obj[j++]));
			curso.getGrauAcademico().setNome((String)obj[j++]);
			curso.getSituacaoCurso().getTipoSituacao().setDenominacao((String)obj[j++]);
			curso.getSituacaoCurso().setDataAlteracaoSituacao((Date)obj[j++]);
			curso.setInicioFuncionamento((Date)obj[j++]);
			curso.setDataRecomendacao((Date)obj[j++]);
			
			cursos.add(curso);
		}
		
		return cursos;
	}
	
	/**
	 * Responsável por recuperar os {@link MetadadosPrograma} de uma {@link PropostaPrograma}
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<MetadadosPrograma> findProposta(long idAddPrograma){
		String hql = " SELECT addProposta.idItemMetadado, addProposta.ordemItemMetadado, " +
					" addProposta.itemMetadado, addProposta.idDetalheItemMetadado, " +
					" addProposta.ordemDetalheItemMetadado, addProposta.detalheItemMetadado, " +
					" addProposta.idConteudoMetadado," +
					SQLUtil.removerQuebraPagina("addProposta.conteudoMetadado")+
					
					" FROM AddPropostaPrograma addProposta " +
					" WHERE addProposta.addPrograma.id = :idAddPrograma " +
					" ORDER BY addProposta.ordemItemMetadado, addProposta.ordemDetalheItemMetadado";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<MetadadosPrograma> metadados = new ArrayList<MetadadosPrograma>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			MetadadosPrograma metadado = new MetadadosPrograma();
			metadado.setId((Long)obj[i++]);
			metadado.setNrOrdemApresentacao((Long)obj[i++]);
			metadado.setNmItemPropostaPrograma((String)obj[i++]);
			metadado.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
			
			DetalheMetadadoPrograma detalhe = new DetalheMetadadoPrograma();
			detalhe.setId((Long)obj[i++]);
			detalhe.setNrOrdemApresentacao((Long)obj[i++]);
			detalhe.setNmDetalheMetadadoPrograma((String)obj[i++]);
			detalhe.setConteudosMetadado(new ArrayList<ConteudoMetadado>());
			
			ConteudoMetadado conteudo = new ConteudoMetadado();
			conteudo.setId((Long)obj[i++]);
			conteudo.setVlConteudoMetadado(parseString(obj[i++]));
			
			if(!metadados.contains(metadado))
				metadados.add(metadado);
			
			int index = metadados.indexOf(metadado);
			metadados.get(index).getDetalhesMetadadoPrograma().add(detalhe);

			int indexDetalhe = metadados.get(index).getDetalhesMetadadoPrograma().indexOf(detalhe);
			metadados.get(index).getDetalhesMetadadoPrograma().get(indexDetalhe).getConteudosMetadado().add(conteudo);
		}
		
		return metadados;
	}
	
	/**
	 * Recupera as {@link LinhaPesquisa} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<LinhaPesquisa> findLinhasPesquisa(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = " SELECT addContexto.id, addContexto.nomeLinhaPesquisa, " +
				" addContexto.dataInicioLinha, addContexto.dataFimLinha, " +
				" addContexto.nomeAreaConcentracao ";
		
		String selecao = "FROM AddContexto addContexto " +
				" WHERE addContexto.idProjeto IS NULL " +
				" 	AND addContexto.idLinhaPesquisa IS NOT NULL " +
				" 	AND addContexto.addPrograma.id = :idAddPrograma " +
				" 	AND addContexto.idAreaConcentracao <> 0 " +
				" ORDER BY addContexto.nomeLinhaPesquisa";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT(addContexto.id) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<LinhaPesquisa> linhas = new ArrayList<LinhaPesquisa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			LinhaPesquisa linha = new LinhaPesquisa();
			linha.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			
			linha.setId((Long)obj[i++]);
			linha.setNome((String)obj[i++]);
			linha.setDhInicio((Date)obj[i++]);
			linha.setDhFim((Date)obj[i++]);
			linha.getAreaConcentracaoPrograma().setNome((String)obj[i++]);
			
			linhas.add(linha);
		}
		
		return linhas;
	}
	
	/**
	 * Recupera os {@link ProjetoPesquisa} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ProjetoPesquisa> findProjetosPesquisa(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = "SELECT addContexto ";
		
		String selecao = "FROM AddContexto addContexto " +
				"WHERE addContexto.idLinhaPesquisa != 0 AND addContexto.idProjeto != 0 AND " +
				"addContexto.addPrograma.id = :idAddPrograma " +
				"ORDER BY addContexto.nomeProjeto";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT(addContexto.id) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<AddContexto> lista = q.getResultList();
		
		List<ProjetoPesquisa> projetos = new ArrayList<ProjetoPesquisa>();
		
		for(AddContexto addContexto : lista){
			ProjetoPesquisa projeto = new ProjetoPesquisa();
			projeto.setNatureza(new NaturezaProjeto());
			projeto.setLinhaPesquisa(new LinhaPesquisa());
			projeto.getLinhaPesquisa().setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			projeto.setSituacao(new SituacaoProjeto());
			
			projeto.setId(addContexto.getId());
			projeto.setNome(addContexto.getNomeProjeto());
			projeto.getLinhaPesquisa().setId(addContexto.getIdLinhaPesquisa());
			projeto.getLinhaPesquisa().setNome(addContexto.getNomeLinhaPesquisa());
			projeto.getNatureza().setId(addContexto.getIdNaturezaPesquisa());
			projeto.getNatureza().setNome(addContexto.getNomeNaturezaProjeto());
			projeto.getSituacao().setNome(addContexto.getNomeTipoSituacaoAtual());
			
			if(addContexto.getIdAreaConcentracao() != null && addContexto.getIdAreaConcentracao() > 0){
				projeto.getLinhaPesquisa().getAreaConcentracaoPrograma().setId(addContexto.getIdAreaConcentracao());
				projeto.getLinhaPesquisa().getAreaConcentracaoPrograma().setNome(addContexto.getNomeAreaConcentracao());
			}
			
			projetos.add(projeto);
		}
		
		return projetos;
	}
	
	/**
	 * Recupera as {@link Disciplina} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<Disciplina> findDisciplinas(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = "SELECT addDisciplina.id, addDisciplina.idDisciplina, addDisciplina.nomeDisciplina, " +
				"addDisciplina.qtdCreditos, addDisciplina.addCurso.nome, " +
				" addDisciplina.addCurso.idGrauAcademico, addDisciplina.addCurso.nmGrauAcademico, " +
				"addDisciplina.addCurso.creditoCargaHoraria ";
		
		String selecao = "FROM AddDisciplina addDisciplina " +
				"WHERE addDisciplina.addPrograma.id = :idAddPrograma " +
				"ORDER BY addDisciplina.nomeDisciplina";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT(addDisciplina.id) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Disciplina> disciplinas = new HashMap<Long, Disciplina>();
		
		for(int i = 0; i < lista.size(); i++){
			Disciplina disciplina = new Disciplina();
			
			DisciplinaCurso dc = new DisciplinaCurso();
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			disciplina.setId((Long)obj[j++]);
			
			long idDisciplina = (long)obj[j++];
			
			disciplina.setNome((String)obj[j++]);
			disciplina.setCreditos(((Long)obj[j++]).intValue());
			dc.getCurso().setNome((String)obj[j++]);
			dc.getCurso().getGrauAcademico().setId(parseLong(obj[j++]));
			dc.getCurso().getGrauAcademico().setNome((String)obj[j++]);
			dc.getCurso().setEquivalenciaCreditoCargaHoraria((Long)obj[j++]);
			
			if(!disciplinas.containsKey(idDisciplina)){
				disciplina.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
				disciplina.getDisciplinasCurso().add(dc);
				disciplinas.put(idDisciplina, disciplina);
			}else{
				disciplinas.get(idDisciplina).getDisciplinasCurso().add(dc);
			}
		}
		
		return CollectionUtil.toList(disciplinas.values());
	}
	
	/**
	 * Recupera as {@link Turma} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<Turma> findTurmas(long idAddPrograma, PaginacaoListagem paginacao){

	    String projecao = 	" SELECT addTurma.idTurma, addTurma.id, addTurma.nomeTurma, addTurma.codigoRegimeLetivo, " +
						" addTurma.anoBaseCalendario, addTurma.addDisciplina.nomeDisciplina, " +
						" addCurso.idCurso, addCurso.nome, " +
						" addCurso.idGrauAcademico, addCurso.nmGrauAcademico, " +
						" addTurma.idDocenteTurma, addTurma.responsavelTurma, " +
						" addDocente.idDocente, addDocente.nome, " +
						" addParticipanteExterno.idParticipanteProgramaIes, addParticipanteExterno.nome, " +
						" addPosDoc.idPosDoc, addPosDoc.nomePessoaPosDoc, " +
                        " addEgresso.idEgresso, addEgresso.nome, " +
						" addDiscente.idDiscente, addDiscente.nome, " +
						" addDiscente.idGrauAcademico, addDiscente.nmGrauAcademico ";
		
		String selecao = "FROM AddDisciplinaTurmaDocente addTurma " +
				" LEFT JOIN addTurma.addDisciplina addDisciplina " +
				" LEFT JOIN addDisciplina.addCurso addCurso " +
				" LEFT JOIN addTurma.addParticipanteExterno addParticipanteExterno " +
				" LEFT JOIN addTurma.addDocente addDocente " +
				" LEFT JOIN addTurma.addPosDoc addPosDoc " +
                " LEFT JOIN addTurma.addEgresso addEgresso " +
				" LEFT JOIN addTurma.addDiscente addDiscente " +
				
				" WHERE addTurma.idTurma != 0 " +
				" AND addTurma.addPrograma.id = :idAddPrograma ";


        List<Long> idsTurma = new ArrayList<Long>();
		if (paginacao != null) {
            Query select = getEntityManager().createQuery("SELECT DISTINCT addTurma.idTurma " + selecao);
            select.setParameter("idAddPrograma", idAddPrograma);
            select.setFirstResult(paginacao.getFirstResult());
            select.setMaxResults(paginacao.getMaxResult());
            idsTurma = (List<Long>) select.getResultList();

			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT addTurma.idTurma) " + selecao);
			count.setParameter("idAddPrograma", idAddPrograma);
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());
		}

        if(ValidatorUtil.isNotEmpty(idsTurma)) {
            selecao += "AND " + SQLUtil.gerarStringIn("addTurma.idTurma", idsTurma);
        }
        String orderBy = " ORDER BY addTurma.nomeTurma ";
        Query q = getEntityManager().createQuery(projecao + selecao + orderBy);
        q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Turma> turmas = new HashMap<Long, Turma>();
		
		for(Object[] obj : lista){
			int i = 0;

			Turma turma = new Turma();
			turma.setDisciplina(new Disciplina());
			turma.setRegimeLetivo(new RegimeLetivo());
			
			long idTurma = (Long)obj[i++];
			
			turma.setId((Long)obj[i++]);
			turma.setNome((String)obj[i++]);			
			turma.getRegimeLetivo().setCodigoRegimeLetivo((Integer)obj[i++]);
			turma.setAno(((Long)obj[i++]).intValue());
			
			turma.getDisciplina().setNome((String)obj[i++]);
			
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			tdc.getCurso().setId((Long)obj[i++]);
			tdc.getCurso().setNome((String)obj[i++]);
			tdc.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			tdc.getCurso().getGrauAcademico().setNome((String)obj[i++]);
			
			DocenteTurma dt = new DocenteTurma();

			if(obj[i] != null){
				dt.setId((Long)obj[i++]);
				dt.setInResponsavel((Boolean)obj[i++]);

                Long   idDocente = parseLong(obj[i++]);
                String nomeDocente = parseString(obj[i++]);
				Long   idParticipanteProgramaIes = parseLong(obj[i++]);
                String nomeParticipanteProgramaIes = parseString(obj[i++]);
                Long   idPosDoc = parseLong(obj[i++]);
                String nomePosDoc = parseString(obj[i++]);
                Long   idEgresso = parseLong(obj[i++]);
                String nomeEgresso = parseString(obj[i++]);
                Long   idDiscente = parseLong(obj[i++]);
                String nomeDiscente = parseString(obj[i++]);
                Long   idGrauAcademico = parseLong(obj[i++]);
                String nmGrauAcademico = parseString(obj[i++]);

                String nomePessoa = "";
                Long idTipoRelacionamento = 0L;

                if(ValidatorUtil.isNotEmpty(idDiscente)) {
                    nomePessoa = nomeDiscente;
                    dt.setDiscente(new Discente(idDiscente));
                    dt.getDiscente().setGrauAcademico(new GrauAcademico(idGrauAcademico));
                    dt.getDiscente().getGrauAcademico().setNome(nmGrauAcademico);
                    idTipoRelacionamento = TipoPapelPessoa.TIPO_PAPEL_DISCENTE;
                } else if(ValidatorUtil.isNotEmpty(idParticipanteProgramaIes)) {
                    nomePessoa = nomeParticipanteProgramaIes;
                    dt.setPartExterno(new ParticipanteProgramaIes(idParticipanteProgramaIes));
                    idTipoRelacionamento = TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO;
                } else if(ValidatorUtil.isNotEmpty(idPosDoc)) {
                    nomePessoa = nomePosDoc;
                    dt.setPosDoc(new PosDoc(idPosDoc));
                    idTipoRelacionamento = TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR;
                } else if(ValidatorUtil.isNotEmpty(idDocente)) {
                    nomePessoa = nomeDocente;
                    dt.setDocente(new Docente(idDocente));
                    idTipoRelacionamento = TipoPapelPessoa.TIPO_PAPEL_DOCENTE;
                } else if(ValidatorUtil.isNotEmpty(idEgresso)) {
                    nomePessoa = nomeEgresso;
                    dt.setEgresso(new Egresso());
                    dt.getEgresso().setId(idEgresso);
                    idTipoRelacionamento = TipoPapelPessoa.TIPO_PAPEL_EGRESSO;
                }

				
				dt.getPessoa().setNmPessoa(nomePessoa);
                dt.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(idTipoRelacionamento));

			}
			
			if(!turmas.containsKey(idTurma)){
				turma.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
				turma.setDocentesTurma(new ArrayList<DocenteTurma>());

				if(!isEmpty(tdc.getCurso()))
					turma.getTurmaDisciplinaCurso().add(tdc);
				if(!isEmpty(dt))
					turma.getDocentesTurma().add(dt);

				turmas.put(idTurma, turma);
			}else{
				
				if(!isEmpty(tdc.getCurso())){
					
					boolean existe = false;
					for(TurmaDisciplinaCurso aux : turmas.get(idTurma).getTurmaDisciplinaCurso())
						if(aux.getCurso().getId() == tdc.getCurso().getId())
							existe = true;
					
					if(!existe)
						turmas.get(idTurma).getTurmaDisciplinaCurso().add(tdc);
				}
				
				if(!isEmpty(dt) && !turmas.get(idTurma).getDocentesTurma().contains(dt))
					turmas.get(idTurma).getDocentesTurma().add(dt);
			}
		}
		
		return CollectionUtil.toList(turmas.values());
	}

	/**
	 * Recupera os {@link Docente} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<Docente> findDocentes(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = " SELECT docente.id_add_docente, docente.nm_docente, " +
				" categoria.ID_ADD_CATEGORIA_DOCENTE, categoria.NM_CATEGORIA_DOCENTE ";
		
		String selecao = " FROM ppg_coleta.add_docente docente " +
				" JOIN ppg_coleta.add_categoria_docente categoria ON categoria.id_add_docente = docente.id_add_docente " +
				" WHERE docente.ID_ADD_FOTO_PROGRAMA = :idAddPrograma " +
				" ORDER BY docente.nm_docente ";
		
		Query q = getEntityManager().createNativeQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<Docente> docentes = new ArrayList<Docente>();
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(docente.id_add_docente) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int j = 0;

			Docente docente = new Docente();
			docente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
			docente.setId(((BigDecimal)obj[j++]).longValue());
			docente.setNome((String)obj[j++]);
			
			DocenteRelacionamentoCategoria categoria = new DocenteRelacionamentoCategoria();
			categoria.setCategoriaDocente(new CategoriaDocente());
			
			categoria.setId(((BigDecimal)obj[j++]).longValue());
			categoria.getCategoriaDocente().setDenominacao((String)obj[j++]);
			
			if(!docentes.contains(docente))
				docentes.add(docente);
			
			int index = docentes.indexOf(docente);
			if(!docentes.get(index).getCategorias().contains(categoria))
				docentes.get(index).getCategorias().add(categoria);
		}
		
		return docentes;
	}
	
	/**
	 * Recupera os {@link Discente} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<Discente> findDiscentes(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = "SELECT addDiscente.id, addDiscente.nome, " +
				"addDiscente.idGrauAcademico, addDiscente.nmGrauAcademico, " +
				"addDiscente.situacao ";
		
		String selecao = "FROM AddDiscente addDiscente " +
				"WHERE addDiscente.addPrograma.id = :idAddPrograma " +
				"ORDER BY addDiscente.nome";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT (addDiscente.id) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Discente> discentes = new ArrayList<Discente>();
		
		for(int i = 0; i < lista.size(); i++){
			Discente discente = new Discente();
			discente.setGrauAcademico(new GrauAcademico());
			discente.setSituacaoAtual(new DiscenteSituacaoCurso());
			discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao());
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			discente.setId((Long)obj[j++]);
			discente.getPessoa().setNmPessoa((String)obj[j++]);
			discente.getGrauAcademico().setId(parseLong(obj[j++]));
			discente.getGrauAcademico().setNome((String)obj[j++]);
			discente.getSituacaoAtual().getDiscenteSituacao().setDenominacao((String)obj[j++]);
			
			discentes.add(discente);
		}
		
		return discentes;
	}

	public List<PosDoc> findPosDocs(long idAddPrograma, PaginacaoListagem paginacao) {
		String projecao = "SELECT addPosDoc.idPosDoc, addPosDoc.id, addPosDoc.nomePessoaPosDoc ";

		String selecao = "FROM AddPosDoc addPosDoc " +
				"WHERE addPosDoc.addPrograma.id = :idAddPrograma " +
				"ORDER BY addPosDoc.nomePessoaPosDoc ";

		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);

		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT(addPosDoc.id) " + selecao);

			count.setParameter("idAddPrograma", idAddPrograma);

			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<Object[]> lista = q.getResultList();

		List<PosDoc> posDocs = new ArrayList<>();
		for (Object[] obj : lista) {
			int i = 0;

			PosDoc posDoc = new PosDoc();
			posDoc.setId(parseLong(obj[i++]));
			posDoc.setIdAddPosDoc(parseLong(obj[i++]));
			posDoc.getPessoa().setNmPessoa(parseString(obj[i++]));

			posDocs.add(posDoc);
		}

		return posDocs;
	}


    public List<Egresso> findEgressos(long idAddPrograma, PaginacaoListagem paginacao) {
        String projecao = "SELECT addEgresso.idEgresso, addEgresso.id, addEgresso.nome ";

        String selecao = "FROM AddEgresso addEgresso " +

                "WHERE addEgresso.addPrograma.id = :idAddPrograma " +
                "ORDER BY addEgresso.nome ";

        Query q = getEntityManager().createQuery(projecao+selecao);
        q.setParameter("idAddPrograma", idAddPrograma);

        if (paginacao != null) {
            Query count = getEntityManager().createQuery("SELECT COUNT(addEgresso.id) " + selecao);

            count.setParameter("idAddPrograma", idAddPrograma);

            paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());
            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();

        List<Egresso> egressos = new ArrayList<>();
        for (Object[] obj : lista) {
            int i = 0;

            Egresso egresso = new Egresso();


            egresso.setId(parseLong(obj[i++]));
            egresso.setIdAddEgresso(parseLong(obj[i++]));
            egresso.getPessoa().setNmPessoa(parseString(obj[i++]));

            egressos.add(egresso);
        }

        return egressos;
    }
	
	/**
	 * Recupera os {@link ParticipanteProgramaIes} de um {@link Programa} já enviado pelo 
	 * coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ParticipanteProgramaIes> findParticipantes(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = "SELECT addParticipante.idParticipanteProgramaIes, addParticipante.id, " +
					"addParticipante.nome, tipo.idTipoParticipacao, tipo.tipoParticipacao ";
		
		String selecao = "FROM AddParticipanteExterno addParticipante " +
				"JOIN addParticipante.tiposParticipacao tipo " +
				"WHERE addParticipante.addPrograma.id = :idAddPrograma " +
				"ORDER BY addParticipante.nome ";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT addParticipante.idParticipanteProgramaIes) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ParticipanteProgramaIes> participantes = new ArrayList<ParticipanteProgramaIes>();
		
		for (Object[] obj : lista) {
			int i = 0;

			ParticipanteProgramaIes p = new ParticipanteProgramaIes();
			p.setRelacionamentoPessoa(new RelacionamentoPessoa());
			p.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			p.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
			
			TipoParticipacaoParticipanteExterno tipo = new TipoParticipacaoParticipanteExterno();
			
			p.setId((Long)obj[i++]);
			p.setIdAddParticipante((Long)obj[i++]);
			p.getRelacionamentoPessoa().getPessoaFisica().setNmPessoa((String)obj[i++]);
			
			tipo.setId((Long)obj[i++]);
			tipo.getTipoParticipacao().setNome((String)obj[i++]);
			
			if(!participantes.contains(p)){
				p.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
				participantes.add(p);
			}
			
			int index = participantes.indexOf(p);
			if(!participantes.get(index).getTiposParticipacao().contains(tipo))
				participantes.get(index).getTiposParticipacao().add(tipo);
		}
		
		return participantes;
	}
	
	/**
	 * Recupera os {@link ProgramaFinanciador} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findFinanciadores(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = "SELECT addFinanciador.id, addFinanciador.nome, " +
				"addFinanciador.numeroDocumento, addFinanciador.nomeProgramaFomento, " +
				"addFinanciador.tipoDocumento ";
				
		String selecao = "FROM AddFinanciador addFinanciador " +
				"WHERE addFinanciador.addPrograma.id = :idAddPrograma " +
				"ORDER BY addFinanciador.nome";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT (addFinanciador.id) " + selecao);
			
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProgramaFinanciador> financiadores = new ArrayList<ProgramaFinanciador>();
		
		for(int i = 0; i < lista.size(); i++){
			ProgramaFinanciador programaFinanciador = new ProgramaFinanciador();
			programaFinanciador.setFinanciador(new Financiador());
			
			programaFinanciador.getFinanciador().getPessoa().
				setIdentificadorRegistrado(new IdentificadorRegistrado());
			programaFinanciador.getFinanciador().getPessoa().getIdentificadorRegistrado().
				setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			
			programaFinanciador.setProgramaCapes(new ProgramaCapes());
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			programaFinanciador.getFinanciador().setId((Long)obj[j++]);
			programaFinanciador.getFinanciador().getPessoa().setNmPessoa((String)obj[j++]);
			programaFinanciador.getFinanciador().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);
			programaFinanciador.getProgramaCapes().setNmProgramaCapes((String)obj[j++]);
			
			if(((String)obj[j++]).equalsIgnoreCase("CNPJ"))
				programaFinanciador.getFinanciador().getPessoa().getIdentificadorRegistrado().
					getTipoIdentificadorRegistrado().setId(TipoIdentificadorRegistrado.CNPJ);
			else
				programaFinanciador.getFinanciador().getPessoa().getIdentificadorRegistrado().
					getTipoIdentificadorRegistrado().setId(TipoIdentificadorRegistrado.CPF);
			
			financiadores.add(programaFinanciador);
		}
		
		return financiadores;
	}
	
	public List<Producao> findProducoesBibliograficas(long idAddPrograma, PaginacaoListagem paginacao) {
		return findProducoes(idAddPrograma, TipoProducao.BIBLIOGRAFICA, paginacao);
	}
	
	public List<Producao> findProducoesTecnicas(long idAddPrograma, PaginacaoListagem paginacao) {
		return findProducoes(idAddPrograma, TipoProducao.TECNICA, paginacao);
	}
	
	public List<Producao> findProducoesArtisticas(long idAddPrograma, PaginacaoListagem paginacao) {
		return findProducoes(idAddPrograma, TipoProducao.ARTISTICA, paginacao);
	}
	
	/**
	 * Recupera as {@link Producao} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<Producao> findProducoes(long idAddPrograma, long idTipoProducao, PaginacaoListagem paginacao) {
		String projecao = " SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, addProducao.ID_PRODUCAO_INTELECTUAL, addProducao.NM_PRODUCAO, addProducao.ID_TIPO_PRODUCAO, addProducao.NM_TIPO_PRODUCAO, " +
				" addProducao.ID_SUBTIPO_PRODUCAO, addProducao.NM_SUBTIPO_PRODUCAO, addProducao.DT_PRODUCAO, addProducao.IN_GLOSA, addDocente.NM_DOCENTE, " +
				" addDiscente.NM_DISCENTE, addParticipante.NM_PARTICIPANTE_EXTERNO, addPosDoc.NM_PESSOA_POS_DOC, addEgresso.NM_PESSOA, addAutor.NM_AUTOR ";
		
		String selecao = " FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " +
				" 	LEFT JOIN PPG_COLETA.ADD_PRODUCAO_AUTOR addAutor ON addAutor.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
				" 	LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = addAutor.ID_ADD_DOCENTE " +
				" 	LEFT JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON addDiscente.ID_ADD_DISCENTE = addAutor.ID_ADD_DISCENTE " +
				" 	LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addAutor.ID_ADD_PARTICIPANTE_EXTERNO " +
				" 	LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addAutor.ID_ADD_POS_DOC " +
				" 	LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addAutor.ID_ADD_EGRESSO " +
				" 	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma ON addPrograma.ID_ADD_FOTO_PROGRAMA = addProducao.ID_ADD_FOTO_PROGRAMA " +
				" WHERE addPrograma.ID_ADD_FOTO_PROGRAMA = :idAddPrograma " +
		        "   AND addAutor.NR_ORDEM = ( SELECT MIN(a.NR_ORDEM) " +
                "                               FROM PPG_COLETA.ADD_PRODUCAO_AUTOR a " +
                "                              WHERE a.ID_ADD_PRODUCAO_INTELECTUAL = addAutor.ID_ADD_PRODUCAO_INTELECTUAL " +
                "                            ) ";			
		
		String ordenacao = " ORDER BY addProducao.ID_TIPO_PRODUCAO, addProducao.NM_PRODUCAO ";
		
		if (idTipoProducao == 0)
			selecao += " AND addProducao.ID_TIPO_PRODUCAO <> :trabalhoConclusao ";
		else
			selecao += " AND addProducao.ID_TIPO_PRODUCAO = :tipoProducao ";
		
		Query q = getEntityManager().createNativeQuery(projecao + selecao + ordenacao);
		
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (idTipoProducao == 0)
			q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		else
			q.setParameter("tipoProducao", idTipoProducao);
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(addProducao.ID_ADD_PRODUCAO_INTELECTUAL) " + selecao + ordenacao);
			
			count.setParameter("tipoProducao", idTipoProducao);
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		for(int i = 0; i < lista.size(); i++){
			Producao producao = new Producao();
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			producao.setIdAddProducao(parseLong(obj[j++]));
			producao.setId(parseLong(obj[j++]));
			producao.setNome(parseString(obj[j++]));
			producao.setTipo(new TipoProducao(parseLong(obj[j++])));
			producao.getTipo().setNome(parseString(obj[j++]));
			producao.setSubtipo(new SubtipoProducao(parseLong(obj[j++])));
			producao.getSubtipo().setNome(parseString(obj[j++]));
			producao.setDataProducao(parseDate(obj[j++]));
			producao.setGlosa(parseBoolean(obj[j++]));
			producao.setAutorPrincipal(new AutorProducao());
			
			if(ValidatorUtil.isNotEmpty(obj[j++]))
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[j-1]));
			
			if(ValidatorUtil.isNotEmpty(obj[j++]))
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[j-1]));
			
			if(ValidatorUtil.isNotEmpty(obj[j++]))
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[j-1]));

			if(ValidatorUtil.isNotEmpty(obj[j++]))
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[j-1]));
			
			if(ValidatorUtil.isNotEmpty(obj[j++]))
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[j-1]));
			
			if(ValidatorUtil.isNotEmpty(obj[j++]))
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[j-1]));
			
			if(!producoes.contains(producao))
				producoes.add(producao);
		}
		
		return producoes;
	}
	
	/**
	 * Recupera as {@link ProducaoRelevante} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ProducaoRelevante> findProducoesRelevantes(long idAddPrograma){
		String hql = "SELECT addProducaoRel.id, addProducaoRel.nrOrdem, addProducao.id, " +
				"addProducao.idProducao, addProducao.nome, addProducao.tipoProducao, addProducao.idTipoProducao, " +
				"addProducao.subtipoProducao, addProducao.dataProducao, addProducao.glosa, addDocente.nome, " +
				"addDiscente.nome, addParticipante.nome, addPosDoc.nomePessoaPosDoc, addEgresso.nome, addAutor.nomeAutor " +
				"FROM AddProducaoRelevante addProducaoRel " +
				"JOIN addProducaoRel.addProducao addProducao " +
				"LEFT JOIN addProducao.autores addAutor " +
				"LEFT JOIN addAutor.addDocente addDocente " +
				"LEFT JOIN addAutor.addDiscente addDiscente " +
				"LEFT JOIN addAutor.addParticipante addParticipante " +
				"LEFT JOIN addAutor.addPosDoc addPosDoc " +
				"LEFT JOIN addAutor.addEgresso addEgresso " +
				"WHERE addProducaoRel.addPrograma.id = :idAddPrograma " +
				"ORDER BY addProducaoRel.nrOrdem, addProducao.nome, addAutor.numeroOrdem ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProducaoRelevante> producoes = new ArrayList<ProducaoRelevante>();
		
		for(int i = 0; i < lista.size(); i++){
			ProducaoRelevante producaoRel = new ProducaoRelevante();
			producaoRel.setProducao(new Producao());
			String docente = null;
			String discente = null;
			String participante = null;
			String posDoc = null;
			String egresso = null;
			String nomeAutor = "";
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			producaoRel.setId((Long)obj[j++]);
			producaoRel.setNrOrdem((Long)obj[j++]);
			producaoRel.getProducao().setIdAddProducao((Long)obj[j++]);
			producaoRel.getProducao().setId((Long)obj[j++]);
			producaoRel.getProducao().setNome((String)obj[j++]);
			producaoRel.getProducao().getTipo().setNome((String)obj[j++]);
			producaoRel.getProducao().getTipo().setId((long) obj[j++]);
			producaoRel.getProducao().getSubtipo().setNome((String)obj[j++]);
			producaoRel.getProducao().setDataProducao((Date)obj[j++]);
			producaoRel.getProducao().setGlosa(parseBoolean(obj[j++]));
			producaoRel.getProducao().setAutorPrincipal(new AutorProducao());
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				docente = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				discente = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				participante = (String)obj[j-1];

			if(ValidatorUtil.isNotEmpty(obj[j++]))
				posDoc = (String)obj[j-1];
			
			if(ValidatorUtil.isNotEmpty(obj[j++]))
				egresso = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				nomeAutor = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(docente))
				producaoRel.getProducao().getAutorPrincipal().getPessoa().setNmPessoa(docente);
			else if(!ValidatorUtil.isEmpty(discente))
				producaoRel.getProducao().getAutorPrincipal().getPessoa().setNmPessoa(discente);
			else if(!ValidatorUtil.isEmpty(participante))
				producaoRel.getProducao().getAutorPrincipal().getPessoa().setNmPessoa(participante);
			else if (ValidatorUtil.isNotEmpty(posDoc))
				producaoRel.getProducao().getAutorPrincipal().getPessoa().setNmPessoa(posDoc);
			else if (ValidatorUtil.isNotEmpty(egresso))
				producaoRel.getProducao().getAutorPrincipal().getPessoa().setNmPessoa(egresso);
			else if(!ValidatorUtil.isEmpty(nomeAutor))
				producaoRel.getProducao().getAutorPrincipal().getPessoa().setNmPessoa(nomeAutor);
			
			if(!producoes.contains(producaoRel))
				producoes.add(producaoRel);
		}
		
		return producoes;
	}
	
	/**
	 * Recupera os {@link TrabalhoConclusao} de um {@link Programa} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<TrabalhoConclusao> findTrabalhosConclusao(long idAddPrograma, PaginacaoListagem paginacao){
		String projecao = "SELECT addProducao.id, addProducao.nome, addProducao.subtipoProducao, " +
				"addProducao.dataProducao, addDocente.nome, addDiscente.nome, " +
				"addContexto.nomeLinhaPesquisa, addContexto.nomeProjeto ";
		
		String selecao = "FROM AddProducao addProducao " +
				"JOIN addProducao.autores addAutor " +
				"LEFT JOIN addAutor.addDocente addDocente " +
				"LEFT JOIN addAutor.addDiscente addDiscente " +
				"LEFT JOIN addProducao.addContexto addContexto " +
				"WHERE addProducao.idTipoProducao = :tipo AND " +
				"addProducao.addPrograma.id = :idAddPrograma " +
				"ORDER BY addProducao.nome";
		
		Query q = getEntityManager().createQuery(projecao+selecao);
		q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		if (paginacao != null) {
			Query count = getEntityManager().createQuery("SELECT COUNT (addProducao.id) " + selecao);
			
			count.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
			count.setParameter("idAddPrograma", idAddPrograma);
			
			paginacao.setTotalRegistros(((Long) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
		
		for(int i = 0; i < lista.size(); i++){
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			trabalho.setProducao(new Producao());
			trabalho.getProducao().setLinhaPesquisa(new LinhaPesquisa());
			trabalho.getProducao().setProjeto(new ProjetoPesquisa());
			trabalho.setAutorSelecionado(new AutorProducao());
			
			String docente = null;
			String discente = null;
			String linha = null;
			String projeto = null;
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			trabalho.setId((Long)obj[j++]);
			trabalho.getProducao().setNome((String)obj[j++]);
			trabalho.getProducao().getSubtipo().setNome((String)obj[j++]);
			trabalho.getProducao().setDataProducao((Date)obj[j++]);
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				docente = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				discente = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				linha = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(obj[j++]))
				projeto = (String)obj[j-1];
			
			if(!ValidatorUtil.isEmpty(docente))
				trabalho.getAutorSelecionado().getPessoa().setNmPessoa(docente);
			else
				trabalho.getAutorSelecionado().getPessoa().setNmPessoa(discente);
			
			if(!ValidatorUtil.isEmpty(linha))
				trabalho.getProducao().getLinhaPesquisa().setNome(linha);
			
			if(!ValidatorUtil.isEmpty(projeto))
				trabalho.getProducao().getProjeto().setNome(projeto);
			
			if(!trabalhos.contains(trabalho))
				trabalhos.add(trabalho);
		}
		
		return trabalhos;
	}
	
	/**
	 * Retorna todos os {@link ProjetoPesquisa} de acordo com o {@link Programa} e a 
	 * {@link LinhaPesquisa}
	 * 
	 * @param idAddPrograma
	 * @param idLinhaPesquisa
	 * @return
	 */
	public List<AddContexto> findProjetosByLinhaPrograma(long idAddPrograma, long idLinhaPesquisa){
		String hql = "SELECT addContexto " +
				"FROM AddContexto addContexto " +
				"WHERE addContexto.idLinhaPesquisa != 0 AND addContexto.idProjeto != 0 AND " +
				"addContexto.addPrograma.id = :idAddPrograma AND " +
				"addContexto.idLinhaPesquisa = :idLinhaPesquisa " +
				"ORDER BY addContexto.nomeProjeto";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		q.setParameter("idLinhaPesquisa", idLinhaPesquisa);
		
		@SuppressWarnings("unchecked")
		List<AddContexto> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Recupera as áreas de concentração de um curso já enviado pelo coleta
	 * 
	 * @param idAddCurso
	 * @return
	 */
	public Collection<String> findAreasConcentracaoByCurso(long idAddCurso){
		String hql = "SELECT addContexto.nomeAreaConcentracao " +
				"FROM AddContexto addContexto " +
				"WHERE (addContexto.idLinhaPesquisa = 0 or addContexto.idLinhaPesquisa IS NULL)" +
				" AND (addContexto.idProjeto = 0 or addContexto.idProjeto IS NULL) " +
				" AND addContexto.addCurso.id = :idAddCurso " +
				"ORDER BY addContexto.nomeAreaConcentracao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddCurso", idAddCurso);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Collection<String> areas = new ArrayList<String>();
		
		for(int i = 0; i < lista.size(); i++)
			areas.add((String)lista.get(i));
		
		return areas;
	}
	
	/**
	 * Recupera os {@link Curso} associados a uma {@link Disciplina}
	 * 
	 * @param idAddPrograma
	 * @param idDisciplina
	 * @return
	 */
	public Collection<AddCurso> findCursosByProgramaDisciplina(long idAddPrograma, long idDisciplina){
		String hql = "SELECT addDisciplina.addCurso " +
				"FROM AddDisciplina addDisciplina " +
				"WHERE addDisciplina.addPrograma.id = :idAddPrograma " +
				"AND addDisciplina.idDisciplina = :idDisciplina " +
				"ORDER BY addDisciplina.addCurso.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		q.setParameter("idDisciplina", idDisciplina);
		
		@SuppressWarnings("unchecked")
		Collection<AddCurso> cursos = q.getResultList();

		return cursos;
	}
	
	/**
	 * Recupera os {@link Docente} de acordo com o {@link Programa} e {@link Turma}
	 * 
	 * @param idAddPrograma
	 * @param idTurma
	 * @return
	 */
	public Collection<AddDisciplinaTurmaDocente> findDocentesByProgramaTurma(long idAddPrograma, long idTurma){
		String hql = 	" SELECT addTurma.idDocenteTurma, addTurma.qtdCargaHoraria, addTurma.responsavelTurma, " +
						" addProgramaIes.nomeIes, " +
						" addDocente, " +
						" addDiscente.id, addDiscente.nome, addDiscente.nmGrauAcademico, " +
						" addParticipanteExterno.id, addParticipanteExterno.nome, " +
						" addPosDoc.id, addPosDoc.nomePessoaPosDoc, " +
                        " addEgresso.id, addEgresso.nome, addEgresso.nmGrauAcademico " +
						
						"FROM AddDisciplinaTurmaDocente addTurma " +
						" JOIN addTurma.addProgramaIes addProgramaIes " +
						" LEFT JOIN addTurma.addParticipanteExterno addParticipanteExterno " +
						" LEFT JOIN addTurma.addDocente addDocente " +
						" LEFT JOIN addTurma.addDiscente addDiscente " +
						" LEFT JOIN addTurma.addPosDoc addPosDoc " +
                        " LEFT JOIN addTurma.addEgresso addEgresso " +
						
						" WHERE addTurma.idTurma = :idTurma " +
						" AND addTurma.addPrograma.id = :idAddPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		q.setParameter("idTurma", idTurma);
		
		Collection<AddDisciplinaTurmaDocente> docentes = new ArrayList<AddDisciplinaTurmaDocente>();
		
		@SuppressWarnings("unchecked")
		Collection<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			if(obj[i] != null){

				AddDisciplinaTurmaDocente dt = new AddDisciplinaTurmaDocente();
				dt.setAddProgramaIes(new AddProgramaIes());

				dt.setIdDocenteTurma((Long)obj[i++]);
				dt.setQtdCargaHoraria((Long)obj[i++]);
				dt.setResponsavelTurma((Boolean)obj[i++]);
				dt.getAddProgramaIes().setNomeIes((String)obj[i++]);
				
				dt.setAddDocente((AddDocente) obj[i++]);
				
				dt.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
				dt.getAddDiscente().setNome((String)obj[i++]);
				dt.getAddDiscente().setNmGrauAcademico((String)obj[i++]);
				
				dt.setAddParticipanteExterno(new AddParticipanteExterno(parseLong(obj[i++])));
				dt.getAddParticipanteExterno().setNome((String)obj[i++]);

				dt.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
				dt.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));


                dt.setAddEgresso(new AddEgresso());
                dt.getAddEgresso().setId(parseLong(obj[i++]));
                dt.getAddEgresso().setNome(parseString(obj[i++]));
                dt.getAddEgresso().setNmGrauAcademico(parseString(obj[i++]));
				
				boolean existe = false;
				for(AddDisciplinaTurmaDocente adtc : docentes){
					
					if(adtc.getIdDocenteTurma().longValue() == dt.getIdDocenteTurma().longValue()){
						existe = true;
						break;
					}
				}
				
				if(!existe)
					docentes.add(dt);
			}
		}

		return docentes;
	}
	
	/**
	 * Responsável por recuperar os {@link Orientacao} de um {@link Discente}
	 * 
	 * @param idAddDiscente
	 * @return
	 */
	public Collection<AddOrientacao> findOrientadoresByDiscente(long idAddDiscente){
		String hql = "SELECT addOrientacao " +
				"FROM AddOrientacao addOrientacao " +
				"WHERE addOrientacao.addDiscente.id = :idAddDiscente ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddDiscente", idAddDiscente);
		
		@SuppressWarnings("unchecked")
		Collection<AddOrientacao> orientadores = q.getResultList();

		return orientadores;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link LinhaPesquisa} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdLinhasPesquisa(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addContexto.id) " +
				"FROM AddContexto addContexto " +
				"WHERE addContexto.idProjeto IS NULL " +
				"AND addContexto.idLinhaPesquisa IS NOT NULL " +
				"AND addContexto.addPrograma.id = :idAddPrograma " +
				"AND addContexto.idAreaConcentracao <> 0 ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdLinhas = (Long)q.getSingleResult();
			
			return qtdLinhas;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link ProjetoPesquisa} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdProjetos(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addContexto.id) " +
				"FROM AddContexto addContexto " +
				"WHERE addContexto.idLinhaPesquisa != 0 " +
				"AND addContexto.idProjeto != 0 " +
				"AND addContexto.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdProjetos = (Long)q.getSingleResult();
			
			return qtdProjetos;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Disciplina} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdDisciplinas(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(DISTINCT addDisciplina.idDisciplina) " +
				"FROM AddDisciplina addDisciplina " +
				"WHERE addDisciplina.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdDisciplinas = (Long)q.getSingleResult();
			
			return qtdDisciplinas;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Turma} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdTurmas(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(DISTINCT addTurma.idTurma) " +
				"FROM AddDisciplinaTurmaDocente addTurma " +
				"WHERE addTurma.idTurma IS NOT NULL " +
				"AND addTurma.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdtTurmas = (Long)q.getSingleResult();
			
			return qtdtTurmas;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Docente} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdDocentes(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addDocente.id) " +
				"FROM AddDocente addDocente " +
				"WHERE addDocente.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdDocentes = (Long)q.getSingleResult();
			
			return qtdDocentes;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Discente} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdDiscentes(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addDiscente.id) " +
				"FROM AddDiscente addDiscente " +
				"WHERE addDiscente.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdDiscentes = (Long)q.getSingleResult();
			
			return qtdDiscentes;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link ParticipanteProgramaIes} do
	 * {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdParticipantes(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addParticipante.id) " +
				"FROM AddParticipanteExterno addParticipante " +
				"WHERE addParticipante.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdParticipantes = (Long)q.getSingleResult();
			
			return qtdParticipantes;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Financiador} do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdFinanciadores(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addFinanciador.id) " +
				"FROM AddFinanciador addFinanciador " +
				"WHERE addFinanciador.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdFinanciadores = (Long)q.getSingleResult();
			
			return qtdFinanciadores;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de produçães intelectuais do {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @
	 */
	public long findQtdProducoes(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addProducao.id) " +
				"FROM AddProducao addProducao " +
				"WHERE addProducao.idTipoProducao != :tipo " +
				"AND addProducao.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdProducoes = (Long)q.getSingleResult();
			
			return qtdProducoes;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link ProducaoRelevante} do 
	 * {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdProducoesRelevantes(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addProducaoRel.id) " +
				"FROM AddProducaoRelevante addProducaoRel " +
				"WHERE addProducaoRel.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdProducoes = (Long)q.getSingleResult();
			
			return qtdProducoes;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link TrabalhoConclusao} do 
	 * {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 * @
	 */
	public long findQtdTrabalhos(long idAddPrograma) {
		try {
			String hql = "SELECT COUNT(addProducao.id) " +
				"FROM AddProducao addProducao " +
				"WHERE addProducao.idTipoProducao = :tipo " +
				"AND addProducao.addPrograma.id = :idAddPrograma";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
			q.setParameter("idAddPrograma", idAddPrograma);
			
			Long qtdTrabalhos = (Long)q.getSingleResult();
			
			return qtdTrabalhos;
		} catch (NoResultException e) {
			return 0;
		}
	}

	public long findQtdPosDoc(long idAddPrograma) {
		try {
			String hql = " SELECT COUNT(addPosDoc.id) " +
					"FROM AddPosDoc addPosDoc " +
					"WHERE addPosDoc.addPrograma.id = :idAddPrograma";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idAddPrograma", idAddPrograma);

			return parseLong(q.getSingleResult());
		} catch (NoResultException e) {
			return 0;
		}
	}

    public long findQtdEgresso(long idAddPrograma) {
        try {
            String hql = " SELECT COUNT(addEgresso.id) " +
                    "FROM AddEgresso addEgresso " +
                    "WHERE addEgresso.addPrograma.id = :idAddPrograma";

            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idAddPrograma", idAddPrograma);

            return parseLong(q.getSingleResult());
        } catch (NoResultException e) {
            return 0;
        }
    }

	/**
	 * Responsável por retornar os {@link Curso} de uma {@link Turma} em um determinado 
	 * {@link ProgramaInstituicaoEnsino}
	 * 
	 * @param idAddPrograma
	 * @param idTurma
	 * @return
	 */
	public List<AddCurso> findCursosByProgramaTurma(long idAddPrograma, long idTurma) {
		String hql = 	" SELECT DISTINCT addDisciplina.addCurso " +
						" FROM AddDisciplinaTurmaDocente addTurma " +
						" JOIN addTurma.addDisciplina addDisciplina " +
						" WHERE addTurma.idTurma = :idTurma " +
						" AND addTurma.addPrograma.id = :idAddPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		q.setParameter("idTurma", idTurma);
		
		@SuppressWarnings("unchecked")
		List<AddCurso> cursos = q.getResultList();
		
		return cursos;
	}

	public Map<CalendarioEvento, Long> findIdEnvioHomologadoAgrupadoPorCalendarioByProgramaCalendario(long idPrograma, List<Long> calendarios) {
		Map<CalendarioEvento, Long> resultado = new HashMap<>();

		String sql = "SELECT fotoPrograma.ID_CALENDARIO_EVENTO, " +
				"       fotoPrograma.ID_ADD_FOTO_PROGRAMA " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
				"INNER JOIN PPG_GESTAO.CLIENTELA_PROGRAMA cp " +
				"        ON fotoPrograma.ID_CLIENTELA_PROGRAMA = cp.ID_CLIENTELA_PROGRAMA " +
				"WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor " +
				"  AND fotoPrograma.ID_PROGRAMA = :idPrograma ";

		if (isNotEmpty(calendarios)) {
			sql += " AND " + SQLUtil.gerarStringIn("fotoPrograma.ID_CALENDARIO_EVENTO", calendarios);
		}

		sql += " ORDER BY fotoPrograma.ID_PROGRAMA ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("idPrograma", idPrograma);

		List<Object[]> lista = q.getResultList();

		for (Object[] obj : lista) {
			int i = 0;
			CalendarioEvento calendario = new CalendarioEvento();
			calendario.setId(parseLong(obj[i++]));
			Long idFoto = parseLong(obj[i++]);

			if (!resultado.containsKey(calendario)) {
				resultado.put(calendario, idFoto);
			}
		}

		return resultado;
	}
	
	public Map<Programa, Map<CalendarioEvento, Long>> findIdEnvioHomologadoAgrupadoPorProgramaCalendario (List<Long> programas, List<Long> calendarios){
		String sql = " SELECT fotoPrograma.ID_PROGRAMA," +
					 "		  fotoPrograma.ID_CALENDARIO_EVENTO, " +
					 "		  fotoPrograma.ID_ADD_FOTO_PROGRAMA " +
					 " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
					 " WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor " +
					 "	AND "+SQLUtil.gerarStringIn("fotoPrograma.ID_PROGRAMA", programas);
		
		if (isNotEmpty(calendarios))
			sql += " AND "+SQLUtil.gerarStringIn("fotoPrograma.ID_CALENDARIO_EVENTO", calendarios);

		sql += " ORDER BY fotoPrograma.ID_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object[]> lista = q.getResultList();
		Map<Programa, Map<CalendarioEvento, Long>> resultado = new HashMap<Programa, Map<CalendarioEvento, Long>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Programa programa = new Programa(parseLong(obj[i++]));
			CalendarioEvento calendario = new CalendarioEvento();
			calendario.setId(parseLong(obj[i++]));
			Long idFoto = parseLong(obj[i++]);
			
			if (!resultado.containsKey(programa))
				resultado.put(programa, new HashMap<CalendarioEvento, Long>());
			
			if (!resultado.get(programa).containsKey(calendario))
				resultado.get(programa).put(calendario, idFoto);
				
		}
			
		return resultado;
	}

}
