package br.gov.capes.corporativo.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.service.ServicoPessoa;

/**
 * Responsável por facilitar operações relacionadas ao relacioinamento pessoa
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class RelacionamentoPessoaHelper extends ProcessadorCadastro{
	
	/** Responsável por realizar as consultas referente ao papel pessoa */
	@Inject
	private PapelPessoaDao papelDao;
	
	/** Responsável por realizar as consultas referente a relacionamento pessoa */
	@Inject
	private RelacionamentoPessoaDao relPessoaDao;
	
	/** Representa o serviço pessoa */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/**
	 * Responsável por obter um relacionamento para o discente
	 * 
	 * @param discente
	 * @throws DAOException 
	 */
	public RelacionamentoPessoa obterRelacionamento(Pessoa pessoaSuper, long idTipoSuper, Pessoa pessoaSub, long idTipoSub, long idTipoRelacionamento, Usuario usuario) {

		/** Recupera o papel da Instituição de Ensino */
		PapelPessoa superPapel = obterPapelPessoa(pessoaSuper, idTipoSuper, usuario);
		
		/** Recupera o papel do discente, se já existir. Caso não exista, cria o papel */
		PapelPessoa subPapel = obterPapelPessoa(pessoaSub, idTipoSub, usuario);
		
		/** Verifica se já existe um RelacionamentoPessoa */
		RelacionamentoPessoa relPessoa = relPessoaDao.findBySubSuperTipoRelacinamento(superPapel.getId(), subPapel.getId(), idTipoRelacionamento);

		if(relPessoa == null){
			relPessoa = new RelacionamentoPessoa();
			relPessoa.setSuperPapel(superPapel);
			relPessoa.setSubPapel(subPapel);
			relPessoa.setTipoRelacionamento(new TipoRelacionamentoPessoa(idTipoRelacionamento));
			relPessoa.setDsUsuarioUltimaAlteracao(usuario.getLogin());
		}
		
		/** Seta o RelacionamentoPessoa do Discente */
		servicoPessoa.ativarRelacionamento(relPessoa);
		
		return relPessoa;
	}
	
	/**
	 * Responsável por obter um papel pessoa baseado na pessoa e o tipo do papel
	 * 
	 * @param pessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	public PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa, Usuario usuario) {
		
		PapelPessoa papel = papelDao.findProjetadoByPessoaTipoPapel(pessoa.getId(), idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();
			papel.setPessoa(pessoa);
			papel.setDsUsuarioUltimaAlteracao(usuario.getLogin());
			
			papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
			papel.setNrVersao(1);

			servicoPessoa.cadastrarPapel(papel);
		}
		
		return papel;
	}
}
