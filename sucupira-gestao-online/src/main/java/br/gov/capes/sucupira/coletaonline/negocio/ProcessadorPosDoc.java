package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.*;
import br.gov.capes.corporativo.dominio.*;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;

@Stateless
public class ProcessadorPosDoc extends ProcessadorPessoa {

    @Inject
    PosDocValidador posDocValidador;

    @Inject
    PosDocDao posDocDao;
    
    @Inject
    PosDocVinculoDao posDocVinculoDao;

    @Inject
    RelacionamentoPessoaDao relacionamentoPessoaDao;

    @Inject
    PapelPessoaDao papelDao;
    
    @Inject
    private TituloPessoaFisicaDao tituloPessoaFisicaDao;
    
    private TituloPessoaFisica tituloPessoaBase ;

    public void cadastrar(PosDoc posDoc) throws NegocioException, DAOException {
        posDocValidador.validaCadastro(posDoc);

        List<NomeAbnt> abreviaturas = posDoc.getPessoaFisica().getNomesAbreviados();
        List<NomeAbnt> abreviaturasRemovidas = (List<NomeAbnt>) posDoc.getPessoaFisica().getNomesAbreviadosRemovidos();

        TituloPessoaFisica titulo = posDoc.getPessoaFisica().getTituloPessoaFisica();

        obterPessoa(posDoc);
        obterRelacionamento(posDoc);

        if (titulo != null) {
            titulo.setPessoaFisica(posDoc.getPessoaFisica());
            tituloPessoaBase = tituloPessoaFisicaDao.findTituloMaisRecenteSucupiraByPessoa(posDoc.getPessoaFisica().getId());
            titulo.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
            titulo.setDhUltimaAlteracao(new Date());
            atualizarTitulo(tituloPessoaBase, titulo);
        }

        salvarAbreviaturas(posDoc, abreviaturas, abreviaturasRemovidas);

        boolean isAlteracao = posDoc.getId() > 0;
        
        save(posDoc);
        processarVinculos(posDoc);
        
        if(isAlteracao)
        	fecharParticipacoesProjetoPesquisaOrientacaoAlteracao(posDoc);

    }


    public void remover(PosDoc posDoc) throws NegocioException, DAOException {
        posDocValidador.validaRemocao(posDoc);

        remove(posDoc.getVinculos());
        remove(posDoc);
    }

    public void vincular(PosDoc posDoc) throws NegocioException, DAOException {
        posDocValidador.validaVinculacao(posDoc);

        posDoc.getVinculoAtual().setPosDoc(posDoc);
        PosDocVinculo vinculo = posDoc.getVinculoAtual();
        
        save(vinculo);
    }
    
    public void desvincular(PosDoc posDoc) throws NegocioException, DAOException {
        posDocValidador.validaDesvinculacao(posDoc);
        fecharParticipacoesProjetoPesquisa(posDoc, posDoc.getVinculoAtual().getDataFim());

        save(posDoc.getVinculoAtual());
    }
    
    /**
     * Método utilizado APENAS pela DAV para atualizar os vínculos de um pós-doc sem validações 
     * @param posDoc
     * @throws DAOException 
     */
    public void atualizarVinculosSemValidacao(PosDoc posDoc) throws DAOException {
    	
    	List<PosDocVinculo> vinculosBanco = posDocVinculoDao.findVinculos(posDoc.getId());
    	List<PosDocVinculo> listaRemovidos = new ArrayList<>();
    	
    	for (PosDocVinculo vinculoBanco : vinculosBanco) {
    		boolean remover = true;
    		for (PosDocVinculo vinculo : posDoc.getVinculos()) {
    			if (vinculoBanco.getId() == vinculo.getId())
    				remover = false;
    		}
    		
    		if (remover)
    			listaRemovidos.add(vinculoBanco);
    	}
    	
    	for (PosDocVinculo vinculo : posDoc.getVinculos()) {
    		if (vinculo.getId() <= 0)
    			vinculo.setPosDoc(posDoc);
    	}
    	
    	posDocDao.clearSession();
    	
    	if (ValidatorUtil.isNotEmpty(listaRemovidos))
    		remove(listaRemovidos);
    	
    	if (ValidatorUtil.isNotEmpty(posDoc.getVinculos()))
    		save(posDoc.getVinculos());
    	
    }
    
