package br.gov.capes.corporativo.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.PerfilPessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;

/**
 * DAO responsável pelas consultas sobre {@link PerfilPessoaFisica}
 * @author Jusabe Samuel
 */
public class PerfilPessoaFisicaDao extends GenericDao{

	/**
	 * Retorna a {@link PerfilPessoaFisica} referente a foto da pessoa 
	 * @param idPessoa
	 * @return
	 */
	public PerfilPessoaFisica findFotoByPessoa(long idPessoa){
		
		String sql = 	" SELECT dc.id_pessoa_documento, dc.id_pessoa, dc.id_documento, dc.in_excluido " +
						" FROM corporativo.documento_pessoa dc " +
						" JOIN doc.documento documento ON documento.id_documento = dc.id_documento " +
						" WHERE dc.in_excluido = :naoExcluido " +
						" AND dc.id_pessoa = :idPessoa " +
						" AND documento.id_tipo_documento = :idTipoDocumento "+
						" AND dc.dh_ultima_alteracao = " + 
						" (" + 
						"    SELECT MAX(dh_ultima_alteracao)" + 
						"    FROM corporativo.documento_pessoa" + 
						"    WHERE id_pessoa = :idPessoa " + 
						" )";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("naoExcluido", 'N');
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoDocumento", TipoDocumento.FOTO_IDENTIFICACAO_PESSOA);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			PerfilPessoaFisica perfil = new PerfilPessoaFisica();
			perfil.setId(parseLong(obj[i++]));
			perfil.setPessoaFisica(new PessoaFisica(parseLong(obj[i++])));
			perfil.setIdArquivo(parseLong(obj[i++]));
			perfil.setInativo(parseCharacter(obj[i++]));
			
			return perfil;
			
		}
		
		return null;
	}
	
}
