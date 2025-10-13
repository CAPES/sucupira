package br.gov.capes.sucupira.minter_dinter.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPlanoAcademicoProjetoMinterDinter;

/**
 * MBean responsável pelas informações que descrevem o plano acadêmico do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class PlanoAcademicoProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formPlanoAcademicoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formPlanoAcademicoMinterDinter";
	
	@EJB
	private ProcessadorPlanoAcademicoProjetoMinterDinter processador;
	
	
	public void reset(){
		obj = new PropostaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Plano Acadêmico do Projeto";
	}

	@Override
	public String iniciar() throws ArqException {

		reset();
		obj = getDao(PropostaMinterDinterDao.class).findDadosPlanoAcademicoProjeto(projeto.getId());
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void visualizar(PropostaMinterDinter projeto){
		
		objView = getDao(PropostaMinterDinterDao.class).findDadosPlanoAcademicoProjeto(projeto.getId());
		
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		PropostaMinterDinter proposta = getDao(PropostaMinterDinterDao.class).findDadosPlanoAcademicoProjeto(projetoMBean.getObj().getId());
		
		ValidatorUtil.validateRequired(proposta.getObjetivos(),"Objetivos e Metas",erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getObjetivos(), 4500,"Objetivos e Metas",erros);
		
		ValidatorUtil.validateRequired(proposta.getCriteriosSelecao(),"Criterios e Sistemática de Seleção de Alunos",erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getCriteriosSelecao(), 4500,"Criterios e Sistemática de Seleção de Alunos",erros);
		
		ValidatorUtil.validateRequired(proposta.getPlanejamentoEstagio(),"Planejamento do Estágio obrigatório dos alunos junto ao Programa Promotor",erros);
		ValidatorUtil.validateMaxCaracteres(proposta.getPlanejamentoEstagio(), 4500,"Planejamento do Estágio obrigatório dos alunos junto ao Programa Promotor",erros);
		
		if (!projetoMBean.getObj().isInternacional()){
			ValidatorUtil.validateRequired(proposta.getAcoesMinimizacaoEndogenia(),
					"Ações voltadas para a minimização dos riscos de endogenia na formação de mestres ou doutores",erros);
			ValidatorUtil.validateMaxCaracteres(proposta.getAcoesMinimizacaoEndogenia(), 2000,
					"Ações voltadas para a minimização dos riscos de endogenia na formação de mestres ou doutores",erros);
		}
		
		if (ValidatorUtil.isNotEmpty(proposta.isUsoTecnologia()) && proposta.isUsoTecnologia()){
			ValidatorUtil.validateRequired(proposta.getDsUsoTecnologia(),
					"Uso Desta Tecnologia no Projeto",erros);
			ValidatorUtil.validateMaxCaracteres(proposta.getDsUsoTecnologia(), 2000,
					"Uso Desta Tecnologia no Projeto",erros);
		}
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(obj);
		
		return null;
	}

}
