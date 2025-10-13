package br.gov.capes.sucupira.ppgcoleta.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por recuperar informações em comum no envio do coleta.
 * 
 * @author Thalisson Muriel
 *
 */
public class DadosColetaDao extends GenericDao{
	
	/**
	 * Retorna os {@link RelacionamentoPessoa} de docentes, discentes e participantes externos 
	 * de acordo com um programa
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, RelacionamentoPessoa> findRelacionamentosByPrograma(long idPrograma, int ano){
		
		String sql = 	" SELECT distinct rp.id_relacionamento, pessoa.id_pessoa, pessoa.nm_pessoa, p.dt_nascimento, p.tp_genero, " +
						" COALESCE(pais.id_pais,0), COALESCE(pais.nm_pais,''), papel.id_papel_pessoa, papel.id_tipo_papel, " +
						" rp.id_tipo_relacionamento, superPapel.id_pessoa as id_pessoa_ies " +
		
						" FROM corporativo.pessoa_fisica p " +
						" INNER JOIN CORPORATIVO.pessoa pessoa ON (pessoa.id_pessoa = p.id_pessoa_fisica) " +
						" LEFT JOIN CORPORATIVO.identificador_registrado ident ON (ident.id_pessoa = p.id_pessoa_fisica) " +
						" LEFT JOIN CORPORATIVO.pais pais ON (pais.id_pais = pessoa.id_pais) " +
						" INNER JOIN CORPORATIVO.papel_pessoa pp ON (p.id_pessoa_fisica = pp.id_pessoa ) " +
						" INNER JOIN CORPORATIVO.relacionamento_pessoa rp ON (rp.id_sub_papel = pp.id_papel_pessoa ) " +
						" INNER JOIN CORPORATIVO.papel_pessoa papel ON (rp.id_sub_papel = papel.id_papel_pessoa) " +
						" INNER JOIN CORPORATIVO.papel_pessoa superPapel ON (rp.id_super_papel = superPapel.id_papel_pessoa) " +
						" WHERE rp.id_relacionamento IN ( " +
						
						buildFinRelacionamentosDiscente() +
						"  UNION ALL " +
						buildFinRelacionamentosParticipante() +
						"  UNION ALL " +
						buildFinRelacionamentosDocente() +
						
						" ) ";

		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, RelacionamentoPessoa> mapa = new HashMap<Long, RelacionamentoPessoa>();
		
		for (int i = 0; i < lista.size(); i++) {
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.setTipoRelacionamento(new TipoRelacionamentoPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.getSubPapel().setTipoPapel(new TipoPapelPessoa());
			rel.getPessoaFisica().setPais(new Pais());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			rel.setId(((BigDecimal)obj[j++]).longValue());
			rel.getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
			rel.getPessoaFisica().setNmPessoa((String)obj[j++]);
			rel.getPessoaFisica().setDtNascimento((Date)obj[j++]);
			rel.getPessoaFisica().setTpGenero((String)obj[j++]);
			rel.getPessoaFisica().getPais().setId(((BigDecimal)obj[j++]).longValue());
			rel.getPessoaFisica().getPais().setNmPais((String)obj[j++]);
			rel.getSubPapel().setId(((BigDecimal)obj[j++]).longValue());
			rel.getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
			rel.getTipoRelacionamento().setId(((BigDecimal)obj[j++]).longValue());
			
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));
			
			if(!mapa.containsKey(rel.getId()))
				mapa.put(rel.getId(), rel);
		}
		
		return mapa;
	}
	
	/**
	 * Cria uma string de busca dos relacionamentos dos docentes no programa
	 * @return
	 */
	private String buildFinRelacionamentosDocente() {
		return 	"  SELECT DISTINCT docente.id_relacionamento " +
				"  FROM ppg_online.docente docente " +
				"  JOIN ppg_gestao.programa_instituicao_ensino pies_docente ON pies_docente.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				"  JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
				"  WHERE pies_docente.id_programa = :idPrograma " +
				"  AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
				"  AND ( " +
				"    docente_categoria.dt_fim IS NULL " +
				"    OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
				"  ) " ;
	}

