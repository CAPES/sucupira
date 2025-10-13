package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável realizar as consultas que diz respeito às produções intelectuais
 * 
 * @author Thalisson Muriel
 *
 */
public class ProducaoDao extends GenericDao{
	
	private static final long serialVersionUID = 8984861775257186021L;

	/**
	 * Recupera os {@link AutorProducao} envolvidos na produção
	 * 
	 * @param idProducao
	 * @return
	 */
	public List<AutorProducao> findAutores(long idProducao){
		String hql = " SELECT autor " +
				" FROM AutorProducao autor " +
				" JOIN autor.producao producao " +
				" WHERE producao.id = :idProducao " +
				" ORDER BY autor.numeroOrdem ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);
		
		@SuppressWarnings("unchecked")
		List<AutorProducao> autores = q.getResultList();
		
		return autores;
	}
	
	/**
	 * Recupera as referências de trabalho de conclusão.
	 * 
	 * @param idProducao
	 * @return
	 */
	public List<ValorItemFormularioProducao> findValoresItens(long idProducao){
		List<Producao> p = new ArrayList<Producao>();
		p.add(new Producao(idProducao));
		return this.findValoresItensByProducoes(p).get(idProducao);
	}
	
	/**
	 * Método responsável por realizar uma consulta geral das {@link Producao}
	 * @param titulo
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @param nomeAutor
	 * @param idAreaConcentracao
	 * @param idLinha
	 * @param idProjeto
	 * @param idTipo
	 * @param idSubtipo
	 * @param ano
	 * @param inicio
	 * @param fim
	 * @param limite
	 * @return
	 */
	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>> consultaGeralProducao(String titulo, Long idPrograma, Long idInstituicaoEnsino, String nomeAutor, 
			Long idAreaConcentracao, Long idLinha, Long idProjeto, Long idTipo, Long idSubtipo, Integer ano, Date inicio, Date fim,String numeroISSN, ControladorLimiteConsulta limite){
		
		boolean whereTitulo = isNotEmpty(titulo);
		boolean wherePrograma = isNotEmpty(idPrograma);
		boolean whereInstituicaoEnsino = isNotEmpty(idInstituicaoEnsino);
		boolean whereAutor = isNotEmpty(nomeAutor);
		boolean whereAreaConcentracao = isNotEmpty(idAreaConcentracao);
		boolean whereLinha = isNotEmpty(idLinha);
		boolean whereProjeto = isNotEmpty(idProjeto);
		boolean whereTipo = isNotEmpty(idTipo);
		boolean whereSubtipo = isNotEmpty(idSubtipo);
		boolean whereAno = isNotEmpty(ano);
		boolean whereNumeroISSN = isNotEmpty(numeroISSN);
		
		String select = " SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, " +
						" producao.nm_producao, producao.dt_producao, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa ";
		
		String sql = 	" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao ";
		
		if(whereAutor){
			sql +=		" JOIN ppg_online.autor autor ON autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa ";
		}
						
						//Programa e Instituição de Ensino
		//sql +=			;
		sql +=			" JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR tdif ON tdif.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL "+
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						" WHERE producao.dh_exclusao IS NULL " +
						" AND tipo_producao.ID_TP_PRODUCAO <> :idTrabConclusao ";
		
		
		if(whereTitulo)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("producao.nm_producao", ":titulo") + " ";
		
		if(wherePrograma)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(whereInstituicaoEnsino)
			sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		if(whereAutor)
			sql += 	" AND ( " +
							 SQLUtil.gerarLikeSemAcentos("pessoa_autor.nm_pessoa", ":nomeAutor") +
					" OR " + 
							 SQLUtil.gerarLikeSemAcentos("autor.NM_AUTOR", ":nomeAutor") +
					" ) ";
		
		if(whereNumeroISSN)
//			sql += 	" AND ( " +
//					 SQLUtil.gerarLikeSemAcentos("tdif.TX_VALOR", ":numeroISSN ") +
//			
//			" ) ";
		
			sql += 	" AND REPLACE(tdif.TX_VALOR,'-','') like :numeroISSN " ;
	
	//" ) ";
		
		if(whereAreaConcentracao)
			sql += " AND producao.id_area_concentracao_programa = :idAreaConcentracao ";
		
		if(whereLinha)
			sql += " AND producao.id_linha_pesquisa = :idLinha ";
		
		if(whereProjeto)
			sql += " AND producao.id_projeto_pesquisa = :idProjeto ";
		
		if(whereTipo)
			sql += " AND tipo_producao.ID_TP_PRODUCAO = :idTipo ";
		
		if(whereSubtipo)
			sql += " AND producao.id_tp_subtp_producao = :idSubtipo ";
		
		if(whereAno)
			sql += " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " ;
		
		if (isNotEmpty(inicio))			
			sql +=  " AND producao.dt_producao >= :inicio " ;
		
		if (isNotEmpty(fim))
			sql +=  " AND producao.dt_producao <= :fim " ;
		
		sql += " ORDER BY SUBSTR( producao.nm_producao, 0, 500 ) ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("idTrabConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereInstituicaoEnsino)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(whereAutor)
			q.setParameter("nomeAutor", "%"+nomeAutor.toUpperCase()+"%");
		
		if(whereAreaConcentracao)
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		
		if(whereLinha)
			q.setParameter("idLinha", idLinha);
		
		if(whereProjeto)
			q.setParameter("idProjeto", idProjeto);
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(whereSubtipo)
			q.setParameter("idSubtipo", idSubtipo);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		if (isNotEmpty(inicio))
			q.setParameter("inicio", inicio);
		
		if (isNotEmpty(fim))
			q.setParameter("fim", fim);
		
