package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import org.apache.commons.lang.StringUtils;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Regiao;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável pela geração do relatório de Pró Reitor
 * 
 * @author Rafael Santos
 *
 */
@Named
@SessionScoped
public class RelatorioProReitorMBean extends SucupiraMBean<RelatorioCoordenadorProgramaMBean>{

	public final static String TRANSACAO = "gestaoppg_consultas_RelatorioProReitor";
	public final static String FORM = "/coleta_online/relatorios/relatorioProReitor/formRelatorioProReitor";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioProReitor/relatorioProReitor";

	/** Nome usado para filtrar pelo nome da Instituição de Ensino */
	private String nomeIes;
	
	/** Nome usado para filtrar pelo nome do pró-reitor */
	private String nomeProReitor;
	
	/** Verifica se vai buscar pela Instituição de Ensino */
	private boolean checkIes;
	
	/** Verifica se vai buscar pelo nome do Pró-Reitor */
	private boolean checkProReitor;
	
	/** Lista com os pró-reitores */
	private List<ProReitor> proReitores;
	
	private Map<Long, String> emailProReitor;
	
	private Map<Long, String> telefoneProReitor;
	
	private Map<Long, EnderecoFisico> enderecosIes;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Indica se só será considerado IES com tenha programa ativo */
	private boolean considerarSomenteIesComProgramaAtivo;
	
	/** Indic a consulta de pró reitores */
	private String proReitorConsulta;
	
	public String iniciar(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM);
		
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		nomeIes = "";
		nomeProReitor = "";
		checkIes = false;
		checkProReitor = false;
		tipoExibicaoRelatorio = "html";
		considerarSomenteIesComProgramaAtivo = false;
		
		resetMapas();
		