	/**
	 * Cria uma string de busca dos relacionamentos dos participantes externos no programa
	 * @return
	 */
	private String buildFinRelacionamentosParticipante() {
		return 	"  SELECT DISTINCT participante.id_relacionamento " +
				"  FROM ppg_online.participante_ppg_ies participante " +
				"  JOIN ppg_gestao.programa_instituicao_ensino pies_participante ON participante.id_programa_instituicao_ensino = pies_participante.id_programa_instituicao_ensino " +
				"  JOIN ppg_online.tp_participacao_participante tipoPartExt ON participante.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
				"  JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
				"  WHERE pies_participante.id_programa = :idPrograma " +
				"  AND EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
				"  AND ( " +
				"    tipoPartExt.dh_fim IS NULL " +
				"    OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
				"  ) " ;
	}

	/**
	 * Cria uma string de busca dos relacionamentos dos discentes no programa
	 * @return
	 */
	private String buildFinRelacionamentosDiscente(){
		return 	"  SELECT DISTINCT dis_ies.id_relacionamento " +
				"  FROM ppg_online.discente discente " +
				"  JOIN ppg_online.discente_ies dis_ies on discente.id_discente = dis_ies.id_discente " +
				"  JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
				"  JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
				"  WHERE discente.dh_exclusao IS NULL " +
				"  AND discente.id_programa = :idPrograma " +
				DiscenteDao.FILTRO_SITUACAO_ANO + 
				DiscenteDao.FILTRO_SITUACAO_ANO_IES +
				/**
				 * TODO
				 * 
				 * Necessário adicionar filtro de situação por ano para a entidade DiscenteIes também.
				 * 
				 * */
				"  AND ( " +
				"    EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
				"    OR ( sit_discente_ano.cd_valor <> :codSaida " +
				"         AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
				"       ) " +
				"  ) ";
	}
	
