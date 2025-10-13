package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoInstanciaDocDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoInstanciaSuperiorDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInstanciaDoc;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInstanciaSuperior;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecursoInstanciaSuperior;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorRecursoInstanciaSuperior extends ProcessadorSucupira{
	
	/** Responsável por realizar as validações de negócio em comum em relação a avaliação */
	@Inject
	private ProcessadorAvaliacaoHelper processadorAvaliacaoHelper;
	
	/** Responsável pelo envio de arquivo */
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	
	public void solicitar(AbstractFichaAvaliacao ficha, String justificativa, Arquivo documento) throws ArqException, ServicoDocumentosException{
		//validateSolicitacao(ficha);
		
		RecursoInstanciaSuperior recurso = new RecursoInstanciaSuperior(); 
		recurso.setFichaAvaliacao((FichaAvaliacaoPrograma)ficha);
		recurso.setJustificativa(justificativa);
		recurso.setPeriodoAvaliacao(ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao());
		recurso.setTipoAvaliacao(new TipoAvaliacao(ficha.getTipoAvaliacao()));
		recurso.setStatusRecurso(StatusRecursoInstanciaSuperior.ENVIADO);
		recurso.setDataRecurso(new Date());
		recurso.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		recurso.setDhUltimaAlteracao(new Date());
		save(recurso);
		
		verificaDocumento(documento, recurso);		
		
		notificarResponsaveis(ficha, recurso.getStatusRecurso());
	}
	public void atualizar(RecursoInstanciaSuperior recurso, Arquivo documento) throws ArqException, ServicoDocumentosException{
		if(getUsuarioLogado().coordenador() && recurso.getStatusRecurso().equals(StatusRecursoInstanciaSuperior.RECUSADO)) {
			recurso.setStatusRecurso(StatusRecursoInstanciaSuperior.ENVIADO);
		}
		recurso.setDataRecurso(new Date());
		recurso.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		recurso.setDhUltimaAlteracao(new Date());
		save(recurso);
		verificaDocumento(documento, recurso);
	}
	public void notificarResponsaveis(AbstractFichaAvaliacao ficha, StatusRecursoInstanciaSuperior statusRecursoInstanciaSuperior) throws DAOException { 
		StringBuilder saudacaoPro=new StringBuilder();
		saudacaoPro.append("Prezado(a) Pró-Reitor(a), <br><br>");
		StringBuilder saudacaoCoord=new StringBuilder();
		saudacaoCoord.append("Prezado(a) Coordenador(a), <br><br>");
		String conteudo = "Foi encaminhada ao/a ";
		conteudo+= statusRecursoInstanciaSuperior.equals(StatusRecursoInstanciaSuperior.ENVIADO) ? "pró-reitor" : "presidência da Capes";
		conteudo+=" solicitação de recurso relativa à avaliação de programa com os seguintes dados:"+
		"<br>Programa: "+ficha.getNomePrograma()+"<br>Instituição de ensino: "+ficha.getInstituicaoEnsino() +
		"<br>Período de avaliação: "+ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao() +
		"<br>Data: "+ CalendarUtil.formatDate(new Date()) + "<br>Situação do recurso: "+ statusRecursoInstanciaSuperior.getTitulo();
		saudacaoPro.append(conteudo);
		saudacaoCoord.append(conteudo);
		CoordenadorPrograma coord =  getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(ficha.getPrograma().getId());
		if(ficha.getPrograma().getIesPrincipal()==null) {
			enviarEmail(coord.getPessoa(), saudacaoCoord.toString());
		}else {
			ProReitor pro = getDao(ProReitorDao.class).findByIes(ficha.getPrograma().getIesPrincipal().getId());
			enviarEmail(pro.getPessoa(), saudacaoPro.toString());
		}
		
		
	}
	private void enviarEmail(Pessoa pessoa, String mensagem) throws DAOException{
		String email = null;
		if (pessoa != null)
			email = getDao(CorreioEletronicoDao.class).findEmailPrincipal(pessoa.getId());
		if (ValidatorUtil.isNotEmpty(email))
			enviarEmail(email,"Recurso de Avaliação de Programa", mensagem);
	}
	public void verificaDocumento(Arquivo documento, RecursoInstanciaSuperior recurso) throws ArqException, ServicoDocumentosException {
		RecursoInstanciaDoc recursoDoc = getDao(RecursoInstanciaDocDao.class).findByRecurso(recurso.getId());
		
		if (recursoDoc==null || recursoDoc.getId() ==0) {
			recursoDoc = new RecursoInstanciaDoc();
		}
		if(documento.getSucupiraTempFile()!=null) {
			long idDocumento = anexarArquivoRecurso(documento, TipoDocumento.RECURSO_INSTANCIA_SUPERIOR_PPG);
			
			recursoDoc.setIdDocumento(idDocumento);
		}
		recursoDoc.setRecurso(recurso);
		recursoDoc.setArquivo(documento);
		save(recursoDoc);
		
	}
	public RecursoInstanciaSuperior buscaRecursoInstanciaSuperior(long idFichaAvaliacaoPrograma) throws NegocioException {
		return getDao(RecursoInstanciaSuperiorDao.class).findByFichaAvaliacao(idFichaAvaliacaoPrograma);
	}
	
	public boolean solicitaRecursoAtivado() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.ATIVAR_RECURSO_INSTANCIA_SUPERIOR).equals("true");
	}

	public boolean permiteRecurso(AbstractFichaAvaliacao ficha) throws DAOException, NegocioException{
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(ficha)){
			boolean temAcesso = getUsuarioLogado().coordenador() || getUsuarioLogado().proReitor();
			
			if (temAcesso){//getDao(ReconsideracaoDao.class).existeReconsideracao(ficha.getId())
				if(ficha.isAvaliacaoPrograma()){
					EtapaAvaliacao etapaAvaliacao = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(((FichaAvaliacaoPrograma)ficha).getPreenchimentoFicha().getId());
					AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma)ficha).getPrograma().getId(), etapaAvaliacao.getPeriodoAvaliacao().getId());
					SituacaoAvaliacaoPrograma sitAval = getDao(SituacaoAvaliacaoProgramaDao.class).findAtualByAvaliacaoPrograma(avaliacao.getId());
					
					return (sitAval.getTipo().isResultadoPublicadoAnalise() || sitAval.getTipo().isRetornadaProReitoria());
				} /*else if (ficha.isAvaliacaoCursosNovos()){
					PropostaSituacao sitAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(((FichaAvaliacaoProposta) ficha).getProposta().getId());
					
					if (!(sitAtual.getTipo().isResultadoPublicadoAnalise() || sitAtual.getTipo().isRetornadaReconsideracaoProReitoria()))
						throw new NegocioException("A proposta já possui uma solicitação de reconsideração.");
				} else {
					throw new NegocioException("O projeto já possui uma solicitação de reconsideração.");
				}*/
			}
		}
		return false;
	}
	public long anexarArquivoRecurso(Arquivo documento, long tipoDocumento) throws DAOException, ArqException, ServicoDocumentosException {
		//validarArquivo(documento);
		
		PessoaFisica pessoa = new PessoaFisica();
		
		if (getUsuarioLogado() != null)
			pessoa = getUsuarioLogado().getPessoaFisica();
		else if (getUsuarioPublico() != null)
			pessoa = getUsuarioPublico().getPessoaFisica();
		else
			throw new NegocioException("Não foi possível recuperar as informações do usuário logado.");
		
		
		long idDocumento = envioArquivoService.inserirArquivo(documento,pessoa.getId(),pessoa.getNmPessoa(),tipoDocumento);
		
		Arquivo arq = getArquivo(idDocumento);
		
		if (arq != null){
			if(arq.getTipo() != tipoDocumento){
				idDocumento = 0;
				throw new NegocioException("Não foi possível realizar o upload do arquivo, pois o mesmo " +
						   "já se encontra associado a outro tipo de documento na base de dados.");
			}
		} else {
			throw new NegocioException("Não foi possível recuperar as informações do arquivo.");
		}
		
		documento.setId(idDocumento);
		
		return idDocumento;
	}
	private void validarArquivo(Arquivo documento) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(documento))
			lista.addErro("Não foi encontrado arquivo para associar/desassociar a reconsideração.");
		else {
			if (ValidatorUtil.isEmpty(documento.getNome()))
				lista.addErro("Não foi possivel associar/desassociar um arquivo sem nome.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	private Arquivo getArquivo(long idArquivo) throws DAOException, ServicoDocumentosException {
		if(idArquivo == 0)
			return null;
		
		Map<String, Object> info = envioArquivoService.infoArquivo(idArquivo);
		
		if(info == null || info.isEmpty() || info.get("nome") == null)
			return null;
		
		Arquivo arquivo = new Arquivo(info);
		
		return arquivo;
	}
}
