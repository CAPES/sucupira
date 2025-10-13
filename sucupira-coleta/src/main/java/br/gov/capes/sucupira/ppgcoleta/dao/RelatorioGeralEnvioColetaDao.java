package br.gov.capes.sucupira.ppgcoleta.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import com.google.common.collect.Lists;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinterInstituicao;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.AreaConcentracaoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.CursoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.DiscenteRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.DisciplinaRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.DocenteRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.EgressoRelatorioDTO;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.FinanciadorRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.InstituicaoEnsinoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ItemProducaoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.LinhaPesquisaRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.MembroRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.MinterDinterInstituicaoRelatorioDTO;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ParticipanteRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.PosDocRelatorioDTO;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProducaoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProgramaFomentoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProgramaMinterDinterRelatorioDTO;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProgramaRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProjetoPesquisaRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.PropostaProgramaRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.TipoParticipacaoParticipanteRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.TrabalhoConclusaoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.TurmaRelatorioDto;

/**
 * Responsável por realizar as consultas para o relatório geral do envio do coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class RelatorioGeralEnvioColetaDao extends GenericDao{

	private static final long serialVersionUID = 5723923175790031645L;

	/**
	 * Responsável por retornar o {@link Programa} de acordo com o calendário
	 * 
	 * @param idCalendario
	 * @param idPrograma
	 * @return
	 */
	public ProgramaRelatorioDto findProgramaByProgramaCalendario(long idCalendario, long idPrograma){
		
		String sql = 	" SELECT DISTINCT addPrograma.id_programa, addPrograma.id_add_foto_programa, " +
						" calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						" addPrograma.dh_foto, " +
						" addPrograma.nm_programa, addPrograma.cd_programa, addPrograma.nm_programa_ingles, " +
						" addPrograma.nm_area, addPrograma.nm_area_avaliacao, " +
						" addPrograma.nm_tp_regime_letivo_programa, " +
						" addPrograma.nm_modalidade, " +
						
						" COALESCE(areaProg.id_area_concentracao, 0) as id_area_prog, COALESCE(areaProg.nm_area_concentracao, '') as nm_area_prog, " +
						" areaProg.dh_inicio_area_conc, areaProg.dh_fim_area_conc, " +
						
						" add_curso.id_curso, add_curso.nm_curso, add_curso.NM_GRAU_ACADEMICO, " +
						" add_curso.dt_funcionamento_prevista, add_curso.dt_recomendacao_curso, add_curso.ds_situacao_curso, add_curso.dt_situacao_curso, " +
						" add_curso.nr_credito_disciplina, add_curso.nr_credito_trabalho_concl, " +
						" add_curso.nr_credito_outros, add_curso.nr_credito_carga_horaria, " +
						" COALESCE(areaCurso.id_area_concentracao, 0), COALESCE(areaCurso.nm_area_concentracao, '') " +
						
						" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma " +
						" JOIN ppg_gestao.calendario_evento calendario ON addPrograma.id_calendario_evento = calendario.id_calendario_evento " +
						
						//Area de concentração do programa
						" LEFT JOIN ppg_coleta.add_contexto areaProg ON (areaProg.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						"												and (coalesce(areaProg.id_add_curso, 0) = 0) " + 
                        "												and (coalesce(areaProg.id_linha_pesquisa, 0) = 0)  " +
                        "												and (coalesce(areaProg.id_projeto, 0) = 0)) " +
						
                        //Curso e área de concentração do curso
						" LEFT JOIN ppg_coleta.add_curso add_curso ON add_curso.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						" LEFT JOIN ppg_coleta.add_contexto areaCurso ON (areaCurso.id_add_curso = add_curso.id_add_curso " +
						"												 and (coalesce(areaProg.id_linha_pesquisa, 0) = 0)  " +
                        "												 and (coalesce(areaProg.id_projeto, 0) = 0)) " +
						
						" WHERE addPrograma.id_calendario_evento = :idCalendario " +
						" AND addPrograma.id_programa = :idPrograma " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("idPrograma", idPrograma);
		
		ProgramaRelatorioDto p = new ProgramaRelatorioDto();
		p.listaCurso = new ArrayList<CursoRelatorioDto>();
		p.listaAreaConcentracao = new ArrayList<AreaConcentracaoRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			p.id = ((BigDecimal)obj[i++]).longValue();
			p.idAddPrograma = ((BigDecimal)obj[i++]).longValue();
			p.idCalendario = ((BigDecimal)obj[i++]).longValue();
			p.dsCalendarioEnvio = (String)obj[i++];
			p.anoCalendario = ((BigDecimal)obj[i++]).intValue();
			p.dataEnvio = (Date)obj[i++];
			p.nome = (String)obj[i++];
			p.codigo = (String)obj[i++];
			p.nomeIngles = (String)obj[i++];
			p.areaBasica = (String)obj[i++];
			p.areaAvaliacao = (String)obj[i++];
			p.regimeLetivo = (String)obj[i++];
			p.modalidade = (String)obj[i++];
			
			AreaConcentracaoRelatorioDto areaProg = new AreaConcentracaoRelatorioDto();
			areaProg.id = ((BigDecimal)obj[i++]).longValue();
			areaProg.nome = (String)obj[i++];
			areaProg.dataInicio = (Date)obj[i++];
			areaProg.dataFim = (Date)obj[i++];
			
			if(areaProg.id > 0 && !p.listaAreaConcentracao.contains(areaProg))
				p.listaAreaConcentracao.add(areaProg);

			CursoRelatorioDto curso = new CursoRelatorioDto();
			curso.id = (checkBigDecimal(obj[i++])).longValue();
			curso.nome = (String)obj[i++];
			curso.nivel = (String)obj[i++];
			curso.dataInicio = (Date)obj[i++];
			curso.dataRecomendacao = (Date)obj[i++];
			curso.situacao = (String)obj[i++];
			curso.dataSituacaoCurso = (Date) obj[i++];
			curso.creditoDisciplina = (checkBigDecimal(obj[i++])).longValue();
			curso.creditoTrabalhoConclusao = (checkBigDecimal(obj[i++])).longValue();
			curso.creditoOutros = (checkBigDecimal(obj[i++])).longValue();
			curso.creditoCargaHoraria = (checkBigDecimal(obj[i++])).longValue();
			
			AreaConcentracaoRelatorioDto areaCurso = new AreaConcentracaoRelatorioDto();
			areaCurso.id = (checkBigDecimal(obj[i++])).longValue();
			areaCurso.nome = (String)obj[i++];

			if(curso.id > 0 && !p.listaCurso.contains(curso)){
				curso.listaAreaConcentracao = new ArrayList<AreaConcentracaoRelatorioDto>();
				if(areaCurso.id > 0)
					curso.listaAreaConcentracao.add(areaCurso);
				
				p.listaCurso.add(curso);
			}else{

				int indexCurso = p.listaCurso.indexOf(curso);
				if(areaCurso.id > 0 && !p.listaCurso.get(indexCurso).listaAreaConcentracao.contains(areaCurso))
					p.listaCurso.get(indexCurso).listaAreaConcentracao.add(areaCurso);
			}
			
		}
		
		if(p.id == 0)
			return null;
		
		return p;
	}
	private BigDecimal checkBigDecimal(Object obj) {
		return obj == null ? new BigDecimal(0) : (BigDecimal) obj;
	}
	/**
	 * Responsável por retornar uma {@link InstituicaoEnsino} de acordo com o {@link Programa}
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<InstituicaoEnsinoRelatorioDto> findIesByPrograma(long idAddPrograma) {

		String sql = 	" SELECT DISTINCT addProgramaIes.idIes, addProgramaIes.nomeIes, addProgramaIes.siglaIes, " +
						" addProgramaIes.cepProgramaIes, addProgramaIes.logradouroProgramaIes, addProgramaIes.numeroEnderecoProgramaIes, " +
						" addProgramaIes.complementoProgramaIes, addProgramaIes.bairroProgramaIes, addProgramaIes.municipioProgramaIes, " +
						" addProgramaIes.dddFaxProgramaIes, addProgramaIes.faxProgramaIes, " +
						" addProgramaIes.dddTelefoneProgramaIes, addProgramaIes.telefoneProgramaIes, addProgramaIes.ramalProgramaIes, " +
						" addProgramaIes.emailProgramaIes, addProgramaIes.urlProgramaIes, " +
						" addProgramaIes.dataInicioVigencia, addProgramaIes.dataFimVigencia " +
						
						" FROM AddProgramaIes addProgramaIes " +
						
						" WHERE addProgramaIes.addPrograma.id = :idAddPrograma ";
		
		Query q = getEntityManager().createQuery(sql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<InstituicaoEnsinoRelatorioDto> listaIes = new ArrayList<InstituicaoEnsinoRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){

			int i = 0;
			
			InstituicaoEnsinoRelatorioDto ies = new InstituicaoEnsinoRelatorioDto();
			ies.id = (Long)obj[i++];
			ies.nome = (String)obj[i++];
			ies.sigla = (String)obj[i++];
			ies.cep = (String)obj[i++];
			ies.logradouro = (String)obj[i++];
			ies.numero = (String)obj[i++];
			ies.complemento = (String)obj[i++];
			ies.bairro = (String)obj[i++];
			ies.municipio = (String)obj[i++];
			ies.dddFax = (String)obj[i++];
			ies.numeroFax = (String)obj[i++];
			ies.dddTelefone = (String)obj[i++];
			ies.numeroTelefone = (String)obj[i++];
			ies.ramal = (String)obj[i++];
			ies.email = (String)obj[i++];
			ies.url = (String)obj[i++];
			ies.dtInicioVigencia = parseDate(obj[i++]);
			ies.dtFimVigencia = parseDate(obj[i++]);
			
			listaIes.add(ies);
		}
		
		return listaIes;
	}
	
	/**
	 * Responsável por retornar as {@link PropostaPrograma} na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<PropostaProgramaRelatorioDto> findProposta(long idAddPrograma){
		String hql = 	" SELECT addProposta.idItemMetadado, addProposta.itemMetadado, addProposta.ordemItemMetadado, " +
						" addProposta.idDetalheItemMetadado, addProposta.detalheItemMetadado, COALESCE(addProposta.conteudoMetadado, ' '), " +
						" addProposta.ordemDetalheItemMetadado " +
						
						" FROM AddPropostaPrograma addProposta " +
						" WHERE addProposta.addPrograma.id = :idAddPrograma " +
						" ORDER BY addProposta.ordemItemMetadado, addProposta.ordemDetalheItemMetadado";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<PropostaProgramaRelatorioDto> retorno = new ArrayList<PropostaProgramaRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			PropostaProgramaRelatorioDto item = new PropostaProgramaRelatorioDto();
			item.listaDetalhe = new ArrayList<PropostaProgramaRelatorioDto>();
			PropostaProgramaRelatorioDto detalhe = new PropostaProgramaRelatorioDto();

			item.id = (Long)obj[i++];
			item.nome = (String)obj[i++];
			item.ordem = (Long)obj[i++];
			
			detalhe.id = (Long)obj[i++];
			detalhe.nome = (String)obj[i++];
			detalhe.conteudo = (String)obj[i++];
			detalhe.ordem = (Long)obj[i++];
			
			if(!retorno.contains(item))
				retorno.add(item);
			
			int indexItem = retorno.indexOf(item);
			if(!retorno.get(indexItem).listaDetalhe.contains(detalhe))
				retorno.get(indexItem).listaDetalhe.add(detalhe);
		}
		
		return retorno;
	}

	/**
	 * Responsável por retornar as {@link LinhaPesquisa} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<LinhaPesquisaRelatorioDto> findLinhasPesquisa(long idAddPrograma) {
		String hql = 	" SELECT addContexto.idLinhaPesquisa, addContexto.nomeLinhaPesquisa, " +
						" addContexto.descricaoLinhaPesquisa, addContexto.nomeAreaConcentracao," +
						" addContexto.dataInicioLinha, addContexto.dataFimLinha " +
						" FROM AddContexto addContexto " +
						" WHERE addContexto.idProjeto IS NULL " +
						" AND addContexto.idLinhaPesquisa IS NOT NULL " +
						" AND addContexto.addPrograma.id = :idAddPrograma " +
						" AND addContexto.idAreaConcentracao <> 0 " +
						" ORDER BY addContexto.nomeLinhaPesquisa";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<LinhaPesquisaRelatorioDto> linhas = new ArrayList<LinhaPesquisaRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			LinhaPesquisaRelatorioDto linha = new LinhaPesquisaRelatorioDto();
			linha.area = new AreaConcentracaoRelatorioDto();
			
			linha.id = (Long)obj[i++];
			linha.nome = (String)obj[i++];
			linha.descricao = (String)obj[i++];
			linha.area.nome = (String)obj[i++];
			linha.dataInicio = (Date)obj[i++];
			linha.dataFim = (Date)obj[i++];
			
			linhas.add(linha);
		}
		
		return linhas;
	}
	
	/**
	 * Retorna por retornar {@link LinhaPesquisa} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ProjetoPesquisaRelatorioDto> findProjetosPesquisa(long idAddPrograma) {
		String hql = 	" SELECT projeto.idProjeto, projeto.nomeProjeto, projeto.descricaoProjeto, " +
						" projeto.dataInicio, projeto.nomeTipoSituacaoAtual, projeto.dataSituacaoAtual, " +
						" projeto.nomeNaturezaProjeto, projeto.nomeLinhaPesquisa, projeto.nomeAreaConcentracao, " +
						
						" COALESCE(finProjeto.id, 0), financiador.nome, " +
						" finProjeto.dataInicio, finProjeto.dataFim, " +
						" financiador.nomeProgramaFomento, finProjeto.nomeNaturezaFinanciamento, " +
						
						" COALESCE(membro.id, 0), COALESCE(membro.responsavelProjeto, 0), " +
						" membro.dataInicio, membro.dataFim, " +

                        " addDocente.nome, addParticipante.nome, addPosDoc.nomePessoaPosDoc, addDiscente.nome, addDiscente.nmGrauAcademico, addEgresso.nome " +
						
						" FROM AddContexto projeto " +
						" LEFT JOIN projeto.addMembros membro " +
						" LEFT JOIN membro.addDocente addDocente " +
						" LEFT JOIN membro.addDiscente addDiscente " +
						" LEFT JOIN membro.addParticipante addParticipante " +
						" LEFT JOIN membro.addPosDoc addPosDoc " +
                        " LEFT JOIN membro.addEgresso addEgresso " +
						
						" LEFT JOIN projeto.addFinanciadores finProjeto " +
						" LEFT JOIN finProjeto.addFinanciador financiador " +
						
						" WHERE projeto.idProjeto != 0 " +
						" AND projeto.idLinhaPesquisa != 0 " +
						" AND projeto.addPrograma.id = :idAddPrograma " +
						
						" ORDER BY projeto.nomeProjeto, addDocente.nome, addDiscente.nome, addParticipante.nome, addPosDoc.nomePessoaPosDoc ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<ProjetoPesquisaRelatorioDto> projetos = new ArrayList<ProjetoPesquisaRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ProjetoPesquisaRelatorioDto p = new ProjetoPesquisaRelatorioDto();
			p.linhaPesquisa = new LinhaPesquisaRelatorioDto();
			p.linhaPesquisa.area = new AreaConcentracaoRelatorioDto();
			p.membros = new ArrayList<MembroRelatorioDto>();
			p.financiadores = new ArrayList<FinanciadorRelatorioDto>();
			
			p.id = (Long)obj[i++];
			p.nome = (String)obj[i++];
			p.descricao = (String)obj[i++];
			p.dataInicio = (Date)obj[i++];
			p.situacao = (String)obj[i++];
			p.dataSituacao = (Date)obj[i++];
			p.natureza = (String)obj[i++];
			p.linhaPesquisa.nome = (String)obj[i++];
			p.linhaPesquisa.area.nome = (String)obj[i++];
			
			FinanciadorRelatorioDto fin = new FinanciadorRelatorioDto();
			fin.id = (Long)obj[i++];
			if(fin.id == 0)
				i+= 5;
			else{
				fin.nome = (String)obj[i++];
				fin.dataInicio = (Date)obj[i++];
				fin.dataFim = (Date)obj[i++];
				fin.nomeProgramaFomento = (String)obj[i++];
				fin.naturezaFinanciamento = (String)obj[i++];
			}
			
			MembroRelatorioDto m = new MembroRelatorioDto();
			m.id = (Long)obj[i++];
			m.principalResponsavel = (Boolean)obj[i++];
			m.dataInicio = (Date)obj[i++];
			m.dataFim = (Date)obj[i++];

            String nomeDocente      = parseString(obj[i++]);
            String nomeParticipante = parseString(obj[i++]);
            String nomePosDoc       = parseString(obj[i++]);
            String nomeDiscente     = parseString(obj[i++]);
            String grauDiscente     = parseString(obj[i++]);
            String nomeEgresso      = parseString(obj[i++]);


            if(ValidatorUtil.isNotEmpty(nomeDocente)) {
                m.nome = nomeDocente;
                m.categoria = "Docente";
            } else if(ValidatorUtil.isNotEmpty(nomeParticipante)) {
                m.nome = nomeParticipante;
                m.categoria = "Participante Externo";
            } else if(ValidatorUtil.isNotEmpty(nomePosDoc)) {
                m.nome = nomePosDoc;
                m.categoria = "Pós-Doc";
            } else if(ValidatorUtil.isNotEmpty(nomeDiscente)) {
                m.nome = nomeDiscente;
                m.categoria = "Discente - " + grauDiscente;
            }  else if(ValidatorUtil.isNotEmpty(nomeEgresso)) {
                m.nome = nomeEgresso;
                m.categoria = "Egresso";
            } else {
                m.nome = "";
                m.categoria = "";
            }
			
			if(m.principalResponsavel && m.nome != null)
				m.nome += " (Responsável)";
			
			if(!projetos.contains(p))
				projetos.add(p);
			
			if(m.id > 0 || fin.id > 0){
				int index = projetos.indexOf(p);
				
				if(m.id > 0 && !projetos.get(index).membros.contains(m))
					projetos.get(index).membros.add(m);
				
				if(fin.id > 0 && !projetos.get(index).financiadores.contains(fin))
					projetos.get(index).financiadores.add(fin);
			}
		}
		
		return projetos;
	}

	/**
	 * Responsável por retornar as {@link Disciplina} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<DisciplinaRelatorioDto> findDisciplinas(long idAddPrograma) {
		String hql = 	" SELECT addDisciplina.idDisciplina, addDisciplina.nomeDisciplina, " +
						" addDisciplina.siglaDisciplina, addDisciplina.numeroDisciplina, " +
						" addDisciplina.ementa, addDisciplina.bibliografia, " +
						" addDisciplina.qtdCreditos, addDisciplina.dataInicio, " +
						" addDisciplina.dataFim, addDisciplina.obrigatoria, addCurso.idCurso, " +
						" addCurso.nome, addCurso.nmGrauAcademico, addCurso.creditoCargaHoraria, " +
						" COALESCE(addContexto.idAreaConcentracao, 0), addContexto.nomeAreaConcentracao " +
						
						" FROM AddDisciplina addDisciplina " +
						" JOIN addDisciplina.addCurso addCurso " +
						" LEFT JOIN addDisciplina.addDisciplinasContextos addDisciplinaContexto " +
						" LEFT JOIN addDisciplinaContexto.addContexto addContexto " +
						" WHERE addDisciplina.addPrograma.id = :idAddPrograma " +
						" ORDER BY addDisciplina.nomeDisciplina ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<DisciplinaRelatorioDto> disciplinas = new ArrayList<DisciplinaRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DisciplinaRelatorioDto d = new DisciplinaRelatorioDto();
			d.cursos = new ArrayList<CursoRelatorioDto>();
			d.areas = new ArrayList<AreaConcentracaoRelatorioDto>();
			
			d.id = (Long)obj[i++];
			d.nome = (String)obj[i++];
			d.sigla = (String)obj[i++];
			d.numero = (String)obj[i++];
			d.ementa = (String)obj[i++];
			d.bibliografia = (String)obj[i++];
			d.creditos = (Long)obj[i++];
			Object dataInicio = (Object)obj[i++];			
			Object dataFim = (Object)obj[i++];
			if(!ValidatorUtil.isEmpty(dataInicio))
				d.dataInicio = (Date)dataInicio;
			if(!ValidatorUtil.isEmpty(dataFim))
				d.dataFim = (Date)dataFim;
			
			d.obrigatoria = (Boolean)obj[i++];
			
			CursoRelatorioDto curso = new CursoRelatorioDto();
			curso.id = (Long)obj[i++];
			curso.nome = (String)obj[i++];
			curso.nivel = (String)obj[i++];
			curso.creditoCargaHoraria = (Long)obj[i++];
			curso.creditoDisciplina = d.creditos;
			
			AreaConcentracaoRelatorioDto area = new AreaConcentracaoRelatorioDto();
			area.id = (Long)obj[i++];
			area.nome = (String)obj[i++];
			
			if(!disciplinas.contains(d))
				disciplinas.add(d);
			
			int index = disciplinas.indexOf(d);
			if(!disciplinas.get(index).cursos.contains(curso))
				disciplinas.get(index).cursos.add(curso);
			
			if(area.id > 0 && !disciplinas.get(index).areas.contains(area)){
				disciplinas.get(index).areas.add(area);
			}
		}
		
		return disciplinas;
	}

	/**
	 * Responsável por retornar as {@link Turma} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<TurmaRelatorioDto> findTurmas(long idAddPrograma) {
		String hql = 	" SELECT addTurma.idTurma, addTurma.codigoRegimeLetivo, " +
						" addTurma.anoBaseCalendario, addTurma.nomeTurma, " +
						" addDisciplina.nomeDisciplina, addDisciplina.numeroDisciplina, addDisciplina.siglaDisciplina, " +
						" COALESCE(addDisciplina.qtdCreditos, 0), " +
						
						" COALESCE(addCurso.idCurso, 0), addCurso.nome, addCurso.nmGrauAcademico, " +
						" COALESCE(addCurso.creditoCargaHoraria, 0), " +
						
						" COALESCE(addTurma.idDocenteTurma, 0), addTurma.responsavelTurma, " +
						" addTurma.qtdCargaHoraria, addProgramaIes.nomeIes, addProgramaIes.siglaIes, " +
						" addDocente.nome, addParticipanteExterno.nome, addPosDoc.nomePessoaPosDoc, addEgresso.nome,  addDiscente.nome, addDiscente.nmGrauAcademico " +
						
						"FROM AddDisciplinaTurmaDocente addTurma " +
						" JOIN addTurma.addProgramaIes addProgramaIes " +
						" LEFT JOIN addTurma.addDisciplina addDisciplina " +
						" LEFT JOIN addDisciplina.addCurso addCurso " +
						" LEFT JOIN addTurma.addParticipanteExterno addParticipanteExterno " +
						" LEFT JOIN addTurma.addDocente addDocente " +
						" LEFT JOIN addTurma.addPosDoc addPosDoc " +
                        " LEFT JOIN addTurma.addEgresso addEgresso " +
						" LEFT JOIN addTurma.addDiscente addDiscente " +
						
						" WHERE addTurma.idTurma != 0 " +
						" AND addTurma.addPrograma.id = :idAddPrograma " +
						" ORDER BY addTurma.nomeTurma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<TurmaRelatorioDto> turmas = new ArrayList<TurmaRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
		
			TurmaRelatorioDto turma = new TurmaRelatorioDto();
			turma.disciplina = new DisciplinaRelatorioDto();
			turma.membros = new ArrayList<MembroRelatorioDto>();
			turma.cursos = new ArrayList<CursoRelatorioDto>();
			
			turma.id = (Long)obj[i++];
			turma.periodo = (Integer)obj[i++];
			turma.ano = (Long)obj[i++];
			turma.nome = (String)obj[i++];
			
			turma.disciplina.nome = (String)obj[i++];
			turma.disciplina.numero = (String)obj[i++];
			turma.disciplina.sigla = (String)obj[i++];
			turma.disciplina.creditos = (Long)obj[i++];
			
			CursoRelatorioDto curso = new CursoRelatorioDto();
			curso.id = (Long)obj[i++];
			curso.nome = (String)obj[i++];
			curso.nivel = (String)obj[i++];
			curso.creditoDisciplina = turma.disciplina.creditos;
			curso.creditoCargaHoraria = (Long)obj[i++];
			
			MembroRelatorioDto membro = new MembroRelatorioDto();
			membro.ies = new InstituicaoEnsinoRelatorioDto();
			membro.id = (Long)obj[i++];
			
			if(membro.id > 0){
				
				membro.principalResponsavel = (Boolean)obj[i++];
				membro.cargaHoraria = (Long)obj[i++];
				membro.ies.nome = (String)obj[i++];
				membro.ies.sigla = (String)obj[i++];

                String nomeDocente = parseString(obj[i++]);
                String nomeParticipante = parseString(obj[i++]);
                String nomePosDoc = parseString(obj[i++]);
                String nomeEgresso = parseString(obj[i++]);
                String nomeDiscente = parseString(obj[i++]);
                String grauDiscente = parseString(obj[i++]);

                if(ValidatorUtil.isNotEmpty(nomeDocente)) {
                    membro.nome = nomeDocente;
                    membro.categoria = "Docente";
                } else if(ValidatorUtil.isNotEmpty(nomeDiscente)) {
                    membro.nome = nomeDiscente;
                    membro.categoria = "Discente - " + grauDiscente;
                } else if(ValidatorUtil.isNotEmpty(nomeParticipante)) {
                    membro.nome = nomeParticipante;
                    membro.categoria = "Participante Externo";
                } else if(ValidatorUtil.isNotEmpty(nomeDiscente)) {
                    membro.nome = nomePosDoc;
                    membro.categoria = "Pós-Doc";
                } else if(ValidatorUtil.isNotEmpty(nomeEgresso)) {
                    membro.nome = nomeEgresso;
                    membro.categoria = "Egresso";
                } else {
                    membro.nome = "";
                    membro.categoria = "Sem categoria";
                }
			}

			if(!turmas.contains(turma))
				turmas.add(turma);
			
			int index = turmas.indexOf(turma);
			
			if(curso.id > 0 && !turmas.get(index).cursos.contains(curso))
				turmas.get(index).cursos.add(curso);
			
			if(membro.id > 0 && !turmas.get(index).membros.contains(membro))
				turmas.get(index).membros.add(membro);
		}
		
		return turmas;
	}

	/**
	 * Responsável por retornar os {@link Docente} associado ao programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<DocenteRelatorioDto> findDocentes(long idAddPrograma) {
		String hql = 	" SELECT DISTINCT addDocente.id, addDocente.nome, addDocente.nomeAbnt, " +
						" addDocente.nacionalidade, addDocente.dataNascimento, addDocente.sexo, " +
						" addDocente.email, addDocente.idTipoDocumento, addDocente.tipoDocumento, " +
						" addDocente.numeroDocumento, addDocente.paisDocumento, addDocente.numeroORCid, " +
						" addDocente.nmGrauAcademico, addDocente.dataFimTitulacao, " +
						" addDocente.nomeAreaFormacao, addDocente.paisIesTitulacao, addDocente.nomeIesTitulacao, " +
						" addDocente.dataInicioVinculo, addDocente.dataFimVinculo, addDocente.nomeTipoVinculoIes, " +
						
						" calendario.anoBase, addDocente.qtdOrientacaoMestrado, addDocente.qtdOrientacaoMestradoProf, " +
						" addDocente.qtdOrientacaoDoutorado, addDocente.qtdOrientandoTutoria, addDocente.qtdOrientandoProjetoFinal, " +
						" addDocente.qtdOrientandoIniciacaoCientifica, addDocente.qtdDisciplinas, addDocente.cargaHorariaAnualGraduacao, " +
						
						" addDocente.motivoAfastamento, addDocente.dataInicioAfastamento, addDocente.dataFimAfastamento, COALESCE(addDocente.iesAfastamento, '-'), " +
						" cat.denominacao, cat.dataInicio, cat.dataFim, cat.cargaHorariaSemanal, addDocente.qtHorasVinculo,  " +
						" afastamento.dsMotivoAfastamento, afastamento.nomeIesAfastamento, afastamento.dtInicioAfastamento , afastamento.dtFimAfastamento  " +
						
						" FROM AddDocente addDocente " +
						" LEFT JOIN addDocente.addDocenteAfastamentos afastamento"+
						" JOIN addDocente.addPrograma addPrograma " +
						" JOIN addPrograma.calendario calendario " +
						" JOIN addDocente.categorias cat " +

						" WHERE addPrograma.id = :idAddPrograma " +
						
						" ORDER BY addDocente.nome, cat.dataInicio desc ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		
		Map<Long, DocenteRelatorioDto> mapaDocentes = new HashMap<Long, DocenteRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;

			DocenteRelatorioDto docente = new DocenteRelatorioDto();
			
			docente.id = (Long)obj[i++];
			docente.nome = (String)obj[i++];
			docente.abreviatura = (String)obj[i++];
			docente.nacionalidade = (String)obj[i++];
			docente.dataNascimento = (Date)obj[i++];
			docente.sexo = (String)obj[i++];
			docente.email = (String)obj[i++];
			docente.idTipoDocumento = (Long)obj[i++];
			docente.tipoDocumento = (String)obj[i++];
			docente.numeroDocumento = (String)obj[i++];
			docente.paisDocumento = (String)obj[i++];
			docente.numeroORCid = (String)obj[i++];
			
			docente.nivelTitulacao = (String)obj[i++];
			docente.dataTitulacao = (Date)obj[i++];
			docente.areaConhecimentoTitulo = (String)obj[i++];
			docente.paisIesTitulo = (String)obj[i++];
			docente.nomeIesTitulo = (String)obj[i++];
			
			docente.inicioVinculo = (Date)obj[i++];
			docente.fimVinculo = (Date)obj[i++];
			docente.tipoVinculo = (String)obj[i++];
			
			docente.anoQuantitativo = (Integer)obj[i++];
			docente.qtdOrientacaoMestrado = (Long)obj[i++];
			docente.qtdOrientacaoMestradoProf = (Long)obj[i++];
			docente.qtdOrientacaoDoutorado = (Long)obj[i++];
			docente.qtdOrientandoTutoria = (Long)obj[i++];
			docente.qtdOrientandoProjetoFinal = (Long)obj[i++];
			docente.qtdOrientandoIniciacaoCientifica = (Long)obj[i++];
			docente.qtdDisciplinas = (Long)obj[i++];
			docente.cargaHorariaAnualGraduacao = (Long)obj[i++];
			
			docente.motivoAfastamento = (String)obj[i++];
			docente.inicioAfastamento = (Date)obj[i++];
			docente.fimAfastamento = (Date)obj[i++];
			docente.iesAfastamento = (String)obj[i++];
			
			AddCategoriaDocente addCat = new AddCategoriaDocente();
			addCat.setDenominacao((String)obj[i++]);
			addCat.setDataInicio((Date)obj[i++]);
			addCat.setDataFim((Date)obj[i++]);
			addCat.setCargaHorariaSemanal(((Integer)obj[i++]));
			docente.qtdCargaHorariaVinculo = (String) obj[i++];
			
			if( ! mapaDocentes.containsKey(docente.id)) {
				docente.setCategoriasDocente(new ArrayList<AddCategoriaDocente>());
				docente.getCategoriasDocente().add(addCat);
				mapaDocentes.put(docente.id, docente);
			} else {
				DocenteRelatorioDto docenteMapa =  mapaDocentes.get(docente.id);
				docenteMapa.getCategoriasDocente().add(addCat);
			}			
			
			AddDocenteAfastamento addDocenteAfastamento = new AddDocenteAfastamento();
			addDocenteAfastamento.setDsMotivoAfastamento( (String) obj[i++]);
			addDocenteAfastamento.setNomeIesAfastamento( (String) obj[i++]);
			addDocenteAfastamento.setDtInicioAfastamento((Date)obj[i++]);
			addDocenteAfastamento.setDtFimAfastamento((Date)obj[i++]);
			
			if( ! mapaDocentes.containsKey(docente.id)) {
				docente.setAddDocenteAfastamentos(new ArrayList<AddDocenteAfastamento>());
				docente.getAddDocenteAfastamentos().add(addDocenteAfastamento);
				mapaDocentes.put(docente.id, docente);
			} else {
				DocenteRelatorioDto docenteMapa =  mapaDocentes.get(docente.id);
				if(docenteMapa.getAddDocenteAfastamentos() == null) {
				docenteMapa.setAddDocenteAfastamentos(new ArrayList<AddDocenteAfastamento>());
				docenteMapa.getAddDocenteAfastamentos().add(addDocenteAfastamento);
				}else {
				
					docenteMapa.getAddDocenteAfastamentos().add(addDocenteAfastamento);
				}	
			}
			
			
		}
		
		return Lists.newArrayList(mapaDocentes.values());		
	}

	/**
	 * Responsável por retornar os {@link Discente} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<DiscenteRelatorioDto> findDiscentes(long idAddPrograma) {
		String hql = 	" SELECT DISTINCT addDiscente.id, addDiscente.nome, addDiscente.abreviatura, " +
						" addDiscente.paisNacionalidade, addDiscente.dataNascimento, addDiscente.sexo, " +
						" addDiscente.email, addDiscente.idTipoDocumento, addDiscente.tipoDocumento, addDiscente.numeroDocumento, " +
						" addDiscente.paisDocumento, addDiscente.numeroORCid, " +

                        " CASE addDiscente.nmGrauAcademico " +
                        " WHEN 'Bacharelado' THEN 'Graduação' " +
                        " ELSE addDiscente.nmGrauAcademico " +
                        " END, " +

                        "addDiscente.nmRacaCor, addDiscente.necessidadeEspecial, addCurso.nome, " +
						" addDiscente.dataMatricula, addDiscente.idSituacao, addDiscente.situacao, addDiscente.dataSituacao, " +
						" addDiscente.autorizaComplFinanceira, " +
						
						" COALESCE(bolsa.id, 0), bolsa.nomeFinanciador, bolsa.tipoDocumento, bolsa.idTipoDocumento, " +
						" bolsa.numeroDocumento, bolsa.nmProgramaCapes, bolsa.sgProgramaCapes, " +
						" bolsa.nmIes, bolsa.sgIes, bolsa.dataInicio, bolsa.dataFim, bolsa.situacao, bolsa.tipoBolsa, bolsa.modalidadeBolsa," +
						
						" COALESCE(orientador.id, 0), orientador.dataInicio, orientador.dataFim, " +
						" orientador.principal, addDocente.nome, addParticipante.nome, addPosDoc.nomePessoaPosDoc, " +
						
						" COALESCE(afastamento.id, 0), afastamento.dsMotivoAfastamento, afastamento.dtInicioAfastamento, afastamento.dtFimAfastamento " +
						
						" FROM AddDiscente addDiscente " +
						" LEFT JOIN addDiscente.addCurso addCurso " +
						" LEFT JOIN addDiscente.bolsas bolsa " +
						" LEFT JOIN addDiscente.orientadores orientador " +
						" LEFT JOIN addDiscente.addDiscenteAfastamentos afastamento " +
						" LEFT JOIN orientador.addDocente addDocente " +
						" LEFT JOIN orientador.addParticipante addParticipante " +
						" LEFT JOIN orientador.addPosDoc addPosDoc " +
						
						" WHERE addDiscente.addPrograma.id = :idAddPrograma " +
						
						" ORDER BY addDiscente.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<DiscenteRelatorioDto> discentes = new ArrayList<DiscenteRelatorioDto>();
		List<DiscenteRelatorioDto> discentesTitulados = new ArrayList<DiscenteRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;

			DiscenteRelatorioDto discente = new DiscenteRelatorioDto();
			discente.orientadores = new ArrayList<MembroRelatorioDto>();
			discente.bolsas = new ArrayList<AddBolsaDiscente>();
			discente.afastamentos = new ArrayList<AddDiscenteAfastamento>();
			discente.id = (Long)obj[i++];
			discente.nome = (String)obj[i++];
			discente.abreviatura = (String)obj[i++];
			discente.nacionalidade = (String)obj[i++];
			discente.dataNascimento = (Date)obj[i++];
			discente.sexo = (String)obj[i++];
			discente.email = (String)obj[i++];
			discente.idTipoDocumento = (Long)obj[i++];
			discente.tipoDocumento = (String)obj[i++];
			discente.numeroDocumento = (String)obj[i++];
			discente.paisDocumento = (String)obj[i++];
			discente.numeroORCid = (String)obj[i++];
			
			discente.nivel = (String)obj[i++];
			discente.nomeRacaCor = (String)obj[i++];
			if (obj[i] == null)
				i++;
			else
				discente.necessidadeEspecial = (Boolean)obj[i++];
			discente.curso = (String)obj[i++];
			discente.dataMatricula = (Date)obj[i++];
			discente.idTpSituacao = (Long)obj[i++];
			discente.situacao = (String)obj[i++];
			discente.dataSituacao = (Date)obj[i++];
			discente.possuiAutorizacao = (Boolean)obj[i++];
			
			AddBolsaDiscente bolsa = new AddBolsaDiscente();
			bolsa.setId((Long)obj[i++]);
			if(bolsa.getId() == 0){
				i += 13;
			}else{
				bolsa.setNomeFinanciador((String)obj[i++]);
				bolsa.setTipoDocumento((String)obj[i++]);
				bolsa.setIdTipoDocumento(parseLong(obj[i++]));
				bolsa.setNumeroDocumento((String)obj[i++]);
				bolsa.setNmProgramaCapes((String)obj[i++]);
				bolsa.setSgProgramaCapes((String)obj[i++]);
				bolsa.setNmIes((String)obj[i++]);
				bolsa.setSgIes((String)obj[i++]);
				bolsa.setDataInicio((Date)obj[i++]);
				bolsa.setDataFim((Date)obj[i++]);
				bolsa.setSituacao((String)obj[i++]);
				bolsa.setTipoBolsa(parseLong(obj[i++]));
				bolsa.setModalidadeBolsa(parseString(obj[i++]));
			}
			
			MembroRelatorioDto membro = new MembroRelatorioDto();
			membro.id = (Long)obj[i++];
			
			if(membro.id > 0){
				membro.dataInicio = (Date)obj[i++];
				membro.dataFim = (Date)obj[i++];
				membro.principalResponsavel = (Boolean)obj[i++];
				membro.nome = (String)obj[i++];
				membro.categoria = "";
				
				if(membro.nome != null) {
					membro.categoria = "Docente";
					i += 2;
				}else{
					membro.nome = (String)obj[i++];
					if(membro.nome != null) {
						membro.categoria = "Participante Externo";
						i += 1;
					}else {
						membro.nome = (String) obj[i++];
						if (membro.nome != null)
							membro.categoria = "Pós-Doc";
					}
				}
			}else{
				i += 6;
			}
			
			AddDiscenteAfastamento  addDiscenteAfastamento = new AddDiscenteAfastamento();
			Long idAfastamento = (Long)obj[i++];
			if(idAfastamento != null ) {
			addDiscenteAfastamento.setId(idAfastamento);
			}
			if(addDiscenteAfastamento.getId() > 0) {
				addDiscenteAfastamento.setDsMotivoAfastamento((String)obj[i++]);
				addDiscenteAfastamento.setDtInicioAfastamento((Date)obj[i++]);
				addDiscenteAfastamento.setDtFimAfastamento((Date)obj[i++]);
				
			}
			
			if(!discentes.contains(discente))
				discentes.add(discente);
			
			int index = discentes.indexOf(discente);
			if(addDiscenteAfastamento.getId() > 0 && !discentes.get(index).afastamentos.contains(addDiscenteAfastamento)) {
				discentes.get(index).afastamentos.add(addDiscenteAfastamento);
			}
			if(membro.id > 0 && !discentes.get(index).orientadores.contains(membro))
				discentes.get(index).orientadores.add(membro);
			
			if(bolsa.getId() > 0 && !discentes.get(index).bolsas.contains(bolsa))
				discentes.get(index).bolsas.add(bolsa);
			
			if((discente.idTpSituacao == DiscenteSituacao.TITULADO || discente.idTpSituacao == DiscenteSituacao.MUDANCA_COM_DEFESA) && !discentesTitulados.contains(discente))
				discentesTitulados.add(discente);
		}
		
		if(!discentesTitulados.isEmpty())
			findTrabalhosByDiscente(discentesTitulados);
		
		return discentes;
	}

	/**
	 * Retorna os {@link Discente} titulado com o {@link TrabalhoConclusao} preenchido
	 * 
	 * @param discentesTitulados
	 * @return
	 */
	public List<DiscenteRelatorioDto> findTrabalhosByDiscente(List<DiscenteRelatorioDto> discentesTitulados) {
		String hql = 	" SELECT DISTINCT orientacao.addDiscente.id, " +
						" producao.nome, producao.dataDefesa " +
						" FROM AddOrientacaoTcc orientacaoTcc " +
						" JOIN orientacaoTcc.addOrientacao orientacao " +
						" JOIN orientacaoTcc.addProducao producao " +
						" WHERE " + SQLUtil.gerarStringIn("orientacao.addDiscente.id", SucupiraUtil.getIdsObjetos(discentesTitulados, "id"));
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DiscenteRelatorioDto d = new DiscenteRelatorioDto();
			d.id = (Long)obj[i++];
			
			int index = discentesTitulados.indexOf(d);
			discentesTitulados.get(index).nomeTrabalho = (String)obj[i++];
			discentesTitulados.get(index).dataDefesa = (Date)obj[i++];
		}
		return discentesTitulados;
	}

	/**
	 * Retorna os {@link ParticipanteProgramaIes} na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ParticipanteRelatorioDto> findParticipantes(long idAddPrograma) {
		String hql = 	" SELECT DISTINCT addParticipante.id, addParticipante.nome, addParticipante.abreviatura, " +
						" addParticipante.nacionalidade, addParticipante.dataNascimento, addParticipante.sexo, " +
						" addParticipante.email, addParticipante.idTipoDocumento, " +
						" addParticipante.tipoDocumento, addParticipante.numeroDocumento, addParticipante.paisDocumento, addParticipante.numeroORCid, " +
						" addParticipante.nmGrauAcademico, addParticipante.dataFimTitulacao, " +
						" addParticipante.nomeAreaFormacao, addParticipante.paisIesTitulacao, addParticipante.nomeIesTitulacao, " +
						" addParticipante.nomeIesOrigem, addParticipante.siglaIesOrigem, addParticipante.paisIesOrigem, " +
						" COALESCE(tipo.id, 0), tipo.tipoParticipacao, tipo.dataInicio, tipo.dataFim " +
						
						" FROM AddParticipanteExterno addParticipante " +
						" JOIN addParticipante.tiposParticipacao tipo " +
						" LEFT JOIN addParticipante.tiposParticipacao tp " +
						
						" WHERE addParticipante.addPrograma.id = :idAddPrograma " +
						
						" ORDER BY addParticipante.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<ParticipanteRelatorioDto> participantes = new ArrayList<ParticipanteRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
	
			ParticipanteRelatorioDto p = new ParticipanteRelatorioDto();
			p.tiposParticipacao = new ArrayList<TipoParticipacaoParticipanteRelatorioDto>();
			
			p.id = (Long)obj[i++];
			p.nome = (String)obj[i++];
			p.abreviatura = (String)obj[i++];
			p.nacionalidade = (String)obj[i++];
			p.dataNascimento = (Date)obj[i++];
			p.sexo = (String)obj[i++];
			p.email = (String)obj[i++];
			p.idTipoDocumento = (Long)obj[i++];
			p.tipoDocumento = (String)obj[i++];
			p.numeroDocumento = (String)obj[i++];
			p.paisDocumento = (String)obj[i++];
			p.numeroORCid = (String)obj[i++];
			
			p.nivelTitulacao = (String)obj[i++];
			p.dataTitulacao = (Date)obj[i++];
			p.areaConhecimentoTitulo = (String)obj[i++];
			p.paisIesTitulo = (String)obj[i++];
			p.nomeIesTitulo = (String)obj[i++];
			
			p.nomeIesOrigem = (String)obj[i++];
			p.siglaIesOrigem = (String)obj[i++];
			p.paisIesOrigem = (String)obj[i++];
			
			TipoParticipacaoParticipanteRelatorioDto tipo = new TipoParticipacaoParticipanteRelatorioDto();
			tipo.setId((Long)obj[i++]);
			tipo.setNome((String)obj[i++]);
			tipo.setDataInicio((Date)obj[i++]);
			tipo.setDataFim((Date)obj[i++]);
			
			if(!participantes.contains(p))
				participantes.add(p);
			
			if(tipo.getId() > 0){
				int index = participantes.indexOf(p);
				if(!participantes.get(index).tiposParticipacao.contains(tipo))
					participantes.get(index).tiposParticipacao.add(tipo);
			}
		}
		
		return participantes;
	}

	public List<PosDocRelatorioDTO> findPosDocs(long idAddPrograma) {
		String hql = " SELECT " +
                " addPosDoc.id, addPosDoc.nomePessoaPosDoc, addPosDoc.dataInicioPosDoc, addPosDoc.dataFimPosDoc, " +
                " addPosDoc.abreviatura, addPosDoc.nomePaisNacionalidade, addPosDoc.dataNascimento, addPosDoc.sexo, addPosDoc.email, " +
                " addPosDoc.idTipoDocumento, addPosDoc.tipoDocumento, addPosDoc.numeroDocumento, addPosDoc.nomePaisIdentificador, addPosDoc.numeroORCid, " +
                " addPosDoc.nmGrauAcademico, addPosDoc.dataFimTitulacao, addPosDoc.nomeAreaFormacao, addPosDoc.paisIesTitulacao, addPosDoc.nomeIesTitulacao, " +
                " addPosDoc.nomeIesOrigem, addPosDoc.siglaIesOrigem, addPosDoc.paisIesOrigem " +
				" FROM AddPosDoc addPosDoc " +
				" WHERE addPosDoc.addPrograma.id = :idAddPrograma " +
				" ORDER BY addPosDoc.nomePessoaPosDoc ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);

		List<PosDocRelatorioDTO> posDocs = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
		    int i = 0;
		    PosDocRelatorioDTO posDocRelatorioDTO = new PosDocRelatorioDTO();

		    posDocRelatorioDTO.id = parseLong(obj[i++]);
            posDocRelatorioDTO.nome = parseString(obj[i++]);
            posDocRelatorioDTO.dataInicioPosDoc = parseDate(obj[i++]);
            posDocRelatorioDTO.dataFimPosDoc = parseDate(obj[i++]);

            posDocRelatorioDTO.abreviatura = parseString(obj[i++]);
            posDocRelatorioDTO.nacionalidade = parseString(obj[i++]);
            posDocRelatorioDTO.dataNascimento = parseDate(obj[i++]);
            posDocRelatorioDTO.sexo = parseString(obj[i++]);
            posDocRelatorioDTO.email = parseString(obj[i++]);
            posDocRelatorioDTO.idTipoDocumento = parseLong(obj[i++]);
            posDocRelatorioDTO.tipoDocumento = parseString(obj[i++]);
            posDocRelatorioDTO.numeroDocumento = parseString(obj[i++]);
            posDocRelatorioDTO.paisDocumento = parseString(obj[i++]);
            posDocRelatorioDTO.numeroORCid = parseString(obj[i++]);

            posDocRelatorioDTO.nivelTitulacao = parseString(obj[i++]);
            posDocRelatorioDTO.dataTitulacao = parseDate(obj[i++]);
            posDocRelatorioDTO.areaConhecimentoTitulo = parseString(obj[i++]);
            posDocRelatorioDTO.paisIesTitulo = parseString(obj[i++]);
            posDocRelatorioDTO.nomeIesTitulo = parseString(obj[i++]);

            posDocRelatorioDTO.nomeIesOrigem = parseString(obj[i++]);
            posDocRelatorioDTO.siglaIesOrigem = parseString(obj[i++]);
            posDocRelatorioDTO.paisIesOrigem = parseString(obj[i++]);

			posDocs.add(posDocRelatorioDTO);
		}

		return posDocs;
	}


    public List<EgressoRelatorioDTO> findEgressos(long idAddPrograma) {
        String hql = " SELECT " +
                " addEgresso.id, addEgresso.ano, addEgresso.nome,  " +
                " addEgresso.abreviatura, addEgresso.paisNacionalidade, addEgresso.dataNascimento, addEgresso.sexo, addEgresso.email, " +
                " addEgresso.idTipoDocumento, addEgresso.tipoDocumento, addEgresso.numeroDocumento, addEgresso.paisDocumento, " +
                " addEgresso.nmGrauAcademico, addEgresso.nmGrauAcademico  " +
                " FROM AddEgresso addEgresso  " +
                " WHERE addEgresso.addPrograma.id = :idAddPrograma " +
                " ORDER BY addEgresso.nome ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idAddPrograma", idAddPrograma);

        List<EgressoRelatorioDTO> posDocs = new ArrayList<>();
        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0;
            EgressoRelatorioDTO egressoRelatorioDTO = new EgressoRelatorioDTO();

            egressoRelatorioDTO.id = parseLong(obj[i++]);
            egressoRelatorioDTO.ano = parseInteger(obj[i++]);
            egressoRelatorioDTO.nome = parseString(obj[i++]);


            egressoRelatorioDTO.abreviatura = parseString(obj[i++]);
            egressoRelatorioDTO.nacionalidade = parseString(obj[i++]);
            egressoRelatorioDTO.dataNascimento = parseDate(obj[i++]);
            egressoRelatorioDTO.sexo = parseString(obj[i++]);
            egressoRelatorioDTO.email = parseString(obj[i++]);
            egressoRelatorioDTO.idTipoDocumento = parseLong(obj[i++]);
            egressoRelatorioDTO.tipoDocumento = parseString(obj[i++]);
            egressoRelatorioDTO.numeroDocumento = parseString(obj[i++]);
            egressoRelatorioDTO.paisDocumento = parseString(obj[i++]);
            egressoRelatorioDTO.nivelTitulacao= parseString(obj[i++]);




            posDocs.add(egressoRelatorioDTO);
        }

        return posDocs;
    }

	/**
	 * Retorna os {@link Financiador} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<FinanciadorRelatorioDto> findFinanciadores(long idAddPrograma) {
		String hql = 	" SELECT addFinanciador.idFinanciador, addFinanciador.nome, addFinanciador.sexo, " +
						" addFinanciador.idTipoDocumento, addFinanciador.tipoDocumento, " +
						" addFinanciador.numeroDocumento, addFinanciador.paisDocumento, addFinanciador.paisFinanciador, " +
						" addFinanciador.classeCnae, addFinanciador.subClasseCnae, " +
						" addFinanciador.tipoNaturezaJuridica, addFinanciador.naturezaJuridica, " +
						" addFinanciador.site, addFinanciador.email, " +
						
						" COALESCE(addFinanciador.idProgramaFomento, 0), " +
						" addFinanciador.nomeProgramaFomento, addFinanciador.siglaProgramaFomento " +
						
						" FROM AddFinanciador addFinanciador " +
						" WHERE addFinanciador.addPrograma.id = :idAddPrograma " +
						" ORDER BY addFinanciador.nome, addFinanciador.nomeProgramaFomento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<FinanciadorRelatorioDto> financiadores = new ArrayList<FinanciadorRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			FinanciadorRelatorioDto fin = new FinanciadorRelatorioDto();
			fin.programasFomento =  new ArrayList<ProgramaFomentoRelatorioDto>();
			
			fin.id = (Long)obj[i++];
			fin.nome = (String)obj[i++];
			fin.sexo = (String)obj[i++];
			fin.idTipoDocumento = (Long)obj[i++];
			fin.tipoDocumento = (String)obj[i++];
			fin.numeroDocumento = (String)obj[i++];
			fin.paisDocumento = (String)obj[i++];
			fin.nacionalidade = (String)obj[i++];
			
			fin.classeCnae = (String)obj[i++];
			fin.subClasseCnae = (String)obj[i++];
			fin.tipoNaturezaJuridica = (String)obj[i++];
			fin.naturezaJuridica = (String)obj[i++];
			
			fin.url = (String)obj[i++];
			fin.email = (String)obj[i++];
			
			if(!financiadores.contains(fin))
				financiadores.add(fin);

			ProgramaFomentoRelatorioDto fomento = new ProgramaFomentoRelatorioDto();
			fomento.id = (Long)obj[i++];
			
			if(fomento.id > 0){
				fomento.nome = (String)obj[i++];
				fomento.sigla = (String)obj[i++];

				int index = financiadores.indexOf(fin);
				if(!financiadores.get(index).programasFomento.contains(fomento))
					financiadores.get(index).programasFomento.add(fomento);
			}
		}
		
		return financiadores;
	}

	/**
	 * Retorna os {@link TrabalhoConclusao} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<TrabalhoConclusaoRelatorioDto> findTrabalhos(long idAddPrograma) {
		String hql = 	" SELECT addProducao.id, addProducao.nome, addProducao.subtipoProducao, " +
						" addProducao.dataProducao, addDiscente.nome, addDiscente.abreviatura, " +
						" addProducao.resumo, addProducao.palavrasCrave, addProducao.textoAbstract, addProducao.keywords, " +
						" addProducao.volume, addProducao.paginas, addProducao.idioma, addProducao.bibliotecaDepositaria, " +
						" addContexto.nomeAreaConcentracao, addContexto.nomeLinhaPesquisa, addContexto.nomeProjeto, " +
						" addProducao.tipoVinculo, addProducao.atividadeAtuacao, addProducao.expectativaAtuacao, " +
						" addProducao.tipoEntidade, addProducao.trabalhoMesmaArea, COALESCE( addProducao.orienPrincipalPartBanca, 0 ), " +
						
						" discenteAutor.nome, discenteAutor.abreviatura, " +
						
						" COALESCE(banca.id, 0), " +
						" COALESCE( addDocente.nome, " +
                        "           COALESCE( addEgresso.nome, COALESCE(addDiscente.nome, COALESCE(addParticipante.nome, addPosDoc.nomePessoaPosDoc)))" +
                "                 ), " +
						" CASE " +
						"	WHEN addDocente.nome IS NOT NULL THEN 'Docente' " +
						"	WHEN addDiscente.nome IS NOT NULL THEN 'Discente' " +
						"	WHEN addParticipante.nome IS NOT NULL THEN 'Participante Externo' " +
						"	WHEN addPosDoc.nomePessoaPosDoc IS NOT NULL THEN 'Pós-Doc' " +
                        "	WHEN addEgresso.nome IS NOT NULL THEN 'Egresso' " +
						"	ELSE 'Não Informado' " +
						" END as tipo_membro, " +

						" COALESCE(addProducaoAssociada.id, 0) as id_add_prod_associada, addProducaoAssociada.nome, " +
						" addProducaoAssociada.tipoProducao, addProducaoAssociada.subtipoProducao " +
					 	
						" FROM AddProducao addProducao " +
						" LEFT JOIN addProducao.addContexto addContexto " +
						" LEFT JOIN addProducao.autores addAutor " +
						" LEFT JOIN addAutor.addDiscente discenteAutor " +
						
						//Banca
						" LEFT JOIN addProducao.banca banca " +
						" LEFT JOIN banca.addDiscente addDiscente " +
						" LEFT JOIN banca.addDocente addDocente " +
						" LEFT JOIN banca.addParticipante addParticipante " +
						" LEFT JOIN banca.addPosDoc addPosDoc " +
                        " LEFT JOIN banca.addEgresso addEgresso " +

						//Produção associada
						" LEFT JOIN addProducao.producoesAssociadas addTrabalhoProducao " +
						" LEFT JOIN addTrabalhoProducao.addProducao addProducaoAssociada " +
						
						" WHERE addProducao.idTipoProducao = :tipo " +
						" AND addProducao.addPrograma.id = :idAddPrograma " +
						
						" ORDER BY addProducao.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<TrabalhoConclusaoRelatorioDto> trabalhos = new ArrayList<TrabalhoConclusaoRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){

			int i = 0;
			TrabalhoConclusaoRelatorioDto t = new TrabalhoConclusaoRelatorioDto();
			t.financiadores = new ArrayList<FinanciadorRelatorioDto>();
			t.banca = new ArrayList<MembroRelatorioDto>();
			t.producoesAssociadas = new ArrayList<ProducaoRelatorioDto>();
			
			t.id = (Long)obj[i++];
			t.nome = (String)obj[i++];
			t.tipo = (String)obj[i++];
			t.dataDefesa = (Date)obj[i++];
			t.autor = (String)obj[i++];
			t.abreviatura = (String)obj[i++];
			t.resumo = (String)obj[i++];
			t.palavrasChave = (String)obj[i++];
			t.abstractTrabalho = (String)obj[i++];
			t.keywords = (String)obj[i++];
			t.volume = (String)obj[i++];
			t.paginas = (Long)obj[i++];
			t.idioma = (String)obj[i++];
			t.bibliotecaDepositada = (String)obj[i++];
			
			t.area = (String)obj[i++];
			t.linha = (String)obj[i++];
			t.projeto = (String)obj[i++];
			
			t.tipoVinculo = (String)obj[i++];
			t.atividadeAtuacao = (String)obj[i++];
			t.expectativaAtuacao = (String)obj[i++];
			t.tipoEntidade = (String)obj[i++];
			t.trabalhoMesmaArea = (Boolean)obj[i++];
			t.orienPrincipalPartBanca = parseBoolean(obj[i++]);
			
			t.autor = (String)obj[i++];
			t.abreviatura = (String)obj[i++];
			
			if(!trabalhos.contains(t))
				trabalhos.add(t);

			MembroRelatorioDto membro = new MembroRelatorioDto();
			membro.id = (Long)obj[i++];
			membro.nome = (String)obj[i++];
			membro.categoria = (String)obj[i++];
			
			ProducaoRelatorioDto producao = new ProducaoRelatorioDto();
			producao.id = (Long)obj[i++];
			producao.nome = (String)obj[i++];
			producao.tipo = (String)obj[i++];
			producao.subTipo = (String)obj[i++];
			
			if(membro.getId() > 0 || producao.id > 0){
				int index = trabalhos.indexOf(t);
				
				if(membro.getId() > 0 && !trabalhos.get(index).banca.contains(membro))
					trabalhos.get(index).banca.add(membro);
				
				if(producao.id > 0 && !trabalhos.get(index).producoesAssociadas.contains(producao))
					trabalhos.get(index).producoesAssociadas.add(producao);
			}
		}
		
		if(!trabalhos.isEmpty()){
			findFinanciadoresByTrabalho(trabalhos);
			findOrientadoresByProjeto(trabalhos);
		}
		
		return trabalhos;
	}
	
	/**
	 * Retorna os orientadores de {@link TrabalhoConclusao} na foto
	 * 
	 * @param trabalhos
	 * @return
	 */
	public List<TrabalhoConclusaoRelatorioDto> findOrientadoresByProjeto(List<TrabalhoConclusaoRelatorioDto> trabalhos) {
		String hql = 	" SELECT oriTrab.addProducao.id, addDocente.nome " +
						" FROM AddOrientacaoTcc oriTrab " +
						" LEFT JOIN oriTrab.addOrientacao addOrientacao " +
						" LEFT JOIN addOrientacao.addDocente addDocente " +
						" WHERE " + SQLUtil.gerarStringIn("oriTrab.addProducao.id", SucupiraUtil.getIdsObjetos(trabalhos, "id"));
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoRelatorioDto trab = new TrabalhoConclusaoRelatorioDto();
			trab.id = (Long)obj[i++];
			
			int index = trabalhos.indexOf(trab);
			trabalhos.get(index).orientador = (String)obj[i++];
		}
		
		return trabalhos;
	}

	/**
	 * Retornas os {@link Financiador} de um {@link TrabalhoConclusao}
	 * 
	 * @param trabalhos
	 * @return
	 */
	public List<TrabalhoConclusaoRelatorioDto> findFinanciadoresByTrabalho(List<TrabalhoConclusaoRelatorioDto> trabalhos){
		
		String hql = 	" SELECT finTrab.addProducao.id, addFinanciador.id, " +
						" addFinanciador.tipoDocumento, addFinanciador.numeroDocumento, " +
						" addFinanciador.nome, finTrab.qtdMeses " +
						" FROM AddFinanciadorProducao finTrab " +
						" JOIN finTrab.addFinanciador addFinanciador " +
						" WHERE " + SQLUtil.gerarStringIn("finTrab.addProducao.id", SucupiraUtil.getIdsObjetos(trabalhos, "id"));
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoRelatorioDto trab = new TrabalhoConclusaoRelatorioDto();
			trab.id = (Long)obj[i++];
			
			FinanciadorRelatorioDto fin = new FinanciadorRelatorioDto();
			fin.id = (Long)obj[i++];
			fin.tipoDocumento = (String)obj[i++];
			fin.numeroDocumento = (String)obj[i++];
			fin.nome = (String)obj[i++];
			fin.qtdMeses = (long)obj[i++];
			
			int index = trabalhos.indexOf(trab);
			if(!trabalhos.get(index).financiadores.contains(fin))
				trabalhos.get(index).financiadores.add(fin);
		}
		
		return trabalhos;
	}

	/**
	 * Retorna as {@link Producao} de um programa na foto
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<ProducaoRelatorioDto> findProducoes(long idAddPrograma, boolean relevantes) {
						//Dados da produção
		String sql = 	" SELECT addProducao.id_add_producao_intelectual,  addProducao.nm_producao, addProducao.dt_producao, " +
						" addProducao.nm_tipo_producao, addProducao.nm_subtipo_producao, addProducao.in_glosa, " +
						" addProducao.in_trabalho_vinculado, COALESCE(addRelevante.id_add_producao_relevante, 0) as id_add_relevante, " +
						(relevantes ? " addRelevante.nr_ordem as nr_ordem_relevante, " : "") +
						
						//Contexto e Detalhe
						" addContexto.nm_area_concentracao, addContexto.nm_linha_pesquisa, addContexto.nm_projeto, " +
						" addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						" addPrograma.nm_programa, addPrograma.cd_programa, " +
						" COALESCE(addDetalhe.id_add_producao_detalhe, 0), addDetalhe.nm_item_formulario, addDetalhe.vl_item_formulario, addDetalhe.nr_ordem_item, " +
						" COALESCE(idVeiculo.cd_identificador_veiculo, '') as cd_identificador, " +
						
						//Autor
						" COALESCE(addAutor.id_add_autor_producao, 0) as id_autor_producao, addAutor.nr_ordem as nr_ordem_autor, " +
						" addDocente.NM_DOCENTE, addDiscente.NM_DISCENTE, addParticipante.nm_participante_externo, addPosDoc.NM_PESSOA_POS_DOC, addEgresso.NM_PESSOA as nm_egresso, addAutor.NM_AUTOR " +
		
						//Produção e produção relevante
						" FROM ppg_coleta.add_producao_intelectual addProducao " +
						" JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addProducao.id_add_foto_programa_ies " +
						" JOIN ppg_coleta.add_foto_programa addPrograma ON addPrograma.id_add_foto_programa = addProgramaIes.id_add_foto_programa " +
						(relevantes ? "" : " LEFT ")+" JOIN ppg_coleta.add_producao_relevante addRelevante ON addRelevante.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
						
						//Contexto e Detalhamento
						" LEFT JOIN ppg_coleta.add_contexto addContexto ON addProducao.id_add_contexto=addContexto.id_add_contexto " +
						" LEFT JOIN ppg_coleta.add_producao_detalhe addDetalhe ON addProducao.id_add_producao_intelectual=addDetalhe.id_add_producao_intelectual " +
						" LEFT JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON (" +
					 	" veiculo.id_veiculo_publicacao = addDetalhe.id_valor_lista " +
					 	" AND addDetalhe.id_lista = 45 " +
					 	" AND addDetalhe.id_tipo_dado = 7 ) " +
					 	" LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO idVeiculo ON idVeiculo.ID_VEICULO_PUBLICACAO = veiculo.ID_VEICULO_PUBLICACAO " +
					 	 
		
						//Autor discente, docente ou Participante
						" LEFT JOIN ppg_coleta.add_producao_autor addAutor ON addProducao.id_add_producao_intelectual=addAutor.id_add_producao_intelectual " +
						" LEFT JOIN ppg_coleta.add_docente addDocente ON addAutor.id_add_docente=addDocente.ID_ADD_DOCENTE " +
						" LEFT JOIN ppg_coleta.add_discente addDiscente ON addAutor.id_add_discente=addDiscente.ID_ADD_DISCENTE " +
						" LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addAutor.id_add_participante_externo =addParticipante.id_add_participante_externo " +
						" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addAutor.ID_ADD_POS_DOC " +
                        " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addAutor.ID_ADD_EGRESSO " +
		
						" WHERE addProducao.id_tipo_producao     <> :tipo " +
						" AND addProducao.id_add_foto_programa = :idAddPrograma " +
						
						" ORDER BY addProducao.nm_producao, addDetalhe.nr_ordem_item, addAutor.nr_ordem ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<ProducaoRelatorioDto> producoes = new ArrayList<ProducaoRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;

			ProducaoRelatorioDto p = new ProducaoRelatorioDto();
			p.autores = new ArrayList<MembroRelatorioDto>();
			p.itens = new ArrayList<ItemProducaoRelatorioDto>();
			
			p.id = parseLong(obj[i++]);
			p.nome = (String)obj[i++];
			p.dataProducao = (Date)obj[i++];
			p.tipo = (String)obj[i++];
			p.subTipo = (String)obj[i++];
			p.glosa = parseBoolean(obj[i++]);
			p.possuiTrabalhoVinculado = parseLong(obj[i++]) == 1;
			p.relevante = parseLong(obj[i++]) > 0;
			
			if(relevantes)
				p.numeroOrdem = parseLong(obj[i++]);
			
			p.area = (String)obj[i++];
			p.linhaPesquisa = (String)obj[i++];
			p.projetoPesquisa = (String)obj[i++];
			
			p.siglaIes = (String)obj[i++];
			p.nomeIes = (String)obj[i++];
			
			p.nomePrograma = (String)obj[i++];
			p.codigoPrograma = (String)obj[i++];
			
			ItemProducaoRelatorioDto item = new ItemProducaoRelatorioDto();
			item.id = parseLong(obj[i++]);
			
			if(item.id == 0)
				i += 4;
			else{
				item.nome = (String)obj[i++];
				item.valor = (String)obj[i++];
				item.numeroOrdem = parseLong(obj[i++]);
				String issn = parseString(obj[i++]);
				if(!ValidatorUtil.isEmpty(issn))
					item.valor = issn + " / " + item.valor;
			}
			
			MembroRelatorioDto membro = new MembroRelatorioDto();
			membro.id = parseLong(obj[i++]);
			
			if(membro.id > 0){
				membro.numeroOrdem = parseLong(obj[i++]);


                //addDocente.NM_DOCENTE, addDiscente.NM_DISCENTE, addParticipante.nm_participante_externo, addPosDoc.NM_PESSOA_POS_DOC, addAutor.NM_AUTOR

                String nomeDocente = parseString(obj[i++]);
                String nomeDiscente = parseString(obj[i++]);
                String nomeParticipante = parseString(obj[i++]);
                String nomePosDoc = parseString(obj[i++]);
                String nomeEgresso = parseString(obj[i++]);
                String nome = parseString(obj[i++]);

                if(ValidatorUtil.isNotEmpty(nomeDocente)) {
                    membro.nome = nomeDocente;
                    membro.categoria = "Docente";
                } else if(ValidatorUtil.isNotEmpty(nomeDiscente)) {
                    membro.nome = nomeDiscente;
                    membro.categoria = "Discente";
                } else if(ValidatorUtil.isNotEmpty(nomeParticipante)) {
                    membro.nome = nomeParticipante;
                    membro.categoria = "Participante Externo";
                } else if(ValidatorUtil.isNotEmpty(nomePosDoc)) {
                    membro.nome = nomePosDoc;
                    membro.categoria = "Pós-Doc";
                } else if(ValidatorUtil.isNotEmpty(nomeEgresso)) {
                    membro.nome = nomeEgresso;
                    membro.categoria = "Egresso";
                } else {
                    membro.nome = nome;
                    membro.categoria = "Sem categoria";
                }


			}
				
			if(!producoes.contains(p))
				producoes.add(p);
			
			if(item.id > 0 || membro.id > 0){
				
				int index = producoes.indexOf(p);
				
				if(item.id > 0 && !producoes.get(index).itens.contains(item))
					producoes.get(index).itens.add(item);
					
				if(membro.id > 0 && !producoes.get(index).autores.contains(membro))
					producoes.get(index).autores.add(membro);
			}
		}
		
		return producoes;
	}

	public List<ProgramaMinterDinterRelatorioDTO> findMintersDinters(long idAddPrograma) {
		String hql = " SELECT addMinterDinter " +
				" FROM AddMinterDinter addMinterDinter " +
				" WHERE addMinterDinter.addPrograma.id = :idAddPrograma ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);

		List<ProgramaMinterDinterRelatorioDTO> resultado = new ArrayList<>();

		List<AddMinterDinter> lista = q.getResultList();
		for(AddMinterDinter obj : lista) {
			int i = 0;

			ProgramaMinterDinterRelatorioDTO programaMinterDinterRelatorioDTO = new ProgramaMinterDinterRelatorioDTO();
			programaMinterDinterRelatorioDTO.id = obj.getId();
			programaMinterDinterRelatorioDTO.tipoPrograma = obj.getTipoPrograma();
			programaMinterDinterRelatorioDTO.codigoProposta = obj.getCodigoProposta();
			programaMinterDinterRelatorioDTO.inicio = obj.getInicio();
			programaMinterDinterRelatorioDTO.fim = obj.getFim();
			programaMinterDinterRelatorioDTO.numeroVagasPrevisto = obj.getNumeroVagasPrevisto() != null ? obj.getNumeroVagasPrevisto() : 0;
			//programaMinterDinterRelatorioDTO.inicioPrevisto = obj.getInicioPrevisto();
			programaMinterDinterRelatorioDTO.fimPrevisto = obj.getFimPrevisto();
			programaMinterDinterRelatorioDTO.nomeMunicipioExecucao = obj.getNomeMunicipioExecucao();
			programaMinterDinterRelatorioDTO.nmUfExecucao = obj.getNmUfExecucao();
			programaMinterDinterRelatorioDTO.sgUfExecucao = obj.getSgUfExecucao();
			programaMinterDinterRelatorioDTO.nmPessoaCoordPromo = obj.getNmPessoaCoordPromo();
			programaMinterDinterRelatorioDTO.nmTpIdentCoordPromo = obj.getNmTpIdentCoordPromo();
			programaMinterDinterRelatorioDTO.dsIdentCoordPromo = obj.getDsIdentCoordPromo();
			programaMinterDinterRelatorioDTO.planoAcademico = obj.getPlanoAcademico();
			programaMinterDinterRelatorioDTO.infraestrutura = obj.getInfraestrutura();
			programaMinterDinterRelatorioDTO.cronograma = obj.getCronograma();
			programaMinterDinterRelatorioDTO.observacoes = obj.getObservacoes();

			if (!resultado.contains(programaMinterDinterRelatorioDTO))
				resultado.add(programaMinterDinterRelatorioDTO);

			if(ValidatorUtil.isNotEmpty(obj.getInstituicoes())) {
                for (AddMinterDinterInstituicao addMinterDinterInstituicao : obj.getInstituicoes()) {
                    MinterDinterInstituicaoRelatorioDTO minterDinterInstituicaoRelatorioDTO = new MinterDinterInstituicaoRelatorioDTO();
                    minterDinterInstituicaoRelatorioDTO.id = addMinterDinterInstituicao.getId();
                    minterDinterInstituicaoRelatorioDTO.nmInstituicaoReceptora = addMinterDinterInstituicao.getNmInstituicaoReceptora();
                    minterDinterInstituicaoRelatorioDTO.cdInstituicaoReceptora = addMinterDinterInstituicao.getCdInstituicaoReceptora();
                    minterDinterInstituicaoRelatorioDTO.sgInstituicaoReceptora = addMinterDinterInstituicao.getSgInstituicaoReceptora();

                    minterDinterInstituicaoRelatorioDTO.nmPessoaCoordRecep = addMinterDinterInstituicao.getNmPessoaCoordRecep() != null ? addMinterDinterInstituicao.getNmPessoaCoordRecep() : "-" ;
                    minterDinterInstituicaoRelatorioDTO.nmTpIdentCoordRecep = addMinterDinterInstituicao.getNmTpIdentCoordRecep() != null ? addMinterDinterInstituicao.getNmTpIdentCoordRecep() : "-" ;
                    minterDinterInstituicaoRelatorioDTO.dsIdentCoordRecep = addMinterDinterInstituicao.getDsIdentCoordRecep() != null ? addMinterDinterInstituicao.getDsIdentCoordRecep() : "-" ;

                    if (resultado.get(resultado.indexOf(programaMinterDinterRelatorioDTO)).instituicoesReceptoras == null)
                        resultado.get(resultado.indexOf(programaMinterDinterRelatorioDTO)).instituicoesReceptoras = new ArrayList<>();

                    if (!resultado.get(resultado.indexOf(programaMinterDinterRelatorioDTO)).instituicoesReceptoras.contains(minterDinterInstituicaoRelatorioDTO))
                        resultado.get(resultado.indexOf(programaMinterDinterRelatorioDTO)).instituicoesReceptoras.add(minterDinterInstituicaoRelatorioDTO);
                }
            }

		}

		return resultado;
	}

    public void preencherMinterDinterDTO(List<DocenteRelatorioDto> docentes) {
        List<Long> idsAddDocente = new ArrayList<Long>();
        for(DocenteRelatorioDto d : docentes) {
            idsAddDocente.add(d.id);
        }
        List<AddDocenteMinterDinter> associacoes = findByField(AddDocenteMinterDinter.class,"addDocente.id",idsAddDocente);

        if(ValidatorUtil.isNotEmpty(associacoes)) {
            for(DocenteRelatorioDto d : docentes) {

                if( ValidatorUtil.isEmpty(d.getAddDocenteMinterDinters()) ) {
                    d.setAddDocenteMinterDinters(new ArrayList<AddDocenteMinterDinter>());
                }
                for(AddDocenteMinterDinter a : associacoes) {
                    if(a.getAddDocente().getId() == d.id) {
                        d.getAddDocenteMinterDinters().add(a);
                    }
                }

            }
        }
    }

    public void preencherMinterDinter(List<AddDocente> docentes) {
        List<Long> idsAddDocente = new ArrayList<Long>();
        for(AddDocente d : docentes) {
            idsAddDocente.add(d.getId());
        }
        List<AddDocenteMinterDinter> associacoes = findByField(AddDocenteMinterDinter.class,"addDocente.id",idsAddDocente);

        if(ValidatorUtil.isNotEmpty(associacoes)) {
            for(AddDocente d : docentes) {

                if( ValidatorUtil.isEmpty(d.getAddDocenteMinterDinters()) ) {
                    d.setAddDocenteMinterDinters(new ArrayList<AddDocenteMinterDinter>());
                }
                for(AddDocenteMinterDinter a : associacoes) {
                    if(a.getAddDocente().getId() == d.getId()) {
                        d.getAddDocenteMinterDinters().add(a);
                    }
                }

            }
        }
    }





}
