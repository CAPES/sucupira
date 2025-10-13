package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoSituacaoFichaPreenchidaAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.InfraestruturaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoCargoCoordenador;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
/**
 * Responsável realizar as consultas que diz respeito às propostas de Minter/Dinter
 *
 * @author Thalisson Muriel
 *
 */
public class PropostaMinterDinterDao extends GenericDao{

	/**
	 * Método responsável pela consulta geral em relação as {@link PropostaMinterDinter}
	 * 
	 * @param numero
	 * @param ano
	 * @param nomePrograma
	 * @param listaInstituicao
	 * @param idIesReceptora
	 * @param idCoordIesPromotora
	 * @param idCoordIesReceptora
	 * @param areas
	 * @param idTipo
	 * @param situacoes
	 * @param situacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param paginacao
	 * @return
	 * @throws SQLException 
	 */
	public Map<InstituicaoEnsino, List<PropostaMinterDinter>> findGeral(Long numero , Long ano , String nomePrograma , Long idModalidade,Long idCalendario,
			List<InstituicaoEnsino> listaInstituicao , List<InstituicaoEnsino> idIesReceptora , List<AreaAvaliacao> areas, 
			Long idTipo, List<TipoSituacaoProjeto> situacoes, Date periodoInicial, Date periodoFinal, Integer qtdeDiasReconsideracaoMinterDinter, PaginacaoListagem paginacao ) throws SQLException{
		
		
		String projecao = "SELECT projeto.id_proposta_minter_dinter," +
				"				  projeto.nr_prop_minter_dinter," +
				"				  projeto.an_prop_minter_dinter," +
				"				  programa.ID_PROGRAMA," +
				"				  programa.NM_PROGRAMA," +
				"				  programa.CD_PROGRAMA_PPG," +
				"				  modalidade.ID_PROGRAMA_MODALIDADE," +
				"				  modalidade.NM_PROGRAMA_MODALIDADE, " +
				"				  coordP.ID_COORDENADOR_MINTER_DINTER as idCoordP, " +
				"				  pessoaCoordP.ID_PESSOA as idPessoaP, " +
				"				  pessoaCoordP.NM_PESSOA as nmPessoaP, " +
				"		  		  irP.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorP," +
				"		  		  irP.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorP," +
				"		  		  irP.ID_TIPO_IDENTIFICADOR as tpIdentificadorP," +
				"				  cargoP.ID_TIPO_CARGO_COORDENADOR as idCargoP, " +
				"				  cargoP.DS_TIPO_CARGO_COORDENADOR as nmCargoP,  " +
				"				  coordR.ID_COORDENADOR_MINTER_DINTER as idCoordR, " +
				"				  pessoaCoordR.ID_PESSOA as idPessoaR, " +
				"				  pessoaCoordR.NM_PESSOA as nmPessoaR, " +
				"		  		  irR.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorR," +
				"		  		  irR.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorR," +
				"		  		  irR.ID_TIPO_IDENTIFICADOR as tpIdentificadorR," +
				"				  pessoaPreCoordR.ID_PESSOA as idPessoaPreR, " +
				"				  pessoaPreCoordR.NM_PESSOA as nmPessoaPreR, " +
				"		  		  irPre.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorPre," +
				"		  		  irPre.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorPre," +
				"		  		  irPre.ID_TIPO_IDENTIFICADOR as tpIdentificadorPre, " +
				"				  cargoR.ID_TIPO_CARGO_COORDENADOR as idCargoR, " +
				"				  cargoR.DS_TIPO_CARGO_COORDENADOR as nmCargoR," +
				"				  iesP.id_instituicao_ensino as IDIES_P," +
				"				  pessoaIesP.nm_pessoa as NMIES_P," +
				"				  iesP.sg_instituicao_ensino as SGIES_P," +
				"				  iesR.id_instituicao_ensino as IDIES_R," +
				"				  pessoaIesR.nm_pessoa as NMIES_R," +
				"				  iesR.sg_instituicao_ensino as SGIES_R," +
				"				  areaC.id_area_conhecimento," +
				"				  areaC.nm_area_conhecimento," +
				"				  area.id_area_avaliacao," +
				"				  area.nm_area_avaliacao," +
				"				  situacao.id_situacao_prop_minter_dinter," +
				"				  situacao.ds_prop_situacao," +
				"				  situacao.dh_cadastro," +
				"				  tpSituacao.id_prop_tp_situacao," +
				"				  tpSituacao.nm_prop_tp_situacao," +
				"				  tpSituacao.IN_VISIVEL," +
				"				  tipo.id_tipo_minter_dinter," +
				"				  tipo.ds_tipo_minter_dinter," +
				"				  tipo.sg_tipo_minter_dinter";
		
		String sql = " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
				 	 "	JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER" +
				 	 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
				 	 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				 	 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
				 	 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
				 	 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesP ON iesP.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA" +
				 	 "	JOIN CORPORATIVO.PESSOA pessoaIesP ON pessoaIesP.ID_PESSOA = iesP.ID_INSTITUICAO_ENSINO" +
				 	 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER" +
				 	 "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSituacao ON tpSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO" +
				 	 "	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordP ON coordP.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
				 	 "		AND coordP.IN_COORDENADOR_PROMOTORA = :coordenadorPromotora " +
				 	 "	JOIN CORPORATIVO.PESSOA pessoaCoordP ON pessoaCoordP.ID_PESSOA = coordP.ID_PESSOA" +
				 	 "	JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO irP on irP.ID_PESSOA = pessoaCoordP.ID_PESSOA" +
					 "		AND irP.ID_TIPO_IDENTIFICADOR IN (:cpf,:passaporte)" +
				 	 "	LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoP ON cargoP.ID_TIPO_CARGO_COORDENADOR = coordP.ID_TIPO_CARGO_COORDENADOR" +
				 	 "	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON iesR.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA" +
				 	 "	LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO" +
				 	 "	LEFT JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordR ON coordR.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
				 	 "		AND coordR.IN_COORDENADOR_PROMOTORA <> :coordenadorPromotora " +
				 	 "	LEFT JOIN CORPORATIVO.PESSOA pessoaCoordR ON pessoaCoordR.ID_PESSOA = coordR.ID_PESSOA" +
				 	"	LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO irR on irR.ID_PESSOA = pessoaCoordR.ID_PESSOA" +
					 "		AND irR.ID_TIPO_IDENTIFICADOR IN (:cpf,:passaporte)" +
				 	 "	LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPreCoordR ON pessoaPreCoordR.ID_PESSOA = coordR.ID_PESSOA_FISICA_PRE" +
				 	"	LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre ON irPre.ID_PESSOA = pessoaPreCoordR.ID_PESSOA" +
				 	 "	LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoR ON cargoR.ID_TIPO_CARGO_COORDENADOR = coordR.ID_TIPO_CARGO_COORDENADOR" +
				 	 "	LEFT JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario on calendario.ID_CALENDARIO_EVENTO = projeto.ID_CALENDARIO_EVENTO ";

		if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter)) {
			sql += "  LEFT JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
				   "  LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA ";
		}

		sql += " WHERE 1=1	";

		
		if(ValidatorUtil.isNotEmpty(numero)){
			sql += " and projeto.nr_prop_minter_dinter = :numero ";
		}
		
		if(ValidatorUtil.isNotEmpty(ano)){
			sql += " and projeto.an_prop_minter_dinter = :ano ";
		}
		
		if(ValidatorUtil.isNotEmpty(nomePrograma) ){			
			sql += 	" AND ( " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA",":nomePrograma ") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG",":nomePrograma ") +
					" ) ";
		}
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			sql += " and modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(ValidatorUtil.isNotEmpty(idCalendario))
			sql += " and calendario.ID_CALENDARIO_EVENTO = :calendario ";
		
		if(ValidatorUtil.isNotEmpty(listaInstituicao)){
			sql += " and " + SQLUtil.gerarStringInPersistDB("iesP.id_instituicao_ensino",listaInstituicao);
		}
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora)){
			sql += " and " + SQLUtil.gerarStringInPersistDB("iesR.id_instituicao_ensino",idIesReceptora);
		}
		
		if(ValidatorUtil.isNotEmpty(areas)){
			sql += " and "+SQLUtil.gerarStringInPersistDB("area.id_area_avaliacao", areas);
		}
		
		if(ValidatorUtil.isNotEmpty(idTipo)){
			sql += " and tipo.id_tipo_minter_dinter = :idTipo ";
		}
		
		if(ValidatorUtil.isNotEmpty(periodoInicial) && ValidatorUtil.isNotEmpty(periodoFinal)){
			sql += " AND TRUNC(projeto.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if(periodoInicial != null){
			sql += " AND :periodoInicial <= TRUNC(projeto.dh_cadastro)  ";
		} else if(periodoFinal !=null){
			sql += " AND TRUNC(projeto.dh_cadastro) <= :periodoFinal  ";
		}
		
		if(ValidatorUtil.isNotEmpty(situacoes)){
			sql += "AND " + SQLUtil.gerarStringInPersistDB("tpSituacao.id_prop_tp_situacao",situacoes);
		}

		if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter)) {
			sql += " and (TRUNC(current_timestamp) - TRUNC(fichaPreenchida.DT_DISPONIVEL)) <= :numMaximoDias ";
		}
		
		String order = "  order by projeto.nr_prop_minter_dinter," +
				"				  projeto.an_prop_minter_dinter," +
				"				  irP.ID_TIPO_IDENTIFICADOR,irR.ID_TIPO_IDENTIFICADOR,irPre.ID_TIPO_IDENTIFICADOR";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		q.setParameter("coordenadorPromotora", true);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT projeto.id_proposta_minter_dinter)" + sql + order);
		qCount.setParameter("coordenadorPromotora", true);
		qCount.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		qCount.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		
		if(ValidatorUtil.isNotEmpty(numero)){
			q.setParameter("numero",numero);
			qCount.setParameter("numero",numero);
		}
		
		if(ValidatorUtil.isNotEmpty(ano)){
			q.setParameter("ano", ano);
			qCount.setParameter("ano", ano);
		}
		
		if(ValidatorUtil.isNotEmpty(nomePrograma) ){
			q.setParameter("nomePrograma",  "%"+nomePrograma.toUpperCase()+"%");
			qCount.setParameter("nomePrograma",  "%"+nomePrograma.toUpperCase()+"%");
		}
		
		if(ValidatorUtil.isNotEmpty(idModalidade)){
			q.setParameter("modalidade", idModalidade);
			qCount.setParameter("modalidade", idModalidade);
		}
		
		if(ValidatorUtil.isNotEmpty(idCalendario)){
			q.setParameter("calendario", idCalendario);
			qCount.setParameter("calendario", idCalendario);
		}
		
		if(ValidatorUtil.isNotEmpty(idTipo)){
			q.setParameter("idTipo",idTipo);
			qCount.setParameter("idTipo",idTipo);
		}
		
		if(ValidatorUtil.isNotEmpty(periodoInicial) && ValidatorUtil.isNotEmpty(periodoFinal)){
			
			q.setParameter("periodoInicial",periodoInicial);
			q.setParameter("periodoFinal",periodoFinal);
			qCount.setParameter("periodoInicial",periodoInicial);
			qCount.setParameter("periodoFinal",periodoFinal);
			
		} else if(periodoInicial != null){
			q.setParameter("periodoInicial",periodoInicial);
			qCount.setParameter("periodoInicial",periodoInicial);
		} else if(periodoFinal !=null){
			q.setParameter("periodoFinal",periodoFinal);
			qCount.setParameter("periodoFinal",periodoFinal);
		}
		if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter)) {
			q.setParameter("numMaximoDias",qtdeDiasReconsideracaoMinterDinter);
			qCount.setParameter("numMaximoDias",qtdeDiasReconsideracaoMinterDinter);
		}

		if (paginacao != null){
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Object[]> resultList = q.getResultList();
		Map<InstituicaoEnsino, List<PropostaMinterDinter>> resultado = new HashMap<InstituicaoEnsino, List<PropostaMinterDinter>>();
		
		for(Object[] obj: resultList){
			
			int i = 0;
			
			PropostaMinterDinter p = new PropostaMinterDinter();
			p.inicializaDados();
			p.setId(parseLong(obj[i++]));
			p.setNumeroProposta(parseLong(obj[i++]));
			p.setAnoProposta(parseLong(obj[i++]));
			p.getPrograma().setId(parseLong(obj[i++]));
			p.getPrograma().setNome(parseString(obj[i++]));
			p.getPrograma().setCodigo(parseString(obj[i++]));
			p.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			p.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			CoordenadorMinterDinter coordPromotora = new CoordenadorMinterDinter();
			coordPromotora.setId(parseLong(obj[i++]));
			coordPromotora.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			coordPromotora.getPessoa().setNmPessoa(parseString(obj[i++]));
			coordPromotora.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			coordPromotora.getPessoa().getIdentificadorRegistrado().setId(parseLong(obj[i++]));
			coordPromotora.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			coordPromotora.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			coordPromotora.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
			coordPromotora.getTipoCargo().setDescricao(parseString(obj[i++]));

			CoordenadorMinterDinter coordReceptora = new CoordenadorMinterDinter();
			coordReceptora.setId(parseLong(obj[i++]));
			Object idCoordR = obj[i++];
			Object nmCoordR = obj[i++];
			Object idIrR = obj[i++];
			Object nrIrR = obj[i++];
			Object tpIrR = obj[i++];
			Object idPreCoordR = obj[i++];
			Object nmPreCoordR = obj[i++];
			Object idIrPreR = obj[i++];
			Object nrIrPreR = obj[i++];
			Object tpIrPreR = obj[i++];
			
			if (idCoordR != null){
				coordReceptora.setPessoa(new PessoaFisica(parseLong(idCoordR)));
				coordReceptora.getPessoa().setNmPessoa(parseString(nmCoordR));
				coordReceptora.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
				coordReceptora.getPessoa().getIdentificadorRegistrado().setId(parseLong(idIrR));
				coordReceptora.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(nrIrR));
				coordReceptora.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(tpIrR)));
			} else {
				coordReceptora.setPessoaFisicaPre(new PessoaFisicaPre());
				coordReceptora.getPessoaFisicaPre().setId(parseLong(idPreCoordR));
				coordReceptora.getPessoaFisicaPre().setNome(parseString(nmPreCoordR));
				coordReceptora.getPessoaFisicaPre().setIdentificador(new IdentificadorRegistradoPre());
				coordReceptora.getPessoaFisicaPre().getIdentificador().setId(parseLong(idIrPreR));
				coordReceptora.getPessoaFisicaPre().getIdentificador().setNumero(parseString(nrIrPreR));
				coordReceptora.getPessoaFisicaPre().getIdentificador().setTipo(new TipoIdentificadorRegistrado(parseLong(tpIrPreR)));
			}
			
			coordReceptora.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
			coordReceptora.getTipoCargo().setDescricao(parseString(obj[i++]));
			
			p.setCoordenadorPromotora(coordPromotora);
			p.setCoordenadorReceptora(coordReceptora);
			
			InstituicaoEnsino iesPromotora = new InstituicaoEnsino(parseLong(obj[i++]));
			iesPromotora.setNmPessoa(parseString(obj[i++]));
			iesPromotora.setSgInstituicaoEnsino(parseString(obj[i++]));
			p.setIesPromotora(iesPromotora);
			
			InstituicaoEnsino iesReceptora = new InstituicaoEnsino(parseLong(obj[i++]));
			iesReceptora.setNmPessoa(parseString(obj[i++]));
			iesReceptora.setSgInstituicaoEnsino(parseString(obj[i++]));
			p.setIesReceptora(iesReceptora);
			
			p.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			p.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			p.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			p.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			p.setSituacao(new PropostaSituacaoMinterDinter());
			p.getSituacao().setId(parseLong(obj[i++]));
			p.getSituacao().setDescricao(parseString(obj[i++]));
			p.getSituacao().setDataCadastro(parseDate(obj[i++]));
			p.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			p.getSituacao().getTipo().setNome(parseString(obj[i++]));
			p.getSituacao().getTipo().setVisivel(parseBoolean(obj[i++]));
			
			p.setTipo(new TipoMinterDinter(parseLong(obj[i++])));
			p.getTipo().setDenominacao(parseString(obj[i++]));
			p.getTipo().setSigla(parseString(obj[i++]));
			
			if (!resultado.containsKey(iesPromotora))
				resultado.put(iesPromotora, new ArrayList<PropostaMinterDinter>());
			
			if (!resultado.get(iesPromotora).contains(p))
				resultado.get(iesPromotora).add(p);
		}

		return resultado;
	}


    public Map<InstituicaoEnsino, List<PropostaMinterDinter>> findGeralPropostasCancelamentos(Long numero , Long ano , String nomePrograma , Long idModalidade,Long idCalendario,
                                                                        List<InstituicaoEnsino> listaInstituicao, Long idPeriodo, List<AreaAvaliacao> areas,
                                                                        Long idTipo, List<TipoSituacaoProjeto> situacoes, Date periodoInicial, Date periodoFinal, Integer qtdeDiasReconsideracaoMinterDinter, PaginacaoListagem paginacao ) throws SQLException{


        String projecao = "SELECT projeto.id_proposta_minter_dinter," +
                "				  projeto.nr_prop_minter_dinter," +
                "				  projeto.an_prop_minter_dinter," +
                "				  programa.ID_PROGRAMA," +
                "				  programa.NM_PROGRAMA," +
                "				  programa.CD_PROGRAMA_PPG," +
                "				  modalidade.ID_PROGRAMA_MODALIDADE," +
                "				  modalidade.NM_PROGRAMA_MODALIDADE, " +
                "				  coordP.ID_COORDENADOR_MINTER_DINTER as idCoordP, " +
                "				  pessoaCoordP.ID_PESSOA as idPessoaP, " +
                "				  pessoaCoordP.NM_PESSOA as nmPessoaP, " +
                "		  		  irP.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorP," +
                "		  		  irP.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorP," +
                "		  		  irP.ID_TIPO_IDENTIFICADOR as tpIdentificadorP," +
                "				  cargoP.ID_TIPO_CARGO_COORDENADOR as idCargoP, " +
                "				  cargoP.DS_TIPO_CARGO_COORDENADOR as nmCargoP,  " +
                "				  coordR.ID_COORDENADOR_MINTER_DINTER as idCoordR, " +
                "				  pessoaCoordR.ID_PESSOA as idPessoaR, " +
                "				  pessoaCoordR.NM_PESSOA as nmPessoaR, " +
                "		  		  irR.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorR," +
                "		  		  irR.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorR," +
                "		  		  irR.ID_TIPO_IDENTIFICADOR as tpIdentificadorR," +
                "				  pessoaPreCoordR.ID_PESSOA as idPessoaPreR, " +
                "				  pessoaPreCoordR.NM_PESSOA as nmPessoaPreR, " +
                "		  		  irPre.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorPre," +
                "		  		  irPre.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorPre," +
                "		  		  irPre.ID_TIPO_IDENTIFICADOR as tpIdentificadorPre, " +
                "				  cargoR.ID_TIPO_CARGO_COORDENADOR as idCargoR, " +
                "				  cargoR.DS_TIPO_CARGO_COORDENADOR as nmCargoR," +
                "				  iesP.id_instituicao_ensino as IDIES_P," +
                "				  pessoaIesP.nm_pessoa as NMIES_P," +
                "				  iesP.sg_instituicao_ensino as SGIES_P," +
                "				  iesR.id_instituicao_ensino as IDIES_R," +
                "				  pessoaIesR.nm_pessoa as NMIES_R," +
                "				  iesR.sg_instituicao_ensino as SGIES_R," +
                "				  areaC.id_area_conhecimento," +
                "				  areaC.nm_area_conhecimento," +
                "				  area.id_area_avaliacao," +
                "				  area.nm_area_avaliacao," +
                "				  situacao.id_situacao_prop_minter_dinter," +
                "				  situacao.ds_prop_situacao," +
                "				  situacao.dh_cadastro," +
                "				  tpSituacao.id_prop_tp_situacao," +
                "				  tpSituacao.nm_prop_tp_situacao," +
                "				  tpSituacao.IN_VISIVEL," +
                "				  tipo.id_tipo_minter_dinter," +
                "				  tipo.ds_tipo_minter_dinter," +
                "				  tipo.sg_tipo_minter_dinter";

        String sql = " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
                "	JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER" +
                "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
                "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
                "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
                "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
                "	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesP ON iesP.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA" +
                "	JOIN CORPORATIVO.PESSOA pessoaIesP ON pessoaIesP.ID_PESSOA = iesP.ID_INSTITUICAO_ENSINO" +
                "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER" +
                "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSituacao ON tpSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO" +
                "	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordP ON coordP.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
                "		AND coordP.IN_COORDENADOR_PROMOTORA = :coordenadorPromotora " +
                "	JOIN CORPORATIVO.PESSOA pessoaCoordP ON pessoaCoordP.ID_PESSOA = coordP.ID_PESSOA" +
                "	JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO irP on irP.ID_PESSOA = pessoaCoordP.ID_PESSOA" +
                "		AND irP.ID_TIPO_IDENTIFICADOR IN (:cpf,:passaporte)" +
                "	LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoP ON cargoP.ID_TIPO_CARGO_COORDENADOR = coordP.ID_TIPO_CARGO_COORDENADOR" +
                "	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON iesR.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA" +
                "	LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO" +
                "	LEFT JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordR ON coordR.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
                "		AND coordR.IN_COORDENADOR_PROMOTORA <> :coordenadorPromotora " +
                "	LEFT JOIN CORPORATIVO.PESSOA pessoaCoordR ON pessoaCoordR.ID_PESSOA = coordR.ID_PESSOA" +
                "	LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO irR on irR.ID_PESSOA = pessoaCoordR.ID_PESSOA" +
                "		AND irR.ID_TIPO_IDENTIFICADOR IN (:cpf,:passaporte)" +
                "	LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPreCoordR ON pessoaPreCoordR.ID_PESSOA = coordR.ID_PESSOA_FISICA_PRE" +
                "	LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre ON irPre.ID_PESSOA = pessoaPreCoordR.ID_PESSOA" +
                "	LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoR ON cargoR.ID_TIPO_CARGO_COORDENADOR = coordR.ID_TIPO_CARGO_COORDENADOR" +
                "	LEFT JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario on calendario.ID_CALENDARIO_EVENTO = projeto.ID_CALENDARIO_EVENTO ";

        if (ValidatorUtil.isNotEmpty(idPeriodo)) {
            sql += " LEFT JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
                    " LEFT JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO " +
                    " LEFT JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO ";
        }

        if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter)) {
            sql += "  LEFT JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
                    "  LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA ";
        }

        sql += " WHERE 1=1	";


        if(ValidatorUtil.isNotEmpty(numero)){
            sql += " and projeto.nr_prop_minter_dinter = :numero ";
        }

        if(ValidatorUtil.isNotEmpty(ano)){
            sql += " and projeto.an_prop_minter_dinter = :ano ";
        }

        if(ValidatorUtil.isNotEmpty(nomePrograma) ){
            sql += 	" AND ( " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA",":nomePrograma ") +
                    "		OR " + SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG",":nomePrograma ") +
                    " ) ";
        }

        if(ValidatorUtil.isNotEmpty(idModalidade))
            sql += " and modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";

        if(ValidatorUtil.isNotEmpty(idCalendario))
            sql += " and calendario.ID_CALENDARIO_EVENTO = :calendario ";

        if(ValidatorUtil.isNotEmpty(listaInstituicao)){
            sql += " and " + SQLUtil.gerarStringInPersistDB("iesP.id_instituicao_ensino",listaInstituicao);
        }

        if (ValidatorUtil.isNotEmpty(idPeriodo)) {
            sql += " AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";
        }

        if(ValidatorUtil.isNotEmpty(areas)){
            sql += " and "+SQLUtil.gerarStringInPersistDB("area.id_area_avaliacao", areas);
        }

        if(ValidatorUtil.isNotEmpty(idTipo)){
            sql += " and tipo.id_tipo_minter_dinter = :idTipo ";
        }

        if(ValidatorUtil.isNotEmpty(periodoInicial) && ValidatorUtil.isNotEmpty(periodoFinal)){
            sql += " AND TRUNC(projeto.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
        } else if(periodoInicial != null){
            sql += " AND :periodoInicial <= TRUNC(projeto.dh_cadastro)  ";
        } else if(periodoFinal !=null){
            sql += " AND TRUNC(projeto.dh_cadastro) <= :periodoFinal  ";
        }

        if(ValidatorUtil.isNotEmpty(situacoes)){
            sql += "AND " + SQLUtil.gerarStringInPersistDB("tpSituacao.id_prop_tp_situacao",situacoes);
        }

        if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter)) {
            sql += " and (TRUNC(current_timestamp) - TRUNC(fichaPreenchida.DT_DISPONIVEL)) <= :numMaximoDias ";
        }

        String order = "  order by projeto.nr_prop_minter_dinter," +
                "				  projeto.an_prop_minter_dinter," +
                "				  irP.ID_TIPO_IDENTIFICADOR,irR.ID_TIPO_IDENTIFICADOR,irPre.ID_TIPO_IDENTIFICADOR";

        Query q = getEntityManager().createNativeQuery(projecao + sql + order);
        q.setParameter("coordenadorPromotora", true);
        q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
        q.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);

        Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT projeto.id_proposta_minter_dinter)" + sql + order);
        qCount.setParameter("coordenadorPromotora", true);
        qCount.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
        qCount.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);

        if(ValidatorUtil.isNotEmpty(numero)){
            q.setParameter("numero",numero);
            qCount.setParameter("numero",numero);
        }

        if(ValidatorUtil.isNotEmpty(ano)){
            q.setParameter("ano", ano);
            qCount.setParameter("ano", ano);
        }

        if(ValidatorUtil.isNotEmpty(nomePrograma) ){
            q.setParameter("nomePrograma",  "%"+nomePrograma.toUpperCase()+"%");
            qCount.setParameter("nomePrograma",  "%"+nomePrograma.toUpperCase()+"%");
        }

        if(ValidatorUtil.isNotEmpty(idModalidade)){
            q.setParameter("modalidade", idModalidade);
            qCount.setParameter("modalidade", idModalidade);
        }

        if(ValidatorUtil.isNotEmpty(idCalendario)){
            q.setParameter("calendario", idCalendario);
            qCount.setParameter("calendario", idCalendario);
        }

        if(ValidatorUtil.isNotEmpty(idTipo)){
            q.setParameter("idTipo",idTipo);
            qCount.setParameter("idTipo",idTipo);
        }

        if (ValidatorUtil.isNotEmpty(idPeriodo)) {
            q.setParameter("idPeriodo", idPeriodo);
            qCount.setParameter("idPeriodo", idPeriodo);
        }

        if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter)) {
            q.setParameter("numMaximoDias",qtdeDiasReconsideracaoMinterDinter);
            qCount.setParameter("numMaximoDias",qtdeDiasReconsideracaoMinterDinter);
        }

        if (paginacao != null){

            paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());

        }

        List<Object[]> resultList = q.getResultList();
        Map<InstituicaoEnsino, List<PropostaMinterDinter>> resultado = new HashMap<InstituicaoEnsino, List<PropostaMinterDinter>>();

        for(Object[] obj: resultList){

            int i = 0;

            PropostaMinterDinter p = new PropostaMinterDinter();
            p.inicializaDados();
            p.setId(parseLong(obj[i++]));
            p.setNumeroProposta(parseLong(obj[i++]));
            p.setAnoProposta(parseLong(obj[i++]));
            p.getPrograma().setId(parseLong(obj[i++]));
            p.getPrograma().setNome(parseString(obj[i++]));
            p.getPrograma().setCodigo(parseString(obj[i++]));
            p.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
            p.getPrograma().getModalidade().setNome(parseString(obj[i++]));

            CoordenadorMinterDinter coordPromotora = new CoordenadorMinterDinter();
            coordPromotora.setId(parseLong(obj[i++]));
            coordPromotora.setPessoa(new PessoaFisica(parseLong(obj[i++])));
            coordPromotora.getPessoa().setNmPessoa(parseString(obj[i++]));
            coordPromotora.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
            coordPromotora.getPessoa().getIdentificadorRegistrado().setId(parseLong(obj[i++]));
            coordPromotora.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
            coordPromotora.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
            coordPromotora.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
            coordPromotora.getTipoCargo().setDescricao(parseString(obj[i++]));

            CoordenadorMinterDinter coordReceptora = new CoordenadorMinterDinter();
            coordReceptora.setId(parseLong(obj[i++]));
            Object idCoordR = obj[i++];
            Object nmCoordR = obj[i++];
            Object idIrR = obj[i++];
            Object nrIrR = obj[i++];
            Object tpIrR = obj[i++];
            Object idPreCoordR = obj[i++];
            Object nmPreCoordR = obj[i++];
            Object idIrPreR = obj[i++];
            Object nrIrPreR = obj[i++];
            Object tpIrPreR = obj[i++];

            if (idCoordR != null){
                coordReceptora.setPessoa(new PessoaFisica(parseLong(idCoordR)));
                coordReceptora.getPessoa().setNmPessoa(parseString(nmCoordR));
                coordReceptora.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
                coordReceptora.getPessoa().getIdentificadorRegistrado().setId(parseLong(idIrR));
                coordReceptora.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(nrIrR));
                coordReceptora.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(tpIrR)));
            } else {
                coordReceptora.setPessoaFisicaPre(new PessoaFisicaPre());
                coordReceptora.getPessoaFisicaPre().setId(parseLong(idPreCoordR));
                coordReceptora.getPessoaFisicaPre().setNome(parseString(nmPreCoordR));
                coordReceptora.getPessoaFisicaPre().setIdentificador(new IdentificadorRegistradoPre());
                coordReceptora.getPessoaFisicaPre().getIdentificador().setId(parseLong(idIrPreR));
                coordReceptora.getPessoaFisicaPre().getIdentificador().setNumero(parseString(nrIrPreR));
                coordReceptora.getPessoaFisicaPre().getIdentificador().setTipo(new TipoIdentificadorRegistrado(parseLong(tpIrPreR)));
            }

            coordReceptora.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
            coordReceptora.getTipoCargo().setDescricao(parseString(obj[i++]));

            p.setCoordenadorPromotora(coordPromotora);
            p.setCoordenadorReceptora(coordReceptora);

            InstituicaoEnsino iesPromotora = new InstituicaoEnsino(parseLong(obj[i++]));
            iesPromotora.setNmPessoa(parseString(obj[i++]));
            iesPromotora.setSgInstituicaoEnsino(parseString(obj[i++]));
            p.setIesPromotora(iesPromotora);

            InstituicaoEnsino iesReceptora = new InstituicaoEnsino(parseLong(obj[i++]));
            iesReceptora.setNmPessoa(parseString(obj[i++]));
            iesReceptora.setSgInstituicaoEnsino(parseString(obj[i++]));
            p.setIesReceptora(iesReceptora);

            p.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
            p.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
            p.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
            p.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));

            p.setSituacao(new PropostaSituacaoMinterDinter());
            p.getSituacao().setId(parseLong(obj[i++]));
            p.getSituacao().setDescricao(parseString(obj[i++]));
            p.getSituacao().setDataCadastro(parseDate(obj[i++]));
            p.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
            p.getSituacao().getTipo().setNome(parseString(obj[i++]));
            p.getSituacao().getTipo().setVisivel(parseBoolean(obj[i++]));

            p.setTipo(new TipoMinterDinter(parseLong(obj[i++])));
            p.getTipo().setDenominacao(parseString(obj[i++]));
            p.getTipo().setSigla(parseString(obj[i++]));

            if (!resultado.containsKey(iesPromotora))
                resultado.put(iesPromotora, new ArrayList<PropostaMinterDinter>());

            if (!resultado.get(iesPromotora).contains(p))
                resultado.get(iesPromotora).add(p);
        }

        return resultado;
    }
	
	
	public List<Long> findIdsPropostaMinterDinter(long idPrograma){
		String hql = " SELECT projeto.id_proposta_minter_dinter \n" +
				"FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto\n" +
				"         JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER\n" +
				"         JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA\n" +
				"         JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade\n" +
				"              ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE\n" +
				"         JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL\n" +
				"         JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO\n" +
				"         JOIN CORPORATIVO.INSTITUICAO_ENSINO iesP ON iesP.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA\n" +
				"         JOIN CORPORATIVO.PESSOA pessoaIesP ON pessoaIesP.ID_PESSOA = iesP.ID_INSTITUICAO_ENSINO\n" +
				"         JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao\n" +
				"              ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER\n" +
				"         JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSituacao\n" +
				"              ON tpSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO\n" +
				"         JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordP\n" +
				"              ON coordP.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER AND\n" +
				"                 coordP.IN_COORDENADOR_PROMOTORA = :coordenadorPromotora \n" +
				"         JOIN CORPORATIVO.PESSOA pessoaCoordP ON pessoaCoordP.ID_PESSOA = coordP.ID_PESSOA\n" +
				"         JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO irP\n" +
				"              on irP.ID_PESSOA = pessoaCoordP.ID_PESSOA AND irP.ID_TIPO_IDENTIFICADOR IN (1, 3)\n" +
				"         LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoP\n" +
				"                   ON cargoP.ID_TIPO_CARGO_COORDENADOR = coordP.ID_TIPO_CARGO_COORDENADOR\n" +
				"         LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON iesR.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA\n" +
				"         LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO\n" +
				"         LEFT JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordR\n" +
				"                   ON coordR.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER AND\n" +
				"                      coordR.IN_COORDENADOR_PROMOTORA <> :coordenadorReceptora \n" +
				"         LEFT JOIN CORPORATIVO.PESSOA pessoaCoordR ON pessoaCoordR.ID_PESSOA = coordR.ID_PESSOA\n" +
				"         LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO irR\n" +
				"                   on irR.ID_PESSOA = pessoaCoordR.ID_PESSOA AND irR.ID_TIPO_IDENTIFICADOR IN (1, 3)\n" +
				"         LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPreCoordR ON pessoaPreCoordR.ID_PESSOA = coordR.ID_PESSOA_FISICA_PRE\n" +
				"         LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre ON irPre.ID_PESSOA = pessoaPreCoordR.ID_PESSOA\n" +
				"         LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoR\n" +
				"                   ON cargoR.ID_TIPO_CARGO_COORDENADOR = coordR.ID_TIPO_CARGO_COORDENADOR\n" +
				"         LEFT JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario\n" +
				"                   on calendario.ID_CALENDARIO_EVENTO = projeto.ID_CALENDARIO_EVENTO\n" +
				"WHERE 1 = 1\n" +
				"  AND tpSituacao.id_prop_tp_situacao IN (3, 42) \n" +
				"  and programa.ID_PROGRAMA = :idPrograma \n" +
				"order by projeto.nr_prop_minter_dinter, projeto.an_prop_minter_dinter, irP.ID_TIPO_IDENTIFICADOR,\n" +
				"         irR.ID_TIPO_IDENTIFICADOR, irPre.ID_TIPO_IDENTIFICADOR";

		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("coordenadorPromotora", Boolean.TRUE);
		q.setParameter("coordenadorReceptora", Boolean.FALSE);

		List<BigDecimal> resultList = q.getResultList();
		List<Long> ids = new ArrayList<>();

		for(BigDecimal obj: resultList) {

			int i = 0;
			ids.add(parseLong(obj));

		}

		return ids;

	}
	/**
	 * Responsável pela consulta de forma projetada da {@link PropostaMinterDinter}
	 * 
	 * @param id
	 * @return
	 */
	public PropostaMinterDinter findProjetadaById(long id){
		
		String hql = " SELECT projeto.ID_PROPOSTA_MINTER_DINTER, projeto.NR_PROP_MINTER_DINTER, projeto.AN_PROP_MINTER_DINTER, " +
					 " 		  projeto.QT_VAGA_PREVISTA, projeto.QT_VAGA_DOCENTE_PREVISTA, projeto.TX_JUSTIFICATIVA, " +
					 "		  projeto.TX_RELEVANCIA, projeto.TX_IMPACTO_PROJETO, projeto.TX_OBJETIVO_META, projeto.TX_CRITERIO_SELECAO, " +
					 "		  projeto.TX_PLANEJAMENTO_ESTAGIO, projeto.TX_ACAO_MINIMIZACAO_ENDOGENIA, projeto.IN_USO_TECNOLOGIA, " +
					 "		  projeto.TX_USO_TECNOLOGIA, projeto.TX_ORIENTACAO, projeto.TX_CRONOGRAMA, projeto.DH_CADASTRO as dhCadastroProjeto, " +
					 "		  programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
					 "		  calendario.ID_CALENDARIO_EVENTO, calendario.DS_CALENDARIO, " +
					 "		  iesP.ID_INSTITUICAO_ENSINO as idIesP, pessoaIesP.NM_PESSOA as nmIesP, iesP.SG_INSTITUICAO_ENSINO as sgIesP," +
					 "		  iesR.ID_INSTITUICAO_ENSINO as idIesR, pessoaIesR.NM_PESSOA as nmIesR, iesR.SG_INSTITUICAO_ENSINO as sgIesR," +
					 "		  coordP.ID_COORDENADOR_MINTER_DINTER as idCoordP, pessoaCoordP.ID_PESSOA as idPessoaCoorP, pessoaCoordP.NM_PESSOA as nmPessoaCoordP, " +
					 "		  cargoP.ID_TIPO_CARGO_COORDENADOR as idCargoP, cargoP.DS_TIPO_CARGO_COORDENADOR as dsCargoP,  " +
					 "		  coordR.ID_COORDENADOR_MINTER_DINTER as idCoordR, pessoaCoordR.ID_PESSOA as idPessoaCoordR, pessoaCoordR.NM_PESSOA as nmPessoaCoordR, " +
					 "		  pessoaPreCoordR.ID_PESSOA as idPessoaPreCoordR, pessoaPreCoordR.NM_PESSOA as nmPessoaPreCoordR, " +
					 "		  cargoR.ID_TIPO_CARGO_COORDENADOR as idCargoR, cargoR.DS_TIPO_CARGO_COORDENADOR as dsCargoR," +
					 "		  situacao.ID_SITUACAO_PROP_MINTER_DINTER, tpSituacao.ID_PROP_TP_SITUACAO, tpSituacao.NM_PROP_TP_SITUACAO , situacao.DS_PROP_SITUACAO, situacao.DH_CADASTRO," +
					 "		  areaC.ID_AREA_CONHECIMENTO,areaC.CD_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
					 "		  tipo.ID_TIPO_MINTER_DINTER, tipo.DS_TIPO_MINTER_DINTER, tipo.SG_TIPO_MINTER_DINTER, projeto.tx_justificativa_diligencia  " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
					 "	JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesP ON iesP.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA" +
					 "	JOIN CORPORATIVO.PESSOA pessoaIesP ON pessoaIesP.ID_PESSOA = iesP.ID_INSTITUICAO_ENSINO" +
					 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER" +
					 "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSituacao ON tpSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO" +
					 "	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordP ON coordP.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
					 "		AND coordP.IN_COORDENADOR_PROMOTORA = :coordenadorPromotora " +
					 "	JOIN CORPORATIVO.PESSOA pessoaCoordP ON pessoaCoordP.ID_PESSOA = coordP.ID_PESSOA" +
					 "	LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoP ON cargoP.ID_TIPO_CARGO_COORDENADOR = coordP.ID_TIPO_CARGO_COORDENADOR" +
					 "	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON iesR.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA" +
					 "	LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO" +
					 "	LEFT JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordR ON coordR.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
					 "		AND coordR.IN_COORDENADOR_PROMOTORA = :coordenadorReceptora " +
					 "	LEFT JOIN CORPORATIVO.PESSOA pessoaCoordR ON pessoaCoordR.ID_PESSOA = coordR.ID_PESSOA" +
					 "	LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPreCoordR ON pessoaPreCoordR.ID_PESSOA = coordR.ID_PESSOA_FISICA_PRE" +
					 "	LEFT JOIN PPG_MINTER_DINTER.TIPO_CARGO_COORDENADOR cargoR ON cargoR.ID_TIPO_CARGO_COORDENADOR = coordR.ID_TIPO_CARGO_COORDENADOR" +
					 "	LEFT JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario on calendario.ID_CALENDARIO_EVENTO = projeto.ID_CALENDARIO_EVENTO" +
					 " WHERE projeto.ID_PROPOSTA_MINTER_DINTER = :idProjeto";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idProjeto",id);
		q.setParameter("coordenadorPromotora", Boolean.TRUE);
		q.setParameter("coordenadorReceptora", Boolean.FALSE);
		
		List<Object[]> resultList = q.getResultList();
		
		for(Object[] obj: resultList){
			
			int i = 0;
			PropostaMinterDinter p = new PropostaMinterDinter();
			
			Long idProposta = parseLong(obj[i++]);
			Long numeroProposta = parseLong(obj[i++]);
			Long anoProposta = parseLong(obj[i++]);
			
			p.setId(idProposta);
			p.setNumeroProposta(numeroProposta);
			p.setAnoProposta(anoProposta);
			p.setQtVagasPrevistas(parseLong(obj[i++]));
			p.setQtvagasDocentesPrevistas(parseLong(obj[i++]));
			p.setJustificativaProjeto(parseString(obj[i++]));
			p.setRelevancia(parseString(obj[i++]));
			p.setImpacto(parseString(obj[i++]));
			p.setObjetivos(parseString(obj[i++]));
			p.setCriteriosSelecao(parseString(obj[i++]));
			p.setPlanejamentoEstagio(parseString(obj[i++]));
			p.setAcoesMinimizacaoEndogenia(parseString(obj[i++]));
			p.setUsoTecnologia(parseBoolean(obj[i++]));
			p.setDsUsoTecnologia(parseString(obj[i++]));
			p.setOrientacao(parseString(obj[i++]));
			p.setCronograma(parseString(obj[i++]));
			p.setDataCadastro(parseDate(obj[i++]));
			
			Long programaId = parseLong(obj[i++]);
			String programaNome = parseString(obj[i++]);
			String programaCod = parseString(obj[i++]);
			
			Programa programa = new Programa(programaId);
			programa.setNome(programaNome);
			programa.setCodigo(programaCod);
			programa.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			programa.getModalidade().setNome(parseString(obj[i++]));
			
			CalendarioMinterDinter calendario = new CalendarioMinterDinter();
			Object idCal = obj[i++];
			Object nmCal = obj[i++];
			if (idCal != null){
				calendario.setId(parseLong(idCal));
				calendario.setDenominacao(parseString(nmCal));
				p.setCalendario(calendario);
			}
			
			Long iesPromotoraId = parseLong(obj[i++]);
			String iesPromotoraNome = parseString(obj[i++]);
			String iesPromotoraSigla = parseString(obj[i++]);
			
			InstituicaoEnsino iesPromotora = new InstituicaoEnsino(iesPromotoraId);
			iesPromotora.setNmPessoa(iesPromotoraNome);
			iesPromotora.setSgInstituicaoEnsino(iesPromotoraSigla);
			
			Long iesReceptoraId = parseLong(obj[i++]);
			String iesReceptoraNome = parseString(obj[i++]);
			String iesReceptoraSigla = parseString(obj[i++]);
			
			InstituicaoEnsino iesReceptora = null;
			if(iesReceptoraId != null){
				iesReceptora = new InstituicaoEnsino(iesReceptoraId);
				iesReceptora.setNmPessoa(iesReceptoraNome);
				iesReceptora.setSgInstituicaoEnsino(iesReceptoraSigla);
			}
			
			CoordenadorMinterDinter coordPromotora = new CoordenadorMinterDinter();
			coordPromotora.setId(parseLong(obj[i++]));
			coordPromotora.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			coordPromotora.getPessoa().setNmPessoa(parseString(obj[i++]));
			coordPromotora.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
			coordPromotora.getTipoCargo().setDescricao(parseString(obj[i++]));

			CoordenadorMinterDinter coordReceptora = new CoordenadorMinterDinter();
			coordReceptora.setId(parseLong(obj[i++]));
			Object idCoordR = obj[i++];
			Object nmCoordR = obj[i++];
			Object idPreCoordR = obj[i++];
			Object nmPreCoordR = obj[i++];
			
			if (idCoordR != null){
				coordReceptora.setPessoa(new PessoaFisica(parseLong(idCoordR)));
				coordReceptora.getPessoa().setNmPessoa(parseString(nmCoordR));
			} else {
				coordReceptora.setPessoaFisicaPre(new PessoaFisicaPre());
				coordReceptora.getPessoaFisicaPre().setId(parseLong(idPreCoordR));
				coordReceptora.getPessoaFisicaPre().setNome(parseString(nmPreCoordR));
			}
			coordReceptora.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
			coordReceptora.getTipoCargo().setDescricao(parseString(obj[i++]));
			
			Long situacaoId = parseLong(obj[i++]);				
			if(situacaoId != null){
			
				TipoSituacaoProjeto tipo = new TipoSituacaoProjeto(parseLong(obj[i++]), parseString(obj[i++]));
				
				PropostaSituacaoMinterDinter propostaSituacaoMinterDinter = new PropostaSituacaoMinterDinter();
				propostaSituacaoMinterDinter.setId(situacaoId);
				propostaSituacaoMinterDinter.setTipo(tipo);
				propostaSituacaoMinterDinter.setDescricao(parseString(obj[i++]));
				propostaSituacaoMinterDinter.setDataCadastro(parseDate(obj[i++]));
				
				p.setSituacao(propostaSituacaoMinterDinter);
			}
			
			AreaConhecimento areaConhecimento = new AreaConhecimento();
			areaConhecimento.setId(parseLong(obj[i++]));
			areaConhecimento.setCodigo(parseString(obj[i++]));
			areaConhecimento.setNome(parseString(obj[i++]));
			
			areaConhecimento.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			areaConhecimento.getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			TipoMinterDinter tipoMinterDinter = new TipoMinterDinter();

			Long tipoId = parseLong(obj[i++]);
			
			tipoMinterDinter.setId(tipoId);
			tipoMinterDinter.setDenominacao(parseString(obj[i++]));
			tipoMinterDinter.setSigla(parseString(obj[i++]));
			
			p.setTipo(tipoMinterDinter);
			p.setJustificativaDiligencia(parseString(obj[i++]));
			
			programa.setAreaConhecimento(areaConhecimento);
			
			p.setPrograma(programa);
			p.setIesPromotora(iesPromotora);
			p.setIesReceptora(iesReceptora);
			p.setCoordenadorPromotora(coordPromotora);
			p.setCoordenadorReceptora(coordReceptora);
			
			return p;
		}
		
		return null;
	}
	
	/**
	 * Método que retorna a quantidade de solicitações de {@link PropostaMinterDinter} com 
	 * base nos parâmetros passados
	 * 
	 * @param listaIes
	 * @param idSituacao
	 * @return
	 */
	public long qtdPropostaIesBySituacao(List<InstituicaoEnsino> listaIes, long idSituacao){
		
		String hql = "SELECT COUNT(proposta.id) " +
					" FROM PropostaMinterDinter proposta " +
					" JOIN proposta.situacao situacao " +
					" JOIN situacao.tipo tipo " +
					
					" WHERE 1 = 1 " +
					" AND tipo.id = :idSituacao ";
		
		if (listaIes != null && !listaIes.isEmpty())
			hql += " AND proposta.iesPromotora IN :listaIes ";
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSituacao", idSituacao);
		
		if (listaIes != null && !listaIes.isEmpty())
	 		q.setParameter("listaIes",listaIes);
		
		
		return (long) q.getSingleResult();
	}

	public long qtdPropostaIesBySituacaoComFiltro(List<InstituicaoEnsino> listaIes, long idSituacao, Integer qtdeDiasReconsideracaoMinterDinter) {
		String sql = " SELECT DISTINCT proposta.ID_PROPOSTA_MINTER_DINTER " +
				" FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta " +
				" JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON proposta.ID_SITUACAO_PROP_MINTER_DINTER = situacao.ID_SITUACAO_PROP_MINTER_DINTER " +
				" JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tipoSituacao ON situacao.ID_PROP_TP_SITUACAO = tipoSituacao.ID_PROP_TP_SITUACAO ";

		if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter))
			sql += " LEFT JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " +
				   " LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA ";

		sql += " WHERE tipoSituacao.ID_PROP_TP_SITUACAO = :idSituacao ";

		if (ValidatorUtil.isNotEmpty(listaIes))
			sql += " AND " + SQLUtil.gerarStringIn("proposta.ID_IES_PROMOTORA", listaIes);

		if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter))
			sql += " AND (TRUNC(:hoje) - TRUNC(fichaPreenchida.DT_DISPONIVEL)) <= :numMaximoDias ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date());
		q.setParameter("idSituacao", idSituacao);

		if (ValidatorUtil.isNotEmpty(qtdeDiasReconsideracaoMinterDinter))
			q.setParameter("numMaximoDias", qtdeDiasReconsideracaoMinterDinter);

		return q.getResultList().size();
	}

	/**
	 * Responsável por recuperar o próximo número da {@link PropostaMinterDinter}
	 * 
	 * @return
	 * @throws DAOException
	 */
	public long getNextNumeroProposta() throws DAOException{
		String hql = "SELECT MAX(proposta.numeroProposta) " +
				"FROM PropostaMinterDinter proposta " +
				"WHERE proposta.anoProposta = :ano";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ano", new Long(CalendarUtil.getAnoAtual()));
		
		Long numeroMaximo = (Long)q.getSingleResult();
		
		return numeroMaximo != null ? numeroMaximo+1 : 1;
	}

	
	/**
	 * Responsável por recuperar as {@link PropostaMinterDinter} de acordo com a situação, 
	 * agrupando por instituição de ensino promotora
	 * 
	 * @param idArea
	 * @param tiposSituacao
	 * @return
	 */
	public List<PropostaMinterDinter> findPropostasByAreaModalidadeSituacao(Long idArea, Long idModalidade, List<Long> tiposSituacao){
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = (tiposSituacao != null && !tiposSituacao.isEmpty() ? true : false);
		
		String hql = "SELECT proposta " +
				"FROM PropostaMinterDinter proposta " +
				"WHERE 1 = 1 ";
		
		if(whereArea)
			hql += "AND proposta.programa.areaConhecimento.areaAvaliacao.id = :idArea ";
		
		if(whereModalidade)
			hql += " AND proposta.programa.modalidade.id = :idModalidade ";
		
		if(whereSituacao)
			hql += "AND " + SQLUtil.gerarStringIn("situacao.tipo.id", tiposSituacao);
		
		hql += "ORDER BY proposta.anoProposta, proposta.numeroProposta DESC";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		return q.getResultList();

	}
	
	/**
	 * Responsável por recuperar as {@link PropostaMinterDinter} de acordo com a situação, 
	 * agrupando por instituição de ensino promotora
	 * 
	 * @param idArea
	 * @param tiposSituacao
	 * @return
	 */
	public List<PropostaMinterDinter> findPropostasByAreaModalidadeSituacaoHomologacaoReconsideracao(Long idArea, Long idModalidade, List<Long> tiposSituacao){
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		
		String sql = "	SELECT DISTINCT "
				+ "		proposta.id_proposta_minter_dinter, "
				+ "		proposta.nr_prop_minter_dinter, "
				+ "		proposta.an_prop_minter_dinter,"
				+ "		 ies.sg_instituicao_ensino, " //Ies Promotora
				+ "		 iesR.sg_instituicao_ensino AS sgIesR, "
				+ "		 programa.id_programa,"
				+ "		 programa.nm_programa, "
				+ "		 modalidade.ID_PROGRAMA_MODALIDADE, "
				+ "		 modalidade.NM_PROGRAMA_MODALIDADE, "
				+ "		 area.ID_AREA_AVALIACAO, "
				+ "		 area.nm_area_avaliacao, "
				+ "		 sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, "
				+ "		 tpSitProposta.id_prop_tp_situacao, "
				+ "		 tpSitProposta.NM_PROP_TP_SITUACAO "
				//+ " 	 clientela.ID_CONTEXTO_AVALIACAO"
				+ "		 FROM PPG_AVALIACAO.RECONSIDERACAO recons "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH "
				+ "		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON preench.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO sitFichaArea ON sitFichaArea.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaFicha ON etapaFicha.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "
				//+ "AND etapaFicha.ID_TP_AVALIACAO = :tipoAval"
				+ "		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO "
				+ "		JOIN CORPORATIVO.AREA_AVALIACAO area ON fichaArea.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO "
				+ "		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO"	 
				+ " 	JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER entAval ON entAval.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " 
				+ "		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = entAval.ID_PROPOSTA_MINTER_DINTER " 
				+ "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = proposta.ID_IES_PROMOTORA " 
				+ "		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " 
				+ "		JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO" 
				+ "		JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " 
				+ "		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " 
				+ "		AND modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " 
				+ "		JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " 
				+ "		AND preench.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA " 
				+ "		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER " 
				+ "		JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER " 
				+ " 	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO"
				+"		where 1=1 ";

		
		if(whereArea)
			sql += " AND area.id_area_avaliacao = :idArea ";
		
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		
		sql += " AND tpSitProposta.id_prop_tp_situacao = :tiposSituacao ";
		
		sql += " AND ( ( " + SQLUtil.gerarStringIn("tpmd.ID_TIPO_MINTER_DINTER ", Arrays.asList(TipoMinterDinter.MINTER, 
																								TipoMinterDinter.MINTER_INTERNACIONAL, 
																								TipoMinterDinter.PCI_MESTRADO,
																								TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL,
																								TipoMinterDinter.PCI_MINTER,
																								TipoMinterDinter.PCI_MINTER_INTERNACIONAL)) 
				+ " AND recons.in_aprovada_mestrado = :inAprovadoMestrado ) " +
					" OR ( " + SQLUtil.gerarStringIn("tpmd.ID_TIPO_MINTER_DINTER ", Arrays.asList(TipoMinterDinter.DINTER, 
							TipoMinterDinter.DINTER_INTERNACIONAL, 
							TipoMinterDinter.PCI_DINTER,
							TipoMinterDinter.PCI_DINTER_INTERNACIONAL,
							TipoMinterDinter.PCI_DOUTORADO,
							TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL)) + " AND recons.IN_APROVADA_DOUTORADO = :inAprovadoDoutorado  ) ) "; 

	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idArea", idArea);
		q.setParameter("tiposSituacao", TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA);
		q.setParameter("inAprovadoMestrado", Boolean.FALSE);
		q.setParameter("inAprovadoDoutorado", Boolean.FALSE);
		
		if(idModalidade != null) 
			q.setParameter("idModalidade", idModalidade);
		
		List<PropostaMinterDinter> propostasReconsideracao = new ArrayList<PropostaMinterDinter>();
	
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.inicializaDados();
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());
	
			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNumeroProposta(((BigDecimal)obj[i++]).longValue());
			proposta.setAnoProposta(((BigDecimal)obj[i++]).longValue());
			
			proposta.getIesPromotora().setSgInstituicaoEnsino((String)obj[i++]);
			proposta.getIesReceptora().setSgInstituicaoEnsino((String)obj[i++]);
			
			proposta.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getPrograma().setNome((String)obj[i++]);
			
			proposta.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			proposta.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			proposta.getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacao().getTipo().setNome(((String)obj[i++]));
			
			//proposta.setIdContextoClientela(parseLong(obj[i++]));
			
			propostasReconsideracao.add(proposta);
		}		
		
		return propostasReconsideracao;

	}
	
	/**
	 * Método responsável em recuperar a quantidade de {@link PropostaMinterDinter} pendentes
	 * em análise pelo coordendor de programa
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @return
	 */
	public long qtPropostasPendenteAnaliseCoordPrograma(Long idIes , Long idPrograma){
	
		StringBuilder sql = new StringBuilder(" select count(distinct proposta.id_proposta_minter_dinter) ");
		sql.append(" from ppg_minter_dinter.proposta_minter_dinter proposta ");
		sql.append(" join ppg_gestao.programa_ppg programa on proposta.id_programa = programa.id_programa ");
		sql.append(" join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = proposta.id_ies_promotora ");
		sql.append(" join ppg_minter_dinter.situacao_prop_minter_dinter prop_situacao on proposta.id_situacao_prop_minter_dinter = prop_situacao.id_situacao_prop_minter_dinter ");
		sql.append(" join ppg_minter_dinter.prop_tp_situacao tipo_situacao on tipo_situacao.id_prop_tp_situacao = prop_situacao.id_prop_tp_situacao ");
		sql.append(" where tipo_situacao.id_prop_tp_situacao = :idSituacaoEmDiligenciaTecninca ");
		
		if(ValidatorUtil.isNotEmpty(idIes))
			sql.append(" and ies.id_instituicao_ensino = :idIes ");
		
		
		if(ValidatorUtil.isNotEmpty(idPrograma))
			sql.append(" and programa.id_programa = :idPrograma ");
		
		Query query = getEntityManager().createNativeQuery(sql.toString());
		
		query.setParameter("idSituacaoEmDiligenciaTecninca", TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA);
		
		if(ValidatorUtil.isNotEmpty(idIes))
			query.setParameter("idIes", idIes);
		
		if(ValidatorUtil.isNotEmpty(idPrograma))
			query.setParameter("idPrograma", idPrograma);
		
		BigDecimal count =(BigDecimal) query.getSingleResult();
		
		return count.longValue();
		
	}
	
	/**
	 * Recupera as {@link PropostaMinterDinter} pelo id
	 * 
	 * @param ids
	 * @return
	 */
	public List<PropostaMinterDinter> findPropostasByIds(List<Long> ids){
		
		StringBuilder hql = new StringBuilder(" select p.id_proposta_minter_dinter, p.nr_prop_minter_dinter , p.an_prop_minter_dinter , ");
		hql.append(" p.id_situacao_prop_minter_dinter, tipo.id_prop_tp_situacao , tipo.nm_prop_tp_situacao ");
		hql.append(" from ppg_minter_dinter.proposta_minter_dinter p ");
		hql.append(" join ppg_minter_dinter.situacao_prop_minter_dinter situacao on  p.id_situacao_prop_minter_dinter = situacao.id_situacao_prop_minter_dinter ");
		hql.append(" join ppg_minter_dinter.prop_tp_situacao tipo on tipo.id_prop_tp_situacao = situacao.id_prop_tp_situacao ");
		hql.append(" where p.id_proposta_minter_dinter in :ids ");
		
		
		Query query = getEntityManager().createNativeQuery(hql.toString());
		query.setParameter("ids", ids);
		
		List<Object[]> result = query.getResultList();
		
		List<PropostaMinterDinter> resultado = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaMinterDinter p = new PropostaMinterDinter();
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNumeroProposta(((BigDecimal)obj[i++]).longValue());
			p.setAnoProposta(((BigDecimal)obj[i++]).longValue());
			
			PropostaSituacaoMinterDinter propSituacao = new PropostaSituacaoMinterDinter();
			propSituacao.setId(((BigDecimal)obj[i++]).longValue());
			p.setSituacao(propSituacao);
			
			TipoSituacaoProjeto tipoSituacao = new TipoSituacaoProjeto(((BigDecimal)obj[i++]).longValue());
			tipoSituacao.setNome(parseString(obj[i++]));
			propSituacao.setTipo(tipoSituacao);
			
			if (!resultado.contains(p))
				resultado.add(p);
			
		}
		return resultado;
	}
	
	/**
	 * Indica se um programa já possui projeto minter e projeto dinter
	 * @param idPrograma
	 * @return
	 */
	public int qtdProjetoTipos(long idPrograma, List<Integer> tipos){
		
		String sql = " SELECT ID_PROGRAMA FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto " +
					 " JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao " +
					 " ON projeto.ID_SITUACAO_PROP_MINTER_DINTER = situacao.ID_SITUACAO_PROP_MINTER_DINTER " +
					 " WHERE ID_PROGRAMA = :idPrograma " +
					 " AND " + SQLUtil.gerarStringIn("ID_TIPO_MINTER_DINTER", tipos) +
					 " AND situacao.ID_PROP_TP_SITUACAO != :tipoRecusada " + 
					 " AND projeto.AN_PROP_MINTER_DINTER = :anoAtual ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("tipoRecusada", TipoSituacaoProjeto.RECUSADA_PRO_REITORIA);
		q.setParameter("anoAtual", CalendarUtil.getAnoAtual());
		
		return q.getResultList().size();
	}
	
	/**
	 * Verifica se existe outro projeto minter/dinter cadastrado no ano com as mesmas caracteristicas que o projeto passado como parâmetro
	 * 
	 * @param idProjeto
	 * @return
	 */
	
	public boolean possuiMesmoProjetoAnoAtual(long idProjeto, long idTipo){
		
		String sql = " SELECT projeto.ID_PROPOSTA_MINTER_DINTER " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto, " +
					 "		PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projetoAtual" +
					 " WHERE projeto.ID_PROGRAMA = projetoAtual.ID_PROGRAMA" +
					 "	AND projeto.ID_IES_RECEPTORA = projetoAtual.ID_IES_RECEPTORA" +
					 "	AND projeto.ID_PROPOSTA_MINTER_DINTER <> projetoAtual.ID_PROPOSTA_MINTER_DINTER" +
					 "	AND projeto.AN_PROP_MINTER_DINTER = :anoAtual" +
					 "	AND projetoAtual.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		if(idTipo > 0)
				 sql += "  AND projeto.id_tipo_minter_dinter = :idTipo ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("anoAtual", CalendarUtil.getAnoAtual());
		q.setParameter("idProjeto", idProjeto);
		
		if(idTipo > 0)
			q.setParameter("idTipo", idTipo);
		
		return !q.getResultList().isEmpty();		
	}
	
	public int qtdProgramasMinterDinterAtivoByTiposPrograma(long idPrograma, List<Integer> tipos){
		
		String sql = " SELECT DISTINCT minterdinter.id_minter_dinter " + 
				" FROM ppg_gestao.minter_dinter minterdinter " + 
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes " +
				" ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = minterdinter.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				" WHERE minterdinter.dt_inicio IS NOT NULL " + 
				" AND minterdinter.dt_inicio <= :dataAtual " + 
				" AND ( minterdinter.dt_fim IS NULL " + 
				"            OR minterdinter.dt_fim >= :dataAtual ) " + 
				" AND progIes.id_programa = :idPrograma " +
				" AND " + SQLUtil.gerarStringIn("minterdinter.ID_TIPO_MINTER_DINTER", tipos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("dataAtual", new Date());
		
		return q.getResultList().size();
		
	}
	
	public List<PropostaMinterDinter> findCadastroProjetoMinterDinter(long idCoordenador, long numero, long ano, 
			long idIesReceptora, long idTipoProjeto, List<Long> idsPrograma, long idSituacao){
		
		boolean whereCoordenador = (idCoordenador > 0);
		boolean whereNumeroAno = (numero > 0 && ano > 0);
		boolean whereIesReceptora = (idIesReceptora > 0);
		boolean whereTipoProjeto = (idTipoProjeto > 0);
		boolean wherePrograma = (!ValidatorUtil.isEmpty(idsPrograma));
		boolean whereSituacao = (idSituacao > 0);
		
		String sql = " SELECT projeto.id_proposta_minter_dinter, " +
					 "		  projeto.dh_cadastro, " +
					 "		  projeto.id_ies_promotora, " +
					 "		  projeto.NR_PROP_MINTER_DINTER, " +
					 "		  projeto.AN_PROP_MINTER_DINTER, " +
					 "		  pessoaIesR.NM_PESSOA as nmIesR, " +
					 "		  tipo.ID_TIPO_MINTER_DINTER, " +
					 "		  tipo.DS_TIPO_MINTER_DINTER, " +
					 " 		  programa.ID_PROGRAMA, " +
					 "		  programa.NM_PROGRAMA," +
					 "		  modalidade.ID_PROGRAMA_MODALIDADE," +
					 "		  modalidade.NM_PROGRAMA_MODALIDADE,  " +
					 "		  situacao.ID_SITUACAO_PROP_MINTER_DINTER, " +
					 "		  situacao.ID_PROP_TP_SITUACAO, " +
					 "		  tipoSit.NM_PROP_TP_SITUACAO, " +
					 "		  coordP.ID_COORDENADOR_MINTER_DINTER, " +
					 "		  pessoaCoordP.ID_PESSOA," +
					 "		  pessoaCoordP.NM_PESSOA " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto " +
					 " 	JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON projeto.ID_TIPO_MINTER_DINTER = tipo.ID_TIPO_MINTER_DINTER " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON projeto.ID_SITUACAO_PROP_MINTER_DINTER = situacao.ID_SITUACAO_PROP_MINTER_DINTER " +
					 "	JOIN ppg_minter_dinter.prop_tp_situacao tipoSit ON situacao.ID_PROP_TP_SITUACAO = tipoSit.ID_PROP_TP_SITUACAO" +
					 "	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordP ON coordP.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
					 "		AND coordP.IN_COORDENADOR_PROMOTORA = :coordPromotora" +
					 "	JOIN CORPORATIVO.PESSOA pessoaCoordP ON pessoaCoordP.ID_PESSOA = coordP.ID_PESSOA" +
					 "	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON iesR.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA" +
					 "	LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO" +
					 " WHERE 1=1 ";
		
		if (whereCoordenador)
			sql += " AND pessoaCoordP.ID_PESSOA = :idCoordenador ";
		
		if (wherePrograma)
			sql += " AND " + SQLUtil.gerarStringIn("projeto.ID_PROGRAMA", idsPrograma);
		
		if (whereNumeroAno)
			sql += " AND ( projeto.NR_PROP_MINTER_DINTER = :numero AND projeto.AN_PROP_MINTER_DINTER = :ano ) ";
		
		if (whereIesReceptora)
			sql += " AND projeto.ID_IES_RECEPTORA = :idIesReceptora ";
		
		if (whereTipoProjeto)
			sql += " AND projeto.ID_TIPO_MINTER_DINTER = :idTipoProjeto ";
		
		if (whereSituacao)
			sql += " AND tipoSit.id_prop_tp_situacao = :idTipoSit ";
		
		sql += " ORDER BY projeto.DH_CADASTRO desc ";
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("coordPromotora", Boolean.TRUE);
		
		if (whereCoordenador)
			q.setParameter("idCoordenador", idCoordenador);
		
		if (whereNumeroAno){
			q.setParameter("numero", numero);
			q.setParameter("ano", ano);
		}
		
		if (whereIesReceptora)
			q.setParameter("idIesReceptora", idIesReceptora);
		
		if(whereTipoProjeto)
			q.setParameter("idTipoProjeto", idTipoProjeto);
		
		if (whereSituacao)
			q.setParameter("idTipoSit", idSituacao);
					 		
		List<Object[]> lista = q.getResultList();
		
		List<PropostaMinterDinter> projetos = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : lista){
			PropostaMinterDinter projeto = new PropostaMinterDinter();
			
			int i = 0;
			projeto.setId(parseLong(obj[i++]));
			projeto.setDataCadastro((Date) obj[i++]);
			projeto.setIesPromotora(new InstituicaoEnsino(parseLong(obj[i++])));
			projeto.setNumeroProposta(parseLong(obj[i++]));
			projeto.setAnoProposta(parseLong(obj[i++]));
			projeto.setIesReceptora(new InstituicaoEnsino());
			projeto.getIesReceptora().setNmPessoa(parseString(obj[i++]));
			if (projeto.getIesReceptora().getNmPessoa() == null)
				projeto.getIesReceptora().setNmPessoa("-");
			projeto.setTipo(new TipoMinterDinter(parseLong(obj[i++])));
			projeto.getTipo().setDenominacao(parseString(obj[i++]));
			projeto.setPrograma(new Programa(parseLong(obj[i++])));
			projeto.getPrograma().setNome(parseString(obj[i++]));
			projeto.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			projeto.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			projeto.setSituacao(new PropostaSituacaoMinterDinter());
			projeto.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			projeto.getSituacao().setTipo(new TipoSituacaoProjeto(((BigDecimal) obj[i++]).longValue()));
			projeto.getSituacao().getTipo().setNome((String) obj[i++]);
			projeto.setCoordenadorPromotora(new CoordenadorMinterDinter());
			projeto.getCoordenadorPromotora().setId(parseLong(obj[i++]));
			projeto.getCoordenadorPromotora().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			projeto.getCoordenadorPromotora().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			projetos.add(projeto);
			
		}
		
		return projetos;
		
	}
	
	public PropostaMinterDinter findDadosDescricaoOrientacaoCronogramaProjeto(long idProjeto) {
		
		String sql = " SELECT ID_PROPOSTA_MINTER_DINTER, " +
					 "		  QT_VAGA_PREVISTA," +
					 "		  QT_VAGA_DOCENTE_PREVISTA, " +
					 "		  TX_JUSTIFICATIVA, " +
					 "		  TX_RELEVANCIA, " +
					 "		  TX_IMPACTO_PROJETO, " +
					 "		  TX_ORIENTACAO, " +
					 "		  TX_CRONOGRAMA, " +
					 "		  TX_OFERTA"	+
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER " +
					 " WHERE ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);

		List<Object[]> lista = q.getResultList();
				
		for (Object[] obj : lista){
			int i = 0;
			
			PropostaMinterDinter projeto = new PropostaMinterDinter(parseLong(obj[i++]));
			projeto.setQtVagasPrevistas(parseLong(obj[i++]));
			projeto.setQtvagasDocentesPrevistas(parseLong(obj[i++]));
			
			if (obj[i] != null)
				projeto.setJustificativaProjeto(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setRelevancia(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setImpacto(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setOrientacao(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setCronograma(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setOferta(parseString(obj[i++]));
			
			return projeto;
		}
		
		return null;
		
	}
	
	public PropostaMinterDinter findDadosPlanoAcademicoProjeto(long idProjeto) {
		
		String sql = " SELECT ID_PROPOSTA_MINTER_DINTER, TX_OBJETIVO_META, TX_CRITERIO_SELECAO, " +
					 "		  TX_PLANEJAMENTO_ESTAGIO, TX_ACAO_MINIMIZACAO_ENDOGENIA, " +
					 "		  IN_USO_TECNOLOGIA, TX_USO_TECNOLOGIA " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER " + 
					 " WHERE ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
	
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			PropostaMinterDinter projeto = new PropostaMinterDinter(parseLong(obj[i++]));
			
			if (obj[i] != null)
				projeto.setObjetivos(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setCriteriosSelecao(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setPlanejamentoEstagio(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setAcoesMinimizacaoEndogenia(parseString(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setUsoTecnologia(parseBoolean(obj[i++]));
			else i++;
			if (obj[i] != null)
				projeto.setDsUsoTecnologia(parseString(obj[i++]));
			else i++;
			
			return projeto;
		}
		
		return null;
	}
	
	/**
	 * Dada uma proposta, retorna as outras propostas que seu programa já submeteu
	 * @param idPrograma
	 * @param idProposta
	 * @return
	 */
	public List<PropostaMinterDinter> findOutrasPropostasByPrograma(long idPrograma, long idProposta){
		
		String sql = " SELECT distinct proposta.ID_PROPOSTA_MINTER_DINTER, " +
					 "		  proposta.AN_PROP_MINTER_DINTER, proposta.NR_PROP_MINTER_DINTER, " +
					 "		  proposta.ID_IES_RECEPTORA, situacao.ID_PROP_TP_SITUACAO, tipoSit.NM_PROP_TP_SITUACAO, " +
					 " 		  proposta.ID_TIPO_MINTER_DINTER, pessoaIes.NM_PESSOA, proposta.QT_VAGA_PREVISTA, proposta.dh_cadastro, programa.NM_PROGRAMA " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta " +
					 " 	LEFT JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = proposta.ID_IES_RECEPTORA " +
					 " 	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
					 " 	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER " +
					 " 	JOIN ppg_minter_dinter.prop_tp_situacao tipoSit ON tipoSit.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO " + 
					 " WHERE proposta.ID_PROGRAMA = :idPrograma " +
					 "	AND proposta.ID_PROPOSTA_MINTER_DINTER != :idProposta ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idProposta", idProposta);
		
		List<Object[]> lista = q.getResultList();
		List<PropostaMinterDinter> propostas = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : lista){
			PropostaMinterDinter p = new PropostaMinterDinter();
			int i = 0;
			
			p.setId(parseLong(obj[i++]));
			p.setAnoProposta(parseLong(obj[i++]));
			p.setNumeroProposta(parseLong(obj[i++]));
			if (obj[i] != null)
				p.setIesReceptora(new InstituicaoEnsino(((BigDecimal) obj[i]).longValue()));
			i++;
			
			p.setSituacao(new PropostaSituacaoMinterDinter());
			p.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			p.getSituacao().getTipo().setNome(parseString(obj[i++]));
			p.setTipo(new TipoMinterDinter(parseLong(obj[i++])));
			
			if (obj[i] != null)
				p.getIesReceptora().setNmPessoa((String) obj[i]);
			i++;
			if (obj[i] != null)
				p.setQtVagasPrevistas(((BigDecimal) obj[i]).longValue());
			i++;
			p.setDataCadastro((Date) obj[i++]);
			if (obj[i] != null){
				p.setPrograma(new Programa());
				p.getPrograma().setNome(parseString(obj[i++]));
			}
			i++;
			
			propostas.add(p);
		}
		
		return propostas;
	}
	
	/**
	 * Dada uma proposta, retorna as outras propostas em que a ies receptora ja foi receptora
	 * @param idPrograma
	 * @param idProposta
	 * @return
	 */
	public List<PropostaMinterDinter> findOutrasPropostasByIesReceptora(long idIes, long idProjeto){
		
		String sql = " SELECT projeto.ID_PROPOSTA_MINTER_DINTER, projeto.AN_PROP_MINTER_DINTER, projeto.NR_PROP_MINTER_DINTER, projeto.ID_IES_PROMOTORA, situacao.ID_PROP_TP_SITUACAO, tipoSit.NM_PROP_TP_SITUACAO, " +
					 " projeto.ID_TIPO_MINTER_DINTER, pessoaIes.NM_PESSOA, projeto.QT_VAGA_PREVISTA, projeto.dh_cadastro, programa.NM_PROGRAMA " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto " +
					 " LEFT JOIN CORPORATIVO.PESSOA pessoaIes " +
					 " ON pessoaIes.ID_PESSOA = projeto.ID_IES_RECEPTORA " +
					 " JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao " +
					 " ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
					 " JOIN ppg_minter_dinter.prop_tp_situacao tipoSit " +
					 " ON tipoSit.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO " +
					 " LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa " +
					 " ON projeto.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 " WHERE projeto.ID_IES_RECEPTORA = :idIes AND projeto.ID_PROPOSTA_MINTER_DINTER != :idProjeto " +
					 " AND projeto.AN_PROP_MINTER_DINTER <> :anoAtual";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idIes", idIes);
		q.setParameter("idProjeto", idProjeto);
		q.setParameter("anoAtual", CalendarUtil.getAnoAtual());
		
		List<Object[]> lista = q.getResultList();
		List<PropostaMinterDinter> propostas = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : lista){
			PropostaMinterDinter p = new PropostaMinterDinter();
			int i = 0;
			
			p.setId(parseLong(obj[i++]));
			p.setAnoProposta(parseLong(obj[i++]));
			p.setNumeroProposta(parseLong(obj[i++]));
			if (obj[i] != null)
				p.setIesPromotora(new InstituicaoEnsino(((BigDecimal) obj[i]).longValue()));
			i++;
			
			p.setSituacao(new PropostaSituacaoMinterDinter());
			p.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			p.getSituacao().getTipo().setNome(parseString(obj[i++]));
			p.setTipo(new TipoMinterDinter(parseLong(obj[i++])));
			
			if (obj[i] != null)
				p.getIesPromotora().setNmPessoa((String) obj[i]);
			i++;
			if (obj[i] != null)
				p.setQtVagasPrevistas(((BigDecimal) obj[i]).longValue());
			i++;
			p.setDataCadastro((Date) obj[i++]);
			p.setPrograma(new Programa());
			p.getPrograma().setNome(parseString(obj[i++]));
			
			propostas.add(p);
		}
		
		return propostas;
	}
	
	public InfraestruturaMinterDinter findInfraestruturaByProjeto(long idProjeto){
		
		String sql = " SELECT infraestrutura.ID_INFRAESTRUTURA_MINTER_DINT, infraestrutura.IN_IES_RECEPTORA_ACESSO_PERIOD, " +
					 " infraestrutura.TX_BIBLIOTECA, infraestrutura.TX_LABORATORIO, infraestrutura.TX_OUTRO_RECURSO " + 
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto " +
					 " JOIN PPG_MINTER_DINTER.INFRAESTRUTURA_MINTER_DINTER infraestrutura " +
					 " ON projeto.ID_INFRAESTRUTURA = infraestrutura.ID_INFRAESTRUTURA_MINTER_DINT " +
					 " WHERE projeto.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			InfraestruturaMinterDinter infraestrutura = new InfraestruturaMinterDinter();
			
			infraestrutura.setId(parseLong(obj[i++]));
			infraestrutura.setIesReceptoraAcessoPeriodicos(parseLong(obj[i++]) > 0);
			infraestrutura.setBiblioteca(parseString(obj[i++]));
			infraestrutura.setLaboratorios(parseString(obj[i++]));
			infraestrutura.setOutros(parseString(obj[i++]));
			
			return infraestrutura;
			
		}
		
		return new InfraestruturaMinterDinter();
		
	}

	public List<PropostaMinterDinter> findProjetosDiligenciaTecnicaPrazoExpirado(int diasMaxResposta) {
		List<Long> idSituacaoEmDiligenciaList = new ArrayList<>();
		idSituacaoEmDiligenciaList.add(TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA);
		idSituacaoEmDiligenciaList.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO);
		idSituacaoEmDiligenciaList.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA);

		String sql = "SELECT projeto.ID_PROPOSTA_MINTER_DINTER, " +
				"			 situacao.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"			 situacao.ID_PROP_TP_SITUACAO, " +
				"			 pessoaCoord.ID_PESSOA, " +
				"			 pessoaCoord.NM_PESSOA, " +
				" 			 sitAnterior.id_prop_tp_situacao as anterior "	+
				"	  FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
				"		JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
				"		JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordPromotora on coordPromotora.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
				"			AND coordPromotora.IN_COORDENADOR_PROMOTORA = :promotora " +
				"		JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = coordPromotora.ID_PESSOA " +
				"		JOIN ( SELECT MAX(situacao.dh_cadastro) AS dh_cadastro, " + 
				"            			proposta.id_proposta_minter_dinter               " + 
				"				FROM ppg_minter_dinter.situacao_prop_minter_dinter situacao   " + 
				"				JOIN ppg_minter_dinter.prop_tp_situacao tipoSituacao ON  situacao.id_prop_tp_situacao = tipoSituacao.id_prop_tp_situacao   " + 
				"				JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON situacao.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter   " + 
				"				WHERE situacao.ID_SITUACAO_PROP_MINTER_DINTER <> proposta.ID_SITUACAO_PROP_MINTER_DINTER " + 
				"   			 GROUP BY proposta.id_proposta_minter_dinter  " + 
				"    	) sitA ON sitA.id_proposta_minter_dinter =  projeto.id_proposta_minter_dinter   " + 
				"    	JOIN ppg_minter_dinter.situacao_prop_minter_dinter sitAnterior ON sitAnterior.dh_cadastro = sitA.dh_cadastro " + 
				"    	AND sitAnterior.id_proposta_minter_dinter = projeto.id_proposta_minter_dinter " +
				" WHERE 1 = 1 " +
				"		AND (trunc(:hoje) - trunc(situacao.DH_CADASTRO)) > :numDias " +
				" AND situacao.ID_PROP_TP_SITUACAO <> :prazoExpirado ";
		sql += " AND (" + SQLUtil.gerarStringIn("situacao.ID_PROP_TP_SITUACAO", idSituacaoEmDiligenciaList) + " OR " + SQLUtil.gerarStringIn("sitAnterior.id_prop_tp_situacao", idSituacaoEmDiligenciaList) + " ) ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("numDias", diasMaxResposta);
		q.setParameter("prazoExpirado", TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO);
		q.setParameter("promotora", Boolean.TRUE);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> objetos = q.getResultList();
		List<PropostaMinterDinter> resultados = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : objetos){
			
			int i = 0;
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.setId(parseLong(obj[i++]));
			proposta.setSituacao(new PropostaSituacaoMinterDinter());
			proposta.getSituacao().setId(parseLong(obj[i++]));
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			proposta.setCoordenadorPromotora(new CoordenadorMinterDinter());
			proposta.getCoordenadorPromotora().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			proposta.getCoordenadorPromotora().getPessoa().setNmPessoa(parseString(obj[i++]));
			proposta.setSituacaoAnterior(new PropostaSituacaoMinterDinter());
			proposta.getSituacaoAnterior().setId(parseLong(obj[i++]));
			
			if (!resultados.contains(proposta))
				resultados.add(proposta);
			
		}
		
		return resultados;
	}
	
	public List<PropostaMinterDinter> findProjetosDiligenciaDocumentalPrazoExpirado(int diasMaxResposta) {
		String sql = "SELECT projeto.ID_PROPOSTA_MINTER_DINTER, " +
				"			 situacao.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"			 situacao.ID_PROP_TP_SITUACAO, " +
				"			 pessoaCoord.ID_PESSOA, " +
				"			 pessoaCoord.NM_PESSOA " +
				"	  FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
				"		JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
				"		JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordPromotora on coordPromotora.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER " +
				"			AND coordPromotora.IN_COORDENADOR_PROMOTORA = :promotora " +
				"		JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = coordPromotora.ID_PESSOA " +
				"	  WHERE situacao.ID_PROP_TP_SITUACAO IN (:emDiligenciaDocumental, :diligenciaEnviadaProReitoria, " +
			    "        :diligienciaRetornada, :diligienciaDocumentalCriacao, :diligienciaDocumentalResposta)" +
				"		AND (trunc(:hoje) - trunc(situacao.DH_CADASTRO)) > :numDias ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("emDiligenciaDocumental", TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL);
		q.setParameter("diligenciaEnviadaProReitoria", TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA);
		q.setParameter("diligienciaRetornada", TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA);
		q.setParameter("diligienciaDocumentalCriacao", TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_CRIACAO);
		q.setParameter("diligienciaDocumentalResposta", TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_RESPOSTA);
		
		
		q.setParameter("numDias", diasMaxResposta);
		q.setParameter("promotora", Boolean.TRUE);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> objetos = q.getResultList();
		List<PropostaMinterDinter> resultados = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : objetos){
			
			int i = 0;
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.setId(parseLong(obj[i++]));
			proposta.setSituacao(new PropostaSituacaoMinterDinter());
			proposta.getSituacao().setId(parseLong(obj[i++]));
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			proposta.setCoordenadorPromotora(new CoordenadorMinterDinter());
			proposta.getCoordenadorPromotora().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			proposta.getCoordenadorPromotora().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			if (!resultados.contains(proposta))
				resultados.add(proposta);
			
		}
		
		return resultados;
	}
	
	public List<Long> findArquivosReconsideracaoByProjeto(Long idProjeto){
		
		String sql = " SELECT recDoc.ID_DOCUMENTO " +
					 " FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fp " +
					 " 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fap ON fp.ID_FICHA_AVALIACAO_PREENCHIDA = fap.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " 	JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER prop ON fp.ID_PROPOSTA_MINTER_DINTER = prop.ID_PROPOSTA_MINTER_DINTER " +
					 " 	JOIN PPG_AVALIACAO.RECONSIDERACAO rec ON rec.ID_FICHA_AVALIACAO_PREENCHIDA = fap.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " 	JOIN PPG_AVALIACAO.RECONSIDERACAO_DOCUMENTO recDoc ON rec.ID_RECONSIDERACAO = recDoc.ID_RECONSIDERACAO " +
					 " WHERE prop.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProjeto", idProjeto);
		
		return q.getResultList();
		
	}
	
	public String findValorParametroByNome(String nome){
		
		String sql = "SELECT DS_VALOR_CONFIGURACAO FROM PPG_AVALIACAO.CONFIGURACAO_AVALIACAO WHERE UPPER(NM_CONFIGURACAO_AVALIACAO) = :nome ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("nome", nome.toUpperCase());
		
		return (String) q.getSingleResult();
		
	}
	
	/**
	 * Responsável pelas propostas Minter/Dinter de acordo com com os projetos
	 * Minter/Dinter
	 * 
	 * @param projetos
	 * @return
	 */
	public Map<PropostaMinterDinter, Map<String, Object>> findReconsideracaoByProjetosMinterDinter(
			List<Long> projetos) {
		String sql =" SELECT prop.ID_PROPOSTA_MINTER_DINTER ," +
				"			 prop.ID_TIPO_MINTER_DINTER, " +
				"			 recon.ID_RECONSIDERACAO, " +
				"			 recon.IN_APROVADA_MESTRADO , " +
				"			 recon.IN_APROVADA_DOUTORADO  " +
				"	  FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProp " +
				"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER prop ON fichaProp.ID_PROPOSTA_MINTER_DINTER = prop.ID_PROPOSTA_MINTER_DINTER " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.id_ficha_avaliacao_preenchida = fichaPreen.id_ficha_avaliacao_preenchida " +
				"		JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON  recon.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"	  WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROPOSTA_MINTER_DINTER", projetos) ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<PropostaMinterDinter, Map<String, Object>> resultado = new HashMap<PropostaMinterDinter, Map<String, Object>>();
		
		for (Object[] obj : result){
			int i = 0;
			
			Map<String, Object> reconsideracao = new HashMap<String, Object>();
			PropostaMinterDinter prop = new PropostaMinterDinter();
			
			prop.setId(parseLong(obj[i++]));
			prop.setTipo(new TipoMinterDinter(parseLong(obj[i++])));
			reconsideracao.put("id", parseLong(obj[i++]));
			reconsideracao.put("aprovadaMestrado", (parseLong(obj[i++])) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.put("aprovadaDoutorado", (parseLong(obj[i++])) == 0 ? Boolean.FALSE : Boolean.TRUE);
			
			if (!resultado.containsKey(prop))
				resultado.put(prop, reconsideracao);
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar as FichaAvaliacaoMinterDinter pelos projetos
	 * Minter/Dinter
	 * 
	 * @param propostas
	 * @param situacaoPreenc
	 * @return
	 */
	public Map<Long, Map<String, Object>> findNotaAprovacaoByPropostas(List<Long> propostas, Long situacaoPreenc){
		String sql = "SELECT prop.id_proposta_minter_dinter, " +
				"			 tipo.ID_TIPO_MINTER_DINTER, "
				+ "			 tipo.SG_TIPO_MINTER_DINTER, "
				+ "			 fichaProp.ID_FICHA_AVAL_MINTER_DINTER,"
				+ "			 fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA, "
				+ "			 fichaPreen.IN_APROVADA, "
				+ "			 fichaPreen.VL_NOTA_MESTRADO, "
				+ "			 fichaPreen.IN_APROVADA_DOUTORADO, "
				+ "			 fichaPreen.VL_NOTA_DOUTORADO "
				+ "	  FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProp "
				+ "  	JOIN PPG_MINTER_DINTER.proposta_minter_dinter prop ON fichaProp.id_proposta_minter_dinter = prop.id_proposta_minter_dinter "
				+ "		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = prop.ID_TIPO_MINTER_DINTER  " 
				+ "	 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA"
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "	  WHERE "+ SQLUtil.gerarStringIn("prop.id_proposta_minter_dinter", propostas);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			sql += " AND sitFichaPreen.ID_TP_SITUACAO_FICHA_PREENCH = :sitPreenc ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			q.setParameter("sitPreenc", situacaoPreenc);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, Map<String, Object>> resultado = new HashMap<Long, Map<String, Object>>();
		
		for (Object[] obj : result){
			int i = 0;
			Map<String, Object> ficha = new HashMap<String, Object>();
		
			ficha.put("proposta", new PropostaMinterDinter());
			
			((PropostaMinterDinter)ficha.get("proposta")).setId(parseLong(obj[i++]));
			((PropostaMinterDinter)ficha.get("proposta")).setTipo(new TipoMinterDinter());
			((PropostaMinterDinter)ficha.get("proposta")).getTipo().setId(parseLong(obj[i++]));
			((PropostaMinterDinter)ficha.get("proposta")).getTipo().setSigla(parseString(obj[i++]));
			ficha.put("idFicha", parseLong(obj[i++]));
			ficha.put("preenchimentoFichaId", parseLong(obj[i++]));
			ficha.put("preenchimentoFichaAprovada", (parseLong(obj[i++])) == 0 ? Boolean.FALSE : Boolean.TRUE);
			ficha.put("preenchimentoFichaNota", parseLong(obj[i++]));
			ficha.put("preenchimentoFichaAprovadaDoutorado", (parseLong(obj[i++])) == 0 ? Boolean.FALSE : Boolean.TRUE);
			ficha.put("preenchimentoFichaNotaDoutorado", parseLong(obj[i++]));

			ficha.put("possuiMestrado", ((PropostaMinterDinter)ficha.get("proposta")).getTipo().isMestrado());
			ficha.put("possuiDoutorado", ((PropostaMinterDinter)ficha.get("proposta")).getTipo().isDoutorado());
						
			if (!resultado.containsKey(((PropostaMinterDinter)ficha.get("proposta")).getId()))
				resultado.put(((PropostaMinterDinter)ficha.get("proposta")).getId(), ficha);
			else {
				if ((boolean) resultado.get(((PropostaMinterDinter)ficha.get("proposta")).getId()).get("possuiMestrado"))
					resultado.get(((Map<String, Object>)ficha.get("proposta")).put("possuiDoutorado", ficha.get("possuiDoutorado")));
				if ((boolean) resultado.get(((PropostaMinterDinter)ficha.get("proposta")).getId()).get("possuiDoutorado"))
					resultado.get(((Map<String, Object>)ficha.get("proposta")).put("possuiMestrado", ficha.get("possuiMestrado")));
			}
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as {@link PropostaMinterDinter}  passíveis de
	 * conclusão
	 * 
	 * @param num
	 * @param ano
	 * @param ies
	 * @param nomePrograma
	 * @param modalidade
	 * @param area
	 * @param situacoes
	 * @param dataReconsideracao
	 * @param idEtapa 
	 * @return
	 */
	public List<PropostaMinterDinter> findPropostasDisponivelConclusaoRecomendadas(Long num, Long ano, Long iesPromorota, Long iesReceptora, 
			String nomePrograma, Long area, List<Long> situacoes, Long idTipo, Date dataReconsideracao, Long idEtapa){
		
		boolean whereIesPromorota = (iesPromorota != null && iesPromorota > 0) ? true : false;
		boolean whereIesReceptora = (iesReceptora != null && iesReceptora > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		
		String sql ="	SELECT 		proposta.id_proposta_minter_dinter,  "+
					"				proposta.nr_prop_minter_dinter,  "+
					"				proposta.an_prop_minter_dinter,  "+
					"				tpMD.ID_TIPO_MINTER_DINTER,  "+
					"				tpMD.DS_TIPO_MINTER_DINTER,  " +
					"				tpMD.SG_TIPO_MINTER_DINTER, "+
					"				ies.id_instituicao_ensino,  "+
					"				ies.sg_instituicao_ensino,  "+
					"				pessoaIes.nm_pessoa,  "+
					"				iesR.id_instituicao_ensino AS idIesR,  "+
					"				iesR.sg_instituicao_ensino AS sgIesR,  "+
					"				pessoaIesR.nm_pessoa AS nmIesR,  "+
					"				programa.id_programa,  "+
					"				programa.nm_programa,  "+
					"				modalidade.ID_PROGRAMA_MODALIDADE,  "+
					"				modalidade.NM_PROGRAMA_MODALIDADE,  "+
					"				area.ID_AREA_AVALIACAO, "+
					"				area.nm_area_avaliacao,  "+
					"				sitProposta.ID_SITUACAO_PROP_MINTER_DINTER,  "+
					"				tpSitProposta.id_prop_tp_situacao,  "+
					"				tpSitProposta.NM_PROP_TP_SITUACAO  "+
					"	FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProp "+
					"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA  "+
					"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA  "+
					"   	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON preench.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO   " +
					" 		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON preench.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
					"  		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaFicha ON etapaFicha.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO	" +
					"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH  "+
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = fichaProp.ID_PROPOSTA_MINTER_DINTER "+
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA "+
					"		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER  "+
					"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL "+
					"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO "+
					"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE "+
					"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON proposta.ID_IES_PROMOTORA = ies.ID_INSTITUICAO_ENSINO "+
					"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  "+
					"		JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO "+
					"		JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO  "+
					"		JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER "+
					"		JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO " +
			    	"       JOIN PPG_AVALIACAO.RECONSIDERACAO REC ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = REC.ID_FICHA_AVALIACAO_PREENCHIDA " +
					"	WHERE preench.DT_DISPONIVEL IS NOT NULL "+
					"		AND (preench.IN_APROVADA = :aprovado OR " +
				    "            preench.IN_APROVADA_DOUTORADO = :aprovado OR " +
				    "            REC.IN_APROVADA_MESTRADO_CTC = :aprovado OR " +
				    "            REC.IN_APROVADA_DOUTORADO_CTC = :aprovado ) " +
					"		AND "+ SQLUtil.gerarStringIn("tpSitProposta.ID_PROP_TP_SITUACAO", situacoes) ;
		
		if (ValidatorUtil.isNotEmpty(dataReconsideracao))
			sql += " AND TRUNC(preench.DT_DISPONIVEL) < :dataRecon ";
		
		if (whereNumProposta)
			sql += " AND (proposta.nr_prop_minter_dinter = :numero AND proposta.an_prop_minter_dinter = :ano) ";
		
		if (wherePrograma)
			sql += " AND UPPER(programa.nm_programa) LIKE ('%' || :nomePrograma || '%') ";
		
		if (whereIesPromorota)
			sql += " AND  ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereIesReceptora)
			sql += " AND  iesR.ID_INSTITUICAO_ENSINO = :iesR ";
		
		if (whereArea)
			sql += " AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereTipo)
			sql += " AND tpMD.ID_TIPO_MINTER_DINTER = :tipo ";
		
		if (ValidatorUtil.isNotEmpty(idEtapa))
			sql += " AND etapaFicha.ID_ETAPA_AVALIACAO = :idEtapa";
		
		sql += " ORDER BY proposta.nr_prop_minter_dinter ASC,proposta.an_prop_minter_dinter ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("aprovado", Boolean.TRUE);
		
		if (ValidatorUtil.isNotEmpty(dataReconsideracao))
			q.setParameter("dataRecon", dataReconsideracao, TemporalType.DATE);
		
		if (whereNumProposta) {
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereIesPromorota)
			q.setParameter("ies", iesPromorota);
		
		if (whereIesReceptora)
			q.setParameter("iesR", iesReceptora);
		
		if (whereTipo)
			q.setParameter("tipo", idTipo);
		
		if (ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("idEtapa", idEtapa);
		
		List<Object[]> lista = q.getResultList();
		
		List<PropostaMinterDinter> resultado = new ArrayList<PropostaMinterDinter>();
		
		
		for (Object[] obj : lista){
			int i = 0;
		
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.inicializaDados();
			
			proposta.setId(parseLong(obj[i++]));
			proposta.setNumeroProposta(parseLong(obj[i++]));
			proposta.setAnoProposta(parseLong(obj[i++]));
			proposta.setTipo(new TipoMinterDinter());
			proposta.getTipo().setId(parseLong(obj[i++]));
			proposta.getTipo().setDenominacao(parseString(obj[i++]));
			proposta.getTipo().setSigla(parseString(obj[i++]));
			proposta.setIesPromotora(new InstituicaoEnsino());
			proposta.getIesPromotora().inicializarVariaveis();
			proposta.getIesPromotora().setId(parseLong(obj[i++]));
			proposta.getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			proposta.getIesPromotora().setNmPessoa(parseString(obj[i++]));
			proposta.setIesReceptora(new InstituicaoEnsino());
			proposta.getIesReceptora().inicializarVariaveis();
			proposta.getIesReceptora().setId(parseLong(obj[i++]));
			proposta.getIesReceptora().setSgInstituicaoEnsino(parseString(obj[i++]));
			proposta.getIesReceptora().setNmPessoa(parseString(obj[i++]));
			
			Object idProg = obj[i++];
			Object nmProg = obj[i++];
			proposta.setPrograma(new Programa());
			proposta.getPrograma().inicializarVariaveis();
			
			if (ValidatorUtil.isNotEmpty(idProg)){
				proposta.getPrograma().setId((parseLong(idProg)).longValue());
				proposta.getPrograma().setNome(parseString(nmProg));
			}
			
			proposta.getPrograma().setModalidade(new ProgramaModalidade());
			proposta.getPrograma().getModalidade().setId(parseLong(obj[i++]));
			proposta.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			proposta.getAreaAvaliacao().setId(parseLong(obj[i++]));
			proposta.getAreaAvaliacao().setNome(parseString(obj[i++]));
			proposta.getSituacao().setId(parseLong(obj[i++]));
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());
			proposta.getSituacao().getTipo().setId(parseLong(obj[i++]));
			proposta.getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			resultado.add(proposta);

		}
		return resultado;
	}
	
	public boolean isProjetoAntigoByPropostaMinterDinter(long idPropostaMD){
		
		checkExitencia(PropostaMinterDinter.class, idPropostaMD);
		String sql = "	SELECT COUNT(p.ID_PROPOSTA_MINTER_DINTER) " +
					 "	FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER p" +
					 "	WHERE p.ID_PROPOSTA_MINTER_DINTER = :proposta " +
					 "		AND p.an_prop_minter_dinter <= :anoLimite ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("proposta", idPropostaMD);
		q.setParameter("anoLimite", PropostaMinterDinter.ANO_PROJETO_ANTIGO);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public List<PropostaMinterDinter> findPropostasReconsideradasDisponivelConclusao(Long numero, Long ano, String nomePrograma, 
			Long modalidade, Long ies, Long iesReceptora, Long area, List<Long> situacoes, long tipoConsulta) throws DAOException{
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (numero != null && ano != null && numero > 0 && ano > 0);
		boolean whereIesReceptora = (iesReceptora != null && iesReceptora > 0);
		boolean whereTipo = (tipoConsulta > 0);
		
		String select = "SELECT DISTINCT ";
		
		String projecaoMinterDinter = "proposta.id_proposta_minter_dinter, " +
				"					   proposta.nr_prop_minter_dinter, " +
				"					   proposta.an_prop_minter_dinter, " +
				"					   tpMD.ID_TIPO_MINTER_DINTER, " +
				"					   tpMD.DS_TIPO_MINTER_DINTER, " +
				"					   tpMD.SG_TIPO_MINTER_DINTER, " +
				"					   ies.id_instituicao_ensino, " +
				"					   ies.sg_instituicao_ensino, " +
				"					   pessoaIes.nm_pessoa, " +
				"					   iesR.id_instituicao_ensino AS idIesR, " +
				"					   iesR.sg_instituicao_ensino AS sgIesR, " +
				"					   pessoaIesR.nm_pessoa AS nmIesR, " +
				"					   programa.id_programa, " +
				"					   programa.nm_programa, " +
				"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
				"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					   area.ID_AREA_AVALIACAO," +
				"					   area.nm_area_avaliacao, " +
				"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					   tpSitProposta.id_prop_tp_situacao, " +
				"					   tpSitProposta.NM_PROP_TP_SITUACAO " +
				"FROM PPG_AVALIACAO.RECONSIDERACAO recons  " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA  " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA  " +
				"			JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH  " +
				"			JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON preench.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO  " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO sitFichaArea ON sitFichaArea.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO  " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON preench.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaFicha ON etapaFicha.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO " +
				"			JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"			 JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = fichaProposta.ID_PROPOSTA_MINTER_DINTER" +
				"			 JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA" +
				"			 JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER " +
				"			 JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
				"			 JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO" +
				"			 JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE" +
				"			 JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON proposta.ID_IES_PROMOTORA = ies.ID_INSTITUICAO_ENSINO" +
				"			 JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"			 JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO" +
				"			 JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " +
				"			 JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER" +
				"			 JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO";
				
		String where = " WHERE etapaFicha.ID_TP_AVALIACAO = :tipoAval  " +
					   "			AND recons.DT_DISPONIVEL IS NOT NULL " +
					   "			AND "+SQLUtil.gerarStringIn("tpSitProposta.id_prop_tp_situacao", situacoes)+
					   "			AND tpSitFichaPreenc.id_tp_situacao_ficha_preenchid = :fichachanceladaAvaliacao "+
					   "			AND ((recons.IN_APROVADA_MESTRADO = :aprovado) " +
					"					OR" +
					"				 (recons.IN_APROVADA_DOUTORADO = :aprovado)) ";
		
		if (whereArea)
			where += " AND area.ID_AREA_AVALIACAO = :areaAval ";
		if (whereIes)
			where += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (whereIesReceptora)
			where += "	AND iesR.ID_INSTITUICAO_ENSINO = :iesR ";
		if (whereTipo)
			where += "	AND tpMD.ID_TIPO_MINTER_DINTER = :idTipo ";
		if(whereModalidade)
			where += " 			AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";			
		if (whereNumProposta)
			where += "			AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ";
		if(wherePrograma)
			where += " 			AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";
		
		String query = select + projecaoMinterDinter + where;
		
		Query q = getEntityManager().createNativeQuery(query);
		
		q.setParameter("fichachanceladaAvaliacao", TipoSituacaoFichaPreenchidaAdapter.CHANCELADA_AVALIACAO);
		q.setParameter("tipoAval", FacadeFabricaDominio.getFabricaAvaliacao().newTipoAvaliacao().isAvaliacaoMinterDinter());
		q.setParameter("aprovado", Boolean.TRUE);
		
		if (whereArea)
			q.setParameter("areaAval", area);
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);
		if (whereNumProposta){
			q.setParameter("numeroProposta", numero);
			q.setParameter("anoProposta", ano);
		}
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);		
		if(whereIes)
			q.setParameter("ies", ies);
		if (whereIesReceptora)
			q.setParameter("iesR", iesReceptora);
		if (whereTipo)
			q.setParameter("idTipo", tipoConsulta);
		
		List<Object[]> result = q.getResultList();
		
		List<PropostaMinterDinter> lista = new ArrayList<PropostaMinterDinter>();
		
		for (Object[] obj : result) {
			
			int i = 0;
			
			PropostaMinterDinter projeto = new PropostaMinterDinter();
			projeto.inicializaDados();
			projeto.setId(parseLong(obj[i++]));
			projeto.setNumeroProposta(parseLong(obj[i++]));
			projeto.setAnoProposta(parseLong(obj[i++]));
			projeto.setTipo(new TipoMinterDinter());
			projeto.getTipo().setId(parseLong(obj[i++]));
			projeto.getTipo().setDenominacao(parseString(obj[i++]));
			projeto.getTipo().setSigla(parseString(obj[i++]));
			projeto.setIesPromotora(new InstituicaoEnsino());
			projeto.getIesPromotora().inicializarVariaveis();
			projeto.getIesPromotora().setId(parseLong(obj[i++]));
			projeto.getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			projeto.getIesPromotora().setNmPessoa(parseString(obj[i++]));
			projeto.setIesReceptora(new InstituicaoEnsino());
			projeto.getIesReceptora().inicializarVariaveis();
			projeto.getIesReceptora().setId(parseLong(obj[i++]));
			projeto.getIesReceptora().setSgInstituicaoEnsino(parseString(obj[i++]));
			projeto.getIesReceptora().setNmPessoa(parseString(obj[i++]));
			
			Object idProg = obj[i++];
			Object nmProg = obj[i++];
			projeto.setPrograma(new Programa());
			projeto.getPrograma().inicializarVariaveis();
			
			if (ValidatorUtil.isNotEmpty(idProg)){
				projeto.getPrograma().setId(parseLong(idProg));
				projeto.getPrograma().setNome(parseString(nmProg));
			}
			
			projeto.getPrograma().setModalidade(new ProgramaModalidade());
			projeto.getPrograma().getModalidade().setId(parseLong(obj[i++]));
			projeto.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			projeto.getPrograma().setAreaConhecimento(new AreaConhecimento());
			projeto.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			projeto.getAreaAvaliacao().setId(parseLong(obj[i++]));
			projeto.getAreaAvaliacao().setNome(parseString(obj[i++]));
			projeto.getSituacao().setId(parseLong(obj[i++]));
			projeto.getSituacao().setTipo(new TipoSituacaoProjeto());
			projeto.getSituacao().getTipo().setId(parseLong(obj[i++]));
			projeto.getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			if (!lista.contains(projeto))
				lista.add(projeto);
		}
		
		return lista;
	}
	
	public boolean findPropostaClientela(long idProposta){
		
		String sql = "	SELECT COUNT(prop.ID_PROPOSTA_MINTER_DINTER) " +
					 "	FROM PPG_MINTER_DINTER.entidade_aval_minter_dinter ent " +
					 "  JOIN PPG_MINTER_DINTER.proposta_minter_dinter prop ON prop.id_proposta_minter_dinter = ent.id_proposta_minter_dinter " +
					 "  JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
					 "  JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO " +
					 "	WHERE prop.ID_PROPOSTA_MINTER_DINTER = :proposta " +
					 "		AND clientela.DH_FIM_CONTEXTO >= :dataAtual " +
					 " 		AND etapa.ID_TP_ETAPA = :avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("proposta", idProposta);
		q.setParameter("dataAtual", new Date());
		q.setParameter("avaliacao", 1L);
		
		return parseLong(q.getSingleResult()) > 0;
	}
}