package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorPessoa;
import br.gov.capes.sucupira.coletaonline.validador.ApoioPreenchimentoValidador;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.SecretarioProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SecretarioPrograma;


@Stateless
public class ProcessadorSecretarioPrograma extends ProcessadorPessoa{
	
	/** Responsável pelas consultas de coordenador de programa */
	@Inject
	private SecretarioProgramaDao daoSecretario;
	
	/** Responsável pelas consultas de Papel Pessoa */
	@Inject
	private PapelPessoaDao daoPapelPessoa;
	
	/** Responsável pelas consultas de Relacionamento Pessoa */
	@Inject
	private RelacionamentoPessoaDao relPessoaDao;
		
	/** Realiza a gerência de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	@Inject
	private ApoioPreenchimentoValidador validador;
	
	private CorreioEletronico correioEletronico;
	

	/**
	 * @param secretario
	 * @param atualizaEmail
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(SecretarioPrograma obj, InstituicaoEnsino ies) throws NegocioException, DAOException{
		
		PessoaFisica pessoaFisica = obj.getRelacionamento().getSubPapel().getPessoaFisica();
		
		validador.validaCadastro(obj, pessoaFisica, ies);
		
		obterPessoa(obj);
		
		RelacionamentoPessoa relacionamento = relPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(pessoaFisica.getId(), 
				TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA, 
				ies.getId(), 
				TipoPapelPessoa.TIPO_PAPEL_IES,TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_SECRETARIO_PPG);	

		if(!ValidatorUtil.isEmpty(relacionamento)){
			obj.setRelacionamento(getGenericDao().findByPrimaryKey(relacionamento));
			
		}else {
			relacionamento = new RelacionamentoPessoa();
			relacionamento.setSubPapel(criaAlteraPapelPessoa(pessoaFisica.getId(), TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA, getUsuarioLogado().getLogin()));
			relacionamento.setSuperPapel(criaAlteraPapelPessoa(ies.getId(), TipoPapelPessoa.TIPO_PAPEL_IES, getUsuarioLogado().getLogin()));
			relacionamento.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_SECRETARIO_PPG));
			
			relacionamento.setDhUltimaAlteracao(new Date());
			relacionamento.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		}
		
		relacionamento.getPessoa().setCorreioEletronico(correioEletronico);
		/* Seta o email na pessoa. */
		pessoaFisica.setCorreioEletronico(obj.getPessoaFisica().getCorreioEletronico());
		
		atualizarEmails(pessoaFisica, pessoaFisica.getCorreioEletronico());
		
		servicoPessoa.ativarRelacionamento(relacionamento);
		
		obj.setRelacionamento(relacionamento);
		obj.setSituacao(SecretarioPrograma.SIT_ATIVO);		
		obj.setIdPrograma(obj.getPrograma().getId());
		save(obj);
			
