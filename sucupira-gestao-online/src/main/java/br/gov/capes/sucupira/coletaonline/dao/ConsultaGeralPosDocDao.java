package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class ConsultaGeralPosDocDao extends ConsultaGeralDao {
	
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<PosDoc>>> findPosDocConsultaGeral(Long idIes, Long idProg, Date inicio, Date fim,  String nome, ControladorLimiteConsulta limite) throws SQLException, IOException{
		
		boolean whereIes = idIes != null && idIes > 0;
		boolean wherePrograma = idProg!= null && idProg > 0;
		boolean whereInicio = inicio != null;
		boolean whereFim = fim != null;
		boolean whereNome = !isEmpty(nome);
		
		String select = " SELECT distinct posdoc.ID_POS_DOC, prog.ID_PROGRAMA, pessoaIes.ID_PESSOA as idpessoaIes, pessoa.NM_PESSOA as nmPosDoc, " +
						" pessoaIes.NM_PESSOA as nmPessoaIes, ies.SG_INSTITUICAO_ENSINO, prog.NM_PROGRAMA, prog.CD_PROGRAMA_PPG ";
		
		String sql = " FROM PPG_ONLINE.POS_DOC posdoc" + 
					 " JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posdoc.ID_POS_DOC " + 
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relPessoa ON relPessoa.ID_RELACIONAMENTO = posdoc.ID_RELACIONAMENTO" + 
					 " JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = relPessoa.ID_SUB_PAPEL" + 
					 " JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = papel.ID_PESSOA" + 
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = posdoc.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
					 " JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = progIes.ID_INSTITUICAO_ENSINO" +
					 " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 " JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = progIes.ID_PROGRAMA " +
					 " WHERE 1=1 ";
		
		if (whereIes)
			sql +=	 " AND pessoaIes.ID_PESSOA = :idIes ";
		
		if (wherePrograma)
			sql +=	 " AND prog.ID_PROGRAMA = :idPrograma ";
		
		if(whereNome) 
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa.NM_PESSOA", ":nome") + " ";
		
		if (whereInicio)
			sql +=	 " AND TRUNC(vinculo.dh_inicio) >= :dataInicio ";
		
		if (whereFim)
			sql +=	 " AND TRUNC(vinculo.dh_fim) >= :dataFim ";
		
		sql += " ORDER BY pessoaIes.nm_pessoa, prog.NM_PROGRAMA, pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if (wherePrograma)
			q.setParameter("idPrograma", idProg);
		
		if (whereInicio)
			q.setParameter("dataInicio", inicio);
		
		if (whereFim)
			q.setParameter("dataFim", fim);
		
		if (whereNome)
			q.setParameter("nome", "%"+nome+"%");
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(distinct posdoc.ID_POS_DOC) " + sql);
			
			if (whereIes)
				count.setParameter("idIes", idIes);
			
			if (wherePrograma)
				count.setParameter("idPrograma", idProg);
			
			if (whereInicio)
				count.setParameter("dataInicio", inicio);
			
			if (whereFim)
				count.setParameter("dataFim", fim);
			
			if (whereNome)
				count.setParameter("nome", nome);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<PosDoc>>> mapaResultado = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<PosDoc>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Long idPosDoc = parseLong(obj[i++]);
			Long idPrograma = parseLong(obj[i++]);
			Long idInstituicao = parseLong(obj[i++]);
			String nomePosDoc = parseString(obj[i++]);
			String nomeIes = parseString(obj[i++]);
			String siglaIes = parseString(obj[i++]);
			String nomePrograma = parseString(obj[i++]);
			String codigoPrograma = parseString(obj[i++]);
			
			PosDoc posDoc = new PosDoc();
			posDoc.setId(idPosDoc);
			posDoc.getPessoa().setNmPessoa(nomePosDoc);
			posDoc.getProgramaInstituicaoEnsino().getPrograma().setNome(nomePrograma);
			posDoc.getProgramaInstituicaoEnsino().getPrograma().setCodigo(codigoPrograma);
			posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(nomeIes);
			posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(siglaIes);
			
			if (!mapaResultado.containsKey(idInstituicao))
				mapaResultado.put(idInstituicao, new LinkedHashMap<Long, ArrayList<PosDoc>>());
			
			if (!mapaResultado.get(idInstituicao).containsKey(idPrograma))
				mapaResultado.get(idInstituicao).put(idPrograma, new ArrayList<PosDoc>());
			
			mapaResultado.get(idInstituicao).get(idPrograma).add(posDoc);
			
		}
		
		return mapaResultado;
	}

	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
