package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaIesTelefone;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaIes;

/**
 * MBean responsável pelas propostas associadas a Instituições de Ensino
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaIesMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_IES = "/public/proposta/propostaIes";
	
	/** Responsável pelas validações de regra de negócios de propostas de Instiuição
	 * de Ensino */
	@EJB
	private ProcessadorPropostaIes processador;
	
	/** Indica uma instituição de ensino vinculada a proposta de programa */
	private PropostaInstituicaoEnsino propostaIes;
	
	/** Indica uma instituição de ensino vinculada a proposta, marcada como principal, para ser exibida sua descrição na tela.*/
	private PropostaInstituicaoEnsino propostaIesPrincipal;
	
	/** Indica se é uma operação de alteração de uma instituição associada a proposta */
	private boolean alterarIes;
	
	/** Representa uma mapa de endereços físicos */
	private Map<Long, EnderecoFisico> enderecos;
	
	/** Representa um mapa de daods referentes a Instituição de Ensino */
	private Map<Long, Map<String, String>> dadosIes;
	
	/**
	 * Construtor padrão
	 */
	public PropostaIesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		propostaIes = new PropostaInstituicaoEnsino();
		propostaIes.inicializaDados();
		propostaIes.getEndereco().inicializaDados();
		propostaIes.getEndereco().setPessoa(new InstituicaoEnsino());
		propostaIes.getTelefoneIes().inicializaDados();
		propostaIes.getFaxIes().inicializaDados();
		enderecos = new HashMap<Long, EnderecoFisico>();
	}

	@Override
	public String iniciar() throws DAOException{
		if(!isAtivo()){
			setAtivo(true);
		}
		reset();
		proposta.setInstituicoesRemovidas(new ArrayList<PropostaInstituicaoEnsino>());
		
		selecionaIesPrincipal();
		alterarIes = false;
		
		carregarDadosIes();
		return redirect(PROPOSTA_IES);
	}
	
	/**
	 * Método responsável por carregar os dados de uma Insituição de Ensino
	 */
	private void carregarDadosIes(){
		dadosIes = new HashMap<Long, Map<String, String>>();
		
		List<Long> ids = new ArrayList<Long>();
		for(PropostaInstituicaoEnsino pies: proposta.getInstituicoes()){
			ids.add(pies.getInstituicao().getId());
		}
		
		Map<Long, String> mapaProReitor = getDao(ProReitorDao.class).findByIes(ids);
		Map<Long, String> mapaEmail = getDao(CorreioEletronicoDao.class).emailPrincipalContato(ids,TipoFinalidadeEndereco.CONTATO);
		Map<Long, String> mapaTelefoneFormatado = getDao(TelefoneDao.class).findMapaTelefonesByPessoa(ids, TipoFinalidadeEndereco.CONTATO);
		
		List<Long> iesSemTelefone = new ArrayList<Long>();
		
		for(Long id: ids){
			
			if(ValidatorUtil.isEmpty(dadosIes.get(id)))
				dadosIes.put(id, new HashMap<String, String>());
			
			
			String proReitor = mapaProReitor.get(id);
			String mail = mapaEmail.get(id);
			String telefone = mapaTelefoneFormatado.get(id);
			
			dadosIes.get(id).put("proreitor", proReitor != null?proReitor:"Não Informado.");
			dadosIes.get(id).put("email", mail != null?mail:"Não Informado.");
			
			if(telefone != null){
				dadosIes.get(id).put("telefone",telefone);
			}else{
				iesSemTelefone.add(id);
			}
		}
		
		Map<Long, String> mapaTelefoneComercialFormatado = getDao(TelefoneDao.class).findMapaTelefonesByPessoa(ids, TipoFinalidadeEndereco.COMERCIAL);
		
		for(Long id: iesSemTelefone){
			if(ValidatorUtil.isEmpty(dadosIes.get(id)))
				dadosIes.put(id, new HashMap<String, String>());
			String telefone = mapaTelefoneComercialFormatado.get(id);
			dadosIes.get(id).put("telefone",telefone != null? telefone:"Não Informado.");
		}
	}
	
	/**
	 * Método responsável por associação referente a Instiuição de Ensino
	 */
	public void selecionaIesPrincipal(){
		for(PropostaInstituicaoEnsino propI: proposta.getInstituicoes()){
			if(propI.isPrincipal()){
				propostaIesPrincipal = CloneUtil.cloneCloneable(propI);
					
				propostaIesPrincipal.setEndereco(getDao(EnderecoFisicoDao.class).
							findEnderecoFisicoPrincipalByPessoa(propostaIesPrincipal.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
				propostaIesPrincipal.setEmail(getDao(CorreioEletronicoDao.class).
							findProjetadoByPessoaFinalidade(propostaIesPrincipal.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
					
				if(ValidatorUtil.isEmpty(propostaIesPrincipal.getTelefoneIes()))
					propostaIesPrincipal.setTelefoneIes(new PropostaIesTelefone());
				
				propostaIesPrincipal.getTelefoneIes().setTelefone(getDao(TelefoneDao.class).
						findTelefoneByPessoaFinalidadeTipoFisico(propostaIesPrincipal.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO, 'S', 'F'));
				
				if(ValidatorUtil.isEmpty(propostaIesPrincipal.getTelefoneIes().getTelefone()))
					propostaIesPrincipal.getTelefoneIes().setTelefone(getDao(TelefoneDao.class).
							findTelefoneByPessoaFinalidadeTipoFisico(propostaIesPrincipal.getInstituicao().getId(), TipoFinalidadeEndereco.COMERCIAL, 'S', 'F'));
			}
		}			
	}
	
	/**
	 * Método que indica se é forma associativa.
	 */
	public boolean isFormaAssociativa(){
		return proposta.getInstituicoes().size() > 1;
	}
	
	/**
	 * Valida os dados obrigatórios da instituição
	 * 
	 * @return
	 */
	private boolean validaIes(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(propostaIes.getInstituicao(), "Instituição de Ensino", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		for(PropostaInstituicaoEnsino p : proposta.getInstituicoes()){
			if(p.getInstituicao().equals(propostaIes.getInstituicao())){
				erros.addErro("A Instituição de Ensino informada já encontra-se associada à Proposta.");
				addMensagens(erros);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar uma instituição a proposta
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String adicionarIes() throws ArqException{
		if(!validaIes())
			return null;
		
		PropostaPrograma pp = getGenericDao().findByPrimaryKey(proposta);
		
		if(!ValidatorUtil.isEmpty(pp.getPrograma())){

			List<Long> idsIesPpg = new ArrayList<Long>();
			
			List<ProgramaInstituicaoEnsino> pies = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(pp.getPrograma().getId());
			
			for(ProgramaInstituicaoEnsino p: pies){
				idsIesPpg.add(p.getInstituicaoEnsino().getId());
			}
			
			if(!idsIesPpg.contains(propostaIes.getInstituicao().getId())){
				addMensagemErro("Na proposta em forma associativa, vinculada a um programa existente, só poderão ser inseridas as mesmas Instituições do programa em funcionamento.");
				reset();
				return null;
			}
		}		
		
		propostaIes.setInstituicao(getGenericDao().findByPrimaryKey(propostaIes.getInstituicao()));
		
		if(ValidatorUtil.isEmpty(propostaIes.getInstituicao().getEnderecoFisico()))
			propostaIes.getInstituicao().setEnderecoFisico(new EnderecoFisico());
		else	
			propostaIes.getEndereco().setMunicipio(getGenericDao().findByPrimaryKey(propostaIes.getEndereco().getMunicipio()));
		
		if(!alterarIes)
			getPropostasIes().add(propostaIes);
		
		propostaIes = new PropostaInstituicaoEnsino();
		propostaIes.inicializaDados();
		propostaIes.getEndereco().inicializaDados();
		propostaIes.getEndereco().setPessoa(new PessoaJuridica());
		propostaIes.getTelefoneIes().inicializaDados();
		propostaIes.getFaxIes().inicializaDados();
		
		alterarIes = false;
		
		return cadastrar();
	}
	
	/**
	 * Responsável por remover uma instituição já adicionada
	 * 
	 * @param p
	 * @throws ArqException 
	 */
	public String removerIes(PropostaInstituicaoEnsino p) throws ArqException{
		if(!ValidatorUtil.isEmpty(getPropostasIes())){
			if(!ValidatorUtil.isEmpty(proposta.getPrograma())){

				List<Long> idsIesPpg = new ArrayList<Long>();
				
				List<ProgramaInstituicaoEnsino> pies = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(proposta.getPrograma().getId());
				
				for(ProgramaInstituicaoEnsino ppgIes: pies){
					idsIesPpg.add(ppgIes.getInstituicaoEnsino().getId());
				}
				
				if(idsIesPpg.contains(p.getInstituicao().getId())){
					addMensagemErro("A proposta em forma associativa só pode ser vinculada à programa de pós-graduação que possua as mesmas Instituições do programa em funcionamento.");
					return null;
				}
			}			
			
			getPropostasIes().remove(p);
			
			if(ValidatorUtil.isEmpty(proposta.getInstituicoesRemovidas()))
				proposta.setInstituicoesRemovidas(new ArrayList<PropostaInstituicaoEnsino>());
			
			proposta.getInstituicoesRemovidas().add(p);
		}
		alterarIes = false;
		return cadastrar();
	}
	
	/**
	 * Responsável por cancelar a atualização de uma instituição já adicionada
	 */
	public void cancelarAtualizarIes(){
		alterarIes = false;
		propostaIes = new PropostaInstituicaoEnsino();
		propostaIes.inicializaDados();
		propostaIes.getEndereco().inicializaDados();
		propostaIes.getEndereco().setPessoa(new InstituicaoEnsino());
		propostaIes.getTelefoneIes().inicializaDados();
		propostaIes.getFaxIes().inicializaDados();
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		List<PropostaInstituicaoEnsino> iesProposta = getGenericDao().findByField(PropostaInstituicaoEnsino.class, "proposta.id", proposta.getId());
		
		if( ValidatorUtil.isEmpty(iesProposta) )
			erros.addErro("É necessário informar pelo menos uma instituição participante.");
		else{
			PropostaPrograma pp = getGenericDao().findByPrimaryKey(proposta);
			if(ValidatorUtil.isNotEmpty(pp.getPrograma())){
				
				List<ProgramaInstituicaoEnsino> pies = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(pp.getPrograma().getId());
				List<Long> idsIesPpg = new ArrayList<Long>();
				List<Long> idsIesProp = new ArrayList<Long>();
				
				for(ProgramaInstituicaoEnsino progIes : pies)
					idsIesPpg.add(progIes.getInstituicaoEnsino().getId());

				for(PropostaInstituicaoEnsino propIes: iesProposta)
					idsIesProp.add(propIes.getInstituicao().getId());
				
				Collections.sort(idsIesProp);
				Collections.sort(idsIesPpg);
				
				if(!idsIesProp.equals(idsIesPpg)){
					erros.addErro("A proposta em forma associativa só pode ser vinculada à programa de pós-graduação que possua as mesmas Instituições do programa em funcionamento.");
				}
			}
		}
		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.cadastrar(proposta);
			carregarDadosIes();
			return redirect(PROPOSTA_IES);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar uma instituição associada à proposta
	 */
	public void visualizar(PropostaInstituicaoEnsino propostaIes){
		this.propostaIes = propostaIes;
		this.propostaIes.setUrl(getDao(EnderecoURLDao.class).findEnderecoPrincipalByPessoa(propostaIes.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
		Map<Long, Telefone> telefones = getDao(TelefoneDao.class).findTelefonesByPessoaJuridicas(Arrays.asList(propostaIes.getInstituicao().getId()), false, TipoFinalidadeEndereco.CONTATO);
		Map<Long, Telefone> faxes = getDao(TelefoneDao.class).findTelefonesByPessoaJuridicas(Arrays.asList(propostaIes.getInstituicao().getId()), true);
		
		if (telefones.containsKey(propostaIes.getInstituicao().getId())){
			this.propostaIes.setTelefoneIes(new PropostaIesTelefone());
			this.propostaIes.getTelefoneIes().setTelefone(telefones.get(this.propostaIes.getInstituicao().getId()));
		}
		
		if (faxes.containsKey(propostaIes.getInstituicao().getId())){
			this.propostaIes.setFaxIes(new PropostaIesTelefone());
			this.propostaIes.getFaxIes().setTelefone(faxes.get(this.propostaIes.getInstituicao().getId()));
		}
	}
	
	/**
	 * Responsável por carregar os dados da instituição de ensino selecionada
	 * 
	 * @param a
	 * @throws DAOException 
	 */
	public void selecionaIes(AjaxBehaviorEvent e) throws DAOException{
		if(propostaIes.getInstituicao() == null || propostaIes.getInstituicao().getId() == 0)
			propostaIes.setInstituicao(new InstituicaoEnsino());
		
		propostaIes.setInstituicao(getGenericDao().findByPrimaryKey(propostaIes.getInstituicao()));
		
		if(propostaIes.getInstituicao() == null || propostaIes.getInstituicao().getId() == 0)
			propostaIes.setInstituicao(new InstituicaoEnsino());
		
		propostaIes.setEndereco(getDao(EnderecoFisicoDao.class).
				findEnderecoFisicoPrincipalByPessoa(propostaIes.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
		propostaIes.setEmail(getDao(CorreioEletronicoDao.class).
				findProjetadoByPessoaFinalidade(propostaIes.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
		if(ValidatorUtil.isEmpty(propostaIes.getTelefoneIes()))
			propostaIes.setTelefoneIes(new PropostaIesTelefone());
		
		propostaIes.getTelefoneIes().setTelefone(getDao(TelefoneDao.class).
				findUltimoTelefoneByPessoa(propostaIes.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
		if(ValidatorUtil.isEmpty(propostaIes.getTelefoneIes().getTelefone()))
			propostaIes.getTelefoneIes().setTelefone(getDao(TelefoneDao.class).
					findUltimoTelefoneByPessoa(propostaIes.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
	}
	
	public boolean isExisteIes(){
		return !ValidatorUtil.isEmpty(propostaIes.getInstituicao());
	}
	
	/**
	 * Recupera todos os estados do Brasil
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getEstados() throws Exception{
		return toSelectItens(getGenericDao().findByField(Uf.class, "pais.id", Pais.PAIS_BRASIL), "id", "sgUf");
	}
	
	/**
	 * Recupera todos os munícipios de um estado
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getMunicipios() throws Exception{
		return toSelectItens(getGenericDao().findByField(Municipio.class, "uf.id", 
				propostaIes.getEndereco().getMunicipio().getUf().getId()), "id", "nmMunicipio");
	}

	@Override
	public String getTitulo(){
		return "Instituições de Ensino";
	}

	public PropostaInstituicaoEnsino getPropostaIes() {
		return propostaIes;
	}

	public void setPropostaIes(PropostaInstituicaoEnsino propostaIes) {
		this.propostaIes = propostaIes;
	}

	/**
	 * Método responsável por propostas de Instituições de Ensino
	 * 
	 * @return
	 */
	public List<PropostaInstituicaoEnsino> getPropostasIes() {
		if(ValidatorUtil.isEmpty(enderecos)){
			List<Long> ids = new ArrayList<Long>();
			for(PropostaInstituicaoEnsino pies: proposta.getInstituicoes()){
				ids.add(pies.getInstituicao().getId());
			}
			
			enderecos = getDao(EnderecoFisicoDao.class).findMapEnderecoFisicoPrincipalByPessoaIES(ids,TipoFinalidadeEndereco.CONTATO);
			
			for(PropostaInstituicaoEnsino pies: proposta.getInstituicoes()){
				pies.setEndereco(enderecos.get(pies.getInstituicao().getId()));
			}
		}
		return proposta.getInstituicoes();
	}

	/**
	 * Método responsável pela alteração referente a Instituição de Ensino
	 * 
	 * @return
	 */
	public boolean isAlterarIes() {
		return alterarIes;
	}

	public void setAlterarIes(boolean alterarIes) {
		this.alterarIes = alterarIes;
	}
	
	public String getDescricaoBotaoIes() {
		if(alterarIes)
			return "Atualizar Instituição";
		else
			return "Inserir Instituição";
	}

	public Map<Long, Map<String, String>> getDadosIes() {
		return dadosIes;
	}

	public void setDadosIes(Map<Long, Map<String, String>> dadosIes) {
		this.dadosIes = dadosIes;
	}

	public PropostaInstituicaoEnsino getPropostaIesPrincipal() {
		return propostaIesPrincipal;
	}

	public void setPropostaIesPrincipal(PropostaInstituicaoEnsino propostaIesPrincipal) {
		this.propostaIesPrincipal = propostaIesPrincipal;
	}

}
