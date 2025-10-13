package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;

/**
 * Classe Dao que centraliza as consultas referentes a Programa Financiador
 * 
 * @author Thiago Adelino
 * 
 */
public class ProgramaFinanciadorDao extends GenericDao{
	
	/**
	 * Método responsável por verficar se existe vínculo com trabalho de conclusão
	 * 
	 * @param idFinanciadorPrograma
	 * @param idPrograma
	 * @return
	 */
	public boolean existeVinculoTrabalhoConclusao(long idFinanciadorPrograma, long idPrograma){
		String hql = " SELECT count(tc.id) " +
					 " FROM TrabalhoConclusaoFinanciador tcf " +
				
					 " JOIN tcf.trabalhoConclusao tc " +
					 " JOIN tcf.programaFinanciador pf " +
					 
					 " JOIN pf.programa p " +
					 
					 " JOIN tc.producao prod " +
					 
					 " WHERE prod.dataExclusao IS NULL " +
					 
					 " AND pf.id = :idFinanciadorPrograma " +
					 " AND p.id = :idPrograma " ;
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idFinanciadorPrograma", idFinanciadorPrograma);
		q.setParameter("idPrograma", idPrograma);
		
		Long result = (Long)q.getSingleResult();
		return result > 0;
	}
	
	/**
	 * Método responsável se existe vínculo de projeto de pesquisa
	 * 
	 * @param idFinanciadorPrograma
	 * @param idPrograma
	 * @return
	 */
	public boolean existeVinculoProjetoPesquisa(long idFinanciadorPrograma, long idPrograma){
		String sql = " SELECT count(projeto.id_projeto_pesquisa) " +
	
					 " FROM ppg_online.projeto_pesquisa projeto " +
	
					 " INNER JOIN ppg_gestao.PROGRAMA_PPG programa " +
					 "	ON (programa.ID_PROGRAMA = projeto.id_programa) " +
					 " INNER JOIN ppg_online.agencia_fomento_projeto financiadorProjeto " +
					 "	ON (financiadorProjeto.id_projeto_pesquisa = projeto.id_projeto_pesquisa) " +
					 " INNER JOIN ppg_online.agencia_fomento_programa programaFinanciador " +
					 "	ON (programaFinanciador.id_programa_financiador = financiadorProjeto.id_programa_financiador) " +
					 
					
					 " WHERE programaFinanciador.id_programa_financiador = :idFinanciadorPrograma " +
					
					 " AND programa.ID_PROGRAMA = :idPrograma " +
					 " AND projeto.dt_fim IS NULL " +
					 " AND financiadorProjeto.dh_fim IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idFinanciadorPrograma", idFinanciadorPrograma);

		BigDecimal result = (BigDecimal)q.getSingleResult();
		if(result != null)
			return result.longValue() > 0;

