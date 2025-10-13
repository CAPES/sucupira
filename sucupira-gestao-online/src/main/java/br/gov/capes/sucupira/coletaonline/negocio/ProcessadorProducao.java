package br.gov.capes.sucupira.coletaonline.negocio;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.hibernate.exception.ConstraintViolationException;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoArtisticaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AbstractProducao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoArtistica;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoBibliografica;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoTecnica;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.validador.ProducaoValidador;
import br.gov.capes.sucupira.gestaoppg.dao.ProducaoBibliograficaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProducaoTecnicaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorDependenciasLattes;

/**
 * Responsável por realizar as validações das regras de negócio que envolve Produção Intelectual.
 * 
 * @author Thalisson Muriel, Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorProducao extends ProcessadorEntidadeRelacionamento{

	@Inject
	private ComponenteFormulario compFormulario;
	
	@Inject
	private ProcessadorDependenciasLattes processadorDependenciasLattes;
	
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	@Inject
	private ProducaoValidador validador;

	/**
	 * Método responsável pelo cadastro de {@link Producao}
	 * 
	 * @param producao
	 * @param formulario
	 * @param trabalhoConclusao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(Producao producao, FormularioProducao formulario, boolean saveAutores, boolean producaoLattes) throws NegocioException, DAOException{

		if(!producaoLattes)
			validateFormularioProducao(formulario);
		
		validate(producao, formulario, saveAutores);
		
		doPreSave(producao);

		boolean alteracao = producao.getId() > 0;
		
		save(producao);
		
		if(!alteracao)
			saveInstancia(producao);

		if(saveAutores)
			saveAutores(producao);

		formulario.removerCondicionaisFalso();
		saveItensFormulario(producao, formulario, alteracao);
		
		saveTrabalhosConclusaoAssociados(producao);
	}
	
	private void saveTrabalhosConclusaoAssociados(Producao producao) throws DAOException {
		if(ValidatorUtil.isNotEmpty(producao.getTrabalhosRemovidos())) {
			for(TrabalhoConclusaoProducao tp : producao.getTrabalhosRemovidos()) {
				if(tp.getId() > 0)
					remove(tp);
				
				producao.setTrabalhosRemovidos(new ArrayList<TrabalhoConclusaoProducao>());
			}
		}
		
		if(ValidatorUtil.isNotEmpty(producao.getTrabalhosAssociados()) && producao.isTrabalhoVinculado()) {
			for(TrabalhoConclusaoProducao tp : producao.getTrabalhosAssociados()) {
				tp.setProducaoProgramaAcademico(true);
				if(tp.getId() == 0)
					save(tp);
			}
		}
	}

	private void validateFormularioProducao(FormularioProducao formulario) throws NegocioException{
		validador.validaFormularioProducao(formulario);
	}
	
	/**
	 * Valida os dados da produção, antes que o save aconteça
	 * @param producao
	* @param saveAutores
	 * @throws NegocioException 
	 */
	private void validate(Producao producao, FormularioProducao formulario ,  boolean saveAutores) throws NegocioException {
		
		validador.validaAutoresProducao(producao, saveAutores);
	}

	/**
	 * Valida se a produção é ou não consistente
	 * @param producao
	 * @param formulario
	 */
	public boolean validateConsistencia(Producao producao, FormularioProducao formulario){
		boolean consistente = true;
		
		if(isEmpty(producao.getAutores()))
			consistente = false;
		
		ListaMensagens lista = new ListaMensagens();
		compFormulario.validate(formulario, lista, -1);
		if(!lista.isEmpty())
			consistente = false;
		
		return consistente;
	}

	/**
	 * Responsável por salvar os itens de formulário da produção
	 * @param producao
	 * @param formulario
	 * @param alteracao
	 * @throws DAOException
	 */
	private void saveItensFormulario(Producao producao, FormularioProducao formulario, boolean alteracao) throws DAOException {
		
		if(alteracao){

			if(isNotEmpty(formulario.getItens())){

				Map<Long,ValorItemFormularioProducao> mapaItemFormularioValor = new HashMap<Long,ValorItemFormularioProducao>();

				for(ValorItemFormularioProducao valor : producao.getValores()) {
					mapaItemFormularioValor.put(valor.getItem().getId(), valor);
				}			

				for(ItemFormularioProducao item : formulario.getItens() ) {

					ValorItemFormularioProducao valor = mapaItemFormularioValor.get(item.getId());

					if(isEmpty(valor)) {
						valor = new ValorItemFormularioProducao();
						valor.setItem(item);
						valor.setProducao(producao);
						valor.setDataCadastro(new Date());					
					}

					if(item.getTipoDado().isAutocomplete()  ) {
						if(item.getIdValor() > 0) {						
							if( ! ValidatorUtil.isEmpty(item.getValor())){
								valor.setValor(String.valueOf(item.getValor()));
							}						
							valor.setIdValorClasse(item.getIdValor());
						}

					} else if(item.getTipoDado().isCombo()) {
						
						if(ValidatorUtil.isEmpty(item.getIdValor())){
							valor.setValor("");
							valor.setIdValorClasse(null);
							valor.setListaItem(null);
						}else{
							valor.setValor(String.valueOf(item.getValor()));
							valor.setIdValorClasse(item.getIdValor());
							valor.setListaItem(new ListaValorItemFormulario());
							valor.getListaItem().setId(item.getIdValor());
						}

						valor.setListaValorItem(item.getListaValor());				

					} else if(item.getTipoDado().isData()){
						if( item.getValorData() !=null) {
							SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy");
							valor.setValor(out.format(item.getValorData()));
						}else
							valor.setValor("");
					} else if(item.getTipoDado().isUpload()){
						if (item.getArquivo() != null) {
							if (item.getValor() == null || item.getValor().isEmpty()) {
								PessoaFisica pessoa = getUsuarioLogado().getPessoaFisica();
								long tipoDocumento = producao.getTipo().isArtistica() ? TipoDocumento.PRODUCAO_ARTISTICA :
									producao.getTipo().isBibliografica() ? TipoDocumento.PRODUCAO_BIBLIOGRAFICA :
										producao.getTipo().isTecnica() ? TipoDocumento.PRODUCAO_TECNICA : null;
								long idArquivo = envioArquivoService.inserirArquivo(item.getArquivo(), pessoa.getId(), pessoa.getNmPessoa(), tipoDocumento);
								valor.setValor(String.valueOf(idArquivo));
							}
						} else {
							valor.setValor(null);
						}
					}else{
						//Trunca o valor caso esteja ultrapassando o limite do campo. Teoricamente no cadastro/alteração não vai ocorrer,
						//mas pode ocorrer ao importar produções.
						String texto = item.getValor();				
						if( !item.getTipoDado().isBoolean() && ! ValidatorUtil.isEmpty(texto) && item.getQtCaracter() > 0 && texto.length() > item.getQtCaracter() ) {
							item.setValor(texto.substring(0, new Long(item.getQtCaracter()).intValue()));
						}
						valor.setValor(item.getValor());
					}


					valor.setDsUsuarioUltimaAlteracao(producao.getDsUsuarioUltimaAlteracao());				
					save(valor);
				}
			}
		}else{
			
			for(ItemFormularioProducao item : formulario.getItens()){
				
				ValorItemFormularioProducao valor = new ValorItemFormularioProducao();
				
				if((item.getTipoDado().isAutocomplete()) && item.getIdValor() > 0 ) {			
					valor.setValor(String.valueOf(item.getValor()));
					valor.setIdValorClasse(item.getIdValor());
				}  else if(item.getTipoDado().isCombo() && item.getIdValor() > 0) {
					valor.setValor(String.valueOf(item.getValor()));
					valor.setIdValorClasse(item.getIdValor());
					
					valor.setListaValorItem(item.getListaValor());				
					ListaValorItemFormulario listaValorItemFormulario = new ListaValorItemFormulario();
					listaValorItemFormulario.setId(item.getIdValor());				
					valor.setListaItem(listaValorItemFormulario);
					
					
				}  else if(item.getTipoDado().isData()) {
					if(item.getValorData() !=null){
						SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy");
						valor.setValor(out.format(item.getValorData()));
					}else
						valor.setValor("");
				} else if(item.getTipoDado().isUpload()){
					if (item.getArquivo() != null) {
						if (item.getValor() == null || item.getValor().isEmpty()) {
							PessoaFisica pessoa = getUsuarioLogado().getPessoaFisica();
							long tipoDocumento = producao.getTipo().isArtistica() ? TipoDocumento.PRODUCAO_ARTISTICA :
								producao.getTipo().isBibliografica() ? TipoDocumento.PRODUCAO_BIBLIOGRAFICA :
									producao.getTipo().isTecnica() ? TipoDocumento.PRODUCAO_TECNICA : null;
							long idArquivo = envioArquivoService.inserirArquivo(item.getArquivo(), pessoa.getId(), pessoa.getNmPessoa(), tipoDocumento);
							valor.setValor(String.valueOf(idArquivo));
						}
					} else {
						valor.setValor(null);
					}
				} else {
					//Trunca o valor caso esteja ultrapassando o limite do campo. Teoricamente no cadastro/alteração não vai ocorrer,
					//mas pode ocorrer ao importar produções.
					String texto = item.getValor();				
					if( !item.getTipoDado().isBoolean() && ! ValidatorUtil.isEmpty(texto) && item.getQtCaracter() > 0 && texto.length() > item.getQtCaracter() ) {
						item.setValor(texto.substring(0, new Long(item.getQtCaracter()).intValue()));
					}
					valor.setValor(item.getValor());
				}
				
				valor.setItem(item);
				valor.setProducao(producao);
				if(valor.getId() == 0) {
					valor.setDataCadastro(new Date());
				}
				save(valor);
			}
		}
	}

	/**
	 * Realiza as operações necessárias para o save
	 * @param producao
	 * @throws DAOException
	 */
	private void doPreSave(Producao producao) throws DAOException {
		if(isEmpty(producao.getAreaConcentracao()))
			producao.setAreaConcentracao(null);

		if(isEmpty(producao.getLinhaPesquisa()))
			producao.setLinhaPesquisa(null);

		if(isEmpty(producao.getProjeto()))
			producao.setProjeto(null);

		if(isEmpty(producao.getDataCadastro()))
			producao.setDataCadastro(new Date());

		producao.setNome(producao.getNome().toUpperCase().trim());
		producao.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		producao.setSubtipo(getGenericDao().findByPrimaryKey(producao.getSubtipo()));
	}

	/**
	 * Atualiza os autores da {@link Producao}
	 * 
	 * @param producao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void saveAutores(Producao producao) throws DAOException, NegocioException {
		
		//Faz a remoção antes, para evitar erro de constraint.
		if(isNotEmpty(producao.getAutoresRemovidos())){
			for(AutorProducao a : producao.getAutoresRemovidos()){
				if(a.getId() > 0)
					remove(a);
			}
			producao.setAutoresRemovidos(new ArrayList<AutorProducao>());
		}			

		if(isNotEmpty(producao.getAutores())){
			for(AutorProducao a : producao.getAutores()){				
				a.setProducao(producao);			  
				save(a);
			}
		}	
	}
	
	/**
	 * Valida as regras de negócio sobre a remoção de uma produção intelectucal;
	 * @param producao
	 * @param isImportacao 
	 * @throws NegocioException
	 */
	private void validateRemoverProducao(Producao producao, boolean isImportacao) throws NegocioException {
		validador.validaRemoverProducao(producao, isImportacao);
	}

	/**
	 * Responsável por remover uma {@link Producao}
	 * @param producao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(Producao producao, boolean isImportacao) throws NegocioException, DAOException{
		
		validateRemoverProducao(producao, isImportacao);
		
		List<AutorProducao> autores = getDao(AutorProducaoDao.class).findByProducao(producao.getId());
		for(AutorProducao a : autores ) {
			remove(a);
		}
		
		List<ProducaoArtistica> producoesArtisticas = getDao(ProducaoArtisticaDao.class).findByProducao(producao.getId());
		for(ProducaoArtistica prodArtistica : producoesArtisticas ) {
			remove(prodArtistica);
		}
		
		List<ProducaoBibliografica> producoesBibliograficas = getDao(ProducaoBibliograficaDao.class).findByProducao(producao.getId());
		for(ProducaoBibliografica prodBiblio : producoesBibliograficas ) {
			remove(prodBiblio);
		}
		
		List<ProducaoTecnica> producoesTecnica = getDao(ProducaoTecnicaDao.class).findByProducao(producao.getId());
		for(ProducaoTecnica pt : producoesTecnica ) {
			remove(pt);
		}		
		
		getGenericDao().remove(ValorItemFormularioProducao.class, "producao.id", producao.getId());
		
		removeDependenciasLattes(producao);
		
		List<TrabalhoConclusaoProducao> trabalhos = getDao(TrabalhoConclusaoProducaoDao.class).findTrabalhoConclusaoProducaoByProducao(producao.getId());
		if(ValidatorUtil.isNotEmpty(trabalhos))
			remove(trabalhos);
		
		try {
			
			remove(producao);
			
		} catch (DAOException de) {
			if (de.getCause() instanceof ConstraintViolationException || de.getCause().getCause() instanceof ConstraintViolationException)
				throw new NegocioException("A produção intelectual selecionada não pode ser removida, " +
						"pois possui associação com outros registros e/ou aplicações da CAPES, tais como: " +
						"Prêmio CAPES de Tese, Prêmio Capes-Interfarma de Inovação e Prêmio Vale-Capes de Ciência e Sustentabilidade.");
			else{
				throw de;
			}
		}
	}

	/**
	 * Salva a instância da produção a depender do tipo
	 * @param producao
	 * @param alteracao
	 * @throws DAOException
	 */
	private void saveInstancia(Producao producao) throws DAOException{

		AbstractProducao p = new ProducaoArtistica();
		((ProducaoArtistica)p).setDsUsuarioUltimaAlteracao(producao.getDsUsuarioUltimaAlteracao());
		((ProducaoArtistica)p).setDhUltimaAlteracao(new Date());

		if(producao.getTipo().isBibliografica()) {
			p = new ProducaoBibliografica();
			((ProducaoBibliografica)p).setDsUsuarioUltimaAlteracao(producao.getDsUsuarioUltimaAlteracao());
			((ProducaoBibliografica)p).setDhUltimaAlteracao(new Date());
		}
		else if(producao.getTipo().isTecnica()) {			
			p = new ProducaoTecnica();
			((ProducaoTecnica)p).setDsUsuarioUltimaAlteracao(producao.getDsUsuarioUltimaAlteracao());
			((ProducaoTecnica)p).setDhUltimaAlteracao(new Date());
		}

		p.setProducao(producao);
		p.setTipoProducao(producao.getTipo());

		getGenericDao().persist(p);		
	}

	/**
	 * Responsável por fazer a alteração do contexto de uma {@link Producao}
	 * 
	 * @param producoes
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterarReferencia(List<Producao> producoes) throws NegocioException, DAOException{
		for (Producao producao : producoes) {
			if(!ValidatorUtil.isEmpty(producao.getNovoProjetoPesquisa())){
				ProjetoPesquisa projetoPesquisa = getGenericDao().findByPrimaryKey(producao.getNovoProjetoPesquisa());

				producao = getGenericDao().findByPrimaryKey(producao);

				producao.setProjeto(projetoPesquisa);
				producao.setLinhaPesquisa(projetoPesquisa.getLinhaPesquisa());
				producao.setAreaConcentracao(projetoPesquisa.getLinhaPesquisa().getAreaConcentracaoPrograma());

				update(producao);
			}
		}
	}
	
	private void removeDependenciasLattes(Producao producao) throws DAOException{
		if(ValidatorUtil.isNotEmpty(producao))
			processadorDependenciasLattes.removeDependenciasByProducaoIntelectual(producao);
	}
	
	public Map<Producao,Producao> migraProducao(List<Producao> producoes, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Map<Docente,Docente> docenteDePara, Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, 
			InstituicaoEnsino iesOrigem, Map<ProjetoPesquisa,ProjetoPesquisa> projetoPesquisaDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, InstituicaoEnsino iesDestino, Programa programaOrigem, Programa programaDestino, StatusMigracaoNotificacao status) 
					throws NegocioException{
		
		if (ValidatorUtil.isEmpty(producoes))
			throw new NegocioException("Não foram informadas produções intelectuais para migração.");
		
		List<Producao> producoesBD = getGenericDao().findByField(Producao.class, "programa.id", programaOrigem.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Producao producao : producoes){
			if (!producoesBD.contains(producao))
				erros.addErro("A produção intelectual "+producao.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<FormularioProducao> formulariosBD = getDao(FormularioProducaoDao.class).findGeral(null, null, null, null);
		
		Map<Producao,Producao> producaoDePara = new HashMap<>();
		for (Producao producao : producoesBD){
			try {
				if (producoes.contains(producao)){
					Producao novaProducao = CloneUtil.clone(producao);
					novaProducao.setId(0);
					novaProducao.setPrograma(programaDestino);
					novaProducao.setValores(new ArrayList<ValorItemFormularioProducao>());
					novaProducao.setAutores(new ArrayList<AutorProducao>());
					
					if (ValidatorUtil.isNotEmpty(producao.getProjeto()))
						novaProducao.setProjeto(projetoPesquisaDePara.get(producao.getProjeto()));
					
					if (ValidatorUtil.isNotEmpty(producao.getAreaConcentracao()))
						novaProducao.setAreaConcentracao(areaDePara.get(producao.getAreaConcentracao()));
					
					if (ValidatorUtil.isNotEmpty(producao.getLinhaPesquisa()))
						novaProducao.setLinhaPesquisa(linhaDePara.get(producao.getLinhaPesquisa()));
					
					if (producao.getInstituicaoEnsino().equals(iesOrigem))
						novaProducao.setInstituicaoEnsino(iesDestino);
					
					int index = formulariosBD.indexOf(producao.getValores().iterator().next().getItem().getFormulario());
					FormularioProducao formulario = formulariosBD.get(index);
					FormularioProducao novoFormulario = CloneUtil.cloneCloneable(formulario);
					novoFormulario.setItens(new ArrayList<ItemFormularioProducao>());
					for (ValorItemFormularioProducao item : producao.getValores()){
						
						ItemFormularioProducao itemFormulario = CloneUtil.clone(item.getItem());
						
						if((itemFormulario.getTipoDado().isAutocomplete() || itemFormulario.getTipoDado().isCombo()) && itemFormulario.getIdValor() > 0 ) {
							itemFormulario.setValor(String.valueOf(item.getValor()));
							itemFormulario.setIdValor(item.getIdValorClasse());
						}  else if(itemFormulario.getTipoDado().isData()) {
							if(item.getValor() !=null){
								SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy");
								itemFormulario.setValorData(out.parse(item.getValor()));
							}else
								itemFormulario.setValor("");
						}else {
							itemFormulario.setValor(item.getValor());
						}
						
						novoFormulario.getItens().add(itemFormulario);
					}
					
					if (ValidatorUtil.isNotEmpty(producao.getAutores())){
						for (AutorProducao autor : producao.getAutores()){
							AutorProducao novoAutor = CloneUtil.cloneCloneable(autor);
							novoAutor.setId(0);
							novoAutor.setProducao(null);
							
							if (ValidatorUtil.isNotEmpty(autor.getRelacionamento())){
								if (relacionamentoDePara.containsKey(autor.getRelacionamento()))
									novoAutor.setRelacionamento(relacionamentoDePara.get(autor.getRelacionamento()));
								else
									break;
							}
							
							novaProducao.getAutores().add(novoAutor);
						}
					}
					cadastrar(novaProducao, novoFormulario, true, true);
					producaoDePara.put(producao, novaProducao);
					
					if (status != null)
						status.notificaValorStatusMigracao(Producao.class, producao.getId(), novaProducao.getId());
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a produção intelectual "+producao.getNome()+" migrada.", e);
				if (e instanceof NegocioException)
					ex.setListaMensagens(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return producaoDePara;
	}
	
	public Map<Producao,Producao> fundiProducao(MigracaoPrograma migracao, List<Producao> producoes, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Map<Docente,Docente> docenteDePara, Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, 
			InstituicaoEnsino iesOrigem, Map<ProjetoPesquisa,ProjetoPesquisa> projetoPesquisaDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, InstituicaoEnsino iesDestino, Programa programaOrigem, Programa programaDestino, Date dataReferencia,
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(producoes))
			throw new NegocioException("Não foram informadas produções intelectuais para migração.");
		
		List<Producao> producoesBD = getDao(ProducaoDao.class).findGeral(null, programaOrigem.getId(), null, null, null, null, null, null, null, null, null, null);
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Producao producao : producoes){
			if (!producoesBD.contains(producao))
				erros.addErro("A produção intelectual "+producao.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (producao.getDataProducao().before(dataReferencia))
				erros.addErro("A produção intelectual "+producao.getNome().toUpperCase()+" é anterior a data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<FormularioProducao> formulariosBD = getDao(FormularioProducaoDao.class).findGeral(null, null, null, null);
		
		Map<Producao,Producao> producaoDePara = new HashMap<>();
		
		// Armazena os ids dos autores cujo participante externo, discente, etc foram removidos do programa de destino
		List<Long> autoresRemovidos = new ArrayList<Long>();
		if (ValidatorUtil.isNotEmpty(migracao.getDadosMigradosRemovidosDestino().getParticipantes()))
			autoresRemovidos.addAll(getDao(AutorProducaoDao.class).findByParticipantesExternos(migracao.getDadosMigradosRemovidosDestino().getParticipantes()));
		if (ValidatorUtil.isNotEmpty(migracao.getDadosMigradosRemovidosDestino().getDiscentes()))
			autoresRemovidos.addAll(getDao(AutorProducaoDao.class).findByDiscentes(migracao.getDadosMigradosRemovidosDestino().getDiscentes()));
		
		for (Producao producao : producoesBD){
			
			try {
				if (producoes.contains(producao)){
					
					Producao novaProducao = CloneUtil.clone(producao);
					novaProducao.setId(0);
					novaProducao.setPrograma(programaDestino);
					novaProducao.setValores(new ArrayList<ValorItemFormularioProducao>());
					novaProducao.setAutores(new ArrayList<AutorProducao>());
					
					if (ValidatorUtil.isNotEmpty(producao.getProjeto()))
						novaProducao.setProjeto(projetoPesquisaDePara.get(producao.getProjeto()));
					
					if (ValidatorUtil.isNotEmpty(producao.getAreaConcentracao()))
						novaProducao.setAreaConcentracao(areaDePara.get(producao.getAreaConcentracao()));
					
					if (ValidatorUtil.isNotEmpty(producao.getLinhaPesquisa()))
						novaProducao.setLinhaPesquisa(linhaDePara.get(producao.getLinhaPesquisa()));
					
					if (producao.getInstituicaoEnsino().equals(iesOrigem))
						novaProducao.setInstituicaoEnsino(iesDestino);
					
					int index = formulariosBD.indexOf(producao.getValores().iterator().next().getItem().getFormulario());
					FormularioProducao formulario = formulariosBD.get(index);
					FormularioProducao novoFormulario = CloneUtil.cloneCloneable(formulario);
					novoFormulario.setItens(new ArrayList<ItemFormularioProducao>());
					for (ValorItemFormularioProducao item : producao.getValores()){
						
						ItemFormularioProducao itemFormulario = CloneUtil.clone(item.getItem());
						
						if((itemFormulario.getTipoDado().isAutocomplete() || itemFormulario.getTipoDado().isCombo()) && itemFormulario.getIdValor() > 0 ) {
							itemFormulario.setValor(String.valueOf(item.getValor()));
							itemFormulario.setIdValor(item.getIdValorClasse());
						}  else if(itemFormulario.getTipoDado().isData()) {
							if(item.getValor() !=null){
								SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy");
								itemFormulario.setValorData(out.parse(item.getValor()));
							}else
								itemFormulario.setValor("");
						}else {
							itemFormulario.setValor(item.getValor());
						}
						
						novoFormulario.getItens().add(itemFormulario);
					}
					List<AutorProducao> autores = new ArrayList<>();
					if (ValidatorUtil.isNotEmpty(producao.getAutores())){
						for (AutorProducao autor : producao.getAutores()){
							if (	autor.getRelacionamento() == null || (
									autor.getRelacionamento().getTipoRelacionamento().getId() != TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO &&
									autor.getRelacionamento().getTipoRelacionamento().getId() != TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC)) {
								
								boolean autorRemovido = false;
								for (Long idRemovido : autoresRemovidos) {
									if (autor.getId() == idRemovido.longValue())
										autorRemovido = true;
								}
								
								if (!autorRemovido)
									autores.add(autor);
							}
								
						}
					}
					
					if (ValidatorUtil.isNotEmpty(autores)){
						for (AutorProducao autor : autores){
							AutorProducao novoAutor = CloneUtil.clone(autor);
							novoAutor.setId(0);
							novoAutor.setProducao(null);
							
							if (ValidatorUtil.isNotEmpty(autor.getRelacionamento())){
								if (relacionamentoDePara.containsKey(autor.getRelacionamento()))
									novoAutor.setRelacionamento(relacionamentoDePara.get(autor.getRelacionamento()));
								else
									break;
							}
							
							novaProducao.getAutores().add(novoAutor);
						}
					} else {
						novaProducao.setConsistente(false);
					}
					cadastrar(novaProducao, novoFormulario, true, true);
					producaoDePara.put(producao, novaProducao);
					
					if (status != null)
						status.notificaValorStatusMigracao(Producao.class, producao.getId(), novaProducao.getId());
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão da produção intelectual "+producao.getNome()+".", e);
				if (e instanceof NegocioException)
					ex.setListaMensagens(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return producaoDePara;
	}
	
	public void validaDadosGerais(Producao obj, int anoPublicacao) throws NegocioException {
		validador.validaDadosGerais(obj, anoPublicacao);
	}
	
	public void validaDetalhamento(Producao obj, FormularioProducao formulario) throws NegocioException {
		validador.validaDetalhamento(obj, formulario);
	}
	
	public void validaProgramaAtual(Programa programa) throws NegocioException {
		validador.validaProgramaAtual(programa);
	}
	
	public void validaAddAutor(AutorProducao autor, Producao obj, Programa programa, int anoPublicacao, ArvoreAreaConhecimento arvore) throws NegocioException {
		validador.validaAddAutor(autor, obj, programa, anoPublicacao, arvore);
	}
	
	public void validaCadastro(AutorProducao autor, Producao obj, int anoPublicacao, FormularioProducao formulario) throws NegocioException {
		validador.validaCadastro(obj, autor, anoPublicacao, formulario);
	}
	
}