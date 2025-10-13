package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dominio.TokenAcessoFicha;

public class TokenAcessoFichaDao extends GenericDao{

	public List<TokenAcessoFicha> findGeral(String nomeCpfPessoa, Boolean ativo, Boolean utilizado, PaginacaoListagem paginacao){
		String sql = " SELECT token.ID_TOKEN_ACESSO_FICHA, " + 
					 "		  pf.ID_PESSOA_FISICA, " + 
					 "		  p.NM_PESSOA, " + 
					 "		  ir.DS_IDENTIFICADOR_REGISTRADO, " + 
					 "		  token.DH_CRIACAO, " + 
					 "		  token.IN_ATIVO, " + 
					 "		  token.IN_TOKEN_UTILIZADO " + 
					 " FROM PPG_AVALIACAO.TOKEN_ACESSO_FICHA token " + 
					 "	JOIN CORPORATIVO.PESSOA_FISICA pf ON pf.ID_PESSOA_FISICA = token.ID_PESSOA_FISICA " + 
					 "	JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pf.ID_PESSOA_FISICA " + 
					 "	JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = p.ID_PESSOA " + 
					 "		AND ir.ID_TIPO_IDENTIFICADOR = :tipoCpf " + 
					 " WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(nomeCpfPessoa)) {
			sql += "	AND ( "+SQLUtil.gerarLikeSemAcentos("p.NM_PESSOA", ":nomeCpf")
				+" OR "+SQLUtil.gerarLikeSemAcentos("ir.DS_IDENTIFICADOR_REGISTRADO", ":nomeCpf")+" ) "; 
		}
		
		if (ativo != null) {			
			sql += "	AND token.IN_ATIVO = :ativo "; 
		}
		
		if (utilizado != null) {			
			sql += "	AND token.IN_TOKEN_UTILIZADO = :utilizado ";
		}
	
		Query count = getEntityManager().createNativeQuery(" SELECT COUNT(*) FROM ("+sql+")");
		Query q = getEntityManager().createNativeQuery(sql);
		
		count.setParameter("tipoCpf", TipoIdentificadorRegistrado.CPF.getId());
		q.setParameter("tipoCpf", TipoIdentificadorRegistrado.CPF.getId());
		
		if (ValidatorUtil.isNotEmpty(nomeCpfPessoa)) {
			count.setParameter("nomeCpf", "%"+nomeCpfPessoa+"%");
			q.setParameter("nomeCpf", "%"+nomeCpfPessoa+"%");
		}
		
		if (ativo != null) {
			count.setParameter("ativo", ativo.booleanValue());
			q.setParameter("ativo", ativo.booleanValue());
		}
		
		if (utilizado != null) {
			count.setParameter("utilizado", utilizado.booleanValue());
			q.setParameter("utilizado", utilizado.booleanValue());
		}
		
		Integer total = ParserUtil.parseInteger(count.getSingleResult());
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);	
		}
		
		paginacao.setTotalRegistros(total);
		q.setMaxResults(paginacao.getMaxResult());
		q.setFirstResult(paginacao.getFirstResult());
		
		List<Object[]> list = q.getResultList();
		List<TokenAcessoFicha> result = new ArrayList<TokenAcessoFicha>();
		for (Object[] obj : list) {
			int i = 0;
			
			TokenAcessoFicha token = new TokenAcessoFicha();
			token.setId(ParserUtil.parseLong(obj[i++]));
			token.setPessoa(new PessoaFisica(ParserUtil.parseLong(obj[i++])));
			token.getPessoa().setNmPessoa(ParserUtil.parseString(obj[i++]));
			token.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			token.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(ParserUtil.parseString(obj[i++]));
			token.setDataCriacao(ParserUtil.parseDate(obj[i++]));
			token.setAtivo(ParserUtil.parseBoolean(obj[i++]));
			token.setUtilizado(ParserUtil.parseBoolean(obj[i++]));
			
			result.add(token);
		}
		
		return result;
	}
	
	public TokenAcessoFicha findAtivoByIdPessoa(long idPessoa) {
		String hql = " SELECT token " +
					 " FROM TokenAcessoFicha token " +
					 " WHERE token.pessoa.id = :idPessoa " +
					 "	AND token.ativo = :ativo";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("ativo", Boolean.TRUE);
		
		try {
			return (TokenAcessoFicha) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}

	public boolean existeTokenAtivo(long idPessoa) {
		String hql = " SELECT 1 " +
				 	 " FROM TokenAcessoFicha token " +
				 	 " WHERE token.pessoa.id = :idPessoa " +
				 	 "	AND token.ativo = :ativo";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("ativo", Boolean.TRUE);
		
		try {
			return ParserUtil.parseBoolean(q.getSingleResult());
		} catch (NoResultException e) {
			return false;
		}
	}
}
