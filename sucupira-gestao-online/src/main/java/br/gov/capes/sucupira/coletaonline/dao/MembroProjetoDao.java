package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por realizar as consultas referentes a membro de projeto
 * 
 * @author Jusabe Samuel
 *
 */
public class MembroProjetoDao extends GenericDao{

	/**
	 * Responsável por recuperar os {@link MembroProjeto}
	 * 
	 * @param idProjeto
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	public List<MembroProjeto> findMembros(long idProjeto, int ano) throws DAOException{
		HashMap<Long, List<MembroProjeto>> mapa = findMembros(Arrays.asList(idProjeto), ano);
		return mapa.containsKey(idProjeto) ? mapa.get(idProjeto) : new ArrayList<MembroProjeto>();
	}
	
	/**
	 * Responsável por recuperar os {@link MembroProjeto}
	 * 
	 * @param idProjeto
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	public HashMap<Long, List<MembroProjeto>> findMembros(List<Long> idsProjeto, int ano) throws DAOException{
		
		String sql = 	" SELECT DISTINCT membro.ID_PROJETO_PESQUISA, " +
						" membro.ID_MEMBRO_PROJETO, membro.TP_RESPONSABILIDADE_MEMBRO, " +
						" membro.DT_INICIO, membro.DT_FIM, membro.id_programa, " +
						" rel.ID_RELACIONAMENTO, rel.ID_TIPO_RELACIONAMENTO, " +
						" sub.ID_PAPEL_PESSOA, tpPapel.ID_TIPO_PAPEL, tpPapel.DS_TIPO_PAPEL, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, " +
						
						" COALESCE(membro.id_docente, 0) as id_docente, COALESCE(membro.ID_PARTICIPANTE_PPG_IES, 0) as id_participante, " +
						" COALESCE(membro.id_discente, 0) as id_discente, grau.id_grau_academico, grau.nm_grau_academico, " +
						" COALESCE(membro.id_egresso, 0) as id_egresso, graue.id_grau_academico as idGrauEgresso, graue.nm_grau_academico as nomeGrauEgresso," +
						" COALESCE(membro.ID_POS_DOC, 0) as id_posdoc " +

						
						" FROM ppg_online.membro_projeto membro " +
						" JOIN ppg_online.projeto_pesquisa projeto ON projeto.ID_PROJETO_PESQUISA = membro.ID_PROJETO_PESQUISA " +
						" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = membro.ID_RELACIONAMENTO " +
						" JOIN corporativo.papel_pessoa sub ON sub.id_papel_pessoa = rel.id_sub_papel " +
						" JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpPapel ON tpPapel.ID_TIPO_PAPEL = sub.ID_TIPO_PAPEL " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub.id_pessoa " +
						
						//Caso seja discente, trazer o nível
						" LEFT JOIN ppg_online.discente discente ON discente.id_discente = membro.id_discente " +
						" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +

                        " LEFT JOIN PPG_ONLINE.EGRESSO egresso on egresso.id_egresso = membro.id_egresso " +
                        " LEFT JOIN PPG_ONLINE.DISCENTE degresso ON degresso.ID_DISCENTE = egresso.ID_DISCENTE " + 
                        " LEFT JOIN corporativo.grau_academico graue ON graue.id_grau_academico = degresso.id_grau_academico " +
						
						" WHERE " + SQLUtil.gerarStringIn("projeto.ID_PROJETO_PESQUISA", idsProjeto);
						 	
		if(ano > 0)
			sql += 	" AND EXTRACT(YEAR FROM membro.DT_INICIO) <= :ano " +
					" AND ( " +
					"   membro.dt_fim IS NULL " +
					"   OR EXTRACT(YEAR FROM membro.DT_FIM) >= :ano " +
					" ) ";
				
		sql += " ORDER BY pessoa.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(ano > 0)
			q.setParameter("ano", ano);
		
		HashMap<Long, List<MembroProjeto>> membros = new HashMap<Long, List<MembroProjeto>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idProjetoPesquisa = ((BigDecimal)obj[i++]).longValue();
			if(!membros.containsKey(idProjetoPesquisa))
				membros.put(idProjetoPesquisa, new ArrayList<MembroProjeto>());
			
			MembroProjeto m = new MembroProjeto();
			m.setId(((BigDecimal)obj[i++]).longValue());
			m.setResponsavelProjeto(((BigDecimal)obj[i++]).longValue() == 1);
			m.setDataInicio((Date)obj[i++]);
			m.setDataFim((Date)obj[i++]);
			m.setPrograma(new Programa(((BigDecimal)obj[i++]).longValue()));

			m.setProjeto(new ProjetoPesquisa(idProjetoPesquisa));
			
			m.setRelacionamento(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().setSubPapel(new PapelPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[i++]);
			
			m.setPessoa(new PessoaFisica(((BigDecimal)obj[i++]).longValue()));
			m.getPessoa().setNmPessoa((String)obj[i++]);
			
			m.setDocente(new Docente(((BigDecimal)obj[i++]).longValue()));
			m.setPartExterno(new ParticipanteProgramaIes(((BigDecimal)obj[i++]).longValue()));
			
			m.setDiscente(new Discente(((BigDecimal)obj[i++]).longValue()));
			m.getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			m.getDiscente().getGrauAcademico().setNome((String)obj[i++]);

			m.setEgresso( new Egresso(((BigDecimal)obj[i++]).longValue()));
			m.getEgresso().setDiscente(new Discente());
			m.getEgresso().getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			m.getEgresso().getDiscente().getGrauAcademico().setNome((String)obj[i++]);
			
			m.setPosDoc(new PosDoc(((BigDecimal)obj[i++]).longValue()));	
			
			membros.get(idProjetoPesquisa).add(m);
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
		return findQtdParticipacaoByCategoriaPrograma(idDiscente, idDocente, idParticipanteExterno, idPosDoc, idEgresso, null);
	}
	
	/**
	 * Retorna o quantitativo de membros posterior a data informada
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public long findQtdParticipacaoByCategoriaPrograma(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, long idEgresso, Date dataVerificacao) {
		String hql = 	" SELECT COUNT(DISTINCT membro.id) " +
						" FROM MembroProjeto membro " +
						" WHERE 1=1 ";
		
		if(idDiscente > 0)
			hql += " AND membro.discente.id = :idDiscente ";
		if(idDocente > 0)
			hql += " AND membro.docente.id = :idDocente ";
		if(idParticipanteExterno > 0)
			hql += " AND membro.partExterno.id = :idParticipanteExterno ";
		if (idPosDoc > 0)
		    hql += " AND membro.posDoc.id = :idPosDoc ";
		if (idEgresso > 0)
			hql += " AND membro.egresso.id = :idEgresso ";
		if(isNotEmpty(dataVerificacao))
			hql += " AND (membro.dataFim IS NULL OR membro.dataInicio > :dataVerificacao OR membro.dataFim > :dataVerificacao)";
				
		Query q = getEntityManager().createQuery(hql);
		
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idParticipanteExterno > 0)
			q.setParameter("idParticipanteExterno", idParticipanteExterno);
		if (idPosDoc > 0)
		    q.setParameter("idPosDoc", idPosDoc);
		if (idEgresso > 0)
			q.setParameter("idEgresso", idEgresso);
		if(isNotEmpty(dataVerificacao))
			q.setParameter("dataVerificacao", dataVerificacao);
		
		return parseLong(q.getSingleResult());
	}
	
	/**
	 * Retorna os membros de projeto de pesquisa que possuem o discente, docente ou participante externo
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public List<MembroProjeto> findByCategoriaPrograma(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, long idEgresso) throws DAOException{
		String hql = 	" SELECT membro " +
						" FROM MembroProjeto membro " +
						" WHERE 1=1 ";
		
		if(idDiscente > 0)
			hql += " AND membro.discente.id = :idDiscente ";
		if(idDocente > 0)
			hql += " AND membro.docente.id = :idDocente ";
		if(idParticipanteExterno > 0)
			hql += " AND membro.partExterno.id = :idParticipanteExterno ";
		if(idPosDoc > 0)
			hql += " AND membro.posDoc.id = :idPosDoc ";
		if(idEgresso > 0)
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
		
		@SuppressWarnings("unchecked")
		List<MembroProjeto> membros = q.getResultList();
		
		return membros;
	}
	
	/**
	 * Retorna os membros de um projeto de pesquisa
	 * @param idProjeto
	 * @return
	 * @throws DAOException
	 */
	public List<MembroProjeto> findByProjeto(long idProjeto) throws DAOException{
		
		String hql = 	" SELECT DISTINCT membro.id " +
						" FROM MembroProjeto membro " +
						" JOIN membro.projeto projeto " +
						" WHERE projeto.id = :idProjeto ";
				
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProjeto", idProjeto);	
		
		List<MembroProjeto> membros = new ArrayList<MembroProjeto>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		for(Long obj : lista){			
			
			MembroProjeto membro = new MembroProjeto();
			
			membro.setProjeto(new ProjetoPesquisa(idProjeto));			
			membro.setId(obj);			
			membros.add(membro);
			
		}
		
		return membros;
	}
	
