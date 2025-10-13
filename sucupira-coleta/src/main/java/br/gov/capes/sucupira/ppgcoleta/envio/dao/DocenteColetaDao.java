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
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.Relacionamento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as consultas projetadas dos docentes no envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class DocenteColetaDao extends GenericDao{
	
	private static final long serialVersionUID = -5942816600467678817L;

	public List<Docente> findGeral(int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(null, ano, idPrograma, idInstituicaoEnsino);
		return buildListResultadoFindGeral(lista);
	}
	
	public Map<RelacionamentoPessoa, Docente> findGeral(Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(idsRelacionamento, ano, idPrograma, idInstituicaoEnsino);
		return buildMapResultadoFindGeral(lista);
	}
	
	private List<Object[]> consultarGeral(Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino){
		String sql = 	" SELECT DISTINCT docente.id_docente, programaIES.id_programa_instituicao_ensino, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
				
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, " +
						" sub_papel.id_papel_pessoa, sub_papel.id_tipo_papel, " +
						" super_papel.id_pessoa as id_pessoa_ies, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, " +
						" pessoa_fisica.dt_nascimento, pessoa_fisica.tp_genero, " +
						" pais.id_pais, pais.nm_pais, " +
						" orcid.ds_identificador_registrado as orcid, " +
						" docente.dh_cadastro, " +
						" cpf.ds_identificador_registrado AS cpf "+

						//Docente e Categoria e programa
						" FROM ppg_online.docente docente  " +  					
						" JOIN PPG_ONLINE.DOCENTE_CATEGORIA drc ON drc.ID_DOCENTE = docente.ID_DOCENTE " +
						" JOIN ppg_online.docente_ies doIes on doIes.ID_DOCENTE_IES = docente.ID_DOCENTE_IES " +
						" JOIN ppg_gestao.programa_instituicao_ensino programaIES ON programaIES.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = doIes.id_instituicao_ensino " + 
						
						
						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
						" JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
						" JOIN corporativo.pessoa_fisica pessoa_fisica ON pessoa_fisica.id_pessoa_fisica = pessoa.id_pessoa " +
						" LEFT JOIN CORPORATIVO.pais pais ON pais.id_pais = pessoa.id_pais " +
						" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
						" LEFT JOIN corporativo.identificador_registrado cpf ON (cpf.id_pessoa = pessoa.id_pessoa AND cpf.id_tipo_identificador = :idTipoDocumentoCPF) "+
				
						" WHERE programaIES.id_programa = :idPrograma ";

		if( ano > 0 ) {
		    sql += " AND EXTRACT(YEAR FROM drc.dt_inicio) <= :ano " +
                    " AND ( " +
                    "	drc.dt_fim IS NULL " +
                    "	OR EXTRACT(YEAR FROM drc.dt_fim) >= :ano " +
                    " ) " +
                    "  AND doIes.id_docente_ies = (SELECT MAX(docenteIes.id_docente_ies) " + 
                    "            FROM  ppg_online.docente_ies docenteIes" + 
                    "            WHERE docenteIes.id_docente = docente.id_docente" + 
                    "            AND EXTRACT(YEAR FROM docenteIes.DH_INICIO) <= :ano)";
        }


						
		if(idInstituicaoEnsino > 0){
			sql += " AND programaIES.id_instituicao_ensino = :idInstituicaoEnsino ";
		}
		
		if(isNotEmpty(idsRelacionamento)){
			sql += " AND " + SQLUtil.gerarStringIn("rel_pessoa.id_relacionamento", idsRelacionamento);
		}
		
		sql += " ORDER BY pessoa.nm_pessoa ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);

        if( ano > 0 ) {
            q.setParameter("ano", ano);
        }


		q.setParameter("idPrograma", idPrograma);
		
		if(idInstituicaoEnsino > 0)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
			
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		return lista;
		
	}
	
	/**
	 * Monsta o resultado do findGeral em forma de lista
	 * @param lista
	 * @return
	 */
	private List<Docente> buildListResultadoFindGeral(Collection<Object[]> lista){
		
		List<Docente> docentes = new ArrayList<Docente>();
		
		for (Object[] obj : lista) {
			Docente docente = buildDocenteResultadoFindGeral(obj);
			docentes.add(docente);
		}

		return docentes;
		
	}

	/**
	 * Monta o resultado do findGeral em forma de mapa com o relacionamento do docente
	 * @param lista
	 * @return
	 */
	private Map<RelacionamentoPessoa, Docente> buildMapResultadoFindGeral(Collection<Object[]> lista){
		
		Map<RelacionamentoPessoa, Docente> docentes = new HashMap<RelacionamentoPessoa, Docente>();
		
		for (Object[] obj : lista) {
			Docente docente = buildDocenteResultadoFindGeral(obj);
			docentes.put(docente.getRelacionamentoPessoa(), docente);
		}

		return docentes;
		
	}

	/**
	 * Monta o obj docente da findGeral
	 * @param obj
	 * @return
	 */
	private Docente buildDocenteResultadoFindGeral(Object[] obj) {
		int j = 0;
		
		Docente docente = new Docente();
		docente.setId(((BigDecimal)obj[j++]).longValue());
		docente.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[j++])));
		docente.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[j++])));
		docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[j++]));
		
		docente.getRelacionamentoPessoa().setId(parseLong(obj[j++]));
		docente.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(parseLong(obj[j++])));

		docente.getRelacionamentoPessoa().getSubPapel().setId(parseLong(obj[j++]));;
		docente.getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[j++])));
		
		docente.getRelacionamentoPessoa().getSuperPapel().setPessoa(new InstituicaoEnsino(parseLong(obj[j++])));

		docente.getRelacionamentoPessoa().getPessoaFisica().setId(parseLong(obj[j++]));
		docente.getRelacionamentoPessoa().getPessoaFisica().setNmPessoa((String)obj[j++]);
		docente.getRelacionamentoPessoa().getPessoaFisica().setDtNascimento((Date)obj[j++]);
		docente.getRelacionamentoPessoa().getPessoaFisica().setTpGenero((String)obj[j++]);
		docente.getRelacionamentoPessoa().getPessoaFisica().setPais(new Pais(parseLong(obj[j++])));
		docente.getRelacionamentoPessoa().getPessoaFisica().getPais().setNmPais((String)obj[j++]);
		
		String irOrcid = (String) obj[j++];
        if (ValidatorUtil.isNotEmpty(irOrcid)) {
        	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
        	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
        	orcid.setNumeroIdentificadorRegistrado(irOrcid);
        	if (docente.getPessoaFisica().getIdentificadoresRegistrados() == null) {
        		docente.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
        	}
        	docente.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
        }
        docente.setDataCadastro((Date)obj[j++]);
        docente.setdSIdentificadorRegistrado((String)obj[j++]);
        
		
		return docente;
	}
	
	/**
	 * Retorna o total da carga horária de um docente
	 * @param idsPessoa
	 * @param anoBase
	 * @return
	 */
	public HashMap<Pessoa, Long> getTotaisCargaHorariaDocente(Collection<Long> idsPessoa, int anoBase) {
				
		String sql =

				" SELECT DISTINCT papel.id_pessoa, docente_categoria.id_docente_categoria, TRUNC(docente_categoria.dt_inicio), TRUNC(COALESCE(docente_categoria.dt_fim, sysdate)), docente_categoria.QT_CARGA_HORARIA_SEM " +  
				" FROM ppg_online.docente docente   " +
				" JOIN ppg_online.docente_categoria docente_categoria   ON  docente_categoria.id_docente =     docente.id_docente " +
				
				//Relacionamento e Pessoa docente
				" JOIN corporativo.relacionamento_pessoa rel_pessoa    ON rel_pessoa.id_relacionamento = docente.id_relacionamento  				    " +
				" JOIN corporativo.papel_pessoa papel   ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel      " +
				
				//Programa e IES
				" JOIN ppg_gestao.programa_instituicao_ensino prog_ies  ON prog_ies.id_programa_instituicao_ensino =  docente.id_programa_instituicao_ensino " +
				" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa " +
				" JOIN ppg_gestao.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
				
				" WHERE " + SQLUtil.gerarStringIn("papel.id_pessoa", idsPessoa) +
				" AND docente_categoria.ID_CATEGORIA_DOCENTE = :permanente " +
				" AND situacao.ID_TP_SITUACAO_PROGRAMA = :funcionamento " +   
				" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :anoBase " +
				" AND (	EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :anoBase " +
				"		OR docente_categoria.dt_fim IS NULL " +
				" ) " +
				" AND docente_categoria.QT_CARGA_HORARIA_SEM > 0 " +
				
				" AND docente_categoria.dt_inicio = " + 
				"  (SELECT MAX(docente_categoria2.DT_INICIO) " + 
				"    FROM ppg_online.docente_categoria docente_categoria2 " + 
				"   WHERE docente_categoria2.id_docente = docente.id_docente " + 
				"     AND docente_categoria.ID_CATEGORIA_DOCENTE = docente_categoria2.ID_CATEGORIA_DOCENTE " + 
				"     AND EXTRACT(YEAR FROM docente_categoria2.dt_inicio) <= :anoBase " + 
				"     AND (EXTRACT(YEAR FROM docente_categoria2.dt_fim) >= :anoBase OR docente_categoria2.dt_fim IS NULL) " + 
				"     AND docente_categoria.QT_CARGA_HORARIA_SEM > 0) " +
				
				" ORDER BY papel.id_pessoa, TRUNC(docente_categoria.dt_inicio) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("anoBase", anoBase);
		q.setParameter("permanente", CategoriaDocente.PERMANENTE);
		q.setParameter("funcionamento", TipoSituacao.EM_FUNCIONAMENTO);

		HashMap<Pessoa, List<DocenteRelacionamentoCategoria>> mapCategorias = new HashMap<Pessoa, List<DocenteRelacionamentoCategoria>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for (Object[] obj : lista) {			
			
			int i = 0;	
			
			Pessoa pessoa = new PessoaFisica(((BigDecimal)obj[i++]).longValue());
			
			DocenteRelacionamentoCategoria drc = new DocenteRelacionamentoCategoria();
			drc.setId(((BigDecimal)obj[i++]).longValue());
			drc.setDtInicio((Date)obj[i++]);
			drc.setDtFim((Date)obj[i++]);
			drc.setCargaHorariaSemanal(((BigDecimal)obj[i++]).intValue());
			
			if(!mapCategorias.containsKey(pessoa)){
				mapCategorias.put(pessoa, new ArrayList<DocenteRelacionamentoCategoria>());
				mapCategorias.get(pessoa).add(drc);
			}else{
				DocenteRelacionamentoCategoria ultdrc = mapCategorias.get(pessoa).get(mapCategorias.get(pessoa).size()-1);
				if(ultdrc.getDtFim().getTime() >= drc.getDtInicio().getTime())
					mapCategorias.get(pessoa).add(drc);
			}
		}
		
		return checkHorasExcedidas(mapCategorias, 40);
	}
	
	/**
	 * Verifica se a pessoa excedeu a carga horária máxima e retorna um map
	 * @param mapCategorias
	 * @param horasMaximas
	 * @return
	 */
	private HashMap<Pessoa, Long> checkHorasExcedidas(HashMap<Pessoa, List<DocenteRelacionamentoCategoria>> mapCategorias, int horasMaximas) {
		HashMap<Pessoa, Long> mapaTotais = new HashMap<Pessoa, Long>();
		
		for(Pessoa pessoa : mapCategorias.keySet()){
			long horasDocente = 0;
			for(DocenteRelacionamentoCategoria drc : mapCategorias.get(pessoa))
				horasDocente += drc.getCargaHorariaSemanal().intValue();
			if(horasDocente > horasMaximas)
				mapaTotais.put(pessoa, horasDocente);
		}
		
		return mapaTotais;
	}

	/**
	 * Recupera o {@link VinculoEmprego} atual de acordo com os {@link Relacionamento} 
	 * informados
	 * 
	 * @see DocenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsRelacionamento
	 * @return
	 */
	public Map<RelacionamentoPessoa, VinculoEmprego> findVinculoMaisRecenteByRelacionamento(Collection<Long> idsRelacionamento, long idPrograma){
		String hql = 	" SELECT vinculo.id_vinculo_emprego, vinculo.dt_admissao, vinculo.dt_desligamento, " +
						" vinculo.tp_vinculo, vinculo.tp_regime_trabalho, vinculo.cd_carga_horaria, " +
						" vinculo.id_relacionamento " +
						" FROM corporativo.vinculo_emprego vinculo " +
						" WHERE vinculo.id_programa_snpg = :idPrograma " +
						" AND " + SQLUtil.gerarStringIn("vinculo.id_relacionamento",idsRelacionamento) +
						" ORDER BY vinculo.dt_desligamento DESC";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		Map<RelacionamentoPessoa, VinculoEmprego> mapa = new HashMap<RelacionamentoPessoa, VinculoEmprego>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int j = 0;

			VinculoEmprego vinculo = new VinculoEmprego();
			
			vinculo.setId(parseLong(obj[j++]));
			vinculo.setDataInicio((Date)obj[j++]);
			vinculo.setDataFim((Date)obj[j++]);
			vinculo.setTipoVinculo((Character)obj[j++]);
			vinculo.setTipoRegimeTrabalho((Character)obj[j++]);
			vinculo.setCargaHorariaSemanal((String)obj[j++]);
			vinculo.setRelacionamentoPessoa(new RelacionamentoPessoa(parseLong(obj[j++])));
			
			if(!mapa.containsKey(vinculo.getRelacionamentoPessoa()))
				mapa.put(vinculo.getRelacionamentoPessoa(), vinculo);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o afastamento mais recente dos {@link Docente} informados.
	 * 
	 * @see DocenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsDocente
	 * @return
	 */
	public Map<Docente, List<DocenteAfastamento>> findAfastamentoAtual(Collection<Long> idsDocente,int anoBaseColeta){
		String sql = "SELECT afastamento.id_docente_afastamento, afastamento.id_docente, " +
				" afastamento.dt_inicio_afastamento, afastamento.dt_fim_afastamento, " +
				" motivo.id_motivo_afastamento, motivo.nm_motivo_afastamento, COALESCE(ies.id_instituicao_ensino , 0), COALESCE(pessoa.nm_pessoa, '-') " +
				" FROM ppg_online.docente_afastamento afastamento " +
				" JOIN ppg_online.motivo_afastamento motivo " +
				"	ON afastamento.id_motivo_afastamento = motivo.id_motivo_afastamento " +
				" LEFT JOIN corporativo.instituicao_ensino ies " +
				"	ON ies.id_instituicao_ensino = afastamento.id_instituicao_ensino " +
				" LEFT JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = ies.id_instituicao_ensino " +
				" WHERE " + SQLUtil.gerarStringIn("afastamento.id_docente", idsDocente) +
				" AND (EXTRACT(YEAR FROM afastamento.dt_inicio_afastamento) <= "+anoBaseColeta+")"+
				" AND (EXTRACT(YEAR FROM afastamento.dt_fim_afastamento) >= "+anoBaseColeta+
				" OR afastamento.dt_fim_afastamento IS NULL)"+
				" ORDER BY afastamento.dt_fim_afastamento DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Docente, List<DocenteAfastamento>> mapa = new HashMap<Docente, List<DocenteAfastamento>>();
		List<DocenteAfastamento> listaDocenteAfastamento = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			DocenteAfastamento afastamento = new DocenteAfastamento();
			afastamento.setMotivoAfastamento(new MotivoAfastamento());
			afastamento.setDocente(new Docente());
			afastamento.setIesAfastamento(new InstituicaoEnsino());
			
			int j = 0;
			
			afastamento.setId(((BigDecimal)obj[j++]).longValue());
			afastamento.getDocente().setId(((BigDecimal)obj[j++]).longValue());
			afastamento.setDataInicioAfastamento((Date)obj[j++]);
			afastamento.setDataFimAfastamento((Date)obj[j++]);
			afastamento.getMotivoAfastamento().setId(((BigDecimal)obj[j++]).longValue());
			afastamento.getMotivoAfastamento().setDenominacao((String)obj[j++]);			
			afastamento.getIesAfastamento().setId(((BigDecimal)obj[j++]).longValue());
			afastamento.getIesAfastamento().setNmPessoa((String)obj[j++]);
			listaDocenteAfastamento.add(afastamento);
			
			if(!mapa.containsKey(afastamento.getDocente())) {
				mapa.put(afastamento.getDocente(), new ArrayList<DocenteAfastamento>());
			}	
			mapa.get(afastamento.getDocente()).add(afastamento);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link QuantitativoDocente} informados de acordo com o 
	 * ano
	 * @see DocenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param docentes
	 * @param anoQuantitativo
	 * @return
	 */
	public Map<Long, QuantitativoDocente> findQuantitativosByDocentesCalendario(Collection<Long> docentes, int ano){
		String sql = 	" SELECT quantitativo.id_docente_quantitativo, quantitativo.id_docente, " +
						" quantitativo.qt_carga_horaria_anual_grad, quantitativo.nr_disciplina, " +
						" quantitativo.qt_orientando_iniciacao_cienti, quantitativo.qt_orientando_inic_docencia, " +
						" quantitativo.qt_orientando_projeto_final, quantitativo.qt_orientando_tutoria, " +
						" quantitativo.qt_orientando_outro " +
					
						" FROM ppg_online.docente_quantitativo quantitativo " +
						" WHERE quantitativo.an_docente_quantitativo = :ano " +
						" AND " + SQLUtil.gerarStringIn("quantitativo.id_docente",docentes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, QuantitativoDocente> mapa = new HashMap<Long, QuantitativoDocente>();
		
		for(int i = 0; i < lista.size(); i++){
			QuantitativoDocente quantitativo = new QuantitativoDocente();
			quantitativo.setDocente(new Docente());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			quantitativo.setId(((BigDecimal)obj[j++]).longValue());
			quantitativo.getDocente().setId(((BigDecimal)obj[j++]).longValue());
			quantitativo.setQtCargaHorariaAnualGrad(((BigDecimal)obj[j++]).intValue());
			quantitativo.setNrDisciplina(((BigDecimal)obj[j++]).intValue());
			quantitativo.setQtOrientandoIniciacaoCientifica(((BigDecimal)obj[j++]).intValue());
			quantitativo.setQtOrientacaoInicioDocencia(((BigDecimal)obj[j++]).intValue());
			quantitativo.setQtOrientandoProjetoFinal(((BigDecimal)obj[j++]).intValue());
			quantitativo.setQtOrientandoTutoria(((BigDecimal)obj[j++]).intValue());
			quantitativo.setQtOrientandoOutro(((BigDecimal)obj[j++]).intValue());
			
			if(!mapa.containsKey(quantitativo.getDocente().getId()))
				mapa.put(quantitativo.getDocente().getId(), quantitativo);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar a {@link QuantitativoDocente} do programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano){
		try {
			String sql = "SELECT COUNT(DISTINCT docente.id_docente) " +
					"FROM ppg_online.docente_categoria drc " +
					
					" JOIN ppg_online.docente docente ON drc.id_docente = docente.id_docente " +
					" JOIN ppg_gestao.programa_instituicao_ensino programaIES ON docente.id_programa_instituicao_ensino = programaIES.id_programa_instituicao_ensino " +
					
					//Relacionamento
					" JOIN corporativo.relacionamento_pessoa relPessoa ON docente.id_relacionamento = relPessoa.id_relacionamento " +
					" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON relPessoa.id_relacionamento = ocorrencia.id_relacionamento " +
					
					//VinculoEmprego com o programa
					" JOIN corporativo.vinculo_emprego vinculo_emprego on (vinculo_emprego.id_relacionamento = relPessoa.id_relacionamento " +
					"														AND vinculo_emprego.id_programa_snpg = programaIES.id_programa) " +
					
					" WHERE programaIES.id_programa = :idPrograma " +
					" AND EXTRACT(YEAR FROM drc.dt_inicio) <= :ano " +
					" AND ( " +
					"	drc.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM drc.dt_fim) >= :ano " +
					" ) " ;
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("ano", ano);
			
			Long qtdDocentes = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdDocentes;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar todas os {@link Docente} no mesmo programa
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<Docente, List<Pair<Date, Date>>> findDatasPrograma(Collection<Long> idsDocente){
		
		String sql = 	  " SELECT DISTINCT dc.id_docente, dc.dt_inicio, dc.dt_fim " +
						  " FROM ppg_online.docente_categoria dc " +
						  " WHERE " + SQLUtil.gerarStringIn("dc.id_docente", idsDocente) + 
						  " ORDER BY dc.id_docente, dc.dt_inicio "; 
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Docente, List<Pair<Date, Date>>> mapa = new HashMap<Docente, List<Pair<Date, Date>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Docente docente = new Docente(parseLong(obj[i++]));
			
			if(!mapa.containsKey(docente)){
				mapa.put(docente, new ArrayList<Pair<Date, Date>>());
			}
			
			mapa.get(docente).add(new Pair<Date, Date>(parseDate(obj[i++]), parseDate(obj[i++])));
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar todas os {@link Discente} que também são {@link Docente} no 
	 * mesmo programa
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<Pessoa, List<Pair<Date, Date>>> findDocentes(Collection<Long> idsPessoa, long idPrograma, int ano){
		
		String sql = 	  " SELECT DISTINCT papel.id_pessoa, drc.dt_inicio, drc.dt_fim "
						+ " FROM corporativo.papel_pessoa papel "
						
						+ " JOIN corporativo.relacionamento_pessoa rel on rel.id_sub_papel = papel.id_papel_pessoa "
						+ " JOIN corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = rel.id_relacionamento " +
						
						
						" inner join ppg_online.docente docente on docente.id_relacionamento = rel.id_relacionamento join " +
						"(select  max(dc.id_docente_categoria) as id_docente_categoria, dc.id_docente "
						+ "from ppg_online.docente_categoria dc where extract(YEAR from dc.dt_inicio) <= :ano "
						+ "and (dc.dt_fim is null or extract(YEAR from dc.dt_fim) >= :ano)  "
						+ "group by  dc.id_docente)  max_dc on (max_dc.id_docente = docente.id_docente) "
						+ "join ppg_online.docente_categoria drc on (drc.id_docente_categoria = max_dc.id_docente_categoria and drc.id_docente = docente.id_docente) "
						+ "INNER JOIN ppg_online.categoria_docente categoria ON categoria.id_categoria_docente = drc.id_categoria_docente "
							
						+ " JOIN ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino "
						
						// VinculoEmprego com o programa
						+ " JOIN corporativo.vinculo_emprego vinculo_emprego on (vinculo_emprego.id_relacionamento = rel.id_relacionamento "
						+ "															  AND vinculo_emprego.id_programa_snpg = pies.id_programa ) "
						
						+ " WHERE  " + SQLUtil.gerarStringIn("papel.id_pessoa",idsPessoa)
						+ " AND pies.id_programa = :idPrograma "; 
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Pessoa, List<Pair<Date, Date>>> mapa = new HashMap<Pessoa, List<Pair<Date, Date>>>();
		
		for(Object[] obj : lista){
			
			Pessoa pessoa = new PessoaFisica(parseLong(obj[0]));
			Date dtInicial = (Date)obj[1];
			Date dtFinal = (Date)obj[2];
			
			if(!mapa.containsKey(pessoa)){
				List<Pair<Date, Date>> lista2 = new ArrayList<Pair<Date, Date>>();
				lista2.add(new Pair<Date, Date>(dtInicial, dtFinal));
				mapa.put(pessoa, lista2);
				
			}else{
				mapa.get(pessoa).add(new Pair<Date, Date>(dtInicial, dtFinal));
			}
		}
		
		return mapa;
	}

}
