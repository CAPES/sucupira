package br.gov.capes.sucupira.pcn.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Classe Dao responsável em centralizar as consultas referentes as propostas de relatório geral
 * 
 * @author Taeko Elias
 *
 */
public class RelatorioGeralPropostaDao extends GenericDao {

	/**
	 * Método responsável em recuperar a participação de docentes em programas já existentes
	 * 
	 * @param idCalendario
	 * @param idsPessoaPre
	 * @return
	 */
	public Map<Long,List<Docente>> findDocentePartiticipanteProgramaByProposta (Long idProposta){
		
		String sql =  "SELECT DISTINCT pessoaIes.nm_pessoa AS ies," +
				"			  ies.sg_instituicao_ensino AS sigla," +
				"			  prog.cd_programa_snpg AS codigo," +
				"			  prog.nm_programa AS programa," +
				"			  tpProgSit.NM_TIPO_SITUACAO AS SITUACAO," +
				"			  progMod.NM_PROGRAMA_MODALIDADE AS MODALIDADE," +
				"			  grau.id_GRAU_ACADEMICO, " +
				"			  grau.NM_GRAU_ACADEMICO, " +
				"			  curso.DT_RECOMENDACAO AS ANO_INICIO," +
				"			  curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO, " +
				"			  categDoc.nm_categoria_docente AS categoria," +
				"			  areaAval.nm_area_avaliacao AS area," +
				"			  rPre.id_pessoa AS pessoa_pre," +
				"			  doc.ID_DOCENTE AS docente," +
				"			  progIes.id_programa_instituicao_ensino," +
				"			  curso.ID_CURSO " +
				"		FROM ppg_online.docente doc " +
				"			JOIN ppg_gestao.programa_instituicao_ensino progIes ON ( " +
				"				progIes.id_programa_instituicao_ensino = doc.id_programa_instituicao_ensino " +
				"			) " +
				"			JOIN corporativo.instituicao_ensino ies ON progIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino" +
				"			JOIN CORPORATIVO.PESSOA pessoaIes ON (ies.ID_INSTITUICAO_ENSINO = pessoaIes.ID_PESSOA AND pessoaIes.TP_pessoa = :tipoIes)" +
				"			JOIN ppg_gestao.programa_ppg prog ON prog.id_programa = progIes.id_programa" +
				"			JOIN PPG_GESTAO.PROGRAMA_MODALIDADE progMod ON progMod.ID_PROGRAMA_MODALIDADE = prog.ID_PROGRAMA_MODALIDADE" +
				"			JOIN PPG_GESTAO.PROGRAMA_SITUACAO progSit ON progSit.ID_PROGRAMA_SITUACAO = prog.ID_PROGRAMA_SITUACAO_ATUAL" +
				"			JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpProgSit ON progSit.ID_TP_SITUACAO_PROGRAMA = tpProgSit.ID_TP_SITUACAO_CURSO_PROGRAMA" +
				"			JOIN corporativo.area_conhecimento areaCon ON prog.id_area_conhecimento_atual = areaCon.id_area_conhecimento" +
				"			JOIN corporativo.area_avaliacao areaAval ON areaCon.id_area_avaliacao = areaAval.id_area_avaliacao" +
				"			JOIN CURSO.CURSO_PPG curso ON curso.ID_PROGRAMA = prog.ID_PROGRAMA" +
				"			JOIN CORPORATIVO.GRAU_ACADEMICO grau ON curso.ID_GRAU_ACADEMICO = grau.ID_GRAU_ACADEMICO" +
				"			JOIN ppg_online.docente_categoria docCateg ON doc.id_docente = docCateg.id_docente" +
				"			JOIN ppg_online.categoria_docente categDoc ON docCateg.id_categoria_docente = categDoc.id_categoria_docente" +
				"			JOIN corporativo.relacionamento_pessoa relDoc ON (relDoc.id_relacionamento = doc.id_relacionamento AND relDoc.ID_TIPO_RELACIONAMENTO = :tipoRelDoc)" +
				"			JOIN corporativo.papel_pessoa papelDoc ON (relDoc.id_sub_papel = papelDoc.id_papel_pessoa AND papelDoc.ID_TIPO_PAPEL = :tipoPapelDoc)" +
				"			JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO r ON r.ID_PESSOA = papelDoc.ID_PESSOA" +
				"			JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO rPre ON ( " +
				"				r.DS_IDENTIFICADOR_REGISTRADO = rPre.DS_IDENTIFICADOR_REGISTRADO " +
				"				AND r.ID_TIPO_IDENTIFICADOR = rPre.ID_TIPO_IDENTIFICADOR " +
				"				AND r.ID_PAIS_EXPEDIDOR = rPre.ID_PAIS_EXPEDIDOR " +
				"			) " +
				"			JOIN CORPORATIVO_PRE.PESSOA pPre ON (pPre.ID_PESSOA = rPre.ID_PESSOA AND pPre.TP_PESSOA = :tipoFisica)" +
				"			JOIN PPG_PCN.PROP_DOCENTE propDoc ON propDoc.ID_PESSOA_FISICA = pPre.ID_PESSOA" +
				"			JOIN PPG_PCN.PROP_PROGRAMA propProg ON propProg.ID_PROP_PROGRAMA = propDoc.ID_PROP_PROGRAMA" +
				"			JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = propProg.ID_CALENDARIO_EVENTO" +
				"			JOIN corporativo.vinculo_emprego vinculo ON ( " +
				"				vinculo.ID_PROGRAMA_SNPG = prog.ID_PROGRAMA " +
				"				AND vinculo.id_relacionamento = relDoc.id_relacionamento " +
				"			) " +
				"		WHERE (vinculo.DT_DESLIGAMENTO IS NULL OR calendario.dt_fim <= vinculo.DT_DESLIGAMENTO) " +
				"			AND (docCateg.DT_FIM IS NULL OR calendario.dt_fim <= docCateg.DT_FIM) " +
				"			AND tpProgSit.ID_TP_SITUACAO_CURSO_PROGRAMA IN (:emFuncionamento, :emProjeto)" +
				"			AND propProg.ID_PROP_PROGRAMA = :idProposta ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProposta", idProposta);
		q.setParameter("tipoRelDoc", TipoRelacionamentoPessoa.TIPO_DOCENCIA);
		q.setParameter("tipoPapelDoc", TipoPapelPessoa.TIPO_PAPEL_DOCENTE);
		q.setParameter("tipoIes", Pessoa.TIPO_IES);
		q.setParameter("tipoFisica", Pessoa.TIPO_FISICA);
		q.setParameter("emFuncionamento", TipoSituacao.EM_FUNCIONAMENTO);
		q.setParameter("emProjeto", TipoSituacao.PROJETO);
		
		Map<Long,List<Docente>> resultado = new HashMap<Long,List<Docente>>();
		