	private List<MembroProjeto> findByProgramaCategorias(long idDocente, long idDiscente, long idposDoc, long idParticipanteExterno, long idPrograma) {

		
		
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT DISTINCT membro ").append(" FROM MembroProjeto membro ").append(" JOIN membro.projeto projeto ");
		
		sb.append(" WHERE projeto.programa.id = :idPrograma ");
		
		if(idDocente > 0) {
			sb.append(" AND membro.docente.id = :idcategoria ");
		}else if(idDiscente > 0) {
			sb.append(" AND membro.discente.id = :idcategoria ");
		}else if(idposDoc > 0) {
			sb.append(" AND membro.posDoc.id = :idcategoria ");
		}else if(idParticipanteExterno > 0) {
			sb.append(" AND membro.partExterno.id = :idcategoria");
		}
		
		Query q = getEntityManager().createQuery(sb.toString());
		q.setParameter("idPrograma", idPrograma);
		
		if(idDocente > 0) {
			q.setParameter("idcategoria", idDocente);
		}else if(idDiscente > 0) {
			q.setParameter("idcategoria", idDiscente);
		}else if(idposDoc > 0) {
			q.setParameter("idcategoria", idposDoc);
		}else if(idParticipanteExterno > 0) {
			q.setParameter("idcategoria", idParticipanteExterno);
		}
		
		
		return q.getResultList();
	}
	
