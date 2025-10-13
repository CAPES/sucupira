package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;

/**
 * DAO responsável por realizar consultas referentes à consulta geral do docente
 * 
 * @author Jusabe Samuel
 *
 */	
public class ConsultaGeralDocenteDao extends ConsultaGeralDao {

		/**
		 * Responsável por realizar a consulta geral do docente
		 * 
		 * @param idInstituicaoEnsino
		 * @param idPrograma
		 * @param idCategoriaDocente
		 * @param dataInicial
		 * @param dataFinal
		 * @param nomeDocente
		 * @param cpf 
		 * @return
		 */
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>> consultaGeral(	long idInstituicaoEnsino, long idPrograma, 
																												long idCategoriaDocente, long idAreaAvaliacao,
																												Date dataInicial, Date dataFinal, 
																												String nomeDocente, String bolsaProdutividade, 
																												ControladorLimiteConsulta limite,
																												Boolean statusVinculo, String cpfDocente){

			
		String select = " SELECT DISTINCT pessoa_instituicao.id_pessoa AS id_pessoa_ies, programa.ID_PROGRAMA, " +
						" pessoa_instituicao.nm_pessoa, programa.NM_PROGRAMA, " +
						" drc.id_docente_categoria, docente.id_docente, categoria_docente.nm_categoria_docente, " +
						" p.id_pessoa, p.nm_pessoa AS nome_pessoa, programa.CD_PROGRAMA_SNPG, instituicao.sg_instituicao_ensino, drc.DT_INICIO, drc.DT_FIM ";
		
		String sql = 	" FROM ppg_online.docente docente " +
						" JOIN (select max(dc.id_docente_categoria) as id_docente_categoria, dc.id_docente " + 
						"         from ppg_online.docente_categoria dc " + 
						"        where dc.dt_inicio = (select max(dc2.dt_inicio) from ppg_online.docente_categoria dc2 WHERE dc2.id_docente = dc.id_docente) " + 
						"        group by dc.id_docente) max_dc on (max_dc.id_docente = docente.id_docente) " +
						" JOIN ppg_online.docente_categoria drc on (drc.id_docente_categoria = max_dc.id_docente_categoria and drc.id_docente = docente.id_docente) " +
						" JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = drc.id_categoria_docente " +

						" JOIN corporativo.relacionamento_pessoa rp ON rp.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.papel_pessoa pp ON pp.id_papel_pessoa = rp.id_sub_papel " +
						" JOIN corporativo.pessoa p ON p.id_pessoa = pp.id_pessoa " +
						
						//Instituicao Ensino e Programa
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = docente.id_programa_instituicao_ensino " +
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = pies.ID_PROGRAMA " +
						" JOIN corporativo.area_conhecimento ac ON ac.id_area_conhecimento = programa.ID_AREA_CONHECIMENTO_ATUAL " +
						" JOIN corporativo.area_avaliacao av ON av.id_area_avaliacao = ac.id_area_avaliacao " + 
						" JOIN corporativo.instituicao_ensino instituicao ON instituicao.id_instituicao_ensino = pies.ID_INSTITUICAO_ENSINO " +
						" JOIN corporativo.pessoa pessoa_instituicao ON pessoa_instituicao.id_pessoa = instituicao.id_instituicao_ensino " +
						
						//Bolsa de Produtividade
						" LEFT JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = p.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +

						"WHERE 1=1 ";



		if (statusVinculo)
			sql +=" AND (drc.dt_fim IS NULL OR drc.dt_fim IS NOT NULL) ";
		else
			sql +=" AND (drc.dt_fim IS NULL) ";


		if(!isEmpty(idInstituicaoEnsino)) {
			sql += (" AND instituicao.id_instituicao_ensino = :idInstituicaoEnsino ");
		}
		if(!isEmpty(idPrograma)) {
			sql += (" AND programa.ID_PROGRAMA = :idPrograma ");
		}
		if(!isEmpty(idCategoriaDocente)) {
			sql += (" AND categoria_docente.id_categoria_docente = :idCategoriaDocente ");
		}
		if(!isEmpty(nomeDocente)) {
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", ":nomeDocente") + " ";
		}
		if(isNotEmpty(bolsaProdutividade)) {
			sql += " AND bolsa.categoria = :bolsaProdutividade ";
		}
		if(dataInicial != null) {
			sql += " AND TRUNC(drc.dt_inicio) >= TRUNC(:dataInicial) ";
		}
		if(dataFinal != null) {
			sql += " AND TRUNC(drc.dt_inicio) <= TRUNC(:dataFinal) ";
		}
		if(!isEmpty(idAreaAvaliacao)) {
			sql += " AND av.id_area_avaliacao = :idAreaAvaliacao ";
		}
		if(!isEmpty(idAreaAvaliacao)) {
			sql += " AND av.id_area_avaliacao = :idAreaAvaliacao ";
		}

		if(ValidatorUtil.isNotEmpty(cpfDocente))
			sql += " AND ir.ds_identificador_registrado = :cpfDocente ";


		sql += " ORDER BY pessoa_instituicao.nm_pessoa, programa.NM_PROGRAMA, p.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		setParametrosConsultaGeral(idInstituicaoEnsino, idPrograma, idCategoriaDocente, dataInicial, dataFinal, nomeDocente, bolsaProdutividade, q, idAreaAvaliacao, cpfDocente);
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT drc.id_docente_categoria) " + sql);
			setParametrosConsultaGeral(idInstituicaoEnsino, idPrograma, idCategoriaDocente, dataInicial, dataFinal, nomeDocente, bolsaProdutividade, count, idAreaAvaliacao, cpfDocente);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>> mapaResultado = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Long idIesMapa = ((BigDecimal)obj[i++]).longValue();
			Long idProgramaMapa = ((BigDecimal)obj[i++]).longValue();
			String nomeIes = (String) obj[i++];
			String nomePrograma = (String) obj[i++];
			Long idCatDocente = ((BigDecimal)obj[i++]).longValue();
			Long idDocente = ((BigDecimal)obj[i++]).longValue();
			String nomeCatDocente = (String) obj[i++];
			Long idPessoa = ((BigDecimal)obj[i++]).longValue();
			String nomePessoa = (String) obj[i++];
			String codPrograma = (String) obj[i++];
			String sgIes = (String) obj[i++];
			Date dtInicio = (Date) obj[i++];
			Date dtFim = (Date) obj[i++];

			

