package br.gov.capes.sucupira.pcn.relatorio;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@Named
@SessionScoped
public class PropostasCursosNovosResultadoPublicadoMBean extends ProgramaIesMBean<PropostaPrograma> {

private static final String CONSULTA = "/cursos_novos/relatorios/geralProposta/formRelPropostasCursosNovosResultadosPublicados.xhtml";
	
	private boolean checkNumeroAno;
	private boolean checkModalidade;
	private boolean checkAreaAvaliacao;
	private boolean checkIes;
	private boolean checkPeriodo;
	
	private ProgramaModalidade modalidade;
	private AreaAvaliacao areaAvaliacao;
	private Date dataInicial;
	private Date dataFinal;
	private String numero;
	private String ano;
	
	private static final String TRANSACAO = "cursosNovos_relatorioResultadosPublicados";
	
	private List<AbstractFichaAvaliacao> fichas;
	
	private Map<ProgramaModalidade,Integer> qtPropostasPorModalidade;
	
	private String tipoExibicaoRelatorio;
	
	@Inject
	private FichaAvaliacaoDao fichaDao;

	
	@PostConstruct
	public void reset(){
		
		obj = new PropostaPrograma();
		obj.inicializaDados();
		
		checkNumeroAno = false;
		checkModalidade = false;
		checkAreaAvaliacao = false;
		checkIes = false;
		checkPeriodo = false;
		
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		
		dataInicial= null;
		dataFinal = null;
		
		numero = new String();
		ano = new String();
		
		tipoExibicaoRelatorio = "html";
		
		qtPropostasPorModalidade = new HashMap<>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);
	}

	/**
	 * Responsável por iniciar a consulta
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String inicioConsulta() throws Exception{
		checkTransacao(TRANSACAO);
		
		reset();
		
		return consultar();
	}
	
	private boolean validaConsulta() throws DAOException{
		
		ListaMensagens listaMensagens = new ListaMensagens();
		
		if(checkNumeroAno){

			if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
			
				try{
					Long numeroLong = Long.valueOf(numero);
					Long anoLong = Long.valueOf(ano);
					
					if(ValidatorUtil.isEmpty(numeroLong) || ValidatorUtil.isEmpty(anoLong))
						listaMensagens.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano");
					
					obj.setNumero(numeroLong);
					obj.setAno(anoLong);
				}
				catch(NumberFormatException e){
					
				}
			}
			else{
				listaMensagens.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano");
			}
		}

		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(obj.getIntituicaoEnsino().getInstituicao(), "Instituição de Ensino", listaMensagens);
		
				
		if(checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", listaMensagens);
		

		if(checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", listaMensagens);
		
		if(checkPeriodo){
			
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			sdf.setLenient(false);
			Date inicio = null;

			try {
				inicio = sdf.parse("01/01/1900");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			if(dataInicial != null && dataInicial.before(inicio)){
				dataInicial = null;
				listaMensagens.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
			}

			if(dataFinal != null && dataFinal.before(inicio)){
				dataFinal = null;
				listaMensagens.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
			}

			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período da Solicitação", listaMensagens);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período da Solicitação", listaMensagens);
			
			if(!listaMensagens.isEmpty()){
				dataInicial = null;
				dataFinal = null;
			}
		}
		
		addMensagens(listaMensagens);
		
		return listaMensagens.isEmpty();
	}
	
	public String consultar() throws Exception{

		if(!validaConsulta()){
			fichas = new ArrayList<>();
			qtPropostasPorModalidade = new HashMap<>();
			return null;
		}
		
		qtPropostasPorModalidade = new HashMap<>();
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(fichas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);
		
		if(tipoExibicaoRelatorio != null && tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		contabilizarPorModalidade();
		
		return redirect(CONSULTA);
	}
	
	private void contabilizarPorModalidade() throws DAOException{
		
		List<ProgramaModalidade> findAll = getGenericDao().findAll(ProgramaModalidade.class);
		if(ValidatorUtil.isNotEmpty(findAll)){
			
			for(ProgramaModalidade pm : findAll){
				qtPropostasPorModalidade.put(pm, new Integer(0));
			}
			if(ValidatorUtil.isNotEmpty(fichas)){
				
				for(AbstractFichaAvaliacao f : fichas){
					
					FichaAvaliacaoProposta fmd = (FichaAvaliacaoProposta) f;
					
					ProgramaModalidade m = fmd.getProposta().getModalidade();
					
					if(qtPropostasPorModalidade.containsKey(m)){
						qtPropostasPorModalidade.put(m, qtPropostasPorModalidade.get(m).intValue() + 1);
					}
				}
			}
		}
	}
	
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		
		linhas.add(new String[]{" Número/Ano", " Área de Avaliação " , " Modalidade "," Instituição de Ensino"," Situação "});
		
		for(AbstractFichaAvaliacao f : fichas){
			
			FichaAvaliacaoProposta fmd = (FichaAvaliacaoProposta) f;
			PropostaPrograma proposta = fmd.getProposta();
			
			String numeroAno = proposta.getNumeroAno();
			String area = proposta.getAreaAvaliacao().getNome();
			String situacao = proposta.getSituacao().getTipo().getNome();
			
			String nome = proposta.getModalidade().getNome();
			String nomeSigla = proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla();
	
			Date dataDisponivel = fmd.getPreenchimentoFicha().getDataDisponivel();
			
			String data = CalendarUtil.format(dataDisponivel, "dd/MM/yyyy");
			
			linhas.add(new String []{numeroAno,area,nome,nomeSigla,situacao,data});

		}
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	@Override
	public void carregarDadosListagem() throws Exception {
				
		fichas = fichaDao.findPropostasCursosNovosResultadoPublicado( checkNumeroAno ? obj.getNumero() : null,
															 checkNumeroAno ? obj.getAno() : null,
															 checkModalidade ? modalidade.getId() : null,
															 checkAreaAvaliacao ? areaAvaliacao.getId() : null,
															 checkIes ? obj.getIntituicaoEnsino().getInstituicao().getId() : null,
															 checkPeriodo ? dataInicial : null,
															 checkPeriodo ?  dataFinal : null,
															 tipoExibicaoRelatorio != null && tipoExibicaoRelatorio.compareToIgnoreCase("xls") == 0 ? null : getPaginacao());
		
		
		

	}
	
	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}


	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}


	public boolean isCheckModalidade() {
		return checkModalidade;
	}


	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}


	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}


	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}


	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}


	public ProgramaModalidade getModalidade() {
		return modalidade;
	}


	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}


	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}


	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}


	public Date getDataFinal() {
		return dataFinal;
	}


	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public String getAno() {
		return ano;
	}

	public void setAno(String ano) {
		this.ano = ano;
	}

	public List<AbstractFichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<AbstractFichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public Map<ProgramaModalidade, Integer> getQtPropostasPorModalidade() {
		return qtPropostasPorModalidade;
	}

	public void setQtPropostasPorModalidade(
			Map<ProgramaModalidade, Integer> qtPropostasPorModalidade) {
		this.qtPropostasPorModalidade = qtPropostasPorModalidade;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	
}
