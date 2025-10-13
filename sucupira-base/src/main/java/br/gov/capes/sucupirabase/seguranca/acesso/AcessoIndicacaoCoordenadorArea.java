package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_eleicao.adapter.dao.IAcessoModuloEleicaoDao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Responsável pela verificação do acesso ao portal de Indicação de Coordenador de Área.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@ApplicationScoped
public class AcessoIndicacaoCoordenadorArea extends AcessoMenuExecutor{
	
	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		UsuarioSucupira usuario = dados.getUsuario();
		
		IAcessoModuloEleicaoDao dao = FacadeFabricaDao.getFabricaEleicao().getAcessoModuloEleicaoDao();
		
		boolean DAV = usuario.isUsuarioInGrupo(Grupo.GESTOR_DAV_CGI, Grupo.GESTOR_DAV_CGPA, Grupo.GESTOR_DAV_CGAA,
				Grupo.TECNICO_DAV_CAA, Grupo.TECNICO_DAV_CGI,Grupo.TECNICO_DAV_CGPA, Grupo.DIRETOR_AVALIACAO);
		
		boolean isSociedadeCientifica = dao.isSociedadeCientifica(usuario.getId());
		
		boolean isEleitor = dao.isEleitor(usuario.getId());
		
		if(DAV){
			dados.setModuloEleicao(true);
			usuario.addAcessoModulo(Modulo.ELEICAO);
		}else if(isSociedadeCientifica){
			dados.setAssociacaoSociedadeCientifica(true);
			usuario.addAcessoModulo(Modulo.PORTAL_SOCIEDADES);
		}
		dados.setEleitor(isEleitor);
		dados.setAssociacaoSociedadeCientifica(isSociedadeCientifica);
	}
	
}