package br.gov.capes.sucupira.minter_dinter.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.minter_dinter.dao.RelatorioProjetoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CursoRelatorioGeralProjetoDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.RelatorioGeralProjetoDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;

/**
 * Entidade responsável pela geração de relatório de propostas Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class RelatorioPropostasMinterDinter  extends ProgramaIesMBean<PropostaMinterDinter> {

	private static final String CONSULTA = "/gestao_minter_dinter/relatorios/formRelListagemProposta.xhtml";
	
	private static final String TRANSACAO = "minterDinter_relatorioAcompanhamento";

	/** Responsável pelas consultas referentes a proposta Minter/Dinter */
	@Inject
	private RelatorioProjetoMinterDinterDao dao;
	
	/** Filtros utilizados na consulta */
	private boolean checkNumeroAno;
	private boolean checkPrograma;
	private boolean checkIesPromotora;
	private boolean checkCoordIesPromotora;
	private boolean checkIesReceptora;
	private boolean checkCoordIesReceptora;
	private boolean checkAreaAvaliacao;
	
	/** Indica o número da proposta */
	private String numero;
	
	/** Indica o ano da proposta */
	private String ano;
	
	/** Representa a situação da proposta */
	private TipoSituacaoProjeto situacao;

	/** Indica uma lista de situação referente a proposta Minter/Dinter */
	private List<TipoSituacaoProjeto> situacoes;

	/** Indica a data de início da proposta */
	private Date dataInicial;
	
	/** Indica a data de fim da proposta */
	private Date dataFinal;
	
	/** Representa a área de avaliação */
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa uma lista de conceitos seleciondos */
	private List<String> conceitosSelecionados;

	/** Indica os resultados da consulta */
	private List<RelatorioGeralProjetoDTO> resultadoConsulta;

	private boolean checkSituacao;

	private boolean checkPeriodo;

	/** Representa o conceito de curso */
	private String conceitoCurso;

	private boolean checkConceito;

	
	/**
	 * Responsável por inicializar os dados
	 * 
	 * @throws DAOException
	 */
	@PostConstruct
	public void reset() throws DAOException{
		
		obj = new PropostaMinterDinter();
		obj.inicializaDados();
		areaAvaliacao = new AreaAvaliacao();
		
		checkNumeroAno = false;
		checkPrograma = false;
		checkIesPromotora = false;
		checkIesReceptora = false;
		checkAreaAvaliacao = false;
		checkSituacao = false;
		checkPeriodo = false;
		checkConceito = false;
		
		numero = null;
		ano = null;

		situacao = new TipoSituacaoProjeto();
		situacoes = dao.findAll(TipoSituacaoProjeto.class,"nome","ASC");
		resultadoConsulta = new ArrayList<RelatorioGeralProjetoDTO>();
		conceitosSelecionados = new ArrayList<>();
		
		
		dataInicial = null;
		dataFinal = null;

		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);
		
	}
	
	/**
	 * Responsável por iniciar a consulta
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String inicioConsulta() throws DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		
		return CONSULTA;
	}
	
	/**
	 * Método responsável por validar os campos obrigatórios da consulta
	 * 
	 * @return
	 * @throws DAOException
	 */
	private boolean validaConsulta() throws DAOException{
		
		ListaMensagens listaMensagens = new ListaMensagens();
		
		if(checkNumeroAno){

			if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
			
				try{
					Long numeroLong = Long.valueOf(numero);
					Long anoLong = Long.valueOf(ano);
					
					if(ValidatorUtil.isEmpty(numeroLong) || ValidatorUtil.isEmpty(anoLong))
						listaMensagens.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número/Ano");
					
					obj.setNumeroProposta(numeroLong);
					obj.setAnoProposta(anoLong);
				}
				catch(NumberFormatException e){
					
				}
			}
			else{
				listaMensagens.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número/Ano");
			}
		}

		if(checkIesPromotora){
			ValidatorUtil.validateRequired(obj.getIesPromotora(), "Instituição de Ensino Promotora", listaMensagens);
		}
		
		if(checkIesReceptora){
			ValidatorUtil.validateRequired(obj.getIesReceptora(), "Instituição de Ensino Receptora", listaMensagens);
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequired(obj.getPrograma().getNome(), "Programa", listaMensagens);
		}
		
		if(checkSituacao){
			
			if(ValidatorUtil.isEmpty(situacao))
				listaMensagens.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Situação");
			else{
				situacao = dao.findByPrimaryKey(TipoSituacaoProjeto.class,situacao.getId());
			}
		}
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", listaMensagens);
		}
		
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
		
		if(checkConceito)
			ValidatorUtil.validateRequiredFiltroBusca(conceitosSelecionados, "Nota do Curso", listaMensagens);
		
		
		addMensagens(listaMensagens);
		
		return listaMensagens.isEmpty();
	}
	
	/**
	 * Método responsável por realizar a consulta referenta as propostas Minter/Dinter no 
	 * formato xls
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{

		if(!validaConsulta()){
			resultadoConsulta = new ArrayList<RelatorioGeralProjetoDTO>();
			return null;
		}
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(resultadoConsulta)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);
			return null;
		}
		
		return gerarXLS();
	}
	
	/**
	 * Método responsável por gerar o relatório no formato xls de proposta Minter/Dinter
	 * 
	 * @return
	 * @throws ParseException
	 * @throws IOException
	 */
	private String gerarXLS() throws ParseException, IOException {
	
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Projeto/Ano" , " Projeto " , " Ano",  "Código do Programa"," Nome do Programa ", "Tipo do Projeto", "Área de Avaliação", "Área Básica",
				"Grande Área", "Modalidade", "Nível", "Nota", "Associação?", "Instituições Associadas", "Instituição Promotora",
				"Sigla Instituição Promotora", "Município Instituição Promotora", "UF Instituição Promotora", "Região Instituição Promotora",
				"Instituição Receptora", "Sigla Instituição Receptora", "Município Instituição Receptora", "UF Instituição Receptora", "Região Instituição Receptora",
				"País Instituição Receptora", "Situação do Projeto", "Situação da Ficha", "Aprovado pela Comissão de Avaliação?", 
				"Data da Análise de Mérito", "Data da Publicação da Análise", "Solicitou Reconsideração?", 
				"Aprovado pela Comissão de Reconsideração?", "Data da Reconsideração", 
				"Data da Publicação - Reconsideração", "Solicitou Diligência Técnica?", "Situação da Solicitação de Diligência Técnica", "Pró-reitor Promotora", 
				"Identificador - Pró-reitor Promotora", "E-mail - Pró-reitor Promotora", "Telefone - Pró-reitor Promotora", "Coordenador Promotora", 
				"Identificador - Coordenador Promotora", "E-mail - Coordenador Promotora", "Telefone - Coordenador Promotora", "Pró-reitor Receptora", 
				"Identificador - Pró-reitor Receptora", "E-mail - Pró-reitor Receptora", "Telefone - Pró-reitor Receptora", "Coordenador Receptora", 
				"Identificador - Coordenador Receptora", "E-mail - Coordenador Receptora", "Telefone - Coordenador Receptora"});
		
		for(RelatorioGeralProjetoDTO projeto : resultadoConsulta){
			
			String nivelCursos = "";
			String notaCursos = "";
			String iesAssociadas = "";
			String aprovadoAvaliacao = "";
			String aprovadoReconsideracao = "";
			boolean isAssociacao = ValidatorUtil.isNotEmpty(projeto.getInstituicoesAssociadas());
			boolean existeIesReceptora = ValidatorUtil.isNotEmpty(projeto.getIesReceptora());
			boolean existeCoordReceptora = ValidatorUtil.isNotEmpty(projeto.getCoordenadorReceptora());
			
			for (CursoRelatorioGeralProjetoDTO curso : projeto.getCursos()){
				if (nivelCursos.equals("")) {
					nivelCursos = curso.getNivel();
				} else {
					if (nivelCursos.equals("DO")){
						if (curso.getNivel().equals("ME"))
							nivelCursos = "ME/DO";
						if(curso.getNivel().equals("MF"))
							nivelCursos = "MF/DO";
					} else
						nivelCursos += "/" + curso.getNivel();
				}
				
				if (notaCursos.equals(""))
					notaCursos = curso.getConceito();
				else
					if(Integer.parseInt(curso.getConceito()) > Integer.parseInt(notaCursos))
						notaCursos = curso.getConceito();
			}
			
			if(!projeto.getAprovadoMestradoAvaliacao().equals("-"))
				aprovadoAvaliacao = projeto.getAprovadoMestradoAvaliacao();
			else if(!projeto.getAprovadoDoutoradoAvaliacao().equals("-"))
				aprovadoAvaliacao = projeto.getAprovadoDoutoradoAvaliacao();
			else
				aprovadoAvaliacao = "-";
			
			if(!projeto.getAprovadoMestradoReconsideracao().equals("-"))
				aprovadoReconsideracao = projeto.getAprovadoMestradoReconsideracao();
			else if(!projeto.getAprovadoDoutoradoReconsideracao().equals("-"))
				aprovadoReconsideracao = projeto.getAprovadoDoutoradoReconsideracao();
			else
				aprovadoReconsideracao = "-";
			
			if (isAssociacao){
				for (String ies : projeto.getInstituicoesAssociadas()){
					if (iesAssociadas.equals(""))
						iesAssociadas = ies;
					else
						iesAssociadas += ", "+ies;
				}
			}
			
			linhas.add(new String []{String.valueOf(projeto.getNumero()) + "/" + String.valueOf(projeto.getAno()), String.valueOf(projeto.getNumero()), 
					String.valueOf(projeto.getAno()), projeto.getCodigoPrograma(), projeto.getNomePrograma(), projeto.getTipoProjeto(), projeto.getAreaAvaliacao(), 
					projeto.getAreaConhecimento(), projeto.getGrandeArea(), projeto.getModalidade(), nivelCursos, notaCursos,isAssociacao ? "SIM" : "NÃO", iesAssociadas, 
					projeto.getIesPromotora().getNome(),projeto.getIesPromotora().getSigla(), projeto.getIesPromotora().getMunicipio(), projeto.getIesPromotora().getUf(), 
					projeto.getIesPromotora().getRegiao(),
					existeIesReceptora ? projeto.getIesReceptora().getNome() : "",
					existeIesReceptora ? projeto.getIesReceptora().getSigla() : "", 
					existeIesReceptora ? projeto.getIesReceptora().getMunicipio() : "", 
					existeIesReceptora ? projeto.getIesReceptora().getUf() : "",
					existeIesReceptora ? projeto.getIesReceptora().getRegiao() : "",
					existeIesReceptora ? projeto.getIesReceptora().getPais() : "", 
					projeto.getSituacao(), projeto.getSitucaoFicha(), aprovadoAvaliacao, 
					projeto.getDataAvaliacaoArea(), projeto.getDataPublicacaoAvaliacao(), projeto.getSolicitouReconsideracao(), aprovadoReconsideracao, 
					projeto.getDataReconsideracaoArea(), projeto.getDataPublicacaoReconsideracao(), 
					projeto.getSolicitouDiligencia(), projeto.getSituacaoDiligencia(),
					projeto.getIesPromotora().getProReitor().getNome(), projeto.getIesPromotora().getProReitor().getIdentificador(), 
					projeto.getIesPromotora().getProReitor().getEmail(), projeto.getIesPromotora().getProReitor().descricaoTelefone(), 
					projeto.getCoordenadorPromotora().getNome(), projeto.getCoordenadorPromotora().getIdentificador(), projeto.getCoordenadorPromotora().getEmail(),
					projeto.getCoordenadorPromotora().descricaoTelefone(),
					existeIesReceptora ? projeto.getIesReceptora().getProReitor().getNome() : "",
					existeIesReceptora ? projeto.getIesReceptora().getProReitor().getIdentificador() : "", 
					existeIesReceptora ? projeto.getIesReceptora().getProReitor().getEmail() : "",
					existeIesReceptora ? projeto.getIesReceptora().getProReitor().descricaoTelefone() : "", 
					existeCoordReceptora ? projeto.getCoordenadorReceptora().getNome() : "", 
					existeCoordReceptora ? projeto.getCoordenadorReceptora().getIdentificador() : "",
					existeCoordReceptora ? projeto.getCoordenadorReceptora().getEmail() : "",
					existeCoordReceptora ? projeto.getCoordenadorReceptora().descricaoTelefone() : ""});
			
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
	}

	/**
	 * Método responsável por carregar os dados da listagem
	 */
	@Override
	public void carregarDadosListagem() throws Exception {
		resultadoConsulta = dao.relatorioListagemPropostas( checkNumeroAno ? obj.getNumeroProposta() : null,
									   checkNumeroAno ? obj.getAnoProposta() : null,
									   checkPrograma ? obj.getPrograma().getNome() : null,
									   checkIesPromotora ? obj.getIesPromotora().getId() : null,
									   checkIesReceptora ? obj.getIesReceptora().getId() : null,
									   checkAreaAvaliacao ? areaAvaliacao.getId() : null,
									   checkConceito ? conceitosSelecionados : null,
									   checkSituacao ? situacao.getId() : null,
									   checkPeriodo ? dataInicial : null,
									   checkPeriodo ? dataFinal : null);
	}
	
	/**
	 * Adiciona um conceito a lista do filtro
	 */
	public void adicionarConceito(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(conceitoCurso, "Nota do Curso", lista);
		
		if(lista.isEmpty()){
			for (String c : conceitosSelecionados){
				if (c.equals(conceitoCurso)){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Nota do Curso");
					break;
				}
			}
		}
		
		if(lista.isEmpty()){
			conceitosSelecionados.add(conceitoCurso);
			checkConceito = true;
			conceitoCurso = "1";
		}
		
		addMensagens(lista);
	}
	
	/**
	 * Remove um conceito da lista do filtro
	 * 
	 * @param valorConceito
	 */
	public void removerConceito(String valorConceito){
		for (String c : conceitosSelecionados){
			if (c.equals(valorConceito)){
				conceitosSelecionados.remove(c);
				break;
			}
		}
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckIesPromotora() {
		return checkIesPromotora;
	}

	public void setCheckIesPromotora(boolean checkIesPromotora) {
		this.checkIesPromotora = checkIesPromotora;
	}

	public boolean isCheckCoordIesPromotora() {
		return checkCoordIesPromotora;
	}

	public void setCheckCoordIesPromotora(boolean checkCoordIesPromotora) {
		this.checkCoordIesPromotora = checkCoordIesPromotora;
	}

	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}

	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}

	public boolean isCheckCoordIesReceptora() {
		return checkCoordIesReceptora;
	}

	public void setCheckCoordIesReceptora(boolean checkCoordIesReceptora) {
		this.checkCoordIesReceptora = checkCoordIesReceptora;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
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

	public TipoSituacaoProjeto getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProjeto situacao) {
		this.situacao = situacao;
	}

	public List<TipoSituacaoProjeto> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<TipoSituacaoProjeto> situacoes) {
		this.situacoes = situacoes;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public List<String> getConceitosSelecionados() {
		return conceitosSelecionados;
	}

	public void setConceitosSelecionados(List<String> conceitosSelecionados) {
		this.conceitosSelecionados = conceitosSelecionados;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}

	public boolean isCheckConceito() {
		return checkConceito;
	}

	public void setCheckConceito(boolean checkConceito) {
		this.checkConceito = checkConceito;
	}
}
