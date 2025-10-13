package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import java.io.Serializable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;

@Named
@ViewScoped
public class ManterRecursoNotaParecerMBean extends SucupiraMBean<Recurso> implements TabButtonMBean, Serializable {

	private static final String FORM = "/gestao_recursos/manutencaoRecurso/notaParecer";
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ControladorManterRecursoMBean controlador;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	private String parecerComissao;
	
	private String parecerFinal;
	
	private boolean alteraNotaMestrado;
	
	private long notaMestrado;
	
	private boolean alteraNotaDoutorado;
	
	private long notaDoutorado;
	
	private boolean descredenciaDoutorado;
	
	private boolean possuiMestrado;
	
	private boolean possuiDoutorado;
	
	public ManterRecursoNotaParecerMBean() {
	}
	
	@PostConstruct
	private void init() throws NegocioException{
		setObj(controlador.getObj());
		
		if (obj != null){
			
			parecerComissao = obj.getParecerComissaoRecurso();
			parecerFinal = obj.getParecerFinalMerito();
			
			if (obj instanceof RecursoAvaliacaoPrograma){
				RecursoAvaliacaoPrograma rap = (RecursoAvaliacaoPrograma) obj;
				
				notaMestrado = rap.getNotaRecurso();
				alteraNotaMestrado = rap.isAlteraNota();
				descredenciaDoutorado = rap.isDescredenciaDoutorado();
				
				if (ValidatorUtil.isNotEmpty(rap.getFichaPrograma())){
					List<Curso> cursosPrograma = getDao(CursoDao.class).findAtivosByPrograma(rap.getFichaPrograma().getPrograma().getId(), true);
					for (Curso c : cursosPrograma){
						if (c.getGrauAcademico().isMestradoAcademicoOrProfissional())
							possuiMestrado = true;
						else if (c.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
							possuiDoutorado = true;
					}
				}
				
			} else if (obj instanceof RecursoAvaliacaoProposta){
				RecursoAvaliacaoProposta rap = (RecursoAvaliacaoProposta) obj;
				
				notaMestrado = rap.getNotaMestradoRecurso();
				alteraNotaMestrado = rap.isAlteraNotaMestrado();
				notaDoutorado = rap.getNotaDoutoradoRecurso();
				alteraNotaDoutorado = rap.isAlteraNotaDoutorado();
				
				if (ValidatorUtil.isNotEmpty(rap.getFichaProposta())){
					List<PropostaCurso> cursosProposta = getDao(PropostaCursoDao.class).findByPropostaPrograma(rap.getFichaProposta().getProposta().getId());
					for (PropostaCurso pc : cursosProposta){
						if (pc.getGrauAcademico().isMestradoAcademicoOrProfissional())
							possuiMestrado = true;
						else if (pc.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
							possuiDoutorado = true;
					}
				}
			}
			
		}
	}
	
	@Override
	public boolean valida() {
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.isNotEmpty(parecerComissao))
			ValidatorUtil.validateMaxCaracteres(parecerComissao, 32000, "Parecer da Comissão Assessora", erros);
		
		if (ValidatorUtil.isNotEmpty(parecerFinal))
			ValidatorUtil.validateMaxCaracteres(parecerFinal, 32000, "Parecer Final do Mérito", erros);
			
		confirmacao.validate(erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}

	@Override
	public String iniciaAba() {
		return FORM;
	}
	
	@Override
	public void carregaObj() {
		
		obj.setParecerComissaoRecurso(parecerComissao);
		obj.setParecerFinalMerito(parecerFinal);
		
		if (obj != null){
			if (obj instanceof RecursoAvaliacaoProposta){
				((RecursoAvaliacaoProposta) obj).setAlteraNotaMestrado(alteraNotaMestrado);
				((RecursoAvaliacaoProposta) obj).setAlteraNotaDoutorado(alteraNotaDoutorado);
				((RecursoAvaliacaoProposta) obj).setNotaMestradoRecurso(notaMestrado);
				((RecursoAvaliacaoProposta) obj).setNotaDoutoradoRecurso(notaDoutorado);
			} else if (obj instanceof RecursoAvaliacaoPrograma){
				((RecursoAvaliacaoPrograma) obj).setAlteraNota(alteraNotaMestrado);
				((RecursoAvaliacaoPrograma) obj).setNotaRecurso(notaMestrado);
				((RecursoAvaliacaoPrograma) obj).setDescredenciaDoutorado(descredenciaDoutorado);
			}
		}
		
		controlador.setObj(obj);
	}

	public void resetaNotaMestrado(){
		notaMestrado = 0;
		resetaDescredenciamento();
	}
	
	public void resetaDescredenciamento(){
		if (!isExibeDescredenciamento())
			descredenciaDoutorado = false;
	}
	
	public void resetaNotaDoutorado(){
		notaDoutorado = 0;
	}
	
	public boolean isExibeDescredenciamento(){
		return obj != null && obj.getTipoAvaliacao().isPrograma() && possuiMestrado && possuiDoutorado && (notaMestrado == 3);
	}
	
	public List<SelectItem> getConceitos(){
		return toSelectItens(helper.getNotasAvaliacao(possuiDoutorado));
	}
	
	public String getParecerComissao() {
		return parecerComissao;
	}

	public void setParecerComissao(String parecerComissao) {
		this.parecerComissao = parecerComissao;
	}

	public String getParecerFinal() {
		return parecerFinal;
	}

	public void setParecerFinal(String parecerFinal) {
		this.parecerFinal = parecerFinal;
	}

	public boolean isAlteraNotaMestrado() {
		return alteraNotaMestrado;
	}

	public void setAlteraNotaMestrado(boolean alteraNotaMestrado) {
		this.alteraNotaMestrado = alteraNotaMestrado;
	}

	public long getNotaMestrado() {
		return notaMestrado;
	}

	public void setNotaMestrado(long notaMestrado) {
		this.notaMestrado = notaMestrado;
	}

	public boolean isAlteraNotaDoutorado() {
		return alteraNotaDoutorado;
	}

	public void setAlteraNotaDoutorado(boolean alteraNotaDoutorado) {
		this.alteraNotaDoutorado = alteraNotaDoutorado;
	}

	public long getNotaDoutorado() {
		return notaDoutorado;
	}

	public void setNotaDoutorado(long notaDoutorado) {
		this.notaDoutorado = notaDoutorado;
	}

	public boolean isDescredenciaDoutorado() {
		return descredenciaDoutorado;
	}

	public void setDescredenciaDoutorado(boolean descredenciaDoutorado) {
		this.descredenciaDoutorado = descredenciaDoutorado;
	}

	public boolean isPossuiMestrado() {
		return possuiMestrado;
	}

	public void setPossuiMestrado(boolean possuiMestrado) {
		this.possuiMestrado = possuiMestrado;
	}

	public boolean isPossuiDoutorado() {
		return possuiDoutorado;
	}

	public void setPossuiDoutorado(boolean possuiDoutorado) {
		this.possuiDoutorado = possuiDoutorado;
	}
	
}
