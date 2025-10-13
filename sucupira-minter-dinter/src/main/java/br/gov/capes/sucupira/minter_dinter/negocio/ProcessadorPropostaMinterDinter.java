package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.CoordenadorMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterCursoDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocumentoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.LinhaPesquisaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.ProjetoMinterDinterAntigoDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.QuantitativoDocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinterCurso;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoDiligenciaDocumentalMinterDinterDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoDiligenciaTecnicaMinterDinterDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.InfraestruturaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.LinhaPesquisaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * solicitação de proposta de minter/dinter
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaMinterDinter extends ProcessadorSucupira{
	
	/** Responsável pelas consultas de proposta de Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService envioArquivo;
	
	@EJB
	private ProcessadorCoordenacaoPromotoraProjetoMinterDinter processadorCoordenadorPromotora;
	
	/** Cache com os valores dos parâmetros */
	private static Map<String, String> cache = new HashMap<String, String>();
	
	/** Tempo da última vez em que o valor do parâmetro foi buscado */
	private static Map<String, Long> cacheTime = new HashMap<String, Long>();
	
	/** Cache com o tempo máximo em que o cache de parâmetros é válido */
	private static Map<String, Integer> cacheMaxTime = new HashMap<String, Integer>();

	/** Tempo máximo default para o cache dos parâmetros. */
	private static final int CACHE_TIME = 5*60*1000;
	
	/**
	 * Responsável por atualizar a situação da proposta
	 * 
	 * @param proposta
	 * @param tipoSituacao
	 * @throws DAOException
	 */
	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao , String justificativa) throws DAOException{
		
		PropostaMinterDinter projeto = getDao(PropostaMinterDinterDao.class).findProjetadaById(proposta.getId());
		projeto.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(projeto.getPrograma().getId(), projeto.getIesPromotora().getId()));
		
		PropostaSituacaoMinterDinter situacaoAnterior = projeto.getSituacao();
		
		PropostaSituacaoMinterDinter situacao = new PropostaSituacaoMinterDinter();
		situacao.setDescricao(justificativa);
		situacao.setDataCadastro(new Date());
		situacao.setProposta(proposta);
		
		if (getUsuarioLogado() != null)
			situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
		else if (getUsuarioPublico() != null)
			situacao.setPessoa(getUsuarioPublico().getPessoaFisica());
		else
			situacao.setPessoa(new PessoaFisica(projeto.getCoordenadorPromotora().getPessoa().getId()));
		
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoProjeto.class, tipoSituacao));
		
		save(situacao);
		
		dao.updateField(PropostaMinterDinter.class, proposta.getId(), "situacao.id", situacao.getId());
		
		proposta.setSituacao(situacao);
		proposta.setSituacaoAnterior(situacaoAnterior);
		
		String conteudo = "";
		String email = "";
		
		if (situacao.getTipo().getId() == TipoSituacaoProjeto.ENVIADA){
			conteudo = 		  "Prezado(a) Pró-reitor(a), <br><br>" +
							  "O Projeto Minter/Dinter com as seguintes informações:<br><br>" +
							  "Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" + 
							  "Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
							  "Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
							  "Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
							  "foi enviado pelo Coordenador do Programa e precisa de sua avaliação.";
			
			ProReitor proReitor = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId()) ;
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", conteudo);
		} else if (situacao.getTipo().getId() == TipoSituacaoProjeto.PENDENTE_COORDENADOR_PROGRAMA){
			conteudo = "Prezado(a) Coordenador(a) de Programa, <br><br>" +
					  "O Projeto Minter/Dinter com as seguintes informações:<br><br>" + 
					  "Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" + 
					  "Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
					  "Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
					  "Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
					  "foi preenchido e enviado pelo Coordenador do Projeto. É necessário que o(a) senhor(a) confirme " +
					  "os dados e realize as alterações que forem necessárias, para então enviar para avaliação do Pró-reitor";
			
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", conteudo);
		} else if (situacao.getTipo().getId() == TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR){
			 String p = "Prezado(a) Pró-reitor(a), <br><br>";
			 String c = "Prezado(a) Coordenador(a) de Programa, <br><br>";
			 conteudo = "O Projeto Minter/Dinter com as seguintes informações:<br><br>" + 
					  	"Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" + 
					  	"Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
					  	"Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
					  	"foi enviado para avaliação da CAPES.";
			
			ProReitor proReitor = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId()) ;
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", p+conteudo);
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", c+conteudo);
		} else if( situacao.getTipo().getId() == TipoSituacaoProjeto.RETORNADA_PRO_REITORIA ) {			
			conteudo = "Prezado(a) Coordenador(a) de Programa, <br><br>" +
					  "O Projeto Minter/Dinter com as seguintes informações:<br><br>" + 
					  "Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" +					  
					  "Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
					  "Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
					  "foi retornado pelo Pró-reitor.";
			
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", conteudo);			
			
		} else if( situacao.getTipo().getId() == TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA) {			
			conteudo = "Prezado(a) Pró-reitor(a)/Coordenador(a) de Programa, <br><br>" +
					  "O Projeto Minter/Dinter com as seguintes informações:<br><br>" + 
					  "Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" +	
					  "Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
					  "Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
					  "Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
					  "foi enviado para o Coordenador do Programa e precisa de sua avaliação.";
			
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", conteudo);		
			
			ProReitor proReitor = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId()) ;
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId());
			enviarEmail(email, "Projeto Minter/Dinter", conteudo);
			
		} else if( situacao.getTipo().getId() == TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO || situacao.getTipo().getId() == TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO) {			
				conteudo = "Prezado(a) Pró-reitor(a)/Coordenador(a) de Programa, <br><br>" +
						  "Sua solicitação de projeto de cooperação entre instituições com as seguintes informações:<br><br>" + 
						  "Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" +	
						  "Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
						  "Instituição de Ensino Promotora: <b>" + projeto.getIesPromotora().getNomeSigla() + "</b><br>" +
						  "Instituição de Ensino Receptora: <b>" + projeto.getIesReceptora().getNomeSigla() + "</b><br>" +
						  "Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
						  "Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
						  "teve o resultado publicado no dia " + CalendarUtil.formatDate(proposta.getDataPublicacao()) + ", e encontra-se na situação atual " + situacao.getTipo().getNome() ;
				
				email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId());
				enviarEmail(email, "Projetos de Cooperação entre Instituições", conteudo);		
				
				ProReitor proReitor = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId()) ;
				email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId());
				enviarEmail(email, "Projetos de Cooperação entre Instituições", conteudo);
				
			} else if( situacao.getTipo().getId() == TipoSituacaoProjeto.PROJETO_RECOMENDADO || situacao.getTipo().getId() == TipoSituacaoProjeto.PROPOSTA_NAO_RECOMENDADA) {			
				conteudo = "Prezado(a) Pró-reitor(a)/Coordenador(a) de Programa, <br><br>" +
						  "Sua solicitação de projeto de cooperação entre instituições com as seguintes informações:<br><br>" + 
						  "Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" +	
						  "Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
						  "Instituição de Ensino Promotora: <b>" + projeto.getIesPromotora().getNomeSigla() + "</b><br>" +
						  "Instituição de Ensino Receptora: <b>" + projeto.getIesReceptora().getNomeSigla() + "</b><br>" +
						  "Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
						  "Coordenador(a): <b>" + projeto.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa() + "</b><br><br>" +
						  "foi concluído no dia " + CalendarUtil.formatDate(new Date()) + ", e encontra-se na situação atual " + situacao.getTipo().getNome() ;
				
				email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId());
				enviarEmail(email, "Projetos de Cooperação entre Instituições", conteudo);		
				
				ProReitor proReitor = getDao(ProReitorDao.class).findByIes(projeto.getIesPromotora().getId()) ;
				email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(proReitor.getPessoa().getId());
				enviarEmail(email, "Projetos de Cooperação entre Instituições", conteudo);
				
			}
		
		
	}

    /**
     * Responsável por atualizar a situação da proposta
     *
     * @param proposta
     * @param tipoSituacao
     * @throws DAOException
     */
    public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao, TipoSituacaoProjeto tipoSituacaoProjeto, String justificativaCancelamento) throws DAOException{

        PropostaMinterDinter projeto = getDao(PropostaMinterDinterDao.class).findProjetadaById(proposta.getId());
        projeto.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(projeto.getPrograma().getId(), projeto.getIesPromotora().getId()));

        PropostaSituacaoMinterDinter situacaoAnterior = projeto.getSituacao();

        PropostaSituacaoMinterDinter situacao = new PropostaSituacaoMinterDinter();
        situacao.setDescricao(tipoSituacaoProjeto.toString());
        situacao.setDataCadastro(new Date());
        situacao.setProposta(proposta);

        if (getUsuarioLogado() != null) {
            situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
        }
        else if (getUsuarioPublico() != null) {
            situacao.setPessoa(getUsuarioPublico().getPessoaFisica());
        }
        else {
            situacao.setPessoa(new PessoaFisica(projeto.getCoordenadorPromotora().getPessoa().getId()));
        }

        situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoProjeto.class, tipoSituacao));

        save(situacao);

        dao.updateField(PropostaMinterDinter.class, proposta.getId(), "situacao.id", situacao.getId());

        proposta.setSituacao(situacao);
        proposta.setSituacaoAnterior(situacaoAnterior);
        proposta.setJustificativaCancelamento(justificativaCancelamento);
        proposta.setDataCadastro(new Date());
        dao.update(proposta);
    }

	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao, DocumentoDiligenciaTecnicaMinterDinterDTO documento) throws Exception {
		atualizarSituacao(proposta, tipoSituacao, documento.getJustificativa());
		cadastraSituacaoDiligenciaTecnica(proposta, new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO) , documento);
	}
	
	public void atualizarSituacao(List<PropostaMinterDinter> propostas, long tipoSituacao , String justificativa) throws DAOException{
		for(PropostaMinterDinter pmd : propostas) {
			atualizarSituacao(pmd, tipoSituacao, justificativa);
		}
	}

	/**
	 * Responsável por atualizar a situação do projeto apenas sem qualquer lógica de negócio associada.
	 * 
	 * @param proposta
	 * @param tipoSituacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao , String justificativa, PessoaFisica pessoa) throws DAOException, NegocioException{
		
		PropostaSituacaoMinterDinter situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(proposta.getId());
		if (situacaoAtual.getTipo().getId() == tipoSituacao)
			throw new NegocioException("O processo requisitado já foi executado e o projeto já se encontra na situação '"+
					situacaoAtual.getTipo().getNome()+"'.");
		
		PropostaSituacaoMinterDinter situacaoAnterior = situacaoAtual;
		
		PropostaSituacaoMinterDinter situacao = new PropostaSituacaoMinterDinter();
		situacao.setDescricao(justificativa);
		situacao.setDataCadastro(new Date());
		situacao.setProposta(proposta);
		situacao.setPessoa(pessoa);
		situacao.setTipo(new TipoSituacaoProjeto(tipoSituacao));
		
		save(situacao);
		
		dao.updateField(PropostaMinterDinter.class, proposta.getId(), "situacao.id", situacao.getId());
		
		proposta.setSituacao(situacao);
		proposta.setSituacaoAnterior(situacaoAnterior);
				
	}
	
	/**
	 * Responsável por atualizar a situação da {@link PropostaMinterDinter}
	 * 
	 * @param proposta
	 * @param tipoSituacao
	 * @throws DAOException
	 */
	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao) throws DAOException {
		atualizarSituacao(proposta, tipoSituacao,proposta.getJustificativa());
	}
	
	/**
	 * Método responsável pelo anexo de arquivos à {@link PropostaMinterDinter} 
	 * 
	 * @param documento
	 * @param proposta
	 * @throws DAOException
	 * @throws Exception
	 */
	private void incluirArquivoProposta(DocumentoMinterDinter documento , PropostaMinterDinter proposta) throws DAOException, Exception{
		
		
		String mensagemErroTipoDoc = "Não é possível realizar o upload do arquivo, pois o mesmo " +
		   "já se encontra associado a outro tipo de documento na base de dados.";
	
		
		UsuarioSucupira usuarioLogado = getUsuarioLogado();
		
			
		long idDocumento = envioArquivo.inserirArquivo(documento.getArquivo(),usuarioLogado.getPessoaFisica().getId(),
					usuarioLogado.getPessoaFisica().getNmPessoa(),TipoDocumento.DOCUMENTO_MINTER_DINTER);
		
		Arquivo arq = new Arquivo(envioArquivo.infoArquivo(idDocumento));
		if(arq.getTipo() != TipoDocumento.DOCUMENTO_MINTER_DINTER){
			idDocumento = 0;
			throw new NegocioException(mensagemErroTipoDoc);
		}
		
		documento.setIdDocumento(idDocumento);
		documento.setDhUltimaAlteracao(new Date());
		documento.setDsUsuarioUltimaAlteracao(usuarioLogado.getNome());
		
		if(ValidatorUtil.isEmpty(documento.getId())){
			
			documento.setProposta(proposta);
		
			if(ValidatorUtil.isEmpty(proposta.getDocumentos()))
				proposta.setDocumentos(new ArrayList<DocumentoMinterDinter>());
			
			proposta.getDocumentos().add(documento);
			
		}
		saveOrUpdate(documento);
	}


	/**
	 * Método responsável pelo anexo de arquivos à {@link PropostaMinterDinter}
	 *
	 * @param documento
	 * @param situacao
	 * @throws DAOException
	 * @throws Exception
	 */
	private void incluirArquivoSituacao(EntidadeArquivo documento , PropostaSituacaoMinterDinter situacao) throws DAOException, Exception{

		String mensagemErroTipoDoc = "Não é possível realizar o upload do arquivo, pois o mesmo " +
				"já se encontra associado a outro tipo de documento na base de dados.";


		UsuarioSucupira usuarioLogado = getUsuarioLogado();

		long idDocumento = envioArquivo.inserirArquivo(documento.getArquivo(),getUsuarioLogado().getPessoaFisica().getId(),
				getUsuarioLogado().getPessoaFisica().getNmPessoa(),TipoDocumento.DOCUMENTO_MINTER_DINTER);

		Arquivo arq = new Arquivo(envioArquivo.infoArquivo(idDocumento));
		if(arq.getTipo() != TipoDocumento.DOCUMENTO_MINTER_DINTER){
			idDocumento = 0;
			throw new NegocioException(mensagemErroTipoDoc);
		}

		situacao.setIdDocumento(idDocumento);
		situacao.setDhUltimaAlteracao(new Date());
		situacao.setDsUsuarioUltimaAlteracao(usuarioLogado.getNome());
	}
	
	/**
	 * Método responsável por atualizar a situação da {@link PropostaMinterDinter}, tendo o tipo
	 * de situação e o documento associado a proposta como parâmetros
	 * 
	 * @param proposta
	 * @param tipoSituacao
	 * @param documentoProposta
	 * @throws Exception
	 */
	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao , DocumentoMinterDinter documentoProposta) throws Exception{
		atualizarSituacao(proposta, tipoSituacao,proposta.getJustificativa());
		
		if(documentoProposta != null)
			incluirArquivoProposta(documentoProposta, proposta);
	}

	/**
	 * Método responsável por atualizar a situação da {@link PropostaMinterDinter}, tendo o tipo
	 * de situação e o documento associado a proposta como parâmetros
	 *
	 * @param proposta
	 * @param tipoSituacao
	 * @param documentoProposta
	 * @throws Exception
	 */
	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao , EntidadeArquivo documentoProposta) throws Exception{
		atualizarSituacao(proposta, tipoSituacao, documentoProposta);
	}
	
	/**
	 * Método responsável por atualizar a situação da {@link PropostaMinterDinter}, tendo o tipo
	 * de situação e uma lista de documentos associado a proposta como parâmetros
	 * 
	 * @param proposta
	 * @param tipoSituacao
	 * @param documentosProposta
	 * @throws Exception
	 */
	public void atualizarSituacao(PropostaMinterDinter proposta, long tipoSituacao , List<DocumentoMinterDinter> documentosProposta) throws Exception{
		atualizarSituacao(proposta, tipoSituacao,proposta.getJustificativa());
		
		if(documentosProposta != null){
		
			for(DocumentoMinterDinter d : documentosProposta  ){
				if(d.isModificar() && ValidatorUtil.isNotEmpty(d.getArquivo()))
					incluirArquivoProposta(d, proposta);
			}
		}
	}
	
	private void cadastrarSituacao(PropostaMinterDinter projeto, TipoSituacaoProjeto situacao, String justificativa) throws DAOException {
		PropostaSituacaoMinterDinter sit = new PropostaSituacaoMinterDinter();
		sit.setDescricao(justificativa);
		sit.setDataCadastro(new Date());
		sit.setProposta(projeto);
		sit.setPessoa(getUsuarioLogado().getPessoaFisica());
		sit.setTipo(situacao);
		
		save(sit);
		
		dao.updateField(PropostaMinterDinter.class, projeto.getId(), "situacao.id", sit.getId());
		
		projeto.setSituacao(sit);
		
	}

	public void cadastraSituacaoDiligenciaTecnica(PropostaMinterDinter projeto, TipoSituacaoProjeto situacao, DocumentoDiligenciaTecnicaMinterDinterDTO documento) throws Exception {
		PropostaSituacaoMinterDinter sit = new PropostaSituacaoMinterDinter();
		if (documento.getSituacao() != null && documento.getSituacao().getId() > 0)
			sit.setId(documento.getSituacao().getId());
		sit.setDescricao(documento.getJustificativa());
		sit.setDataCadastro(new Date());
		sit.setProposta(projeto);
		sit.setPessoa(getUsuarioLogado().getPessoaFisica());
		sit.setTipo(situacao);

		if (documento.getArquivo() != null) {
			incluirArquivoSituacao(documento, sit);
		}
		save(sit);

	}
	
	public void cadastrar(PropostaMinterDinter projeto, boolean isModuloProReitor) throws DAOException, NegocioException{
		
		long numProposta = getDao(PropostaMinterDinterDao.class).getNextNumeroProposta();
		
		projeto.setAnoProposta(CalendarUtil.getAnoAtual());
		projeto.setNumeroProposta(CalendarUtil.getAnoAtual() == 2023 && numProposta == 1 ? 123 : numProposta);
		projeto.setDataCadastro(new Date());
		
		save(projeto);
		
		processadorCoordenadorPromotora.cadastrar(projeto);
		
		cadastrarSituacao(projeto, new TipoSituacaoProjeto(TipoSituacaoProjeto.PROJETO_CRIADO, TipoSituacaoProjeto.PROJETO_CRIADO_DESC),TipoSituacaoProjeto.PROJETO_CRIADO_DESC);
		
		if (projeto.getCoordenadorPromotora().getPessoa().getId() != getUsuarioLogado().getPessoaFisica().getId() && !isModuloProReitor){
			
			String conteudo = "Prezado (a), <br>" +
							  "Você foi indicado pelo docente " + getUsuarioLogado().getPessoaFisica().getNmPessoa() +
							  ", coordenador do Programa de Pós-graduação em " + projeto.getPrograma().getNome() + 
							  " para ser coordenador de um Projeto Minter/Dinter. <br>" +
							  "Para inserir os dados desse projeto, acesse o portal público da Plataforma Sucupira através do seguinte caminho:<br>" +
							  " <b>Solicitações</b> > <b>PROJETOS MINTER/DINTER</b> > <b>Meus Projetos</b> ";
						
			enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(projeto.getCoordenadorPromotora().getPessoa().getId()), "Projeto Minter/Dinter", conteudo);
		} else if(!isModuloProReitor) {
		
			String emailCoordenador =  
									"Prezado(a) Coordenador(a) de Proposta,<br><br>" +
									"Sua solicitação de proposta de programa, com as seguintes informações:<br><br>" +
									"Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" +
									"Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
									"Instituição de Ensino Promotora: <b>" + projeto.getIesPromotora().getNmPessoa() + "</b><br>" +
									"Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
									"Coordenador(a): <b>" + projeto.getCoordenadorPromotora().getPessoa().getNmPessoa() + "</b><br><br>" +
									"foi cadastrada com sucesso, no dia <b>" + StringUtil.formataData(projeto.getDataCadastro()) + "</b>, na qual " +
									"apresenta a situação atual de <b>" + TipoSituacaoProjeto.PROJETO_CRIADO_DESC + "</b>.";
			
			projeto.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class)
					.findCoordenadorProgramaVigenteByProgramaIes(projeto.getPrograma().getId(), projeto.getIesPromotora().getId(), null));
			projeto.getPrograma().getCoordenadorPrograma().getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class)
					.findCorreioEletronicoByPessoa(projeto.getPrograma().getCoordenadorPrograma().getPessoa().getId()));
			
			if(ValidatorUtil.isEmpty(projeto.getPrograma().getCoordenadorPrograma().getPessoaFisica().getCorreioEletronico()))
				throw new NegocioException("O coordenador do projeto não possui e-mail cadastrado. Por favor, insira um e-mail antes de continuar com a operação.");
			
			enviarEmail(projeto.getPrograma().getCoordenadorPrograma().getPessoaFisica().getCorreioEletronico().getDsCorreioEletronico(), "Projeto Minter/Dinter", emailCoordenador);
		
		} else if(isModuloProReitor) {
			
			String emailProReitor =  
					"Prezado(a) Pró-Reitor de Proposta,<br><br>" +
					"Sua solicitação de proposta de programa, com as seguintes informações:<br><br>" +
					"Número/Ano: <b>" + projeto.getNumeroAno() + "</b><br>" +
					"Calendário: <b>" + projeto.getCalendario().getDenominacao() + "</b><br>" +
					"Instituição de Ensino Promotora: <b>" + projeto.getIesPromotora().getNmPessoa() + "</b><br>" +
					"Programa: <b>" + projeto.getPrograma().getNome() + "</b><br>" +
					"Coordenador(a): <b>" + projeto.getCoordenadorPromotora().getPessoa().getNmPessoa() + "</b><br><br>" +
					"foi cadastrada com sucesso, no dia <b>" + StringUtil.formataData(projeto.getDataCadastro()) + "</b>, na qual " +
					"apresenta a situação atual de <b>" + TipoSituacaoProjeto.PROJETO_CRIADO_DESC + "</b>.";
			
			CorreioEletronico email = getDao(CorreioEletronicoDao.class)
					.findCorreioEletronicoByPessoa(getUsuarioLogado().getPessoaFisica().getId());
			
			if(ValidatorUtil.isNotEmpty(email))
				enviarEmail(email.getDsCorreioEletronico(), "Projeto Minter/Dinter", emailProReitor);
		}
	}
	
	/**
	 * 
	 * @param projeto
	 * @throws DAOException
	 * 
	 * O método remover é responsável por remover um projeto que esteja na situação "Projeto Criado" ou
	 * "Em Preenchimento". Para a remoção, é preciso seguir uma sequência lógica, visando remover corretamente
	 * todas as informações referentes ao projeto e seus respectivos relacionamentos. Portanto, a ordem
	 * presente na remoção dos dados é importante.
	 * 
	 * @throws NegocioException 
	 */
	public void remover(PropostaMinterDinter projeto) throws DAOException, NegocioException{
		
		long idProjeto = projeto.getId();
		long tpSituacao = projeto.getSituacao().getTipo().getId();
	    
		/**
		 *  Responsável por verificar se o projeto possui disciplinas. Se possuir, antes de remover as disciplinas, ele verifica todas as classes 
		 *  que a disciplina possui um relacionamento, como, Curso, Area e Docentes. Remove os mesmos e, por último, faz a remoção da Disciplina.
		 */
		if(tpSituacao != TipoSituacaoProjeto.PROJETO_CRIADO && tpSituacao != TipoSituacaoProjeto.EM_PREENCHIMENTO)
			throw new NegocioException("O Projeto só pode ser removido se o mesmo se encontrar em situação de Projeto Criado ou Em Preenchimento.");

	    List<DisciplinaMinterDinter> disciplinas = getDao(DisciplinaMinterDinterDao.class).findByProjeto(idProjeto, false);
	    
	    if(ValidatorUtil.isNotEmpty(disciplinas)){
	     
	    	Map<Long, List<DisciplinaMinterDinterCurso>> cursosD = getDao(DisciplinaMinterDinterCursoDao.class).findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
	    	Map<Long, List<DisciplinaAreaMinterDinter>> areasD = getDao(DisciplinaAreaMinterDinterDao.class).findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
	    	Map<Long, List<DocenteDisciplinaMinterDinter>> docentesD = getDao(DocenteDisciplinaMinterDinterDao.class).findByDisciplinaMinterDinter(SucupiraUtil.getIdsObjetos(disciplinas));
	     
	    	for(DisciplinaMinterDinter d : disciplinas){
	      
	    		if(cursosD.containsKey(d.getId()))
	    			for (DisciplinaMinterDinterCurso dc : cursosD.get(d.getId()))
	    				remove(dc);
	      
	    		if(areasD.containsKey(d.getId()))
	    			for (DisciplinaAreaMinterDinter da : areasD.get(d.getId()))
	    				remove(da);
	      
	    		if(docentesD.containsKey(d.getId()))
	    			for (DocenteDisciplinaMinterDinter dd : docentesD.get(d.getId()))
	    				remove(dd);
	    		
	    		remove(d);
	    	}
	    }
	    
	    /**
	     * Faz a verificação das Áreas de Concentração do Projeto, caso exista alguma área, antes de remove-la, ele pesquisa as linhas de pesquisa do Projeto 
	     * e as remove.
	     */
	    List<AreaConcentracaoMinterDinter> areas = getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(idProjeto);
	    
	    if(ValidatorUtil.isNotEmpty(areas)){
 	
	    	List<LinhaPesquisaMinterDinter> linhas = getDao(LinhaPesquisaMinterDinterDao.class).findByProjetoAreasConcentracao(idProjeto, SucupiraUtil.getIdsObjetos(areas));
	    	
	    	if(ValidatorUtil.isNotEmpty(linhas))
	    		for(LinhaPesquisaMinterDinter lp : linhas)
	    			remove(lp);
	    	
	    	for(AreaConcentracaoMinterDinter a : areas)
	    		remove(a);
	    	
	    }
	    
	    /**
	     * Responsável por remover os Docentes e seus respectivos complementos e quantativos.
	     */
	    List<DocenteMinterDinter> docProm = getDao(DocenteMinterDinterDao.class).findDocentesPromotoraByProjeto(idProjeto);
	    List<DocenteMinterDinter> docRecp = getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(idProjeto);

	    if (ValidatorUtil.isNotEmpty(docProm)){
	    	
	    	Map<Long, List<QuantitativoDocenteMinterDinter>> quantProm = getDao(QuantitativoDocenteMinterDinterDao.class).findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docProm));
	    	
	    	for (DocenteMinterDinter dp : docProm) {
	    		
	    		if(quantProm.containsKey(dp.getId()))
		    		for (QuantitativoDocenteMinterDinter qp : quantProm.get(dp.getId()))
		    			remove(qp);
	    		
	    		if (ValidatorUtil.isNotEmpty(dp.getComplemento()))
	    			remove(dp.getComplemento());
	    		
	    		remove(dp);
	    	}
	    }
	  
	    if (ValidatorUtil.isNotEmpty(docRecp)){
	    	
	    	Map<Long, List<QuantitativoDocenteMinterDinter>> quantRecp = getDao(QuantitativoDocenteMinterDinterDao.class).findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docRecp));
	    
	    	for (DocenteMinterDinter dr : docRecp){
	    	  
	    		if(quantRecp.containsKey(dr.getId()))
	    			for (QuantitativoDocenteMinterDinter qr : quantRecp.get(dr.getId()))
	    				remove(qr);
	    	  
	    		remove(dr);
	    	}
	    }
	    
	    /**
	     * Remove os projetos antigos, tanto os submetidos quantos os implantados
	     */
	    List<ProjetoMinterDinterAntigo> projetosSub = getDao(ProjetoMinterDinterAntigoDao.class).findProjetosSubmetidosByProjetoMinterDinter(idProjeto);
	    List<ProjetoMinterDinterAntigo> projetosImp = getDao(ProjetoMinterDinterAntigoDao.class).findProjetosImplantadosByProjetoMinterDinter(idProjeto);
	    
	    if(ValidatorUtil.isNotEmpty(projetosSub))
	    	for (ProjetoMinterDinterAntigo pj : projetosSub)
	    		remove(pj);
	    
	    if(ValidatorUtil.isNotEmpty(projetosImp))
	    	for (ProjetoMinterDinterAntigo pi : projetosImp)
	    		remove(pi);
	    
	    /**
	     * Responsável por remover os Coordenadores da IES Promotora e da Receptora presentes no Projeto
	     */
	    CoordenadorMinterDinter coordProm = getDao(CoordenadorMinterDinterDao.class).findCoordenadorPromotoraByProjeto(idProjeto);
	    CoordenadorMinterDinter coordRecp = getDao(CoordenadorMinterDinterDao.class).findCoordenadorReceptoraByProjeto(idProjeto);
	    
	    if(ValidatorUtil.isNotEmpty(coordProm))
	    		remove(coordProm);

	    if(ValidatorUtil.isNotEmpty(coordRecp))
	    	remove(coordRecp);
	    
	    /**
	     * Remove as informações referentes à Infraestrutura do projeto
	     */
	    InfraestruturaMinterDinter infra = getDao(PropostaMinterDinterDao.class).findInfraestruturaByProjeto(idProjeto);
	    
	    if(ValidatorUtil.isNotEmpty(infra))
	    	remove(infra);
	    	
	    /**
	     * Remove os documentos vinculados ao Projeto
	     */
	    List<DocumentoMinterDinter> documentos = getDao(DocumentoMinterDinterDao.class).findAnexosByProjeto(idProjeto);
	    
	    if(ValidatorUtil.isNotEmpty(documentos))
	    	for (DocumentoMinterDinter docs : documentos)
	    		remove(docs);
	    
	    /**
	     * Remove a situação atual do projeto e após remove todas as situações presentes no projeto.
	     */
	    getGenericDao().updateField(PropostaMinterDinter.class, idProjeto, "situacao", null);
	    
	    List<PropostaSituacaoMinterDinter> situacoes = getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoByProjeto(idProjeto);
	    for(PropostaSituacaoMinterDinter sit : situacoes){
		    remove(sit);
	    }
	    
	    remove(projeto);
	}

	public boolean isPermiteResponderDiligencia(PropostaMinterDinter projeto) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isEmpty(projeto.getSituacao()))
			projeto.setSituacao(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(projeto.getId()));
		
		if (ValidatorUtil.isEmpty(projeto.getSituacaoAnterior()))
			projeto.setSituacaoAnterior(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAnteriorByProposta(projeto.getId()));
		
		if (!projeto.getSituacao().getTipo().isEmDiligenciaTecnica() 
				&& !(projeto.getSituacao().getTipo().isPendenteCoordenadorPrograma() 
						&& projeto.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica())
				&& !projeto.getSituacao().getTipo().isEmDiligenciaDocumental()
						&& !projeto.getSituacao().getTipo().isDiligenciaDocumentalRetornada())
			throw new NegocioException("O Projeto não está, atualmente, em diligência técnica.");
		
		int numMaximoDias = 0;
		int numDias = CalendarUtil.calculoDias(projeto.getSituacao().getDataCadastro(), null);
		
		if(projeto.getSituacao().getTipo().isEmDiligenciaTecnica()) {
			numMaximoDias = getParametroInt(FacadeFabricaDominio.getFabricaAvaliacao().newParametrosGeraisAvaliacao().NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_MINTER_DINTER);
		} else if(projeto.getSituacao().getTipo().isEmDiligenciaDocumental() || projeto.getSituacao().getTipo().isDiligenciaDocumentalRetornada())
			numMaximoDias = getParametroInt(FacadeFabricaDominio.getFabricaAvaliacao().newParametrosGeraisAvaliacao().NR_DIAS_RESPOSTA_DILIGENCIA_DOCUMENTAL_MINTER_DINTER);
		
		
		if(numDias <= numMaximoDias)
			return true;

		return false;
		
	}
	
	/**
	 * Esse método retorna o parâmetro que possui o código passado, convertido
	 * para int
	 *
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public int getParametroInt(String codigo) throws DAOException {
		String param = getParametro(codigo);
		
		try {
			return Integer.parseInt(param.trim());			
		} catch(NumberFormatException e) {
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser numérico, mas o seu valor está \"" + param + "\".");			
		}
	}

	/**
	 * Busca um parâmetro com o código informado para o sistema informado.
	 *
	 * @param codigo
	 * @param sistema
	 * @return
	 * @throws DAOException 
	 */
	public String getParametro(String codigo) throws DAOException {
		// verifica tempo do cache

		if (cache.get(codigo) != null) {
			Long tempo = cacheTime.get(codigo);
			Integer tempoMaximo = cacheMaxTime.get(codigo);
			
			if ( System.currentTimeMillis() - tempo > tempoMaximo ) {
				cache.put(codigo, null);
			}
		}

		if (cache.get(codigo) == null) {
			String valorParam = dao.findValorParametroByNome(codigo);
			
			if (valorParam != null) { 
				String parametro = valorParam;
				
				if (parametro == null)
					throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
				
				cache.put(codigo, parametro);
				cacheTime.put(codigo, System.currentTimeMillis());
				cacheMaxTime.put(codigo, CACHE_TIME);
				
				return parametro;
			} else {
				throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
			}
		} else {
			return cache.get(codigo);
		}
	}
	
	public void cadastraSituacaoDiligenciaDocumental(PropostaMinterDinter projeto, TipoSituacaoProjeto situacao, DocumentoDiligenciaDocumentalMinterDinterDTO documento) throws Exception {
		PropostaSituacaoMinterDinter sit = new PropostaSituacaoMinterDinter();
		if (documento.getSituacao() != null && documento.getSituacao().getId() > 0)
			sit.setId(documento.getSituacao().getId());
		sit.setDescricao(projeto.getJustificativa());
		sit.setDataCadastro(new Date());
		sit.setProposta(projeto);
		sit.setPessoa(getUsuarioLogado().getPessoaFisica());
		sit.setTipo(situacao);

		if (documento.getArquivo() != null) {
			incluirArquivoSituacao(documento, sit);
		}
		save(sit);

	}

	
	
	
}