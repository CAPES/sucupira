package br.gov.capes.sucupira.minter_dinter.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDescricaoProjetoMinterDinter;

/**
 * MBean responsável pelas informações que descrevem o projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class DescricaoProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formDescricaoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formDescricaoMinterDinter";
	
	@EJB
	private ProcessadorDescricaoProjetoMinterDinter processador;
	
	public void reset(){
		obj = new PropostaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Descrição";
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
		
		reset();
		
		objView = getDao(PropostaMinterDinterDao.class).findDadosDescricaoOrientacaoCronogramaProjeto(projeto.getId());
	}
	
	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		PropostaMinterDinter proposta = getDao(PropostaMinterDinterDao.class).findDadosDescricaoOrientacaoCronogramaProjeto(projetoMBean.getObj().getId());
		
		ValidatorUtil.validateRequired(proposta.getJustificativaProjeto(),"Justificativa",erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getJustificativaProjeto(), 4500,"Justificativa",erros);
		ValidatorUtil.validateRequired(proposta.getRelevancia(),"Relevância",erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getRelevancia(),4500,"Relevância",erros);
		ValidatorUtil.validateRequired(proposta.getImpacto(),"Impacto do Projeto",erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getImpacto(),4500,"Impacto do Projeto",erros);
		ValidatorUtil.validateRequired(proposta.getOferta(), "Oferta de Pós Graduação Stricto Sensu na Região e Mesorregião", erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getOferta(), 4500, "Oferta de Pós Graduação Stricto Sensu na Região e Mesorregião:", erros);
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(obj);
		
		return null;
	}

}