		Map<Long,List<ProgramaInstituicaoEnsino>> programas = new HashMap<Long,List<ProgramaInstituicaoEnsino>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result){
			int i = 0;
			
			String nmIes = (String) obj[i++];
			String sgIes = (String) obj[i++];
			String cdProg = (String) obj[i++];
			String nmProg = (String) obj[i++];
			String sitProg = (String) obj[i++];
			String modProg = (String) obj[i++];
			Long idGrauAcademico = parseLong(obj[i++]);
			String nmGrauAcademico = (String) obj[i++];
			Date  anoRecom = (Date) obj[i++];
			
			String  nota = parseString(obj[i++]);
			
			String nmCateg = (String) obj[i++];
			String nmArea = (String) obj[i++];
			Long idPessoaPre = ((BigDecimal) obj[i++]).longValue();
			Long idDocente = ((BigDecimal) obj[i++]).longValue();
			Long idProgIes = ((BigDecimal) obj[i++]).longValue();
			Long idCurso = ((BigDecimal) obj[i++]).longValue();
			
			ProgramaInstituicaoEnsino progIes = new ProgramaInstituicaoEnsino(idProgIes);
			progIes.setInstituicaoEnsino(new InstituicaoEnsino());
			progIes.setPrograma(new Programa());
			
			progIes.getInstituicaoEnsino().setNmPessoa(nmIes);
			progIes.getInstituicaoEnsino().setSgInstituicaoEnsino(sgIes);
			progIes.getPrograma().setCodigoSNPG(cdProg);
			progIes.getPrograma().setNome(nmProg);
			progIes.getPrograma().setAreaConhecimento(new AreaConhecimento());
			progIes.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			progIes.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(nmArea);
			
			progIes.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			progIes.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao(sitProg);
			progIes.getPrograma().setModalidade(new ProgramaModalidade());
			progIes.getPrograma().getModalidade().setNome(modProg);
			
			Curso curso = new Curso(idCurso);
			curso.setGrauAcademico(new GrauAcademico(idGrauAcademico));
			curso.getGrauAcademico().setNome(nmGrauAcademico);
			curso.setDataRecomendacao(anoRecom);
			curso.setCsConceito(nota);
			
			progIes.getPrograma().setCursos(new ArrayList<Curso>());
			progIes.getPrograma().getCursos().add(curso);
			
			Docente doc = new Docente(idDocente);
			doc.setCategoriaDocente(new CategoriaDocente());
			doc.getCategoriaDocente().setDenominacao(nmCateg);
			doc.setProgramaInstituicaoEnsino(progIes);
			
			if (!programas.containsKey(doc.getId()))
				programas.put(doc.getId(), new ArrayList<ProgramaInstituicaoEnsino>());
			
			if (!programas.get(doc.getId()).contains(progIes))
				programas.get(doc.getId()).add(progIes);
			else{
				progIes = programas.get(doc.getId()).get(programas.get(doc.getId()).indexOf(progIes));
				
				if(!progIes.getPrograma().getCursos().contains(curso))
					progIes.getPrograma().getCursos().add(curso);
			}
			
			if (!resultado.containsKey(idPessoaPre))
				resultado.put(idPessoaPre, new ArrayList<Docente>());
			
			if (!resultado.get(idPessoaPre).contains(doc))
				resultado.get(idPessoaPre).add(doc);
			else 
				resultado.get(idPessoaPre).get(resultado.get(idPessoaPre).indexOf(doc)).setProgramaInstituicaoEnsino(progIes);
			
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as {@link PropostaDisciplina} contendo {@link PropostaDocenteDisciplina} e {@link PropostaAreaConcDisciplina}
	 * dada uma {@link PropostaPrograma}
	 * 
	 * @param idProposta
	 * @return Mapa cuja chave é o {@link PropostaCurso} e valores {@link PropostaDisciplina}
	 * @throws IOException
	 * @throws SQLException
	 */
	public Map<Long,List<PropostaDisciplina>> findDisciplinaAreaConcDocenteByProposta(Long idProposta) {
		
		String sql = "SELECT curso.ID_PROP_CURSO, " +
				"			 curso.QT_EQUIVALENCIA," +
				"			 grau.ID_GRAU_ACADEMICO, " +
				"			 grau.NM_GRAU_ACADEMICO, " +
				"			 disc.ID_PROP_DISCIPLINA, " +
				"			 disc.NM_PROP_DISCIPLINA, " +
				"			 disc.IN_OBRIGATORIO, " +
				"			 disc.QT_CREDITO, " +
				"			 disc.TX_BIBLIOGRAFIA, " +
				"			 disc.TX_EMENTA, " +
				"			 COALESCE(doc.ID_PROP_DOCENTE,0)," +
				"			 COALESCE(doc.ID_PESSOA_FISICA,0), " +
				"			 COALESCE(pessoa.NM_PESSOA,'-'), " +
				"			 COALESCE(discDoc.ID_PROP_DISCIPLINA_DOCENTE,0)," +
				"			 COALESCE(propAreaCurso.ID_PROP_AREA_CONCEN_CURSO, 0)," +
				"			 COALESCE(propArea.ID_PROP_AREA_CONCENTRACAO, 0)," +
				"			 COALESCE(propArea.NM_PROP_AREA_CONCENTRACAO, '-'), " +
				"			 COALESCE(propDiscArea.ID_PROP_DISCIPLINA_AREA_CONC, 0)" +
				"	  FROM PPG_PCN.PROP_DISCIPLINA disc " +
				"		JOIN PPG_PCN.PROP_CURSO curso ON disc.ID_PROP_CURSO = curso.ID_PROP_CURSO " +
				"		JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = curso.ID_PROP_PROGRAMA " +
				"		LEFT JOIN PPG_PCN.PROP_DISCIPLINA_DOCENTE discDoc ON disc.ID_PROP_DISCIPLINA = discDoc.ID_PROP_DISCIPLINA" +
				"		LEFT JOIN PPG_PCN.PROP_DOCENTE doc ON doc.ID_PROP_DOCENTE = discDoc.ID_PROP_DOCENTE" +
				"		LEFT JOIN CORPORATIVO_PRE.PESSOA pessoa ON pessoa.ID_pessoa = doc.ID_PESSOA_FISICA" +
				"		LEFT JOIN PPG_PCN.PROP_DISCIPLINA_AREA_CONC propDiscArea ON propDiscArea.ID_PROP_DISCIPLINA = disc.ID_PROP_DISCIPLINA " +
				"		LEFT JOIN PPG_PCN.PROP_AREA_CONCENTRACAO_CURSO propAreaCurso ON propAreaCurso.ID_PROP_AREA_CONCEN_CURSO = propDiscArea.ID_PROP_AREA_CONCEN_CURSO " +
				"		LEFT JOIN PPG_PCN.PROP_AREA_CONCENTRACAO propArea ON propArea.ID_PROP_AREA_CONCENTRACAO = propAreaCurso.ID_PROP_AREA_CONCENTRACAO " +
				"	  WHERE prop.ID_PROP_PROGRAMA = :idProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProposta", idProposta);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long,List<PropostaDisciplina>> resultado = new HashMap<Long,List<PropostaDisciplina>>();
		
		for (Object[] docDisc : result){
			
			int i = 0;
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.setId(((BigDecimal) docDisc[i++]).longValue());
			propCurso.setQtdEquivalencia(((BigDecimal) docDisc[i++]).longValue());
			propCurso.setGrauAcademico(new GrauAcademico(((BigDecimal) docDisc[i++]).longValue()));
			propCurso.getGrauAcademico().setNome((String) docDisc[i++]);
			
			PropostaDisciplina disc = new PropostaDisciplina();
			disc.setId(((BigDecimal) docDisc[i++]).longValue());
			disc.setNome((String) docDisc[i++]);
			disc.setObrigatorio(((BigDecimal) docDisc[i++]).longValue() == 0L ? Boolean.FALSE : Boolean.TRUE);
			disc.setCreditos(((BigDecimal) docDisc[i++]).longValue());
			disc.setBibliografia(parseString(docDisc[i++]));
			disc.setEmenta(parseString(docDisc[i++]));
			disc.setPropostaCurso(propCurso);
			
			PropostaDocente doc = new PropostaDocente();
			PropostaDocenteDisciplina propDocDisc = new PropostaDocenteDisciplina();
			
			long idDocente = ((BigDecimal) docDisc[i++]).longValue();
			if (idDocente > 0){
				doc.setId(idDocente);
				doc.setPessoa(new PessoaFisicaPre());
				doc.getPessoa().setId(((BigDecimal) docDisc[i++]).longValue());
				doc.getPessoa().setNome((String) docDisc[i++]);
				
				propDocDisc.setId(parseLong(docDisc[i++]));
				propDocDisc.setPropostaDisciplina(disc);
				propDocDisc.setPropostaDocente(doc);
			} else {
				i += 3;
			}
			
			long idPropAreaCurso = ((BigDecimal) docDisc[i++]).longValue();
			PropostaAreaConcCurso propAreaCurso = null;
			if (idPropAreaCurso > 0) {
				propAreaCurso = new PropostaAreaConcCurso();
				propAreaCurso.setId(idPropAreaCurso);
				propAreaCurso.setPropostaCurso(propCurso);
				propAreaCurso.setPropostaArea(new PropostaAreaConcentracao());
				propAreaCurso.getPropostaArea().setId(((BigDecimal) docDisc[i++]).longValue());
				propAreaCurso.getPropostaArea().setNome((String) docDisc[i++]);
			} else {
				i += 2;
			}
			
			long idPropAreaDisc = ((BigDecimal) docDisc[i++]).longValue();
			PropostaAreaConcDisciplina propAreaDisc = null;
			if (idPropAreaDisc > 0){
				propAreaDisc = new PropostaAreaConcDisciplina();
				propAreaDisc.setId(idPropAreaDisc);
				propAreaDisc.setPropostaCurso(propCurso);
				propAreaDisc.setAreaConcCurso(propAreaCurso);
				propAreaDisc.setPropostaDisciplina(disc);
			}
			
			if(!resultado.containsKey(propCurso.getId()))
				resultado.put(propCurso.getId(), new ArrayList<PropostaDisciplina>());
			
			if(!resultado.get(propCurso.getId()).contains(disc)){
				disc.setDocentesDiciplina(new ArrayList<PropostaDocenteDisciplina>());
				disc.setAreasDisciplina(new ArrayList<PropostaAreaConcDisciplina>());
				
				if (ValidatorUtil.isNotEmpty(propDocDisc))
					disc.getDocentesDiciplina().add(propDocDisc);
				
				if (ValidatorUtil.isNotEmpty(propAreaDisc))
					disc.getAreasDisciplina().add(propAreaDisc);
				
				resultado.get(propCurso.getId()).add(disc);
			} else {
				int index = resultado.get(propCurso.getId()).indexOf(disc);
				
				if (ValidatorUtil.isNotEmpty(propDocDisc) 
						&& !resultado.get(propCurso.getId()).get(index).getDocentesDiciplina().contains(propDocDisc))
					resultado.get(propCurso.getId()).get(index).getDocentesDiciplina().add(propDocDisc);
				
				if (ValidatorUtil.isNotEmpty(propAreaDisc) 
						&& !resultado.get(propCurso.getId()).get(index).getAreasDisciplina().contains(propAreaDisc))
					resultado.get(propCurso.getId()).get(index).getAreasDisciplina().add(propAreaDisc);
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as propostas de produção pelo 
	 * 
	 * @param idPrograma
	 * @param idISSN
	 * @return
	 */
	public Map<PropostaDocente,Map<SubtipoProducao, List<PropostaProducao>>> findProducoesByProposta(Long idPrograma, Long idISSN) {
		
		String sql = "SELECT distinct propProd.id_prop_producao_docente, "
				   + "       propProd.nm_producao, "
				   + "       propProd.dt_producao, "
				   + "  	 propProd.in_destaque, "
				   + "       tp_producao.id_tp_producao, "
				   + "       tp_producao.nm_tp_producao, "
				   + "       tp_subtp_producao.id_tp_subtp_producao, "
				   + "       tp_subtp_producao.nm_tp_subtp_producao, "
				   + "       propDoc.id_prop_docente, "
				   + "       pessoa.id_pessoa, "
				   + "       pessoa.nm_pessoa, "
				   + " 		 identificador.ID_IDENTIFICADOR_REGISTRADO,"
                   +"		 identificador.ID_TIPO_IDENTIFICADOR,"
                   +"		 identificador.DS_IDENTIFICADOR_REGISTRADO,"
				   + "       categ.id_categoria_docente, "
				   + "       categ.nm_categoria_docente, "
				   + "       issn.tx_valor AS valorISSN, " 
				   + "		 issn.id_prop_item_form_prod_docente, "
				   + "		 issn.id_valor_classe "
				   + "FROM ppg_pcn.prop_producao_docente propProd "
				   + "	join ppg_pcn.prop_docente propDoc ON propProd.id_prop_docente = propDoc.id_prop_docente "
				   + "  join ppg_online.tp_producao tp_producao  ON tp_producao.id_tp_producao = propProd.id_tp_producao "
				   + "	join ppg_online.tp_subtp_producao tp_subtp_producao  ON tp_subtp_producao.id_tp_subtp_producao =  propProd.id_tp_subtp_producao "
				   + "	join corporativo_pre.pessoa pessoa ON pessoa.id_pessoa = propDoc.id_pessoa_fisica "
				   + "  join ppg_online.categoria_docente categ  ON categ.id_categoria_docente = propDoc.id_categoria_docente "
				   + "  left join (SELECT propItem.id_prop_producao_docente AS id_prop_prod_doc_issn, propItem.tx_valor, propItem.ID_ITEM_FORMULARIO_PRODUCAO," 
				   + " 			   propItem.id_prop_item_form_prod_docente, propItem.id_valor_classe "
				   + "             FROM ppg_pcn.prop_item_form_prod_docente propItem "
				   + "                  join ppg_online.item_formulario_producao itemForm ON propItem.id_item_formulario_producao = itemForm.id_item_formulario_producao "
				   + "             WHERE  itemForm.id_tipo_dado_item_formulario IN ( :tpAutocomplete, :tpCombo ) " 
				   + "					AND itemForm.id_lista = :idISSN) issn ON ( issn.id_prop_prod_doc_issn = propProd.id_prop_producao_docente ) "
				   + " 	LEFT JOIN ( "
				   + " 				SELECT pPre.ID_PESSOA, ir1.ID_IDENTIFICADOR_REGISTRADO, ir1.DS_IDENTIFICADOR_REGISTRADO, ir1.ID_TIPO_IDENTIFICADOR "
				   + " 				FROM PPG_PCN.PROP_DOCENTE doc "
				   + " 					JOIN CORPORATIVO_PRE.PESSOA pPre ON pPre.ID_PESSOA = doc.ID_PESSOA_FISICA "
				   + " 					JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre ON irPre.ID_PESSOA = pPre.ID_PESSOA "
				   + "		 			LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.DS_IDENTIFICADOR_REGISTRADO = irPre.DS_IDENTIFICADOR_REGISTRADO " 
				   + " 						AND ir.ID_PAIS_EXPEDIDOR = irPre.ID_PAIS_EXPEDIDOR "
				   + " 						AND irPre.ID_TIPO_IDENTIFICADOR = ir.ID_TIPO_IDENTIFICADOR "
				   + " 					LEFT JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = ir.ID_PESSOA "
				   + " 					LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir1 ON ir1.ID_PESSOA = p.ID_PESSOA AND ir1.ID_TIPO_IDENTIFICADOR = " + TipoIdentificadorRegistrado.LATTES + " "
				   + " ) identificador ON identificador.ID_PESSOA = propDoc.ID_PESSOA_FISICA "
				   + "WHERE  propDoc.id_prop_programa = :idPrograma "
				   + "ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tpAutocomplete", TipoDadoItemFormulario.AUTOCOMPLETE);
		q.setParameter("tpCombo", TipoDadoItemFormulario.COMBO);
		q.setParameter("idISSN", idISSN);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<PropostaDocente,Map<SubtipoProducao, List<PropostaProducao>>> resultado = new HashMap<PropostaDocente,Map<SubtipoProducao, List<PropostaProducao>>>();
		
		for (Object[] obj : result) {
			int i = 0;
			
			PropostaProducao producao = new PropostaProducao();
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String)obj[i++]);
			producao.setData((Date)obj[i++]);
			
			Long inDestaque = ((BigDecimal)obj[i++]).longValue();
			
			producao.setDestaque(inDestaque==1);
			
			TipoProducao tpProducao = new TipoProducao();
			tpProducao.setId(((BigDecimal)obj[i++]).longValue());
			tpProducao.setNome((String)obj[i++]);
			
			SubtipoProducao subtipo = new SubtipoProducao();
			subtipo.setId(((BigDecimal)obj[i++]).longValue());
			subtipo.setNome((String)obj[i++]);
			subtipo.setTipo(tpProducao);
			
			producao.setSubtipo(subtipo);
			producao.setTipo(tpProducao);
			
			producao.setDocente(new PropostaDocente());
			producao.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			
			PessoaFisicaPre p = new PessoaFisicaPre();
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			
			p.setIdentificador(new IdentificadorRegistradoPre());
			p.getIdentificador().setId(parseLong(obj[i++]));
			p.getIdentificador().setTipo(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			p.getIdentificador().setNumero(parseString(obj[i++]));
			
			CategoriaDocente categ = new CategoriaDocente();
			categ.setId(((BigDecimal)obj[i++]).longValue());
			categ.setDenominacao((String)obj[i++]);
			
			producao.getDocente().setPessoa(p);
			producao.getDocente().setCategoria(categ);			
			
			String issn = (String)obj[i++];
			if (ValidatorUtil.isNotEmpty(issn)){
				producao.setItens(new ArrayList<PropostaItemValorProducao>());
				
				PropostaItemValorProducao itemProp = new PropostaItemValorProducao();
				itemProp.setId(((BigDecimal)obj[i++]).longValue());
				itemProp.setIdValorClasse(((BigDecimal)obj[i++]).longValue());
				itemProp.setValor(issn);
				producao.getItens().add(itemProp);
			}
			
			if (!resultado.containsKey(producao.getDocente()))
				resultado.put(producao.getDocente(), new HashMap<SubtipoProducao,List<PropostaProducao>>());
			
			if (!resultado.get(producao.getDocente()).containsKey(subtipo))
				resultado.get(producao.getDocente()).put(subtipo, new ArrayList<PropostaProducao>());
			
			resultado.get(producao.getDocente()).get(subtipo).add(producao);
			
		}
		
		return resultado;
	}
	
	
	
	/**
	 * Recupera as propostas de curso pelas propostas de programa passadas como parâmetro
	 * 
	 * @param idPropPrograma
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public Map<Long, PropostaCurso> findPropostaCursoByPropostaPrograma (Long idPropPrograma) {
		
		String sql = "SELECT propCurso.ID_PROP_CURSO, " +
							" propCurso.NM_PROP_CURSO, " +
							" grauPropCurso.ID_GRAU_ACADEMICO AS idGrauProp, " +
							" grauPropCurso.NM_GRAU_ACADEMICO AS nmGrauProp, " +
							" propCurso.ST_SITUACAO_ATUAL, " +
							" propCurso.TP_ACAO, " +
							" propCurso.QT_CREDITO_DISCIPLINA, " +
							" propCurso.QT_CREDITO_CONCLUSAO, " +
							" propCurso.QT_CREDITO_OUTRA_ATIVIDADE, " +
							" propCurso.QT_VAGA_SELECAO, " +
							" propCurso.QT_EQUIVALENCIA, " +
							" propCurso.DS_OBJETIVO, " +
							" propCurso.DS_OFERTA_CURSO, " +
							" areaPropCurso.ID_PROP_AREA_CONCEN_CURSO, " +
							" areaProp.ID_PROP_AREA_CONCENTRACAO, " +
							" areaProp.NM_PROP_AREA_CONCENTRACAO, " +
							" propCursoAssoc.ID_PROP_CURSO_CURSO, " +
							" cursoPPG.ID_CURSO, " +
							" cursoPPG.DT_FUNCIONAMENTO_PREVISTA, " +
							" grauCurso.ID_GRAU_ACADEMICO AS idGrauCurso, " +
							" grauCurso.NM_GRAU_ACADEMICO AS nmGrauCurso, " +
							" programaPPG.ID_PROGRAMA, " +
							" programaPPG.CD_PROGRAMA_PPG, " +
							" programaPPG.NM_PROGRAMA, " +
							" programaSit.ID_PROGRAMA_SITUACAO, " +
							" tpSitPrograma.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
							" tpSitPrograma.NM_TIPO_SITUACAO " +
					 "FROM PPG_PCN.PROP_CURSO propCurso " +
					 "  INNER JOIN CORPORATIVO.GRAU_ACADEMICO grauPropCurso ON grauPropCurso.ID_GRAU_ACADEMICO = propCurso.ID_GRAU_ACADEMICO " +
					 "  LEFT JOIN PPG_PCN.PROP_AREA_CONCENTRACAO_CURSO areaPropCurso ON areaPropCurso.ID_PROP_CURSO = propCurso.ID_PROP_CURSO " +
					 "  LEFT JOIN PPG_PCN.PROP_AREA_CONCENTRACAO areaProp ON areaPropCurso.ID_PROP_AREA_CONCENTRACAO = areaProp.ID_PROP_AREA_CONCENTRACAO " +
					 "  LEFT JOIN PPG_PCN.PROP_CURSO_CURSO propCursoAssoc ON propCursoAssoc.ID_PROP_CURSO = propCurso.ID_PROP_CURSO " +
					 "  LEFT JOIN CURSO.CURSO_PPG cursoPPG ON cursoPPG.ID_CURSO = propCursoAssoc.ID_CURSO  " +
					 "  LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grauCurso ON cursoPPG.ID_GRAU_ACADEMICO = grauCurso.ID_GRAU_ACADEMICO " +
					 "  LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programaPPG ON programaPPG.ID_PROGRAMA = cursoPPG.ID_PROGRAMA " +
					 "  LEFT JOIN PPG_GESTAO.PROGRAMA_SITUACAO programaSit ON programaSit.ID_PROGRAMA_SITUACAO = programaPPG.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "  LEFT JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSitPrograma ON tpSitPrograma.ID_TP_SITUACAO_CURSO_PROGRAMA = programaSit.ID_TP_SITUACAO_PROGRAMA  " +
					 "WHERE propCurso.ID_PROP_PROGRAMA = :idPropPrograma";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPropPrograma", idPropPrograma);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, PropostaCurso> resultado = new HashMap<Long, PropostaCurso>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.setGrauAcademico(new GrauAcademico());
			propCurso.setAreasCurso(new ArrayList<PropostaAreaConcCurso>());
			propCurso.setAssociacoesCurso(new ArrayList<AssociacaoCurso>());
			
			propCurso.setId(((BigDecimal) obj[i++]).longValue());
			propCurso.setNomeCurso((String) obj[i++]);
			propCurso.getGrauAcademico().setId(((BigDecimal) obj[i++]).longValue());
			propCurso.getGrauAcademico().setNome((String) obj[i++]);
			propCurso.setSituacao(((BigDecimal) obj[i++]).longValue());
			propCurso.setTipoHistorico(((BigDecimal) obj[i++]).intValue());
			propCurso.setCreditoDisciplina(((BigDecimal) obj[i++]).longValue());
			propCurso.setCreditoConclusao(((BigDecimal) obj[i++]).longValue());
			propCurso.setCreditoOutraAtividade(((BigDecimal) obj[i++]).longValue());
			propCurso.setVagasSelecao(((BigDecimal) obj[i++]).longValue());
			propCurso.setQtdEquivalencia(((BigDecimal) obj[i++]).longValue());
			propCurso.setObjetivo(parseString(obj[i++]));
			propCurso.setOfertaCurso(parseString(obj[i++]));
			
			Object areaPropCurso = obj[i++];
			PropostaAreaConcCurso propAreaCurso = new PropostaAreaConcCurso();
			propAreaCurso.setPropostaArea(new PropostaAreaConcentracao());
			propAreaCurso.setPropostaCurso(propCurso);
			
			if(areaPropCurso != null){
				propAreaCurso.setId(((BigDecimal) areaPropCurso).longValue());
				propAreaCurso.getPropostaArea().setId(((BigDecimal) obj[i++]).longValue());
				propAreaCurso.getPropostaArea().setNome((String) obj[i++]);
				propCurso.getAreasCurso().add(propAreaCurso);
			} else {
				i += 2;
			}
			
			Object assPropCurso = obj[i++];
			AssociacaoCurso assCurso = new AssociacaoCurso();
			assCurso.setCurso(new Curso());
			assCurso.getCurso().setPrograma(new Programa());
			assCurso.getCurso().setGrauAcademico(new GrauAcademico());
			assCurso.setPropostaCurso(propCurso);
			
			if(assPropCurso != null) {
				assCurso.setId(((BigDecimal) assPropCurso).longValue());
				assCurso.getCurso().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().setDataInicioFuncionamento((Date) obj[i++]);
				assCurso.getCurso().getGrauAcademico().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getGrauAcademico().setNome((String) obj[i++]);
				assCurso.getCurso().getPrograma().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().setCodigo((String) obj[i++]);
				assCurso.getCurso().getPrograma().setNome((String) obj[i++]);
				assCurso.getCurso().getPrograma().setSituacaoPrograma(new SituacaoPrograma());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().getTipoSituacao().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao((String) obj[i++]);
				propCurso.getAssociacoesCurso().add(assCurso);
			}
			
			Long idGrau = propCurso.getGrauAcademico().getId();
			
			if (!resultado.containsKey(idGrau))
				resultado.put(idGrau, propCurso);
			else {
				PropostaCurso prop = resultado.get(idGrau);
				
				if (!resultado.get(idGrau).getAreasCurso().contains(propAreaCurso))
					resultado.get(idGrau).getAreasCurso().add(propAreaCurso);
				
				if (!resultado.get(idGrau).getAssociacoesCurso().contains(assCurso))
					resultado.get(idGrau).getAssociacoesCurso().add(assCurso);
			}
				
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável em recuperar as propostas de projeto de pesquisa 
	 * 
	 * @param idProposta
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<PropostaProjetoPesquisa> findProjetoByProposta(Long idProposta) {

		String sql = "SELECT propProj.ID_PROP_PROJETO_PESQUISA, " +
					 "		 propProj.NM_PROP_PROJETO_PESQUISA, " +
					 "		 propProj.DT_INICIO, " +
					 "       propProj.DS_PROP_PROJETO_PESQUISA, " +
					 "       COALESCE(propProj.DS_AGENCIA_FOMENTO,'-'), " +
					 "       propLinha.ID_PROP_LINHA_PESQUISA, " +
					 "       propLinha.NM_PROP_LINHA_PESQUISA, " +
					 "       pessoaPre.ID_PESSOA, " +
					 "       pessoaPre.NM_PESSOA, " +
					 "       categ.ID_CATEGORIA_DOCENTE, " +
					 "       categ.NM_CATEGORIA_DOCENTE, " +
					 "		 propDocProj.ID_PROP_DOCENTE_PROJETO, " +
					 "       propDocProj.IN_RESPONSAVEL " +
					 " FROM PPG_PCN.PROP_PROJETO_PESQUISA propProj " +
					 " 	INNER JOIN PPG_PCN.PROP_DOCENTE_PROJETO propDocProj ON propProj.ID_PROP_PROJETO_PESQUISA = propDocProj.ID_PROP_PROJETO_PESQUISA " +
					 " 	INNER JOIN PPG_PCN.PROP_DOCENTE propDoc ON propDocProj.ID_PROP_DOCENTE = propDoc.ID_PROP_DOCENTE " +
					 " 	INNER JOIN PPG_PCN.PROP_LINHA_PESQUISA propLinha ON propProj.ID_PROP_LINHA_PESQUISA = propLinha.ID_PROP_LINHA_PESQUISA " +
					 " 	INNER JOIN PPG_PCN.PROP_PROGRAMA propProg ON propProj.ID_PROP_PROGRAMA = propProg.ID_PROP_PROGRAMA " +
					 " 	INNER JOIN CORPORATIVO_PRE.PESSOA pessoaPre ON propDoc.ID_PESSOA_FISICA = pessoaPre.ID_PESSOA " +
					 " 	INNER JOIN PPG_ONLINE.CATEGORIA_DOCENTE categ ON propDoc.ID_CATEGORIA_DOCENTE = categ.ID_CATEGORIA_DOCENTE " +
					 " WHERE propProj.ID_PROP_PROGRAMA = :proposta " +
					 " ORDER BY propProj.ID_PROP_PROJETO_PESQUISA, propDocProj.IN_RESPONSAVEL DESC, pessoaPre.NM_PESSOA ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("proposta", idProposta);
		
		List<Object[]> result = q.getResultList();
		
		List<PropostaProjetoPesquisa> resultado = new ArrayList<PropostaProjetoPesquisa>();
		
		for (Object[] obj : result) {
			
			int i = 0;
			
			PropostaProjetoPesquisa propProjeto = new PropostaProjetoPesquisa();
			propProjeto.inicializaDados();
			
			propProjeto.setId(((BigDecimal) obj[i++]).longValue());
			propProjeto.setNome((String) obj[i++]);
			propProjeto.setInicio((Date) obj[i++]);
			propProjeto.setDescricao(parseString(obj[i++]));
			propProjeto.setDescricaoFinanciador((String) obj[i++]);
			
			propProjeto.getPropostaLinha().setId(((BigDecimal) obj[i++]).longValue());
			propProjeto.getPropostaLinha().setNome((String) obj[i++]);
			
			PropostaDocente propDocente = new PropostaDocente();
			propDocente.inicializaDados();
			propDocente.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			propDocente.getPessoa().setNome((String) obj[i++]);
			propDocente.getCategoria().setId(((BigDecimal) obj[i++]).longValue());
			propDocente.getCategoria().setDenominacao((String) obj[i++]);
			
			PropostaDocenteProjeto propDocProj = new PropostaDocenteProjeto();
			propDocProj.setId(((BigDecimal) obj[i++]).longValue());
			propDocProj.setResponsavel(((BigDecimal) obj[i++]).longValue() == 1);
			propDocProj.setPropostaDocente(propDocente);
			
			propProjeto.getDocentes().add(propDocProj);
			
			if (resultado.contains(propProjeto)){
				if (!resultado.get(resultado.indexOf(propProjeto)).getDocentes().contains(propDocProj))
					resultado.get(resultado.indexOf(propProjeto)).getDocentes().add(propDocProj);
			} else {
				resultado.add(propProjeto);
			}
			
		}
		
		return resultado;
		
	}
	
	/**
	 * Método responsável em recuperar o número de propostas de produção pelo tipo de proposta
	 * 
	 * @param idProposta
	 * @param idTipoProducao
	 * @param idModalidade
	 * @return
	 */
	public Map<Long, Map<PropostaProducao, Long>> findQuantitativoProducaoByPropostaTipo(Long idProposta, Long idTipoProducao, Long idModalidade){
		String sql = "SELECT PPG_PCN.PROP_DOCENTE.ID_PROP_DOCENTE," +
				"			 CORPORATIVO_PRE.PESSOA.NM_PESSOA," +
				"			 PPG_PCN.PROP_DOCENTE.ID_CATEGORIA_DOCENTE," +
				"			 PPG_ONLINE.CATEGORIA_DOCENTE.NM_CATEGORIA_DOCENTE, " +
				"			 PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_PRODUCAO," +
				"			 PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_SUBTP_PRODUCAO," +
				"			 COUNT(PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_PROP_PRODUCAO_DOCENTE) " +
				"	  FROM PPG_PCN.PROP_PROGRAMA " +
				"		INNER JOIN PPG_PCN.PROP_DOCENTE ON (PPG_PCN.PROP_PROGRAMA.ID_PROP_PROGRAMA = PPG_PCN.PROP_DOCENTE.ID_PROP_PROGRAMA) " +
				"		INNER JOIN PPG_PCN.PROP_PRODUCAO_DOCENTE ON (PPG_PCN.PROP_DOCENTE.ID_PROP_DOCENTE = PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_PROP_DOCENTE) " +
				"		INNER JOIN PPG_ONLINE.CATEGORIA_DOCENTE ON (PPG_PCN.PROP_DOCENTE.ID_CATEGORIA_DOCENTE = PPG_ONLINE.CATEGORIA_DOCENTE.ID_CATEGORIA_DOCENTE) " +
				"		INNER JOIN CORPORATIVO_PRE.PESSOA ON (PPG_PCN.PROP_DOCENTE.ID_PESSOA_FISICA = CORPORATIVO_PRE.PESSOA.ID_PESSOA) " +
				"	  WHERE PPG_PCN.PROP_PROGRAMA.ID_PROP_PROGRAMA = :proposta " +
				"		and PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_PRODUCAO = :tipo ";
		
		if (ValidatorUtil.isNotEmpty(idModalidade)) {
			if (idModalidade == ProgramaModalidade.ACADEMICO)
				sql += "		and EXTRACT (year from PPG_PCN.PROP_PRODUCAO_DOCENTE.DT_PRODUCAO) >= (PPG_PCN.PROP_PROGRAMA.AN_SOLICITACAO - " + PropostaProducao.ANO_LIMITE_ACADEMICO + ")";
			else
				sql += "		and EXTRACT (year from PPG_PCN.PROP_PRODUCAO_DOCENTE.DT_PRODUCAO) >= (PPG_PCN.PROP_PROGRAMA.AN_SOLICITACAO - " + PropostaProducao.ANO_LIMITE_PROFISSIONAL + ")";
		}
		
		sql +=  "	  GROUP BY PPG_PCN.PROP_DOCENTE.ID_PROP_DOCENTE, " +
				"			   CORPORATIVO_PRE.PESSOA.NM_PESSOA," +
				"			   PPG_PCN.PROP_DOCENTE.ID_CATEGORIA_DOCENTE," +
				"			   PPG_ONLINE.CATEGORIA_DOCENTE.NM_CATEGORIA_DOCENTE," +
				"			   PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_PRODUCAO," +
				"			   PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_SUBTP_PRODUCAO " +
				"	  ORDER BY CORPORATIVO_PRE.PESSOA.NM_PESSOA ASC," +
				"			   PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_PRODUCAO ASC," +
				"			   PPG_PCN.PROP_PRODUCAO_DOCENTE.ID_TP_SUBTP_PRODUCAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("proposta", idProposta);
		q.setParameter("tipo", idTipoProducao);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, Map<PropostaProducao, Long>> resultado = new HashMap<Long, Map<PropostaProducao, Long>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaProducao propProd = new PropostaProducao();
			propProd.inicializaDados();
			
			propProd.getDocente().setId(((BigDecimal) obj[i++]).longValue());
			propProd.getDocente().inicializaPessoa();
			propProd.getDocente().getPessoa().setNome((String) obj[i++]);
			propProd.getDocente().setCategoria(new CategoriaDocente(((BigDecimal) obj[i++]).longValue()));
			propProd.getDocente().getCategoria().setDenominacao((String) obj[i++]);
			propProd.getTipo().setId(((BigDecimal) obj[i++]).longValue());
			propProd.getSubtipo().setId(((BigDecimal) obj[i++]).longValue());
			
			Long qnt = ((BigDecimal) obj[i++]).longValue();
			
			if (!resultado.containsKey(propProd.getDocente().getId()))
				resultado.put(propProd.getDocente().getId(), new HashMap<PropostaProducao, Long>());
			
			resultado.get(propProd.getDocente().getId()).put(propProd, qnt);
			
		}
		
		return resultado;
	}
	
	public Map<Long, List<String>> findPropostaProducaoDocenteAutorByPropostaPrograma(Long idProposta){
		String sql = "SELECT ppd.ID_PROP_PRODUCAO_DOCENTE, " +
				"			 ppa.NM_PROP_PRODUCAO_AUTOR " +
				"	  FROM PPG_PCN.PROP_PRODUCAO_AUTOR ppa " +
				"		JOIN PPG_PCN.PROP_PRODUCAO_DOCENTE ppd ON ppd.ID_PROP_PRODUCAO_DOCENTE = ppa.ID_PROP_PRODUCAO_DOCENTE " +
				"		JOIN PPG_PCN.PROP_DOCENTE pd ON pd.ID_PROP_DOCENTE = ppd.ID_PROP_DOCENTE " +
				"		JOIN PPG_PCN.PROP_PROGRAMA pp ON pp.ID_PROP_PROGRAMA = pd.ID_PROP_PROGRAMA " +
				"	  WHERE pp.ID_PROP_PROGRAMA = :idProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProposta", idProposta);
		
		List<Object[]> objs = q.getResultList();
		
		Map<Long, List<String>> result = new HashMap<Long, List<String>>();
		
		for (Object[] obj : objs){
			
			int i = 0;
			
			long idProducao = parseLong(obj[i++]);
			String nome = parseString(obj[i++]);
			
			if (!result.containsKey(idProducao))
				result.put(idProducao, new ArrayList<String>());
			
			if (!result.get(idProducao).contains(nome))
				result.get(idProducao).add(nome);
			
		}
		
		return result;
	}
	
	public Long getNumeroProducoesByProposta (long idProposta){
		String sql = "SELECT COUNT(DISTINCT ppd.ID_PROP_PRODUCAO_DOCENTE) " +
				"	  FROM PPG_PCN.PROP_PROGRAMA p " +
				"		JOIN PPG_PCN.PROP_DOCENTE d ON d.ID_PROP_PROGRAMA = p.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_PRODUCAO_DOCENTE ppd ON ppd.ID_PROP_DOCENTE = d.ID_PROP_DOCENTE " +
				"	  WHERE p.ID_PROP_PROGRAMA = :idProposta ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProposta", idProposta);
		
		return parseLong(q.getSingleResult());
	}
	
	/**
	 * Método responsável por recuperar as reconsiderações de acordo com as
	 * {@link PropostaPrograma}
	 * 
	 * @param propostas
	 * @return
	 */
	public Map<Long, Reconsideracao> findReconsideracaoByPropostas(List<Long> propostas){
		String sql =" SELECT prop.ID_PROP_PROGRAMA ,recon.ID_RECONSIDERACAO, recon.IN_APROVADA_MESTRADO , " + 
					" recon.VL_NOTA_MESTRADO , recon.VL_NOTA_MESTRADO_CTC , recon.IN_APROVADA_DOUTORADO,  " +
					" recon.VL_NOTA_DOUTORADO, recon.VL_NOTA_DOUTORADO_CTC," + 
					" recon.DT_DISPONIVEL, fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA, " + 
					"  sitFichaPreen.id_situacao_ficha_preenchida, sitFichaPreen.id_tp_situacao_ficha_preench, tipoSit.ds_tp_situacao_ficha_preenchid "+
					" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp " +
					" 	JOIN PPG_PCN.PROP_PROGRAMA prop ON fichaProp.id_prop_programa = prop.id_prop_programa " +
					" 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.id_ficha_avaliacao_preenchida = fichaPreen.id_ficha_avaliacao_preenchida "+ 
					"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA" + 
					"	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSit ON sitFichaPreen.id_tp_situacao_ficha_preench = tipoSit.id_tp_situacao_ficha_preenchid " +
					"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA " +
					" 	JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA " +
					" WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", propostas) +
					" 	AND (SELECT COUNT(sit.ID_PROP_SITUACAO) FROM PPG_PCN.PROP_SITUACAO sit WHERE sit.ID_PROP_PROGRAMA = fichaProp.ID_PROP_PROGRAMA AND sit.ID_PROP_TP_SITUACAO = " + TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA + ") > 0 ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, Reconsideracao> resultado = new HashMap<Long, Reconsideracao>();
		
		for (Object[] obj : result){
			int i = 0;
			
			Reconsideracao reconsideracao = new Reconsideracao();
			PropostaPrograma prop = new PropostaPrograma();
			
			prop.setId(((BigDecimal) obj[i++]).longValue());
			
			reconsideracao.setId(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setAprovadaMestrado((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setNotaMestrado(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setNotaMestradoCtc(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setAprovadaDoutorado((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setNotaDoutorado(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setNotaDoutoradoCtc(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setDataDisponivel((Date) obj[i++]);
			FichaAvaliacaoPreenchida fichaAvaliacaoPreenchida = new FichaAvaliacaoPreenchida();
			fichaAvaliacaoPreenchida.setId(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setPreenchimentoFicha(fichaAvaliacaoPreenchida);
			SituacaoFichaPreenchida sitFichaPreen = new SituacaoFichaPreenchida();
			sitFichaPreen.setId(((BigDecimal) obj[i++]).longValue());
			TipoSituacaoFichaPreenchida tipoSitFichaPreen = new	 TipoSituacaoFichaPreenchida();
			tipoSitFichaPreen.setId(((BigDecimal)obj[i++]).longValue());
			tipoSitFichaPreen.setDescricao((String)obj[i++]);
			sitFichaPreen.setTipo(tipoSitFichaPreen);
			reconsideracao.getPreenchimentoFicha().setSituacao(sitFichaPreen);
			
			if (!resultado.containsKey(prop.getId()))
				resultado.put(prop.getId(), reconsideracao);
		}
		
		return resultado;
		
	}
	
	/**
	 * Método responsável por recuperar as notas de aprovação do CTC de acordo com as
	 * {@link FichaAvaliacaoProposta}
	 * 
	 * @param propostas
	 * @param tpEtapa
	 * @param tpAval
	 * @param situacaoPreenc
	 * @return
	 */
	public Map<Long, FichaAvaliacaoProposta> findNotaAprovacaoCtcByPropostas(List<Long> propostas, Long tpEtapa, Long tpAval, Long situacaoPreenc){
		String sql = "SELECT prop.ID_PROP_PROGRAMA,"
				+ "			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA,"
				+ "			 fichaProp.DT_RECOMENDACAO as data_homologacao, "
				+ "			 fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA, "
				+ "			 fichaPreen.IN_APROVADA_CTC, "
				+ "			 fichaPreen.VL_NOTA_CTC, "
				+ "			 fichaPreen.IN_APROVADA_DOUTORADO_CTC, "
				+ "			 fichaPreen.VL_NOTA_DOUTORADO_CTC, "
				+ "			 fichaPreen.dt_disponivel, "
				+ "			 fichaPreen.dh_ultima_alteracao, "
				+ "			 fichaPreen.IN_APROVADA,"
				+ "          sitFichaPreen.id_situacao_ficha_preenchida, "
				+ "          sitFichaPreen.id_tp_situacao_ficha_preench, "
				+ "          tipoSit.ds_tp_situacao_ficha_preenchid,  "
				+ "			 propSituacao.ID_PROP_SITUACAO, "
				+ "			 propSituacao.DH_CADASTRO, "
				+ "			 propTipoSituacao.ID_PROP_TP_SITUACAO, "
				+ "			 propTipoSituacao.NM_PROP_TP_SITUACAO "
				+ "	  FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp "
				+ "  	JOIN PPG_PCN.PROP_PROGRAMA prop ON fichaProp.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA "
				+ "	 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		LEFT JOIN PPG_PCN.PROP_SITUACAO propSituacao ON propSituacao.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO "
				+ "		JOIN PPG_PCN.PROP_TP_SITUACAO propTipoSituacao ON propTipoSituacao.ID_PROP_TP_SITUACAO = propSituacao.ID_PROP_TP_SITUACAO "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "
				+ "     JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSit ON sitFichaPreen.id_tp_situacao_ficha_preench = tipoSit.id_tp_situacao_ficha_preenchid  "
				+ "	  WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", propostas) 
				+ "   	AND etapa.ID_TP_ETAPA = :tpEtapa "
				+ "		AND etapa.ID_TP_AVALIACAO = :tipoAval ";
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			sql += " AND sitFichaPreen.ID_TP_SITUACAO_FICHA_PREENCH = :sitPreenc ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("tipoAval", tpAval);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			q.setParameter("sitPreenc", situacaoPreenc);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, FichaAvaliacaoProposta> resultado = new HashMap<Long, FichaAvaliacaoProposta>();
		
		for (Object[] obj : result){
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());			
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			ficha.setDataHomologacao((Date) obj[i++]);
			ficha.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaCtc = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaCtcB(aprovadaCtc == null ? 2 : aprovadaCtc.intValue());
			ficha.getPreenchimentoFicha().setNotaCtc(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaDoutoradoCtc = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaDoutoradoCtcB(aprovadaDoutoradoCtc == null ? 2 : aprovadaDoutoradoCtc.intValue());
			ficha.getPreenchimentoFicha().setNotaDoutoradoCtc(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setDataDisponivel((Date) obj[i++]);
			ficha.getPreenchimentoFicha().setDhUltimaAlteracao((Date) obj[i++]);
			BigDecimal aprovada = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaB(aprovada == null ? 2 : aprovada.intValue());
			SituacaoFichaPreenchida sitFichaPreen = new SituacaoFichaPreenchida();
			sitFichaPreen.setId(((BigDecimal) obj[i++]).longValue());
			TipoSituacaoFichaPreenchida tipoSitFichaPreen = new TipoSituacaoFichaPreenchida();
			tipoSitFichaPreen.setId(((BigDecimal)obj[i++]).longValue());
			tipoSitFichaPreen.setDescricao((String)obj[i++]);
			sitFichaPreen.setTipo(tipoSitFichaPreen);
			ficha.getPreenchimentoFicha().setSituacao(sitFichaPreen);
			ficha.getProposta().setSituacao(new PropostaSituacao());
			ficha.getProposta().getSituacao().setId((((BigDecimal) obj[i++]).longValue()));
			ficha.getProposta().getSituacao().setDataCadastro((Date) obj[i++]);
			ficha.getProposta().getSituacao().setTipo(new TipoSituacaoProposta());
			ficha.getProposta().getSituacao().getTipo().setId((((BigDecimal) obj[i++]).longValue()));
			ficha.getProposta().getSituacao().getTipo().setNome((String)obj[i++]);
			if (!resultado.containsKey(ficha.getProposta().getId()))
				resultado.put(ficha.getProposta().getId(), ficha);
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por realizar uma consulta geral das propostas para geração do relatório em xls
	 * 
	 * @param numero
	 * @param ano
	 * @param listaIes
	 * @param nomePrograma
	 * @param idTipo
	 * @param idModalidade
	 * @param idModalidade 
	 * @param idCalendario
	 * @param idSituacao
	 * @param idAreaAvaliacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param paginacao
	 * @return
	 */
	public Map<InstituicaoEnsino, List<PropostaPrograma>> findGeral(Long numero, Long ano, List<Long> listaIes, String nomePrograma, Long idEtapaAvaliacao,
			Long idModalidade, Long idModalidadeEnsino, List<Long> idCalendario, List<Long> Situacao, List<Long> idAreaAvaliacao, Date periodoInicial, Date periodoFinal, boolean encaminhadaCapes, 
			boolean encaminhadaProReitoria){
		boolean whereNumero = (numero != null && numero > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereEtapa = (idEtapaAvaliacao != null && idEtapaAvaliacao > 0 ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		boolean whereModalidadeEnsino = idModalidadeEnsino != null && idModalidadeEnsino > 0;
		boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
		
		String select = "SELECT distinct propostaIes.id_prop_programa_ies, "
				+ " instituicao.id_instituicao_ensino, "
				+ " pessoaIes.nm_pessoa AS nmPessoaIes, " 
				+ " instituicao.sg_instituicao_ensino, "
				+ " proposta.id_prop_programa, "
				+ " proposta.an_solicitacao, "
				+ " proposta.nr_solicitacao,  "
				+ " proposta.dh_cadastro AS dataProposta, " 
				+ " pessoa.id_pessoa, " 
				+ " pessoa.nm_pessoa, " 
				+ " modalidade.id_programa_modalidade, "
				+ " modalidade.nm_programa_modalidade, " 
				+ " modalidadeEnsino.nm_modalidade_ensino, "
				+ " prog.id_programa, "
				+ " prog.cd_programa_ppg, "
				+ " prog.nm_programa AS nomePrograma, "
				+ " proposta.nm_programa, "
				+ " areaAvaliacao.id_area_avaliacao, "
				+ " areaAvaliacao.nm_area_avaliacao, "
				+ " situacao.id_prop_situacao,"
				+ " situacao.dh_cadastro AS dataSituacao, "
				+ " tipoSit.id_prop_tp_situacao, " 
				+ " tipoSit.nm_prop_tp_situacao, "
				+ " areaConhecimento.id_area_conhecimento,"
				+ " areaConhecimento.nm_area_conhecimento, "
				+ " calendario.id_calendario_evento, "
				+ " evento.id_evento, "
				+ " calendario.dt_inicio, "
				+ " calendario.dt_fim, "
				+ " calendario.dt_exclusao,"
				+ " calendario.ds_calendario, "
				+ " calendario.an_base, "
				+ " email.ds_correio_eletronico, " 
				+ "	ident.DS_IDENTIFICADOR_REGISTRADO, " 
				+ "	tel.CD_AREA," 
				+ "	tel.NR_TELEFONE, "
				+ " etapa.id_contexto_avaliacao, "
				+ " etapa.id_etapa_avaliacao, "
				+ " etapa.nm_etapa_avaliacao ";
		
		String sql = "FROM ppg_pcn.prop_programa_ies propostaIes " +
				"JOIN corporativo.instituicao_ensino instituicao " +
				"	ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa " +
				"JOIN ppg_pcn.prop_programa proposta " +
				"	ON propostaIes.id_prop_programa = proposta.id_prop_programa " +
				"JOIN corporativo.modalidade_ensino modalidadeEnsino " +
				"	ON proposta.id_modalidade_ensino = modalidadeEnsino.id_modalidade_ensino " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa " +
				"LEFT JOIN corporativo.correio_eletronico email " +
				"	ON pessoa.id_pessoa = email.id_pessoa " +
				"		AND email.id_finalidade_endereco = :finalidade " +
				"		AND email.in_principal_finalidade = :emailPrincipal " +
				"JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ident ON ident.ID_PESSOA = pessoa.ID_PESSOA " +
				"	AND ident.ID_TIPO_IDENTIFICADOR = :tipoIdentificador " +
				"LEFT JOIN corporativo.correio_eletronico email ON pessoa.id_pessoa = email.id_pessoa " +
				"	AND email.id_finalidade_endereco = :finalidade " +
				"	AND email.in_principal_finalidade = :emailPrincipal " +
				"LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = pessoa.ID_PESSOA " +
				"	AND tel.id_finalidade_endereco = :finalidade " +
				"	AND tel.in_principal_finalidade = :emailPrincipal " +
				"JOIN ppg_gestao.programa_modalidade modalidade " +
				"	ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade " +
				"JOIN ppg_pcn.prop_situacao situacao " +
				"	ON proposta.id_prop_situacao = situacao.id_prop_situacao " +
				"JOIN ppg_pcn.prop_tp_situacao tipoSit " +
				"	ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao " +
				"JOIN ppg_gestao.calendario_evento calendario " +
				"	ON proposta.id_calendario_evento = calendario.id_calendario_evento " +
				"JOIN ppg_gestao.evento evento " +
				"	ON calendario.id_evento = evento.id_evento " +
				"LEFT JOIN corporativo.area_avaliacao areaAvaliacao " +
				"	ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao " +
				"LEFT JOIN corporativo.area_conhecimento areaConhecimento " +
				"	ON proposta.id_area_conhecimento = areaConhecimento.id_area_conhecimento " +
				"LEFT JOIN ppg_gestao.programa_ppg prog " +
				"	ON proposta.id_programa = prog.id_programa " +
				"LEFT JOIN ( " +
				"		SELECT DISTINCT etapa.id_etapa_avaliacao, etapa.nm_etapa_avaliacao , entidade.id_prop_programa, contexto.id_contexto_avaliacao " +
				"		FROM ppg_avaliacao.contexto_avaliacao contexto " +
				"			JOIN ppg_avaliacao.entidade_avaliativa_proposta entidade ON entidade.id_contexto_avaliacao = contexto.id_contexto_avaliacao " +
				"			JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = contexto.id_etapa_avaliacao " +
				"			JOIN ( " +
				"					SELECT MAX(situacao.dh_cadastro) AS max_data_situacao, " +
				"						   situacao.id_prop_tp_situacao, " +
				"						   situacao.id_prop_programa " +
				"					FROM ppg_pcn.prop_situacao situacao " +
				"					WHERE situacao.id_prop_tp_situacao IN (" + TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA +"," + TipoSituacaoProposta.PENDENTE_ANALISE_MERITO + "," + TipoSituacaoProposta.PENDENTE_ANALISE_CTC + "," + TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO + "," + TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC + ") " +
				"					GROUP BY situacao.ID_PROP_TP_SITUACAO, situacao.ID_PROP_PROGRAMA " +
				"				) situacao ON situacao.id_prop_programa = entidade.id_prop_programa " +
				"		WHERE situacao.max_data_situacao BETWEEN contexto.dh_inicio_contexto AND contexto.dh_fim_contexto " +
				" ) etapa ON etapa.id_prop_programa = proposta.id_prop_programa" +
				" WHERE propostaIes.in_ies_principal = :principal ";
		
		if(whereNumero)
			sql += "AND proposta.nr_solicitacao = :numero ";
		
		if(whereAno)
			sql += "AND proposta.an_solicitacao = :ano ";
		
		if(ValidatorUtil.isNotEmpty(listaIes))
			sql += "AND " + SQLUtil.gerarStringIn("instituicao.id_instituicao_ensino", listaIes);
		
		if(wherePrograma)
			sql += "AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					") ";
		
		if(whereEtapa)
			sql += "AND etapa.id_etapa_avaliacao = :idEtapaAvaliacao ";
		
		if(whereModalidade)
			sql += "AND modalidade.id_programa_modalidade = :idModalidade ";
		
		if(whereModalidadeEnsino)
			sql += "AND modalidadeEnsino.id_modalidade_ensino = :idModalidadeEnsino ";
		
		if(ValidatorUtil.isNotEmpty(idCalendario))
			sql += "AND "+SQLUtil.gerarStringIn("calendario.id_calendario_evento", idCalendario);
		
		if(ValidatorUtil.isNotEmpty(Situacao))
			sql += "AND "+SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", Situacao);
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			sql += "AND "+SQLUtil.gerarStringIn("areaAvaliacao.id_area_avaliacao", idAreaAvaliacao);
		
		if(wherePeriodo){
			sql += "AND TRUNC(proposta.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if(periodoInicial != null){
			sql += "AND :periodoInicial <= TRUNC(proposta.dh_cadastro) ";
		} else if(periodoFinal !=null){
			sql += "AND TRUNC(proposta.dh_cadastro) <= :periodoFinal ";
		}
		
		if (encaminhadaCapes || encaminhadaProReitoria)
			sql += " AND EXISTS(SELECT 1 FROM PPG_PCN.PROP_SITUACAO sit " +
					"				JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO" +
					"			WHERE sit.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
					"				AND tpSit.ID_PROP_TP_SITUACAO = :situacaoEncaminhamento) ";
		
		sql += "ORDER BY proposta.an_solicitacao, proposta.nr_solicitacao DESC, pessoaIes.nm_pessoa ASC";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("finalidade",TipoFinalidadeEndereco.CONTATO);
		q.setParameter("emailPrincipal",new Character('S'));
		q.setParameter("tipoIdentificador", TipoIdentificadorRegistrado.CPF);
		
		if(whereNumero)
			q.setParameter("numero", numero);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma.toUpperCase());

		if(whereEtapa)
			q.setParameter("idEtapaAvaliacao", idEtapaAvaliacao);
		
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if(whereModalidadeEnsino)
			q.setParameter("idModalidadeEnsino", idModalidadeEnsino);
		
		if(wherePeriodo){
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}else if(periodoInicial != null){
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		}else if(periodoFinal !=null){
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
		
		if (encaminhadaCapes)
			q.setParameter("situacaoEncaminhamento", TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
		
		if (encaminhadaProReitoria)
			q.setParameter("situacaoEncaminhamento", TipoSituacaoProposta.ENVIADA);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
			propostaIes.setId(((BigDecimal)obj[i++]).longValue());
			propostaIes.setInstituicao(new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
			propostaIes.getInstituicao().setNmPessoa((String)obj[i++]);
			propostaIes.getInstituicao().setSgInstituicaoEnsino((String)obj[i++]);
			
			propostaIes.setProposta(new PropostaPrograma());
			propostaIes.getProposta().setId(((BigDecimal)obj[i++]).longValue());
			propostaIes.getProposta().setAno(((BigDecimal)obj[i++]).longValue());
			propostaIes.getProposta().setNumero(((BigDecimal)obj[i++]).longValue());
			propostaIes.getProposta().setDataCadastro((Date)obj[i++]);
			
			propostaIes.getProposta().setPessoa(new PessoaFisica());
			propostaIes.getProposta().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			propostaIes.getProposta().getPessoa().setNmPessoa((String)obj[i++]);
			propostaIes.getProposta().setModalidade(new ProgramaModalidade());
			propostaIes.getProposta().getModalidade().setId(((BigDecimal)obj[i++]).longValue());
			propostaIes.getProposta().getModalidade().setNome((String)obj[i++]);
			propostaIes.getProposta().setModalidadeEnsino(new ModalidadeEnsino());
			propostaIes.getProposta().getModalidadeEnsino().setNome(parseString(obj[i++]));

			propostaIes.getProposta().setPrograma(new Programa());
			
			Object idPrograma = obj[i++];
			Object codigoProg = obj[i++];
			Object nomeProg = obj[i++];
			
			if(idPrograma != null){
				propostaIes.getProposta().getPrograma().setId(((BigDecimal)idPrograma).longValue());
				propostaIes.getProposta().getPrograma().setCodigo((String)codigoProg);
				propostaIes.getProposta().getPrograma().setNome((String)nomeProg);
			}
			
			Object nomeProgProp = obj[i++];
			
			if(nomeProgProp != null)
				propostaIes.getProposta().setNomePrograma((String)nomeProgProp);
			
			propostaIes.getProposta().setAreaAvaliacao(new AreaAvaliacao());
			
			Object idAreaAv = obj[i++];
			Object nomeAreaAv = obj[i++];
			
			if(idAreaAv != null){
				propostaIes.getProposta().getAreaAvaliacao().setId(((BigDecimal)idAreaAv).longValue());
				propostaIes.getProposta().getAreaAvaliacao().setNome((String)nomeAreaAv);
			}
			
			propostaIes.getProposta().setSituacao(new PropostaSituacao());
			Object idSituacao = obj[i++];
			propostaIes.getProposta().getSituacao().setId(((BigDecimal)idSituacao).longValue());
			propostaIes.getProposta().getSituacao().setTipo(new TipoSituacaoProposta());
			propostaIes.getProposta().getSituacao().setDataCadastro((Date)obj[i++]);
			
			
			Object idTipoSituacao = obj[i++];
			propostaIes.getProposta().getSituacao().getTipo().setId(((BigDecimal)idTipoSituacao).longValue());
			
			Object nomeTipoSit = obj[i++];
			propostaIes.getProposta().getSituacao().getTipo().setNome((String)nomeTipoSit);
			
			
			propostaIes.getProposta().setAreaConhecimento(new AreaConhecimento());
			Object idAreaConh = obj[i++];
			Object nmAreConh = obj[i++];

			if(idAreaConh != null){
				propostaIes.getProposta().getAreaConhecimento().setId(((BigDecimal)idAreaConh).longValue());
				propostaIes.getProposta().getAreaConhecimento().setNome((String)nmAreConh);
			}

			CalendarioEvento calendario = new CalendarioEvento();
			calendario.setId(((BigDecimal)obj[i++]).longValue());
			calendario.setEvento(new Evento());
			calendario.getEvento().setId(((BigDecimal)obj[i++]).longValue());
			calendario.setDataInicial((Date)obj[i++]);
			calendario.setDataFinal((Date)obj[i++]);
			calendario.setDataExclusao((Date)obj[i++]);
			calendario.setDenominacao((String)obj[i++]);
			calendario.setAnoBase(parseInteger(obj[i++]));
			propostaIes.getProposta().getPessoa().setEmail((String)obj[i++]);
			propostaIes.getProposta().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			propostaIes.getProposta().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			propostaIes.getProposta().getPessoa().setTelefone(new Telefone());
			propostaIes.getProposta().getPessoa().getTelefone().setCdArea((String)obj[i++]);
			propostaIes.getProposta().getPessoa().getTelefone().setNrTelefone((String)obj[i++]);
			
			propostaIes.getProposta().setCalendario(calendario);	
			propostaIes.getProposta().setIntituicaoEnsino(propostaIes);

			Object idContexto = obj[i++];
			Object idEtapa = obj[i++];
			Object etapaNome = obj[i++];
			
			if(idContexto != null){
				propostaIes.getProposta().setContexto(new ContextoAvaliacao());
				propostaIes.getProposta().getContexto().setId(((BigDecimal)idContexto).longValue());
				
				if(idEtapa != null)
					propostaIes.getProposta().getContexto().setEtapaAvaliacao(new EtapaAvaliacao());
					propostaIes.getProposta().getContexto().getEtapaAvaliacao().setId(((BigDecimal)idEtapa).longValue());
					propostaIes.getProposta().getContexto().getEtapaAvaliacao().setNmEtapaAvaliacao((String)etapaNome);
			}
			
			if(!mapaPropostas.containsKey(propostaIes.getInstituicao()))
				mapaPropostas.put(propostaIes.getInstituicao(), new ArrayList<PropostaPrograma>());
		
			if(!mapaPropostas.get(propostaIes.getInstituicao()).contains(propostaIes.getProposta()))
				mapaPropostas.get(propostaIes.getInstituicao()).add(propostaIes.getProposta());
			
		}
		
		return mapaPropostas;
	}
}