	public  List<MembroProjeto> findByProgramaDocente(long idDocente, long idPrograma) {
		return findByProgramaCategorias(idDocente, 0, 0, 0, idPrograma);
	}
	
	public  List<MembroProjeto> findByProgramaDiscente(long idDiscente, long idPrograma) {
		return findByProgramaCategorias(0, idDiscente, 0, 0, idPrograma);
	}
	
	public  List<MembroProjeto> findByProgramaPosDoc(long idposDoc, long idPrograma) {
		return findByProgramaCategorias(0, 0, idposDoc, 0, idPrograma);
	}
	
	public  List<MembroProjeto> findByProgramaParticipanteExterno(long idParticipanteExterno, long idPrograma) {
		return findByProgramaCategorias(0, 0, 0, idParticipanteExterno, idPrograma);
	}
	
	public List<MembroProjeto> findMembrosVisualizacaoPortalPublico(long idProjeto, int ano) throws DAOException{
		
		String sql = 	" SELECT DISTINCT membro.ID_PROJETO_PESQUISA, " +
						" membro.ID_MEMBRO_PROJETO, membro.TP_RESPONSABILIDADE_MEMBRO, " +
						" membro.DT_INICIO, membro.DT_FIM, membro.id_programa, " +
						" rel.ID_RELACIONAMENTO, rel.ID_TIPO_RELACIONAMENTO, " +
						" sub.ID_PAPEL_PESSOA, tpPapel.ID_TIPO_PAPEL, tpPapel.DS_TIPO_PAPEL, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, " +
						
						" COALESCE(membro.id_docente, 0) as id_docente, docenteCategoria.ID_DOCENTE_CATEGORIA, categoria.ID_CATEGORIA_DOCENTE, categoria.NM_CATEGORIA_DOCENTE, " +
						" COALESCE(membro.ID_PARTICIPANTE_PPG_IES, 0) as id_participante, " +
						" COALESCE(membro.id_discente, 0) as id_discente, grau.id_grau_academico, grau.nm_grau_academico, " +
						" COALESCE(membro.id_egresso, 0) as id_egresso, egresso.ID_DISCENTE as idDiscenteEgresso, " +
						"  grauEgresso.ID_GRAU_ACADEMICO grauEgresso, grauEgresso.NM_GRAU_ACADEMICO as grauAcademicoEgresso, " +
						" COALESCE(membro.ID_POS_DOC, 0) as id_posdoc " +

						" FROM ppg_online.membro_projeto membro " +
						" JOIN ppg_online.projeto_pesquisa projeto ON projeto.ID_PROJETO_PESQUISA = membro.ID_PROJETO_PESQUISA " +
						" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = membro.ID_RELACIONAMENTO " +
						" JOIN corporativo.papel_pessoa sub ON sub.id_papel_pessoa = rel.id_sub_papel " +
						" JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpPapel ON tpPapel.ID_TIPO_PAPEL = sub.ID_TIPO_PAPEL " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub.id_pessoa " +

						" LEFT JOIN ppg_online.discente discente ON discente.id_discente = membro.id_discente " +
						" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +

                        " LEFT JOIN PPG_ONLINE.EGRESSO egresso on egresso.id_egresso = membro.id_egresso " +
                        " LEFT JOIN ppg_online.discente dis ON dis.id_discente = egresso.id_discente " + 
                        " LEFT JOIN corporativo.grau_academico grauEgresso ON grauEgresso.id_grau_academico = dis.id_grau_academico " +
                        
                        " LEFT JOIN PPG_ONLINE.DOCENTE docente ON docente.ID_DOCENTE= membro.ID_DOCENTE " + 
                        " AND docente.ID_PROGRAMA = projeto.ID_PROGRAMA " +
                        " LEFT JOIN PPG_ONLINE.DOCENTE_CATEGORIA docenteCategoria ON docenteCategoria.ID_DOCENTE = docente.ID_DOCENTE " + 
                        
                        " AND (  " + 
                        " ((membro.DT_INICIO >= docenteCategoria.DT_INICIO AND (membro.DT_INICIO <= docenteCategoria.DT_FIM OR docenteCategoria.DT_FIM is null))   " + 
                        " OR (membro.DT_INICIO <= docenteCategoria.DT_INICIO AND (membro.DT_FIM >= docenteCategoria.DT_INICIO OR membro.DT_FIM is null))  " + 
                        " OR (membro.DT_FIM >= docenteCategoria.DT_INICIO AND (membro.DT_FIM <= docenteCategoria.DT_FIM OR docenteCategoria.DT_FIM is null))  " + 
                        " OR (membro.DT_INICIO <= docenteCategoria.DT_INICIO AND (membro.DT_FIM is null AND docenteCategoria.DT_FIM is null))   " + 
                        " )) " +

                        " LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = docenteCategoria.ID_CATEGORIA_DOCENTE " +
						
						" WHERE " + SQLUtil.gerarStringIn("projeto.ID_PROJETO_PESQUISA", idProjeto);
						 	
		if(ano > 0) {
			sql += 	" AND EXTRACT(YEAR FROM membro.DT_INICIO) <= :ano " +
					" AND ( " +
					"   membro.dt_fim IS NULL " +
					"   OR EXTRACT(YEAR FROM membro.DT_FIM) >= :ano " +
					" ) ";
		}
				
		sql += " ORDER BY pessoa.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(ano > 0)
			q.setParameter("ano", ano);
		
		List<MembroProjeto> membros = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			MembroProjeto m = new MembroProjeto();
			m.setProjeto(new ProjetoPesquisa(parseLong(obj[i++])));
			m.setId(((BigDecimal)obj[i++]).longValue());
			m.setResponsavelProjeto(((BigDecimal)obj[i++]).longValue() == 1);
			m.setDataInicio((Date)obj[i++]);
			m.setDataFim((Date)obj[i++]);
			m.setPrograma(new Programa(((BigDecimal)obj[i++]).longValue()));
			
			m.setRelacionamento(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().setSubPapel(new PapelPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(((BigDecimal)obj[i++]).longValue()));
			m.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[i++]);
			
			m.setPessoa(new PessoaFisica(((BigDecimal)obj[i++]).longValue()));
			m.getPessoa().setNmPessoa((String)obj[i++]);
			
			m.setDocente(new Docente(((BigDecimal)obj[i++]).longValue()));
			m.getDocente().setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
			
			DocenteRelacionamentoCategoria categoria = new DocenteRelacionamentoCategoria();
			categoria.setId(parseLong(obj[i++]));
			categoria.setCategoriaDocente(new CategoriaDocente(parseLong(obj[i++])));
			categoria.getCategoriaDocente().setDenominacao(parseString(obj[i++]));	
			m.getDocente().getCategorias().add(categoria);
				
			m.setPartExterno(new ParticipanteProgramaIes(((BigDecimal)obj[i++]).longValue()));
			
			m.setDiscente(new Discente(((BigDecimal)obj[i++]).longValue()));
			m.getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			m.getDiscente().getGrauAcademico().setNome((String)obj[i++]);

			m.setEgresso( new Egresso(((BigDecimal)obj[i++]).longValue()));
			m.getEgresso().setDiscente(new Discente(parseLong(obj[i++])));
			m.getEgresso().getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			m.getEgresso().getDiscente().getGrauAcademico().setNome(parseString(obj[i++]));
			
			m.setPosDoc(new PosDoc(((BigDecimal)obj[i++]).longValue()));	
		
			if(membros.contains(m) && m.getDocente().getId() > 0) {
				membros.get(membros.indexOf(m)).getDocente().getCategorias().add(categoria);
				
			} else {
				membros.add(m);
			}
		}
		
		return membros;
	}
}
