package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISecretarioProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SecretarioProgramaAdapter;
import br.gov.capes.helper.CachePessoasHelper;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

@Named
@ApplicationScoped
public class AcessoPortalSecretarioPpg extends AcessoMenuExecutor {
		
		@Inject
		private IProgramaInstituicaoEnsinoDao programaIesDao;
		
		@Inject
		private ISecretarioProgramaDao secretarioProgramaDao;
		
		@Override
		public void processar(DadosAcesso dados) throws ArqException {
			UsuarioSucupira usuario = dados.getUsuario();
			
			SecretarioProgramaAdapter secretario = secretarioProgramaDao.findSecretarioProgramaByPessoa(usuario.getId());
			
			if(!ValidatorUtil.isEmpty(secretario)){
				// Recupera todos os programas que o usuário coordena. 
				secretario.setProgramasIes(programaIesDao.findAdapterByPessoaCoordenador(secretario.getPessoa().getId()));
				
				// Recupera todas as informações do primeiro programa do usuário. 
				
				secretario.setProgramaIes(programaIesDao.findByCoordenadorIes(secretario.getId(), secretario.getRelacionamento().getSuperPapel().getPessoa().getId()));
				
				secretario.setProgramaIes(programaIesDao.findByPrimaryKey(secretario.getProgramaIes().getId()));
				
				secretario.setPrograma(secretario.getProgramaIes().getPrograma());

				dados.setSecretarioPpg(true);
				usuario.setSecretario(secretario);
				usuario.setIes(secretario.getProgramaIes().getInstituicaoEnsino());
				usuario.setPrograma(secretario.getPrograma());
				
				dados.setProgramaRede(FacadeFabricaDao.getFabricaGestao().getProgramaDao().isProgramaEmAssociacao(secretario.getPrograma().getId()));

	            CachePessoasHelper.preencherPessoasPrograma(usuario.getPrograma().getId(),CachePessoasHelper.CACHE_DISCENTES_PROGRAMA);
	            	            
	            usuario.addGrupo(getConfiguracaoGrupo(Grupo.SECETARIO_PPG));
				usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_PPG);
				
			}			
		}
}
