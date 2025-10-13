package br.gov.capes.sucupirabase.seguranca.acesso;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso ao menu
 * 
 * @author Mário Melo
 *
 */
public class AcessoMenu extends AcessoMenuExecutor {

	/**
	 * Método responsável pelas informações sobre acesso aos subsistemas do Sucupira
	 * 
	 */
	private DadosAcesso dados;
	
	public AcessoMenu(UsuarioSucupira usuario) throws ArqException {
		dados = new DadosAcesso(usuario);
		createChain();
		executar(dados);
		
	}

	/**
	 * Método responsável por criar um novo encadeamento
	 * 
	 * @throws ArqException
	 */
	public void createChain() throws ArqException {
		setNext(AcessoGestaoPPG.class).
		setNext(AcessoGestaoInformacao.class).
		setNext(AcessoGestaoPlanejamento.class).
		setNext(AcessoPortalCoordenadorPpg.class).
		setNext(AcessoPortalSecretarioPpg.class).
		setNext(AcessoPortalCoordenadorAgenciaFomento.class).
		setNext(AcessoPortalCoordenadorArea.class).
		setNext(AcessoPortalIes.class).
		setNext(AcessoAdministracao.class).
		setNext(AcessoGestaoCursosNovos.class).
		setNext(AcessoGestaoAvaliacaoProgramas.class).
		setNext(AcessoGerenteDTI.class).
		setNext(AcessoPortalGestorCapes.class).
		setNext(AcessoPortalConsultor.class).
		setNext(AcessoPortalCTC.class).
		setNext(AcessoGestaoMinterDinter.class).
		setNext(AcessoGestaoQualis.class).
		setNext(AcessoModuloIndicadores.class).
		setNext(AcessoModuloIntegracaoIes.class).
		setNext(AcessoIndicacaoCoordenadorArea.class).
		setNext(AcessoGestaoRecursos.class).
		setNext(AcessoGestaoProducaoIntelectual.class);
	}

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
	}

	public DadosAcesso getDados() {
		return dados;
	}	

}
