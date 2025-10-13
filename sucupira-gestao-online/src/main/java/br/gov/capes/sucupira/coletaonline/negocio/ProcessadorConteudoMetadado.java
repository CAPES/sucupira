package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.DocumentoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.validador.PropostaProgramaValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador para rotinas com Conteúdo Metadado
 * 
 * @author Bernardo Souza
 *
 */
@Stateless
public class ProcessadorConteudoMetadado extends ProcessadorSucupira {
	
	/** Responsável pelas consultas referentes a conteúdo metadado */
	@Inject
	private ConteudoMetadadoDao conteudoMetadadoDao;
	
	/** Representa uma lista de conteúdo metadado */
	private List<ConteudoMetadado> listaConteudosAtivos;
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados*/
	@Inject
	private EnvioArquivoService service;
	
    @Inject
    private PropostaProgramaValidador validador;
	
	/**
	 * Método responsável por realizar o cadastro ou alteração de {@link ConteudoMetadado}
	 * 
	 * @param detalhes
	 * @param programa
	 * @throws Exception
	 */
	public void cadastrarAlterar(Collection<DetalheMetadadoPrograma>  detalhes, Programa programa) throws Exception {
		
		listaConteudosAtivos = conteudoMetadadoDao.findAllAtivosByDetalhesProgProjetado((List<DetalheMetadadoPrograma>)detalhes, programa.getId());
		
		for (DetalheMetadadoPrograma d : detalhes) {
			ConteudoMetadado c = d.getConteudoMetadadoAtual();
			
			if(c.getId() == 0)
				cadastrar(c);
			else
				alterar(c);
		}
	}
	
	/**
	 * 
	 * Método responsável por realizar o cadastro ou alteração de {@link ValorItemFormularioDinamico}
	 * 
	 * @param itens
	 * @param programaAtual
	 */
	public void cadastrarAlterar(List<ItemFormularioDinamico> itens)  throws Exception{
		for (ItemFormularioDinamico item : itens) {
			ValorItemFormularioDinamico valor = item.getValorItem();
			
			//validateCadastroAvancado(valor);
			
			if(!ValidatorUtil.isEmpty(valor.getTextoValor()) || !ValidatorUtil.isEmpty(valor.getValor())) {
				valor.setDataCadastro(new Date());

			if(valor.getId() == 0)
				save(valor);
			else
				update(valor);
			}
		}
		
	}
	
	

	/**
	 * Cadastra o {@link ConteudoMetadado}.
	 * 
	 * @param conteudo
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws Exception
	 */
	private void cadastrar(ConteudoMetadado conteudo) throws NegocioException, DAOException {
		validaCadastro(conteudo);
		
		if(!ValidatorUtil.isEmpty(conteudo.getVlConteudoMetadado())) {
			conteudo.setDhInicio(new Date());

			save(conteudo);
		}
	}

	/**
	 * Altera o {@link ConteudoMetadado} ativo para aquela determinada 
	 * 
	 * @param conteudo
	 * @throws Exception
	 */
	private void alterar(ConteudoMetadado conteudo) throws Exception{
		if(necessitaAlteracao(conteudo)) {
			ConteudoMetadado antigo = getGenericDao().findByPrimaryKey(conteudo);
			getGenericDao().detach(antigo);
			antigo = conteudo;
			
			if(antigo.getVlConteudoMetadado().equals(""))
				antigo.setVlConteudoMetadado(" ");
			
			update(antigo);
		}
	}

	/**
	 * Verifica se o {@link ConteudoMetadado} passado necessita de alteração
	 * 
	 * @param conteudo
	 * @return
	 */
	private boolean necessitaAlteracao(ConteudoMetadado conteudo) {
		ConteudoMetadado conteudoAtivo = null;
		
		for (ConteudoMetadado c : listaConteudosAtivos) {
			if(conteudo.getId() == c.getId()) {
				conteudoAtivo = c;
				break;
			}
		}
		
		if(conteudoAtivo != null) {
			return !conteudo.getVlConteudoMetadado().equals(conteudoAtivo.getVlConteudoMetadado());
		}
		
		return false;
	}