		enviarEmailSecretario(obj);
		
	}
	
	/**
	 * Caso a pessoa nao exista na base do Sucupira mas esteja na base da receita e nesse momento que se cria a Pessoa preparando para ativar o relacionamento como Secretario
	 * 
	 * @param identificador
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param programa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void obterPessoa(SecretarioPrograma obj) throws DAOException, NegocioException{
		
		PessoaFisica pessoaAux =  obj.getRelacionamento().getSubPapel().getPessoaFisica();
		if(!ValidatorUtil.isEmpty(pessoaAux.getIdentificadorRegistrado().getPaisExpedidor())){
			pessoaAux.setPaisExpedidor(daoSecretario.findByPrimaryKey(pessoaAux.getIdentificadorRegistrado().getPaisExpedidor()));
		}else {
			pessoaAux.setPaisExpedidor(pessoaAux.getIdentificadorRegistrado().getPaisExpedidor());
		}
		
		Pais nacionalidade = daoSecretario.findByPrimaryKey(pessoaAux.getPais());
		pessoaAux.setPais(nacionalidade);
		pessoaAux.setNacionalidade(nacionalidade);
		
		pessoaAux.getIdentificadorRegistrado().setPaisExpedidor(pessoaAux.getPaisExpedidor());
		pessoaAux.getIdentificadorRegistrado().setDhUltimaAlteracao(new Date());
		pessoaAux.getIdentificadorRegistrado().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
					
		pessoaAux.setTipoIdentificador(pessoaAux.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());

		if(pessoaAux.getIdentificadoresRegistrados() == null){
			pessoaAux.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
			pessoaAux.getIdentificadoresRegistrados().add(pessoaAux.getIdentificadorRegistrado());
		}
		
		if(ValidatorUtil.isEmpty(pessoaAux.getIdentificadoresRegistrados())) {
			pessoaAux.setIdentificadoresRegistrados(null);
		}		
		if(ValidatorUtil.isEmpty(pessoaAux.getEnderecosFisicos())) {
			pessoaAux.setEnderecosFisicos(null);
		}		
		if(ValidatorUtil.isEmpty(pessoaAux.getTelefones())) {
			pessoaAux.setTelefones(null);
		}		
		if(ValidatorUtil.isEmpty(pessoaAux.getEnderecosURL())) {
			pessoaAux.setEnderecosURL(null);
		}
		
		/* Seta o email na pessoa. */
		pessoaAux.setCorreioEletronico(pessoaAux.getCorreioEletronico());
		
		atualizarEmails(pessoaAux, pessoaAux.getCorreioEletronico());
		
		atualizarEndereco(pessoaAux.getEnderecosFisicos(), obj.getPrograma());
		
		/*Cadastra a pessoa*/
		servicoPessoa.cadastrarPessoaFisica(pessoaAux, getUsuarioLogado().getLogin());
		
	}

	public void alterar(SecretarioPrograma secretario, InstituicaoEnsino ies) throws NegocioException, DAOException{
		validador.validateDataVigencia(secretario);
		validador.validaIes(ies);
		save(secretario);
	}
	
	public void remove(SecretarioPrograma secretario) throws NegocioException, DAOException {		
		servicoPessoa.desativarRelacionamentoDate(secretario.getRelacionamento().getId(), new Date(), getUsuarioLogado().getLogin());
		getGenericDao().remove(secretario);
	}
	
	public boolean mantemSecretarioAtivado() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.ATIVAR_SECRETARIO_PROGRAMA).equals("true");
	}
	
	private PapelPessoa criaAlteraPapelPessoa(long idPessoa, long idTipoPapelPessoa, String loginUsuario) throws DAOException{
		PapelPessoa papel = daoPapelPessoa.findPapelPessoaByPessoaTipoPapel(idPessoa, idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();
			
			Pessoa p = new PessoaFisica();
			p.setId(idPessoa);
			papel.setPessoa(p);

			papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
			papel.setNrVersao(1);
			
			papel.setDsUsuarioUltimaAlteracao(loginUsuario);
			papel.setDhUltimaAlteracao(new Date());
			
			servicoPessoa.cadastrarPapel(papel);
		}
		return papel;
	}
	
	private void enviarEmailSecretario(SecretarioPrograma secretario) throws DAOException {

		Programa prog = getDao(ProgramaDao.class).findNomePrograma(secretario.getPrograma().getId());
		
		String conteudo = 	"Caro(a) Apoio ao Preenchimento(a), \nseu perfil de Apoio ao Preenchimento de programa foi gerado na Plataforma Sucupira pelo usuário " + 
							getUsuarioLogado().getNome()+ " para o programa " +
							prog.getDescricao() + 
							". Caso não possua login de acesso, favor solicitar através do link abaixo: " +
							"\n\n" +ParametroHelper.getInstance().getParametro("sucupira.segurancaService.cadastroUsuario") + 
							"\n\nAtenciosamente, " +
							"\n\nDiretoria de Tecnologia da Informação " +
							"\nMEC/CAPES/DTI " +
							"\nCAU - Central de Atendimento ao Usuário no telefone " + ParametroHelper.getInstance().getParametro(ParametrosGerais.TELEFONE_CENTRAL_ATENDIMENTO) +
							" (abroad: "+ ParametroHelper.getInstance().getParametro(ParametrosGerais.TELEFONE_CENTRAL_ATENDIMENTO_INTERNACIONAL) +")"; 
		
		
		String emailCoordenador = getDao(CorreioEletronicoDao.class).findEmailPrincipal(secretario.getPessoa().getId());
		if(!emailCoordenador.equals(""))
			enviarEmail(emailCoordenador, "Cadastro Coordenador Plataforma Sucupira", conteudo);
	}


}
