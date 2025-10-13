package br.gov.capes.sucupira.minter_dinter.solicitacao.jsf;

import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@RequestScoped
public class ComprovanteSolicitacaoProgramaMinterDinterMBean extends SucupiraMBean<SolicitacaoProgramaMinterDinter> implements Serializable {

	private static final String COMPROVANTE = "/gestao_minter_dinter/solicitacao/comprovante";
	
	@PostConstruct
	public void init(){
		
		obj = new SolicitacaoProgramaMinterDinter();
		objView = new SolicitacaoProgramaMinterDinter();
		
		if (isExisteParametro("idSolicitacao")){
			long idSolicitacao = getParameterLong("idSolicitacao");
			getGenericDao().checkExitencia(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			
			objView = getGenericDao().findByPrimaryKey(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			objView.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCoordenadorPrograma(
					getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(objView.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId()));
			objView.setInstituicoes(getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", objView.getId()));
				
		}
	}
	
	public String iniciaComprovante(SolicitacaoProgramaMinterDinter solicitacao){
		if (ValidatorUtil.isEmpty(solicitacao))
			return null;
		
		return redirect(COMPROVANTE)+"&idSolicitacao="+solicitacao.getId();
	}
	
}
