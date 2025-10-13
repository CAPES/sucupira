package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.util.concurrent.ConcurrentMap;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoDadosPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class VerificacaoMigracaoDadosProgramaMBean extends SucupiraMBean<Void>{
	
	public static final String FORM = "/gestaoppg/migracaoPrograma/verificacaoMigracaoDadosPrograma.xhtml";
	
	@Inject
	private ExecutorMigracaoDadosPrograma executor;
	
	private StatusMigracaoDadosPrograma status;
	
	private String msgErro;
	
	private String codigo;
	
	private boolean erro;
	
	@PostConstruct
	public void getVerificacao(){
		if (isExisteParametro("codigo")){
			codigo = getParameter("codigo");
			
			StatusMigracaoDadosPrograma statusConsulta = executor.getStatus(codigo);
			if (statusConsulta != null){
				
				status = statusConsulta;
				return;
			}
			msgErro = "Não existe migração para o codigo informado.";
			return;
		}
	}
	
	public String consulta(){
		erros = new ListaMensagens();
		ValidatorUtil.validateRequired(codigo, "Código", erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		StatusMigracaoDadosPrograma statusConsulta = executor.getStatus(codigo);
		if (statusConsulta != null){
			status = statusConsulta;
			return null;
		}
		msgErro = "Não existe migração para o codigo informado.";
		return null;
	}
	
	public String getMsgErro() {
		return msgErro;
	}
	
	public boolean isErroProcessamento(){
		return erro;	
	}
	
	public boolean isConcluido(){
		if (status == null || status.isConcluido() || isErroProcessamento())
			return true;
		
		return false;
	}
	
	private String getProgressoPorClasse(Class<? extends PersistDB> clazz){
		
		ConcurrentMap<Long,Long> mapa = status.getDados().get(clazz);
		
		String progress = "<div id='progress' class='graph'><div id='bar' style='width:%s'><p>%s</p></div></div>";
		String label = getLabelPorClasse(clazz);

		if (mapa != null){
			
			int nProcessar = mapa.size();
			double resultado = 0;
			if (nProcessar != 0){
				int nProcessado = 0;
				for (Long processados : mapa.values()){
					if (processados != 0)
						nProcessado++;
				}
				resultado = (nProcessado*100)/nProcessar;
			}
			
			if (!isErroProcessamento())
				return String.format(progress, resultado+"%" ,label+" "+resultado+"%");
			else
				return "<strong>"+label.toUpperCase()+":</strong> "+"<i>PROCESSAMENTO INTERROMPIDO</i>";
		} else {
			return "<strong>"+label.toUpperCase()+":</strong> "+"<i>NÃO MIGRADO/FUNDIDO</i>";
		}
		
	}

	private String lancaMensagemErroPorClasse(Class<? extends PersistDB> clazz){
		
		ListaMensagemNegocio lista = status.getMsgErro().get(clazz);
		
		String label = getLabelPorClasse(clazz);
		
		StringBuilder sb = new StringBuilder("<strong>"+label.toUpperCase()+":</strong> "+"<i style='color: darkred;'>ERRO NO PROCESSAMENTO</i>");
		if (lista != null){
			sb.append("<ul>");
			for (String msg : lista.getMensagens()){
				sb.append("<li style='color: darkred;'>"+msg+"</li>");
			}
			sb.append("</ul>");
		}
		
		erro = true;
		return sb.toString();
	}

	private String getLabelPorClasse(Class<? extends PersistDB> clazz) {
		if (clazz.isAssignableFrom(AreaConcentracaoPrograma.class)){
			return "Área de Concentração";
		} else if (clazz.isAssignableFrom(LinhaPesquisa.class)) {
			return "Linha de Pesquisa";
		} else if (clazz.isAssignableFrom(ProgramaFinanciador.class)) {
			return "Financiador";
		} else if (clazz.isAssignableFrom(FormularioMetadadoPrograma.class)) {
			return "Proposta do Programa";
		} else if (clazz.isAssignableFrom(ProjetoPesquisa.class)) {
			return "Projeto de Pesquisa";
		} else if (clazz.isAssignableFrom(Disciplina.class)) {
			return "Disciplina";
		} else if (clazz.isAssignableFrom(Turma.class)) {
			return "Turma";
		} else if (clazz.isAssignableFrom(Docente.class)) {
			return "Docente";
		} else if (clazz.isAssignableFrom(Discente.class)) {
			return "Discente";
		} else if (clazz.isAssignableFrom(Producao.class)) {
			return "Produção Intelectual";
		} else if (clazz.isAssignableFrom(ProducaoRelevante.class)) {
			return "Produção Relevante";
		} else if (clazz.isAssignableFrom(TrabalhoConclusao.class)) {
			return "Trabalho de Conclusão";
		} else if (clazz.isAssignableFrom(ParticipanteProgramaIes.class)) {
			return "Participante Externo";
		} else if (clazz.isAssignableFrom(ProgramaInstituicaoEnsino.class)){
			return "Instituição de Ensino";
		} else if (clazz.isAssignableFrom(Curso.class)){
			return "Curso";
		} else if (clazz.isAssignableFrom(Programa.class)){
			return "Programa";
		} else if (clazz.isAssignableFrom(MigracaoPrograma.class))
			return "Migração do Programa";
		
		return "";
	}
	
	public String getStatusPrograma(){
		if (status != null){
			if (status.getErro().containsKey(Programa.class)){
				return lancaMensagemErroPorClasse(Programa.class);
			} else {
				return getProgressoPorClasse(Programa.class);
			}
		}
		return "";
	}
	
	public String getStatusCurso(){
		if (status != null){
			if (status.getErro().containsKey(Curso.class)){
				return lancaMensagemErroPorClasse(Curso.class);
			} else {
				return getProgressoPorClasse(Curso.class);
			}
		}
		return "";
	}
	
	public String getStatusInstituicao(){
		if (status != null){
			if (status.getErro().containsKey(ProgramaInstituicaoEnsino.class)){
				return lancaMensagemErroPorClasse(ProgramaInstituicaoEnsino.class);
			} else {
				return getProgressoPorClasse(ProgramaInstituicaoEnsino.class);
			}
		}
		return "";
	}
	
	public String getStatusArea(){
		if (status != null){
			if (status.getErro().containsKey(AreaConcentracaoPrograma.class)){
				return lancaMensagemErroPorClasse(AreaConcentracaoPrograma.class);
			} else {
				return getProgressoPorClasse(AreaConcentracaoPrograma.class);
			}
		}
		return "";
	}
	
	public String getStatusLinha(){
		if (status != null){
			if (status.getErro().containsKey(LinhaPesquisa.class)){
				return lancaMensagemErroPorClasse(LinhaPesquisa.class);
			} else {
				return getProgressoPorClasse(LinhaPesquisa.class);
			}
		}
		return "";
	}

	public String getStatusFinanciador(){
		if (status != null){
			if (status.getErro().containsKey(ProgramaFinanciador.class)){
				return lancaMensagemErroPorClasse(ProgramaFinanciador.class);
			} else {
				return getProgressoPorClasse(ProgramaFinanciador.class);
			}
		}
		return "";
	}
	
	public String getStatusFormulario(){
		if (status != null){
			if (status.getErro().containsKey(FormularioMetadadoPrograma.class)){
				return lancaMensagemErroPorClasse(FormularioMetadadoPrograma.class);
			} else {
				return getProgressoPorClasse(FormularioMetadadoPrograma.class);
			}
		}
		return "";
	}
	
	public String getStatusProjetoPesquisa(){
		if (status != null){
			if (status.getErro().containsKey(ProjetoPesquisa.class)){
				return lancaMensagemErroPorClasse(ProjetoPesquisa.class);
			} else {
				return getProgressoPorClasse(ProjetoPesquisa.class);
			}
		}
		return "";
	}
	
	public String getStatusTurma(){
		if (status != null){
			if (status.getErro().containsKey(Turma.class)){
				return lancaMensagemErroPorClasse(Turma.class);
			} else {
				return getProgressoPorClasse(Turma.class);
			}
		}
		return "";
	}
	
	public String getStatusDisciplina(){
		if (status != null){
			if (status.getErro().containsKey(Disciplina.class)){
				return lancaMensagemErroPorClasse(Disciplina.class);
			} else {
				return getProgressoPorClasse(Disciplina.class);
			}
		}
		return "";
	}
	
	public String getStatusDocente(){
		if (status != null){
			if (status.getErro().containsKey(Docente.class)){
				return lancaMensagemErroPorClasse(Docente.class);
			} else {
				return getProgressoPorClasse(Docente.class);
			}
		}
		return "";
	}
	
	public String getStatusParticipante(){
		if (status != null){
			if (status.getErro().containsKey(ParticipanteProgramaIes.class)){
				return lancaMensagemErroPorClasse(ParticipanteProgramaIes.class);
			} else {
				return getProgressoPorClasse(ParticipanteProgramaIes.class);
			}
		}
		return "";
	}
	
	public String getStatusDiscente(){
		if (status != null){
			if (status.getErro().containsKey(Discente.class)){
				return lancaMensagemErroPorClasse(Discente.class);
			} else {
				return getProgressoPorClasse(Discente.class);
			}
		}
		return "";
	}
	
	public String getStatusProducao(){
		if (status != null){
			if (status.getErro().containsKey(Producao.class)){
				return lancaMensagemErroPorClasse(Producao.class);
			} else {
				return getProgressoPorClasse(Producao.class);
			}
		}
		return "";
	}
	
	public String getStatusProducaoRelevante(){
		if (status != null){
			if (status.getErro().containsKey(ProducaoRelevante.class)){
				return lancaMensagemErroPorClasse(ProducaoRelevante.class);
			} else {
				return getProgressoPorClasse(ProducaoRelevante.class);
			}
		}
		return "";
	}
	
	public String getStatusTrabalho(){
		if (status != null){
			if (status.getErro().containsKey(TrabalhoConclusao.class)){
				return lancaMensagemErroPorClasse(TrabalhoConclusao.class);
			} else {
				return getProgressoPorClasse(TrabalhoConclusao.class);
			}
		}
		return "";
	}
	
	public String getStatusMigracao(){
		if (status != null){
			if (status.getErro().containsKey(MigracaoPrograma.class)){
				lancaMensagemErroPorClasse(MigracaoPrograma.class);
			}
		}
		return "";
	}
	
	public MigracaoPrograma getMigracao(){
		if (status != null)
			return status.getMigracao();
		
		return null;
	}
	
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	
	public String getCodigo() {
		return codigo;
	}
}
