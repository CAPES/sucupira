package br.gov.capes.sucupira.minter_dinter.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;


/**
 * 
 * Responsável por conter as consultas utilizadas na submissão de projetos minter/dinter. 
 * Recuperam dados coletados da ultima foto do programa no calendário de maior ano base.
 * 
 * AVISO - As consultas devem ser usada apenas para submissão de projetos Minter/Dinter
 * 
 * @author Udson Domingos 
 *
 */
public class ConsultaBaseOnlineDao extends GenericDao {
	
	private static final long serialVersionUID = 3177207218536853734L;

	
	@SuppressWarnings("unchecked")
	private List<Object[]> realizarConsultaNativaBaseOnline (Query q, Long idPrograma){
		q.setParameter("idPrograma", idPrograma);
		return q.getResultList();
	}

	
	
	/**
	 * Retorna as areas de concentração do programa passado na base do online.
	 * 
	 * @param idPrograma
	 * @param areasExcluidas - [Opcional] exclui os itens do resultado
	 * @return
	 */
	
	public List<AreaConcentracaoPrograma> findAreaConcentracaoByProgramaExcludeAreasBaseOnline(Long idPrograma, List<Long> areasExcluidas){
		
		String sql = " SELECT ppg.ID_PROGRAMA ,"+    
		             " areaConc.ID_AREA_CONCENTRACAO_PROGRAMA AS ID_AREA_CONCENTRACAO, "+
				     " areaConc.NM_AREA_CONCENTRACAO_PROGRAMA AS NM_AREA_CONCENTRACAO, "+
				     " areaConc.DH_INICIO AS DH_INICIO_AREA_CONC, " +
				     " areaConc.DH_FIM AS DH_FIM_AREA_CONC " +
				     " FROM PPG_GESTAO.PROGRAMA_PPG ppg " +
				     " JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA areaConc ON areaConc.ID_PROGRAMA = ppg.ID_PROGRAMA "+
				     " WHERE 1=1 "+
				     " AND ppg.ID_PROGRAMA = :idPrograma " +
				     " AND areaConc.DH_INICIO IS NOT NULL " +
				     " AND areaConc.ID_AREA_CONCENTRACAO_PROGRAMA <> 0 " +
				     " AND (areaConc.DH_FIM IS NULL OR areaConc.DH_FIM >= :hoje )" ;
		
		if (ValidatorUtil.isNotEmpty(areasExcluidas))
				sql += "		AND "+SQLUtil.gerarStringNotIn("areaConc.ID_AREA_CONCENTRACAO_PROGRAMA", areasExcluidas);
			
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> lista = realizarConsultaNativaBaseOnline(q, idPrograma);
		List<AreaConcentracaoPrograma> resultado = new ArrayList<AreaConcentracaoPrograma>();
		
		List<Long> areasInseridas = new ArrayList<Long>();
		for (Object[] obj : lista){
			int i = 0;
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma(parseLong(obj[i++]));
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			area.setDataInclusao(parseDate(obj[i++]));
			area.setDataExclusao(parseDate(obj[i++]));
			
			if (!areasInseridas.contains(area.getId())){
				resultado.add(area);
				areasInseridas.add(area.getId());
			}
			
		}
		
		return resultado;
	}
	
	
	
