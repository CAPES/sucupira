package br.gov.capes.eleicao.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.eleicao.dominio.DadosRelatorioIndicacaoArea;

/**
 * 
 * DAO responsável pelas consultas usadas no Relatório de Indicação de Coordenador de Área 
 * @author Rafael Amorim
 *
 */
public class RelatorioIndicacaoAreaDao extends GenericDao {
	
	public List<DadosRelatorioIndicacaoArea> findByEventoAreaDocumentoElegivel(long idEvento, Long idArea, String documento){
		
		String sql = " SELECT indicacao.ID_INDICACAO, pessoaElegivel.NM_PESSOA as nmElegivel, pessoaElegivel.DS_IDENTIFICADOR_REGISTRADO as cpfElegivel, " +
					 " programa.NM_PROGRAMA as progElegivel, programa.CD_PROGRAMA_PPG as cdProgElegivel, pessoaIesEleg.NM_PESSOA as iesElegivel, " +
					 " pessoaEleitor.NM_PESSOA as nmEleitor, pessoaEleitor.DS_IDENTIFICADOR_REGISTRADO as cpfEleitor, " + 
					 " progEleitor.NM_PROGRAMA as progEleitor, progEleitor.CD_PROGRAMA_PPG as cdProgEleitor, pessoaSociedade.NM_PESSOA as nmSociedade, " +
					 " pessoaIesEleitor.NM_PESSOA as iesEleitor, " +
					 " (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) as conceito, modalProgEleitor.NM_PROGRAMA_MODALIDADE, " +
					 " area.nm_area_avaliacao, categoria.nm_categoria_docente, " +
					 " CASE WHEN coord.id_pessoa IS NOT NULL " + 
					 "    THEN 1 " + 
					 "    ELSE 0 " + 
					 " END AS IS_COORDENADOR, " + 
					 " CASE WHEN proReitor.id_pessoa IS NOT NULL " + 
					 "    THEN 1 " + 
					 "    ELSE 0 " + 
					 " END AS IS_PRO_REITOR, " + 
					 " pf.tp_genero, " + 
					 " email.ds_correio_eletronico, " + 
					 " municipio.nm_municipio , " + 
					 " uf.nm_uf, " + 
					 " regiao.nm_regiao " +
					 
					 " FROM PPG_ELEICAO.INDICACAO indicacao " +
					 " JOIN corporativo.area_avaliacao area ON indicacao.id_area_avaliacao = area.id_area_avaliacao " +
					 " JOIN PPG_ELEICAO.PESSOA_ELEGIVEL pessEleg ON indicacao.ID_PESSOA_ELEGIVEL = pessEleg.ID_PESSOA_ELEGIVEL " +
					 " JOIN CORPORATIVO.PESSOA pessoaElegivel ON pessEleg.ID_PESSOA_FISICA = pessoaElegivel.ID_PESSOA " +
					 " JOIN PPG_ONLINE.DOCENTE docente ON  indicacao.ID_DOCENTE_ELEGIVEL = docente.ID_DOCENTE " +
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON docente.ID_PROGRAMA_INSTITUICAO_ENSINO = progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					 " JOIN CORPORATIVO.PESSOA pessoaIesEleg ON progIes.ID_INSTITUICAO_ENSINO = pessoaIesEleg.ID_PESSOA " +
					 " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON progIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 " JOIN PPG_ELEICAO.PESSOA_ELEITOR pessEleit ON indicacao.ID_PESSOA_ELEITOR = pessEleit.ID_PESSOA_ELEITOR " +
					 " JOIN CORPORATIVO.PESSOA pessoaEleitor ON pessEleit.ID_PESSOA_FISICA = pessoaEleitor.ID_PESSOA " +
					 " JOIN ppg_online.docente_categoria dc ON dc.id_docente = docente.id_docente " +
					 " JOIN ppg_online.categoria_docente categoria ON dc.id_categoria_docente = categoria.id_categoria_docente " +
					 " LEFT JOIN PPG_GESTAO.PROGRAMA_PPG progEleitor ON progEleitor.ID_PROGRAMA = indicacao.ID_PROGRAMA " +
					 " LEFT JOIN PPG_GESTAO.programa_modalidade modalProgEleitor ON progEleitor.ID_PROGRAMA_MODALIDADE = modalProgEleitor.ID_PROGRAMA_MODALIDADE " +
					 " LEFT JOIN CORPORATIVO.PAPEL_PESSOA papelRep ON (pessoaEleitor.ID_PESSOA = papelRep.ID_PESSOA AND papelRep.ID_TIPO_PAPEL = :tipoPapelRepresentante) " +
					 " LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relSoc ON relSoc.ID_SUB_PAPEL = papelRep.ID_PAPEL_PESSOA " +
					 " LEFT JOIN CORPORATIVO.PAPEL_PESSOA papelSoc ON (relSoc.ID_SUPER_PAPEL = papelSoc.ID_PAPEL_PESSOA AND papelSoc.ID_TIPO_PAPEL = :tipoPapelSociedade) " +
					 " LEFT JOIN CORPORATIVO.PESSOA pessoaSociedade ON papelSoc.ID_PESSOA = pessoaSociedade.ID_PESSOA " +
					 " LEFT JOIN CORPORATIVO.PAPEL_PESSOA papelCoord ON (papelCoord.ID_PESSOA = pessoaEleitor.ID_PESSOA AND papelCoord.ID_TIPO_PAPEL IN (:tipoPapelCoordenadorPrograma, :tipoPapelCoordenadorLocal)) " +
					 " LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relCoord ON papelCoord.ID_PAPEL_PESSOA = relCoord.ID_SUB_PAPEL " +
					 " LEFT JOIN CORPORATIVO.PAPEL_PESSOA papelIesEleitor ON relCoord.ID_SUPER_PAPEL = papelIesEleitor.ID_PAPEL_PESSOA " +
					 " LEFT JOIN CORPORATIVO.PESSOA pessoaIesEleitor ON papelIesEleitor.ID_PESSOA = pessoaIesEleitor.ID_PESSOA " +
					 " LEFT JOIN   " + 
					 " (SELECT DISTINCT papelCoordenador.id_pessoa  " + 
					 "    FROM corporativo.relacionamento_programa_ies coordenador   " + 
					 "    JOIN corporativo.relacionamento_pessoa relCoordenador   " + 
					 "    ON relCoordenador.id_relacionamento = coordenador.id_relacionamento  " + 
					 "    JOIN corporativo.papel_pessoa papelCoordenador   " + 
					 "    ON papelCoordenador.id_papel_pessoa = relCoordenador.id_sub_papel  " + 
					 "    WHERE papelCoordenador.id_tipo_papel = :tipoPapelCoordenadorPrograma  " + 
					 "    AND ((coordenador.dt_fim_vigencia IS NULL OR coordenador.dt_fim_vigencia >= :dataAtual ))   " + 
					 " ) coord ON coord.id_pessoa = pessoaelegivel.id_pessoa  " + 
					 " LEFT JOIN   " + 
					 " (SELECT DISTINCT papelProReitor.id_pessoa  " + 
					 "    FROM corporativo.relacionamento_ocorrencia relOcorrencia   " + 
					 "    JOIN corporativo.relacionamento_pessoa relProReitor   " + 
					 "    ON relProReitor.id_relacionamento = relOcorrencia.id_relacionamento  " + 
					 "    JOIN corporativo.papel_pessoa papelProReitor  " + 
					 "    ON papelProReitor.id_papel_pessoa = relProReitor.id_sub_papel  " + 
					 "    WHERE papelProReitor.id_tipo_papel = :tipoPapelProReitor  " + 
					 "    AND (relOcorrencia.dt_fim_relacionamento IS NULL   " + 
					 "    OR relOcorrencia.dt_fim_relacionamento >= :dataAtual)  " + 
					 " ) proReitor ON proReitor.id_pessoa = pessoaelegivel.id_pessoa  " + 
					 " LEFT JOIN corporativo.ENDERECO_FISICO endereco ON endereco.ID_ENDERECO_FISICO = progies.id_ENDERECO_FISICO   " + 
					 " LEFT JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio   " + 
					 " LEFT JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf   " + 
					 " LEFT JOIN corporativo.regiao regiao ON regiao.id_regiao = uf.id_regiao  " + 
					 " LEFT JOIN corporativo.pessoa_fisica                 pf ON pf.id_pessoa_fisica = pessoaelegivel.id_pessoa " + 
					 " LEFT JOIN corporativo.correio_eletronico            email ON email.id_pessoa =  pessoaelegivel.id_pessoa " + 
					 " AND email.in_principal_finalidade = :principal  " + 
					 " AND email.id_finalidade_endereco = :contato" +
					 
					 " WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento " +
					 " AND (dc.dt_fim IS NULL OR dc.dt_fim >= :dataAtual) ";
		
		if (!ValidatorUtil.isEmpty(idArea))
			sql += " AND indicacao.ID_AREA_AVALIACAO = :idArea ";
		
		if (!ValidatorUtil.isEmpty(documento))
			sql += " AND pessoaElegivel.DS_IDENTIFICADOR_REGISTRADO = :identificador ";
					 
		sql += " ORDER BY progelegivel, cdprogelegivel, nmeleitor ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoPapelRepresentante", TipoPapelPessoa.DIRIGENTE_SOCIEDADE_CIENTIFICA);
		q.setParameter("tipoPapelSociedade", TipoPapelPessoa.SOCIEDADE_CIENTIFICA);
		q.setParameter("tipoPapelCoordenadorPrograma", TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		q.setParameter("tipoPapelCoordenadorLocal", TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);
		q.setParameter("tipoPapelProReitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		q.setParameter("principal", new Character('S'));
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		
		if (!ValidatorUtil.isEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (!ValidatorUtil.isEmpty(documento))
			q.setParameter("identificador", documento);
		
		List<Object[]> lista = q.getResultList();
		List<DadosRelatorioIndicacaoArea> dados = new ArrayList<>();
		List<Long> idsIndicacoes = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			long id = parseLong(obj[i++]);
			
			if (!idsIndicacoes.contains(id)){
				DadosRelatorioIndicacaoArea d = new DadosRelatorioIndicacaoArea();
				d.setNomePessoa(parseString(obj[i++]));
				d.setIdentificador(parseString(obj[i++]));
				d.setNomePrograma(parseString(obj[i++]));
				d.setCodigoPrograma(parseString(obj[i++]));
				d.setNomeIes(parseString(obj[i++]));
				d.setNomePessoaEleitor(parseString(obj[i++]));
				d.setIdentificadorEleitor(parseString(obj[i++]));
				d.setNomeProgramaEleitor(parseString(obj[i++]));
				d.setCodigoProgramaEleitor(parseString(obj[i++]));
				if (ValidatorUtil.isEmpty(d.getNomeProgramaEleitor()) || ValidatorUtil.isEmpty(d.getCodigoProgramaEleitor())){
					d.setSociedade(parseString(obj[i++]));
					i++;
				} else {
					i++;
					d.setNomeIesEleitor(parseString(obj[i++]));
				}
				d.setNota(parseString(obj[i++]));
				d.setModalidade(parseString(obj[i++]));
				d.setArea(parseString(obj[i++]));
				d.setCategoriaDocente(parseString(obj[i++]));
				d.setCoordPpg(parseBoolean(obj[i++]));
				d.setProReitor(parseBoolean(obj[i++]));
				d.setSexo(parseString(obj[i++]));
				d.setEmail(parseString(obj[i++]));
				d.setMunicipio(parseString(obj[i++]));
				d.setEstado(parseString(obj[i++]));
				d.setRegiao(parseString(obj[i++]));
				
				idsIndicacoes.add(id);
				dados.add(d);
			}
		}
		
		return dados;
	}
	
	public Map<String, List<GrauAcademico>> findGrausByProgramas(List<String> cdsProgramas){
		
		String sql = " SELECT distinct programa.cd_programa_ppg, curso.id_grau_academico " +
					 " FROM curso.curso_ppg curso " +
					 " JOIN ppg_gestao.programa_ppg programa ON curso.id_programa = programa.id_programa " +
					 " JOIN corporativo.grau_academico grau ON curso.id_grau_academico = grau.id_grau_academico " +
					 " WHERE " + SQLUtil.gerarStringInAsString("programa.cd_programa_ppg", cdsProgramas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<String, List<GrauAcademico>> mapa = new HashMap<>();
		
		for (Object[] obj :lista){
			
			int i = 0;
			String cdProg = parseString(obj[i++]);
			GrauAcademico g = new GrauAcademico(parseLong(obj[i++]));
			
			
			if (!mapa.containsKey(cdProg))
				mapa.put(cdProg, new ArrayList<GrauAcademico>());
			
			mapa.get(cdProg).add(g);
			
		}
		
		return mapa;
	}
	
	public List<DadosRelatorioIndicacaoArea> findByEventoArea(long idEvento, Long idArea){
		String sql = "SELECT DISTINCT docente.id_docente, categoria.nm_categoria_docente, " +
				"pessoa.ds_identificador_registrado, pessoa.nm_pessoa,  " +
				"programa.cd_programa_ppg, programa.nm_programa, " +
				"pessoaIes.nm_pessoa AS nomeIes, indicacao.ID_INDICACAO " +
				"FROM ppg_eleicao.indicacao indicacao " +
				"JOIN ppg_eleicao.evento_indicacao evento " +
				"	ON indicacao.id_evento_indicacao = evento.id_evento_indicacao " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON indicacao.id_area_avaliacao = area.id_area_avaliacao " +
				"JOIN ppg_eleicao.pessoa_elegivel elegivel " +
				"	ON indicacao.id_pessoa_elegivel = elegivel.id_pessoa_elegivel " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = elegivel.id_pessoa_fisica " +
				"JOIN ppg_online.docente docente " +
				"	ON indicacao.id_docente_elegivel = docente.id_docente " +
				"JOIN ppg_online.docente_categoria dc " +
				"	ON dc.id_docente = docente.id_docente " +
				"JOIN ppg_online.categoria_docente categoria " +
				"	ON dc.id_categoria_docente = categoria.id_categoria_docente " +
				"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
				"	ON programaIes.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON programa.id_programa = programaIes.id_programa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON pessoaIes.id_pessoa = programaIes.id_instituicao_ensino " +
				"WHERE evento.id_evento_indicacao = :idEvento " +
				"AND (dc.dt_fim IS NULL OR dc.dt_fim >= :dataAtual) ";
		
		if (!ValidatorUtil.isEmpty(idArea))
			sql += "AND area.id_area_avaliacao = :idArea ";
		
		sql += "ORDER BY pessoa.nm_pessoa, docente.id_docente";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		if (!ValidatorUtil.isEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<DadosRelatorioIndicacaoArea> dados = new ArrayList<DadosRelatorioIndicacaoArea>();
		List<Long> docentesAdicionados = new ArrayList<>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			DadosRelatorioIndicacaoArea dado = new DadosRelatorioIndicacaoArea();
			
			dado.setIdDocente(parseLong(obj[i++]));
			
			if (docentesAdicionados.contains(dado.getIdDocente())){
				for (DadosRelatorioIndicacaoArea d : dados){
					if (d.getIdDocente().equals(dado.getIdDocente()))
						d.setIndicacoes(d.getIndicacoes() + 1);
				}
			} else {
				docentesAdicionados.add(dado.getIdDocente());
				dado.setCategoriaDocente(parseString(obj[i++]));
				dado.setIdentificador(parseString(obj[i++]));
				dado.setNomePessoa(parseString(obj[i++]));
				dado.setCodigoPrograma(parseString(obj[i++]));
				dado.setNomePrograma(parseString(obj[i++]));
				dado.setNomeIes(parseString(obj[i++]));
				dado.setIndicacoes(1);
				dado.setIdEvento(idEvento);
				dado.setIdArea(idArea);
				
				dados.add(dado);
			}
		}
		
		return dados;
	}

}
