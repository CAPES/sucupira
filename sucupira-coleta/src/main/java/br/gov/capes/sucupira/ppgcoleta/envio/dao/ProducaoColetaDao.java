package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por realizar as consultas projetadas das produçães intelectuais no envio do 
 * coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class ProducaoColetaDao extends GenericDao{
	
	/**
	 * Recupera todas as produçães intelectuais de acordo com o {@link Programa}
	 * 
	 * @see ProducaoIntelectualHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Producao> findByPrograma(int ano, long idPrograma, long idInstituicaoEnsino){
		String sql = "SELECT producao.id_producao_intelectual, producao.nm_producao, producao.dt_producao, producao.IN_TRAB_VINCULADO, " +
				" producao.in_consistencia, ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +

				//Contexto
				" area_concentracao.id_area_concentracao_programa, area_concentracao.nm_area_concentracao_programa," +
				" area_concentracao.dh_inicio as dh_inicio_area, area_concentracao.dh_fim as dh_fim_area, " +
				" linha_pesquisa.id_linha_pesquisa, linha_pesquisa.nm_linha_pesquisa, " +
				" linha_pesquisa.dh_inicio as dh_inicio_linha, linha_pesquisa.dh_fim as dh_fim_linha, " +
				" projeto_pesquisa.id_projeto_pesquisa, projeto_pesquisa.nm_projeto, projeto_pesquisa.dt_inicio as dt_inicio_projeto, " +

				" tipoProducao.id_tp_producao, tipoProducao.nm_tp_producao, " +
				" tipoProducao.dt_fim AS dataFimTipoProducao, subTipoProducao.id_tp_subtp_producao, " +
				" subTipoProducao.nm_tp_subtp_producao, subTipoProducao.IN_ATIVO, " +

				//Autor
				" COALESCE(autor.id_autor, 0), COALESCE(autor.id_rel_autor, 0), " +
				" COALESCE(rel.id_tipo_relacionamento, 0), COALESCE(papel.id_tipo_papel, 0), COALESCE(autor.nr_ordem, 0), " +
				" COALESCE(pessoa.id_pessoa, 0), COALESCE(pessoa.nm_pessoa, ''), " +
				" COALESCE(autor.NM_AUTOR, ''), COALESCE(autor.NM_ABNT_AUTOR, ''), " +
				" COALESCE(area_conhecimento.id_area_conhecimento, 0), COALESCE(area_conhecimento.nm_area_conhecimento, ''), " +
				" COALESCE(natureza_atuacao.id_natureza_atuacao, 0), COALESCE(natureza_atuacao.nm_natureza_atuacao, ''), " +
				" COALESCE(pais.id_pais, 0), COALESCE(pais.nm_pais, ''), egresso.id_egresso, egresso.an_egresso, prod.dt_producao as dt_titulacao_egresso " +

				" FROM ppg_online.producao producao " +
				" JOIN ppg_online.tp_producao tipoProducao ON producao.id_tp_producao = tipoProducao.id_tp_producao " +
				" JOIN ppg_online.tp_subtp_producao subTipoProducao ON producao.id_tp_subtp_producao = subTipoProducao.id_tp_subtp_producao " +
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
				" LEFT JOIN ppg_online.autor autor ON producao.id_producao_intelectual = autor.id_producao_intelectual " +


				//Contexto
				" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao ON area_concentracao.id_area_concentracao_programa = producao.id_area_concentracao_programa " +
				" LEFT JOIN ppg_online.linha_pesquisa linha_pesquisa ON linha_pesquisa.id_linha_pesquisa = producao.id_linha_pesquisa " +
				" LEFT JOIN ppg_online.projeto_pesquisa projeto_pesquisa ON projeto_pesquisa.id_projeto_pesquisa = producao.id_projeto_pesquisa " +

				//Autor sem categoria
				" LEFT JOIN corporativo.area_conhecimento area_conhecimento ON area_conhecimento.id_area_conhecimento = autor.id_area_conhecimento " +
				" LEFT JOIN ppg_online.natureza_atuacao natureza_atuacao ON natureza_atuacao.id_natureza_atuacao = autor.id_natureza_atuacao " +
				" LEFT JOIN corporativo.pais pais ON pais.id_pais = autor.id_pais " +

				//RelacionamentoPessoa
				" LEFT JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = autor.id_rel_autor " +
				" LEFT JOIN corporativo.papel_pessoa papel on papel.id_papel_pessoa = rel.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = papel.id_pessoa " +
                " left join PPG_ONLINE.egresso egresso on rel.id_relacionamento = egresso.id_relacionamento " +
                " AND egresso.ID_PROGRAMA = :idPrograma " +
                " left join PPG_ONLINE.producao prod on prod.id_producao_intelectual = egresso.id_trabalho_conclusao " +



				" WHERE producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND tipoProducao.id_tp_producao != :tipo " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
		
		if(idInstituicaoEnsino > 0)
			sql += " AND producao.id_instituicao_ensino = :idInstituicaoEnsino ";

		
		sql += " ORDER BY producao.nm_producao, prod.dt_producao asc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("ano", ano);
		
		if(idInstituicaoEnsino > 0)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		for(int i = 0; i < lista.size(); i++){
			Producao producao = new Producao();
			
			AutorProducao autor = new AutorProducao();
			autor.setRelacionamento(new RelacionamentoPessoa());
			autor.getRelacionamento().setSubPapel(new PapelPessoa());
			autor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			autor.setAreaConhecimento(new AreaConhecimento());
			autor.setNaturezaAtuacao(new NaturezaAtuacao());
			autor.setPais(new Pais());

			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			producao.setId(((BigDecimal)obj[j++]).longValue());
			producao.setNome((String)obj[j++]);
			producao.setDataProducao((Date)obj[j++]);
			producao.setTrabalhoVinculado(((BigDecimal)obj[j++]).longValue() == 1);
			producao.setConsistente(((BigDecimal)obj[j++]).longValue() == 1);
			producao.setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));
			producao.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			
			producao.getAreaConcentracao().setId(parseLong(obj[j++]));
			producao.getAreaConcentracao().setNome(parseString(obj[j++]));
			producao.getAreaConcentracao().setDataInclusao(parseDate(obj[j++]));
			producao.getAreaConcentracao().setDataExclusao(parseDate(obj[j++]));
			
			producao.getLinhaPesquisa().setId(parseLong(obj[j++]));
			producao.getLinhaPesquisa().setNome(parseString(obj[j++]));
			producao.getLinhaPesquisa().setDhInicio(parseDate(obj[j++]));
			producao.getLinhaPesquisa().setDhFim(parseDate(obj[j++]));
			
			producao.getProjeto().setId(parseLong(obj[j++]));
			producao.getProjeto().setNome(parseString(obj[j++]));
			producao.getProjeto().setDataInicio(parseDate(obj[j++]));
			
			producao.getTipo().setId(((BigDecimal)obj[j++]).longValue());
			producao.getTipo().setNome((String)obj[j++]);
			Object dataFimTipo = obj[j++];
			producao.getTipo().setDataFim(dataFimTipo != null ? (Date)dataFimTipo : null);
			
			producao.getSubtipo().setId(((BigDecimal)obj[j++]).longValue());
			producao.getSubtipo().setNome((String)obj[j++]);
			producao.getSubtipo().setInAtivo(((BigDecimal)obj[j++]).intValue() == 1);
			
			autor.setId(((BigDecimal)obj[j++]).longValue());
			autor.getRelacionamento().setId(((BigDecimal)obj[j++]).longValue());
			autor.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			autor.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(((BigDecimal)obj[j++]).longValue()));
			autor.setNumeroOrdem(((BigDecimal)obj[j++]).longValue());

			autor.getPessoa().setId(parseLong(obj[j++]));
			autor.getPessoa().setNmPessoa((String)obj[j++]);
			autor.setNomeAutor((String)obj[j++]);
			autor.setNomeAbntAutor((String)obj[j++]);
			autor.getAreaConhecimento().setId(((BigDecimal)obj[j++]).longValue());
			autor.getAreaConhecimento().setNome((String)obj[j++]);
			autor.getNaturezaAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			autor.getNaturezaAtuacao().setDenominacao((String)obj[j++]);
			autor.getPais().setId(((BigDecimal)obj[j++]).longValue());
			autor.getPais().setNmPais((String)obj[j++]);

			Long idEgresso = (parseLong(obj[j++]));
            Integer anoEgresso = (parseInteger(obj[j++]));
            Date dataTitulacao = (parseDate(obj[j++]));


            if(ValidatorUtil.isNotEmpty(idEgresso)) {
                autor.setEgresso(new Egresso());
                autor.getEgresso().setId(idEgresso);
                autor.getEgresso().setAno(anoEgresso);
                autor.getEgresso().setDataTitulacao(dataTitulacao);
            }

			
			
			if(!producoes.contains(producao))
				producoes.add(producao);
			
			producao = producoes.get(producoes.indexOf(producao));
			
			if(!ValidatorUtil.isEmpty(autor) && !producao.getAutores().contains(autor))
				producao.getAutores().add(autor);
			
		}
		
		return producoes;
	}
	
	/**
	 * Recupera apenas alguns dados das produçães intelectuais de acordo com o {@link Programa} 
	 * para exibi-los na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Producao> findViewByPrograma(long idPrograma, int ano){
		String sql = "SELECT producao.id_producao_intelectual, producao.nm_producao, " +
				"producao.dt_producao, tipoProducao.id_tp_producao, tipoProducao.nm_tp_producao, " +
				"subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"COALESCE(autor.id_autor, 0), autor.nr_ordem, autor.NM_AUTOR, pessoa.nm_pessoa " +
				"FROM ppg_online.producao producao " +
				"JOIN ppg_online.tp_producao tipoProducao " +
				"	ON producao.id_tp_producao = tipoProducao.id_tp_producao " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON producao.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				
				//Autor Principal
				" LEFT JOIN ppg_online.autor autor ON producao.id_producao_intelectual = autor.id_producao_intelectual " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub.id_pessoa " +
				
				" WHERE producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND tipoProducao.id_tp_producao != :tipo " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
				" AND producao.in_consistencia = :inConsistencia " +
				" ORDER BY producao.nm_producao, autor.nr_ordem";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("inConsistencia", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Producao> producoes = new ArrayList<Producao>();
		
		for(int i = 0; i < lista.size(); i++){
			Producao producao = new Producao();
			producao.setAutorPrincipal(new AutorProducao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			producao.setId(((BigDecimal)obj[j++]).longValue());
			producao.setNome((String)obj[j++]);
			producao.setDataProducao((Date)obj[j++]);
			producao.getTipo().setId(((BigDecimal)obj[j++]).longValue());
			producao.getTipo().setNome((String)obj[j++]);
			producao.getSubtipo().setId(((BigDecimal)obj[j++]).longValue());
			producao.getSubtipo().setNome((String)obj[j++]);
			
			if(obj[j] != null){
				producao.getAutorPrincipal().setId(((BigDecimal)obj[j++]).longValue());
				producao.getAutorPrincipal().setNumeroOrdem(((BigDecimal)obj[j++]).longValue());
				producao.getAutorPrincipal().setNomeAutor((String)obj[j++]);
				
				if(producao.getAutorPrincipal().getNomeAutor() == null)
					producao.getAutorPrincipal().setNomeAutor((String)obj[j++]);
			}
			
			if(!producoes.contains(producao))
				producoes.add(producao);
		}
		
		return producoes;
	}
	
	/**
	 * Responsável por recuperar os dados do fomulário de uma produção
	 * 
	 * @see ProducaoIntelectualHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsProducao
	 * @return
	 */
	public HashMap<Long, FormularioProducao> findDadosFormulario(Collection<Long> idsProducao){
		String sql = 	" SELECT producao.id_producao_intelectual, formulario.id_formulario_producao, " +
						" formulario.NM_FORMULARIO_PRODUCAO, formulario.dh_fim AS fimForm, item.id_item_formulario_producao, " +
						" item.nr_ordem AS ordemItem, item.ds_titulo_item, item.ds_mascara, item.in_obrigatorio, " +
						" tipoDadoItem.id_tipo_dado_item_formulario, tipoDadoItem.ds_classe, " +
						
						//Lista Autocomplete/Combo
						" COALESCE(item.id_lista, 0) as id_lista_auto, lista_item_auto.ds_classe as ds_classe_auto, " +
						
						//Valor do item
						" COALESCE(valorItem.id_item_form_producao_valor, 0) as id_valor_item, valorItem.tx_valor, " +
						" COALESCE(valorItem.id_valor_classe, 0) as id_valor_classe, " +
						
						//Lista Exclusiva Combo
						" COALESCE(valorItem.ID_LISTA, 0) as id_lista, COALESCE(valorItem.ID_LISTA_ITEM, 0) as id_lista_item, " +
						" lista_item.ds_classe as ds_class_lista_item, lista_item.ds_valor_item_lista " +
		
						" FROM ppg_online.producao producao " +
						" JOIN ppg_online.item_form_producao_valor valorItem ON producao.ID_PRODUCAO_INTELECTUAL = valorItem.ID_PRODUCAO_INTELECTUAL " +
						" JOIN ppg_online.item_formulario_producao item ON valorItem.ID_ITEM_FORMULARIO_PRODUCAO = item.ID_ITEM_FORMULARIO_PRODUCAO " +
						" JOIN ppg_online.formulario_producao formulario ON formulario.ID_FORMULARIO_PRODUCAO = item.ID_FORMULARIO_PRODUCAO " +
						" JOIN ppg_online.tipo_dado_item_formulario tipoDadoItem ON item.id_tipo_dado_item_formulario = tipoDadoItem.id_tipo_dado_item_formulario " +
						
						//Lista Autocomplete/Combo
						" LEFT JOIN ppg_online.lista lista_auto ON lista_auto.id_lista = item.id_lista " +
						" LEFT JOIN ppg_online.lista_item lista_item_auto ON lista_item_auto.id_lista = lista_auto.id_lista " + 
						
						//Lista Exclusiva Combo
						" LEFT JOIN ppg_online.lista_item lista_item ON lista_item.ID_LISTA_ITEM = valorItem.ID_LISTA_ITEM " +
						" LEFT JOIN ppg_online.lista lista ON lista.ID_LISTA = valorItem.ID_LISTA " +
						" WHERE item.IN_ATIVO = :ativo " +
						" AND item.DH_EXCLUSAO IS NULL " +
						" AND " + SQLUtil.gerarStringIn("producao.id_producao_intelectual", idsProducao);
		
		              
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		
		HashMap<Long, FormularioProducao> mapa = new HashMap<Long, FormularioProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			FormularioProducao formulario = new FormularioProducao();
			formulario.setItens(new ArrayList<ItemFormularioProducao>());

			ItemFormularioProducao item = new ItemFormularioProducao();
			item.setListaValor(new ListaValorItem());
			item.setValorItem(new ValorItemFormularioProducao());
			item.getValorItem().setListaValorItem(new ListaValorItem());
			item.getValorItem().setListaItem(new ListaValorItemFormulario());
			item.getValorItem().getListaItem().setListaValorItem(new ListaValorItem());
			
			long idProducao = ((BigDecimal)obj[i++]).longValue();
			
			formulario.setId(((BigDecimal)obj[i++]).longValue());
			formulario.setNome((String)obj[i++]);
			formulario.setDataFim((Date)obj[i++]);
			
			item.setId(((BigDecimal)obj[i++]).longValue());
			item.setNumeroOrdem(((BigDecimal)obj[i++]).longValue());
			item.setLabel((String)obj[i++]);
			item.setMascara((String)obj[i++]);
			item.setObrigatorio(((BigDecimal)obj[i++]).longValue() == 1);
			
			item.getTipoDado().setId(((BigDecimal)obj[i++]).longValue());
			item.getTipoDado().setClasse((String)obj[i++]);
			
			item.getListaValor().setId(((BigDecimal)obj[i++]).longValue());
			item.getListaValor().setClasseListaItem((String)obj[i++]);

			item.getValorItem().setId(((BigDecimal)obj[i++]).longValue());
			if(item.getValorItem().getId() > 0){
				item.getValorItem().setValor((String)obj[i++]);
				item.getValorItem().setIdValorClasse(((BigDecimal)obj[i++]).longValue());
				
				item.getValorItem().getListaValorItem().setId(((BigDecimal)obj[i++]).longValue());
				item.getValorItem().getListaItem().setId(((BigDecimal)obj[i++]).longValue());
				item.getValorItem().getListaItem().setClasse((String)obj[i++]);
				item.getValorItem().getListaItem().setValor((String)obj[i++]);
			}
			
			if(!mapa.containsKey(idProducao))
				mapa.put(idProducao, formulario);

			if(item.getId() > 0 && !mapa.get(idProducao).getItens().contains(item))
				mapa.get(idProducao).getItens().add(item);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de produçães intelectuais do {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano){
		try {
			String sql = "SELECT COUNT(producao.id_producao_intelectual) " +
					" FROM ppg_online.producao producao " +
					" WHERE producao.dh_exclusao IS NULL " +
					" AND producao.id_programa = :idPrograma " +
					" AND producao.id_tp_producao != :tipo " +
					" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
					" AND producao.in_consistencia = :inConsistencia ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("tipo", TipoProducao.TRABALHO_CONCLUSAO);
			q.setParameter("ano", ano);
			q.setParameter("inConsistencia", Boolean.TRUE);
			
			Long qtdProducoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdProducoes;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
