package br.gov.capes.sucupirabase.seguranca.acesso;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.helper.ProReitorUtil;

/**
 * Classe responsável pelo acesso do portal da IES
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalIes extends AcessoMenuExecutor {
	
	private List<ProgramaAdapter> programas;
	
	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		UsuarioSucupira usuario = dados.getUsuario();
		
		ProReitorAdapter proReitor = FacadeFabricaDominio.getFabricaGestao().newProReitor();
		proReitor.inicializaDados();
		
		/* Recupera as informações da pessoa do pró-reitor. */
		proReitor.setPessoa(usuario.getPessoaFisica());
		
		/* Recupera todas as instituições de ensino que o usuário é responsável. */
		proReitor.setInstituicoes(FacadeFabricaDao.getFabricaGestao().getProReitorDao().findInstituicoes(usuario.getId()));



		if(!ValidatorUtil.isEmpty(proReitor.getInstituicoes())){
			ProReitorUtil proReitorUtil = BeanUtil.getBean(ProReitorUtil.class);
			List<InstituicaoEnsino> listIes = proReitorUtil.orderIesByMatriz(proReitor.getInstituicoes());
			
			programas = FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicoesEnsino(SucupiraUtil.getIdsObjetos(listIes));
			Long propostas = FacadeFabricaDao.getFabricaPcn().getPropostaProgramaDao().existePropostaCursoByIes(SucupiraUtil.getIdsObjetos(listIes));

			proReitor.getProgramaIes().setInstituicaoEnsino(listIes.get(0));
			proReitor.setId(FacadeFabricaDao.getFabricaGestao().getProReitorDao().findIdRelacionamentoByPessoa(proReitor.getPessoa().getId(),proReitor.getProgramaIes().getInstituicaoEnsino().getId()));
			proReitor.getProgramaIes().setPrograma(FacadeFabricaDominio.getFabricaGestao().newPrograma());
			
			if(ValidatorUtil.isNotEmpty(programas) || propostas > 0) {
				dados.setProReitor(true);
				
				usuario.setProReitor(proReitor);
				usuario.setIes(proReitor.getProgramaIes().getInstituicaoEnsino());
				usuario.setPrograma(proReitor.getProgramaIes().getPrograma());
				
				usuario.addGrupo(getConfiguracaoGrupo(Grupo.PRO_REITOR));
				usuario.addAcessoModulo(Modulo.PORTAL_PRO_REITOR);
			}
		}
	}

}