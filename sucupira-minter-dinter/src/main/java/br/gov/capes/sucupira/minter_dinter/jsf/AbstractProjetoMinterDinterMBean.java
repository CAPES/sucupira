package br.gov.capes.sucupira.minter_dinter.jsf;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProjetoMinterDinterHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

public abstract class AbstractProjetoMinterDinterMBean extends SucupiraMBean<PropostaMinterDinter> {
	
	@Inject
	private ProjetoMinterDinterHelper projetoHelper;
	
	protected PropostaMinterDinter carregarDadosProjeto(PropostaMinterDinter projeto) throws DAOException {
		return projetoHelper.carregarDadosProjeto(projeto.getId());
	}

	protected void carregarDocumentosProjeto(PropostaMinterDinter projeto) throws DAOException {
		projeto.setDocumentos(projetoHelper.carregarDocumentosProjeto(projeto.getId()));
	}
	
	protected void carregarHistoricoProjeto(PropostaMinterDinter projeto){
		projeto.setHistorico(projetoHelper.carregarHistoricoProjeto(projeto.getId()));
	}
}