	/**
	 * Retorna as linhas de pesquisa do programa passado na base online do coleta.
	 * 
	 * @param idPrograma
	 * @param linhasExcluidas - [Opcional] exclui os itens do resultado
	 * @return
	 * @throws SQLException
	 */
	public List<LinhaPesquisa> findLinhaPesquisaByProgramaExcludeLinhasBaseOnline(Long idPrograma, List<Long> linhasExcluidas){
		
		String sql = " SELECT ppg.ID_PROGRAMA, " +
				     " lp.ID_LINHA_PESQUISA, " +
				     " lp.NM_LINHA_PESQUISA, " +
				     " lp.DS_LINHA_PESQUISA, " +
				     " lp.DH_INICIO AS DH_INICIO_LINHA, " +
				     " lp.DH_FIM AS DH_FIM_LINHA, " +
				     " areaConc.ID_AREA_CONCENTRACAO_PROGRAMA AS ID_AREA_CONCENTRACAO, " +   
				     " areaConc.NM_AREA_CONCENTRACAO_PROGRAMA AS NM_AREA_CONCENTRACAO  " +
				     " FROM PPG_GESTAO.PROGRAMA_PPG ppg "+
				     " JOIN PPG_ONLINE.LINHA_PESQUISA lp ON lp.ID_PROGRAMA = ppg.ID_PROGRAMA " +
				     " LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA areaConc ON areaConc.ID_PROGRAMA = lp.ID_PROGRAMA " +
				     " AND areaConc.ID_AREA_CONCENTRACAO_PROGRAMA = lp.ID_AREA_CONCENTRACAO_PROGRAMA " +
				     " WHERE 1=1 " + 
				     " AND ppg.ID_PROGRAMA = :idPrograma " +
				     " AND (lp.DH_FIM IS NULL OR lp.DH_FIM >= :hoje)" + 
				     " AND areaConc.ID_AREA_CONCENTRACAO_PROGRAMA IS NOT NULL ";
		
		
		if (ValidatorUtil.isNotEmpty(linhasExcluidas))
			sql += "		AND "+SQLUtil.gerarStringNotIn("lp.ID_LINHA_PESQUISA", linhasExcluidas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		List<Object[]> lista = realizarConsultaNativaBaseOnline(q, idPrograma);
		List<LinhaPesquisa> resultado = new ArrayList<LinhaPesquisa>();
		
		List<Long> linhasInseridas = new ArrayList<Long>();
				
	     
		
		for (Object[] obj : lista){
			int i = 0;
			
			 LinhaPesquisa linha = new LinhaPesquisa();
			 linha.setIdPrograma(parseLong(obj[i++])); 
			 linha.setId(parseLong(obj[i++]));
			 linha.setNome(parseString(obj[i++]));
			 linha.setDescricao(parseString(obj[i++]));
			 linha.setDhInicio(parseDate(obj[i++]));
			 linha.setDhFim(parseDate(obj[i++]));
			 linha.setIdAreaConcentracaoPrograma(parseLong(obj[i++]));
			 linha.setNomeAreaConcentracaoPrograma(parseString(obj[i++]));
			
			if (!linhasInseridas.contains(linha.getId())){
				resultado.add(linha);
				linhasInseridas.add(linha.getId());
			}
		}
		
		return resultado;
	}
	
	
	public List<Docente> findDocentesByProgramaExcludeDocentes(Long idPrograma, List<Long> docentesExcluidos) {
		String sql = " SELECT DISTINCT "
				   + " programa.ID_PROGRAMA , "
				   + " programa.nm_programa,"
				   + " docente.ID_DOCENTE ,"
				   + " pessoa.ID_PESSOA , "
				   + " tpDocDoCPF.DS_TIPO_IDENTIFICADOR AS NM_TP_IDENTIFICADOR_DOCENTE,"
				   + " pessoa.DS_IDENTIFICADOR_REGISTRADO AS NR_DOCUMENTO_DOCENTE, "
				   + " orcid.DS_IDENTIFICADOR_REGISTRADO AS NR_ORCID_DOCENTE,"
				   + " pessoa.NM_PESSOA AS NM_DOCENTE,"
				   + " bolsa.CATEGORIA AS CATEGORIA_BOLSA_PRODUTIVIDADE, "
				   + " docente_categoria.ID_CATEGORIA_DOCENTE,"
				   + " categoria_docente.NM_CATEGORIA_DOCENTE,"
				   + " docente_categoria.QT_CARGA_HORARIA_SEM,"
				   + " iesDocente.ID_INSTITUICAO_ENSINO AS id_ies,  "
				   + " iesDocente.SG_INSTITUICAO_ENSINO, "
				   + " pessoaIesDocente.nm_pessoa,"
				   + " vinculo_emprego.id_vinculo_emprego, vinculo_emprego.DT_ADMISSAO, vinculo_emprego.DT_DESLIGAMENTO"
				   + " FROM PPG_ONLINE.DOCENTE docente  "
				   + " JOIN PPG_ONLINE.DOCENTE_CATEGORIA docente_categoria ON docente_categoria.ID_DOCENTE = docente.ID_DOCENTE "
				   + " JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria_docente ON categoria_docente.ID_CATEGORIA_DOCENTE = docente_categoria.ID_CATEGORIA_DOCENTE  "
				   + " INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DOCENTE.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1 "
				   + " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO prog_ies ON prog_ies.ID_PROGRAMA_INSTITUICAO_ENSINO = docente.ID_PROGRAMA_INSTITUICAO_ENSINO  "
				   + " JOIN PPG_ONLINE.DOCENTE_IES doIes on doIes.ID_DOCENTE_IES = docente.ID_DOCENTE_IES AND doIes.ID_DOCENTE = docente.ID_DOCENTE "
				   + " JOIN CORPORATIVO.INSTITUICAO_ENSINO iesDocente ON iesDocente.ID_INSTITUICAO_ENSINO = doIes.ID_INSTITUICAO_ENSINO "
				   + " JOIN CORPORATIVO.PESSOA pessoaIesDocente on pessoaIesDocente.id_pessoa = iesDocente.ID_INSTITUICAO_ENSINO "
				   + " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA  = prog_ies.ID_PROGRAMA "
				   + " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = prog_ies.ID_INSTITUICAO_ENSINO  "
				   + " JOIN CORPORATIVO.PESSOA pessoaIes on pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  "
				   + " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel_pessoa ON rel_pessoa.ID_RELACIONAMENTO  = docente.ID_RELACIONAMENTO  "
				   + " JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA rel_ocorrencia ON rel_ocorrencia.ID_RELACIONAMENTO = rel_pessoa.ID_RELACIONAMENTO  "
				   + " JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel_pessoa.ID_SUB_PAPEL  "
				   + " JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = papel.ID_PESSOA  "
				   + " JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tpDocDoCPF ON tpDocDoCPF.ID_TIPO_IDENTIFICADOR = pessoa.ID_TIPO_IDENTIFICADOR "
				   + " LEFT JOIN CORPORATIVO.VINCULO_EMPREGO vinculo_emprego ON vinculo_emprego.ID_RELACIONAMENTO = rel_pessoa.ID_RELACIONAMENTO AND vinculo_emprego.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA  "
				   + " LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoa.ID_PESSOA AND ir.ID_TIPO_IDENTIFICADOR = 1  "
				   + " LEFT JOIN SAC_LEGADO.SICA_DADOS_PESSOAIS dados_pessoais ON dados_pessoais.DOCUMENTO = ir.DS_IDENTIFICADOR_REGISTRADO  "
				   + " LEFT JOIN SAC_LEGADO.SICA_BOLSA bolsa ON bolsa.IDENTIFICADOR = dados_pessoais.IDENTIFICADOR  "
				   + " LEFT JOIN PPG_ONLINE.DOCENTE_MINTER_DINTER dmd on dmd.ID_DOCENTE = docente.ID_DOCENTE "
				   + " LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO orcid ON orcid.ID_PESSOA = pessoa.ID_PESSOA AND orcid.ID_TIPO_IDENTIFICADOR = 22"
				   + " WHERE 1=1 "
				   + " AND programa.ID_PROGRAMA = :idPrograma"
				   + " AND EXTRACT(YEAR FROM docente_categoria.DT_INICIO) <= EXTRACT(YEAR FROM SYSDATE)"
				   + " AND ( docente_categoria.DT_FIM IS NULL "
				   + " OR EXTRACT(YEAR FROM docente_categoria.DT_FIM) >= EXTRACT(YEAR FROM SYSDATE)"
				   + "  )";
				 
		
		      if (ValidatorUtil.isNotEmpty(docentesExcluidos))
			   sql += " AND "+SQLUtil.gerarStringNotIn("docente.ID_DOCENTE", docentesExcluidos);
		
		       sql += " ORDER BY pessoaIesDocente.NM_PESSOA ASC, programa.NM_PROGRAMA ASC, pessoa.NM_PESSOA ASC ";
		      
		      Query q = getEntityManager().createNativeQuery(sql);
		      q.setParameter("idPrograma", idPrograma);
		      List<Object[]> lista = realizarConsultaNativaBaseOnline(q, idPrograma);
		
		List<Docente> resultado = new ArrayList<Docente>();
	
		for (Object[] obj : lista){
			int i = 0;
			Docente docente = new Docente();
			
			Programa programa = new Programa();
			programa.setId(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			
			docente.setPrograma(programa);
		  
			docente.setId(parseLong(obj[i++]));
			docente.getPessoa().setId(parseLong(obj[i++]));
			docente.setTipoIdentificadorRegistrado(parseString(obj[i++]));
			docente.setdSIdentificadorRegistrado(parseString(obj[i++]));
			docente.setNumeroOrcid(parseString(obj[i++]));
			docente.setNome(parseString(obj[i++]));
			
			CategoriaDocente categoria = new CategoriaDocente();
			categoria.setDenominacao(parseString(obj[i++]));
			categoria.setId(parseLong(obj[i++]));
			categoria.setDescricao(parseString(obj[i++]));
			categoria.setQtdCargaHorariaSemanal(parseInteger(obj[i++]));
			
			docente.setCategoriaDocente(categoria);
			
			
			docente.setIdIES(parseLong(obj[i++]));
			docente.setSiglaIES(parseString(obj[i++]));
			docente.setNomeIes(parseString(obj[i++]));
			
			
		    docente.setIdVinculoEmprego(parseLong(obj[i++]));
		    docente.setDtAdmissao(parseDate(obj[i++]));
		    docente.setDtDesligamento(parseDate(obj[i++]));
		    
		    resultado.add(docente);
	       
		}
		
		return resultado;
	}
 	
	
	
	


	
}
