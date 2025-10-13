package br.gov.capes.sucupirabase.seguranca.acesso;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoRelacionamentoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.ConsultorCtc;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Responsável pela verificação do acesso ao portal do CTC.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalCTC extends AcessoMenuExecutor{

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		UsuarioSucupira usuario = dados.getUsuario();
		
		IContextoRelacionamentoDao dao = FacadeFabricaDao.getFabricaAvaliacao().getContextoRelacionamentoDao();
		
		if(dao.isComissaoCTC(usuario.getId())){
			RelacionamentoPessoa rp = dao.findConsultorCtc(usuario.getPessoaFisica().getId());
			
			if(ValidatorUtil.isNotEmpty(rp)){
				List<AreaAvaliacao> areas = dao.findAreasConsultorCtc(rp.getId());
				List<AreaAvaliacao> areasRelator = dao.findAreasConsultorCtcRelator(rp.getId());
				
				ConsultorCtc consultor = new ConsultorCtc(rp);
				consultor.setAreasAvaliacao(areas);
				consultor.setAreasRelator(areasRelator);
				consultor.setRelator(ValidatorUtil.isNotEmpty(areasRelator) ? true : false);
				usuario.setConsultorCtc(consultor);
				
				dados.setCtc(true);
				usuario.addGrupo(getConfiguracaoGrupo(Grupo.CONSULTOR_CTC));
				usuario.addAcessoModulo(Modulo.PORTAL_CTC);
			}
		}
	}

}