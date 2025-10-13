package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * DAO para a consulta geral de proposta de programa
 * @author Jusabe Samuel
 *
 */
public class ConsultaGeralPropostaProgramaDao extends GenericDao {
	
	/**
	 * Recupera os programas agrupados por IES e Formulário
	 * @param ano
	 * @param idIes
	 * @param idPrograma
	 * @param limite
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public Map<InstituicaoEnsino, Map<FormularioMetadadoPrograma, List<Programa>>> findGeral(int ano, long idIes, long idPrograma, ControladorLimiteConsulta limite) throws IOException, SQLException{
		
		String select =	" SELECT DISTINCT ies.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, " +
						" formulario.id_FORM_METADADOS_PROGRAMA, formulario.NM_FORM_METADADOS_PROGRAMA, formulario.an_base, " +
						" programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.cd_programa_ppg " ;
		
		String sql = 	" FROM ppg_online.FORM_METADADOS_PROGRAMA formulario " +
						" JOIN ppg_online.metadados_programa metadado ON metadado.id_FORM_METADADOS_PROGRAMA = formulario.id_FORM_METADADOS_PROGRAMA " +
						" JOIN ppg_online.detalhe_metadado_programa detalhe ON detalhe.id_metadado_programa = metadado.id_metadados_programa " +
						" JOIN ppg_online.conteudo_metadado conteudo ON conteudo.ID_DETALHE_METADADO = detalhe.ID_DETALHE_METADADO_PROGRAMA " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = conteudo.id_programa " + 
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa = programa.id_programa " +
						" JOIN ppg_gestao.programa_ies_periodo piesper on piesper.ID_PROGRAMA_IES_PERIODO = pies.ID_PROGRAMA_IES_PERIODO " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoaIes on pessoaIes.id_pessoa = ies.id_instituicao_ensino " +
						
						" WHERE piesper.DH_FIM IS NULL " +
						" AND formulario.dh_exclusao IS NULL " +
						" AND metadado.dh_fim IS NULL " +
						" AND detalhe.dh_fim IS NULL " +
						" AND conteudo.dh_fim IS NULL ";
					 
		if(isNotEmpty(ano))
			sql += " AND formulario.an_base = :ano ";
		
		if(isNotEmpty(idIes))
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(isNotEmpty(idPrograma))
			sql += " AND programa.id_programa = :idPrograma ";
					 
		sql += " ORDER BY pessoaIes.nm_pessoa, formulario.an_base, programa.NM_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(limite != null)
			q.setMaxResults(limite.getLimiteMaximoConsulta()+1);
		
		if(isNotEmpty(ano))
			q.setParameter("ano", ano);
		
		if(isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		Map<InstituicaoEnsino, Map<FormularioMetadadoPrograma, List<Programa>>> mapa = new LinkedHashMap<InstituicaoEnsino, Map<FormularioMetadadoPrograma,List<Programa>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			 
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			
			FormularioMetadadoPrograma form = new FormularioMetadadoPrograma();
			form.setId(parseLong(obj[i++]));
			form.setNome(parseString(obj[i++]));
			form.setAnoBase(parseInteger(obj[i++]));
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			
			if(!mapa.containsKey(ies))
				mapa.put(ies, new LinkedHashMap<FormularioMetadadoPrograma, List<Programa>>());
			
			Map<FormularioMetadadoPrograma, List<Programa>> mapaFormularioPrograma = mapa.get(ies);
			if(!mapaFormularioPrograma.containsKey(form))
				mapaFormularioPrograma.put(form, new ArrayList<Programa>());
			
			mapa.get(ies).get(form).add(programa);
		}
		
		limite.setQuantidadeTotalRegistro(lista.size());
		
		return mapa;
	}

} 
