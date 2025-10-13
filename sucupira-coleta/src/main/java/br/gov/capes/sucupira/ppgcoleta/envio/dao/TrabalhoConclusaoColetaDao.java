package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AtividadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoEntidadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoExpectativaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por realizar as consultas projetadas de trabalhos de conclusão no envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class TrabalhoConclusaoColetaDao extends GenericDao{
	
	/**
	 * Recupera todos os {@link TrabalhoConclusao} de acordo com o programa
	 * 
	 * @see TrabalhoConclusaoHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<TrabalhoConclusao> findByPrograma(int ano, long idPrograma, long idInstituicaoEnsino) throws IOException, SQLException{
		String sql = "SELECT trabalho.id_trabalho_conclusao, producao.nm_producao, producao.dt_producao, " +
				"trabalho.tx_resumo, trabalho.tx_palavra_chave, trabalho.tx_abstract, trabalho.tx_keyword, " +
				"trabalho.qt_volume, COALESCE(trabalho.qt_pagina,0), trabalho.ds_biblioteca_depositaria, " +
				"producao.in_consistencia, COALESCE(trabalho.id_documento, 0), trabalho.IN_DIVULGACAO_AUTORIZADA, " +
				"ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
				
				//Contexto
				" area_concentracao.id_area_concentracao_programa, area_concentracao.nm_area_concentracao_programa," +
				" area_concentracao.dh_inicio as dh_inicio_area, area_concentracao.dh_fim as dh_fim_area, " +
				" linha_pesquisa.id_linha_pesquisa, linha_pesquisa.nm_linha_pesquisa, " +
				" linha_pesquisa.dh_inicio as dh_inicio_linha, linha_pesquisa.dh_fim as dh_fim_linha, " +
				" projeto_pesquisa.id_projeto_pesquisa, projeto_pesquisa.nm_projeto, projeto_pesquisa.dt_inicio as dt_inicio_projeto, " +
				
				"COALESCE(idioma.id_idioma,0), COALESCE(idioma.nm_idioma, ''), " +
				
				"trabalho.in_trabalho_mesma_area, tipoProducao.id_tp_producao, tipoProducao.nm_tp_producao, " +
				"subTipoProducao.id_tp_subtp_producao, subTipoProducao.nm_tp_subtp_producao, " +
				
				"COALESCE(atividadeAtuacao.id_atividade_atuacao,0), COALESCE(atividadeAtuacao.tp_vinculo,0), " +
				"COALESCE(entidadeAtuacao.id_tipo_entidade,0), COALESCE(entidadeAtuacao.nm_tipo_entidade,''), " +
				"COALESCE(expectativaAtuacao.id_tp_expectativa_atuacao,0), COALESCE(expectativaAtuacao.nm_expectativa_atuacao,''), " +
				"expectativaAtuacao.dh_fim, " +
				
				" autor.id_autor, autor.id_rel_autor, relPessoaAutor.id_tipo_relacionamento as id_tp_rel_autor, " +
				" pessoa_autor.id_pessoa as id_pessoa_autor, pessoa_autor.nm_pessoa as nm_pessoa_autor, " +
				" autor.nr_ordem, COALESCE(orientador.id_trabalho_conc_orientador,0), COALESCE(orientacao.id_orientacao, 0), " +
				" COALESCE(orientacao.id_rel_orientador,0) as id_rel_orientador, COALESCE(relOrientador.id_tipo_relacionamento, 0) as id_tp_rel_ori, " +
				" COALESCE(pessoaOrientador.nm_pessoa,'') as nm_orientador, " +
				" COALESCE(orientador.in_principal,0), trabalho.IN_ORIEN_PRINCIPAL_PART_BANCA " +
				
				" FROM ppg_online.trabalho_conclusao trabalho " +
				
				//Produção, Tipo e SubTipo
				" JOIN ppg_online.producao producao ON producao.id_producao_intelectual = trabalho.id_trabalho_conclusao " +
				" JOIN ppg_online.tp_producao tipoProducao ON producao.id_tp_producao = tipoProducao.id_tp_producao " +
				" JOIN ppg_online.tp_subtp_producao subTipoProducao ON producao.id_tp_subtp_producao = subTipoProducao.id_tp_subtp_producao " +
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
				
				//Contexto
				" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao ON area_concentracao.id_area_concentracao_programa = producao.id_area_concentracao_programa " +
				" LEFT JOIN ppg_online.linha_pesquisa linha_pesquisa ON linha_pesquisa.id_linha_pesquisa = producao.id_linha_pesquisa " +
				" LEFT JOIN ppg_online.projeto_pesquisa projeto_pesquisa ON projeto_pesquisa.id_projeto_pesquisa = producao.id_projeto_pesquisa " +
				
				//Autor, Orientação do trabalho
				" LEFT JOIN ppg_online.autor autor ON producao.id_producao_intelectual = autor.id_producao_intelectual " +
				" LEFT JOIN corporativo.relacionamento_pessoa relPessoaAutor ON relPessoaAutor.id_relacionamento = autor.id_rel_autor " +
				" LEFT JOIN corporativo.papel_pessoa sub_papel_autor ON sub_papel_autor.id_papel_pessoa = relPessoaAutor.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = sub_papel_autor.id_pessoa " +
				" LEFT JOIN ppg_online.trabalho_conclusao_orientacao orientador ON trabalho.id_trabalho_conclusao = orientador.id_trabalho_conclusao " +
				" LEFT JOIN ppg_online.orientacao orientacao ON (" +
				"	orientador.id_orientacao = orientacao.id_orientacao  " +
				" 	AND orientacao.dh_exclusao is null " +
				" ) " +
				" LEFT JOIN corporativo.relacionamento_pessoa relOrientador ON relOrientador.id_relacionamento = orientacao.id_rel_orientador " +
				" LEFT JOIN corporativo.papel_pessoa subPapelOri ON subPapelOri.id_papel_pessoa = relOrientador.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoaOrientador ON pessoaOrientador.id_pessoa = subPapelOri.id_pessoa " +
				
				//Atividade, Expectativa de Atuação
				" LEFT JOIN ppg_online.atividade_atuacao atividadeAtuacao ON trabalho.id_trabalho_conclusao = atividadeAtuacao.id_trabalho_conclusao " +
				" LEFT JOIN ppg_online.tipo_entidade_atuacao entidadeAtuacao ON atividadeAtuacao.id_tipo_entidade = entidadeAtuacao.id_tipo_entidade " +
				" LEFT JOIN ppg_online.tp_expectativa_atuacao expectativaAtuacao ON atividadeAtuacao.id_tp_expectativa_atuacao = expectativaAtuacao.id_tp_expectativa_atuacao " +
				
				//Idioma 
				" LEFT JOIN corporativo.idioma idioma ON trabalho.id_idioma = idioma.id_idioma " +
				
				" WHERE producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
		
		if(idInstituicaoEnsino > 0)
			sql += " AND producao.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		sql += " ORDER BY producao.nm_producao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		if(idInstituicaoEnsino > 0)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
		
		for(int i = 0; i < lista.size(); i++){
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			trabalho.setProducao(new Producao());
			trabalho.getProducao().setTipo(new TipoProducao());
			trabalho.getProducao().setSubtipo(new SubtipoProducao());
			trabalho.getProducao().setProjeto(new ProjetoPesquisa());
			trabalho.getProducao().setLinhaPesquisa(new LinhaPesquisa());
			trabalho.getProducao().setAreaConcentracao(new AreaConcentracaoPrograma());
			trabalho.setIdioma(new Idioma());
			trabalho.setAutorSelecionado(new AutorProducao());
			trabalho.setOrientador(new TrabalhoConclusaoOrientador());
			trabalho.getOrientador().setRelacionamentoPessoa(new RelacionamentoPessoa());
			trabalho.getOrientador().setOrientacao(new Orientacao());
			trabalho.getOrientador().getOrientacao().setRelacionamentoOrientador(new RelacionamentoPessoa());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
			trabalho.setAtividadeAtuacao(new AtividadeAtuacao());
			trabalho.getAtividadeAtuacao().setTipoEntidadeAtuacao(new TipoEntidadeAtuacao());
			trabalho.getAtividadeAtuacao().setTipoExpectativaAtuacao(new TipoExpectativaAtuacao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			trabalho.setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().setNome((String)obj[j++]);
			trabalho.getProducao().setId(trabalho.getId());
			trabalho.getProducao().setDataProducao((Date)obj[j++]);
			trabalho.setTxResumo(parseString(obj[j++]));
			trabalho.setTxPalavraChave((String)obj[j++]);
			
			Object txAbstract = obj[j++];
			trabalho.setTxAbstract(txAbstract != null ? parseString(txAbstract) : null);
			
			trabalho.setTxKeyword((String)obj[j++]);
			trabalho.setQtVolume((String)obj[j++]);
			trabalho.setQtPagina(((BigDecimal)obj[j++]).longValue());
			trabalho.setDsBibliotecaDepositaria((String)obj[j++]);
			trabalho.getProducao().setConsistente(((BigDecimal)obj[j++]).longValue() == 1);
			trabalho.setIdArquivo(parseLong(obj[j++]));
			trabalho.setDivulgacaoAutorizada(parseBoolean(obj[j++]));
			
			trabalho.getProducao().setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));
			trabalho.getProducao().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			
			trabalho.getProducao().getAreaConcentracao().setId(parseLong(obj[j++]));
			trabalho.getProducao().getAreaConcentracao().setNome(parseString(obj[j++]));
			trabalho.getProducao().getAreaConcentracao().setDataInclusao(parseDate(obj[j++]));
			trabalho.getProducao().getAreaConcentracao().setDataExclusao(parseDate(obj[j++]));
			
			trabalho.getProducao().getLinhaPesquisa().setId(parseLong(obj[j++]));
			trabalho.getProducao().getLinhaPesquisa().setNome(parseString(obj[j++]));
			trabalho.getProducao().getLinhaPesquisa().setDhInicio(parseDate(obj[j++]));
			trabalho.getProducao().getLinhaPesquisa().setDhFim(parseDate(obj[j++]));
			
			trabalho.getProducao().getProjeto().setId(parseLong(obj[j++]));
			trabalho.getProducao().getProjeto().setNome(parseString(obj[j++]));
			trabalho.getProducao().getProjeto().setDataInicio(parseDate(obj[j++]));
			
			trabalho.getIdioma().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getIdioma().setNmIdioma((String)obj[j++]);
			trabalho.setMesmaArea(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			trabalho.getProducao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getTipo().setNome((String)obj[j++]);
			trabalho.getProducao().getSubtipo().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getSubtipo().setNome((String)obj[j++]);
			trabalho.getAtividadeAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().setTpVinculo(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().setNmTipoEntidade((String)obj[j++]);
			trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setNmExpectativaAtuacao((String)obj[j++]);
			trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setDhFim((Date)obj[j++]);
			
			trabalho.getAutorSelecionado().setId(parseLong(obj[j++]));
			trabalho.getAutorSelecionado().getRelacionamento().setId(parseLong(obj[j++]));
			trabalho.getAutorSelecionado().getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(parseLong(obj[j++])));
			trabalho.getAutorSelecionado().getRelacionamento().getPessoaFisica().setId(parseLong(obj[j++]));
			trabalho.getAutorSelecionado().getRelacionamento().getPessoaFisica().setNmPessoa((String)obj[j++]);
			trabalho.getAutorSelecionado().setNumeroOrdem(parseLong(obj[j++]));
			
			trabalho.getOrientador().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getOrientador().getOrientacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getPessoa().setNmPessoa((String)obj[j++]);
			trabalho.getOrientador().setInPrincipal(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			trabalho.setOrienPrincipalPartBanca(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			trabalho.getOrientador().setTrabalhoConclusao(trabalho);
			
			if(!trabalhos.contains(trabalho)){
				trabalhos.add(trabalho);
			}
		}
		
		return trabalhos;
	}
	
	/**
	 * Recupera apenas alguns dados dos {@link TrabalhoConclusao} de acordo com o programa 
	 * para exibi-los na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<TrabalhoConclusao> findViewByPrograma(long idPrograma, int ano){
		String sql = "SELECT trabalho.id_trabalho_conclusao, producao.nm_producao, producao.dt_producao, " +
				"subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"autor.id_autor, autor.id_rel_autor, pessoa.nm_pessoa " +
				
				"FROM ppg_online.trabalho_conclusao trabalho " +
				"JOIN ppg_online.producao producao " +
				"	ON producao.id_producao_intelectual = trabalho.id_trabalho_conclusao " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON producao.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				
				//Autor
				" LEFT JOIN ppg_online.autor autor ON producao.id_producao_intelectual = autor.id_producao_intelectual " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub.id_pessoa " +
				
				" WHERE producao.dh_exclusao IS NULL AND producao.id_programa = :idPrograma " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " + 
				" AND producao.in_consistencia = :inConsistencia " + 
				" ORDER BY producao.nm_producao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("inConsistencia", Boolean.TRUE);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
		
		for(int i = 0; i < lista.size(); i++){
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			trabalho.setProducao(new Producao());
			trabalho.getProducao().setTipo(new TipoProducao());
			trabalho.setAutorSelecionado(new AutorProducao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			trabalho.setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().setNome((String)obj[j++]);
			trabalho.getProducao().setId(trabalho.getId());
			trabalho.getProducao().setDataProducao((Date)obj[j++]);
			trabalho.getProducao().getSubtipo().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getSubtipo().setNome((String)obj[j++]);
			
			if(obj[j] != null){
				trabalho.getAutorSelecionado().setId(((BigDecimal)obj[j++]).longValue());
				trabalho.getAutorSelecionado().getRelacionamento().setId(((BigDecimal)obj[j++]).longValue());
				trabalho.getAutorSelecionado().getRelacionamento().getPessoa().setNmPessoa((String)obj[j++]);
			}
			
			if(!trabalhos.contains(trabalho))
				trabalhos.add(trabalho);
		}
		
		return trabalhos;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link TrabalhoConclusao} do programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano) {
		try {
			String sql = "SELECT COUNT(DISTINCT trabalho.id_trabalho_conclusao) " +
					
						" FROM ppg_online.trabalho_conclusao trabalho " +
						" JOIN ppg_online.producao producao ON producao.id_producao_intelectual = trabalho.id_trabalho_conclusao " +
						
						" WHERE producao.dh_exclusao IS NULL " +
						" AND producao.id_programa = :idPrograma " +
						" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " + 
						" AND producao.in_consistencia = :inConsistencia ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("ano", ano);
			q.setParameter("inConsistencia", Boolean.TRUE);
			
			Long qtdTrabalhos = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdTrabalhos;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
