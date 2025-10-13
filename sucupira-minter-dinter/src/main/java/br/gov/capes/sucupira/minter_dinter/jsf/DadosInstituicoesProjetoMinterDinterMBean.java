package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.minter_dinter.dao.DadosInstituicoesProjetoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDadosInstituicoesProjetoMinterDinter;

/**
 * MBean responsável pelas informações das instituições no cadastro de um projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class DadosInstituicoesProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter>{

	private final static String FORM = "/gestao_minter_dinter/cadastro/formInstituicoesParticipantes";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formInstituicoesParticipantes";
	
	@EJB
	private ProcessadorDadosInstituicoesProjetoMinterDinter processador;
	
	/** Instituição de Ensino receptora */
	private InstituicaoEnsino iesReceptora;
		
	/** Instituição de Ensino promotora */
	private InstituicaoEnsino iesPromotora;
	
	/** Instituição de Ensino receptora */
	private InstituicaoEnsino iesReceptoraView;
		
	/** Instituição de Ensino promotora */
	private InstituicaoEnsino iesPromotoraView;
	
	public void reset(){
		obj = new PropostaMinterDinter();
		iesPromotora = new InstituicaoEnsino();
		iesReceptora = new InstituicaoEnsino();
	}
	
	@Override
	public String getTitulo() {
		return "Instituições Participantes";
	}
	
	@Override
	public String iniciar() throws ArqException {
		
		reset();
		
		obj = projeto;
		iesPromotora = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoPromotoraByProjeto(projeto.getId());
		iesReceptora = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projeto.getId());

		if (getUsuarioLogado() != null)
			return redirect(FORM);
		else
			return redirect(FORM_PUBLICO);
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		
		erros = new ListaMensagens();
		
		InstituicaoEnsino promotora = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoPromotoraByProjeto(projetoMBean.getObj().getId());
		InstituicaoEnsino receptora = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projetoMBean.getObj().getId());
		
		ValidatorUtil.validateRequired(receptora, "Instituição Receptora", erros);
		
		if (!ValidatorUtil.isEmpty(receptora)){
			if (projetoMBean.getObj().isInternacional() && receptora.getPais().isPaisBrasil())
				erros.addErro("O projeto é internacional, deve-se escolher uma instituição receptora estrangeira.");
			else if (!projetoMBean.getObj().isInternacional() && !receptora.getPais().isPaisBrasil())
				erros.addErro("O projeto é nacional, deve-se escolher uma instituição de ensino nacional.");
			
			if (promotora.equals(receptora))
				erros.addErro("A instituição receptora deve ser diferente da promotora.");
			
			List<CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByPrograma(projetoMBean.getObj().getPrograma().getId());
			
			if(ValidatorUtil.isEmpty(conceitos))
				erros.addErro("Não foram encontrados conceitos para o programa " + projetoMBean.getObj().getPrograma().getDescricao());
			
			boolean isProgramaNotaCincoOuSuperior = false;
			for (CursoConceito cc : conceitos) {
				if (projetoMBean.getObj().getTipo().isTipoDoutorado() && cc.getCurso().getGrauAcademico().isDoutoradoAcademicoOrProfissional() 
						&& cc.getNrConceito() >= 5) {
					isProgramaNotaCincoOuSuperior = true;
				} else if (projetoMBean.getObj().getTipo().isTipoMestrado() && cc.getCurso().getGrauAcademico().isMestradoAcademicoOrProfissional() 
						&& cc.getNrConceito() >= 5)
							isProgramaNotaCincoOuSuperior = true;
			}
			
			if(!isProgramaNotaCincoOuSuperior) {
				if(getDao(PropostaMinterDinterDao.class).possuiMesmoProjetoAnoAtual(projetoMBean.getObj().getId(), 0l))
					erros.addErro("O programa promotor já possui projeto Minter/Dinter para a Instituição Receptora selecionada.");
			} else {
				if(getDao(PropostaMinterDinterDao.class).possuiMesmoProjetoAnoAtual(projetoMBean.getObj().getId(), projetoMBean.getObj().getTipo().getId()))
					erros.addErro("O programa promotor já possui projeto Minter/Dinter para a Instituição Receptora selecionada.");
			}
			
			
		}
		
		finalizarConversacao();
		return erros;
		
	}

	public void visualizar(PropostaMinterDinter projeto){
		
		iesPromotoraView = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoPromotoraByProjeto(projeto.getId());
		iesReceptoraView = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projeto.getId());
	}
	
	public String preCadastrar(){
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	@Override
	public String proximo() throws ArqException {
		InstituicaoEnsino iesReceptoraAtual = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(obj.getId());
		
		if (!iesReceptoraAtual.equals(iesReceptora)){
			List<DocenteMinterDinter> docentesReceptora = getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(obj.getId());
			if (!docentesReceptora.isEmpty())
				throw new NegocioException("A instituição receptora não pode ser alterada, pois existe(m) docente(s) cadastrado(s) a ela.");
		}
		
		if(obj.isInternacional() && iesReceptora.getEnderecoFisico().getPais().isPaisBrasil())
			throw new NegocioException("Para projeto internacional a instituição receptora deve ser obrigatoriamente uma instituição estrangeira.");
		if(!obj.isInternacional() && !iesReceptora.getEnderecoFisico().getPais().isPaisBrasil())
			throw new NegocioException("Para projeto nacional a instituição receptora deve ser obrigatoriamente uma instituição nacional.");
			
		return super.proximo();
	}
	
	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(obj, iesReceptora);
		return null;
	}

	public void carregarInstituicao(AjaxBehaviorEvent e){
		iesReceptora.setEnderecoFisico(getDao(EnderecoFisicoDao.class).findEnderecoFisicoByPessoaTipoFinalidade(iesReceptora.getId(), TipoFinalidadeEndereco.CONTATO));
		iesReceptora.setTelefone(getDao(TelefoneDao.class).findUltimoTelefoneByPessoa(iesReceptora.getId(), TipoFinalidadeEndereco.CONTATO));
		iesReceptora.setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(iesReceptora.getId(), TipoFinalidadeEndereco.CONTATO));
		iesReceptora.setEnderecoUrl(getDao(EnderecoURLDao.class).findEnderecoPrincipalByPessoa(iesReceptora.getId(), TipoFinalidadeEndereco.CONTATO));
	}
	
	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}
	
	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}
	
	public InstituicaoEnsino getIesPromotora() {
		return iesPromotora;
	}
	
	public void setIesPromotora(InstituicaoEnsino iesPromotora) {
		this.iesPromotora = iesPromotora;
	}

	public InstituicaoEnsino getIesReceptoraView() {
		return iesReceptoraView;
	}

	public void setIesReceptoraView(InstituicaoEnsino iesReceptoraView) {
		this.iesReceptoraView = iesReceptoraView;
	}

	public InstituicaoEnsino getIesPromotoraView() {
		return iesPromotoraView;
	}

	public void setIesPromotoraView(InstituicaoEnsino iesPromotoraView) {
		this.iesPromotoraView = iesPromotoraView;
	}

}
