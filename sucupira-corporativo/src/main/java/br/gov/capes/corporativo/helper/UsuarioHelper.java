package br.gov.capes.corporativo.helper;

import java.util.List;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;

/**
 * Entidade para auxílio de operações de persistência do Usuário
 * 
 * @author Mário Melo
 *
 */
public class UsuarioHelper {
	
	/**
	 * Responsável por recuperar o usuário logado
	 * 
	 * @return
	 */
	private static <T> T getDao(Class<T> type){
		return BeanUtil.getBean(type);
	}
	
	/**
	 * Responsável por recuperar o papelPessoa do usuário logado
	 * 
	 * @return
	 */
	public static PapelPessoa getPapelPessoaUsuarioLogado(String login){
		return getDao(PapelPessoaDao.class).findPapelPessoaByDsIdentificadorRegistrado(login);
	}
	
	/**
	 * Responsável por recuperar o papelPessoa do usuário logado
	 * 
	 * @return
	 */
	public static PapelPessoa getPapelPessoaUsuarioLogadoTipo(String login, long tipo){
		return getDao(PapelPessoaDao.class).findPapelPessoaByDsIdentificadorRegistradoTipo(login, tipo);
	}
	
	/**
	 * Responsável por recuperar o ID do papel de um usuário de acordo com o idientificador
	 * registrado
	 * 
	 * @return
	 */
	public static long getIdPapelPessoaUsuarioLogado(String numeroIdentificador, List<Long> idsTipoPapel){
		return getDao(PapelPessoaDao.class).findIdPapelPessoaByDsIdentificadorRegistrado(numeroIdentificador, idsTipoPapel);
	}
	
	/**
	 * Responsável por recuperar a descrição do papel do usuário logado
	 * 
	 * @return
	 */
	public static String getDescricaoPapelPessoaUsuarioLogadoLogin(String login){
		return getDao(PapelPessoaDao.class).findDescricaoPapelPessoaByDsIdentificadorRegistrado(login);
	}
	
	/**
	 * Responsável por recuperar a descrição do papel de um usuário de acordo com o
	 * identificador registrado
	 * 
	 * @param numeroIdentificador
	 * @return
	 */
	public static String getDescricaoPapelPessoaUsuarioLogado(String numeroIdentificador){
		return getDao(PapelPessoaDao.class).findDescricaoPapelPessoaByDsIdentificadorRegistrado(numeroIdentificador);
	}
	
	/**
	 * Responsável por recuperar a descrição do papel de um usuário de acordo com o ID do papel
	 * 
	 * @param idPapelPessoa
	 * @return
	 */
	public static String getDescricaoPapelPessoaUsuarioLogado(long idPapelPessoa){
		return getDao(PapelPessoaDao.class).findDescricaoPapelPessoaByIdPapelPessoa(idPapelPessoa);
	}

}
