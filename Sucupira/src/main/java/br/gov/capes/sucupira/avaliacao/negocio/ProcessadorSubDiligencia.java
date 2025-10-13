package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável pelas ações da entidade Sub Diligência
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorSubDiligencia extends ProcessadorSucupira {

	/** Responsável pelas consultas referentes a sub diligência */
	@Inject
	protected SubDiligenciaDao dao;
	
	/** Responsável pelas validações de regra de negócio referente a diligência */
	@EJB
	protected ProcessadorDiligencia processadorDiligencia;
	
	@EJB
	protected ProcessadorDiligenciaDocumento processadorDiligenciaDocumento;
	
	/**
	 * Método responsável pela ação de cadastro da sub Diligência
	 * 
	 * @param subDiligencia
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 */
	public void cadastrarSubDiligencia (SubDiligencia subDiligencia, AbstractDiligencia diligencia) throws NegocioException, DAOException, IOException, SQLException{
		
		validarSudDiligencia(subDiligencia);
		
		getGenericDao().clearSession();
		
		String justificativa = subDiligencia.getSituacaoSubDiligencia().getDescricao();
		
		subDiligencia.setSituacaoSubDiligencia(null);
		
		save(subDiligencia);
		
		SituacaoSubDiligencia situacao = new SituacaoSubDiligencia();
		situacao.setDescricao(justificativa);
		situacao.setSubDiligencia(subDiligencia);
		situacao.setDataCadastro(new Date());
		situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
		
		if (!diligencia.getDiligencia().isDiligenciaCTC())
			situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoSubDiligencia.class, TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
		else
			situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoSubDiligencia.class, TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));

		if (getUsuarioLogado().consultor())
			situacao.setPapel(getUsuarioLogado().getConsultor().getSubPapel());
		else if (getUsuarioLogado().coordenadorArea())
			situacao.setPapel(getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(getUsuarioLogado().getId(),TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA));
		
		save(situacao);
		
		getGenericDao().updateField(SubDiligencia.class, subDiligencia.getId(), "situacaoSubDiligencia.id", situacao.getId());
		
		subDiligencia.setSituacaoSubDiligencia(situacao);

	}
	
	/**
	 * Método responsável pelo ação de envio de emails da entidade sub diligência
	 * 
	 * @param subDiligencia
	 * @param diligencia
	 * @throws DAOException 
	 */
	private void enviarEmail(SubDiligencia subDiligencia, AbstractDiligencia diligencia) throws DAOException{
		
		if (diligencia.isDiligenciaProposta()) {
		
			DiligenciaProposta diligenciaProp = (DiligenciaProposta) diligencia;
			
			if (ValidatorUtil.isNotEmpty(diligenciaProp)){
			
				PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(diligenciaProp.getProposta().getId());
				
				String intro = "Prezado(a) Coordenador(a) de Proposta,<br><br>" +
							   "Uma diligência foi solicitada a sua proposta de programa, com as seguintes informações:<br><br>";
				String conteudo = 
						"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
						"Tipo de Diligência: <b>" + subDiligencia.getTipoSubDiligencia().getNome() + "</b><br>" +
						"<br> Dados da Proposta: <br>" +
						"Número/Ano da proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
						"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNmPessoa() + "</b><br>" +
						"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
						"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br><br>";
				
				
				if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita() && subDiligencia.getSituacaoSubDiligencia().getTipo().isPendenteHomologacaoCoordenador()){
					intro = "Prezado(a) Coordenador(a) de Proposta,<br><br>" +
							"Foi cadastrado o relatório de visita referente a diligência da proposta abaixo:<br><br>";
				}
					
				enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(prop.getPessoa().getId()), "Solicitação de Diligência à Proposta de Programa", intro+conteudo);
			}
		}
	}
	
	/**
	 * Método responsável pela recuperação das informações da situação de uma sub diligência
	 * 
	 * @param subDiligencia
	 * @param diligencia
	 * @param tipoSituacao
	 * @param moduloAtual
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void atualizarSituacaoSubDiligencia(SubDiligencia subDiligencia, AbstractDiligencia diligencia, Long tipoSituacao, long moduloAtual) throws DAOException, NegocioException, SQLException{
		
		SubDiligencia subAtual = getGenericDao().findByPrimaryKey(subDiligencia);
		if (subAtual.getSituacaoSubDiligencia().getTipo().getId() == tipoSituacao)
			throw new NegocioException("A diligência já se encontra na situação da alteração.");
		
		SituacaoSubDiligencia situacao = new SituacaoSubDiligencia();
		situacao.setDescricao(subDiligencia.getDiligencia().getJustificativa());
		situacao.setSubDiligencia(subDiligencia);
		situacao.setDataCadastro(new Date());
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoSubDiligencia.class, tipoSituacao));
		
		PessoaFisica pessoa = null;
		
		if (getUsuarioLogado() != null) {
			pessoa = getUsuarioLogado().getPessoaFisica();
			situacao.setPessoa(pessoa);
			if (moduloAtual == Modulo.PORTAL_CONSULTOR)
				situacao.setPapel(getUsuarioLogado().getConsultor().getSubPapel());
			else if (moduloAtual == Modulo.PORTAL_COORDENADOR_AREA)
				situacao.setPapel(getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(getUsuarioLogado().getId(),TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA ));
			else if (moduloAtual == Modulo.PORTAL_PRO_REITOR)
				situacao.setPapel(getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(getUsuarioLogado().getId(), TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR));
			else if (moduloAtual == Modulo.GESTAO_CURSOS_NOVOS){
				PapelPessoa papelGestor = getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(getUsuarioLogado().getId(), TipoPapelPessoa.TIPO_PAPEL_GESTOR_DAV);
				situacao.setPapel(papelGestor);
			}
				
		} else if (getUsuarioPublico() != null) {
			pessoa = getUsuarioPublico().getPessoaFisica();
			situacao.setPessoa(pessoa);
			situacao.setPapel(null);
		} else 
			throw new NegocioException("Não foi possível recuperar as informações do usuário logado.");
		
		save(situacao);
		
		getGenericDao().updateField(SubDiligencia.class, subDiligencia.getId(), "situacaoSubDiligencia.id", situacao.getId());
		
		subDiligencia.setSituacaoSubDiligencia(situacao);
		
		if (subDiligencia.getSituacaoSubDiligencia().getTipo().isSolicitacaoAprovadaCapes() || subDiligencia.getSituacaoSubDiligencia().getTipo().isEnviada()){
			
			if (diligencia.isDiligenciaProposta()) {
				
				DiligenciaProposta diligenciaProp = (DiligenciaProposta) diligencia;
				
				if (ValidatorUtil.isNotEmpty(diligenciaProp)){
			
					PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(diligenciaProp.getProposta().getId());
					prop.setSituacaoAnterior(getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(prop.getId()));
					
					String intro = "Prezado(a) Coordenador(a) de Proposta,<br><br>" +
							"Sua solicitação de proposta de cursos novos, com os seguintes dados:<br><br>";
					String conteudo = 
							"Número/Ano: <b>" + prop.getNumeroAno() + "</b><br>" +
							"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
							"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
							"Área Básica: <b>" + prop.getAreaConhecimento().getNome() + "</b><br>" +
							"Área de Avaliação: <b>" + prop.getAreaAvaliacao().getNome() + "</b><br>" +
							"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br>" +
							"Data do envio: <b>" + StringUtil.formataData(prop.getSituacao().getDataCadastro()) + "</b><br>" +
							"Situação: <b>" + prop.getSituacao().getTipo().getNome() + "</b><br><br>"+
							"sofreu atualização na situação, no dia <b>" + StringUtil.formataData(prop.getSituacao().getDataCadastro()) + "</b>, "+
							"passando de <b>"+prop.getSituacaoAnterior().getTipo().getNome().toUpperCase()+"</b> para <b>"+prop.getSituacao().getTipo().getNome().toUpperCase()+"</b>.<br><br>";
					
					conteudo += "Uma diligência foi solicitada a sua proposta de programa, com as seguintes informações:<br><br>" +
					"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
					"Tipo de Diligência: <b>" + subDiligencia.getTipoSubDiligencia().getNome() + "</b><br>";
					
					enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(prop.getPessoa().getId()), "Solicitação de Diligência à Proposta de Programa", intro+conteudo);
				}
			}
		} else if (subDiligencia.getSituacaoSubDiligencia().getTipo().permiteEnvioEmailCoordenadorPPG())
			enviarEmail(subDiligencia, diligencia);
		
		
		if(subDiligencia.getSituacaoSubDiligencia().getTipo().isRecusada())
			finalizarDiligenciaRecusada(diligencia,subDiligencia);
	}
	
	/**
	 * Método responsável pelo fechamento de diligência
	 * 
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void finalizarDiligenciaRecusada(AbstractDiligencia diligencia, SubDiligencia subDiligencia) throws NegocioException, DAOException, SQLException{
		
		if (diligencia.getDiligencia().isDiligenciaFinalizada())
			throw new NegocioException("A Diligência já foi finalizada.");
		
		diligencia.setSubDiligencias(getGenericDao().findByField(SubDiligencia.class, "diligencia.id", diligencia.getDiligencia().getId()));
		diligencia.getSubDiligencias().remove(subDiligencia);
		
		boolean recusada = false;
		boolean homologada = false;
		
		if (!diligencia.getSubDiligencias().isEmpty()){
			for (SubDiligencia sub : diligencia.getSubDiligencias()){
				
				if (sub.getSituacaoSubDiligencia().getTipo().isRecusada())
					recusada = true;
				
				if (sub.getSituacaoSubDiligencia().getTipo().isDiligenciaRespondida())
					homologada = true;
	
			}
		} else {
			recusada = true;
		}
		
		if (recusada && diligencia.getDiligencia().isEmProcessoDiligencia()){
			getGenericDao().updateField(Diligencia.class, diligencia.getDiligencia().getId(), "statusDiligencia", Diligencia.DILIGENCIA_RESPONDIDA_RECUSADA);
			processadorDiligencia.retornarPropostaClientela(diligencia);
		} else if (homologada && diligencia.getDiligencia().isEmProcessoDiligencia()){
			getGenericDao().updateField(Diligencia.class, diligencia.getDiligencia().getId(), "statusDiligencia", Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA);
			processadorDiligencia.alterarSituacaoProposta(diligencia);
		}
		
	}
	
	public void atualizarSituacaoSubDiligencia(SubDiligencia subDiligencia, Long tipoSituacao, PessoaFisica pessoa) throws DAOException, NegocioException{
		
		SubDiligencia subAtual = getGenericDao().findByPrimaryKey(subDiligencia);
		
		if (subAtual.getSituacaoSubDiligencia().getTipo().getId() == tipoSituacao)
			throw new NegocioException("A diligência já se encontra na situação da alteração.");
		
		SituacaoSubDiligencia situacao = new SituacaoSubDiligencia();
		situacao.setDescricao(subDiligencia.getDiligencia().getJustificativa());
		situacao.setSubDiligencia(subDiligencia);
		situacao.setDataCadastro(new Date());
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoSubDiligencia.class, tipoSituacao));
		situacao.setPessoa(pessoa);
		save(situacao);
		
		getGenericDao().updateField(SubDiligencia.class, subDiligencia.getId(), "situacaoSubDiligencia.id", situacao.getId());
		
		subDiligencia.setSituacaoSubDiligencia(situacao);
		
		DiligenciaProposta dilProp = getGenericDao().findByExactField(DiligenciaProposta.class, "diligencia.id", subDiligencia.getDiligencia().getId());
		
		if (ValidatorUtil.isNotEmpty(dilProp)){
			PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(dilProp.getProposta().getId());
			
			String intro = "Prezado(a) Coordenador(a) de Proposta,<br><br>" +
					"Uma diligência criada para sua solicitação de proposta de cursos novos, com os seguintes dados:<br><br>";
			String conteudo = 
					"Número/Ano da Proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
					"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
					"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
					"Área Básica: <b>" + prop.getAreaConhecimento().getNome() + "</b><br>" +
					"Área de Avaliação: <b>" + prop.getAreaAvaliacao().getNome() + "</b><br>" +
					"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br>" +
					"Data do envio: <b>" + StringUtil.formataData(prop.getSituacao().getDataCadastro()) + "</b><br>" +
					"Situação: <b>" + prop.getSituacao().getTipo().getNome() + "</b><br><br>"+
					"sofreu atualização na situação, no dia <b>" + StringUtil.formataData(situacao.getDataCadastro()) + "</b>, "+
					"passando para <b>"+situacao.getTipo().getNome().toUpperCase()+"</b>.<br><br>";
			
			conteudo += "Dados da Diligência:<br><br>" +
			"Número/Ano: <b>" + dilProp.getDiligencia().getNumeroAno() + "</b><br> " +
			"Tipo de Diligência: <b>" + subDiligencia.getTipoSubDiligencia().getNome() + "</b><br>";
			
			enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(prop.getPessoa().getId()), "Solicitação de Diligência à Proposta de Programa", intro+conteudo);
		}
	}
	
	public void retornarSituacaoAnterior (SubDiligencia subDiligencia) throws IOException, SQLException, DAOException, NegocioException{
		SituacaoSubDiligencia sitAnterior = dao.findSituacaoAnteriorSubDiligencia(subDiligencia.getId());
		SituacaoSubDiligencia sitAtual = getGenericDao().findByPrimaryKey(subDiligencia.getSituacaoSubDiligencia());
		
		getGenericDao().updateField(SubDiligencia.class, subDiligencia.getId(), "situacaoSubDiligencia.id", sitAnterior.getId());
		subDiligencia.setSituacaoSubDiligencia(sitAnterior);
		
		remove(sitAtual);
	}
	
	/**
	 * Método responsável pela resposta de sub diligência referente a comissão
	 * 
	 * @param subDiligencia
	 * @param diligencia
	 * @param moduloAtual
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws IOException
	 * @throws SQLException
	 */
	public void responderSubDiligenciaComissao(SubDiligencia subDiligencia, AbstractDiligencia diligencia, long moduloAtual) throws DAOException, NegocioException, IOException, SQLException{
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.DILIGENCIA_A_COMISSAO_RESPONDIDA, moduloAtual);
		processadorDiligencia.finalizarDiligenciaComissao(diligencia);
	}
	
	public void analisarSubDiligenciaExpirada(SubDiligencia subDiligencia, AbstractDiligencia diligencia, Arquivo anexo,Long idSituacao) throws IOException, SQLException, ArqException {
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, idSituacao, Modulo.GESTAO_CURSOS_NOVOS);
		
		processadorDiligenciaDocumento.cadastrar(subDiligencia, anexo, TipoDocumento.DILIGENCIA_APCN_OUTROS_DOCUMENTOS,false);
		
	}
	
	/**
	 * Método responsável pela validação de uma sub Diligência
	 * 
	 * @param subDiligencia
	 * @throws NegocioException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void validarSudDiligencia(SubDiligencia subDiligencia) throws NegocioException, IOException, SQLException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (subDiligencia == null)
			lista.addErro("Não é possível cadastrar uma sub diligência sem informações de tipo e justificativa.");
		else {
			if (ValidatorUtil.isEmpty(subDiligencia.getDiligencia()))
				lista.addErro("Não é possível cadastrar uma sub diligência sem uma diligência associada.");
			else {
				if (ValidatorUtil.isEmpty(subDiligencia.getTipoSubDiligencia()))
					lista.addErro("Não é possível cadastrar uma sub diligência sem escolher um tipo.");
				else {
					List<SubDiligencia> sub = dao.findSubDiligenciaByDiligenciaTipoSubDiligencia(subDiligencia.getDiligencia().getId(), subDiligencia.getTipoSubDiligencia().getId(), null);
					if (ValidatorUtil.isNotEmpty(sub))
						lista.addErro("Já existe uma sub diligência do tipo "+sub.get(0).getTipoSubDiligencia().getNome()+" cadastrada para essa diligência.");
					
				}
			}
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
}