    private void fecharParticipacoesProjetoPesquisa(PosDoc posDoc, Date dtFimVinculo) throws DAOException, NegocioException {
		
    	List<MembroProjeto> projetos= getDao(MembroProjetoDao.class).findByProgramaPosDoc(posDoc.getId(), posDoc.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), null);
		
		if (isNotEmpty(projetos)) {
			for (MembroProjeto membro : projetos) {
				if (membro.getDataFim() == null && (!dtFimVinculo.before(membro.getDataInicio()))) {
					membro.setDataFim(dtFimVinculo);
					posDocDao.updateField(MembroProjeto.class, membro.getId(), "dataFim", dtFimVinculo);
				}
			}
		}
		
		if (isNotEmpty(orientacoes)) {
			for (Orientacao orientacao : orientacoes) {
				if (orientacao.getFim() == null && (!dtFimVinculo.before(orientacao.getInicio()))) {
					orientacao.setFim(dtFimVinculo);
					posDocDao.updateField(Orientacao.class, orientacao.getId(), "fim", dtFimVinculo);
				}
			}
		}
	}
    
    private void fecharParticipacoesProjetoPesquisaOrientacaoAlteracao(PosDoc posDoc) throws NegocioException, DAOException {
		
    	List<MembroProjeto> projetos= getDao(MembroProjetoDao.class).findByProgramaPosDoc(posDoc.getId(), posDoc.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), null);

		if (isNotEmpty(projetos)) {
			for (MembroProjeto membro : projetos) {				//boolean fechar = false;
				for(PosDocVinculo vinculo : posDoc.getVinculos()) {					
					if (membro.getDataFim() == null && (vinculo.getDataFim()!= null && !vinculo.getDataFim().before(membro.getDataInicio())) && !vinculo.getDataInicio().after(membro.getDataInicio())) {
						membro.setDataFim(vinculo.getDataFim());						
						posDocDao.updateField(MembroProjeto.class, membro.getId(), "dataFim", vinculo.getDataFim());
						break;
					}
				}
			}
		}
		
		if (isNotEmpty(orientacoes)) {
			for (Orientacao orientacao : orientacoes) {
				//boolean fechar = false;
				for(PosDocVinculo vinculo : posDoc.getVinculos()) {					
					if (orientacao.getFim() == null && (vinculo.getDataFim() != null && !vinculo.getDataFim().before(orientacao.getInicio())) && !vinculo.getDataInicio().after(orientacao.getInicio())) {
						orientacao.setFim(vinculo.getDataFim());						
						posDocDao.updateField(Orientacao.class, orientacao.getId(), "fim", vinculo.getDataFim());
						break;
					}
				}
			}
		}
	}
    
    private void processarVinculos(PosDoc posDoc) throws DAOException{
    	
    	List<PosDocVinculo> vinculosAdicionados = new ArrayList<>();
    	List<PosDocVinculo> vinculosRemovidos = new ArrayList<>();
    	List<PosDocVinculo> vinculosAlterados = new ArrayList<>();
    	List<PosDocVinculo> vinculosBanco = posDocVinculoDao.findVinculos(posDoc.getId());
    	
    	for (PosDocVinculo vinculoBanco : vinculosBanco){
    		boolean remover = true;
    		boolean alterar = false;
    		for (PosDocVinculo vinculo : posDoc.getVinculos()){
    			if (vinculo.getId() == vinculoBanco.getId()){
    				if (!CalendarUtil.equals(vinculo.getDataInicio(), vinculoBanco.getDataInicio(), true) || 
    						!CalendarUtil.equals(vinculo.getDataFim(), vinculoBanco.getDataFim(), true)){
    					alterar = true;
    					vinculoBanco.setDataInicio(vinculo.getDataInicio());
    					vinculoBanco.setDataFim(vinculo.getDataFim());
    				}
    				remover = false;
    				break;
    			}
    		}
    		if (remover)
    			vinculosRemovidos.add(vinculoBanco);
    		else if (alterar)
    			vinculosAlterados.add(vinculoBanco);
    	}
    	
    	for (PosDocVinculo vinculo : posDoc.getVinculos()){
    		boolean adicionar = true;
    		for (PosDocVinculo vinculoBanco : vinculosBanco){
    			if (vinculo.getId() == vinculoBanco.getId())
    				adicionar = false;
    		}
    		if (adicionar){
    			vinculo.setPosDoc(posDoc);
    			vinculosAdicionados.add(vinculo);
    		}
    	}
    	
    	vinculosBanco = null;
    	
    	if (!ValidatorUtil.isEmpty(vinculosAdicionados))
    		save(vinculosAdicionados);
    	if (!ValidatorUtil.isEmpty(vinculosAlterados))
    		save(vinculosAlterados);
    	if (!ValidatorUtil.isEmpty(vinculosRemovidos))
    		remove(vinculosRemovidos);
    	
    }

    private void cadastrarTitulo(TituloPessoaFisica titulo) {
       
    	titulo.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
        titulo.setDhUltimaAlteracao(new Date());
        servicoPessoa.cadastrarTitulo(titulo);
    }
    
    
    /**
	 * Atualiza Maior Titulação do Docente através do serviço Pessoa  
	 * 
	 * @param tituloPessoaFisicaBase, tituloPessoaFisica
	 * @throws NegocioException
	 */
	public void atualizarTitulo(TituloPessoaFisica tituloPessoaFisicaBase, TituloPessoaFisica tituloPessoaFisica) throws NegocioException {
		if(ValidatorUtil.isNotEmpty(tituloPessoaFisicaBase)){
			if(verificarAlteracaoMaiorTitulacao(tituloPessoaFisicaBase, tituloPessoaFisica)){
				if(!verificarTituloExterior(tituloPessoaFisica)){
					if(CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()) < 2013){	
						if(!tituloPessoaFisica.getDataFimTitulo().before(tituloPessoaFisicaBase.getDataFimTitulo())){
							tituloPessoaFisica.setDataInicioTitulo(null);							
							servicoPessoa.cadastrarTitulo(tituloPessoaFisica);
						}else{
							throw new NegocioException("O Ano da Titulação informado ("+CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo())+") deve ser maior que o ano do título ("+CalendarUtil.getAno(tituloPessoaFisicaBase.getDataFimTitulo())+") cadastrado na base da CAPES. Por favor verifique!");
						}						
					}else{
						throw new NegocioException("Não é possível realizar o cadastro da titulação com os dados informados. Titulações a partir de 2013 só podem ser registradas/alteradas pelo Coordenador do Programa responsável pelo diploma.");
					}
				}else{
					tituloPessoaFisica.setId(0);
//					tituloPessoaFisica.setIdProgramaSnpg(null);
					servicoPessoa.cadastrarTitulo(tituloPessoaFisica);	
				}
				}						
		}else{
			if(!verificarTituloExterior(tituloPessoaFisica)){
				if(CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()) < 2013){	
						servicoPessoa.cadastrarTitulo(tituloPessoaFisica);
				}else{
					throw new NegocioException("Não é possível realizar o cadastro da titulação com os dados informados. Titulações a partir de 2013 só podem ser registradas/alteradas pelo Coordenador do Programa responsável pelo diploma.");
				}
			}else{
				servicoPessoa.cadastrarTitulo(tituloPessoaFisica);	
			}				
		}
		
	}
    
	/**
	 * Verifica se teve alguma alteração na Maior Titulação do Docente pelo usuário na tela 
	 * 
	 * @param tituloPessoaFisicaBase, tituloPessoaFisica
	 */
	public boolean verificarAlteracaoMaiorTitulacao(TituloPessoaFisica tituloPessoaFisicaBase, TituloPessoaFisica tituloPessoaFisica) {
		if(!CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()).equals(CalendarUtil.getAno(tituloPessoaFisicaBase.getDataFimTitulo())) ||
		   !tituloPessoaFisica.getAreaConhecimento().getCodigoNome().equals(tituloPessoaFisicaBase.getAreaConhecimento().getCodigoNome()) ||
		   !tituloPessoaFisica.getGrauAcademico().equals(tituloPessoaFisicaBase.getGrauAcademico()) ||
		   !tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais().equals(tituloPessoaFisicaBase.getInstituicaoEnsino().getPais().getNmPais()) ||
		   !tituloPessoaFisica.getInstituicaoEnsino().getNmPessoa().equals(tituloPessoaFisicaBase.getInstituicaoEnsino().getNmPessoa())){
			return true;
		}else {
			return false;
		}
	}
    
	/**
	 * Verifica se o Título que será inserido é do exterior
	 * 
	 * @param tituloPessoaFisica
	 */
	public boolean verificarTituloExterior(TituloPessoaFisica tituloPessoaFisica) {
		if(!tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais().equals("Brasil")){
			tituloPessoaFisica.setId(0);
			tituloPessoaFisica.setIdProgramaSnpg(null);
			return true;
		}else {
			return false;
		}
	}	
    

    /**
     * Responsável por obter um relacionamento para o {@link Discente}
     *
     * @param discente
     * @throws DAOException
     */
    private void obterRelacionamento(PosDoc posDoc) {
        PapelPessoa subP = obterPapelPessoa(posDoc.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR);
        PapelPessoa superP = obterPapelPessoa(posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino(), TipoPapelPessoa.TIPO_PAPEL_IES);

        RelacionamentoPessoa rel = relacionamentoPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(posDoc.getPessoa().getId(), subP.getTipoPapel().getId(),
            posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), superP.getTipoPapel().getId(),0);

        if(isEmpty(rel)){
            rel = new RelacionamentoPessoa();
            rel.setSubPapel(subP);
            rel.setSuperPapel(superP);
            rel.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
            TipoRelacionamentoPessoa trp = new TipoRelacionamentoPessoa();
            trp.setId(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC);
            rel.setTipoRelacionamento(trp);
        }

        servicoPessoa.ativarRelacionamento(rel);
        posDoc.setRelacionamentoPessoa(rel);
    }

    /**
     * Responsável por obter um papel pessoa baseado na pessoa e o tipo do papel
     *
     * @param pessoa
     * @param idTipoPapelPessoa
     * @return
     * @throws DAOException
     */
    private PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa) {
        PapelPessoa papel = papelDao.findProjetadoByPessoaTipoPapel(pessoa.getId(), idTipoPapelPessoa);

        if (ValidatorUtil.isEmpty(papel)) {
            papel = new PapelPessoa();
            papel.setPessoa(pessoa);
            papel.setDhUltimaAlteracao(new Date());
            papel.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

            papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
            papel.setNrVersao(1);

            servicoPessoa.cadastrarPapel(papel);
        }

        return papel;
    }

    private void salvarAbreviaturas(PosDoc posDoc, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas) throws DAOException {
        if (abreviaturasRemovidas != null) {
            for (NomeAbnt n : abreviaturasRemovidas) {
                if (n.getId() != 0)
                    remove(n);
            }
        }

        if (abreviaturas != null) {
            for (NomeAbnt n : abreviaturas) {
                n.setPessoaFisica(posDoc.getPessoaFisica());
                n.setInPrincipal(n.isNomeAbntPrincipal() ? 'S' : 'N');
                save(n);
            }
        }
    }

    private void obterPessoa(PosDoc posDoc) throws NegocioException {
        PessoaFisica pessoaAux = (PessoaFisica) posDoc.getPessoa();
		IdentificadorRegistrado irPosDoc = posDoc.getPessoa().getIdentificadorRegistrado();
		List<EnderecoFisico> enderecoFisicoList = posDoc.getPessoa().getEnderecosFisicos();
		List<IdentificadorRegistrado> irsList = new ArrayList<>(posDoc.getPessoa().getIdentificadoresRegistrados());
		if (irPosDoc == null){
			// se o identificador registrado for nulo, busca na lista de identificadores registrados tipo CPF
			for (IdentificadorRegistrado irAux : irsList) {
				if (TipoIdentificadorRegistrado.CPF == irAux.getTipoIdentificadorRegistrado().getId()) {
					irPosDoc = irAux;
					break;
				}
			}
		}

		//tratamento para pessoas que possuem somente ORCID
      		if((pessoaAux.getTipoIdentificador().getDsTipoIdentificador().equals("ORCID"))||
      				(pessoaAux.getTipoIdentificador().getDsTipoIdentificador().equals("Pessoa Física Estrangeira"))) {
      			pessoaAux.setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PESSOA_FISICA_ESTRANGEIRA));
      			pessoaAux.getPaisExpedidor().setId(251);
      		} else {
      			pessoaAux.setIdentificadorRegistrado(irPosDoc);
      			pessoaAux.setDsIdentificadorRegistrado(irPosDoc.getNumeroIdentificadorRegistrado());
      			if(!ValidatorUtil.isEmpty(irPosDoc.getPaisExpedidor())){
      			pessoaAux.setPaisExpedidor(posDocDao.findByPrimaryKey(irPosDoc.getPaisExpedidor()));
      			}else {
      				pessoaAux.setPaisExpedidor(posDoc.getPessoa().getPaisExpedidor());
      				pessoaAux.setTipoIdentificador(irPosDoc.getTipoIdentificadorRegistrado());

      			}
      		}
      			
      		if (pessoaAux.getIdentificadoresRegistrados() != null) {
      			for (IdentificadorRegistrado ir : pessoaAux.getIdentificadoresRegistrados()) {
      				//se a pessoa tiver cpf, o mesmo será preferencial
      				if(TipoIdentificadorRegistrado.CPF == ir.getTipoIdentificadorRegistrado().getId()) {
      					pessoaAux.setDsIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
      					pessoaAux.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado());
      					pessoaAux.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(ir.getNumeroIdentificadorRegistrado());
      					pessoaAux.setPaisExpedidor(ir.getPaisExpedidor());
      				}
      			}}
        
        pessoaAux.setNmPessoa(pessoaAux.getNmPessoa().toUpperCase());
        pessoaAux.setTpPessoa('F');
    
        Pais nacionalidade = posDocDao.findByPrimaryKey(posDoc.getPessoa().getPais());
        pessoaAux.setPais(nacionalidade);
        pessoaAux.setNacionalidade(nacionalidade);

		irPosDoc.setDhUltimaAlteracao(new Date());
		irPosDoc.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

        if (ValidatorUtil.isEmpty(enderecoFisicoList))
            pessoaAux.setEnderecosFisicos(null);

        if (ValidatorUtil.isEmpty(posDoc.getPessoa().getTelefones()))
            pessoaAux.setTelefones(null);

        if (ValidatorUtil.isEmpty(posDoc.getPessoa().getEnderecosURL()))
            pessoaAux.setEnderecosURL(null);

        pessoaAux.setCorreioEletronico(posDoc.getPessoa().getCorreioEletronico());

        atualizarEmails(pessoaAux, pessoaAux.getCorreioEletronico());
        atualizarEndereco(pessoaAux.getEnderecosFisicos(), posDoc.getPrograma());

        servicoPessoa.cadastrarPessoaFisica(pessoaAux, getUsuarioLogado().getLogin());

        posDoc.getRelacionamentoPessoa().getSubPapel().setPessoa(pessoaAux);
    }

	public void buildVinculosAndAtual(PosDoc pd) {
		List<PosDocVinculo> vinculosBanco = posDocVinculoDao.findVinculos(pd.getId());
		pd.setVinculos(vinculosBanco);
		PosDocVinculo vinculoAtual = null;

		for (PosDocVinculo v : vinculosBanco) {
			if (vinculoAtual == null) {
				vinculoAtual = v;
				continue;
			}
			Date fimAtual = vinculoAtual.getDataFim();
			Date fimNovo  = v.getDataFim();
			if (fimAtual == null) {
				continue;
			}
			if (fimNovo == null || fimNovo.after(fimAtual)) {
				vinculoAtual = v;
			}
		}
		pd.setVinculoAtual(vinculoAtual);
	}




}
