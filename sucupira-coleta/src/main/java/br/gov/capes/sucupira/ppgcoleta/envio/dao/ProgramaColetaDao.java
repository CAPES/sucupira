package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Regiao;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as consultas projetadas relacionas a programa no envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class ProgramaColetaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todos os {@link ProgramaInstituicaoEnsino} vinculados a 
	 * um programa
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findProgramaIesByPrograma(int ano, long idPrograma, long idInstituicaoEnsino){
		String sql = " SELECT pIes.id_programa_instituicao_ensino, pIes.in_ies_principal, " +
				" pIes.id_programa, " +
				" ies.id_instituicao_ensino, ies.cd_instituicao_ensino, ies.cd_instituicao_capes, ies.sg_instituicao_ensino, " +
				" pessoa.nm_pessoa, endereco.id_endereco_fisico, endereco.nr_cep, endereco.ds_logradouro, " +
				" endereco.ds_numero_endereco, endereco.nm_bairro, endereco.ds_complemento,  " +
				" municipio.id_municipio, municipio.nm_municipio, municipio.cd_municipio_ibge, " +
				" uf.id_uf, uf.nm_uf, uf.sg_uf, " +
				" regiao.id_regiao, regiao.nm_regiao, " +
				" url.id_endereco_url, url.ds_url, " +
				" correio_eletronico.id_correio_eletronico, correio_eletronico.ds_correio_eletronico, " +
				" periodo.DH_INICIO, periodo.DH_FIM" +
				
				" FROM ppg_gestao.programa_instituicao_ensino pIes " +
				" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
				" JOIN corporativo.instituicao_ensino ies ON pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				" JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa " +
				
				//URL e Correio Eletrônico
				" LEFT JOIN corporativo.endereco_url url ON pIes.id_endereco_url = url.id_endereco_url " +
				" LEFT JOIN corporativo.correio_eletronico correio_eletronico ON correio_eletronico.id_correio_eletronico = pIes.id_correio_eletronico " +

				//Endereço Físico
				" JOIN corporativo.endereco_fisico endereco ON pIes.id_endereco_fisico = endereco.id_endereco_fisico " +
				" JOIN corporativo.municipio municipio ON endereco.id_municipio = municipio.id_municipio " +
				" JOIN corporativo.uf uf ON municipio.id_uf = uf.id_uf " +
				" JOIN corporativo.regiao regiao ON regiao.id_regiao = uf.id_regiao " +
				
				" WHERE pIes.id_programa = :idPrograma ";
		if(ano > 0) {
			sql += " AND EXTRACT(YEAR FROM periodo.DH_INICIO) <= :ano " +
					" AND ( " +
					"	periodo.DH_FIM IS NULL " +
					"	OR EXTRACT(YEAR FROM periodo.DH_FIM) >= :ano " +
					" ) " ;
		}
		
		if(idInstituicaoEnsino > 0)
			sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		if(idInstituicaoEnsino > 0)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
			programaIes.getEnderecoFisico().setMunicipio(new Municipio());
			programaIes.getEnderecoFisico().getMunicipio().setUf(new Uf());
			programaIes.getEnderecoFisico().getMunicipio().getUf().setRegiao(new Regiao());
			programaIes.setPeriodoAtual(new ProgramaIesPeriodo());
			
			int j = 0;
			
			programaIes.setId(((BigDecimal)obj[j++]).longValue());
			programaIes.setPrincipal(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			
			programaIes.getPrograma().setId(parseLong(obj[j++]));
			
			programaIes.getInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());
			programaIes.getInstituicaoEnsino().setCdInstituicaoEnsino((String)obj[j++]);
			programaIes.getInstituicaoEnsino().setCdInstituicaoCapes((String)obj[j++]);
			programaIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			programaIes.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			
			programaIes.getEnderecoFisico().setId(((BigDecimal)obj[j++]).longValue());
			programaIes.getEnderecoFisico().setNrCep((String)obj[j++]);
			programaIes.getEnderecoFisico().setDsLogradouro((String)obj[j++]);
			programaIes.getEnderecoFisico().setDsNumeroEndereco((String)obj[j++]);
			programaIes.getEnderecoFisico().setNmBairro((String)obj[j++]);
			programaIes.getEnderecoFisico().setDsComplemento((String)obj[j++]);
			programaIes.getEnderecoFisico().getMunicipio().setId(((BigDecimal)obj[j++]).longValue());
			programaIes.getEnderecoFisico().getMunicipio().setNmMunicipio((String)obj[j++]);
			programaIes.getEnderecoFisico().getMunicipio().setCdMunicipioIbge((String)obj[j++]);
			programaIes.getEnderecoFisico().getMunicipio().getUf().setId(((BigDecimal)obj[j++]).longValue());
			programaIes.getEnderecoFisico().getMunicipio().getUf().setNmUf((String)obj[j++]);
			programaIes.getEnderecoFisico().getMunicipio().getUf().setSgUf((String)obj[j++]);
			programaIes.getEnderecoFisico().getMunicipio().getUf().getRegiao().setId(((BigDecimal)obj[j++]).longValue());
			programaIes.getEnderecoFisico().getMunicipio().getUf().getRegiao().setNmRegiao((String)obj[j++]);
			
			programaIes.getEnderecoURL().setId(parseLong(obj[j++]));
			programaIes.getEnderecoURL().setDsUrl((String)obj[j++]);
			
			programaIes.getCorreioEletronico().setId(parseLong(obj[j++]));
			programaIes.getCorreioEletronico().setDsCorreioEletronico((String)obj[j++]);
			
			programaIes.getPeriodoAtual().setDataInclusao(parseDate(obj[j++]));
			programaIes.getPeriodoAtual().setDataExclusao(parseDate(obj[j++]));
			
			programasIes.add(programaIes);
		}
		
		return programasIes;
	}
	
	/**
	 * Responsável por verificar se existe algum {@link Telefone} informado para os 
	 * {@link ProgramaInstituicaoEnsino} informados
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsProgramaIes
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, Telefone> findTelefonesPrincipaisByProgramaIes(Collection<Long> idsProgramaIes) {
		String sql = "SELECT progIesTel.id_programa_instituicao_ensino, telefone.id_telefone, " +
				"COALESCE(telefone.cd_area,''), telefone.nr_telefone, COALESCE(telefone.ds_ramal,'') " +
				"FROM ppg_gestao.prog_instituicao_ensino_tel progIesTel " +
				"JOIN corporativo.telefone telefone " +
				"	ON progIesTel.id_telefone = telefone.id_telefone " +
				
				"WHERE " + SQLUtil.gerarStringIn("progIesTel.id_programa_instituicao_ensino",idsProgramaIes) +
				"ORDER BY telefone.dh_ultima_alteracao DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Telefone> mapa = new HashMap<Long, Telefone>();
		
		for(int i = 0; i < lista.size(); i++){
			Telefone telefone = new Telefone();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idProgramaIes = ((BigDecimal)obj[j++]).longValue();
			telefone.setId(((BigDecimal)obj[j++]).longValue());
			telefone.setCdArea((String)obj[j++]);
			telefone.setNrTelefone((String)obj[j++]);
			telefone.setDsRamal((String)obj[j++]);
			
			if(!mapa.containsKey(idProgramaIes))
				mapa.put(idProgramaIes, telefone);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o fax principal de acordo com o {@link ProgramaInstituicaoEnsino}
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idProgramaIes
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, Telefone> findFaxPrincipaisByProgramaIes(Collection<Long> idsProgramaIes){
		String sql = "SELECT progIesTel.id_programa_instituicao_ensino, telefone.id_telefone, " +
				"COALESCE(telefone.cd_area,''), telefone.nr_telefone, COALESCE(telefone.ds_ramal,'') " +
				"FROM ppg_gestao.prog_instituicao_ensino_tel progIesTel " +
				"JOIN corporativo.telefone telefone " +
				"	ON progIesTel.id_telefone = telefone.id_telefone " +
				"JOIN corporativo.tipo_finalidade_endereco tipo " +
				"	ON telefone.id_finalidade_endereco = tipo.id_finalidade_endereco " +
				"WHERE " +
				" tipo.id_finalidade_endereco = :telefone " +
				" AND telefone.cs_tipo_fisico = :tipofisico" +
				" AND " + SQLUtil.gerarStringIn("progIesTel.id_programa_instituicao_ensino",idsProgramaIes) +
				"ORDER BY telefone.dh_ultima_alteracao DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("telefone", TipoFinalidadeEndereco.COMERCIAL);
		char csTipoFisicoFax = 'X';
		q.setParameter("tipofisico", csTipoFisicoFax);
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Telefone> mapa = new HashMap<Long, Telefone>();
		
		for(int i = 0; i < lista.size(); i++){
			Telefone fax = new Telefone();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idProgramaIes = ((BigDecimal)obj[j++]).longValue();
			fax.setId(((BigDecimal)obj[j++]).longValue());
			fax.setCdArea((String)obj[j++]);
			fax.setNrTelefone((String)obj[j++]);
			fax.setDsRamal((String)obj[j++]);
			
			if(!mapa.containsKey(idProgramaIes))
				mapa.put(idProgramaIes, fax);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por verificar se existe alguma {@link InstituicaoEnsino} como principal do 
	 * programa
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public boolean existeIesPrincipal(long idPrograma) {
		String sql = 	" SELECT COUNT(pIes.id_programa_instituicao_ensino) " +
						" FROM ppg_gestao.programa_instituicao_ensino pIes " +
						" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
						" WHERE periodo.dh_fim IS NULL " +
						" AND pIes.id_programa = :idPrograma " +
						" AND pIes.in_ies_principal = :principal ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("principal", Boolean.TRUE);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	/**
	 * Responsável por recuperar o ID do {@link CoordenadorPrograma} atual
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 * @throws DAOException
	 */
	public HashMap<ProgramaInstituicaoEnsino, CoordenadorPrograma> findCoordenadorByProgramaIes(Collection<Long> idsProgramaIes) {

		String sql = " SELECT DISTINCT pies.id_programa_instituicao_ensino, coordenador.id_relacionamento_programa_ies, " +
					" pessoa.id_pessoa, pessoa.nm_pessoa, " +
					" ir.ds_identificador_registrado, tipoIr.id_tipo_identificador, tipoIr.ds_tipo_identificador " +
				
					"FROM corporativo.relacionamento_programa_ies coordenador " +
					
					//Relacionamento de Coordenador
					" JOIN corporativo.relacionamento_pessoa relPessoa ON coordenador.id_relacionamento = relPessoa.id_relacionamento " +
					" JOIN corporativo.papel_pessoa superPapelCoordenador ON relPessoa.id_super_papel = superPapelCoordenador.id_papel_pessoa " +
					" JOIN corporativo.papel_pessoa papelPessoaCoordenador ON relPessoa.id_sub_papel = papelPessoaCoordenador.id_papel_pessoa " +
					" JOIN corporativo.tipo_papel_pessoa tipoPapelCoordenador ON papelPessoaCoordenador.id_tipo_papel = tipoPapelCoordenador.id_tipo_papel " +
					" JOIN corporativo.pessoa pessoa ON papelPessoaCoordenador.id_pessoa = pessoa.id_pessoa " +
					
					//Identificador e Tipo Identificador
					" JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoa.id_pessoa " +
					" JOIN corporativo.tipo_identificador_registrado tipoIr ON ir.id_tipo_identificador = tipoIr.id_tipo_identificador " +
					
					//Relacionamento de Docente no Programa
					" JOIN corporativo.papel_pessoa papelPessoaDocente ON pessoa.id_pessoa = papelPessoaDocente.id_pessoa " +
					" JOIN corporativo.relacionamento_pessoa relPessoaDocente ON papelPessoaDocente.id_papel_pessoa = relPessoaDocente.id_sub_papel " +
					" JOIN corporativo.tipo_papel_pessoa tipoPapelDocente ON papelPessoaDocente.id_tipo_papel = tipoPapelDocente.id_tipo_papel " +
					
					" JOIN ppg_gestao.programa_instituicao_ensino pies ON ( " +
					"	pies.id_programa = coordenador.id_programa_snpg " +
					"	AND pies.id_instituicao_ensino = superPapelCoordenador.id_pessoa " +
					" ) " +
					
					"WHERE coordenador.dt_inicio_vigencia <= SYSDATE " +
					" AND ( " +
					"	coordenador.dt_fim_vigencia >= SYSDATE " +
					"	OR coordenador.dt_fim_vigencia IS NULL" +
					" ) " +
					" AND tipoPapelCoordenador.id_tipo_papel = :idTipoPapelCoordenador " +
					" AND tipoPapelDocente.id_tipo_papel = :idTipoPapelDocente " +
					" AND ir.id_tipo_identificador IN (:cpf, :passaporte) " +
					" AND " + SQLUtil.gerarStringIn("pies.id_programa_instituicao_ensino", idsProgramaIes) + 
					
					" ORDER BY tipoIr.id_tipo_identificador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoPapelCoordenador", TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		q.setParameter("idTipoPapelDocente", TipoPapelPessoa.TIPO_PAPEL_DOCENTE);
		q.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		
		HashMap<ProgramaInstituicaoEnsino, CoordenadorPrograma> mapa = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino(parseLong(obj[i++]));
			
			CoordenadorPrograma coordenador = new CoordenadorPrograma();
			coordenador.setId(parseLong(obj[i++]));
			
			PessoaFisica pessoa = (PessoaFisica)coordenador.getRelacionamento().getSubPapel().getPessoa();
			pessoa.setId(parseLong(obj[i++]));
			pessoa.setNmPessoa(parseString(obj[i++]));
			
			pessoa.setIdentificadorRegistrado(new IdentificadorRegistrado());
			pessoa.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			pessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador(parseString(obj[i++]));
			
			if(!mapa.containsKey(pies)){
				mapa.put(pies, coordenador);
			}
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link ProReitor} atual de uma {@link InstituicaoEnsino}
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idIes
	 * @return
	 */
	public Map<Long, PessoaFisica> findProReitoresByIes(Collection<Long> idsIes){
		String sql = "SELECT ies.id_instituicao_ensino, pes.id_pessoa, pes.nm_pessoa, " +
				"ir.ds_identificador_registrado, tipoIr.id_tipo_identificador, " +
				"tipoIr.ds_tipo_identificador, tp_papel.id_tipo_papel, tp_papel.ds_tipo_papel " +
				"FROM corporativo.pessoa pes " +
				
				//Identificador e Tipo Identificador
				"LEFT JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pes.id_pessoa " +
				"INNER JOIN corporativo.tipo_identificador_registrado tipoIr ON ir.id_tipo_identificador = tipoIr.id_tipo_identificador " +
				
				//Pessoa Fisica e Relacionamento
				"INNER JOIN corporativo.pessoa_fisica pesf ON pes.id_pessoa = pesf.id_pessoa_fisica " +
				"INNER JOIN corporativo.papel_pessoa papel ON pesf.id_pessoa_fisica = papel.id_pessoa " +
				"INNER JOIN corporativo.tipo_papel_pessoa tp_papel ON papel.id_tipo_papel = tp_papel.id_tipo_papel " +
				"INNER JOIN corporativo.relacionamento_pessoa relacao ON relacao.id_sub_papel = papel.id_papel_pessoa " +
				" INNER JOIN corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = relacao.id_relacionamento " +
				
				//Papel, Instituição de Ensino
				"INNER JOIN corporativo.papel_pessoa papelIES ON papelIES.id_papel_pessoa = relacao.id_super_papel " +
				"INNER JOIN corporativo.tipo_papel_pessoa tipoPapelIes ON papelIES.id_tipo_papel = tipoPapelIes.id_tipo_papel " +
				"INNER JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = papelIES.id_pessoa " +
				
				"WHERE tp_papel.id_tipo_papel = :tipoPapel " +
				"AND (ir.id_tipo_identificador = :cpf OR ir.id_tipo_identificador = :passaporte) " +
				"AND ocorrencia.dt_fim_relacionamento IS NULL " +
				"AND " + SQLUtil.gerarStringIn("ies.id_instituicao_ensino",idsIes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoPapel", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, PessoaFisica> mapa = new HashMap<Long, PessoaFisica>();
		
		for(int i = 0; i < lista.size(); i++){
			PessoaFisica p = new PessoaFisica();
			p.setIdentificadorRegistrado(new IdentificadorRegistrado());
			p.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			p.setPapel(new PapelPessoa());
			p.getPapel().setTipoPapel(new TipoPapelPessoa());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idIes = ((BigDecimal)obj[j++]).longValue();
			p.setId(((BigDecimal)obj[j++]).longValue());
			p.setNmPessoa((String)obj[j++]);
			p.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);
			p.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(((BigDecimal)obj[j++]).longValue());
			p.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[j++]);
			p.getPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
			p.getPapel().getTipoPapel().setDescricao((String)obj[j++]);
			
			if(!mapa.containsKey(idIes))
				mapa.put(idIes, p);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar os {@link Curso} ativos de um {@link Programa}
	 * 
	 * @see ProgramaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> findCursosByPrograma(long idPrograma, int ano){
		String sql = 	" SELECT DISTINCT cursoPpg.id_curso, cursoPpg.nm_curso, cursoPpg.cd_curso_ppg, cursoPpg.qt_credito_disciplina, " +
						" cursoPpg.qt_credito_conclusao, cursoPpg.qt_credito_outro, cursoPpg.qt_credito_carga_horaria, " +
						" cursoPpg.dt_funcionamento_prevista, cursoPpg.dt_recomendacao, " +
						" modalidade.id_programa_modalidade, modalidade.NM_PROGRAMA_MODALIDADE, " +
						" situacao.id_curso_situacao, situacao.dt_situacao_curso, tipoSituacao.id_tp_situacao_curso_programa, " +
						" tipoSituacao.nm_tipo_situacao, grau.id_grau_academico, grau.nm_grau_academico, " +
						" conceito.cs_conceito, conceito.ds_origem_conceito, " +
						" COALESCE(areaConcProgCurso.id_area_concen_programa_curso,0), COALESCE(area.id_area_concentracao_programa,0), " +
						" COALESCE(area.nm_area_concentracao_programa,'') " +
						
						" FROM curso.curso_ppg cursoPpg " +
						" JOIN curso.curso curso ON cursoPpg.id_curso = curso.id_curso " +
						" JOIN corporativo.grau_academico grau ON cursoPpg.id_grau_academico = grau.id_grau_academico " +
						" JOIN ppg_gestao.programa_modalidade modalidade ON modalidade.id_programa_modalidade = cursoPpg.id_programa_modalidade " +
						" JOIN ppg_gestao.curso_situacao situacao ON cursoPpg.id_curso = situacao.id_curso " +
						" JOIN ppg_gestao.tp_situacao_curso_programa tipoSituacao ON situacao.id_tipo_situacao = tipoSituacao.id_tp_situacao_curso_programa " +
						" LEFT JOIN ppg_online.area_concentracao_prog_curso areaConcProgCurso ON (cursoPpg.id_curso = areaConcProgCurso.id_curso and areaConcProgCurso.DH_FIM IS NULL) " +
						" LEFT JOIN ppg_online.area_concentracao_programa area ON areaConcProgCurso.id_area_concentracao_programa = area.id_area_concentracao_programa " +
			
						//Pegar o conceito do curso do ano
						" LEFT JOIN ( " +
						"	SELECT cc.id_curso, cc.an_base " +
						"	FROM curso.curso_conceito cc " +
						"	WHERE cc.id_programa = :idPrograma " +
						"	AND cc.an_base = ( " +
						"		SELECT MAX(maior.an_base) " +
						"		FROM curso.curso_conceito maior" +
						"		WHERE maior.id_curso = cc.id_curso" +
						"		AND maior.an_base <= :ano " +
						"	) " +
						" ) conceitoAno ON ( " +
						"	conceitoAno.id_curso IS NOT NULL " +
						"	AND conceitoAno.an_base IS NOT NULL" +
						" ) " +
						" LEFT JOIN curso.curso_conceito conceito ON ( " +
						"	conceito.id_curso = cursoPpg.id_curso " +
						"	AND conceito.id_curso = conceitoAno.id_curso " +
						"	AND conceito.an_base = conceitoAno.an_base " +
						" ) " +
						
						" WHERE cursoPpg.id_programa = :idPrograma " +
						" AND tipoSituacao.id_tp_situacao_curso_programa <> :desativado " +
						" AND situacao.dh_situacao_curso = (select max(situacao2.dh_situacao_curso) " + 
						"                                     from ppg_gestao.curso_situacao situacao2 " + 
						"                                    where situacao2.id_curso = situacao.id_curso " + 
						"                                      and situacao2.dh_situacao_curso <= TO_DATE('31/12/' || :ano, 'DD/MM/YYYY'))" + 
						" ORDER BY situacao.dt_situacao_curso DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("desativado", TipoSituacao.DESATIVADO);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		for(int i = 0; i < lista.size(); i++){
			Curso curso = new Curso();
			curso.setModalidade(new ProgramaModalidade());
			curso.setSituacaoCurso(new SituacaoCurso());
			curso.getSituacaoCurso().setTipoSituacao(new TipoSituacao());
			curso.setAreaConcentracaoProgramaCurso(new ArrayList<AreaConcentracaoProgramaCurso>());
			
			AreaConcentracaoProgramaCurso area = new AreaConcentracaoProgramaCurso();
			area.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			curso.setId(((BigDecimal)obj[j++]).longValue());
			curso.setNome((String)obj[j++]);
			curso.setCodigo((String)obj[j++]);
			curso.setCreditosDisciplinas(((BigDecimal)obj[j++]).longValue());
			curso.setCreditosTrabConclusao(((BigDecimal)obj[j++]).longValue());
			curso.setCreditosOutros(((BigDecimal)obj[j++]).longValue());
			curso.setEquivalenciaCreditoCargaHoraria(((BigDecimal)obj[j++]).longValue());
			curso.setInicioFuncionamento((Date)obj[j++]);
			curso.setDataRecomendacao((Date)obj[j++]);
			curso.getModalidade().setId(((BigDecimal)obj[j++]).longValue());
			curso.getModalidade().setNome((String)obj[j++]);
			curso.getSituacaoCurso().setId(((BigDecimal)obj[j++]).longValue());
			curso.getSituacaoCurso().setDataAlteracaoSituacao((Date)obj[j++]);
			curso.getSituacaoCurso().getTipoSituacao().setId(((BigDecimal)obj[j++]).longValue());
			curso.getSituacaoCurso().getTipoSituacao().setDenominacao((String)obj[j++]);
			curso.getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
			curso.getGrauAcademico().setNome((String)obj[j++]);
			
			curso.setCsConceito(parseString(obj[j++]));
			curso.setOrigemConceito((String)obj[j++]);
			
			area.setId(((BigDecimal)obj[j++]).longValue());
			area.getAreaConcentracaoPrograma().setId(((BigDecimal)obj[j++]).longValue());
			area.getAreaConcentracaoPrograma().setNome((String)obj[j++]);
			
			if(!cursos.contains(curso))
				cursos.add(curso);
			
			curso = cursos.get(cursos.indexOf(curso));
			
			if(!ValidatorUtil.isEmpty(area) && !curso.getAreaConcentracaoProgramaCurso().contains(area))
				curso.getAreaConcentracaoProgramaCurso().add(area);
		}
		
		return cursos;
	}
	
}
