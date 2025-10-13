package br.gov.capes.sucupira.minter_dinter.solicitacao.jsf;

import java.util.Iterator;

import javax.annotation.PostConstruct;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class VisualizacaoSolicitacaoProgramaMinterDinterMBean extends SucupiraMBean<SolicitacaoProgramaMinterDinter> {

	private static final String VIEW = "/gestao_minter_dinter/solicitacao/viewSolicitacao";
	
	public VisualizacaoSolicitacaoProgramaMinterDinterMBean() {
	}
	
	@PostConstruct
	private void init(){
		
		objView = new SolicitacaoProgramaMinterDinter();
		
		if (isExisteParametro("idSolicitacao")){
			long idSolicitacao = getParameterLong("idSolicitacao");
			getGenericDao().checkExitencia(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			
			objView = getGenericDao().findByPrimaryKey(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			objView.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCoordenadorPrograma(
					getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(objView.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId()));
			objView.getSolicitacao().setDocumentos(getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", objView.getSolicitacao().getId()));
			
			Iterator<SolicitacaoDocumento> docs = objView.getSolicitacao().getDocumentos().iterator();
			while(docs.hasNext()) {
				SolicitacaoDocumento doc = docs.next();
				
				if(doc.getTipoDocumento().getId() == TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER) {
					objView.setDocumentoFirmado(doc);
					docs.remove();
				}
					
				if(doc.getTipoDocumento().getId() == TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER) {
					objView.setDocumentoFormaCaptacao(doc);
					docs.remove();
				}
				
			}
			
			objView.setInstituicoes(getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", objView.getId()));
		}

	}

	public String iniciaVisualizacao() {
		return redirect(VIEW);
	}
	
}
