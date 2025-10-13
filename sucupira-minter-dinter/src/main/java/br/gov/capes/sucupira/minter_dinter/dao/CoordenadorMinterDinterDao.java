package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoCargoCoordenador;

public class CoordenadorMinterDinterDao extends GenericDao {

	public CoordenadorMinterDinter findCoordenadorPromotoraByProjeto(long idProjeto){
		return findByProjetoInstituicao(idProjeto, true);
	}
	
	public CoordenadorMinterDinter findCoordenadorReceptoraByProjeto(long idProjeto){
		return findByProjetoInstituicao(idProjeto, false);
	}
	
	private CoordenadorMinterDinter findByProjetoInstituicao(long idProjeto, boolean isCoordenadorPromotora){
		
		String sql = " SELECT coordenador.ID_COORDENADOR_MINTER_DINTER," +
					 "		  coordenador.ID_TIPO_CARGO_COORDENADOR," +
					 "		  coordenador.IN_COORDENADOR_PROMOTORA," +
					 "		  pessoa.ID_PESSOA as idPessoa," +
					 "		  pessoa.NM_PESSOA as nmPessoa," +
					 "		  ir.ID_IDENTIFICADOR_REGISTRADO as idIdentificador," +
					 "		  ir.DS_IDENTIFICADOR_REGISTRADO as nrIdentificador," +
					 "		  ir.ID_TIPO_IDENTIFICADOR as tpIdentificador," +
					 "		  pessoaPre.ID_PESSOA as idPessoaPre," +
					 "		  pessoaPre.NM_PESSOA as nmPessoaPre," +
					 "		  irPre.ID_IDENTIFICADOR_REGISTRADO as idIdentificadorPre," +
					 "		  irPre.DS_IDENTIFICADOR_REGISTRADO as nrIdentificadorPre," +
					 "		  irPre.ID_TIPO_IDENTIFICADOR as tpIdentificadorPre" +
					 " FROM PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordenador" +
					 "	LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_pessoa = coordenador.ID_PESSOA" +
					 "	LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir on ir.ID_PESSOA = pessoa.ID_PESSOA" +
					 "		AND ir.ID_TIPO_IDENTIFICADOR IN (:cpf,:passaporte)" +
					 "	LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPre ON pessoaPre.ID_PESSOA = coordenador.ID_PESSOA_FISICA_PRE" +
					 "	LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre ON irPre.ID_PESSOA = pessoaPre.ID_PESSOA" +
					 " WHERE coordenador.ID_PROPOSTA_MINTER_DINTER = :proposta " +
					 "	AND coordenador.IN_COORDENADOR_PROMOTORA = :coordPromotora ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("proposta", idProjeto);
		q.setParameter("coordPromotora", isCoordenadorPromotora);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			CoordenadorMinterDinter coordenador = new CoordenadorMinterDinter();
			coordenador.setId(parseLong(obj[i++]));
			coordenador.setTipoCargo(new TipoCargoCoordenador(parseLong(obj[i++])));
			coordenador.setCoordenadorPromotora(parseBoolean(obj[i++]));
			
			if (obj[i] != null){
				coordenador.setPessoa(new PessoaFisica(parseLong(obj[i++])));
				coordenador.getPessoa().setNmPessoa(parseString(obj[i++]));
				coordenador.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
				coordenador.getPessoa().getIdentificadorRegistrado().setId(parseLong(obj[i++]));
				coordenador.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
				coordenador.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			} else {
				i+=5;
				coordenador.setPessoaFisicaPre(new PessoaFisicaPre());
				coordenador.getPessoaFisicaPre().setId(parseLong(obj[i++]));
				coordenador.getPessoaFisicaPre().setNome(parseString(obj[i++]));
				coordenador.getPessoaFisicaPre().setIdentificador(new IdentificadorRegistradoPre());
				coordenador.getPessoaFisicaPre().getIdentificador().setId(parseLong(obj[i++]));
				coordenador.getPessoaFisicaPre().getIdentificador().setNumero(parseString(obj[i++]));
				coordenador.getPessoaFisicaPre().getIdentificador().setTipo(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			}
			
			return coordenador;
			
		}
		
		return null;
		
	}
	
}