		return false;
	}
	
	/**
	 * Método que retorna se o registro o programa já possui uma associação com o financiador e 
	 * programa de fomento informado
	 * 
	 * @param idPrograma
	 * @param idFinanciador
	 * @param idFomentoExterno
	 * @param idProgramaCAPES
	 * 
	 * @return
	 */
	public ProgramaFinanciador findByProgramaFinanciadorFomentoExterno(long idPrograma, long idFinanciador, long idFomentoExterno, long idProgramaCAPES){
		String hql = " SELECT pf FROM ProgramaFinanciador pf ";
							
		if(idFomentoExterno > 0)
			hql += " JOIN pf.programaExterno progExterno ";
		
		if(idProgramaCAPES > 0)
			hql += " JOIN pf.programaCapes progCapes ";
		
		hql += " WHERE pf.programa.id = :idPrograma " +
			   " AND pf.financiador.id = :idFinanciador " +
			   " AND pf.dtFim IS NULL ";
		
		if(idFomentoExterno > 0)
			hql += " AND progExterno.id = :idFomentoExterno AND progExterno.dataFim IS NULL ";
		
		if(idProgramaCAPES > 0)
			hql += " AND progCapes.id = :idProgramaCAPES ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idFinanciador", idFinanciador);
		
		if(idFomentoExterno > 0)
			q.setParameter("idFomentoExterno", idFomentoExterno);
		if(idProgramaCAPES > 0)
			q.setParameter("idProgramaCAPES", idProgramaCAPES);
		
		@SuppressWarnings("unchecked")
		List<ProgramaFinanciador> financiadores = q.getResultList();
		if(!ValidatorUtil.isEmpty(financiadores))
			return financiadores.get(0);
	
		return null;
	}
	
	/**
	 * Responsável por recuperar todos os {@link ProgramaFinanciador}
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findByPrograma(long idPrograma){
		String hql = 	" SELECT distinct pf.id, financiador.id, " +
						" programa.id, programa.nome, programa.codigo, " +
						" pessoa.id, pessoa.nmPessoa," +
						" programaCapes.id, programaCapes.nmProgramaCapes, " +
						" programaExterno.id, programaExterno.nmProgramaExterno " +
					
						" FROM ProgramaFinanciador pf " +
						" JOIN pf.financiador financiador " +
						" JOIN financiador.papelPessoa papelPessoa " +
						" JOIN papelPessoa.pessoa pessoa " +
						" JOIN pf.programa programa " +
						" LEFT JOIN pf.programaCapes programaCapes " +
						" LEFT JOIN pf.programaExterno programaExterno " +
						" WHERE programa.id = :idPrograma " +
						" AND (programaCapes.id IS NOT NULL OR programaExterno.id IS NOT NULL) " +
						" AND pf.dtFim IS NULL " +
						" ORDER BY pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);

		List<ProgramaFinanciador> financiadores = new ArrayList<ProgramaFinanciador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId((Long)obj[i++]);
			pf.getFinanciador().setId((Long)obj[i++]);
			pf.getPrograma().setId((Long)obj[i++]);
			pf.getPrograma().setNome((String)obj[i++]);
			pf.getPrograma().setCodigo((String)obj[i++]);
			
			pf.getFinanciador().getPessoa().setId((Long)obj[i++]);
			pf.getFinanciador().getPessoa().setNmPessoa((String)obj[i++]);
			
			if(obj[i] == null)
				i += 2;
			else{
				pf.setProgramaCapes(new ProgramaCapes());
				pf.getProgramaCapes().setId((Long)obj[i++]);
				pf.getProgramaCapes().setNmProgramaCapes((String)obj[i++]);
			}
			
			if(obj[i] == null)
				i += 2;
			else{
				pf.setProgramaExterno(new ProgramaFomentoExterno());
				pf.getProgramaExterno().setId((Long)obj[i++]);
				pf.getProgramaExterno().setNmProgramaExterno((String)obj[i++]);
			}
			
			financiadores.add(pf);
		}
		
		return financiadores;
	}
	
	

	/**
	 * Método que retorna o {@link ProgramaFinanciador} com base no id do programa e do id do 
	 * financiador passados como parâmetro
	 * 
	 * @param idPrograma
	 * @param idFinanciador
	 * @return
	 */
	public List<ProgramaFinanciador> findProgramaFinanciadorByFinanciadorProgramaOtimizado(long idPrograma, String nomeFinanciador, PaginacaoListagem paginacao, Long tipoFinanciador){
		
		StringBuilder hql = new StringBuilder();
		hql.append(" FROM ProgramaFinanciador pf, IdentificadorRegistrado ir " +
				   " LEFT JOIN pf.programaExterno pe" +
				   " LEFT JOIN pf.programaCapes pc " +
				   " JOIN pf.programa prog " +
				   " JOIN pf.financiador f " +
				   " JOIN f.papelPessoa pp " +
				   " JOIN pp.pessoa p " +
				   " WHERE 1 = 1 " +
				   " 	AND ir.pessoa.id = p.id " +
				   " 	AND pf.dtFim IS NULL " +
				   " 	AND (" + SQLUtil.gerarLikeSemAcentos("p.nmPessoa", "'%' || :nomeFinanciador || '%'") + " " +
				   " 	OR  " + SQLUtil.gerarLikeSemAcentos("ir.numeroIdentificadorRegistrado", "'%' || :numDoc || '%'") + " )" +
				   " 	AND ir.tipoIdentificadorRegistrado.id IN (");
		
		// verifica o tipo do financiador
	   if (tipoFinanciador != null && tipoFinanciador > 0){
		   if (tipoFinanciador == Financiador.BUSCA_FISICA){
			   hql.append( TipoIdentificadorRegistrado.CPF 
			   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ");
		   } else if (tipoFinanciador == Financiador.BUSCA_JURIDICA){
			   hql.append( TipoIdentificadorRegistrado.CNPJ 
			   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL + ") ");
		   }
	   } else {
		   hql.append(TipoIdentificadorRegistrado.CNPJ 
		   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL
		   + "," + TipoIdentificadorRegistrado.CPF 
		   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ");
	   }
				 	
		if(!isEmpty(idPrograma))
			hql.append(" AND prog.id = :idPrograma ");
		String documento = nomeFinanciador.replace(".","").replace("-", "").replace("/", "");
		
		hql.append(" ORDER By p.nmPessoa ");
		
		Query q = getEntityManager().createQuery(
				"SELECT pf.id, pe.id, pe.nmProgramaExterno, pc.id, pc.nmProgramaCapes, prog.id, f.id, pp.id, p.id, p.nmPessoa, ir.tipoIdentificadorRegistrado.id, ir.numeroIdentificadorRegistrado " 
				+ hql.toString());

		q.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
		q.setParameter("numDoc", documento);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createQuery("SELECT Count(distinct f.id)  " + hql.toString());
			count.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
			count.setParameter("numDoc", documento);
			if(!isEmpty(idPrograma))
				count.setParameter("idPrograma", idPrograma);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<ProgramaFinanciador> programasFinanciador = new ArrayList<ProgramaFinanciador>();
						
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId((Long)obj[i++]);
			
			Long idProgFomentoExt = (Long)obj[i++];
			String nmProgFomentoExt = (String)obj[i++];
			if(idProgFomentoExt != null) {
				ProgramaFomentoExterno pfe = new ProgramaFomentoExterno();
				pfe.setId(idProgFomentoExt);
				pfe.setNmProgramaExterno(nmProgFomentoExt);
				pf.setProgramaExterno(pfe);
			}else{
				ProgramaFomentoExterno pfe = new ProgramaFomentoExterno();
				pfe.setNmProgramaExterno("");
				pf.setProgramaExterno(pfe);
			}
			
			Long idProgCapes = (Long)obj[i++];
			String nmProgCapes = (String)obj[i++];
			if(idProgCapes!= null) {
				ProgramaCapes pc = new ProgramaCapes();
				pc.setId(idProgCapes);
				pc.setNmProgramaCapes(nmProgCapes);
				pf.setProgramaCapes(pc);
			}else{
				ProgramaCapes pc = new ProgramaCapes();
				pc.setNmProgramaCapes("");
				pf.setProgramaCapes(pc);
			}	
			
			Programa prog = new Programa();
			prog.setId((Long)obj[i++]);
			
			Financiador f = new Financiador();
			f.setId((Long)obj[i++]);
			
			PapelPessoa pp = new PapelPessoa();
			pp.setId((Long)obj[i++]);
			
			Pessoa p = new PessoaJuridica();
			p.setId((Long)obj[i++]);
			p.setNmPessoa((String)obj[i++]);
			
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado((Long)obj[i++]);
			
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			ir.setTipoIdentificadorRegistrado(tir);
			ir.setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			p.setIdentificadorRegistrado(ir);
			pp.setPessoa(p);
			f.setPapelPessoa(pp);
			
			pf.setPrograma(prog);
			pf.setFinanciador(f);
			
			programasFinanciador.add(pf);
		}
		
		return programasFinanciador;
	}
	
	
	/**
	 * Método que retorna o {@link ProgramaFinanciador} com base no id do programa e do id do financiador 
	 * passados como parâmetro
	 * 
	 * @param idPrograma
	 * @param idFinanciador
	 * @return
	 */
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>> findGeralFinanciadores(Long idPrograma, Long idIes, String nomeFinanciador, 
			Date dtInicio, Date dtFim, Long idTipoAgenciaFinanciadora, Character statusJuridico, ControladorLimiteConsulta limite,
			Boolean pessoaFisica, Boolean pessoaJuridica) {
		
		boolean wherePeriodo = (dtInicio != null || dtFim != null ? true : false);
		
		StringBuilder hql = new StringBuilder();
		hql.append(" FROM ProgramaFinanciador pf, IdentificadorRegistrado ir " + (!isEmpty(statusJuridico) ? ", PessoaJuridica pessoaJuridica " : " ") + 
				
				
				
				   " LEFT JOIN pf.programaExterno pe" +
				   " LEFT JOIN pf.programaCapes pc " +
				   " JOIN pf.programa prog " +
				   " JOIN prog.programasInstituicaoEnsino pIes " +
				   " JOIN pIes.instituicaoEnsino ies " +
				   " JOIN pf.financiador f " +
				   " JOIN f.tipoAgenciaFomento tipoAgenciaFomento " +
				   " JOIN f.papelPessoa pp " +
				   " JOIN pp.pessoa p " +				   
				   " LEFT JOIN p.pais pais " +
				   " WHERE 1 = 1 " +
				   "    AND pIes.principal = true " +
				   " 	AND ir.pessoa.id = p.id " +
				   " 	AND pf.dtFim IS NULL " + (!isEmpty(statusJuridico) ? " AND ( p.id = pessoaJuridica.id ) " : " ") +
				   " 	AND ir.tipoIdentificadorRegistrado.id IN ("
				   + TipoIdentificadorRegistrado.CNPJ 
				   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL
				   + "," + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ");
		
		
		if(pessoaFisica){
			hql.append( " AND ir.tipoIdentificadorRegistrado.id IN ("
				   + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ");
		}
		else{
			if(pessoaJuridica){
				hql.append(" AND ir.tipoIdentificadorRegistrado.id IN ("
					   + TipoIdentificadorRegistrado.CNPJ 
					   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") ");
			}
			else{
				hql.append( " 	AND ir.tipoIdentificadorRegistrado.id IN ("
				   + TipoIdentificadorRegistrado.CNPJ 
				   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL
				   + "," + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ");
			}
		}
		
		if(!isEmpty(idPrograma))
			hql.append(" AND prog.id = :idPrograma ");
		
		if(wherePeriodo) {			
			hql.append(" AND ( f.dhInicio between  :inicio and :fim    )   ");
			hql.append(" AND ( f.dhFim is null or  (f.dhFim between  :inicio and :fim)    )     ");
		}
		
		if(!isEmpty(statusJuridico))
			hql.append(" AND pessoaJuridica.csStatusJuridico = :statusJuridico ");
		
		if(!isEmpty(idTipoAgenciaFinanciadora))
			hql.append(" AND tipoAgenciaFomento.id = :idTipoAgenciaFinanciadora ");
		
		if(!isEmpty(idIes))
			hql.append(" AND ies.id = :idIes ");
		
		if(!isEmpty(nomeFinanciador))
			hql.append(" 	AND (" + SQLUtil.gerarLikeSemAcentos("p.nmPessoa", "'%' || :nomeFinanciador || '%'") + " OR  " + SQLUtil.gerarLikeSemAcentos("ir.numeroIdentificadorRegistrado", "'%' || :nomeFinanciador || '%'") + " ) ");
		
		Query q = getEntityManager().createQuery(
				"SELECT pf.id, pe, pc, prog.id, f.id, pp.id, p, ir.tipoIdentificadorRegistrado.id, ir.numeroIdentificadorRegistrado, ies.id, pais.id, pais.nmPais " 
				+ hql.toString());

		if(!isEmpty(nomeFinanciador))		
			q.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
		
		if(wherePeriodo) {
			q.setParameter("inicio", dtInicio, TemporalType.DATE);
			q.setParameter("fim", dtFim, TemporalType.DATE);
		}
		
		if(!isEmpty(statusJuridico))		
			q.setParameter("statusJuridico", statusJuridico);
		
		if(!isEmpty(idTipoAgenciaFinanciadora))		
			q.setParameter("idTipoAgenciaFinanciadora", idTipoAgenciaFinanciadora);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(limite != null){
			
			Query count = getEntityManager().createQuery("SELECT Count(distinct p.id)  " + hql.toString());
			
			if(!isEmpty(nomeFinanciador))			
				count.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
			
			if(wherePeriodo) {
				count.setParameter("inicio", dtInicio, TemporalType.DATE);
				count.setParameter("fim", dtFim, TemporalType.DATE);
			}
			
			if(!isEmpty(statusJuridico))		
				count.setParameter("statusJuridico", statusJuridico);
			
			if(!isEmpty(idTipoAgenciaFinanciadora))		
				count.setParameter("idTipoAgenciaFinanciadora", idTipoAgenciaFinanciadora);

			if(!isEmpty(idPrograma))
				count.setParameter("idPrograma", idPrograma);
			
			if(!isEmpty(idIes))
				count.setParameter("idIes", idIes);
			
			Long quant = ((Long) count.getSingleResult());
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
		}
		
		if(limite != null){
		    q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>>  mapa = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			
			int i = 0;
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId((Long)obj[i++]);
			
			ProgramaFomentoExterno pfe = (ProgramaFomentoExterno)obj[i++];
			pf.setProgramaExterno(pfe);
			
			ProgramaCapes pc = (ProgramaCapes) obj[i++];
			pf.setProgramaCapes(pc);
					
			
			Programa prog = new Programa();
			prog.setId((Long)obj[i++]);
			
			Financiador f = new Financiador();
			f.setId((Long)obj[i++]);
			
			PapelPessoa pp = new PapelPessoa();
			pp.setId((Long)obj[i++]);
			
			Pessoa p = (Pessoa)obj[i++];
			
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado((Long)obj[i++]);
			
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			ir.setTipoIdentificadorRegistrado(tir);
			ir.setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			p.setIdentificadorRegistrado(ir);
			pp.setPessoa(p);
			f.setPapelPessoa(pp);
			
			pf.setPrograma(prog);
			pf.setFinanciador(f);
			
			Long idPessoaIes = (Long)obj[i++];
			Long idProg = pf.getPrograma().getId();
			
			Pais pais = new Pais();
			Long idPais = (Long)obj[i++];
			if(idPais != null){
				pais.setId(idPais);
				pais.setNmPais((String)obj[i++]);
				
				p.setPais(pais);
			}
			
			if(!mapa.containsKey(idPessoaIes))
				mapa.put(idPessoaIes, new LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>());
			
			if(!mapa.get(idPessoaIes).containsKey(idProg))
				mapa.get(idPessoaIes).put(idProg, new ArrayList<ProgramaFinanciador>());
			
			boolean existeProducao = false;
			for(ProgramaFinanciador progF : mapa.get(idPessoaIes).get(idProg)) {
				if(progF.getFinanciador().getId() == pf.getFinanciador().getId()){
					existeProducao = true;
					break;
				}
			}
			
			if(!existeProducao) {
				mapa.get(idPessoaIes).get(idProg).add(pf);
			} 
		}
		
		return mapa;
	}
	
	
	/**
	 * Método que retorna o {@link ProgramaFinanciador} com base no id do programa e do id 
	 * do financiador passados como parâmetro
	 * 
	 * @param idPrograma
	 * @param idFinanciador
	 * @return
	 */
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>> findGeralFinanciadores2(Long idPrograma, Long idIes, String nomeFinanciador, 
			Date dtInicio, Date dtFim, Long idTipoAgenciaFinanciadora, Character statusJuridico, ControladorLimiteConsulta limite,
			Boolean pessoaFisica, Boolean pessoaJuridica) {
		
		boolean wherePeriodo = (dtInicio != null || dtFim != null ? true : false);
		
		String sql = " FROM ppg_online.agencia_fomento_programa pf " + 
				
				   " LEFT JOIN ppg_gestao.programa_fomento_externo pe ON pe.id_programa_externo = pf.id_programa_externo " +
				   " LEFT JOIN corporativo.programa_capes pc ON pc.id_programa_capes = pf.id_programa_capes " +
				   " JOIN ppg_gestao.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = pf.id_programa " +
				   " JOIN ppg_gestao.programa_instituicao_ensino pIes ON pIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
				   " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pIes.ID_INSTITUICAO_ENSINO" +
				   " JOIN ppg_gestao.agencia_fomento f ON f.id_agencia_fomento = pf.id_agencia_fomento" +
				   " JOIN PPG_GESTAO.TIPO_AGENCIA_FOMENTO tipoAgenciaFomento ON tipoAgenciaFomento.ID_TIPO_AGENCIA_FOMENTO = f.id_tipo_agencia_fomento" +
				   " JOIN corporativo.papel_pessoa pp ON pp.id_papel_pessoa = f.id_agencia_fomento " +
				   " JOIN corporativo.pessoa p ON p.id_pessoa = pp.id_pessoa " +
				   " LEFT JOIN corporativo.pessoa_juridica pj ON pj.id_pessoa_juridica = p.id_pessoa " +				   
				   " LEFT JOIN corporativo.pais pais ON pais.id_pais = p.id_pais " +
				   " JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = p.id_pessoa " +
				   " JOIN corporativo.tipo_identificador_registrado tipo ON tipo.id_tipo_identificador = ir.id_tipo_identificador" +
				    " LEFT JOIN corporativo.pessoa pessoaEnsino on (pessoaEnsino.id_pessoa = pIes.ID_INSTITUICAO_ENSINO) "+
				   " WHERE 1 = 1 " +
				   "    AND pIes.IN_IES_PRINCIPAL = 1 " +
				   " 	AND ir.id_pessoa = p.id_pessoa " +
				   " 	AND pf.dt_fim IS NULL " +
				   " 	AND tipo.id_tipo_identificador IN ("
				   + TipoIdentificadorRegistrado.CNPJ 
				   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL
				   + "," + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ";
		
		
		if(pessoaFisica){
			sql += " AND tipo.id_tipo_identificador IN ("
				   + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ";
		}
		else{
			if(pessoaJuridica){
				sql +=" AND tipo.id_tipo_identificador IN ("
					   + TipoIdentificadorRegistrado.CNPJ 
					   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") ";
			}
			else{
				sql += " 	AND tipo.id_tipo_identificador IN ("
				   + TipoIdentificadorRegistrado.CNPJ 
				   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL
				   + "," + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ";
			}
		}
		
		if(!isEmpty(idPrograma))
			sql +=" AND prog.ID_PROGRAMA = :idPrograma ";
		
		if(wherePeriodo) {			
			sql +=" AND ( f.dh_inicio between  :inicio and :fim    )   ";
			sql +=" AND ( f.dh_fim is null or  (f.dh_fim between  :inicio and :fim)    )     ";
		}
		
		if(!isEmpty(statusJuridico))
			sql +=" AND pj.cs_status_juridico = :statusJuridico ";
		
		if(!isEmpty(idTipoAgenciaFinanciadora))
			sql +=" AND tipoAgenciaFomento.ID_TIPO_AGENCIA_FOMENTO = :idTipoAgenciaFinanciadora ";
		
		if(!isEmpty(idIes))
			sql +=" AND ies.id_instituicao_ensino = :idIes ";
		
		if(!isEmpty(nomeFinanciador))
			sql += " 	AND ((" + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", "'%' || :nomeFinanciador || '%'") + ") " +
					" OR  (" + SQLUtil.gerarLikeSemAcentos("ir.ds_identificador_registrado", "'%' || :nomeFinanciador || '%'") + ") " +
					" OR  (" + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeFinanciador || '%'") + ")) "; 
		
		Query q = getEntityManager().createNativeQuery(
				" SELECT pf.id_programa_financiador, pe.id_programa_externo, pe.nm_programa_externo, "+
				" pc.id_programa_capes, pc.nm_programa_capes, "+ 
				" prog.ID_PROGRAMA, f.id_agencia_fomento, pp.id_papel_pessoa, "+
				" p.id_pessoa, p.nm_pessoa, tipo.id_tipo_identificador, tipo.ds_tipo_identificador, "+  
				" ir.ds_identificador_registrado, ies.id_instituicao_ensino, pais.id_pais, pais.nm_pais, "+
				" ies.sg_instituicao_ensino , prog.cd_programa_snpg, pessoaEnsino.NM_PESSOA as nomeIes, prog.NM_PROGRAMA as nomeprograma  "  
				+ sql.toString());

		if(!isEmpty(nomeFinanciador))		
			q.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
		
		if(wherePeriodo) {
			q.setParameter("inicio", dtInicio, TemporalType.DATE);
			q.setParameter("fim", dtFim, TemporalType.DATE);
		}
		
		if(!isEmpty(statusJuridico))		
			q.setParameter("statusJuridico", statusJuridico);
		
		if(!isEmpty(idTipoAgenciaFinanciadora))		
			q.setParameter("idTipoAgenciaFinanciadora", idTipoAgenciaFinanciadora);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(limite != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(distinct pf.id_programa_financiador)  " + sql.toString());
			
			if(!isEmpty(nomeFinanciador))			
				count.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
			
			if(wherePeriodo) {
				count.setParameter("inicio", dtInicio, TemporalType.DATE);
				count.setParameter("fim", dtFim, TemporalType.DATE);
			}
			
			if(!isEmpty(statusJuridico))		
				count.setParameter("statusJuridico", statusJuridico);
			
			if(!isEmpty(idTipoAgenciaFinanciadora))		
				count.setParameter("idTipoAgenciaFinanciadora", idTipoAgenciaFinanciadora);

			if(!isEmpty(idPrograma))
				count.setParameter("idPrograma", idPrograma);
			
			if(!isEmpty(idIes))
				count.setParameter("idIes", idIes);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
		}
		
		if(limite != null){
		    q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>>  mapa = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			
			int i = 0;
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId(((BigDecimal) obj[i++]).longValue());
			
			ProgramaFomentoExterno pfe = new ProgramaFomentoExterno();
			Object idProgramaFomentoExterno = obj[i++];
			Object nmProgramaExterno = obj[i++];
			if(idProgramaFomentoExterno != null){
				pfe.setId(((BigDecimal)idProgramaFomentoExterno).longValue());
				pfe.setNmProgramaExterno((String)nmProgramaExterno);
				pf.setProgramaExterno(pfe);
			}
			
			ProgramaCapes pc = new ProgramaCapes();
			Object idProgramaCapes = obj[i++];
			Object nmProgramaCapes = obj[i++];
			if(idProgramaCapes != null){
				pc.setId(((BigDecimal)idProgramaCapes).longValue());
				pc.setNmProgramaCapes((String)nmProgramaCapes);
				pf.setProgramaCapes(pc);
			}
					
			Programa prog = new Programa();
			prog.inicializarVariaveis();
			prog.setId(((BigDecimal) obj[i++]).longValue());
			
			Financiador f = new Financiador();
			f.setId(((BigDecimal) obj[i++]).longValue());
			
			PapelPessoa pp = new PapelPessoa();
			pp.setId(((BigDecimal) obj[i++]).longValue());
			
			Pessoa p = new Pessoa() {
			};
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setNmPessoa((String)obj[i++]);
			
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			tir.setId(((BigDecimal) obj[i++]).longValue());
			tir.setDsTipoIdentificador((String)obj[i++]);
			
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			ir.setTipoIdentificadorRegistrado(tir);
			ir.setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			p.setIdentificadorRegistrado(ir);
			pp.setPessoa(p);
			f.setPapelPessoa(pp);
			
			pf.setPrograma(prog);
			pf.setFinanciador(f);
			
			Long idPessoaIes = (((BigDecimal) obj[i++]).longValue());
			Long idProg = pf.getPrograma().getId();
			
			Pais pais = new Pais();
			Long idPais = (((BigDecimal) obj[i++]).longValue());
			if(idPais != null){
				pais.setId(idPais);
				pais.setNmPais((String)obj[i++]);
				
				p.setPais(pais);
			}
			
			String sgInstituicao = (String) obj[i++];
			String codPrograma = (String) obj[i++];
			String nomeIes = (String) obj[i++];
			String nomePrograma = (String) obj[i++];
			
			prog.setCodigoSNPG(codPrograma);
			prog.getIesPrincipal().setSgInstituicaoEnsino(sgInstituicao);
			prog.setNomeIes(nomeIes);
			prog.setNome(nomePrograma);
			
			
			pf.setPrograma(prog);
			pf.setFinanciador(f);
			
			
			if(!mapa.containsKey(idPessoaIes))
				mapa.put(idPessoaIes, new LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>());
			
			if(!mapa.get(idPessoaIes).containsKey(idProg))
				mapa.get(idPessoaIes).put(idProg, new ArrayList<ProgramaFinanciador>());
			
			boolean existeProducao = false;
			for(ProgramaFinanciador progF : mapa.get(idPessoaIes).get(idProg)) {
				if(progF.getFinanciador().getId() == pf.getFinanciador().getId()){
					existeProducao = true;
					break;
				}
			}
			
			if(!existeProducao) {
				mapa.get(idPessoaIes).get(idProg).add(pf);
			} 
		}
		
		return mapa;
	}
	
	
	/**
	 * Retorna os programas fomento de cada financiador
	 * 
	 * @param programaFinanciadores
	 * @param programa
	 * @return
	 */
	public Map<Long, List<ProgramaFinanciador>> findProgramasFomento(List<ProgramaFinanciador> programaFinanciadores, Programa programa){
		List<Long> idsFinanciador = new ArrayList<Long>();
		for (ProgramaFinanciador pf : programaFinanciadores){
			if (!idsFinanciador.contains(pf.getFinanciador().getId()))
				idsFinanciador.add(pf.getFinanciador().getId());
		}
		
		Map<Long, List<ProgramaFinanciador>> mapa = new HashMap<Long, List<ProgramaFinanciador>>();
		
		// Programa Fomento Externo
		String hql =" SELECT distinct pfe, pf.financiador " +
					" FROM ProgramaFinanciador pf " +
					" JOIN pf.programaExterno pfe " +
					" WHERE pf.programa = :programa " +
					" AND " + SQLUtil.gerarStringIn("pf.financiador.id", idsFinanciador);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("programa", programa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> programasFomentoExterno = q.getResultList();
		
		// Programa Fomento Capes
		hql = 	" SELECT distinct pc, pf.financiador " +
				" FROM ProgramaFinanciador pf " +
				" JOIN pf.programaCapes pc " +
				" WHERE pf.programa = :programa " +
				" AND pf.dtFim IS NULL " +
				" AND " + SQLUtil.gerarStringIn("pf.financiador.id", idsFinanciador);
		
		q = getEntityManager().createQuery(hql);
		q.setParameter("programa", programa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> programasCapes = q.getResultList();
		
		for (Object[] obj : programasFomentoExterno){
			ProgramaFomentoExterno pfe = (ProgramaFomentoExterno) obj[0];
			Financiador fin = (Financiador) obj[1];
			List<ProgramaFinanciador> listaPfe = new ArrayList<ProgramaFinanciador>();
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setProgramaExterno(pfe);
			if (mapa.containsKey(fin.getId()))
				listaPfe = mapa.get(fin.getId());
			listaPfe.add(pf);
			mapa.put(fin.getId(), listaPfe);
		}
		
		for (Object[] obj : programasCapes){
			ProgramaCapes pc = (ProgramaCapes) obj[0];
			Financiador fin = (Financiador) obj[1];
			List<ProgramaFinanciador> listaPc = new ArrayList<ProgramaFinanciador>();
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setProgramaCapes(pc);
			if (mapa.containsKey(fin.getId()))
				listaPc = mapa.get(fin.getId());
			listaPc.add(pf);
			mapa.put(fin.getId(), listaPc);
		}
		
		return mapa;
		
	}

	/**
	 * Retorna os {@link ProgramaFinanciador} baseado no financiador e no programa
	 * 
	 * @param idFinanciador
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findProjetadoByFinanciadorPrograma(long idFinanciador, long idPrograma){
		
		String hql = 	" SELECT DISTINCT pf.id, COALESCE(pfe.id, 0), COALESCE(pfe.nmProgramaExterno, 'Não informado.'), " +
						" COALESCE(pfe.sgProgramaExterno, ''), COALESCE(pc.id, 0), COALESCE(pc.nmProgramaCapes, 'Não informado.'), " +
						" COALESCE(pc.sgProgramaCapes, ''), pf.dtInicio " +
						
						" FROM ProgramaFinanciador pf " +
						" LEFT JOIN pf.programaCapes pc " +
						" LEFT JOIN pf.programaExterno pfe " +
						" WHERE pf.financiador. id = :idFinanciador " +
						" AND pf.dtFim IS NULL " +
						" AND pf.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFinanciador", idFinanciador);
		q.setParameter("idPrograma", idPrograma);
	
		List<ProgramaFinanciador> fomentos = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId((Long)obj[i++]);
			
			pf.setProgramaExterno(new ProgramaFomentoExterno());
			pf.getProgramaExterno().setId((Long)obj[i++]);
			pf.getProgramaExterno().setNmProgramaExterno((String)obj[i++]);
			pf.getProgramaExterno().setSgProgramaExterno((String)obj[i++]);

			pf.setProgramaCapes(new ProgramaCapes());
			pf.getProgramaCapes().setId((Long)obj[i++]);
			pf.getProgramaCapes().setNmProgramaCapes((String)obj[i++]);
			pf.getProgramaCapes().setSgProgramaCapes((String)obj[i++]);
			
			pf.setDtInicio((Date)obj[i++]);
			
			fomentos.add(pf);
		}
		
		return fomentos;
	}

	/**
	 * Retorna o {@link ProgramaFinanciador} baseado no programa e no financiador
	 * 
	 * @param idFinanciador
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findByFinanciadorPrograma(long idFinanciador, long idPrograma){
		
		String hql = 	" SELECT DISTINCT pf " +
						" FROM ProgramaFinanciador pf " +
						" WHERE pf.financiador. id = :idFinanciador " +
						" AND pf.dtFim IS NULL " +
						" AND pf.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFinanciador", idFinanciador);
		q.setParameter("idPrograma", idPrograma);
	
		@SuppressWarnings("unchecked")
		List<ProgramaFinanciador> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Responsável por recuperar todos os {@link ProgramaFinanciador} dado um programa e periodo de vigencia
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		String hql = 	" SELECT distinct pf.id, " +
						" pf.dtInicio, pf.dtFim, financiador.id, " +
						" programa.id, programa.nome, programa.codigo, " +
						" pessoa.id, pessoa.nmPessoa," +
						" programaCapes.id, programaCapes.nmProgramaCapes, " +
						" programaExterno.id, programaExterno.nmProgramaExterno ";
					
		String from = " FROM ProgramaFinanciador pf " +
						" JOIN pf.financiador financiador " +
						" JOIN financiador.papelPessoa papelPessoa " +
						" JOIN papelPessoa.pessoa pessoa " +
						" JOIN pf.programa programa " +
						" LEFT JOIN pf.programaCapes programaCapes " +
						" LEFT JOIN pf.programaExterno programaExterno " +
						" WHERE programa.id = :idPrograma " +
						" AND (programaCapes.id IS NOT NULL OR programaExterno.id IS NOT NULL) " +
						" AND ((TRUNC(pf.dtInicio) <= :data AND ( pf.dtFim IS NULL OR TRUNC(pf.dtFim) >= :data ))" +
						"	OR TRUNC(pf.dtInicio) > :data)";
		
		from += " ORDER BY pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql+from);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("data", data, TemporalType.DATE);

		if (paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(distinct pf.id) "+from);
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("data", data, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<ProgramaFinanciador> financiadores = new ArrayList<ProgramaFinanciador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId((Long)obj[i++]);
			pf.setDtInicio(parseDate(obj[i++]));
			pf.setDtFim(parseDate(obj[i++]));
			pf.getFinanciador().setId((Long)obj[i++]);
			pf.getPrograma().setId((Long)obj[i++]);
			pf.getPrograma().setNome((String)obj[i++]);
			pf.getPrograma().setCodigo((String)obj[i++]);
			
			pf.getFinanciador().getPessoa().setId((Long)obj[i++]);
			pf.getFinanciador().getPessoa().setNmPessoa((String)obj[i++]);
			
			if(obj[i] == null)
				i += 2;
			else{
				pf.setProgramaCapes(new ProgramaCapes());
				pf.getProgramaCapes().setId((Long)obj[i++]);
				pf.getProgramaCapes().setNmProgramaCapes((String)obj[i++]);
			}
			
			if(obj[i] == null)
				i += 2;
			else{
				pf.setProgramaExterno(new ProgramaFomentoExterno());
				pf.getProgramaExterno().setId((Long)obj[i++]);
				pf.getProgramaExterno().setNmProgramaExterno((String)obj[i++]);
			}
			
			financiadores.add(pf);
		}
		
		return financiadores;
	}
	
	public ProgramaFinanciador findByFinanciador(long idFinanciador, long idPrograma){
		
		String hql = 	" SELECT DISTINCT pf " +
						" FROM ProgramaFinanciador pf " +
						" WHERE pf.financiador. id = :idFinanciador " +
						" AND pf.dtFim IS NULL " +
						" AND pf.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFinanciador", idFinanciador);
		q.setParameter("idPrograma", idPrograma);
		q.setMaxResults(1);
	
		return (ProgramaFinanciador) q.getSingleResult();
	}
}
