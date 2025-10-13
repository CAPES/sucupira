package br.gov.capes.sucupira.gestaoppg.negocio;

import java.sql.SQLException;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dao.PerfilPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PerfilPessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio do perfil
 * 
 * @author Mário Melo
 *
 */
@Stateless
public class ProcessadorPerfil extends ProcessadorSucupira{

	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	/** Responsável pelo gerenciamento de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/**
	 * Método responsável por alterar o perfil
	 * 
	 * @param usuario
	 * @param obj
	 * @param correiosEletronicos
	 * @param correiosEletronicosRemovidos
	 * @param enderecosURLs
	 * @param enderecosURLsRemovidos
	 * @param abreviaturas
	 * @param abreviaturasRemovidas
	 * @param arquivo
	 * @param fotoRemovida
	 * @return
	 * @throws DAOException
	 * @throws SQLException
	 */
	public PerfilPessoaFisica alterarPerfil(UsuarioSucupira usuario, PessoaFisica obj,
			List<CorreioEletronico> correiosEletronicos, List<CorreioEletronico> correiosEletronicosRemovidos,
			List<EnderecoURL> enderecosURLs, List<EnderecoURL> enderecosURLsRemovidos, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas,
			Arquivo arquivo, boolean fotoRemovida) throws ArqException, SQLException {
		
		PerfilPessoaFisica perfil = getDao(PerfilPessoaFisicaDao.class).findFotoByPessoa(obj.getId());
		
		if(fotoRemovida && perfil != null){
			perfil.setInativo('S');
			update(perfil);
		}
		
		if(perfil == null){
			perfil = new PerfilPessoaFisica();
			perfil.setPessoaFisica(obj);
			perfil.setInativo('N');
		}
		
		if(arquivo != null && arquivo.getNome() != null){
			long idArquivo = envioArquivoService.inserirArquivo(arquivo, usuario.getPessoaFisica().getId(), 
						usuario.getPessoaFisica().getNmPessoa(), TipoDocumento.FOTO_IDENTIFICACAO_PESSOA);
			
			perfil.setIdArquivo(idArquivo);
			
			saveOrUpdate(perfil);
		}
		
		PessoaFisica pessoaServico = (PessoaFisica) servicoPessoa.recuperarPessoaServico(obj.getId());
		
		for (CorreioEletronico c : correiosEletronicosRemovidos)
			pessoaServico.getEmails().remove(c);

		for (CorreioEletronico c : correiosEletronicos) {
			if (c.getId() != 0)
				pessoaServico.getEmails().remove(c);

			pessoaServico.getEmails().add(c);
		}

		for (EnderecoURL e : enderecosURLsRemovidos)
			pessoaServico.getEnderecosURL().remove(e);

		for (EnderecoURL e : enderecosURLs) {
			if (e.getId() != 0)
				pessoaServico.getEnderecosURL().remove(e);

			pessoaServico.getEnderecosURL().add(e);
		}

		for(NomeAbnt n : abreviaturasRemovidas)
			remove(n);
		
		for(NomeAbnt n : abreviaturas)
			save(n);

		servicoPessoa.cadastrarPessoaFisica(pessoaServico,
				getUsuarioLogado().getLogin());

		return perfil;
	}		
}

