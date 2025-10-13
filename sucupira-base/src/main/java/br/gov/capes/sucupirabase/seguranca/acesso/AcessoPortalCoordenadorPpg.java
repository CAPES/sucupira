package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ICoordenadorProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.helper.CachePessoasHelper;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso do portal do coordenador PPG
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalCoordenadorPpg extends AcessoMenuExecutor {
	
	@Inject
	private IProgramaInstituicaoEnsinoDao programaIesDao;
	
	@Inject
	private ICoordenadorProgramaDao coordenadorProgramaDao;
	
	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		UsuarioSucupira usuario = dados.getUsuario();
		
		CoordenadorProgramaAdapter coordenador = coordenadorProgramaDao.findCoordenadorProgramaVigenteByPessoa(usuario.getId());
		
		if(!ValidatorUtil.isEmpty(coordenador)){
			/* Recupera todos os programas que o usuário coordena. */
			coordenador.setProgramasIes(programaIesDao.findAdapterByPessoaCoordenador(coordenador.getPessoa().getId()));
			
			/* Recupera todas as informações do primeiro programa do usuário. */
			
			coordenador.setProgramaIes(programaIesDao.findByCoordenadorIes(coordenador.getId(), coordenador.getRelacionamento().getSuperPapel().getPessoa().getId()));
			
			coordenador.setProgramaIes(programaIesDao.findByPrimaryKey(coordenador.getProgramaIes().getId()));
			
			coordenador.setPrograma(coordenador.getProgramaIes().getPrograma());

			dados.setCoordenadorPrograma(true);
			
			usuario.setCoordenador(coordenador);
			usuario.setIes(coordenador.getProgramaIes().getInstituicaoEnsino());
			usuario.setPrograma(coordenador.getPrograma());
			
			dados.setProgramaRede(FacadeFabricaDao.getFabricaGestao().getProgramaDao().isProgramaEmAssociacao(coordenador.getPrograma().getId()));

            CachePessoasHelper.preencherPessoasPrograma(usuario.getPrograma().getId(),CachePessoasHelper.CACHE_DISCENTES_PROGRAMA);
			
			usuario.addGrupo(getConfiguracaoGrupo(Grupo.COORDENADOR_PROGRAMA));
			usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_PPG);
		}
		
	}

}