			//Nome da Ies e do Programa
			i++; i++;
			
			DocenteRelacionamentoCategoria docenteRelCategoria = new DocenteRelacionamentoCategoria();
			docenteRelCategoria.setDocente(new Docente());
			docenteRelCategoria.getDocente().setCategoriaDocente(new CategoriaDocente());
			
			docenteRelCategoria.setId(idCatDocente);
			docenteRelCategoria.getDocente().setId(idDocente);
			docenteRelCategoria.getDocente().getCategoriaDocente().setDenominacao(nomeCatDocente);
			docenteRelCategoria.getDocente().getCategoriaDocente().setDataInicio(dtInicio);
			docenteRelCategoria.getDocente().getCategoriaDocente().setDataFim(dtFim);
			docenteRelCategoria.getDocente().getPessoa().setId(idPessoa);
			docenteRelCategoria.getDocente().getPessoa().setNmPessoa(nomePessoa);
			docenteRelCategoria.getDocente().getPrograma().setCodigoSNPG(codPrograma);
			docenteRelCategoria.getDocente().getPrograma().inicializarVariaveis();
			docenteRelCategoria.getDocente().getPrograma().getIesPrincipal().setSgInstituicaoEnsino(sgIes);
			docenteRelCategoria.getDocente().getPrograma().getIesPrincipal().setNmPessoa(nomeIes);
			docenteRelCategoria.getDocente().getPrograma().setNome(nomePrograma);
			

			if(!mapaResultado.containsKey(idIesMapa))
				mapaResultado.put(idIesMapa, new LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>());
			
			if(!mapaResultado.get(idIesMapa).containsKey(idProgramaMapa))
				mapaResultado.get(idIesMapa).put(idProgramaMapa, new ArrayList<DocenteRelacionamentoCategoria>());
			
			mapaResultado.get(idIesMapa).get(idProgramaMapa).add(docenteRelCategoria);
		}
		
		return mapaResultado;
	}

	private void setParametrosConsultaGeral(long idInstituicaoEnsino, long idPrograma, long idCategoriaDocente, Date dataInicial, Date dataFinal, 
			String nomeDocente, String bolsaProdutividade, Query q, long idAreaAvaliacao, String cpfDocente) {
		
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
		
		if(!isEmpty(idInstituicaoEnsino))
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(idCategoriaDocente))
			q.setParameter("idCategoriaDocente", idCategoriaDocente);

		if (dataInicial != null) 
			q.setParameter("dataInicial", dataInicial);

		if (dataFinal != null) 
			q.setParameter("dataFinal", dataFinal);
		
		if(!isEmpty(nomeDocente)) 
			q.setParameter("nomeDocente", "%"+nomeDocente.toUpperCase()+"%");
		
		if(isNotEmpty(bolsaProdutividade))
			q.setParameter("bolsaProdutividade", bolsaProdutividade);

		if(isNotEmpty(idAreaAvaliacao))
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if(!isEmpty(cpfDocente)) 
			q.setParameter("cpfDocente", cpfDocente);
	}
	
}