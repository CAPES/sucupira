package br.gov.capes.sucupira.coletaonline.integracao.negocio;

import javax.inject.Inject;

import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ICoordenadorProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProReitorDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISecretarioProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SecretarioProgramaAdapter;
import br.gov.capes.sucupira.coletaonline.integracao.exception.AcessoNegadoIntegracaoException;
import br.gov.capes.sucupira.coletaonline.integracao.exception.DadosInvalidosIntegracaoException;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;

public abstract class AbstractProcessadorIntegracao<PK,I,O> {

	@Inject
	private UsuarioLogadoService usuarioLogadoService;
	
	@Inject
	private ICoordenadorProgramaDao coordenadorDao;

	@Inject
	private IProReitorDao proReitorDao;
	
	@Inject 
	private ISecretarioProgramaDao secretarioDao;
	
	public void validaAcessoPermitido() throws AcessoNegadoIntegracaoException {
		if (!usuarioLogadoService.getUsuarioSucupira().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA)
				&& !usuarioLogadoService.getUsuarioSucupira().isUsuarioInGrupo(Grupo.SECETARIO_PPG)
				&& !usuarioLogadoService.getUsuarioSucupira().isUsuarioInGrupo(Grupo.PRO_REITOR)) {
			throw new AcessoNegadoIntegracaoException("Apenas coordenadores de programa, apoio ao preenchimento e pró-reitores podem acessar esse recurso.");
		}
	}
	
	public void validaAcessoProgramaIes(ProgramaInstituicaoEnsino programaIes) throws Exception {
		CoordenadorProgramaAdapter coordenador = usuarioLogadoService.getUsuarioSucupira().getCoordenador();
		SecretarioProgramaAdapter secretario = usuarioLogadoService.getUsuarioSucupira().getSecretario();
		ProReitorAdapter proreitor = usuarioLogadoService.getUsuarioSucupira().getProReitor();

		if (coordenador == null && secretario == null && proreitor == null)
			throw new AcessoNegadoIntegracaoException("Apenas coordenadores de programa, apoio ao preenchimento e pró-reitores podem realizar operações sobre dados do programa.");

		if (programaIes == null)
			throw new DadosInvalidosIntegracaoException("Não foi apresentada a vinculação entre o programa e a instituição de ensino na operação.");

		boolean isCoordenador = false;
		if (coordenador != null) {			
			CoordenadorProgramaAdapter coordenadorPrincipal = coordenadorDao.findPrincipalByPrograma(programaIes.getPrograma().getId());
			isCoordenador = coordenador.getProgramasIes().contains(programaIes) || (coordenadorPrincipal != null && coordenadorPrincipal.getPessoa().equals(coordenador.getPessoa()));
		}
		
		boolean isSecretario = false;
		if (secretario != null) {
			boolean isSecretarioPrincipal = secretarioDao.isPrincipalByProgramaAndPessoa(programaIes.getPrograma().getId(), secretario.getPessoa().getId());
			isSecretario = secretario.getProgramasIes().contains(programaIes) || isSecretarioPrincipal;
		}

		boolean isProReitor = false;

		if (proreitor != null) {
			boolean isProReitorPrincipal = proReitorDao.isProReitorPrincipalByProgramaAndPessoa(
					programaIes.getPrograma().getId(),
					proreitor.getPessoa().getId()
			);
			isProReitor = proreitor.getInstituicoes().contains(programaIes.getInstituicaoEnsino()) || isProReitorPrincipal;
		}
		if (!isCoordenador && !isSecretario && !isProReitor) {
			// Se não for coordenador, secretário ou pró-reitor do programa e principal, não pode alterar dados
			throw new AcessoNegadoIntegracaoException("Foi negada permissão de gerenciar dados no programa e instituição de ensino informados.");
		}
	}
	
	public O create(I input) throws Exception{
		validaAcessoPermitido();
		
		return createInternal(input);
	}
	
	public O update(PK id, I input) throws Exception{
		validaAcessoPermitido();
		
		return updateInternal(id,input);
	}
	
	public void delete(PK id) throws Exception{
		validaAcessoPermitido();
		
		deleteInternal(id);
	}
	
	protected abstract O createInternal(I input) throws Exception;
	
	protected abstract O updateInternal(PK id, I input) throws Exception;
	
	protected abstract void deleteInternal(PK id) throws Exception;
}
