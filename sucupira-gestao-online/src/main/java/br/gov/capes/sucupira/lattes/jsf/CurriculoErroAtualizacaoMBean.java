package br.gov.capes.sucupira.lattes.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.lattes.dao.CurriculoErroAtualizacaoDao;
import br.gov.capes.sucupira.lattes.dominio.CurriculoErroAtualizacao;
import br.gov.capes.sucupira.lattes.negocio.PacoteAtualizacaoLattes;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorCurriculoErroAtualizacao;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorSincronizacaoCurriculoLattes;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Bean utilizado para gerenciar os erros de atualização de currículo lattes
 * @author Rafael Amorim
 *
 */
@SucupiraScoped
public class CurriculoErroAtualizacaoMBean extends SucupiraMBean<CurriculoErroAtualizacao> {
	
	private static final String LIST = "/gestao_gerente_dti/lattes/listaCurriculosErro";
	
	private static String TRANSACAO = "";
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private CurriculoErroAtualizacaoDao dao;
	
	@Inject
	private ProcessadorCurriculoErroAtualizacao processadorCurriculoErroAtualizacao;
	
	@Inject
	private ProcessadorSincronizacaoCurriculoLattes processadorSincronizacaoLattes;
	
	private List<CurriculoErroAtualizacao> errosAtualizacao;
	
	private int maximoErros;
	
	/** Mapa com os IDs de pessoas e as quantidades de erros do tipo ATUALIZACAO_CURRICULO */
	private Map<Long, Long> totalErros;
	
	@PostConstruct
	private void init() throws Exception {
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		maximoErros = 5;
		carregarDadosListagem();
		
	}
	
	public void carregarDadosListagem() throws Exception {
		
		List<String> listaMotivos = new ArrayList<>();
		listaMotivos.add(CurriculoErroAtualizacao.ATUALIZACAO_CURRICULO);
		
		errosAtualizacao = dao.getErrosAgrupados(controladorPaginacao.getPaginacao(), listaMotivos);
		totalErros = dao.getTotalErrosPorPessoas();
		
	}
	
	public String atualizarCurriculos() throws Exception {
		
		PacoteAtualizacaoLattes pacote = new PacoteAtualizacaoLattes();
		pacote.setUsuario(getUsuarioLogado());
		pacote.setEmailErro(ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO));
		
		int contador = 1; 
		for (int i = errosAtualizacao.size() - 1; i > 0; i--) {
					
			CurriculoErroAtualizacao er = errosAtualizacao.get(i);
			
			if (maximoErros > 0 && contador > maximoErros)
				break;
			
			try {
				processadorSincronizacaoLattes.atualizarCurriculo(er.getPessoa(), pacote, false);
				processadorCurriculoErroAtualizacao.remover(er.getPessoa());
			} catch (Exception e) {
				contador++;
				processadorCurriculoErroAtualizacao.cadastrar(er.getPessoa(), getUsuarioLogado().getLogin(), null);
				e.printStackTrace();
			}
			
		}
		
		carregarDadosListagem();
		
		return LIST;
	}
	
	public String atualizarCurriculo() {
		long idPessoa = getParameterLong("id_pessoa");
		PessoaFisica pessoa = new PessoaFisica(idPessoa);
		
		PacoteAtualizacaoLattes pacote = new PacoteAtualizacaoLattes();
		pacote.setUsuario(getUsuarioLogado());
		pacote.setEmailErro(ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO));
		
		try {
			processadorSincronizacaoLattes.atualizarCurriculo(pessoa, pacote, true);
			
			processadorCurriculoErroAtualizacao.remover(pessoa);
			
		} catch (Exception e) {
			processadorCurriculoErroAtualizacao.cadastrar(pessoa, getUsuarioLogado().getLogin(), CurriculoErroAtualizacao.ATUALIZACAO_INDIVIDUAL);
			
			if (e.getMessage().equals(CurriculoErroAtualizacao.IDENTIFICADOR_INCORRETO) || e.getMessage().equals(CurriculoErroAtualizacao.SEM_IDENTIFICADOR))
				addMensagemErro("O Identificador lattes do docente não foi encontrado. Caso o docente possua Currículo Lattes, solicitamos o envio do número identificador para o e-mail sucupira.coleta@capes.gov.br.");
			else
				addMensagemErro("Ocorreu um erro ao tentar atualizar o currículo. Por favor, tente novamente.");
			
			e.printStackTrace();
			return null;
		}
		
		addMensagemInformacao("Currículo atualizado com sucesso.");
		return null;
	}

	public List<CurriculoErroAtualizacao> getErrosAtualizacao() {
		return errosAtualizacao;
	}

	public void setErrosAtualizacao(List<CurriculoErroAtualizacao> errosAtualizacao) {
		this.errosAtualizacao = errosAtualizacao;
	}
	
	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public Map<Long, Long> getTotalErros() {
		return totalErros;
	}

	public void setTotalErros(Map<Long, Long> totalErros) {
		this.totalErros = totalErros;
	}

	public int getMaximoErros() {
		return maximoErros;
	}

	public void setMaximoErros(int maximoErros) {
		this.maximoErros = maximoErros;
	}
	
}
