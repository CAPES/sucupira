package br.gov.capes.sucupira.minter_dinter.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorOrientacaoProjetoMinterDinter;

/**
 * MBean responsável pelas informações das orientações do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class OrientacaoProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {

	@EJB
	private ProcessadorOrientacaoProjetoMinterDinter processador;
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formOrientacaoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formOrientacaoMinterDinter";
	
	public void reset(){
		obj = new PropostaMinterDinter();
		objView = new PropostaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Planejamento Básico";
	}

	@Override
	public String iniciar() throws ArqException {
		reset();

		obj = getDao(PropostaMinterDinterDao.class).findDadosDescricaoOrientacaoCronogramaProjeto(projeto.getId());
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void visualizar(PropostaMinterDinter projeto){
		objView = projeto;
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		
		erros = new ListaMensagens();
		PropostaMinterDinter proposta = getDao(PropostaMinterDinterDao.class).findDadosDescricaoOrientacaoCronogramaProjeto(projetoMBean.getObj().getId());
		ValidatorUtil.validateRequired(proposta.getOrientacao(),"Orientação", erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getOrientacao(), 32000, "Orientação", erros);

		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(obj);
		
		return null;
	}

}
