package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoTelefoneDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.minter_dinter.dao.CoordenadorMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoCargoCoordenador;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorCoordenacaoPromotoraProjetoMinterDinter;

/**
 * MBean responsável pelas informações da coordenação da ies promotora no cadastro de um projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class CoordenacaoPromotoraProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<CoordenadorMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formCoordenacaoPromotora";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formCoordenacaoPromotora";
	
	@EJB
	private ProcessadorCoordenacaoPromotoraProjetoMinterDinter processador;
	
	/** Representa o pró-reitor da instituição promotora */
	private ProReitor proReitor;
	
	/** Representa o relacionamento entre o programa e sua ies principal */
	private ProgramaInstituicaoEnsino progIes;
	
	/** Representa o pró-reitor da instituição promotora usado para visualização*/
	private ProReitor proReitorView;
	
	/** Representa o relacionamento entre o programa e sua ies principal usado para visualização*/
	private ProgramaInstituicaoEnsino progIesView;
	
	/** Utilizado para armazenar os dados de contato telefônico inseridos na view */
	private ProgramaInstituicaoEnsinoTelefone programaInstituicaoEnsinoTelefone;
	
	public void reset(){
		obj = new CoordenadorMinterDinter();
		progIes = new ProgramaInstituicaoEnsino();
		programaInstituicaoEnsinoTelefone = new ProgramaInstituicaoEnsinoTelefone();
	}
	
	@Override
	public String getTitulo() {
		return "Coordenação na Instituição Promotora";
	}

	@Override
	public String iniciar() throws ArqException {
		
		reset();
		
		obj = getDao(CoordenadorMinterDinterDao.class).findCoordenadorPromotoraByProjeto(projeto.getId());
		obj.setPessoa(getDao(PessoaDao.class).findPessoaFisicabyId(obj.getPessoa().getId()));
		obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(obj.getPessoa().getId()));
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
		((PessoaFisica) obj.getPessoa()).setNomesAbreviados(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(obj.getPessoa().getId()));

		proReitor = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId());
		proReitor.setPessoa(getGenericDao().findByPrimaryKey(proReitor.getPessoa()));
		proReitor.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(proReitor.getPessoa().getId()));
		proReitor.getPessoa().setCorreioEletronico(new CorreioEletronico());
		proReitor.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId()));		
		
		progIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(projeto.getIesPromotora().getId(), projeto.getPrograma().getId());
		progIes.setProgramaInstituicaoEnsinoTelefone(getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findTelefonesByProgramaIes(progIes.getId()));
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void visualizar(PropostaMinterDinter projeto) throws DAOException{
		
		objView = getDao(CoordenadorMinterDinterDao.class).findCoordenadorPromotoraByProjeto(projeto.getId());
		objView.setPessoa(getDao(PessoaDao.class).findPessoaFisicabyId(objView.getPessoa().getId()));
		objView.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(objView.getPessoa().getId()));
		objView.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(objView.getPessoa().getId()));
		((PessoaFisica) objView.getPessoa()).setNomesAbreviados(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(objView.getPessoa().getId()));

		proReitorView = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId());
		proReitorView.setPessoa(getGenericDao().findByPrimaryKey(proReitorView.getPessoa()));
		proReitorView.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(proReitorView.getPessoa().getId()));
		proReitorView.getPessoa().setCorreioEletronico(new CorreioEletronico());
		proReitorView.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitorView.getPessoa().getId()));		
		
		progIesView = getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(projeto.getIesPromotora().getId(), projeto.getPrograma().getId());
		progIesView.setProgramaInstituicaoEnsinoTelefone(getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findTelefonesByProgramaIes(progIesView.getId()));
		
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		
		erros = new ListaMensagens();
		
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		return null;
	}
	
	public List<SelectItem> getCargosCombo(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoCargoCoordenador.DOCENTE_PERMANENTE_PROGRAMA_IES_PROMOTORA, "Docente Permanente no Programa de Pós-Graduação da Instituição Promotora"));
				
		return itens;
	}

	public ProReitor getProReitor() {
		return proReitor;
	}

	public void setProReitor(ProReitor proReitor) {
		this.proReitor = proReitor;
	}

	public ProgramaInstituicaoEnsino getProgIes() {
		return progIes;
	}

	public void setProgIes(ProgramaInstituicaoEnsino progIes) {
		this.progIes = progIes;
	}

	public ProgramaInstituicaoEnsinoTelefone getProgramaInstituicaoEnsinoTelefone() {
		return programaInstituicaoEnsinoTelefone;
	}

	public void setProgramaInstituicaoEnsinoTelefone(ProgramaInstituicaoEnsinoTelefone programaInstituicaoEnsinoTelefone) {
		this.programaInstituicaoEnsinoTelefone = programaInstituicaoEnsinoTelefone;
	}

	public ProReitor getProReitorView() {
		return proReitorView;
	}

	public void setProReitorView(ProReitor proReitorView) {
		this.proReitorView = proReitorView;
	}

	public ProgramaInstituicaoEnsino getProgIesView() {
		return progIesView;
	}

	public void setProgIesView(ProgramaInstituicaoEnsino progIesView) {
		this.progIesView = progIesView;
	}

}
