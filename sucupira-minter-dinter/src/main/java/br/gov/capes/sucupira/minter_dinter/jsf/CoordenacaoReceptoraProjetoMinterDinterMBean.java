package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.jsf.CadastrarPessoa;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.minter_dinter.dao.CoordenadorMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DadosInstituicoesProjetoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoCargoCoordenador;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorCoordenacaoReceptoraProjetoMinterDinter;

/**
 * MBean responsável pelas informações da coordenação da ies receptora no cadastro de um projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class CoordenacaoReceptoraProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<CoordenadorMinterDinter> {
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formCoordenacaoReceptora";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formCoordenacaoReceptora";
	
	@EJB
	private ProcessadorCoordenacaoReceptoraProjetoMinterDinter processador;
	
	/** Responsável pelo cadastro de pessoa */
	@Inject
	private CadastrarPessoa componente;
	
	private PessoaFisica pessoa;
	
	/** Representa o pró-reitor da instituição receptora */
	private ProReitor proReitor;
	
	/** Representa o pró-reitor da instituição receptora utilizado para visualização*/
	private ProReitor proReitorView;
	
	private InstituicaoEnsino iesReceptora;
	
	private InstituicaoEnsino iesReceptoraView;
	
	private TipoIdentificadorRegistrado tipoIdentificadorCoordenador;
	
	private String identificadorCoordenador;
	
	public void reset(){
		obj = new CoordenadorMinterDinter();
		tipoIdentificadorCoordenador = new TipoIdentificadorRegistrado();
		identificadorCoordenador = "";
		proReitor = new ProReitor();
		proReitor.inicializaDados();
		iesReceptora = new InstituicaoEnsino();
		pessoa = new PessoaFisica();
		pessoa.inicializarVariaveis();
		
	}
	
	@Override
	public String getTitulo() {
		return "Coordenação na Instituição Receptora";
	}

	@Override
	public String iniciar() throws ArqException {

		reset();
		
		componente.reset();
		componente.setBuscarCorporativo(true);
		
		iesReceptora = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projeto.getId());
		if (!projeto.isInternacional()){
			if (ValidatorUtil.isNotEmpty(iesReceptora)){
				proReitor = getDao(ProReitorDao.class).findByIes(iesReceptora.getId());
				if (!ValidatorUtil.isEmpty(proReitor)){
					proReitor.setPessoa(getGenericDao().findByPrimaryKey(proReitor.getPessoa()));
					proReitor.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(proReitor.getPessoa().getId()));
					proReitor.getPessoa().setCorreioEletronico(new CorreioEletronico());
					proReitor.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId()));	
				}
				
				iesReceptora.setEnderecoFisico(getDao(EnderecoFisicoDao.class).findEnderecoFisicoPrincipalByPessoa(iesReceptora.getId()));
				iesReceptora.setTelefone(getDao(TelefoneDao.class).findUltimoTelefoneByPessoa(iesReceptora.getId(), TipoFinalidadeEndereco.CONTATO));
			}
		}
		
		obj = getDao(CoordenadorMinterDinterDao.class).findCoordenadorReceptoraByProjeto(projeto.getId());
		
		if (ValidatorUtil.isNotEmpty(obj)){
			if (ValidatorUtil.isNotEmpty(obj.getPessoa())){
				obj.getPessoa().setCorreioEletronico(new CorreioEletronico());
				obj.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(obj.getPessoa().getId()));
				pessoa = (PessoaFisica) obj.getPessoa();
			} else {
				obj.getPessoaFisicaPre().setCorreioEletronico(getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(obj.getPessoaFisicaPre().getId()));
				pessoa = CorporativoConverter.parsePessoaFisica(obj.getPessoaFisicaPre());
			}
			componente.setIdentificador(pessoa.getIdentificadorRegistrado());
			componente.atualizaDados(pessoa);
		} else {
			obj = new CoordenadorMinterDinter();
			obj.setPessoa(new PessoaFisica());
			obj.setPessoaFisicaPre(new PessoaFisicaPre());
			obj.setTipoCargo(new TipoCargoCoordenador());
		}
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void visualizar(PropostaMinterDinter proposta) throws DAOException{
		
		iesReceptoraView = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(proposta.getId());
		if (!proposta.isInternacional()){
			if (ValidatorUtil.isNotEmpty(iesReceptoraView)){
				proReitorView = getDao(ProReitorDao.class).findByIes(iesReceptoraView.getId());
				if (!ValidatorUtil.isEmpty(proReitorView)){
					proReitorView.setPessoa(getGenericDao().findByPrimaryKey(proReitorView.getPessoa()));
					proReitorView.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(proReitorView.getPessoa().getId()));
					proReitorView.getPessoa().setCorreioEletronico(new CorreioEletronico());
					proReitorView.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitorView.getPessoa().getId()));	
				}
			}
		}
		
		objView = getDao(CoordenadorMinterDinterDao.class).findCoordenadorReceptoraByProjeto(proposta.getId());
		if (ValidatorUtil.isNotEmpty(objView)){
			if (ValidatorUtil.isNotEmpty(objView.getPessoa())){
				objView.setPessoa(getDao(PessoaDao.class).findPessoaFisicabyId(objView.getPessoa().getId()));
				objView.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(objView.getPessoa().getId()));
				objView.getPessoa().setCorreioEletronico(new CorreioEletronico());
				objView.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(objView.getPessoa().getId()));
			} else {
				objView.setPessoaFisicaPre(getGenericDao().findByPrimaryKey(objView.getPessoaFisicaPre()));
				objView.getPessoaFisicaPre().setIdentificador(getDao(IdentificadorRegistradoPreDao.class).findByPessoa(objView.getPessoaFisicaPre().getId()));
				objView.getPessoaFisicaPre().setCorreioEletronico(getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(objView.getPessoaFisicaPre().getId()));
			}
		}
		
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		
		erros = new ListaMensagens();
		
		CoordenadorMinterDinter coordReceptor = getDao(CoordenadorMinterDinterDao.class).findCoordenadorReceptoraByProjeto(projetoMBean.getObj().getId());
		
		if (ValidatorUtil.isEmpty(coordReceptor))
			erros.addErro("O cadastro de coordenador na instituição receptora é obrigatório.");
		else 
			ValidatorUtil.validateRequired(coordReceptor.getTipoCargo(), "Cargo/Função", erros);
		
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		if (componente.isExistePessoa()){
			if (pessoa.getId() == 0){
				obj.setPessoaFisicaPre(CorporativoConverter.parsePessoaFisicaPre(pessoa));
				obj.setPessoa(null);
			} else {
				obj.setPessoa(pessoa);
				obj.setPessoaFisicaPre(null);
			}
		} else {
			if (ValidatorUtil.isNotEmpty(pessoa.getIdentificadorRegistrado()) && ValidatorUtil.isNotEmpty(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
				obj.setPessoaFisicaPre(CorporativoConverter.parsePessoaFisicaPre(pessoa));
				obj.setPessoa(null);
			} else {
				throw new NegocioException("Não é possível cadastrar o coordenador na instituição receptora sem informar o documento de identificação.");
			}
		}
		
		processador.cadastrarCoordenadorReceptora(obj,projeto);
		return null;
	}
	
	public void atualizaDados() throws DAOException, ConfiguracaoAmbienteException{
		
				
	}
	
	public List<SelectItem> getCargosCombo(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(0,"-- SELECIONE --"));
		itens.add(new SelectItem(TipoCargoCoordenador.DOCENTE_IES_RECEPTORA, "Docente da Instituição Receptora"));
		itens.add(new SelectItem(TipoCargoCoordenador.PESQUISADOR_POSDOC_IES_RECEPTORA, "Pesquisador ou Pós-Doc na Instituição Receptora"));
		
		return itens;
	}
	
	public List<SelectItem> getTiposIR(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.CPF)));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.PASSAPORTE, TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.PASSAPORTE)));
		
		return itens;
		
	}

	public ProReitor getProReitor() {
		return proReitor;
	}

	public void setProReitor(ProReitor proReitor) {
		this.proReitor = proReitor;
	}

	public TipoIdentificadorRegistrado getTipoIdentificadorCoordenador() {
		return tipoIdentificadorCoordenador;
	}

	public void setTipoIdentificadorCoordenador(
			TipoIdentificadorRegistrado tipoIdentificadorCoordenador) {
		this.tipoIdentificadorCoordenador = tipoIdentificadorCoordenador;
	}

	public String getIdentificadorCoordenador() {
		return identificadorCoordenador;
	}

	public void setIdentificadorCoordenador(String identificadorCoordenador) {
		this.identificadorCoordenador = identificadorCoordenador;
	}

	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public ProReitor getProReitorView() {
		return proReitorView;
	}

	public void setProReitorView(ProReitor proReitorView) {
		this.proReitorView = proReitorView;
	}

	public InstituicaoEnsino getIesReceptoraView() {
		return iesReceptoraView;
	}

	public void setIesReceptoraView(InstituicaoEnsino iesReceptoraView) {
		this.iesReceptoraView = iesReceptoraView;
	}

}
