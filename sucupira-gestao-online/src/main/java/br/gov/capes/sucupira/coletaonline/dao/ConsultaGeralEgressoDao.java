package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class ConsultaGeralEgressoDao extends ConsultaGeralDao {

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Egresso>>> findEgressosConsultaGeral(Long idIes, Long idProg, Integer ano,  String nome, Long nivel, ControladorLimiteConsulta limite) throws SQLException, IOException{
		
		boolean whereIes = idIes != null && idIes > 0;
		boolean wherePrograma = idProg!= null && idProg > 0;
		boolean whereAno = ano != null && ano > 0;
		boolean whereNome = !isEmpty(nome);
		boolean whereNivel = nivel != null && nivel > 0;
		
		String select = " SELECT egresso.ID_EGRESSO, ies.ID_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA as nomeIes, ies.SG_INSTITUICAO_ENSINO, prog.ID_PROGRAMA, " +
						" prog.NM_PROGRAMA, prog.CD_PROGRAMA_PPG, pessoaEg.NM_PESSOA as nomeEgresso, grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO, egresso.AN_EGRESSO ";
		
		String sql = " FROM PPG_ONLINE.EGRESSO egresso" + 
					 " JOIN PPG_ONLINE.DISCENTE discente ON egresso.ID_DISCENTE = discente.ID_DISCENTE" + 
					 " JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = discente.ID_GRAU_ACADEMICO" + 
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relEg ON relEg.ID_RELACIONAMENTO = egresso.ID_RELACIONAMENTO" + 
					 " JOIN CORPORATIVO.PAPEL_PESSOA papelEg ON relEg.ID_SUB_PAPEL = papelEg.ID_PAPEL_PESSOA" + 
					 " JOIN CORPORATIVO.PESSOA pessoaEg ON pessoaEg.ID_PESSOA = papelEg.ID_PESSOA" + 
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = egresso.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
					 " JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = progIes.ID_INSTITUICAO_ENSINO" + 
					 " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" + 
					 " JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = progIes.ID_PROGRAMA";
		
		if (whereIes)
			sql +=	 " AND pessoaIes.ID_PESSOA = :idIes ";
		
		if (wherePrograma)
			sql +=	 " AND prog.ID_PROGRAMA = :idPrograma ";
		
		if (whereNome) 
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoaEg.NM_PESSOA", ":nome") + " ";
		
		if (whereAno)
			sql += " AND " +  SQLUtil.gerarStringInMinMax(ano-Egresso.TOTAL_ANOS_ANTERIORES,ano,"egresso.AN_EGRESSO");
		
		if (whereNivel)
			sql += " AND grau.id_grau_academico = :idNivel ";
		
		sql += " ORDER BY pessoaIes.nm_pessoa, prog.NM_PROGRAMA, pessoaEg.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if (wherePrograma)
			q.setParameter("idPrograma", idProg);
		
		if (whereNivel)
			q.setParameter("idNivel", nivel);
		
		if (whereNome)
			q.setParameter("nome", "%"+nome+"%");
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(distinct egresso.ID_EGRESSO) " + sql);
			
			if (whereIes)
				count.setParameter("idIes", idIes);
			
			if (wherePrograma)
				count.setParameter("idPrograma", idProg);
			
			if (whereNivel)
				count.setParameter("idNivel", nivel);
			
			if (whereNome)
				count.setParameter("nome", nome);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Egresso>>> mapaResultado = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Egresso>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Long idEgresso = parseLong(obj[i++]);
			Long idInstituicao = parseLong(obj[i++]);
			String nomeInstituicao = parseString(obj[i++]);
			String sgIes = parseString(obj[i++]);
			Long idPrograma = parseLong(obj[i++]);
			String nomePrograma = parseString(obj[i++]);
			String codigoPrograma = parseString(obj[i++]);
			String nomeEgresso = parseString(obj[i++]);
			Long idGrau = parseLong(obj[i++]);
			String nomeGrau = parseString(obj[i++]);
			Integer anoEgresso = parseInteger(obj[i++]);
			
			Egresso e = new Egresso();
			e.setId(idEgresso);
			e.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(idIes);
			e.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(nomeInstituicao);
			e.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(sgIes);
			e.getProgramaInstituicaoEnsino().getPrograma().setId(idPrograma);
			e.getProgramaInstituicaoEnsino().getPrograma().setNome(nomePrograma);
			e.getProgramaInstituicaoEnsino().getPrograma().setCodigo(codigoPrograma);
			e.getPessoa().setNmPessoa(nomeEgresso);
			e.setDiscente(new Discente());
			e.getDiscente().setGrauAcademico(new GrauAcademico(idGrau));
			e.getDiscente().getGrauAcademico().setNome(nomeGrau);
			e.setAno(anoEgresso);
			
			if (!mapaResultado.containsKey(idInstituicao))
				mapaResultado.put(idInstituicao, new LinkedHashMap<Long, ArrayList<Egresso>>());
			
			if (!mapaResultado.get(idInstituicao).containsKey(idPrograma))
				mapaResultado.get(idInstituicao).put(idPrograma, new ArrayList<Egresso>());
			
			mapaResultado.get(idInstituicao).get(idPrograma).add(e);
			
		}
		
		return mapaResultado;
	}
	
}
