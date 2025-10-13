package br.gov.capes.eleicao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.eleicao.dao.EventoIndicacaoDao;
import br.gov.capes.eleicao.dao.RelatorioIndicacaoAreaDao;
import br.gov.capes.eleicao.dominio.DadosRelatorioIndicacaoArea;
import br.gov.capes.eleicao.dominio.EventoIndicacao;
import br.gov.capes.eleicao.dominio.Indicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ConversationScoped
public class RelatorioIndicacaoAreaMBean extends SucupiraMBean<Indicacao>{
	
	private final static String TRANSACAO = "";

	private static final String FORM = "/eleicao/relatorios/indicacaoArea/formRelatorioIndicacaoArea";
	
	private static final String RELATORIO = "/eleicao/relatorios/indicacaoArea/relatorioIndicacaoArea";
	
	private static final String VIEW = "/eleicao/relatorios/indicacaoArea/viewRelatorioIndicacaoArea";
	
	private EventoIndicacao evento;
	
	private AreaAvaliacao area;
	
	private Map<String, List<DadosRelatorioIndicacaoArea>> indicacoes;
	
	private Map<String, Long> qtTotalIndicacoesByPessoa;
	
	private DadosRelatorioIndicacaoArea relatorioView;
	
	private List<DadosRelatorioIndicacaoArea> indicacoesView;
	
	@Inject
	private RelatorioIndicacaoAreaDao dao;
	
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Construtor padrão. 
	 */
	public RelatorioIndicacaoAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dadosvisua
	 */
	public void reset(){
		evento = new EventoIndicacao();
		area = new AreaAvaliacao();
		
		tipoExibicaoRelatorio = "html";
		
		indicacoes = new HashMap<>(); 
		qtTotalIndicacoesByPessoa = new HashMap<>();
		
		indicacoesView = new ArrayList<>();
		
		relatorioView = new DadosRelatorioIndicacaoArea();
	}
	