	/**
	 * Responsável por recuperar os {@link IdentificadorRegistrado} das pessoas informadas
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Pessoa, IdentificadorRegistrado> findUltimoIdentificadorByPessoa(Collection<Long> idsPessoa) {
		String sql = "SELECT identificador.id_identificador_registrado, identificador.ds_identificador_registrado, " +
				" identificador.nm_orgao_expedidor, identificador.id_pessoa, tipoId.id_tipo_identificador, " +
				" tipoId.ds_tipo_identificador, pais.id_pais, pais.nm_pais, uf.id_uf, uf.nm_uf " +
				
				" FROM corporativo.identificador_registrado identificador " +
				" JOIN corporativo.tipo_identificador_registrado tipoId ON identificador.id_tipo_identificador = tipoId.id_tipo_identificador " +
				" LEFT JOIN corporativo.pais pais ON identificador.id_pais_expedidor = pais.id_pais " +
				" LEFT JOIN corporativo.uf uf ON identificador.id_uf_orgao_expedidor = uf.id_uf " +
				
				" WHERE " + SQLUtil.gerarStringIn("identificador.id_pessoa", idsPessoa) +
				" AND tipoId.id_tipo_identificador IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
																				TipoIdentificadorRegistrado.CPF, 
																				TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																				TipoIdentificadorRegistrado.PASSAPORTE,
																				TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES,
																				TipoIdentificadorRegistrado.ORCID);

		Query q = getEntityManager().createNativeQuery(sql);   

		Map<Pessoa, IdentificadorRegistrado> mapa = new HashMap<Pessoa, IdentificadorRegistrado>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int j = 0;

			IdentificadorRegistrado identificador = new IdentificadorRegistrado();
			identificador.setPessoa(new PessoaFisica());
			identificador.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			identificador.setPaisExpedidor(new Pais());
			identificador.setUfOrgaoExpediror(new Uf());
			
			identificador.setId(parseLong(obj[j++]));
			identificador.setNumeroIdentificadorRegistrado((String)obj[j++]);
			identificador.setNomeOrgaoExpedidor((String)obj[j++]);
			identificador.getPessoa().setId(parseLong(obj[j++]));
			identificador.getTipoIdentificadorRegistrado().setId(parseLong(obj[j++]));
			identificador.getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[j++]);
			
			identificador.getPaisExpedidor().setId(parseLong(obj[j++]));
			identificador.getPaisExpedidor().setNmPais((String)obj[j++]);
			
			identificador.getUfOrgaoExpediror().setId(parseLong(obj[j++]));
			identificador.getUfOrgaoExpediror().setNmUf((String)obj[j++]);
			
			//Se a pessoa pessoa não tem identificador <OU> 
			//se já tem, mas o que veio foi CPF ou CNPJ então substitui.
			//dessa forma consegue-se priorizar os tipos de CPF e CNPJ
			if(!mapa.containsKey(identificador.getPessoa()) || identificador.getTipoIdentificadorRegistrado().isCPF() || identificador.getTipoIdentificadorRegistrado().isCNPJ()){
				mapa.put(identificador.getPessoa(), identificador);
			}
		}
		
		return mapa;
	 }
	
	/**
	 * Responsável por recuperar o {@link TituloPessoaFisica} dos docentes e participantes 
	 * externos
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * @author césar.awawdeh - Redmine 50739 - Filtrar titulação pelo ano base da coleta.
	 * @param idsPessoa
	 * @param ano - Novo parâmetro para filtrar a titulação pelo ano base da coleta.
	 * @return
	 */
	public Map<Pessoa, TituloPessoaFisica> findTituloMaisRecenteByPessoa(Collection<Long> idsPessoa, int ano){
		String sql = " SELECT titulo.id_titulo_pessoa, titulo.id_pessoa_fisica, titulo.dt_inicio_titulo, " +
				" titulo.dt_fim_titulo, " +
				" grau.id_grau_academico, grau.nm_grau_academico, grau.nr_ordem_hierarquia, " +
				" area.id_area_conhecimento, area.cd_area_conhecimento, area.nm_area_conhecimento, " +
				" ies.id_instituicao_ensino, pessoaIes.nm_pessoa, " +
				" ies.sg_instituicao_ensino, paisIes.id_pais AS idPaisIes, paisIes.nm_pais AS nomePaisIes " +
				
				" FROM corporativo.titulo_pessoa titulo " +
				" JOIN corporativo.grau_academico grau ON titulo.id_grau_academico = grau.id_grau_academico " +
				" LEFT JOIN corporativo.area_conhecimento area ON titulo.id_area_conhecimento = area.id_area_conhecimento " +
				" JOIN corporativo.instituicao_ensino ies ON titulo.id_instituicao_ensino = ies.id_instituicao_ensino " +
				" JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				" JOIN corporativo.pais paisIes ON pessoaIes.id_pais = paisIes.id_pais " +
				
				"WHERE " + SQLUtil.gerarStringIn("titulo.id_pessoa_fisica", idsPessoa) +
				//" AND titulo.dt_fim_titulo IS NOT NULL " +
				" AND (EXTRACT(YEAR FROM titulo.dt_fim_titulo) <= "+ano+")"+
				" AND " + SQLUtil.gerarStringInPersistDB("grau.id_grau_academico", GrauAcademico.getGrausTitulacao()) + 
				"ORDER BY grau.nr_ordem_hierarquia ASC, titulo.dh_ultima_alteracao DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Pessoa, TituloPessoaFisica> mapa = new HashMap<Pessoa, TituloPessoaFisica>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int j = 0;

			TituloPessoaFisica titulo = new TituloPessoaFisica();
			titulo.setPessoaFisica(new PessoaFisica());
			titulo.setGrauAcademico(new GrauAcademico());
			titulo.setAreaConhecimento(new AreaConhecimento());
			titulo.setInstituicaoEnsino(new InstituicaoEnsino());
			titulo.getInstituicaoEnsino().setPais(new Pais());
			
			titulo.setId(parseLong(obj[j++]));
			titulo.getPessoaFisica().setId(parseLong(obj[j++]));
			titulo.setDataInicioTitulo((Date)obj[j++]);
			titulo.setDataFimTitulo((Date)obj[j++]);
			titulo.getGrauAcademico().setId(parseLong(obj[j++]));
			titulo.getGrauAcademico().setNome((String)obj[j++]);
			titulo.getGrauAcademico().setOrdemHierarquia(parseInteger(obj[j++]));
			
			titulo.getAreaConhecimento().setId(parseLong(obj[j++]));
			titulo.getAreaConhecimento().setCodigo((String)obj[j++]);
			titulo.getAreaConhecimento().setNome((String)obj[j++]);
			
			titulo.getInstituicaoEnsino().setId(parseLong(obj[j++]));
			titulo.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			titulo.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			
			titulo.getInstituicaoEnsino().getPais().setId(parseLong(obj[j++]));
			titulo.getInstituicaoEnsino().getPais().setNmPais((String)obj[j++]);
			
			if(!mapa.containsKey(titulo.getPessoaFisica())){
				mapa.put(titulo.getPessoaFisica(), titulo);
			
			}else{
				TituloPessoaFisica tituloAtual = mapa.get(titulo.getPessoaFisica());
				if(tituloAtual.getGrauAcademico().getOrdemHierarquia() > titulo.getGrauAcademico().getOrdemHierarquia())
					mapa.put(titulo.getPessoaFisica(), titulo);
			}
		}

