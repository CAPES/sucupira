package br.gov.capes.sucupira.lattes.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.lattes.dominio.CurriculoErroAtualizacao;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class CurriculoErroAtualizacaoDao extends GenericDao {

	public List<CurriculoErroAtualizacao> getErrosAgrupados(PaginacaoListagem paginacao, List<String> listaMotivos){
		
		String select = " SELECT cea.ID_PESSOA, pe.NM_PESSOA, MIN(cea.DH_ERRO),COUNT(cea.ID_CURRICULO_ERRO_ATUALIZACAO) ";
		
		String from = 	" FROM PPG_INTEGRACAO_LATTES.CURRICULO_ERRO_ATUALIZACAO cea " + 
						" JOIN CORPORATIVO.PESSOA pe ON pe.ID_PESSOA = cea.ID_PESSOA ";
		
		String where =	" WHERE 1=1 ";
		
		if (ValidatorUtil.isNotEmpty(listaMotivos))
			where += " AND " + SQLUtil.gerarStringInAsString("cea.MOTIVO_ERRO", listaMotivos);
		
		String group =	" GROUP BY cea.ID_PESSOA, pe.NM_PESSOA " +
						" ORDER BY COUNT(cea.ID_CURRICULO_ERRO_ATUALIZACAO) DESC ";
		
		Query q = getEntityManager().createNativeQuery(select + from + where + group);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT cea.ID_PESSOA) " + from + where);
						
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<CurriculoErroAtualizacao> errosAtualizacao = new ArrayList<>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			CurriculoErroAtualizacao c = new CurriculoErroAtualizacao();
			c.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			c.getPessoa().setNmPessoa(parseString(obj[i++]));
			c.setDataErro(parseDate(obj[i++]));
			c.setQuantidade(parseInteger(obj[i++]));
			
			errosAtualizacao.add(c);
			
		}
		
		return errosAtualizacao;		
	}
	
	public Map<Long, Long> getTotalErrosPorPessoas(){
		
		String select = " SELECT cea.ID_PESSOA, COUNT(cea.ID_CURRICULO_ERRO_ATUALIZACAO) ";
		
		String from = 	" FROM PPG_INTEGRACAO_LATTES.CURRICULO_ERRO_ATUALIZACAO cea ";
		
		String group =	" GROUP BY cea.ID_PESSOA ";
		
		Query q = getEntityManager().createNativeQuery(select + from + group);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Long> mapa = new HashMap<>();
		
		
		for (Object[] obj : lista) {
			
			mapa.put(parseLong(obj[0]), parseLong(obj[1]));
			
		}
		
		return mapa;
	}
	
	public List<PessoaConsultaLattes> findPessoasByAllErros(){
		
		String sql = " SELECT cea.ID_PESSOA, pe.NM_PESSOA, ir.ID_TIPO_IDENTIFICADOR, ir.DS_IDENTIFICADOR_REGISTRADO " + 
					 " FROM PPG_INTEGRACAO_LATTES.CURRICULO_ERRO_ATUALIZACAO cea " + 
					 " JOIN CORPORATIVO.PESSOA pe ON pe.ID_PESSOA = cea.ID_PESSOA " + 
					 " LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pe.ID_PESSOA " + 
					 " WHERE ir.ID_TIPO_IDENTIFICADOR IN (:idTipoLattes, :idTipoCPF, :idTipoPassaporte) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipoLattes", TipoIdentificadorRegistrado.LATTES);
		q.setParameter("idTipoCPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idTipoPassaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		
		List<Object[]> lista = q.getResultList();
		
		Map<Long, PessoaConsultaLattes> pessoas = new HashMap<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			Long id = parseLong(obj[i++]);
			String nome = parseString(obj[i++]);
			Long tipo = parseLong(obj[i++]);
			String documento = parseString(obj[i++]);
			
			if (!pessoas.containsKey(id)) { 
				pessoas.put(id, new PessoaConsultaLattes());
				pessoas.get(id).setId(id);
				pessoas.get(id).setNome(nome);
			}			
			
			if (tipo == TipoIdentificadorRegistrado.LATTES)
				pessoas.get(id).setLattes(documento);
			else if (tipo == TipoIdentificadorRegistrado.CPF)
				pessoas.get(id).setCpf(documento);
			else if (tipo == TipoIdentificadorRegistrado.PASSAPORTE)
				pessoas.get(id).setPassaporte(documento);
						
		}
		
		List<PessoaConsultaLattes> resultado = new ArrayList<PessoaConsultaLattes>();
		
		for (Long id : pessoas.keySet())
			resultado.add(pessoas.get(id));
		
		return resultado;
	}
	
}
