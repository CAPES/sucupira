package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorSuspensaoProposta extends ProcessadorSucupira {
	
	public void cadastrarSuspensao(List<PropostaPrograma> propostas, String justificativa) throws NegocioException, DAOException {
		for(PropostaPrograma pp : propostas) {
			pp.setDataSuspensao(new Date());
			pp.setJustificativaSuspensao(justificativa);
			pp.setSuspensa(true);
			
			update(pp);
		}
			
	}
	
	public void cancelarSuspensao(List<PropostaPrograma> propostas) throws NegocioException, DAOException {
		for(PropostaPrograma pp : propostas) {
			pp.setDataSuspensao(null);
			pp.setJustificativaSuspensao(null);
			pp.setSuspensa(false);
			
			update(pp);
		}
			
	}

}