		proReitores = new ArrayList<>();
	}
	
	/**
	 * Reseta os dados dos mapas de dados complementares
	 */
	private void resetMapas() {
		emailProReitor = new HashMap<>();
		telefoneProReitor = new HashMap<>();
		enderecosIes = new HashMap<>();
	}

	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkIes)
			ValidatorUtil.validateRequired(nomeIes, "Instituição de Ensino", lista);
		
		if (checkProReitor)
			ValidatorUtil.validateRequired(nomeProReitor, "Nome do Pró-Reitor", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Realiza a geração de relatótio
	 * 
	 * @return
	 * @throws IOException
	 */
	public String consultar() throws IOException{
		checkTransacao(TRANSACAO);
		
		if (!validate()){
			return null;
		}
		if(checkProReitor)
			if(StringUtils.isNumeric(nomeProReitor.replaceAll("[.-]", ""))) {
				proReitorConsulta = nomeProReitor.replaceAll("[.-]", "");
			}else {
				proReitorConsulta = nomeProReitor;
			}
		
		proReitores = getDao(ProReitorDao.class).findProReitorRelatorio(checkIes ? nomeIes : null, 
																		checkProReitor ? proReitorConsulta : null, 
																		considerarSomenteIesComProgramaAtivo);
		
		if(proReitores.isEmpty()){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			resetMapas();
			return null;
		}
		
		preencherMapasDadosComplementares(proReitores);
		
		if(tipoExibicaoRelatorio.equals("xls")){
			return gerarXLS(proReitores);
		}
		
		return redirect(RELATORIO);
	}

	/**
	 * Preenche os mapas de ligação com os dados complementares do relatório
	 * @param proReitores
	 */
	private void preencherMapasDadosComplementares(List<ProReitor> proReitores) {
		List<Long> idsIes = new ArrayList<>();
		List<Long> idsPessoaProReitor = new ArrayList<>();
		
		for(ProReitor pr : proReitores){
			idsIes.add(pr.getSuperPapel().getPessoa().getId());
			idsPessoaProReitor.add(pr.getSubPapel().getPessoa().getId());
		}
		
		emailProReitor = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoaProReitor, TipoFinalidadeEndereco.CONTATO);
		telefoneProReitor = getDao(TelefoneDao.class).findMapaTelefonesByPessoa(idsPessoaProReitor, TipoFinalidadeEndereco.CONTATO);
		enderecosIes = getDao(EnderecoFisicoDao.class).findPrincipalByPessoaProjetado(idsIes, TipoFinalidadeEndereco.CONTATO);
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS(List<ProReitor> proReitores) throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{
					"Código da IES",
					"Código e-Mec",
					"CNPJ",
					"Sigla IES", 
					"Instituição de Ensino",
					"Status Jurídico",
					"Pró-Reitor(a)", 
					"CPF",
					"E-mail", 
					"Telefone", 
					"Bolsa de Produtividade e Pesquisa",
					"CEP",
					"Logradouro",
					"Número Logradouro",
					"Complemento",
					"Bairro",
					"Município",
					"UF",
					"Região",
					"Natureza Jurídica",
					"an_igc",
					"nr_continuo_igc",
					"nr_faixa_igc",
					"nr_latitude",
					"nr_longitude"
		});
		
		if(!proReitores.isEmpty()){
			
			for(ProReitor pr : proReitores){
				EnderecoFisico endereco = enderecosIes.get(pr.getInstituicaoEnsino().getId());
				if(endereco == null){
					endereco = new EnderecoFisico();
					endereco.setMunicipio(new Municipio());
					endereco.getMunicipio().setUf(new Uf());
					endereco.getMunicipio().getUf().setRegiao(new Regiao());
				}
				linhas.add(new String[]{ 
						getValue(pr.getInstituicaoEnsino().getCdInstituicaoCapes()),
						getValue(pr.getInstituicaoEnsino().getCdInstituicaoEnsino()),
						getValue(pr.getInstituicaoEnsino().getDsIdentificadorRegistrado()),
						pr.getInstituicaoEnsino().getSgInstituicaoEnsino(),
						pr.getInstituicaoEnsino().getNmPessoa(),
						pr.getInstituicaoEnsino().getDsStatusJuridico(),
						pr.getSubPapel().getPessoa().getNmPessoa(),
						pr.getSubPapel().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
						getEmailProReitor(pr.getSubPapel().getPessoa().getId()),
						getTelefoneProReitor(pr.getSubPapel().getPessoa().getId()),
						getValue(pr.getSicaBolsaPessoa().getSicaBolsa().getCategoria()),
						getValue(endereco.getNrCep()), 
						getValue(endereco.getDsLogradouro()), 
						getValue(endereco.getDsNumeroEndereco()),
						getValue(endereco.getDsComplemento()), 
						getValue(endereco.getNmBairro()), 
						getValue(endereco.getMunicipio().getNmMunicipio()), 
						getValue(endereco.getMunicipio().getUf().getNmUf()),
						getValue(endereco.getMunicipio().getUf().getRegiao().getNmRegiao()), 
						getValue(TipoStatusJuridico.getDenominacaoById(pr.getInstituicaoEnsino().getCsStatusJuridico())), 
						getValue(pr.getInstituicaoEnsino().getAnIgc()),
						getValue(pr.getInstituicaoEnsino().getNrContinuoIgc()),
						getValue(pr.getInstituicaoEnsino().getNrFaixaIgc()),
						getValue(pr.getInstituicaoEnsino().getNrLatitude()),
						getValue(pr.getInstituicaoEnsino().getNrLongitude())
				});
			}
		}
		
				
		realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhas, "relatorio_pro_reitor"), "xlsx", "relatorio_pro_reitor");
		
		return null;
	}
	
	public String getEmailProReitor(long idPessoaProReitor){
		return getValue(emailProReitor.get(idPessoaProReitor));
	}
	
	public String getTelefoneProReitor(long idPessoaProReitor){
		return getValue(telefoneProReitor.get(idPessoaProReitor));
	}
	
	private String getValue(Object obj){
		if(obj != null){
			if(obj instanceof String){
				return (String)obj;
			}else{
				return obj.toString();
			}
		}
		return "";
	}
	
	public String getNomeIes() {
		return nomeIes;
	}
	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}
	public String getNomeProReitor() {
		return nomeProReitor;
	}
	public void setNomeProReitor(String nomeProReitor) {
		this.nomeProReitor = nomeProReitor;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckProReitor() {
		return checkProReitor;
	}

	public void setCheckProReitor(boolean checkProReitor) {
		this.checkProReitor = checkProReitor;
	}

	public List<ProReitor> getProReitores() {
		return proReitores;
	}

	public void setProReitores(List<ProReitor> proReitores) {
		this.proReitores = proReitores;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isConsiderarSomenteIesComProgramaAtivo() {
		return considerarSomenteIesComProgramaAtivo;
	}

	public void setConsiderarSomenteIesComProgramaAtivo(boolean considerarSomenteIesComProgramaAtivo) {
		this.considerarSomenteIesComProgramaAtivo = considerarSomenteIesComProgramaAtivo;
	}
	
}
