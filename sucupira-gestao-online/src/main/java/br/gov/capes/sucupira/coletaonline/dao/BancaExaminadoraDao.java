package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * 
 * DAO responsável por realizar consultas referentes à banca examinadora
 * 
 * @author Thiago Adelino
 *
 */
public class BancaExaminadoraDao extends GenericDao {
	
	public List<BancaExaminadora> findByTrabalhoConclusao(long idTrabalhoConclusao){
		
		String sql = 	" SELECT DISTINCT banca.id_banca_examinadora, banca.id_trabalho_conclusao, banca.id_programa, " +
						" banca.id_rel_membro, tipopapel.id_tipo_papel, tipopapel.ds_tipo_papel," +
						" pessoa.nm_pessoa, " +
						" banca.id_docente, banca.id_participante_ppg_ies, " +
						" banca.id_discente, grau.id_grau_academico, grau.nm_grau_academico " +
						
						" FROM ppg_online.banca_examinadora banca " +
						" JOIN corporativo.relacionamento_pessoa rel ON rel.id_relacionamento = banca.id_rel_membro " +
						" JOIN corporativo.papel_pessoa subpapel ON subpapel.id_papel_pessoa = rel.id_sub_papel " +
						" JOIN corporativo.tipo_papel_pessoa tipopapel ON tipopapel.id_tipo_papel = subpapel.id_tipo_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = subpapel.id_pessoa " +
						
						" LEFT JOIN ppg_online.discente discente ON discente.id_discente = banca.id_discente " +
						" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
						
						" WHERE banca.id_trabalho_conclusao = :idTrabalhoConclusao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);
		
		List<BancaExaminadora> membros = new ArrayList<BancaExaminadora>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			BancaExaminadora b = new BancaExaminadora();
			b.init();
			
			b.setId(((BigDecimal)obj[i++]).longValue());
			b.setTrabalhoConclusao(new TrabalhoConclusao());
			b.getTrabalhoConclusao().setId(((BigDecimal)obj[i++]).longValue());
			b.setPrograma(new Programa(((BigDecimal)obj[i++]).longValue()));
			b.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			b.getRelacionamentoPessoa().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[i++]).longValue());
			b.getRelacionamentoPessoa().getSubPapel().getTipoPapel().setDescricao((String)obj[i++]);
			b.getPessoa().setNmPessoa((String)obj[i++]);
			
			BigDecimal idDocente = (BigDecimal)obj[i++];
			if(idDocente != null)
				b.setDocente(new Docente(idDocente.longValue()));
			
			BigDecimal idParticipante = (BigDecimal)obj[i++];
			if(idParticipante != null)
				b.setPartExterno(new ParticipanteProgramaIes(idParticipante.longValue()));
			
			BigDecimal idDiscente = (BigDecimal)obj[i++];
			if(idDiscente != null){
				b.setDiscente(new Discente(idDiscente.longValue()));
				b.getDiscente().setGrauAcademico(new GrauAcademico());
				b.getDiscente().getGrauAcademico().setId(((BigDecimal)obj[i++]).longValue());
				b.getDiscente().getGrauAcademico().setNome((String)obj[i++]);
			}
			
			membros.add(b);
		}
		
		return membros;
	}
	
	/**
	 * Retorna o quantitativo de membros
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public long findQtdParticipacaoByCategoriaPrograma(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, long idEgresso) {
		String hql = 	" SELECT COUNT(DISTINCT membro.id) " +
						" FROM BancaExaminadora membro " +
						" WHERE 1=1 ";
		
		if(idDiscente > 0)
			hql += " AND membro.discente.id = :idDiscente ";
		if(idDocente > 0)
			hql += " AND membro.docente.id = :idDocente ";
		if(idParticipanteExterno > 0)
			hql += " AND membro.partExterno.id = :idParticipanteExterno ";
		if(idPosDoc > 0)
			hql += " AND membro.posDoc.id = :idPosDoc ";
		if (idEgresso > 0)
			hql += " AND membro.egresso.id = :idEgresso ";
				
		Query q = getEntityManager().createQuery(hql);
		
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idParticipanteExterno > 0)
			q.setParameter("idParticipanteExterno", idParticipanteExterno);
		if(idPosDoc > 0)
			q.setParameter("idPosDoc", idPosDoc);
		if(idEgresso > 0)
			q.setParameter("idEgresso", idEgresso);
		
		return parseLong(q.getSingleResult());
	}
	
	/**
	 * Retorna o quantitativo de membros posterior a data informada
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public long findQtdParticipacaoByCategoriaProgramaDataVerificacao(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, Date dataVerificacao) {
		String hql = 	" SELECT COUNT(DISTINCT banca.ID_BANCA_EXAMINADORA) " +
						" FROM PPG_ONLINE.BANCA_EXAMINADORA banca" +
						"	JOIN PPG_ONLINE.PRODUCAO producao ON producao.ID_PRODUCAO_INTELECTUAL = banca.ID_TRABALHO_CONCLUSAO" +
						" WHERE 1=1 ";
		
		if(idDiscente > 0)
			hql += " AND banca.ID_DISCENTE = :idDiscente ";
		if(idDocente > 0)
			hql += " AND banca.ID_DOCENTE = :idDocente ";
		if(idParticipanteExterno > 0)
			hql += " AND banca.ID_PARTICIPANTE_PPG_IES = :idParticipanteExterno ";
		if (idPosDoc > 0)
		    hql += " AND banca.ID_POS_DOC = :idPosDoc ";
		if(isNotEmpty(dataVerificacao))
			hql += " AND producao.DT_PRODUCAO > :dataVerificacao ";
		
		Query q = getEntityManager().createNativeQuery(hql);
		
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idParticipanteExterno > 0)
			q.setParameter("idParticipanteExterno", idParticipanteExterno);
		if (idPosDoc > 0)
		    q.setParameter("idPosDoc", idPosDoc);
		if(isNotEmpty(dataVerificacao))
			q.setParameter("dataVerificacao", dataVerificacao);
		
		return parseLong(q.getSingleResult());
	}
	
	/**
	 * Método que retorna um mapa populado com o quantitativo de participações em BancaExaminador 
	 * do docente, em um programa que não seja o que foi passado como parâmetro
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public Map<Long, Integer> findQuantidadeParticipacoesBanca(long idPessoa, long idPrograma, int ano){
		
		StringBuilder sql = new StringBuilder();
		
		sql.append(" SELECT COUNT(distinct be.id_banca_examinadora), programa.id_programa " +
						" FROM ppg_gestao.programa_ppg programa " +
						" JOIN ppg_online.producao producao ON producao.id_programa = programa.id_programa " +
						" JOIN ppg_online.trabalho_conclusao tc ON tc.id_trabalho_conclusao = producao.id_producao_intelectual " +
						" JOIN ppg_online.banca_examinadora be ON be.id_trabalho_conclusao = tc.id_trabalho_conclusao " +
						" JOIN corporativo.relacionamento_pessoa rp ON rp.id_relacionamento = be.id_rel_membro " +
						" JOIN ppg_online.docente d ON d.id_relacionamento = rp.id_relacionamento " +
						" JOIN ppg_online.docente_categoria dc ON dc.id_docente = d.id_docente " +
						" JOIN corporativo.papel_pessoa sp ON sp.id_papel_pessoa = rp.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sp.id_pessoa " +
						" where sp.id_pessoa = :idPessoa " +
						" AND producao.dh_exclusao IS NULL " +
						" AND EXTRACT(YEAR FROM producao.dh_cadastro) = :ano " +
						" AND programa.id_programa <> :idprograma ");
						
		if(ano > 0){
			sql.append(" AND EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " +
					" AND ( " +
					"	dc.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM dc.dt_fim) >= :ano " +
					" ) ");
		}
						
		sql.append(" GROUP BY programa.id_programa ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("ano", ano);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idprograma", idPrograma);
		
		Map<Long, Integer> mapa = new HashMap<Long, Integer>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> results = q.getResultList();
		for(Object[] obj: results){
			int i = 0;
			Integer quant = ((BigDecimal)obj[i++]).intValue();
			Long idProg = ((BigDecimal)obj[i++]).longValue();
			mapa.put(idProg, quant);
		}
		return mapa;
	}
	
	/**
	 * Retorna os membros de projeto de pesquisa que possuem o discente, docente ou participante externo
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public List<BancaExaminadora> findByCategoriaPrograma(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc) throws DAOException{
		String hql = 	" SELECT membro " +
						" FROM BancaExaminadora membro " +
						" WHERE 1=1 ";
		
		if(idDiscente > 0)
			hql += " AND membro.discente.id = :idDiscente ";
		if(idDocente > 0)
			hql += " AND membro.docente.id = :idDocente ";
		if(idParticipanteExterno > 0)
			hql += " AND membro.partExterno.id = :idParticipanteExterno ";
		if(idPosDoc > 0)
			hql += " AND membro.posDoc.id = :idPosDoc ";
				
		Query q = getEntityManager().createQuery(hql);
		
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idParticipanteExterno > 0)
			q.setParameter("idParticipanteExterno", idParticipanteExterno);
		if(idPosDoc > 0)
			q.setParameter("idPosDoc", idPosDoc);
		
		@SuppressWarnings("unchecked")
		List<BancaExaminadora> membros = q.getResultList();
		
		return membros;
	}
	
	/**
	 * Retorna os membros da banca examinadora de um trabalho de conclusão
	 * @param idTrabalho
	 * @return
	 */
	public Map<RelacionamentoPessoa, BancaExaminadora> findMapRelacionamentoByTrabalhoConclusao(long idTrabalho){
		
		String hql = 	" SELECT membro.id, membro.relacionamentoPessoa.id, membro.trabalhoConclusao.id " +
						" FROM BancaExaminadora membro " +
						" WHERE membro.trabalhoConclusao.id = :idTrabalho ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTrabalho", idTrabalho);
		
		Map<RelacionamentoPessoa, BancaExaminadora> membros = new HashMap<RelacionamentoPessoa, BancaExaminadora>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			BancaExaminadora banca = new BancaExaminadora();
			banca.setId(parseLong(obj[0]));
			banca.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[1])));
			banca.setTrabalhoConclusao(new TrabalhoConclusao(parseLong(obj[2])));
			
			membros.put(banca.getRelacionamentoPessoa(), banca);
		}
		
		return membros;
	}
	
	public List<BancaExaminadora> findBancaTrabalhoConclusaoVisualizacaoPortalPublico(long idTrabalhoConclusao){
		
		String sql = "SELECT DISTINCT banca.id_banca_examinadora, banca.id_trabalho_conclusao, " + 
				" banca.id_programa, banca.id_rel_membro, tipopapel.id_tipo_papel, " + 
				" tipopapel.ds_tipo_papel, pessoa.nm_pessoa, " + 
				" banca.id_participante_ppg_ies, " + 
				" banca.id_docente, " + 
				" banca.ID_EGRESSO, " + 
				" banca.ID_DISCENTE, " + 
				" egresso.ID_DISCENTE AS idDiscenteEgresso, " + 
				" grauEgresso.ID_GRAU_ACADEMICO AS idGrauEgresso, " + 
				" grauEgresso.NM_GRAU_ACADEMICO AS grauEgresso, " + 
				" grau.id_grau_academico, grau.nm_grau_academico, " + 
				" categoria.ID_CATEGORIA_DOCENTE, categoria.NM_CATEGORIA_DOCENTE " +
						
				" FROM ppg_online.banca_examinadora banca " +
				" JOIN PPG_ONLINE.TRABALHO_CONCLUSAO trabalho ON trabalho.ID_TRABALHO_CONCLUSAO = banca.ID_TRABALHO_CONCLUSAO " + 
				" JOIN ppg_online.producao producao ON trabalho.id_trabalho_conclusao = producao.id_producao_intelectual " +
				" JOIN corporativo.relacionamento_pessoa rel ON rel.id_relacionamento = banca.id_rel_membro " +
				" JOIN corporativo.papel_pessoa subpapel ON subpapel.id_papel_pessoa = rel.id_sub_papel " +
				" JOIN corporativo.tipo_papel_pessoa tipopapel ON tipopapel.id_tipo_papel = subpapel.id_tipo_papel " +
				" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = subpapel.id_pessoa " +
				
				" LEFT JOIN PPG_ONLINE.DOCENTE docente ON docente.ID_DOCENTE = banca.ID_DOCENTE " + 
				" LEFT JOIN PPG_ONLINE.DOCENTE_CATEGORIA docenteCategoria ON docenteCategoria.ID_DOCENTE = docente.ID_DOCENTE " + 
				" AND ((producao.DT_PRODUCAO >= docenteCategoria.DT_INICIO AND  producao.DT_PRODUCAO <= docenteCategoria.DT_FIM) " + 
				" OR (producao.DT_PRODUCAO >= docenteCategoria.DT_INICIO AND  docenteCategoria.DT_FIM  is null)) " + 
				" LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = docenteCategoria.ID_CATEGORIA_DOCENTE " + 
				" LEFT JOIN PPG_ONLINE.EGRESSO egresso ON egresso.ID_EGRESSO = banca.ID_EGRESSO " + 
				" LEFT JOIN PPG_ONLINE.DISCENTE dis ON dis.id_discente = egresso.id_discente " + 
				" LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grauEgresso ON grauEgresso.id_grau_academico = dis.id_grau_academico " + 
				" LEFT JOIN ppg_online.discente discente ON discente.ID_DISCENTE = banca.ID_DISCENTE " + 
				" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " + 
				
				" WHERE banca.id_trabalho_conclusao = :idTrabalhoConclusao ";
						
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);
		
		List<BancaExaminadora> membros = new ArrayList<BancaExaminadora>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			BancaExaminadora b = new BancaExaminadora();
			b.init();
			
			b.setId(parseLong(obj[i++]));
			b.setTrabalhoConclusao(new TrabalhoConclusao());
			b.getTrabalhoConclusao().setId(parseLong(obj[i++]));
			b.setPrograma(new Programa(parseLong(obj[i++])));
			b.getRelacionamentoPessoa().setId(parseLong(obj[i++]));
			b.getRelacionamentoPessoa().getSubPapel().getTipoPapel().setId(parseLong(obj[i++]));
			b.getRelacionamentoPessoa().getSubPapel().getTipoPapel().setDescricao((String)obj[i++]);
			b.getPessoa().setNmPessoa((String)obj[i++]);
			
			b.setPartExterno(new ParticipanteProgramaIes(parseLong(obj[i++])));
			b.setDocente(new Docente(parseLong(obj[i++])));
			b.setEgresso(new Egresso(parseLong(obj[i++])));
			b.setDiscente(new Discente(parseLong(obj[i++])));

			b.getEgresso().setDiscente(new Discente(parseLong(obj[i++])));
			b.getEgresso().getDiscente().setGrauAcademico(new GrauAcademico());
			b.getEgresso().getDiscente().getGrauAcademico().setId(parseLong(obj[i++]));
			b.getEgresso().getDiscente().getGrauAcademico().setNome((String)obj[i++]);	
			
			b.getDiscente().setGrauAcademico(new GrauAcademico());
			b.getDiscente().getGrauAcademico().setId(parseLong(obj[i++]));
			b.getDiscente().getGrauAcademico().setNome(parseString(obj[i++]));
			
			DocenteRelacionamentoCategoria categoria = new DocenteRelacionamentoCategoria();

			b.getDocente().setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
			categoria.setCategoriaDocente(new CategoriaDocente(parseLong(obj[i++])));
			categoria.getCategoriaDocente().setDenominacao(parseString(obj[i++]));	
			b.getDocente().getCategorias().add(categoria);
					
			membros.add(b);
		}
		
		return membros;
	}
	
	public List<Date> findQtdParticipacaoByParticipanteExterno(long idParticipanteExterno) {
		String sql = 	" SELECT producao.DT_PRODUCAO " +
						" FROM PPG_ONLINE.BANCA_EXAMINADORA banca" +
						" JOIN PPG_ONLINE.PRODUCAO producao ON producao.ID_PRODUCAO_INTELECTUAL = banca.ID_TRABALHO_CONCLUSAO" +
						" WHERE 1=1 " +
						" AND banca.ID_PARTICIPANTE_PPG_IES = :idParticipanteExterno";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idParticipanteExterno", idParticipanteExterno);
		
		List<Date> datasProducao = new ArrayList<>();

		@SuppressWarnings("unchecked")
		List<Date> lista = q.getResultList();
		for(Date obj : lista){
			Producao producao = new Producao();
			producao.setDataProducao(parseDate(obj));
			
			datasProducao.add(producao.getDataProducao());
		}
		
		return datasProducao;
	}
	
}