		if(whereNumeroISSN)
			q.setParameter("numeroISSN", "%"+numeroISSN.toUpperCase().replaceAll("-", "")+"%");
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT producao.ID_PRODUCAO_INTELECTUAL) " + sql);
			count.setParameter("idTrabConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			
			if(whereTitulo)
				count.setParameter("titulo", titulo.toUpperCase());
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereInstituicaoEnsino)
				count.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
			
			if(whereAutor)
				count.setParameter("nomeAutor", "%"+nomeAutor.toUpperCase()+"%");
			
			if(whereAreaConcentracao)
				count.setParameter("idAreaConcentracao", idAreaConcentracao);
				
			if(whereLinha)
				count.setParameter("idLinha", idLinha);
			
			if(whereProjeto)
				count.setParameter("idProjeto", idProjeto);
			
			if(whereTipo)
				count.setParameter("idTipo", idTipo);
			
			if(whereSubtipo)
				count.setParameter("idSubtipo", idSubtipo);
			
			if(whereAno)
				count.setParameter("ano", ano);
			
			if (isNotEmpty(inicio))
				count.setParameter("inicio", inicio);
			
			if (isNotEmpty(fim))
				count.setParameter("fim", fim);
			
			if(whereNumeroISSN)
				count.setParameter("numeroISSN", numeroISSN);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(quant.intValue());
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}	
		
		LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>>  mapa = new LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Producao producao = new Producao(parseLong(obj[i++]));
			producao.setNome((String) obj[i++]);
			producao.setDataProducao((Date) obj[i++]);
			
			producao.setTipo(new TipoProducao(parseLong(obj[i++])));
			producao.getTipo().setNome((String) obj[i++]);
			
			producao.setPrograma(new Programa(parseLong(obj[i++])));
			producao.getPrograma().setNome((String) obj[i++]);
			producao.getPrograma().setCodigo((String) obj[i++]);
			
			producao.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			producao.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[i++]);
			producao.getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
						
			if(!mapa.containsKey(producao.getInstituicaoEnsino())){
				mapa.put(producao.getInstituicaoEnsino(), new LinkedHashMap<Programa, ArrayList<Producao>>());
			}
			
			if(!mapa.get(producao.getInstituicaoEnsino()).containsKey(producao.getPrograma())){
				mapa.get(producao.getInstituicaoEnsino()).put(producao.getPrograma(), new ArrayList<Producao>());
			}
			
			mapa.get(producao.getInstituicaoEnsino()).get(producao.getPrograma()).add(producao);
		}
		
		return mapa;		
		
	}
	
	/**
	 * Método responsável por realizar uma consulta das {@link Producao}
	 * 
	 * @param titulo
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @param nomeAutor
	 * @param idAreaConcentracao
	 * @param idLinha
	 * @param idProjeto
	 * @param idTipo
	 * @param idSubtipo
	 * @param ano
	 * @param paginacao
	 * @param nomeDocente
	 * @return
	 */
	public List<Producao> consultaProducao(String titulo, Long idPrograma, Long idInstituicaoEnsino, String nomeAutor, 
			Long idAreaConcentracao, Long idLinha, Long idProjeto, Long idTipo, Long idSubtipo, Integer ano, Boolean inConsistencia,PaginacaoListagem paginacao, 
			String nomeDocente ){
		
		String select = " SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, " +
						" producao.nm_producao, COALESCE(veiculo.DS_TITULO_PADRONIZADO, valor.TX_VALOR) as titulo_periodico, " +
						" identificador_veiculo.cd_identificador_veiculo as cd_identificador_periodico, " +
						" producao.dt_producao, producao.in_consistencia, producao.in_importada_lattes, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa, "+
						" prodLattes.in_grande_colaboracao, prodLattes.in_cadastro_todos_autores ";
		
		String sql = 	" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						//Título do periódico
						" JOIN PPG_ONLINE.FORMULARIO_PRODUCAO formulario ON (	formulario.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
						"														AND formulario.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO) " +
						" LEFT JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item ON (	item.ID_FORMULARIO_PRODUCAO = formulario.ID_FORMULARIO_PRODUCAO " +
						"															AND item.ID_LISTA = :idListaVeiculo " +
						"															AND item.ID_TIPO_DADO_ITEM_FORMULARIO = :idTipoDadosAutocomplete" +
						"															AND item.IN_ATIVO = :ativo AND item.DH_EXCLUSAO IS NULL ) " +
						" LEFT JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR valor ON (	valor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						"															AND item.ID_ITEM_FORMULARIO_PRODUCAO = valor.ID_ITEM_FORMULARIO_PRODUCAO) " +
						" LEFT JOIN ppg_qualis.veiculo_publicacao veiculo ON veiculo.ID_VEICULO_PUBLICACAO = valor.ID_VALOR_CLASSE " +
						" LEFT JOIN ppg_qualis.identificador_veiculo identificador_veiculo on identificador_veiculo.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
 						
						//Autor
						" LEFT JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +

						" LEFT JOIN PPG_INTEGRACAO_LATTES.CURRICULO_LATTES_PRODUCAO curriculoProducao ON curriculoProducao.ID_PRODUCAO_INTELECTUAL = producao.id_producao_intelectual " +
						" LEFT JOIN PPG_INTEGRACAO_LATTES.PRODUCAO_LATTES prodLattes ON prodLattes.ID_PRODUCAO_LATTES = curriculoProducao.ID_PRODUCAO_LATTES ";
						
						if(isNotEmpty(nomeDocente))
							sql +=  " JOIN ppg_online.autor autorDocente ON (autorDocente.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
									" JOIN ppg_online.docente docente ON docente.id_relacionamento = autorDocente.ID_REL_AUTOR " +
									" JOIN corporativo.tipo_papel_pessoa tpPapelPessoa ON tpPapelPessoa.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_DOCENTE + 
									" JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = docente.id_relacionamento " +
									" JOIN corporativo.papel_pessoa ppPessoa ON ppPessoa.id_papel_pessoa = relPessoa.id_sub_papel" +
									" JOIN corporativo.pessoa docentePessoa ON docentePessoa.id_pessoa = ppPessoa.id_pessoa ";
						
		sql += 	" WHERE producao.dh_exclusao IS NULL " +
				" AND tipo_producao.ID_TP_PRODUCAO != :trabalhoConclusao ";
		
		if(isNotEmpty(inConsistencia))
			sql += " AND producao.in_consistencia = :inConsistencia ";
		
		if(isNotEmpty(nomeDocente))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("docentePessoa.nm_pessoa", ":nomeDocente") + " " ;
		
		if(isNotEmpty(titulo))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("producao.nm_producao", ":titulo") + " ";
		
		if(isNotEmpty(idPrograma))
			sql += " AND producao.id_programa = :idPrograma ";
		
		if(isNotEmpty(idInstituicaoEnsino))
			sql += " AND producao.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		if(isNotEmpty(nomeAutor))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa_autor.nm_pessoa", ":nomeAutor") + " ";
		
		if(isNotEmpty(idAreaConcentracao))
			sql += " AND producao.id_area_concentracao_programa = :idAreaConcentracao ";
		
		if(isNotEmpty(idLinha))
			sql += " AND producao.id_linha_pesquisa = :idLinha ";
		
		if(isNotEmpty(idProjeto))
			sql += " AND producao.id_projeto_pesquisa = :idProjeto ";
		
		if(isNotEmpty(idTipo))
			sql += " AND tipo_producao.ID_TP_PRODUCAO = :idTipo ";
		
		if(isNotEmpty(idSubtipo))
			sql += " AND sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = :idSubtipo ";
		
		if(isNotEmpty(ano))
			sql += " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";

				
		sql += " ORDER BY tipo_producao.NM_TP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, producao.nm_producao ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		setParametersConsultaProducao(q, inConsistencia, titulo, idPrograma, idInstituicaoEnsino, nomeAutor, idAreaConcentracao, idLinha, idProjeto, idTipo, idSubtipo, ano, nomeDocente, null);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT producao.ID_PRODUCAO_INTELECTUAL) " + sql);
			
			setParametersConsultaProducao(count, inConsistencia, titulo, idPrograma, idInstituicaoEnsino, nomeAutor, idAreaConcentracao, idLinha, idProjeto, idTipo, idSubtipo, ano, nomeDocente, null);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<Producao> producoes = new ArrayList<Producao>();
		for(Object[] obj : lista){
			int i = 0;
			
			Producao producao = new Producao();
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String) obj[i++]);
			producao.setNomePeriodico((String) obj[i++]);
			Object identificadorPeriodico = obj[i++];

			if(identificadorPeriodico != null)
				producao.setNomePeriodico("("+identificadorPeriodico+") " + producao.getNomePeriodico());
			
			producao.setDataProducao((Date) obj[i++]);
			producao.setConsistente(((BigDecimal)obj[i++]).longValue() == 1);
			producao.setImportadaLattes(((BigDecimal)obj[i++]).longValue() == 1);
			
			producao.setTipo(new TipoProducao(((BigDecimal)obj[i++]).longValue()));
			producao.getTipo().setNome((String) obj[i++]);
			
			producao.setSubtipo(new SubtipoProducao(((BigDecimal)obj[i++]).longValue()));
			producao.getSubtipo().setNome((String) obj[i++]);
			
			producao.setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
			producao.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[i++]);
			producao.getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			
			producao.setGrandeColaboracaoLattes(parseBoolean(obj[i++]));
			producao.setCadastroTodosAutoresLattes(parseBoolean(obj[i++]));
			
			if(producao.isImportadaLattes()) {
				if(producao.isGrandeColaboracaoLattes() && !producao.isCadastroTodosAutoresLattes())
					producao.setCadastroParcialAutoresLattes(true);
				else 
					producao.setCadastroParcialAutoresLattes(false);
			}
			
			producoes.add(producao);
		}
		
		return producoes;
	}

	/**
	 * Método responsável por realizar uma consulta das {@link Producao}
	 *

	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @param idDocente
	 * @return
	 */
	public List<Producao> consultaProducaoDocente(Long idPrograma, Long idInstituicaoEnsino, Long idDocente, PaginacaoListagem paginacao){

		String select = " SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, " +
				" producao.nm_producao, COALESCE(veiculo.DS_TITULO_PADRONIZADO, valor.TX_VALOR) as titulo_periodico, " +
				" identificador_veiculo.cd_identificador_veiculo as cd_identificador_periodico, " +
				" producao.dt_producao, producao.in_consistencia, producao.in_importada_lattes, " +
				" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
				" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
				" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa, "+
				" prodLattes.in_grande_colaboracao, prodLattes.in_cadastro_todos_autores ";

		String sql = 	" FROM ppg_online.producao producao " +
				" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
				" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
				" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +

				//Título do periódico
				" JOIN PPG_ONLINE.FORMULARIO_PRODUCAO formulario ON (	formulario.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
				"														AND formulario.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO) " +
				" LEFT JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item ON (	item.ID_FORMULARIO_PRODUCAO = formulario.ID_FORMULARIO_PRODUCAO " +
				"															AND item.ID_LISTA = :idListaVeiculo " +
				"															AND item.ID_TIPO_DADO_ITEM_FORMULARIO = :idTipoDadosAutocomplete" +
				"															AND item.IN_ATIVO = :ativo AND item.DH_EXCLUSAO IS NULL ) " +
				" LEFT JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR valor ON (	valor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
				"															AND item.ID_ITEM_FORMULARIO_PRODUCAO = valor.ID_ITEM_FORMULARIO_PRODUCAO) " +
				" LEFT JOIN ppg_qualis.veiculo_publicacao veiculo ON veiculo.ID_VEICULO_PUBLICACAO = valor.ID_VALOR_CLASSE " +
				" LEFT JOIN ppg_qualis.identificador_veiculo identificador_veiculo on identificador_veiculo.id_identificador_veiculo = veiculo.id_identificador_veiculo " +

				//Autor
				" LEFT JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +

				" LEFT JOIN PPG_INTEGRACAO_LATTES.CURRICULO_LATTES_PRODUCAO curriculoProducao ON curriculoProducao.ID_PRODUCAO_INTELECTUAL = producao.id_producao_intelectual " +
				" LEFT JOIN PPG_INTEGRACAO_LATTES.PRODUCAO_LATTES prodLattes ON prodLattes.ID_PRODUCAO_LATTES = curriculoProducao.ID_PRODUCAO_LATTES " +


				" JOIN ppg_online.autor autorDocente ON (autorDocente.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
				" JOIN ppg_online.docente docente ON docente.id_relacionamento = autorDocente.ID_REL_AUTOR " +
				" JOIN corporativo.tipo_papel_pessoa tpPapelPessoa ON tpPapelPessoa.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_DOCENTE +
				" JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = docente.id_relacionamento " +
				" JOIN corporativo.papel_pessoa ppPessoa ON ppPessoa.id_papel_pessoa = relPessoa.id_sub_papel" +
				" JOIN corporativo.pessoa docentePessoa ON docentePessoa.id_pessoa = ppPessoa.id_pessoa ";

		sql += 	" WHERE producao.dh_exclusao IS NULL " +
				" AND tipo_producao.ID_TP_PRODUCAO != :trabalhoConclusao ";


		if(isNotEmpty(idPrograma))
			sql += " AND producao.id_programa = :idPrograma ";

		if(isNotEmpty(idDocente))
			sql += " AND docente.ID_DOCENTE  = :idDocente ";

		if(isNotEmpty(idInstituicaoEnsino))
			sql += " AND producao.id_instituicao_ensino = :idInstituicaoEnsino ";


		sql += " ORDER BY tipo_producao.NM_TP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, producao.nm_producao ";

		Query q = getEntityManager().createNativeQuery(select+sql);

		setParametersConsultaProducao(q, null, null, idPrograma, idInstituicaoEnsino, null, null, null, null, null, null, null, null, idDocente);

		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT producao.ID_PRODUCAO_INTELECTUAL) " + sql);

			setParametersConsultaProducao(count, null, null, idPrograma, idInstituicaoEnsino, null, null, null, null, null, null, null, null, idDocente);

			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<Producao> producoes = new ArrayList<Producao>();
		for(Object[] obj : lista){
			int i = 0;

			Producao producao = new Producao();
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String) obj[i++]);
			producao.setNomePeriodico((String) obj[i++]);
			Object identificadorPeriodico = obj[i++];

			if(identificadorPeriodico != null)
				producao.setNomePeriodico("("+identificadorPeriodico+") " + producao.getNomePeriodico());

			producao.setDataProducao((Date) obj[i++]);
			producao.setConsistente(((BigDecimal)obj[i++]).longValue() == 1);
			producao.setImportadaLattes(((BigDecimal)obj[i++]).longValue() == 1);

			producao.setTipo(new TipoProducao(((BigDecimal)obj[i++]).longValue()));
			producao.getTipo().setNome((String) obj[i++]);

			producao.setSubtipo(new SubtipoProducao(((BigDecimal)obj[i++]).longValue()));
			producao.getSubtipo().setNome((String) obj[i++]);

			producao.setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
			producao.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[i++]);
			producao.getInstituicaoEnsino().setNmPessoa((String) obj[i++]);

			producao.setGrandeColaboracaoLattes(parseBoolean(obj[i++]));
			producao.setCadastroTodosAutoresLattes(parseBoolean(obj[i++]));

			if(producao.isImportadaLattes()) {
				if(producao.isGrandeColaboracaoLattes() && !producao.isCadastroTodosAutoresLattes())
					producao.setCadastroParcialAutoresLattes(true);
				else
					producao.setCadastroParcialAutoresLattes(false);
			}

			producoes.add(producao);
		}

		return producoes;
	}

	/**
	 * Seta os parametros da consulta BuscaProducao
	 * @param q
	 * @param inConsistencia
	 * @param titulo
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @param nomeAutor
	 * @param idAreaConcentracao
	 * @param idLinha
	 * @param idProjeto
	 * @param idTipo
	 * @param idSubtipo
	 * @param ano
	 * @param nomeDocente
	 */
	private void setParametersConsultaProducao(Query q, Boolean inConsistencia, String titulo, Long idPrograma, Long idInstituicaoEnsino, String nomeAutor, Long idAreaConcentracao,
											   Long idLinha, Long idProjeto, Long idTipo, Long idSubtipo, Integer ano, String nomeDocente, Long idDocente) {
		
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("idTipoDadosAutocomplete", TipoDadoItemFormulario.AUTOCOMPLETE);
		q.setParameter("idListaVeiculo", ListaValorItem.ID_VEICULO);
		q.setParameter("ativo", Boolean.TRUE);
		
		if(isNotEmpty(inConsistencia))
			q.setParameter("inConsistencia", inConsistencia);
		
		if(isNotEmpty(titulo))
			q.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		
		if(isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(isNotEmpty(idInstituicaoEnsino))
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(isNotEmpty(nomeAutor))
			q.setParameter("nomeAutor", "%"+nomeAutor.toUpperCase()+"%");
		
		if(isNotEmpty(idAreaConcentracao))
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		
		if(isNotEmpty(idLinha))
			q.setParameter("idLinha", idLinha);
		
		if(isNotEmpty(idProjeto))
			q.setParameter("idProjeto", idProjeto);
		
		if(isNotEmpty(idTipo))
			q.setParameter("idTipo", idTipo);
		
		if(isNotEmpty(idSubtipo))
			q.setParameter("idSubtipo", idSubtipo);
		
		if(isNotEmpty(ano))
			q.setParameter("ano", ano);
		
		if(isNotEmpty(nomeDocente))
			q.setParameter("nomeDocente", "%"+nomeDocente.toUpperCase()+"%");

		if(isNotEmpty(idDocente))
			q.setParameter("idDocente", idDocente);
		
	}
	
	/**
	 * Responsável por realizar uma consulta geral das {@link Producao}
	 * 
	 * @param titulo
	 * @param idAutor
	 * @param idArea
	 * @param idLinha
	 * @param idProjeto
	 * @param idTipo
	 * @param idSubtipo
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public List<Producao> findGeral(String titulo, Long idPrograma, Long idInstituicaoEnsino, Long idAutor, Long idAreaConhecimento, 
			Long idAreaConcentracao, Long idLinha, Long idProjeto, Long idTipo, Long idSubtipo, Integer ano, PaginacaoListagem paginacao){
		
		boolean whereTitulo = ((titulo != null && !titulo.isEmpty())? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereInstituicaoEnsino = (idInstituicaoEnsino != null && idInstituicaoEnsino > 0 ? true : false);
		boolean whereAutor = (idAutor != null && idAutor > 0 ? true : false);
		boolean whereAreaConhecimento = (idAreaConhecimento != null && idAreaConhecimento > 0 ? true : false);
		boolean whereAreaConcentracao = (idAreaConcentracao != null && idAreaConcentracao > 0 ? true : false);
		boolean whereLinha = (idLinha != null && idLinha > 0 ? true : false);
		boolean whereProjeto = (idProjeto != null && idProjeto > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean whereSubtipo = (idSubtipo != null && idSubtipo > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		
		String select = "SELECT distinct(p) ";
		
		String hql = "FROM Producao p " +
				"JOIN p.autores autor ";
		
		if(whereAreaConhecimento)
			hql += "JOIN p.areasConhecimento producaoArea ";
		
		if(whereAreaConcentracao)
			hql += "JOIN p.areaConcentracao areaConcentracao ";
		
		hql +=  " WHERE p.dataExclusao IS NULL " +
				" AND p.tipo.id <> " + TipoProducao.TRABALHO_CONCLUSAO;
		
		if(whereTitulo)
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("p.nome", ":titulo") + " ";
		
		if(wherePrograma)
			hql += " AND p.programa.id = :idPrograma ";
		
		if(whereInstituicaoEnsino)
			hql += " AND p.instituicaoEnsino.id = :idInstituicaoEnsino ";
		
		if(whereAutor)
			hql += " AND autor.relacionamento.subPapel.pessoa.id = :idAutor ";
		
		if(whereAreaConhecimento)
			hql += " AND producaoArea.area.id = :idAreaConhecimento ";
		
		if(whereAreaConcentracao)
			hql += " AND areaConcentracao.id = :idAreaConcentracao ";
		
		if(whereLinha)
			hql += " AND p.linhaPesquisa.id = :idLinha ";
		
		if(whereProjeto)
			hql += " AND p.projeto.id = :idProjeto ";
		
		if(whereTipo)
			hql += " AND p.tipo.id = :idTipo ";
		
		if(whereSubtipo)
			hql += " AND p.subtipo.id = :idSubtipo ";
		
		if(whereAno)
			hql += " AND EXTRACT(YEAR FROM p.dataProducao) = :ano ";
		
		hql += " ORDER BY p.nome ";
		
		Query q = getEntityManager().createQuery(select+hql);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereInstituicaoEnsino)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(whereAutor)
			q.setParameter("idAutor", idAutor);
		
		if(whereAreaConhecimento)
			q.setParameter("idAreaConhecimento", idAreaConhecimento);
		
		if(whereAreaConcentracao)
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		
		if(whereLinha)
			q.setParameter("idLinha", idLinha);
		
		if(whereProjeto)
			q.setParameter("idProjeto", idProjeto);
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(whereSubtipo)
			q.setParameter("idSubtipo", idSubtipo);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT p.id) " + hql);
			
			if(whereTitulo)
				count.setParameter("titulo", titulo.toUpperCase());
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereInstituicaoEnsino)
				count.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
			
			if(whereAutor)
				count.setParameter("idAutor", idAutor);
			
			if(whereAreaConhecimento)
				count.setParameter("idAreaConhecimento", idAreaConhecimento);
			
			if(whereAreaConcentracao)
				count.setParameter("idAreaConcentracao", idAreaConcentracao);
				
			if(whereLinha)
				count.setParameter("idLinha", idLinha);
			
			if(whereProjeto)
				count.setParameter("idProjeto", idProjeto);
			
			if(whereTipo)
				count.setParameter("idTipo", idTipo);
			
			if(whereSubtipo)
				count.setParameter("idSubtipo", idSubtipo);
			
			if(whereAno)
				count.setParameter("ano", ano);
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Producao> producoes = q.getResultList();
		
		for(Producao p : producoes)
			p.getAutores().iterator();
		
		return producoes;
	}
	
	/**
	 * Busca todas as {@link Producao} associadas a uma linha de pesquisa
	 * @param idLinhaPesquisa
	 * @return
	 */
	public List<Producao> findByLinhaPesquisa(long idLinhaPesquisa){
		return findByLinhaEProjetoPesquisa(Arrays.asList(idLinhaPesquisa), null, 0);
	}
	
	/**
	 * Busca todas as {@link Producao} associadas a um projeto de pesquisa
	 * @param idProjetoPesquisa
	 * @return
	 */
	public List<Producao> findByProjetoPesquisa(long idProjetoPesquisa){
		return findByLinhaEProjetoPesquisa(null, Arrays.asList(idProjetoPesquisa), 0);
	}
	
	/**
	 * Busca todas as {@link Producao} agrupadas pelos {@link ProjetoPesquisa}
	 * @param idsProjetoPesquisa
	 * @return
	 */
	public HashMap<ProjetoPesquisa, List<Producao>> findByProjetoPesquisa(Collection<Long> idsProjetoPesquisa, int ano){
		HashMap<ProjetoPesquisa, List<Producao>> mapaProjetoProducao = new HashMap<>();
		List<Producao> producoes = findByLinhaEProjetoPesquisa(null, idsProjetoPesquisa, ano);
		for(Producao p : producoes){
			if(isNotEmpty(p.getProjeto())){
				if(!mapaProjetoProducao.containsKey(p.getProjeto())){
					mapaProjetoProducao.put(p.getProjeto(), new ArrayList<Producao>());
				}
				mapaProjetoProducao.get(p.getProjeto()).add(p);
			}
		}
		return mapaProjetoProducao;
	}
	
	/**
	 * Recupera todas as {@link Producao} de acordo com as linhas e projetos de pesquisa
	 * @param idsLinhaPesquisa
	 * @param idsProjetoPesquisa
	 * @return
	 */
	public List<Producao> findByLinhaEProjetoPesquisa(Collection<Long> idsLinhaPesquisa, Collection<Long> idsProjetoPesquisa, int ano){
		
		String sql = 	" SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, " +
						" producao.nm_producao, producao.dt_producao, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
						
						" programa.id_programa, programa.NM_PROGRAMA, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" pessoa_ies.nm_pessoa AS nome_pessoa_ies, producao.id_projeto_pesquisa " +
						
						" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " + 
						
						//Autor
						" JOIN ppg_online.autor autor ON autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " + 
						
						" WHERE producao.dh_exclusao IS NULL " +
						" AND producao.id_tp_producao <> :trabalhoConclusao " + 
						
						//Autor principal
						" AND autor.nr_ordem = ( " +
						" 	SELECT MIN(menor_autor.nr_ordem) as menor_nr_ordem " +
						"	FROM ppg_online.autor menor_autor " +
						"	WHERE menor_autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" ) ";
		
		if(ano > 0){
			sql += " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
		}
		if(isNotEmpty(idsLinhaPesquisa)){
			sql += " AND " + SQLUtil.gerarStringIn("producao.id_linha_pesquisa", idsLinhaPesquisa);
		}
		if(isNotEmpty(idsProjetoPesquisa)){
			sql += " AND " + SQLUtil.gerarStringIn("producao.id_projeto_pesquisa", idsProjetoPesquisa);
		}
				
		sql += " ORDER BY producao.nm_producao " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Producao p = new Producao();
			p.setPrograma(new Programa());
			p.setInstituicaoEnsino(new InstituicaoEnsino());
			
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			p.setDataProducao((Date)obj[i++]);
			p.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			p.getTipo().setNome((String)obj[i++]);
			p.getSubtipo().setId(((BigDecimal)obj[i++]).longValue());
			p.getSubtipo().setNome((String)obj[i++]);
			
			p.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			p.getPrograma().setNome((String)obj[i++]);
			p.getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			p.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			p.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			
			p.setProjeto(new ProjetoPesquisa());
			p.getProjeto().setId(parseLong(obj[i++]));
			
			producoes.add(p);
		}
		
		return producoes;
	}
	
	/**
	 * Retorna o quantitavo de {@link Producao} pelo autor da produção e o tipo de programa
	 * da Instituição de Ensino
	 * 
	 * @param relsAutor
	 * @param idProgramaIes
	 * @param idTipoProducao
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 */
	public Map<Long, Integer> findQuantitativoProducoesByAutorProgramaIesTipo(Collection<Long> relsAutor, long idPrograma, long idIes, long idTipoProducao, Long anoReferencia){

		String hql = "SELECT count(distinct producao.id), ap.relacionamento.id " +
				" FROM AutorProducao ap" +
				" JOIN ap.producao producao " +				
				" WHERE producao.dataExclusao IS NULL  " +
				" AND :anoReferencia = EXTRACT(YEAR FROM producao.dataProducao) ";

		if(!ValidatorUtil.isEmpty(relsAutor)){
			hql += " AND " + SQLUtil.gerarStringIn("ap.relacionamento.id", relsAutor) + " ";
		}		
		if(!ValidatorUtil.isEmpty(idPrograma))
			hql += " AND producao.programa.id = :idPrograma ";
		if(!ValidatorUtil.isEmpty(idIes))
			hql += " AND producao.instituicaoEnsino.id = :idIes ";
		if(!ValidatorUtil.isEmpty(idTipoProducao))
			hql += " AND producao.tipo.id = :idTipoProducao ";
		
		
		hql += " GROUP BY ap.relacionamento.id ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("anoReferencia", anoReferencia.intValue());
		
		if(!ValidatorUtil.isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!ValidatorUtil.isEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(!ValidatorUtil.isEmpty(idTipoProducao))
			q.setParameter("idTipoProducao", idTipoProducao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		Map<Long, Integer> mapa = new HashMap<Long, Integer>();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Object objCount = obj[i++];
			Integer count = Integer.parseInt(objCount + "");
			Long idRel = (Long)obj[i++];
			
			mapa.put(idRel, count);
		}
		
		return mapa;
	}

	private String selectQuantProdByRelacionamento() {
		String sql = 	" SELECT  producao.ID_PRODUCAO_INTELECTUAL,  producao.nm_producao,  tipo_producao.id_tp_producao,  tipo_producao.NM_TP_PRODUCAO, " +  
						" subtipo_producao.ID_TP_SUBTP_PRODUCAO, subtipo_producao.NM_TP_SUBTP_PRODUCAO,  producao.dt_producao,   " +
						" area.id_area_concentracao_programa, area.nm_area_concentracao_programa, " +
						" lp.id_linha_pesquisa, lp.nm_linha_pesquisa, pp.id_projeto_pesquisa, pp.nm_projeto, " +
						" ies.sg_instituicao_ensino " +
						
						" FROM ppg_online.producao producao   " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						
						//Área de concentração, Linha e Projeto
						" left JOIN ppg_online.area_concentracao_programa area ON area.id_area_concentracao_programa = producao.id_area_concentracao_programa " +  
						" LEFT JOIN ppg_online.linha_pesquisa lp ON lp.id_linha_pesquisa = producao.id_linha_pesquisa " +
						" LEFT JOIN ppg_online.projeto_pesquisa pp ON pp.id_projeto_pesquisa = producao.id_projeto_pesquisa " +
						
						//Tipo e Subtipo da produção
						" JOIN ppg_online.tp_producao tipo_producao ON producao.id_tp_producao = tipo_producao.id_tp_producao " +  
						" JOIN ppg_online.TP_SUBTP_PRODUCAO subtipo_producao ON subtipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +  
						
						//Autor
						" JOIN ppg_online.autor autor ON autor.id_producao_intelectual =  producao.ID_PRODUCAO_INTELECTUAL " +  
						" JOIN CORPORATIVO.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pess on pess.id_pessoa = sub_papel.id_pessoa " +
						" WHERE producao.dh_exclusao IS NULL " +
						" AND tipo_producao.id_tp_producao IN " + TipoProducao.getTiposProducao();
		return sql;
	}

	public List<Producao> findQuantitativoProducaoByRelacionamentoPeriodo(long idPessoa, long idRelacionamento, long idPrograma, Date dataInicial, Date dataFinal){
		String sql = selectQuantProdByRelacionamento();

			if(idRelacionamento>0)
				sql+=" AND rel_pessoa.id_relacionamento = :idRelacionamento ";

			if(idPessoa>0)
				sql+=" AND pess.id_pessoa = :idPessoa ";
			if(idPrograma > 0)
				sql+= " AND producao.id_programa = :idPrograma ";

			if(dataInicial != null && dataFinal != null) {
				sql+= " AND producao.dt_producao BETWEEN :dataInicial AND :dataFinal ";
			}

			sql+= " ORDER BY producao.dt_producao, tipo_producao.id_tp_producao, producao.nm_producao " ;

			Query q = getEntityManager().createNativeQuery(sql);

			if(idRelacionamento>0)
				q.setParameter("idRelacionamento", idRelacionamento);

			if(idPessoa>0)
				q.setParameter("idPessoa", idPessoa);

			if(idPrograma > 0)
				q.setParameter("idPrograma", idPrograma);

			if(dataInicial != null && dataFinal != null) {
				q.setParameter("dataInicial", dataInicial);
				q.setParameter("dataFinal", dataFinal);
			}


			@SuppressWarnings("unchecked")
			List<Object[]>resultados = q.getResultList();

			return preparaListaByResultado(resultados);
	}

	/**
	 * Retorna o quantitavo de {@link Producao} pelo relacionamento
	 *
	 * @param idRelacionamento
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<Producao> findQuantitativoProducaoByRelacionamento(long idPessoa, long idRelacionamento, long idPrograma, int ano){

		String sql = selectQuantProdByRelacionamento();

		if(idRelacionamento>0)
			sql+=" AND rel_pessoa.id_relacionamento = :idRelacionamento ";
		
		if(idPessoa>0)
			sql+=" AND pess.id_pessoa = :idPessoa ";
		if(idPrograma > 0)
			sql+= " AND producao.id_programa = :idPrograma ";
		
		if(ano > 0) {
			sql+= " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
		}
			
		sql+= " ORDER BY producao.dt_producao, tipo_producao.id_tp_producao, producao.nm_producao " ;

		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idRelacionamento>0)
			q.setParameter("idRelacionamento", idRelacionamento);
		
		if(idPessoa>0)
			q.setParameter("idPessoa", idPessoa);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(ano > 0) {
			q.setParameter("ano", ano);
		}
			
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		return preparaListaByResultado(resultados);
	}

	private List<Producao> preparaListaByResultado(List<Object[]> resultados){
		List<Producao> listaProducao = new ArrayList<Producao>();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Producao producao = new Producao();
			producao.setInstituicaoEnsino(new InstituicaoEnsino());
			
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String)obj[i++]);
			
			TipoProducao tipoProducao = new TipoProducao();
			tipoProducao.setId(((BigDecimal)obj[i++]).longValue());
			tipoProducao.setNome((String)obj[i++]);
			
			SubtipoProducao subTipoProducao = new SubtipoProducao();
			subTipoProducao.setId(((BigDecimal)obj[i++]).longValue());
			subTipoProducao.setNome((String)obj[i++]);
			
			Date dataProducao = new Date();
			dataProducao = (Date)obj[i++];
			
			producao.setTipo(tipoProducao);
			producao.setSubtipo(subTipoProducao);
			producao.setDataProducao(dataProducao);
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			
			Object idArea = obj[i++];
			Object nmArea = obj[i++];
			if(idArea != null){
				area.setId(((BigDecimal)idArea).longValue());
				area.setNome((String)nmArea);
				producao.setAreaConcentracao(area);
			}
			
			LinhaPesquisa lp = new LinhaPesquisa();

			Object idLp = obj[i++];
			Object nmLp = obj[i++];
			if(idLp != null){
				lp.setId(((BigDecimal)idLp).longValue());
				lp.setNome((String)nmLp);
				producao.setLinhaPesquisa(lp);
			}
			
			ProjetoPesquisa pp = new ProjetoPesquisa();
			
			Object idPp =  obj[i++];
			Object nmPp = obj[i++];
			if(idPp != null){
				pp.setId(((BigDecimal)idPp).longValue());
				pp.setNome((String)nmPp);
				producao.setProjeto(pp);
			}
			
			producao.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			listaProducao.add(producao);
		}
		
		return listaProducao;
	}
	
	/**
	 * Retorna o total de {@link Producao}
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @param idTipoProducao
	 * @param idTipoSubtipoProducao
	 * @return
	 */
	public long findTotalProducoes(long idPrograma, long idIes, int anoReferencia, long idTipoProducao, long idSubtipoProducao) {
		
		String sql = 	" SELECT COUNT(DISTINCT producao.ID_PRODUCAO_INTELECTUAL) " +
						" FROM ppg_online.producao producao  " +
						"      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PRODUCAO.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						" WHERE producao.dh_exclusao IS NULL  " +
						" AND EXTRACT(YEAR FROM producao.dt_producao) = :anoReferencia " +
						" AND producao.ID_TP_PRODUCAO <> :idTipoTrabalho ";
		
		if (idPrograma > 0)
			sql += " AND producao.id_programa = :idPrograma ";
		
		if(idTipoProducao > 0)
			sql += " AND producao.ID_TP_PRODUCAO = :idTipoProducao ";
		
		if(idSubtipoProducao > 0)
			sql += " AND producao.ID_TP_SUBTP_PRODUCAO = :idSubtipoProducao ";
		
		if(idIes > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
		    	   "      OR PRODUCAO.ID_INSTITUICAO_ENSINO = :idIes) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("anoReferencia", anoReferencia);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);

		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(!ValidatorUtil.isEmpty(idTipoProducao))
			q.setParameter("idTipoProducao", idTipoProducao);
		
		if(!ValidatorUtil.isEmpty(idSubtipoProducao))
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.longValue();
	}
	
	/**
	 * Retorna o total de {@link Producao} por TipoProducao
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public LinkedHashMap<TipoProducao, Integer> findTotalProducoesGroupedByTipo(long idPrograma, long idIes, int ano) {
		
		String sql = 	" SELECT DISTINCT tipo.id_tp_producao, tipo.NM_TP_PRODUCAO, COUNT(DISTINCT producao.ID_PRODUCAO_INTELECTUAL) " +
						" FROM ppg_online.tp_producao tipo " +
						" LEFT JOIN ppg_online.producao producao ON ( " +
						"	tipo.id_tp_producao = producao.id_tp_producao " +
						"	AND producao.dh_exclusao IS NULL " +
							(ano > 0 ? " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " : "") +
							(idPrograma > 0 ? " AND producao.id_programa = :idPrograma " : "") +
							(idIes > 0 ? " AND producao.id_instituicao_ensino = :idIes " : "") +
						" ) " +
						" WHERE tipo.id_tp_producao <> :idTipoTrabalho " +
						" GROUP BY tipo.id_tp_producao, tipo.NM_TP_PRODUCAO " +
						" ORDER BY tipo.NM_TP_PRODUCAO "; 
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		if(ano > 0)
			q.setParameter("ano", ano);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		LinkedHashMap<TipoProducao, Integer> map = new LinkedHashMap<TipoProducao, Integer>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TipoProducao tipo = new TipoProducao(parseLong(obj[i++]));
			tipo.setNome(parseString(obj[i++]));
			
			map.put(tipo, parseInteger(obj[i++]));
		}

		return map;
	}
	
	/**
	 * Retorna o total de {@link Producao}
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @param discente
	 * @return
	 */
	public HashMap<TipoProducao, Long> findTotalProducoes(long idPrograma, long idIes, int anoReferencia, boolean discente) {
		
		String sql = 	" SELECT tipo.ID_TP_PRODUCAO, tipo.NM_TP_PRODUCAO, COUNT(DISTINCT producao.id_producao_intelectual) " +
						
						" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo on tipo.ID_TP_PRODUCAO = producao.id_tp_producao " +
						
						" WHERE  producao.dh_exclusao IS NULL " +
						" AND producao.id_programa = :idPrograma " +
						" AND :anoReferencia = EXTRACT( YEAR FROM producao.dt_producao )";
		
		if(idIes > 0)
			sql += " AND producao.id_instituicao_ensino = :idIes ";
		
		if(discente){	
			sql += 	" AND EXISTS ( SELECT 1 " +
					"                FROM ppg_online.autor autor " +
					"				 JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = autor.ID_REL_AUTOR "+					
					"               WHERE autor.id_producao_intelectual = producao.id_producao_intelectual " +
					"                 AND relPessoa.id_tipo_relacionamento = :idTipoRelacionamento " +
					"  	          )"; 			
		}else{
			sql +=  " AND NOT EXISTS ( SELECT 1 "+ 
	                "                    FROM ppg_online.autor autor " + 
	                "					 JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = autor.ID_REL_AUTOR " + 
	                "	                WHERE autor.id_producao_intelectual = producao.id_producao_intelectual "+
					"                     AND relPessoa.id_tipo_relacionamento = :idTipoRelacionamento " + 
					"				  ) "+ 
					" AND EXISTS ( SELECT 1 "+ 
	                "                FROM ppg_online.autor autor "+
	                "                JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = autor.ID_REL_AUTOR "+ 
	  			    "                WHERE autor.id_producao_intelectual = producao.id_producao_intelectual "+
					 "                 AND relPessoa.id_tipo_relacionamento <> :idTipoRelacionamento " +
					"   					OR relPessoa.id_relacionamento IS NULL "+ 
				    "			 ) "; 			
		}
		
		sql += " GROUP by tipo.ID_TP_PRODUCAO, tipo.NM_TP_PRODUCAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);		
		q.setParameter("anoReferencia", anoReferencia);
		q.setParameter("idTipoRelacionamento", TipoRelacionamentoPessoa.TIPO_DISCENCIA);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);

		
		HashMap<TipoProducao, Long> map = new HashMap<TipoProducao, Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TipoProducao tipo = new TipoProducao(parseLong(obj[i++]));
			tipo.setNome(parseString(obj[i++]));
			
			map.put(tipo, parseLong(obj[i++]));
		}
		
		return map;
	}

	/**
	 * Retorna todas as {@link Producao} filtradas pelo programa e Instituição de Ensino fornecidas
	 * Usada para o relatorio de conferência de produções intelectuais
	 * 
	 * @param idPrograma
	 * @param idInstituicao
	 * @param inicio
	 * @param fim
	 * @return
	 */
	public List<Producao> findProjetadoByProgramaIes(long idPrograma, long idInstituicao, int ano, long idRelacionamento, Long[] params){
		
		long idTipoProducao = 0;
		long idSubTipoProducao = 0;
		if(!ValidatorUtil.isEmpty(params)){
			idTipoProducao = params[0];
			idSubTipoProducao = params[1];
		}
		
		String sql = " SELECT producao.ID_PRODUCAO_INTELECTUAL, " +
						" producao.nm_producao, producao.dt_producao, producao.IN_TRAB_VINCULADO, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
						" linha_pesquisa.id_linha_pesquisa, linha_pesquisa.NM_LINHA_PESQUISA, " +
						" projeto_pesquisa.id_projeto_pesquisa, projeto_pesquisa.nm_projeto, " +
						" area_concentracao.id_area_concentracao_programa, area_concentracao.NM_AREA_CONCENTRACAO_PROGRAMA, " +
						" autor.id_autor, autor.nr_ordem, tipo_papel_pessoa.ds_tipo_papel, " +
						" pessoa_autor.id_pessoa, pessoa_autor.nm_pessoa, autor.NM_AUTOR, " +
						" RELEVANCIA_PRODUCAO.id_RELEVANCIA_PRODUCAO " +

						" FROM ppg_online.producao producao " +
						
						//IES Principal
						" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PRODUCAO.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						
						//Tipo e SubTipo de produção
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						
						//Autor
						" JOIN ppg_online.autor autor ON autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.tipo_papel_pessoa tipo_papel_pessoa ON tipo_papel_pessoa.id_tipo_papel = papel_pessoa.id_tipo_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
						
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						
						//Produção Relevante
						" LEFT JOIN ppg_online.RELEVANCIA_PRODUCAO RELEVANCIA_PRODUCAO ON RELEVANCIA_PRODUCAO.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						
						//Linha, Projeto de Pesquisa e Area de Concentração
						" LEFT JOIN ppg_online.linha_pesquisa linha_pesquisa ON linha_pesquisa.id_linha_pesquisa = producao.id_linha_pesquisa " +
						" LEFT JOIN ppg_online.projeto_pesquisa projeto_pesquisa ON projeto_pesquisa.id_projeto_pesquisa = producao.id_projeto_pesquisa " +
						" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao ON area_concentracao.id_area_concentracao_programa = producao.id_area_concentracao_programa " +
						" WHERE producao.dh_exclusao IS NULL " +
						" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
						" AND tipo_producao.ID_TP_PRODUCAO <> " + TipoProducao.TRABALHO_CONCLUSAO; 
		
		if(idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(idInstituicao > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idInstituicao " +
		    	   "      OR IES.ID_INSTITUICAO_ENSINO = :idInstituicao) ";
		
		if(idRelacionamento > 0){
			sql += 	" AND producao.ID_PRODUCAO_INTELECTUAL IN ( " +
					" 	SELECT a.id_producao_intelectual " +
					"	FROM ppg_online.autor a " +
					"	WHERE a.id_producao_intelectual = producao.id_producao_intelectual " +
					"	AND a.id_rel_autor = :idRelacionamento " +
					" ) ";
		}
		
		if(!ValidatorUtil.isEmpty(idTipoProducao))
			sql += " AND tipo_producao.ID_TP_PRODUCAO = :idTipoProducao ";
		
		if(!ValidatorUtil.isEmpty(idSubTipoProducao))
			sql += " AND sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = :idSubTipoProducao ";
		
		sql += " ORDER BY tipo_producao.ID_TP_PRODUCAO, sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, producao.nm_producao, autor.nr_ordem ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idInstituicao > 0)
			q.setParameter("idInstituicao", idInstituicao);
		
		if(idRelacionamento > 0)
			q.setParameter("idRelacionamento", idRelacionamento);
		
		if(!ValidatorUtil.isEmpty(idTipoProducao))
			q.setParameter("idTipoProducao", idTipoProducao);
		
		if(!ValidatorUtil.isEmpty(idSubTipoProducao))
			q.setParameter("idSubTipoProducao", idSubTipoProducao);
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i=0;
			
			Producao producao = new Producao();
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String) obj[i++]);
			producao.setDataProducao((Date) obj[i++]);
			producao.setTrabalhoVinculado(((BigDecimal)obj[i++]).longValue() == 1);
			
			TipoProducao tipo = new TipoProducao();
			tipo.setId(((BigDecimal)obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			producao.setTipo(tipo);
			
			SubtipoProducao subtipo = new SubtipoProducao();
			subtipo.setId(((BigDecimal)obj[i++]).longValue());
			subtipo.setNome((String) obj[i++]);
			producao.setSubtipo(subtipo);
			
			LinhaPesquisa linhaPesquisa = new LinhaPesquisa();
			Object idLinhaPesquisa = obj[i++];
			if(idLinhaPesquisa != null){
				linhaPesquisa.setId(((BigDecimal)idLinhaPesquisa).longValue());
				linhaPesquisa.setNome((String) obj[i++]);
			}else
				i++;
			producao.setLinhaPesquisa(linhaPesquisa);
			
			ProjetoPesquisa projetoPesquisa = new ProjetoPesquisa();
			Object idProjeto = obj[i++];
			if(idProjeto != null){
				projetoPesquisa.setId(((BigDecimal)idProjeto).longValue());
				projetoPesquisa.setNome((String) obj[i++]);
			}else
				i++;
			producao.setProjeto(projetoPesquisa);
			
			AreaConcentracaoPrograma areaConcentracao = new AreaConcentracaoPrograma();
			Object idArea = obj[i++];
			if(idArea != null){
				areaConcentracao.setId(((BigDecimal)idArea).longValue());
				areaConcentracao.setNome((String) obj[i++]);
			}else
				i++;
			producao.setAreaConcentracao(areaConcentracao);
			
			AutorProducao autor = new AutorProducao();
			autor.setId(((BigDecimal)obj[i++]).longValue());
			autor.setNumeroOrdem(((BigDecimal)obj[i++]).longValue());
			
			autor.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			
			
			String tipoPapel = (String) obj[i++];
			if( ! ValidatorUtil.isEmpty(tipoPapel)) {
				autor.getRelacionamento().getSubPapel().getTipoPapel().setDescricao(tipoPapel);
			} else {
				autor.getRelacionamento().getSubPapel().getTipoPapel().setDescricao("Sem categoria");
			}
			
			BigDecimal idPessoa = ((BigDecimal)obj[i++]);
			String nomePessoa = (String) obj[i++];
			String nomePessoaAutor = (String) obj[i++];
			
			
			if(idPessoa != null){
				autor.getPessoa().setId(idPessoa.longValue());
				autor.getPessoa().setNmPessoa(nomePessoa);				
			} else {
				autor.getPessoa().setNmPessoa(nomePessoaAutor);
			}			
			
			
			Object idRelevancia = obj[i++];
			producao.setSelecionada(idRelevancia != null);
			
			boolean existeProducao = false;
			for(Producao p : producoes){
				if(p.getId() == producao.getId()){
					
					boolean existeAutor = false;
					for(AutorProducao a : p.getAutores()){
						if(a.getId() == autor.getId()){
							existeAutor= true;
							break;
						}
					}
					
					if(!existeAutor)
						p.getAutores().add(autor);
					
					existeProducao = true;
					break;
				}
			}
			
			if(!existeProducao){
				producao.getAutores().add(autor);
				producoes.add(producao);
			}
		}
		
		return producoes;
	}

	/**
	 * Retorna o número de produções de participantes de um determinado tipo de participação
	 * @param idPrograma
	 * @param idInstituicao
	 * @param idTipoParticipacao
	 * @param ano
	 * @return
	 */
	public long findTotalProducoesParticipantesExternos(long idInstituicao, long idPrograma, int ano, long idTipoParticipacao){
		String sql = " SELECT COUNT(DISTINCT producao.id_producao_intelectual) " +
				" FROM ppg_online.producao producao " +
				" JOIN ppg_online.autor autor on autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +

				//Participante Externo e ProgramaIES
				" JOIN ppg_online.participante_ppg_ies participante on participante.id_relacionamento = autor.id_rel_autor " +
				" JOIN ppg_gestao.programa_instituicao_ensino pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO = participante.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				" LEFT JOIN ppg_online.TP_PARTICIPACAO_PARTICIPANTE tipoParticipacaoParticipante on tipoParticipacaoParticipante.ID_PARTICIPANTE_PPG_IES = participante.ID_PARTICIPANTE_PPG_IES " +
				
				" WHERE producao.dh_exclusao IS NULL ";
		
		if(ano > 0){
			sql += " AND EXTRACT ( YEAR FROM producao.dt_producao ) = :ano ";
		}
		if( idPrograma > 0){
			sql += 	" AND pies.id_programa = :idPrograma " +
					" AND producao.id_programa = :idPrograma ";
		}
		if( idInstituicao > 0){
			sql += 	" AND pies.id_instituicao_ensino = :idInstituicao " +
					" AND producao.id_instituicao_ensino = :idInstituicao ";
		}
		if( idTipoParticipacao > 0 ) {
			sql += " AND tipoParticipacaoParticipante.ID_TP_PARTICIPACAO = :idTipoParticipacao ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		if( idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if( idInstituicao > 0){
			q.setParameter("idInstituicao", idInstituicao);
		}
		if( idTipoParticipacao > 0 ) {
			q.setParameter("idTipoParticipacao", idTipoParticipacao);
		}
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.longValue();
	}
	
	/**
	 * Recupera as {@link Producao} pela área de concentração
	 * 
	 * @param idAreaConcentracao
	 * @param idPrograma
	 * @return
	 */
	public List<Producao> findByAreaConcentracao (long idAreaConcentracao, long idPrograma){
		String sql = " SELECT DISTINCT prod.ID_PRODUCAO_INTELECTUAL, prod.nm_producao, prod.dt_producao, tipo.NM_TP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO " +
				" FROM ppg_online.producao prod " +
				" JOIN ppg_online.area_concentracao_programa area ON area.id_area_concentracao_programa = prod.id_area_concentracao_programa " +
				" JOIN ppg_online.tp_producao tipo ON tipo.ID_TP_PRODUCAO = prod.id_tp_producao " +
				" JOIN ppg_online.TP_SUBTP_PRODUCAO subTipo ON subTipo.ID_TP_SUBTP_PRODUCAO = prod.id_tp_subtp_producao " +
				" WHERE prod.dh_exclusao is NULL " ;
				
		if(idPrograma > 0)
			sql += " AND prod.id_programa = :idPrograma ";
		if(idAreaConcentracao > 0)
			sql += " AND area.id_area_concentracao_programa = :idAreaConcentracao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idAreaConcentracao > 0)
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i=0;	
			
			Producao p = new Producao();
			
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			p.setDataProducao((Date)obj[i++]);
			p.setTipo(new TipoProducao());
			p.getTipo().setNome((String)obj[i++]);
			p.setSubtipo(new SubtipoProducao());
			p.getSubtipo().setNome((String)obj[i++]);
			
			producoes.add(p);
		}
		return producoes;	
	}
	
	/**
	 * Método usado para buscar os valores de determinadas {@link Producao} passadas como parâmetro
	 * 
	 * @param idsProducao
	 * @return
	 */
	public HashMap<Long, List<ValorItemFormularioProducao>> findValoresItensByProducoes(Collection<Producao> producoes) {
		
		if( ValidatorUtil.isEmpty(producoes) ) {
			return new  LinkedHashMap<Long, List<ValorItemFormularioProducao>>();			
		}
		
		String hql = " SELECT producao.id, valor, listaItem.id,  listaItem.valor, item.id, " +
					 "		  item.label, tipoDado.id, listaValor, listaValItem, item.formulario.id, " +
					 "		  item.formulario.nome " +
				     " FROM ValorItemFormularioProducao valor " +
				     " INNER JOIN valor.producao producao " +
				     " LEFT JOIN valor.listaItem listaItem " +
				     " LEFT JOIN valor.item item WITH item.ativo = :ativo AND item.dataExclusao IS NULL " +
				     " LEFT JOIN item.tipoDado tipoDado " +
				     " LEFT JOIN item.listaValor listaValor " +
					 " LEFT JOIN listaValor.listaValoresItemFormulario listaValItem " +
				     " WHERE  " + SQLUtil.gerarStringInPersistDB("producao.id",producoes) +
				     " ORDER BY producao.id ASC, valor.item.numeroOrdem ASC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ativo", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		
		List<Object[]> lista = q.getResultList();
		
		HashMap<Long, List<ValorItemFormularioProducao>> resultado = new HashMap<Long, List<ValorItemFormularioProducao>>();
		
		for(Object[] obj: lista){
			int  i = 0;
			
			Long idProducao = parseLong(obj[i++]);
			
			if(ValidatorUtil.isEmpty(resultado.get(idProducao)))
				resultado.put(idProducao, new ArrayList<ValorItemFormularioProducao>());
			
			List<ValorItemFormularioProducao> valores = resultado.get(idProducao); 
					
			ValorItemFormularioProducao valor = (ValorItemFormularioProducao) obj[i++];
			
			if(valores.contains(valor))
				valor = valores.get(valores.indexOf(valor));
			else{
				
				if (valor.getValor() != null && valor.getValor().equals("null"))
					valor.setValor("-");
				
				if(obj[i] != null){
					valor.setListaItem(new ListaValorItemFormulario());
					valor.getListaItem().setId((Long)obj[i++]);
					valor.getListaItem().setValor((String)obj[i++]);
				}
				else
					i = i + 2;
				
				if(obj[i] != null){
					valor.getItem().setId((Long)obj[i++]);
					valor.getItem().setLabel((String)obj[i++]);
				}
				else
					i = i + 2;
				
				valor.getItem().getTipoDado().setId((Long)obj[i++]);
				valor.getItem().setListaValor((ListaValorItem)obj[i++]);
				
				if(ValidatorUtil.isNotEmpty(valor.getItem().getListaValor()) && ValidatorUtil.isEmpty(valor.getItem().getListaValor().getListaValoresItemFormulario()))
					valor.getItem().getListaValor().setListaValoresItemFormulario(new ArrayList<ListaValorItemFormulario>());
				
				ListaValorItemFormulario listValItem = (ListaValorItemFormulario)obj[i++]; 
				
				if(!ValidatorUtil.isEmpty(listValItem))
					valor.getItem().getListaValor().getListaValoresItemFormulario().add(listValItem);
				
				valor.getItem().setFormulario(new FormularioProducao());
				valor.getItem().getFormulario().setId(parseLong(obj[i++]));
				valor.getItem().getFormulario().setNome(parseString(obj[i++]));
				
				valores.add(valor);
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Retorna um mapa com os ids dos discentes e suas respectivas participacoes em {@link Producao}
	 * 
	 * @param idsRelacionamento
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public Map<Discente, Set<Producao>> findProducoesByDiscente(List<Discente> discentes, long idPrograma, int ano){

		String sql = 	" SELECT  producao.ID_PRODUCAO_INTELECTUAL,  producao.nm_producao,  tipo_producao.id_tp_producao,  tipo_producao.NM_TP_PRODUCAO, " +  
						" subtipo_producao.ID_TP_SUBTP_PRODUCAO, subtipo_producao.NM_TP_SUBTP_PRODUCAO,  producao.dt_producao,   " +
						" area.id_area_concentracao_programa, area.nm_area_concentracao_programa, " +
						" lp.id_linha_pesquisa, lp.nm_linha_pesquisa, pp.id_projeto_pesquisa, pp.nm_projeto, " +
						" ies.sg_instituicao_ensino, discente.id_discente " +
						
						" FROM ppg_online.producao producao   " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						
						//Área de concentração, Linha e Projeto
						" left JOIN ppg_online.area_concentracao_programa area ON area.id_area_concentracao_programa = producao.id_area_concentracao_programa " +  
						" LEFT JOIN ppg_online.linha_pesquisa lp ON lp.id_linha_pesquisa = producao.id_linha_pesquisa " +
						" LEFT JOIN ppg_online.projeto_pesquisa pp ON pp.id_projeto_pesquisa = producao.id_projeto_pesquisa " +
						
						//Tipo e Subtipo da produção
						" JOIN ppg_online.tp_producao tipo_producao ON producao.id_tp_producao = tipo_producao.id_tp_producao " +  
						" JOIN ppg_online.TP_SUBTP_PRODUCAO subtipo_producao ON subtipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +  
						
						//Autor
						" JOIN ppg_online.autor autor ON autor.id_producao_intelectual =  producao.ID_PRODUCAO_INTELECTUAL " +  
						" JOIN CORPORATIVO.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" JOIN PPG_ONLINE.discente_ies dis_ies ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
						" JOIN PPG_ONLINE.discente discente ON discente.id_discente = dis_ies.id_discente " +
						
						" WHERE producao.dh_exclusao IS NULL " +
						" AND " + SQLUtil.gerarStringInPersistDB("discente.id_discente", discentes) +
						" AND tipo_producao.id_tp_producao IN " + TipoProducao.getTiposProducao();
		
		if(idPrograma > 0){
			sql+= " AND producao.id_programa = :idPrograma ";
		}
		
		if(ano > 0) {
			sql+= " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
		}
			
		sql+= " ORDER BY tipo_producao.id_tp_producao, producao.nm_producao " ;

		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		
		if(ano > 0) {
			q.setParameter("ano", ano);
		}
			
		Map<Discente, Set<Producao>> mapa = new HashMap<Discente, Set<Producao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Producao producao = new Producao();
			producao.setInstituicaoEnsino(new InstituicaoEnsino());
			
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String)obj[i++]);
			
			TipoProducao tipoProducao = new TipoProducao();
			tipoProducao.setId(((BigDecimal)obj[i++]).longValue());
			tipoProducao.setNome((String)obj[i++]);
			
			SubtipoProducao subTipoProducao = new SubtipoProducao();
			subTipoProducao.setId(((BigDecimal)obj[i++]).longValue());
			subTipoProducao.setNome((String)obj[i++]);
			
			Date dataProducao = new Date();
			dataProducao = (Date)obj[i++];
			
			producao.setTipo(tipoProducao);
			producao.setSubtipo(subTipoProducao);
			producao.setDataProducao(dataProducao);
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			
			Object idArea = obj[i++];
			Object nmArea = obj[i++];
			if(idArea != null){
				area.setId(((BigDecimal)idArea).longValue());
				area.setNome((String)nmArea);
				producao.setAreaConcentracao(area);
			}
			
			LinhaPesquisa lp = new LinhaPesquisa();

			Object idLp = obj[i++];
			Object nmLp = obj[i++];
			if(idLp != null){
				lp.setId(((BigDecimal)idLp).longValue());
				lp.setNome((String)nmLp);
				producao.setLinhaPesquisa(lp);
			}
			
			ProjetoPesquisa pp = new ProjetoPesquisa();
			
			Object idPp =  obj[i++];
			Object nmPp = obj[i++];
			if(idPp != null){
				pp.setId(((BigDecimal)idPp).longValue());
				pp.setNome((String)nmPp);
				producao.setProjeto(pp);
			}
			
			producao.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			Discente discente = new Discente(parseLong(obj[i++]));
			
			if (!mapa.containsKey(discente)){
				mapa.put(discente, new LinkedHashSet<Producao>());
			}
			
			mapa.get(discente).add(producao);
		}
		
		return mapa;
	}
	
	/**
	 * Recupera todas as {@link Producao} intelectuais de acordo com uma lista de linha de pesquisa
	 * 
	 * @param idsLinhaPesquisa
	 * @return
	 */
	public Map<Long, List<Producao>> findByListaIdsLinha(List<Long> idsLinhaPesquisa, Integer anoReferencia){
		
		String sql = 	" SELECT distinct(producao.ID_PRODUCAO_INTELECTUAL), " +
						" producao.nm_producao, producao.dt_producao, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
						
						" programa.id_programa, programa.NM_PROGRAMA, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" pessoa_ies.nm_pessoa AS nome_pessoa_ies, linha_pesquisa.id_linha_pesquisa " +
						
						" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " + 
						
						//Autor
						" JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
						" JOIN ppg_online.linha_pesquisa linha_pesquisa ON linha_pesquisa.id_linha_pesquisa = producao.id_linha_pesquisa " ;
				
				sql +=	" WHERE producao.dh_exclusao IS NULL " +
						" AND producao.id_tp_producao <> :trabalhoConclusao " +
						" AND " + SQLUtil.gerarStringIn("linha_pesquisa.id_linha_pesquisa", idsLinhaPesquisa) ;
				
		if( ! ValidatorUtil.isEmpty(anoReferencia) ) {
			sql += " AND EXTRACT( YEAR FROM producao.dt_producao ) = :anoReferencia ";
		}
		
		
		sql += " ORDER BY producao.nm_producao " ;
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		
		if( ! ValidatorUtil.isEmpty(anoReferencia) ) {
			q.setParameter("anoReferencia",anoReferencia);
		}
		
		Map<Long, List<Producao>> mapa = new HashMap<Long, List<Producao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		long idProducaoAnterior = 0;
		for(Object[] obj : lista){
			int i = 0;
			
			if(idProducaoAnterior != ((BigDecimal)obj[i]).longValue()){
				Producao p = new Producao();
				p.setPrograma(new Programa());
				p.setInstituicaoEnsino(new InstituicaoEnsino());
				
				p.setId(((BigDecimal)obj[i++]).longValue());
				p.setNome((String)obj[i++]);
				p.setDataProducao((Date)obj[i++]);
				p.getTipo().setId(((BigDecimal)obj[i++]).longValue());
				p.getTipo().setNome((String)obj[i++]);
				p.getSubtipo().setId(((BigDecimal)obj[i++]).longValue());
				p.getSubtipo().setNome((String)obj[i++]);
				
				p.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
				p.getPrograma().setNome((String)obj[i++]);
				p.getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
				p.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
				p.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
				
				Long idLinhaPesquisa = ((BigDecimal)obj[i++]).longValue();
				
				if (!mapa.containsKey(idLinhaPesquisa))
					mapa.put(idLinhaPesquisa, new ArrayList<Producao>());
				
				mapa.get(idLinhaPesquisa).add(p);
				
				idProducaoAnterior = p.getId();
			}
		}
		
		return mapa;
	}
	
	/**
	 * Recupera os {@link Producao}
	 * de acordo com o nome do autor e o programa
	 * 
	 * @Param nomeProd
	 * @Param idDiscente
	 * @Param idPrograma
	 * @return
	  */
	public List<Producao> findProducaoByAutor(String nomeProd ,long idDiscente,long idPrograma){
		String sql = " select DISTINCT(producao.ID_PRODUCAO_INTELECTUAL), producao.NM_PRODUCAO , "+
					 " discente.ID_DISCENTE from PPG_ONLINE.PRODUCAO producao "+
				     " JOIN PPG_ONLINE.AUTOR autor "+
				     "  	ON autor.ID_PRODUCAO_INTELECTUAL=producao.ID_PRODUCAO_INTELECTUAL "+
				     " JOIN PPG_ONLINE.discente_ies dis_ies on dis_ies.id_relacionamento = autor.ID_REL_AUTOR " +
				     " JOIN PPG_ONLINE.DISCENTE discente "+
				     " 		ON discente.id_discente = dis_ies.id_discente "+
				     " WHERE discente.ID_DISCENTE = :idDiscente " +
				     " AND " + SQLUtil.gerarLikeSemAcentos("producao.NM_PRODUCAO", ":nmProd") + " "+
				     " AND producao.ID_PROGRAMA=:idPrograma "+
				     " AND producao.ID_TP_PRODUCAO !="+TipoProducao.TRABALHO_CONCLUSAO;
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("nmProd", "%"+nomeProd.toUpperCase()+"%");
		q.setParameter("idPrograma", idPrograma);
		
		List<Producao> producao = new ArrayList<Producao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj : result){
			int i=0;
			Producao prod = new Producao();
			prod.setId(((BigDecimal)obj[i++]).longValue());
			prod.setNome((String)obj[i++]);
			producao.add(prod);
		}
		
		
		return producao;
	}
	
	/**
	 * Realiza a consulta referente a produção intelectual no banco no portal público
	 * 
	 * @param idPrograma
	 * @param ano
	 * @param titulo
	 * @param autor
	 * @param idTipo
	 * @param idSubTipo
	 * @param paginacaoListagem
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<Producao> consultaPUBLICO(long idPrograma, int ano, String titulo, String autor, long idTipo, long idSubTipo, PaginacaoListagem paginacaoListagem) throws IOException, SQLException {
		String select = " SELECT distinct(producao.ID_PRODUCAO_INTELECTUAL), " +
				" producao.nm_producao, producao.dt_producao, " +
				" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
				" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO ";

		String sql = 	" FROM ppg_online.producao producao " +
				" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
				" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.id_tp_subtp_producao = producao.id_tp_subtp_producao " +
				
				//Autor
				" LEFT JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
				
				//Linha de Pesquisa e Área de Concentração de Programa				
				" LEFT JOIN ppg_online.linha_pesquisa linha ON producao.id_linha_pesquisa = linha.id_linha_pesquisa " +
				" LEFT JOIN ppg_online.area_concentracao_programa area ON producao.id_area_concentracao_programa = area.id_area_concentracao_programa ";
		
		sql += 	" WHERE producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
				" AND tipo_producao.id_tp_producao != :idTrabalhoConclusao ";	


		String sqlTitulo = " AND " + SQLUtil.gerarLikeSemAcentos("producao.nm_producao", "'%' || :titulo || '%'");
		
		String sqlAutor = " AND " + SQLUtil.gerarLikeSemAcentos("pessoa_autor.nm_pessoa", "'%' || :nomeAutor || '%'");
		String sqlTipo = " AND producao.id_tp_producao = :idTipo";
		String sqlSubTipo = " AND producao.id_tp_subtp_producao = :idSubTipo";
		
		
		Query q = null;
		
		String sqlGeral = sql;

		if(!titulo.isEmpty()){
			sqlGeral = sqlGeral + sqlTitulo;
		}
		
		if(!autor.isEmpty()){
			sqlGeral = sqlGeral + sqlAutor;
		}
		if(idTipo > 0){
			sqlGeral = sqlGeral + sqlTipo;
		}
		if(idSubTipo > 0){
			sqlGeral = sqlGeral + sqlSubTipo;
		}
		
		sqlGeral += " ORDER BY producao.nm_producao ";
		
		
		q = getEntityManager().createNativeQuery(select + sqlGeral);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("idTrabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(!titulo.isEmpty()){
			q.setParameter("titulo", titulo.toUpperCase());
		}
		if(!autor.isEmpty()){
			q.setParameter("nomeAutor", autor.toUpperCase());
		}
		if(idTipo > 0){
			q.setParameter("idTipo", idTipo);
		}
		if(idSubTipo > 0){
			q.setParameter("idSubTipo", idSubTipo);
		}
		
		if(paginacaoListagem != null){
			Query count = getEntityManager().createNativeQuery(" SELECT Count( distinct producao.id_producao_intelectual) " + sqlGeral);
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("ano", ano);
			count.setParameter("idTrabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			
			if(!titulo.isEmpty()){
				count.setParameter("titulo", titulo);
			}
			if(!autor.isEmpty()){
				count.setParameter("nomeAutor", autor.toUpperCase());
			}
			if(idTipo > 0){
				count.setParameter("idTipo", idTipo);
			}
			if(idSubTipo > 0){
				count.setParameter("idSubTipo", idSubTipo);
			}
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
		}
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Producao producao = new Producao();
			
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String) obj[i++]);
			producao.setDataProducao((Date) obj[i++]);
			TipoProducao tp = new TipoProducao(((BigDecimal)obj[i++]).longValue());
			tp.setNome((String) obj[i++]);
			producao.setTipo(tp);
			
			SubtipoProducao stp = new SubtipoProducao(((BigDecimal)obj[i++]).longValue());
			stp.setNome((String) obj[i++]);
			producao.setSubtipo(stp);
			
			if(!producoes.contains(producao))
				producoes.add(producao);
		}
		return producoes;
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Produções Intelectuais 
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoProducao (long ano, long idPrograma) {
		String select = "SELECT COUNT(DISTINCT producao.id_producao_intelectual) ";
		
		String sql = 	" FROM ppg_online.producao producao " +
				" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
				" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.id_tp_subtp_producao = producao.id_tp_subtp_producao " +
				
				//Autor
				" LEFT JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
				
				//Linha de Pesquisa e Área de Concentração de Programa				
				" LEFT JOIN ppg_online.linha_pesquisa linha ON producao.id_linha_pesquisa = linha.id_linha_pesquisa " +
				" LEFT JOIN ppg_online.area_concentracao_programa area ON producao.id_area_concentracao_programa = area.id_area_concentracao_programa ";
		
		sql += 	" WHERE producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
				" AND tipo_producao.id_tp_producao != :idTrabalhoConclusao ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("idTrabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Método responsável pela visualção de informações referente a Produção Intelectual no portal público
	 * 
	 * @param id
	 * @return
	 * @throws Exception
	 */
	public HashMap<String, Object> visualizarPUBLICO(long id) {

		String select = " SELECT distinct(producao.ID_PRODUCAO_INTELECTUAL), " +
				" producao.nm_producao, producao.dt_producao, " +
				" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
				" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
				" pessoaIes.nm_pessoa as nmIes, programa.nm_programa, programa.CD_PROGRAMA_SNPG, " +
				" area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.NM_LINHA_PESQUISA, projeto.nm_projeto, " +
				" formulario.nm_formulario_producao, formulario.id_formulario_producao, " +
				" autor.nr_ordem, autor.id_autor, " +
				" COALESCE(pessoa_autor.nm_pessoa, autor.nm_autor) as nm_autor, " +
				" CASE " + 
				"    WHEN(tipo.id_tipo_papel = 5)" + 
				"    THEN(UPPER(tipo.ds_tipo_papel || ' - ' || categoria.NM_CATEGORIA_DOCENTE))" + 
				"    " + 
				"    WHEN(tipo.id_tipo_papel = 3)" + 
				"    THEN(UPPER(tipo.ds_tipo_papel || ' - ' || grau.NM_GRAU_ACADEMICO))" + 
				"    " + 
				"    WHEN(tipo.id_tipo_papel = 307)" + 
				"    THEN(UPPER(tipo.ds_tipo_papel || ' - ' || grauEgresso.NM_GRAU_ACADEMICO))" + 
				"    " + 
				"    WHEN(tipo.id_tipo_papel = 295)" + 
				"    THEN('Pós-Doc')" + 
				"    " + 
				"    ELSE COALESCE(tipo.ds_tipo_papel, 'Sem categoria')" + 
				"  END AS categoria_autor ";
				

		String sql = 	" FROM ppg_online.producao producao " +
				" JOIN ppg_online.tp_producao tipo_producao " +
				"	ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
				" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao " +
				"	ON sub_tipo_producao.id_tp_subtp_producao = producao.id_tp_subtp_producao " +

				//Programa e Instituição Ensino
				" JOIN ppg_gestao.programa_ppg programa ON producao.id_programa = programa.id_programa" +
				" JOIN CORPORATIVO.instituicao_ensino ies on ies.ID_INSTITUICAO_ENSINO = producao.ID_INSTITUICAO_ENSINO " +  
				" JOIN CORPORATIVO.pessoa pessoaIes ON pessoaies.id_pessoa = ies.ID_INSTITUICAO_ENSINO " +
				
				//Formulario, Area, Linha e Projeto
				" LEFT JOIN ppg_online.formulario_producao formulario " +
				"	ON producao.id_tp_producao = formulario.id_tp_producao AND producao.id_tp_subtp_producao = formulario.id_tp_subtp_producao " +
				" LEFT JOIN ppg_online.area_concentracao_programa area" +
				"	ON producao.id_area_concentracao_programa = area.id_area_concentracao_programa" +
				" LEFT JOIN ppg_online.linha_pesquisa linha" +
				"	ON producao.id_linha_pesquisa = linha.id_linha_pesquisa" +
				" LEFT JOIN ppg_online.projeto_pesquisa projeto" +
				"	ON producao.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				
				//Autor
				" JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
				" LEFT JOIN corporativo.tipo_papel_pessoa tipo ON papel_pessoa.id_tipo_papel = tipo.id_tipo_papel " +
				
				" LEFT JOIN PPG_ONLINE.DOCENTE docente ON docente.ID_RELACIONAMENTO =  rel_pessoa.ID_RELACIONAMENTO " + 
				" AND docente.ID_PROGRAMA = programa.ID_PROGRAMA " + 
				" LEFT JOIN PPG_ONLINE.DOCENTE_CATEGORIA docenteCategoria ON docenteCategoria.ID_DOCENTE = docente.ID_DOCENTE " + 
				" AND ((producao.DT_PRODUCAO >= docenteCategoria.DT_INICIO AND  producao.DT_PRODUCAO <= docenteCategoria.DT_FIM) " + 
				" OR (producao.DT_PRODUCAO >= docenteCategoria.DT_INICIO AND  docenteCategoria.DT_FIM  is null)) " + 
				" LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = docenteCategoria.ID_CATEGORIA_DOCENTE " + 
				" LEFT JOIN PPG_ONLINE.EGRESSO egresso ON egresso.ID_RELACIONAMENTO = rel_pessoa.ID_RELACIONAMENTO " + 
				" LEFT JOIN PPG_ONLINE.DISCENTE dis ON dis.id_discente = egresso.id_discente " + 
				" LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grauEgresso ON grauEgresso.id_grau_academico = dis.id_grau_academico " + 
				" LEFT JOIN PPG_ONLINE.DISCENTE_IES disIes ON disIes.ID_RELACIONAMENTO = rel_pessoa.ID_RELACIONAMENTO " +
				" LEFT JOIN ppg_online.discente discente ON discente.ID_DISCENTE_IES_ATUAL = disIes.ID_DISCENTE_IES " + 
				" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
				
				" WHERE producao.ID_PRODUCAO_INTELECTUAL = :idProducao  " +
				" ORDER BY autor.nr_ordem" ;	

		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idProducao", id);
		
		HashMap<String, Object> producao = new HashMap<>();
		List<HashMap<String, Object>> autores = new ArrayList<>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		Object idFormulario = null;
		for(Object[] obj : lista){
			int i = 0;
			
			if(!producao.containsKey("idProducao")){
				producao.put("idProducao",((BigDecimal)obj[i++]).longValue());
				producao.put("nome",(String) obj[i++]);
				producao.put("data",(Date) obj[i++]);
				
				producao.put("idTipo", ((BigDecimal)obj[i++]).longValue());
				producao.put("nomeTipo", (String) obj[i++]);
				producao.put("idSubTipo", ((BigDecimal)obj[i++]).longValue());
				producao.put("nomeSubTipo", (String) obj[i++]);
				
				producao.put("ies", (String) obj[i++]);
				producao.put("nomePrograma", (String) obj[i++]);
				producao.put("codigoPrograma", (String) obj[i++]);
				
				producao.put("nomeArea", (String) obj[i++]);
				producao.put("nomeLinha", (String) obj[i++]);
				producao.put("nomeProjeto", (String) obj[i++]);
				
				producao.put("formulario", (String) obj[i++]);
				
				idFormulario = obj[i++];
			}else{
				i += 15;
			}
			
			HashMap<String, Object> autor = new HashMap<>();
			
			autor.put("numOrdemAutor", ((BigDecimal)obj[i++]).longValue());
			autor.put("idAutor",((BigDecimal)obj[i++]).longValue());
			autor.put("nomeAutor", (String) obj[i++]);
			autor.put("nivelCategoria", (String) obj[i++]);

			
			autores.add(autor);
		
		}
		producao.put("autores", autores);
		if(idFormulario  != null){
			List<ValorItemFormularioProducao> items = this.findValoresItens((long)producao.get("idProducao"));
			
			List<HashMap<String, Object>> valores = new ArrayList<HashMap<String, Object>>();
			
			for(ValorItemFormularioProducao it: items){
				HashMap<String, Object> val = new HashMap<String, Object>();
				val.put("label", it.getItem().getLabel());
				val.put("valor", it);
				valores.add(val);
			}
			producao.put("valores", valores);
			
		}
		return producao;
		
	}
	
	public List<Producao> findByProgramaDataProducao(long idPrograma, Date dataProducao, boolean incluirEgressoPosDoc, PaginacaoListagem paginacao){
		
		String projecaoBase = " SELECT producao.ID_PRODUCAO_INTELECTUAL ";
		
		String sqlBase = " FROM PPG_ONLINE.PRODUCAO producao ";
		
		String whereBase = " WHERE producao.ID_PROGRAMA = :idPrograma " +
				 "	AND producao.ID_TP_PRODUCAO <> :trabalhoConclusao " +
				 "	AND producao.DH_EXCLUSAO IS NULL " +
				 "	AND TRUNC(producao.DT_PRODUCAO) >= :dataProducao ";
		
		String orderBase = " ORDER BY producao.ID_TP_PRODUCAO, producao.ID_TP_SUBTP_PRODUCAO, producao.NM_PRODUCAO ";
		
		String projecao = " SELECT producao.ID_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, producao.DT_PRODUCAO, tipo.NM_TP_PRODUCAO, subTipo.NM_TP_SUBTP_PRODUCAO," +
				 		  "		  area.ID_AREA_CONCENTRACAO_PROGRAMA, area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.ID_LINHA_PESQUISA, linha.NM_LINHA_PESQUISA, projeto.ID_PROJETO_PESQUISA, projeto.NM_PROJETO, " +
				 		  "		  COALESCE(rel_pessoa.id_tipo_relacionamento, 0) as id_tipo_rel, COALESCE(autor.ID_REL_AUTOR, 0) as id_rel, COALESCE(pessoa_autor.id_pessoa, 0) as id_pess, COALESCE(pessoa_autor.nm_pessoa, autor.NM_AUTOR) as nome_autor ";
		
		String join = "	JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
				 	  "	JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subTipo ON subTipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO " +
				 	  "	JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
					  "		AND autor.nr_ordem = ( " +
					  "			SELECT MIN(principal.nr_ordem) " +
					  "			FROM ppg_online.autor principal " +
					  "			WHERE principal.id_producao_intelectual = autor.id_producao_intelectual) " +
					  "	LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR  " +
					  "	LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel  " +
					  "	LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
					  "	LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA " +
					  "	LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA " +
					  "	LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA ";
		
		Query q = null;
		
		if (paginacao != null){
			
			String sql = projecaoBase+sqlBase+whereBase+orderBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			count.setParameter("dataProducao", dataProducao, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql);
			base.setParameter("idPrograma", idPrograma);
			base.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			base.setParameter("dataProducao", dataProducao, TemporalType.DATE);
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+" WHERE "+SQLUtil.gerarStringIn("producao.ID_PRODUCAO_INTELECTUAL", ids)+orderBase);
		} else {
		
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+orderBase);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			q.setParameter("dataProducao", dataProducao, TemporalType.DATE);
		}
		List<Object[]> lista = q.getResultList();
		List<Producao> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			Producao producao = new Producao(parseLong(obj[i++]));
			producao.setNome(parseString(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			producao.setTipo(new TipoProducao(0));
			producao.getTipo().setNome(parseString(obj[i++]));
			producao.setSubtipo(new SubtipoProducao(0));
			producao.getSubtipo().setNome(parseString(obj[i++]));
			producao.setAreaConcentracao(new AreaConcentracaoPrograma(parseLong(obj[i++])));
			producao.getAreaConcentracao().setNome(parseString(obj[i++]));
			producao.setLinhaPesquisa(new LinhaPesquisa());
			producao.getLinhaPesquisa().setId(parseLong(obj[i++]));
			producao.getLinhaPesquisa().setNome(parseString(obj[i++]));
			producao.setProjeto(new ProjetoPesquisa(parseLong(obj[i++])));
			producao.getProjeto().setNome(parseString(obj[i++]));
			producao.setAutorPrincipal(new AutorProducao());
			Long idTipoRel = parseLong(obj[i++]);
			if (idTipoRel != TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO && idTipoRel != TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC) {
				producao.getAutorPrincipal().setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
				producao.getAutorPrincipal().setPessoa(new PessoaFisica(parseLong(obj[i++])));
				producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[i++]));
			}
			
			resultado.add(producao);
			
		}
		
		return resultado;
		
	}
	
	/**
	 * Retorna o total de {@link Producao} por tipo de relacionamento pessoa.
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @param discente
	 * @return
	 * 
	 * 21/07/21 - Redmine 
	 * 
	 */
	public HashMap<TipoProducao, Long> findTotalProducoesTipoRelacionamentoPessoa(long idPrograma, long idIes, int anoReferencia, long tipoRelacionamentoPessoa) {
		
		String sql = 	" SELECT tipo.ID_TP_PRODUCAO, tipo.NM_TP_PRODUCAO, COUNT(DISTINCT producao.id_producao_intelectual) " +
						
						" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo on tipo.ID_TP_PRODUCAO = producao.id_tp_producao " +
						
						" WHERE  producao.dh_exclusao IS NULL " +
						" AND producao.id_programa = :idPrograma " +
						" AND :anoReferencia = EXTRACT( YEAR FROM producao.dt_producao )";
		
		if(idIes > 0)
			sql += " AND producao.id_instituicao_ensino = :idIes ";
		
		//if(discente){	
			sql += 	" AND EXISTS ( SELECT 1 " +
					"                FROM ppg_online.autor autor " +
					"				 JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = autor.ID_REL_AUTOR "+					
					"               WHERE autor.id_producao_intelectual = producao.id_producao_intelectual " +
					"                 AND relPessoa.id_tipo_relacionamento = :idTipoRelacionamento " +
					"  	          )"; 			
		//}else{
		//	sql +=  " AND NOT EXISTS ( SELECT 1 "+ 
	    //            "                    FROM ppg_online.autor autor " + 
	    //            "					 JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = autor.ID_REL_AUTOR " + 
	    //            "	                WHERE autor.id_producao_intelectual = producao.id_producao_intelectual "+
		//			"                     AND relPessoa.id_tipo_relacionamento = :idTipoRelacionamento " + 
		//			"				  ) "+ 
		//			" AND EXISTS ( SELECT 1 "+ 
	    //           "                FROM ppg_online.autor autor "+
	    //            "                JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = autor.ID_REL_AUTOR "+ 
	  	//		    "                WHERE autor.id_producao_intelectual = producao.id_producao_intelectual "+
		//			 "                 AND relPessoa.id_tipo_relacionamento <> :idTipoRelacionamento " +
		//			"   					OR relPessoa.id_relacionamento IS NULL "+ 
		//		    "			 ) "; 			
		//}
		
		sql += " GROUP by tipo.ID_TP_PRODUCAO, tipo.NM_TP_PRODUCAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);		
		q.setParameter("anoReferencia", anoReferencia);
		//q.setParameter("idTipoRelacionamento", TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO);
		q.setParameter("idTipoRelacionamento", tipoRelacionamentoPessoa);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);

		
		HashMap<TipoProducao, Long> map = new HashMap<TipoProducao, Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TipoProducao tipo = new TipoProducao(parseLong(obj[i++]));
			tipo.setNome(parseString(obj[i++]));
			
			map.put(tipo, parseLong(obj[i++]));
		}
		
		return map;
	}
	
	public boolean existeProducaoByLinhaEProjetoPesquisa(long idLinha, long idProjeto) {
		String sql = "SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL " + 
				" FROM ppg_online.producao producao   " + 
				" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao   " + 
				" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao   " + 
				" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa   " + 
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino   " + 
				" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino     " + 
				" WHERE producao.dh_exclusao IS NULL   " + 
				" AND producao.id_projeto_pesquisa = :idProjeto " + 
				" AND producao.id_linha_pesquisa = :idLinha ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProjeto", idProjeto);
		q.setParameter("idLinha", idLinha);
		
		return ValidatorUtil.isNotEmpty(q.getResultList()) ? true : false;
	}
}