		return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link NomeAbnt} das pessoas
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Pessoa, NomeAbnt> findAbreviaturasByPessoa(Collection<Long> idsPessoa){
		String sql = "SELECT n.id_nome_abreviado_abnt, n.id_pessoa_fisica, " +
					"n.nm_abreviado_abnt, n.in_principal " +
					"FROM corporativo.nome_abnt n " +
					"WHERE n.in_principal = 'S' AND " + 
					SQLUtil.gerarStringIn("n.id_pessoa_fisica", idsPessoa);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Pessoa, NomeAbnt> mapa = new HashMap<Pessoa, NomeAbnt>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int j = 0;

			NomeAbnt abreviatura = new NomeAbnt();
			abreviatura.setPessoaFisica(new PessoaFisica());

			abreviatura.setId(((BigDecimal)obj[j++]).longValue());
			abreviatura.getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
			abreviatura.setNmAbreviadoAbnt((String)obj[j++]);
			abreviatura.setInPrincipal((Character)obj[j++]);
			
			if(!mapa.containsKey(abreviatura.getPessoaFisica())){
				mapa.put(abreviatura.getPessoaFisica(), abreviatura);
			}
		}

		return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} das pessoas passadas como parâmetro
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Pessoa, String> findEmailsByPessoa(Collection<Long> idsPessoa){

		String sql = "SELECT email.id_pessoa, COALESCE(email.ds_correio_eletronico, '') " +
					"FROM corporativo.correio_eletronico email " +
					"WHERE email.id_finalidade_endereco = :idFinalidade " +
					" AND " + SQLUtil.gerarStringIn("email.id_pessoa", idsPessoa) +
					"ORDER BY email.in_principal_finalidade DESC, email.dh_ultima_alteracao DESC ";
			
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFinalidade", TipoFinalidadeEndereco.CONTATO);
		
		Map<Pessoa, String> mapa = new HashMap<Pessoa, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {

			int j = 0;

			Pessoa pessoa = new PessoaFisica(parseLong(obj[j++]));
			String email = (String)obj[j++];
			
			if(!mapa.containsKey(pessoa)){
				mapa.put(pessoa, email);
			}
		}

		return mapa;
	}
	
	/**
	 * Recupera as {@link AreaConcentracaoPrograma}
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, AreaConcentracaoPrograma> findAreasConcentracaoByPrograma(long idPrograma,int ano){
		String sql = "SELECT area.id_area_concentracao_programa, " +
				"area.nm_area_concentracao_programa,area.DH_INICIO, area.DH_FIM " +
				"FROM ppg_online.area_concentracao_programa area " +
				"WHERE area.id_programa = :idPrograma " +
				"	AND (" +
				"			EXTRACT(YEAR FROM area.DH_INICIO) <= :ano " +
				"			AND (area.DH_FIM IS NULL " +
				"				OR EXTRACT(YEAR FROM area.DH_FIM) >= :ano " +
				"			) " +
				" 		) " +
				"ORDER BY area.nm_area_concentracao_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, AreaConcentracaoPrograma> mapa = new HashMap<Long, AreaConcentracaoPrograma>();
		
		for(int i = 0; i < lista.size(); i++){
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			area.setId(((BigDecimal)obj[j++]).longValue());
			area.setNome((String)obj[j++]);
			area.setDataInclusao((Date) obj[j++]);
			area.setDataExclusao((Date) obj[j++]);
			
			if(!mapa.containsKey(area.getId()))
				mapa.put(area.getId(), area);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar as {@link AreaConcentracaoPrograma} de acordo com o
	 * programa passado como parâmetro
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<AreaConcentracaoPrograma> findViewAreasConcentracaoByPrograma(long idPrograma, int ano){
		String sql = "SELECT area.id_area_concentracao_programa, " +
				"area.nm_area_concentracao_programa, area.DH_INICIO, area.DH_FIM " +
				"FROM ppg_online.area_concentracao_programa area " +
				"WHERE area.id_programa = :idPrograma " +
				"	AND (" +
				"			EXTRACT(YEAR FROM area.DH_INICIO) <= :ano " +
				"			AND (area.DH_FIM IS NULL " +
				"				OR EXTRACT(YEAR FROM area.DH_FIM) >= :ano " +
				"			) " +
				" 		) " +
				"ORDER BY area.nm_area_concentracao_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AreaConcentracaoPrograma> areas = new ArrayList<AreaConcentracaoPrograma>();
		
		for(int i = 0; i < lista.size(); i++){
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			area.setId(((BigDecimal)obj[j++]).longValue());
			area.setNome((String)obj[j++]);
			area.setDataInclusao((Date) obj[j++]);
			area.setDataExclusao((Date) obj[j++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	public HashMap<RelacionamentoPessoa, List<Pair<Date, Date>>> findDatasPrograma(Collection<Long> idsRelacionamento, long idPrograma){
		
		String sql = " SELECT DISTINCT * " +
					 " FROM (" +
					 "	SELECT DISTINCT docente.id_relacionamento, categoria.dt_inicio, categoria.dt_fim " +
					 "	FROM ppg_online.docente " +
					 "	JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
					 "	JOIN ppg_online.docente_categoria categoria ON categoria.id_docente = docente.id_docente " +
					 "	WHERE  " + SQLUtil.gerarStringIn("docente.id_relacionamento", idsRelacionamento) +
					 "	AND pies.id_programa = :idPrograma " +
					 "	UNION " +
					 "	SELECT DISTINCT participante.id_relacionamento, tipo.dh_inicio as dt_inicio, tipo.dh_fim as dt_fim " +
					 " 	FROM ppg_online.participante_ppg_ies participante " +
					 "	JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = participante.id_programa_instituicao_ensino " +
					 "	JOIN ppg_online.TP_PARTICIPACAO_PARTICIPANTE tipo ON tipo.ID_PARTICIPANTE_PPG_IES = participante.ID_PARTICIPANTE_PPG_IES " +
					 "	WHERE  " + SQLUtil.gerarStringIn("participante.id_relacionamento", idsRelacionamento) +
					 "	AND pies.id_programa = :idPrograma " +
					 " 	UNION " +
					 " 	SELECT posDoc.ID_RELACIONAMENTO, vinculo.DH_INICIO AS pDH_INICIO, vinculo.DH_FIM AS pDH_FIM " +
					 " 	FROM PPG_ONLINE.POS_DOC posDoc " +
					 "	JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON posDoc.id_pos_doc = vinculo.id_pos_doc " +
					 " 	WHERE " + SQLUtil.gerarStringIn("posDoc.ID_RELACIONAMENTO", idsRelacionamento) +
					 " 	AND posDoc.ID_PROGRAMA = :idPrograma " +
					 ") q ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		HashMap<RelacionamentoPessoa, List<Pair<Date, Date>>> mapa = new HashMap<RelacionamentoPessoa, List<Pair<Date, Date>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int j = 0;
			
			RelacionamentoPessoa relacionamento = new RelacionamentoPessoa(parseLong(obj[j++]));
			if(!mapa.containsKey(relacionamento))
				mapa.put(relacionamento, new ArrayList<Pair<Date, Date>>());
			
			mapa.get(relacionamento).add(new Pair<Date, Date>((Date) obj[j++], (Date) obj[j++]));
		}
		
		return mapa;
	}

}
