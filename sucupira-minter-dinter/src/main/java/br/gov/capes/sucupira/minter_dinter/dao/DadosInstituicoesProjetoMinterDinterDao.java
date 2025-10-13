package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPrincipalFinalidade;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Consultas relacionadas à tela dos dados das instituições no cadastro do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
public class DadosInstituicoesProjetoMinterDinterDao extends GenericDao {

	private InstituicaoEnsino findInstituicaoEnsinoByProjeto(Long idProjeto, boolean promotora){
		
		String sql = "	SELECT ies.ID_INSTITUICAO_ENSINO," +
					 "		 ies.SG_INSTITUICAO_ENSINO, " +
					 "		 pessoaIes.NM_PESSOA," +
					 "		 paisIes.ID_PAIS as idPaisIes," +
					 "		 paisIes.NM_PAIS as nmPaisIes, " +
					 "		 endereco.ID_ENDERECO_FISICO," +
					 "		 endereco.DS_LOGRADOURO," +
					 "		 endereco.DS_COMPLEMENTO," +
					 "		 endereco.NM_BAIRRO," +
					 "		 endereco.DS_NUMERO_ENDERECO," +
					 "		 endereco.NR_CEP," +
					 "		 municipio.ID_MUNICIPIO," +
					 "		 municipio.NM_MUNICIPIO," +
					 "		 uf.ID_UF," +
					 "		 uf.NM_UF," +
					 "		 uf.SG_UF," +
					 "		 pais.ID_PAIS," +
					 "		 pais.NM_PAIS," +
					 "		 telefone.ID_TELEFONE," +
					 "		 telefone.CD_AREA," +
					 "		 telefone.NR_TELEFONE," +
					 "		 telefone.DS_RAMAL," +
					 "		 url.ID_ENDERECO_URL," +
					 "		 url.DS_URL," +
					 "		 email.ID_CORREIO_ELETRONICO," +
					 "		 email.DS_CORREIO_ELETRONICO" +
					 "	FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ";
		
		if (promotora)
			sql += "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA";	 
		else
			sql += "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA";	
			
		sql += 	"		JOIN CORPORATIVO.PESSOA pessoaIes ON ies.ID_INSTITUICAO_ENSINO = pessoaIes.ID_PESSOA " +
				"		JOIN CORPORATIVO.PAIS paisIes ON paisIes.ID_PAIS = pessoaIes.ID_PAIS "+
				"		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endereco ON endereco.ID_PESSOA = pessoaIes.ID_PESSOA" +
				 "			AND endereco.ID_FINALIDADE_ENDERECO = :finalidadeContato" +
				 "			AND endereco.IN_PRINCIPAL_FINALIDADE = :principal" +
				 "		LEFT JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endereco.ID_MUNICIPIO" +
				 "		LEFT JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF" +
				 "		LEFT JOIN CORPORATIVO.PAIS pais ON pais.ID_PAIS = endereco.ID_PAIS" +
				 "		LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoaIes.ID_PESSOA" +
				 "			AND telefone.ID_FINALIDADE_ENDERECO = :finalidadeContato" +
				 "			AND telefone.IN_PRINCIPAL_FINALIDADE = :principal" +
				 "		LEFT JOIN CORPORATIVO.ENDERECO_URL url ON url.ID_PESSOA = pessoaIes.ID_PESSOA" +
				 "			AND url.ID_FINALIDADE_ENDERECO = :finalidadeContato" +
				 "			AND url.IN_PRINCIPAL_FINALIDADE = :principal" +
				 "		LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoaIes.ID_PESSOA" +
				 "			AND email.ID_FINALIDADE_ENDERECO = :finalidadeContato" +
				 "			AND email.IN_PRINCIPAL_FINALIDADE = :principal" +
				 "	WHERE projeto.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
				 "	ORDER BY endereco.ID_ENDERECO_FISICO DESC, " +
				 "			 telefone.ID_TELEFONE DESC, " +
				 "			 url.ID_ENDERECO_URL DESC, " +
				 "			 email.ID_CORREIO_ELETRONICO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("finalidadeContato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("principal", EPrincipalFinalidade.SIM.getCodigo());
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(parseLong(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			ies.setPais(new Pais(parseLong(obj[i++])));
			ies.getPais().setNmPais(parseString(obj[i++]));
			ies.setEnderecoFisico(new EnderecoFisico());
			ies.getEnderecoFisico().setId(parseLong(obj[i++]));
			ies.getEnderecoFisico().setDsLogradouro(parseString(obj[i++]));
			ies.getEnderecoFisico().setDsComplemento(parseString(obj[i++]));
			ies.getEnderecoFisico().setNmBairro(parseString(obj[i++]));
			ies.getEnderecoFisico().setDsNumeroEndereco(parseString(obj[i++]));
			ies.getEnderecoFisico().setNrCep(parseString(obj[i++]));
			ies.getEnderecoFisico().setMunicipio(new Municipio(parseLong(obj[i++])));
			ies.getEnderecoFisico().getMunicipio().setNmMunicipio(parseString(obj[i++]));
			ies.getEnderecoFisico().getMunicipio().setUf(new Uf());
			ies.getEnderecoFisico().getMunicipio().getUf().setId(parseLong(obj[i++]));
			ies.getEnderecoFisico().getMunicipio().getUf().setNmUf(parseString(obj[i++]));
			ies.getEnderecoFisico().getMunicipio().getUf().setSgUf(parseString(obj[i++]));
			ies.getEnderecoFisico().setPais(new Pais(parseLong(obj[i++])));
			ies.getEnderecoFisico().getPais().setNmPais(parseString(obj[i++]));
			ies.setTelefone(new Telefone());
			ies.getTelefone().setId(parseLong(obj[i++]));
			ies.getTelefone().setCdArea(parseString(obj[i++]));
			ies.getTelefone().setNrTelefone(parseString(obj[i++]));
			ies.getTelefone().setDsRamal(parseString(obj[i++]));
			ies.setEnderecoUrl(new EnderecoURL());
			ies.getEnderecoUrl().setId(parseLong(obj[i++]));
			ies.getEnderecoUrl().setDsUrl(parseString(obj[i++]));
			ies.setCorreioEletronico(new CorreioEletronico());
			ies.getCorreioEletronico().setId(parseLong(obj[i++]));
			ies.getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			
			return ies;
		}
		
		return new InstituicaoEnsino();
	}
	
	public InstituicaoEnsino findInstituicaoPromotoraByProjeto(Long idProjeto) {
		return findInstituicaoEnsinoByProjeto(idProjeto, true);
	}
	
	public InstituicaoEnsino findInstituicaoReceptoraByProjeto(Long idProjeto) {
		return findInstituicaoEnsinoByProjeto(idProjeto, false);
	}
	
}
