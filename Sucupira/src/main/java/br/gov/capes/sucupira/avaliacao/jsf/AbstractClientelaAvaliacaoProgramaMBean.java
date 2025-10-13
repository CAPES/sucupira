package br.gov.capes.sucupira.avaliacao.jsf;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Classe abstrata que reúne a implementação comum dos métodos de clientela de avaliação de programa
 * @author Jusabe Samuel
 */
public abstract class AbstractClientelaAvaliacaoProgramaMBean extends SucupiraMBean {

	/** Responsável pelas operações de consulta referente a clientela */
	@Inject
	protected ClientelaAvaliacaoProgramaMBean baseClientela;
	
	protected abstract void reset();
	
	protected abstract String transacao();
	
	public String iniciarConsulta() throws DAOException {
		checkTransacao(transacao());
		reset();
		baseClientela.iniciarConversacao();
		return baseClientela.iniciarListagem();
	}

	public String iniciarCadastro() throws Exception{
		checkTransacao(transacao());
		reset();
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.iniciarCadastro());
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(transacao());
	}
	
}