	/**
	 * Responsável por redirecionar para a página do relatório.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException{
//		checkTransacao(TRANSACAO);
		reset();
		iniciarOperacao();
		return redirect(FORM);		
	}
	
	public String consultar() throws IOException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Indicação", lista);
		//ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		List<DadosRelatorioIndicacaoArea> dados = dao.findByEventoArea(evento.getId(), area.getId());
		
		indicacoes = new HashMap<>();
		qtTotalIndicacoesByPessoa = new HashMap<>();
		
		for (DadosRelatorioIndicacaoArea d : dados){
			
			if (!indicacoes.containsKey(d.getIdentificador()))
				indicacoes.put(d.getIdentificador(), new ArrayList<DadosRelatorioIndicacaoArea>());
			
			indicacoes.get(d.getIdentificador()).add(d);
			
			if (!qtTotalIndicacoesByPessoa.containsKey(d.getIdentificador()))
				qtTotalIndicacoesByPessoa.put(d.getIdentificador(), 0l);
			
			long qtAtual = qtTotalIndicacoesByPessoa.get(d.getIdentificador());
			
			qtTotalIndicacoesByPessoa.put(d.getIdentificador(), qtAtual + d.getIndicacoes());
			
		}
		
		if(ValidatorUtil.isEmpty(dados)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return redirect(FORM);		
	}
	
	public void visualizar(){

		String cpf = getParameter("cpf_pessoa");
		Long idEvento = getParameterLong("id_evento");
		Long idArea = getParameterLong("id_area");
		
		indicacoesView = dao.findByEventoAreaDocumentoElegivel(idEvento, idArea, cpf);
		
	}
	
	/**
	 * Responsável por montar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Documento do Eleitor", "Nome do Eleitor", "Categoria do Eleitor", "Programa/Sociedade do Eleitor", "Modalidade do Programa do Eleitor", "Nível do Programa do Eleitor",
								"Nota do Programa do Eleitor", "Área de Avaliação da Indicação", "Documento do Indicado", "Nome do Indicado", "Vínculo do Indicado", "Sexo do Indicado", "Email do Indicado",
								"Indicado é coordenador?", "Indicado é pró-reitor?", "Instituição de Ensino do Indicado", "Município", "Estado", "Região", "Programa do Indicado"});
		
		indicacoesView = dao.findByEventoAreaDocumentoElegivel(evento.getId(), area.getId(), null);
		
		List<String> cdsProgramas = new ArrayList<>();
		for (DadosRelatorioIndicacaoArea d : indicacoesView){
			if (d.getCodigoProgramaEleitor() != null && !cdsProgramas.contains(d.getCodigoProgramaEleitor()))
				cdsProgramas.add(d.getCodigoProgramaEleitor());
		}
		
		Map<String, List<GrauAcademico>> mapaNivelProg = new HashMap<>();
		
		if (!ValidatorUtil.isEmpty(cdsProgramas))
			mapaNivelProg = dao.findGrausByProgramas(cdsProgramas);
		
		for (DadosRelatorioIndicacaoArea d : indicacoesView){
			String categoriaEleitor = (d.getNomeProgramaEleitor() != null ? "Coordenador de Programa" : "Sociedade Científica");
			String ppgSociedade = (d.getNomeProgramaEleitor() != null ? d.getNomeProgramaEleitor() + " (" +d.getCodigoProgramaEleitor() + ")" : d.getSociedade());
			String nivelProg = "";
			
			if (d.getCodigoProgramaEleitor() != null){
				boolean isMestrado = false;
				boolean isDoutorado = false;
				for (GrauAcademico g : mapaNivelProg.get(d.getCodigoProgramaEleitor())){
					if (g.isMestradoAcademicoOrProfissional())
						isMestrado = true;
					
					if (g.isDoutoradoAcademicoOrProfissional())
						isDoutorado = true;
				}
				
				
				if (isMestrado && isDoutorado)
					nivelProg = "Mestrado e Doutorado";
				else if (isMestrado)
					nivelProg = "Mestrado";
				else if (isDoutorado)
					nivelProg = "Doutorado";
			}
			
			
			linhas.add(new String[]{
					d.getIdentificadorEleitor(),
					d.getNomePessoaEleitor(),
					categoriaEleitor,
					ppgSociedade,
					d.getModalidade(),
					nivelProg, 
					d.getNota(),
					d.getArea(),
					d.getIdentificador(),
					d.getNomePessoa(),
					d.getCategoriaDocente(),
					PessoaFisica.getDescricaoTpGenero(d.getSexo()),
					d.getEmail(),
					d.isCoordPpg() ? "Sim" : "Não",
					d.isProReitor() ? "Sim" : "Não",
					d.getInstituicao(),
					d.getMunicipio(),
					d.getEstado(),
					d.getRegiao(),
					d.getPrograma()
					
			});
		}
		
		SucupiraTempFile relatorio = XlsUtil.gerarXLSFile(linhas);
		realizarDownloadArquivo(relatorio, "xls", "relatorio_indicacao_coordenador_area");
		return null;
	}
	
	public Collection<SelectItem> getEventos() throws DAOException{
		return toSelectItens(getDao(EventoIndicacaoDao.class).findAll(EventoIndicacao.class, "nome", "asc"), "id", "nome");
	}
	
	public Collection<SelectItem> getAreas() throws DAOException{
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}
	
	public EventoIndicacao getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public Map<String, List<DadosRelatorioIndicacaoArea>> getIndicacoes() {
		return indicacoes;
	}

	public void setIndicacoes(Map<String, List<DadosRelatorioIndicacaoArea>> indicacoes) {
		this.indicacoes = indicacoes;
	}

	public Map<String, Long> getQtTotalIndicacoesByPessoa() {
		return qtTotalIndicacoesByPessoa;
	}

	public void setQtTotalIndicacoesByPessoa(Map<String, Long> qtTotalIndicacoesByPessoa) {
		this.qtTotalIndicacoesByPessoa = qtTotalIndicacoesByPessoa;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public DadosRelatorioIndicacaoArea getRelatorioView() {
		return relatorioView;
	}

	public void setRelatorioView(DadosRelatorioIndicacaoArea relatorioView) {
		this.relatorioView = relatorioView;
	}

	public List<DadosRelatorioIndicacaoArea> getIndicacoesView() {
		return indicacoesView;
	}

	public void setIndicacoesView(List<DadosRelatorioIndicacaoArea> indicacoesView) {
		this.indicacoesView = indicacoesView;
	}

	
	
}