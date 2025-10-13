package br.gov.capes.sucupira.minter_dinter.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.InfraestruturaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorInfraestruturaProjetoMinterDinter;

/**
 * MBean responsável pelas informações da infraestrutura do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class InfraestruturaProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<InfraestruturaMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formInfraestruturaMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formInfraestruturaMinterDinter";
	
	@EJB
	ProcessadorInfraestruturaProjetoMinterDinter processador;
	
	public void reset(){
		obj = new InfraestruturaMinterDinter();
		objView = new InfraestruturaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Infraestrutura na Receptora";
	}

	@Override
	public String iniciar() throws ArqException {
		reset();
		
		obj = getDao(PropostaMinterDinterDao.class).findInfraestruturaByProjeto(projeto.getId());

		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void visualizar(PropostaMinterDinter proposta){
		objView = getDao(PropostaMinterDinterDao.class).findInfraestruturaByProjeto(proposta.getId());

	}

	@Override
	public ListaMensagens validate() throws ArqException {

		erros = new ListaMensagens();

		InfraestruturaMinterDinter infraestrutura = getDao(PropostaMinterDinterDao.class).findInfraestruturaByProjeto(projetoMBean.getObj().getId());
		if (ValidatorUtil.isEmpty(infraestrutura))
			infraestrutura = new InfraestruturaMinterDinter();
		
		ValidatorUtil.validateRequired(infraestrutura.getLaboratorios(), "Laboratórios", erros);
		ValidatorUtil.validateMaxCaracteres(infraestrutura.getLaboratorios(), 4500, "Laboratórios", erros);
		ValidatorUtil.validateRequired(infraestrutura.getBiblioteca(), "Biblioteca", erros);
		ValidatorUtil.validateMaxCaracteres(infraestrutura.getBiblioteca(), 4500, "Biblioteca", erros);
		ValidatorUtil.validateMaxCaracteres(infraestrutura.getOutros(), 4500, "Outros Recursos", erros);
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {

		processador.cadastrar(projeto,obj);

		return null;
	}

}
