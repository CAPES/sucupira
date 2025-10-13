package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import javax.enterprise.inject.spi.BeanManager;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.SeletorDinamico;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;
import br.gov.capes.sucupira.coletaonline.producao.seletores.validador.DescritorSeletorValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProducaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaInstituicaoEnsinoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Verificador de pendências para a categoria Produção Intelectual
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaProducaoIntelectual extends AbstractExecutorVerificacaoPendencia {
	
	public static final List<String> EXTENSAO_VALIDAS = Arrays.asList("doc", "docx", "xls", "xlsx", "ppt", "pptx", "jpg", "jpeg", "png", "gif", "pdf", "zip", "rar", "html", "mp4", "webm", "txt");
	
	@Inject
	private ProducaoColetaDao producaoDao;
	
	@Inject
	private FormularioProducaoDao formularioDao;
	
	@Inject
	private DiscenteColetaDao discenteColetaDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoColetaDao programaInstituicaoEnsinoColetaDao;
	
	@Inject
	private DadosColetaDao dadosColetaDao;
	
	@Inject 
	TrabalhoConclusaoProducaoDao trabalhoProducaoDao;
	
	@Inject
	private BeanManager beanManager;
	
	@Inject
	private ArquivoMBean arquivoMbean;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.PRODUCAOINTELECTUAL;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() throws Exception {
		
		List<Producao> producoes = producaoDao.findByPrograma(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());
		
		if(isNotEmpty(producoes)){
			
			HashMap<Long, FormularioProducao> mapFormulario = null;
			HashMap<Long, List<ListaValorItemFormulario>> mapListaValorItem = null;
			if(!ValidatorUtil.isEmpty(producoes)){
				mapFormulario = producaoDao.findDadosFormulario(CollectionUtil.getIds(producoes));
				if(!mapFormulario.isEmpty()) {
					mapListaValorItem = formularioDao.findListaValorItemFormularioByTipoSubTipoProducao(SucupiraUtil.getIdsObjetos(mapFormulario.values()), 0, 0);
				}
			}
			
			InformacoesContextoEnvioColeta info = preencherInformacoesContextoEnvioColeta(producoes);
			
			for(Producao producao : producoes){
				
				Pendencia pendencias = criarPendencia(producao.getNome().toUpperCase(), 
													isProgramaEmRede() ? producao.getInstituicaoEnsino().getSgInstituicaoEnsino() : null,
													producao);
				
				producao.setFormulario(mapFormulario.get(producao.getId()));
				
				validateDadosObrigatorios(producao, mapListaValorItem, pendencias);
				
				validateAutoresProducao(info, producao, pendencias);
				
				validateTipoSubTipoProducao(producao, pendencias);
				
				validateContextoProducao(producao, pendencias);
				
				validateVinculoIes(info, producao, pendencias);
				
				validateTrabalhoConclusaoProducao(producao, pendencias);
				
				addPendencia(pendencias);
			}

		}
		
	}

	/**
	 * Preenche os dados necessários para a validação
	 * @param producoes
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInformacoesContextoEnvioColeta(List<Producao> producoes) {
		
		HashSet<Long> idsPessoa = new HashSet<Long>(); 
		HashSet<Long> idsRelacionamento = new HashSet<Long>(); 
		for(Producao producao : producoes){
			if(isNotEmpty(producao.getAutores())){
				for(AutorProducao autor : producao.getAutores()){
					if(isNotEmpty(autor.getRelacionamento())){
						if(autor.getRelacionamento().isDiscente()){
							idsPessoa.add(autor.getRelacionamento().getPessoaFisica().getId());
						}else{
							idsRelacionamento.add(autor.getRelacionamento().getId());
						}
					}
				}
			}
		}
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		if(isNotEmpty(idsPessoa)){
			info.setDatasPessoaPrograma(discenteColetaDao.findDiscentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario()));
		}
		if(isNotEmpty(idsRelacionamento)){
			info.setDatasRelacionamentoPrograma(dadosColetaDao.findDatasPrograma(idsRelacionamento, getIdPrograma()));
		}
		
		info.setListaProgramaIes(programaInstituicaoEnsinoColetaDao.findGeralProjetado(getAnoBaseCalendario(),  getIdPrograma()));
		if (ValidatorUtil.isNotEmpty(info.getListaProgramaIes())){
			info.setInstituicoesParticipantes(new ArrayList<InstituicaoEnsino>());
			for (ProgramaInstituicaoEnsino pIes : info.getListaProgramaIes()){
				info.getInstituicoesParticipantes().add(pIes.getInstituicaoEnsino());
			}
		}
		
		return info;
	}

	/**
	 * Valida se os campos obrigatórios estão preenchidos
	 * @param info
	 * @param producao
	 * @param listaValorItem 
	 * @param pendencias
	 * @throws Exception 
	 * @throws ClassNotFoundException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private void validateDadosObrigatorios(Producao producao, HashMap<Long, List<ListaValorItemFormulario>> mapListaValorItem, Pendencia pendencias) throws Exception {
		
		if(!producao.isConsistente()){
			pendencias.addMensagemErro("A produção encontra-se inconsistente.");
		}else{
			
			ListaMensagens lista = new ListaMensagens();
			
			ValidatorUtil.validateRequired(producao.getNome(), "Nome", lista);
			ValidatorUtil.validateRequired(producao.getDataProducao(), "Data da Publicação", lista);
			ValidatorUtil.validateRequired(producao.getAutores(), "Autores", lista);
			ValidatorUtil.validateRequired(producao.getTipo(), "Tipo de Produção", lista);
			ValidatorUtil.validateRequired(producao.getSubtipo(), "Subtipo de Produção", lista);

			if(ValidatorUtil.isEmpty(producao.getFormulario()) || !producao.getFormulario().isAtivo()){
				pendencias.addMensagemErro("O formulário de produção relacionado à produção intelectual não existe.");
			}else{

				List<ItemFormularioProducao> itensFormulario = formularioDao.findItens(producao.getFormulario().getId());
				
				FormularioProducao formBanco = new FormularioProducao();
				formBanco.setItens(itensFormulario);
				formBanco.removerCondicionaisFalso();
				
				for(ItemFormularioProducao item : formBanco.getItens()) {
					for (ItemFormularioProducao itemProducao : producao.getFormulario().getItens()) {
						if (item.getId() == itemProducao.getId()) {
							item = itemProducao;
							break;
						}
					}
					validateValorItemFormularioProducao(item, mapListaValorItem, lista, pendencias, producao);
				}
			}
			
			
			
			if(!lista.isEmpty()){
				pendencias.addMensagemErro("Há dados obrigatórios que não foram informados.");
			}
		}
	}

	/**
	 * Valida os autores da produção
	 * @param info
	 * @param producao
	 * @param pendencias
	 */
	private void validateAutoresProducao(InformacoesContextoEnvioColeta info, Producao producao, Pendencia pendencias) {
		boolean addMensagem = false;
		
		// Indica se na lista de autores há algum com categoria, pois toda produção deve possuir pelo menos um autor com categoria
		boolean possuiAutorComCategoria = false;
		
		for(AutorProducao autor : producao.getAutores()){
			
			if(autor.getRelacionamento().getId() > 0){
				possuiAutorComCategoria = true;
				addMensagem = false;
				
				if(autor.getRelacionamento().isDiscente()){
					addMensagem = !info.isEntidadeAtiva(autor.getRelacionamento().getPessoaFisica(), getAnoBaseCalendario());
				} else if(autor.getRelacionamento().isEgresso()) {

                    Date dataTitulacaoEgresso = autor.getEgresso().getDataTitulacao();
                    boolean validaDataInicialEgresso = CalendarUtil.getAno(dataTitulacaoEgresso) <= CalendarUtil.getAno(producao.getDataProducao());

                    if( ! validaDataInicialEgresso ) {
                        pendencias.addMensagemErro("A data de titulação do egresso "+ autor.getRelacionamento().getPessoa().getNmPessoa() + ", deve ser anterior à data da produção intelectual.");
                    }

                } else {
				    addMensagem = !info.isEntidadeAtiva(autor.getRelacionamento(), getAnoBaseCalendario());
				}
				
				if(addMensagem){
					pendencias.addMensagemErro("O autor " +
							TipoRelacionamentoPessoa.getTipoDescricao(autor.getRelacionamento().getTipoRelacionamento().getId()).toLowerCase() + 
							" "+ autor.getRelacionamento().getPessoa().getNmPessoa() +
							" encontra-se inativo ou não pertence ao programa" +
							(autor.getRelacionamento().isParticipanteExterno() ? " ou não possui tipos de participação": "") + 
							" no período coletado de "+getAnoBaseCalendario()+".");
				}
				
			}else{

				ListaMensagens lista = new ListaMensagens();
				ValidatorUtil.validateRequired(autor.getNome(), "Nome", lista);
				ValidatorUtil.validateRequired(autor.getNomeAbntAutor(), "Abreviatura", lista);
				ValidatorUtil.validateRequired(autor.getPais(), "Nacionalidade", lista);
				ValidatorUtil.validateRequired(autor.getAreaConhecimento(), "Área de Conhecimento", lista);
				ValidatorUtil.validateRequired(autor.getNaturezaAtuacao(), "Natureza da Atuação", lista);
				
				if(!lista.isEmpty()){
					pendencias.addMensagemErro("Há dados obrigatórios que não foram informados para o autor com número de ordem "+autor.getNumeroOrdem()+".");
				}
			}
			
			List<AutorProducao> at = (List<AutorProducao>) CloneUtil.cloneCloneable(producao.getAutores());
			at.remove(autor);
			
			for(int i=0; i <at.size(); i++) {
				if(ValidatorUtil.isNotEmpty(at.get(i).getPessoa())) {
					if(autor.getPessoa().getId() == at.get(i).getPessoa().getId()) {
						pendencias.addMensagemErro("O autor " + autor.getNome() + " já se encontra associado a produção intelectual em outra categoria. É necessário manter apenas uma categoria da mesma pessoa associada a produção intelectual.");
					}
				}
			}
		}
		
		if (!possuiAutorComCategoria)
			pendencias.addMensagemErro("Associe pelo menos um autor que tenha vínculo com o Programa.");
	}

	/**
	 * Valida o tipo e o subtipo da produção
	 * @param info
	 * @param producao
	 * @param pendencias
	 */
	private void validateTipoSubTipoProducao(Producao producao, Pendencia pendencias) {
		/* Verifica se o tipo da produção foi removido. */
		if(isNotEmpty(producao.getTipo()) && producao.getTipo().getDataFim() != null)
			pendencias.addMensagemErro("O tipo da produção relacionado é produção intelectual não existe.");
		
		/* Verifica se o subtipo da produção foi removido. */
		if(isNotEmpty(producao.getSubtipo()) && !producao.getSubtipo().isAtivo())
			pendencias.addMensagemErro("O subtipo da produção relacionado é produção intelectual não existe.");
	}

	/**
	 * Valida o contexto da Produção
	 * @param producao
	 * @param pendencias
	 */
	private void validateContextoProducao(Producao producao, Pendencia pendencias) {
		if(isNotEmpty(producao.getAreaConcentracao()) && CalendarUtil.getAno(producao.getAreaConcentracao().getDataInclusao()) > producao.getAno()){
			pendencias.addMensagemErro(String.format(	"A área de concentração associada a produção tem ano de início %s posterior ao ano da produção %s.", 
														CalendarUtil.getAno(producao.getAreaConcentracao().getDataInclusao()),
														producao.getAno()));
		}
		if(isNotEmpty(producao.getLinhaPesquisa()) && CalendarUtil.getAno(producao.getLinhaPesquisa().getDhInicio()) > producao.getAno()){
			pendencias.addMensagemErro(String.format(	"A linha de pesquisa associada a produção tem ano de início %s posterior ao ano da produção %s.", 
														CalendarUtil.getAno(producao.getLinhaPesquisa().getDhInicio()),
														producao.getAno()));
		}
		if(isNotEmpty(producao.getProjeto()) && CalendarUtil.getAno(producao.getProjeto().getDataInicio()) > producao.getAno()){
			pendencias.addMensagemErro(String.format(	"O projeto de pesquisa associado a produção tem ano de início %s posterior ao ano da produção %s.", 
														CalendarUtil.getAno(producao.getProjeto().getDataInicio()),
														producao.getAno()));
		}
	}
	
	/**
	 * Valida os valores dos itens de formulário
	 * @param listaValorItem 
	 * @param valor
	 * @param lista
	 * @param pendencias
	 * @param info
	 * @throws Exception 
	 * @throws ClassNotFoundException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private void validateValorItemFormularioProducao(ItemFormularioProducao item, HashMap<Long, List<ListaValorItemFormulario>> mapListaValorItem, ListaMensagens lista, Pendencia pendencias,Producao producao) throws ConfiguracaoAmbienteException, ClassNotFoundException, Exception {
		
		if (item.getValorItem() == null) {
			item.setValorItem(new ValorItemFormularioProducao());
		}
		
		//valida se os itens do formulario estao desatualizados 
		ItemFormularioProducao itemFormularioValor =  formularioDao.findListaValorItemFormulario(producao.getId());
		
		if(ValidatorUtil.isNotEmpty(itemFormularioValor.getLabel())) {
		pendencias.addMensagemErro("O detalhamento da produção está desatualizado. Altere a produção para corrigir as inconsistências.");  
		
		}
		
		if(item.isObrigatorio()){
			if(item.getTipoDado().isCombo() || item.getTipoDado().isAutocomplete()){
				if(ValidatorUtil.validateRequired(item.getValorItem(), "", lista))
					ValidatorUtil.validateRequired(item.getValorItem().getIdValorClasse(), "", lista);
			}else{
				ValidatorUtil.validateRequired(item.getValorItem().getValor(), "", lista);
			}
		}
		
		if(item.getTipoDado().isUpload()) {
			if(isNotEmpty(item.getValorItem().getValorLong())) {
				Arquivo arquivo = arquivoMbean.getArquivo(item.getValorItem().getValorLong());
				if(!EXTENSAO_VALIDAS.contains(arquivo.getExtensao().toLowerCase())) {
					pendencias.addMensagemErro("A produção anexada contém extensão que não permite a visualização.");
				}
			}
		}
		
		//Valida os dados do combo e autocomplete
		if(!isEmpty(item.getValorItem()) && item.getTipoDado().isCombo() || item.getTipoDado().isAutocomplete()){
			boolean addPendencia = false;
			boolean valorEmpty = isEmpty(item.getValorItem().getValor()) && !isEmpty(item.getValorItem().getIdValorClasse());
			boolean idValorClasseEmpty = !isEmpty(item.getValorItem().getValor()) && isEmpty(item.getValorItem().getIdValorClasse());
			
			if(valorEmpty || idValorClasseEmpty){
				addPendencia = item.isObrigatorio();
			}else{
				if(!isEmpty(item.getValorItem().getIdValorClasse())){
					
					item.setValor("");
					
					if(item.getTipoDado().isCombo()){

						if(!isEmpty(mapListaValorItem) && mapListaValorItem.containsKey(item.getValorItem().getListaValorItem().getId())){
							for(ListaValorItemFormulario valorItem : mapListaValorItem.get(item.getValorItem().getListaValorItem().getId())){
								if(valorItem.getId() == item.getValorItem().getIdValorClasse()){
									item.setValor(valorItem.getValor());
									break;
								}
							}
						}
						
					}else if(item.getTipoDado().isAutocomplete()){
						String valorAutocomplete = "";
						if(!isEmpty(item.getListaValor()) && !isEmpty(item.getListaValor().getClasseListaItem())) {
							if(!isEmpty(mapListaValorItem) && mapListaValorItem.containsKey(item.getListaValor().getId()))
								item.getListaValor().setListaValoresItemFormulario(mapListaValorItem.get(item.getListaValor().getId()));
								
							AbstractSeletor seletor = getSeletorAutoComplete(item.getListaValor());
							if(seletor != null)
								valorAutocomplete = seletor.getValor(String.valueOf(item.getValorItem().getIdValorClasse()));
						}
						
						if(!isEmpty(valorAutocomplete))
							item.setValor(valorAutocomplete);
					}
					
					String valorNormalizado = StringUtil.normaliza(item.getValor().toLowerCase());
					String valorItemValorNormalizado = StringUtil.normaliza(item.getValorItem().getValor().toLowerCase());
					if(!valorItemValorNormalizado.contains(valorNormalizado))
						addPendencia = item.isObrigatorio();
				}
			}	
			if(addPendencia){
				pendencias.addMensagemErro(item.getLabel()+": Devido a uma inconsistência no módulo de produção intelectual, " +
										"o campo contém dados distintos ao consultar a lupa e o botão alterar. " +
										"Para sanar a inconsistência, é necessário realizar a conferência e atualizar os dados da produção.");
			}
		}
		
	}

	/**
	 * Verifica se a produção intelectual está vinculada a uma instituição de ensino não associada ao programa no ano coletado 
	 * 
	 * @param producao
	 * @param pendencias
	 */
	private void validateVinculoIes(InformacoesContextoEnvioColeta info, Producao producao, Pendencia pendencias) {
		
		if(!info.getInstituicoesParticipantes().contains(producao.getInstituicaoEnsino())){
			pendencias.addMensagemErro("A produção intelectual está associada a uma instituição de ensino não vinculada ao programa para o ano coletado.");
		}
	}
	
	/**
	 * Responsável por recuperar o seletor especifico do item de formulário
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	private AbstractSeletor getMetodoAutoComplete(String classe) throws Exception{
		AbstractSeletor seletor = (AbstractSeletor) BeanUtil.getBean(Class.forName(classe), beanManager);
		return seletor;
	}
	
	/**
	 * Responsável por verificar e recuperar o seletor do item de formulário. Seja ele dinâmico ou não.
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	private AbstractSeletor getSeletorAutoComplete(ListaValorItem lista) throws Exception{
		
		if (Class.forName(lista.getClasseListaItem()).isInstance(new SeletorDinamico(null))) {
			ListaValorItemFormulario item = lista.getListaValoresItemFormulario().get(0);
			
			DescritorSeletor base = DescritorSeletorHelper.parseStringToDescritor(item.getValor());
			
			DescritorSeletorValidador validador = new DescritorSeletorValidador();
			validador.valida(base);
			
			SeletorDinamico seletor = new SeletorDinamico(base);
			return seletor;
		}
		
		return getMetodoAutoComplete(lista.getClasseListaItem());
	}
	
	private void validateTrabalhoConclusaoProducao(Producao producao, Pendencia pendencias) {
		List<TrabalhoConclusaoProducao> trabalhos = trabalhoProducaoDao.findTrabalhoConclusaoProducaoByProducao(producao.getId());
		
		if(ValidatorUtil.isNotEmpty(trabalhos)) {
			for(TrabalhoConclusaoProducao tp : trabalhos) {
				
				Calendar anoProducao = Calendar.getInstance();
				anoProducao.setTime(tp.getTrabalhoConclusao().getProducao().getDataProducao());
				
				if(anoProducao.get(Calendar.YEAR) > getAnoBaseCalendario()) {
					pendencias.addMensagemErro("O Trabalho de Conclusão " + tp.getTrabalhoConclusao().getProducao().getNome().toUpperCase()+ " possui a data da defesa posterior ao ano da Produção.");
				}
				
				if(anoProducao.get(Calendar.YEAR) < getAnoBaseCalendario()) {
					boolean isTrabalhoColetado = trabalhoProducaoDao.isTrabalhoConclusaoColetado(tp.getTrabalhoConclusao().getId());
					if(!isTrabalhoColetado)
						pendencias.addMensagemErro("Não é possível associar o trabalho de conclusão " + tp.getTrabalhoConclusao().getProducao().getNome() +  " à produção, pois ele não fez parte da coleta do ano base " + anoProducao.get(Calendar.YEAR) + ".");
				}
			}
		}
	
	}
	
}
