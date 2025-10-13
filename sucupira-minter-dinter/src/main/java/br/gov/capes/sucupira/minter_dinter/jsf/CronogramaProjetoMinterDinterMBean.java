package br.gov.capes.sucupira.minter_dinter.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorCronogramaProjetoMinterDinter;

/**
 * MBean responsável pelas informações do cronograma do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class CronogramaProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formCronogramaMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formCronogramaMinterDinter";
	
	@EJB
	private ProcessadorCronogramaProjetoMinterDinter processador;

	private void reset(){
		obj = new PropostaMinterDinter();
		objView = new PropostaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Cronograma";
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
		ValidatorUtil.validateRequired(proposta.getCronograma(), "Cronograma", erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getCronograma(),32000, "Cronograma", erros);
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(obj);
		
		return null;
	}

}
