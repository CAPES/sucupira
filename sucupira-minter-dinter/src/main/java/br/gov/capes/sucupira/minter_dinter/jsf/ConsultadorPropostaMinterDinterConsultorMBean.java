package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

/**
 * Entidade responsável pelas operações referente ao consultador de proposta de 
 * Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class ConsultadorPropostaMinterDinterConsultorMBean extends ProgramaIesMBean<PropostaMinterDinter> implements ConsultadorMinterDinter{
	
	@Inject
	ConsultadorPropostaMinterDinterMBean consultador;

	@Override
	public String iniciarConsulta() throws Exception {
		
		consultador.reset();
		consultador.setConsultador(this);

		if (getUsuarioLogado().getConsultor().getAreasAvaliacao() != null){
			 List<AreaAvaliacao> areasAvaliacao = getUsuarioLogado().getConsultor().getAreasAvaliacao();
			 if(ValidatorUtil.isNotEmpty(areasAvaliacao))
				 consultador.setAreas(areasAvaliacao);
		}
		
		return consultador.iniciarConsulta(true,false,false);
	}

	@Override
	public void recuperarDadosProposta() throws DAOException{
		obj = consultador.getObjView();
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		return null;
	}

}
