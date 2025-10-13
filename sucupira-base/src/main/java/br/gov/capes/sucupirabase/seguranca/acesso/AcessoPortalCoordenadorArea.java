package br.gov.capes.sucupirabase.seguranca.acesso;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso do portal do coordenador de área
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalCoordenadorArea extends AcessoMenuExecutor {
	
	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		UsuarioSucupira usuario = dados.getUsuario();
		
		List<AreaAvaliacao> areas = null;		
		List<AreaAvaliacao> areasAdjunto = null;
		List<AreaAvaliacao> areasAdjuntoProfissional = null;
		List<AreaAvaliacao> areasTematicas = null;

		
		
		
		areas = getDao(AreaAvaliacaoDao.class).findByCoordenador(usuario.getId());
		
		if(ValidatorUtil.isEmpty(areas)) {
			areasAdjunto = getDao(AreaAvaliacaoDao.class).findByCoordenadorAdjunto(usuario.getId());
		}
		if(ValidatorUtil.isEmpty(areas) && ValidatorUtil.isEmpty(areasAdjunto)) {
			areasAdjuntoProfissional = getDao(AreaAvaliacaoDao.class).findByCoordenadorAdjuntoProfissional(usuario.getId());
		}
		
		if(ValidatorUtil.isEmpty(areas) && ValidatorUtil.isEmpty(areasAdjunto) && ValidatorUtil.isEmpty(areasAdjuntoProfissional)) {
			areasTematicas= getDao(AreaAvaliacaoDao.class).findByCoordenadorTematica(usuario.getId());
		}
		
		
		if(ValidatorUtil.isNotEmpty(areas)){
			dados.setCoordenadorArea(true);			
			CoordenacaoArea coordenador = new CoordenacaoArea();
			coordenador.setPessoa(usuario.getPessoaFisica());
			coordenador.setAreas(areas);
			coordenador.setAreaAvaliacao(areas.get(0));
			usuario.setCoordenadorArea(coordenador);			
			usuario.addGrupo(getConfiguracaoGrupo(Grupo.COORDENADOR_AREA_AVALIACAO));
			usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_AREA);
		} else if(ValidatorUtil.isNotEmpty(areasAdjunto)) {
			dados.setCoordenadorAreaAdjunto(true);			
			CoordenacaoArea coordenador = new CoordenacaoArea();
			coordenador.setPessoa(usuario.getPessoaFisica());
			coordenador.setAreas(areasAdjunto);
			coordenador.setAreaAvaliacao(areasAdjunto.get(0));
			usuario.setCoordenadorArea(coordenador);			
			usuario.addGrupo(getConfiguracaoGrupo(ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_GRUPO_COORDENADOR_AREA_ADJUNTO)));
			usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_AREA);
		} else if(ValidatorUtil.isNotEmpty(areasAdjuntoProfissional)) {
			dados.setCoordenadorAreaAdjuntoProfissional(true);			
			CoordenacaoArea coordenador = new CoordenacaoArea();
			coordenador.setPessoa(usuario.getPessoaFisica());
			coordenador.setAreas(areasAdjuntoProfissional);
			coordenador.setAreaAvaliacao(areasAdjuntoProfissional.get(0));
			usuario.setCoordenadorArea(coordenador);			
			usuario.addGrupo(getConfiguracaoGrupo(ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_GRUPO_COORDENADOR_AREA_ADJUNTO)));
			usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_AREA);
		} else if(ValidatorUtil.isNotEmpty(areasTematicas)) {
			dados.setCoordenadorAreaAdjunto(true);			
			CoordenacaoArea coordenador = new CoordenacaoArea();
			coordenador.setPessoa(usuario.getPessoaFisica());
			coordenador.setAreas(areasTematicas);
			coordenador.setAreaAvaliacao(areasTematicas.get(0));
			usuario.setCoordenadorArea(coordenador);			
			usuario.addGrupo(getConfiguracaoGrupo(ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_GRUPO_COORDENADOR_AREA_ADJUNTO)));
			usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_AREA);
		}

	}

}