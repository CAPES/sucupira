package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Responsável realizar as consultas que diz respeito aos docentes vinculados às propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaDocenteDao extends GenericDao{

	
	/**
	 * Método que retorna os docentes associados a proposta, podendo ser utilizada na consulta paginada
	 * 
	 * @param idPropostaPrograma
	 * @param paginacao
	 * @return
	 */
	public List<PropostaDocente> findDocentesByPropostaPrograma(long idPropostaPrograma, PaginacaoListagem paginacao){
		
		String select = " SELECT propostaDocente ";
		String hql = " FROM PropostaDocente propostaDocente " +
					 " WHERE propostaDocente.propostaPrograma.id = :idPropostaPrograma "+
					 " ORDER BY propostaDocente.pessoa.nome ";
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("idPropostaPrograma", idPropostaPrograma);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(propostaDocente.id) "+hql);
			count.setParameter("idPropostaPrograma", idPropostaPrograma);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		return q.getResultList();
	}
	
	//conta se o docente já possue proposta criada para o programa que o mesmo atua
	public int countPropostaDocenteByIdentificadorExistente(String numeroIdentificadorRegistrado,
			Long idTipoIdentificadorRegistrado, Long idPrograma) {
		try {
			String hql = " select count(*) " + 
		                 "from ppg_pcn.prop_docente " + 
					     " join ppg_pcn.prop_programa on prop_programa.id_prop_programa = prop_docente.id_prop_programa " + 
		                 " join ppg_gestao.calendario_modalidade_programa on calendario_modalidade_programa.id_programa_modalidade = prop_programa.id_programa_modalidade " + 
					     "	and calendario_modalidade_programa.id_calendario_evento = prop_programa.id_calendario_evento " + 
		                 " join ppg_gestao.calendario_evento on calendario_evento.id_calendario_evento = calendario_modalidade_programa.id_calendario_evento " + 
					     " join corporativo_pre.pessoa on pessoa.id_pessoa = prop_docente.id_pessoa_fisica " + 
		                 " join corporativo_pre.identificador_registrado on identificador_registrado.id_pessoa = pessoa.id_pessoa " + 
					     "	and identificador_registrado.id_tipo_identificador = :idTipoIdentificador " + 
		                 " where sysdate >= calendario_evento.dt_inicio " + 
					     " and (sysdate <= calendario_evento.dt_fim or calendario_evento.dt_fim is null) " + 
		                 " and identificador_registrado.ds_identificador_registrado = :codigoDocumento " + 
					     " and prop_docente.id_categoria_docente = 1" + 
		                 " and prop_programa.ID_PROGRAMA   IN  (SELECT programa_ppg.ID_PROGRAMA " + 
					     "  from ppg_online.docente " + 
		                 "  join ppg_gestao.programa_ppg ON programa_ppg.id_programa = docente.id_programa " + 
					     "  join ppg_online.docente_categoria ON docente_categoria.id_docente = docente.id_docente " + 
		                 "  join corporativo.relacionamento_pessoa ON	relacionamento_pessoa.id_relacionamento = docente.id_relacionamento " +
					     "  join corporativo.papel_pessoa ON papel_pessoa.id_papel_pessoa = relacionamento_pessoa.id_sub_papel " + 
		                 "  join corporativo.pessoa ON pessoa.id_pessoa = papel_pessoa.id_pessoa " + 
					     "  join ppg_online.categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " + 
		                 "  join corporativo.identificador_registrado ON identificador_registrado.id_pessoa = pessoa.id_pessoa AND identificador_registrado.id_tipo_identificador = :idTipoIdentificador " + 
					     "  where docente_categoria.id_categoria_docente = 1 " + 
		                 "  and sysdate >= docente_categoria.dt_inicio " + "  and (sysdate <= docente_categoria.dt_fim " + 
					     "	OR docente_categoria.dt_fim IS NULL) " + 
		                 "  and identificador_registrado.ds_identificador_registrado = :codigoDocumento " + 
					     "  and programa_ppg.ID_PROGRAMA = :idPrograma) "  + 
		                 "  group by identificador_registrado.ds_identificador_registrado, " + 
					     "  prop_docente.id_pessoa_fisica ";

			Query q = getEntityManager().createNativeQuery(hql);
			q.setParameter("idTipoIdentificador", idTipoIdentificadorRegistrado);
			q.setParameter("codigoDocumento", numeroIdentificadorRegistrado);
			q.setParameter("idPrograma", idPrograma);

			int count = Integer.parseInt("" + q.getSingleResult());

			return count;

		} catch (NoResultException nre) {
			return 0;
		}
	}
	
	
	
	//conta se o docente já possue atuacao no programa em que o coordenador quer criar a proposta
		public int countProgramaDocenteByIdentificadorExistente(String numeroIdentificadorRegistrado,
				Long idTipoIdentificadorRegistrado, Long idPrograma) {
			try {
				String hql = " SELECT count(*) "
						+ " from ppg_online.docente "
						+ " join ppg_gestao.programa_ppg ON programa_ppg.id_programa = docente.id_programa "
						+ " join ppg_online.docente_categoria ON docente_categoria.id_docente = docente.id_docente "
						+ " join corporativo.relacionamento_pessoa ON	relacionamento_pessoa.id_relacionamento = docente.id_relacionamento  "
						+ " join corporativo.papel_pessoa ON papel_pessoa.id_papel_pessoa = relacionamento_pessoa.id_sub_papel  "
						+ " join corporativo.pessoa ON pessoa.id_pessoa = papel_pessoa.id_pessoa  "
						+ " join ppg_online.categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente "
						+ " join corporativo.identificador_registrado ON identificador_registrado.id_pessoa = pessoa.id_pessoa AND identificador_registrado.id_tipo_identificador = :idTipoIdentificador   "
						+ "   where docente_categoria.id_categoria_docente = 1  "
						+ "  and sysdate >= docente_categoria.dt_inicio     and (sysdate <= docente_categoria.dt_fim  "
						+ "  	OR docente_categoria.dt_fim IS NULL)  "
						+ "  and identificador_registrado.ds_identificador_registrado = :codigoDocumento   "
						+ "  and programa_ppg.ID_PROGRAMA = :idPrograma	";
				
				
				Query q = getEntityManager().createNativeQuery(hql);
				q.setParameter("idTipoIdentificador", idTipoIdentificadorRegistrado);
				q.setParameter("codigoDocumento", numeroIdentificadorRegistrado);
				q.setParameter("idPrograma", idPrograma);

				int count = Integer.parseInt("" + q.getSingleResult());

				return count;

			} catch (NoResultException nre) {
				return 0;
			}
		}
	
	
	
	@SuppressWarnings("unchecked")
	public List<Long> propostaDocenteByIdentificador(String numeroIdentificadorRegistrado, Long idTipoIdentificadorRegistrado){
		
		String sql = "select prop_programa.id_programa " +
					     "from ppg_pcn.prop_docente " +
					     "join ppg_pcn.prop_programa on prop_programa.id_prop_programa = prop_docente.id_prop_programa " +
					     "join ppg_gestao.calendario_modalidade_programa on calendario_modalidade_programa.id_programa_modalidade = prop_programa.id_programa_modalidade " +
					     "	and calendario_modalidade_programa.id_calendario_evento = prop_programa.id_calendario_evento " +
					     "join ppg_gestao.calendario_evento on calendario_evento.id_calendario_evento = calendario_modalidade_programa.id_calendario_evento " +
					     "join corporativo_pre.pessoa on pessoa.id_pessoa = prop_docente.id_pessoa_fisica " +
					     "join corporativo_pre.identificador_registrado on identificador_registrado.id_pessoa = pessoa.id_pessoa " +
					     "join ppg_pcn.prop_situacao propSituacao  on propSituacao.id_prop_programa = ppg_pcn.prop_programa.id_prop_programa " + 
					     "join ppg_pcn.prop_programa propPrograma ON propSituacao.id_prop_situacao  = propPrograma.id_prop_situacao " + 
					  	 "join ppg_pcn.prop_tp_situacao tipoSituacao ON  propSituacao.id_prop_tp_situacao = tipoSituacao.id_prop_tp_situacao "+
					     "	and identificador_registrado.id_tipo_identificador = :idTipoIdentificador " +
					     "where sysdate >= calendario_evento.dt_inicio " +
					     "  and (sysdate <= calendario_evento.dt_fim or calendario_evento.dt_fim is null) " +
					     "  and identificador_registrado.ds_identificador_registrado = :codigoDocumento " +
					     "	and prop_docente.id_categoria_docente = 1 " +
					     "  and propSituacao.id_prop_tp_situacao not in (6,16,24,35,40,51)";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idTipoIdentificador", idTipoIdentificadorRegistrado);
			q.setParameter("codigoDocumento", numeroIdentificadorRegistrado);
			
			List<Long> propostas = new ArrayList<>();
			List<Object> result = q.getResultList();
			    
			    for (Object obj : result) {	
			    	 if (obj != null) {
			    	        BigDecimal idPrograma = (BigDecimal) obj;
			    	        if (idPrograma != null) {
			    	            propostas.add(idPrograma.longValue());
			    	        }
			    	    }else {
			    	    	propostas.add((long) 0);
			    	    }
			    }
			    
			    return propostas;
			
	}
	
	public List<Long> programaDocenteByIdentificador(String numeroIdentificadorRegistrado, Long idTipoIdentificadorRegistrado){
	
			String sql = "select programa_ppg.id_programa " +
				"from ppg_online.docente " +
				"join ppg_gestao.programa_ppg on programa_ppg.id_programa = docente.id_programa " +
				"join ppg_online.docente_categoria on docente_categoria.id_docente = docente.id_docente " +
				"join corporativo.relacionamento_pessoa on relacionamento_pessoa.id_relacionamento = docente.id_relacionamento " +
				"join corporativo.papel_pessoa on papel_pessoa.id_papel_pessoa = relacionamento_pessoa.id_sub_papel " +
				"join corporativo.pessoa on pessoa.id_pessoa = papel_pessoa.id_pessoa " +
				"join ppg_online.categoria_docente on categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
				"join corporativo.identificador_registrado on identificador_registrado.id_pessoa = pessoa.id_pessoa " +
			    "	and identificador_registrado.id_tipo_identificador = :idTipoIdentificador " +
				"where docente_categoria.id_categoria_docente = 1 " +
				"	and sysdate >= docente_categoria.dt_inicio " +
				"   and (sysdate <= docente_categoria.dt_fim or docente_categoria.dt_fim is null) " +
				"   and identificador_registrado.ds_identificador_registrado = :codigoDocumento " ;
				
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idTipoIdentificador", idTipoIdentificadorRegistrado);
			q.setParameter("codigoDocumento", numeroIdentificadorRegistrado);
			
			
			List<Long> programas = new ArrayList<>();
			List<Object> result = q.getResultList();
			    
			 for (Object obj : result) {	
		    	 if (obj != null) {
		    	        BigDecimal idPrograma = (BigDecimal) obj;
		    	        if (idPrograma != null) {
		    	        	programas.add(idPrograma.longValue());
		    	        }
		    	    }else {
		    	    	programas.add((long) 0);
		    	    }		
		    }
			
			    return programas;
		
	}	
	
	/**
	 * Método que retorna os docentes associados a proposta programa
	 * 
	 * @param idPropostaPrograma
	 * @return
	 */
	public List<PropostaDocente> findDocentesByPropostaPrograma(long idPropostaPrograma){

		String sql = "  select   "+
					 "  prop_docente.id_prop_docente, "+ 
					 "  prop_docente.id_prop_programa, "+
					 "  prop_docente.dh_inicio_vinculo_ies, " +
					 "  prop_docente.id_pessoa_fisica, "+
					 "  pessoa.nm_pessoa, " +
					 "  ir.id_identificador_registrado, "+
					 "  ir.ds_identificador_registrado, "+
					 " 	pessoa_fisica.dt_nascimento, "+ 
					 "  pessoa_fisica.tp_genero, "+
					 " 	pais.id_pais, "+
					 " 	pais.nm_pais, "+
					 " 	pais.nm_nacionalidade, "+
					 " 	prop_docente.id_pessoa_juridica, "+
					 "  pessoa_ies.nm_pessoa AS nm_ies, "+
					 " 	prop_docente.qt_hora_dedicacao_ies, "+
					 " 	prop_docente.qt_hora_dedicacao_programa, "+
					 " 	prop_docente.id_categoria_docente, "+
					 " 	categoria_docente.nm_categoria_docente, "+
					 " 	prop_docente.qt_orientando_iniciacao_cienti, "+
					 " 	prop_docente.qt_orientando_projeto_final, "+
					 " 	prop_docente.qt_orientando_especializacao, "+
					 " 	prop_docente.qt_orientando_mestrado, "+
					 " 	prop_docente.qt_orientando_doutorado, "+
					 " 	prop_docente.qt_orientando_mestrado_prof, "+
					 " 	prop_docente.qt_orientando_doutorado_prof, "+
					 " 	prop_docente.qt_participacao_projeto "+
					 
					 " 	from ppg_pcn.prop_docente prop_docente " +
					 "  join corporativo.pessoa pessoa_ies on pessoa_ies.id_pessoa = prop_docente.id_pessoa_juridica "+
					 "  left join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pessoa_ies.id_pessoa "+
					 " 	join ppg_pcn.prop_programa prop_programa ON prop_programa.id_prop_programa = prop_docente.id_prop_programa "+
					 " 	join ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = prop_docente.id_categoria_docente "+
					 " 	join corporativo_pre.pessoa_fisica pessoa_fisica on pessoa_fisica.id_pessoa_fisica = prop_docente.id_pessoa_fisica "+
					 " 	join corporativo_pre.pessoa pessoa on pessoa.id_pessoa = pessoa_fisica.id_pessoa_fisica "+
					 "  join corporativo_pre.identificador_registrado ir on pessoa.id_pessoa = ir.id_pessoa " +
					 " 	join corporativo.pais pais on pais.id_pais = pessoa.id_pais "+
					 " 	where 1=1 "+
					 " 	AND prop_docente.id_prop_programa = :id_prop_programa " +
					 "  AND ir.id_tipo_identificador IN (" 
					 	+ TipoIdentificadorRegistrado.CPF + "," 
					    + TipoIdentificadorRegistrado.PASSAPORTE + ")" + 
					 "  ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id_prop_programa", idPropostaPrograma);
		
		List<PropostaDocente> docentes = new ArrayList<PropostaDocente>();
		
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;
			
			PropostaDocente docente = new PropostaDocente();
			docente.setId(((BigDecimal)obj[i++]).longValue());
			docente.setPropostaPrograma(new PropostaPrograma());
			docente.getPropostaPrograma().setId(((BigDecimal)obj[i++]).longValue());
			docente.setDtInicioVinculoIes(parseDate(obj[i++]));
			
			PessoaFisicaPre p = new PessoaFisicaPre();
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			
			p.setIdentificador(new IdentificadorRegistradoPre());
			p.getIdentificador().setId(((BigDecimal)obj[i++]).longValue());
			p.getIdentificador().setNumero((String)obj[i++]);
			
			p.setDtNascimento((Date)obj[i++]);
			p.setGenero((String)obj[i++]);
			docente.setPessoa(p);
			
			Pais pais = new Pais();
			pais.setId(((BigDecimal)obj[i++]).longValue());
			pais.setNmPais((String)obj[i++]);
			pais.setNmNacionalidade((String)obj[i++]);
			p.setPais(pais);
			
			docente.setPessoaJuridica(new PessoaJuridica());
			docente.getPessoaJuridica().setId(parseLong(obj[i++]));
			docente.getPessoaJuridica().setNmPessoa(parseString(obj[i++]));
			
			docente.setHorasDedicacaoIes(((BigDecimal)obj[i++]).longValue());
			docente.setHorasDedicacaoPrograma(((BigDecimal)obj[i++]).longValue());
			
			CategoriaDocente categoria = new CategoriaDocente();
			categoria.setId(((BigDecimal)obj[i++]).longValue());
			categoria.setDenominacao((String)obj[i++]);
			
			docente.setCategoria(categoria);
			
			docente.setQtdOrientandoIniciacao(((BigDecimal)obj[i++]).longValue());
			docente.setQtdOrientandoProjetoFinal(((BigDecimal)obj[i++]).longValue());
			docente.setQtdOrientandoEspecializacao(((BigDecimal)obj[i++]).longValue());
			docente.setQtdOrientandoMestrado(((BigDecimal)obj[i++]).longValue());
			docente.setQtdOrientandoDoutorado(((BigDecimal)obj[i++]).longValue());
			docente.setQtdOrientandoMestradoProf(((BigDecimal)obj[i++]).longValue());
			docente.setQtdOrientandoDoutoradoProf(((BigDecimal)obj[i++]).longValue());
			docente.setQtdParticipacaoProjeto(((BigDecimal)obj[i++]).longValue());
			
			docentes.add(docente);
			
		}
		
		return docentes;
	}
	
	/**
	 * Método que carrega as informações do docente da proposta com base na sua chave primária
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public PropostaDocente carregaInformacoesDocente(long idPropostaDocente){
		try{
			String sql = "  select   "+
					 "  prop_docente.id_prop_docente, "+ 
					 "  prop_docente.id_prop_programa, "+
					 "  prop_docente.id_pessoa_fisica, "+
					 "  pessoa.nm_pessoa, " +
					 "  ir.id_identificador_registrado, "+
					 "  ir.ds_identificador_registrado, "+
					 " 	pessoa_fisica.dt_nascimento, "+ 
					 "  pessoa_fisica.tp_genero, "+
					 " 	pais.id_pais, "+
					 " 	pais.nm_pais, "+
					 " 	pais.nm_nacionalidade, "+
					 " 	prop_docente.id_pessoa_juridica, "+
					 "  pessoa_ies.nm_pessoa AS nm_ies, "+
					 " 	prop_docente.qt_hora_dedicacao_ies, "+
					 " 	prop_docente.qt_hora_dedicacao_programa, "+
					 " 	prop_docente.id_categoria_docente, "+
					 " 	categoria_docente.nm_categoria_docente, "+
					 " 	prop_docente.qt_orientando_iniciacao_cienti, "+
					 " 	prop_docente.qt_orientando_projeto_final, "+
					 " 	prop_docente.qt_orientando_especializacao, "+
					 " 	prop_docente.qt_orientando_mestrado, "+
					 " 	prop_docente.qt_orientando_doutorado, "+
					 " 	prop_docente.qt_orientando_mestrado_prof, "+
					 " 	prop_docente.qt_orientando_doutorado_prof, "+
					 " 	prop_docente.qt_participacao_projeto "+
					 
					 " 	from ppg_pcn.prop_docente prop_docente "+
					 "  join corporativo.pessoa pessoa_ies on pessoa_ies.id_pessoa = prop_docente.id_pessoa_juridica "+
					 "  left join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pessoa_ies.id_pessoa "+
					 " 	join ppg_pcn.prop_programa prop_programa ON prop_programa.id_prop_programa = prop_docente.id_prop_programa "+
					 " 	join ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = prop_docente.id_categoria_docente "+
					 " 	join corporativo_pre.pessoa_fisica pessoa_fisica on pessoa_fisica.id_pessoa_fisica = prop_docente.id_pessoa_fisica "+
					 " 	join corporativo_pre.pessoa pessoa on pessoa.id_pessoa = pessoa_fisica.id_pessoa_fisica "+
					 "  join corporativo_pre.identificador_registrado ir on pessoa.id_pessoa = ir.id_pessoa " +
					 " 	join corporativo.pais pais on pais.id_pais = pessoa.id_pais "+
					 " 	where 1=1 "+
					 " 	AND prop_docente.id_prop_docente = :id_prop_docente " +
					 "  AND ir.id_tipo_identificador IN (" 
					 	+ TipoIdentificadorRegistrado.CPF + "," 
					    + TipoIdentificadorRegistrado.PASSAPORTE + ")" + 
					 "  ORDER BY pessoa.nm_pessoa ";
		
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("id_prop_docente", idPropostaDocente);
			q.setMaxResults(1);
			
			
			List<Object[]> result = q.getResultList();
			PropostaDocente docente = new PropostaDocente();
			for(Object[] obj: result){
				int i = 0;
				
				docente.setId(((BigDecimal)obj[i++]).longValue());
				docente.setPropostaPrograma(new PropostaPrograma());
				docente.getPropostaPrograma().setId(((BigDecimal)obj[i++]).longValue());
				
				PessoaFisicaPre p = new PessoaFisicaPre();
				p.setId(((BigDecimal)obj[i++]).longValue());
				p.setNome((String)obj[i++]);
				
				p.setIdentificador(new IdentificadorRegistradoPre());
				p.getIdentificador().setId(((BigDecimal)obj[i++]).longValue());
				p.getIdentificador().setNumero((String)obj[i++]);
				
				p.setDtNascimento((Date)obj[i++]);
				p.setGenero((String)obj[i++]);
				docente.setPessoa(p);
				
				Pais pais = new Pais();
				pais.setId(((BigDecimal)obj[i++]).longValue());
				pais.setNmPais((String)obj[i++]);
				pais.setNmNacionalidade((String)obj[i++]);
				p.setPais(pais);
				
				docente.setPessoaJuridica(new PessoaJuridica());
				docente.getPessoaJuridica().setId(parseLong(obj[i++]));
				docente.getPessoaJuridica().setNmPessoa(parseString(obj[i++]));
				
				docente.setHorasDedicacaoIes(((BigDecimal)obj[i++]).longValue());
				docente.setHorasDedicacaoPrograma(((BigDecimal)obj[i++]).longValue());
				
				CategoriaDocente categoria = new CategoriaDocente();
				categoria.setId(((BigDecimal)obj[i++]).longValue());
				categoria.setDenominacao((String)obj[i++]);
				
				docente.setCategoria(categoria);
				
				docente.setQtdOrientandoIniciacao(((BigDecimal)obj[i++]).longValue());
				docente.setQtdOrientandoProjetoFinal(((BigDecimal)obj[i++]).longValue());
				docente.setQtdOrientandoEspecializacao(((BigDecimal)obj[i++]).longValue());
				docente.setQtdOrientandoMestrado(((BigDecimal)obj[i++]).longValue());
				docente.setQtdOrientandoDoutorado(((BigDecimal)obj[i++]).longValue());
				docente.setQtdOrientandoMestradoProf(((BigDecimal)obj[i++]).longValue());
				docente.setQtdOrientandoDoutoradoProf(((BigDecimal)obj[i++]).longValue());
				docente.setQtdParticipacaoProjeto(((BigDecimal)obj[i++]).longValue());
				break;
			}
			return docente;
		}catch(NoResultException nre){
			return null;
		}
	}
	
	/**
	 * Método que verifica se o docente passado como parâmetro é responsavel por algum projeto 
	 * de pesquisa na proposta
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public boolean isResponsavelProjetoPesquisa(long idPropostaDocente){
		try{
			String hql = "select count(propostaDocenteProjeto.id) from PropostaDocenteProjeto propostaDocenteProjeto "
					+ " where propostaDocenteProjeto.propostaDocente.id = :idPropostaDocente "
					+ " and propostaDocenteProjeto.responsavel = :valor ";
	
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPropostaDocente", idPropostaDocente);
			q.setParameter("valor", Boolean.TRUE);
		
			Long count = (Long) q.getSingleResult();
			return (count > 0); 
		}catch(NoResultException nre){
			return false;
		}
	}
	
	/**
	 * Método que recupera os Docentes de acordo com a proposta pela pessoa
	 * 
	 * @param idsPessoaPre
	 * @param idPropostaExcluir
	 * @return
	 */
	public Map<Long, List<PropostaDocente>> findPropostaDocenteByExcluiProposta (Long idPropostaExcluir) {
		String sql =  "SELECT propDocente.id_pessoa_fisica," +
				"			  propPrograma.NR_SOLICITACAO," +
				"			  propPrograma.AN_SOLICITACAO," +
				"			  pessoaIes.id_pessoa," +
				"			  pessoaIes.nm_pessoa," +
				"			  ies.SG_INSTITUICAO_ENSINO," +
				"			  Coalesce(prog.id_programa, 0)," +
				"			  Coalesce(prog.nm_programa, '')," +
				"			  Coalesce(propPrograma.nm_programa, '')," +
				"			  categ.id_categoria_docente," +
				"			  categ.nm_categoria_docente," +
				"			  propDocente.id_prop_docente," +
				"			  propDocente.qt_hora_dedicacao_ies," +
				"			  propDocente.qt_hora_dedicacao_programa," +
				"			  areaAval.id_area_avaliacao," +
				"			  areaAval.nm_area_avaliacao " +
				"		FROM ppg_pcn.prop_docente propDocente " +
				"			INNER JOIN ppg_pcn.prop_programa propPrograma ON propPrograma.id_prop_programa = propDocente.id_prop_programa " +
				"			INNER JOIN ppg_pcn.prop_programa_ies propIes ON propPrograma.id_prop_programa = propIes.id_prop_programa" +
				"				AND propIes.in_ies_principal = :iesPrincipal" +
				"			INNER JOIN ppg_pcn.prop_situacao propSituacao ON propPrograma.id_prop_situacao = propSituacao.id_prop_situacao " +
				"			INNER JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = propIes.id_instituicao_ensino" +
				"			INNER JOIN corporativo.instituicao_ensino ies ON pessoaIes.id_pessoa = ies.id_instituicao_ensino" +
				"			INNER JOIN ppg_online.categoria_docente categ ON propDocente.id_categoria_docente = categ.id_categoria_docente" +
				"			INNER JOIN corporativo.area_avaliacao areaAval ON propPrograma.id_area_avaliacao = areaAval.id_area_avaliacao" +
				"			LEFT JOIN ppg_gestao.programa_ppg prog ON propPrograma.id_programa = prog.id_programa," +
				"		ppg_pcn.prop_programa proposta" +
				"			JOIN ppg_pcn.prop_docente pDocente ON pDocente.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
				"		WHERE proposta.ID_PROP_PROGRAMA = :propExcluida " +
				"			AND propPrograma.AN_SOLICITACAO = proposta.AN_SOLICITACAO " +
				"			AND propDocente.id_pessoa_fisica = pDocente.ID_PESSOA_FISICA " +
				"			AND propPrograma.id_prop_programa <> proposta.ID_PROP_PROGRAMA" +
				"			AND propSituacao.id_prop_tp_situacao NOT IN "+SQLUtil.gerarStringIn(TipoSituacaoProposta.EM_PREENCHIMENTO,
																								TipoSituacaoProposta.ENVIADA, 
																								TipoSituacaoProposta.RECUSADA_PRO_REITORIA, 
																								TipoSituacaoProposta.RETORNADA_PRO_REITORIA,
																								TipoSituacaoProposta.RECUSADA_CAPES,
																								TipoSituacaoProposta.PROPOSTA_CANCELADA) + 
				"		ORDER BY propDocente.id_pessoa_fisica ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("iesPrincipal", Boolean.TRUE);
		q.setParameter("propExcluida", idPropostaExcluir);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<PropostaDocente>> resultado = new HashMap<Long, List<PropostaDocente>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaDocente propDocente = new PropostaDocente();
			propDocente.inicializaDados();
			propDocente.getPropostaPrograma().inicializaDados();
			
			Long idPessoaPre = ((BigDecimal) obj[i++]).longValue();
			propDocente.getPessoa().setId(idPessoaPre);
			
			propDocente.getPropostaPrograma().setNumero(((BigDecimal) obj[i++]).longValue());
			propDocente.getPropostaPrograma().setAno(((BigDecimal) obj[i++]).longValue());
			propDocente.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			propDocente.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			propDocente.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			
			propDocente.getPropostaPrograma().getPrograma().setId(((BigDecimal) obj[i++]).longValue());
			propDocente.getPropostaPrograma().getPrograma().setNome((String) obj[i++]);
			propDocente.getPropostaPrograma().setNomePrograma((String) obj[i++]);
			
			propDocente.getCategoria().setId(((BigDecimal) obj[i++]).longValue());
			propDocente.getCategoria().setDenominacao((String) obj[i++]);
			
			propDocente.setId(((BigDecimal) obj[i++]).longValue());
			propDocente.setHorasDedicacaoIes(((BigDecimal) obj[i++]).longValue());
			propDocente.setHorasDedicacaoPrograma(((BigDecimal) obj[i++]).longValue());
			
			propDocente.getPropostaPrograma().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			propDocente.getPropostaPrograma().getAreaAvaliacao().setNome((String) obj[i++]);
			
			if (!resultado.containsKey(idPessoaPre))
				resultado.put(idPessoaPre, new ArrayList<PropostaDocente>());
			
			resultado.get(idPessoaPre).add(propDocente);
			
		}
		
		return resultado;
	}
	
	public PropostaDocente findById(long idPropostaDocente) {
		String sql =  "SELECT propDocente.id_prop_docente," +
				"			  propDocente.id_pessoa_fisica, " +
				"			  pessoa.NM_PESSOA, " +
				"			  propPrograma.id_prop_programa, " +
				"			  propPrograma.NR_SOLICITACAO," +
				"			  propPrograma.AN_SOLICITACAO " +
				"		FROM ppg_pcn.prop_docente propDocente " +
				"			JOIN ppg_pcn.prop_programa propPrograma ON propPrograma.id_prop_programa = propDocente.id_prop_programa " +
				" 			join corporativo_pre.pessoa pessoa on pessoa.id_pessoa = propDocente.id_pessoa_fisica "+
				"		WHERE propDocente.id_prop_docente = :idPropostaDocente ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPropostaDocente", idPropostaDocente);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;
			
			PropostaDocente propDocente = new PropostaDocente();
			propDocente.setId(parseLong(obj[i++]));
			propDocente.setPessoa(new PessoaFisicaPre());
			propDocente.getPessoa().setId(parseLong(obj[i++]));
			propDocente.getPessoa().setNome(parseString(obj[i++]));
			propDocente.setPropostaPrograma(new PropostaPrograma(parseLong(obj[i++])));
			propDocente.getPropostaPrograma().setNumero(parseLong(obj[i++]));
			propDocente.getPropostaPrograma().setAno(parseLong(obj[i++]));
			
			return propDocente;
		} catch (NoResultException e) {
			return null;
		}
		
	}
	
	public PropostaDocente findByPropostaProgramaIdentificadorRegistrado(long idPropostaPrograma, long tpIdentificador, String identificador) {
		String sql =  "  SELECT docente.id_prop_docente, " +
					  "			pessoa.id_pessoa," +
					  "			pessoa.NM_PESSOA, " +
					  "			proposta.id_prop_programa, " +
					  "			proposta.NR_SOLICITACAO," +
					  "			proposta.AN_SOLICITACAO " +
					  "  FROM PPG_PCN.PROP_DOCENTE docente" +
					  "		JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = docente.ID_PROP_PROGRAMA" +
					  "		JOIN CORPORATIVO_PRE.PESSOA pessoa ON pessoa.ID_PESSOA = docente.ID_PESSOA_FISICA" +
					  "		JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO identificador ON identificador.ID_PESSOA = pessoa.ID_PESSOA" +
					  "  WHERE proposta.ID_PROP_PROGRAMA = :idPropostaPrograma" +
					  "		AND identificador.ID_TIPO_IDENTIFICADOR = :tpIdentificador" +
					  "		AND identificador.DS_IDENTIFICADOR_REGISTRADO = :identificador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPropostaPrograma", idPropostaPrograma);
		q.setParameter("tpIdentificador", tpIdentificador);
		q.setParameter("identificador", identificador);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;
			
			PropostaDocente propDocente = new PropostaDocente();
			propDocente.setId(parseLong(obj[i++]));
			propDocente.setPessoa(new PessoaFisicaPre());
			propDocente.getPessoa().setId(parseLong(obj[i++]));
			propDocente.getPessoa().setNome(parseString(obj[i++]));
			propDocente.setPropostaPrograma(new PropostaPrograma(parseLong(obj[i++])));
			propDocente.getPropostaPrograma().setNumero(parseLong(obj[i++]));
			propDocente.getPropostaPrograma().setAno(parseLong(obj[i++]));
			
			return propDocente;
		} catch (NoResultException e) {
			return null;
		}
		
	}
	
}