	public Map<FormularioMetadadoPrograma,FormularioMetadadoPrograma> migraConteudoMetadado(List<FormularioMetadadoPrograma> formularios, 
			Programa programaOrigem, Programa programaDestino) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(formularios))
			throw new NegocioException("Não foram informadas propostas de programa para migração.");
		
		Map<FormularioMetadadoPrograma,List<ConteudoMetadado>> conteudosDB = getDao(ConteudoMetadadoDao.class).findByFormularioPrograma(SucupiraUtil.getIdsObjetos(formularios), 
				programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		List<ConteudoMetadado> conteudos = new ArrayList<>();
		Map<FormularioMetadadoPrograma,FormularioMetadadoPrograma> formularioDePara = new HashMap<>();
		for (FormularioMetadadoPrograma formulario : formularios){
			
			if (!conteudosDB.containsKey(formulario))
				erros.addErro("O programa "+programaOrigem.getDescricao()+" não possui proposta do programa para o formulário "
						+formulario.getNome()+" ("+formulario.getDescricaoAnoBase()+").");
			else {
				for (ConteudoMetadado conteudo : conteudosDB.get(formulario)){
					
					ConteudoMetadado novoConteudo = CloneUtil.clone(conteudo);
					novoConteudo.setId(0);
					novoConteudo.setPrograma(programaDestino);
					
					conteudos.add(novoConteudo);
					formularioDePara.put(formulario, conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario());
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		for (ConteudoMetadado conteudo : conteudos){
			try {
				cadastrar(conteudo);
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erros ao salvar o conteúdo da proposta do programa "
						+conteudo.getDetalheMetadado().getMetadadoPrograma().getNmItemPropostaPrograma()+" "
						+"("+conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario().getNome()+" - "
						+conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario().getAnoBase()+")"+" migrado.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		return formularioDePara;
	}
	
	public Map<FormularioMetadadoPrograma,FormularioMetadadoPrograma> migraConteudoMetadado(List<FormularioMetadadoPrograma> formularios, 
			Programa programaOrigem, Programa programaDestino, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(formularios))
			throw new NegocioException("Não foram informadas propostas de programa para migração.");
		
		Map<FormularioMetadadoPrograma,List<ConteudoMetadado>> conteudosDB = getDao(ConteudoMetadadoDao.class).findByFormularioPrograma(SucupiraUtil.getIdsObjetos(formularios), 
				programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		List<ConteudoMetadado> conteudos = new ArrayList<>();
		Map<FormularioMetadadoPrograma,FormularioMetadadoPrograma> formularioDePara = new HashMap<>();
		for (FormularioMetadadoPrograma formulario : formularios){
			
			if (!conteudosDB.containsKey(formulario))
				erros.addErro("O programa "+programaOrigem.getDescricao()+" não possui proposta do programa para o formulário "
						+formulario.getNome()+" ("+formulario.getDescricaoAnoBase()+").");
			else {
				for (ConteudoMetadado conteudo : conteudosDB.get(formulario)){
					
					ConteudoMetadado novoConteudo = CloneUtil.clone(conteudo);
					novoConteudo.setId(0);
					novoConteudo.setPrograma(programaDestino);
					
					conteudos.add(novoConteudo);
					formularioDePara.put(formulario, conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario());
					
					if (status != null)
						status.notificaValorStatusMigracao(FormularioMetadadoPrograma.class, formulario.getId(), 
								conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario().getId());
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		for (ConteudoMetadado conteudo : conteudos){
			try {
				cadastrar(conteudo);
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erros ao salvar o conteúdo da proposta do programa "
						+conteudo.getDetalheMetadado().getMetadadoPrograma().getNmItemPropostaPrograma()+" "
						+"("+conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario().getNome()+" - "
						+conteudo.getDetalheMetadado().getMetadadoPrograma().getFormulario().getAnoBase()+")"+" migrado.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		return formularioDePara;
	}
	
	public void anexarDocumento(DocumentoMetadado documento) throws DAOException, NegocioException{

		long idDocumento = service.inserirArquivo(documento.getArquivo(), getUsuarioLogado().getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.ANEXO);
		documento.setIdDocumento(idDocumento);
		
		save(documento);
	}
	
	public void removerAnexo(DocumentoMetadado documento) throws DAOException{
		remove(documento);
	}
	
    
    public void validaMetadadosPrograma(MetadadosPrograma metadadosAtivo) throws NegocioException {
    	validador.validaMetadadosPrograma(metadadosAtivo);
    }
    
    public void validaCadastro(ConteudoMetadado conteudo) throws NegocioException {
        validador.validaCadastro(conteudo);
    }

	
}
