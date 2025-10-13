package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * MBean responsável por cuidar da consulta pública das propostas dos programas
 * 
 * @author Caio Cesar
 *
 */
@Named
@ViewScoped
public class PropostaProgramaConsultaMBean extends BaseConsultaPublicaMBean {

	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/propostaPrograma/listaProposta";
	
	/** Representa uma lista de propostas de programas de pós-graduação */
	private List<PropostaPrograma> listaPropostas;
	
	/** Responsável pelas consultas de conteúdo de metadado */
	@Inject
	private ConteudoMetadadoDao conteudoMetadadoDao;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Representa uma lista de metadados de programa */
	private List<MetadadosPrograma> listaMetadadosPrograma;
	
	/**
	 * Construtor padrão
	 */
	public PropostaProgramaConsultaMBean() throws Exception{
		reset();
	}
	
	public void reset() throws Exception{
		resetCamposBase();
		listaPropostas = new ArrayList<PropostaPrograma>();
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		setExibeAno(true);
	}
	
	@PostConstruct
	public void recuperarFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			ano = filtroConsulta.recuperaAno();
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa) && ValidatorUtil.isNotEmpty(ano))
				consultar();
		}
	}
	
	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Responsável por iniciar o cadastro de um coordenador de programa
	 * 
	 * @return
	 */
	public void carregarDados() {
		Programa p = getDao(ProgramaDao.class).findById(programa.getId());
		
		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoColetaOnline(ano, 0, p.getModalidade().getId(), 
				ProgramaUtil.isProgramaEmAssociacao(p), p.isProgramaFormacao());
		
		if(formulario == null || ValidatorUtil.isEmpty(formulario.getMetadados())) 
			return ;
		
		List<DetalheMetadadoPrograma> listaDetalhes = new ArrayList<DetalheMetadadoPrograma>();
		for (MetadadosPrograma m : formulario.getMetadados()) {
			listaDetalhes.addAll(m.getDetalhesMetadadoPrograma());
		}
		
		List<ConteudoMetadado> conteudosAtivos = conteudoMetadadoDao.findAllAtivosByDetalhesProgProjetado(listaDetalhes, getPrograma().getId());
		if(conteudosAtivos.isEmpty())
			return;
		
		ConteudoMetadado conteudoAtivo = null;
		
		listaMetadadosPrograma = formulario.getMetadados();
		for (MetadadosPrograma m : listaMetadadosPrograma) {
			for (DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()) {
				conteudoAtivo = findConteudoByDetalhe(conteudosAtivos, d);
				
				if(conteudoAtivo == null) {
					d.setConteudoMetadadoAtual(new ConteudoMetadado());
					d.getConteudoMetadadoAtual().setDetalheMetadado(d);
					d.getConteudoMetadadoAtual().setPrograma(getPrograma());
				} else {
					if(conteudoAtivo.getVlConteudoMetadado().equals(" "))
						conteudoAtivo.setVlConteudoMetadado("");
					conteudoAtivo.setVlConteudoMetadado(conteudoAtivo.getVlConteudoMetadado().replace("\n", "<br/>"));
					d.setConteudoMetadadoAtual(conteudoAtivo);
					
					//Controla a variável do combo de acordo com a resposta cadastrada
					d.setInRespostaSim(!("Não.").equalsIgnoreCase(conteudoAtivo.getVlConteudoMetadado()));
				}
			}
		}
		
		//setMetadadosAtivo(1);
		
	}
	
	/**
	 * Recupera o conteúdo de metadado baseado no detalhe de metadado
	 * 
	 * @param conteudos
	 * @param d
	 * @return
	 */
	private ConteudoMetadado findConteudoByDetalhe(List<ConteudoMetadado> conteudos, DetalheMetadadoPrograma d) {
		for (ConteudoMetadado c : conteudos) {
			if(c.getDetalheMetadado() != null && c.getDetalheMetadado().getId() == d.getId()){
				if(c.getVlConteudoMetadado().equals(" "))
					c.setVlConteudoMetadado("");
				return c;
			}
		}
		
		return null;
	}
	
	public void consultar() throws ConfiguracaoAmbienteException, IOException, SQLException, DAOException {
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		
		if(!validate())
			return;
		
		carregarDados();
		
		if(listaMetadadosPrograma.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	public List<PropostaPrograma> getListaPropostas() {
		return listaPropostas;
	}

	public void setListaPropostas(List<PropostaPrograma> listaPropostas) {
		this.listaPropostas = listaPropostas;
	}
	
	public List<MetadadosPrograma> getListaMetadadosPrograma() {
		return listaMetadadosPrograma;
	}
	
	public void setListaMetadadosPrograma(
			List<MetadadosPrograma> listaMetadadosPrograma) {
		this.listaMetadadosPrograma = listaMetadadosPrograma;
	}
}
