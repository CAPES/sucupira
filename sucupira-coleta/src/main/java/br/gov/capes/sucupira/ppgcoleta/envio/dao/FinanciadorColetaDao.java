package br.gov.capes.sucupira.ppgcoleta.envio.dao;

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
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por realizar as consultas projetadas dos financiadores no envio do coleta.
 * 
 * @author Thalisson Muriel
 *
 */
public class FinanciadorColetaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todos os {@link ProgramaFinanciador}
	 * 
	 * @see FinanciadorHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findByPrograma(long idPrograma){
		String sql = " SELECT programaFinanciador.id_programa_financiador, financiador.id_agencia_fomento, programaFinanciador.id_programa, " +
				" tipoFinanciador.id_tipo_agencia_fomento, tipoFinanciador.nm_tipo_agencia_fomento, financiador.dh_fim, " +
				" COALESCE(programaCapes.id_programa_capes,0), programaCapes.nm_programa_capes, programaCapes.sg_programa_capes, " +
				" COALESCE(progFomentoExt.id_programa_externo,0), progFomentoExt.nm_programa_externo, " +
				" progFomentoExt.sg_programa_externo, progFomentoExt.dh_fim AS dataFim, " +
				" pessoa.tp_pessoa, pessoa.id_pessoa, pessoa.nm_pessoa, " +
				" pessoaJuridica.nm_fantasia_pessoa_juridica, " +
				" COALESCE(pais.id_pais,0), COALESCE(pais.nm_pais,''), " +
				" pessoaFisica.tp_genero, pessoaFisica.dt_nascimento, " +
				" pessoaJuridica.cs_status_juridico, " +
				" COALESCE(classeCnae.id_classe_cnae,0), COALESCE(classeCnae.nm_classe_cnae,''), " +
				" COALESCE(subClasseCnae.id_subclasse_cnae,0), COALESCE(subClasseCnae.nm_subclasse_cnae,''), " +
				" COALESCE(natureza.id_natureza_juridica,0), COALESCE(natureza.nm_natureza_juridica,''), " +
				" COALESCE(tipoNatureza.id_tipo_natureza_juridica,0), COALESCE(tipoNatureza.nm_tipo_natureza_juridica,'') " +
			
				//Agência fomento e Pessoa
				" FROM ppg_online.agencia_fomento_programa programaFinanciador " +
				" JOIN ppg_gestao.agencia_fomento financiador ON programaFinanciador.id_agencia_fomento = financiador.id_agencia_fomento " +
				" JOIN ppg_gestao.tipo_agencia_fomento tipoFinanciador ON financiador.id_tipo_agencia_fomento = tipoFinanciador.id_tipo_agencia_fomento " +
				" JOIN corporativo.papel_pessoa papel ON financiador.id_agencia_fomento = papel.id_papel_pessoa " +
				" JOIN corporativo.pessoa pessoa ON papel.id_pessoa = pessoa.id_pessoa " +
				
				//Pessoa Jurídica/Física
				" LEFT JOIN corporativo.pessoa_juridica pessoaJuridica ON pessoa.id_pessoa = pessoaJuridica.id_pessoa_juridica " +
				" LEFT JOIN corporativo.pessoa_fisica pessoaFisica ON pessoaFisica.id_pessoa_fisica = pessoa.id_pessoa " +
				
				//País, classe e subClasse CNAE
				" LEFT JOIN corporativo.pais pais ON pessoa.id_pais = pais.id_pais " +
				" LEFT JOIN corporativo.cnae_classe classeCnae ON pessoaJuridica.id_classe_cnae = classeCnae.id_classe_cnae " +
				" LEFT JOIN corporativo.cnae_subclasse subClasseCnae ON pessoaJuridica.id_subclasse_cnae = subClasseCnae.id_subclasse_cnae " +
				
				" LEFT JOIN corporativo.natureza_juridica natureza ON pessoaJuridica.id_natureza_juridica = natureza.id_natureza_juridica " +
				" LEFT JOIN corporativo.tipo_natureza_juridica tipoNatureza ON natureza.id_tipo_natureza_juridica = tipoNatureza.id_tipo_natureza_juridica " +
				
				//Programa de fomento
				"LEFT JOIN ppg_gestao.programa_fomento_externo progFomentoExt ON programaFinanciador.id_programa_externo = progFomentoExt.id_programa_externo " +
				"LEFT JOIN corporativo.programa_capes programaCapes ON programaFinanciador.id_programa_capes = programaCapes.id_programa_capes " +
				
				" WHERE programaFinanciador.id_programa = :idPrograma " +
				" AND programaFinanciador.dt_fim IS NULL " +
				" ORDER BY pessoa.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ProgramaFinanciador> financiadores = new ArrayList<ProgramaFinanciador>();
		
		for(Object[] obj : lista){
			
			int j = 0;
			
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setProgramaCapes(new ProgramaCapes());
			pf.setProgramaExterno(new ProgramaFomentoExterno());
			pf.getFinanciador().setTipoAgenciaFomento(new TipoAgenciaFomento());
			
			pf.setId(((BigDecimal)obj[j++]).longValue());
			pf.getFinanciador().setId(((BigDecimal)obj[j++]).longValue());
			pf.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			
			pf.getFinanciador().getTipoAgenciaFomento().setId(((BigDecimal)obj[j++]).longValue());
			pf.getFinanciador().getTipoAgenciaFomento().setNomeTipoAgenciaFomento((String)obj[j++]);

			pf.getFinanciador().setDhFim((Date)obj[j++]);
			
			pf.getProgramaCapes().setId(((BigDecimal)obj[j++]).longValue());
			pf.getProgramaCapes().setNmProgramaCapes((String)obj[j++]);
			pf.getProgramaCapes().setSgProgramaCapes((String)obj[j++]);
			
			pf.getProgramaExterno().setId(((BigDecimal)obj[j++]).longValue());
			pf.getProgramaExterno().setNmProgramaExterno((String)obj[j++]);
			pf.getProgramaExterno().setSgProgramaExterno((String)obj[j++]);
			
			pf.getProgramaExterno().setDataFim((Date)obj[j++]);
			
			Character tpPessoa = (Character)obj[j++];
			if(tpPessoa.equals('F')){
				
				pf.getFinanciador().setPessoaFisica(new PessoaFisica());
				pf.getFinanciador().getPessoaFisica().setPais(new Pais());
				pf.getFinanciador().getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaFisica().setNmPessoa((String)obj[j++]);
				j++; //seria o nome fantasia da pessoa física
				pf.getFinanciador().getPessoaFisica().getPais().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaFisica().getPais().setNmPais((String)obj[j++]);
				
				pf.getFinanciador().getPessoaFisica().setTpGenero((String)obj[j++]);
				pf.getFinanciador().getPessoaFisica().setDtNascimento((Date)obj[j++]);
				
				pf.getFinanciador().setPessoa(new PessoaFisica());
				pf.getFinanciador().getPessoa().setId(pf.getFinanciador().getPessoaFisica().getId());
				
			}else{
				
				pf.getFinanciador().setPessoaJuridica(new PessoaJuridica());
				pf.getFinanciador().getPessoaJuridica().setCnaeClasse(new CNAEClasse());
				pf.getFinanciador().getPessoaJuridica().setCnaeSubClasse(new CNAESubClasse());
				pf.getFinanciador().getPessoaJuridica().setNaturezaJuridica(new NaturezaJuridica());
				pf.getFinanciador().getPessoaJuridica().getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
				pf.getFinanciador().getPessoaJuridica().setPais(new Pais());
				
				pf.getFinanciador().getPessoaJuridica().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaJuridica().setNmPessoa((String)obj[j++]);
				pf.getFinanciador().getPessoaJuridica().setNmFantasiaPessoaJuridica((String)obj[j++]);
				pf.getFinanciador().getPessoaJuridica().getPais().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaJuridica().getPais().setNmPais((String)obj[j++]);
				j++; //seria o sexo da pessoa fisica
				j++; //seria a data de nascimento da pessoa fisica
				pf.getFinanciador().getPessoaJuridica().setCsStatusJuridico((Character)obj[j++]);
				pf.getFinanciador().getPessoaJuridica().getCnaeClasse().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaJuridica().getCnaeClasse().setNmClasseCNAE((String)obj[j++]);
				pf.getFinanciador().getPessoaJuridica().getCnaeSubClasse().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaJuridica().getCnaeSubClasse().setNmSubClasseCNAE((String)obj[j++]);
				pf.getFinanciador().getPessoaJuridica().getNaturezaJuridica().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaJuridica().getNaturezaJuridica().setNmNaturezaJuridica((String)obj[j++]);
				pf.getFinanciador().getPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica().setId(((BigDecimal)obj[j++]).longValue());
				pf.getFinanciador().getPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica().setNmTipoNaturezaJuridica((String)obj[j++]);
				
				pf.getFinanciador().setPessoa(new PessoaJuridica());
				pf.getFinanciador().getPessoa().setId(pf.getFinanciador().getPessoaJuridica().getId());
			}
			
			financiadores.add(pf);
		}
		
		return financiadores;
	}
	
	/**
	 * Responsável por recuperar apenas alguns dados dos {@link ProgramaFinanciador} para 
	 * exibi-los na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaFinanciador> findViewByPrograma(long idPrograma){
		String sql = "SELECT programaFinanciador.id_programa_financiador, programaFinanciador.id_programa, financiador.id_agencia_fomento, " +
				"pessoa.id_pessoa, pessoa.nm_pessoa, COALESCE(programaCapes.id_programa_capes,0), " +
				"programaCapes.nm_programa_capes, COALESCE(progFomentoExt.id_programa_externo,0), " +
				"progFomentoExt.nm_programa_externo " +
				"FROM ppg_online.agencia_fomento_programa programaFinanciador " +
				"JOIN ppg_gestao.agencia_fomento financiador " +
				"	ON programaFinanciador.id_agencia_fomento = financiador.id_agencia_fomento " +
				"JOIN ppg_gestao.tipo_agencia_fomento tipoFinanciador " +
				"	ON financiador.id_tipo_agencia_fomento = tipoFinanciador.id_tipo_agencia_fomento " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON financiador.id_agencia_fomento = papel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"LEFT JOIN ppg_gestao.programa_fomento_externo progFomentoExt " +
				"	ON programaFinanciador.id_programa_externo = progFomentoExt.id_programa_externo " +
				"LEFT JOIN corporativo.programa_capes programaCapes " +
				"	ON programaFinanciador.id_programa_capes = programaCapes.id_programa_capes " +
				"WHERE programaFinanciador.id_programa = :idPrograma AND programaFinanciador.dt_fim IS NULL " +
				"ORDER BY pessoa.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProgramaFinanciador> financiadores = new ArrayList<ProgramaFinanciador>();
		
		for(int i = 0; i < lista.size(); i++){
			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setProgramaCapes(new ProgramaCapes());
			pf.setProgramaExterno(new ProgramaFomentoExterno());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			pf.setId(((BigDecimal)obj[j++]).longValue());
			pf.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			pf.getFinanciador().setId(((BigDecimal)obj[j++]).longValue());
			pf.getFinanciador().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			pf.getFinanciador().getPessoa().setNmPessoa((String)obj[j++]);
			
			pf.getProgramaCapes().setId(((BigDecimal)obj[j++]).longValue());
			
			Object nomeProgramaCapes = obj[j++];
			pf.getProgramaCapes().setNmProgramaCapes(nomeProgramaCapes != null ? (String)nomeProgramaCapes : null);
			
			pf.getProgramaExterno().setId(((BigDecimal)obj[j++]).longValue());
			
			Object nomeProgramaExterno = obj[j++];
			pf.getProgramaExterno().setNmProgramaExterno(nomeProgramaExterno != null ? (String)nomeProgramaExterno : null);
			
			financiadores.add(pf);
		}
		
		return financiadores;
	}
	
	/**
	 * Responsável por recuperar apenas a {@link EnderecoURL} principal das pessoas informadas
	 * 
	 * @see FinanciadorHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, String> findUrlsPrincipaisByPessoa(Collection<Long> idsPessoa){
		String sql = "SELECT url.id_pessoa, url.ds_url " +
				"FROM corporativo.endereco_url url " +
				"WHERE url.IN_PRINCIPAL_FINALIDADE = :inPrincipal " +
				"AND " + SQLUtil.gerarStringIn("url.id_pessoa",idsPessoa);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("inPrincipal", "S");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		for (int i = 0; i < lista.size(); i++) {
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idPessoa = ((BigDecimal)obj[j++]).longValue();
			String url = (String)obj[j++];
			
			if(!mapa.containsKey(idPessoa))
				mapa.put(idPessoa, url);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Financiador} do {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma){
		try {
			String sql = "SELECT COUNT(programaFinanciador.id_programa_financiador) " +
					"FROM ppg_online.agencia_fomento_programa programaFinanciador " +
					"WHERE programaFinanciador.dt_fim IS NULL AND programaFinanciador.id_programa = :idPrograma";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			
			Long qtdFinanciadores = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdFinanciadores;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
